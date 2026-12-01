package ir.miladmedia.sadegi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.miladmedia.sadegi.core.calendar.JalaliCalendar
import ir.miladmedia.sadegi.data.local.TodoEntity
import ir.miladmedia.sadegi.ui.theme.SadegiColors
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MinimalClockWidget(
    screenTimeMinutes: Int,
    showAnalog: Boolean,
    widgetScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    var hour by remember { mutableIntStateOf(0) }
    var minute by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            hour = cal.get(Calendar.HOUR_OF_DAY)
            minute = cal.get(Calendar.MINUTE)
            delay(15_000L)
        }
    }

    val timeText = JalaliCalendar.toPersianDigits("%02d:%02d".format(hour, minute))
    val screenTimeHours = screenTimeMinutes / 60
    val screenTimeMins = screenTimeMinutes % 60
    val screenTimeLabel = JalaliCalendar.toPersianDigits(
        "کارکرد امروز: ${screenTimeHours}س و ${screenTimeMins}د"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(12.dp))
            .background(SadegiColors.PureBlack)
            .padding((16 * widgetScale).dp)
    ) {
        Column {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = (42 * widgetScale).sp),
                color = SadegiColors.PureWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = screenTimeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.GrayDim
            )
        }

        if (showAnalog) {
            Canvas(modifier = Modifier.size((72 * widgetScale).dp)) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    color = SadegiColors.PureWhite,
                    radius = radius - 2f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )

                val minuteAngle = Math.toRadians((minute * 6 - 90).toDouble())
                val hourAngle = Math.toRadians((((hour % 12) * 30 + minute * 0.5) - 90))

                drawLine(
                    color = SadegiColors.PureWhite,
                    start = center,
                    end = Offset(
                        center.x + (radius * 0.5f * cos(hourAngle)).toFloat(),
                        center.y + (radius * 0.5f * sin(hourAngle)).toFloat()
                    ),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = SadegiColors.GrayLight,
                    start = center,
                    end = Offset(
                        center.x + (radius * 0.78f * cos(minuteAngle)).toFloat(),
                        center.y + (radius * 0.78f * sin(minuteAngle)).toFloat()
                    ),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun JalaliCalendarWidget(
    widgetScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliCalendar.today() }
    var monthOffset by remember { mutableIntStateOf(0) }
    val (displayYear, displayMonth) = remember(monthOffset) {
        JalaliCalendar.addMonths(today.year, today.month, monthOffset)
    }
    val daysCount = JalaliCalendar.daysInMonth(displayYear, displayMonth)
    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(12.dp))
            .background(SadegiColors.PureBlack)
            .padding((14 * widgetScale).dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = JalaliCalendar.toPersianDigits(today.formattedFull()),
                style = MaterialTheme.typography.titleMedium,
                color = SadegiColors.PureWhite
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ماه قبل",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.GrayMedium,
                    modifier = Modifier.clickable { monthOffset-- }
                )
                Text(
                    text = "${monthNames[displayMonth - 1]} ${JalaliCalendar.toPersianDigits(displayYear.toString())}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.PureWhite,
                    modifier = Modifier.clickable { monthOffset = 0 }
                )
                Text(
                    text = "ماه بعد",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.GrayMedium,
                    modifier = Modifier.clickable { monthOffset++ }
                )
            }
        }

        today.occasion?.let { occasion ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "مناسبت: $occasion",
                style = MaterialTheme.typography.bodyMedium,
                color = SadegiColors.GrayLight
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = JalaliCalendar.toPersianDigits("تعداد روزهای این ماه: $daysCount روز"),
            style = MaterialTheme.typography.labelSmall,
            color = SadegiColors.GrayDim
        )
    }
}

@Composable
fun TodoWidget(
    todos: List<TodoEntity>,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (TodoEntity) -> Unit,
    onDeleteTodo: (TodoEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(12.dp))
            .background(SadegiColors.PureBlack)
            .padding(14.dp)
    ) {
        Text(
            text = "کارهای امروز",
            style = MaterialTheme.typography.titleMedium,
            color = SadegiColors.PureWhite
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                cursorBrush = SolidColor(SadegiColors.PureWhite),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (draft.isEmpty()) {
                        Text(
                            text = "افزودن کار جدید...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SadegiColors.GrayDim
                        )
                    }
                    inner()
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ثبت",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier.clickable {
                    if (draft.isNotBlank()) {
                        onAddTodo(draft.trim())
                        draft = ""
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        todos.take(5).forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onToggleTodo(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(3.dp))
                            .background(if (item.isDone) SadegiColors.PureWhite else SadegiColors.PureBlack)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (item.isDone) SadegiColors.GrayDim else SadegiColors.PureWhite
                    )
                }
                Text(
                    text = "حذف",
                    style = MaterialTheme.typography.labelSmall,
                    color = SadegiColors.GrayDim,
                    modifier = Modifier.clickable { onDeleteTodo(item) }
                )
            }
        }
    }
}

@Composable
fun BatteryPowerWidget(
    batteryPercent: Int,
    batteryTempCelsius: Float,
    onEnterUltraPowerSaving: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(12.dp))
            .background(SadegiColors.PureBlack)
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = JalaliCalendar.toPersianDigits("باتری: $batteryPercent٪"),
                style = MaterialTheme.typography.titleMedium,
                color = SadegiColors.PureWhite
            )
            Text(
                text = JalaliCalendar.toPersianDigits("دما: %.1f درجه".format(batteryTempCelsius)),
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.GrayDim
            )
        }

        Box(
            modifier = Modifier
                .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(8.dp))
                .clickable(onClick = onEnterUltraPowerSaving)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = "حالت صرفه‌جویی حداکثری",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.PureWhite
            )
        }
    }
}
