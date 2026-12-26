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
    private Boolean rawValue;
    private final HeaderSetting elements = new HeaderSetting(this, "Elements");
    private final Map<BooleanSetting, String> map28 = new LinkedHashMap<>();
    private final Map<BooleanSetting, Boolean> map29 = new LinkedHashMap<>();

    public HUD() {
        this.addElement("Watermark", "watermark");
        this.addElement("Hotbar", "hotbar");
        this.addElement("Keybinds", "keybinds");
        this.addElement("Target HUD", "target_hud");
        this.addElement("Potions", "potions");
        this.addElement("Cooldowns", "cooldowns");
        this.addElement("Armor", "armor");
        this.addElement("Inventory", "inventory");
        this.addElement("Coordinates", "coordinates");
        this.addElement("Speed", "speed");
        this.addElement("Music", "music");
        this.addElement("Lyrics", "lyrics");
        this.addElement("Notifications", "notifications");
        this.addElement("Staff list", "staff");
        this.addElement("Scoreboard", "scoreboard");
    }

    public static HUD get() {
        return Modules.get(HUD.class);
    }

    private void addElement(String name, String text) {
        this.map28.put(new BooleanSetting(this, name, true), text);
    }

    private static HudSettingsModule.Style toStyle(String style) {
        return "Tint Glass".equals(style) ? HudSettingsModule.Style.LIQUID_GLASS : HudSettingsModule.Style.CLASSIC;
    }

    private void syncGlint() {
        if (HudModules.hud() != null) {
            boolean glint = HudModules.hud().glint();
            if (this.rawValue == null) {
                this.hudGlint.set(glint);
            } else if (this.hudGlint.rawValue() != this.rawValue) {
                HudModules.hud().setGlint(this.hudGlint.rawValue());
            } else if (glint != this.rawValue) {
                this.hudGlint.set(glint);
            }

            this.rawValue = this.hudGlint.rawValue();
        }
    }

    private void syncStyle() {
        HudSettingsModule hud = HudModules.hud();
        if (hud != null) {
            String red = styleName(hud.style());
            if (this.text == null) {
                this.style.set(red);
            } else if (!this.style.getValue().equals(this.text)) {
                hud.setStyle(toStyle(this.style.getValue()));
            } else if (!red.equals(this.text)) {
                this.style.set(red);
            }

            this.text = this.style.getValue();
        }
    }

    private static String styleName(HudSettingsModule.Style style) {
        return style == HudSettingsModule.Style.LIQUID_GLASS ? "Tint Glass" : "Classic";
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.syncStyle();
        this.syncGlint();

        for (Entry entry : this.map28.entrySet()) {
            this.syncElement((BooleanSetting)entry.getKey(), (String)entry.getValue());
        }
    }

    private void syncElement(BooleanSetting booleanSetting, String text) {
        HudModule hudModule = HudModules.byId(text);
        if (hudModule != null) {
            boolean rawValue = booleanSetting.rawValue();
            Boolean obool = this.map29.get(booleanSetting);
            if (obool == null) {
                booleanSetting.set(hudModule.isEnabled());
            } else if (rawValue != obool) {
                hudModule.setState(rawValue);
            } else if (hudModule.isEnabled() != obool) {
                booleanSetting.set(hudModule.isEnabled());
            }

            this.map29.put(booleanSetting, booleanSetting.rawValue());
        }
    }
}
