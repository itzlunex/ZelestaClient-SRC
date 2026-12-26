package zelesta.hud.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum HudAnchor {
    TOP_LEFT(0.0F, 0.0F),
    TOP(0.5F, 0.0F),
    TOP_RIGHT(1.0F, 0.0F),
    DIAGONAL(0.0F, 0.5F),
    CENTER(0.5F, 0.5F),
    RIGHT(1.0F, 0.5F),
    BOTTOM_LEFT(0.0F, 1.0F),
    BOTTOM(0.5F, 1.0F),
    BOTTOM_RIGHT(1.0F, 1.0F);

    private final float floatValue;
    private final float floatValue2;

    private HudAnchor(float var3, float var4) {
        this.floatValue = var3;
        this.floatValue2 = var4;
    }

    public static HudAnchor nearest(float var0, float var1, float var2, float var3) {
        int i = var0 < var2 / 3.0F ? 0 : (var0 > var2 * 2.0F / 3.0F ? 2 : 1);
        int j = var1 < var3 / 3.0F ? 0 : (var1 > var3 * 2.0F / 3.0F ? 2 : 1);
        return values()[j * 3 + i];
    }

    public float fy() {
        return this.floatValue2;
    }

    public float fx() {
        return this.floatValue;
    }
}
