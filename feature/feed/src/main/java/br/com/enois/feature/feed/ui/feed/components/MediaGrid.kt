package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import br.com.enois.feature.feed.domain.model.Media
import coil3.compose.AsyncImage

@Composable
fun MediaGrid(
    media: List<Media>,
    modifier: Modifier = Modifier,
) {
    if (media.isEmpty()) return

    val shape = RoundedCornerShape(12.dp)

    Column(modifier = modifier) {
        when (media.size) {
            1 -> {
                MediaItem(
                    media = media[0],
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .clip(shape),
                )
            }
            2 -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MediaItem(
                        media = media[0],
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .clip(shape),
                    )
                    MediaItem(
                        media = media[1],
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .clip(shape),
                    )
                }
            }
            else -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MediaItem(
                        media = media[0],
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .clip(shape),
                    )
                    Box(modifier = Modifier.weight(1f).height(200.dp).clip(shape)) {
                        MediaItem(
                            media = media[1],
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (media.size > 2) {
                            val remaining = media.size - 2
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "+$remaining",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaItem(
    media: Media,
    modifier: Modifier = Modifier,
) {
    val isVideo = media.mimeType?.startsWith("video/") == true

    if (isVideo) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Video",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        AsyncImage(
            model = media.url,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    }
}
