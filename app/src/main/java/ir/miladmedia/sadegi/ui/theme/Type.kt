package ir.miladmedia.sadegi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class SadegiFontChoice {
    VAZIRMATN,
    SHABNAM
}

fun buildSadegiTypography(
    fontChoice: SadegiFontChoice = SadegiFontChoice.VAZIRMATN,
    fontScale: Float = 1.0f,
    lineHeightMultiplier: Float = 1.35f
): Typography {
    // پس از افزودن فایل‌های فونت به res/font می‌توانید FontFamily اختصاصی را جایگزین کنید
    val family = when (fontChoice) {
        SadegiFontChoice.VAZIRMATN -> FontFamily.SansSerif
        SadegiFontChoice.SHABNAM -> FontFamily.SansSerif
    }

    fun scaledStyle(sizeSp: Float, weight: FontWeight): TextStyle {
        val finalSize = (sizeSp * fontScale).sp
        val finalLineHeight = (sizeSp * fontScale * lineHeightMultiplier).sp
        return TextStyle(
            fontFamily = family,
            fontWeight = weight,
            fontSize = finalSize,
            lineHeight = finalLineHeight,
            color = SadegiColors.PureWhite
        )
    }

    return Typography(
        displayLarge = scaledStyle(44f, FontWeight.Bold),
        headlineMedium = scaledStyle(24f, FontWeight.Medium),
        titleLarge = scaledStyle(20f, FontWeight.Medium),
        titleMedium = scaledStyle(16f, FontWeight.Medium),
        bodyLarge = scaledStyle(15f, FontWeight.Normal),
        bodyMedium = scaledStyle(13.5f, FontWeight.Normal),
        labelMedium = scaledStyle(12f, FontWeight.Medium),
        labelSmall = scaledStyle(11f, FontWeight.Normal)
    )
}
