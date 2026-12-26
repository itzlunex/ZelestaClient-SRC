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

    public HudButtonSetting(String var1, int var2, Runnable var3) {
        super(var1, false);
        this.icon = var2;
        this.runnable = var3;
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
        String s = this.getTranslationKey();
        return I18n.translate(s + ".button", new Object[0]);
    }

    @Override
    public void fromJson(JsonElement var1) {
    }

    @Override
    public JsonElement toJson() {
        return JsonNull.INSTANCE;
    }
}
