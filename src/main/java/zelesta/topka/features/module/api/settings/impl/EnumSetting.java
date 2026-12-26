package zelesta.topka.features.module.api.settings.impl;

import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class EnumSetting<T> extends Setting<T> {
    public List<T> values;
    private T asObject;

    @SafeVarargs
    public EnumSetting(Module var1, String var2, T... var3) {
        super(var1, var2, var3[0]);
        this.values = List.of(var3);
        this.set(var3[0]);
        this.asObject = var3[0];
    }

    @Override
    public T getValue() {
        if (this.asObject == null) {
            this.asObject = (T)super.getValue();
        }

        return this.asObject;
    }

    public EnumSetting<T> set(T var1) {
        EnumSetting<T> enumsetting = (EnumSetting<T>)super.set((T)var1);
        this.asObject = (T)super.getValue();
        return enumsetting;
    }

    public boolean is(T var1) {
        return this.getValue().equals(var1);
    }

    public int getIndex() {
        int i = 0;

        for (Object object : this.values) {
            if (object.equals(this.getValue())) {
                return i;
            }

            i++;
        }

        return 0;
    }

    public EnumSetting<T> onSetVisible(Runnable var1) {
        return (EnumSetting<T>)super.onSetVisible(var1);
    }

    public EnumSetting<T> setVisible(Supplier<Boolean> var1) {
        return (EnumSetting<T>)super.setVisible(var1);
    }

    public EnumSetting<T> setAsObject(Object var1) {
        EnumSetting<T> enumsetting = (EnumSetting<T>)super.set((T)var1);
        this.asObject = (T)super.getValue();
        return enumsetting;
    }

    public EnumSetting<T> onAction(Runnable var1) {
        return (EnumSetting<T>)super.onAction(() -> {
            var1.run();
            this.asObject = (T)super.getValue();
        });
    }
}
