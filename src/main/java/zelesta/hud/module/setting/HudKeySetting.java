package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil.Type;

@Environment(EnvType.CLIENT)
public class HudKeySetting extends HudSetting<Integer> {
    public static final int NONE = -1;

    public HudKeySetting(String text, int defaultValue) {
        super(text, defaultValue);
    }

    public boolean hasKeyAndValue() {
        return this.get() != -1;
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber()) {
            this.setter(Integer.valueOf(jsonElement.getAsInt()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    public String keyName() {
        if (!this.hasKeyAndValue()) {
            return I18n.translate("zelesta.key.none", new Object[0]);
        } else {
            int i = this.get();
            if (i >= 0 && i <= 7) {
                int j = i + 1;
                return "MB" + j;
            } else {
                return Type.KEYSYM.createFromCode(i).getLocalizedText().getString();
            }
        }
    }
}
