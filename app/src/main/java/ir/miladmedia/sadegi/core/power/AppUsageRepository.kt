package ir.miladmedia.sadegi.core.power

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import java.util.Calendar

data class RunningAppInfo(
    val packageName: String,
    val appName: String,
    val lastTimeUsed: Long,
    val foregroundMinutesToday: Int
)

class AppUsageRepository(private val context: Context) {

    fun getTodayScreenTimeMinutes(): Int {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            cal.timeInMillis,
            System.currentTimeMillis()
        ) ?: return 0

        val totalMs = stats.sumOf { it.totalTimeInForeground }
        return (totalMs / 60_000L).toInt()
    }

    fun getStoppableBackgroundApps(): List<RunningAppInfo> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val pm = context.packageManager
        val now = System.currentTimeMillis()
        val windowStart = now - 6 * 60 * 60 * 1000L

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, windowStart, now)
            ?: return emptyList()

        return stats
            .filter { it.packageName != context.packageName && it.lastTimeUsed > windowStart }
            .distinctBy { it.packageName }
            .mapNotNull { stat ->
                try {
                    val appInfo = pm.getApplicationInfo(stat.packageName, 0)
                    val isSystemCore = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    if (isSystemCore) return@mapNotNull null

                    RunningAppInfo(
                        packageName = stat.packageName,
                        appName = pm.getApplicationLabel(appInfo).toString(),
                        lastTimeUsed = stat.lastTimeUsed,
                        foregroundMinutesToday = (stat.totalTimeInForeground / 60_000L).toInt()
                    )
                } catch (_: PackageManager.NameNotFoundException) {
                    null
                }
            }
            .sortedByDescending { it.lastTimeUsed }
    }
}
