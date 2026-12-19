package handbook.android.assignments.musicplayer.domain

data class Track(val id: String, val title: String, val uri: String)

data class PlayerState(
    val track: Track? = null,
    val playing: Boolean = false,
    val position: Long = 0,
    val duration: Long? = null,
    val error: String? = null,
)

/** Actual MediaController is the authority; this is a UI projection. */
fun playerState(
    track: Track?,
    playing: Boolean,
    position: Long,
    duration: Long?,
    error: String? = null,
): PlayerState {
    val validDuration = duration?.takeIf { it >= 0 }
    return PlayerState(
        track,
        playing,
        position.coerceIn(0, validDuration ?: Long.MAX_VALUE),
        validDuration,
        error,
    )
}
