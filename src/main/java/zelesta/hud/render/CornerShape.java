package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record CornerShape(float radius, float shapeArabic) {
    public static final float BEVEL = 1.0F;
    public static final float ROUND = 2.0F;
    public static final float SQUIRCLE = 4.0F;
    public static final float SHARP = 64.0F;
    public static final float SCOOP = -1.0F;
    public static final CornerShape NONE = new CornerShape(0.0F, 2.0F);

    public static CornerShape round(float radius) {
        return new CornerShape(radius, 2.0F);
    }

    public static CornerShape scoop(float radius) {
        return new CornerShape(radius, -1.0F);
    }

    public static CornerShape bevel(float radius) {
        return new CornerShape(radius, 1.0F);
    }

    public static CornerShape squircle(float radius) {
        return new CornerShape(radius, 4.0F);
    }

    public CornerShape scaled(float var1) {
        return new CornerShape(this.radius * var1, this.shapeArabic);
    }
}
