package ir.miladmedia.sadegi.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.data.model.AppCategory
import ir.miladmedia.sadegi.data.model.AppItem
import ir.miladmedia.sadegi.ui.components.AppIconStyle
import ir.miladmedia.sadegi.ui.components.SadegiAppIcon
import ir.miladmedia.sadegi.ui.theme.SadegiColors

@Composable
fun AppDrawerScreen(
    apps: List<AppItem>,
    iconStyle: AppIconStyle,
    initialSearchFocused: Boolean,
    onLaunchApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var categorizedMode by remember { mutableStateOf(false) }

    val filtered = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps
        else apps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SadegiColors.PureBlack)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "برنامه‌ها",
                style = MaterialTheme.typography.titleLarge,
                color = SadegiColors.PureWhite
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (categorizedMode) "الفبایی" else "دسته‌بندی",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.GrayLight,
                    modifier = Modifier
                        .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(6.dp))
                        .clickable { categorizedMode = !categorizedMode }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Text(
                    text = "تنظیمات",
                    style = MaterialTheme.typography.labelMedium,
                    color = SadegiColors.PureWhite,
                    modifier = Modifier
                        .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            cursorBrush = SolidColor(SadegiColors.PureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            decorationBox = { inner ->
                if (searchQuery.isEmpty()) {
                    Text(
                        text = if (initialSearchFocused) "جستجوی سریع برنامه..." else "جستجو در برنامه‌ها...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SadegiColors.GrayDim
                    )
                }
                inner()
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            if (!categorizedMode) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(vertical = 8.dp)
                    ) {
                        SadegiAppIcon(
                            label = "",
                            iconBitmap = app.icon,
                            style = iconStyle,
                            iconSize = 42.dp,
                            onClick = { onLaunchApp(app.packageName) }
                        )
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SadegiColors.PureWhite
                        )
                    }
                }
            } else {
                AppCategory.entries.forEach { cat ->
                    val group = filtered.filter { it.category == cat }
                    if (group.isNotEmpty()) {
                        item(key = "header_${cat.name}") {
                            Text(
                                text = cat.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = SadegiColors.GrayMedium,
                                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                            )
                        }
                        items(group, key = { it.packageName }) { app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLaunchApp(app.packageName) }
                                    .padding(vertical = 6.dp)
                            ) {
                                SadegiAppIcon(
                                    label = "",
                                    iconBitmap = app.icon,
                                    style = iconStyle,
                                    iconSize = 40.dp,
                                    onClick = { onLaunchApp(app.packageName) }
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SadegiColors.PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
