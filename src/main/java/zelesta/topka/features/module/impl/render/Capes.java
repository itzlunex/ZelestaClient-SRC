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
    private final ModeSetting cape = new ModeSetting(this, "Cape", capeNames());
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

    public Identifier capeFor(boolean var1, boolean isFriend) {
        if (this.isEnabled() && (var1 || isFriend && this.applyToFriends.getValue())) {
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

    private static void registerMojangCape(String text, String text2) {
        MAP.put(text, Identifier.of("zelesta", "textures/cosmetic/capes/mojang/" + text2 + ".png"));
    }

    private static String[] capeNames() {
        String[] astring = MAP.keySet().toArray(new String[MAP.size() + 1]);
        astring[MAP.size()] = "Custom Cape";
        return astring;
    }

    static {
        MAP.put("Client White", Identifier.of("zelesta", "textures/cosmetic/capes/client_white.png"));
        MAP.put("Client Black", Identifier.of("zelesta", "textures/cosmetic/capes/client_black.png"));
        registerMojangCape("15th Anniversary", "15th_anniversary");
        registerMojangCape("Bacon", "bacon");
        registerMojangCape("Birthday", "birthday");
        registerMojangCape("Cherry Blossom", "cherry_blossom");
        registerMojangCape("Cobalt", "cobalt");
        registerMojangCape("Common", "common");
        registerMojangCape("Danny Bstyle", "danny_bstyle");
        registerMojangCape("Followers", "followers");
        registerMojangCape("Home", "home");
        registerMojangCape("MCC 15th", "mcc_15th_years");
        registerMojangCape("Menace", "menace");
        registerMojangCape("Migrator", "migrator");
        registerMojangCape("Millionth Customer", "millionth_customer");
        registerMojangCape("Minecon 2011", "minecon_2011");
        registerMojangCape("Minecon 2012", "minecon_2012");
        registerMojangCape("Minecon 2013", "minecon_2013");
        registerMojangCape("Minecon 2014", "minecon_2014");
        registerMojangCape("Minecon 2015", "minecon_2015");
        registerMojangCape("Minecon 2016", "minecon_2016");
        registerMojangCape("Minecon 2017", "minecon_2017");
        registerMojangCape("Minecon 2018", "minecon_2018");
        registerMojangCape("Minecon 2019", "minecon_2019");
        registerMojangCape("Experience", "minecraft_experience");
        registerMojangCape("Mojang", "mojang");
        registerMojangCape("Mojang Old", "mojang_old");
        registerMojangCape("Mojang Studios", "mojang_studios");
        registerMojangCape("Mojira Moderator", "mojira_moderator");
        registerMojangCape("New Year 2010", "new_years_2010");
        registerMojangCape("New Year 2011", "new_years_2011");
        registerMojangCape("Office", "office");
        registerMojangCape("Pancake", "pancake");
        registerMojangCape("Prismarine", "prismarine");
        registerMojangCape("Purple Heart", "purple_heart");
        registerMojangCape("Realms New", "realms_new");
        registerMojangCape("Realms Old", "realms_old");
        registerMojangCape("Scrolls", "scrolls");
        registerMojangCape("Snowman", "snowman");
        registerMojangCape("Spade", "spade");
        registerMojangCape("Test", "test");
        registerMojangCape("Translator", "translator");
        registerMojangCape("Turtle", "turtle");
        registerMojangCape("Valentine", "valentine");
        registerMojangCape("Vanilla", "vanilla");
        registerMojangCape("Yearn", "yearn");
    }
}
