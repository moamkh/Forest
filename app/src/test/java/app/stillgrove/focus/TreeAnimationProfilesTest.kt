package app.stillgrove.focus

import app.stillgrove.focus.domain.curatedSpecies
import app.stillgrove.focus.ui.components.buildTreeBranches
import app.stillgrove.focus.ui.components.buildTreeLeaves
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeAnimationProfilesTest {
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
