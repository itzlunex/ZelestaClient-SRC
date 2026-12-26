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
    private Runnable runnable = () -> {
    };

    public HudSetting(String var1, T var2) {
        this.text = var1;
        this.defaultValue = var2;
        this.get = var2;
    }

    public String name() {
        String s = this.getTranslationKey();
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : HudModule.humanize(this.text);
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
            this.runnable.run();
            ConfigStorage.markDirty();
        }
    }

    public void attach(HudModule var1) {
        this.scoreHolderName = var1;
    }

    public boolean visible() {
        return this.booleanSupplier.getAsBoolean();
    }

    public String description() {
        String s1 = this.getTranslationKey();
        String s = s1 + ".description";
        return I18n.hasTranslation(s) ? I18n.translate(s, new Object[0]) : "";
    }

    public String section() {
        return this.section;
    }

    public T sanitize(T var1) {
        return var1;
    }

    public <S extends HudSetting<T>> S onChange(Runnable var1) {
        this.runnable = var1;
        return (S)this;
    }

    public <S extends HudSetting<T>> S translatedAs(String var1) {
        this.text2 = var1;
        return (S)this;
    }

    public <S extends HudSetting<T>> S visibleWhen(BooleanSupplier var1) {
        this.booleanSupplier = var1;
        return (S)this;
    }

    public HudModule scoreHolderName() {
        return this.scoreHolderName;
    }

    public final String getTranslationKey() {
        String s4;
        if (this.text2 != null) {
            String s1 = this.text;
            String s = this.text2;
            s4 = s + "." + s1;
        } else {
            s4 = this.scoreHolderName == null ? "unknown" : this.scoreHolderName.id();
            String s3 = this.text;
            s4 = "zelesta.module." + s4 + "." + s3;
        }

        return s4;
    }

    public void setSection(String var1) {
        this.section = var1;
    }

    public abstract void fromJson(JsonElement var1);

    public abstract JsonElement toJson();

    public void clearCurrent() {
        this.setter(this.defaultValue);
    }
}
