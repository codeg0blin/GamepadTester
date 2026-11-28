package io.github.codeg0blin.gamepadtester

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf

class InputState {
    val pressedKeys = mutableStateMapOf<Int, Boolean>()
    val axes = mutableStateMapOf<Int, Float>()
    val deviceName = mutableStateOf("No controller input yet")
    val deviceId = mutableStateOf(-1)
    val lastKey = mutableStateOf("none yet")
    val lastAxis = mutableStateOf("none yet")

    fun isPressed(keyCode: Int) = pressedKeys[keyCode] == true
    fun axis(axis: Int) = axes[axis] ?: 0f
}
