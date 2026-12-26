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
    private final AutoSwap autoSwap2;
    public float OUTER_R = 100.0F;
    public float INNER_R = 60.0F;
    public float MID_R = (this.OUTER_R + this.INNER_R) / 2.0F;
    public double GAP = Math.toRadians(1.0);
    public double STEP = Math.toRadians(0.5);
    private static final double[] DOUBLE_VALUES = new double[]{-Math.PI / 2, Math.PI / 6, Math.PI * 5.0 / 6.0};
    public static Animation alpha = new DecelerateAnimation(250, 1.0);
    private float floatValue6 = 1.0F;
    private boolean flag6 = false;
    private int hoveredSlot = -1;
    private long lastTime3;
    private boolean flag7;
    private boolean flag8;
    private int hoveredSlot2 = -1;
    private Runnable runnable;
    private Runnable runnable2;
    private final EasedAnimation easedAnimation = new EasedAnimation();
    private final float[] floatValues2 = new float[3];
    private final float[] floatValues3 = new float[3];

    public AutoSwapWheelScreen(AutoSwap autoSwap) {
        super(Text.literal("Auto Swap"));
        this.autoSwap2 = autoSwap;
    }

    private void drawArc(DrawContext drawContext, float var2, float var3, float var4, float var5, double var6, double var8, int var10) {
        Matrix3x2fStack matrices = drawContext.getMatrices();
        double d0 = var8 - var6;
        int i = Math.max(1, (int)Math.ceil(d0 / this.STEP));
        double d1 = d0 / (double)i;
        int j = Math.max(1, (int)((double)var5 * Math.sin(d1 / 2.0) + 1.5));

        for (int k = 0; k < i; k++) {
            double d2 = var6 + ((double)k + 0.5) * d1;
            matrices.pushMatrix();
            matrices.translate(var2, var3);
            matrices.rotate((float)d2);
            drawContext.fill((int)var4, -j, (int)var5 + 1, j + 1, var10);
            matrices.popMatrix();
        }
    }

    private float centerY() {
        return (float)this.height / 2.0F;
    }

    private int slotAtAngle(double angle) {
        double d0 = (Math.PI / 3) - this.GAP;

        for (int i = 0; i < 3; i++) {
            double d1 = angle - DOUBLE_VALUES[i];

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

    private int slotAt(double var1, double var3) {
        double d0 = var1 - (double)this.centerX();
        double d1 = var3 - (double)this.centerY();
        return Math.hypot(d0, d1) < (double)(12.0F * this.floatValue6) ? -1 : this.slotAtAngle(Math.atan2(d1, d0));
    }

    private boolean isSelected(int hoveredSlot) {
        if (IMinecraft.mc.player == null) {
            return false;
        } else {
            ItemStack tripleSlotItem = this.autoSwap2.tripleSlotItems[hoveredSlot];
            if (tripleSlotItem != null && !tripleSlotItem.isEmpty()) {
                ItemStack offHandStack = IMinecraft.mc.player.getOffHandStack();
                return !offHandStack.isEmpty() && offHandStack.getItem() == tripleSlotItem.getItem();
            } else {
                return false;
            }
        }
    }

    private float centerX() {
        return (float)this.width / 2.0F;
    }

    private static int colorWithAlpha(int var0, int var1, int var2, float var3) {
        return Math.round(clamp(var3, 0.0F, 1.0F) * 255.0F) << 24 | var0 << 16 | var1 << 8 | var2;
    }

    private static float clamp(float var0, float var1, float var2) {
        return Math.max(var1, Math.min(var2, var0));
    }

    private static float easeOutCubic(float var0) {
        var0 = clamp(var0, 0.0F, 1.0F);
        return 1.0F - (float)Math.pow((double)(1.0F - var0), 3.0);
    }

    private float slotAnimation(int hoveredSlot) {
        if (!this.autoSwap2.isTripleAnimationsEnabled()) {
            return 1.0F;
        } else {
            float f = (float)(System.currentTimeMillis() - this.lastTime3 - (long)hoveredSlot * 85L) / 520.0F;
            return easeOutCubic(f);
        }
    }

    private static float approach(float var0, float var1, float var2) {
        return Math.abs(var0 - var1) < 0.001F ? var1 : var0 + (var1 - var0) * var2;
    }

    public void startCloseAnimation(Runnable action) {
        if (!this.flag8 && !this.flag6) {
            this.runnable2 = action;
            this.flag8 = true;
            alpha.setDuration(700);
            alpha.setDirection(Direction.BACKWARDS);
        }
    }

    public boolean isSelectionAnimating() {
        return this.flag7 || this.flag8 || this.flag6;
    }

    public void startSelectionAnimation(int hoveredSlot, Runnable action) {
        if (!this.flag7 && !this.flag8 && !this.flag6) {
            this.flag7 = true;
            this.hoveredSlot2 = hoveredSlot;
            this.runnable = action;
            this.runnable2 = action;
            this.easedAnimation.set(0.0);
            this.easedAnimation.run(1.0, 0.55, Easings.SINE_OUT);
        }
    }

    public void render(DrawContext drawContext, int var2, int var3, float var4) {
        this.floatValue6 = 2.0F / (float)IMinecraft.mc.getWindow().getScaleFactor();
        this.hoveredSlot = this.slotAt((double)var2, (double)var3);
        if ((this.flag6 || this.flag8) && alpha.isDone()) {
            Runnable action = this.runnable2;
            this.runnable2 = null;
            this.flag6 = false;
            this.flag8 = false;
            IMinecraft.mc.setScreen(null);
            if (action != null) {
                action.run();
            }
        } else {
            float output = alpha.getOutput();
            float centerX = this.centerX();
            float centerY = this.centerY();
            boolean isTripleAnimationsEnabled = this.autoSwap2.isTripleAnimationsEnabled();
            if (this.flag7) {
                this.easedAnimation.update();
                if (this.easedAnimation.isFinished()) {
                    this.flag7 = false;
                    this.runnable = null;
                    this.flag8 = true;
                    alpha.setDuration(700);
                    alpha.setDirection(Direction.BACKWARDS);
                }
            }

            float clamped = !this.flag7 && !this.flag8 ? 0.0F : MathHelper.clamp(this.easedAnimation.get(), 0.0F, 1.0F);

            for (int i = 0; i < 3; i++) {
                boolean flag1 = this.hoveredSlot == i && !this.flag8 && !this.flag6;
                boolean flag2x = (this.flag7 || this.flag8) && this.hoveredSlot2 == i;
                this.floatValues2[i] = approach(this.floatValues2[i], flag1 ? 1.0F : 0.0F, 0.08F);
                this.floatValues3[i] = approach(this.floatValues3[i], flag2x ? 1.0F : 0.0F, 0.08F);
            }

            for (int hoveredSlot = 0; hoveredSlot < 3; hoveredSlot++) {
                int hoveredSlot2 = hoveredSlot;
                if (this.hoveredSlot >= 0) {
                    if (hoveredSlot == 2) {
                        hoveredSlot2 = this.hoveredSlot;
                    } else {
                        int j1 = 0;

                        for (int hoveredSlot3 = 0; hoveredSlot3 < 3; hoveredSlot3++) {
                            if (hoveredSlot3 != this.hoveredSlot) {
                                if (j1 == hoveredSlot) {
                                    hoveredSlot2 = hoveredSlot3;
                                    break;
                                }

                                j1++;
                            }
                        }
                    }
                }

                double d2 = (Math.PI / 3) - this.GAP;
                double d0 = DOUBLE_VALUES[hoveredSlot2] - d2;
                double d1 = DOUBLE_VALUES[hoveredSlot2] + d2;
                boolean isSelected = this.isSelected(hoveredSlot2);
                boolean flag4 = (this.flag7 || this.flag8) && this.hoveredSlot2 != hoveredSlot2;
                float f4 = this.slotAnimation(hoveredSlot2);
                float f5 = isTripleAnimationsEnabled ? this.floatValues2[hoveredSlot2] : (this.hoveredSlot == hoveredSlot2 ? 1.0F : 0.0F);
                float f6 = isTripleAnimationsEnabled ? this.floatValues3[hoveredSlot2] : 0.0F;
                float f7 = flag4 ? 1.0F - 0.82F * clamped : 1.0F;
                float f8 = output * f4 * f7;
                float f9 = isTripleAnimationsEnabled ? 0.42F + f4 * 0.58F : 1.0F;
                float f10 = (this.INNER_R * f9 - f5 * 3.0F - f6 * 5.0F) * this.floatValue6;
                float f11 = (this.OUTER_R * f9 + f5 * 5.0F + f6 * 8.0F) * this.floatValue6;
                float f12 = (f10 + f11) / 2.0F;
                float f13 = ((isTripleAnimationsEnabled ? (1.0F - f4) * -16.0F : 0.0F) + f5 * 3.0F + f6 * 5.0F) * this.floatValue6;
                float f14 = centerX + (float)(Math.cos(DOUBLE_VALUES[hoveredSlot2]) * (double)f13);
                float f15 = centerY + (float)(Math.sin(DOUBLE_VALUES[hoveredSlot2]) * (double)f13);
                float f16 = isSelected ? 210.0F : 150.0F;
                float f17 = isSelected ? 50.0F : 150.0F;
                float f18 = isSelected ? 40.0F : 150.0F;
                float f19 = isSelected ? 0.55F : 0.2F;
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
                int k = colorWithAlpha(Math.round(f28), Math.round(f29), Math.round(f30), f31 * f8);
                this.drawArc(drawContext, f14, f15, f10, f11, d0, d1, k);
                ItemStack tripleSlotItem = this.autoSwap2.tripleSlotItems[hoveredSlot2];
                if (tripleSlotItem != null && !tripleSlotItem.isEmpty()) {
                    float f32 = f14 + (float)((double)f12 * Math.cos(DOUBLE_VALUES[hoveredSlot2]));
                    float f33 = f15 + (float)((double)f12 * Math.sin(DOUBLE_VALUES[hoveredSlot2]));
                    float f34 = (0.82F + f5 * 0.08F + f6 * 0.12F) * f4;
                    ItemRenderer2D.drawItemCenteredWithContext(drawContext, tripleSlotItem, f32, f33, f34, f8);
                }
            }

            String text;
            if (this.hoveredSlot >= 0) {
                ItemStack tripleSlotItem = this.autoSwap2.tripleSlotItems[this.hoveredSlot];
                if (tripleSlotItem != null && !tripleSlotItem.isEmpty()) {
                    text = tripleSlotItem.getName().getString() + "  release to swap  |  RMB to change";
                } else {
                    text = "Empty  |  RMB to assign an item";
                }
            } else {
                text = "Move the mouse in the desired direction  |  RMB to assign";
            }

            FontRegistry.sf_regular
                .drawCentered(text, centerX / this.floatValue6, centerY / this.floatValue6 + this.OUTER_R + 16.0F, 8.5F, colorWithAlpha(255, 255, 255, 0.55F * output));
            super.render(drawContext, var2, var3, var4);
        }
    }

    public int getHoveredSlot() {
        return this.hoveredSlot;
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (click.button() == 1) {
            int i = this.slotAt(click.x(), click.y());
            if (i >= 0) {
                IMinecraft.mc.setScreen(new AutoSwapSelectScreen(this.autoSwap2, i, this));
                return true;
            }
        }

        return super.mouseClicked(click, var2);
    }

    public boolean shouldCloseOnEsc() {
        if (!this.flag6) {
            alpha.setDuration(700);
            alpha.setDirection(Direction.BACKWARDS);
            this.flag6 = true;
        }

        return false;
    }

    public void init() {
        this.flag6 = false;
        this.lastTime3 = System.currentTimeMillis();
        this.flag7 = false;
        this.flag8 = false;
        this.hoveredSlot2 = -1;
        this.runnable = null;
        this.runnable2 = null;
        this.easedAnimation.set(0.0);

        for (int i = 0; i < 3; i++) {
            this.floatValues2[i] = 0.0F;
            this.floatValues3[i] = 0.0F;
        }

        alpha.setDuration(300);
        alpha.reset();
        alpha.setDirection(Direction.FORWARDS);
    }

    public boolean shouldPause() {
        return false;
    }
}
