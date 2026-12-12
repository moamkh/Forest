package app.stillgrove.focus.domain

import androidx.compose.ui.graphics.Color

private var nextCuratedIndex = 0

private fun curated(
    name: String,
    scientificName: String,
    trait: String,
    shape: TreeShape,
    leafForm: LeafForm,
    foliage: Color,
    accent: Color? = null,
    bark: Color = Color(0xFF76573E),
    spread: Float = 0.5f,
    leafScale: Float = 1f,
    crownWidth: Float = 1f,
    crownHeight: Float = 1f,
    swayDuration: Int = 5200,
    motion: MotionStyle? = null,
): TreeSpecies {
    val index = nextCuratedIndex++
    return TreeSpecies(
        id = "curated_" + name.lowercase().replace(' ', '_'),
        name = name,
        description = "$scientificName · $trait",
        price = 180 + index * 17,
        unlockMinutes = if (index % 6 == 0) (index + 1) * 30 else 0,
        foliage = foliage,
        specialEdition = index % 11 == 0,
        shape = shape,
        animation = TreeAnimationProfile(
            leafForm = leafForm,
            motionStyle = motion ?: defaultMotion(name, leafForm),
            bark = bark,
            accent = accent,
            branchSpread = spread,
            leafScale = leafScale,
            crownWidth = crownWidth,
            crownHeight = crownHeight,
            swayDuration = swayDuration,
        ),
    )
}

private fun defaultMotion(name: String, leafForm: LeafForm): MotionStyle = when {
    name == "Golden Chain Tree" || name == "Japanese Snowbell" -> MotionStyle.CASCADING_BLOOM
    name == "Dove Tree" -> MotionStyle.DOVE_FLUTTER
    name == "Golden Rain Tree" -> MotionStyle.SPRAY_RIPPLE
    name == "Kentucky Coffee Tree" || name == "Japanese Raisin Tree" -> MotionStyle.CONE_BOUNCE
    leafForm == LeafForm.PALMATE -> MotionStyle.SPIRAL_LEAVES
    leafForm == LeafForm.HEART -> MotionStyle.BUD_HEARTBEAT
    leafForm == LeafForm.FEATHER -> MotionStyle.FOLDING_LEAFLETS
    leafForm == LeafForm.NEEDLE -> MotionStyle.NEEDLE_CANDLES
    leafForm == LeafForm.SCALE -> MotionStyle.SPRAY_RIPPLE
    else -> MotionStyle.PETAL_BURST
}

val curatedSpecies: List<TreeSpecies> = listOf(
    curated("Japanese Maple", "Acer palmatum", "Layered branches and hand-shaped red leaves.", TreeShape.ROUND, LeafForm.PALMATE, Color(0xFFB45548), spread = 0.58f, leafScale = 0.9f, swayDuration = 4800),
    curated("Paperbark Maple", "Acer griseum", "Cinnamon bark and warm three-lobed leaves.", TreeShape.VASE, LeafForm.PALMATE, Color(0xFFC17A45), bark = Color(0xFFA66545), spread = 0.52f, swayDuration = 5400),
    curated("Trident Maple", "Acer buergerianum", "Three-lobed leaves with an amber autumn crown.", TreeShape.TALL, LeafForm.PALMATE, Color(0xFFB86542), spread = 0.55f, swayDuration = 5000),
    curated("Vine Maple", "Acer circinatum", "A loose green crown with gently spreading limbs.", TreeShape.FLAT_TOP, LeafForm.PALMATE, Color(0xFF7E9C58), spread = 0.62f, crownWidth = 1.1f, swayDuration = 4700),
    curated("Snakebark Maple", "Acer davidii", "Green striped bark and delicate palmate leaves.", TreeShape.TALL, LeafForm.PALMATE, Color(0xFF7F9F65), bark = Color(0xFF4E6C55), spread = 0.56f, swayDuration = 5600),
    curated("Japanese Zelkova", "Zelkova serrata", "A graceful vase of fine serrated foliage.", TreeShape.TALL, LeafForm.BROAD, Color(0xFF7E9A5C), spread = 0.64f, crownWidth = 1.16f, swayDuration = 5900),
    curated("Chinese Elm", "Ulmus parvifolia", "Mottled bark beneath a dense rounded crown.", TreeShape.VASE, LeafForm.BROAD, Color(0xFF6F925A), bark = Color(0xFF84664A), spread = 0.53f, swayDuration = 5300),
    curated("Wych Elm", "Ulmus glabra", "Broad vase limbs with textured green leaves.", TreeShape.VASE, LeafForm.BROAD, Color(0xFF69824D), spread = 0.65f, crownWidth = 1.18f, swayDuration = 6100),
    curated("European White Elm", "Ulmus laevis", "A tall vase of pale serrated leaves.", TreeShape.VASE, LeafForm.BROAD, Color(0xFF8B9B60), spread = 0.62f, crownWidth = 1.14f, swayDuration = 5700),
    curated("Cucumber Tree", "Magnolia acuminata", "Large green leaves and pale cucumber-colored blooms.", TreeShape.TALL, LeafForm.BROAD, Color(0xFF7D9854), accent = Color(0xFFD9E09A), spread = 0.54f, swayDuration = 5100),
    curated("Saucer Magnolia", "Magnolia × soulangeana", "Large pink-white cups bloom before the leaves.", TreeShape.BLOSSOM, LeafForm.BLOOM, Color(0xFFD4A0A5), accent = Color(0xFFF0D5DC), spread = 0.56f, swayDuration = 4600),
    curated("Star Magnolia", "Magnolia stellata", "Many narrow white petals in a star-shaped bloom.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFFE0B7C2), accent = Color(0xFFF8E7E8), spread = 0.52f, swayDuration = 4900),
    curated("Southern Magnolia", "Magnolia grandiflora", "Glossy evergreen leaves and creamy white flowers.", TreeShape.TALL, LeafForm.BROAD, Color(0xFF3F704B), accent = Color(0xFFF3E4CC), spread = 0.5f, swayDuration = 6200),
    curated("Sweetbay Magnolia", "Magnolia virginiana", "Silver-backed leaves and soft ivory blossoms.", TreeShape.VASE, LeafForm.BROAD, Color(0xFF638551), accent = Color(0xFFF4E8D4), spread = 0.55f, swayDuration = 5500),
    curated("Fringe Tree", "Chionanthus virginicus", "Airy clusters of delicate white fringe flowers.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFF9BB56C), accent = Color(0xFFEEE9DA), spread = 0.6f, swayDuration = 4400),
    curated("Kousa Dogwood", "Cornus kousa", "White pointed bracts above layered branches.", TreeShape.FLAT_TOP, LeafForm.BLOOM, Color(0xFF83A064), accent = Color(0xFFF2EFE1), spread = 0.57f, swayDuration = 5200),
    curated("Flowering Dogwood", "Cornus florida", "Pink-white bracts framed by small green leaves.", TreeShape.BLOSSOM, LeafForm.BLOOM, Color(0xFF86A367), accent = Color(0xFFF0D8DF), spread = 0.58f, swayDuration = 4700),
    curated("Pacific Dogwood", "Cornus nuttallii", "Large creamy bracts over upright green foliage.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFF6F925D), accent = Color(0xFFF3EEDB), spread = 0.54f, swayDuration = 5800),
    curated("Eastern Redbud", "Cercis canadensis", "Rose-pink flowers arrive before heart-shaped leaves.", TreeShape.BLOSSOM, LeafForm.HEART, Color(0xFFC46E96), accent = Color(0xFFE598BC), spread = 0.6f, swayDuration = 4500),
    curated("Judas Tree", "Cercis siliquastrum", "Magenta buds followed by rounded heart leaves.", TreeShape.VASE, LeafForm.HEART, Color(0xFFB86592), accent = Color(0xFFE38DBB), spread = 0.58f, swayDuration = 4800),
    curated("Golden Chain Tree", "Laburnum anagyroides", "Long cascades of golden pea-like flowers.", TreeShape.WILLOW, LeafForm.BLOOM, Color(0xFF8C9A54), accent = Color(0xFFE7C34A), spread = 0.54f, swayDuration = 5000),
    curated("Japanese Snowbell", "Styrax japonicus", "Pendulous white bells beneath horizontal branches.", TreeShape.WILLOW, LeafForm.BLOOM, Color(0xFF6E8C58), accent = Color(0xFFF0EEE4), spread = 0.6f, crownWidth = 1.15f, swayDuration = 5300),
    curated("Persian Silk Tree", "Albizia julibrissin", "Fern-like leaves with soft pink silk flowers.", TreeShape.ROUND, LeafForm.FEATHER, Color(0xFF7EA36B), accent = Color(0xFFE78CA9), spread = 0.62f, crownWidth = 1.15f, swayDuration = 4600),
    curated("Kentucky Coffee Tree", "Gymnocladus dioicus", "Large compound leaves and dark seed pods.", TreeShape.ROUND, LeafForm.FEATHER, Color(0xFF64804D), accent = Color(0xFF756449), spread = 0.55f, swayDuration = 5900),
    curated("Honey Locust", "Gleditsia triacanthos", "Fine pinnate foliage that filters the light.", TreeShape.ROUND, LeafForm.FEATHER, Color(0xFF9BA75C), accent = Color(0xFFC3B36A), spread = 0.61f, swayDuration = 4300),
    curated("Black Locust", "Robinia pseudoacacia", "Compound leaves with hanging white racemes.", TreeShape.ROUND, LeafForm.FEATHER, Color(0xFF7E9E58), accent = Color(0xFFECE8D8), spread = 0.56f, swayDuration = 5100),
    curated("Pagoda Tree", "Styphnolobium japonicum", "Creamy flower panicles above a broad crown.", TreeShape.ROUND, LeafForm.BLOOM, Color(0xFF68884F), accent = Color(0xFFEEE5C9), spread = 0.59f, swayDuration = 5700),
    curated("Amur Cork Tree", "Phellodendron amurense", "Thick cork bark and golden compound foliage.", TreeShape.FLAT_TOP, LeafForm.FEATHER, Color(0xFFB59B52), bark = Color(0xFF8C6E46), spread = 0.57f, swayDuration = 6000),
    curated("Chinese Pistache", "Pistacia chinensis", "Fine pinnate leaves with a warm orange cast.", TreeShape.VASE, LeafForm.FEATHER, Color(0xFFB76E43), spread = 0.58f, swayDuration = 4900),
    curated("Smoke Tree", "Cotinus coggygria", "A soft pink haze of airy flower plumes.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFFA98483), accent = Color(0xFFD4A6B0), spread = 0.63f, swayDuration = 4700),
    curated("Franklin Tree", "Franklinia alatamaha", "White camellia flowers and rich autumn foliage.", TreeShape.TALL, LeafForm.BLOOM, Color(0xFFA86D48), accent = Color(0xFFF4EBDD), spread = 0.53f, swayDuration = 5600),
    curated("Japanese Stewartia", "Stewartia japonica", "White blossoms above warm patterned bark.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFF8B9D5E), accent = Color(0xFFF3E8D5), bark = Color(0xFF936849), spread = 0.55f, swayDuration = 5400),
    curated("Dove Tree", "Davidia involucrata", "Large white bracts float like doves among the leaves.", TreeShape.TALL, LeafForm.BLOOM, Color(0xFF75915B), accent = Color(0xFFF7F4E8), spread = 0.58f, swayDuration = 4800),
    curated("Empress Tree", "Paulownia tomentosa", "Large leaves and upright violet flower clusters.", TreeShape.VASE, LeafForm.HEART, Color(0xFF6E8E58), accent = Color(0xFFA77AA5), spread = 0.61f, swayDuration = 5200),
    curated("Golden Rain Tree", "Koelreuteria paniculata", "Yellow flower panicles and papery seed pods.", TreeShape.VASE, LeafForm.BLOOM, Color(0xFF88984F), accent = Color(0xFFE6C44C), spread = 0.57f, swayDuration = 5100),
    curated("Japanese Raisin Tree", "Hovenia dulcis", "Glossy green foliage and small russet fruit.", TreeShape.ROUND, LeafForm.BROAD, Color(0xFF73965B), accent = Color(0xFFB69A6A), spread = 0.55f, swayDuration = 5800),
    curated("Korean Fir", "Abies koreana", "Compact dark needles and upright violet cones.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF3E6B58), accent = Color(0xFF6E547E), spread = 0.28f, crownWidth = 0.76f, swayDuration = 6300),
    curated("Fraser Fir", "Abies fraseri", "Soft dark-green needles in a narrow pyramid.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF3C634E), spread = 0.29f, crownWidth = 0.78f, swayDuration = 6100),
    curated("Balsam Fir", "Abies balsamea", "Dense fragrant needles with upright cones.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF3F6A52), spread = 0.3f, crownWidth = 0.8f, swayDuration = 6000),
    curated("Nordmann Fir", "Abies nordmanniana", "A symmetrical spire of deep green needles.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF355D48), spread = 0.27f, crownWidth = 0.74f, swayDuration = 6500),
    curated("Serbian Spruce", "Picea omorika", "A slim crown with drooping outer branchlets.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF456B5A), spread = 0.3f, crownWidth = 0.72f, swayDuration = 6200),
    curated("Oriental Spruce", "Picea orientalis", "Short dark needles on horizontal layered limbs.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF4B7057), spread = 0.32f, crownWidth = 0.82f, swayDuration = 5900),
    curated("Himalayan Blue Pine", "Pinus wallichiana", "Long blue-green needles with a soft droop.", TreeShape.PINE, LeafForm.NEEDLE, Color(0xFF5C8073), spread = 0.52f, leafScale = 1.18f, swayDuration = 4700),
    curated("Japanese Black Pine", "Pinus thunbergii", "Dark paired needles on a flat irregular crown.", TreeShape.FLAT_TOP, LeafForm.NEEDLE, Color(0xFF355C48), spread = 0.6f, crownWidth = 1.28f, crownHeight = 0.78f, swayDuration = 5600),
    curated("Japanese White Pine", "Pinus parviflora", "Soft silvery-green needles in an open crown.", TreeShape.PINE, LeafForm.NEEDLE, Color(0xFF6E8B72), spread = 0.54f, swayDuration = 5300),
    curated("Bosnian Pine", "Pinus heldreichii", "Long dense needles in a narrow evergreen crown.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF3D6552), spread = 0.3f, crownWidth = 0.77f, swayDuration = 6400),
    curated("Swiss Stone Pine", "Pinus cembra", "Five-needle clusters on a calm upright form.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFF486F5B), spread = 0.31f, crownWidth = 0.79f, swayDuration = 6100),
    curated("Japanese Larch", "Larix kaempferi", "Soft needles that turn golden before falling.", TreeShape.COLUMNAR, LeafForm.NEEDLE, Color(0xFFA5A05A), spread = 0.34f, crownWidth = 0.84f, swayDuration = 5000),
    curated("Western Red Cedar", "Thuja plicata", "Flat evergreen sprays in a broad column.", TreeShape.COLUMNAR, LeafForm.SCALE, Color(0xFF3B684F), spread = 0.33f, crownWidth = 0.86f, swayDuration = 5700),
    curated("Hinoki Cypress", "Chamaecyparis obtusa", "Fan-shaped scale sprays and small orange cones.", TreeShape.COLUMNAR, LeafForm.SCALE, Color(0xFF476F55), accent = Color(0xFFB47C4D), spread = 0.34f, crownWidth = 0.88f, swayDuration = 5500),
)
