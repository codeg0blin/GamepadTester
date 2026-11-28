package io.github.codeg0blin.gamepadtester

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.codeg0blin.gamepadtester.ui.theme.GamepadTesterTheme

class MainActivity : ComponentActivity() {

    val inputState = InputState()

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val src = event.source
        val isPad = (src and android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD ||
            (src and android.view.InputDevice.SOURCE_JOYSTICK) == android.view.InputDevice.SOURCE_JOYSTICK
        if (isPad) {
            inputState.deviceName.value = event.device?.name ?: "Unknown"
            inputState.deviceId.value = event.deviceId
            when (event.action) {
                android.view.KeyEvent.ACTION_DOWN -> {
                    inputState.pressedKeys[event.keyCode] = true
                    inputState.lastKey.value = "${android.view.KeyEvent.keyCodeToString(event.keyCode)} (${event.keyCode})"
                }
                android.view.KeyEvent.ACTION_UP -> inputState.pressedKeys[event.keyCode] = false
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: android.view.MotionEvent): Boolean {
        if ((event.source and android.view.InputDevice.SOURCE_JOYSTICK) == android.view.InputDevice.SOURCE_JOYSTICK &&
            event.action == android.view.MotionEvent.ACTION_MOVE) {
            inputState.deviceName.value = event.device?.name ?: "Unknown"
            inputState.deviceId.value = event.deviceId
            val axes = listOf(
                android.view.MotionEvent.AXIS_X, android.view.MotionEvent.AXIS_Y,
                android.view.MotionEvent.AXIS_Z, android.view.MotionEvent.AXIS_RZ,
                android.view.MotionEvent.AXIS_LTRIGGER, android.view.MotionEvent.AXIS_RTRIGGER,
                android.view.MotionEvent.AXIS_BRAKE, android.view.MotionEvent.AXIS_GAS,
                android.view.MotionEvent.AXIS_HAT_X, android.view.MotionEvent.AXIS_HAT_Y
            )
            for (a in axes) {
                val v = event.getAxisValue(a)
                if (v != inputState.axis(a) && a !in listOf(
                        android.view.MotionEvent.AXIS_X, android.view.MotionEvent.AXIS_Y,
                        android.view.MotionEvent.AXIS_Z, android.view.MotionEvent.AXIS_RZ)) {
                    inputState.lastAxis.value = "${android.view.MotionEvent.axisToString(a)} = $v"
                }
                inputState.axes[a] = v
            }
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamepadTesterTheme {
                GamepadScreen(inputState)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GamepadTesterTheme {
        Greeting("Android")
    }
}