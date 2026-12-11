package app.stillgrove.focus.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import app.stillgrove.focus.BuildConfig
import app.stillgrove.focus.data.AppUpdate
import app.stillgrove.focus.data.ReleaseVersion
import app.stillgrove.focus.data.UpdateRepository
import java.io.File
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.stillgrove.focus.AppContainer
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.data.AppSettings
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.MindfulSessionEntity
import app.stillgrove.focus.data.local.OwnedSpeciesEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.data.local.RedemptionEntity
import app.stillgrove.focus.data.local.ScheduleEntity
import app.stillgrove.focus.data.local.WalletEntryEntity
import app.stillgrove.focus.focus.FocusService
import app.stillgrove.focus.focus.ReminderScheduler
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppUiState(
    val settings: AppSettings = AppSettings(),
    val activeSession: FocusSessionEntity? = null,
    val sessions: List<FocusSessionEntity> = emptyList(),
    val plantedTrees: List<PlantedTreeEntity> = emptyList(),
    val ownedSpecies: List<OwnedSpeciesEntity> = emptyList(),
    val balance: Int = 0,
    val walletEntries: List<WalletEntryEntity> = emptyList(),
    val schedules: List<ScheduleEntity> = emptyList(),
    val selectedTree: String = "sprout",
    val mindfulSessions: List<MindfulSessionEntity> = emptyList(),
    val redemptions: List<RedemptionEntity> = emptyList(),
)

data class UpdateUiState(
    val checking: Boolean = false,
    val available: AppUpdate? = null,
    val message: String = "",
    val downloading: Boolean = false,
    val progress: Int? = null,
    val downloadedFile: File? = null,
    val needsInstallPermission: Boolean = false,
    val installPromptShown: Boolean = false,
)

private data class CoreSnapshot(
    val settings: AppSettings,
    val active: FocusSessionEntity?,
    val sessions: List<FocusSessionEntity>,
    val trees: List<PlantedTreeEntity>,
    val owned: List<OwnedSpeciesEntity>,
)

private data class DataSnapshot(
    val core: CoreSnapshot,
    val balance: Int,
    val schedules: List<ScheduleEntity>,
    val selectedTree: String,
    val mindful: List<MindfulSessionEntity>,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val container: AppContainer = (application as StillGroveApp).container
    private val repository = container.repository
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()
    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState
    internal var updateRepository: UpdateRepository = container.updateRepository

    init {
        checkForUpdates()
    }

    private val core = combine(
        container.settings.settings,
        repository.activeSession,
        repository.allSessions,
        repository.plantedTrees,
        repository.ownedSpecies,
        ::CoreSnapshot,
    )

    private val dataSnapshot = combine(
        core,
        repository.balance,
        repository.schedules,
        container.settings.selectedTree,
        repository.mindfulSessions,
        ::DataSnapshot,
    )

    val state: StateFlow<AppUiState> = combine(
        dataSnapshot,
        repository.walletEntries,
        repository.redemptions,
    ) { data, wallet, redemptions ->
        AppUiState(
            settings = data.core.settings,
            activeSession = data.core.active,
            sessions = data.core.sessions,
            plantedTrees = data.core.trees,
            ownedSpecies = data.core.owned,
            balance = data.balance,
            walletEntries = wallet,
            schedules = data.schedules,
            selectedTree = data.selectedTree,
            mindfulSessions = data.mindful,
            redemptions = redemptions,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    fun completeOnboarding() = launch { container.settings.setOnboardingComplete(true) }
    fun setDeepFocus(value: Boolean) = launch { container.settings.setDeepFocus(value) }
    fun setNotifications(value: Boolean) = launch { container.settings.setNotifications(value) }
    fun setSound(value: Boolean) = launch { container.settings.setSound(value) }
    fun setReducedMotion(value: Boolean) = launch { container.settings.setReducedMotion(value) }
    fun setDarkTheme(value: Boolean) = launch { container.settings.setDarkTheme(value) }
    fun setUserName(value: String) = launch { container.settings.setUserName(value.trim().ifBlank { "Guest Grower" }) }
    fun setSoundscape(value: String) = launch { container.settings.setSoundscape(value) }
    fun setReminderEnabled(value: Boolean) = launch {
        container.settings.setReminderEnabled(value)
        if (value) ReminderScheduler.schedule(getApplication(), state.value.settings.reminderHour)
        else ReminderScheduler.cancel(getApplication())
    }
    fun setReminderHour(value: Int) = launch {
        container.settings.setReminderHour(value)
        if (state.value.settings.reminderEnabled) ReminderScheduler.schedule(getApplication(), value)
    }
    fun setAllowlist(value: Set<String>) = launch { container.settings.setAllowlist(value) }
    fun setBlockedPackages(value: Set<String>) = launch { container.settings.setBlockedPackages(value) }
    fun selectTree(id: String) = launch { container.settings.setSelectedTree(id) }

    fun startFocus(durationSeconds: Long, tag: String) = launch {
        repository.startSession(durationSeconds, tag, state.value.selectedTree)
        FocusService.start(getApplication())
        _events.emit("Your ${state.value.selectedTree.replace('_', ' ')} is planted. Stay present.")
    }

    fun abandonFocus() = launch {
        state.value.activeSession?.let { repository.abandonSession(it.id) }
        FocusService.stop(getApplication())
        _events.emit("The tree withered. Your next session is a fresh start.")
    }

    fun unlockTree(id: String) = launch {
        repository.unlockSpecies(id)
        container.settings.setSelectedTree(id)
        _events.emit("A new species is ready to plant.")
    }

    fun addTag(tag: String) = launch { repository.addTag(tag) }

    fun saveSchedule(
        id: String? = null,
        label: String,
        startMinute: Int,
        endMinute: Int,
        daysMask: Int,
        blockedPackages: Set<String>,
        enabled: Boolean = true,
    ) = launch {
        require(label.isNotBlank()) { "Give this schedule a name" }
        require(daysMask != 0) { "Select at least one day" }
        require(blockedPackages.isNotEmpty()) { "Select at least one app to block" }
        container.database.schedules().upsert(
            ScheduleEntity(
                id = id ?: UUID.randomUUID().toString(),
                label = label.trim(),
                startMinute = startMinute,
                endMinute = endMinute,
                daysMask = daysMask,
                blockedPackages = blockedPackages,
                enabled = enabled,
            ),
        )
        _events.emit("Time Guard schedule saved")
    }

    fun toggleSchedule(schedule: ScheduleEntity) = launch {
        container.database.schedules().upsert(schedule.copy(enabled = !schedule.enabled))
    }

    fun deleteSchedule(id: String) = launch {
        container.database.schedules().delete(id)
        _events.emit("Schedule deleted")
    }

    fun recordMindful(durationSeconds: Long, pattern: String) = launch {
        repository.recordMindful(durationSeconds, pattern, state.value.settings.selectedSoundscape)
        _events.emit("Mindful break saved")
    }

    fun requestRealTreePledge() = launch {
        repository.requestRealTreePledge()
        _events.emit("Pledge recorded. No donation is made until a verified partner accepts it.")
    }

    fun exportData(uri: Uri) = launch {
        val json = container.exporter.export()
        withContext(Dispatchers.IO) {
            getApplication<StillGroveApp>().contentResolver.openOutputStream(uri, "wt")?.use {
                it.write(json.toByteArray())
            } ?: error("Could not open the export file")
        }
        _events.emit("Data export complete")
    }

    fun deleteAllData() = launch {
        FocusService.stop(getApplication())
        ReminderScheduler.cancel(getApplication())
        container.database.clearAllTables()
        container.settings.clearAll()
        repository.initialize()
        _events.emit("All local data deleted")
    }

    fun checkForUpdates(manual: Boolean = false) {
        if (_updateState.value.checking) return
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(checking = true, message = if (manual) "Checking GitHub releases…" else "")
            try {
                val lastCheck = container.settings.lastUpdateCheck.first()
                if (!manual && System.currentTimeMillis() - lastCheck < 86_400_000L) {
                    return@launch
                }
                val update = updateRepository.latestRelease()
                container.settings.setLastUpdateCheck(System.currentTimeMillis())
                val dismissedTag = container.settings.dismissedUpdateTag.first()
                if (ReleaseVersion.isNewer(update.tagName, BuildConfig.VERSION_NAME) &&
                    (manual || dismissedTag != update.tagName)
                ) {
                    _updateState.value = _updateState.value.copy(available = update, message = "Update available")
                } else {
                    _updateState.value = _updateState.value.copy(
                        available = null,
                        message = if (manual) "You’re up to date." else "",
                    )
                }
            } catch (error: Exception) {
                Log.w("UpdateCheck", "Release check failed", error)
                if (manual) {
                    _updateState.value = _updateState.value.copy(message = error.message ?: "Could not check for updates")
                }
            } finally {
                _updateState.value = _updateState.value.copy(checking = false)
            }
        }
    }

    fun dismissUpdate() {
        val update = _updateState.value.available ?: return
        _updateState.value = _updateState.value.copy(available = null, message = "Update dismissed. You’ll be notified about the next release.")
        viewModelScope.launch {
            container.settings.setDismissedUpdateTag(update.tagName)
        }
    }

    fun downloadAndInstall() {
        val update = _updateState.value.available ?: return
        if (_updateState.value.downloading) return
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(downloading = true, message = "Downloading update…", progress = null)
            try {
                val id = container.updateDownloads.enqueue(update)
                var complete = false
                while (!complete) {
                    val status = container.updateDownloads.status(id, update)
                    _updateState.value = _updateState.value.copy(progress = status.progress)
                    when {
                        status.failed -> error("APK download failed")
                        status.completed && status.file != null -> {
                            val needsPermission = container.updateDownloads.needsInstallPermission()
                            _updateState.value = _updateState.value.copy(
                                downloading = false,
                                downloadedFile = status.file,
                                needsInstallPermission = needsPermission,
                                message = if (needsPermission) "Allow installation to finish the update" else "Opening the Android installer…",
                            )
                            if (!needsPermission) installDownloadedUpdate()
                            complete = true
                        }
                        else -> delay(500)
                    }
                }
            } catch (error: Exception) {
                _updateState.value = _updateState.value.copy(downloading = false, message = error.message ?: "Download failed")
            }
        }
    }

    fun openInstallSettings() {
        container.updateDownloads.openInstallSettings()
    }

    fun onResume() {
        _updateState.value.downloadedFile ?: return
        if (_updateState.value.installPromptShown) return
        if (container.updateDownloads.needsInstallPermission()) {
            _updateState.value = _updateState.value.copy(installPromptShown = true)
            openInstallSettings()
        } else {
            installDownloadedUpdate()
        }
    }

    private fun installDownloadedUpdate() {
        val file = _updateState.value.downloadedFile ?: return
        if (_updateState.value.installPromptShown) return
        _updateState.value = _updateState.value.copy(installPromptShown = true, available = null, message = "Android installer opened")
        container.updateDownloads.install(file)
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }
                .onFailure { _events.emit(it.message ?: "Something went wrong. Please try again.") }
        }
    }
}
