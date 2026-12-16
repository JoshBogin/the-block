package com.openlane.theblock.app.find.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

enum class TireTrackGlyph { Plus, Check }

// Strokes the glyph, then strokes it again with dashes in the background color to cut tread gaps.
@Composable
fun TireTrackIcon(
    glyph: TireTrackGlyph,
    color: Color,
    gapColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(20.dp)) {
        val unit = size.minDimension / 24f
        val path = Path().apply {
            when (glyph) {
                TireTrackGlyph.Plus -> {
                    moveTo(12f * unit, 3.5f * unit)
                    lineTo(12f * unit, 20.5f * unit)
                    moveTo(3.5f * unit, 12f * unit)
                    lineTo(20.5f * unit, 12f * unit)
                }
                // Sits 1 unit below center: the long arm puts most of the stroke in the top half, so a centered check reads high.
                TireTrackGlyph.Check -> {
                    moveTo(4.5f * unit, 13.5f * unit)
                    lineTo(9.5f * unit, 18.5f * unit)
                    lineTo(19.5f * unit, 7.5f * unit)
                }
            }
        }
        drawPath(path, color, style = Stroke(width = 5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(
            path,
            gapColor,
            style = Stroke(
                width = 5.5f * unit,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.3f * unit, 2.2f * unit)),
            ),
        )
    }
}

@Preview
@Composable
private fun TireTrackIconPreview() {
    TireTrackIcon(TireTrackGlyph.Check, color = Color.White, gapColor = Color(0xFF0061FF))
}
