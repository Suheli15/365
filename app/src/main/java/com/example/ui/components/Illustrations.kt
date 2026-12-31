package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Refined glass savings jar illustration with golden coins and sprouting green plant,
 * matching the centerpiece emblem on the Splash & Auth screen.
 */
@Composable
fun SavingsJarIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 128.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Soft warm ambient halo behind jar
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x55E9D396),
                    Color(0x227DB993),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Jar metallic gold/sage lid
        val lidW = w * 0.44f
        val lidH = h * 0.085f
        val lidX = (w - lidW) / 2f
        val lidY = h * 0.16f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE7CA7A), Color(0xFFB48C38))
            ),
            topLeft = Offset(lidX, lidY),
            size = Size(lidW, lidH),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFF9C7526),
            topLeft = Offset(lidX + lidW * 0.05f, lidY + lidH * 0.85f),
            size = Size(lidW * 0.9f, h * 0.028f),
            cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
        )

        // Jar glass body
        val jarW = w * 0.58f
        val jarH = h * 0.58f
        val jarX = (w - jarW) / 2f
        val jarY = lidY + lidH + h * 0.02f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x99F3F8F1),
                    Color(0x77DCE8DD),
                    Color(0xAA9FBBA3)
                )
            ),
            topLeft = Offset(jarX, jarY),
            size = Size(jarW, jarH),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        // Subtle green base reflection inside jar
        drawRoundRect(
            color = Color(0x552E6E4E),
            topLeft = Offset(jarX + w * 0.03f, jarY + jarH * 0.72f),
            size = Size(jarW - w * 0.06f, jarH * 0.24f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Golden stacked coins inside bottom of jar
        val coinStroke = Stroke(width = w * 0.012f)
        // Left coin
        drawOval(
            color = Color(0xFFD99E2B),
            topLeft = Offset(w * 0.29f, h * 0.67f),
            size = Size(w * 0.19f, h * 0.085f)
        )
        drawOval(
            color = Color(0xFFF6D87B),
            topLeft = Offset(w * 0.29f, h * 0.655f),
            size = Size(w * 0.19f, h * 0.075f)
        )
        drawOval(
            color = Color(0xFFB37E18),
            topLeft = Offset(w * 0.29f, h * 0.655f),
            size = Size(w * 0.19f, h * 0.075f),
            style = coinStroke
        )
        // Right higher coin stack
        drawOval(
            color = Color(0xFFC98F20),
            topLeft = Offset(w * 0.45f, h * 0.695f),
            size = Size(w * 0.22f, h * 0.085f)
        )
        drawOval(
            color = Color(0xFFE3AC38),
            topLeft = Offset(w * 0.45f, h * 0.665f),
            size = Size(w * 0.22f, h * 0.08f)
        )
        drawOval(
            color = Color(0xFFF7DD88),
            topLeft = Offset(w * 0.45f, h * 0.635f),
            size = Size(w * 0.22f, h * 0.075f)
        )
        drawOval(
            color = Color(0xFFB37E18),
            topLeft = Offset(w * 0.45f, h * 0.635f),
            size = Size(w * 0.22f, h * 0.075f),
            style = coinStroke
        )
        // Vertical standing coin accent
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF8E08C), Color(0xFFC88E1F))
            ),
            radius = w * 0.068f,
            center = Offset(w * 0.44f, h * 0.69f)
        )
        drawCircle(
            color = Color(0xFFA87412),
            radius = w * 0.068f,
            center = Offset(w * 0.44f, h * 0.69f),
            style = coinStroke
        )

        // Sprouting green plant stem
        val stemPath = Path().apply {
            moveTo(w * 0.50f, h * 0.63f)
            quadraticTo(w * 0.49f, h * 0.52f, w * 0.51f, h * 0.43f)
        }
        drawPath(
            path = stemPath,
            color = Color(0xFF287347),
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
        )

        // Left leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.50f, h * 0.50f)
            cubicTo(w * 0.36f, h * 0.48f, w * 0.32f, h * 0.38f, w * 0.40f, h * 0.35f)
            cubicTo(w * 0.47f, h * 0.33f, w * 0.51f, h * 0.42f, w * 0.50f, h * 0.50f)
            close()
        }
        drawPath(
            path = leftLeaf,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF72C462), Color(0xFF2F8448))
            )
        )

        // Right leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.51f, h * 0.47f)
            cubicTo(w * 0.53f, h * 0.35f, w * 0.64f, h * 0.32f, w * 0.67f, h * 0.38f)
            cubicTo(w * 0.69f, h * 0.44f, w * 0.60f, h * 0.49f, w * 0.51f, h * 0.47f)
            close()
        }
        drawPath(
            path = rightLeaf,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF83CE6C), Color(0xFF398D50))
            )
        )

        // Glass outline & left specular highlight
        drawRoundRect(
            color = Color(0xDDF4FBF6),
            topLeft = Offset(jarX, jarY),
            size = Size(jarW, jarH),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = w * 0.022f)
        )
        drawLine(
            color = Color(0xAAFFFFFF),
            start = Offset(jarX + w * 0.065f, jarY + h * 0.11f),
            end = Offset(jarX + w * 0.065f, jarY + h * 0.36f),
            strokeWidth = w * 0.026f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xAAFFFFFF),
            radius = w * 0.014f,
            center = Offset(jarX + w * 0.065f, jarY + h * 0.42f)
        )
    }
}

/**
 * Subtle architectural dome and minaret horizon silhouette for Home greeting and Mark Number header.
 */
@Composable
fun MosqueHorizonSilhouette(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val base = h

        val path = Path().apply {
            moveTo(0f, base)
            lineTo(0f, h * 0.80f)
            // Left small minaret
            lineTo(w * 0.08f, h * 0.80f)
            lineTo(w * 0.08f, h * 0.48f)
            lineTo(w * 0.105f, h * 0.32f)
            lineTo(w * 0.13f, h * 0.48f)
            lineTo(w * 0.13f, h * 0.72f)
            // Side small dome
            lineTo(w * 0.18f, h * 0.72f)
            quadraticTo(w * 0.27f, h * 0.45f, w * 0.36f, h * 0.72f)
            // Bridge
            lineTo(w * 0.42f, h * 0.72f)
            // Tall central dome
            quadraticTo(w * 0.56f, h * 0.14f, w * 0.70f, h * 0.72f)
            // Small spire finial on top of main dome
            lineTo(w * 0.74f, h * 0.72f)
            // Right tall minaret
            lineTo(w * 0.78f, h * 0.72f)
            lineTo(w * 0.78f, h * 0.26f)
            lineTo(w * 0.815f, h * 0.06f)
            lineTo(w * 0.85f, h * 0.26f)
            lineTo(w * 0.85f, h * 0.76f)
            // Far right low arch dome
            quadraticTo(w * 0.93f, h * 0.58f, w, h * 0.78f)
            lineTo(w, base)
            close()
        }
        drawPath(path = path, color = color)

        // Tiny crescent/spire line above main dome
        drawLine(
            color = color,
            start = Offset(w * 0.56f, h * 0.28f),
            end = Offset(w * 0.56f, h * 0.16f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
