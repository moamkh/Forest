package app.stillgrove.focus

import app.stillgrove.focus.domain.MotionStyle
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.domain.curatedSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeCatalogTest {
    @Test
    fun curatedCollectionHasFiftyDistinctAnimationProfiles() {
        assertEquals(50, curatedSpecies.size)
        assertEquals(50, curatedSpecies.map { it.animation }.distinct().size)
        assertEquals(50, curatedSpecies.map { it.id }.distinct().size)
        assertTrue(curatedSpecies.all { it.description.contains(" · ") })
    }

    @Test
    fun curatedTreesUseDistinctSignatureMotionStyles() {
        val styles = curatedSpecies.map { it.animation?.motionStyle }.toSet()
        assertTrue(styles.size >= 6)
        assertTrue(styles.contains(MotionStyle.SPIRAL_LEAVES))
        assertTrue(styles.contains(MotionStyle.PETAL_BURST))
        assertTrue(styles.contains(MotionStyle.NEEDLE_CANDLES))
        assertTrue(styles.contains(MotionStyle.FOLDING_LEAFLETS))
        assertTrue(styles.contains(MotionStyle.SPRAY_RIPPLE))
    }

    @Test
    fun catalogContainsOverOneHundredUniqueSpecies() {
        assertTrue(TreeCatalog.species.size > 100)
        assertEquals(TreeCatalog.species.size, TreeCatalog.species.map { it.id }.distinct().size)
        assertEquals(TreeCatalog.species.size, TreeCatalog.species.map { it.name }.distinct().size)
    }
}
