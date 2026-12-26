package zelesta.topka.features.module.impl.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.ChatUtil;

@ModuleInfo(
    name = "Anticheat Detect",
    desc = "Detects server AC",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AnticheatDetect extends Module {
    private static final String[][] TEXTS = new String[][]{
        {"grim", "Grim"},
        {"vulcan", "Vulcan"},
        {"matrix", "Matrix"},
        {"intave", "Intave"},
        {"polar", "Polar"},
        {"verus", "Verus"},
        {"karhu", "Karhu"},
        {"spartan", "Spartan"},
        {"themis", "Themis"},
        {"grizzly", "Grizzly"},
        {"negativity", "Negativity"},
        {"nocheatplus", "NoCheatPlus"},
        {"ncp", "NoCheatPlus"},
        {"aac", "AAC"}
    };
    public final NumberSetting samples = new NumberSetting(this, "Samples", 8.0F, 5.0F, 16.0F, 1.0F);
    public final BooleanSetting brand = new BooleanSetting(this, "Brand", true);
    public final BooleanSetting textHints = new BooleanSetting(this, "Text Hints", true);
    private final Object field = new Object();
    private final List<Integer> list53 = new ArrayList<>();
    private final List<Integer> list54 = new ArrayList<>();
    private volatile String text;
    private int intValue122;
    private boolean flag146;
    private boolean flag147;
    private int intValue123;

    private void rememberServerBrand(Text text) {
        if (text != null) {
            String text2 = matchBrand(text.getString());
            if (text2 != null) {
                this.text = text2;
            }
        }
    }

    private void reportGuess(AnticheatDetect.AnticheatGuess guess) {
        if (guess != null) {
            this.reportHint(guess.name(), guess.confidence());
        }
    }

    private void reportHint(String hint, int var2) {
        if (var2 > this.intValue123) {
            this.intValue123 = var2;
            ChatUtil.addChatMessage("Anticheat detected: " + hint + " (" + var2 + "%)");
        }
    }

    private static String matchBrand(String serverBrand) {
        String serverBrand2 = serverBrand.toLowerCase(Locale.ROOT);
        String[][] texts = TEXTS;
        int textCount = texts.length;
        int j = 0;

        String s4;
        while (true) {
            if (j < textCount) {
                String[] text = texts[j];
                String s1 = text[0];
                String s2 = "\\b";
                String s3 = "\\b";
                if (!Pattern.compile(s2 + s1 + s3).matcher(serverBrand2).find()) {
                    j++;
                    continue;
                }

                s4 = text[1];
                break;
            }

            s4 = null;
            break;
        }

        return s4;
    }

    private static int[] toIntArray(List<Integer> list) {
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    private void resetState() {
        synchronized (this.field) {
            this.list53.clear();
            this.list54.clear();
            this.intValue122 = 0;
            this.flag146 = false;
            this.text = null;
            this.flag147 = false;
            this.intValue123 = 0;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()) {
            Packet<?> packet = packetEvent.getPacket();
            if (packet instanceof GameJoinS2CPacket) {
                this.resetState();
            } else {
                if (this.textHints.getValue()) {
                    if (packet instanceof GameMessageS2CPacket gameMessage) {
                        this.rememberServerBrand(gameMessage.content());
                    } else if (packet instanceof ProfilelessChatMessageS2CPacket profileless) {
                        this.rememberServerBrand(profileless.message());
                    } else if (packet instanceof PlayerListHeaderS2CPacket header) {
                        this.rememberServerBrand(header.header());
                        this.rememberServerBrand(header.footer());
                    }
                }

                if (packet instanceof CommonPingS2CPacket ping) {
                    int needed = Math.max(5, this.samples.getValue().intValue());
                    AnticheatDetect.AnticheatGuess guess = null;
                    synchronized (this.field) {
                        if (this.list53.size() < needed) {
                            this.list53.add(ping.getParameter());
                            if (this.list53.size() >= needed && !this.flag146) {
                                this.flag146 = true;
                                guess = AnticheatDetect.Inner_sw.buildAnticheatGuess(toIntArray(this.list53));
                            }
                        }
                    }

                    if (guess != null) {
                        this.reportGuess(guess);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            if (this.brand.getValue() && !this.flag147) {
                String serverBrand = mc.getNetworkHandler().getBrand();
                if (serverBrand != null && !serverBrand.isBlank()) {
                    this.flag147 = true;
                    String detected = matchBrand(serverBrand);
                    if (detected != null) {
                        this.reportHint(detected, 95);
                    }
                }
            }

            String hint = this.text;
            if (hint != null) {
                this.text = null;
                this.reportHint(hint, 90);
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    public static record AnticheatGuess(String name, int confidence) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_sw {
        private Inner_sw() {
        }

        public static AnticheatDetect.AnticheatGuess buildAnticheatGuess(int[] var0) {
            AnticheatDetect.AnticheatGuess anticheatGuess;
            if (var0.length >= 5) {
                int i = var0[0];
                int[] aint = new int[var0.length - 1];

                for (int j = 1; j < var0.length; j++) {
                    aint[j - 1] = var0[j] - var0[j - 1];
                }

                if (!allEqual(aint, 0, 1)) {
                    if (!allEqual(aint, 0, -1)) {
                        if (i == -32767 && isInRange(var0[1], -3000, -2995) && allEqual(aint, 1, -1)) {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Karhu", 88);
                        } else if (i == -30767 && var0[1] == -30766 && var0[2] == -25767 && allEqual(aint, 3, 1)) {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Vulcan / Negativity", 88);
                        } else if (var0[0] == var0[1] && allEqual(aint, 2, 1)) {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Verus", 82);
                        } else if (aint[0] >= 100 && allEqual(aint, 1, -1)) {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Grim / Polar", 75);
                        } else {
                            AnticheatDetect.AnticheatGuess anticheatGuess2;
                            label82: {
                                if (i < -3000) {
                                    int k = var0.length;

                                    for (int l = 0; l < k; l++) {
                                        if (var0[l] == 0) {
                                            anticheatGuess2 = new AnticheatDetect.AnticheatGuess("Intave", 70);
                                            break label82;
                                        }
                                    }
                                }

                                anticheatGuess2 = null;
                            }

                            anticheatGuess = anticheatGuess2;
                        }
                    } else if (!isInRange(i, -5, 0)) {
                        if (!isInRange(i, -3000, -2995)) {
                            if (!isInRange(i, -8287, -8280)) {
                                AnticheatDetect.AnticheatGuess anticheatGuess2;
                                if (i >= -3000) {
                                    anticheatGuess2 = new AnticheatDetect.AnticheatGuess("Polar / Custom", 55);
                                } else {
                                    anticheatGuess2 = new AnticheatDetect.AnticheatGuess("Intave", 75);
                                }

                                anticheatGuess = anticheatGuess2;
                            } else {
                                anticheatGuess = new AnticheatDetect.AnticheatGuess("Errata", 80);
                            }
                        } else {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Karhu", 82);
                        }
                    } else {
                        anticheatGuess = new AnticheatDetect.AnticheatGuess("Grim", 88);
                    }
                } else if (i != 1) {
                    if (i != -32768) {
                        if (!isInRange(i, -23772, -23762)) {
                            if (!isInRange(i, 95, 105) && !isInRange(i, -20005, -19995)) {
                                AnticheatDetect.AnticheatGuess anticheatGuess2;
                                if (!isInRange(i, -32773, -32762)) {
                                    anticheatGuess2 = new AnticheatDetect.AnticheatGuess("Verus / Custom", 55);
                                } else {
                                    anticheatGuess2 = new AnticheatDetect.AnticheatGuess("Grizzly", 80);
                                }

                                anticheatGuess = anticheatGuess2;
                            } else {
                                anticheatGuess = new AnticheatDetect.AnticheatGuess("Matrix", 82);
                            }
                        } else {
                            anticheatGuess = new AnticheatDetect.AnticheatGuess("Vulcan", 88);
                        }
                    } else {
                        anticheatGuess = new AnticheatDetect.AnticheatGuess("Intave", 85);
                    }
                } else {
                    anticheatGuess = new AnticheatDetect.AnticheatGuess("AntiGamingChair", 85);
                }
            } else {
                anticheatGuess = null;
            }

            return anticheatGuess;
        }

        private static boolean isInRange(int var0, int var1, int var2) {
            boolean flag;
            if (var0 >= var1 && var0 <= var2) {
                flag = true;
            } else {
                flag = false;
            }

            return flag;
        }

        private static boolean allEqual(int[] var0, int var1, int var2) {
            if (var1 < var0.length) {
                int i = var1;

                while (true) {
                    if (i >= var0.length) {
                        return true;
                    }

                    if (var0[i] != var2) {
                        break;
                    }

                    i++;
                }
            }

            return false;
        }
    }
}
