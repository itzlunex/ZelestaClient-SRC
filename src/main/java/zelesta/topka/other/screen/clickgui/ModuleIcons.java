package zelesta.topka.other.screen.clickgui;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;

@Environment(EnvType.CLIENT)
public final class ModuleIcons {
    private ModuleIcons() {
    }

    public static String group(Module module) {
        String name = module.getName().toLowerCase(Locale.ROOT);

        return switch (module.getCategory()) {
            case COMBAT -> {
                switch (name) {
                    case "aimassist":
                    case "attackaura":
                    case "triggerbot":
                    case "criticals":
                    case "shieldbreaker":
                    case "shielddesync":
                    case "maceaura":
                    case "maceexploit":
                    case "hitboxes":
                    case "hitboxexpander":
                    case "backtrack":
                        yield "Melee";
                    case "attributeswap":
                    case "autoexp":
                    case "autogapple":
                    case "autosoup":
                    case "autoswap":
                    case "autototem":
                    case "noslotchange":
                        yield "Equipment";
                    case "crystalaura":
                    case "crystalmacro":
                    case "anchormacro":
                    case "autoanchor":
                    case "antianchor":
                    case "antibed":
                        yield "Crystals";
                    case "antitrap":
                    case "autotrap":
                    case "autoweb":
                    case "autodripstone":
                    case "trapescaper":
                        yield "Traps";
                    case "arrowcart":
                    case "autocart":
                    case "bowspam":
                    case "bowaimbot":
                    case "clickpearl":
                    case "targetpearl":
                        yield "Projectiles";
                    case "elytratarget":
                    case "maceelytratarget":
                    case "sprintreset":
                    case "targetstrafe":
                    case "velocity":
                        yield "Movement";
                    default:
                        yield "Utility";
                }
            }
            case MOVEMENT -> {
                switch (name) {
                    case "autowalk":
                    case "movefix":
                    case "noslow":
                    case "safewalk":
                    case "speed":
                    case "sprint":
                    case "step":
                    case "strafe":
                    case "noweb":
                        yield "Ground";
                    case "boatfly":
                    case "elytraboost":
                    case "elytrafly":
                    case "flight":
                    case "superfirework":
                    case "tridentfly":
                        yield "Flight";
                    case "airjump":
                    case "antilevitation":
                    case "antivoid":
                    case "autojump":
                    case "edgejump":
                    case "highjump":
                    case "longjump":
                    case "nofall":
                    case "windhop":
                        yield "Jumps";
                    case "boatcontrol":
                    case "jesus":
                    case "noclip":
                    case "phase":
                    case "scaffold":
                    case "spider":
                    case "waterspeed":
                        yield "Terrain";
                    default:
                        yield "Utility";
                }
            }
            case PLAYER -> {
                switch (name) {
                    case "autoarmor":
                    case "autotool":
                    case "chestswap":
                    case "elytrahelper":
                    case "inventorymove":
                    case "xcarry":
                        yield "Inventory";
                    case "airplace":
                    case "autosign":
                    case "fastplace":
                    case "fastbreak":
                    case "ghosthand":
                    case "nointeract":
                    case "reach":
                        yield "Blocks";
                    case "autoaccept":
                    case "autoleave":
                    case "autoreconnect":
                    case "autorespawn":
                    case "deathcoords":
                    case "stashfinder":
                    case "useworldtracker":
                        yield "Session";
                    case "clickhelper":
                    case "freecam":
                    case "freelook":
                    case "mousetweaks":
                    case "multitask":
                    case "nodelay":
                    case "nopush":
                        yield "Controls";
                    default:
                        yield "Automation";
                }
            }
            case RENDER -> iconFor(module);
            case OTHER -> {
                switch (name) {
                    case "antihunger":
                    case "antykostka":
                    case "antikostka":
                    case "autopotion":
                    case "cheststealer":
                    case "inventorycleaner":
                    case "inventorytweaks":
                        yield "Items";
                    case "basefinder":
                    case "fakeplayer":
                    case "nuker":
                    case "suschunks":
                    case "watersteal":
                        yield "World";
                    case "discordrpc":
                    case "fpsoptimizer":
                    case "nameprotect":
                    case "coordsmask":
                    case "soundblocker":
                    case "voiceassistant":
                        yield "Social";
                    case "anticheatdetect":
                    case "antivanish":
                    case "clientspoofer":
                    case "donutsmp":
                    case "flagdetector":
                        yield "Server";
                    default:
                        yield "Utility";
                }
            }
        };
    }

    public static List<String> order(Category render) {
        return switch (render) {
            case COMBAT -> List.of("Melee", "Equipment", "Crystals", "Traps", "Projectiles", "Movement", "Utility");
            case MOVEMENT -> List.of("Ground", "Flight", "Jumps", "Terrain", "Utility");
            case PLAYER -> List.of("Inventory", "Blocks", "Session", "Controls", "Automation");
            case RENDER -> List.of("ESP", "World", "Effects", "View", "Markers", "Lighting", "Motion", "Interface", "Models", "Other");
            case OTHER -> List.of("Items", "World", "Social", "Server", "Utility");
        };
    }

    public static String categoryIcon(Category category) {
        return switch (category) {
            case COMBAT -> "A";
            case MOVEMENT -> "B";
            case PLAYER -> "C";
            case RENDER -> "D";
            case OTHER -> "E";
        };
    }

    public static String groupIcon(String text, Module module) {
        return switch (text) {
            case "Melee" -> "#48";
            case "Equipment" -> "#18";
            case "Crystals" -> "#19";
            case "Traps" -> "#25";
            case "Projectiles" -> "#20";
            case "Movement", "Flight" -> "#21";
            case "Ground" -> "B";
            case "Jumps" -> "#22";
            case "Terrain" -> "#23";
            case "Inventory" -> "#24";
            case "Blocks" -> "#14";
            case "Session" -> "#26";
            case "Controls" -> "#27";
            case "Automation" -> "#28";
            case "ESP" -> "#3";
            case "Markers" -> "#13";
            case "World" -> module.getCategory() == Category.OTHER ? "#29" : "#4";
            case "Effects" -> "#8";
            case "View" -> "#9";
            case "Lighting" -> "#12";
            case "Motion" -> "#17";
            case "Interface" -> "#16";
            case "Models" -> "#14";
            case "Items" -> "U";
            case "Social" -> "#30";
            case "Server" -> "M";
            case "Other" -> "#15";
            default -> "#43";
        };
    }

    private static String iconFor(Module module) {
        String bigName = module.getBigName();

        return switch (bigName) {
            case "Entity Esp", "Arrows", "Chams", "Ghosted", "Name Tag", "See Invisibles", "Target Esp", "Tracers" -> "ESP";
            case "Block ESP", "Block Highlight", "Storage Tracker", "Logout Spots", "Waypoints", "TNT Timer" -> "Markers";
            case "Custom Fog", "Shader Sky", "Storm Effects", "Wet World", "Wind Sway", "Raindrops", "Chunk Animator" -> "World";
            case "Full Bright", "Time", "Ambience", "Color Grade", "Saturation" -> "Lighting";
            case "ClickEffect", "Explosion Wave", "Hit Color", "Hit Particles", "Hit Effect", "Critical Hit Effect", "Kill Effect", "Totem Pop", "Potion Effects" -> "Effects";
            case "Fire Flies", "Jump Circle", "Jump Particles", "Jump Effect", "Trails", "Trajectories", "World Particles", "World Cubes" -> "Motion";
            case "Aspect Ratio", "CameraClip", "Smooth Camera", "Blur", "Motion Blur", "ViewModel", "Zoom", "Item Chams", "Echo Hand" -> "View";
            case "Click Gui", "HUD", "Cross Hair", "Text Lyrics", "Trident HUD", "Shulker Preview", "Removals", "Animations" -> "Interface";
            case "Capes", "Wings", "Hats", "Emotes", "AnimatedPet", "BabyMod", "Custom Swords", "Item Replacer", "Liquid Armor", "End Crystals" -> "Models";
            default -> "Other";
        };
    }
}
