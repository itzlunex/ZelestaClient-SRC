package zelesta.topka.features.module.impl.player.basefinder;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ServerInfo;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.unsorted.Unnamed_Abg;

@Environment(EnvType.CLIENT)
public final class FinderReport implements IMinecraft {
    private FinderReport() {
    }

    public static void log(String text, String text2) {
        if (mc.world != null) {
            Path path = findingsPath(text);

            try {
                Files.createDirectories(path.getParent());
                String s5 = String.valueOf(OffsetDateTime.now());
                String serverAddress = serverAddress();
                String s7 = String.valueOf(mc.world.getRegistryKey().getValue());
                String s3 = System.lineSeparator();
                Files.writeString(path, s5 + " [" + serverAddress + "] [" + s7 + "] " + text2 + s3, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException ioException) {
                PrintStream err = System.err;
                String message = ioException.getMessage();
                err.println("[zelesta] Could not write " + text + ": " + message);
            }
        }
    }

    public static String coordinates(BlockPos pos) {
        int x = pos.getX();
        int z = pos.getZ();
        int y = pos.getY();
        return x + ", " + y + ", " + z;
    }

    public static void saveWaypoint(String text, BlockPos lastFinding, int var2) {
        if (mc.world != null && lastFinding != null) {
            String serverAddress = serverAddress();
            String registryKey = mc.world.getRegistryKey().getValue().toString();
            String serverAddress2 = serverAddress.isEmpty() ? "Local" : serverAddress;
            String s2 = serverAddress2 + " / " + registryKey;
            String s4 = coordinates(lastFinding);
            Unnamed_Abg.put(text + " @ " + s4 + " (" + s2 + ")", Vec3d.ofCenter(lastFinding), var2, serverAddress, registryKey);
            String s5 = coordinates(lastFinding);
            ChatUtil.addChatMessage("Waypoint saved at " + s5);
        }
    }

    private static String serverAddress() {
        return mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
    }

    private static Path findingsPath(String text) {
        return ConfigPaths.MODULES.resolve("findings").resolve(text);
    }

    public static void openLog(String text) {
        Path path = findingsPath(text);
        if (Files.isRegularFile(path)) {
            Util.getOperatingSystem().open(path);
        } else {
            ChatUtil.addChatMessage("No findings logged in " + text + " yet.");
        }
    }

    public static boolean onDonut() {
        ServerInfo currentServerEntry = mc.getCurrentServerEntry();
        if (currentServerEntry == null) {
            return false;
        } else {
            String s = currentServerEntry.address.split(":", 2)[0].toLowerCase(Locale.ROOT);
            if (s.endsWith(".")) {
                s = s.substring(0, s.length() - 1);
            }

            return s.equals("donutsmp.net") || s.endsWith(".donutsmp.net");
        }
    }

    public static void announce(String name, String text, boolean notifications) {
        ChatUtil.addChatMessage("[" + name + "] " + text);
        if (notifications) {
            ModuleToast.show(ModuleToast.Kind.INFO, name, text);
        }
    }
}
