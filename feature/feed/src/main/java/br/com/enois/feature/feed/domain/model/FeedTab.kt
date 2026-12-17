package br.com.enois.feature.feed.domain.model

enum class FeedTab(val apiValue: String, val label: String) {
    FOR_YOU("FOR_YOU", "Pra você"),
    ALL("ALL", "Recentes"),
    TRENDING("TRENDING", "Em alta"),
    UNSEEN("UNSEEN", "Não vistos"),
}
