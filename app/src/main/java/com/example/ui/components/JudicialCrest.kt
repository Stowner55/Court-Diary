package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JudiciaryGold

@Composable
fun ScalesOfJusticeIcon(
    modifier: Modifier = Modifier,
    color: Color = JudiciaryGold
) {
    Canvas(modifier = modifier.size(48.dp)) {
        val w = size.width
        val h = size.height

        // Colors
        val goldBrush = Brush.linearGradient(
            colors = listOf(color, color.copy(alpha = 0.7f)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        // 1. Base pedestal
        drawRect(
            brush = goldBrush,
            topLeft = Offset(w * 0.35f, h * 0.85f),
            size = Size(w * 0.3f, h * 0.08f)
        )
        drawRect(
            brush = goldBrush,
            topLeft = Offset(w * 0.42f, h * 0.78f),
            size = Size(w * 0.16f, h * 0.07f)
        )

        // 2. Central pillar
        drawRect(
            brush = goldBrush,
            topLeft = Offset(w * 0.47f, h * 0.25f),
            size = Size(w * 0.06f, h * 0.55f)
        )

        // Pillar top ornamental bulb
        drawCircle(
            brush = goldBrush,
            radius = w * 0.06f,
            center = Offset(w * 0.5f, h * 0.22f)
        )

        // 3. Balance Beam (Main crossbar)
        drawLine(
            brush = goldBrush,
            start = Offset(w * 0.15f, h * 0.32f),
            end = Offset(w * 0.85f, h * 0.32f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )

        // Fulcrum pin
        drawCircle(
            color = Color.Black,
            radius = w * 0.02f,
            center = Offset(w * 0.5f, h * 0.32f)
        )

        // 4. Left scale pan side (at 0.20w)
        val leftPivotX = w * 0.22f
        val scaleOffset = h * 0.25f
        val panWidth = w * 0.18f

        // Let's draw chains
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(leftPivotX, h * 0.32f),
            end = Offset(leftPivotX - panWidth/2, h * 0.58f),
            strokeWidth = 2f
        )
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(leftPivotX, h * 0.32f),
            end = Offset(leftPivotX + panWidth/2, h * 0.58f),
            strokeWidth = 2f
        )

        // Pan dishes
        drawArc(
            brush = goldBrush,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(leftPivotX - panWidth/2, h * 0.55f),
            size = Size(panWidth, h * 0.08f)
        )

        // 5. Right scale pan side (at 0.80w)
        val rightPivotX = w * 0.78f
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(rightPivotX, h * 0.32f),
            end = Offset(rightPivotX - panWidth/2, h * 0.58f),
            strokeWidth = 2f
        )
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(rightPivotX, h * 0.32f),
            end = Offset(rightPivotX + panWidth/2, h * 0.58f),
            strokeWidth = 2f
        )

        // Pan dishes
        drawArc(
            brush = goldBrush,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(rightPivotX - panWidth/2, h * 0.55f),
            size = Size(panWidth, h * 0.08f)
        )
    }
}

@Composable
fun JudicialGavelIcon(
    modifier: Modifier = Modifier,
    color: Color = JudiciaryGold
) {
    Canvas(modifier = modifier.size(48.dp)) {
        val w = size.width
        val h = size.height

        val goldBrush = Brush.linearGradient(
            colors = listOf(color, color.copy(alpha = 0.8f)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        // Sound block (base circle)
        drawOval(
            brush = goldBrush,
            topLeft = Offset(w * 0.2f, h * 0.7f),
            size = Size(w * 0.5f, h * 0.15f),
            style = Stroke(width = 3f)
        )
        drawOval(
            brush = goldBrush,
            topLeft = Offset(w * 0.25f, h * 0.73f),
            size = Size(w * 0.4f, h * 0.09f)
        )

        // Handle (tilted rectangle)
        // Let's use rotation or draw at angle
        // Handle runs from bottom-left (0.1w, 0.8h) to top-right (0.55w, 0.40h)
        drawLine(
            brush = goldBrush,
            start = Offset(w * 0.18f, h * 0.78f),
            end = Offset(w * 0.55f, h * 0.45f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )

        // Gavel head band (midpoint)
        // Hammer head sits at 0.58w, 0.42h, perpendicular to handle.
        // It runs from top-left (0.42w, 0.25h) to bottom-right (0.75w, 0.58h)
        drawLine(
            brush = goldBrush,
            start = Offset(w * 0.42f, h * 0.25f),
            end = Offset(w * 0.75f, h * 0.58f),
            strokeWidth = w * 0.14f,
            cap = StrokeCap.Square
        )

        // Gavel details: gold trim
        drawLine(
            color = Color.Black.copy(alpha = 0.4f),
            start = Offset(w * 0.58f, h * 0.41f),
            end = Offset(w * 0.60f, h * 0.43f),
            strokeWidth = 3f
        )
    }
}
