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

    public HudColorSetting(String var1, int var2, boolean var3) {
        super(var1, var2);
        this.hasAlpha = var3;
    }

    @Override
    public boolean isDefault() {
        return super.isDefault() && !this.rainbow;
    }

    public Integer sanitize(Integer var1) {
        return var1 == null ? this.getDefaultValue() : (this.hasAlpha ? var1 : var1 | 0xFF000000);
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonObject()) {
            JsonObject jsonobject = var1.getAsJsonObject();
            if (jsonobject.has("color") && jsonobject.get("color").isJsonPrimitive()) {
                String s = jsonobject.get("color").getAsString().replace("#", "");

                try {
                    this.setter(Integer.valueOf(Integer.parseUnsignedInt(s, 16)));
                } catch (NumberFormatException var5) {
                }
            }

            if (jsonobject.has("rainbow") && jsonobject.get("rainbow").isJsonPrimitive()) {
                this.rainbow = jsonobject.get("rainbow").getAsBoolean();
            }
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("color", String.format(Locale.ROOT, "#%08X", this.get()));
        jsonobject.addProperty("rainbow", this.rainbow);
        return jsonobject;
    }

    public void setRainbow(boolean var1) {
        if (this.rainbow != var1) {
            this.rainbow = var1;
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
        int i = this.get();
        if (!this.rainbow) {
            return i;
        } else {
            float[] afloat = HudColors.toHsb(i);
            float f = (float)(System.currentTimeMillis() % 6000L) / 6000.0F;
            return HudColors.hsb(afloat[0] + f, Math.max(afloat[1], 0.5F), Math.max(afloat[2], 0.6F), HudColors.getAlpha(i));
        }
    }

    @Override
    public void clearCurrent() {
        this.setRainbow(false);
        super.clearCurrent();
    }
}
