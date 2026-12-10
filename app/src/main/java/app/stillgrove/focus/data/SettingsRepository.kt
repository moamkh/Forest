package app.stillgrove.focus.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

data class AppSettings(
    val onboardingComplete: Boolean = false,
    val deepFocus: Boolean = true,
    val allowlist: Set<String> = emptySet(),
    val blockedPackages: Set<String> = emptySet(),
    val notifications: Boolean = true,
    val sound: Boolean = true,
    val reducedMotion: Boolean = false,
    val darkTheme: Boolean = false,
    val userName: String = "Guest Grower",
    val customTags: Set<String> = setOf("Study", "Work", "Reading", "Exercise"),
    val selectedSoundscape: String = "Forest rain",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding_complete")
        val deepFocus = booleanPreferencesKey("deep_focus")
        val allowlist = stringSetPreferencesKey("allowlist")
        val blocked = stringSetPreferencesKey("blocked_packages")
        val notifications = booleanPreferencesKey("notifications")
        val sound = booleanPreferencesKey("sound")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val userName = stringPreferencesKey("user_name")
        val customTags = stringSetPreferencesKey("custom_tags")
        val soundscape = stringPreferencesKey("soundscape")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val selectedTree = stringPreferencesKey("selected_tree")
        val dismissedUpdateTag = stringPreferencesKey("dismissed_update_tag")
        val lastUpdateCheck = stringPreferencesKey("last_update_check")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { p ->
        AppSettings(
            onboardingComplete = p[Keys.onboarding] ?: false,
            deepFocus = p[Keys.deepFocus] ?: true,
            allowlist = p[Keys.allowlist] ?: emptySet(),
            blockedPackages = p[Keys.blocked] ?: emptySet(),
            notifications = p[Keys.notifications] ?: true,
            sound = p[Keys.sound] ?: true,
            reducedMotion = p[Keys.reducedMotion] ?: false,
            darkTheme = p[Keys.darkTheme] ?: false,
            userName = p[Keys.userName] ?: "Guest Grower",
            customTags = p[Keys.customTags] ?: setOf("Study", "Work", "Reading", "Exercise"),
            selectedSoundscape = p[Keys.soundscape] ?: "Forest rain",
            reminderEnabled = p[Keys.reminderEnabled] ?: false,
            reminderHour = p[Keys.reminderHour] ?: 20,
        )
    }

    val selectedTree: Flow<String> = context.settingsDataStore.data.map { it[Keys.selectedTree] ?: "sprout" }
    val dismissedUpdateTag: Flow<String> = context.settingsDataStore.data.map { it[Keys.dismissedUpdateTag] ?: "" }
    val lastUpdateCheck: Flow<Long> = context.settingsDataStore.data.map { it[Keys.lastUpdateCheck]?.toLongOrNull() ?: 0L }

    suspend fun setOnboardingComplete(value: Boolean) = update { it[Keys.onboarding] = value }
    suspend fun setDeepFocus(value: Boolean) = update { it[Keys.deepFocus] = value }
    suspend fun setAllowlist(value: Set<String>) = update { it[Keys.allowlist] = value }
    suspend fun setBlockedPackages(value: Set<String>) = update { it[Keys.blocked] = value }
    suspend fun setNotifications(value: Boolean) = update { it[Keys.notifications] = value }
    suspend fun setSound(value: Boolean) = update { it[Keys.sound] = value }
    suspend fun setReducedMotion(value: Boolean) = update { it[Keys.reducedMotion] = value }
    suspend fun setDarkTheme(value: Boolean) = update { it[Keys.darkTheme] = value }
    suspend fun setUserName(value: String) = update { it[Keys.userName] = value }
    suspend fun setCustomTags(value: Set<String>) = update { it[Keys.customTags] = value }
    suspend fun setSoundscape(value: String) = update { it[Keys.soundscape] = value }
    suspend fun setSelectedTree(value: String) = update { it[Keys.selectedTree] = value }
    suspend fun setReminderEnabled(value: Boolean) = update { it[Keys.reminderEnabled] = value }
    suspend fun setReminderHour(value: Int) = update { it[Keys.reminderHour] = value.coerceIn(0, 23) }
    suspend fun setDismissedUpdateTag(value: String) = update { it[Keys.dismissedUpdateTag] = value }
    suspend fun setLastUpdateCheck(value: Long) = update { it[Keys.lastUpdateCheck] = value.toString() }
    suspend fun clearAll() = context.settingsDataStore.edit { it.clear() }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.settingsDataStore.edit(block)
    }
}
