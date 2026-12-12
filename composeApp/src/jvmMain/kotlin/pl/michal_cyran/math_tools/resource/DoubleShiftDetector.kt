package pl.michal_cyran.math_tools.resource

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

/**
 * Detects a "double Shift tap" like Android Studio's Search Everywhere.
 *
 * A tap counts only if no other key was pressed while Shift was held
 * (so Shift+A, Shift+Arrow, etc. never count), and two clean taps must
 * happen within [thresholdMs].
 *
 * Never consumes events, so normal typing is unaffected.
 */
class DoubleShiftDetector(
    private val thresholdMs: Long = 400,
    private val onDoubleShift: () -> Unit,
) {
    private var isShiftDown = false
    private var otherKeyDuringHold = false
    private var lastCleanTapAtMs = 0L

    fun onKeyEvent(event: KeyEvent): Boolean {
        val isShift = event.key == Key.ShiftLeft || event.key == Key.ShiftRight

        when (event.type) {
            KeyEventType.KeyDown -> {
                if (isShift) {
                    // Ignore auto-repeat KeyDowns while the key is held
                    if (!isShiftDown) {
                        isShiftDown = true
                        otherKeyDuringHold = false
                    }
                } else {
                    otherKeyDuringHold = true
                    lastCleanTapAtMs = 0L
                }
            }

            KeyEventType.KeyUp -> {
                if (isShift && isShiftDown) {
                    isShiftDown = false
                    if (otherKeyDuringHold) {
                        lastCleanTapAtMs = 0L
                    } else {
                        val now = System.nanoTime() / 1_000_000
                        if (lastCleanTapAtMs != 0L && now - lastCleanTapAtMs <= thresholdMs) {
                            lastCleanTapAtMs = 0L
                            onDoubleShift()
                        } else {
                            lastCleanTapAtMs = now
                        }
                    }
                }
            }

            else -> Unit
        }
        return false
    }
}
