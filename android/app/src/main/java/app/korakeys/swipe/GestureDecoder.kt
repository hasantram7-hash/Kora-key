package app.korakeys.swipe

data class TouchSample(
    val x: Float,
    val y: Float,
    val timestampMs: Long,
)

/**
 * Isolated optional contract for offline gesture/swipe typing.
 * Keep implementations permissive-licensed (e.g., MIT OpenSwipe or Apache 2.0 Slide)
 * and fully on-device with zero network transmission.
 */
interface GestureDecoder {
    fun decode(samples: List<TouchSample>, languageTag: String): List<String>
    fun cancel()
}

class DisabledGestureDecoder : GestureDecoder {
    override fun decode(samples: List<TouchSample>, languageTag: String): List<String> = emptyList()
    override fun cancel() = Unit
}
