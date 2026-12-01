package ir.miladmedia.sadegi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.core.calendar.JalaliCalendar
import ir.miladmedia.sadegi.service.SadegiAccessibilityService
import ir.miladmedia.sadegi.service.SadegiNotificationListener
import ir.miladmedia.sadegi.ui.components.BatteryPowerWidget
import ir.miladmedia.sadegi.ui.components.JalaliCalendarWidget
import ir.miladmedia.sadegi.ui.components.MinimalClockWidget
import ir.miladmedia.sadegi.ui.components.TodoWidget
import ir.miladmedia.sadegi.ui.screens.AppDrawerScreen
import ir.miladmedia.sadegi.ui.screens.NotificationPanelSheet
import ir.miladmedia.sadegi.ui.screens.SettingsAboutScreen
import ir.miladmedia.sadegi.ui.screens.UltraPowerSavingScreen
import ir.miladmedia.sadegi.ui.theme.SadegiColors
import ir.miladmedia.sadegi.ui.theme.SadegiTheme
import ir.miladmedia.sadegi.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settings by viewModel.settings.collectAsState()
            val apps by viewModel.apps.collectAsState()
            val todos by viewModel.todos.collectAsState()
            val wallpaper by viewModel.wallpaper.collectAsState()
            val screenTime by viewModel.screenTimeMinutes.collectAsState()
            val runningApps by viewModel.runningApps.collectAsState()
            val batteryPercent by viewModel.batteryPercent.collectAsState()
            val batteryTemp by viewModel.batteryTemp.collectAsState()
            val notifications by SadegiNotificationListener.notifications.collectAsState()

            var showNotifications by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var searchFocused by remember { mutableStateOf(false) }

            SadegiTheme(
                isRtl = settings.isRtl,
                fontChoice = settings.fontChoice,
                fontScale = settings.fontScale,
                lineHeightMultiplier = settings.lineHeightMultiplier,
                isUltraPowerSaving = settings.isUltraPowerSaving
            ) {
                when {
                    settings.isUltraPowerSaving -> {
                        UltraPowerSavingScreen(
                            essentialApps = viewModel.getEssentialAppsUi(),
                            runningApps = runningApps,
                            onLaunchApp = viewModel::launchApp,
                            onForceStopSelected = viewModel::forceStopPackages,
                            onExitUltraPowerSaving = { viewModel.setUltraPowerSaving(false) }
                        )
                    }

                    showSettings -> {
                        SettingsAboutScreen(
                            settings = settings,
                            onFontScaleChange = viewModel::updateFontScale,
                            onWidgetScaleChange = viewModel::updateWidgetScale,
                            onIconStyleChange = viewModel::updateIconStyle,
                            onPureBlackBgChange = viewModel::updatePureBlackBg,
                            onBack = { showSettings = false }
                        )
                    }

                    showNotifications -> {
                        NotificationPanelSheet(
                            notifications = notifications,
                            onClose = { showNotifications = false }
                        )
                    }

                    else -> {
                        val pagerState = rememberPagerState(pageCount = { 2 })
                        val scope = rememberCoroutineScope()

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SadegiColors.PureBlack)
                        ) {
                            if (!settings.usePureBlackBackground && wallpaper != null) {
                                Image(
                                    bitmap = wallpaper!!,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    alpha = 0.35f
                                )
                            }

                            HorizontalPager(state = pagerState) { page ->
                                if (page == 0) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(Unit) {
                                                detectTapGestures(
                                                    onDoubleTap = {
                                                        SadegiAccessibilityService.instance?.lockScreen()
                                                    }
                                                )
                                            }
                                            .pointerInput(Unit) {
                                                detectVerticalDragGestures { _, dragAmount ->
                                                    if (dragAmount > 40f) {
                                                        showNotifications = true
                                                    } else if (dragAmount < -40f) {
                                                        searchFocused = true
                                                        scope.launch { pagerState.animateScrollToPage(1) }
                                                    }
                                                }
                                            }
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 18.dp, vertical = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "سادگی",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SadegiColors.GrayDim
                                            )
                                            Text(
                                                text = JalaliCalendar.toPersianDigits("$batteryPercent٪"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SadegiColors.GrayLight
                                            )
                                        }

                                        MinimalClockWidget(
                                            screenTimeMinutes = screenTime,
                                            showAnalog = settings.showAnalogClock,
                                            widgetScale = settings.widgetScale
                                        )

                                        JalaliCalendarWidget(widgetScale = settings.widgetScale)

                                        TodoWidget(
                                            todos = todos,
                                            onAddTodo = viewModel::addTodo,
                                            onToggleTodo = viewModel::toggleTodo,
                                            onDeleteTodo = viewModel::deleteTodo
                                        )

                                        BatteryPowerWidget(
                                            batteryPercent = batteryPercent,
                                            batteryTempCelsius = batteryTemp,
                                            onEnterUltraPowerSaving = { viewModel.setUltraPowerSaving(true) }
                                        )

                                        Spacer(modifier = Modifier.height(24.dp))
                                    }
                                } else {
                                    AppDrawerScreen(
                                        apps = apps,
                                        iconStyle = settings.iconStyle,
                                        initialSearchFocused = searchFocused,
                                        onLaunchApp = viewModel::launchApp,
                                        onOpenSettings = { showSettings = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
