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

    public BlockListFile(Path path) {
        this.path = path;
    }

    public List<Vec3d> load(String worldKey) {
        ArrayList list = new ArrayList();
        if (!Files.isRegularFile(this.path)) {
            return list;
        } else {
            try {
                for (String allLine : Files.readAllLines(this.path)) {
                    String[] astring = allLine.split("\\|");
                    if (astring.length == 4 && astring[0].equals(worldKey)) {
                        try {
                            list.add(new Vec3d(Double.parseDouble(astring[1]), Double.parseDouble(astring[2]), Double.parseDouble(astring[3])));
                        } catch (NumberFormatException numberFormatException) {
                            continue;
                        }

                        if (list.size() >= 4000) {
                            break;
                        }
                    }
                }
            } catch (IOException ioException) {
                PrintStream err = System.err;
                String s3 = String.valueOf(this.path.getFileName());
                String message = ioException.getMessage();
                err.println("[zelesta] Could not read " + s3 + ": " + message);
            }

            return list;
        }
    }

    public void clear() {
        try {
            Files.deleteIfExists(this.path);
        } catch (IOException ioException) {
            PrintStream err = System.err;
            String s2 = String.valueOf(this.path.getFileName());
            String message = ioException.getMessage();
            err.println("[zelesta] Could not clear " + s2 + ": " + message);
        }
    }

    public void add(String worldKey, Vec3d vec) {
        try {
            Files.createDirectories(this.path.getParent());
            Path path = this.path;
            long x = Math.round(vec.x);
            long y = Math.round(vec.y);
            long z = Math.round(vec.z);
            String s = System.lineSeparator();
            Files.writeString(path, worldKey + "|" + x + "|" + y + "|" + z + s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ioException) {
            PrintStream err = System.err;
            String s3 = String.valueOf(this.path.getFileName());
            String message = ioException.getMessage();
            err.println("[zelesta] Could not write " + s3 + ": " + message);
        }
    }
}
