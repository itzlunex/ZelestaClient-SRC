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
    public void execute(String[] texts) {
        if (texts.length == 0) {
            this.sendUsage();
        } else {
            String s = texts[0].toLowerCase();
            switch (s) {
                case "add":
                    if (texts.length < 2) {
                        ChatUtil.addChatMessage("§7Usage: §f.way add <name> [x y z]");
                        return;
                    }

                    String name = texts[1];
                    Vec3d entityPos;
                    if (texts.length >= 5) {
                        try {
                            entityPos = new Vec3d(Double.parseDouble(texts[2]), Double.parseDouble(texts[3]), Double.parseDouble(texts[4]));
                        } catch (NumberFormatException numberFormatException) {
                            ChatUtil.addChatMessage("§cError: invalid coordinates");
                            return;
                        }
                    } else {
                        if (mc.player == null) {
                            ChatUtil.addChatMessage("§cYou are not in a world, specify coordinates: §f.way add <name> <x> <y> <z>");
                            return;
                        }

                        entityPos = mc.player.getEntityPos();
                    }

                    String address = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
                    String registryKey = mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
                    boolean flag = Unnamed_Abg.put(name, entityPos, ColorUtil.getClientColor1(1), address, registryKey);
                    String s12 = flag ? "§aWaypoint updated: §f" : "§aWaypoint added: §f";
                    int x = (int)entityPos.x;
                    int y = (int)entityPos.y;
                    int z = (int)entityPos.z;
                    ChatUtil.addChatMessage(s12 + name + " §7(" + x + ", " + y + ", " + z + ")");
                    break;
                case "color":
                    if (texts.length < 3) {
                        ChatUtil.addChatMessage("§7Usage: §f.way color <name> <rrggbb>");
                        return;
                    }

                    int color;
                    try {
                        color = 0xFF000000 | Integer.parseInt(texts[2].replace("#", ""), 16);
                    } catch (NumberFormatException numberFormatException) {
                        ChatUtil.addChatMessage("§cError: invalid color, expected hex like §fff7c4d");
                        return;
                    }

                    if (Unnamed_Abg.setColor(texts[1], color)) {
                        String s4 = texts[1];
                        ChatUtil.addChatMessage("§aWaypoint color updated: §f" + s4);
                    } else {
                        String s5 = texts[1];
                        ChatUtil.addChatMessage("§cWaypoint not found: §f" + s5);
                    }
                    break;
                case "delete":
                case "del":
                case "remove":
                    if (texts.length < 2) {
                        ChatUtil.addChatMessage("§7Usage: §f.way delete <name>");
                        return;
                    }

                    if (Unnamed_Abg.remove(texts[1])) {
                        String s6 = texts[1];
                        ChatUtil.addChatMessage("§aWaypoint removed: §f" + s6);
                    } else {
                        String s7 = texts[1];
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

                    for (Unnamed_Abg.All all : Unnamed_Abg.all()) {
                        String s13 = all.name();
                        int x2 = (int)all.pos().x;
                        int y2 = (int)all.pos().y;
                        int z2 = (int)all.pos().z;
                        String s14;
                        if (all.server().isEmpty()) {
                            s14 = "";
                        } else {
                            String s8 = all.server();
                            s14 = " §7(§f" + s8 + "§7)";
                        }

                        ChatUtil.addChatMessage("§8• §f" + s13 + " §7— §f" + x2 + ", " + y2 + ", " + z2 + s14);
                    }
                    break;
                default:
                    this.sendUsage();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        String s = text.toLowerCase();
        if (!s.startsWith("delete ") && !s.startsWith("del ") && !s.startsWith("remove ")) {
            return Stream.of("add", "color", "delete", "clear", "list").filter(text2 -> text2.startsWith(s)).toList();
        } else {
            String s1 = s.substring(0, s.indexOf(32));
            String s2 = s.substring(s1.length() + 1);
            return Unnamed_Abg.names().stream().filter(text2 -> text2.toLowerCase().startsWith(s2)).map(text2 -> s1 + " " + text2).toList();
        }
    }

    private void sendUsage() {
        ChatUtil.addChatMessage(
            "§7.way §fadd §7<name> [x y z] §8| §7.way §fcolor §7<name> <hex> §8| §7.way §fdelete §7<name> §8| §7.way §fclear §8| §7.way §flist"
        );
    }
}
