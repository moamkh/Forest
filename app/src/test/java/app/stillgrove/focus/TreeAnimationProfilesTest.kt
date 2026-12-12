package app.stillgrove.focus

import app.stillgrove.focus.domain.curatedSpecies
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.domain.treeOrigin
import app.stillgrove.focus.ui.components.buildTreeBranches
import app.stillgrove.focus.ui.components.buildTreeLeaves
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TreeAnimationProfilesTest {
    @Test
    fun everySpeciesHasAnIllustratedGrowthSheet() {
        TreeCatalog.species.forEach { species ->
            val sheet = File("src/main/assets/trees/${species.id}.webp")
            assertTrue("Missing growth artwork for ${species.name}", sheet.isFile && sheet.length() > 12)
            val header = sheet.inputStream().use { it.readNBytes(12) }
            assertTrue(species.name, String(header, 0, 4, Charsets.US_ASCII) == "RIFF" && String(header, 8, 4, Charsets.US_ASCII) == "WEBP")
        }
    }
    @Test
    fun allCatalogTreesHaveUsableGeometryAndOriginHints() {
        TreeCatalog.species.forEach { species ->
            val branches = buildTreeBranches(species)
            val leaves = buildTreeLeaves(species, branches)
            assertTrue(species.name, branches.isNotEmpty() && leaves.isNotEmpty())
            assertTrue(species.name, branches.all { it.end.x.isFinite() && it.end.y.isFinite() && it.order in 0f..1f })
            assertTrue(species.name, leaves.all { it.center.x.isFinite() && it.center.y.isFinite() && it.order in 0f..1f })
            assertTrue(species.name, !treeOrigin(species).contains("can refer to several species"))
        }
    }

    @Test
    fun everyCuratedTreeHasFiniteBranchesAndLeaves() {
        curatedSpecies.forEach { species ->
            val branches = buildTreeBranches(species)
            val leaves = buildTreeLeaves(species, branches)
            assertTrue(species.name, branches.isNotEmpty())
            assertTrue(species.name, leaves.isNotEmpty())
            branches.forEach { branch ->
                assertTrue(branch.start.x.isFinite() && branch.start.y.isFinite())
                assertTrue(branch.end.x.isFinite() && branch.end.y.isFinite())
                assertTrue(branch.order in 0f..1f)
                assertTrue(branch.end.x in -0.2f..1.2f)
                assertTrue(branch.end.y in -0.2f..1f)
            }
            leaves.forEach { leaf ->
                assertTrue(leaf.center.x.isFinite() && leaf.center.y.isFinite())
                assertTrue(leaf.width > 0 && leaf.height > 0)
                assertTrue(leaf.order in 0f..1f)
            }
        }
    }
}
