package app.stillgrove.focus.domain

import androidx.compose.ui.graphics.Color

data class TreeSpecies(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val unlockMinutes: Int,
    val foliage: Color,
    val specialEdition: Boolean = false,
    val seasonal: Boolean = false,
    val shape: TreeShape = TreeShape.ROUND,
    val animation: TreeAnimationProfile? = null,
)

enum class TreeShape { ROUND, TALL, PINE, BLOSSOM, WILLOW, VASE, COLUMNAR, FLAT_TOP }

object TreeCatalog {
    private val baseSpecies = listOf(
        TreeSpecies("sprout", "Meadow Sprout", "A small beginning with a whole forest ahead.", 0, 0, Color(0xFF6E9E73)),
        TreeSpecies("oak", "Quiet Oak", "Steady branches for steady habits.", 120, 0, Color(0xFF416B50)),
        TreeSpecies("pine", "Highland Pine", "A patient evergreen from cooler slopes.", 180, 30, Color(0xFF315D4B), shape = TreeShape.PINE),
        TreeSpecies("birch", "Silver Birch", "Pale bark and light, dancing leaves.", 240, 60, Color(0xFF8FAF78), shape = TreeShape.TALL),
        TreeSpecies("maple", "Ember Maple", "Warm color earned through deep work.", 300, 120, Color(0xFFC8754F)),
        TreeSpecies("willow", "River Willow", "Soft branches for unhurried attention.", 360, 180, Color(0xFF709B7B), shape = TreeShape.WILLOW),
        TreeSpecies("cherry", "Cherry Blossom", "A brief bloom made to be remembered.", 450, 300, Color(0xFFDDA6A6), shape = TreeShape.BLOSSOM),
        TreeSpecies("cedar", "Ancient Cedar", "A calm canopy with deep roots.", 540, 600, Color(0xFF365F50), shape = TreeShape.TALL),
        TreeSpecies("olive", "Silver Olive", "A resilient tree for daily practice.", 650, 900, Color(0xFF8B9B6B)),
        TreeSpecies("baobab", "Giant Baobab", "A landmark built one session at a time.", 800, 1200, Color(0xFF668158), shape = TreeShape.TALL),
        TreeSpecies("jacaranda", "Jacaranda", "A violet canopy after a lasting streak.", 950, 1800, Color(0xFF9A8DB5), shape = TreeShape.BLOSSOM),
        TreeSpecies("redwood", "Old Redwood", "The quiet giant of a mature forest.", 1200, 3000, Color(0xFF2F5948), shape = TreeShape.TALL),
        TreeSpecies("winter_holly", "Winter Holly", "A limited winter planting.", 700, 0, Color(0xFF486B54), seasonal = true, shape = TreeShape.PINE),
        TreeSpecies("moon_pine", "Moonlit Pine", "A special-edition canopy for late-night focus.", 900, 0, Color(0xFF45656A), specialEdition = true, shape = TreeShape.PINE),
        TreeSpecies("golden_ginkgo", "Golden Ginkgo", "A special-edition tree with fan-shaped leaves.", 1000, 0, Color(0xFFD0A54E), specialEdition = true),
    )

    private val botanicalNames = listOf(
        "Alder", "Almond", "Apple", "Apricot", "Ash", "Aspen", "Banyan", "Beech",
        "Black Tupelo", "Blue Spruce", "Box Elder", "Buckeye", "Camphor", "Catalpa",
        "Chestnut", "Cypress", "Dogwood", "Douglas Fir", "Eucalyptus", "Fig", "Ginkgo",
        "Hawthorn", "Hazel", "Hemlock", "Hickory", "Holly", "Hornbeam", "Juniper",
        "Katsura", "Larch", "Linden", "Magnolia", "Mesquite", "Mimosa", "Mulberry",
        "Norway Spruce", "Pecan", "Persimmon", "Plane Tree", "Plum", "Poplar", "Quince",
        "Red Maple", "River Birch", "Rowan", "Sassafras", "Scots Pine", "Sequoia",
        "Serviceberry", "Silver Fir", "Sourwood", "Sugar Maple", "Sweetgum", "Sycamore",
        "Tamarack", "Tulip Tree", "Walnut", "White Oak", "White Pine", "Wild Cherry",
        "Winged Elm", "Yellow Birch", "Yew", "Acacia", "Bamboo", "Cacao", "Coconut Palm",
        "Date Palm", "Dragon Tree", "Frankincense", "Guava", "Jujube", "Kapok", "Kauri",
        "Mahogany", "Mangrove", "Moringa", "Neem", "Papaya", "Pomegranate", "Rubber Tree",
        "Sandalwood", "Teak", "Wattle", "Arbutus", "Bottle Tree", "Cedar of Lebanon",
    )

    private val additionalSpecies = botanicalNames.mapIndexed { index, name ->
        val shape = TreeShape.entries[index % TreeShape.entries.size]
        val colors = listOf(
            Color(0xFF557A55), Color(0xFF7F9E68), Color(0xFF3E6C5B),
            Color(0xFF9EAA70), Color(0xFFB97A57), Color(0xFF7A947B),
        )
        TreeSpecies(
            id = "botanical_" + name.lowercase().replace(' ', '_'),
            name = name,
            description = "A ${shape.name.lowercase()} silhouette for patient, steady progress.",
            price = 140 + (index % 20) * 45 + (index / 20) * 100,
            unlockMinutes = if (index % 4 == 0) 60 * (index + 1) else 0,
            foliage = colors[index % colors.size],
            specialEdition = index > 0 && index % 23 == 0,
            seasonal = index > 0 && index % 19 == 0,
            shape = shape,
            animation = TreeAnimationProfile(
                leafForm = if (shape == TreeShape.PINE) LeafForm.NEEDLE else LeafForm.BROAD,
                motionStyle = when {
                    shape == TreeShape.PINE -> MotionStyle.NEEDLE_CANDLES
                    shape == TreeShape.BLOSSOM -> MotionStyle.PETAL_BURST
                    shape == TreeShape.WILLOW -> MotionStyle.CASCADING_BLOOM
                    index % 3 == 0 -> MotionStyle.SPIRAL_LEAVES
                    index % 3 == 1 -> MotionStyle.FOLDING_LEAFLETS
                    else -> MotionStyle.SPRAY_RIPPLE
                },
            ),
        )
    }

    val species: List<TreeSpecies> get() = baseSpecies + additionalSpecies + curatedSpecies

    private val byId = species.associateBy(TreeSpecies::id)
    fun get(id: String): TreeSpecies = byId[id] ?: species.first()
    fun defaults(): Set<String> = species.filter { it.price == 0 }.mapTo(mutableSetOf(), TreeSpecies::id)
}
