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

    public static BaseKind of(String var0) {
        if (var0.equals("air") || var0.equals("cave_air") || var0.equals("deepslate") || var0.equals("stone") || var0.equals("tuff") || var0.endsWith("_ore")) {
            return NOTHING;
        } else if (var0.endsWith("shulker_box") || var0.equals("trapped_chest") || var0.endsWith("copper_chest")) {
            return OWN_STORAGE;
        } else if (var0.equals("chest") || var0.equals("barrel")) {
            return STORAGE;
        } else if (var0.equals("hopper") || var0.equals("dispenser") || var0.equals("dropper")) {
            return TRANSFER;
        } else if (var0.equals("observer") || var0.equals("piston") || var0.equals("sticky_piston") || var0.equals("crafter")) {
            return AUTOMATION;
        } else if (var0.equals("farmland")) {
            return SOIL;
        } else if (var0.equals("spawner")) {
            return SPAWNER;
        } else if (SET.contains(var0) || var0.endsWith("anvil")) {
            return MACHINE;
        } else if (SET_2.contains(var0)) {
            return FARM;
        } else {
            switch (var0) {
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
                    if (var0.startsWith("sculk")) {
                        return SCULK;
                    } else if (var0.startsWith("waxed_")) {
                        return COPPER;
                    } else if (var0.contains("tuff_brick") || var0.startsWith("polished_tuff") || var0.startsWith("chiseled_tuff")) {
                        return TUFF;
                    } else if (var0.startsWith("deepslate_brick")
                        || var0.startsWith("deepslate_tile")
                        || var0.startsWith("polished_deepslate")
                        || var0.startsWith("chiseled_deepslate")
                        || var0.startsWith("cracked_deepslate")
                        || var0.startsWith("cobbled_deepslate")) {
                        return CITY;
                    } else if (var0.contains("stone_brick")) {
                        return !var0.startsWith("mossy") && !var0.startsWith("cracked") && !var0.startsWith("infested") ? STRONGHOLD : WORN;
                    } else if (!var0.startsWith("oak_") && !var0.startsWith("dark_oak_")) {
                        return priv_cgz(var0) ? BUILT : NOTHING;
                    } else if (!var0.endsWith("planks")
                        && !var0.endsWith("fence")
                        && !var0.endsWith("log")
                        && !var0.endsWith("slab")
                        && !var0.endsWith("stairs")) {
                        return !var0.endsWith("leaves") && !var0.endsWith("sapling") ? BUILT : NOTHING;
                    } else {
                        return TIMBER;
                    }
            }
        }
    }

    public static boolean keep(BaseKind var0, String var1) {
        return var0 == STORAGE
            || var0 == OWN_STORAGE
            || var0 == TRANSFER
            || var1.equals("ender_chest")
            || var0 == SPAWNER
            || var1.equals("beacon")
            || var1.equals("enchanting_table")
            || var1.endsWith("anvil")
            || var1.equals("trial_spawner")
            || var1.equals("vault")
            || var1.equals("respawn_anchor")
            || var1.equals("tnt");
    }

    private static boolean priv_cgz(String var0) {
        return var0.endsWith("_planks")
            || var0.endsWith("_wool")
            || var0.endsWith("_carpet") && !var0.endsWith("moss_carpet")
            || var0.endsWith("glass")
            || var0.endsWith("glass_pane")
            || var0.endsWith("_bed")
            || var0.endsWith("concrete")
            || var0.endsWith("_powder") && var0.contains("concrete")
            || var0.endsWith("glazed_terracotta")
            || var0.contains("quartz") && !var0.contains("ore")
            || var0.endsWith("_bricks")
            || var0.equals("bricks")
            || var0.endsWith("_stairs")
            || var0.endsWith("_slab")
            || var0.endsWith("_wall")
            || var0.endsWith("_door")
            || var0.endsWith("trapdoor")
            || var0.endsWith("_fence")
            || var0.endsWith("fence_gate")
            || var0.equals("ladder")
            || var0.endsWith("_sign")
            || var0.endsWith("_banner")
            || var0.endsWith("_button")
            || var0.endsWith("pressure_plate")
            || var0.equals("lever")
            || var0.startsWith("redstone_") && !var0.endsWith("ore")
            || var0.equals("sea_lantern")
            || var0.equals("glowstone")
            || var0.equals("shroomlight")
            || var0.endsWith("froglight")
            || var0.endsWith("candle")
            || var0.endsWith("_head")
            || var0.endsWith("_skull")
            || var0.startsWith("smooth_stone")
            || var0.startsWith("polished_")
            || var0.endsWith("end_rod")
            || var0.equals("campfire")
            || var0.equals("soul_campfire")
            || var0.endsWith("_shelf")
            || var0.equals("iron_block")
            || var0.equals("gold_block")
            || var0.equals("diamond_block")
            || var0.equals("emerald_block")
            || var0.equals("netherite_block")
            || var0.endsWith("_log")
            || var0.endsWith("_wood");
    }
}
