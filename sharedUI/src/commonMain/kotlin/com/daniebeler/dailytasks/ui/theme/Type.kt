package com.daniebeler.dailytasks.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.inter
import org.jetbrains.compose.resources.Font

@Composable
internal fun appTypography(): Typography {
    val font = Font(
        Res.font.inter,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    )
    return remember(font) {
        val inter = FontFamily(font)
        Typography(
            titleMedium = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp
            )
        )
    }
}
