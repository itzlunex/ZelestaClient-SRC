package zelesta.topka.features.module.impl.player;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.ClickEvent.SuggestCommand;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Auto Accept",
    category = Category.PLAYER,
    desc = "Accepts TP and clan requests"
)
@Environment(EnvType.CLIENT)
public class AutoAccept extends Module {
    public final MultiModeSetting type = new MultiModeSetting(this, "Accept", new BooleanSetting("TP request", true), new BooleanSetting("Clan request", true));
    public final ModeSetting mode = new ModeSetting(this, "Accept TP from", "Friends", "All").setVisible(() -> this.type.get("TP request").getValue());
    public final BooleanSetting onlyFriends = new BooleanSetting(this, "Accept clan requests only from friends", true)
        .setVisible(() -> this.type.get("Clan request").getValue());
    private boolean flag94;
    private boolean flag95 = false;
    private long lastTime19 = 0L;
    private final String[] texts = new String[]{
        "has requested teleport", "просит телепортироваться", "хочет телепортироваться к вам", "просит к вам телепортироваться"
    };
    private final String[] texts2 = new String[]{"приглашает вас в клан", "приглашает Вас в клан", "invited you to clan"};

    private boolean isInviteMessage(String text) {
        String s = text.toLowerCase();
        return Arrays.stream(this.texts).anyMatch(text2 -> s.contains(text2.toLowerCase()));
    }

    private String extractSender(String text, String text2) {
        String s = text.replaceAll("§.", "");
        int index = s.indexOf(text2);
        if (index <= 0) {
            return null;
        } else {
            String s1 = s.substring(0, index).trim();
            int index2 = s1.lastIndexOf(32);
            return index2 >= 0 ? s1.substring(index2 + 1).trim() : s1.trim();
        }
    }

    private boolean isAllowedSender(String nameForScoreboard) {
        return !this.onlyFriends.getValue() ? true : Client.get().friendManager().isFriend(nameForScoreboard);
    }

    private void handleMessage(Text sibling) {
        String s = sibling.getString();
        if (this.flag95) {
            if (System.currentTimeMillis() - this.lastTime19 > 5000L) {
                this.flag95 = false;
            } else {
                String clickCommand = this.findClickCommand(sibling, "Вступить");
                if (clickCommand == null) {
                    clickCommand = this.findClickCommand(sibling, "Accept");
                }

                if (clickCommand == null) {
                    clickCommand = this.findClickCommand(sibling, "Join");
                }

                if (clickCommand != null) {
                    this.runCommand(clickCommand);
                    this.flag95 = false;
                    return;
                }
            }
        }

        if (this.type.getValue("TP request") && this.isInviteMessage(s)) {
            if (this.mode.is("All")) {
                this.flag94 = true;
            } else {
                String s3 = s.toLowerCase(Locale.ROOT);

                for (String friend : Client.get().friendManager().getFriends()) {
                    if (s3.contains(friend.toLowerCase(Locale.ROOT))) {
                        this.flag94 = true;
                        break;
                    }
                }
            }
        }

        if (this.type.getValue("Clan request") && this.isAcceptText(s)) {
            String nameForScoreboard = this.extractSender(s, "приглашает");
            if (nameForScoreboard == null) {
                nameForScoreboard = this.extractSender(s, "invited you to clan");
            }

            if (this.onlyFriends.getValue() && (nameForScoreboard == null || !this.isAllowedSender(nameForScoreboard))) {
                return;
            }

            String clickCommand = this.findClickCommand(sibling, "Вступить");
            if (clickCommand == null) {
                clickCommand = this.findClickCommand(sibling, "Accept");
            }

            if (clickCommand == null) {
                clickCommand = this.findClickCommand(sibling, "Join");
            }

            if (clickCommand != null) {
                this.runCommand(clickCommand);
            } else {
                this.flag95 = true;
                this.lastTime19 = System.currentTimeMillis();
            }
        }
    }

    private boolean isAcceptText(String text) {
        String s = text.toLowerCase();
        return Arrays.stream(this.texts2).anyMatch(text2 -> s.contains(text2.toLowerCase()));
    }

    private void runCommand(String clickCommand) {
        if (mc.player != null && mc.player.networkHandler != null) {
            if (clickCommand.startsWith("/")) {
                mc.player.networkHandler.sendChatCommand(clickCommand.substring(1));
            } else {
                mc.player.networkHandler.sendChatCommand(clickCommand);
            }
        }
    }

    private void resetState() {
        this.flag94 = false;
        this.flag95 = false;
        this.lastTime19 = 0L;
    }

    private String findClickCommand(Text sibling, String text) {
        if (sibling == null) {
            return null;
        } else {
            if (sibling.getStyle() != null && sibling.getStyle().getClickEvent() != null) {
                ClickEvent clickEvent = sibling.getStyle().getClickEvent();
                if (sibling.getString().contains(text)) {
                    if (clickEvent instanceof RunCommand runCommand) {
                        return runCommand.command();
                    }

                    if (clickEvent instanceof SuggestCommand suggestCommand) {
                        return suggestCommand.command();
                    }
                }
            }

            List<Text> siblings = sibling.getSiblings();
            if (siblings != null) {
                for (Text sibling2 : siblings) {
                    String clickCommand = this.findClickCommand(sibling2, text);
                    if (clickCommand != null) {
                        return clickCommand;
                    }
                }
            }

            return null;
        }
    }

    @Subscribe
    public void onTick(UpdateEvent updateEvent) {
        if (this.flag94 && mc.player != null) {
            mc.player.networkHandler.sendChatCommand("tpaccept");
            this.flag94 = false;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
            Text sibling = gameMessageS2CPacket.content();
            mc.execute(() -> {
                if (this.isEnabled() && mc.player != null && mc.world != null) {
                    this.handleMessage(sibling);
                }
            });
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Override
    public void onDisable() {
        this.resetState();
    }
}
