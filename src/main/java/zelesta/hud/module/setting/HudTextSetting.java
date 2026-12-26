package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HudTextSetting extends HudSetting<String> {
    private final int maxLength;

    public HudTextSetting(String text, String defaultValue, int maxLength) {
        super(text, defaultValue);
        this.maxLength = maxLength;
    }

    public int maxLength() {
        return this.maxLength;
    }

    public String sanitize(String text) {
        if (text == null) {
            return "";
        } else {
            String s = text.replace('\n', ' ').replace('\r', ' ');
            return s.length() > this.maxLength ? s.substring(0, this.maxLength) : s;
        }
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString()) {
            this.setter(jsonElement.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }
}
