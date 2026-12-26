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
    public EnumSetting(Module parent, String name, T... ts) {
        super(parent, name, ts[0]);
        this.values = List.of(ts);
        this.set(ts[0]);
        this.asObject = ts[0];
    }

    @Override
    public T getValue() {
        if (this.asObject == null) {
            this.asObject = (T)super.getValue();
        }

        return this.asObject;
    }

    public EnumSetting<T> set(T var1) {
        EnumSetting<T> enumSetting = (EnumSetting<T>)super.set((T)var1);
        this.asObject = (T)super.getValue();
        return enumSetting;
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

    public EnumSetting<T> onSetVisible(Runnable onSetVisible) {
        return (EnumSetting<T>)super.onSetVisible(onSetVisible);
    }

    public EnumSetting<T> setVisible(Supplier<Boolean> visible) {
        return (EnumSetting<T>)super.setVisible(visible);
    }

    public EnumSetting<T> setAsObject(Object asObject) {
        EnumSetting<T> enumSetting = (EnumSetting<T>)super.set((T)asObject);
        this.asObject = (T)super.getValue();
        return enumSetting;
    }

    public EnumSetting<T> onAction(Runnable onAction) {
        return (EnumSetting<T>)super.onAction(() -> {
            onAction.run();
            this.asObject = (T)super.getValue();
        });
    }
}
