package com.effx.secureview

import android.view.View
import com.facebook.react.bridge.UiThreadUtil
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.views.view.ReactViewGroup
import com.facebook.react.views.view.ReactViewManager

// Only `ReactViewManager` handles styles like `borderWidth` and `overflow`. The delegate Codegen
// generates doesn't know about them, so the props are set through the annotations instead.
@ReactModule(name = SecureViewManager.NAME)
class SecureViewManager : ReactViewManager() {
  override fun getName(): String = NAME

  override fun createViewInstance(context: ThemedReactContext): SecureView = SecureView(context)

  @ReactProp(name = "enable", defaultBoolean = true)
  fun setEnable(view: SecureView, value: Boolean) {
    view.isSecureEnabled = value
  }

  // The surface is a child as well, always the last one, which React must not see.
  override fun getChildCount(parent: ReactViewGroup): Int =
    (parent as SecureView).reactChildCount

  override fun getChildAt(parent: ReactViewGroup, index: Int): View? =
    if (index < getChildCount(parent)) super.getChildAt(parent, index) else null

  override fun removeAllViews(parent: ReactViewGroup) {
    UiThreadUtil.assertOnUiThread()
    for (index in getChildCount(parent) - 1 downTo 0) removeViewAt(parent, index)
  }

  // It would remove the surface too.
  override fun setRemoveClippedSubviews(view: ReactViewGroup, removeClippedSubviews: Boolean) = Unit

  companion object {
    const val NAME = "SecureView"
  }
}
