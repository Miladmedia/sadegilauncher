package ir.miladmedia.sadegi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.core.calendar.JalaliCalendar
import ir.miladmedia.sadegi.core.power.RunningAppInfo
import ir.miladmedia.sadegi.ui.components.AppIconStyle
import ir.miladmedia.sadegi.ui.components.SadegiAppIcon
import ir.miladmedia.sadegi.ui.theme.SadegiColors
import kotlinx.coroutines.delay
import java.util.Calendar

data class EssentialAppUi(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?
)

@Composable
fun UltraPowerSavingScreen(
    essentialApps: List<EssentialAppUi>,
    runningApps: List<RunningAppInfo>,
    onLaunchApp: (String) -> Unit,
    onForceStopSelected: (List<String>) -> Unit,
    onExitUltraPowerSaving: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showForceStopManager by remember { mutableStateOf(false) }
    val selectedForStop = remember { mutableStateMapOf<String, Boolean>() }

    var timeText by remember { mutableStateOf("") }
    val jalaliToday = remember { JalaliCalendar.today() }

    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            timeText = JalaliCalendar.toPersianDigits(
                "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
            )
            delay(15_000L)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SadegiColors.PureBlack)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLarge,
            color = SadegiColors.PureWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = JalaliCalendar.toPersianDigits(jalaliToday.formattedFull()),
            style = MaterialTheme.typography.bodyLarge,
            color = SadegiColors.GrayLight
        )

        Spacer(modifier = Modifier.height(28.dp))

        if (!showForceStopManager) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(essentialApps, key = { it.packageName }) { app ->
                    SadegiAppIcon(
                        label = app.label,
                        iconBitmap = app.icon,
                        style = AppIconStyle.UNFRAMED_MINIMAL,
                        onClick = { onLaunchApp(app.packageName) }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "توقف برنامه‌های پس‌زمینه",
                    style = MaterialTheme.typography.titleMedium,
                    color = SadegiColors.PureWhite
                )
                Text(
                    text = "انتخاب همه",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.GrayLight,
                    modifier = Modifier.clickable {
                        val allChecked = runningApps.all { selectedForStop[it.packageName] == true }
                        runningApps.forEach { selectedForStop[it.packageName] = !allChecked }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(runningApps, key = { it.packageName }) { app ->
                    val checked = selectedForStop[app.packageName] == true
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedForStop[app.packageName] = !checked }
                            .padding(vertical = 6.dp)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { selectedForStop[app.packageName] = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = SadegiColors.PureWhite,
                                checkmarkColor = SadegiColors.PureBlack,
                                uncheckedColor = SadegiColors.GrayDim
                            )
                        )
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SadegiColors.PureWhite
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(8.dp))
                    .clickable {
                        val toStop = selectedForStop.filterValues { it }.keys.toList()
                        onForceStopSelected(toStop)
                        showForceStopManager = false
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "توقف اجباری برنامه‌های انتخاب‌شده",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.PureWhite
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (showForceStopManager) "بازگشت به برنامه‌ها" else "بستن برنامه‌های پس‌زمینه",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.GrayLight,
                modifier = Modifier
                    .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(8.dp))
                    .clickable { showForceStopManager = !showForceStopManager }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )

            Text(
                text = "خروج از حالت صرفه‌جویی",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier
                    .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(8.dp))
                    .clickable(onClick = onExitUltraPowerSaving)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}
