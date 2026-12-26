package zelesta.topka.features.module.impl.render;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.topka.features.cosmetic.CapeTextures;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;

@ModuleInfo(
    name = "Capes",
    category = Category.RENDER,
    desc = "Switchable client capes"
)
@Environment(EnvType.CLIENT)
public class Capes extends Module {
    private static final String CUSTOM_CAPE = "Custom Cape";
    private static final String TEXT = "textures/cosmetic/capes/mojang/";
    private static final Map<String, Identifier> MAP = new LinkedHashMap<>();
    private final ModeSetting cape = new ModeSetting(this, "Cape", priv_xho());
    private final BooleanSetting applyToFriends = new BooleanSetting(this, "Apply to friends", true);
    private final NumberSetting gravity = new NumberSetting(this, "Gravity", 2.0F, 2.0F, 10.0F, 0.5F);
    private final StringSetting fileURL = new StringSetting(this, "File / URL", "").setVisible(() -> this.cape.is("Custom Cape"));
    private final ButtonSetting loadReload = new ButtonSetting(this, "Load / Reload", () -> CapeTextures.load(this.fileURL.getValue()))
        .setVisible(() -> this.cape.is("Custom Cape"));
    private final ButtonSetting openFolder = new ButtonSetting(this, "Open Folder", CapeTextures::openFolder).setVisible(() -> this.cape.is("Custom Cape"));

    public static Capes get() {
        return Modules.get(Capes.class);
    }

    public Identifier animatedCape() {
        return this.capeFor(true, false);
    }

    public float weight() {
        return this.gravity.getValue() / 2.0F;
    }

    public Identifier capeFor(boolean var1, boolean var2) {
        if (this.isEnabled() && (var1 || var2 && this.applyToFriends.getValue())) {
            return this.cape.is("Custom Cape")
                ? CapeTextures.texture(this.fileURL.getValue())
                : MAP.getOrDefault(this.cape.getValue(), MAP.get("Client White"));
        } else {
            return null;
        }
    }

    @Override
    public void onDisable() {
        CapeTextures.release();
        super.onDisable();
    }

    private static void priv_sho(String var0, String var1) {
        MAP.put(var0, Identifier.of("zelesta", "textures/cosmetic/capes/mojang/" + var1 + ".png"));
    }

    private static String[] priv_xho() {
        String[] astring = MAP.keySet().toArray(new String[MAP.size() + 1]);
        astring[MAP.size()] = "Custom Cape";
        return astring;
    }

    static {
        MAP.put("Client White", Identifier.of("zelesta", "textures/cosmetic/capes/client_white.png"));
        MAP.put("Client Black", Identifier.of("zelesta", "textures/cosmetic/capes/client_black.png"));
        priv_sho("15th Anniversary", "15th_anniversary");
        priv_sho("Bacon", "bacon");
        priv_sho("Birthday", "birthday");
        priv_sho("Cherry Blossom", "cherry_blossom");
        priv_sho("Cobalt", "cobalt");
        priv_sho("Common", "common");
        priv_sho("Danny Bstyle", "danny_bstyle");
        priv_sho("Followers", "followers");
        priv_sho("Home", "home");
        priv_sho("MCC 15th", "mcc_15th_years");
        priv_sho("Menace", "menace");
        priv_sho("Migrator", "migrator");
        priv_sho("Millionth Customer", "millionth_customer");
        priv_sho("Minecon 2011", "minecon_2011");
        priv_sho("Minecon 2012", "minecon_2012");
        priv_sho("Minecon 2013", "minecon_2013");
        priv_sho("Minecon 2014", "minecon_2014");
        priv_sho("Minecon 2015", "minecon_2015");
        priv_sho("Minecon 2016", "minecon_2016");
        priv_sho("Minecon 2017", "minecon_2017");
        priv_sho("Minecon 2018", "minecon_2018");
        priv_sho("Minecon 2019", "minecon_2019");
        priv_sho("Experience", "minecraft_experience");
        priv_sho("Mojang", "mojang");
        priv_sho("Mojang Old", "mojang_old");
        priv_sho("Mojang Studios", "mojang_studios");
        priv_sho("Mojira Moderator", "mojira_moderator");
        priv_sho("New Year 2010", "new_years_2010");
        priv_sho("New Year 2011", "new_years_2011");
        priv_sho("Office", "office");
        priv_sho("Pancake", "pancake");
        priv_sho("Prismarine", "prismarine");
        priv_sho("Purple Heart", "purple_heart");
        priv_sho("Realms New", "realms_new");
        priv_sho("Realms Old", "realms_old");
        priv_sho("Scrolls", "scrolls");
        priv_sho("Snowman", "snowman");
        priv_sho("Spade", "spade");
        priv_sho("Test", "test");
        priv_sho("Translator", "translator");
        priv_sho("Turtle", "turtle");
        priv_sho("Valentine", "valentine");
        priv_sho("Vanilla", "vanilla");
        priv_sho("Yearn", "yearn");
    }
}
