package handbook.android.assignments.infinitepagination

import androidx.paging.PagingConfig
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.paging.testing.ErrorRecovery
import androidx.paging.testing.asSnapshot
import handbook.android.assignments.infinitepagination.data.PaginationRepository
import handbook.android.assignments.infinitepagination.data.ProductPagingSource
import handbook.android.assignments.infinitepagination.domain.ProductPage
import handbook.android.shared.domain.Product
import java.io.IOException
import kotlin.test.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PagerTests {
    private fun products(offset: Int, limit: Int, total: Int = 80) =
        ProductPage(
            (offset until minOf(offset + limit, total)).map {
                Product(it + 1, "Product ${it + 1}", 100)
            },
            total,
        )

    @Test
    fun initialLoadHonorsRequestedSize() = runTest {
        val requests = mutableListOf<Pair<Int, Int>>()
        val source = ProductPagingSource { offset, limit ->
            requests += offset to limit
            products(offset, limit)
        }
        val page =
            assertIs<PagingSource.LoadResult.Page<Int, Product>>(
                source.load(PagingSource.LoadParams.Refresh(null, 40, false))
            )
        assertEquals(listOf(0 to 40), requests)
        assertEquals((1..40).toList(), page.data.map { it.id })
        assertNull(page.prevKey)
        assertEquals(40, page.nextKey)
    }

    @Test
    fun appendAndPrependDoNotOverlapLargerInitialLoad() = runTest {
        val source = ProductPagingSource { offset, limit -> products(offset, limit) }
        val next =
            assertIs<PagingSource.LoadResult.Page<Int, Product>>(
                source.load(PagingSource.LoadParams.Append(40, 20, false))
            )
        assertEquals((41..60).toList(), next.data.map { it.id })
        val previous =
            assertIs<PagingSource.LoadResult.Page<Int, Product>>(
                source.load(PagingSource.LoadParams.Prepend(next.prevKey!!, 20, false))
            )
        assertEquals((21..40).toList(), previous.data.map { it.id })
        assertEquals(40, previous.nextKey)
    }

    @Test
    fun finalPageStopsAndEmptyResponseCannotLoop() = runTest {
        val source = ProductPagingSource { offset, limit -> products(offset, limit, 45) }
        val last =
            assertIs<PagingSource.LoadResult.Page<Int, Product>>(
                source.load(PagingSource.LoadParams.Append(40, 20, false))
            )
        assertEquals(5, last.data.size)
        assertNull(last.nextKey)
        val empty = ProductPagingSource { _, _ -> ProductPage(emptyList(), 100) }
        val result =
            assertIs<PagingSource.LoadResult.Page<Int, Product>>(
                empty.load(PagingSource.LoadParams.Refresh(null, 40, false))
            )
        assertNull(result.nextKey)
    }

    @Test
    fun retryUsesTheSameFailedOffset() = runTest {
        val requests = mutableListOf<Int>()
        val source = ProductPagingSource { offset, limit ->
            requests += offset
            if (requests.size == 1) throw IOException("offline")
            products(offset, limit)
        }
        val params = PagingSource.LoadParams.Append(40, 20, false)
        assertIs<PagingSource.LoadResult.Error<Int, Product>>(source.load(params))
        assertIs<PagingSource.LoadResult.Page<Int, Product>>(source.load(params))
        assertEquals(listOf(40, 40), requests)
    }

    @Test
    fun cancellationIsRethrown() = runTest {
        val source = ProductPagingSource { _, _ -> throw CancellationException("cancelled") }
        assertFailsWith<CancellationException> {
            source.load(PagingSource.LoadParams.Refresh(null, 40, false))
        }
    }

    @Test
    fun refreshKeyUsesTheAnchoredPageAfterPagesWereDropped() {
        val source = ProductPagingSource { offset, limit -> products(offset, limit) }
        val page = PagingSource.LoadResult.Page(products(40, 20).products, 40, 60)
        val state = PagingState(listOf(page), 7, PagingConfig(20, enablePlaceholders = false), 0)
        assertEquals(40, source.getRefreshKey(state))
        assertNull(source.getRefreshKey(PagingState(emptyList(), null, PagingConfig(20), 0)))
    }

    @Test
    fun repositoryLoadsToEndWithoutDuplicateRequestsOrIds() = runTest {
        val offsets = mutableListOf<Int>()
        val repository = PaginationRepository { offset, limit ->
            offsets += offset
            products(offset, limit, 75)
        }
        val snapshot = repository.products().asSnapshot { appendScrollWhile { true } }
        assertEquals((1..75).toList(), snapshot.map { it.id })
        assertEquals(listOf(0, 40, 60), offsets)
    }

    @Test
    fun pagingRetriesAnAppendFailureWithoutLosingPreviousItems() = runTest {
        val offsets = mutableListOf<Int>()
        var fail = true
        val repository = PaginationRepository { offset, limit ->
            offsets += offset
            if (offset == 40 && fail) {
                fail = false
                throw IOException("temporary")
            }
            products(offset, limit, 65)
        }
        val snapshot =
            repository.products().asSnapshot(onError = { ErrorRecovery.RETRY }) {
                appendScrollWhile { true }
            }
        assertEquals((1..65).toList(), snapshot.map { it.id })
        assertEquals(2, offsets.count { it == 40 })
        assertEquals(1, offsets.count { it == 0 })
    }

    @Test
    fun refreshCreatesANewSourceAndReplacesOldGeneration() = runTest {
        var generation = 0
        val repository = PaginationRepository { offset, limit ->
            if (offset == 0) generation++
            val result = products(offset, limit, 40)
            result.copy(
                products = result.products.map { it.copy(title = "generation $generation") }
            )
        }
        val snapshot = repository.products().cachedIn(backgroundScope).asSnapshot { refresh() }
        assertEquals(2, generation)
        assertTrue(snapshot.isNotEmpty())
        assertTrue(snapshot.all { it.title == "generation 2" })
    }

    @Test
    fun failedRefreshKeepsPreviouslyPresentedProducts() = runTest {
        var calls = 0
        val repository = PaginationRepository { offset, limit ->
            calls++
            if (calls > 1) throw IOException("refresh failed")
            products(offset, limit, 40)
        }
        val snapshot =
            repository.products().cachedIn(backgroundScope).asSnapshot(
                onError = { ErrorRecovery.RETURN_CURRENT_SNAPSHOT }
            ) {
                refresh()
            }
        assertEquals(2, calls)
        assertEquals((1..40).toList(), snapshot.map { it.id })
    }

    @Test
    fun longFeedDropsDistantPagesAndCanLoadThemAgain() = runTest {
        val repository = PaginationRepository { offset, limit -> products(offset, limit, 300) }
        val presenter =
            object : PagingDataPresenter<Product>(StandardTestDispatcher(testScheduler)) {
                override suspend fun presentPagingDataEvent(event: PagingDataEvent<Product>) = Unit
            }
        backgroundScope.launch { repository.products().collectLatest { presenter.collectFrom(it) } }
        runCurrent()
        // Use actual viewport hints. SnapshotLoader.scrollTo keeps an absolute index that
        // becomes invalid when placeholders are disabled and earlier pages are dropped.
        repeat(20) {
            presenter[presenter.size - 1]
            runCurrent()
        }
        val end = presenter.snapshot().items
        assertTrue(end.size <= 120)
        assertTrue(end.first().id > 1)
        assertEquals(300, end.last().id)
        repeat(20) {
            presenter[0]
            runCurrent()
        }
        val beginning = presenter.snapshot().items
        assertEquals(1, beginning.first().id)
        assertEquals(beginning.map { it.id }.distinct(), beginning.map { it.id })
    }

    @Test
    fun refreshCancelsObsoleteAppendAndPresentsOnlyNewGeneration() = runTest {
        var generation = 0
        var appendCancelled = false
        val appendStarted = CompletableDeferred<Unit>()
        val repository = PaginationRepository { offset, limit ->
            if (offset > 0) {
                appendStarted.complete(Unit)
                try {
                    awaitCancellation()
                } finally {
                    appendCancelled = true
                }
            }
            generation++
            val page = products(offset, limit, 80)
            page.copy(products = page.products.map { it.copy(title = "generation $generation") })
        }
        val presenter =
            object : PagingDataPresenter<Product>(StandardTestDispatcher(testScheduler)) {
                override suspend fun presentPagingDataEvent(event: PagingDataEvent<Product>) = Unit
            }
        backgroundScope.launch { repository.products().collectLatest { presenter.collectFrom(it) } }
        runCurrent()
        presenter[presenter.size - 1]
        runCurrent()
        assertTrue(appendStarted.isCompleted)
        presenter.refresh()
        runCurrent()
        assertTrue(appendCancelled)
        assertEquals(2, generation)
        assertEquals(40, presenter.size)
        assertTrue(presenter.snapshot().items.all { it.title == "generation 2" })
    }
}
