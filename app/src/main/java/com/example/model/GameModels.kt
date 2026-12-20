package com.example.model

data class ParentCouple(
    val id: Int,
    val femaleName: String,
    val maleName: String
)

enum class RequestStatus {
    NONE,
    REQUEST_SENT,
    CONNECTED,
    FRIEND,
    BLOCKED
}

data class OnlinePlayer(
    val id: String,
    val name: String,
    val rank: String,
    val characterLabel: String = "Villager",
    val isOnline: Boolean = true,
    val status: RequestStatus = RequestStatus.NONE,
    val lastMessage: String? = null
)

data class TeamMember(
    val id: Int,
    val name: String,
    val role: String,
    val isOnline: Boolean = true,
    val isMuted: Boolean = false,
    val isReady: Boolean = false
)

data class WalletTransaction(
    val id: String,
    val label: String,
    val prevBalance: Double,
    val delta: Double,
    val newBalance: Double
)

data class ProStoreItem(
    val id: String,
    val name: String,
    val displayTitle: String,
    val price: Int,
    val icon: String,
    val description: String,
    val bundleIds: List<String> = emptyList()
)

data class GameSettings(
    val graphics: String = "Medium",
    val soundVolume: Float = 0.8f,
    val musicVolume: Float = 0.6f,
    val voiceVolume: Float = 0.85f,
    val cameraSensitivity: Float = 0.6f,
    val controlSensitivity: Float = 0.6f,
    val fpsTarget: Int = 60,
    val language: String = "Hindi",
    val allowFriendRequests: Boolean = true
)

data class WorldEndingInfo(
    val title: String,
    val subtitle: String,
    val type: String, // "HEAVEN", "MIDDLE", "HELL"
    val rewardText: String
)

object GameData {
    val parentCouples = listOf(
        ParentCouple(1, "Anisha", "Prem"),
        ParentCouple(2, "Shweta", "Dashrath"),
        ParentCouple(3, "Lali", "Rahul"),
        ParentCouple(4, "Anisha", "Suraj"),
        ParentCouple(5, "Romi", "Arpit"),
        ParentCouple(6, "Sakshi", "Izrarul"),
        ParentCouple(7, "Somiya", "Adarsh"),
        ParentCouple(8, "Khushi", "Piyush"),
        ParentCouple(9, "Kriti", "Ishal"),
        ParentCouple(10, "Lipi", "Anurag")
    )

    val allMissions: List<String> = listOf(
        // Level 1: Beginning of Karma
        "L1: Rota ladka - Mummy mele me hai, le jao, Thank You bolegi",
        "L1: Budhi amma ko road cross karwao",
        "L1: Gira purse wapas karo",
        "L1: Bhookhe ko khana khilao",
        "L1: Ped lagao",
        "L1: Kachra dustbin me dalo",
        "L1: Dost ko padhai me madad karo",
        "L1: Udas dost ki baat suno",
        "L1: Nal band karo pani bachao",
        "L1: Gareeb ko kapde do",
        // Level 2: Village Life
        "L2: Girne wale ko uthao",
        "L2: Bag wapas do",
        "L2: Chidiya ki raksha karo",
        "L2: Galat paise wapas karo",
        "L2: Andhe ko rasta dikhao",
        "L2: Park saaf karo",
        "L2: Bhai ko homework me madad",
        "L2: Jhagda sulah karwao",
        "L2: Light band karo bijli bachao",
        "L2: Bimar padosi ka haal puchho",
        // Level 3: Friendship & Trust
        "L3: Kutte ko gaddhe se nikalo",
        "L3: Khoya phone wapas karo",
        "L3: Bacche ko sadak se park le jao",
        "L3: Kisan ki madad karo",
        "L3: Dadi ko dawai do",
        "L3: Mandir safai karo",
        "L3: Naye student ko school dikhao",
        "L3: Rote bacche ko mummy se milao",
        "L3: Plastic mat jalao samjhao",
        "L3: Baadh me madad karo",
        // Level 4: Family Responsibility
        "L4: Mele me khoya baccha dhoondho",
        "L4: Puncture wale ki madad",
        "L4: Chori dekh ke bado ko batao",
        "L4: Bhookhe kutte ko roti do",
        "L4: Pyau lagao pani rakho",
        "L4: Toota bench thik karwao",
        "L4: Cheating rokne ko samjhao",
        "L4: Akele dost ko saath do",
        "L4: Ped katne se roko",
        "L4: Flood me safe jagah le jao",
        // Level 5: Humanity
        "L5: Blood donate prerit karo",
        "L5: Gira kela uthao",
        "L5: Cycle wale ko rasta batao",
        "L5: Buzurg ko seat do",
        "L5: Pathshala saaf karo",
        "L5: Tiffin share karo",
        "L5: Jhooth wale ko sach sikhao",
        "L5: Darpok ko himmat do",
        "L5: Pani sahi use sikhao",
        "L5: GARNET TEST - Sabse bada kaam",
        // Level 6: Society
        "L6: Andheri gali me light lagwao",
        "L6: Aadhar card wapas karo",
        "L6: Bimar gaay ki dekhbhal",
        "L6: Traffic rule sikhao",
        "L6: Nadi safai karo",
        "L6: Tuition do",
        "L6: Gussa dost shant karwao",
        "L6: Kachre se khad banao",
        "L6: Race me girne wale ko uthao",
        "L6: Library banao",
        // Level 7: Truth & Honesty
        "L7: Doobte saman bachao",
        "L7: Chhote dukandaar ki madad",
        "L7: School me ped lagao",
        "L7: Khoya cycle dhoondho",
        "L7: Bimar teacher ko card do",
        "L7: Kuwe ki safai",
        "L7: Ladai samjhao",
        "L7: Gira taar - bado ko batao",
        "L7: Tanki saaf karwao",
        "L7: Health camp lagwao",
        // Level 8: Big Challenges
        "L8: Aag lagi - bado ko bulao",
        "L8: Doobte bacche ko bachao - bado ko bulao",
        "L8: Bhatke janwar ko safe le jao",
        "L8: Ganda khana rokne ko bolo",
        "L8: Gareeb ko copy-kitab do",
        "L8: Chori alert karo",
        "L8: Dost ko galat sangat se bachao",
        "L8: Nasha mukti sandesh do",
        "L8: Bheegte ko chhata do",
        "L8: ENERGY TEST - Bina thake madad",
        // Level 9: Life Decisions
        "L9: Buzurg ka ration laao",
        "L9: School deewar par achhi baat likho",
        "L9: Khoya kutta milao",
        "L9: Sadak gaddha bharwao",
        "L9: Bimar dost ke notes banao",
        "L9: Pakshi ko dana do",
        "L9: Dost ko motivate karo",
        "L9: Safai natak dikhao",
        "L9: Pani bachao rally",
        "L9: AMETHY TEST - Sabse bada Karma",
        // Level 10: Final Karma
        "L10: Mega Clean Drive",
        "L10: Gareeb baccho ko school bhejo",
        "L10: Naya pump lagwao",
        "L10: Pustakalaya banao",
        "L10: Buzurg health check",
        "L10: Khel maidan banao",
        "L10: Sabko khana khilao",
        "L10: Shanti yatra",
        "L10: Karma ka matlab samjhao",
        "L10: FINAL KARMA KING"
    )

    val lostChildSteps = listOf(
        "1. Road par ek chhota ladka ro raha hai kyunki uski mummy nahi mil rahi.",
        "2. Team ke ek member ne pyar se bacche ke paas jaakar usse shaant kiya.",
        "3. Bacche ko safe lekar aap sab paas ke mele (fair) ki taraf chal pade.",
        "4. Mele me uski mummy mil gayi! Bacche ko unse safe milaya.",
        "5. Mummy ne emotional hokar kaha: \"Thank you so much!\"",
        "6. Team wapas apne village location par laut aayi. Ab apna Karma chuno!"
    )

    val proStoreItems = listOf(
        ProStoreItem("Emoji", "Emoji Character", "Emoji", 100, "👋", "Animated emoji gestures: Hello wave, Thank you, Happy, Celebration."),
        ProStoreItem("Face", "Instant Face Change", "Face Change", 199, "🎭", "2–3 instant selectable faces with preview."),
        ProStoreItem("Dog", "Dog Character", "Dog Companion", 299, "🐕", "Loyal dog companion that walks, runs, sits and barks with you."),
        ProStoreItem("Cloth", "Instant Cloth Change", "Cloth Change", 250, "🧥", "4 instant stylish outfits to switch anytime."),
        ProStoreItem("Voice", "Voice Pack", "Voice Pack", 499, "🎙️", "Optional in-game character voice output (Boy/Girl style)."),
        ProStoreItem(
            "Bundle",
            "Combination Bundle",
            "Triple Bundle",
            567,
            "📦",
            "Cloth Change + Face Change + Voice Pack ek saath (no double charging).",
            bundleIds = listOf("Cloth", "Face", "Voice")
        ),
        ProStoreItem("Horse", "Horse", "Ridable Horse", 968, "🐎", "Mount & gallop only during the 2-minute pre-match period."),
        ProStoreItem("Invisible", "Invisible Movement", "Invisible & Teleport", 2060, "👻", "Visually invisible movement only during the 2-minute pre-match period.")
    )

    val levelThemes = mapOf(
        1 to "Beginning of Karma",
        2 to "Village Life",
        3 to "Friendship & Trust",
        4 to "Family Responsibility",
        5 to "Humanity",
        6 to "Society",
        7 to "Truth & Honesty",
        8 to "Big Challenges",
        9 to "Life Decisions",
        10 to "Final Karma"
    )

    val faceOptions = listOf("Natural", "Heroic", "Wise")
    val clothOptions = listOf("Basic Cloth", "Kurta Classic", "Village Royal", "Karma Armor")

    fun missionText(level: Int, task: Int): String {
        val idx = ((level - 1) * 10 + (task - 1)).coerceIn(0, allMissions.lastIndex)
        return allMissions[idx]
    }
}
