package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import zelesta.hud.module.HudModule;
import zelesta.topka.other.config.ConfigStorage;

@Environment(EnvType.CLIENT)
public abstract class HudSetting<T> {
    private final String text;
    private final T defaultValue;
    private T get;
    private HudModule scoreHolderName;
    private String section = "";
    private String text2;
    private BooleanSupplier booleanSupplier = () -> true;
    private Runnable runnable2 = () -> {
    };

    public HudSetting(String text, T defaultValue) {
        this.text = text;
        this.defaultValue = defaultValue;
        this.get = defaultValue;
    }

    public String name() {
        String translationKey = this.getTranslationKey();
        return I18n.hasTranslation(translationKey) ? I18n.translate(translationKey, new Object[0]) : HudModule.humanize(this.text);
    }

    public T get() {
        return this.get;
    }

    public final String id() {
        return this.text;
    }

    public boolean isDefault() {
        return Objects.equals(this.get, this.defaultValue);
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    public void setter(T var1) {
        Object object = this.sanitize(var1);
        if (!Objects.equals(this.get, object)) {
            this.get = (T)object;
            this.runnable2.run();
            ConfigStorage.markDirty();
        }
    }

    public void attach(HudModule scoreHolderName) {
        this.scoreHolderName = scoreHolderName;
    }

    public boolean visible() {
        return this.booleanSupplier.getAsBoolean();
    }

    public String description() {
        String translationKey = this.getTranslationKey();
        String s = translationKey + ".description";
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : "";
    }

    public String section() {
        return this.section;
    }

    public T sanitize(T var1) {
        return var1;
    }

    public <S extends HudSetting<T>> S onChange(Runnable action) {
        this.runnable2 = action;
        return (S)this;
    }

    public <S extends HudSetting<T>> S translatedAs(String text) {
        this.text2 = text;
        return (S)this;
    }

    public <S extends HudSetting<T>> S visibleWhen(BooleanSupplier booleanSupplier) {
        this.booleanSupplier = booleanSupplier;
        return (S)this;
    }

    public HudModule scoreHolderName() {
        return this.scoreHolderName;
    }

    public final String getTranslationKey() {
        String s4;
        if (this.text2 != null) {
            String text = this.text;
            String s = this.text2;
            s4 = s + "." + text;
        } else {
            s4 = this.scoreHolderName == null ? "unknown" : this.scoreHolderName.id();
            String text = this.text;
            s4 = "zelesta.module." + s4 + "." + text;
        }

        return s4;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public abstract void fromJson(JsonElement jsonElement);

    public abstract JsonElement toJson();

    public void clearCurrent() {
        this.setter(this.defaultValue);
    }
}
