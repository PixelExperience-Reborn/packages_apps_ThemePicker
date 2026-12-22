/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.wallpaper.picker.common.preview.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.android.customization.picker.color.ui.compose.CustomColorScheme
import com.android.customization.picker.color.ui.compose.LocalAnimatedColorScheme
import com.android.themepicker.R

/**
 * An abstract version of the widget picker, intended for previewing colors in the color picker: a
 * sheet with the search field, suggested widgets and the list of apps, in the colors of the
 * previewed option.
 */
@Composable
fun SkeletonWidgetPicker(modifier: Modifier = Modifier) {
    val colorScheme: CustomColorScheme = LocalAnimatedColorScheme.current
    Column(modifier = modifier.fillMaxSize().background(Scrim)) {
        Spacer(modifier = Modifier.height(statusBarHeight() + 8.dp))
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .clip(RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner))
                    .background(colorScheme.surfaceContainer)
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier =
                    Modifier.size(width = 32.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.pe_preview_widgets),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(20.dp))
            SearchField()
            Spacer(modifier = Modifier.height(16.dp))
            SuggestedWidgets()
            Spacer(modifier = Modifier.height(16.dp))
            AppList()
        }
    }
}

@Composable
private fun SearchField() {
    val colorScheme: CustomColorScheme = LocalAnimatedColorScheme.current
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(colorScheme.surfaceContainerHighest)
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.pe_ic_search),
            tint = colorScheme.onSurfaceVariant,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.pe_preview_widgets_search),
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SuggestedWidgets() {
    val colorScheme: CustomColorScheme = LocalAnimatedColorScheme.current
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(SheetCorner))
                .background(colorScheme.surfaceContainerHigh)
                .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // A clock-like widget in the primary colors.
        Column(modifier = Modifier.weight(1f)) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colorScheme.primaryContainer)
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                PlaceholderLine(
                    color = colorScheme.onPrimaryContainer,
                    height = 28.dp,
                    widthFraction = 0.7f,
                )
                PlaceholderLine(
                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                    height = 10.dp,
                    widthFraction = 0.5f,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            PlaceholderLine(
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                height = 10.dp,
                widthFraction = 0.6f,
            )
        }
        // A weather-like widget in the tertiary colors.
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier.size(56.dp)
                            .clip(CircleShape)
                            .background(colorScheme.onTertiaryContainer.copy(alpha = 0.85f))
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            PlaceholderLine(
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                height = 10.dp,
                widthFraction = 0.5f,
            )
        }
    }
}

@Composable
private fun AppList() {
    val colorScheme: CustomColorScheme = LocalAnimatedColorScheme.current
    val iconColors =
        listOf(
            colorScheme.primary,
            colorScheme.secondary,
            colorScheme.tertiary,
            colorScheme.secondaryContainer,
        )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        iconColors.forEachIndexed { index, iconColor ->
            val top = if (index == 0) SheetCorner else RowCorner
            val bottom = if (index == iconColors.lastIndex) SheetCorner else RowCorner
            AppRow(
                iconColor = iconColor,
                topCorner = top,
                bottomCorner = bottom,
                titleFraction = 0.35f + 0.1f * (index % 3),
            )
        }
    }
}

@Composable
private fun AppRow(iconColor: Color, topCorner: Dp, bottomCorner: Dp, titleFraction: Float) {
    val colorScheme: CustomColorScheme = LocalAnimatedColorScheme.current
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .height(72.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = topCorner,
                        topEnd = topCorner,
                        bottomStart = bottomCorner,
                        bottomEnd = bottomCorner,
                    )
                )
                .background(colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(iconColor))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PlaceholderLine(
                color = colorScheme.onSurface.copy(alpha = 0.8f),
                height = 12.dp,
                widthFraction = titleFraction,
            )
            PlaceholderLine(
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                height = 10.dp,
                widthFraction = 0.25f,
            )
        }
    }
}

private val SheetCorner = 28.dp
private val RowCorner = 4.dp
private val Scrim = Color.Black.copy(alpha = 0.32f)
