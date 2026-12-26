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

    private static void priv_ujq(MatrixStack var0, float var1) {
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1));
    }

    private static float priv_fjq(float var0) {
        return !(var0 <= 0.0F) && !(var0 >= 1.0F)
            ? (float)(Math.pow(2.0, -10.0 * (double)var0) * Math.sin(((double)var0 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) * 0.5 + 1.0)
            : MathHelper.clamp(var0, 0.0F, 1.0F);
    }

    private static void priv_gjq(MatrixStack var0, int var1, float var2, float var3) {
        if (!(var2 <= 0.0F)) {
            var0.translate(0.0F, 0.02F, 0.02F);
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * 45.0F));
            priv_ujq(var0, -85.0F * var3);
            var0.translate((float)var1 * -0.1F, 0.28F, 0.2F);
            priv_ujq(var0, -85.0F);
        }
    }

    private static float priv_pjq(float var0) {
        float f = var0 - 1.0F;
        return 1.0F + 2.70158F * f * f * f + 1.70158F * f * f;
    }

    private static void priv_ojq(MatrixStack var0, int var1, float var2, float var3) {
        float f = MathHelper.sin((double)(var2 * var2 * (float) Math.PI));
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * (45.0F - 20.0F * f)));
        var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var1 * -20.0F * var3));
        priv_ujq(var0, -80.0F * var3);
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * -45.0F));
    }

    private static void priv_vjq(MatrixStack var0, int var1, float var2, float var3) {
        priv_ujq(var0, 50.0F);
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var1 * var2));
        var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var1 * var3));
    }

    public boolean replacesSwing(AbstractClientPlayerEntity var1, Hand var2, ItemStack var3) {
        return this.isEnabled()
            && var2 == Hand.MAIN_HAND
            && var3.contains(DataComponentTypes.WEAPON)
            && var3.getSwingAnimation().type() == SwingAnimationType.WHACK
            && !var1.isUsingSpyglass()
            && !var1.isUsingRiptide()
            && (!var1.isUsingItem() || var1.getActiveHand() != var2);
    }

    @Subscribe
    public void onSwingDuration(SwingDurationEvent var1) {
        if (mc.player != null && mc.world != null) {
            Hand hand = mc.player.preferredHand;
            if (hand != null && this.replacesSwing(mc.player, hand, mc.player.getStackInHand(hand))) {
                var1.setAnimation(1.0F / this.speed.getValue());
                var1.cancel();
            }
        }
    }

    public void applyPose(MatrixStack var1, Arm var2, float var3, float var4) {
        int i = var2 == Arm.RIGHT ? 1 : -1;
        float f = MathHelper.sin((double)(MathHelper.sqrt(var3) * (float) Math.PI));
        var1.translate(0.0F, var4 * 0.6F, 0.0F);
        String s = this.mode.getValue();
        switch (s) {
            case "Default":
                priv_ojq(var1, i, var3, f);
                break;
            case "Bonk":
                priv_ujq(var1, -90.0F * priv_fjq(var3));
                break;
            case "Rubber":
                priv_ujq(var1, -360.0F * priv_fjq(var3));
                break;
            case "Flip":
                priv_ujq(var1, -360.0F * MathHelper.sin((double)(var3 * (float) (Math.PI / 2))));
                break;
            case "Snap":
                priv_ujq(var1, -360.0F * priv_pjq(var3));
                break;
            case "Akrien":
                priv_gjq(var1, i, var3, f);
                break;
            case "Hook":
                priv_vjq(var1, i, -60.0F + 30.0F * f, 110.0F);
                break;
            case "Tap":
                priv_vjq(var1, i, -60.0F, 110.0F + 20.0F * f);
                break;
            case "Inject":
                var1.translate(0.0F, 0.0F, -f / 4.0F);
                priv_ujq(var1, -120.0F);
                break;
            case "Slap":
                priv_ujq(var1, -60.0F * MathHelper.sin((double)(var3 * 3.0F)));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)i * -60.0F * f));
                break;
            default:
                priv_vjq(var1, i, -50.0F - 60.0F * f, 110.0F);
        }
    }
}
