package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public final class SwingTransforms {
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = -0.4F;
    private static final float FLOAT_VALUE_3 = 0.0F;

    private static void priv_ssa(MatrixStack var0, int var1, float var2) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        float f1 = smoothStep(0.0F, 0.16F, f);
        float f2 = 1.0F - smoothStep(0.86F, 1.0F, f);
        float f3 = f1 * f2;
        if (!(f3 <= 1.0E-4F)) {
            float f4 = smoothStep(0.07F, 0.24F, f) * (1.0F - smoothStep(0.37F, 0.51F, f));
            float f5 = smoothStep(0.39F, 0.57F, f) * (1.0F - smoothStep(0.77F, 0.94F, f));
            var0.translate(-0.22F * (float)var1 * f3, 0.075F * f3, -0.19F * f3);
            float f6 = 0.56F * (float)var1;
            float f7 = -0.52F;
            float f8 = -0.72F;
            var0.translate(f6, f7, f8);
            var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)(-var1) * (15.0F * f3 + 10.0F * f4 - 8.0F * f5)));
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * (11.0F * f3 + 57.0F * f4 - 64.0F * f5)));
            var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0F * f3 + 7.0F * (f4 + f5)));
            var0.translate(-f6, -f7, -f8);
        }
    }

    public static void applyGrip(MatrixStack var0, int var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        if (var2 != 0.0F) {
            var0.translate(0.32F * (float)var1 * var2, 0.0F, -0.95F * var2);
        }

        if (var3 != 0.0F || var4 != 0.0F || var5 != 0.0F) {
            var0.translate(var4 * (float)var1, var3, -var5);
        }

        if (var6 != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var6));
        }

        if (var7 != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var7 * (float)var1));
        }

        if (var8 != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var8 * (float)var1));
        }

        if (Math.abs(var9 - 1.0F) > 1.0E-4F) {
            var0.scale(var9, var9, var9);
        }
    }

    private static float priv_esa(float var0) {
        float f = MathHelper.clamp(var0 / 0.16F, 0.0F, 1.0F);
        return MathHelper.sin((double)(f * (float) Math.PI));
    }

    public static float smoothStep(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static float priv_xsa(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        if (f < 0.07F) {
            return 0.0F;
        } else if (f < 0.25F) {
            float f3 = (f - 0.07F) / 0.18F;
            float f2 = 1.0F - f3;
            return 1.0F - f2 * f2 * f2 * f2;
        } else if (f < 0.43F) {
            return 1.0F;
        } else {
            float f1 = MathHelper.clamp((f - 0.43F) / 0.5F, 0.0F, 1.0F);
            f1 = f1 * f1 * (3.0F - 2.0F * f1);
            return 1.0F - f1;
        }
    }

    private SwingTransforms() {
    }

    public static void applyKarambitItemSpin(MatrixStack var0, int var1, float var2) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        float f1 = smoothStep(0.08F, 0.78F, f);
        float f2 = MathHelper.sin((double)(f1 * (float) Math.PI));
        var0.translate(0.018F * (float)var1 * f2, 0.035F * f2, -0.025F * f2);
        var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-360.0F * (float)var1 * f1));
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * 20.0F * f2));
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8.0F * f2));
    }

    public static void applyPouchHandSwing(MatrixStack var0, int var1, float var2, boolean var3, boolean var4, float var5, float var6) {
        if (!(var2 <= 0.0F) && !(var2 >= 1.0F)) {
            float f = (float)var1 * 0.545234F;
            float f1 = -0.276085F - var6 * 0.3F;
            float f2 = -0.803617F;
            var0.translate(f, f1, f2);
            applyPouchSwing(var0, var1, var2, var3, var4, var5);
            var0.translate(-f, -f1, -f2);
        }
    }

    public static void applyPouchSwing(MatrixStack var0, int var1, float var2, boolean var3, boolean var4, float var5) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        if (!(f <= 0.0F) && !(f >= 1.0F)) {
            float f1 = MathHelper.clamp(var5, 0.55F, 1.55F) * (var3 ? 1.0F : 0.65F);
            float f2 = var4 ? -1.0F : 1.0F;
            float f3 = smoothStep(0.0F, 0.3F, f) * (1.0F - smoothStep(0.48F, 1.0F, f));
            float f4 = smoothStep(0.04F, 0.36F, f) * (1.0F - smoothStep(0.5F, 1.0F, f));
            var0.translate((float)(-var1) * 0.1F * f3 * f1, -0.035F * f3 * f1, -0.055F * f4 * f1);
            var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)(-var1) * f2 * 72.0F * f3 * f1));
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * f2 * 12.0F * f4 * f1));
            var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0F * f4 * f1));
        }
    }

    public static void applyWeaponInspect(MatrixStack var0, int var1, float var2, int var3) {
        if (var3 != 1) {
            priv_ssa(var0, var1, var2);
        }
    }

    public static boolean heldAlongTheFist(ItemStack var0) {
        return var0 != null && !var0.isEmpty()
            ? var0.isIn(ItemTags.SWORDS)
                || var0.isIn(ItemTags.AXES)
                || var0.isIn(ItemTags.PICKAXES)
                || var0.isIn(ItemTags.SHOVELS)
                || var0.isIn(ItemTags.HOES)
                || var0.isOf(Items.MACE)
                || var0.isOf(Items.TRIDENT)
                || var0.isOf(Items.FISHING_ROD)
                || var0.isOf(Items.CARROT_ON_A_STICK)
                || var0.isOf(Items.WARPED_FUNGUS_ON_A_STICK)
                || var0.isOf(Items.STICK)
                || var0.isOf(Items.BLAZE_ROD)
                || var0.isOf(Items.BREEZE_ROD)
                || var0.isOf(Items.BONE)
                || var0.isOf(Items.DEBUG_STICK)
            : false;
    }

    public static void applyThrust(MatrixStack var0, ItemStack var1, Arm var2, float var3, float var4, float var5, float var6) {
        if (!(var3 <= 0.0F) && isRapierWeapon(var1)) {
            float f = priv_xsa(var3);
            float f1 = priv_esa(var3);
            int i = var2 == Arm.RIGHT ? 1 : -1;
            float f2 = MathHelper.clamp(var4, 0.78F, 1.25F);
            float f3 = MathHelper.clamp(var6, 0.44F, 0.7F);
            float f4 = MathHelper.clamp(var5, 28.0F, 48.0F);
            var0.translate((0.018F * f1 - f3 * f) * (float)i, -0.05F * f - 0.01F * f1, -f2 * f + 0.045F * f1);
            var0.translate(0.3F * (float)i, -0.4F, 0.0F);
            var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(3.0F * f1 - f4 * f));
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((4.0F * f1 - 10.0F * f) * (float)i));
            var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((6.0F * f1 - 8.0F * f) * (float)i));
            var0.translate(-0.3F * (float)i, 0.4F, -0.0F);
        }
    }

    public static boolean isRapierWeapon(ItemStack var0) {
        return var0 != null && !var0.isEmpty() && (var0.isIn(ItemTags.SWORDS) || var0.isOf(Items.TRIDENT));
    }

    public static float easeInOutBack(float var0) {
        float f = 1.70158F;
        float f1 = f * 1.525F;
        return var0 < 0.5F
            ? (float)(Math.pow((double)(2.0F * var0), 2.0) * (double)((f1 + 1.0F) * 2.0F * var0 - f1) / 2.0)
            : (float)((Math.pow((double)(2.0F * var0 - 2.0F), 2.0) * (double)((f1 + 1.0F) * (var0 * 2.0F - 2.0F) + f1) + 2.0) / 2.0);
    }
}
