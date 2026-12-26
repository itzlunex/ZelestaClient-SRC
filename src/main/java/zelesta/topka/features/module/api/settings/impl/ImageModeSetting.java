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

    public ImageModeSetting(Module var1, String var2, int var3, BooleanSetting... var4) {
        this(var1, var2, var3, null, null, var4);
    }

    public ImageModeSetting(Module var1, String var2, int var3, Identifier[] var4, float[] var5, BooleanSetting... var6) {
        super(var1, var2, var6);
        this.identifiers = var4;
        this.floatValues = var5;
        this.columns = var3;
    }

    public Identifier image(int var1) {
        return this.identifiers != null && var1 >= 0 && var1 < this.identifiers.length ? this.identifiers[var1] : null;
    }

    public int columns() {
        return this.columns;
    }

    public ImageModeSetting setVisible(Supplier<Boolean> var1) {
        return (ImageModeSetting)super.setVisible(var1);
    }

    public float aspect(int var1) {
        return this.floatValues != null && var1 >= 0 && var1 < this.floatValues.length ? this.floatValues[var1] : 1.0F;
    }
}
