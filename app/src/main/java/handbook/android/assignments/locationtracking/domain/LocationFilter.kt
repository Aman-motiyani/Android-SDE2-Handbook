package handbook.android.assignments.locationtracking.domain

import kotlinx.coroutines.flow.*

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val elapsedMillis: Long,
    val accuracyMeters: Float,
)

/** Upstream owns permission checks and unregisters its listener when collection ends. */
fun filteredLocations(source: Flow<LocationPoint>, maxAccuracy: Float = 50f): Flow<LocationPoint> =
    source
        .filter {
            it.latitude in -90.0..90.0 &&
                it.longitude in -180.0..180.0 &&
                it.accuracyMeters in 0f..maxAccuracy
        }
        .distinctUntilChangedBy { it.elapsedMillis }
