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

    public static void log(String var0, String var1) {
        if (mc.world != null) {
            Path path = priv_amu(var0);

            try {
                Files.createDirectories(path.getParent());
                String s5 = String.valueOf(OffsetDateTime.now());
                String s6 = priv_bmu();
                String s7 = String.valueOf(mc.world.getRegistryKey().getValue());
                String s3 = System.lineSeparator();
                Files.writeString(path, s5 + " [" + s6 + "] [" + s7 + "] " + var1 + s3, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException var10) {
                PrintStream printstream = System.err;
                String s4 = var10.getMessage();
                printstream.println("[zelesta] Could not write " + var0 + ": " + s4);
            }
        }
    }

    public static String coordinates(BlockPos var0) {
        int l = var0.getX();
        int k = var0.getZ();
        int j = var0.getY();
        return l + ", " + j + ", " + k;
    }

    public static void saveWaypoint(String var0, BlockPos var1, int var2) {
        if (mc.world != null && var1 != null) {
            String s = priv_bmu();
            String s1 = mc.world.getRegistryKey().getValue().toString();
            String s3 = s.isEmpty() ? "Local" : s;
            String s2 = s3 + " / " + s1;
            String s4 = coordinates(var1);
            Unnamed_Abg.put(var0 + " @ " + s4 + " (" + s2 + ")", Vec3d.ofCenter(var1), var2, s, s1);
            String s5 = coordinates(var1);
            ChatUtil.addChatMessage("Waypoint saved at " + s5);
        }
    }

    private static String priv_bmu() {
        return mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
    }

    private static Path priv_amu(String var0) {
        return ConfigPaths.MODULES.resolve("findings").resolve(var0);
    }

    public static void openLog(String var0) {
        Path path = priv_amu(var0);
        if (Files.isRegularFile(path)) {
            Util.getOperatingSystem().open(path);
        } else {
            ChatUtil.addChatMessage("No findings logged in " + var0 + " yet.");
        }
    }

    public static boolean onDonut() {
        ServerInfo serverinfo = mc.getCurrentServerEntry();
        if (serverinfo == null) {
            return false;
        } else {
            String s = serverinfo.address.split(":", 2)[0].toLowerCase(Locale.ROOT);
            if (s.endsWith(".")) {
                s = s.substring(0, s.length() - 1);
            }

            return s.equals("donutsmp.net") || s.endsWith(".donutsmp.net");
        }
    }

    public static void announce(String var0, String var1, boolean var2) {
        ChatUtil.addChatMessage("[" + var0 + "] " + var1);
        if (var2) {
            ModuleToast.show(ModuleToast.Kind.INFO, var0, var1);
        }
    }
}
