package com.example.model

data class ProFeature(
    val id: String,
    val title: String,
    val price: Int,
    val description: String,
    val icon: String,
    var isPurchased: Boolean = false
)

object ProFeatureData {
    val items = listOf(
        ProFeature("emoji_wave", "Emoji Character (Waving Hello)", 100, "Animated character waving hello with emoji expressions.", "👋"),
        ProFeature("face_change", "Instant Face Changer", 199, "Instantly switch between 2-3 distinct facial looks.", "🎭"),
        ProFeature("dog_companion", "Loyal Dog Companion", 299, "A faithful dog character accompanying you everywhere.", "🐕"),
        ProFeature("instant_cloth", "Instant Cloth Changer", 250, "Instantly switch between 4 unique outfit styles.", "🧥"),
        ProFeature("voice_changer", "Voice Changer Pack", 499, "Talk in opposite gender's voice (Boy to Girl / Girl to Boy).", "🎙️"),
        ProFeature("bundle_triple", "Triple Asset Bundle", 567, "Includes Cloth change + Face change + Voice change in one package.", "📦"),
        ProFeature("riding_horse", "Pre-Match Ridable Horse", 968, "Ride and gallop on a horse during the 2-minute pre-match countdown lobby.", "🐎"),
        ProFeature("invisibility_teleport", "Invisibility & Teleport", 2060, "Disappear and teleport anywhere during the pre-match lobby.", "👻")
    )
}
