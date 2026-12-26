package zelesta.hud.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.module.setting.HudKeySetting;
import zelesta.hud.module.setting.HudSetting;
import zelesta.topka.other.config.ConfigStorage;

@Environment(EnvType.CLIENT)
public abstract class HudModule {
    private final String text;
    private final Category category;
    private final boolean enabledByDefault;
    private final List<HudSetting<?>> list = new ArrayList<>();
    private final HudKeySetting key;
    private final Map<String, Integer> map = new HashMap<>();
    private String section = "";
    private boolean state;
    private boolean favorite;

    public final void registered() {
        this.onRegistered();
    }

    public HudModule(String text, Category hud, boolean enabledByDefault) {
        this(text, hud, enabledByDefault, -1);
    }

    public HudModule(String text, Category category, boolean enabledByDefault, int defaultValue) {
        this.text = text;
        this.category = category;
        this.enabledByDefault = enabledByDefault;
        this.key = new HudKeySetting("key", defaultValue);
        this.key.attach(this);
    }

    public String name() {
        String text = this.text;
        String s = "zelesta.module." + text;
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : humanize(this.text);
    }

    public final <S extends HudSetting<?>> S add(S var1) {
        var1.attach(this);
        var1.setSection(this.section);
        this.list.add(var1);
        return var1;
    }

    public final boolean isEnabled() {
        return this.isAlwaysOn() || this.state;
    }

    public final String id() {
        return this.text;
    }

    public final HudKeySetting key() {
        return this.key;
    }

    public final void setState(boolean state) {
        if (!this.isAlwaysOn() && this.state != state) {
            this.state = state;
            if (state) {
                this.onEnable();
            } else {
                this.onDisable();
            }

            ConfigStorage.markDirty();
        }
    }

    public String description() {
        String text = this.text;
        String s = "zelesta.module." + text + ".description";
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : "";
    }

    public final Category category() {
        return this.category;
    }

    public final void section(String section) {
        this.section = section;
    }

    public final void section(String section, int var2) {
        this.section(section);
        this.map.put(section, var2);
    }

    public int icon() {
        return 57684;
    }

    public final int sectionIcon(String text) {
        return this.map.getOrDefault(text, 0);
    }

    public void onRegistered() {
    }

    public void resetSettings() {
        for (HudSetting hudSetting : this.list) {
            hudSetting.clearCurrent();
        }

        this.key.clearCurrent();
        this.onConfigLoaded();
    }

    public boolean isAlwaysOn() {
        return false;
    }

    public void onKeyBind() {
        this.toggle();
    }

    public static String humanize(String text) {
        if (text != null && !text.isEmpty()) {
            String s = text.replace('_', ' ');
            return Character.toUpperCase(s.charAt(0)) + s.substring(1);
        } else {
            return "";
        }
    }

    public void onRawKey(int var1) {
    }

    public boolean hasKeybind() {
        return !this.isAlwaysOn();
    }

    public void onHud(DrawContext penalizedPathLength, RenderTickCounter renderTickCounter) {
    }

    public void onTick() {
    }

    public final List<HudSetting<?>> settings() {
        return Collections.unmodifiableList(this.list);
    }

    public final void setFavorite(boolean favorite) {
        if (this.favorite != favorite) {
            this.favorite = favorite;
            ConfigStorage.markDirty();
        }
    }

    public final boolean enabledByDefault() {
        return this.enabledByDefault;
    }

    public void onConfigLoaded() {
    }

    public final void toggle() {
        if (!this.isAlwaysOn()) {
            this.setState(!this.state);
            ModuleToast.moduleToggled(this);
        }
    }

    public void onDisable() {
    }

    public final boolean isFavorite() {
        return this.favorite;
    }

    public void onEnable() {
    }
}
