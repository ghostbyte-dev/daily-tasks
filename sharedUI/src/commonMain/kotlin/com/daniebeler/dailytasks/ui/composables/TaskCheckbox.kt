package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.ui.theme.success

/** Rounded square that turns green and draws its check mark when it gets checked. */
@Composable
fun TaskCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    uncheckedColor: Color = MaterialTheme.colorScheme.outline
) {
    val colors = MaterialTheme.colorScheme
    val transition = updateTransition(checked, label = "checkbox")
    val fillColor by transition.animateColor({ tween(150) }, label = "fill") {
        if (it) colors.success else colors.success.copy(alpha = 0f)
    }
    val borderColor by transition.animateColor({ tween(150) }, label = "border") {
        if (it) colors.success else uncheckedColor
    }
    val checkProgress by transition.animateFloat({ tween(200) }, label = "check") {
        if (it) 1f else 0f
    }
    // Shrinks slightly when unchecked, so that checking pops
    val scale by transition.animateFloat(
        { spring(dampingRatio = Spring.DampingRatioMediumBouncy) }, label = "scale"
    ) {
        if (it) 1f else 0.92f
    }

    val checkPath = remember { Path() }
    val visiblePath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = modifier
            .size(48.dp) // Touch target
            .toggleable(
                value = checked,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 24.dp),
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            val corner = CornerRadius(8.dp.toPx())
            val border = 2.dp.toPx()

            drawRoundRect(color = fillColor, cornerRadius = corner)
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(border / 2, border / 2),
                size = Size(size.width - border, size.height - border),
                cornerRadius = CornerRadius(corner.x - border / 2),
                style = Stroke(border)
            )

            if (checkProgress > 0f) {
                checkPath.rewind()
                checkPath.moveTo(size.width * 0.28f, size.height * 0.52f)
                checkPath.lineTo(size.width * 0.44f, size.height * 0.67f)
                checkPath.lineTo(size.width * 0.73f, size.height * 0.35f)

                pathMeasure.setPath(checkPath, forceClosed = false)
                visiblePath.rewind()
                pathMeasure.getSegment(0f, pathMeasure.length * checkProgress, visiblePath)
                drawPath(
                    path = visiblePath,
                    color = colors.background,
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
