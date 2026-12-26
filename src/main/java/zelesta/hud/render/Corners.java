package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Corners(CornerShape topLeft, CornerShape topRight, CornerShape bottomRight, CornerShape bottomLeft) {
    public static final Corners NONE = getAll(CornerShape.NONE);

    public static Corners round(float halfHeight) {
        return getAll(CornerShape.round(halfHeight));
    }

    public static Corners getAll(CornerShape cornerShape) {
        return new Corners(cornerShape, cornerShape, cornerShape, cornerShape);
    }

    public Corners scaled(float var1) {
        return new Corners(this.topLeft.scaled(var1), this.topRight.scaled(var1), this.bottomRight.scaled(var1), this.bottomLeft.scaled(var1));
    }

    public void writeShapes(float[] lab, int var2) {
        lab[var2] = this.topLeft.shapeArabic();
        lab[var2 + 1] = this.topRight.shapeArabic();
        lab[var2 + 2] = this.bottomRight.shapeArabic();
        lab[var2 + 3] = this.bottomLeft.shapeArabic();
    }

    public static Corners themed(float boxR) {
        return getAll(new CornerShape(boxR * Paint.cornerScale, Paint.cornerShape));
    }

    public void writeRadii(float[] var1, int var2) {
        var1[var2] = this.topLeft.radius();
        var1[var2 + 1] = this.topRight.radius();
        var1[var2 + 2] = this.bottomRight.radius();
        var1[var2 + 3] = this.bottomLeft.radius();
    }
}
