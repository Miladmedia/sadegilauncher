package ir.miladmedia.sadegi.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.core.preferences.SadegiSettingsState
import ir.miladmedia.sadegi.ui.components.AppIconStyle
import ir.miladmedia.sadegi.ui.theme.SadegiColors

@Composable
fun SettingsAboutScreen(
    settings: SadegiSettingsState,
    onFontScaleChange: (Float) -> Unit,
    onWidgetScaleChange: (Float) -> Unit,
    onIconStyleChange: (AppIconStyle) -> Unit,
    onPureBlackBgChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SadegiColors.PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تنظیمات سادگی",
                style = MaterialTheme.typography.titleLarge,
                color = SadegiColors.PureWhite
            )
            Text(
                text = "بازگشت",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier
                    .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(6.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("اندازه فونت", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = settings.fontScale,
            onValueChange = onFontScaleChange,
            valueRange = 0.85f..1.35f,
            colors = SliderDefaults.colors(
                thumbColor = SadegiColors.PureWhite,
                activeTrackColor = SadegiColors.PureWhite,
                inactiveTrackColor = SadegiColors.HairlineBorder
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("اندازه ویجت‌ها", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = settings.widgetScale,
            onValueChange = onWidgetScaleChange,
            valueRange = 0.85f..1.25f,
            colors = SliderDefaults.colors(
                thumbColor = SadegiColors.PureWhite,
                activeTrackColor = SadegiColors.PureWhite,
                inactiveTrackColor = SadegiColors.HairlineBorder
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("پس‌زمینه مشکی مطلق (بدون تصویر زمینه)", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = settings.usePureBlackBackground,
                onCheckedChange = onPureBlackBgChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SadegiColors.PureBlack,
                    checkedTrackColor = SadegiColors.PureWhite
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("سبک آیکون‌ها", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                AppIconStyle.FRAMED_CIRCLE to "قاب دایره‌ای",
                AppIconStyle.FRAMED_SQUARE to "قاب مربعی",
                AppIconStyle.UNFRAMED_MINIMAL to "بدون قاب"
            ).forEach { (style, title) ->
                val selected = settings.iconStyle == style
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) SadegiColors.PureBlack else SadegiColors.PureWhite,
                    modifier = Modifier
                        .background(
                            if (selected) SadegiColors.PureWhite else SadegiColors.PureBlack,
                            RoundedCornerShape(6.dp)
                        )
                        .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(6.dp))
                        .clickable { onIconStyleChange(style) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("فعال‌سازی مجوزهای سیستمی (HyperOS 2)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        val permissionButtons = listOf(
            "دسترس‌پذیری (قفل صفحه و توقف برنامه)" to Settings.ACTION_ACCESSIBILITY_SETTINGS,
            "دسترسی اعلان‌ها (پنل مینیمال)" to Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
            "آمار استفاده (Screen Time)" to Settings.ACTION_USAGE_ACCESS_SETTINGS
        )
        permissionButtons.forEach { (label, action) ->
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                    .padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Text("درباره لانچر سادگی", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "طراحی و توسعه توسط میلاد مدیا (Milad Media) برای آرامش بصری و صرفه‌جویی حداکثری باتری.",
                style = MaterialTheme.typography.bodyMedium,
                color = SadegiColors.GrayLight
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "milad-media.ir",
                style = MaterialTheme.typography.titleMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier.clickable {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://milad-media.ir"))
                    context.startActivity(intent)
                }
            )
        }
    }
}
