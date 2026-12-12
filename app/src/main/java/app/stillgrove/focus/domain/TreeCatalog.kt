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
        TreeSpecies("oak", "Quiet Oak", "Steady branches for steady habits.", 120, 0, Color(0xFF388755), animation = TreeAnimationProfile(LeafForm.LOBED)),
        TreeSpecies("pine", "Highland Pine", "A patient evergreen from cooler slopes.", 180, 30, Color(0xFF27845A), shape = TreeShape.PINE),
        TreeSpecies("birch", "Silver Birch", "Pale bark and light, dancing leaves.", 240, 60, Color(0xFF8FAF78), shape = TreeShape.TALL),
        TreeSpecies("maple", "Ember Maple", "Warm color earned through deep work.", 300, 120, Color(0xFFE36F36), animation = TreeAnimationProfile(LeafForm.PALMATE)),
        TreeSpecies("willow", "River Willow", "Soft branches for unhurried attention.", 360, 180, Color(0xFF709B7B), shape = TreeShape.WILLOW),
        TreeSpecies("cherry", "Cherry Blossom", "A brief bloom made to be remembered.", 450, 300, Color(0xFFE78DA7), shape = TreeShape.BLOSSOM),
        TreeSpecies("cedar", "Ancient Cedar", "A calm canopy with deep roots.", 540, 600, Color(0xFF365F50), shape = TreeShape.FLAT_TOP, animation = TreeAnimationProfile(LeafForm.NEEDLE, motionStyle = MotionStyle.SPRAY_RIPPLE, crownWidth = 1.18f)),
        TreeSpecies("olive", "Silver Olive", "A resilient tree for daily practice.", 650, 900, Color(0xFF8B9B6B)),
        TreeSpecies("baobab", "Giant Baobab", "A landmark built one session at a time.", 800, 1200, Color(0xFF668158), shape = TreeShape.FLAT_TOP, animation = TreeAnimationProfile(LeafForm.BROAD, branchSpread = .68f, crownWidth = 1.22f, crownHeight = .72f)),
        TreeSpecies("jacaranda", "Jacaranda", "A violet canopy after a lasting streak.", 950, 1800, Color(0xFF9163BA), shape = TreeShape.BLOSSOM),
        TreeSpecies("redwood", "Old Redwood", "The quiet giant of a mature forest.", 1200, 3000, Color(0xFF2F5948), shape = TreeShape.TALL),
        TreeSpecies("winter_holly", "Winter Holly", "A limited winter planting.", 700, 0, Color(0xFF36764D), seasonal = true, shape = TreeShape.ROUND, animation = TreeAnimationProfile(LeafForm.BROAD, motionStyle = MotionStyle.BUD_HEARTBEAT)),
        TreeSpecies("moon_pine", "Moonlit Pine", "A special-edition canopy for late-night focus.", 900, 0, Color(0xFF45656A), specialEdition = true, shape = TreeShape.PINE),
        TreeSpecies("golden_ginkgo", "Golden Ginkgo", "A special-edition tree with fan-shaped leaves.", 1000, 0, Color(0xFFE9B832), specialEdition = true, animation = TreeAnimationProfile(LeafForm.FAN)),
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
        val identity = name.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7fffffff }
        val shape = when {
            name.contains("Palm") || name == "Bamboo" -> TreeShape.TALL
            name in setOf("Juniper", "Yew") -> TreeShape.ROUND
            name == "Scots Pine" -> TreeShape.FLAT_TOP
            listOf("Pine", "Spruce", "Fir", "Cypress", "Hemlock", "Sequoia", "Kauri", "Yew", "Juniper", "Larch", "Tamarack").any(name::contains) -> TreeShape.PINE
            name in setOf("Alder", "Black Tupelo", "Poplar", "Aspen", "River Birch", "Yellow Birch", "Eucalyptus", "Kapok", "Moringa", "Hickory", "Pecan", "Walnut", "Tulip Tree", "Plane Tree", "Sycamore", "Ash", "Teak") -> TreeShape.TALL
            name in setOf("Box Elder", "Buckeye", "Catalpa", "Chestnut", "Hornbeam", "Linden", "Winged Elm", "Rubber Tree") -> TreeShape.VASE
            name in setOf("Acacia", "Banyan", "Cedar of Lebanon", "Dragon Tree", "Mesquite", "Wattle", "Bottle Tree") -> TreeShape.FLAT_TOP
            name in setOf("Almond", "Apricot", "Dogwood", "Hawthorn", "Magnolia", "Mimosa", "Plum", "Quince", "Wild Cherry", "Tulip Tree", "Serviceberry") -> TreeShape.BLOSSOM
            else -> TreeShape.ROUND
        }
        TreeSpecies(
            id = "botanical_" + name.lowercase().replace(' ', '_'),
            name = name,
            description = "A ${shape.name.lowercase()} silhouette for patient, steady progress.",
            price = 140 + (index % 20) * 45 + (index / 20) * 100,
            unlockMinutes = if (index % 4 == 0) 60 * (index + 1) else 0,
            foliage = when (name) {
                "Black Tupelo", "Red Maple", "Sourwood", "Sweetgum", "Sassafras" -> Color(0xFFD95E37)
                "Sugar Maple", "Beech", "Hickory", "Pecan", "Katsura" -> Color(0xFFCF943D)
                "Ginkgo", "Aspen", "Yellow Birch", "Larch", "Tamarack" -> Color(0xFFE0B83D)
                "Plum", "Almond", "Dogwood", "Wild Cherry" -> Color(0xFFE89CB0)
                "Magnolia", "Hawthorn", "Serviceberry" -> Color(0xFF88A966)
                "Blue Spruce", "Silver Fir", "White Pine", "Eucalyptus", "Juniper" -> Color(0xFF618E83)
                "Norway Spruce", "Douglas Fir", "Hemlock", "Yew", "Kauri", "Sequoia" -> Color(0xFF306B50)
                "Scots Pine", "Cypress", "Holly", "Cedar of Lebanon", "Dragon Tree" -> Color(0xFF367D58)
                "Alder", "Ash", "Box Elder", "Buckeye", "Camphor", "Catalpa" -> Color(0xFF5C985C)
                "Chestnut", "Hazel", "Hornbeam", "Linden", "Plane Tree", "Sycamore", "Winged Elm" -> Color(0xFF79A75C)
                "Apple", "Fig", "Mulberry", "Persimmon", "Quince", "Rowan", "Guava", "Jujube", "Pomegranate" -> Color(0xFF4F9257)
                "Banyan", "Kapok", "Mahogany", "Rubber Tree", "Teak", "Mangrove" -> Color(0xFF3D815A)
                "Acacia", "Mesquite", "Wattle", "Neem", "Moringa", "Sandalwood", "Frankincense" -> Color(0xFF77A36A)
                "Coconut Palm", "Date Palm", "Papaya", "Bamboo", "Cacao" -> Color(0xFF399758)
                "Poplar", "River Birch", "Tulip Tree", "Walnut", "White Oak", "Arbutus", "Bottle Tree" -> Color(0xFF73A96B)
                "Apricot" -> Color(0xFFDC9D79)
                "Mimosa" -> Color(0xFF75A773)
                else -> Color(0xFF6D9A78)
            },
            specialEdition = index > 0 && index % 23 == 0,
            seasonal = index > 0 && index % 19 == 0,
            shape = shape,
            animation = TreeAnimationProfile(
                leafForm = when {
                    name in setOf("Juniper", "Yew", "Cypress") -> LeafForm.SCALE
                    shape == TreeShape.PINE || name.contains("Pine") || name == "Cedar of Lebanon" -> LeafForm.NEEDLE
                    name.contains("Oak") -> LeafForm.LOBED
                    name.contains("Maple") || name in setOf("Buckeye", "Sweetgum", "Chestnut", "Sycamore") -> LeafForm.PALMATE
                    name == "Ginkgo" -> LeafForm.FAN
                    name.contains("Palm") || name in setOf("Acacia", "Mimosa", "Ash", "Pecan", "Walnut", "Wattle", "Mesquite", "Neem", "Moringa") -> LeafForm.FEATHER
                    name in setOf("Katsura", "Linden", "Catalpa") -> LeafForm.HEART
                    shape == TreeShape.BLOSSOM -> LeafForm.BLOOM
                    else -> LeafForm.BROAD
                },
                accent = when {
                    name == "Tulip Tree" -> Color(0xFFFFD65E)
                    name == "Magnolia" -> Color(0xFFFFE6E9)
                    name in setOf("Dogwood", "Serviceberry") -> Color(0xFFFFF8E9)
                    name == "Mimosa" -> Color(0xFFF9B2C9)
                    name in setOf("Acacia", "Wattle") -> Color(0xFFFFD75C)
                    shape == TreeShape.BLOSSOM -> Color(0xFFFFD1DD)
                    else -> null
                },
                leafScale = if (name in setOf("Rubber Tree", "Teak", "Catalpa")) 1.25f else 1f,
                swayDuration = 4300 + identity % 2600,
                motionStyle = when {
                    shape == TreeShape.PINE || name.contains("Pine") -> MotionStyle.NEEDLE_CANDLES
                    shape == TreeShape.BLOSSOM -> MotionStyle.PETAL_BURST
                    shape == TreeShape.WILLOW -> MotionStyle.CASCADING_BLOOM
                    name.contains("Palm") || name in setOf("Acacia", "Mimosa") -> MotionStyle.FOLDING_LEAFLETS
                    name.contains("Maple") || name in setOf("Ginkgo", "Sweetgum", "Buckeye") -> MotionStyle.SPIRAL_LEAVES
                    name in setOf("Katsura", "Linden", "Catalpa") -> MotionStyle.BUD_HEARTBEAT
                    name in setOf("Cypress", "Juniper", "Cedar of Lebanon") -> MotionStyle.SPRAY_RIPPLE
                    else -> MotionStyle.SPIRAL_LEAVES
                },
            ),
        )
    }

    val species: List<TreeSpecies> get() = baseSpecies + additionalSpecies + curatedSpecies

    private val byId = species.associateBy(TreeSpecies::id)
    fun get(id: String): TreeSpecies = byId[id] ?: species.first()
    fun defaults(): Set<String> = species.filter { it.price == 0 }.mapTo(mutableSetOf(), TreeSpecies::id)
}
