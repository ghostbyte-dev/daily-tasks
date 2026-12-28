package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.daniebeler.dailytasks.utils.imeAwareInsets
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch

@Composable
fun MyMainScreen(
    onOpenSettings: () -> Unit,
    viewModel: MainScreenViewModel = metroViewModel()
) {

    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { 2 }

    Scaffold(
        // The pages draw behind the status and navigation bar themselves
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets
            .only(WindowInsetsSides.Horizontal),
        content = { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .fillMaxSize()
                .imeAwareInsets()
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> TodayPage(
                        viewModel,
                        onNavigateToTomorrow = { scope.launch { pagerState.animateScrollToPage(1) } },
                        onOpenSettings = onOpenSettings)

                    1 -> TomorrowPage(
                        viewModel,
                        onNavigateToToday = { scope.launch { pagerState.animateScrollToPage(0) } },
                        onOpenSettings = onOpenSettings)
                }
            }
        }
    })
}
