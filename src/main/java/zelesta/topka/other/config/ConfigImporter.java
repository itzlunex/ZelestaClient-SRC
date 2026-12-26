package zelesta.topka.other.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class ConfigImporter {
    private static final Path PATH = Path.of("C:/kittydlc/data/client1_21_11");
    private static final Path PATH_2 = FabricLoader.getInstance().getConfigDir().resolve("zelesta");
    private static final Path PATH_3 = ConfigPaths.ROOT.resolve(".imported");
    private static final Path PATH_4 = ConfigPaths.ROOT.resolve(".presets-removed");
    private static final List<String> LIST = List.of("Legit", "Rage", "HvH", "Fun");

    private ConfigImporter() {
    }

    public static void prepare() {
        try {
            Files.createDirectories(ConfigPaths.ROOT);
            Files.createDirectories(ConfigPaths.CONFIGS);
            Files.createDirectories(ConfigPaths.MODULES);
            Files.createDirectories(ConfigPaths.NEURO);
            if (!Files.exists(PATH_3)) {
                priv_cnz();
                Files.writeString(PATH_3, Long.toString(System.currentTimeMillis()));
            }

            if (!Files.exists(PATH_4)) {
                archivePresets(ConfigPaths.CONFIGS, ConfigPaths.ROOT.resolve("legacy-presets"));
                Files.writeString(PATH_4, Long.toString(System.currentTimeMillis()));
            }

            priv_hnz();
        } catch (IOException var3) {
            PrintStream printstream = System.err;
            String s = String.valueOf(var3);
            printstream.println("[zelesta] Config folder setup failed: " + s);
        }
    }

    private static void priv_hnz() throws IOException {
        Path path = ConfigPaths.NEURO.resolve("brain.bin");
        if (!Files.exists(path)) {
            try (InputStream inputstream = ConfigImporter.class.getResourceAsStream("/assets/zelesta/defaults/neuro/brain.bin")) {
                if (inputstream != null) {
                    Files.createDirectories(path.getParent());
                    Files.copy(inputstream, path);
                }
            }
        }
    }

    private static void priv_jnz(Path var0, Path var1) throws IOException {
        try (Stream<Path> stream = Files.walk(var0)) {
            for (Path path : stream.toList()) {
                Path path1 = var1.resolve(var0.relativize(path).toString());
                if (Files.isDirectory(path)) {
                    Files.createDirectories(path1);
                } else if (!Files.exists(path1)) {
                    Files.copy(path, path1);
                }
            }
        }
    }

    private static void priv_cnz() throws IOException {
        if (Files.isDirectory(PATH)) {
            try (Stream<Path> stream = Files.list(PATH)) {
                for (Path path : stream.toList()) {
                    String s = path.getFileName().toString();
                    priv_jnz(path, ConfigPaths.ROOT.resolve(s.equals("config") ? "modules" : s));
                }
            }
        }

        if (Files.isDirectory(PATH_2)) {
            priv_jnz(PATH_2, ConfigPaths.HUD);
        }
    }

    public static void archivePresets(Path var0, Path var1) throws IOException {
        for (String s : LIST) {
            Path path = var0.resolve(s + ".txt");
            if (Files.exists(path)) {
                Files.createDirectories(var1);
                int i = 0;

                while (true) {
                    String s1 = i == 0 ? "" : "-" + i;
                    Path path1 = var1.resolve(s + s1 + ".txt");

                    try {
                        Files.move(path, path1);
                        break;
                    } catch (FileAlreadyExistsException var9) {
                        i++;
                    }
                }
            }
        }
    }
}
