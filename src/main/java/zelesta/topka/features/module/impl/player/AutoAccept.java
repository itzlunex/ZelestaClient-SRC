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
    private boolean flag;
    private boolean flag2 = false;
    private long longValue = 0L;
    private final String[] texts = new String[]{
        "has requested teleport", "просит телепортироваться", "хочет телепортироваться к вам", "просит к вам телепортироваться"
    };
    private final String[] texts2 = new String[]{"приглашает вас в клан", "приглашает Вас в клан", "invited you to clan"};

    private boolean priv_pga(String var1) {
        String s = var1.toLowerCase();
        return Arrays.stream(this.texts).anyMatch(var1x -> s.contains(var1x.toLowerCase()));
    }

    private String priv_fga(String var1, String var2) {
        String s = var1.replaceAll("§.", "");
        int i = s.indexOf(var2);
        if (i <= 0) {
            return null;
        } else {
            String s1 = s.substring(0, i).trim();
            int j = s1.lastIndexOf(32);
            return j >= 0 ? s1.substring(j + 1).trim() : s1.trim();
        }
    }

    private boolean priv_gga(String var1) {
        return !this.onlyFriends.getValue() ? true : Client.get().friendManager().isFriend(var1);
    }

    private void priv_uga(Text var1) {
        String s = var1.getString();
        if (this.flag2) {
            if (System.currentTimeMillis() - this.longValue > 5000L) {
                this.flag2 = false;
            } else {
                String s1 = this.priv_vga(var1, "Вступить");
                if (s1 == null) {
                    s1 = this.priv_vga(var1, "Accept");
                }

                if (s1 == null) {
                    s1 = this.priv_vga(var1, "Join");
                }

                if (s1 != null) {
                    this.priv_oga(s1);
                    this.flag2 = false;
                    return;
                }
            }
        }

        if (this.type.getValue("TP request") && this.priv_pga(s)) {
            if (this.mode.is("All")) {
                this.flag = true;
            } else {
                String s3 = s.toLowerCase(Locale.ROOT);

                for (String s2 : Client.get().friendManager().getFriends()) {
                    if (s3.contains(s2.toLowerCase(Locale.ROOT))) {
                        this.flag = true;
                        break;
                    }
                }
            }
        }

        if (this.type.getValue("Clan request") && this.priv_wga(s)) {
            String s4 = this.priv_fga(s, "приглашает");
            if (s4 == null) {
                s4 = this.priv_fga(s, "invited you to clan");
            }

            if (this.onlyFriends.getValue() && (s4 == null || !this.priv_gga(s4))) {
                return;
            }

            String s5 = this.priv_vga(var1, "Вступить");
            if (s5 == null) {
                s5 = this.priv_vga(var1, "Accept");
            }

            if (s5 == null) {
                s5 = this.priv_vga(var1, "Join");
            }

            if (s5 != null) {
                this.priv_oga(s5);
            } else {
                this.flag2 = true;
                this.longValue = System.currentTimeMillis();
            }
        }
    }

    private boolean priv_wga(String var1) {
        String s = var1.toLowerCase();
        return Arrays.stream(this.texts2).anyMatch(var1x -> s.contains(var1x.toLowerCase()));
    }

    private void priv_oga(String var1) {
        if (mc.player != null && mc.player.networkHandler != null) {
            if (var1.startsWith("/")) {
                mc.player.networkHandler.sendChatCommand(var1.substring(1));
            } else {
                mc.player.networkHandler.sendChatCommand(var1);
            }
        }
    }

    private void priv_iga() {
        this.flag = false;
        this.flag2 = false;
        this.longValue = 0L;
    }

    private String priv_vga(Text var1, String var2) {
        if (var1 == null) {
            return null;
        } else {
            if (var1.getStyle() != null && var1.getStyle().getClickEvent() != null) {
                ClickEvent clickevent = var1.getStyle().getClickEvent();
                if (var1.getString().contains(var2)) {
                    if (clickevent instanceof RunCommand runcommand) {
                        return runcommand.command();
                    }

                    if (clickevent instanceof SuggestCommand suggestcommand) {
                        return suggestcommand.command();
                    }
                }
            }

            List<Text> list = var1.getSiblings();
            if (list != null) {
                for (Text text : list) {
                    String s = this.priv_vga(text, var2);
                    if (s != null) {
                        return s;
                    }
                }
            }

            return null;
        }
    }

    @Subscribe
    public void onTick(UpdateEvent var1) {
        if (this.flag && mc.player != null) {
            mc.player.networkHandler.sendChatCommand("tpaccept");
            this.flag = false;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof GameMessageS2CPacket gamemessages2cpacket) {
            Text text = gamemessages2cpacket.content();
            mc.execute(() -> {
                if (this.isEnabled() && mc.player != null && mc.world != null) {
                    this.priv_uga(text);
                }
            });
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_iga();
    }

    @Override
    public void onDisable() {
        this.priv_iga();
    }
}
