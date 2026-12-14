// Copyright (c) Tailscale Light contributors
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.light

import android.app.Activity
import android.provider.Settings
import android.view.KeyEvent

/** Tailscale Light adjustments for the Light Phone III. */
object LightPhone {
  /**
   * The main screen hides the list of other devices on the tailnet: the Light Phone can't use
   * them, so the screen keeps only the on/off switch, exit node and settings.
   */
  const val SHOW_PEER_LIST = false

  // Light's scroll wheel keycodes, mapped in LightOS's Generic.kl.
  private const val KEYCODE_WHEEL_CCW = 317
  private const val KEYCODE_WHEEL_CW = 318

  // System brightness runs from 0 to 255; a short spin of the wheel sends 20 to 40 events.
  private const val STEP = 6
  private const val MIN_BRIGHTNESS = 1
  private const val MAX_BRIGHTNESS = 255

  /**
   * LightOS turns the scroll wheel into brightness changes, but only while its own screens or a
   * Light SDK tool are in front. This app is a plain Android app, so the wheel would do nothing
   * here. Turning it changes the system brightness when the app may write system settings, and
   * otherwise only this window's brightness. Returns true when the key was handled.
   */
  fun handleWheel(activity: Activity, event: KeyEvent): Boolean {
    val direction =
        when (event.keyCode) {
          // Tested on a Light Phone III: counterclockwise brightens, matching LightOS.
          KEYCODE_WHEEL_CCW -> 1
          KEYCODE_WHEEL_CW -> -1
          else -> return false
        }
    // Consume key-up too, so nothing else reacts to the same turn.
    if (event.action != KeyEvent.ACTION_DOWN) return true

    val resolver = activity.contentResolver
    val current =
        try {
          Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (e: Settings.SettingNotFoundException) {
          MAX_BRIGHTNESS / 2
        }
    val next =
        (current + direction * STEP * maxOf(1, event.repeatCount + 1))
            .coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)

    if (Settings.System.canWrite(activity)) {
      Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, next)
      // Drop any window override so the system value shows right away.
      setWindowBrightness(activity, android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
    } else {
      val window = activity.window.attributes.screenBrightness
      val base =
          if (window >= 0f) window
          else current.toFloat() / MAX_BRIGHTNESS
      val stepped =
          (base + direction * STEP.toFloat() / MAX_BRIGHTNESS)
              .coerceIn(MIN_BRIGHTNESS.toFloat() / MAX_BRIGHTNESS, 1f)
      setWindowBrightness(activity, stepped)
    }
    return true
  }

  private fun setWindowBrightness(activity: Activity, value: Float) {
    val params = activity.window.attributes
    params.screenBrightness = value
    activity.window.attributes = params
  }
}
