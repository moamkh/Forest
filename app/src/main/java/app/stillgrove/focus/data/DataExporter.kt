package app.stillgrove.focus.data

import app.stillgrove.focus.data.local.StillGroveDatabase
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class DataExporter(private val db: StillGroveDatabase, private val settings: SettingsRepository) {
    suspend fun export(): String {
        val appSettings = settings.settings.first()
        return JSONObject().apply {
            put("format", "still-grove-export-v1")
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONObject().apply {
                put("userName", appSettings.userName)
                put("deepFocus", appSettings.deepFocus)
                put("allowlist", JSONArray(appSettings.allowlist))
                put("blockedPackages", JSONArray(appSettings.blockedPackages))
                put("customTags", JSONArray(appSettings.customTags))
            })
            put("focusSessions", JSONArray().apply {
                db.sessions().all().forEach { session ->
                    put(JSONObject().apply {
                        put("id", session.id); put("startedAt", session.startedAt)
                        put("durationSeconds", session.durationSeconds); put("tag", session.tag)
                        put("speciesId", session.speciesId); put("status", session.status.name)
                        put("coinsAwarded", session.coinsAwarded)
                    })
                }
            })
            put("plantedTrees", JSONArray().apply {
                db.trees().observePlanted().first().forEach { tree ->
                    put(JSONObject().apply {
                        put("speciesId", tree.speciesId); put("plantedAt", tree.plantedAt); put("withered", tree.withered)
                    })
                }
            })
            put("wallet", JSONArray().apply {
                db.wallet().observeEntries().first().forEach { entry ->
                    put(JSONObject().apply { put("id", entry.id); put("amount", entry.amount); put("reason", entry.reason); put("createdAt", entry.createdAt) })
                }
            })
            put("schedules", JSONArray().apply {
                db.schedules().observeAll().first().forEach { schedule ->
                    put(JSONObject().apply {
                        put("label", schedule.label); put("startMinute", schedule.startMinute); put("endMinute", schedule.endMinute)
                        put("daysMask", schedule.daysMask); put("blockedPackages", JSONArray(schedule.blockedPackages)); put("enabled", schedule.enabled)
                    })
                }
            })
            put("mindfulSessions", JSONArray().apply {
                db.mindful().observeAll().first().forEach { mindful ->
                    put(JSONObject().apply { put("startedAt", mindful.startedAt); put("durationSeconds", mindful.durationSeconds); put("pattern", mindful.pattern); put("soundscape", mindful.soundscape) })
                }
            })
            put("redemptions", JSONArray().apply {
                db.redemptions().observeAll().first().forEach { pledge ->
                    put(JSONObject().apply { put("id", pledge.id); put("createdAt", pledge.createdAt); put("coinsSpent", pledge.coinsSpent); put("treesRequested", pledge.treesRequested); put("status", pledge.status); put("partnerReference", pledge.partnerReference) })
                }
            })
        }.toString(2)
    }
}
