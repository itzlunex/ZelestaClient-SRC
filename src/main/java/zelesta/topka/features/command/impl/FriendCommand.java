package zelesta.topka.features.command.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class FriendCommand extends Command {
    private static final List<String> LIST = List.of("add", "remove", "list");

    public FriendCommand() {
        super("friend", ".friend <add|remove|list> [name]", "Friend list");
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length == 0) {
            this.priv_rbg();
        } else {
            String s = var1[0].toLowerCase();
            switch (s) {
                case "add":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("Usage: .friend add <nick>");
                        return;
                    }

                    String s3 = var1[1];
                    boolean flag1 = Client.get().friendManager().add(s3);
                    if (flag1) {
                        ChatUtil.addChatMessage("§a" + s3 + "§r added to friends");
                    } else {
                        ChatUtil.addChatMessage("§7" + s3 + " is already a friend");
                    }
                    break;
                case "remove":
                    if (var1.length < 2) {
                        ChatUtil.addChatMessage("Usage: .friend remove <nick>");
                        return;
                    }

                    String s2 = var1[1];
                    boolean flag = Client.get().friendManager().remove(s2);
                    if (flag) {
                        ChatUtil.addChatMessage("§c" + s2 + "§r removed from friends");
                    } else {
                        ChatUtil.addChatMessage("§7" + s2 + " is not a friend");
                    }
                    break;
                case "list":
                    Set<String> set = Client.get().friendManager().getFriends();
                    if (set.isEmpty()) {
                        ChatUtil.addChatMessage("§7Friend list is empty");
                    } else {
                        String s1 = set.stream().collect(Collectors.joining("§7, §a"));
                        int i = set.size();
                        ChatUtil.addChatMessage("§7Friends §8[" + i + "§8]§r: §a" + s1);
                    }
                    break;
                default:
                    this.priv_rbg();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return LIST.stream().filter(var1xx -> var1xx.startsWith(var1.toLowerCase())).collect(Collectors.toList());
    }

    private void priv_rbg() {
        ChatUtil.addChatMessage("§7.friend add/remove §f<nick> §8| §7.friend list");
    }
}
