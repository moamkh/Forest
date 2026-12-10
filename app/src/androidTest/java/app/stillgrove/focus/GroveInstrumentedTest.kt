package app.stillgrove.focus

import androidx.test.platform.app.InstrumentationRegistry
import app.stillgrove.focus.focus.FocusService
import kotlinx.coroutines.runBlocking
import org.junit.Before

abstract class GroveInstrumentedTest {
    @Before
    fun resetLocalState() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = context.applicationContext as StillGroveApp
        FocusService.stop(context)
        runBlocking {
            app.container.database.clearAllTables()
            app.container.settings.clearAll()
            app.container.repository.initialize()
        }
    }
}
