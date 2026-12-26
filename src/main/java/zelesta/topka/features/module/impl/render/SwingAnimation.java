package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.SwingAnimationType;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.SwingDurationEvent;

@ModuleInfo(
    name = "Swing Animation",
    category = Category.RENDER,
    desc = "First-person swings for weapons and tools"
)
@Environment(EnvType.CLIENT)
public class SwingAnimation extends Module {
    private final ModeSetting mode = new ModeSetting(
        this, "Mode", "Swipe", "Default", "Bonk", "Rubber", "Akrien", "Flip", "Snap", "Hook", "Tap", "Inject", "Slap"
    );
    private final NumberSetting speed = new NumberSetting(this, "Speed", 0.5F, 0.2F, 2.0F, 0.1F);

    public static SwingAnimation get() {
        return Modules.get(SwingAnimation.class);
    }

    private static void rotateX(MatrixStack matrices, float var1) {
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1));
    }

    private static float easeOutElastic(float var0) {
        return !(var0 <= 0.0F) && !(var0 >= 1.0F)
            ? (float)(Math.pow(2.0, -10.0 * (double)var0) * Math.sin(((double)var0 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) * 0.5 + 1.0)
            : MathHelper.clamp(var0, 0.0F, 1.0F);
    }

    private static void swingAkrien(MatrixStack matrices, int var1, float var2, float sin) {
        if (!(var2 <= 0.0F)) {
            matrices.translate(0.0F, 0.02F, 0.02F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * 45.0F));
            rotateX(matrices, -85.0F * sin);
            matrices.translate((float)var1 * -0.1F, 0.28F, 0.2F);
            rotateX(matrices, -85.0F);
        }
    }

    private static float easeOutBack(float var0) {
        float f = var0 - 1.0F;
        return 1.0F + 2.70158F * f * f * f + 1.70158F * f * f;
    }

    private static void swingDefault(MatrixStack matrices, int var1, float var2, float sin) {
        float sin2 = MathHelper.sin((double)(var2 * var2 * (float) Math.PI));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * (45.0F - 20.0F * sin2)));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var1 * -20.0F * sin));
        rotateX(matrices, -80.0F * sin);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * -45.0F));
    }

    private static void swingHook(MatrixStack matrices, int var1, float var2, float var3) {
        rotateX(matrices, 50.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * var2));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var1 * var3));
    }

    public boolean replacesSwing(AbstractClientPlayerEntity player, Hand preferredHand, ItemStack stackInHand) {
        return this.isEnabled()
            && preferredHand == Hand.MAIN_HAND
            && stackInHand.contains(DataComponentTypes.WEAPON)
            && stackInHand.getSwingAnimation().type() == SwingAnimationType.WHACK
            && !player.isUsingSpyglass()
            && !player.isUsingRiptide()
            && (!player.isUsingItem() || player.getActiveHand() != preferredHand);
    }

    @Subscribe
    public void onSwingDuration(SwingDurationEvent swingDurationEvent) {
        if (mc.player != null && mc.world != null) {
            Hand preferredHand = mc.player.preferredHand;
            if (preferredHand != null && this.replacesSwing(mc.player, preferredHand, mc.player.getStackInHand(preferredHand))) {
                swingDurationEvent.setAnimation(1.0F / this.speed.getValue());
                swingDurationEvent.cancel();
            }
        }
    }

    public void applyPose(MatrixStack matrices, Arm arm, float var3, float var4) {
        int i = arm == Arm.RIGHT ? 1 : -1;
        float sin = MathHelper.sin((double)(MathHelper.sqrt(var3) * (float) Math.PI));
        matrices.translate(0.0F, var4 * 0.6F, 0.0F);
        String mode = this.mode.getValue();
        switch (mode) {
            case "Default":
                swingDefault(matrices, i, var3, sin);
                break;
            case "Bonk":
                rotateX(matrices, -90.0F * easeOutElastic(var3));
                break;
            case "Rubber":
                rotateX(matrices, -360.0F * easeOutElastic(var3));
                break;
            case "Flip":
                rotateX(matrices, -360.0F * MathHelper.sin((double)(var3 * (float) (Math.PI / 2))));
                break;
            case "Snap":
                rotateX(matrices, -360.0F * easeOutBack(var3));
                break;
            case "Akrien":
                swingAkrien(matrices, i, var3, sin);
                break;
            case "Hook":
                swingHook(matrices, i, -60.0F + 30.0F * sin, 110.0F);
                break;
            case "Tap":
                swingHook(matrices, i, -60.0F, 110.0F + 20.0F * sin);
                break;
            case "Inject":
                matrices.translate(0.0F, 0.0F, -sin / 4.0F);
                rotateX(matrices, -120.0F);
                break;
            case "Slap":
                rotateX(matrices, -60.0F * MathHelper.sin((double)(var3 * 3.0F)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)i * -60.0F * sin));
                break;
            default:
                swingHook(matrices, i, -50.0F - 60.0F * sin, 110.0F);
        }
    }
}
