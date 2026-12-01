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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.service.SadegiNotification
import ir.miladmedia.sadegi.ui.theme.SadegiColors

@Composable
fun NotificationPanelSheet(
    notifications: List<SadegiNotification>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SadegiColors.PureBlack)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اعلان‌ها",
                style = MaterialTheme.typography.titleLarge,
                color = SadegiColors.PureWhite
            )
            Text(
                text = "بستن",
                style = MaterialTheme.typography.labelMedium,
                color = SadegiColors.PureWhite,
                modifier = Modifier
                    .border(1.dp, SadegiColors.PureWhite, RoundedCornerShape(6.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (notifications.isEmpty()) {
            Text(
                text = "اعلان فعالی وجود ندارد.",
                style = MaterialTheme.typography.bodyLarge,
                color = SadegiColors.GrayDim
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications, key = { it.key }) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SadegiColors.HairlineBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = SadegiColors.PureWhite
                        )
                        if (item.text.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SadegiColors.GrayLight
                            )
                        }
                    }
                }
            }
        }
    }
}
