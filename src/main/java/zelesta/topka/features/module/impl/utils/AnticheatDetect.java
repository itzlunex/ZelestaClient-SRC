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
    private final List<Integer> list = new ArrayList<>();
    private final List<Integer> list2 = new ArrayList<>();
    private volatile String text;
    private int intValue;
    private boolean flag;
    private boolean flag2;
    private int intValue2;

    private void priv_mmk(Text var1) {
        if (var1 != null) {
            String s = priv_nmk(var1.getString());
            if (s != null) {
                this.text = s;
            }
        }
    }

    private void priv_ymk(AnticheatDetect.AnticheatGuess var1) {
        if (var1 != null) {
            this.priv_aamk(var1.name(), var1.confidence());
        }
    }

    private void priv_aamk(String var1, int var2) {
        if (var2 > this.intValue2) {
            this.intValue2 = var2;
            ChatUtil.addChatMessage("Anticheat detected: " + var1 + " (" + var2 + "%)");
        }
    }

    private static String priv_nmk(String var0) {
        String s = var0.toLowerCase(Locale.ROOT);
        String[][] astring = TEXTS;
        int i = astring.length;
        int j = 0;

        String s4;
        while (true) {
            if (j < i) {
                String[] astring1 = astring[j];
                String s1 = astring1[0];
                String s2 = "\\b";
                String s3 = "\\b";
                if (!Pattern.compile(s2 + s1 + s3).matcher(s).find()) {
                    j++;
                    continue;
                }

                s4 = astring1[1];
                break;
            }

            s4 = null;
            break;
        }

        return s4;
    }

    private static int[] priv_lmk(List<Integer> var0) {
        return var0.stream().mapToInt(Integer::intValue).toArray();
    }

    private void priv_wmk() {
        synchronized (this.field) {
            this.list.clear();
            this.list2.clear();
            this.intValue = 0;
            this.flag = false;
            this.text = null;
            this.flag2 = false;
            this.intValue2 = 0;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend()) {
            Packet<?> packet = var1.getPacket();
            if (packet instanceof GameJoinS2CPacket) {
                this.priv_wmk();
            } else {
                if (this.textHints.getValue()) {
                    if (packet instanceof GameMessageS2CPacket gameMessage) {
                        this.priv_mmk(gameMessage.content());
                    } else if (packet instanceof ProfilelessChatMessageS2CPacket profileless) {
                        this.priv_mmk(profileless.message());
                    } else if (packet instanceof PlayerListHeaderS2CPacket header) {
                        this.priv_mmk(header.header());
                        this.priv_mmk(header.footer());
                    }
                }

                if (packet instanceof CommonPingS2CPacket ping) {
                    int needed = Math.max(5, this.samples.getValue().intValue());
                    AnticheatDetect.AnticheatGuess guess = null;
                    synchronized (this.field) {
                        if (this.list.size() < needed) {
                            this.list.add(ping.getParameter());
                            if (this.list.size() >= needed && !this.flag) {
                                this.flag = true;
                                guess = AnticheatDetect.Inner_sw.buildAnticheatGuess(priv_lmk(this.list));
                            }
                        }
                    }

                    if (guess != null) {
                        this.priv_ymk(guess);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            if (this.brand.getValue() && !this.flag2) {
                String serverBrand = mc.getNetworkHandler().getBrand();
                if (serverBrand != null && !serverBrand.isBlank()) {
                    this.flag2 = true;
                    String detected = priv_nmk(serverBrand);
                    if (detected != null) {
                        this.priv_aamk(detected, 95);
                    }
                }
            }

            String hint = this.text;
            if (hint != null) {
                this.text = null;
                this.priv_aamk(hint, 90);
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_wmk();
    }

    @Environment(EnvType.CLIENT)
    public static record AnticheatGuess(String name, int confidence) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_sw {
        private Inner_sw() {
        }

        public static AnticheatDetect.AnticheatGuess buildAnticheatGuess(int[] var0) {
            AnticheatDetect.AnticheatGuess anticheatdetect$anticheatguess1;
            if (var0.length >= 5) {
                int i = var0[0];
                int[] aint = new int[var0.length - 1];

                for (int j = 1; j < var0.length; j++) {
                    aint[j - 1] = var0[j] - var0[j - 1];
                }

                if (!priv_qmk(aint, 0, 1)) {
                    if (!priv_qmk(aint, 0, -1)) {
                        if (i == -32767 && priv_rmk(var0[1], -3000, -2995) && priv_qmk(aint, 1, -1)) {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Karhu", 88);
                        } else if (i == -30767 && var0[1] == -30766 && var0[2] == -25767 && priv_qmk(aint, 3, 1)) {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Vulcan / Negativity", 88);
                        } else if (var0[0] == var0[1] && priv_qmk(aint, 2, 1)) {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Verus", 82);
                        } else if (aint[0] >= 100 && priv_qmk(aint, 1, -1)) {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Grim / Polar", 75);
                        } else {
                            AnticheatDetect.AnticheatGuess anticheatdetect$anticheatguess;
                            label82: {
                                if (i < -3000) {
                                    int k = var0.length;

                                    for (int l = 0; l < k; l++) {
                                        if (var0[l] == 0) {
                                            anticheatdetect$anticheatguess = new AnticheatDetect.AnticheatGuess("Intave", 70);
                                            break label82;
                                        }
                                    }
                                }

                                anticheatdetect$anticheatguess = null;
                            }

                            anticheatdetect$anticheatguess1 = anticheatdetect$anticheatguess;
                        }
                    } else if (!priv_rmk(i, -5, 0)) {
                        if (!priv_rmk(i, -3000, -2995)) {
                            if (!priv_rmk(i, -8287, -8280)) {
                                AnticheatDetect.AnticheatGuess anticheatdetect$anticheatguess2;
                                if (i >= -3000) {
                                    anticheatdetect$anticheatguess2 = new AnticheatDetect.AnticheatGuess("Polar / Custom", 55);
                                } else {
                                    anticheatdetect$anticheatguess2 = new AnticheatDetect.AnticheatGuess("Intave", 75);
                                }

                                anticheatdetect$anticheatguess1 = anticheatdetect$anticheatguess2;
                            } else {
                                anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Errata", 80);
                            }
                        } else {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Karhu", 82);
                        }
                    } else {
                        anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Grim", 88);
                    }
                } else if (i != 1) {
                    if (i != -32768) {
                        if (!priv_rmk(i, -23772, -23762)) {
                            if (!priv_rmk(i, 95, 105) && !priv_rmk(i, -20005, -19995)) {
                                AnticheatDetect.AnticheatGuess anticheatdetect$anticheatguess3;
                                if (!priv_rmk(i, -32773, -32762)) {
                                    anticheatdetect$anticheatguess3 = new AnticheatDetect.AnticheatGuess("Verus / Custom", 55);
                                } else {
                                    anticheatdetect$anticheatguess3 = new AnticheatDetect.AnticheatGuess("Grizzly", 80);
                                }

                                anticheatdetect$anticheatguess1 = anticheatdetect$anticheatguess3;
                            } else {
                                anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Matrix", 82);
                            }
                        } else {
                            anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Vulcan", 88);
                        }
                    } else {
                        anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("Intave", 85);
                    }
                } else {
                    anticheatdetect$anticheatguess1 = new AnticheatDetect.AnticheatGuess("AntiGamingChair", 85);
                }
            } else {
                anticheatdetect$anticheatguess1 = null;
            }

            return anticheatdetect$anticheatguess1;
        }

        private static boolean priv_rmk(int var0, int var1, int var2) {
            boolean flag;
            if (var0 >= var1 && var0 <= var2) {
                flag = true;
            } else {
                flag = false;
            }

            return flag;
        }

        private static boolean priv_qmk(int[] var0, int var1, int var2) {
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
