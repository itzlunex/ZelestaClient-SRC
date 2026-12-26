package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Corners(CornerShape topLeft, CornerShape topRight, CornerShape bottomRight, CornerShape bottomLeft) {
    public static final Corners NONE = getAll(CornerShape.NONE);

    public static Corners round(float var0) {
        return getAll(CornerShape.round(var0));
    }

    public static Corners getAll(CornerShape var0) {
        return new Corners(var0, var0, var0, var0);
    }

    public Corners scaled(float var1) {
        return new Corners(this.topLeft.scaled(var1), this.topRight.scaled(var1), this.bottomRight.scaled(var1), this.bottomLeft.scaled(var1));
    }

    public void writeShapes(float[] var1, int var2) {
        var1[var2] = this.topLeft.shapeArabic();
        var1[var2 + 1] = this.topRight.shapeArabic();
        var1[var2 + 2] = this.bottomRight.shapeArabic();
        var1[var2 + 3] = this.bottomLeft.shapeArabic();
    }

    public static Corners themed(float var0) {
        return getAll(new CornerShape(var0 * Paint.cornerScale, Paint.cornerShape));
    }

    public void writeRadii(float[] var1, int var2) {
        var1[var2] = this.topLeft.radius();
        var1[var2 + 1] = this.topRight.radius();
        var1[var2 + 2] = this.bottomRight.radius();
        var1[var2 + 3] = this.bottomLeft.radius();
    }
}
