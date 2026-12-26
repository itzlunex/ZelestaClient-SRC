package zelesta.topka.features.command.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class SayCommand extends Command implements IMinecraft {
    public SayCommand() {
        super("say", ".say <message>", "Sends the message to the chat with the command prefix, without executing it as a command");
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length == 0) {
            ChatUtil.addChatMessage("§7Usage: §f.say <message>");
        } else if (mc.player != null && mc.world != null) {
            char c0 = Client.get().commandManager().getPrefix();
            mc.player.networkHandler.sendChatMessage(c0 + String.join(" ", var1));
        } else {
            ChatUtil.addChatMessage("§cYou must be in a world");
        }
    }
}
