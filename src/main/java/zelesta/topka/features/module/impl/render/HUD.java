package zelesta.topka.features.module.impl.render;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.HudSettingsModule;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.HeaderSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "HUD",
    desc = "HUD editor & toggles",
    category = Category.RENDER,
    key = -1,
    autoEnabled = true,
    allowDisable = false
)
@Environment(EnvType.CLIENT)
public class HUD extends Module {
    private final ModeSetting style = new ModeSetting(this, "Style", "Classic", "Tint Glass").alias("Liquid Glass", "Tint Glass");
    private String text;
    private final BooleanSetting hudGlint = new BooleanSetting(this, "HUD Glint", true);
    private Boolean booleanValue;
    private final HeaderSetting elements = new HeaderSetting(this, "Elements");
    private final Map<BooleanSetting, String> map = new LinkedHashMap<>();
    private final Map<BooleanSetting, Boolean> map2 = new LinkedHashMap<>();

    public HUD() {
        this.priv_zez("Watermark", "watermark");
        this.priv_zez("Hotbar", "hotbar");
        this.priv_zez("Keybinds", "keybinds");
        this.priv_zez("Target HUD", "target_hud");
        this.priv_zez("Potions", "potions");
        this.priv_zez("Cooldowns", "cooldowns");
        this.priv_zez("Armor", "armor");
        this.priv_zez("Inventory", "inventory");
        this.priv_zez("Coordinates", "coordinates");
        this.priv_zez("Speed", "speed");
        this.priv_zez("Music", "music");
        this.priv_zez("Lyrics", "lyrics");
        this.priv_zez("Notifications", "notifications");
        this.priv_zez("Staff list", "staff");
        this.priv_zez("Scoreboard", "scoreboard");
    }

    public static HUD get() {
        return Modules.get(HUD.class);
    }

    private void priv_zez(String var1, String var2) {
        this.map.put(new BooleanSetting(this, var1, true), var2);
    }

    private static HudSettingsModule.Style priv_eez(String var0) {
        return "Tint Glass".equals(var0) ? HudSettingsModule.Style.LIQUID_GLASS : HudSettingsModule.Style.CLASSIC;
    }

    private void priv_iez() {
        if (HudModules.hud() != null) {
            boolean flag = HudModules.hud().glint();
            if (this.booleanValue == null) {
                this.hudGlint.set(flag);
            } else if (this.hudGlint.rawValue() != this.booleanValue) {
                HudModules.hud().setGlint(this.hudGlint.rawValue());
            } else if (flag != this.booleanValue) {
                this.hudGlint.set(flag);
            }

            this.booleanValue = this.hudGlint.rawValue();
        }
    }

    private void priv_sez() {
        HudSettingsModule hudsettingsmodule = HudModules.hud();
        if (hudsettingsmodule != null) {
            String s = priv_xez(hudsettingsmodule.style());
            if (this.text == null) {
                this.style.set(s);
            } else if (!this.style.getValue().equals(this.text)) {
                hudsettingsmodule.setStyle(priv_eez(this.style.getValue()));
            } else if (!s.equals(this.text)) {
                this.style.set(s);
            }

            this.text = this.style.getValue();
        }
    }

    private static String priv_xez(HudSettingsModule.Style var0) {
        return var0 == HudSettingsModule.Style.LIQUID_GLASS ? "Tint Glass" : "Classic";
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.priv_sez();
        this.priv_iez();

        for (Entry entry : this.map.entrySet()) {
            this.priv_uez((BooleanSetting)entry.getKey(), (String)entry.getValue());
        }
    }

    private void priv_uez(BooleanSetting var1, String var2) {
        HudModule hudmodule = HudModules.byId(var2);
        if (hudmodule != null) {
            boolean flag = var1.rawValue();
            Boolean obool = this.map2.get(var1);
            if (obool == null) {
                var1.set(hudmodule.isEnabled());
            } else if (flag != obool) {
                hudmodule.setState(flag);
            } else if (hudmodule.isEnabled() != obool) {
                var1.set(hudmodule.isEnabled());
            }

            this.map2.put(var1, var1.rawValue());
        }
    }
}
