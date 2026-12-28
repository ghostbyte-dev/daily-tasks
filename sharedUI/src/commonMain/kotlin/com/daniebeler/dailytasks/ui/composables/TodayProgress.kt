package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.ic_check
import com.daniebeler.dailytasks.resources.progress_all_done
import com.daniebeler.dailytasks.resources.progress_count
import com.daniebeler.dailytasks.resources.progress_good_start
import com.daniebeler.dailytasks.resources.progress_halfway
import com.daniebeler.dailytasks.resources.progress_start
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TodayProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val allDone = total > 0 && done == total
    val success = if (colors.background.luminance() < 0.5f) Color(0xFF81C784) else Color(0xFF2E7D32)
    val accent by animateColorAsState(
        targetValue = if (allDone) success else colors.primary,
        animationSpec = tween(300),
        label = "accent"
    )
    val message = when {
        allDone -> stringResource(Res.string.progress_all_done)
        done == 0 -> stringResource(Res.string.progress_start)
        done * 2 > total -> stringResource(Res.string.progress_halfway)
        else -> stringResource(Res.string.progress_good_start)
    }

    OutlinedPanel(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.progress_count, done, total),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                if (allDone) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_check),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            SegmentedProgressBar(done = done, total = total, color = accent)
        }
    }
}

/** One segment per task, filled from the start. */
@Composable
private fun SegmentedProgressBar(
    done: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val filledSegments by animateFloatAsState(
        targetValue = done.toFloat(),
        animationSpec = tween(400),
        label = "progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Canvas(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .progressSemantics(if (total == 0) 0f else done / total.toFloat())
    ) {
        if (total == 0) return@Canvas
        // With very many tasks the segments would get too narrow, so show a plain bar then
        val hasSegments = size.width / total >= 8.dp.toPx()
        val count = if (hasSegments) total else 1
        val filled = if (hasSegments) filledSegments else filledSegments / total
        val gap = 3.dp.toPx()
        val segmentWidth = (size.width - gap * (count - 1)) / count
        val corner = CornerRadius(3.dp.toPx())

        repeat(count) { index ->
            val start = Offset(index * (segmentWidth + gap), 0f)
            drawRoundRect(trackColor, start, Size(segmentWidth, size.height), corner)
            val fraction = (filled - index).coerceIn(0f, 1f)
            if (fraction > 0f) {
                drawRoundRect(color, start, Size(segmentWidth * fraction, size.height), corner)
            }
        }
    }
}
