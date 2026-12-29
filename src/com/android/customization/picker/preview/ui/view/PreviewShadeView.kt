/*
 * SPDX-FileCopyrightText: PixelExperience-Reborn
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.customization.picker.preview.ui.view

import android.content.Context
import android.graphics.Outline
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.ViewTreeObserver
import androidx.cardview.widget.CardView
import com.android.wallpaper.R
import kotlin.math.roundToInt

/**
 * Shade over the wallpaper preview card (home or lock screen) that is not the selected one.
 *
 * The small preview screen adds the shade to the frame that holds the card, not to the card, so
 * the shade was a rectangle that also covered the page behind the rounded corners of the card. The
 * shade has the surface container color of the theme; where the page has about the same color, as
 * in the standard dark theme, that does not show. In the pure black dark theme the shade is black
 * and the page is not, and the card at the side showed dark square corners around its rounded
 * ones.
 *
 * Here the shade is clipped to the bounds and the corner radius of the card, and follows them as
 * they change. Without a card in the frame, the shade is left as it was.
 */
class PreviewShadeView
@JvmOverloads
constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private var card: CardView? = null

    /** Bounds of the card in the coordinates of this view, and its corner radius. */
    private val cardBounds = Rect()
    private var cardRadius = 0f

    private val cardWatcher =
        ViewTreeObserver.OnPreDrawListener {
            if (readCardShape()) invalidateOutline()
            true
        }

    init {
        outlineProvider =
            object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    if (card == null || cardBounds.isEmpty) {
                        outline.setRect(0, 0, view.width, view.height)
                    } else {
                        outline.setRoundRect(cardBounds, cardRadius)
                    }
                }
            }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // The shade is added to the frame once the card is in it.
        card = (parent as? ViewGroup)?.findViewById<View>(R.id.preview_card) as? CardView
        clipToOutline = card != null
        readCardShape()
        invalidateOutline()
        viewTreeObserver.addOnPreDrawListener(cardWatcher)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(cardWatcher)
        card = null
        clipToOutline = false
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (readCardShape()) invalidateOutline()
    }

    /** Reads the bounds and the radius of the card; returns true if they changed. */
    private fun readCardShape(): Boolean {
        val card = card ?: return false
        val frame = parent as? View ?: return false
        // Position of the card in the frame, through the views between them.
        var x = 0f
        var y = 0f
        var view: View = card
        while (view !== frame) {
            x += view.left + view.translationX
            y += view.top + view.translationY
            val viewParent = view.parent as? View ?: return false
            x -= viewParent.scrollX
            y -= viewParent.scrollY
            view = viewParent
        }
        // Then in the coordinates of this view, which lies in the same frame.
        x -= left + translationX
        y -= top + translationY
        val newLeft = x.roundToInt()
        val newTop = y.roundToInt()
        val newRight = (x + card.width).roundToInt()
        val newBottom = (y + card.height).roundToInt()
        val newRadius = card.radius.coerceAtLeast(0f)
        if (
            cardBounds.left == newLeft &&
                cardBounds.top == newTop &&
                cardBounds.right == newRight &&
                cardBounds.bottom == newBottom &&
                cardRadius == newRadius
        ) {
            return false
        }
        cardBounds.set(newLeft, newTop, newRight, newBottom)
        cardRadius = newRadius
        return true
    }
}
