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
    private String text2 = "";
    private boolean state;
    private boolean favorite;

    public final void registered() {
        this.onRegistered();
    }

    public HudModule(String var1, Category var2, boolean var3) {
        this(var1, var2, var3, -1);
    }

    public HudModule(String var1, Category var2, boolean var3, int var4) {
        this.text = var1;
        this.category = var2;
        this.enabledByDefault = var3;
        this.key = new HudKeySetting("key", var4);
        this.key.attach(this);
    }

    public String name() {
        String s1 = this.text;
        String s = "zelesta.module." + s1;
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : humanize(this.text);
    }

    public final <S extends HudSetting<?>> S add(S var1) {
        var1.attach(this);
        var1.setSection(this.text2);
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

    public final void setState(boolean var1) {
        if (!this.isAlwaysOn() && this.state != var1) {
            this.state = var1;
            if (var1) {
                this.onEnable();
            } else {
                this.onDisable();
            }

            ConfigStorage.markDirty();
        }
    }

    public String description() {
        String s1 = this.text;
        String s = "zelesta.module." + s1 + ".description";
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : "";
    }

    public final Category category() {
        return this.category;
    }

    public final void section(String var1) {
        this.text2 = var1;
    }

    public final void section(String var1, int var2) {
        this.section(var1);
        this.map.put(var1, var2);
    }

    public int icon() {
        return 57684;
    }

    public final int sectionIcon(String var1) {
        return this.map.getOrDefault(var1, 0);
    }

    public void onRegistered() {
    }

    public void resetSettings() {
        for (HudSetting hudsetting : this.list) {
            hudsetting.clearCurrent();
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

    public static String humanize(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            String s = var0.replace('_', ' ');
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

    public void onHud(DrawContext var1, RenderTickCounter var2) {
    }

    public void onTick() {
    }

    public final List<HudSetting<?>> settings() {
        return Collections.unmodifiableList(this.list);
    }

    public final void setFavorite(boolean var1) {
        if (this.favorite != var1) {
            this.favorite = var1;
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
