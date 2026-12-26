package zelesta.topka.features.command.impl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class ConfigCommand extends Command {
    private static final List<String> LIST = List.of("save", "load", "list", "dir");

    public ConfigCommand() {
        super("cfg", ".cfg <save|load|list|dir> [name]", "Configs");
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length == 0) {
            this.priv_dbg();
        } else {
            String s = var1[0].toLowerCase();
            switch (s) {
                case "save":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("Usage: .cfg save <name>");
                        return;
                    }

                    Client.get().configManager().save(var1[1]);
                    String s2 = var1[1];
                    ChatUtil.addChatMessage("Config §a" + s2 + "§r saved");
                    break;
                case "load":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("Usage: .cfg load <name>");
                        return;
                    }

                    boolean flag = Client.get().configManager().load(var1[1]);
                    if (flag) {
                        String s3 = var1[1];
                        ChatUtil.addChatMessage("Config §a" + s3 + "§r loaded");
                        String s4 = var1[1];
                        Notifications.send("Loaded config " + s4, Notifications.Mode_nr.CONFIG, var1[1]);
                    } else {
                        String s5 = var1[1];
                        ChatUtil.addChatMessage("§cConfig §r" + s5 + "§c not found");
                    }
                    break;
                case "list":
                    List list = Client.get().configManager().listConfigs();
                    if (list.isEmpty()) {
                        ChatUtil.addChatMessage("§7No saved configs");
                    } else {
                        int j = list.size();
                        String s6 = String.join("§7, §r", list);
                        ChatUtil.addChatMessage("§7Configs §8[" + j + "§8]§r: " + s6);
                    }
                    break;
                case "dir":
                    String s1 = Client.get().configManager().getConfigDir().toAbsolutePath().toString();

                    try {
                        new ProcessBuilder("explorer.exe", s1).start();
                    } catch (IOException var11) {
                        ChatUtil.addChatMessage("§cFailed to open folder: " + s1);
                    }
                    break;
                default:
                    this.priv_dbg();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return LIST.stream().filter(var1xx -> var1xx.startsWith(var1.toLowerCase())).collect(Collectors.toList());
    }

    private void priv_dbg() {
        ChatUtil.addChatMessage("§7.cfg save/load §f<name> §8| §7.cfg list §8| §7.cfg dir");
    }
}
