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
    private static final float FLOAT_VALUE_91 = 140.0F;
    private static final float FLOAT_VALUE_92 = 38.0F;
    private static final float FLOAT_VALUE_93 = 20.0F;
    private static final float FLOAT_VALUE_94 = 3.0F;
    private static final float FLOAT_VALUE_95 = 0.42F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };
    private static final float FLOAT_VALUE_96 = 5.0F;
    private static final float FLOAT_VALUE_97 = 5.0F;
    private static final float FLOAT_VALUE_98 = 28.0F;
    private static final double DOUBLE_VALUE_4 = 12.0;
    private static final float FLOAT_VALUE_99 = 0.4F;
    private static final int INT_VALUE_11 = -50373;
    private static final int INT_VALUE_12 = -670398;
    private static final long LONG_VALUE_9 = 2200L;
    private static final int INT_VALUE_13 = 40;
    private static final int INT_VALUE_14 = 9;
    private static final float FLOAT_VALUE_100 = 2.4F;
    private static final float FLOAT_VALUE_101 = 12.0F;
    private static final float FLOAT_VALUE_102 = 10.0F;
    private static final String NDV5X63V = "ndv5x63v";
    private static final float FLOAT_VALUE_103 = 13.5F;
    private static final float FLOAT_VALUE_104 = 48.0F;
    private static final float FLOAT_VALUE_105 = 6.0F;
    private static final float FLOAT_VALUE_106 = 10.5F;
    private static final float FLOAT_VALUE_107 = 12.5F;
    private static final float FLOAT_VALUE_108 = 2.5F;
    private static final float FLOAT_VALUE_109 = 31.0F;
    private static final float FLOAT_VALUE_110 = 10.5F;
    private static final float FLOAT_VALUE_111 = 3.0F;
    private final HudBooleanSetting track = this.add(new HudBooleanSetting("track", false));
    private final HudBooleanSetting mainHand = this.add(new HudBooleanSetting("main_hand", false));
    private final HudBooleanSetting offHand = this.add(new HudBooleanSetting("off_hand", false));
    private final HudModeSetting<TargetHudModule.Mode_gt> health = this.add(new HudModeSetting<>("health", TargetHudModule.Mode_gt.BAR));
    private final HudBooleanSetting distance = this.add(new HudBooleanSetting("distance", false));
    private final PieceLayout pieceLayout13;
    private float[] floatValues5;
    private LivingEntity livingEntity;
    private float progress2 = 1.0F;
    private float progress3 = 0.0F;
    private float progress4 = 1.0F;
    private float floatValue15 = -1.0F;
    private long lastTime15 = System.nanoTime();
    private final TargetHudModule.Inner_ee[] innerEes = new TargetHudModule.Inner_ee[40];
    private LivingEntity livingEntity2;
    private int hurtTime;
    private long longValue4;
    private static int deltaX;

    public TargetHudModule() {
        super("target_hud", false, HudAnchor.CENTER, 16.0F, 10.0F);
        this.pieceLayout13 = this.pieces()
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
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        LivingEntity player = this.displayedTarget(hud);
        boolean flag = player == null;
        String text = flag ? "ndv5x63v" : NameProtect.apply(player.getName().getString());
        float[] afloat = flag ? null : NameTag.get().displayedHealth(player);
        float f = flag ? 20.0F : afloat[0];
        float f1 = flag ? 20.0F : afloat[2];
        float clamped = Math.clamp(f / f1, 0.0F, 1.0F);
        long now = System.nanoTime();
        float clamped2 = Math.clamp((float)(now - this.lastTime15) / 1.0E9F, 0.001F, 0.1F);
        this.lastTime15 = now;
        long now2 = System.currentTimeMillis();
        this.progress2 = this.progress2 + (clamped - this.progress2) * Math.min(1.0F, clamped2 * 14.0F);
        float clamped3 = flag ? 0.0F : Math.clamp(player.getAbsorptionAmount() / f1, 0.0F, 1.0F);
        this.progress3 = this.progress3 + (clamped3 - this.progress3) * Math.min(1.0F, clamped2 * 14.0F);
        if (this.progress2 < this.progress4) {
            this.progress4 = this.progress4 + (this.progress2 - this.progress4) * Math.min(1.0F, clamped2 * 4.5F);
        } else {
            this.progress4 = this.progress2;
        }

        boolean merged = this.pieceLayout13.merged();
        boolean flag2 = !this.pieceLayout13.headerHidden();
        boolean flag3 = flag2 && !this.pieceLayout13.headerBottom();
        boolean iconRight = this.pieceLayout13.iconRight();
        float cellGap = this.cellGap();
        if (this.floatValue15 < 0.0F) {
            this.floatValue15 = merged ? 1.0F : 0.0F;
        }

        this.floatValue15 = Math.clamp(this.floatValue15 + (merged ? clamped2 : -clamped2) / 0.42F, 0.0F, 1.0F);
        float progress = easeInOutCubic(this.floatValue15);
        float y = hud.animate("thud:cardY", flag3 ? lerp(20.0F + cellGap, 23.0F, progress) : 0.0F, 0.34, 0.9);
        float y2 = hud.animate("thud:rowY", flag3 ? lerp(0.0F, 2.0F, progress) : lerp(38.0F + cellGap, 37.0F, progress), 0.34, 0.9);
        float progress2 = Math.clamp(hud.animate("thud:side", iconRight ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
        float x = iconRight ? innerWidth - 5.0F - 28.0F : 5.0F;
        float x2 = iconRight ? 8.0F : 40.0F;
        float f12 = lerp(5.0F, innerWidth - 5.0F - 28.0F, progress2);
        float x3 = lerp(40.0F, 8.0F, progress2);
        float x4 = lerp(innerWidth - 8.0F, innerWidth - 5.0F - 28.0F - 7.0F, progress2);
        float deltaX = x4 - x3;
        float sin = (float)Math.sin((double)progress2 * Math.PI);
        float getAlpha = hud.getAlpha;
        float f18 = flag2 ? Math.max(0.0F, Math.min(y, y2 - (flag3 ? 2.0F : 0.0F))) : y;
        float f19 = flag2 ? Math.max(y + 38.0F, y2 + 20.0F + (flag3 ? 0.0F : 4.0F)) : y + 38.0F;
        float y3 = y + (f18 - y) * progress;
        float f21 = y + 38.0F + (f19 - y - 38.0F) * progress;
        drawGlassPanel(hud, 0.0F, y3, innerWidth, f21 - y3, 8.0F, PieceStyle.tileFill(), getAlpha);
        Spring spring = hud.spring("punch", 0.0, 0.36, 0.38).setOwner(0.0);
        Spring spring2 = hud.spring("shake_x", 0.0, 0.26, 0.32).setOwner(0.0);
        Spring spring3 = hud.spring("shake_y", 0.0, 0.26, 0.32).setOwner(0.0);
        if (this.updateHurtState(player)) {
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            spring.push(-12.0);
            spring2.push((threadLocalRandom.nextBoolean() ? 1.0 : -1.0) * (10.0 + threadLocalRandom.nextDouble(6.0)));
            spring3.push((threadLocalRandom.nextDouble() - 0.5) * 12.0);
            this.spawnParticles((iconRight ? innerWidth - 5.0F - 28.0F : 5.0F) + 14.0F, y + 5.0F + 14.0F);
        }

        float f43 = 1.0F + (float)Math.sin((double)now2 / 900.0) * 0.012F;
        float f22 = Math.max(0.6F, (1.0F + spring.getFloat() * 0.25F) * f43 * (1.0F - 0.22F * sin));
        float width = 28.0F * f22;
        float x5 = f12 + (28.0F - width) / 2.0F + spring2.getFloat() * 0.25F;
        float y4 = y + 5.0F + (28.0F - width) / 2.0F + spring3.getFloat() * 0.25F;
        if (!flag && player != null && !(player instanceof AbstractClientPlayerEntity) && hud.getAlpha > 0.5F) {
            PieceStyle.rr(hud.penalizedPathLength, x5, y4, width, width, 6.0F, PieceStyle.chipFill(), hud.getAlpha);
            drawTargetModel(hud, player, x5, y4, width);
        } else {
            Identifier skinTexture = !flag && player instanceof AbstractClientPlayerEntity player2
                ? player2.getSkin().body().texturePath()
                : DefaultSkinHelper.getTexture();
            hud.face(skinTexture, x5, y4, width, 6.0F);
        }

        float f44 = Math.min(0.4F, Math.abs(spring.getFloat()) * 1.1F);
        if (f44 > 0.01F) {
            PieceStyle.rr(hud.penalizedPathLength, x5, y4, width, width, 6.0F, -50373, f44 * hud.getAlpha);
        }

        this.updateParticles(hud, clamped2);
        boolean flag7 = this.health.get() == TargetHudModule.Mode_gt.RING;
        boolean isOn = this.distance.isOn();
        int from = PieceStyle.A();
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        int from2 = isLiquidGlass ? -1250062 : from;
        int color = isLiquidGlass ? HudColors.lerp(from, -1250062, 0.3F) : from;
        int color2 = HudColors.lerp(-1250062, -7631975, 0.45F);
        if (flag7) {
            x3 += 31.0F * progress2;
            x4 -= 31.0F * (1.0F - progress2);
            float centerY = isOn ? y + 13.5F : y + 19.0F;
            PieceStyle.txt(hud.penalizedPathLength, hud, text, x3, centerY, 13.5F, -1250062, true, 0);
            if (isOn) {
                PieceStyle.txt(hud.penalizedPathLength, hud, distanceText(hud, player), x3, y + 25.5F, 10.5F, color2, false, 0);
            }

            float x6 = lerp(innerWidth - 8.0F - 12.5F, 20.5F, progress2);
            float centerY2 = y + 19.0F;
            hud.ring(x6, centerY2, 12.5F, 2.5F, 0.0F, color, PieceStyle.trackFill());
            if (this.progress4 > this.progress2) {
                hud.ring(x6, centerY2, 12.5F, 2.5F, this.progress4, 1442840575, 0);
            }

            hud.ring(x6, centerY2, 12.5F, 2.5F, this.progress2, color, 0);
            if (this.progress3 > 0.005F) {
                hud.ring(x6, centerY2, 16.0F, 1.5F, this.progress3, -670398, 0);
            }

            PieceStyle.txt(hud.penalizedPathLength, hud, String.valueOf(Math.round(f)), x6, centerY2, 10.5F, from2, true, 2);
        } else {
            float centerY = y + (isOn ? 11.5F : 14.0F);
            PieceStyle.txt(hud.penalizedPathLength, hud, text, x3, centerY, 13.5F, -1250062, true, 0);
            String text2 = String.format(Locale.ROOT, "%.1f", f);
            PieceStyle.txt(hud.penalizedPathLength, hud, text2, x4, centerY, 13.5F, from2, true, 1);
            if (isOn) {
                PieceStyle.txt(hud.penalizedPathLength, hud, distanceText(hud, player), x3, y + 21.5F, 10.5F, color2, false, 0);
            }

            float y5 = y + (isOn ? 28.0F : 24.0F);
            PieceStyle.rr(hud.penalizedPathLength, x3, y5, deltaX, 4.0F, 2.0F, PieceStyle.trackFill());
            if (this.progress4 > this.progress2) {
                PieceStyle.rr(hud.penalizedPathLength, x3, y5, deltaX * this.progress4, 4.0F, 2.0F, 1442840575);
            }

            if (this.progress2 > 0.005F) {
                PieceStyle.rr(hud.penalizedPathLength, x3, y5, deltaX * this.progress2, 4.0F, 2.0F, color);
            }

            if (this.progress3 > 0.005F) {
                float width2 = deltaX * this.progress3;
                PieceStyle.rr(hud.penalizedPathLength, x3 + deltaX - width2, y5, width2, 4.0F, 2.0F, -670398);
            }
        }

        float width2 = innerWidth - 5.0F - 28.0F - 7.0F - 8.0F;
        this.pieceLayout13.piece(hud, "icon", x, y + 5.0F, 28.0F, 28.0F);
        this.pieceLayout13.piece(hud, "col0", x2, y + 4.0F, width2, 30.0F);
        float f47 = iconRight ? x2 + width2 : x + 28.0F;
        float width3 = Math.max(8.0F, Math.abs(x2 - (x + 28.0F)));
        this.pieceLayout13.piece(hud, "sep:text", f47 - 1.0F, y, width3, 38.0F);
        if (flag2) {
            boolean rowMerged = this.pieceLayout13.rowMerged();
            int[] aint = PieceLayout.visible(
                this.pieceLayout13.order(EQUIPMENT_SLOTS.length), new boolean[]{true, true, true, true, this.mainHand.isOn(), this.offHand.isOn()}
            );
            int k1 = aint.length;
            float clamped4 = Math.clamp(hud.animate("thud:rowMerge", rowMerged ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
            float f31 = Math.min(3.0F + 4.0F * (1.0F - clamped4), (innerWidth - 8.0F - (float)k1 * 20.0F) / (float)(k1 - 1));
            float width4 = (float)k1 * 20.0F + (float)(k1 - 1) * f31;
            float x6 = innerWidth / 2.0F - width4 / 2.0F;
            float f34 = Math.max(0.0F, x6 - 4.0F);
            float f35 = Math.min(innerWidth - f34, width4 + 8.0F);
            float clamped5 = Math.clamp((progress - 0.45F) / 0.55F, 0.0F, 1.0F);
            float f37 = 1.0F - clamped5 * clamped5 * (3.0F - 2.0F * clamped5);
            if (f37 > 0.01F) {
                float clamped6 = Math.clamp(progress / 0.5F, 0.0F, 1.0F);
                float progress3 = Math.max(clamped4, clamped6 * clamped6 * (3.0F - 2.0F * clamped6));
                float progress4 = 1.0F - f37;
                drawTargetPanel(hud, lerp(f34, 0.0F, progress4), lerp(f35, innerWidth, progress4), x6, y2, k1, f31, progress3, getAlpha * f37);
            }

            if (rowMerged && !merged) {
                this.pieceLayout13.piece(hud, "sep:row", f34 - 6.0F, y2, 12.0F, 20.0F);
            }

            this.pieceLayout13.items(EQUIPMENT_SLOTS.length);

            for (int target = 0; target < k1; target++) {
                int i2 = aint[target];
                float x7 = x6 + hud.animate("thud:slot" + i2, (float)target, 0.34, 0.9) * (20.0F + f31);
                ItemStack empty = !flag && player != null ? player.getEquippedStack(EQUIPMENT_SLOTS[i2]) : ItemStack.EMPTY;
                if (empty != null && !empty.isEmpty()) {
                    hud.slotItem(empty, x7, y2, 20.0F);
                } else if (HudLayout.editing()) {
                    hud.slotItem(previewArmorStack(EQUIPMENT_SLOTS[i2]), x7, y2, 20.0F);
                } else {
                    PieceStyle.missing(hud, this.pieceLayout13, x7, y2, 20.0F, 20.0F);
                }

                float x8 = x6 + (float)target * (20.0F + f31);
                this.pieceLayout13.piece(hud, "item" + i2, x8, y2, 20.0F, 20.0F);
                if (target < k1 - 1 && !merged) {
                    float f42 = x8 + 20.0F + f31 / 2.0F;
                    this.pieceLayout13.piece(hud, "sep:row", f42 - 6.0F, y2, Math.max(f31 + 6.0F, 12.0F), 20.0F);
                }
            }

            this.pieceLayout13.piece(hud, "header", x6, y2, width4, 20.0F);
            this.pieceLayout13.piece(hud, "sep:0", innerWidth / 4.0F, Math.min(y, y2) + (flag3 ? 20.0F : 38.0F) - 3.0F, innerWidth / 2.0F, Math.max(cellGap, 8.0F));
        }
    }

    @Override
    public Measure measure(HudContext context) {
        boolean merged = this.pieceLayout13.merged();
        float getHeight = this.pieceLayout13.headerHidden() ? 38.0F : (merged ? 61.0F : 38.0F + this.cellGap() + 20.0F);
        return new Measure(this.contentWidth(context), getHeight);
    }

    private float cellGap() {
        return this.pieceLayout13.merged() ? 0.0F : 2.0F;
    }

    private float contentWidth(HudContext hud) {
        LivingEntity player = this.displayedTarget(hud);
        String text = player == null ? "ndv5x63v" : NameProtect.apply(player.getName().getString());
        float f = player == null ? 20.0F : NameTag.get().displayedHealth(player)[2];
        float f1 = PieceStyle.measureText(hud, text, 13.5F, true);
        float f2 = this.distance.isOn() ? PieceStyle.measureText(hud, distanceText(hud, player), 10.5F, false) : 0.0F;
        if (this.health.get() == TargetHudModule.Mode_gt.RING) {
            return Math.max(140.0F, 79.0F + Math.max(f1, f2));
        } else {
            String text2 = String.format(Locale.ROOT, "%.1f", f);
            float f3 = f1 + 6.0F + PieceStyle.measureText(hud, text2, 13.5F, true);
            return Math.max(140.0F, 48.0F + Math.max(f3, f2));
        }
    }

    private static String distanceText(HudContext hud, LivingEntity target) {
        float distance = target != null && hud != null && hud.mc.player != null && target != hud.mc.player ? hud.mc.player.distanceTo(target) : 3.0F;
        return I18n.translate("zelesta.hud.target_hud.distance_label", new Object[]{String.format(Locale.ROOT, "%.1f", distance)});
    }

    private void updateParticles(HudContext hud, float var2) {
        float f = (float)Math.exp((double)(-2.4F * var2));

        for (TargetHudModule.Inner_ee innerEe : this.innerEes) {
            if (innerEe != null && innerEe.alive) {
                innerEe.age += var2;
                if (innerEe.age >= innerEe.life) {
                    innerEe.alive = false;
                } else {
                    innerEe.velocityX *= f;
                    innerEe.velocityY = innerEe.velocityY * f + 12.0F * var2;
                    innerEe.x = innerEe.x + innerEe.velocityX * var2;
                    innerEe.y = innerEe.y + innerEe.velocityY * var2;
                    float f1 = 1.0F - innerEe.age / innerEe.life;
                    float f2 = 0.7F + 0.3F * (float)Math.sin((double)(innerEe.age * 32.0F + innerEe.seed));
                    float alpha = f1 * f1 * f2 * hud.getAlpha;
                    int color = innerEe.accent ? PieceStyle.A() : -1;
                    float width = innerEe.size * 3.4F;
                    PieceStyle.rr(
                        hud.penalizedPathLength,
                        innerEe.x - width / 2.0F,
                        innerEe.y - width / 2.0F,
                        width,
                        width,
                        width / 2.0F,
                        color,
                        alpha * 0.28F
                    );
                    PieceStyle.rr(
                        hud.penalizedPathLength,
                        innerEe.x - innerEe.size / 2.0F,
                        innerEe.y - innerEe.size / 2.0F,
                        innerEe.size,
                        innerEe.size,
                        innerEe.size / 2.0F,
                        color,
                        alpha
                    );
                }
            }
        }
    }

    private static float lerp(float var0, float innerWidth, float progress) {
        return var0 + (innerWidth - var0) * progress;
    }

    private static float easeInOutCubic(float var0) {
        return var0 < 0.5F ? 4.0F * var0 * var0 * var0 : 1.0F - (float)Math.pow((double)(-2.0F * var0 + 2.0F), 3.0) / 2.0F;
    }

    private boolean updateHurtState(LivingEntity target) {
        if (target == null) {
            this.livingEntity2 = null;
            this.hurtTime = 0;
            long now = System.currentTimeMillis();
            if (now < this.longValue4) {
                return false;
            } else {
                this.longValue4 = now + 2200L;
                return true;
            }
        } else {
            boolean flag = target == this.livingEntity2 && target.hurtTime > this.hurtTime;
            this.livingEntity2 = target;
            this.hurtTime = target.hurtTime;
            return flag;
        }
    }

    private LivingEntity displayedTarget(HudContext hud) {
        LivingEntity living = TargetTracker.owner(4000L, true);
        if (living != null) {
            return living;
        } else {
            return hud != null && hud.preview && hud.mc.player != null ? hud.mc.player : null;
        }
    }

    private static void drawTargetModel(HudContext hud, LivingEntity target, float x, float y, float width) {
        Matrix4f matrix = GuiPrimitives.pose(hud.penalizedPathLength);
        Vector3f vector3f = matrix.transformPosition(new Vector3f(x, y, 0.0F));
        Vector3f vector3f2 = matrix.transformPosition(new Vector3f(x + width, y + width, 0.0F));
        float deltaX2 = vector3f2.x - vector3f.x;
        if (!(deltaX2 < 2.0F)) {
            float scale = Math.max(0.01F, target.getScale());
            float f2 = (target.getStandingEyeHeight() + 0.05F - target.getHeight() / 2.0F) / scale;
            float f3 = deltaX2 * 0.95F / Math.clamp(target.getWidth(), 0.5F, 1.4F);
            int x2 = Math.round(vector3f.x);
            int y2 = Math.round(vector3f.y);
            if (Math.abs(deltaX2 - (float)deltaX) > 0.75F) {
                deltaX = Math.round(deltaX2);
            }

            int k = x2 + deltaX;
            int l = y2 + deltaX;
            InventoryScreen.drawEntity(hud.penalizedPathLength, x2, y2, k, l, Math.round(f3 * scale), f2, (float)(x2 + k) / 2.0F, (float)(y2 + l) / 2.0F, target);
        }
    }

    private void spawnParticles(float var1, float var2) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        int i = 0;

        for (int j = 0; j < 40 && i < 9; j++) {
            if (this.innerEes[j] == null || !this.innerEes[j].alive) {
                TargetHudModule.Inner_ee inner = this.innerEes[j] == null
                    ? (this.innerEes[j] = new TargetHudModule.Inner_ee())
                    : this.innerEes[j];
                double d0 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
                float f = 26.0F + threadLocalRandom.nextFloat() * 48.0F;
                inner.x = var1 + (float)Math.cos(d0) * 9.0F;
                inner.y = var2 + (float)Math.sin(d0) * 9.0F;
                inner.velocityX = (float)Math.cos(d0) * f;
                inner.velocityY = (float)Math.sin(d0) * f - 8.0F;
                inner.age = 0.0F;
                inner.life = 0.45F + threadLocalRandom.nextFloat() * 0.45F;
                inner.size = 1.0F + threadLocalRandom.nextFloat() * 1.5F;
                inner.seed = threadLocalRandom.nextFloat() * 6.28F;
                inner.accent = threadLocalRandom.nextBoolean();
                inner.alive = true;
                i++;
            }
        }
    }

    private static void drawTile(HudContext hud, float x, float y, float width, Corners radius, int var5) {
        PieceStyle.drawHudGlass(hud, x, y, width, 20.0F, radius);
        if (!PieceStyle.isLiquidGlass()) {
            HudDraw.fill(hud.penalizedPathLength, x, y, width, 20.0F, radius, var5, var5, var5, var5, hud.getAlpha);
        }
    }

    private static ItemStack previewArmorStack(EquipmentSlot equipmentSlot) {
        return new ItemStack(switch (equipmentSlot) {
            case HEAD -> Items.DIAMOND_HELMET;
            case CHEST -> Items.DIAMOND_CHESTPLATE;
            case LEGS -> Items.DIAMOND_LEGGINGS;
            case FEET -> Items.DIAMOND_BOOTS;
            case MAINHAND -> Items.DIAMOND_SWORD;
            default -> Items.TOTEM_OF_UNDYING;
        });
    }

    private static void drawTargetPanel(HudContext hud, float x, float width, float x2, float y, int var5, float var6, float progress, float getAlpha) {
        float getAlpha2 = hud.getAlpha;
        hud.getAlpha = getAlpha;
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        float f1 = isLiquidGlass ? PieceStyle.glassRadius(20.0F, 20.0F) : 6.0F;
        float radius = isLiquidGlass ? PieceStyle.glassRadius(width, 20.0F) : 8.0F;
        if (progress >= (isLiquidGlass ? 1.0F : 0.985F)) {
            drawTile(hud, x, y, width, Corners.round(radius), PieceStyle.tileFill());
        } else {
            float f3 = f1 * (1.0F - progress);
            float f4 = lerp(f1, radius, progress);
            float f5 = (x2 - x) * progress;
            float f6 = (x + width - x2 - (float)var5 * 20.0F - (float)(var5 - 1) * var6) * progress;
            int i = HudColors.lerp(PieceStyle.chipFill(), PieceStyle.tileFill(), progress);

            for (int j = 0; j < var5; j++) {
                boolean flag1 = j == 0;
                boolean flag2 = j == var5 - 1;
                float f7 = (var6 + (isLiquidGlass ? 2.0F : 0.0F)) * 0.5F * progress;
                float f8 = flag1 ? f5 : f7;
                float f9 = flag2 ? f6 : f7;
                CornerShape topLeft = CornerShape.round(flag1 ? f4 : f3);
                CornerShape topRight = CornerShape.round(flag2 ? f4 : f3);
                drawTile(
                    hud, x2 + (float)j * (20.0F + var6) - f8, y, 20.0F + f8 + f9, new Corners(topLeft, topRight, topRight, topLeft), i
                );
            }
        }

        hud.getAlpha = getAlpha2;
    }

    private static void drawGlassPanel(HudContext hud, float x, float y, float width, float height, float radius, int color, float getAlpha) {
        float getAlpha2 = hud.getAlpha;
        hud.getAlpha = getAlpha;
        PieceStyle.drawHudGlass(hud, x, y, width, height, radius);
        hud.getAlpha = getAlpha2;
        PieceStyle.rr(hud.penalizedPathLength, x, y, width, height, radius, color, getAlpha);
    }

    @Override
    public float[] trackedPosition(HudContext context, float bound, float smallestHeight, float width, float scaledWindowHeight) {
        if (!this.track.isOn()) {
            return null;
        } else {
            LivingEntity living = TargetTracker.owner(4000L, true);
            if (living == null) {
                if (this.presence.getFloat() <= 0.01F) {
                    this.floatValues5 = null;
                    this.livingEntity = null;
                }

                return this.floatValues5 != null ? this.floatValues5 : new float[]{-bound - 500.0F, -smallestHeight - 500.0F};
            } else {
                Vec3d lerpedPos = living.getLerpedPos(context.partialTick);
                Vec3d vec = lerpedPos.add(0.0, (double)living.getHeight() * 0.5, 0.0);
                float[] afloat = ScreenProjection.project(vec, width, scaledWindowHeight);
                if (afloat == null) {
                    afloat = ScreenProjection.project(lerpedPos.add(0.0, (double)living.getHeight() * 0.8, 0.0), width, scaledWindowHeight);
                }

                if (afloat == null) {
                    afloat = ScreenProjection.project(lerpedPos.add(0.0, (double)living.getHeight() * 0.2, 0.0), width, scaledWindowHeight);
                }

                if (afloat == null) {
                    if (this.floatValues5 != null) {
                        float f2 = this.floatValues5[0] < width / 2.0F ? -bound - 100.0F : width + 100.0F;
                        return new float[]{f2, this.floatValues5[1]};
                    } else {
                        return new float[]{-bound - 500.0F, -smallestHeight - 500.0F};
                    }
                } else {
                    float width2 = afloat[0] + 10.0F;
                    float width3 = afloat[1] - smallestHeight / 2.0F;
                    boolean isInFront = ScreenProjection.isInFront(vec);
                    if (isInFront && afloat[0] >= 0.0F && afloat[0] <= width && width2 + bound > width - 16.0F) {
                        width2 = afloat[0] - bound - 10.0F;
                    }

                    float[] afloat1 = new float[]{width2, width3};
                    if (this.livingEntity != living) {
                        this.livingEntity = living;
                        this.snapPosition(width2, width3);
                    }

                    this.floatValues5 = afloat1;
                    return this.floatValues5;
                }
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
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
