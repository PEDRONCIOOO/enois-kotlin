package br.com.enois.feature.feed.ui.feed

import android.content.Context
import android.content.Intent

fun sharePost(context: Context, postId: String) {
    val url = "https://enois.ia.br/post/$postId"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Veja esta publicação no Énóis: $url")
    }
    context.startActivity(Intent.createChooser(intent, "Compartilhar"))
}
