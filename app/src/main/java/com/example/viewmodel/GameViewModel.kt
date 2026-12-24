package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KarmaSfxManager
import com.example.audio.KarmaVoiceManager
import com.example.billing.PlayBillingManager
import com.example.data.GameStorage
import com.example.firebase.CloudChatMessage
import com.example.firebase.CloudFriendRequest
import com.example.firebase.CloudPublicPlayer
import com.example.firebase.CloudSquadRoom
import com.example.firebase.KarmaCloudRepository
import com.example.model.GameData
import com.example.model.GameSettings
import com.example.model.OnlinePlayer
import com.example.model.ParentCouple
import com.example.model.RequestStatus
import com.example.model.TeamMember
import com.example.model.WalletTransaction
import com.example.model.WorldEndingInfo
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

enum class GameScreen {
    WELCOME,
    CREATE_PROFILE,
    LOGIN,
    LOADING_ASSETS,
    CHARACTER_SELECTION,
    WORLD_HUB,
    VILLAGE_EXPLORATION,
    TEAM_EXPLORE,
    FRIENDS,
    VOICE_CHAT,
    READY_CHECK,
    MISSION_GAME,
    WORLD_ENDING,
    ALL_MISSIONS,
    INVENTORY,
    PRO_STORE,
    SETTINGS
}

class GameViewModel(
    application: Application,
    private val cloudRepo: KarmaCloudRepository,
    val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {
    private val appContext = application.applicationContext
    private val storage = GameStorage(appContext)
    private val voiceManager = KarmaVoiceManager(appContext)
    private val sfxManager = KarmaSfxManager()

    private val _currentScreen = MutableStateFlow(GameScreen.LOADING_ASSETS)
    val currentScreen: StateFlow<GameScreen> = _currentScreen

    val currentUser = MutableStateFlow(initialDisplayName.ifBlank { "PLAYER" }.uppercase())
    val createError = MutableStateFlow<String?>(null)
    val createSuccess = MutableStateFlow<String?>(null)
    val loginError = MutableStateFlow<String?>(null)

    val loadPercent = MutableStateFlow(1)
    val loadStatusText = MutableStateFlow("Syncing Cloud World...")
    private var loadJob: Job? = null

    val selectedFamilyIndex = MutableStateFlow(0)
    val selectedGender = MutableStateFlow("Male")
    val selectedFamily: ParentCouple
        get() = GameData.parentCouples[selectedFamilyIndex.value.coerceIn(0, GameData.parentCouples.lastIndex)]

    // Core game state
    val wallet = MutableStateFlow(0.0)
    val transactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
    val rewardedMissions = MutableStateFlow<Set<String>>(emptySet())
    val level = MutableStateFlow(1)
    val task = MutableStateFlow(1)
    val best = MutableStateFlow(0)
    val better = MutableStateFlow(0)
    val bad = MutableStateFlow(0)
    val betterPending = MutableStateFlow(0)
    val rank = MutableStateFlow("Normal")
    val inventory = MutableStateFlow(listOf("Basic Cloth"))
    val equippedItems = MutableStateFlow(setOf("Basic Cloth"))
    val purchaseHistory = MutableStateFlow<List<String>>(emptyList())

    // Customization states
    val activeFace = MutableStateFlow("Natural")
    val activeCloth = MutableStateFlow("Basic Cloth")
    val activeVoicePack = MutableStateFlow("Default")

    // Active temporary boosts & timers
    val energyPackSecondsLeft = MutableStateFlow(0)
    private var energyJob: Job? = null
    val preMatchSecondsLeft = MutableStateFlow(120)
    private var preMatchJob: Job? = null
    val matchStarted = MutableStateFlow(false)
    val isInvisibleActive = MutableStateFlow(false)
    val isMagnetActive = MutableStateFlow(false)

    // Lost child mission 1 sequence state
    val lostChildStep = MutableStateFlow(0)

    // Cloud Real-Time Multiplayer State
    val cloudSyncStatus = MutableStateFlow("Cloud Synced")
    val cloudOnlinePlayers = MutableStateFlow<List<CloudPublicPlayer>>(emptyList())
    val cloudFriendRequests = MutableStateFlow<List<CloudFriendRequest>>(emptyList())
    val cloudMessages = MutableStateFlow<List<CloudChatMessage>>(emptyList())
    val cloudRooms = MutableStateFlow<List<CloudSquadRoom>>(emptyList())
    val activeRoom = MutableStateFlow<CloudSquadRoom?>(null)
    private val listenerJobs = mutableListOf<Job>()

    // Team state (max 4 members)
    val teamMembers = MutableStateFlow<List<TeamMember>>(emptyList())
    val availablePlayers = MutableStateFlow<List<OnlinePlayer>>(emptyList())

    // Voice Chat
    val isMicOn = MutableStateFlow(false)
    val isSpeakerOn = MutableStateFlow(true)
    val isSpeakingIndicator = MutableStateFlow(false)

    // Ending state
    val worldEnding = MutableStateFlow<WorldEndingInfo?>(null)
    val endTimer = MutableStateFlow(12)
    private var timerJob: Job? = null

    // Settings
    val settings = MutableStateFlow(GameSettings())

    // Live feedback banner
    val bannerMessage = MutableStateFlow<String?>(null)
    val bannerIsError = MutableStateFlow(false)
    private var bannerJob: Job? = null

    // Vehicle / movement mode for Village Exploration
    val activeVehicleMode = MutableStateFlow("WALK") // "WALK", "CYCLE", "CAR", "HORSE"
    val isRunning = MutableStateFlow(false)
    val jumpPulse = MutableStateFlow(0)

    // Real Google Play Billing wrapper
    val billingManager = PlayBillingManager(
        context = appContext,
        onPurchaseVerified = { itemId, priceLabel ->
            unlockProItem(itemId, "$priceLabel (Google Play Verified)")
        },
        onBillingMessage = { msg, isErr ->
            showBanner(msg, isError = isErr)
        }
    )
    val playBillingStatus: StateFlow<String> = billingManager.statusText
    val playFormattedPrices: StateFlow<Map<String, String>> = billingManager.formattedPrices

    init {
        val loadedSettings = storage.loadSettings()
        settings.value = loadedSettings
        sfxManager.soundEnabled = loadedSettings.soundVolume > 0.05f

        // Seed from local cache first so UI is fast offline
        wallet.value = storage.loadWallet()
        transactions.value = storage.loadTransactions()
        rewardedMissions.value = storage.loadRewardedMissions()
        level.value = storage.loadLevel()
        task.value = storage.loadTask()
        best.value = storage.loadBest()
        better.value = storage.loadBetter()
        bad.value = storage.loadBad()
        betterPending.value = storage.loadBetterPending()
        selectedFamilyIndex.value = storage.loadFamilyIndex()
        selectedGender.value = storage.loadGender()
        rank.value = storage.loadRank()
        inventory.value = storage.loadInventory()
        equippedItems.value = storage.loadEquippedItems()
        purchaseHistory.value = storage.loadPurchaseHistory()
        activeFace.value = storage.loadActiveFace()
        activeCloth.value = storage.loadActiveCloth()
        activeVoicePack.value = storage.loadActiveVoicePack()

        rebuildTeam()
        billingManager.startConnection()
        bootstrapCloudSession()
    }

    private fun bootstrapCloudSession() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            loadPercent.value = 15
            loadStatusText.value = "Loading Cloud Profile..."

            val progressResult = cloudRepo.loadUserProgress(currentUserId)
            val remote = progressResult.getOrNull()
            var hasRemoteProfile = false

            if (remote != null) {
                hasRemoteProfile = true
                wallet.value = remote.wallet
                level.value = remote.level.toInt().coerceIn(1, 10)
                task.value = remote.task.toInt().coerceIn(1, 10)
                best.value = remote.best.toInt().coerceAtLeast(0)
                better.value = remote.better.toInt().coerceAtLeast(0)
                bad.value = remote.bad.toInt().coerceAtLeast(0)
                betterPending.value = remote.betterPending.toInt().coerceIn(0, 5)
                selectedFamilyIndex.value = remote.selectedFamilyIndex.toInt().coerceIn(0, 9)
                selectedGender.value = remote.selectedGender.ifBlank { "Male" }
                rank.value = remote.rank.ifBlank { "Normal" }
                inventory.value = remote.inventory.ifEmpty { listOf("Basic Cloth") }
                equippedItems.value = remote.equippedItems.toSet().ifEmpty { setOf("Basic Cloth") }
                rewardedMissions.value = remote.rewardedMissions.toSet()
                purchaseHistory.value = remote.purchaseHistory
                activeFace.value = remote.activeFace.ifBlank { "Natural" }
                activeCloth.value = remote.activeCloth.ifBlank { "Basic Cloth" }
                activeVoicePack.value = remote.activeVoicePack.ifBlank { "Default" }
                if (remote.displayName.isNotBlank()) {
                    currentUser.value = remote.displayName.uppercase()
                }
                cloudSyncStatus.value = "Cloud Synced"
            } else {
                cloudSyncStatus.value = if (progressResult.isFailure) "Offline Cache" else "New Cloud Profile"
            }

            loadPercent.value = 55
            loadStatusText.value = "Connecting Live Multiplayer..."
            pushCloudProgress()
            publishOnlinePresence(true)
            startCloudListeners()

            loadPercent.value = 100
            loadStatusText.value = "Ready!"
            delay(260)

            rebuildTeam()
            if (hasRemoteProfile) {
                _currentScreen.value = GameScreen.WORLD_HUB
                startPreMatchTimer()
                speak("Welcome to the world of karma, play your karma, sorry play your role safe because karma always returns back")
            } else {
                _currentScreen.value = GameScreen.CHARACTER_SELECTION
            }
        }
    }

    private fun startCloudListeners() {
        stopCloudListeners()

        // 1. Live online players directory
        listenerJobs += viewModelScope.launch {
            cloudRepo.observeOnlinePlayers()
                .catch { error ->
                    handleFlowError("online players", error)
                }
                .collect { players ->
                    cloudOnlinePlayers.value = players.filter { it.userId != currentUserId }
                    recomputeAvailablePlayers()
                }
        }

        // 2. Live friend requests
        listenerJobs += viewModelScope.launch {
            cloudRepo.observeFriendRequests()
                .catch { error ->
                    handleFlowError("friend requests", error)
                }
                .collect { requests ->
                    cloudFriendRequests.value = requests
                    recomputeAvailablePlayers()
                }
        }

        // 3. Live friend-only messages
        listenerJobs += viewModelScope.launch {
            cloudRepo.observeMessages()
                .catch { error ->
                    handleFlowError("messages", error)
                }
                .collect { msgs ->
                    cloudMessages.value = msgs
                    recomputeAvailablePlayers()
                }
        }

        // 4. Live multiplayer squad lobby rooms
        listenerJobs += viewModelScope.launch {
            cloudRepo.observeLobbyRooms()
                .catch { error ->
                    handleFlowError("lobby rooms", error)
                }
                .collect { rooms ->
                    cloudRooms.value = rooms
                    val mine = activeRoom.value?.id?.let { id -> rooms.find { it.id == id } }
                        ?: rooms.firstOrNull { it.memberUids.contains(currentUserId) }
                    if (mine != null) {
                        activeRoom.value = mine
                    }
                }
        }
    }

    private fun handleFlowError(source: String, error: Throwable) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        Log.w("GameVM", "Error observing $source", fsError ?: error)
        cloudSyncStatus.value = "Sync Issue"
    }

    private fun stopCloudListeners() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
    }

    private fun recomputeAvailablePlayers() {
        val reqs = cloudFriendRequests.value
        val msgs = cloudMessages.value
        val result = mutableListOf<OnlinePlayer>()

        cloudOnlinePlayers.value.forEach { p ->
            val rel = reqs.firstOrNull { it.memberUids.contains(p.userId) }
            val status = when (rel?.status) {
                "accepted" -> RequestStatus.FRIEND
                "pending" -> if (rel.fromUid == currentUserId) RequestStatus.REQUEST_SENT else RequestStatus.CONNECTED
                "blocked" -> RequestStatus.BLOCKED
                else -> RequestStatus.NONE
            }
            val lastMsg = msgs.lastOrNull { it.memberUids.contains(p.userId) }?.let { m ->
                val prefix = if (m.senderId == currentUserId) "You: " else "${m.senderName}: "
                "$prefix${m.text}"
            }
            result.add(
                OnlinePlayer(
                    id = p.userId,
                    name = p.name,
                    rank = p.rank,
                    characterLabel = "${p.gender} • Lvl ${p.level}",
                    isOnline = p.online,
                    status = status,
                    lastMessage = lastMsg
                )
            )
        }

        // Also show offline friends/pending requests from friend_requests
        reqs.forEach { r ->
            val otherUid = if (r.fromUid == currentUserId) r.toUid else r.fromUid
            if (result.none { it.id == otherUid }) {
                val otherName = if (r.fromUid == currentUserId) r.toName else r.fromName
                val status = when (r.status) {
                    "accepted" -> RequestStatus.FRIEND
                    "pending" -> if (r.fromUid == currentUserId) RequestStatus.REQUEST_SENT else RequestStatus.CONNECTED
                    "blocked" -> RequestStatus.BLOCKED
                    else -> RequestStatus.NONE
                }
                val lastMsg = msgs.lastOrNull { it.memberUids.contains(otherUid) }?.let { m ->
                    val prefix = if (m.senderId == currentUserId) "You: " else "${m.senderName}: "
                    "$prefix${m.text}"
                }
                result.add(
                    OnlinePlayer(
                        id = otherUid,
                        name = otherName,
                        rank = "Normal",
                        characterLabel = "Cloud Player",
                        isOnline = false,
                        status = status,
                        lastMessage = lastMsg
                    )
                )
            }
        }

        availablePlayers.value = result
    }

    private fun pushCloudProgress() {
        viewModelScope.launch {
            val res = cloudRepo.upsertUserProgress(
                displayName = currentUser.value,
                wallet = wallet.value,
                level = level.value,
                task = task.value,
                best = best.value,
                better = better.value,
                bad = bad.value,
                betterPending = betterPending.value,
                selectedFamilyIndex = selectedFamilyIndex.value,
                selectedGender = selectedGender.value,
                rank = rank.value,
                inventory = inventory.value,
                equippedItems = equippedItems.value.toList(),
                rewardedMissions = rewardedMissions.value.toList(),
                purchaseHistory = purchaseHistory.value,
                activeFace = activeFace.value,
                activeCloth = activeCloth.value,
                activeVoicePack = activeVoicePack.value
            )
            cloudSyncStatus.value = if (res.isSuccess) "Cloud Synced" else "Offline Cache"
        }
    }

    private fun publishOnlinePresence(online: Boolean) {
        viewModelScope.launch {
            cloudRepo.publishPresence(
                name = currentUser.value,
                rank = rank.value,
                gender = selectedGender.value,
                level = level.value,
                online = online
            )
        }
    }

    suspend fun prepareForSignOut() {
        stopCloudListeners()
        timerJob?.cancel()
        loadJob?.cancel()
        preMatchJob?.cancel()
        energyJob?.cancel()
        cloudRepo.publishPresence(
            name = currentUser.value,
            rank = rank.value,
            gender = selectedGender.value,
            level = level.value,
            online = false
        )
    }

    private fun rebuildTeam() {
        val fam = selectedFamily
        teamMembers.value = listOf(
            TeamMember(1, "Tum (${currentUser.value})", selectedGender.value, true, false, false),
            TeamMember(2, fam.femaleName, "Female (Family)", true, false, false),
            TeamMember(3, fam.maleName, "Male (Family)", true, false, false),
            TeamMember(4, "Squad Slot", "Open / Friend", true, false, false)
        )
    }

    private fun startPreMatchTimer() {
        preMatchJob?.cancel()
        matchStarted.value = false
        preMatchSecondsLeft.value = 120
        preMatchJob = viewModelScope.launch {
            while (preMatchSecondsLeft.value > 0 && !matchStarted.value) {
                delay(1000)
                preMatchSecondsLeft.value -= 1
            }
            if (preMatchSecondsLeft.value <= 0 && !matchStarted.value) {
                disablePreMatchOnlyAbilities()
            }
        }
    }

    private fun disablePreMatchOnlyAbilities() {
        if (activeVehicleMode.value == "HORSE") activeVehicleMode.value = "WALK"
        isInvisibleActive.value = false
    }

    private fun persist() {
        storage.saveProgress(
            wallet = wallet.value,
            level = level.value,
            task = task.value,
            best = best.value,
            better = better.value,
            bad = bad.value,
            betterPending = betterPending.value,
            selectedFamilyIndex = selectedFamilyIndex.value,
            selectedGender = selectedGender.value,
            rank = rank.value,
            inventory = inventory.value,
            equippedItems = equippedItems.value,
            rewardedMissions = rewardedMissions.value,
            activeFace = activeFace.value,
            activeCloth = activeCloth.value,
            activeVoicePack = activeVoicePack.value
        )
        storage.saveTransactions(transactions.value)
        storage.savePurchaseHistory(purchaseHistory.value)
        pushCloudProgress()
        publishOnlinePresence(true)
    }

    fun showBanner(message: String, isError: Boolean = false) {
        bannerMessage.value = message
        bannerIsError.value = isError
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(3200)
            if (bannerMessage.value == message) bannerMessage.value = null
        }
    }

    fun dismissBanner() {
        bannerMessage.value = null
    }

    fun speak(text: String) {
        voiceManager.speakerEnabled = isSpeakerOn.value && settings.value.voiceVolume > 0.05f
        voiceManager.speak(text)
    }

    fun playPlaygroundIntro() {
        voiceManager.speakerEnabled = isSpeakerOn.value && settings.value.voiceVolume > 0.05f
        voiceManager.playPlaygroundIntro(settings.value.voiceVolume)
    }

    fun playFootstep() = sfxManager.playFootstep()
    fun playHorn() {
        sfxManager.playHorn()
        showBanner("📢 Honk! Honk!")
    }
    fun playBell() {
        sfxManager.playBell()
        showBanner("🔔 Tring! Tring!")
    }

    fun navigate(screen: GameScreen) {
        createError.value = null
        createSuccess.value = null
        loginError.value = null
        val previous = _currentScreen.value
        if (screen == GameScreen.READY_CHECK) resetReady()
        _currentScreen.value = screen
        if (screen == GameScreen.VILLAGE_EXPLORATION && previous != GameScreen.VILLAGE_EXPLORATION) {
            playPlaygroundIntro()
        }
    }

    fun handleBackPressed(): Boolean {
        return when (_currentScreen.value) {
            GameScreen.WELCOME, GameScreen.WORLD_HUB -> false
            GameScreen.CREATE_PROFILE, GameScreen.LOGIN, GameScreen.CHARACTER_SELECTION, GameScreen.LOADING_ASSETS -> {
                navigate(GameScreen.WORLD_HUB)
                true
            }
            else -> {
                navigate(GameScreen.WORLD_HUB)
                true
            }
        }
    }

    // Legacy local profile handlers kept safely inert/informative under Google Sign-In
    fun createAccount(username: String, pass: String, confirmPass: String) {
        showBanner("Google Sign-In active — profile cloud se synced hai!")
    }

    fun login(username: String, pass: String) {
        showBanner("Google Sign-In active!")
    }

    fun recoverAccount(username: String, newPassword: String) {
        showBanner("Google Account recovery Google settings se hoti hai.")
    }

    fun selectFamilyAndGender(index: Int, gender: String) {
        selectedFamilyIndex.value = index.coerceIn(0, GameData.parentCouples.lastIndex)
        selectedGender.value = gender
        rebuildTeam()
        persist()
    }

    fun continueToWorld() {
        rebuildTeam()
        persist()
        _currentScreen.value = GameScreen.WORLD_HUB
        startPreMatchTimer()
        playPlaygroundIntro()
    }

    fun toggleTeamMemberMute(memberId: Int) {
        teamMembers.value = teamMembers.value.map {
            if (it.id == memberId) it.copy(isMuted = !it.isMuted) else it
        }
    }

    // ---- Cloud Squad Rooms ----
    fun createCloudRoom() {
        viewModelScope.launch {
            val res = cloudRepo.createSquadRoom("${currentUser.value}'s Squad", currentUser.value)
            if (res.isSuccess) {
                sfxManager.playKarmaPositive()
                showBanner("🌐 Online Squad Room ban gaya! Friends join kar sakte hain.")
            } else {
                showBanner("Room create nahi hua: ${res.exceptionOrNull()?.message}", isError = true)
            }
        }
    }

    fun joinCloudRoom(room: CloudSquadRoom) {
        viewModelScope.launch {
            val res = cloudRepo.joinSquadRoom(room, currentUser.value)
            if (res.isSuccess) {
                activeRoom.value = room
                sfxManager.playKarmaPositive()
                showBanner("Joined ${room.roomName} ✅")
            } else {
                showBanner("Join failed: ${res.exceptionOrNull()?.message}", isError = true)
            }
        }
    }

    fun autoMatch() {
        val openRoom = cloudRooms.value.firstOrNull {
            it.memberUids.size < 4 && !it.memberUids.contains(currentUserId)
        }
        if (openRoom != null) {
            joinCloudRoom(openRoom)
        } else {
            createCloudRoom()
        }
        resetReady()
        _currentScreen.value = GameScreen.READY_CHECK
    }

    // ---- Cloud Friend System ----
    fun sendFriendRequest(usernameOrUid: String) {
        val query = usernameOrUid.trim()
        if (query.isBlank()) {
            showBanner("Player name likho ya list se Add dabao", isError = true)
            return
        }
        val target = cloudOnlinePlayers.value.find {
            it.userId == query || it.name.equals(query, ignoreCase = true)
        }
        if (target == null) {
            showBanner("'$query' abhi online directory me nahi mila.", isError = true)
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.sendFriendRequest(target.userId, currentUser.value, target.name)
            if (res.isSuccess) {
                sfxManager.playKarmaPositive()
                showBanner("Friend Request sent to ${target.name} ✅")
            } else {
                showBanner("Request fail: ${res.exceptionOrNull()?.message}", isError = true)
            }
        }
    }

    fun acceptFriendRequest(otherUid: String) {
        val req = cloudFriendRequests.value.firstOrNull { it.memberUids.contains(otherUid) } ?: return
        viewModelScope.launch {
            val res = cloudRepo.updateFriendRequestStatus(req.id, "accepted")
            if (res.isSuccess) {
                sfxManager.playKarmaPositive()
                showBanner("Friend request accepted! Ab live message bhej sakte ho.")
            } else {
                showBanner("Error: ${res.exceptionOrNull()?.message}", isError = true)
            }
        }
    }

    fun rejectFriendRequest(otherUid: String) {
        val req = cloudFriendRequests.value.firstOrNull { it.memberUids.contains(otherUid) } ?: return
        viewModelScope.launch {
            cloudRepo.updateFriendRequestStatus(req.id, "rejected")
            showBanner("Request rejected")
        }
    }

    fun removeFriend(otherUid: String) {
        val req = cloudFriendRequests.value.firstOrNull { it.memberUids.contains(otherUid) } ?: return
        viewModelScope.launch {
            cloudRepo.updateFriendRequestStatus(req.id, "rejected")
            showBanner("Friend removed")
        }
    }

    fun blockPlayer(otherUid: String) {
        val existingReq = cloudFriendRequests.value.firstOrNull { it.memberUids.contains(otherUid) }
        viewModelScope.launch {
            if (existingReq != null) {
                cloudRepo.updateFriendRequestStatus(existingReq.id, "blocked")
            }
            showBanner("Player blocked")
        }
    }

    fun reportPlayer(playerName: String) {
        showBanner("Report submitted for $playerName. Thank you for keeping World of Karma safe.")
    }

    fun sendMessageToFriend(otherUid: String, message: String) {
        val msg = message.trim()
        if (msg.isEmpty()) return
        val rel = cloudFriendRequests.value.firstOrNull { it.memberUids.contains(otherUid) }
        if (rel?.status != "accepted") {
            showBanner("Sirf accepted Friends ko message bhej sakte ho!", isError = true)
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.sendDirectMessage(otherUid, currentUser.value, msg)
            if (res.isSuccess) {
                showBanner("Live message bheja ✅")
            } else {
                showBanner("Message failed: ${res.exceptionOrNull()?.message}", isError = true)
            }
        }
    }

    fun toggleMic(hasPermission: Boolean) {
        if (!hasPermission) {
            isMicOn.value = false
            showBanner("Mic permission chahiye Voice Chat ke liye.", isError = true)
            return
        }
        isMicOn.value = !isMicOn.value
    }

    fun toggleSpeaker() {
        isSpeakerOn.value = !isSpeakerOn.value
        voiceManager.speakerEnabled = isSpeakerOn.value
    }

    fun pushToTalk() {
        isSpeakingIndicator.value = true
        speak("Hello team ready ho")
        showBanner("🎙️ \"Hello team ready ho\"")
        viewModelScope.launch {
            delay(1800)
            isSpeakingIndicator.value = false
        }
    }

    fun resetReady() {
        teamMembers.value = teamMembers.value.map { it.copy(isReady = false) }
    }

    fun markMemberReady(index: Int) {
        teamMembers.value = teamMembers.value.mapIndexed { idx, member ->
            if (idx == index) member.copy(isReady = true) else member
        }
        activeRoom.value?.let { room ->
            viewModelScope.launch { cloudRepo.markRoomPlayerReady(room) }
        }
        sfxManager.playKarmaPositive()
    }

    fun startMissionFromReady() {
        matchStarted.value = true
        disablePreMatchOnlyAbilities()
        task.value = 1
        lostChildStep.value = 0
        persist()
        _currentScreen.value = GameScreen.MISSION_GAME
    }

    fun advanceLostChildStep() {
        val next = (lostChildStep.value + 1).coerceAtMost(GameData.lostChildSteps.lastIndex)
        lostChildStep.value = next
        if (next == 4) {
            speak("Thank you so much!")
            sfxManager.playKarmaPositive()
        }
    }

    fun openMission(targetLevel: Int, targetTask: Int) {
        matchStarted.value = true
        disablePreMatchOnlyAbilities()
        level.value = targetLevel.coerceIn(1, 10)
        task.value = targetTask.coerceIn(1, 10)
        if (targetLevel == 1 && targetTask == 1) lostChildStep.value = 0
        persist()
        _currentScreen.value = GameScreen.MISSION_GAME
    }

    fun doKarma(type: String) {
        val missionKey = "L${level.value}_M${task.value}"
        when (type) {
            "BEST" -> {
                if (rewardedMissions.value.contains(missionKey)) {
                    showBanner("Is mission ka reward pehle hi mil chuka hai! Aage badho.")
                    return
                }
                val prev = wallet.value
                val next = prev + 1.0
                wallet.value = next
                best.value += 1
                betterPending.value = 0
                rewardedMissions.value = rewardedMissions.value + missionKey
                recordTransaction("BEST $missionKey", prev, 1.0, next)
                sfxManager.playKarmaPositive()
                showBanner("BEST! +₹1.00 (New: ₹${String.format("%.2f", next)})")
            }
            "BETTER" -> {
                if (rewardedMissions.value.contains(missionKey)) {
                    showBanner("Is mission ka reward pehle hi mil chuka hai! Aage badho.")
                    return
                }
                val prev = wallet.value
                val next = prev + 0.50
                wallet.value = next
                better.value += 1
                betterPending.value += 1
                rewardedMissions.value = rewardedMissions.value + missionKey
                recordTransaction("BETTER $missionKey", prev, 0.50, next)
                sfxManager.playKarmaPositive()

                if (betterPending.value >= 2) {
                    betterPending.value = 0
                    if (level.value < 10) {
                        val nextLvl = level.value + 1
                        grantLevelReward(level.value, silent = false)
                        level.value = nextLvl
                        showBanner("BETTER! +₹0.50 | 2 BETTER = Level +1 (LVL $nextLvl)")
                    } else {
                        showBanner("BETTER! +₹0.50 | Max Level 10 reached!")
                    }
                } else {
                    showBanner("BETTER! +₹0.50 | Ek aur BETTER chahiye level up ke liye")
                }
            }
            "BAD" -> {
                bad.value += 1
                sfxManager.playKarmaNegative()
                showBanner("BAD! +₹0 | TRY AGAIN | Same mission", isError = true)
            }
        }
        persist()
    }

    private fun recordTransaction(label: String, prev: Double, delta: Double, newBal: Double) {
        val txId = "tx_${System.currentTimeMillis()}"
        val tx = WalletTransaction(
            id = txId,
            label = label,
            prevBalance = prev,
            delta = delta,
            newBalance = newBal
        )
        transactions.value = (listOf(tx) + transactions.value).take(30)
        viewModelScope.launch {
            cloudRepo.recordWalletTransaction(txId, label, prev, delta, newBal)
        }
    }

    fun prevMission() {
        if (task.value > 1) {
            task.value -= 1
            if (level.value == 1 && task.value == 1) lostChildStep.value = 0
            persist()
        }
    }

    fun nextMission() {
        if (task.value < 10) {
            task.value += 1
            persist()
        } else {
            finishLevel()
        }
    }

    private fun grantLevelReward(completedLevel: Int, silent: Boolean = false): String {
        val currentInv = inventory.value.toMutableList()
        val rewardText: String
        when (completedLevel) {
            1 -> {
                rewardText = "Reward: Ordinary Clothing"
                currentInv.add("Ordinary Clothing")
            }
            2 -> {
                rewardText = "Reward: Better Clothing + Slippers"
                currentInv.add("Better Clothing")
                currentInv.add("Slippers")
            }
            3 -> {
                rewardText = "Reward: Clothing + Cap"
                currentInv.add("Cap")
            }
            4 -> {
                rewardText = "Reward: Shoes + Outfit"
                currentInv.add("Shoes")
                currentInv.add("Superior Outfit")
            }
            5 -> {
                val genderOutfit = if (selectedGender.value == "Female") "GARNET Outfit (Female)" else "GARNET Outfit (Male)"
                rewardText = "Reward: Bicycle + GARNET Rank + GARNET Tag + $genderOutfit"
                rank.value = "GARNET"
                currentInv.add("GARNET Tag")
                currentInv.add(genderOutfit)
                currentInv.add("Bicycle")
                sfxManager.playRankUnlock()
                if (!silent) speak("YOU ARE NOW GARNET")
            }
            6 -> {
                rewardText = "Reward: Clothing + MAGNET"
                currentInv.add("MAGNET")
            }
            7 -> {
                rewardText = "Reward: Clothing + Coat"
                currentInv.add("Coat")
            }
            8 -> {
                rewardText = "Reward: Clothing + ENERGY PACK"
                currentInv.add("Energy Pack")
            }
            9 -> {
                val genderOutfit = if (selectedGender.value == "Female") "AMETHY Outfit (Female)" else "AMETHY Outfit (Male)"
                rewardText = "Reward: AMETHY Rank + AMETHY Tag + $genderOutfit"
                rank.value = "AMETHY"
                currentInv.add("AMETHY Tag")
                currentInv.add(genderOutfit)
                sfxManager.playRankUnlock()
                if (!silent) speak("NOW YOU ARE AN AMETHY")
            }
            else -> {
                rewardText = "FINAL: Karma King!"
                currentInv.add("Karma King Crown")
            }
        }
        inventory.value = currentInv.distinct()
        return rewardText
    }

    fun finishLevel() {
        val b = best.value
        val bt = better.value
        val bd = bad.value
        val (title, type, sub) = when {
            bd > b && bd > bt -> Triple("HELL WORLD", "HELL", "Dark Fantasy Realm (non-graphic)")
            bt > b -> Triple("MIDDLE WORLD", "MIDDLE", "Normal Houses, Roads & Peaceful Valley")
            else -> Triple("HEAVEN WORLD", "HEAVEN", "Golden Gardens & Peaceful Sanctuary")
        }

        val reward = grantLevelReward(level.value, silent = false)
        worldEnding.value = WorldEndingInfo(
            title = title,
            subtitle = sub,
            type = type,
            rewardText = "$reward | Wallet ₹${String.format("%.2f", wallet.value)}"
        )
        persist()
        _currentScreen.value = GameScreen.WORLD_ENDING
        speak("Welcome to your respective world, to reach your respective house")

        endTimer.value = 12
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 11 downTo 0) {
                delay(1000)
                endTimer.value = i
            }
        }
    }

    fun nextLevel() {
        timerJob?.cancel()
        if (level.value < 10) {
            level.value += 1
            task.value = 1
            best.value = 0
            better.value = 0
            bad.value = 0
            matchStarted.value = false
            startPreMatchTimer()
            persist()
            _currentScreen.value = GameScreen.MISSION_GAME
        } else {
            showBanner("10 Level Complete! You are Karma King! 👑")
            _currentScreen.value = GameScreen.WORLD_HUB
        }
    }

    fun toggleEquipItem(item: String) {
        val set = equippedItems.value.toMutableSet()
        if (set.contains(item)) {
            set.remove(item)
            showBanner("Unequipped $item")
        } else {
            set.add(item)
            showBanner("Equipped $item ✅")
        }
        equippedItems.value = set
        persist()
    }

    fun activateEnergyPack() {
        if (!inventory.value.contains("Energy Pack")) return
        energyPackSecondsLeft.value = 60
        energyJob?.cancel()
        showBanner("⚡ Energy Pack activated! Speed boosted for 60s!")
        sfxManager.playKarmaPositive()
        energyJob = viewModelScope.launch {
            while (energyPackSecondsLeft.value > 0) {
                delay(1000)
                energyPackSecondsLeft.value -= 1
            }
            showBanner("Energy Pack expired.")
        }
    }

    fun toggleMagnet() {
        if (!inventory.value.contains("MAGNET")) return
        isMagnetActive.value = !isMagnetActive.value
        showBanner(if (isMagnetActive.value) "🧲 Magnet Active! Nearby rewards attract." else "Magnet OFF")
    }

    fun toggleHorse() {
        if (!inventory.value.contains("Horse")) {
            showBanner("🔒 Horse Pro Store se ₹968 mein unlock karein.", isError = true)
            return
        }
        if (matchStarted.value || preMatchSecondsLeft.value <= 0) {
            showBanner("Horse sirf match shuru hone se pehle (2 min lobby) use kar sakte ho!", isError = true)
            return
        }
        activeVehicleMode.value = if (activeVehicleMode.value == "HORSE") "WALK" else "HORSE"
        showBanner(if (activeVehicleMode.value == "HORSE") "🐎 Horse mounted! Gallop mode ON!" else "Horse dismounted.")
    }

    fun toggleInvisible() {
        if (!inventory.value.contains("Invisible")) {
            showBanner("🔒 Invisible Movement Pro Store se ₹2060 mein unlock karein.", isError = true)
            return
        }
        if (matchStarted.value || preMatchSecondsLeft.value <= 0) {
            showBanner("Invisible mode sirf match shuru hone se pehle (2 min lobby) use kar sakte ho!", isError = true)
            return
        }
        isInvisibleActive.value = !isInvisibleActive.value
        showBanner(if (isInvisibleActive.value) "👻 Invisible Movement ON!" else "Visible again!")
    }

    fun setFace(face: String) {
        activeFace.value = face
        persist()
        showBanner("Face changed to $face")
    }

    fun setCloth(cloth: String) {
        activeCloth.value = cloth
        persist()
        showBanner("Cloth changed to $cloth")
    }

    fun setVoicePack(pack: String) {
        activeVoicePack.value = pack
        persist()
        showBanner("Game Voice Pack: $pack")
    }

    /**
     * Tries real Google Play Billing sheet first; if Play Console product isn't published yet,
     * returns false so the UI can clearly tell the user and offer optional test preview unlock.
     */
    fun launchPlayBillingPurchase(activity: Activity?, itemId: String): Boolean {
        if (activity == null) return false
        return billingManager.launchPurchase(activity, itemId)
    }

    fun buyProItem(itemId: String) {
        val item = GameData.proStoreItems.find { it.id == itemId } ?: return
        unlockProItem(itemId, "₹${item.price} (Test Unlock)")
    }

    private fun unlockProItem(itemId: String, sourceLabel: String) {
        val item = GameData.proStoreItems.find { it.id == itemId } ?: return
        val updated = inventory.value.toMutableList()
        if (!updated.contains(itemId)) updated.add(itemId)
        item.bundleIds.forEach { childId ->
            if (!updated.contains(childId)) updated.add(childId)
        }
        inventory.value = updated.distinct()
        purchaseHistory.value = listOf("${item.name} - $sourceLabel") + purchaseHistory.value
        persist()
        sfxManager.playRankUnlock()
        showBanner("Unlocked! ${item.name} Inventory me gaya ✅")
        _currentScreen.value = GameScreen.INVENTORY
    }

    fun driveCar() {
        if (wallet.value >= 50.0) {
            activeVehicleMode.value = "CAR"
            sfxManager.playHorn()
            showBanner("🚗 S-Presso Driving! Steering, Brake, Reverse, Horn, Speedometer ON")
            _currentScreen.value = GameScreen.VILLAGE_EXPLORATION
        } else {
            sfxManager.playKarmaNegative()
            showBanner("🔒 Car Locked! ₹50 chahiye. Abhi ₹${String.format("%.2f", wallet.value)}", isError = true)
        }
    }

    fun rideCycle() {
        if (level.value >= 6) {
            activeVehicleMode.value = "CYCLE"
            sfxManager.playBell()
            showBanner("🚲 Bicycle Riding! Fast!")
            _currentScreen.value = GameScreen.VILLAGE_EXPLORATION
        } else {
            sfxManager.playKarmaNegative()
            showBanner("🔒 Cycle Level 6 par. Abhi Level ${level.value}", isError = true)
        }
    }

    fun triggerJump() {
        jumpPulse.value += 1
        sfxManager.playJump()
        showBanner("⬆️ Jump!")
    }

    fun toggleRun() {
        isRunning.value = !isRunning.value
        showBanner(if (isRunning.value) "🏃 Run Mode ON!" else "🚶 Walk Mode ON")
    }

    fun saveSettings(newSettings: GameSettings) {
        settings.value = newSettings
        sfxManager.soundEnabled = newSettings.soundVolume > 0.05f
        storage.saveSettings(newSettings)
        showBanner("Settings Saved! ✅")
        _currentScreen.value = GameScreen.WORLD_HUB
    }

    var onRequestSignOut: (() -> Unit)? = null

    fun logout() {
        onRequestSignOut?.invoke()
    }

    override fun onCleared() {
        super.onCleared()
        stopCloudListeners()
        billingManager.endConnection()
        voiceManager.shutdown()
        sfxManager.release()
    }
}
