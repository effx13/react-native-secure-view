package com.effx.secureview

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import android.os.Build
import android.view.SurfaceView
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.webkit.WebView
import androidx.annotation.ChecksSdkIntAtLeast
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.views.view.ReactViewGroup

/**
 * Hides its children from screenshots and screen recordings.
 *
 * The children stay in the view hierarchy, so layout, touches, focus and accessibility work as
 * usual, but they are drawn into a secure surface instead of the window. Whatever can't be drawn
 * there makes the whole window secure.
 */
class SecureView(private val reactContext: ThemedReactContext) :
  ReactViewGroup(reactContext), ViewTreeObserver.OnPreDrawListener {
  private enum class Protection { NONE, SURFACE, WINDOW }

  private var protection = Protection.NONE
  private var isAttached = false
  private var securedWindows = emptySet<Any>()
  private var surface: SecureSurfaceView? = null
  private var observer: ViewTreeObserver? = null
  private var isDrawingSurface = false
  private var isWaitingForWindow = false
  private val visibleRect = Rect()
  private val matrixValues = FloatArray(9)

  var isSecureEnabled: Boolean = true
    set(value) {
      field = value
      updateProtection()
    }

  /** The number of children React knows about. */
  internal val reactChildCount: Int
    get() = if (surface == null) childCount else childCount - 1

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    isAttached = true
    observer = viewTreeObserver.also { it.addOnPreDrawListener(this) }
    updateProtection()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    isAttached = false
    (observer?.takeIf { it.isAlive } ?: viewTreeObserver).removeOnPreDrawListener(this)
    observer = null
    releaseWindows()
    // Adding the surface again would be unsafe here, but it stays secure while it is kept.
    if (protection == Protection.WINDOW) protection = Protection.NONE
  }

  override fun onPreDraw(): Boolean {
    updateProtection()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      surface?.let {
        layoutSurface(it)
        if (it.getGlobalVisibleRect(visibleRect)) it.render()
      }
    }
    return true
  }

  override fun drawChild(canvas: Canvas, child: View, drawingTime: Long): Boolean {
    val isSkipped = when (protection) {
      Protection.NONE -> false
      Protection.SURFACE -> (child === surface) == isDrawingSurface
      Protection.WINDOW -> isWaitingForWindow
    }
    if (isSkipped) return false
    if (child !== surface) return super.drawChild(canvas, child, drawingTime)

    // Before Android 12 a `SurfaceView` clears everything it isn't clipped from, and React Native
    // doesn't clip children.
    val save = canvas.save()
    canvas.clipRect(child.left, child.top, child.right, child.bottom)
    val result = super.drawChild(canvas, child, drawingTime)
    canvas.restoreToCount(save)
    return result
  }

  internal fun drawOnSurface(canvas: Canvas) {
    isDrawingSurface = true
    try {
      draw(canvas)
    } finally {
      isDrawingSurface = false
    }
  }

  private fun updateProtection() {
    if (!isAttached) return
    val next = when {
      !isSecureEnabled || isInsideSecureView() -> Protection.NONE
      canUseSurface() -> Protection.SURFACE
      else -> Protection.WINDOW
    }
    if (next == protection) return
    val previous = protection
    protection = next

    if (next == Protection.WINDOW) acquireWindows() else releaseWindows()
    if (next == Protection.SURFACE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      surface = surface ?: SecureSurfaceView(this).also(::addView)
    } else {
      surface?.let {
        surface = null
        removeView(it)
      }
    }

    // The children must not reach the window before it has become secure.
    isWaitingForWindow = next == Protection.WINDOW && previous == Protection.SURFACE
    if (isWaitingForWindow) {
      postDelayed({
        isWaitingForWindow = false
        invalidate()
      }, WINDOW_DELAY_MS)
    }
    invalidate()
  }

  private fun acquireWindows() {
    if (securedWindows.isNotEmpty()) return
    val activityWindow = reactContext.getCurrentActivity()?.window
    // A `Modal` has a window of its own, on top of the one of the activity.
    val dialogRoot = rootView.takeIf { it !== activityWindow?.decorView }
    securedWindows = setOfNotNull(activityWindow, dialogRoot)
    securedWindows.forEach(SecureWindows::acquire)
  }

  private fun releaseWindows() {
    securedWindows.forEach(SecureWindows::release)
    securedWindows = emptySet()
  }

  private fun layoutSurface(surface: SecureSurfaceView) {
    val bounds = surfaceBounds()
    if (
      surface.left == bounds.left && surface.top == bounds.top &&
        surface.right == bounds.right && surface.bottom == bounds.bottom
    ) {
      return
    }
    surface.measure(
      MeasureSpec.makeMeasureSpec(bounds.width(), MeasureSpec.EXACTLY),
      MeasureSpec.makeMeasureSpec(bounds.height(), MeasureSpec.EXACTLY),
    )
    surface.layout(bounds.left, bounds.top, bounds.right, bounds.bottom)
  }

  /** The area the children are drawn in, which is larger than this view when they overflow it. */
  private fun surfaceBounds(): Rect {
    val bounds = Rect(0, 0, width, height)
    if (overflow == null || overflow == "visible") {
      val inset = overflowInset
      bounds.union(inset.left, inset.top, width - inset.right, height - inset.bottom)
    }
    return bounds
  }

  private fun isInsideSecureView(): Boolean =
    generateSequence(parent) { it.parent }.any { it is SecureView && it.isSecureEnabled }

  @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.Q)
  private fun canUseSurface(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !isHardwareAccelerated) return false
    val bounds = surfaceBounds()
    if (bounds.width() > MAX_SURFACE_SIZE || bounds.height() > MAX_SURFACE_SIZE) return false
    return !hasOwnRenderer(this) && !isRotated() && !isTooOldForOpacity()
  }

  /** Views which put their content on a surface of their own, or only work in the window. */
  private fun hasOwnRenderer(view: View): Boolean = when (view) {
    is SecureSurfaceView -> false
    is SurfaceView, is TextureView, is WebView -> true
    is ViewGroup -> (0 until view.childCount).any { hasOwnRenderer(view.getChildAt(it)) }
    else -> false
  }

  /** A surface can be moved and scaled along with its view, but nothing else. */
  private fun isRotated(): Boolean =
    generateSequence<Any>(this) { (it as? View)?.parent }.any {
      it is View && !it.matrix.isIdentity && it.matrix.run {
        getValues(matrixValues)
        matrixValues[Matrix.MSKEW_X] != 0f || matrixValues[Matrix.MSKEW_Y] != 0f ||
          matrixValues[Matrix.MPERSP_0] != 0f || matrixValues[Matrix.MPERSP_1] != 0f ||
          matrixValues[Matrix.MSCALE_X] < 0f || matrixValues[Matrix.MSCALE_Y] < 0f
      }
    }

  /** Before Android 14 a surface doesn't reliably take on the opacity of its ancestors. */
  private fun isTooOldForOpacity(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
      generateSequence<Any>(this) { (it as? View)?.parent }.any { it is View && it.alpha < 1f }

  private companion object {
    const val MAX_SURFACE_SIZE = 4096
    const val WINDOW_DELAY_MS = 100L
  }
}
