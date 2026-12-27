package com.example.features.world

enum class TileType(val walkable: Boolean) {
    GRASS(true),
    STONE_PATH(true),
    WOOD_FLOOR(true),
    WATER(false),
    WALL(false),
    ROOF(false),
    TREE(false),
    STALL(false),
    BRIDGE(true)
}

enum class InteractableKind {
    NPC,
    CLUE,
    SHOP,
    PORTAL,
    PRACTICE_DESK,
    ROAD_SIGN
}

data class MapInteractable(
    val id: String,
    val x: Int,
    val y: Int,
    val label: String,
    val zhLabel: String,
    val kind: InteractableKind,
    val targetId: String,
    val spawnX: Int = 5,
    val spawnY: Int = 4
)

data class VillageAreaMap(
    val id: String,
    val name: String,
    val zhName: String,
    val description: String,
    val width: Int = 10,
    val height: Int = 8,
    val tiles: List<List<TileType>>,
    val interactables: List<MapInteractable>
) {
    fun tileAt(x: Int, y: Int): TileType {
        if (y !in 0 until height || x !in 0 until width) return TileType.WALL
        return tiles[y][x]
    }

    fun isWalkable(x: Int, y: Int): Boolean {
        if (x !in 0 until width || y !in 0 until height) return false
        return tileAt(x, y).walkable
    }

    fun nearbyInteractables(px: Int, py: Int, radius: Int = 1): List<MapInteractable> {
        return interactables.filter {
            kotlin.math.abs(it.x - px) <= radius && kotlin.math.abs(it.y - py) <= radius
        }
    }
}

object QingheWorldCatalog {
    private val G = TileType.GRASS
    private val S = TileType.STONE_PATH
    private val W = TileType.WATER
    private val B = TileType.BRIDGE
    private val T = TileType.TREE
    private val F = TileType.WOOD_FLOOR
    private val R = TileType.ROOF
    private val K = TileType.WALL
    private val M = TileType.STALL

    val areas: List<VillageAreaMap> = listOf(
        // 1. Village Square (清河广场)
        VillageAreaMap(
            id = "qinghe_square",
            name = "Village Square",
            zhName = "清河广场",
            description = "The sunlit heart of Qinghe Village. Stone paths link every district.",
            tiles = listOf(
                listOf(T, T, T, K, S, S, K, T, T, T),
                listOf(T, G, G, G, S, S, G, G, G, T),
                listOf(G, G, G, G, S, S, G, G, G, G),
                listOf(S, S, S, S, S, S, S, S, S, S),
                listOf(S, S, S, S, S, S, S, S, S, S),
                listOf(W, W, W, G, B, B, G, W, W, W),
                listOf(W, W, W, G, B, B, G, W, W, W),
                listOf(T, T, G, G, S, S, G, G, T, T)
            ),
            interactables = listOf(
                MapInteractable("npc_lin_xia", 5, 2, "Talk to Lin Xia", "林夏", InteractableKind.NPC, "lin_xia"),
                MapInteractable("clue_bridge", 6, 5, "Bridge Plaque", "水静心明", InteractableKind.CLUE, "clue_bridge_plaque"),
                MapInteractable("portal_to_training", 4, 0, "Training Hall", "北·学堂", InteractableKind.PORTAL, "qinghe_training", 4, 6),
                MapInteractable("portal_to_market", 0, 3, "Market", "西·集市", InteractableKind.PORTAL, "qinghe_market", 8, 4),
                MapInteractable("portal_to_restaurant", 9, 3, "Noodle House", "东·面馆", InteractableKind.PORTAL, "qinghe_restaurant", 1, 4),
                MapInteractable("portal_to_residential", 4, 7, "Residential Lane", "南·民居", InteractableKind.PORTAL, "qinghe_residential", 4, 1)
            )
        ),
        // 2. Market & Tea Stall (集市茶铺)
        VillageAreaMap(
            id = "qinghe_market",
            name = "Market & Tea Stall",
            zhName = "集市茶铺",
            description = "Wood-framed market stalls scent the air with jasmine tea and crisp apples.",
            tiles = listOf(
                listOf(K, R, R, R, K, R, R, R, K, T),
                listOf(K, M, M, M, S, M, M, M, G, T),
                listOf(G, S, S, S, S, S, S, S, G, G),
                listOf(G, S, S, S, S, S, S, S, S, S),
                listOf(G, S, S, S, S, S, S, S, S, S),
                listOf(G, S, S, G, S, S, G, S, G, G),
                listOf(T, G, G, G, S, S, G, G, G, T),
                listOf(T, T, T, T, T, T, T, T, T, T)
            ),
            interactables = listOf(
                MapInteractable("npc_master_chen", 2, 2, "Talk to Master Chen", "陈师傅", InteractableKind.NPC, "master_chen"),
                MapInteractable("shop_market_stall", 6, 2, "Open Tea & Market Stall", "茶铺商店", InteractableKind.SHOP, "shop_market"),
                MapInteractable("portal_market_to_square", 9, 4, "Village Square", "东·广场", InteractableKind.PORTAL, "qinghe_square", 1, 4)
            )
        ),
        // 3. Restaurant / Noodle House (清河面馆)
        VillageAreaMap(
            id = "qinghe_restaurant",
            name = "Qinghe Noodle House",
            zhName = "清河面馆",
            description = "Steam curls from Wei Ming's hand-pulled noodle kitchen beside warm wooden tables.",
            tiles = listOf(
                listOf(K, K, R, R, R, R, R, R, K, K),
                listOf(K, F, M, M, M, M, F, F, F, K),
                listOf(K, F, F, F, F, F, F, F, F, K),
                listOf(S, S, F, F, F, F, F, F, F, K),
                listOf(S, S, F, F, F, F, F, F, F, K),
                listOf(K, F, F, M, F, F, M, F, F, K),
                listOf(K, F, F, F, F, F, F, F, F, K),
                listOf(K, K, K, K, K, K, K, K, K, K)
            ),
            interactables = listOf(
                MapInteractable("npc_wei_ming", 3, 2, "Talk to Wei Ming", "伟明", InteractableKind.NPC, "wei_ming"),
                MapInteractable("shop_noodle_counter", 5, 2, "Order Food & Tea", "点餐菜单", InteractableKind.SHOP, "shop_restaurant"),
                MapInteractable("portal_rest_to_square", 0, 4, "Village Square", "西·广场", InteractableKind.PORTAL, "qinghe_square", 8, 4)
            )
        ),
        // 4. Residential Area (民居巷)
        VillageAreaMap(
            id = "qinghe_residential",
            name = "Residential Lane",
            zhName = "民居巷",
            description = "Quiet courtyard homes adorned with red lanterns. The southern road leads toward Lantern Market.",
            tiles = listOf(
                listOf(T, T, G, G, S, S, G, G, T, T),
                listOf(G, G, G, G, S, S, G, G, G, G),
                listOf(G, R, R, G, S, S, G, R, R, G),
                listOf(G, K, K, G, S, S, G, K, K, G),
                listOf(G, G, G, S, S, S, S, G, G, G),
                listOf(T, G, G, G, S, S, G, G, G, T),
                listOf(T, T, G, G, S, S, G, G, T, T),
                listOf(T, T, T, K, S, S, K, T, T, T)
            ),
            interactables = listOf(
                MapInteractable("clue_lantern", 7, 4, "Lantern Post Note", "门开待归", InteractableKind.CLUE, "clue_lantern_seal"),
                MapInteractable("road_sign_ch2", 5, 6, "Future Road Sign", "灯笼集市", InteractableKind.ROAD_SIGN, "lantern_market"),
                MapInteractable("portal_res_to_square", 4, 0, "Village Square", "北·广场", InteractableKind.PORTAL, "qinghe_square", 4, 6)
            )
        ),
        // 5. Training Hall (清河学堂)
        VillageAreaMap(
            id = "qinghe_training",
            name = "Training Hall",
            zhName = "清河学堂",
            description = "Peaceful timber hall with calligraphy desks and grammar scrolls.",
            tiles = listOf(
                listOf(K, K, R, R, R, R, R, R, K, K),
                listOf(K, F, F, F, F, F, F, F, F, K),
                listOf(K, F, M, F, F, F, F, M, F, K),
                listOf(K, F, F, F, F, F, F, F, F, K),
                listOf(K, F, F, M, F, F, M, F, F, K),
                listOf(K, F, F, F, F, F, F, F, F, K),
                listOf(K, F, F, F, S, S, F, F, F, K),
                listOf(K, K, K, K, S, S, K, K, K, K)
            ),
            interactables = listOf(
                MapInteractable("desk_writing", 2, 3, "Calligraphy Desk", "练字台", InteractableKind.PRACTICE_DESK, "WRITING"),
                MapInteractable("desk_grammar", 7, 3, "Grammar Scrolls", "语法书架", InteractableKind.PRACTICE_DESK, "GRAMMAR"),
                MapInteractable("desk_vocab", 4, 5, "Study Table", "生词复习", InteractableKind.PRACTICE_DESK, "VOCAB"),
                MapInteractable("portal_train_to_square", 4, 7, "Village Square", "南·广场", InteractableKind.PORTAL, "qinghe_square", 4, 1)
            )
        )
    )

    fun byId(areaId: String): VillageAreaMap = areas.find { it.id == areaId } ?: areas.first()
}

/**
 * Pure movement & collision helper testable without UI.
 */
object WorldMovementEngine {
    fun tryMove(area: VillageAreaMap, currentX: Int, currentY: Int, dx: Int, dy: Int): Pair<Int, Int> {
        val nextX = (currentX + dx).coerceIn(0, area.width - 1)
        val nextY = (currentY + dy).coerceIn(0, area.height - 1)
        return if (area.isWalkable(nextX, nextY)) nextX to nextY else currentX to currentY
    }
}
