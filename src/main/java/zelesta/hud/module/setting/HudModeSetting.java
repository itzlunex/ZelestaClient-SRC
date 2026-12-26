package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import zelesta.hud.module.HudModule;

@Environment(EnvType.CLIENT)
public class HudModeSetting<E extends Enum<E>> extends HudSetting<E> {
    private final E[] enumValues;
    private final Map<String, String> map = new HashMap<>();

    public String getName(E var1) {
        String s3 = this.getTranslationKey();
        String s2 = var1.name().toLowerCase(Locale.ROOT);
        String s = s3 + "." + s2;
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : HudModule.humanize(var1.name().toLowerCase(Locale.ROOT));
    }

    public HudModeSetting(String var1, E var2) {
        super(var1, var2);
        this.enumValues = var2.getDeclaringClass().getEnumConstants();
    }

    public HudModeSetting<E> alias(String var1, String var2) {
        this.map.put(var1.toUpperCase(Locale.ROOT), var2);
        return this;
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isString()) {
            String s = var1.getAsString();
            String s1 = this.map.getOrDefault(s.toUpperCase(Locale.ROOT), s);

            for (Enum oenum : this.enumValues) {
                if (oenum.name().equalsIgnoreCase(s1)) {
                    this.setter((E)oenum);
                    return;
                }
            }
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get().name());
    }

    public E[] friendlyFlags() {
        return (E[])((Enum[])this.enumValues.clone());
    }
}
