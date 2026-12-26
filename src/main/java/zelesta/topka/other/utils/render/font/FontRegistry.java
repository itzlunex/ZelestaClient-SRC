package zelesta.topka.other.utils.render.font;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FontRegistry {
    private static final Map<String, String> REGISTRY = new LinkedHashMap<>();
    public static final Font sf_bold = priv_gsw("sf_bold", "sf_bold");
    public static final Font sf_medium = priv_gsw("sf_medium", "sf_medium");
    public static final Font sf_regular = priv_gsw("sf_regular", "sf_regular");
    public static final Font icon = priv_gsw("zelesta", "zelesta");
    public static final Font category = priv_gsw("category", "category");
    public static final Font gui = priv_gsw("icongui", "icongui");
    public static final Font zelesta_2 = priv_gsw("zelesta_2", "zelesta_2");
    public static final Font lucide = priv_gsw("lucide", "lucide");

    private FontRegistry() {
    }

    private static Font priv_gsw(String var0, String var1) {
        REGISTRY.put(var0, var1);
        return new Font(var0);
    }

    public static Map<String, String> getRegistry() {
        return REGISTRY;
    }
}
