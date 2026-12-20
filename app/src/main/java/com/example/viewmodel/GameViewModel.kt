package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.GameData
import com.example.model.KarmaTask
import com.example.model.OnlinePlayer
import com.example.model.ParentCouple
import com.example.model.ProFeature
import com.example.model.ProFeatureData
import com.example.model.RequestStatus
import com.example.model.TeamMember
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class GameScreen {
    REGISTER,
    LOGIN,
    DOWNLOAD_ASSETS,
    PARENT_SELECTION,
    EXPLORE_MEMBERS,
    OUTSIDE_HOUSE,
    PRO_FEATURE_MENU,
    CRYING_BOY,
    TASK_STAGE,
    WORLD_ENDING,
    SHOP_CAR
}

enum class WorldType {
    HEAVEN, MID_WORLD, HELL, NONE
}

class GameViewModel : ViewModel() {
    private val _currentScreen = MutableStateFlow(GameScreen.REGISTER)
    val currentScreen: StateFlow<GameScreen> = _currentScreen

    var registeredUsername = ""
    var registeredPassword = ""
    var authErrorMessage = MutableStateFlow<String?>(null)

    // Download Assets State
    val downloadProgress = MutableStateFlow(0)
    private var downloadJob: Job? = null

    // Parents & Gender for Garnet Dress
    var selectedParentCouple: ParentCouple? = null
    var playerGender: String = "Male" // "Male" or "Female"

    // Team (4 members)
    val teamMembers = MutableStateFlow(
        listOf(
            TeamMember(1, "You (Leader)", "Player", true),
            TeamMember(2, "Alex", "Defender", false),
            TeamMember(3, "Sam", "Scout", false),
            TeamMember(4, "Jordan", "Support", false)
        )
    )

    // Online Players & Social / Friends System
    val onlinePlayers = MutableStateFlow(
        listOf(
            OnlinePlayer("1", "Aarav Sharma", "Amethyst"),
            OnlinePlayer("2", "Priya Verma", "Garnet"),
            OnlinePlayer("3", "Kabir Khan", "Elite"),
            OnlinePlayer("4", "Neha Gupta", "Master")
        )
    )

    fun sendRequest(playerId: String) {
        onlinePlayers.value = onlinePlayers.value.map {
            if (it.id == playerId) it.copy(status = RequestStatus.REQUEST_SENT) else it
        }
    }

    fun autoMatch() {
        onlinePlayers.value = onlinePlayers.value.map {
            if (it.status == RequestStatus.NONE) it.copy(status = RequestStatus.CONNECTED) else it
        }
    }

    fun acceptRequest(playerId: String) {
        onlinePlayers.value = onlinePlayers.value.map {
            if (it.id == playerId) it.copy(status = RequestStatus.FRIEND) else it
        }
    }

    fun sendMessageToFriend(playerId: String, msg: String) {
        onlinePlayers.value = onlinePlayers.value.map {
            if (it.id == playerId) it.copy(unreadMessage = "Invite sent: $msg") else it
        }
    }

    // Speaker / Mute Toggle for Team Voice Chat
    val isSpeakerOn = MutableStateFlow(true)

    // Pro Feature Menu States
    val proFeatures = MutableStateFlow(ProFeatureData.items)
    val activeFace = MutableStateFlow("Default Face")
    val activeOutfit = MutableStateFlow("Default Outfit")
    val hasDogCompanion = MutableStateFlow(false)
    val voiceChangerActive = MutableStateFlow(false)
    val isRidingHorse = MutableStateFlow(false)
    val isInvisibleTeleportActive = MutableStateFlow(false)

    fun purchaseProFeature(featureId: String) {
        val feature = proFeatures.value.find { it.id == featureId }
        if (feature != null && !feature.isPurchased && walletRupees.value >= feature.price) {
            walletRupees.value -= feature.price
            proFeatures.value = proFeatures.value.map {
                if (it.id == featureId) it.copy(isPurchased = true) else it
            }

            // Apply item effect
            when (featureId) {
                "emoji_wave" -> {}
                "face_change" -> activeFace.value = "Custom Face Unlocked (3 Types Available)"
                "dog_companion" -> hasDogCompanion.value = true
                "instant_cloth" -> activeOutfit.value = "Instant Cloth Unlocked (4 Types Available)"
                "voice_changer" -> voiceChangerActive.value = true
                "bundle_triple" -> {
                    // Includes cloth change + face change + voice change
                    activeFace.value = "Bundle Face Unlocked"
                    activeOutfit.value = "Bundle Cloth Unlocked (4 Types)"
                    voiceChangerActive.value = true
                    // Mark bundle components as purchased too
                    proFeatures.value = proFeatures.value.map {
                        if (it.id == "face_change" || it.id == "instant_cloth" || it.id == "voice_changer") it.copy(isPurchased = true) else it
                    }
                }
                "riding_horse" -> isRidingHorse.value = true
                "invisibility_teleport" -> isInvisibleTeleportActive.value = true
            }
        }
    }

    fun openProFeatureMenu() {
        _currentScreen.value = GameScreen.PRO_FEATURE_MENU
    }

    // Crying Boy Event
    var cryingBoyStage = MutableStateFlow(0)

    // Levels and Tasks
    val currentLevel = MutableStateFlow(1)
    val currentTaskIndex = MutableStateFlow(0)
    val currentTasks = MutableStateFlow<List<KarmaTask>>(GameData.getTasksForLevel(1))

    // Wallet Rupees
    val walletRupees = MutableStateFlow(0.0)

    // Better choices counter for level progression (2 better choices = 1 level up)
    var betterChoiceCount = 0

    // Inventory / Unlocked Rewards
    val unlockedInventory = MutableStateFlow<List<String>>(emptyList())

    // Maruti Suzuki S-Presso Car (Unlocked at ₹50)
    val isSPressoCarUnlocked = MutableStateFlow(false)

    // Speed / Energy Pack boosts
    val hasEnergyPackBoost = MutableStateFlow(false)

    // Divine Voice Announcement Banner State
    val divineAnnouncement = MutableStateFlow<String?>(null)

    // World Ending & Timer
    val worldType = MutableStateFlow(WorldType.NONE)
    val endingTimer = MutableStateFlow(12)
    private var timerJob: Job? = null

    fun register(user: String, pass: String, gender: String) {
        if (user.isBlank() || pass.isBlank()) {
            authErrorMessage.value = "Username and password cannot be empty."
            return
        }
        registeredUsername = user
        registeredPassword = pass
        playerGender = gender
        authErrorMessage.value = null
        _currentScreen.value = GameScreen.LOGIN
    }

    fun login(user: String, pass: String) {
        if (user == registeredUsername && pass == registeredPassword && user.isNotBlank()) {
            authErrorMessage.value = null
            startAssetDownload()
        } else {
            authErrorMessage.value = "Invalid username or password. Please try again."
        }
    }

    private fun startAssetDownload() {
        _currentScreen.value = GameScreen.DOWNLOAD_ASSETS
        downloadProgress.value = 1
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            for (i in 1..100) {
                delay(30)
                downloadProgress.value = i
            }
            delay(400)
            _currentScreen.value = GameScreen.PARENT_SELECTION
        }
    }

    fun selectParents(couple: ParentCouple) {
        selectedParentCouple = couple
        _currentScreen.value = GameScreen.EXPLORE_MEMBERS
    }

    fun toggleSpeaker() {
        isSpeakerOn.value = !isSpeakerOn.value
    }

    fun finishExploringTeam() {
        _currentScreen.value = GameScreen.OUTSIDE_HOUSE
    }

    fun toggleTeamMemberReady(id: Int) {
        teamMembers.value = teamMembers.value.map {
            if (it.id == id) it.copy(isReady = !it.isReady) else it
        }
    }

    fun enterGameWorld() {
        if (teamMembers.value.all { it.isReady }) {
            _currentScreen.value = GameScreen.CRYING_BOY
            cryingBoyStage.value = 0
        }
    }

    fun advanceCryingBoyStage() {
        val next = cryingBoyStage.value + 1
        if (next <= 4) {
            cryingBoyStage.value = next
            if (next == 4) {
                currentTasks.value = GameData.getTasksForLevel(currentLevel.value)
                currentTaskIndex.value = 0
                betterChoiceCount = 0
                _currentScreen.value = GameScreen.TASK_STAGE
            }
        }
    }

    fun submitTaskChoice(choiceType: String) {
        when (choiceType) {
            "bad" -> {}
            "better" -> {
                walletRupees.value += 0.50
                betterChoiceCount++
                if (betterChoiceCount >= 2) {
                    betterChoiceCount = 0
                    levelUpBy(1)
                }
            }
            "best" -> {
                walletRupees.value += 1.00
                levelUpBy(1)
            }
        }

        if (walletRupees.value >= 50.0) {
            isSPressoCarUnlocked.value = true
        }

        val nextIndex = currentTaskIndex.value + 1
        if (nextIndex < currentTasks.value.size) {
            currentTaskIndex.value = nextIndex
        } else {
            triggerWorldEnding(choiceType)
        }
    }

    private fun levelUpBy(increment: Int) {
        val newLv = (currentLevel.value + increment).coerceAtMost(10)
        grantRewardsForLevel(currentLevel.value, newLv)
        currentLevel.value = newLv
    }

    private fun grantRewardsForLevel(fromLv: Int, toLv: Int) {
        val newItems = mutableListOf<String>()
        if (fromLv == 1 && toLv >= 2) newItems.add("Basic Cloth")
        if (fromLv == 2 && toLv >= 3) newItems.add("Better Cloth & Slipper (Chhapal)")
        if (fromLv == 3 && toLv >= 4) newItems.add("Fine Cloth & Cap (Topi)")
        if (fromLv == 4 && toLv >= 5) newItems.add("Premium Shoes & Superior Cloth")
        if (fromLv == 5 && toLv >= 6) {
            newItems.add("Bicycle")
            newItems.add("Garnet Tag")
            newItems.add(if (playerGender == "Female") "Garnet Dress (Female)" else "Garnet Dress (Male)")
            triggerDivineVoice("🔊 Divine Echo from Above: 'Now you bear the Garnet Tag of honor!'")
        }
        if (fromLv == 6 && toLv >= 7) {
            newItems.add("Nice Cloth")
            newItems.add("Future Magnet 🧲")
        }
        if (fromLv == 7 && toLv >= 8) {
            newItems.add("Cloth & Coat 🧥")
        }
        if (fromLv == 8 && toLv >= 9) {
            newItems.add("Cloth & Energy Pack ⚡")
            hasEnergyPackBoost.value = true
        }
        if (fromLv == 9 && toLv >= 10) {
            newItems.add("Amethyst Rank & Tag")
            newItems.add("Amethyst Cloth")
            triggerDivineVoice("🔊 Divine Echo from Above: 'Now you are an Amethyst!' (like a god speaking from above)")
        }

        if (newItems.isNotEmpty()) {
            unlockedInventory.value = (unlockedInventory.value + newItems).distinct()
        }
    }

    private fun triggerDivineVoice(message: String) {
        divineAnnouncement.value = message
        viewModelScope.launch {
            delay(6000)
            if (divineAnnouncement.value == message) {
                divineAnnouncement.value = null
            }
        }
    }

    private fun triggerWorldEnding(lastChoice: String) {
        worldType.value = when (lastChoice) {
            "best" -> WorldType.HEAVEN
            "better" -> WorldType.MID_WORLD
            else -> WorldType.HELL
        }

        _currentScreen.value = GameScreen.WORLD_ENDING
        startEndingTimer()
    }

    private fun startEndingTimer() {
        endingTimer.value = 12
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 12 downTo 1) {
                delay(1000)
                endingTimer.value = i - 1
            }
            teamMembers.value = teamMembers.value.map { it.copy(isReady = it.id == 1) }
            _currentScreen.value = GameScreen.OUTSIDE_HOUSE
        }
    }

    fun openShop() {
        _currentScreen.value = GameScreen.SHOP_CAR
    }

    fun returnToOutside() {
        _currentScreen.value = GameScreen.OUTSIDE_HOUSE
    }
}
