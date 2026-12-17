package br.com.enois.feature.feed.ui.reactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.com.enois.core.ui.EnoisAvatar
import br.com.enois.feature.feed.data.dto.ReactionUserDto
import br.com.enois.feature.feed.data.dto.ReactionsListDto
import br.com.enois.feature.feed.domain.model.ReactionType

@Composable
fun ReactionsDialog(
    reactionsData: ReactionsListDto?,
    isLoading: Boolean,
    currentUserId: String?,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf("all") }

    val tabs = remember(reactionsData) {
        reactionsData?.summary?.entries
            ?.sortedByDescending { it.value }
            ?.map { it.key to it.value }
            ?: emptyList()
    }

    val filteredReactions = remember(reactionsData, selectedTab) {
        val all = reactionsData?.reactions ?: emptyList()
        if (selectedTab == "all") all else all.filter { it.type == selectedTab }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Quem reagiu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // "Todas" tab
                    ReactionTab(
                        label = "Todas",
                        icon = { Icon(Icons.Outlined.People, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        count = reactionsData?.reactions?.size?.toLong() ?: 0,
                        selected = selectedTab == "all",
                        onClick = { selectedTab = "all" },
                    )

                    // Per-emoji tabs
                    tabs.forEach { (type, count) ->
                        val emoji = ReactionType.entries.find { it.name == type }?.emoji ?: type
                        ReactionTab(
                            label = null,
                            icon = { Text(emoji, fontSize = 14.sp) },
                            count = count,
                            selected = selectedTab == type,
                            onClick = { selectedTab = type },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                // Content
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                } else if (filteredReactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nenhuma reação",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(filteredReactions, key = { "${it.userId}_${it.type}" }) { reaction ->
                            ReactionUserItem(
                                reaction = reaction,
                                isCurrentUser = reaction.userId == currentUserId,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReactionTab(
    label: String?,
    icon: @Composable () -> Unit,
    count: Long,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            icon()
            if (label != null) {
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
            Text(
                "$count",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ReactionUserItem(
    reaction: ReactionUserDto,
    isCurrentUser: Boolean,
) {
    val emoji = ReactionType.entries.find { it.name == reaction.type }?.emoji ?: reaction.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EnoisAvatar(
            imageUrl = reaction.userAvatar,
            name = reaction.userName ?: reaction.userId,
            size = 36.dp,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reaction.userName ?: reaction.userId,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isCurrentUser) {
                Text(
                    text = "Você",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (reaction.userUsername != null) {
                Text(
                    text = "@${reaction.userUsername}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(emoji, fontSize = 20.sp)
    }
}
