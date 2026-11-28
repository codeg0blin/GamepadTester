package io.github.codeg0blin.gamepadtester

import android.os.Build
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private fun sourceNames(s: Int): String {
    val names = mutableListOf<String>()
    if ((s and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD) names += "Gamepad"
    if ((s and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) names += "Joystick"
    if ((s and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD) names += "D-pad"
    if ((s and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD) names += "Keyboard"
    return names.joinToString(", ").ifEmpty { "none" }
}

@Composable
fun InfoPanel(deviceId: Int) {
    val device = if (deviceId >= 0) InputDevice.getDevice(deviceId) else null
    val line = MaterialTheme.colorScheme.outline
    val on = MaterialTheme.colorScheme.primary
    var infoOpen by rememberSaveable { mutableStateOf(true) }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 8.dp)) {
        if (device == null) {
            Text("Connect a controller and press any button.")
            return@Column
        }

        Text(
            (if (infoOpen) "▾ " else "▸ ") + "Info",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth().clickable { infoOpen = !infoOpen }.padding(vertical = 8.dp)
        )
        if (infoOpen) {
            Column(Modifier.padding(start = 16.dp)) {
                Text("Name: ${device.name}")
                Text("Vendor ID: 0x%04X".format(device.vendorId))
                Text("Product ID: 0x%04X".format(device.productId))
                Text("Device ID: ${device.id}")
                Text("Sources: ${sourceNames(device.sources)}")
                Text("Axes: " + device.motionRanges
                    .joinToString(", ") { MotionEvent.axisToString(it.axis).removePrefix("AXIS_") }
                    .ifEmpty { "none" })
            }
        }

        val level: Float? = if (Build.VERSION.SDK_INT >= 31) {
            val bat = device.batteryState
            if (bat.isPresent && !bat.capacity.isNaN()) bat.capacity else null
        } else null
        val note = if (Build.VERSION.SDK_INT >= 31) "Not reported" else "Needs Android 12+"
        val filled = when {
            level == null -> 0
            level >= 0.67f -> 3
            level >= 0.34f -> 2
            level > 0f -> 1
            else -> 0
        }

        Spacer(Modifier.height(16.dp))
        Text("Battery", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(width = 44.dp, height = 22.dp)) {
                val bodyW = size.width * 0.92f
                drawRoundRect(line, Offset.Zero, Size(bodyW, size.height), CornerRadius(6f), style = Stroke(3f))
                drawRect(line, Offset(bodyW, size.height * 0.3f), Size(size.width - bodyW, size.height * 0.4f))
                val pad = 6f
                val barW = (bodyW - pad * 4) / 3
                for (i in 0..2) {
                    drawRect(
                        if (i < filled) on else line.copy(alpha = 0.25f),
                        Offset(pad + i * (barW + pad), pad),
                        Size(barW, size.height - pad * 2)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(if (level != null) "${(level * 100).toInt()}%" else note)
        }
    }
}
