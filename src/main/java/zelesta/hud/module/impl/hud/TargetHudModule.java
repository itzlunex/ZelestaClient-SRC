package zelesta.hud.module.impl.hud;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.hud.anim.Spring;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.HudLayout;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.hud.ScreenProjection;
import zelesta.hud.hud.TargetTracker;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.render.CornerShape;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.topka.features.module.impl.render.NameTag;
import zelesta.topka.features.module.impl.utils.NameProtect;
import zelesta.topka.other.utils.render.GuiPrimitives;

@Environment(EnvType.CLIENT)
public final class TargetHudModule extends HudElement {
    private static final float FLOAT_VALUE = 140.0F;
    private static final float FLOAT_VALUE_2 = 38.0F;
    private static final float FLOAT_VALUE_3 = 20.0F;
    private static final float FLOAT_VALUE_4 = 3.0F;
    private static final float FLOAT_VALUE_5 = 0.42F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };
    private static final float FLOAT_VALUE_6 = 5.0F;
    private static final float FLOAT_VALUE_7 = 5.0F;
    private static final float FLOAT_VALUE_8 = 28.0F;
    private static final double DOUBLE_VALUE = 12.0;
    private static final float FLOAT_VALUE_9 = 0.4F;
    private static final int INT_VALUE = -50373;
    private static final int INT_VALUE_2 = -670398;
    private static final long LONG_VALUE = 2200L;
    private static final int INT_VALUE_3 = 40;
    private static final int INT_VALUE_4 = 9;
    private static final float FLOAT_VALUE_10 = 2.4F;
    private static final float FLOAT_VALUE_11 = 12.0F;
    private static final float FLOAT_VALUE_12 = 10.0F;
    private static final String NDV5X63V = "ndv5x63v";
    private static final float FLOAT_VALUE_13 = 13.5F;
    private static final float FLOAT_VALUE_14 = 48.0F;
    private static final float FLOAT_VALUE_15 = 6.0F;
    private static final float FLOAT_VALUE_16 = 10.5F;
    private static final float FLOAT_VALUE_17 = 12.5F;
    private static final float FLOAT_VALUE_18 = 2.5F;
    private static final float FLOAT_VALUE_19 = 31.0F;
    private static final float FLOAT_VALUE_20 = 10.5F;
    private static final float FLOAT_VALUE_21 = 3.0F;
    private final HudBooleanSetting track = this.add(new HudBooleanSetting("track", false));
    private final HudBooleanSetting mainHand = this.add(new HudBooleanSetting("main_hand", false));
    private final HudBooleanSetting offHand = this.add(new HudBooleanSetting("off_hand", false));
    private final HudModeSetting<TargetHudModule.Mode_gt> health = this.add(new HudModeSetting<>("health", TargetHudModule.Mode_gt.BAR));
    private final HudBooleanSetting distance = this.add(new HudBooleanSetting("distance", false));
    private final PieceLayout pieceLayout;
    private float[] floatValues;
    private LivingEntity livingEntity;
    private float floatValue = 1.0F;
    private float floatValue2 = 0.0F;
    private float floatValue3 = 1.0F;
    private float floatValue4 = -1.0F;
    private long longValue = System.nanoTime();
    private final TargetHudModule.Inner_ee[] innerEes = new TargetHudModule.Inner_ee[40];
    private LivingEntity livingEntity2;
    private int intValue;
    private long longValue2;
    private static int intValue2;

    public TargetHudModule() {
        super("target_hud", false, HudAnchor.CENTER, 16.0F, 10.0F);
        this.pieceLayout = this.pieces()
            .header(PieceLayout.HeaderSide.BOTTOM)
            .icon(PieceLayout.IconSide.LEFT)
            .merge()
            .mergeRow()
            .lockRowOnMerge()
            .missing()
            .reorder()
            .build();
    }

    @Override
    public int icon() {
        return 57728;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        LivingEntity livingentity = this.priv_oal(var1);
        boolean flag = livingentity == null;
        String s = flag ? "ndv5x63v" : NameProtect.apply(livingentity.getName().getString());
        float[] afloat = flag ? null : NameTag.get().displayedHealth(livingentity);
        float f = flag ? 20.0F : afloat[0];
        float f1 = flag ? 20.0F : afloat[2];
        float f2 = Math.clamp(f / f1, 0.0F, 1.0F);
        long i = System.nanoTime();
        float f3 = Math.clamp((float)(i - this.longValue) / 1.0E9F, 0.001F, 0.1F);
        this.longValue = i;
        long j = System.currentTimeMillis();
        this.floatValue = this.floatValue + (f2 - this.floatValue) * Math.min(1.0F, f3 * 14.0F);
        float f4 = flag ? 0.0F : Math.clamp(livingentity.getAbsorptionAmount() / f1, 0.0F, 1.0F);
        this.floatValue2 = this.floatValue2 + (f4 - this.floatValue2) * Math.min(1.0F, f3 * 14.0F);
        if (this.floatValue < this.floatValue3) {
            this.floatValue3 = this.floatValue3 + (this.floatValue - this.floatValue3) * Math.min(1.0F, f3 * 4.5F);
        } else {
            this.floatValue3 = this.floatValue;
        }

        boolean flag1 = this.pieceLayout.merged();
        boolean flag2 = !this.pieceLayout.headerHidden();
        boolean flag3 = flag2 && !this.pieceLayout.headerBottom();
        boolean flag4 = this.pieceLayout.iconRight();
        float f5 = this.priv_lal();
        if (this.floatValue4 < 0.0F) {
            this.floatValue4 = flag1 ? 1.0F : 0.0F;
        }

        this.floatValue4 = Math.clamp(this.floatValue4 + (flag1 ? f3 : -f3) / 0.42F, 0.0F, 1.0F);
        float f6 = priv_bbal(this.floatValue4);
        float f7 = var1.animate("thud:cardY", flag3 ? priv_aaal(20.0F + f5, 23.0F, f6) : 0.0F, 0.34, 0.9);
        float f8 = var1.animate("thud:rowY", flag3 ? priv_aaal(0.0F, 2.0F, f6) : priv_aaal(38.0F + f5, 37.0F, f6), 0.34, 0.9);
        float f9 = Math.clamp(var1.animate("thud:side", flag4 ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
        float f10 = flag4 ? var2 - 5.0F - 28.0F : 5.0F;
        float f11 = flag4 ? 8.0F : 40.0F;
        float f12 = priv_aaal(5.0F, var2 - 5.0F - 28.0F, f9);
        float f13 = priv_aaal(40.0F, 8.0F, f9);
        float f14 = priv_aaal(var2 - 8.0F, var2 - 5.0F - 28.0F - 7.0F, f9);
        float f15 = f14 - f13;
        float f16 = (float)Math.sin((double)f9 * Math.PI);
        float f17 = var1.getAlpha;
        float f18 = flag2 ? Math.max(0.0F, Math.min(f7, f8 - (flag3 ? 2.0F : 0.0F))) : f7;
        float f19 = flag2 ? Math.max(f7 + 38.0F, f8 + 20.0F + (flag3 ? 0.0F : 4.0F)) : f7 + 38.0F;
        float f20 = f7 + (f18 - f7) * f6;
        float f21 = f7 + 38.0F + (f19 - f7 - 38.0F) * f6;
        priv_tam(var1, 0.0F, f20, var2, f21 - f20, 8.0F, PieceStyle.tileFill(), f17);
        Spring spring = var1.spring("punch", 0.0, 0.36, 0.38).setOwner(0.0);
        Spring spring1 = var1.spring("shake_x", 0.0, 0.26, 0.32).setOwner(0.0);
        Spring spring2 = var1.spring("shake_y", 0.0, 0.26, 0.32).setOwner(0.0);
        if (this.priv_fal(livingentity)) {
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
            spring.push(-12.0);
            spring1.push((threadlocalrandom.nextBoolean() ? 1.0 : -1.0) * (10.0 + threadlocalrandom.nextDouble(6.0)));
            spring2.push((threadlocalrandom.nextDouble() - 0.5) * 12.0);
            this.priv_pal((flag4 ? var2 - 5.0F - 28.0F : 5.0F) + 14.0F, f7 + 5.0F + 14.0F);
        }

        float f43 = 1.0F + (float)Math.sin((double)j / 900.0) * 0.012F;
        float f22 = Math.max(0.6F, (1.0F + spring.getFloat() * 0.25F) * f43 * (1.0F - 0.22F * f16));
        float f23 = 28.0F * f22;
        float f24 = f12 + (28.0F - f23) / 2.0F + spring1.getFloat() * 0.25F;
        float f25 = f7 + 5.0F + (28.0F - f23) / 2.0F + spring2.getFloat() * 0.25F;
        if (!flag && livingentity != null && !(livingentity instanceof AbstractClientPlayerEntity) && var1.getAlpha > 0.5F) {
            PieceStyle.rr(var1.penalizedPathLength, f24, f25, f23, f23, 6.0F, PieceStyle.chipFill(), var1.getAlpha);
            priv_gal(var1, livingentity, f24, f25, f23);
        } else {
            Identifier identifier = !flag && livingentity instanceof AbstractClientPlayerEntity abstractclientplayerentity
                ? abstractclientplayerentity.getSkin().body().texturePath()
                : DefaultSkinHelper.getTexture();
            var1.face(identifier, f24, f25, f23, 6.0F);
        }

        float f44 = Math.min(0.4F, Math.abs(spring.getFloat()) * 1.1F);
        if (f44 > 0.01F) {
            PieceStyle.rr(var1.penalizedPathLength, f24, f25, f23, f23, 6.0F, -50373, f44 * var1.getAlpha);
        }

        this.priv_wal(var1, f3);
        boolean flag7 = this.health.get() == TargetHudModule.Mode_gt.RING;
        boolean flag5 = this.distance.isOn();
        int k = PieceStyle.A();
        boolean flag6 = PieceStyle.isLiquidGlass();
        int l = flag6 ? -1250062 : k;
        int i1 = flag6 ? HudColors.lerp(k, -1250062, 0.3F) : k;
        int j1 = HudColors.lerp(-1250062, -7631975, 0.45F);
        if (flag7) {
            f13 += 31.0F * f9;
            f14 -= 31.0F * (1.0F - f9);
            float f26 = flag5 ? f7 + 13.5F : f7 + 19.0F;
            PieceStyle.txt(var1.penalizedPathLength, var1, s, f13, f26, 13.5F, -1250062, true, 0);
            if (flag5) {
                PieceStyle.txt(var1.penalizedPathLength, var1, priv_nal(var1, livingentity), f13, f7 + 25.5F, 10.5F, j1, false, 0);
            }

            float f27 = priv_aaal(var2 - 8.0F - 12.5F, 20.5F, f9);
            float f28 = f7 + 19.0F;
            var1.ring(f27, f28, 12.5F, 2.5F, 0.0F, i1, PieceStyle.trackFill());
            if (this.floatValue3 > this.floatValue) {
                var1.ring(f27, f28, 12.5F, 2.5F, this.floatValue3, 1442840575, 0);
            }

            var1.ring(f27, f28, 12.5F, 2.5F, this.floatValue, i1, 0);
            if (this.floatValue2 > 0.005F) {
                var1.ring(f27, f28, 16.0F, 1.5F, this.floatValue2, -670398, 0);
            }

            PieceStyle.txt(var1.penalizedPathLength, var1, String.valueOf(Math.round(f)), f27, f28, 10.5F, l, true, 2);
        } else {
            float f45 = f7 + (flag5 ? 11.5F : 14.0F);
            PieceStyle.txt(var1.penalizedPathLength, var1, s, f13, f45, 13.5F, -1250062, true, 0);
            String s1 = String.format(Locale.ROOT, "%.1f", f);
            PieceStyle.txt(var1.penalizedPathLength, var1, s1, f14, f45, 13.5F, l, true, 1);
            if (flag5) {
                PieceStyle.txt(var1.penalizedPathLength, var1, priv_nal(var1, livingentity), f13, f7 + 21.5F, 10.5F, j1, false, 0);
            }

            float f48 = f7 + (flag5 ? 28.0F : 24.0F);
            PieceStyle.rr(var1.penalizedPathLength, f13, f48, f15, 4.0F, 2.0F, PieceStyle.trackFill());
            if (this.floatValue3 > this.floatValue) {
                PieceStyle.rr(var1.penalizedPathLength, f13, f48, f15 * this.floatValue3, 4.0F, 2.0F, 1442840575);
            }

            if (this.floatValue > 0.005F) {
                PieceStyle.rr(var1.penalizedPathLength, f13, f48, f15 * this.floatValue, 4.0F, 2.0F, i1);
            }

            if (this.floatValue2 > 0.005F) {
                float f29 = f15 * this.floatValue2;
                PieceStyle.rr(var1.penalizedPathLength, f13 + f15 - f29, f48, f29, 4.0F, 2.0F, -670398);
            }
        }

        float f46 = var2 - 5.0F - 28.0F - 7.0F - 8.0F;
        this.pieceLayout.piece(var1, "icon", f10, f7 + 5.0F, 28.0F, 28.0F);
        this.pieceLayout.piece(var1, "col0", f11, f7 + 4.0F, f46, 30.0F);
        float f47 = flag4 ? f11 + f46 : f10 + 28.0F;
        float f49 = Math.max(8.0F, Math.abs(f11 - (f10 + 28.0F)));
        this.pieceLayout.piece(var1, "sep:text", f47 - 1.0F, f7, f49, 38.0F);
        if (flag2) {
            boolean flag8 = this.pieceLayout.rowMerged();
            int[] aint = PieceLayout.visible(
                this.pieceLayout.order(EQUIPMENT_SLOTS.length), new boolean[]{true, true, true, true, this.mainHand.isOn(), this.offHand.isOn()}
            );
            int k1 = aint.length;
            float f30 = Math.clamp(var1.animate("thud:rowMerge", flag8 ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
            float f31 = Math.min(3.0F + 4.0F * (1.0F - f30), (var2 - 8.0F - (float)k1 * 20.0F) / (float)(k1 - 1));
            float f32 = (float)k1 * 20.0F + (float)(k1 - 1) * f31;
            float f33 = var2 / 2.0F - f32 / 2.0F;
            float f34 = Math.max(0.0F, f33 - 4.0F);
            float f35 = Math.min(var2 - f34, f32 + 8.0F);
            float f36 = Math.clamp((f6 - 0.45F) / 0.55F, 0.0F, 1.0F);
            float f37 = 1.0F - f36 * f36 * (3.0F - 2.0F * f36);
            if (f37 > 0.01F) {
                float f38 = Math.clamp(f6 / 0.5F, 0.0F, 1.0F);
                float f39 = Math.max(f30, f38 * f38 * (3.0F - 2.0F * f38));
                float f40 = 1.0F - f37;
                priv_aam(var1, priv_aaal(f34, 0.0F, f40), priv_aaal(f35, var2, f40), f33, f8, k1, f31, f39, f17 * f37);
            }

            if (flag8 && !flag1) {
                this.pieceLayout.piece(var1, "sep:row", f34 - 6.0F, f8, 12.0F, 20.0F);
            }

            this.pieceLayout.items(EQUIPMENT_SLOTS.length);

            for (int l1 = 0; l1 < k1; l1++) {
                int i2 = aint[l1];
                float f50 = f33 + var1.animate("thud:slot" + i2, (float)l1, 0.34, 0.9) * (20.0F + f31);
                ItemStack itemstack = !flag && livingentity != null ? livingentity.getEquippedStack(EQUIPMENT_SLOTS[i2]) : ItemStack.EMPTY;
                if (itemstack != null && !itemstack.isEmpty()) {
                    var1.slotItem(itemstack, f50, f8, 20.0F);
                } else if (HudLayout.editing()) {
                    var1.slotItem(priv_yal(EQUIPMENT_SLOTS[i2]), f50, f8, 20.0F);
                } else {
                    PieceStyle.missing(var1, this.pieceLayout, f50, f8, 20.0F, 20.0F);
                }

                float f41 = f33 + (float)l1 * (20.0F + f31);
                this.pieceLayout.piece(var1, "item" + i2, f41, f8, 20.0F, 20.0F);
                if (l1 < k1 - 1 && !flag1) {
                    float f42 = f41 + 20.0F + f31 / 2.0F;
                    this.pieceLayout.piece(var1, "sep:row", f42 - 6.0F, f8, Math.max(f31 + 6.0F, 12.0F), 20.0F);
                }
            }

            this.pieceLayout.piece(var1, "header", f33, f8, f32, 20.0F);
            this.pieceLayout.piece(var1, "sep:0", var2 / 4.0F, Math.min(f7, f8) + (flag3 ? 20.0F : 38.0F) - 3.0F, var2 / 2.0F, Math.max(f5, 8.0F));
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        boolean flag = this.pieceLayout.merged();
        float f = this.pieceLayout.headerHidden() ? 38.0F : (flag ? 61.0F : 38.0F + this.priv_lal() + 20.0F);
        return new Measure(this.priv_mal(var1), f);
    }

    private float priv_lal() {
        return this.pieceLayout.merged() ? 0.0F : 2.0F;
    }

    private float priv_mal(HudContext var1) {
        LivingEntity livingentity = this.priv_oal(var1);
        String s = livingentity == null ? "ndv5x63v" : NameProtect.apply(livingentity.getName().getString());
        float f = livingentity == null ? 20.0F : NameTag.get().displayedHealth(livingentity)[2];
        float f1 = PieceStyle.measureText(var1, s, 13.5F, true);
        float f2 = this.distance.isOn() ? PieceStyle.measureText(var1, priv_nal(var1, livingentity), 10.5F, false) : 0.0F;
        if (this.health.get() == TargetHudModule.Mode_gt.RING) {
            return Math.max(140.0F, 79.0F + Math.max(f1, f2));
        } else {
            String s1 = String.format(Locale.ROOT, "%.1f", f);
            float f3 = f1 + 6.0F + PieceStyle.measureText(var1, s1, 13.5F, true);
            return Math.max(140.0F, 48.0F + Math.max(f3, f2));
        }
    }

    private static String priv_nal(HudContext var0, LivingEntity var1) {
        float f = var1 != null && var0 != null && var0.mc.player != null && var1 != var0.mc.player ? var0.mc.player.distanceTo(var1) : 3.0F;
        return I18n.translate("zelesta.hud.target_hud.distance_label", new Object[]{String.format(Locale.ROOT, "%.1f", f)});
    }

    private void priv_wal(HudContext var1, float var2) {
        float f = (float)Math.exp((double)(-2.4F * var2));

        for (TargetHudModule.Inner_ee targethudmodule$inner_ee : this.innerEes) {
            if (targethudmodule$inner_ee != null && targethudmodule$inner_ee.alive) {
                targethudmodule$inner_ee.age += var2;
                if (targethudmodule$inner_ee.age >= targethudmodule$inner_ee.life) {
                    targethudmodule$inner_ee.alive = false;
                } else {
                    targethudmodule$inner_ee.velocityX *= f;
                    targethudmodule$inner_ee.velocityY = targethudmodule$inner_ee.velocityY * f + 12.0F * var2;
                    targethudmodule$inner_ee.x = targethudmodule$inner_ee.x + targethudmodule$inner_ee.velocityX * var2;
                    targethudmodule$inner_ee.y = targethudmodule$inner_ee.y + targethudmodule$inner_ee.velocityY * var2;
                    float f1 = 1.0F - targethudmodule$inner_ee.age / targethudmodule$inner_ee.life;
                    float f2 = 0.7F + 0.3F * (float)Math.sin((double)(targethudmodule$inner_ee.age * 32.0F + targethudmodule$inner_ee.seed));
                    float f3 = f1 * f1 * f2 * var1.getAlpha;
                    int i = targethudmodule$inner_ee.accent ? PieceStyle.A() : -1;
                    float f4 = targethudmodule$inner_ee.size * 3.4F;
                    PieceStyle.rr(
                        var1.penalizedPathLength,
                        targethudmodule$inner_ee.x - f4 / 2.0F,
                        targethudmodule$inner_ee.y - f4 / 2.0F,
                        f4,
                        f4,
                        f4 / 2.0F,
                        i,
                        f3 * 0.28F
                    );
                    PieceStyle.rr(
                        var1.penalizedPathLength,
                        targethudmodule$inner_ee.x - targethudmodule$inner_ee.size / 2.0F,
                        targethudmodule$inner_ee.y - targethudmodule$inner_ee.size / 2.0F,
                        targethudmodule$inner_ee.size,
                        targethudmodule$inner_ee.size,
                        targethudmodule$inner_ee.size / 2.0F,
                        i,
                        f3
                    );
                }
            }
        }
    }

    private static float priv_aaal(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * var2;
    }

    private static float priv_bbal(float var0) {
        return var0 < 0.5F ? 4.0F * var0 * var0 * var0 : 1.0F - (float)Math.pow((double)(-2.0F * var0 + 2.0F), 3.0) / 2.0F;
    }

    private boolean priv_fal(LivingEntity var1) {
        if (var1 == null) {
            this.livingEntity2 = null;
            this.intValue = 0;
            long i = System.currentTimeMillis();
            if (i < this.longValue2) {
                return false;
            } else {
                this.longValue2 = i + 2200L;
                return true;
            }
        } else {
            boolean flag = var1 == this.livingEntity2 && var1.hurtTime > this.intValue;
            this.livingEntity2 = var1;
            this.intValue = var1.hurtTime;
            return flag;
        }
    }

    private LivingEntity priv_oal(HudContext var1) {
        LivingEntity livingentity = TargetTracker.owner(4000L, true);
        if (livingentity != null) {
            return livingentity;
        } else {
            return var1 != null && var1.preview && var1.mc.player != null ? var1.mc.player : null;
        }
    }

    private static void priv_gal(HudContext var0, LivingEntity var1, float var2, float var3, float var4) {
        Matrix4f matrix4f = GuiPrimitives.pose(var0.penalizedPathLength);
        Vector3f vector3f = matrix4f.transformPosition(new Vector3f(var2, var3, 0.0F));
        Vector3f vector3f1 = matrix4f.transformPosition(new Vector3f(var2 + var4, var3 + var4, 0.0F));
        float f = vector3f1.x - vector3f.x;
        if (!(f < 2.0F)) {
            float f1 = Math.max(0.01F, var1.getScale());
            float f2 = (var1.getStandingEyeHeight() + 0.05F - var1.getHeight() / 2.0F) / f1;
            float f3 = f * 0.95F / Math.clamp(var1.getWidth(), 0.5F, 1.4F);
            int i = Math.round(vector3f.x);
            int j = Math.round(vector3f.y);
            if (Math.abs(f - (float)intValue2) > 0.75F) {
                intValue2 = Math.round(f);
            }

            int k = i + intValue2;
            int l = j + intValue2;
            InventoryScreen.drawEntity(var0.penalizedPathLength, i, j, k, l, Math.round(f3 * f1), f2, (float)(i + k) / 2.0F, (float)(j + l) / 2.0F, var1);
        }
    }

    private void priv_pal(float var1, float var2) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        int i = 0;

        for (int j = 0; j < 40 && i < 9; j++) {
            if (this.innerEes[j] == null || !this.innerEes[j].alive) {
                TargetHudModule.Inner_ee targethudmodule$inner_ee = this.innerEes[j] == null
                    ? (this.innerEes[j] = new TargetHudModule.Inner_ee())
                    : this.innerEes[j];
                double d0 = threadlocalrandom.nextDouble() * Math.PI * 2.0;
                float f = 26.0F + threadlocalrandom.nextFloat() * 48.0F;
                targethudmodule$inner_ee.x = var1 + (float)Math.cos(d0) * 9.0F;
                targethudmodule$inner_ee.y = var2 + (float)Math.sin(d0) * 9.0F;
                targethudmodule$inner_ee.velocityX = (float)Math.cos(d0) * f;
                targethudmodule$inner_ee.velocityY = (float)Math.sin(d0) * f - 8.0F;
                targethudmodule$inner_ee.age = 0.0F;
                targethudmodule$inner_ee.life = 0.45F + threadlocalrandom.nextFloat() * 0.45F;
                targethudmodule$inner_ee.size = 1.0F + threadlocalrandom.nextFloat() * 1.5F;
                targethudmodule$inner_ee.seed = threadlocalrandom.nextFloat() * 6.28F;
                targethudmodule$inner_ee.accent = threadlocalrandom.nextBoolean();
                targethudmodule$inner_ee.alive = true;
                i++;
            }
        }
    }

    private static void priv_bam(HudContext var0, float var1, float var2, float var3, Corners var4, int var5) {
        PieceStyle.drawHudGlass(var0, var1, var2, var3, 20.0F, var4);
        if (!PieceStyle.isLiquidGlass()) {
            HudDraw.fill(var0.penalizedPathLength, var1, var2, var3, 20.0F, var4, var5, var5, var5, var5, var0.getAlpha);
        }
    }

    private static ItemStack priv_yal(EquipmentSlot var0) {
        return new ItemStack(switch (var0) {
            case HEAD -> Items.DIAMOND_HELMET;
            case CHEST -> Items.DIAMOND_CHESTPLATE;
            case LEGS -> Items.DIAMOND_LEGGINGS;
            case FEET -> Items.DIAMOND_BOOTS;
            case MAINHAND -> Items.DIAMOND_SWORD;
            default -> Items.TOTEM_OF_UNDYING;
        });
    }

    private static void priv_aam(HudContext var0, float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8) {
        float f = var0.getAlpha;
        var0.getAlpha = var8;
        boolean flag = PieceStyle.isLiquidGlass();
        float f1 = flag ? PieceStyle.glassRadius(20.0F, 20.0F) : 6.0F;
        float f2 = flag ? PieceStyle.glassRadius(var2, 20.0F) : 8.0F;
        if (var7 >= (flag ? 1.0F : 0.985F)) {
            priv_bam(var0, var1, var4, var2, Corners.round(f2), PieceStyle.tileFill());
        } else {
            float f3 = f1 * (1.0F - var7);
            float f4 = priv_aaal(f1, f2, var7);
            float f5 = (var3 - var1) * var7;
            float f6 = (var1 + var2 - var3 - (float)var5 * 20.0F - (float)(var5 - 1) * var6) * var7;
            int i = HudColors.lerp(PieceStyle.chipFill(), PieceStyle.tileFill(), var7);

            for (int j = 0; j < var5; j++) {
                boolean flag1 = j == 0;
                boolean flag2 = j == var5 - 1;
                float f7 = (var6 + (flag ? 2.0F : 0.0F)) * 0.5F * var7;
                float f8 = flag1 ? f5 : f7;
                float f9 = flag2 ? f6 : f7;
                CornerShape cornershape = CornerShape.round(flag1 ? f4 : f3);
                CornerShape cornershape1 = CornerShape.round(flag2 ? f4 : f3);
                priv_bam(
                    var0, var3 + (float)j * (20.0F + var6) - f8, var4, 20.0F + f8 + f9, new Corners(cornershape, cornershape1, cornershape1, cornershape), i
                );
            }
        }

        var0.getAlpha = f;
    }

    private static void priv_tam(HudContext var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        float f = var0.getAlpha;
        var0.getAlpha = var7;
        PieceStyle.drawHudGlass(var0, var1, var2, var3, var4, var5);
        var0.getAlpha = f;
        PieceStyle.rr(var0.penalizedPathLength, var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public float[] trackedPosition(HudContext var1, float var2, float var3, float var4, float var5) {
        if (!this.track.isOn()) {
            return null;
        } else {
            LivingEntity livingentity = TargetTracker.owner(4000L, true);
            if (livingentity == null) {
                if (this.presence.getFloat() <= 0.01F) {
                    this.floatValues = null;
                    this.livingEntity = null;
                }

                return this.floatValues != null ? this.floatValues : new float[]{-var2 - 500.0F, -var3 - 500.0F};
            } else {
                Vec3d vec3d = livingentity.getLerpedPos(var1.partialTick);
                Vec3d vec3d1 = vec3d.add(0.0, (double)livingentity.getHeight() * 0.5, 0.0);
                float[] afloat = ScreenProjection.project(vec3d1, var4, var5);
                if (afloat == null) {
                    afloat = ScreenProjection.project(vec3d.add(0.0, (double)livingentity.getHeight() * 0.8, 0.0), var4, var5);
                }

                if (afloat == null) {
                    afloat = ScreenProjection.project(vec3d.add(0.0, (double)livingentity.getHeight() * 0.2, 0.0), var4, var5);
                }

                if (afloat == null) {
                    if (this.floatValues != null) {
                        float f2 = this.floatValues[0] < var4 / 2.0F ? -var2 - 100.0F : var4 + 100.0F;
                        return new float[]{f2, this.floatValues[1]};
                    } else {
                        return new float[]{-var2 - 500.0F, -var3 - 500.0F};
                    }
                } else {
                    float f = afloat[0] + 10.0F;
                    float f1 = afloat[1] - var3 / 2.0F;
                    boolean flag = ScreenProjection.isInFront(vec3d1);
                    if (flag && afloat[0] >= 0.0F && afloat[0] <= var4 && f + var2 > var4 - 16.0F) {
                        f = afloat[0] - var2 - 10.0F;
                    }

                    float[] afloat1 = new float[]{f, f1};
                    if (this.livingEntity != livingentity) {
                        this.livingEntity = livingentity;
                        this.snapPosition(f, f1);
                    }

                    this.floatValues = afloat1;
                    return this.floatValues;
                }
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return TargetTracker.owner(4000L, true) != null;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ee {
        public float x;
        public float y;
        public float velocityX;
        public float velocityY;
        public float age;
        public float life;
        public float size;
        public float seed;
        public boolean accent;
        public boolean alive;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_gt {
        BAR,
        RING;
    }
}
