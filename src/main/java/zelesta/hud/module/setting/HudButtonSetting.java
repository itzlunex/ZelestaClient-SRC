package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class HudButtonSetting extends HudSetting<Boolean> {
    private final int icon;
    private final Runnable runnable;

    public HudButtonSetting(String text, int icon, Runnable action) {
        super(text, false);
        this.icon = icon;
        this.runnable = action;
    }

    public void run() {
        this.runnable.run();
    }

    @Override
    public boolean isDefault() {
        return true;
    }

    public int icon() {
        return this.icon;
    }

    public String buttonLabel() {
        String translationKey = this.getTranslationKey();
        return I18n.translate(translationKey + ".button", new Object[0]);
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
    }

    @Override
    public JsonElement toJson() {
        return JsonNull.INSTANCE;
    }
}
