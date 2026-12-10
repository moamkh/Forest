package app.stillgrove.focus

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.stillgrove.focus.data.FocusRepository
import app.stillgrove.focus.data.SettingsRepository
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.data.local.StillGroveDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FocusRepositoryTest {
    private lateinit var db: StillGroveDatabase
    private lateinit var repository: FocusRepository
    private lateinit var settings: SettingsRepository

    @Before
    fun setup() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        db = Room.inMemoryDatabaseBuilder(context, StillGroveDatabase::class.java).build()
        settings = SettingsRepository(context)
        settings.clearAll()
        repository = FocusRepository(db, settings)
        repository.initialize()
    }

    @After
    fun close() { db.close() }

    @Test
    fun completionIsAtomicAndIdempotent() = runTest {
        val id = repository.startSession(1500, "Study", "sprout")
        repository.completeSession(id)
        repository.completeSession(id)
        assertEquals(SessionStatus.COMPLETED, db.sessions().get(id)?.status)
        assertEquals(150, db.wallet().balance())
        assertEquals(1, db.trees().observePlanted().first().size)
        assertNotNull(db.trees().observePlanted().first().firstOrNull())
    }

    @Test
    fun allFeaturesTripleCoinsAndAbandonmentDoesNotReward() = runTest {
        val completed = repository.startSession(60, "Work", "sprout")
        repository.completeSession(completed)
        assertEquals(6, db.wallet().balance())
        val failed = repository.startSession(60, "Work", "sprout")
        repository.abandonSession(failed)
        repository.completeSession(failed)
        assertEquals(6, db.wallet().balance())
        assertEquals(1, db.trees().observePlanted().first().count { it.withered })
    }

    @Test
    fun focusMilestoneUnlocksSpeciesAutomatically() = runTest {
        val id = repository.startSession(1800, "Study", "sprout")
        repository.completeSession(id)
        assertEquals(true, db.trees().isOwned("pine"))
    }

    @Test
    fun specialEditionTreeUnlocksWithoutBilling() = runTest {
        repeat(6) {
            val id = repository.startSession(1500, "Study", "sprout")
            repository.completeSession(id)
        }
        repository.unlockSpecies("moon_pine")
        assertEquals(true, db.trees().isOwned("moon_pine"))
        assertEquals(0, db.wallet().balance())
    }

    @Test
    fun treeUnlockSpendsCoinsOnce() = runTest {
        repeat(3) {
            val id = repository.startSession(1500, "Study", "sprout")
            repository.completeSession(id)
        }
        repository.unlockSpecies("oak")
        assertEquals(330, db.wallet().balance())
        assertEquals(true, db.trees().isOwned("oak"))
    }
}
