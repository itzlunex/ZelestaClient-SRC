package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.HeaderSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.utils.render.ItemPose;
import zelesta.topka.other.utils.render.PoseTransform;
import zelesta.topka.other.utils.render.SwingTransforms;
import zelesta.topka.other.utils.render.Unnamed_Ddy;

@ModuleInfo(
    name = "Hold My Items",
    category = Category.RENDER,
    desc = "3D held item hands"
)
@Environment(EnvType.CLIENT)
public class HoldMyItems extends Module implements ItemPose {
    public final ModeSetting hmiMode = new ModeSetting(this, "Mode", "HMI", "Classic", "Sharp", "Pouch");
    public final NumberSetting smoothness = new NumberSetting(this, "Animation smoothness", 1.0F, 0.35F, 2.5F, 0.05F);
    public final NumberSetting strength = new NumberSetting(this, "Pouch swing strength", 1.0F, 0.55F, 1.55F, 0.05F).setVisible(() -> this.hmiMode.is("Pouch"));
    public final BooleanSetting alternate = new BooleanSetting(this, "Alternate swings", true);
    public final HeaderSetting poseHeader = new HeaderSetting(this, "View model");
    public final NumberSetting rightX = new NumberSetting(this, "Right X", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting rightY = new NumberSetting(this, "Right Y", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting rightZ = new NumberSetting(this, "Right Z", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting rightSize = new NumberSetting(this, "Right hand size", 1.0F, 0.4F, 2.0F, 0.05F);
    public final NumberSetting leftX = new NumberSetting(this, "Left X", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting leftY = new NumberSetting(this, "Left Y", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting leftZ = new NumberSetting(this, "Left Z", 0.0F, -1.5F, 1.5F, 0.01F);
    public final NumberSetting leftSize = new NumberSetting(this, "Left hand size", 1.0F, 0.4F, 2.0F, 0.05F);
    public final HeaderSetting gripHeader = new HeaderSetting(this, "Grip");
    public final NumberSetting gripSlide = new NumberSetting(this, "Grip slide", 0.0F, -0.2F, 0.4F, 0.01F);
    public final NumberSetting gripForward = new NumberSetting(this, "Grip forward", 0.0F, -0.2F, 0.5F, 0.01F);
    public final NumberSetting gripOut = new NumberSetting(this, "Grip out", 0.0F, -0.25F, 0.25F, 0.01F);
    public final NumberSetting gripExtend = new NumberSetting(this, "Grip extend", 0.0F, -0.3F, 1.2F, 0.02F);
    public final NumberSetting gripRoll = new NumberSetting(this, "Grip roll", 0.0F, -180.0F, 180.0F, 5.0F);
    public final NumberSetting gripTilt = new NumberSetting(this, "Grip tilt", 0.0F, -90.0F, 90.0F, 5.0F);
    public final NumberSetting gripTurn = new NumberSetting(this, "Grip turn", 0.0F, -90.0F, 90.0F, 5.0F);
    public final NumberSetting itemScale = new NumberSetting(this, "Item scale", 1.0F, 0.4F, 1.5F, 0.05F);
    public final HeaderSetting thrustHeader = new HeaderSetting(this, "Rapier thrust");
    public final BooleanSetting thrustEnabled = new BooleanSetting(this, "Rapier (every 3rd)", true);
    public final NumberSetting thrustReach = new NumberSetting(this, "Thrust reach", 0.9F, 0.78F, 1.25F, 0.01F).setVisible(this.thrustEnabled::getValue);
    public final NumberSetting thrustAngle = new NumberSetting(this, "Thrust angle", 38.0F, 28.0F, 48.0F, 1.0F).setVisible(this.thrustEnabled::getValue);
    public final NumberSetting thrustCenter = new NumberSetting(this, "Thrust centering", 0.52F, 0.44F, 0.7F, 0.01F).setVisible(this.thrustEnabled::getValue);
    public final HeaderSetting inspectHeader = new HeaderSetting(this, "Weapon inspect");
    public final BindSetting weaponInspectKey = new BindSetting(this, "Inspect key", 86);
    public final NumberSetting weaponInspectTime = new NumberSetting(this, "Inspect time", 1.35F, 0.75F, 2.5F, 0.05F);
    public final ModeSetting weaponInspectStyle = new ModeSetting(this, "Inspect style", "Alternating", "Both sides", "360 spin");
    private static final float FLOAT_VALUE_82 = 0.56F;
    private static final float FLOAT_VALUE_83 = -0.52F;
    private static final float FLOAT_VALUE_84 = -0.72F;
    private final Unnamed_Ddy unnamedDdy = new Unnamed_Ddy(8);
    public final PoseTransform motion = new PoseTransform();
    private long lastTime36;
    private int intValue113 = -1;
    private int intValue114;
    private boolean flag132;
    private float floatValue30;

    @Override
    public void resetPose(Arm arm) {
        boolean flagx = arm == Arm.RIGHT;
        (flagx ? this.rightX : this.leftX).set(0.0F);
        (flagx ? this.rightY : this.leftY).set(0.0F);
        (flagx ? this.rightZ : this.leftZ).set(0.0F);
        (flagx ? this.rightSize : this.leftSize).set(1.0F);
    }

    @Override
    public Module poseModule() {
        return this;
    }

    @Override
    public NumberSetting poseScale(Arm arm) {
        return arm == Arm.RIGHT ? this.rightSize : this.leftSize;
    }

    @Override
    public NumberSetting poseX(Arm arm) {
        return arm == Arm.RIGHT ? this.rightX : this.leftX;
    }

    @Override
    public NumberSetting poseY(Arm arm) {
        return arm == Arm.RIGHT ? this.rightY : this.leftY;
    }

    public void applyGrip(MatrixStack matrices, Arm arm, ItemStack mainHandStack, Hand preferredHand) {
        if (this.isEnabled()
            && SwingTransforms.heldAlongTheFist(mainHandStack)
            && mc.player != null
            && !mc.player.isUsingSpyglass()
            && (!mc.player.isUsingItem() || mc.player.getActiveHand() != preferredHand)) {
            SwingTransforms.applyGrip(
                matrices,
                arm == Arm.RIGHT ? 1 : -1,
                this.gripExtend.getValue(),
                this.gripSlide.getValue(),
                this.gripOut.getValue(),
                this.gripForward.getValue(),
                this.gripTilt.getValue(),
                this.gripTurn.getValue(),
                this.gripRoll.getValue(),
                this.itemScale.getValue()
            );
        }
    }

    public static HoldMyItems get() {
        return Modules.get(HoldMyItems.class);
    }

    public void beginWeaponInspect() {
        if (mc.player != null && !mc.player.isUsingItem() && !mc.player.isUsingSpyglass()) {
            ItemStack mainHandStack = mc.player.getMainHandStack();
            if (SwingTransforms.heldAlongTheFist(mainHandStack)) {
                if (this.weaponInspectStyle.is("360 spin")) {
                    this.intValue113 = 1;
                } else if (this.weaponInspectStyle.is("Both sides")) {
                    this.intValue113 = 0;
                } else {
                    this.intValue113 = this.intValue113 == 1 ? 0 : 1;
                }

                this.lastTime36 = System.nanoTime();
            }
        }
    }

    public void trackMainHandSwing(float var1) {
        boolean flagx = var1 > 0.0F && (this.floatValue30 <= 0.0F || var1 < this.floatValue30 - 0.01F);
        if (flagx) {
            this.lastTime36 = 0L;
            this.intValue114 = (this.intValue114 + 1) % 3;
            this.flag132 = this.intValue114 == 2;
        } else if (var1 <= 0.0F) {
            this.flag132 = false;
        }

        this.floatValue30 = var1;
    }

    public float poseOffsetX(Arm arm) {
        boolean flagx = arm == Arm.RIGHT;
        return this.unnamedDdy.get(flagx ? 0 : 4, (flagx ? this.rightX : this.leftX).getValue(), HudDragManager.isEditing());
    }

    public void applyWeaponInspectArm(MatrixStack matrices, int var2) {
        if (this.isEnabled() && this.lastTime36 != 0L && this.intValue113 != 1) {
            if (mc.player != null && SwingTransforms.heldAlongTheFist(mc.player.getMainHandStack())) {
                float weaponInspectProgress = this.weaponInspectProgress();
                if (!(weaponInspectProgress < 0.0F)) {
                    SwingTransforms.applyWeaponInspect(matrices, var2, weaponInspectProgress, this.intValue113);
                }
            } else {
                this.lastTime36 = 0L;
            }
        }
    }

    public void applyWeaponInspectItem(MatrixStack matrices, ItemStack mainHandStack, Hand preferredHand, int var4) {
        if (this.isEnabled() && this.lastTime36 != 0L && this.intValue113 == 1 && preferredHand == Hand.MAIN_HAND && SwingTransforms.heldAlongTheFist(mainHandStack)) {
            float weaponInspectProgress = this.weaponInspectProgress();
            if (!(weaponInspectProgress < 0.0F)) {
                SwingTransforms.applyKarambitItemSpin(matrices, var4, weaponInspectProgress);
            }
        }
    }

    public float weaponInspectProgress() {
        if (this.lastTime36 == 0L) {
            return -1.0F;
        } else {
            float f = this.intValue113 == 1 ? 0.9F : 1.18F;
            long i = Math.max(1L, (long)(this.weaponInspectTime.getValue() * f * 1.0E9F));
            float f1 = (float)((double)(System.nanoTime() - this.lastTime36) / (double)i);
            if (f1 >= 1.0F) {
                this.lastTime36 = 0L;
                return -1.0F;
            } else {
                return Math.max(0.0F, f1);
            }
        }
    }

    public void applyPose(MatrixStack matrices, Arm arm) {
        boolean flagx = arm == Arm.RIGHT;
        int i = flagx ? 0 : 4;
        boolean isEditing = HudDragManager.isEditing();
        float f = this.unnamedDdy.get(i, (flagx ? this.rightX : this.leftX).getValue(), isEditing);
        float f1 = this.unnamedDdy.get(i + 1, (flagx ? this.rightY : this.leftY).getValue(), isEditing);
        float f2 = this.unnamedDdy.get(i + 2, (flagx ? this.rightZ : this.leftZ).getValue(), isEditing);
        float f3 = this.unnamedDdy.get(i + 3, (flagx ? this.rightSize : this.leftSize).getValue(), isEditing);
        matrices.translate(f, f1, f2);
        if (f3 != 1.0F) {
            float f4 = flagx ? 1.0F : -1.0F;
            matrices.translate(f4 * 0.56F, -0.52F, -0.72F);
            matrices.scale(f3, f3, f3);
            matrices.translate(-f4 * 0.56F, 0.52F, 0.72F);
        }
    }

    private void resetState() {
        this.lastTime36 = 0L;
        this.intValue113 = -1;
        this.intValue114 = 0;
        this.flag132 = false;
        this.floatValue30 = 0.0F;
        this.motion.reset();
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (this.isEnabled() && mc.player != null && keyEvent.getKey() == this.weaponInspectKey.getValue()) {
            this.beginWeaponInspect();
        }
    }

    public void applyThrust(MatrixStack matrices, ItemStack stackInHand, Hand preferredHand, Arm arm, float var5) {
        if (this.isEnabled() && this.flag132 && preferredHand == Hand.MAIN_HAND && this.thrustEnabled.getValue()) {
            SwingTransforms.applyThrust(matrices, stackInHand, arm, var5, this.thrustReach.getValue(), this.thrustAngle.getValue(), this.thrustCenter.getValue());
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    @Override
    public void onEnable() {
        this.resetState();
    }
}
