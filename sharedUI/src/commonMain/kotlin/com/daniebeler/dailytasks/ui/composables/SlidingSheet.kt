package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal const val SHEET_EXIT_MILLIS = 200

/**
 * Bottom sheet that is part of the page, unlike the Material one, which has its own window. That
 * way it moves together with the keyboard instead of jumping when the keyboard appears.
 *
 * Has to be placed on top of the page. [onClose] should set [visible] to false.
 */
@Composable
fun SlidingSheet(
    visible: Boolean,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val currentOnClose by rememberUpdatedState(onClose)
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = visible,
        onBackCompleted = { currentOnClose() }
    )

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(Unit) { detectTapGestures { currentOnClose() } }
            )
        }

        AnimatedVisibility(
            visible = visible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .imePadding(),
            enter = slideInVertically(tween(300)) { it },
            exit = slideOutVertically(tween(SHEET_EXIT_MILLIS)) { it }
        ) {
            Surface(
                modifier = Modifier
                    .offset { IntOffset(0, dragOffset.value.roundToInt()) }
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge.copy(
                    bottomStart = CornerSize(0.dp),
                    bottomEnd = CornerSize(0.dp)
                ),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                Column(Modifier.navigationBarsPadding()) {
                    DragHandle(
                        Modifier.pointerInput(Unit) {
                            fun settle() {
                                scope.launch { dragOffset.animateTo(0f, tween(200)) }
                            }
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dragOffset.value > 120.dp.toPx()) currentOnClose()
                                    else settle()
                                },
                                onDragCancel = { settle() },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        dragOffset.snapTo(
                                            (dragOffset.value + dragAmount).coerceAtLeast(0f)
                                        )
                                    }
                                }
                            )
                        }
                    )
                    content()
                }
            }
        }
    }
}

@Composable
private fun DragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(width = 36.dp, height = 4.dp)
                .background(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}
