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

    private final float fx;
    private final float fy;

    private HudAnchor(float fx, float fy) {
        this.fx = fx;
        this.fy = fy;
    }

    public static HudAnchor nearest(float var0, float var1, float width, float scaledHeight) {
        int i = var0 < width / 3.0F ? 0 : (var0 > width * 2.0F / 3.0F ? 2 : 1);
        int j = var1 < scaledHeight / 3.0F ? 0 : (var1 > scaledHeight * 2.0F / 3.0F ? 2 : 1);
        return values()[j * 3 + i];
    }

    public float fy() {
        return this.fy;
    }

    public float fx() {
        return this.fx;
    }
}
