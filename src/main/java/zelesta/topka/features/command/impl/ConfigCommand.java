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
    private static final List<String> LIST_2 = List.of("save", "load", "list", "dir");

    public ConfigCommand() {
        super("cfg", ".cfg <save|load|list|dir> [name]", "Configs");
    }

    @Override
    public void execute(String[] texts) {
        if (texts.length == 0) {
            this.sendUsage();
        } else {
            String s = texts[0].toLowerCase();
            switch (s) {
                case "save":
                    if (texts.length < 2) {
                        ChatUtil.addChatMessage("Usage: .cfg save <name>");
                        return;
                    }

                    Client.get().configManager().save(texts[1]);
                    String s2 = texts[1];
                    ChatUtil.addChatMessage("Config §a" + s2 + "§r saved");
                    break;
                case "load":
                    if (texts.length < 2) {
                        ChatUtil.addChatMessage("Usage: .cfg load <name>");
                        return;
                    }

                    boolean flag = Client.get().configManager().load(texts[1]);
                    if (flag) {
                        String s3 = texts[1];
                        ChatUtil.addChatMessage("Config §a" + s3 + "§r loaded");
                        String s4 = texts[1];
                        Notifications.send("Loaded config " + s4, Notifications.Mode_nr.CONFIG, texts[1]);
                    } else {
                        String s5 = texts[1];
                        ChatUtil.addChatMessage("§cConfig §r" + s5 + "§c not found");
                    }
                    break;
                case "list":
                    List listConfigs = Client.get().configManager().listConfigs();
                    if (listConfigs.isEmpty()) {
                        ChatUtil.addChatMessage("§7No saved configs");
                    } else {
                        int listConfigCount = listConfigs.size();
                        String s6 = String.join("§7, §r", listConfigs);
                        ChatUtil.addChatMessage("§7Configs §8[" + listConfigCount + "§8]§r: " + s6);
                    }
                    break;
                case "dir":
                    String s1 = Client.get().configManager().getConfigDir().toAbsolutePath().toString();

                    try {
                        new ProcessBuilder("explorer.exe", s1).start();
                    } catch (IOException ioException) {
                        ChatUtil.addChatMessage("§cFailed to open folder: " + s1);
                    }
                    break;
                default:
                    this.sendUsage();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return LIST_2.stream().filter(text2 -> text2.startsWith(text.toLowerCase())).collect(Collectors.toList());
    }

    private void sendUsage() {
        ChatUtil.addChatMessage("§7.cfg save/load §f<name> §8| §7.cfg list §8| §7.cfg dir");
    }
}
