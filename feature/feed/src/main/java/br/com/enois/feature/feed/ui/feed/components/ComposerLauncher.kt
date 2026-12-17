package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.enois.core.ui.EnoisAvatar
import br.com.enois.core.ui.EnoisCard
import br.com.enois.core.ui.EnoisOutlinedButton

@Composable
fun ComposerLauncher(
    onComposerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EnoisCard(modifier = modifier) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EnoisAvatar(imageUrl = null, name = "Eu", size = 36.dp)
            Spacer(modifier = Modifier.width(12.dp))
            EnoisOutlinedButton(
                text = "Publicar",
                onClick = onComposerClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
