package io.github.codeg0blin.gamepadtester

import android.view.InputDevice

fun getConnectedGamepads(): List<InputDevice> =
    InputDevice.getDeviceIds().toList()
        .mapNotNull { InputDevice.getDevice(it) }
        .filter { device ->
            val s = device.sources
            (s and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (s and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        }
