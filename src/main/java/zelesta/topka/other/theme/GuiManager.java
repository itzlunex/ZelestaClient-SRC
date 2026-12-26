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

    private void load() {
        try (FileReader fileReader = new FileReader(file)) {
            Properties properties = new Properties();
            properties.load(fileReader);
            this.currentTheme = Theme.valueOf(properties.getProperty("theme", Theme.NIGHT.name()));
        } catch (IOException | IllegalArgumentException exception) {
            exception.printStackTrace();
        }
    }

    public void init() {
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }

            if (!file.exists()) {
                file.createNewFile();
                this.save();
            } else {
                this.load();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void save() {
        try (FileWriter fileWriter = new FileWriter(file)) {
            Properties properties = new Properties();
            properties.setProperty("theme", this.currentTheme.name());
            properties.store(fileWriter, "GUI Settings");
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    public void setGuiTheme(Theme guiTheme) {
        this.currentTheme = guiTheme;
        this.save();
    }

    public Theme getCurrentTheme() {
        return this.currentTheme;
    }
}
