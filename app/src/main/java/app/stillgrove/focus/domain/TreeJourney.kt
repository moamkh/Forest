package app.stillgrove.focus.domain

import app.stillgrove.focus.data.local.FocusSessionEntity

data class JourneyReward(
    val level: Int,
    val species: TreeSpecies,
    val requiredMinutes: Int,
)

object TreeJourney {
    fun rewards(): List<JourneyReward> =
        TreeCatalog.species
            .filter { it.unlockMinutes > 0 }
            .sortedBy { it.unlockMinutes }
            .mapIndexed { index, species ->
                JourneyReward(index + 1, species, species.unlockMinutes)
            }

    fun totalMinutes(sessions: List<FocusSessionEntity>): Int =
        (StatsCalculator.totalFocusSeconds(sessions) / 60).toInt()

    fun currentLevel(totalMinutes: Int): Int = totalMinutes / 60 + 1

    fun nextReward(totalMinutes: Int): JourneyReward? =
        rewards().firstOrNull { it.requiredMinutes > totalMinutes }

    fun progress(totalMinutes: Int, reward: JourneyReward?): Float =
        reward?.let { (totalMinutes.toFloat() / it.requiredMinutes).coerceIn(0f, 1f) } ?: 1f

    fun remainingMinutes(totalMinutes: Int, reward: JourneyReward?): Int =
        reward?.let { (it.requiredMinutes - totalMinutes).coerceAtLeast(0) } ?: 0
}
