package ir.miladmedia.sadegi.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val AmoledColorScheme = darkColorScheme(
    primary = SadegiColors.PureWhite,
    onPrimary = SadegiColors.PureBlack,
    secondary = SadegiColors.GrayLight,
    onSecondary = SadegiColors.PureBlack,
    background = SadegiColors.PureBlack,
    onBackground = SadegiColors.PureWhite,
    surface = SadegiColors.PureBlack,
    onSurface = SadegiColors.PureWhite,
    surfaceVariant = SadegiColors.PureBlack,
    onSurfaceVariant = SadegiColors.GrayMedium,
    outline = SadegiColors.HairlineBorder,
    error = SadegiColors.PureWhite,
    onError = SadegiColors.PureBlack
)

val LocalUltraPowerSaving = staticCompositionLocalOf { false }

@Composable
fun <T> sadegiAnimationSpec(
    durationMillis: Int = 360,
    easing: Easing = FastOutSlowInEasing
): AnimationSpec<T> {
    val isUltraSaving = LocalUltraPowerSaving.current
    return if (isUltraSaving) snap() else tween(durationMillis = durationMillis, easing = easing)
}

@Composable
fun SadegiTheme(
    isRtl: Boolean = true,
    fontChoice: SadegiFontChoice = SadegiFontChoice.VAZIRMATN,
    fontScale: Float = 1.0f,
    lineHeightMultiplier: Float = 1.35f,
    isUltraPowerSaving: Boolean = false,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildSadegiTypography(
        fontChoice = fontChoice,
        fontScale = fontScale,
        lineHeightMultiplier = lineHeightMultiplier
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalUltraPowerSaving provides isUltraPowerSaving
    ) {
        MaterialTheme(
            colorScheme = AmoledColorScheme,
            typography = typography,
            content = content
        )
    }
}
