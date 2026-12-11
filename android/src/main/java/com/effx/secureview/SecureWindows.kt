package com.effx.secureview

import android.view.Window
import android.view.WindowManager.LayoutParams.FLAG_SECURE
import java.util.WeakHashMap

/**
 * Reference-counts `FLAG_SECURE` per window, so that unmounting one secure view does not expose
 * another one that is still on screen. Must be used from the UI thread.
 */
internal object SecureWindows {
  private class Entry(val wasAlreadySecure: Boolean) {
    var count = 0
  }

  private val entries = WeakHashMap<Window, Entry>()

  fun acquire(window: Window) {
    val entry =
      entries.getOrPut(window) { Entry((window.attributes.flags and FLAG_SECURE) != 0) }
    entry.count++
    window.addFlags(FLAG_SECURE)
  }

  fun release(window: Window) {
    val entry = entries[window] ?: return
    entry.count--
    if (entry.count > 0) return

    entries.remove(window)
    // Leave the flag alone when the app itself had already secured the window.
    if (!entry.wasAlreadySecure) {
      window.clearFlags(FLAG_SECURE)
    }
  }
}
