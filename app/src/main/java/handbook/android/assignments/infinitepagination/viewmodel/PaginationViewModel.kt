package handbook.android.assignments.infinitepagination.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import handbook.android.assignments.infinitepagination.data.PaginationRepository

class PaginationViewModel(repository: PaginationRepository) : ViewModel() {
    val products = repository.products().cachedIn(viewModelScope)
}
