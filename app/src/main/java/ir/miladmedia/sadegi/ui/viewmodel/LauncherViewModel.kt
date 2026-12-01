package ir.miladmedia.sadegi.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.miladmedia.sadegi.core.graphics.MonochromeEngine
import ir.miladmedia.sadegi.core.power.AppUsageRepository
import ir.miladmedia.sadegi.core.power.ForceStopQueue
import ir.miladmedia.sadegi.core.power.RunningAppInfo
import ir.miladmedia.sadegi.core.preferences.SadegiPreferences
import ir.miladmedia.sadegi.core.preferences.SadegiSettingsState
import ir.miladmedia.sadegi.data.local.SadegiDatabase
import ir.miladmedia.sadegi.data.local.TodoEntity
import ir.miladmedia.sadegi.data.model.AppCategory
import ir.miladmedia.sadegi.data.model.AppItem
import ir.miladmedia.sadegi.service.SadegiNotificationListener
import ir.miladmedia.sadegi.ui.components.AppIconStyle
import ir.miladmedia.sadegi.ui.screens.EssentialAppUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = SadegiPreferences(application)
    private val todoDao = SadegiDatabase.getInstance(application).todoDao()
    private val usageRepo = AppUsageRepository(application)

    val settings: StateFlow<SadegiSettingsState> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SadegiSettingsState())

    val todos: StateFlow<List<TodoEntity>> = todoDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps.asStateFlow()

    private val _wallpaper = MutableStateFlow<ImageBitmap?>(null)
    val wallpaper: StateFlow<ImageBitmap?> = _wallpaper.asStateFlow()

    private val _screenTimeMinutes = MutableStateFlow(0)
    val screenTimeMinutes: StateFlow<Int> = _screenTimeMinutes.asStateFlow()

    private val _runningApps = MutableStateFlow<List<RunningAppInfo>>(emptyList())
    val runningApps: StateFlow<List<RunningAppInfo>> = _runningApps.asStateFlow()

    private val _batteryPercent = MutableStateFlow(100)
    val batteryPercent: StateFlow<Int> = _batteryPercent.asStateFlow()

    private val _batteryTemp = MutableStateFlow(30f)
    val batteryTemp: StateFlow<Float> = _batteryTemp.asStateFlow()

    init {
        loadApps()
        refreshWallpaper()
        refreshPowerAndUsage()
    }

    fun loadApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val pm = ctx.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, 0)
            val loaded = resolved
                .filter { it.activityInfo.packageName != ctx.packageName }
                .map { info ->
                    val pkg = info.activityInfo.packageName
                    val label = info.loadLabel(pm).toString()
                    val monoIcon = MonochromeEngine.toMonochromeIcon(info.loadIcon(pm))
                    AppItem(
                        packageName = pkg,
                        label = label,
                        icon = monoIcon,
                        category = AppItem.inferCategory(pkg, label)
                    )
                }
                .sortedBy { it.label }
            _apps.value = loaded

            if (settings.value.essentialPackages.isEmpty()) {
                val defaults = loaded.take(6).map { it.packageName }.toSet()
                prefs.setEssentialPackages(defaults)
                SadegiNotificationListener.essentialPackages = defaults
            }
        }
    }

    fun refreshWallpaper() {
        viewModelScope.launch {
            _wallpaper.value = MonochromeEngine.loadHighContrastWallpaper(getApplication())
        }
    }

    fun refreshPowerAndUsage() {
        viewModelScope.launch(Dispatchers.IO) {
            _screenTimeMinutes.value = runCatching { usageRepo.getTodayScreenTimeMinutes() }.getOrDefault(0)
            _runningApps.value = runCatching { usageRepo.getStoppableBackgroundApps() }.getOrDefault(emptyList())

            val intent = getApplication<Application>().registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            intent?.let {
                val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
                val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                _batteryPercent.value = (level * 100) / scale.coerceAtLeast(1)
                _batteryTemp.value = it.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) / 10f
            }
        }
    }

    fun launchApp(packageName: String) {
        val ctx = getApplication<Application>()
        val intent = ctx.packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
    }

    fun addTodo(title: String) {
        viewModelScope.launch { todoDao.insert(TodoEntity(title = title)) }
    }

    fun toggleTodo(item: TodoEntity) {
        viewModelScope.launch { todoDao.update(item.copy(isDone = !item.isDone)) }
    }

    fun deleteTodo(item: TodoEntity) {
        viewModelScope.launch { todoDao.delete(item) }
    }

    fun setUltraPowerSaving(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setUltraPowerSaving(enabled)
            SadegiNotificationListener.isUltraSavingEnabled = enabled
            SadegiNotificationListener.essentialPackages = settings.value.essentialPackages
            if (enabled) refreshPowerAndUsage()
        }
    }

    fun forceStopPackages(packages: List<String>) {
        ForceStopQueue.start(getApplication(), packages)
    }

    fun getEssentialAppsUi(): List<EssentialAppUi> {
        val essentialSet = settings.value.essentialPackages
        return _apps.value
            .filter { it.packageName in essentialSet }
            .ifEmpty { _apps.value.take(6) }
            .map { EssentialAppUi(it.packageName, it.label, it.icon) }
    }

    fun updateFontScale(scale: Float) = viewModelScope.launch { prefs.setFontScale(scale) }
    fun updateWidgetScale(scale: Float) = viewModelScope.launch { prefs.setWidgetScale(scale) }
    fun updateIconStyle(style: AppIconStyle) = viewModelScope.launch { prefs.setIconStyle(style) }
    fun updatePureBlackBg(pureBlack: Boolean) = viewModelScope.launch { prefs.setPureBlackBackground(pureBlack) }
}
