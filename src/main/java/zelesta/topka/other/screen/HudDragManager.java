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
    private float floatValue;
    private float floatValue2;
    private ItemPose itemPose;
    private HudDragManager.Data_bz dataBz;

    public void beginFrame(int var1, int var2, float var3) {
        this.innerEg.flag = false;
        this.innerEg2.flag = false;
        this.innerEg.flag2 = false;
        this.innerEg2.flag2 = false;
        this.itemPose = isEditing() ? ItemPose.active() : null;
        if (this.itemPose != null) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            this.floatValue = (float)minecraftclient.getWindow().getWidth();
            this.floatValue2 = (float)minecraftclient.getWindow().getHeight();
            this.matrix4f.setPerspective(var3 * (float) (Math.PI / 180.0), (float)var1 / (float)var2, 0.05F, 100.0F);
        }
    }

    private HudDragManager() {
    }

    public static HudDragManager getInstance() {
        return INSTANCE;
    }

    public void mouseMoved(double var1, double var3) {
        HudDragManager.Data_bz huddragmanager$data_bz = this.dataBz;
        if (huddragmanager$data_bz != null) {
            if (isEditing() && huddragmanager$data_bz.target == ItemPose.active()) {
                Vector4f vector4f = huddragmanager$data_bz.anchor;
                Vector4f vector4f1 = huddragmanager$data_bz.xAxis;
                Vector4f vector4f2 = huddragmanager$data_bz.yAxis;
                double d0 = (double)(vector4f.x / vector4f.w) + 2.0 * (var1 - huddragmanager$data_bz.mouseX) / (double)huddragmanager$data_bz.width;
                double d1 = (double)(vector4f.y / vector4f.w) - 2.0 * (var3 - huddragmanager$data_bz.mouseY) / (double)huddragmanager$data_bz.height;
                double d2 = (double)vector4f1.x - d0 * (double)vector4f1.w;
                double d3 = (double)vector4f2.x - d0 * (double)vector4f2.w;
                double d4 = (double)vector4f1.y - d1 * (double)vector4f1.w;
                double d5 = (double)vector4f2.y - d1 * (double)vector4f2.w;
                double d6 = d2 * d5 - d3 * d4;
                if (Double.isFinite(d6) && !(Math.abs(d6) < 1.0E-6)) {
                    double d7 = d0 * (double)vector4f.w - (double)vector4f.x;
                    double d8 = d1 * (double)vector4f.w - (double)vector4f.y;
                    NumberSetting numbersetting = huddragmanager$data_bz.target.poseX(huddragmanager$data_bz.arm);
                    NumberSetting numbersetting1 = huddragmanager$data_bz.target.poseY(huddragmanager$data_bz.arm);
                    float f = (float)((d7 * d5 - d8 * d3) / d6) * huddragmanager$data_bz.target.poseXDirection(huddragmanager$data_bz.arm);
                    float f1 = (float)((d2 * d8 - d4 * d7) / d6);
                    numbersetting.set(MathHelper.clamp(huddragmanager$data_bz.valueX + f, numbersetting.min, numbersetting.max));
                    numbersetting1.set(MathHelper.clamp(huddragmanager$data_bz.valueY + f1, numbersetting1.min, numbersetting1.max));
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

    private Arm priv_goq(double var1, double var3) {
        if (this.itemPose != null && isEditing() && this.itemPose == ItemPose.active()) {
            boolean flag = this.innerEg.priv_doq(var1, var3);
            boolean flag1 = this.innerEg2.priv_doq(var1, var3);
            if (flag && flag1) {
                return this.innerEg.priv_qoq(var1, var3) <= this.innerEg2.priv_qoq(var1, var3) ? Arm.LEFT : Arm.RIGHT;
            } else {
                return flag ? Arm.LEFT : (flag1 ? Arm.RIGHT : null);
            }
        } else {
            return null;
        }
    }

    public static boolean isEditing() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient.currentScreen instanceof ChatScreen && minecraftclient.options.getPerspective().isFirstPerson() && ItemPose.active() != null;
    }

    private Matrix4f priv_poq(MatrixStack var1) {
        return this.matrix4f.mul(RenderSystem.getModelViewMatrix(), new Matrix4f()).mul(var1.peek().getPositionMatrix());
    }

    private HudDragManager.Inner_eg priv_foq(Arm var1) {
        return var1 == Arm.LEFT ? this.innerEg : this.innerEg2;
    }

    public void capturePoseAxes(Arm var1, MatrixStack var2) {
        if (this.itemPose != null) {
            HudDragManager.Inner_eg huddragmanager$inner_eg = this.priv_foq(var1);
            Matrix4f matrix4fx = this.priv_poq(var2);
            matrix4fx.getColumn(0, huddragmanager$inner_eg.vector4f2);
            matrix4fx.getColumn(1, huddragmanager$inner_eg.vector4f3);
            huddragmanager$inner_eg.flag2 = true;
        }
    }

    public void updateHandBounds(Arm var1, MatrixStack var2) {
        if (this.itemPose != null) {
            HudDragManager.Inner_eg huddragmanager$inner_eg = this.priv_foq(var1);
            if (huddragmanager$inner_eg.flag2) {
                Matrix4f matrix4fx = this.priv_poq(var2);
                matrix4fx.getColumn(3, huddragmanager$inner_eg.vector4f);
                if (!(huddragmanager$inner_eg.vector4f.w <= 0.05F)) {
                    float f = Float.POSITIVE_INFINITY;
                    float f1 = Float.POSITIVE_INFINITY;
                    float f2 = Float.NEGATIVE_INFINITY;
                    float f3 = Float.NEGATIVE_INFINITY;
                    Vector4f vector4f = new Vector4f();

                    for (float[] afloat : FLOAT_VALUES) {
                        vector4f.set(afloat[0], afloat[1], afloat[2], 1.0F).mul(matrix4fx);
                        if (!(vector4f.w <= 0.05F)) {
                            float f4 = (vector4f.x / vector4f.w * 0.5F + 0.5F) * this.floatValue;
                            float f5 = (0.5F - vector4f.y / vector4f.w * 0.5F) * this.floatValue2;
                            f = Math.min(f, f4);
                            f1 = Math.min(f1, f5);
                            f2 = Math.max(f2, f4);
                            f3 = Math.max(f3, f5);
                        }
                    }

                    if (Float.isFinite(f) && Float.isFinite(f3)) {
                        huddragmanager$inner_eg.floatValue = (huddragmanager$inner_eg.vector4f.x / huddragmanager$inner_eg.vector4f.w * 0.5F + 0.5F)
                            * this.floatValue;
                        huddragmanager$inner_eg.floatValue2 = (0.5F - huddragmanager$inner_eg.vector4f.y / huddragmanager$inner_eg.vector4f.w * 0.5F)
                            * this.floatValue2;
                        huddragmanager$inner_eg.floatValue3 = Math.max(0.0F, f - 12.0F);
                        huddragmanager$inner_eg.floatValue4 = Math.max(0.0F, f1 - 12.0F);
                        huddragmanager$inner_eg.floatValue5 = Math.min(this.floatValue, f2 + 12.0F);
                        huddragmanager$inner_eg.floatValue6 = Math.min(this.floatValue2, f3 + 12.0F);
                        huddragmanager$inner_eg.flag = true;
                    }
                }
            }
        }
    }

    public boolean mouseButton(double var1, double var3, int var5, boolean var6) {
        if (!var6) {
            if (this.dataBz != null && this.dataBz.button == var5) {
                this.finishDrag();
                return true;
            } else {
                return false;
            }
        } else if (this.dataBz == null && (var5 == 0 || var5 == 1)) {
            Arm arm = this.priv_goq(var1, var3);
            if (arm == null) {
                return false;
            } else {
                HudDragManager.Inner_eg huddragmanager$inner_eg = this.priv_foq(arm);
                this.dataBz = new HudDragManager.Data_bz(
                    this.itemPose,
                    arm,
                    var5,
                    var1,
                    var3,
                    this.itemPose.poseX(arm).getValue(),
                    this.itemPose.poseY(arm).getValue(),
                    new Vector4f(huddragmanager$inner_eg.vector4f),
                    new Vector4f(huddragmanager$inner_eg.vector4f2),
                    new Vector4f(huddragmanager$inner_eg.vector4f3),
                    this.floatValue,
                    this.floatValue2
                );
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5) {
        if (var5 == 0.0) {
            return false;
        } else {
            Arm arm = this.priv_goq(var1, var3);
            if (arm == null) {
                return false;
            } else {
                NumberSetting numbersetting = this.itemPose.poseScale(arm);
                float f = numbersetting.getValue() + (var5 > 0.0 ? 1.0F : -1.0F) * numbersetting.increment;
                numbersetting.set(MathHelper.clamp(MathHelper2.round(f, numbersetting.increment), numbersetting.min, numbersetting.max));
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

        private boolean priv_doq(double var1, double var3) {
            return this.flag
                && var1 >= (double)this.floatValue3
                && var1 <= (double)this.floatValue5
                && var3 >= (double)this.floatValue4
                && var3 <= (double)this.floatValue6;
        }

        private double priv_qoq(double var1, double var3) {
            double d0 = var1 - (double)this.floatValue;
            double d1 = var3 - (double)this.floatValue2;
            return d0 * d0 + d1 * d1;
        }
    }
}
