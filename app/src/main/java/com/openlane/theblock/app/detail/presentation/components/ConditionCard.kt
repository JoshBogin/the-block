package com.openlane.theblock.app.detail.presentation.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.core.presentation.label
import com.openlane.theblock.ui.theme.TheBlockAppTheme

private enum class GradeBand(val min: Double, @StringRes val label: Int, val color: Color) {
    Excellent(4.5, R.string.grade_excellent, Color(0xFF1E8E4A)),
    VeryGood(4.0, R.string.grade_very_good, Color(0xFF5DA829)),
    Fair(3.0, R.string.grade_fair, Color(0xFFD9A400)),
    Rough(2.0, R.string.grade_rough, Color(0xFFE06D10)),
    Poor(0.0, R.string.grade_poor, Color(0xFFC62828)),
}

private val GradeGradient = Brush.horizontalGradient(GradeBand.entries.reversed().map { it.color })

@Composable
fun ConditionCard(vehicle: Vehicle, modifier: Modifier = Modifier) {
    val grade = vehicle.conditionGrade.value
    val band = GradeBand.entries.first { grade >= it.min }
    var notesOpen by rememberSaveable { mutableStateOf(false) }
    val chevron by animateFloatAsState(if (notesOpen) 180f else 0f, label = "chevron")
    DetailCard(title = stringResource(R.string.condition), modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .height(32.dp)
                    .background(band.color.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .padding(start = 10.dp, end = 14.dp),
            ) {
                Box(Modifier.size(10.dp).background(band.color, CircleShape))
                Text(
                    text = stringResource(R.string.grade_value, grade.toString(), stringResource(band.label)),
                    style = typography.labelMedium,
                    color = colorScheme.onSurface,
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, colorScheme.outline),
                modifier = Modifier.height(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text(
                        text = stringResource(R.string.title_status_value, stringResource(vehicle.titleStatus.label)),
                        style = typography.labelMedium,
                        color = colorScheme.onSurface,
                    )
                }
            }
        }
        GradeScale(grade = grade, color = band.color)
        val noteCount = vehicle.damageNotes.size
        TextButton(onClick = { notesOpen = !notesOpen }, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.report_and_damage_notes, noteCount),
                style = typography.labelLarge,
                color = colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.rotate(chevron),
            )
        }
        AnimatedVisibility(visible = notesOpen) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (vehicle.conditionReport.isNotBlank()) {
                    Text(vehicle.conditionReport, style = typography.bodyLarge, color = colorScheme.onSurface)
                }
                vehicle.damageNotes.forEach { note ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(band.color.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(note.text, style = typography.bodyMedium, color = colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeScale(grade: Double, color: Color) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clearAndSetSemantics {},
    ) {
        BoxWithConstraints(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(GradeGradient, RoundedCornerShape(4.dp)),
            )
            val position = ((grade - 1.0) / 4.0).toFloat().coerceIn(0f, 1f)
            Box(
                Modifier
                    .offset(x = maxWidth * position - 8.dp)
                    .size(16.dp)
                    .background(colorScheme.surface, CircleShape)
                    .border(3.dp, color, CircleShape),
            )
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            GradeBand.entries.reversed().forEach {
                Text(stringResource(it.label), style = typography.labelSmall, color = colorScheme.onSurfaceVariant)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ConditionCardPreview() {
    TheBlockAppTheme {
        ConditionCard(vehicle = PreviewDetail.live.vehicle)
    }
}
