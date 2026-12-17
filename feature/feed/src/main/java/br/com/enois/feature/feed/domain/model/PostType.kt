package br.com.enois.feature.feed.domain.model

enum class PostType(val label: String) {
    INSIGHT("Insight"), QUESTION("Pergunta"), PROJECT("Projeto"),
    OPPORTUNITY("Oportunidade"), NEWS("Notícia"), TUTORIAL("Tutorial"),
    REVIEW("Review"), DIVERTIDO("Divertido"), POLL("Enquete"),
    ARTICLE("Artigo"), COMPLAINT("Reclamação"), MOMENT("Momento"), UNKNOWN("Post");

    companion object {
        fun from(value: String?): PostType = entries.find { it.name == value } ?: UNKNOWN
    }
}
