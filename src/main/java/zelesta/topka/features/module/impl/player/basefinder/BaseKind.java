package zelesta.topka.features.module.impl.player.basefinder;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BaseKind {
    NOTHING,
    STORAGE,
    OWN_STORAGE,
    SPAWNER,
    TRANSFER,
    AUTOMATION,
    SOIL,
    MACHINE,
    FARM,
    BUILT,
    WEB,
    RAIL,
    TIMBER,
    TORCH,
    MOSSY,
    COBBLE,
    COPPER,
    TUFF,
    SCULK,
    CITY,
    STRONGHOLD,
    WORN,
    GEODE,
    PORTAL,
    DOUBT;

    private static final Set<String> SET = Set.of(
        "furnace",
        "blast_furnace",
        "smoker",
        "brewing_stand",
        "enchanting_table",
        "smithing_table",
        "grindstone",
        "stonecutter",
        "loom",
        "cartography_table",
        "fletching_table",
        "composter",
        "beacon",
        "respawn_anchor",
        "lodestone",
        "jukebox",
        "note_block",
        "ender_chest",
        "comparator",
        "repeater",
        "daylight_detector",
        "conduit",
        "target",
        "redstone_block",
        "slime_block",
        "honey_block",
        "bookshelf",
        "crafting_table",
        "scaffolding",
        "item_frame",
        "armor_stand",
        "redstone_lamp",
        "beehive"
    );
    private static final Set<String> SET_2 = Set.of(
        "kelp",
        "kelp_plant",
        "wheat",
        "carrots",
        "potatoes",
        "beetroots",
        "melon_stem",
        "pumpkin_stem",
        "attached_melon_stem",
        "attached_pumpkin_stem",
        "torchflower_crop",
        "pitcher_crop",
        "nether_wart",
        "sugar_cane",
        "bamboo",
        "melon",
        "pumpkin",
        "cactus",
        "cocoa",
        "sweet_berry_bush",
        "hay_block",
        "dried_kelp_block"
    );

    public static BaseKind of(String path) {
        if (path.equals("air") || path.equals("cave_air") || path.equals("deepslate") || path.equals("stone") || path.equals("tuff") || path.endsWith("_ore")) {
            return NOTHING;
        } else if (path.endsWith("shulker_box") || path.equals("trapped_chest") || path.endsWith("copper_chest")) {
            return OWN_STORAGE;
        } else if (path.equals("chest") || path.equals("barrel")) {
            return STORAGE;
        } else if (path.equals("hopper") || path.equals("dispenser") || path.equals("dropper")) {
            return TRANSFER;
        } else if (path.equals("observer") || path.equals("piston") || path.equals("sticky_piston") || path.equals("crafter")) {
            return AUTOMATION;
        } else if (path.equals("farmland")) {
            return SOIL;
        } else if (path.equals("spawner")) {
            return SPAWNER;
        } else if (SET.contains(path) || path.endsWith("anvil")) {
            return MACHINE;
        } else if (SET_2.contains(path)) {
            return FARM;
        } else {
            switch (path) {
                case "cobweb":
                    return WEB;
                case "rail":
                case "powered_rail":
                case "detector_rail":
                case "activator_rail":
                    return RAIL;
                case "torch":
                case "wall_torch":
                case "iron_chain":
                case "chain":
                case "lantern":
                    return TORCH;
                case "mossy_cobblestone":
                    return MOSSY;
                case "cobblestone":
                    return COBBLE;
                case "end_portal_frame":
                case "iron_bars":
                    return STRONGHOLD;
                case "amethyst_block":
                case "budding_amethyst":
                case "calcite":
                case "smooth_basalt":
                case "amethyst_cluster":
                    return GEODE;
                case "crying_obsidian":
                case "netherrack":
                case "magma_block":
                    return PORTAL;
                case "reinforced_deepslate":
                case "soul_lantern":
                case "soul_sand":
                case "soul_fire":
                case "packed_ice":
                case "blue_ice":
                    return CITY;
                case "trial_spawner":
                case "vault":
                case "decorated_pot":
                case "oxidized_copper_grate":
                    return COPPER;
                default:
                    if (path.startsWith("sculk")) {
                        return SCULK;
                    } else if (path.startsWith("waxed_")) {
                        return COPPER;
                    } else if (path.contains("tuff_brick") || path.startsWith("polished_tuff") || path.startsWith("chiseled_tuff")) {
                        return TUFF;
                    } else if (path.startsWith("deepslate_brick")
                        || path.startsWith("deepslate_tile")
                        || path.startsWith("polished_deepslate")
                        || path.startsWith("chiseled_deepslate")
                        || path.startsWith("cracked_deepslate")
                        || path.startsWith("cobbled_deepslate")) {
                        return CITY;
                    } else if (path.contains("stone_brick")) {
                        return !path.startsWith("mossy") && !path.startsWith("cracked") && !path.startsWith("infested") ? STRONGHOLD : WORN;
                    } else if (!path.startsWith("oak_") && !path.startsWith("dark_oak_")) {
                        return isPlayerPlacedPath(path) ? BUILT : NOTHING;
                    } else if (!path.endsWith("planks")
                        && !path.endsWith("fence")
                        && !path.endsWith("log")
                        && !path.endsWith("slab")
                        && !path.endsWith("stairs")) {
                        return !path.endsWith("leaves") && !path.endsWith("sapling") ? BUILT : NOTHING;
                    } else {
                        return TIMBER;
                    }
            }
        }
    }

    public static boolean keep(BaseKind baseKind, String path) {
        return baseKind == STORAGE
            || baseKind == OWN_STORAGE
            || baseKind == TRANSFER
            || path.equals("ender_chest")
            || baseKind == SPAWNER
            || path.equals("beacon")
            || path.equals("enchanting_table")
            || path.endsWith("anvil")
            || path.equals("trial_spawner")
            || path.equals("vault")
            || path.equals("respawn_anchor")
            || path.equals("tnt");
    }

    private static boolean isPlayerPlacedPath(String path) {
        return path.endsWith("_planks")
            || path.endsWith("_wool")
            || path.endsWith("_carpet") && !path.endsWith("moss_carpet")
            || path.endsWith("glass")
            || path.endsWith("glass_pane")
            || path.endsWith("_bed")
            || path.endsWith("concrete")
            || path.endsWith("_powder") && path.contains("concrete")
            || path.endsWith("glazed_terracotta")
            || path.contains("quartz") && !path.contains("ore")
            || path.endsWith("_bricks")
            || path.equals("bricks")
            || path.endsWith("_stairs")
            || path.endsWith("_slab")
            || path.endsWith("_wall")
            || path.endsWith("_door")
            || path.endsWith("trapdoor")
            || path.endsWith("_fence")
            || path.endsWith("fence_gate")
            || path.equals("ladder")
            || path.endsWith("_sign")
            || path.endsWith("_banner")
            || path.endsWith("_button")
            || path.endsWith("pressure_plate")
            || path.equals("lever")
            || path.startsWith("redstone_") && !path.endsWith("ore")
            || path.equals("sea_lantern")
            || path.equals("glowstone")
            || path.equals("shroomlight")
            || path.endsWith("froglight")
            || path.endsWith("candle")
            || path.endsWith("_head")
            || path.endsWith("_skull")
            || path.startsWith("smooth_stone")
            || path.startsWith("polished_")
            || path.endsWith("end_rod")
            || path.equals("campfire")
            || path.equals("soul_campfire")
            || path.endsWith("_shelf")
            || path.equals("iron_block")
            || path.equals("gold_block")
            || path.equals("diamond_block")
            || path.equals("emerald_block")
            || path.equals("netherite_block")
            || path.endsWith("_log")
            || path.endsWith("_wood");
    }
}
