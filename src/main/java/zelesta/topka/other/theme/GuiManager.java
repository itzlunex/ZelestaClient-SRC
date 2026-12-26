package zelesta.topka.other.theme;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.manager.Theme;

@Environment(EnvType.CLIENT)
public class GuiManager {
    public static final File file = ConfigPaths.MODULES.resolve("theme/theme.json").toFile();
    private Theme currentTheme = Theme.NIGHT;

    private void priv_cof() {
        try (FileReader filereader = new FileReader(file)) {
            Properties properties = new Properties();
            properties.load(filereader);
            this.currentTheme = Theme.valueOf(properties.getProperty("theme", Theme.NIGHT.name()));
        } catch (IOException | IllegalArgumentException var6) {
            var6.printStackTrace();
        }
    }

    public void init() {
        try {
            File file1 = file.getParentFile();
            if (file1 != null && !file1.exists()) {
                file1.mkdirs();
            }

            if (!file.exists()) {
                file.createNewFile();
                this.priv_tof();
            } else {
                this.priv_cof();
            }
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    private void priv_tof() {
        try (FileWriter filewriter = new FileWriter(file)) {
            Properties properties = new Properties();
            properties.setProperty("theme", this.currentTheme.name());
            properties.store(filewriter, "GUI Settings");
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public void setGuiTheme(Theme var1) {
        this.currentTheme = var1;
        this.priv_tof();
    }

    public Theme getCurrentTheme() {
        return this.currentTheme;
    }
}
