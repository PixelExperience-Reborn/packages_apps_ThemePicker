/*
 * SPDX-FileCopyrightText: PixelExperience-Reborn
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.preview.ui.view

import android.content.Context
import android.content.res.Configuration
import android.util.AttributeSet
import android.view.SurfaceControl
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.min

/**
 * Surface of a wallpaper preview card (the wallpaper and the workspace drawn over it) whose corners
 * stay those of the card in every state.
 *
 * Like CustomizationSurfaceView, which it replaces in the preview card, it keeps the surface at the
 * size it was first laid out at and lets the hardware scaler fit it to later sizes of the view, so
 * that the card can be resized often without new buffers.
 *
 * A SurfaceView gives its one corner radius both to the hole it punches in the window, in the
 * pixels of the view, and to its surface, in the pixels of the surface, which is then scaled to the
 * view. With a surface smaller than the view, as when the card grows for the layout or clock
 * screens, the surface was rounded more than the card and the hole, and black showed in the
 * corners between them; and the surface only took a new radius at its next update, so it could stay
 * square while the card was rounded. Here the radius asked for is in the pixels of the view: the
 * surface gets it scaled to its own pixels, never above what the view asks, at once, with the frame
 * that redraws the hole. Below the window the card clips the hole to its own corners; above it,
 * during the shared element transitions, the surface is rounded as the card on its own.
 *
 * Until the wallpaper is drawn, the surface shows the surface container color of the theme instead
 * of black.
 */
class PreviewSurfaceView
@JvmOverloads
constructor(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs) {

    /** Corner radius asked for, in the pixels of this view. */
    private var viewCornerRadius = 0f
    private var fixedWidth = 0
    private var fixedHeight = 0

    private val surfaceCallback =
        object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                setResizeBackgroundColor(placeholderColor())
                applySurfaceCorners(force = true)
            }

            override fun surfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
                applySurfaceCorners()
            }

            override fun surfaceDestroyed(holder: SurfaceHolder) {}
        }

    init {
        holder.addCallback(surfaceCallback)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (oldw == 0 && oldh == 0) {
            val frame = holder.surfaceFrame
            if (frame.isEmpty) {
                fixedWidth = width
                fixedHeight = height
            } else {
                fixedWidth = frame.width()
                fixedHeight = frame.height()
            }
            holder.setFixedSize(fixedWidth, fixedHeight)
        }
        applySurfaceCorners()
    }

    /** @param cornerRadius the radius of the corners in the pixels of this view */
    override fun setCornerRadius(cornerRadius: Float) {
        viewCornerRadius = cornerRadius
        applySurfaceCorners()
    }

    private fun applySurfaceCorners(force: Boolean = false) {
        val radius = viewCornerRadius * surfaceToViewScale()
        if (!force && radius == super.getCornerRadius()) return
        super.setCornerRadius(radius)
        // SurfaceView hands its radius to the surface only at its next surface update.
        val surface = surfaceControl ?: return
        if (!surface.isValid) return
        val transaction = SurfaceControl.Transaction().setCornerRadius(surface, radius)
        val root = rootSurfaceControl
        if (root != null) root.applyTransactionOnDraw(transaction) else transaction.apply()
    }

    /** Pixels of the surface per pixel of this view, at most 1. */
    private fun surfaceToViewScale(): Float {
        if (width <= 0 || height <= 0) return 1f
        val frame = holder.surfaceFrame
        val surfaceWidth = if (frame.isEmpty) fixedWidth else frame.width()
        val surfaceHeight = if (frame.isEmpty) fixedHeight else frame.height()
        if (surfaceWidth <= 0 || surfaceHeight <= 0) return 1f
        return min(1f, min(surfaceWidth / width.toFloat(), surfaceHeight / height.toFloat()))
    }

    private fun placeholderColor(): Int {
        val night =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        return context.getColor(
            if (night) android.R.color.system_surface_container_dark
            else android.R.color.system_surface_container_light
        )
    }
}
