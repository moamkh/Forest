package app.stillgrove.focus

import app.stillgrove.focus.data.GitHubUpdateRepository
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.runBlocking
import app.stillgrove.focus.data.ReleaseVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateRepositoryTest {
    @Before
    fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ApplicationProvider.getApplicationContext<Context>())
    }

    @Test
    fun semanticVersionsCompareCorrectly() {
        assertTrue(ReleaseVersion.isNewer("v1.0.1", "1.0.0"))
        assertTrue(ReleaseVersion.isNewer("v1.1.0", "1.0.0"))
        assertFalse(ReleaseVersion.isNewer("v1.0.0", "1.0.0"))
        assertFalse(ReleaseVersion.isNewer("v1.0.0", "1.0.1"))
        assertTrue(ReleaseVersion.isNewer("v1.0.0.1", "1.0.0"))
    }

    @Test
    fun latestReleaseParsesNotesAndUniversalApk() {
        val update = GitHubUpdateRepository.parseRelease(
            """
            {
              "tag_name": "v1.0.1",
              "name": "Still Grove 1.0.1",
              "body": "New focus tools and animated trees",
              "published_at": "2026-12-11T00:00:00Z",
              "assets": [
                {"name":"notes.txt","browser_download_url":"https://github.com/moamkh/Forest/releases/download/v1.0.1/notes.txt"},
                {"name":"StillGrove-universal.apk","browser_download_url":"https://github.com/moamkh/Forest/releases/download/v1.0.1/StillGrove-universal.apk"}
              ]
            }
            """.trimIndent(),
        )
        assertEquals("v1.0.1", update.tagName)
        assertEquals("1.0.1", update.versionName)
        assertEquals("New focus tools and animated trees", update.releaseNotes)
        assertTrue(update.apkUrl.endsWith("StillGrove-universal.apk"))
    }

    @Test
    fun pagesMirrorIsUsedWhenGitHubApiIsUnavailable() {
        val mirrorBody = """
            {
              "tag_name": "v1.1.1",
              "name": "Still Grove 1.1.1",
              "body": "Reliable update mirror",
              "published_at": "2026-12-11T00:00:00Z",
              "assets": [{
                "name": "StillGrove-universal.apk",
                "browser_download_url": "${GitHubUpdateRepository.PAGES_APK_URL}"
              }]
            }
        """.trimIndent()
        val update = runBlocking {
            GitHubUpdateRepository(listOf("primary", "mirror")) { url ->
                FakeConnection(if (url == "primary") null else mirrorBody)
            }.latestRelease()
        }
        assertEquals("v1.1.1", update.tagName)
        assertEquals(GitHubUpdateRepository.PAGES_APK_URL, update.apkUrl)
    }

    private class FakeConnection(private val body: String?) : HttpURLConnection(URL("https://example.test")) {
        override fun getResponseCode(): Int = if (body == null) 503 else 200
        override fun getInputStream() = body.orEmpty().byteInputStream()
        override fun disconnect() = Unit
        override fun usingProxy(): Boolean = false
        override fun connect() = Unit
    }
}
