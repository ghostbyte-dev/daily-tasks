package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.daniebeler.dailytasks.utils.timeUntilTomorrow
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

@Composable
fun MyMainScreen(
    onOpenSettings: () -> Unit,
    openTomorrow: Boolean,
    onTomorrowOpened: () -> Unit,
    viewModel: MainScreenViewModel = metroViewModel()
) {

    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { 2 }
    var sheet by rememberSaveable(stateSaver = MainSheet.Saver) { mutableStateOf(null) }

    LaunchedEffect(openTomorrow) {
        if (openTomorrow) {
            pagerState.scrollToPage(1)
            onTomorrowOpened()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.refresh()
            // The app may stay open past midnight
            while (true) {
                // At least every minute, as the clock or time zone may be changed meanwhile
                delay(minOf(timeUntilTomorrow(), 1.minutes))
                viewModel.loadNewDay()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            // Screen readers shouldn't reach the pages behind an open sheet
            modifier = if (sheet != null) Modifier.clearAndSetSemantics {} else Modifier,
            // The pages draw behind the status and navigation bar themselves
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets
                .only(WindowInsetsSides.Horizontal)
        ) { paddingValues ->
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> TodayPage(
                        viewModel,
                        onNavigateToTomorrow = { scope.launch { pagerState.animateScrollToPage(1) } },
                        onOpenSettings = onOpenSettings,
                        onOpenSheet = { sheet = it }
                    )

                    1 -> TomorrowPage(
                        viewModel,
                        onNavigateToToday = { scope.launch { pagerState.animateScrollToPage(0) } },
                        onOpenSettings = onOpenSettings,
                        onOpenSheet = { sheet = it }
                    )
                }
            }
        }

        sheet?.let {
            MainSheetContent(sheet = it, viewModel = viewModel, onDismiss = { sheet = null })
        }
    }
}
