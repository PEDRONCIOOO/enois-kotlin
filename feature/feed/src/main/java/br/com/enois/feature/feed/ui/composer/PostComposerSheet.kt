package br.com.enois.feature.feed.ui.composer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.enois.core.ui.EnoisButton
import br.com.enois.core.ui.EnoisPill
import br.com.enois.core.ui.ErrorBanner
import br.com.enois.feature.feed.domain.model.PostType

private val composerTypes = listOf(
    PostType.INSIGHT,
    PostType.QUESTION,
    PostType.PROJECT,
    PostType.NEWS,
    PostType.TUTORIAL,
    PostType.DIVERTIDO,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostComposerSheet(
    onDismiss: () -> Unit,
    onPostPublished: () -> Unit,
    viewModel: PostComposerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.published) {
        if (state.published) onPostPublished()
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Nova publicação",
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                composerTypes.forEachIndexed { index, type ->
                    EnoisPill(
                        label = type.label,
                        selected = state.selectedType == type,
                        onClick = { viewModel.onTypeSelected(type) },
                        modifier = if (index < composerTypes.lastIndex) Modifier.padding(end = 8.dp) else Modifier,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.content,
                onValueChange = viewModel::onContentChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                placeholder = { Text("O que você está pensando?") },
                maxLines = Int.MAX_VALUE,
            )

            if (state.error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                ErrorBanner(message = state.error!!)
            }

            Spacer(modifier = Modifier.height(24.dp))

            EnoisButton(
                text = if (state.isPublishing) "Publicando..." else "Publicar",
                onClick = viewModel::publish,
                enabled = !state.isPublishing && state.content.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
