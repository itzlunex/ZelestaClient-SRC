package zelesta.topka.other.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.ItemPose;

@Environment(EnvType.CLIENT)
public final class HudDragManager {
    private static final HudDragManager INSTANCE = new HudDragManager();
    private static final float[][] FLOAT_VALUES = new float[][]{
        {-0.55F, -0.55F, -0.3F},
        {-0.55F, -0.55F, 0.3F},
        {-0.55F, 0.55F, -0.3F},
        {-0.55F, 0.55F, 0.3F},
        {0.55F, -0.55F, -0.3F},
        {0.55F, -0.55F, 0.3F},
        {0.55F, 0.55F, -0.3F},
        {0.55F, 0.55F, 0.3F}
    };
    private final HudDragManager.Inner_eg innerEg = new HudDragManager.Inner_eg();
    private final HudDragManager.Inner_eg innerEg2 = new HudDragManager.Inner_eg();
    private final Matrix4f matrix4f = new Matrix4f();
    private float width2;
    private float height2;
    private ItemPose target2;
    private HudDragManager.Data_bz dataBz;

    public void beginFrame(int var1, int var2, float var3) {
        this.innerEg.flag = false;
        this.innerEg2.flag = false;
        this.innerEg.flag2 = false;
        this.innerEg2.flag2 = false;
        this.target2 = isEditing() ? ItemPose.active() : null;
        if (this.target2 != null) {
            MinecraftClient client = MinecraftClient.getInstance();
            this.width2 = (float)client.getWindow().getWidth();
            this.height2 = (float)client.getWindow().getHeight();
            this.matrix4f.setPerspective(var3 * (float) (Math.PI / 180.0), (float)var1 / (float)var2, 0.05F, 100.0F);
        }
    }

    private HudDragManager() {
    }

    public static HudDragManager getInstance() {
        return INSTANCE;
    }

    public void mouseMoved(double var1, double var3) {
        HudDragManager.Data_bz data = this.dataBz;
        if (data != null) {
            if (isEditing() && data.target == ItemPose.active()) {
                Vector4f anchor = data.anchor;
                Vector4f xAxis = data.xAxis;
                Vector4f yAxis = data.yAxis;
                double d0 = (double)(anchor.x / anchor.w) + 2.0 * (var1 - data.mouseX) / (double)data.width;
                double d1 = (double)(anchor.y / anchor.w) - 2.0 * (var3 - data.mouseY) / (double)data.height;
                double d2 = (double)xAxis.x - d0 * (double)xAxis.w;
                double d3 = (double)yAxis.x - d0 * (double)yAxis.w;
                double d4 = (double)xAxis.y - d1 * (double)xAxis.w;
                double d5 = (double)yAxis.y - d1 * (double)yAxis.w;
                double d6 = d2 * d5 - d3 * d4;
                if (Double.isFinite(d6) && !(Math.abs(d6) < 1.0E-6)) {
                    double d7 = d0 * (double)anchor.w - (double)anchor.x;
                    double d8 = d1 * (double)anchor.w - (double)anchor.y;
                    NumberSetting numberSetting = data.target.poseX(data.arm);
                    NumberSetting numberSetting2 = data.target.poseY(data.arm);
                    float f = (float)((d7 * d5 - d8 * d3) / d6) * data.target.poseXDirection(data.arm);
                    float f1 = (float)((d2 * d8 - d4 * d7) / d6);
                    numberSetting.set(MathHelper.clamp(data.valueX + f, numberSetting.min, numberSetting.max));
                    numberSetting2.set(MathHelper.clamp(data.valueY + f1, numberSetting2.min, numberSetting2.max));
                }
            } else {
                this.finishDrag();
            }
        }
    }

    public void finishDrag() {
        if (this.dataBz != null) {
            this.dataBz = null;
            if (Client.get() != null && Client.get().configManager() != null) {
                Client.get().configManager().autoSave();
            }
        }
    }

    private Arm armAt(double x, double y) {
        if (this.target2 != null && isEditing() && this.target2 == ItemPose.active()) {
            boolean flag = this.innerEg.contains(x, y);
            boolean flag1 = this.innerEg2.contains(x, y);
            if (flag && flag1) {
                return this.innerEg.distanceSquared(x, y) <= this.innerEg2.distanceSquared(x, y) ? Arm.LEFT : Arm.RIGHT;
            } else {
                return flag ? Arm.LEFT : (flag1 ? Arm.RIGHT : null);
            }
        } else {
            return null;
        }
    }

    public static boolean isEditing() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.currentScreen instanceof ChatScreen && client.options.getPerspective().isFirstPerson() && ItemPose.active() != null;
    }

    private Matrix4f currentMatrix(MatrixStack matrices) {
        return this.matrix4f.mul(RenderSystem.getModelViewMatrix(), new Matrix4f()).mul(matrices.peek().getPositionMatrix());
    }

    private HudDragManager.Inner_eg boundsFor(Arm arm) {
        return arm == Arm.LEFT ? this.innerEg : this.innerEg2;
    }

    public void capturePoseAxes(Arm arm, MatrixStack matrices) {
        if (this.target2 != null) {
            HudDragManager.Inner_eg inner = this.boundsFor(arm);
            Matrix4f matrix = this.currentMatrix(matrices);
            matrix.getColumn(0, inner.vector4f2);
            matrix.getColumn(1, inner.vector4f3);
            inner.flag2 = true;
        }
    }

    public void updateHandBounds(Arm arm, MatrixStack matrices) {
        if (this.target2 != null) {
            HudDragManager.Inner_eg inner = this.boundsFor(arm);
            if (inner.flag2) {
                Matrix4f matrix = this.currentMatrix(matrices);
                matrix.getColumn(3, inner.vector4f);
                if (!(inner.vector4f.w <= 0.05F)) {
                    float positiveInfinity = Float.POSITIVE_INFINITY;
                    float positiveInfinity2 = Float.POSITIVE_INFINITY;
                    float negativeInfinity = Float.NEGATIVE_INFINITY;
                    float negativeInfinity2 = Float.NEGATIVE_INFINITY;
                    Vector4f vector4f = new Vector4f();

                    for (float[] afloat : FLOAT_VALUES) {
                        vector4f.set(afloat[0], afloat[1], afloat[2], 1.0F).mul(matrix);
                        if (!(vector4f.w <= 0.05F)) {
                            float f4 = (vector4f.x / vector4f.w * 0.5F + 0.5F) * this.width2;
                            float f5 = (0.5F - vector4f.y / vector4f.w * 0.5F) * this.height2;
                            positiveInfinity = Math.min(positiveInfinity, f4);
                            positiveInfinity2 = Math.min(positiveInfinity2, f5);
                            negativeInfinity = Math.max(negativeInfinity, f4);
                            negativeInfinity2 = Math.max(negativeInfinity2, f5);
                        }
                    }

                    if (Float.isFinite(positiveInfinity) && Float.isFinite(negativeInfinity2)) {
                        inner.floatValue = (inner.vector4f.x / inner.vector4f.w * 0.5F + 0.5F)
                            * this.width2;
                        inner.floatValue2 = (0.5F - inner.vector4f.y / inner.vector4f.w * 0.5F)
                            * this.height2;
                        inner.floatValue3 = Math.max(0.0F, positiveInfinity - 12.0F);
                        inner.floatValue4 = Math.max(0.0F, positiveInfinity2 - 12.0F);
                        inner.floatValue5 = Math.min(this.width2, negativeInfinity + 12.0F);
                        inner.floatValue6 = Math.min(this.height2, negativeInfinity2 + 12.0F);
                        inner.flag = true;
                    }
                }
            }
        }
    }

    public boolean mouseButton(double x, double y, int button, boolean var6) {
        if (!var6) {
            if (this.dataBz != null && this.dataBz.button == button) {
                this.finishDrag();
                return true;
            } else {
                return false;
            }
        } else if (this.dataBz == null && (button == 0 || button == 1)) {
            Arm arm = this.armAt(x, y);
            if (arm == null) {
                return false;
            } else {
                HudDragManager.Inner_eg inner = this.boundsFor(arm);
                this.dataBz = new HudDragManager.Data_bz(
                    this.target2,
                    arm,
                    button,
                    x,
                    y,
                    this.target2.poseX(arm).getValue(),
                    this.target2.poseY(arm).getValue(),
                    new Vector4f(inner.vector4f),
                    new Vector4f(inner.vector4f2),
                    new Vector4f(inner.vector4f3),
                    this.width2,
                    this.height2
                );
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean mouseScrolled(double x, double y, double var5) {
        if (var5 == 0.0) {
            return false;
        } else {
            Arm arm = this.armAt(x, y);
            if (arm == null) {
                return false;
            } else {
                NumberSetting numberSetting = this.target2.poseScale(arm);
                float f = numberSetting.getValue() + (var5 > 0.0 ? 1.0F : -1.0F) * numberSetting.increment;
                numberSetting.set(MathHelper.clamp(MathHelper2.round(f, numberSetting.increment), numberSetting.min, numberSetting.max));
                return true;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bz(
        ItemPose target,
        Arm arm,
        int button,
        double mouseX,
        double mouseY,
        float valueX,
        float valueY,
        Vector4f anchor,
        Vector4f xAxis,
        Vector4f yAxis,
        float width,
        float height
    ) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_eg {
        private final Vector4f vector4f = new Vector4f();
        private final Vector4f vector4f2 = new Vector4f();
        private final Vector4f vector4f3 = new Vector4f();
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;
        private float floatValue6;
        private boolean flag;
        private boolean flag2;

        private boolean contains(double x, double y) {
            return this.flag
                && x >= (double)this.floatValue3
                && x <= (double)this.floatValue5
                && y >= (double)this.floatValue4
                && y <= (double)this.floatValue6;
        }

        private double distanceSquared(double x, double y) {
            double d0 = x - (double)this.floatValue;
            double d1 = y - (double)this.floatValue2;
            return d0 * d0 + d1 * d1;
        }
    }
}
