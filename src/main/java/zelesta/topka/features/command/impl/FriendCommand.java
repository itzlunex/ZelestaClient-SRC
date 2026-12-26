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
    private static final List<String> LIST_4 = List.of("add", "remove", "list");

    public FriendCommand() {
        super("friend", ".friend <add|remove|list> [name]", "Friend list");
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
                        ChatUtil.addChatMessage("Usage: .friend add <nick>");
                        return;
                    }

                    String s3 = texts[1];
                    boolean flag1 = Client.get().friendManager().add(s3);
                    if (flag1) {
                        ChatUtil.addChatMessage("§a" + s3 + "§r added to friends");
                    } else {
                        ChatUtil.addChatMessage("§7" + s3 + " is already a friend");
                    }
                    break;
                case "remove":
                    if (texts.length < 2) {
                        ChatUtil.addChatMessage("Usage: .friend remove <nick>");
                        return;
                    }

                    String nameForScoreboard = texts[1];
                    boolean flag = Client.get().friendManager().remove(nameForScoreboard);
                    if (flag) {
                        ChatUtil.addChatMessage("§c" + nameForScoreboard + "§r removed from friends");
                    } else {
                        ChatUtil.addChatMessage("§7" + nameForScoreboard + " is not a friend");
                    }
                    break;
                case "list":
                    Set<String> friends = Client.get().friendManager().getFriends();
                    if (friends.isEmpty()) {
                        ChatUtil.addChatMessage("§7Friend list is empty");
                    } else {
                        String s1 = friends.stream().collect(Collectors.joining("§7, §a"));
                        int friendCount = friends.size();
                        ChatUtil.addChatMessage("§7Friends §8[" + friendCount + "§8]§r: §a" + s1);
                    }
                    break;
                default:
                    this.sendUsage();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return LIST_4.stream().filter(text2 -> text2.startsWith(text.toLowerCase())).collect(Collectors.toList());
    }

    private void sendUsage() {
        ChatUtil.addChatMessage("§7.friend add/remove §f<nick> §8| §7.friend list");
    }
}
