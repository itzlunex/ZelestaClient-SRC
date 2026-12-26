package zelesta.topka.features.command.impl;

import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.unsorted.Unnamed_Abg;

@Environment(EnvType.CLIENT)
public class WaypointCommand extends Command implements IMinecraft {
    public WaypointCommand() {
        super("way", ".way <add|color|delete|clear|list>", "Waypoints: markers at coordinates");
        Unnamed_Abg.load();
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length == 0) {
            this.priv_jbi();
        } else {
            String s = var1[0].toLowerCase();
            switch (s) {
                case "add":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("§7Usage: §f.way add <name> [x y z]");
                        return;
                    }

                    String s11 = var1[1];
                    Vec3d vec3d;
                    if (var1.length >= 5) {
                        try {
                            vec3d = new Vec3d(Double.parseDouble(var1[2]), Double.parseDouble(var1[3]), Double.parseDouble(var1[4]));
                        } catch (NumberFormatException var33) {
                            ChatUtil.addChatMessage("§cError: invalid coordinates");
                            return;
                        }
                    } else {
                        if (mc.player == null) {
                            ChatUtil.addChatMessage("§cYou are not in a world, specify coordinates: §f.way add <name> <x> <y> <z>");
                            return;
                        }

                        vec3d = mc.player.getEntityPos();
                    }

                    String s1 = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
                    String s2 = mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
                    boolean flag = Unnamed_Abg.put(s11, vec3d, ColorUtil.getClientColor1(1), s1, s2);
                    String s12 = flag ? "§aWaypoint updated: §f" : "§aWaypoint added: §f";
                    int j2 = (int)vec3d.x;
                    int k2 = (int)vec3d.y;
                    int k = (int)vec3d.z;
                    ChatUtil.addChatMessage(s12 + s11 + " §7(" + j2 + ", " + k2 + ", " + k + ")");
                    break;
                case "color":
                    if (var1.length < 3) {
                        ChatUtil.addChatMessage("§7Usage: §f.way color <name> <rrggbb>");
                        return;
                    }

                    int i2;
                    try {
                        i2 = 0xFF000000 | Integer.parseInt(var1[2].replace("#", ""), 16);
                    } catch (NumberFormatException var32) {
                        ChatUtil.addChatMessage("§cError: invalid color, expected hex like §fff7c4d");
                        return;
                    }

                    if (Unnamed_Abg.setColor(var1[1], i2)) {
                        String s4 = var1[1];
                        ChatUtil.addChatMessage("§aWaypoint color updated: §f" + s4);
                    } else {
                        String s5 = var1[1];
                        ChatUtil.addChatMessage("§cWaypoint not found: §f" + s5);
                    }
                    break;
                case "delete":
                case "del":
                case "remove":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("§7Usage: §f.way delete <name>");
                        return;
                    }

                    if (Unnamed_Abg.remove(var1[1])) {
                        String s6 = var1[1];
                        ChatUtil.addChatMessage("§aWaypoint removed: §f" + s6);
                    } else {
                        String s7 = var1[1];
                        ChatUtil.addChatMessage("§cWaypoint not found: §f" + s7);
                    }
                    break;
                case "clear":
                    int l1 = Unnamed_Abg.size();
                    Unnamed_Abg.clear();
                    ChatUtil.addChatMessage("§aWaypoints removed: §f" + l1);
                    break;
                case "list":
                    if (Unnamed_Abg.isEmpty()) {
                        ChatUtil.addChatMessage("§7No waypoints");
                        return;
                    }

                    int l = Unnamed_Abg.size();
                    ChatUtil.addChatMessage("§7Waypoints (§f" + l + "§7):");

                    for (Unnamed_Abg.All unnamed_abg$all : Unnamed_Abg.all()) {
                        String s13 = unnamed_abg$all.name();
                        int l2 = (int)unnamed_abg$all.pos().x;
                        int i3 = (int)unnamed_abg$all.pos().y;
                        int j3 = (int)unnamed_abg$all.pos().z;
                        String s14;
                        if (unnamed_abg$all.server().isEmpty()) {
                            s14 = "";
                        } else {
                            String s8 = unnamed_abg$all.server();
                            s14 = " §7(§f" + s8 + "§7)";
                        }

                        ChatUtil.addChatMessage("§8• §f" + s13 + " §7— §f" + l2 + ", " + i3 + ", " + j3 + s14);
                    }
                    break;
                default:
                    this.priv_jbi();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        String s = var1.toLowerCase();
        if (!s.startsWith("delete ") && !s.startsWith("del ") && !s.startsWith("remove ")) {
            return Stream.of("add", "color", "delete", "clear", "list").filter(var1x -> var1x.startsWith(s)).toList();
        } else {
            String s1 = s.substring(0, s.indexOf(32));
            String s2 = s.substring(s1.length() + 1);
            return Unnamed_Abg.names().stream().filter(var1x -> var1x.toLowerCase().startsWith(s2)).map(var1x -> s1 + " " + var1x).toList();
        }
    }

    private void priv_jbi() {
        ChatUtil.addChatMessage(
            "§7.way §fadd §7<name> [x y z] §8| §7.way §fcolor §7<name> <hex> §8| §7.way §fdelete §7<name> §8| §7.way §fclear §8| §7.way §flist"
        );
    }
}
