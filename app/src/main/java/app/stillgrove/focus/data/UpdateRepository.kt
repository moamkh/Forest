package app.stillgrove.focus.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

data class AppUpdate(
    val tagName: String,
    val versionName: String,
    val title: String,
    val releaseNotes: String,
    val apkUrl: String,
    val publishedAt: String,
)

interface UpdateRepository {
    suspend fun latestRelease(): AppUpdate
}

object ReleaseVersion {
    fun isNewer(candidate: String, current: String): Boolean {
        val candidateParts = numericParts(candidate)
        val currentParts = numericParts(current)
        val length = maxOf(candidateParts.size, currentParts.size)
        for (index in 0 until length) {
            val left = candidateParts.getOrElse(index) { 0 }
            val right = currentParts.getOrElse(index) { 0 }
            if (left != right) return left > right
        }
        return false
    }

    private fun numericParts(value: String): List<Int> =
        Regex("\\d+").findAll(value).mapNotNull { it.value.toIntOrNull() }.toList()
}

class GitHubUpdateRepository : UpdateRepository {
    override suspend fun latestRelease(): AppUpdate {
        val connection = URL(RELEASE_URL).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "StillGrove-Android")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("GitHub returned HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseRelease(body)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val RELEASE_URL = "https://api.github.com/repos/moamkh/Forest/releases/latest"

        fun parseRelease(body: String): AppUpdate {
            val release = JSONObject(body)
            val tag = release.getString("tag_name")
            val assets = release.getJSONArray("assets")
            var apkUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.getString("name") == "StillGrove-universal.apk") {
                    apkUrl = asset.getString("browser_download_url")
                    break
                }
            }
            requireNotNull(apkUrl) { "The latest release has no universal APK" }
            require(apkUrl.startsWith("https://github.com/")) { "Unexpected APK download host" }
            return AppUpdate(
                tagName = tag,
                versionName = tag.removePrefix("v"),
                title = release.optString("name", "Still Grove $tag"),
                releaseNotes = release.optString("body", "No release notes provided."),
                apkUrl = apkUrl,
                publishedAt = release.optString("published_at"),
            )
        }
    }
}
