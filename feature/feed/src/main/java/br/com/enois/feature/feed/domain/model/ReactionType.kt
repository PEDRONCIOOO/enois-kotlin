package br.com.enois.feature.feed.domain.model

enum class ReactionType(val emoji: String, val label: String) {
    LIKE("👍", "Curtir"), LOVE("❤️", "Amei"), LAUGH("😂", "Haha"),
    WOW("😮", "Uau"), SAD("😢", "Triste"), ANGRY("😡", "Grr"),
    FIRE("🔥", "Fogo"), CLAP("👏", "Palmas"), INSIGHTFUL("💡", "Genial"),
    SUPPORT("🤝", "Apoio"), CELEBRATE("🎉", "Celebrar"), THANKS("🙏", "Obrigado"),
}
