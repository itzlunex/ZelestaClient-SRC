package zelesta.topka.features.command.impl;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class VClipCommand extends Command implements IMinecraft {
    private static final double DOUBLE_VALUE = 20.0;

    public VClipCommand() {
        super("vclip", ".vclip <up|down> <blocks>", "Teleports you vertically");
    }

    @Override
    public void execute(String[] texts) {
        if (mc.player != null && mc.world != null) {
            String s = null;
            String s1;
            if (texts.length == 2 && isDirection(texts[0])) {
                s = texts[0].toLowerCase(Locale.ROOT);
                s1 = texts[1];
            } else {
                if (texts.length != 1 || isDirection(texts[0])) {
                    ChatUtil.addChatMessage("§7Usage: §f.vclip <up|down> <blocks>");
                    return;
                }

                s1 = texts[0];
            }

            double clamped;
            try {
                clamped = Double.parseDouble(s1);
            } catch (NumberFormatException numberFormatException) {
                ChatUtil.addChatMessage("§cError: invalid distance");
                return;
            }

            if (s != null) {
                clamped = "up".equals(s) ? Math.abs(clamped) : -Math.abs(clamped);
            }

            if (clamped == 0.0) {
                ChatUtil.addChatMessage("§cError: distance cannot be zero");
            } else {
                clamped = Math.clamp(clamped, -20.0, 20.0);
                mc.player.setPosition(mc.player.getX(), mc.player.getY() + clamped, mc.player.getZ());
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0.0;
                ChatUtil.addChatMessage(String.format(Locale.ROOT, "§aVClip §7→ §f%.1f blocks %s", Math.abs(clamped), clamped > 0.0 ? "up" : "down"));
            }
        } else {
            ChatUtil.addChatMessage("§cYou must be in a world");
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return List.of("up 3", "down 3", "up 10", "down 10").stream().filter(text2 -> text2.startsWith(text.toLowerCase())).toList();
    }

    private static boolean isDirection(String text) {
        return text.equalsIgnoreCase("up") || text.equalsIgnoreCase("down");
    }
}
