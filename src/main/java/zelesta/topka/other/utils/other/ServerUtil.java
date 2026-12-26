package zelesta.topka.other.utils.other;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import org.apache.commons.lang3.StringUtils;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class ServerUtil implements IMinecraft {
    private static final StartTimer START_TIMER = new StartTimer();
    public static String server = "Local   ";
    private static final int INT_VALUE = 20;
    private static final float FLOAT_VALUE = 100.0F;
    public static float TPS = 20.0F;
    public static long timestamp;
    public static int anarchy;
    public static boolean pvpEnd;

    private ServerUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static void reset() {
        TPS = 20.0F;
        timestamp = 0L;
    }

    public static boolean nullCheck() {
        return mc.player == null || mc.world == null;
    }

    public static void tick() {
        anarchy = priv_vrb();
        server = priv_urb();
        pvpEnd = priv_grb();
        if (priv_orb()) {
            START_TIMER.reset();
        }
    }

    private static int priv_vrb() {
        Scoreboard scoreboard = mc.world.getScoreboard();
        ScoreboardObjective scoreboardobjective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        String s = server;
        switch (s) {
            case "FunTime":
                if (scoreboardobjective != null) {
                    String[] astring = scoreboardobjective.getDisplayName().getString().split("-");
                    if (astring.length > 1) {
                        return Integer.parseInt(astring[1]);
                    }
                }
                break;
            case "HolyWorld":
                for (ScoreboardEntry scoreboardentry : scoreboard.getScoreboardEntries(scoreboardobjective)) {
                    String s1 = Team.decorateName(scoreboard.getScoreHolderTeam(scoreboardentry.owner()), scoreboardentry.name()).getString();
                    if (!s1.isEmpty()) {
                        String s2 = StringUtils.substringBetween(s1, "#", " -◆-");
                        if (s2 != null && !s2.isEmpty()) {
                            return Integer.parseInt(s2.replace(" 1.20", ""));
                        }
                    }
                }
                break;
            default:
                break;
        }

        return -1;
    }

    public static boolean isPvpEnd() {
        return pvpEnd;
    }

    private static String priv_urb() {
        if (!nullCheck() && mc.getNetworkHandler() != null && mc.getNetworkHandler().getServerInfo() != null && mc.getNetworkHandler().getBrand() != null) {
            String s = mc.getNetworkHandler().getServerInfo().address.toLowerCase();
            String s1 = mc.getNetworkHandler().getBrand().toLowerCase();
            if (s1.contains("botfilter")) {
                return "FunTime";
            } else if (s1.contains("§6spooky§ccore")) {
                return "SpookyTime";
            } else if (!s1.contains("holyworld") && !s1.contains("vk.com/idwok")) {
                return s.contains("reallyworld") ? "ReallyWorld" : s;
            } else {
                return "HolyWorld";
            }
        } else {
            return "Vanilla";
        }
    }

    private static boolean priv_grb() {
        return mc.inGameHud
            .getBossBarHud()
            .bossBars
            .values()
            .stream()
            .map(var0 -> var0.getName().getString().toLowerCase())
            .anyMatch(var0 -> (var0.contains("pvp") || var0.contains("пвп")) && (var0.contains("0") || var0.contains("1")));
    }

    public static boolean isFunTime() {
        return server.equals("FunTime");
    }

    public static void packet(PacketEvent var0) {
        Packet var10000 = var0.getPacket();
        Objects.requireNonNull(var10000);
        Object var1 = var10000;
        switch (var1) {
            case WorldTimeUpdateS2CPacket worldtimeupdates2cpacket:
                long i = System.nanoTime();
                if (timestamp == 0L) {
                    timestamp = i;
                    return;
                } else {
                    long j = i - timestamp;
                    timestamp = i;
                    if (j <= 0L) {
                        return;
                    } else {
                        float f = 2.0E10F / (float)j;
                        TPS = MathHelper.clamp(f, 0.0F, 100.0F);
                    }
                }
                break;
            default:
                break;
        }
    }

    public static boolean isCopyTime() {
        return server.equals("SpookyTime");
    }

    public static boolean isVanilla() {
        return server.equals("Vanilla");
    }

    public static int getAnarchy() {
        return anarchy;
    }

    private static boolean priv_orb() {
        return mc.inGameHud
            .getBossBarHud()
            .bossBars
            .values()
            .stream()
            .map(var0 -> var0.getName().getString().toLowerCase())
            .anyMatch(var0 -> var0.contains("pvp") || var0.contains("пвп"));
    }

    public static String getWorldType() {
        return mc.world.getRegistryKey().getValue().getPath();
    }

    public static boolean isReallyWorld() {
        return server.equals("ReallyWorld");
    }

    public static boolean isHolyWorld() {
        return server.equals("HolyWorld");
    }

    public static boolean isPvp() {
        return !START_TIMER.finished(500.0);
    }
}
