/*
 * SPDX-FileCopyrightText: PixelExperience-Reborn
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.preview.ui.view

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.ViewTreeObserver
import androidx.cardview.widget.CardView

/**
 * Outline of a wallpaper preview card (home and lock screen), drawn over the preview in the pure
 * black dark theme.
 *
 * There the page is black, and around a dark wallpaper the card loses its shape. The outline
 * follows the corner radius of the card, which the card works out from its height, in the outline
 * variant color, like the always-on display illustrations in Settings. In the light and standard
 * dark themes nothing is drawn.
 */
class PureBlackPreviewOutlineView
@JvmOverloads
constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = resources.displayMetrics.density * STROKE_DP
        }
    private val rect = RectF()
    private var shown = false
    private var drawnRadius = -1f

    /** The card can change its radius after layout (set wallpaper dialog): redraw to follow it. */
    private val radiusWatcher =
        ViewTreeObserver.OnPreDrawListener {
            if (shown && cardRadius() != drawnRadius) invalidate()
            true
        }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        update()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        update()
        viewTreeObserver.addOnPreDrawListener(radiusWatcher)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(radiusWatcher)
        super.onDetachedFromWindow()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        update()
    }

    private fun update() {
        val night =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        val surface = context.getColor(android.R.color.system_surface_container_dark)
        shown = night && Color.luminance(surface) <= BLACK_SURFACE_MAX_LUMINANCE
        paint.color = context.getColor(android.R.color.system_outline_variant_dark)
        setWillNotDraw(!shown)
        invalidate()
    }

    private fun cardRadius(): Float = (parent as? CardView)?.radius ?: 0f

    override fun onDraw(canvas: Canvas) {
        if (!shown) return
        val inset = paint.strokeWidth / 2f
        drawnRadius = cardRadius()
        val radius = (drawnRadius - inset).coerceAtLeast(0f)
        rect.set(inset, inset, width - inset, height - inset)
        canvas.drawRoundRect(rect, radius, radius, paint)
    }

    private companion object {
        const val STROKE_DP = 1f

        /**
         * Highest luminance of a dark surface container that counts as black. The standard dark
         * one (tone 12) is near 0.014; the pure black one is 0.
         */
        const val BLACK_SURFACE_MAX_LUMINANCE = 0.004f
    }
}
