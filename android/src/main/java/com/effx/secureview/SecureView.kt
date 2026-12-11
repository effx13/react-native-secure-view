package com.effx.secureview

import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.views.view.ReactViewGroup

/** Secures the hosting windows for as long as the view is attached and [isSecureEnabled]. */
class SecureView(private val reactContext: ThemedReactContext) : ReactViewGroup(reactContext) {
  // `isAttachedToWindow` is still true during `onDetachedFromWindow`, so it cannot be used here.
  private var isAttached = false
  private var securedWindows = emptySet<Any>()

  var isSecureEnabled: Boolean = true
    set(value) {
      field = value
      updateWindows()
    }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    isAttached = true
    updateWindows()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    isAttached = false
    updateWindows()
  }

  private fun updateWindows() {
    val shouldSecure = isAttached && isSecureEnabled
    if (shouldSecure == securedWindows.isNotEmpty()) return

    if (shouldSecure) {
      val activityWindow = reactContext.getCurrentActivity()?.window
      // A `Modal` has a window of its own, on top of the one of the activity.
      val dialogRoot = rootView.takeIf { it !== activityWindow?.decorView }
      securedWindows = setOfNotNull(activityWindow, dialogRoot)
      securedWindows.forEach(SecureWindows::acquire)
    } else {
      securedWindows.forEach(SecureWindows::release)
      securedWindows = emptySet()
    }
  }
}
