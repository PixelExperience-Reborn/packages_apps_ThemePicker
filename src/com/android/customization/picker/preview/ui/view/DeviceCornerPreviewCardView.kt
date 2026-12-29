/*
 * SPDX-FileCopyrightText: PixelExperience-Reborn
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.preview.ui.view

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.RoundedCorner
import android.view.SurfaceView
import android.view.View
import android.view.WindowManager
import androidx.cardview.widget.CardView
import com.android.wallpaper.R
import kotlin.math.abs

/**
 * Wallpaper preview card (home and lock screen) with the corners of the device's screen, scaled to
 * the size of the card.
 *
 * Used in place of DeviceRadiusPreviewCardView. That card applies the device radius only in
 * onMeasure after its first pre-draw, and inside the MotionLayout preview pager the card is often
 * not measured again; it then keeps the style radius, rounded_corner_content_padding, which is 0
 * here, and SmallPreviewBinder hands that 0 to the wallpaper and workspace surfaces once. That gave
 * square cards, and black square corners while swiping, where a rounded card sat on a surface whose
 * corners were not rounded the same way.
 *
 * Here the radius is worked out each time the size of the card changes, before it is drawn, and
 * every surface view in the card gets the same radius each time it changes, so the card, the hole
 * the window leaves for the surfaces and the surfaces themselves are always rounded alike; a
 * PreviewSurfaceView turns that radius into the pixels of its scaled surface. A radius a caller
 * sets, like the one of the set wallpaper dialog, is kept.
 */
class DeviceCornerPreviewCardView(context: Context, attrs: AttributeSet?) :
    CardView(context, attrs) {

    /** Corner radius of the screen in pixels, 0 if the screen has no rounded corners. */
    private var screenCornerRadius = 0f
    private var screenHeight = 0

    /** Radius used when the screen corners are unknown. */
    private val fallbackRadius: Float

    /** True once someone else set the radius; it is then left as it is. */
    private var radiusFromCaller = false
    private var applyingScreenRadius = false

    init {
        val styleRadius = resources.getDimension(R.dimen.preview_corner_radius)
        fallbackRadius =
            if (styleRadius > 0f) styleRadius
            else
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    FALLBACK_RADIUS_DP,
                    resources.displayMetrics,
                )
        readScreenCorners()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // The window knows its own corners best; before it is attached the display's are used.
        readScreenCorners()
        applyScreenRadius(height.takeIf { it > 0 } ?: measuredHeight)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        applyScreenRadius(measuredHeight)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Layout always reaches here when the size changes, also when a MotionLayout or a
        // transition sets the bounds without measuring the card again.
        applyScreenRadius(h)
    }

    override fun setRadius(radius: Float) {
        if (!applyingScreenRadius) radiusFromCaller = true
        super.setRadius(radius)
        applyRadiusToSurfaces(radius)
    }

    override fun onViewAdded(child: View) {
        super.onViewAdded(child)
        if (child is SurfaceView) child.cornerRadius = radius
    }

    private fun readScreenCorners() {
        val corner =
            rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)
                ?: runCatching { context.display?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT) }
                    .getOrNull()
        screenCornerRadius = corner?.radius?.toFloat() ?: 0f
        screenHeight =
            runCatching {
                    context.getSystemService(WindowManager::class.java)
                        ?.maximumWindowMetrics
                        ?.bounds
                        ?.height()
                }
                .getOrNull()
                ?.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
    }

    private fun applyScreenRadius(cardHeight: Int) {
        if (radiusFromCaller || cardHeight <= 0) return
        val target =
            if (screenCornerRadius > 0f && screenHeight > 0) {
                screenCornerRadius * cardHeight / screenHeight
            } else {
                fallbackRadius
            }
        if (abs(target - radius) < RADIUS_EPSILON_PX) return
        applyingScreenRadius = true
        try {
            radius = target
        } finally {
            applyingScreenRadius = false
        }
    }

    private fun applyRadiusToSurfaces(radius: Float) {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            // Always handed over: a PreviewSurfaceView reports the radius of its surface, in
            // the pixels of the surface, and only acts when that changes.
            if (child is SurfaceView) child.cornerRadius = radius
        }
    }

    private companion object {
        const val FALLBACK_RADIUS_DP = 16f
        const val RADIUS_EPSILON_PX = 0.5f
    }
}
