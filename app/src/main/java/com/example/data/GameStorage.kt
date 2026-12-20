package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.GameSettings
import com.example.model.WalletTransaction
import java.security.MessageDigest

class GameStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("world_of_karma_prefs", Context.MODE_PRIVATE)

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun accountExists(username: String): Boolean {
        val key = "user_${username.trim().lowercase()}"
        return prefs.contains(key)
    }

    fun createAccount(username: String, password: String): Boolean {
        val normalized = username.trim().lowercase()
        if (prefs.contains("user_$normalized")) return false
        prefs.edit()
            .putString("user_$normalized", hashPassword(password))
            .putString("display_$normalized", username.trim())
            .apply()
        return true
    }

    fun verifyLogin(username: String, password: String): Boolean {
        val normalized = username.trim().lowercase()
        val savedHash = prefs.getString("user_$normalized", null) ?: return false
        return savedHash == hashPassword(password)
    }

    fun resetPassword(username: String, newPassword: String): Boolean {
        val normalized = username.trim().lowercase()
        if (!prefs.contains("user_$normalized")) return false
        prefs.edit().putString("user_$normalized", hashPassword(newPassword)).apply()
        return true
    }

    fun setCurrentUser(username: String?) {
        prefs.edit().putString("current_user", username).apply()
    }

    fun getCurrentUser(): String? = prefs.getString("current_user", null)

    fun saveProgress(
        wallet: Double,
        level: Int,
        task: Int,
        best: Int,
        better: Int,
        bad: Int,
        betterPending: Int,
        selectedFamilyIndex: Int,
        selectedGender: String,
        rank: String,
        inventory: List<String>,
        equippedItems: Set<String>,
        rewardedMissions: Set<String>,
        activeFace: String,
        activeCloth: String,
        activeVoicePack: String
    ) {
        prefs.edit()
            .putString("wallet", wallet.toString())
            .putInt("level", level)
            .putInt("task", task)
            .putInt("best", best)
            .putInt("better", better)
            .putInt("bad", bad)
            .putInt("better_pending", betterPending)
            .putInt("family_index", selectedFamilyIndex)
            .putString("selected_gender", selectedGender)
            .putString("rank", rank)
            .putString("inventory", inventory.joinToString("||"))
            .putStringSet("equipped_items", equippedItems)
            .putStringSet("rewarded_missions", rewardedMissions)
            .putString("active_face", activeFace)
            .putString("active_cloth", activeCloth)
            .putString("active_voice_pack", activeVoicePack)
            .apply()
    }

    fun saveTransactions(transactions: List<WalletTransaction>) {
        val encoded = transactions.take(30).joinToString("@@") {
            "${it.id}##${it.label}##${it.prevBalance}##${it.delta}##${it.newBalance}"
        }
        prefs.edit().putString("wallet_tx", encoded).apply()
    }

    fun loadTransactions(): List<WalletTransaction> {
        val raw = prefs.getString("wallet_tx", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("@@").mapNotNull { chunk ->
            val parts = chunk.split("##")
            if (parts.size == 5) {
                WalletTransaction(
                    id = parts[0],
                    label = parts[1],
                    prevBalance = parts[2].toDoubleOrNull() ?: 0.0,
                    delta = parts[3].toDoubleOrNull() ?: 0.0,
                    newBalance = parts[4].toDoubleOrNull() ?: 0.0
                )
            } else null
        }
    }

    fun savePurchaseHistory(history: List<String>) {
        prefs.edit().putString("purchase_history", history.joinToString("||")).apply()
    }

    fun loadPurchaseHistory(): List<String> {
        val raw = prefs.getString("purchase_history", "") ?: ""
        return raw.split("||").filter { it.isNotBlank() }
    }

    fun loadWallet(): Double = prefs.getString("wallet", "0.0")?.toDoubleOrNull() ?: 0.0
    fun loadLevel(): Int = prefs.getInt("level", 1).coerceIn(1, 10)
    fun loadTask(): Int = prefs.getInt("task", 1).coerceIn(1, 10)
    fun loadBest(): Int = prefs.getInt("best", 0)
    fun loadBetter(): Int = prefs.getInt("better", 0)
    fun loadBad(): Int = prefs.getInt("bad", 0)
    fun loadBetterPending(): Int = prefs.getInt("better_pending", 0)
    fun loadFamilyIndex(): Int = prefs.getInt("family_index", 0).coerceIn(0, 9)
    fun loadGender(): String = prefs.getString("selected_gender", "Male") ?: "Male"
    fun loadRank(): String = prefs.getString("rank", "Normal") ?: "Normal"
    fun loadEquippedItems(): Set<String> = prefs.getStringSet("equipped_items", setOf("Basic Cloth"))?.toSet() ?: setOf("Basic Cloth")
    fun loadRewardedMissions(): Set<String> = prefs.getStringSet("rewarded_missions", emptySet())?.toSet() ?: emptySet()
    fun loadActiveFace(): String = prefs.getString("active_face", "Natural") ?: "Natural"
    fun loadActiveCloth(): String = prefs.getString("active_cloth", "Basic Cloth") ?: "Basic Cloth"
    fun loadActiveVoicePack(): String = prefs.getString("active_voice_pack", "Default") ?: "Default"

    fun loadInventory(): List<String> {
        val raw = prefs.getString("inventory", "Basic Cloth") ?: "Basic Cloth"
        return raw.split("||").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Basic Cloth") }
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putString("graphics", settings.graphics)
            .putFloat("sound_vol", settings.soundVolume)
            .putFloat("music_vol", settings.musicVolume)
            .putFloat("voice_vol", settings.voiceVolume)
            .putFloat("cam_sens", settings.cameraSensitivity)
            .putFloat("ctrl_sens", settings.controlSensitivity)
            .putInt("fps_target", settings.fpsTarget)
            .putString("language", settings.language)
            .putBoolean("allow_friends", settings.allowFriendRequests)
            .apply()
    }

    fun loadSettings(): GameSettings {
        return GameSettings(
            graphics = prefs.getString("graphics", "Medium") ?: "Medium",
            soundVolume = prefs.getFloat("sound_vol", 0.8f),
            musicVolume = prefs.getFloat("music_vol", 0.6f),
            voiceVolume = prefs.getFloat("voice_vol", 0.85f),
            cameraSensitivity = prefs.getFloat("cam_sens", 0.6f),
            controlSensitivity = prefs.getFloat("ctrl_sens", 0.6f),
            fpsTarget = prefs.getInt("fps_target", 60),
            language = prefs.getString("language", "Hindi") ?: "Hindi",
            allowFriendRequests = prefs.getBoolean("allow_friends", true)
        )
    }
}
