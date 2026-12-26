package zelesta.topka.features.command.impl;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class PrefixCommand extends Command {
    public PrefixCommand() {
        super("prefix", ".prefix <char>", "Change the command prefix");
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length != 0 && !var1[0].isEmpty()) {
            char c1 = var1[0].charAt(0);
            Client.get().commandManager().setPrefix(c1);
            ChatUtil.addChatMessage("§7Prefix changed to: §a" + c1);
        } else {
            char c0 = Client.get().commandManager().getPrefix();
            ChatUtil.addChatMessage("§7Current prefix: §a" + c0);
            ChatUtil.addChatMessage("§7Usage: " + c0 + "prefix <char>");
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return List.of();
    }
}
