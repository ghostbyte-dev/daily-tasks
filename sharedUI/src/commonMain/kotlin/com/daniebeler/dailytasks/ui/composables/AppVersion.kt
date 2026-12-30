package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable

/** The version name of the installed app, such as "2.0.1". */
@Composable
expect fun appVersionName(): String
