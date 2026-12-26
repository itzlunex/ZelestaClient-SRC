package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.topka.features.module.api.Module;

@Environment(EnvType.CLIENT)
public class ImageModeSetting extends MultiModeSetting {
    private final Identifier[] identifiers;
    private final float[] floatValues;
    private final int columns;

    public ImageModeSetting(Module parent, String name, int columns, BooleanSetting... booleanSettings) {
        this(parent, name, columns, null, null, booleanSettings);
    }

    public ImageModeSetting(Module parent, String name, int columns, Identifier[] identifiers, float[] var5, BooleanSetting... booleanSettings) {
        super(parent, name, booleanSettings);
        this.identifiers = identifiers;
        this.floatValues = var5;
        this.columns = columns;
    }

    public Identifier image(int var1) {
        return this.identifiers != null && var1 >= 0 && var1 < this.identifiers.length ? this.identifiers[var1] : null;
    }

    public int columns() {
        return this.columns;
    }

    public ImageModeSetting setVisible(Supplier<Boolean> visible) {
        return (ImageModeSetting)super.setVisible(visible);
    }

    public float aspect(int var1) {
        return this.floatValues != null && var1 >= 0 && var1 < this.floatValues.length ? this.floatValues[var1] : 1.0F;
    }
}
