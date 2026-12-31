package com.daniebeler.dailytasks.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.geist_variable
import org.jetbrains.compose.resources.Font

@Composable
internal fun appTypography(): Typography {
    val normal = Font(Res.font.geist_variable, weight = FontWeight.Normal)
    val semiBold = Font(Res.font.geist_variable, weight = FontWeight.SemiBold)
    val bold = Font(Res.font.geist_variable, weight = FontWeight.Bold)

    return remember(normal, semiBold, bold) {
        val geist = FontFamily(normal, semiBold, bold)
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = geist),
            displayMedium = base.displayMedium.copy(fontFamily = geist),
            displaySmall = base.displaySmall.copy(fontFamily = geist),
            headlineLarge = base.headlineLarge.copy(fontFamily = geist),
            headlineMedium = base.headlineMedium.copy(fontFamily = geist),
            headlineSmall = base.headlineSmall.copy(fontFamily = geist),
            titleLarge = base.titleLarge.copy(fontFamily = geist),
            titleMedium = base.titleMedium.copy(fontFamily = geist),
            titleSmall = base.titleSmall.copy(fontFamily = geist),
            bodyLarge = base.bodyLarge.copy(fontFamily = geist),
            bodyMedium = base.bodyMedium.copy(fontFamily = geist),
            bodySmall = base.bodySmall.copy(fontFamily = geist),
            labelLarge = base.labelLarge.copy(fontFamily = geist),
            labelMedium = base.labelMedium.copy(fontFamily = geist),
            labelSmall = base.labelSmall.copy(fontFamily = geist)
        )
    }
}
