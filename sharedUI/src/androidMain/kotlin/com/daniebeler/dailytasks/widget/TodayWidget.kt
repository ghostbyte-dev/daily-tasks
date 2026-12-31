package com.daniebeler.dailytasks.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.wrapContentHeight
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.daniebeler.dailytasks.MainActivity
import com.daniebeler.dailytasks.MyApplication
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.shared.R

private val HorizontalPadding = 16.dp
private val BarHeight = 8.dp

private val TaskIdKey = ActionParameters.Key<Long>("taskId")
private val CompletedKey = ActionParameters.Key<Boolean>("completed")

internal val Context.widgetUpdater: WidgetUpdater
    get() = (applicationContext as MyApplication).widgetUpdater

/** Today's tasks, to check off right on the home screen. */
class TodayWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val updater = context.widgetUpdater
        val initialVersion = updater.version.value
        val initialState = updater.loadState()

        provideContent {
            // The composition stays alive for a while, so it has to load changes itself
            val version by updater.version.collectAsState()
            val state by produceState(initialState, version) {
                if (version != initialVersion) value = updater.loadState()
            }
            WidgetContent(state)
        }
    }
}

@Composable
private fun WidgetContent(state: WidgetState) {
    val colors = state.colors
    val texts = state.texts

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(colors.background)
            .cornerRadius(24.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Header(state)

        if (state.tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .padding(horizontal = HorizontalPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = texts.empty,
                    style = TextStyle(
                        color = colors.mutedText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }
        } else {
            ProgressBar(
                done = state.tasks.count { it.isCompleted },
                total = state.tasks.size,
                colors = colors
            )
            // Only as high as its tasks, as a list doesn't pass on taps on its empty space
            LazyColumn(GlanceModifier.fillMaxWidth().wrapContentHeight()) {
                itemsIndexed(state.tasks, itemId = { _, task -> task.id }) { index, task ->
                    TaskRow(task, texts.checkboxes[task.id], colors, hasDivider = index > 0)
                }
            }
        }
    }
}

@Composable
private fun Header(state: WidgetState) {
    val colors = state.colors
    val texts = state.texts
    val hasSpace = LocalSize.current.width >= 260.dp
    val progress = listOfNotNull(
        texts.progress.takeIf { state.tasks.isNotEmpty() },
        texts.overdue.takeIf { hasSpace || state.tasks.isEmpty() }
    ).joinToString(" · ")

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(horizontal = HorizontalPadding)
            .padding(top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texts.title,
            maxLines = 1,
            style = TextStyle(
                color = colors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = progress,
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight().padding(start = 12.dp),
            style = TextStyle(
                color = colors.mutedText,
                fontSize = 13.sp,
                textAlign = TextAlign.End
            )
        )
    }
}

@Composable
private fun TaskRow(
    task: Task,
    checkboxDescription: String?,
    colors: WidgetColors,
    hasDivider: Boolean
) {
    Column(GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>())) {
        if (hasDivider) {
            Box(GlanceModifier.fillMaxWidth().padding(horizontal = HorizontalPadding)) {
                Box(GlanceModifier.fillMaxWidth().height(1.dp).background(colors.divider)) {}
            }
        }
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                // The touch target of the checkbox adds another 11 dp at the end
                .padding(start = HorizontalPadding, end = 5.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.name,
                maxLines = 2,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = if (task.isCompleted) colors.mutedText else colors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                )
            )
            Checkbox(task, checkboxDescription, colors)
        }
    }
}

/** Looks like the TaskCheckbox of the app. */
@Composable
private fun Checkbox(task: Task, description: String?, colors: WidgetColors) {
    Box(
        modifier = GlanceModifier
            .size(48.dp)
            .clickable(
                actionRunCallback<SetCompletedAction>(
                    actionParametersOf(
                        TaskIdKey to task.id,
                        CompletedKey to !task.isCompleted
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            provider = ImageProvider(
                if (task.isCompleted) R.drawable.widget_checkbox_filled
                else R.drawable.widget_checkbox
            ),
            contentDescription = description,
            colorFilter = ColorFilter.tint(
                if (task.isCompleted) colors.success else colors.checkboxBorder
            ),
            modifier = GlanceModifier.size(26.dp)
        )
        if (task.isCompleted) {
            Image(
                provider = ImageProvider(R.drawable.widget_check),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.background),
                modifier = GlanceModifier.size(26.dp)
            )
        }
    }
}

/**
 * One segment per task, green once all are done, like in the app. Tinted images, so that it
 * follows the dark mode.
 */
@Composable
private fun ProgressBar(done: Int, total: Int, colors: WidgetColors) {
    val density = LocalContext.current.resources.displayMetrics.density
    val width = LocalSize.current.width - HorizontalPadding * 2

    Box(GlanceModifier.fillMaxWidth().padding(horizontal = HorizontalPadding)) {
        BarSegments(total, total, width, density, ColorFilter.tint(colors.track))
        if (done > 0) {
            val color = if (done == total) colors.success else colors.primary
            BarSegments(done, total, width, density, ColorFilter.tint(color))
        }
    }
}

@Composable
private fun BarSegments(
    count: Int,
    total: Int,
    width: Dp,
    density: Float,
    colorFilter: ColorFilter
) {
    val bitmap = remember(count, total, width, density) { drawBar(count, total, width, density) }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        colorFilter = colorFilter,
        modifier = GlanceModifier.fillMaxWidth().height(BarHeight)
    )
}

/** Draws the first [count] of [total] segments in white. */
private fun drawBar(count: Int, total: Int, width: Dp, density: Float): Bitmap {
    val widthPx = (width.value * density).coerceAtLeast(1f)
    val heightPx = (BarHeight.value * density).coerceAtLeast(1f)
    val bitmap = Bitmap.createBitmap(widthPx.toInt(), heightPx.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    val radius = 3 * density

    // With very many tasks the segments would get too narrow, so draw a plain bar then
    if (widthPx / total < 8 * density) {
        canvas.drawRoundRect(0f, 0f, widthPx * count / total, heightPx, radius, radius, paint)
        return bitmap
    }
    val gap = 3 * density
    val segment = (widthPx - gap * (total - 1)) / total
    repeat(count) { index ->
        val left = index * (segment + gap)
        canvas.drawRoundRect(left, 0f, left + segment, heightPx, radius, radius, paint)
    }
    return bitmap
}

class SetCompletedAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        val isCompleted = parameters[CompletedKey] ?: return
        context.widgetUpdater.setCompleted(taskId, isCompleted)
    }
}
