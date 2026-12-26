package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HudTextSetting extends HudSetting<String> {
    private final int maxLength;

    public HudTextSetting(String var1, String var2, int var3) {
        super(var1, var2);
        this.maxLength = var3;
    }

    public int maxLength() {
        return this.maxLength;
    }

    public String sanitize(String var1) {
        if (var1 == null) {
            return "";
        } else {
            String s = var1.replace('\n', ' ').replace('\r', ' ');
            return s.length() > this.maxLength ? s.substring(0, this.maxLength) : s;
        }
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isString()) {
            this.setter(var1.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }
}
