package com.effx.secureview

import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewGroupManager
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.SecureViewManagerDelegate
import com.facebook.react.viewmanagers.SecureViewManagerInterface

@ReactModule(name = SecureViewManager.NAME)
class SecureViewManager : ViewGroupManager<SecureView>(), SecureViewManagerInterface<SecureView> {
  private val delegate: ViewManagerDelegate<SecureView> = SecureViewManagerDelegate(this)

  override fun getDelegate(): ViewManagerDelegate<SecureView> = delegate

  override fun getName(): String = NAME

  override fun createViewInstance(context: ThemedReactContext): SecureView = SecureView(context)

  @ReactProp(name = "enable", defaultBoolean = true)
  override fun setEnable(view: SecureView, value: Boolean) {
    view.isSecureEnabled = value
  }

  companion object {
    const val NAME = "SecureView"
  }
}
