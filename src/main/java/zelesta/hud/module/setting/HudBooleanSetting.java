package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HudBooleanSetting extends HudSetting<Boolean> {
    public HudBooleanSetting(String var1, boolean var2) {
        super(var1, var2);
    }

    public boolean isOn() {
        return this.get();
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isBoolean()) {
            this.setter(Boolean.valueOf(var1.getAsBoolean()));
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
