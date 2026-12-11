package com.effx.secureview

import android.view.Window
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.views.view.ReactViewGroup

/** Secures the hosting window for as long as the view is attached and [isSecureEnabled]. */
class SecureView(private val reactContext: ThemedReactContext) : ReactViewGroup(reactContext) {
  // `isAttachedToWindow` is still true during `onDetachedFromWindow`, so it cannot be used here.
  private var isAttached = false
  private var securedWindow: Window? = null

  var isSecureEnabled: Boolean = true
    set(value) {
      field = value
      updateWindow()
    }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    isAttached = true
    updateWindow()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    isAttached = false
    updateWindow()
  }

  private fun updateWindow() {
    val shouldSecure = isAttached && isSecureEnabled
    if (shouldSecure == (securedWindow != null)) return

    if (shouldSecure) {
      securedWindow = reactContext.getCurrentActivity()?.window?.also(SecureWindows::acquire)
    } else {
      securedWindow?.let(SecureWindows::release)
      securedWindow = null
    }
  }
}
