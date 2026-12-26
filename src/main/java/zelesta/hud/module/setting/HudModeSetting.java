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

    public String getName(E oenum) {
        String translationKey = this.getTranslationKey();
        String s2 = oenum.name().toLowerCase(Locale.ROOT);
        String s = translationKey + "." + s2;
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : HudModule.humanize(oenum.name().toLowerCase(Locale.ROOT));
    }

    public HudModeSetting(String text, E var2) {
        super(text, var2);
        this.enumValues = var2.getDeclaringClass().getEnumConstants();
    }

    public HudModeSetting<E> alias(String text, String text2) {
        this.map.put(text.toUpperCase(Locale.ROOT), text2);
        return this;
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString()) {
            String s = jsonElement.getAsString();
            String orDefault = this.map.getOrDefault(s.toUpperCase(Locale.ROOT), s);

            for (Enum oenum : this.enumValues) {
                if (oenum.name().equalsIgnoreCase(orDefault)) {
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
