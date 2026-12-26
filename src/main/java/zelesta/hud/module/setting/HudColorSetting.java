package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.render.HudColors;
import zelesta.topka.other.config.ConfigStorage;

@Environment(EnvType.CLIENT)
public class HudColorSetting extends HudSetting<Integer> {
    private static final long LONG_VALUE = 6000L;
    private final boolean hasAlpha;
    private boolean rainbow;

    public HudColorSetting(String text, int defaultValue, boolean hasAlpha) {
        super(text, defaultValue);
        this.hasAlpha = hasAlpha;
    }

    @Override
    public boolean isDefault() {
        return super.isDefault() && !this.rainbow;
    }

    public Integer sanitize(Integer var1) {
        return var1 == null ? this.getDefaultValue() : (this.hasAlpha ? var1 : var1 | 0xFF000000);
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonObject()) {
            JsonObject json = jsonElement.getAsJsonObject();
            if (json.has("color") && json.get("color").isJsonPrimitive()) {
                String s = json.get("color").getAsString().replace("#", "");

                try {
                    this.setter(Integer.valueOf(Integer.parseUnsignedInt(s, 16)));
                } catch (NumberFormatException numberFormatException) {
                }
            }

            if (json.has("rainbow") && json.get("rainbow").isJsonPrimitive()) {
                this.rainbow = json.get("rainbow").getAsBoolean();
            }
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("color", String.format(Locale.ROOT, "#%08X", this.get()));
        json.addProperty("rainbow", this.rainbow);
        return json;
    }

    public void setRainbow(boolean rainbow) {
        if (this.rainbow != rainbow) {
            this.rainbow = rainbow;
            ConfigStorage.markDirty();
        }
    }

    public boolean isRainbow() {
        return this.rainbow;
    }

    public boolean hasAlpha() {
        return this.hasAlpha;
    }

    public int getColor() {
        int specularColor = this.get();
        if (!this.rainbow) {
            return specularColor;
        } else {
            float[] afloat = HudColors.toHsb(specularColor);
            float f = (float)(System.currentTimeMillis() % 6000L) / 6000.0F;
            return HudColors.hsb(afloat[0] + f, Math.max(afloat[1], 0.5F), Math.max(afloat[2], 0.6F), HudColors.getAlpha(specularColor));
        }
    }

    @Override
    public void clearCurrent() {
        this.setRainbow(false);
        super.clearCurrent();
    }
}
