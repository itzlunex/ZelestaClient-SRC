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
                importLegacyConfigs();
                Files.writeString(PATH_3, Long.toString(System.currentTimeMillis()));
            }

            if (!Files.exists(PATH_4)) {
                archivePresets(ConfigPaths.CONFIGS, ConfigPaths.ROOT.resolve("legacy-presets"));
                Files.writeString(PATH_4, Long.toString(System.currentTimeMillis()));
            }

            copyNeuroBrain();
        } catch (IOException ioException) {
            PrintStream err = System.err;
            String s = String.valueOf(ioException);
            err.println("[zelesta] Config folder setup failed: " + s);
        }
    }

    private static void copyNeuroBrain() throws IOException {
        Path path = ConfigPaths.NEURO.resolve("brain.bin");
        if (!Files.exists(path)) {
            try (InputStream resourceAsStream = ConfigImporter.class.getResourceAsStream("/assets/zelesta/defaults/neuro/brain.bin")) {
                if (resourceAsStream != null) {
                    Files.createDirectories(path.getParent());
                    Files.copy(resourceAsStream, path);
                }
            }
        }
    }

    private static void copyMissingFiles(Path path, Path hud) throws IOException {
        try (Stream<Path> stream = Files.walk(path)) {
            for (Path path2 : stream.toList()) {
                Path path3 = hud.resolve(path.relativize(path2).toString());
                if (Files.isDirectory(path2)) {
                    Files.createDirectories(path3);
                } else if (!Files.exists(path3)) {
                    Files.copy(path2, path3);
                }
            }
        }
    }

    private static void importLegacyConfigs() throws IOException {
        if (Files.isDirectory(PATH)) {
            try (Stream<Path> stream = Files.list(PATH)) {
                for (Path path : stream.toList()) {
                    String fileName = path.getFileName().toString();
                    copyMissingFiles(path, ConfigPaths.ROOT.resolve(fileName.equals("config") ? "modules" : fileName));
                }
            }
        }

        if (Files.isDirectory(PATH_2)) {
            copyMissingFiles(PATH_2, ConfigPaths.HUD);
        }
    }

    public static void archivePresets(Path configs, Path path) throws IOException {
        for (String s : LIST) {
            Path path2 = configs.resolve(s + ".txt");
            if (Files.exists(path2)) {
                Files.createDirectories(path);
                int i = 0;

                while (true) {
                    String s1 = i == 0 ? "" : "-" + i;
                    Path path3 = path.resolve(s + s1 + ".txt");

                    try {
                        Files.move(path2, path3);
                        break;
                    } catch (FileAlreadyExistsException fileAlreadyExistsException) {
                        i++;
                    }
                }
            }
        }
    }
}
