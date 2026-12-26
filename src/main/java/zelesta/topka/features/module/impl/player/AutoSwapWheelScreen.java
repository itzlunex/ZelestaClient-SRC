package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import org.joml.Matrix3x2fStack;
import zelesta.topka.features.module.impl.combat.AutoSwap;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class AutoSwapWheelScreen extends Screen {
    private final AutoSwap autoSwap;
    public float OUTER_R = 100.0F;
    public float INNER_R = 60.0F;
    public float MID_R = (this.OUTER_R + this.INNER_R) / 2.0F;
    public double GAP = Math.toRadians(1.0);
    public double STEP = Math.toRadians(0.5);
    private static final double[] DOUBLE_VALUES = new double[]{-Math.PI / 2, Math.PI / 6, Math.PI * 5.0 / 6.0};
    public static Animation alpha = new DecelerateAnimation(250, 1.0);
    private float floatValue = 1.0F;
    private boolean flag = false;
    private int hoveredSlot = -1;
    private long longValue;
    private boolean flag2;
    private boolean flag3;
    private int intValue = -1;
    private Runnable runnable;
    private Runnable runnable2;
    private final EasedAnimation easedAnimation = new EasedAnimation();
    private final float[] floatValues = new float[3];
    private final float[] floatValues2 = new float[3];

    public AutoSwapWheelScreen(AutoSwap var1) {
        super(Text.literal("Auto Swap"));
        this.autoSwap = var1;
    }

    private void priv_pec(DrawContext var1, float var2, float var3, float var4, float var5, double var6, double var8, int var10) {
        Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
        double d0 = var8 - var6;
        int i = Math.max(1, (int)Math.ceil(d0 / this.STEP));
        double d1 = d0 / (double)i;
        int j = Math.max(1, (int)((double)var5 * Math.sin(d1 / 2.0) + 1.5));

        for (int k = 0; k < i; k++) {
            double d2 = var6 + ((double)k + 0.5) * d1;
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(var2, var3);
            matrix3x2fstack.rotate((float)d2);
            var1.fill((int)var4, -j, (int)var5 + 1, j + 1, var10);
            matrix3x2fstack.popMatrix();
        }
    }

    private float priv_sec() {
        return (float)this.height / 2.0F;
    }

    private int priv_xec(double var1) {
        double d0 = (Math.PI / 3) - this.GAP;

        for (int i = 0; i < 3; i++) {
            double d1 = var1 - DOUBLE_VALUES[i];

            while (d1 > Math.PI) {
                d1 -= Math.PI * 2;
            }

            while (d1 < -Math.PI) {
                d1 += Math.PI * 2;
            }

            if (Math.abs(d1) <= d0) {
                return i;
            }
        }

        return -1;
    }

    private int priv_eec(double var1, double var3) {
        double d0 = var1 - (double)this.priv_zec();
        double d1 = var3 - (double)this.priv_sec();
        return Math.hypot(d0, d1) < (double)(12.0F * this.floatValue) ? -1 : this.priv_xec(Math.atan2(d1, d0));
    }

    private boolean priv_iec(int var1) {
        if (IMinecraft.mc.player == null) {
            return false;
        } else {
            ItemStack itemstack = this.autoSwap.tripleSlotItems[var1];
            if (itemstack != null && !itemstack.isEmpty()) {
                ItemStack itemstack1 = IMinecraft.mc.player.getOffHandStack();
                return !itemstack1.isEmpty() && itemstack1.getItem() == itemstack.getItem();
            } else {
                return false;
            }
        }
    }

    private float priv_zec() {
        return (float)this.width / 2.0F;
    }

    private static int priv_uec(int var0, int var1, int var2, float var3) {
        return Math.round(priv_vec(var3, 0.0F, 1.0F) * 255.0F) << 24 | var0 << 16 | var1 << 8 | var2;
    }

    private static float priv_vec(float var0, float var1, float var2) {
        return Math.max(var1, Math.min(var2, var0));
    }

    private static float priv_oec(float var0) {
        var0 = priv_vec(var0, 0.0F, 1.0F);
        return 1.0F - (float)Math.pow((double)(1.0F - var0), 3.0);
    }

    private float priv_gec(int var1) {
        if (!this.autoSwap.isTripleAnimationsEnabled()) {
            return 1.0F;
        } else {
            float f = (float)(System.currentTimeMillis() - this.longValue - (long)var1 * 85L) / 520.0F;
            return priv_oec(f);
        }
    }

    private static float priv_fec(float var0, float var1, float var2) {
        return Math.abs(var0 - var1) < 0.001F ? var1 : var0 + (var1 - var0) * var2;
    }

    public void startCloseAnimation(Runnable var1) {
        if (!this.flag3 && !this.flag) {
            this.runnable2 = var1;
            this.flag3 = true;
            alpha.setDuration(700);
            alpha.setDirection(Direction.BACKWARDS);
        }
    }

    public boolean isSelectionAnimating() {
        return this.flag2 || this.flag3 || this.flag;
    }

    public void startSelectionAnimation(int var1, Runnable var2) {
        if (!this.flag2 && !this.flag3 && !this.flag) {
            this.flag2 = true;
            this.intValue = var1;
            this.runnable = var2;
            this.runnable2 = var2;
            this.easedAnimation.set(0.0);
            this.easedAnimation.run(1.0, 0.55, Easings.SINE_OUT);
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        this.floatValue = 2.0F / (float)IMinecraft.mc.getWindow().getScaleFactor();
        this.hoveredSlot = this.priv_eec((double)var2, (double)var3);
        if ((this.flag || this.flag3) && alpha.isDone()) {
            Runnable runnablex = this.runnable2;
            this.runnable2 = null;
            this.flag = false;
            this.flag3 = false;
            IMinecraft.mc.setScreen(null);
            if (runnablex != null) {
                runnablex.run();
            }
        } else {
            float f = alpha.getOutput();
            float f1 = this.priv_zec();
            float f2 = this.priv_sec();
            boolean flagx = this.autoSwap.isTripleAnimationsEnabled();
            if (this.flag2) {
                this.easedAnimation.update();
                if (this.easedAnimation.isFinished()) {
                    this.flag2 = false;
                    this.runnable = null;
                    this.flag3 = true;
                    alpha.setDuration(700);
                    alpha.setDirection(Direction.BACKWARDS);
                }
            }

            float f3 = !this.flag2 && !this.flag3 ? 0.0F : MathHelper.clamp(this.easedAnimation.get(), 0.0F, 1.0F);

            for (int i = 0; i < 3; i++) {
                boolean flag1 = this.hoveredSlot == i && !this.flag3 && !this.flag;
                boolean flag2x = (this.flag2 || this.flag3) && this.intValue == i;
                this.floatValues[i] = priv_fec(this.floatValues[i], flag1 ? 1.0F : 0.0F, 0.08F);
                this.floatValues2[i] = priv_fec(this.floatValues2[i], flag2x ? 1.0F : 0.0F, 0.08F);
            }

            for (int l = 0; l < 3; l++) {
                int i1 = l;
                if (this.hoveredSlot >= 0) {
                    if (l == 2) {
                        i1 = this.hoveredSlot;
                    } else {
                        int j1 = 0;

                        for (int j = 0; j < 3; j++) {
                            if (j != this.hoveredSlot) {
                                if (j1 == l) {
                                    i1 = j;
                                    break;
                                }

                                j1++;
                            }
                        }
                    }
                }

                double d2 = (Math.PI / 3) - this.GAP;
                double d0 = DOUBLE_VALUES[i1] - d2;
                double d1 = DOUBLE_VALUES[i1] + d2;
                boolean flag3x = this.priv_iec(i1);
                boolean flag4 = (this.flag2 || this.flag3) && this.intValue != i1;
                float f4 = this.priv_gec(i1);
                float f5 = flagx ? this.floatValues[i1] : (this.hoveredSlot == i1 ? 1.0F : 0.0F);
                float f6 = flagx ? this.floatValues2[i1] : 0.0F;
                float f7 = flag4 ? 1.0F - 0.82F * f3 : 1.0F;
                float f8 = f * f4 * f7;
                float f9 = flagx ? 0.42F + f4 * 0.58F : 1.0F;
                float f10 = (this.INNER_R * f9 - f5 * 3.0F - f6 * 5.0F) * this.floatValue;
                float f11 = (this.OUTER_R * f9 + f5 * 5.0F + f6 * 8.0F) * this.floatValue;
                float f12 = (f10 + f11) / 2.0F;
                float f13 = ((flagx ? (1.0F - f4) * -16.0F : 0.0F) + f5 * 3.0F + f6 * 5.0F) * this.floatValue;
                float f14 = f1 + (float)(Math.cos(DOUBLE_VALUES[i1]) * (double)f13);
                float f15 = f2 + (float)(Math.sin(DOUBLE_VALUES[i1]) * (double)f13);
                float f16 = flag3x ? 210.0F : 150.0F;
                float f17 = flag3x ? 50.0F : 150.0F;
                float f18 = flag3x ? 40.0F : 150.0F;
                float f19 = flag3x ? 0.55F : 0.2F;
                float f20 = 210.0F;
                float f21 = 195.0F;
                float f22 = 125.0F;
                float f23 = 0.38F;
                float f24 = 238.0F;
                float f25 = 210.0F;
                float f26 = 85.0F;
                float f27 = 0.48F;
                float f28 = f16 + (f20 - f16) * f5;
                float f29 = f17 + (f21 - f17) * f5;
                float f30 = f18 + (f22 - f18) * f5;
                float f31 = f19 + (f23 - f19) * f5;
                f28 += (f24 - f28) * f6;
                f29 += (f25 - f29) * f6;
                f30 += (f26 - f30) * f6;
                f31 += (f27 - f31) * f6;
                int k = priv_uec(Math.round(f28), Math.round(f29), Math.round(f30), f31 * f8);
                this.priv_pec(var1, f14, f15, f10, f11, d0, d1, k);
                ItemStack itemstack = this.autoSwap.tripleSlotItems[i1];
                if (itemstack != null && !itemstack.isEmpty()) {
                    float f32 = f14 + (float)((double)f12 * Math.cos(DOUBLE_VALUES[i1]));
                    float f33 = f15 + (float)((double)f12 * Math.sin(DOUBLE_VALUES[i1]));
                    float f34 = (0.82F + f5 * 0.08F + f6 * 0.12F) * f4;
                    ItemRenderer2D.drawItemCenteredWithContext(var1, itemstack, f32, f33, f34, f8);
                }
            }

            String s;
            if (this.hoveredSlot >= 0) {
                ItemStack itemstack1 = this.autoSwap.tripleSlotItems[this.hoveredSlot];
                if (itemstack1 != null && !itemstack1.isEmpty()) {
                    s = itemstack1.getName().getString() + "  release to swap  |  RMB to change";
                } else {
                    s = "Empty  |  RMB to assign an item";
                }
            } else {
                s = "Move the mouse in the desired direction  |  RMB to assign";
            }

            FontRegistry.sf_regular
                .drawCentered(s, f1 / this.floatValue, f2 / this.floatValue + this.OUTER_R + 16.0F, 8.5F, priv_uec(255, 255, 255, 0.55F * f));
            super.render(var1, var2, var3, var4);
        }
    }

    public int getHoveredSlot() {
        return this.hoveredSlot;
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (var1.button() == 1) {
            int i = this.priv_eec(var1.x(), var1.y());
            if (i >= 0) {
                IMinecraft.mc.setScreen(new AutoSwapSelectScreen(this.autoSwap, i, this));
                return true;
            }
        }

        return super.mouseClicked(var1, var2);
    }

    public boolean shouldCloseOnEsc() {
        if (!this.flag) {
            alpha.setDuration(700);
            alpha.setDirection(Direction.BACKWARDS);
            this.flag = true;
        }

        return false;
    }

    public void init() {
        this.flag = false;
        this.longValue = System.currentTimeMillis();
        this.flag2 = false;
        this.flag3 = false;
        this.intValue = -1;
        this.runnable = null;
        this.runnable2 = null;
        this.easedAnimation.set(0.0);

        for (int i = 0; i < 3; i++) {
            this.floatValues[i] = 0.0F;
            this.floatValues2[i] = 0.0F;
        }

        alpha.setDuration(300);
        alpha.reset();
        alpha.setDirection(Direction.FORWARDS);
    }

    public boolean shouldPause() {
        return false;
    }
}
