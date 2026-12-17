package br.com.enois.feature.feed.ui.reactions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.enois.core.ui.EnoisTextButton
import br.com.enois.feature.feed.domain.model.ReactionType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReactionPicker(
    currentReaction: String?,
    onReact: (String) -> Unit,
    onRemoveReaction: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        text = {
            Column {
                Text(
                    text = "Reagir",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = 6,
                ) {
                    ReactionType.entries.forEach { reactionType ->
                        val isSelected = reactionType.name == currentReaction
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    if (isSelected) onRemoveReaction() else onReact(reactionType.name)
                                    onDismiss()
                                },
                            shape = CircleShape,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = reactionType.emoji,
                                    fontSize = 24.sp,
                                )
                            }
                        }
                    }
                }
                if (currentReaction != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    EnoisTextButton(
                        text = "Remover reação",
                        onClick = {
                            onRemoveReaction()
                            onDismiss()
                        },
                    )
                }
            }
        },
    )
}
