package com.effx.secureview

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.FLAG_SECURE
import java.util.WeakHashMap

/**
 * Reference-counts `FLAG_SECURE` per window, so that unmounting one secure view does not expose
 * another one that is still on screen. Must be used from the UI thread.
 *
 * A window is either the `Window` of an activity, or the root view of a dialog, as there is no
 * public API to get the `Window` of a dialog from a view inside of it. The root view of an activity
 * is not enough, because the attributes of its `Window` replace those of the view at times.
 */
internal object SecureWindows {
  private class Entry(val wasAlreadySecure: Boolean) {
    var count = 0
  }

  private val entries = WeakHashMap<Any, Entry>()
  private val handler = Handler(Looper.getMainLooper())

  fun acquire(window: Any) {
    val entry = entries.getOrPut(window) { Entry(isSecure(window)) }
    entry.count++
    setSecure(window, true)
  }

  fun release(window: Any) {
    val entry = entries[window] ?: return
    entry.count--

    // A dialog may be in the middle of being removed, when it must not be updated anymore.
    handler.post {
      if (entry.count > 0 || !entries.remove(window, entry)) return@post

      // Leave the flag alone when the app itself had already secured the window.
      if (!entry.wasAlreadySecure) {
        setSecure(window, false)
      }
    }
  }

  private fun attributesOf(window: Any): WindowManager.LayoutParams? =
    when (window) {
      is Window -> window.attributes
      is View -> window.layoutParams as? WindowManager.LayoutParams
      else -> null
    }

  private fun isSecure(window: Any): Boolean =
    ((attributesOf(window)?.flags ?: 0) and FLAG_SECURE) != 0

  private fun setSecure(window: Any, secure: Boolean) {
    val flags = if (secure) FLAG_SECURE else 0

    if (window is Window) {
      window.setFlags(flags, FLAG_SECURE)
    } else if (window is View && window.isAttachedToWindow) {
      val attributes = attributesOf(window) ?: return
      attributes.flags = (attributes.flags and FLAG_SECURE.inv()) or flags
      val windowManager = window.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
      windowManager.updateViewLayout(window, attributes)
    }
  }
}
