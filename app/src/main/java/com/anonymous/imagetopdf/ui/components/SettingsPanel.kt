package com.anonymous.imagetopdf.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StayCurrentLandscape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anonymous.imagetopdf.model.CompressionMode
import com.anonymous.imagetopdf.model.CompressionQuality
import com.anonymous.imagetopdf.model.Orientation
import com.anonymous.imagetopdf.model.PageSize
import com.anonymous.imagetopdf.model.PdfConfig
import com.anonymous.imagetopdf.ui.theme.AppTheme

@Composable
fun SettingsPanel(
    config: PdfConfig,
    onConfigChange: (PdfConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "PDF Settings",
                    color = colors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            SettingRow(label = "Page Size", icon = Icons.Outlined.Description) {
                SegmentedControl(
                    options = PageSize.entries,
                    labelOf = { it.label },
                    selected = config.pageSize,
                    onSelect = { onConfigChange(config.copy(pageSize = it)) }
                )
            }

            SettingRow(label = "Orientation", icon = Icons.Outlined.StayCurrentLandscape) {
                SegmentedControl(
                    options = Orientation.entries,
                    labelOf = { it.label },
                    selected = config.orientation,
                    enabled = config.pageSize != PageSize.FitImage,
                    onSelect = { onConfigChange(config.copy(orientation = it)) }
                )
            }

            SettingRow(label = "Compression", icon = Icons.Outlined.Memory) {
                SegmentedControl(
                    options = CompressionMode.entries,
                    labelOf = { it.label },
                    selected = config.compressionMode,
                    onSelect = { onConfigChange(config.copy(compressionMode = it)) }
                )
            }

            SettingRow(label = "Quality", icon = Icons.Outlined.AutoAwesome) {
                SegmentedControl(
                    options = CompressionQuality.entries,
                    labelOf = { it.label },
                    selected = config.quality,
                    enabled = config.compressionMode != CompressionMode.Origin,
                    onSelect = { onConfigChange(config.copy(quality = it)) }
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    label: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        content()
    }
}

@Composable
private fun <T> SegmentedControl(
    options: List<T>,
    labelOf: (T) -> String,
    selected: T,
    enabled: Boolean = true,
    onSelect: (T) -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.backgroundElement)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isActive = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (enabled) 1f else 0.4f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isActive) colors.accent else Color.Transparent)
                    .clickable(enabled = enabled) { onSelect(option) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelOf(option),
                    color = if (isActive) Color.White else colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
