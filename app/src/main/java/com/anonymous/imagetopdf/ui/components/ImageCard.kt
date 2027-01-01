package com.anonymous.imagetopdf.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anonymous.imagetopdf.model.ImageItem
import com.anonymous.imagetopdf.ui.theme.AppTheme

@Composable
fun ImageCard(
    item: ImageItem,
    index: Int,
    isFirst: Boolean,
    isLast: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRotate: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column {
            // Thumbnail with index badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(colors.backgroundElement)
            ) {
                AsyncImage(
                    model = item.uri,
                    contentDescription = "Selected image ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = item.rotation.toFloat() }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Action buttons row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardActionButton(
                    icon = Icons.Rounded.ArrowUpward,
                    contentDescription = "Move up",
                    tint = colors.icon,
                    disabledTint = colors.border,
                    background = colors.backgroundElement,
                    enabled = !isFirst,
                    onClick = onMoveUp
                )
                CardActionButton(
                    icon = Icons.Rounded.ArrowDownward,
                    contentDescription = "Move down",
                    tint = colors.icon,
                    disabledTint = colors.border,
                    background = colors.backgroundElement,
                    enabled = !isLast,
                    onClick = onMoveDown
                )
                CardActionButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Rotate 90 degrees",
                    tint = colors.accent,
                    disabledTint = colors.border,
                    background = colors.accentSoft,
                    enabled = true,
                    onClick = onRotate
                )
                CardActionButton(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove image",
                    tint = colors.danger,
                    disabledTint = colors.border,
                    background = colors.dangerSoft,
                    enabled = true,
                    onClick = onRemove
                )
            }
        }
    }
}

@Composable
private fun CardActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    disabledTint: Color,
    background: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else disabledTint,
            modifier = Modifier.size(18.dp)
        )
    }
}
