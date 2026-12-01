package com.example.animalcaremalawi.ui.admin.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ActivityItem(
    val id: String,
    val type: ActivityType,
    val description: String,
    val time: String,
    val userName: String? = null
)

enum class ActivityType {
    BOOKING,
    PAYMENT,
    USER_REGISTRATION,
    APPROVAL,
    REJECTION
}

private fun activityColor(type: ActivityType): Color = when (type) {
    ActivityType.BOOKING -> Color(0xFF10B981)
    ActivityType.PAYMENT -> Color(0xFF3B82F6)
    ActivityType.USER_REGISTRATION -> Color(0xFFF59E0B)
    ActivityType.APPROVAL -> Color(0xFF10B981)
    ActivityType.REJECTION -> Color(0xFFEF4444)
}

private fun activityIcon(type: ActivityType): ImageVector = when (type) {
    ActivityType.BOOKING -> Icons.Default.ShoppingCart
    ActivityType.PAYMENT -> Icons.Default.CheckCircle
    ActivityType.USER_REGISTRATION -> Icons.Default.Person
    ActivityType.APPROVAL -> Icons.Default.CheckCircle
    ActivityType.REJECTION -> Icons.Default.CheckCircle
}

@Composable
fun ActivityFeed(
    activities: List<ActivityItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        activities.forEach { activity ->
            ActivityItemRow(activity)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun ActivityItemRow(
    activity: ActivityItem
) {
    val accent = activityColor(activity.type)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon badge
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = activityIcon(activity.type),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            activity.userName?.let {
                Text(
                    text = "by $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Time chip
        Text(
            text = activity.time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
