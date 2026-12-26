package zelesta.topka.other.utils.render.font;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FontRegistry {
    private static final Map<String, String> REGISTRY = new LinkedHashMap<>();
    public static final Font sf_bold = register("sf_bold", "sf_bold");
    public static final Font sf_medium = register("sf_medium", "sf_medium");
    public static final Font sf_regular = register("sf_regular", "sf_regular");
    public static final Font icon = register("zelesta", "zelesta");
    public static final Font category = register("category", "category");
    public static final Font gui = register("icongui", "icongui");
    public static final Font zelesta_2 = register("zelesta_2", "zelesta_2");
    public static final Font lucide = register("lucide", "lucide");

    private FontRegistry() {
    }

    private static Font register(String name, String text) {
        REGISTRY.put(name, text);
        return new Font(name);
    }

    public static Map<String, String> getRegistry() {
        return REGISTRY;
    }
}
