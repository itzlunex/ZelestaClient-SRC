package zelesta.topka.features.command.impl;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class BpsCommand extends Command implements IMinecraft {
    private static final int INT_VALUE = 3600;
    private static final int INT_VALUE_2 = 20;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private boolean flag;

    public BpsCommand() {
        super("bps", ".bps <seconds> [delay]", "Measures your movement speed in blocks per second");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] texts) {
        if (mc.player != null && mc.world != null) {
            if (texts.length >= 1 && texts.length <= 2) {
                int j = 0;

                int i;
                try {
                    i = Integer.parseInt(texts[0]);
                    if (texts.length == 2) {
                        j = Integer.parseInt(texts[1]);
                    }
                } catch (NumberFormatException numberFormatException) {
                    ChatUtil.addChatMessage("§cError: invalid number");
                    return;
                }

                if (i >= 1 && i <= 3600 && j >= 0 && j <= 3600) {
                    this.resetStats();
                    this.intValue = j * 20;
                    this.intValue2 = i * 20;
                    this.intValue3 = i;
                    this.flag = this.intValue == 0;
                    if (this.flag) {
                        this.rememberPosition();
                        ChatUtil.addChatMessage("§aBps §7→ §fmeasuring for " + i + "s§7, walk around");
                    } else {
                        ChatUtil.addChatMessage("§aBps §7→ §fstarts in " + j + "s§7, measuring for §f" + i + "s");
                    }
                } else {
                    ChatUtil.addChatMessage("§cError: seconds must be 1-3600§7, §cdelay 0-3600");
                }
            } else {
                ChatUtil.addChatMessage("§7Usage: §f.bps <seconds> [delay]");
            }
        } else {
            ChatUtil.addChatMessage("§cYou must be in a world");
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return List.of("5", "10", "5 3", "10 3").stream().filter(text2 -> text2.startsWith(text.toLowerCase())).toList();
    }

    @Subscribe
    public void onEvent(UpdateEvent updateEvent) {
        if (this.intValue > 0) {
            if (--this.intValue == 0) {
                this.flag = true;
                this.rememberPosition();
                ChatUtil.addChatMessage("§aBps §7→ §fmeasuring...");
            }
        } else if (this.flag) {
            if (mc.player != null && mc.world != null) {
                double deltaX = mc.player.getX() - this.doubleValue3;
                double deltaZ = mc.player.getZ() - this.doubleValue4;
                this.rememberPosition();
                double d2 = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ) * 20.0;
                this.doubleValue = this.doubleValue + Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
                if (d2 > this.doubleValue2) {
                    this.doubleValue2 = d2;
                }

                if (--this.intValue2 <= 0) {
                    this.reportStats();
                }
            } else {
                this.resetStats();
                ChatUtil.addChatMessage("§cBps cancelled §7(left the world)");
            }
        }
    }

    @Subscribe
    public void onEvent(WorldLoadEvent worldLoadEvent) {
        if (this.flag || this.intValue > 0) {
            this.resetStats();
            ChatUtil.addChatMessage("§cBps cancelled §7(world changed)");
        }
    }

    private void resetStats() {
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.doubleValue = 0.0;
        this.doubleValue2 = 0.0;
        this.flag = false;
    }

    private void rememberPosition() {
        this.doubleValue3 = mc.player.getX();
        this.doubleValue4 = mc.player.getZ();
    }

    private void reportStats() {
        double d0 = this.doubleValue / (double)this.intValue3;
        String text = String.format(
            Locale.ROOT, "§aBps §7→ §favg §a%.2f bps§7, peak §f%.2f bps§7, §f%.1f blocks §7in §f%ds", d0, this.doubleValue2, this.doubleValue, this.intValue3
        );
        this.resetStats();
        ChatUtil.addChatMessage(text);
    }
}
