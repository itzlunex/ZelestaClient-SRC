package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import net.minecraft.client.util.math.MatrixStack;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.HeaderSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.utils.render.ItemPose;
import zelesta.topka.other.utils.render.Unnamed_Ddy;

@ModuleInfo(
    name = "ViewModel",
    desc = "Hand and item position and size. Drag in chat (T), wheel resizes",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ViewModel extends Module implements ItemPose {
    private static final float FLOAT_VALUE_150 = 0.56F;
    private static final float FLOAT_VALUE_151 = -0.52F;
    private static final float FLOAT_VALUE_152 = -0.72F;
    public HeaderSetting rightTitle = new HeaderSetting(this, "Right hand");
    public NumberSetting rx = new NumberSetting(this, "Right X", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting ry = new NumberSetting(this, "Right Y", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting rz = new NumberSetting(this, "Right Z", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting rScale = new NumberSetting(this, "Right hand size", 1.0F, 0.1F, 3.0F, 0.05F);
    public ButtonSetting resetRightButton = new ButtonSetting(this, "Reset right", this::resetRight);
    public HeaderSetting leftTitle = new HeaderSetting(this, "Left hand");
    public NumberSetting lx = new NumberSetting(this, "Left X", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting ly = new NumberSetting(this, "Left Y", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting lz = new NumberSetting(this, "Left Z", 0.0F, -2.0F, 2.0F, 0.05F);
    public NumberSetting lScale = new NumberSetting(this, "Left hand size", 1.0F, 0.1F, 3.0F, 0.05F);
    public ButtonSetting resetLeftButton = new ButtonSetting(this, "Reset left", this::resetLeft);
    public BooleanSetting mirror = new BooleanSetting(this, "Mirror right to left", false);
    private static final int INT_VALUE_189 = 0;
    private static final int INT_VALUE_190 = 1;
    private static final int INT_VALUE_191 = 2;
    private static final int INT_VALUE_192 = 3;
    private static final int INT_VALUE_193 = 10;
    private final Unnamed_Ddy unnamedDdy2 = new Unnamed_Ddy(20);

    @Override
    public void resetPose(Arm arm) {
        if (arm == Arm.RIGHT) {
            this.resetRight();
        } else {
            this.resetLeft();
        }
    }

    @Override
    public Module poseModule() {
        return this;
    }

    @Override
    public NumberSetting poseScale(Arm arm) {
        return arm != Arm.RIGHT && !this.mirror.rawValue() ? this.lScale : this.rScale;
    }

    @Override
    public NumberSetting poseX(Arm arm) {
        return arm != Arm.RIGHT && !this.mirror.rawValue() ? this.lx : this.rx;
    }

    @Override
    public NumberSetting poseY(Arm arm) {
        return arm != Arm.RIGHT && !this.mirror.rawValue() ? this.ly : this.ry;
    }

    public static ViewModel get() {
        return Modules.get(ViewModel.class);
    }

    public void applyHmiPose(MatrixStack matrices, Arm arm) {
        if (this.isEnabled()) {
            this.applyTranslation(matrices, arm);
            this.applyScale(matrices, arm);
        }
    }

    public void applyArmScale(MatrixStack matrices, Arm arm) {
        if (this.shouldApplyTransforms()) {
            this.applyScale(matrices, arm);
        }
    }

    public void applyHandScale(MatrixStack matrices, Arm arm) {
        if (this.shouldApplyTransforms()) {
            float f = this.armValue(arm, 3, this.rScale, this.lScale);
            if (f != 1.0F) {
                matrices.scale(f, f, f);
            }
        }
    }

    public boolean shouldApplyTransforms() {
        if (!this.isEnabled()) {
            return false;
        } else {
            HoldMyItems holdMyItems = HoldMyItems.get();
            return holdMyItems == null || !holdMyItems.isEnabled();
        }
    }

    public void applyHandTranslation(MatrixStack matrices, Arm arm) {
        if (this.shouldApplyTransforms()) {
            this.applyTranslation(matrices, arm);
        }
    }

    @Override
    public float poseXDirection(Arm arm) {
        return arm == Arm.LEFT && this.mirror.rawValue() ? -1.0F : 1.0F;
    }

    private void applyTranslation(MatrixStack matrices, Arm arm) {
        matrices.translate(
            this.armValue(arm, 0, this.rx, this.lx) * this.poseXDirection(arm),
            this.armValue(arm, 1, this.ry, this.ly),
            this.armValue(arm, 2, this.rz, this.lz)
        );
    }

    public void resetRight() {
        this.rx.set(0.0F);
        this.ry.set(0.0F);
        this.rz.set(0.0F);
        this.rScale.set(1.0F);
    }

    public void resetLeft() {
        this.lx.set(0.0F);
        this.ly.set(0.0F);
        this.lz.set(0.0F);
        this.lScale.set(1.0F);
    }

    private float armValue(Arm arm, int var2, NumberSetting numberSetting, NumberSetting numberSetting2) {
        boolean flag = arm == Arm.LEFT && this.mirror.rawValue();
        boolean flag1 = arm == Arm.RIGHT || flag;
        float f = flag1 ? numberSetting.getValue() : numberSetting2.getValue();
        return this.unnamedDdy2.get(arm == Arm.RIGHT ? var2 : var2 + 10, f, HudDragManager.isEditing());
    }

    public float hmiOffsetX(Arm arm) {
        return !this.isEnabled() ? 0.0F : this.armValue(arm, 0, this.rx, this.lx) * this.poseXDirection(arm);
    }

    private void applyScale(MatrixStack matrices, Arm arm) {
        float f = this.armValue(arm, 3, this.rScale, this.lScale);
        if (f != 1.0F) {
            float f1 = arm == Arm.RIGHT ? 1.0F : -1.0F;
            matrices.translate(f1 * 0.56F, -0.52F, -0.72F);
            matrices.scale(f, f, f);
            matrices.translate(-f1 * 0.56F, 0.52F, 0.72F);
        }
    }
}
