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

    private static void applyInspect(MatrixStack matrices, int var1, float weaponInspectProgress) {
        float weaponInspectProgress2 = MathHelper.clamp(weaponInspectProgress, 0.0F, 1.0F);
        float f1 = smoothStep(0.0F, 0.16F, weaponInspectProgress2);
        float f2 = 1.0F - smoothStep(0.86F, 1.0F, weaponInspectProgress2);
        float f3 = f1 * f2;
        if (!(f3 <= 1.0E-4F)) {
            float f4 = smoothStep(0.07F, 0.24F, weaponInspectProgress2) * (1.0F - smoothStep(0.37F, 0.51F, weaponInspectProgress2));
            float f5 = smoothStep(0.39F, 0.57F, weaponInspectProgress2) * (1.0F - smoothStep(0.77F, 0.94F, weaponInspectProgress2));
            matrices.translate(-0.22F * (float)var1 * f3, 0.075F * f3, -0.19F * f3);
            float f6 = 0.56F * (float)var1;
            float f7 = -0.52F;
            float f8 = -0.72F;
            matrices.translate(f6, f7, f8);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)(-var1) * (15.0F * f3 + 10.0F * f4 - 8.0F * f5)));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * (11.0F * f3 + 57.0F * f4 - 64.0F * f5)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0F * f3 + 7.0F * (f4 + f5)));
            matrices.translate(-f6, -f7, -f8);
        }
    }

    public static void applyGrip(MatrixStack matrices, int var1, float gripExtend, float gripSlide, float gripOut, float gripForward, float gripTilt, float gripTurn, float gripRoll, float itemScale) {
        if (gripExtend != 0.0F) {
            matrices.translate(0.32F * (float)var1 * gripExtend, 0.0F, -0.95F * gripExtend);
        }

        if (gripSlide != 0.0F || gripOut != 0.0F || gripForward != 0.0F) {
            matrices.translate(gripOut * (float)var1, gripSlide, -gripForward);
        }

        if (gripTilt != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(gripTilt));
        }

        if (gripTurn != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(gripTurn * (float)var1));
        }

        if (gripRoll != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(gripRoll * (float)var1));
        }

        if (Math.abs(itemScale - 1.0F) > 1.0E-4F) {
            matrices.scale(itemScale, itemScale, itemScale);
        }
    }

    private static float quickPulse(float var0) {
        float clamped = MathHelper.clamp(var0 / 0.16F, 0.0F, 1.0F);
        return MathHelper.sin((double)(clamped * (float) Math.PI));
    }

    public static float smoothStep(float edgeStart, float edgeEnd, float weaponInspectProgress) {
        float clamped = MathHelper.clamp((weaponInspectProgress - edgeStart) / (edgeEnd - edgeStart), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float inspectCurve(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        if (clamped < 0.07F) {
            return 0.0F;
        } else if (clamped < 0.25F) {
            float f3 = (clamped - 0.07F) / 0.18F;
            float f2 = 1.0F - f3;
            return 1.0F - f2 * f2 * f2 * f2;
        } else if (clamped < 0.43F) {
            return 1.0F;
        } else {
            float clamped2 = MathHelper.clamp((clamped - 0.43F) / 0.5F, 0.0F, 1.0F);
            clamped2 = clamped2 * clamped2 * (3.0F - 2.0F * clamped2);
            return 1.0F - clamped2;
        }
    }

    private SwingTransforms() {
    }

    public static void applyKarambitItemSpin(MatrixStack matrices, int var1, float weaponInspectProgress) {
        float weaponInspectProgress2 = MathHelper.clamp(weaponInspectProgress, 0.0F, 1.0F);
        float f1 = smoothStep(0.08F, 0.78F, weaponInspectProgress2);
        float sin = MathHelper.sin((double)(f1 * (float) Math.PI));
        matrices.translate(0.018F * (float)var1 * sin, 0.035F * sin, -0.025F * sin);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-360.0F * (float)var1 * f1));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * 20.0F * sin));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8.0F * sin));
    }

    public static void applyPouchHandSwing(MatrixStack matrices, int var1, float var2, boolean var3, boolean var4, float strength, float var6) {
        if (!(var2 <= 0.0F) && !(var2 >= 1.0F)) {
            float f = (float)var1 * 0.545234F;
            float f1 = -0.276085F - var6 * 0.3F;
            float f2 = -0.803617F;
            matrices.translate(f, f1, f2);
            applyPouchSwing(matrices, var1, var2, var3, var4, strength);
            matrices.translate(-f, -f1, -f2);
        }
    }

    public static void applyPouchSwing(MatrixStack matrices, int var1, float var2, boolean var3, boolean var4, float strength) {
        float weaponInspectProgress = MathHelper.clamp(var2, 0.0F, 1.0F);
        if (!(weaponInspectProgress <= 0.0F) && !(weaponInspectProgress >= 1.0F)) {
            float f1 = MathHelper.clamp(strength, 0.55F, 1.55F) * (var3 ? 1.0F : 0.65F);
            float f2 = var4 ? -1.0F : 1.0F;
            float f3 = smoothStep(0.0F, 0.3F, weaponInspectProgress) * (1.0F - smoothStep(0.48F, 1.0F, weaponInspectProgress));
            float f4 = smoothStep(0.04F, 0.36F, weaponInspectProgress) * (1.0F - smoothStep(0.5F, 1.0F, weaponInspectProgress));
            matrices.translate((float)(-var1) * 0.1F * f3 * f1, -0.035F * f3 * f1, -0.055F * f4 * f1);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)(-var1) * f2 * 72.0F * f3 * f1));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * f2 * 12.0F * f4 * f1));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0F * f4 * f1));
        }
    }

    public static void applyWeaponInspect(MatrixStack matrices, int var1, float weaponInspectProgress, int var3) {
        if (var3 != 1) {
            applyInspect(matrices, var1, weaponInspectProgress);
        }
    }

    public static boolean heldAlongTheFist(ItemStack mainHandStack) {
        return mainHandStack != null && !mainHandStack.isEmpty()
            ? mainHandStack.isIn(ItemTags.SWORDS)
                || mainHandStack.isIn(ItemTags.AXES)
                || mainHandStack.isIn(ItemTags.PICKAXES)
                || mainHandStack.isIn(ItemTags.SHOVELS)
                || mainHandStack.isIn(ItemTags.HOES)
                || mainHandStack.isOf(Items.MACE)
                || mainHandStack.isOf(Items.TRIDENT)
                || mainHandStack.isOf(Items.FISHING_ROD)
                || mainHandStack.isOf(Items.CARROT_ON_A_STICK)
                || mainHandStack.isOf(Items.WARPED_FUNGUS_ON_A_STICK)
                || mainHandStack.isOf(Items.STICK)
                || mainHandStack.isOf(Items.BLAZE_ROD)
                || mainHandStack.isOf(Items.BREEZE_ROD)
                || mainHandStack.isOf(Items.BONE)
                || mainHandStack.isOf(Items.DEBUG_STICK)
            : false;
    }

    public static void applyThrust(MatrixStack matrices, ItemStack mainHandStack, Arm arm, float var3, float thrustReach, float thrustAngle, float thrustCenter) {
        if (!(var3 <= 0.0F) && isRapierWeapon(mainHandStack)) {
            float f = inspectCurve(var3);
            float f1 = quickPulse(var3);
            int i = arm == Arm.RIGHT ? 1 : -1;
            float thrustReach2 = MathHelper.clamp(thrustReach, 0.78F, 1.25F);
            float thrustCenter2 = MathHelper.clamp(thrustCenter, 0.44F, 0.7F);
            float thrustAngle2 = MathHelper.clamp(thrustAngle, 28.0F, 48.0F);
            matrices.translate((0.018F * f1 - thrustCenter2 * f) * (float)i, -0.05F * f - 0.01F * f1, -thrustReach2 * f + 0.045F * f1);
            matrices.translate(0.3F * (float)i, -0.4F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(3.0F * f1 - thrustAngle2 * f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((4.0F * f1 - 10.0F * f) * (float)i));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((6.0F * f1 - 8.0F * f) * (float)i));
            matrices.translate(-0.3F * (float)i, 0.4F, -0.0F);
        }
    }

    public static boolean isRapierWeapon(ItemStack stackInHand) {
        return stackInHand != null && !stackInHand.isEmpty() && (stackInHand.isIn(ItemTags.SWORDS) || stackInHand.isOf(Items.TRIDENT));
    }

    public static float easeInOutBack(float sin) {
        float f = 1.70158F;
        float f1 = f * 1.525F;
        return sin < 0.5F
            ? (float)(Math.pow((double)(2.0F * sin), 2.0) * (double)((f1 + 1.0F) * 2.0F * sin - f1) / 2.0)
            : (float)((Math.pow((double)(2.0F * sin - 2.0F), 2.0) * (double)((f1 + 1.0F) * (sin * 2.0F - 2.0F) + f1) + 2.0) / 2.0);
    }
}
