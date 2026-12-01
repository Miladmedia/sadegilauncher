package ir.miladmedia.sadegi.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.miladmedia.sadegi.ui.theme.SadegiColors

enum class AppIconStyle {
    FRAMED_CIRCLE,
    FRAMED_SQUARE,
    UNFRAMED_MINIMAL
}

@Composable
fun SadegiAppIcon(
    label: String,
    iconBitmap: ImageBitmap?,
    style: AppIconStyle,
    iconSize: Dp = 56.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        val frameShape = when (style) {
            AppIconStyle.FRAMED_CIRCLE -> CircleShape
            AppIconStyle.FRAMED_SQUARE -> RoundedCornerShape(14.dp)
            AppIconStyle.UNFRAMED_MINIMAL -> RectangleShape
        }

        val boxModifier = when (style) {
            AppIconStyle.UNFRAMED_MINIMAL -> Modifier.size(iconSize)
            else -> Modifier
                .size(iconSize)
                .clip(frameShape)
                .background(SadegiColors.PureBlack)
                .border(1.dp, SadegiColors.PureWhite.copy(alpha = 0.75f), frameShape)
                .padding(10.dp)
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = boxModifier
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = label,
                    modifier = Modifier.size(if (style == AppIconStyle.UNFRAMED_MINIMAL) iconSize else iconSize - 20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SadegiColors.GrayLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
