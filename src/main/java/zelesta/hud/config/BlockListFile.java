package zelesta.hud.config;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public final class BlockListFile {
    private static final int INT_VALUE = 4000;
    private final Path path;

    public BlockListFile(Path var1) {
        this.path = var1;
    }

    public List<Vec3d> load(String var1) {
        ArrayList arraylist = new ArrayList();
        if (!Files.isRegularFile(this.path)) {
            return arraylist;
        } else {
            try {
                for (String s : Files.readAllLines(this.path)) {
                    String[] astring = s.split("\\|");
                    if (astring.length == 4 && astring[0].equals(var1)) {
                        try {
                            arraylist.add(new Vec3d(Double.parseDouble(astring[1]), Double.parseDouble(astring[2]), Double.parseDouble(astring[3])));
                        } catch (NumberFormatException var8) {
                            continue;
                        }

                        if (arraylist.size() >= 4000) {
                            break;
                        }
                    }
                }
            } catch (IOException var9) {
                PrintStream printstream = System.err;
                String s3 = String.valueOf(this.path.getFileName());
                String s2 = var9.getMessage();
                printstream.println("[zelesta] Could not read " + s3 + ": " + s2);
            }

            return arraylist;
        }
    }

    public void clear() {
        try {
            Files.deleteIfExists(this.path);
        } catch (IOException var6) {
            PrintStream printstream = System.err;
            String s2 = String.valueOf(this.path.getFileName());
            String s1 = var6.getMessage();
            printstream.println("[zelesta] Could not clear " + s2 + ": " + s1);
        }
    }

    public void add(String var1, Vec3d var2) {
        try {
            Files.createDirectories(this.path.getParent());
            Path pathx = this.path;
            long l = Math.round(var2.x);
            long i1 = Math.round(var2.y);
            long j1 = Math.round(var2.z);
            String s = System.lineSeparator();
            Files.writeString(pathx, var1 + "|" + l + "|" + i1 + "|" + j1 + s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException var17) {
            PrintStream printstream = System.err;
            String s3 = String.valueOf(this.path.getFileName());
            String s2 = var17.getMessage();
            printstream.println("[zelesta] Could not write " + s3 + ": " + s2);
        }
    }
}
