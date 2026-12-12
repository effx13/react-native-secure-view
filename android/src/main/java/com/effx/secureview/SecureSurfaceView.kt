package com.effx.secureview

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.HardwareRenderer
import android.graphics.Matrix
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RenderNode
import android.os.Build
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.EditText
import androidx.annotation.RequiresApi

/** The surface a [SecureView] draws its children into. The system leaves it out of captures. */
@RequiresApi(Build.VERSION_CODES.Q)
@SuppressLint("ViewConstructor")
internal class SecureSurfaceView(private val secureView: SecureView) :
  SurfaceView(secureView.context), SurfaceHolder.Callback2 {
  private val node = RenderNode("SecureView")
  private var renderer: HardwareRenderer? = null
  private val toLocal = Matrix()
  private val toGlobal = Matrix()
  private val clip = Rect()

  init {
    setSecure(true)
    holder.setFormat(PixelFormat.OPAQUE)
    holder.addCallback(this)
    // React Native must not take it for the target of a touch.
    isEnabled = false
    importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
  }

  override fun surfaceCreated(holder: SurfaceHolder) {
    val metrics = resources.displayMetrics
    renderer = HardwareRenderer().apply {
      setName("SecureView")
      setContentRoot(node)
      setOpaque(true)
      setLightSourceGeometry(
        metrics.widthPixels / 2f,
        0f,
        LIGHT_Z * metrics.density,
        LIGHT_RADIUS * metrics.density,
      )
      setLightSourceAlpha(AMBIENT_SHADOW_ALPHA, SPOT_SHADOW_ALPHA)
      setSurface(holder.surface)
    }
  }

  override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) =
    render()

  override fun surfaceRedrawNeeded(holder: SurfaceHolder) = render()

  override fun surfaceDestroyed(holder: SurfaceHolder) {
    renderer?.destroy()
    renderer = null
  }

  fun render() {
    val renderer = renderer ?: return
    if (width == 0 || height == 0) return
    node.setPosition(0, 0, width, height)
    val canvas = node.beginRecording(width, height)
    try {
      drawBackdrop(canvas)
      canvas.translate(-left.toFloat(), -top.toFloat())
      secureView.drawOnSurface(canvas)
    } finally {
      node.endRecording()
    }
    val result = renderer.createRenderRequest().setVsyncTime(System.nanoTime()).syncAndDraw()
    if (result and HardwareRenderer.SYNC_REDRAW_REQUESTED != 0) {
      secureView.postInvalidateOnAnimation()
    }
  }

  /** The surface replaces everything behind it, so that has to be drawn again. */
  private fun drawBackdrop(canvas: Canvas) {
    canvas.drawColor(Color.BLACK)
    val ancestors = generateSequence<View>(secureView) { it.parent as? View }.toList().asReversed()
    toLocal.reset()
    transformMatrixToLocal(toLocal)
    toGlobal.reset()
    ancestors.first().transformMatrixToGlobal(toGlobal)

    val save = canvas.save()
    canvas.concat(toLocal)
    canvas.concat(toGlobal)
    ancestors.zipWithNext { parent, child ->
      parent.background?.draw(canvas)
      canvas.translate(-parent.scrollX.toFloat(), -parent.scrollY.toFloat())
      // The background of an ancestor may be a sibling instead, as React Native flattens views.
      for (sibling in (parent as ViewGroup).childViews()) {
        if (sibling === child) break
        drawBehind(sibling, canvas)
      }
      enter(child, canvas)
    }
    canvas.restoreToCount(save)
  }

  private fun drawBehind(view: View, canvas: Canvas) {
    if (view.visibility != VISIBLE || view.alpha == 0f) return
    val save = canvas.save()
    enter(view, canvas)
    // Children may be outside of their parent.
    val isVisible =
      canvas.getClipBounds(clip) && clip.intersects(0, 0, view.width, view.height)
    if (isVisible && view.alpha < 1f) {
      canvas.saveLayerAlpha(
        0f,
        0f,
        view.width.toFloat(),
        view.height.toFloat(),
        (view.alpha * 255).toInt(),
      )
    }
    when {
      view is SurfaceView || view is TextureView || view is WebView -> Unit
      // It draws its text with `RenderNode`s, see below.
      view is EditText -> if (isVisible) view.background?.draw(canvas)
      view is ViewGroup -> {
        if (isVisible) view.background?.draw(canvas)
        if (view.clipChildren) canvas.clipRect(0, 0, view.width, view.height)
        canvas.translate(-view.scrollX.toFloat(), -view.scrollY.toFloat())
        // The `RenderNode` of a view belongs to the window, so a group can't draw its children.
        if (view !is SecureView) view.childViews().forEach { drawBehind(it, canvas) }
      }
      isVisible -> view.draw(canvas)
    }
    canvas.restoreToCount(save)
  }

  private fun enter(view: View, canvas: Canvas) {
    canvas.translate(view.left.toFloat(), view.top.toFloat())
    if (!view.matrix.isIdentity) canvas.concat(view.matrix)
  }

  private fun ViewGroup.childViews() = (0 until childCount).asSequence().map(::getChildAt)

  // What windows use.
  private companion object {
    const val LIGHT_Z = 500f
    const val LIGHT_RADIUS = 800f
    const val AMBIENT_SHADOW_ALPHA = 0.039f
    const val SPOT_SHADOW_ALPHA = 0.19f
  }
}
