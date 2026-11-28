package io.github.codeg0blin.gamepadtester

import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer

@Composable
fun GamepadScreen(state: InputState) {
    val off = MaterialTheme.colorScheme.surfaceVariant
    val line = MaterialTheme.colorScheme.outline
    val on = MaterialTheme.colorScheme.primary
    val measurer = rememberTextMeasurer()
    val textColor = MaterialTheme.colorScheme.onSurface

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.systemBarsPadding().padding(16.dp)) {
            Text(state.deviceName.value, style = MaterialTheme.typography.titleMedium)
            Text("Last button: " + state.lastKey.value, minLines = 2, maxLines = 2)
            Text("Last axis: " + state.lastAxis.value, minLines = 2, maxLines = 2)
            Text("Left stick: %.2f, %.2f".format(state.axis(MotionEvent.AXIS_X), state.axis(MotionEvent.AXIS_Y)))
            Text("Right stick: %.2f, %.2f".format(state.axis(MotionEvent.AXIS_Z), state.axis(MotionEvent.AXIS_RZ)))
            Spacer(Modifier.height(16.dp))
            Canvas(Modifier.fillMaxWidth().aspectRatio(1.6f)) {
                val w = size.width
                val h = size.height

                fun circle(c: Offset, r: Float, active: Boolean) {
                    drawCircle(if (active) on else off, r, c)
                    drawCircle(line, r, c, style = Stroke(3f))
                }
                fun box(tl: Offset, sz: Size, active: Boolean) {
                    drawRoundRect(if (active) on else off, tl, sz, CornerRadius(8f))
                    drawRoundRect(line, tl, sz, CornerRadius(8f), style = Stroke(3f))
                }

                // Body
                drawRoundRect(off, Offset(0.05f * w, 0.2f * h), Size(0.9f * w, 0.65f * h), CornerRadius(0.2f * h))
                drawRoundRect(line, Offset(0.05f * w, 0.2f * h), Size(0.9f * w, 0.65f * h), CornerRadius(0.2f * h), style = Stroke(3f))

                // Triggers (fill level follows pressure)
                val lt = maxOf(state.axis(MotionEvent.AXIS_LTRIGGER), state.axis(MotionEvent.AXIS_BRAKE))
                val rt = maxOf(state.axis(MotionEvent.AXIS_RTRIGGER), state.axis(MotionEvent.AXIS_GAS))
                box(Offset(0.12f * w, 0f), Size(0.2f * w, 0.06f * h), false)
                box(Offset(0.68f * w, 0f), Size(0.2f * w, 0.06f * h), false)
                drawRect(on, Offset(0.12f * w, 0f), Size(0.2f * w * lt, 0.06f * h))
                drawRect(on, Offset(0.68f * w, 0f), Size(0.2f * w * rt, 0.06f * h))

                // Bumpers
                box(Offset(0.12f * w, 0.09f * h), Size(0.2f * w, 0.07f * h), state.isPressed(KeyEvent.KEYCODE_BUTTON_L1))
                box(Offset(0.68f * w, 0.09f * h), Size(0.2f * w, 0.07f * h), state.isPressed(KeyEvent.KEYCODE_BUTTON_R1))

                // Face buttons
                val fc = Offset(0.824f * w, 0.399f * h)
                val d = 0.06f * w
                val r = 0.035f * w
                circle(fc + Offset(0f, d), r, state.isPressed(KeyEvent.KEYCODE_BUTTON_A))
                circle(fc + Offset(d, 0f), r, state.isPressed(KeyEvent.KEYCODE_BUTTON_B))
                circle(fc + Offset(-d, 0f), r, state.isPressed(KeyEvent.KEYCODE_BUTTON_X))
                circle(fc + Offset(0f, -d), r, state.isPressed(KeyEvent.KEYCODE_BUTTON_Y))

                // Centre buttons
                circle(Offset(0.405f * w, 0.375f * h), 0.02f * w, state.isPressed(KeyEvent.KEYCODE_BUTTON_SELECT))
                circle(Offset(0.595f * w, 0.375f * h), 0.02f * w, state.isPressed(KeyEvent.KEYCODE_BUTTON_START))
                circle(Offset(0.5f * w, 0.255f * h), 0.025f * w, state.isPressed(KeyEvent.KEYCODE_BUTTON_MODE))

                // D-pad (key events or hat axes)
                val dc = Offset(0.338f * w, 0.639f * h)
                val arm = 0.035f * w
                val hx = state.axis(MotionEvent.AXIS_HAT_X)
                val hy = state.axis(MotionEvent.AXIS_HAT_Y)
                box(dc + Offset(-arm / 2, -arm * 1.6f), Size(arm, arm * 1.1f), state.isPressed(KeyEvent.KEYCODE_DPAD_UP) || hy < -0.5f)
                box(dc + Offset(-arm / 2, arm * 0.5f), Size(arm, arm * 1.1f), state.isPressed(KeyEvent.KEYCODE_DPAD_DOWN) || hy > 0.5f)
                box(dc + Offset(-arm * 1.6f, -arm / 2), Size(arm * 1.1f, arm), state.isPressed(KeyEvent.KEYCODE_DPAD_LEFT) || hx < -0.5f)
                box(dc + Offset(arm * 0.5f, -arm / 2), Size(arm * 1.1f, arm), state.isPressed(KeyEvent.KEYCODE_DPAD_RIGHT) || hx > 0.5f)

                // Sticks
                val sr = 0.07f * w
                val lc = Offset(0.176f * w, 0.375f * h)
                val rc = Offset(0.662f * w, 0.639f * h)
                drawCircle(line, sr, lc, style = Stroke(3f))
                drawCircle(line, sr, rc, style = Stroke(3f))
                circle(
                    lc + Offset(state.axis(MotionEvent.AXIS_X), state.axis(MotionEvent.AXIS_Y)) * (sr * 0.6f),
                    sr * 0.6f, state.isPressed(KeyEvent.KEYCODE_BUTTON_THUMBL)
                )
                circle(
                    rc + Offset(state.axis(MotionEvent.AXIS_Z), state.axis(MotionEvent.AXIS_RZ)) * (sr * 0.6f),
                    sr * 0.6f, state.isPressed(KeyEvent.KEYCODE_BUTTON_THUMBR)
                )

                // Labels
                fun label(t: String, c: Offset) {
                    val r = measurer.measure(t, TextStyle(fontSize = 12.sp, color = textColor))
                    drawText(r, topLeft = c - Offset(r.size.width / 2f, r.size.height / 2f))
                }
                label("A", fc + Offset(0f, d))
                label("B", fc + Offset(d, 0f))
                label("X", fc + Offset(-d, 0f))
                label("Y", fc + Offset(0f, -d))
                label("L1", Offset(0.22f * w, 0.125f * h))
                label("R1", Offset(0.78f * w, 0.125f * h))
                label("L2", Offset(0.22f * w, 0.03f * h))
                label("R2", Offset(0.78f * w, 0.03f * h))
                label("${(lt * 100).toInt()}%", Offset(0.065f * w, 0.03f * h))
                label("${(rt * 100).toInt()}%", Offset(0.935f * w, 0.03f * h))
                label("L3", lc)
                label("R3", rc)
                label("Select", Offset(0.405f * w, 0.44f * h))
                label("Start", Offset(0.595f * w, 0.44f * h))
                label("Mode", Offset(0.5f * w, 0.33f * h))
            }
            InfoPanel(state.deviceId.value)
        }
    }
}
