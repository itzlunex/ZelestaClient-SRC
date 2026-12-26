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
        anarchy = anarchyNumber();
        server = serverBrand();
        pvpEnd = isPvpTimerShown();
        if (isPvpBossBarShown()) {
            START_TIMER.reset();
        }
    }

    private static int anarchyNumber() {
        Scoreboard scoreboard = mc.world.getScoreboard();
        ScoreboardObjective objectiveForSlot = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        String server2 = server;
        switch (server2) {
            case "FunTime":
                if (objectiveForSlot != null) {
                    String[] astring = objectiveForSlot.getDisplayName().getString().split("-");
                    if (astring.length > 1) {
                        return Integer.parseInt(astring[1]);
                    }
                }
                break;
            case "HolyWorld":
                for (ScoreboardEntry scoreboardEntry : scoreboard.getScoreboardEntries(objectiveForSlot)) {
                    String s1 = Team.decorateName(scoreboard.getScoreHolderTeam(scoreboardEntry.owner()), scoreboardEntry.name()).getString();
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

    private static String serverBrand() {
        if (!nullCheck() && mc.getNetworkHandler() != null && mc.getNetworkHandler().getServerInfo() != null && mc.getNetworkHandler().getBrand() != null) {
            String address = mc.getNetworkHandler().getServerInfo().address.toLowerCase();
            String brand = mc.getNetworkHandler().getBrand().toLowerCase();
            if (brand.contains("botfilter")) {
                return "FunTime";
            } else if (brand.contains("§6spooky§ccore")) {
                return "SpookyTime";
            } else if (!brand.contains("holyworld") && !brand.contains("vk.com/idwok")) {
                return address.contains("reallyworld") ? "ReallyWorld" : address;
            } else {
                return "HolyWorld";
            }
        } else {
            return "Vanilla";
        }
    }

    private static boolean isPvpTimerShown() {
        return mc.inGameHud
            .getBossBarHud()
            .bossBars
            .values()
            .stream()
            .map(clientBossBar -> clientBossBar.getName().getString().toLowerCase())
            .anyMatch(text -> (text.contains("pvp") || text.contains("пвп")) && (text.contains("0") || text.contains("1")));
    }

    public static boolean isFunTime() {
        return server.equals("FunTime");
    }

    public static void packet(PacketEvent packetEvent) {
        Packet packet = packetEvent.getPacket();
        Objects.requireNonNull(packet);
        Object packet2 = packet;
        switch (packet2) {
            case WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket:
                long timestamp2 = System.nanoTime();
                if (timestamp == 0L) {
                    timestamp = timestamp2;
                    return;
                } else {
                    long deltaTimestamp = timestamp2 - timestamp;
                    timestamp = timestamp2;
                    if (deltaTimestamp <= 0L) {
                        return;
                    } else {
                        float f = 2.0E10F / (float)deltaTimestamp;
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

    private static boolean isPvpBossBarShown() {
        return mc.inGameHud
            .getBossBarHud()
            .bossBars
            .values()
            .stream()
            .map(clientBossBar -> clientBossBar.getName().getString().toLowerCase())
            .anyMatch(text -> text.contains("pvp") || text.contains("пвп"));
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
