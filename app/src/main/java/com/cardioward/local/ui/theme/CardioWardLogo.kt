package com.cardioward.local.ui.theme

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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * CardioWard geometric brand mark: minimalist sculpted crimson-to-rose heart
 * with a precision luminous white/teal ECG pulse on a deep slate-to-midnight badge.
 */
@Composable
fun CardioWardLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.26f

        // 1. Deep slate-to-midnight rounded gradient badge
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Subtle crimson ambient glow behind heart
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE11D48).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Crisp hairline inner rim
        val borderStroke = (w * 0.025f).coerceAtLeast(1f)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            topLeft = Offset(borderStroke / 2f, borderStroke / 2f),
            size = Size(w - borderStroke, h - borderStroke),
            cornerRadius = CornerRadius(corner - borderStroke / 2f, corner - borderStroke / 2f),
            style = Stroke(width = borderStroke)
        )

        // 2. Sculpted minimalist geometric heart (crimson -> rose gradient)
        val heartPath = Path().apply {
            moveTo(w * 0.50f, h * 0.77f)
            // Left lower curve up to left lobe
            cubicTo(
                w * 0.22f, h * 0.60f,
                w * 0.17f, h * 0.34f,
                w * 0.34f, h * 0.26f
            )
            // Left top lobe to center cleft
            cubicTo(
                w * 0.43f, h * 0.22f,
                w * 0.49f, h * 0.28f,
                w * 0.50f, h * 0.34f
            )
            // Center cleft to right top lobe
            cubicTo(
                w * 0.51f, h * 0.28f,
                w * 0.57f, h * 0.22f,
                w * 0.66f, h * 0.26f
            )
            // Right lobe down to apex
            cubicTo(
                w * 0.83f, h * 0.34f,
                w * 0.78f, h * 0.60f,
                w * 0.50f, h * 0.77f
            )
            close()
        }

        drawPath(
            path = heartPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFB7185), Color(0xFFE11D48)),
                start = Offset(w * 0.25f, h * 0.22f),
                end = Offset(w * 0.75f, h * 0.78f)
            )
        )

        // 3. Precision ECG P-Q-R-S-T pulse waveform (luminous white -> clinical teal)
        val ecgPath = Path().apply {
            val midY = h * 0.53f
            moveTo(w * 0.15f, midY)
            lineTo(w * 0.30f, midY)
            // P-wave gentle inflection
            lineTo(w * 0.35f, h * 0.48f)
            lineTo(w * 0.39f, midY)
            // Q dip
            lineTo(w * 0.43f, h * 0.59f)
            // R sharp peak
            lineTo(w * 0.49f, h * 0.31f)
            // S deep trough
            lineTo(w * 0.55f, h * 0.67f)
            // Return to baseline & T-wave
            lineTo(w * 0.60f, midY)
            lineTo(w * 0.66f, h * 0.46f)
            lineTo(w * 0.71f, midY)
            lineTo(w * 0.85f, midY)
        }

        val ecgStrokeWidth = (w * 0.062f).coerceAtLeast(1.8f)

        // Soft luminous outer halo for ECG line
        drawPath(
            path = ecgPath,
            color = Color(0xFF2DD4BF).copy(alpha = 0.35f),
            style = Stroke(
                width = ecgStrokeWidth * 2.0f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Crisp foreground ECG pulse
        drawPath(
            path = ecgPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color.White,
                    Color(0xFF5EEAD4),
                    Color(0xFF2DD4BF)
                ),
                startX = w * 0.15f,
                endX = w * 0.85f
            ),
            style = Stroke(
                width = ecgStrokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CardioWardLogoPreview() {
    CardioWardTheme {
        CardioWardLogo(size = 64.dp)
    }
}
