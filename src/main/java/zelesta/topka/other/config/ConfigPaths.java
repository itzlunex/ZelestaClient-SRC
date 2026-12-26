package zelesta.topka.other.config;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ConfigPaths {
    public static final Path ROOT = priv_enz();
    public static final Path CONFIGS = ROOT.resolve("configs");
    public static final Path MODULES = ROOT.resolve("modules");
    public static final Path HUD = ROOT.resolve("hud");
    public static final Path NEURO = ROOT.resolve("neuro");
    public static final Path AUTO_GAPPLE_LOG = ROOT.resolve("diagnostics").resolve("auto-gapple.log");
    public static final Path ACCOUNTS = priv_xnz();

    private ConfigPaths() {
    }

    private static Path priv_xnz() {
        String s = System.getenv("ZLS_ACCOUNTS");
        return s != null && !s.isBlank() ? Path.of(s) : Path.of(System.getProperty("user.home"), ".zelesta", "accounts.dat");
    }

    private static Path priv_enz() {
        String s = System.getenv("ZLS_CONFIG");
        return s != null && !s.isBlank() ? Path.of(s) : Path.of(System.getProperty("user.home"), ".zelesta", "configs");
    }
}
