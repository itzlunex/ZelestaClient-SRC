package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HudBooleanSetting extends HudSetting<Boolean> {
    public HudBooleanSetting(String text, boolean defaultValue) {
        super(text, defaultValue);
    }

    public boolean isOn() {
        return this.get();
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isBoolean()) {
            this.setter(Boolean.valueOf(jsonElement.getAsBoolean()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    public void toggle() {
        this.setter(Boolean.valueOf(!this.get()));
    }
}
