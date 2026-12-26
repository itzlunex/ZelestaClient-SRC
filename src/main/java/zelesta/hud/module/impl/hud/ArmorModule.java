package zelesta.hud.module.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.render.CornerShape;
import zelesta.hud.render.Corners;

@Environment(EnvType.CLIENT)
public final class ArmorModule extends HudElement {
    private static final float FLOAT_VALUE = 121.0F;
    private static final float FLOAT_VALUE_2 = 34.0F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int[] INT_VALUES = new int[]{92, 74, 48, 20};
    private static final int[] INT_VALUES_2 = new int[]{-10497185, -10497185, -1653942, -1547697};
    private final PieceLayout pieceLayout = this.pieces().merge().missing().orient().build();
    private static final float FLOAT_VALUE_3 = 26.0F;
    private static final float FLOAT_VALUE_4 = 18.0F;
    private static final float FLOAT_VALUE_5 = 29.0F;
    private static final float FLOAT_VALUE_6 = 116.0F;

    public ArmorModule() {
        super("armor", false, HudAnchor.BOTTOM, 199.5F, -8.0F);
    }

    @Override
    public int icon() {
        return 57688;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        boolean flag = this.pieceLayout.merged();
        boolean flag1 = this.pieceLayout.vertical();
        boolean flag2 = PieceStyle.isLiquidGlass();
        float f = flag2 ? Math.clamp(var1.animate("armor:merge", flag ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F) : (flag ? 1.0F : 0.0F);
        float f1 = var1.getAlpha;
        float f2 = flag1 ? this.priv_jw() : this.priv_cw();
        float f3 = flag1 ? this.priv_cw() : this.priv_jw();
        if (!flag2 && f > 0.004F) {
            var1.getAlpha = f1 * f;
            PieceStyle.drawHudGlass(var1, 0.0F, 0.0F, flag2 ? var2 : f2, flag2 ? var3 : f3, 8.0F);
            var1.getAlpha = f1;
            if (!flag2) {
                PieceStyle.rr(var1.penalizedPathLength, 0.0F, 0.0F, f2, f3, 8.0F, PieceStyle.tileFill());
            }
        }

        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        int[] aint = this.pieceLayout.order(4);
        this.pieceLayout.items(4);
        float[] afloat = new float[4];
        float[] afloat1 = new float[4];

        for (int i = 0; i < 4; i++) {
            int j = aint[i];
            float f4 = flag ? 4.0F + (float)i * 29.0F : (float)i * 30.0F;
            float f5 = flag ? 4.0F : 0.0F;
            float f6 = var1.animate("armor:x" + j, flag1 ? f5 : f4, 0.34, 0.9);
            float f7 = var1.animate("armor:y" + j, flag1 ? f4 : f5, 0.34, 0.9);
            afloat[i] = flag1 ? f7 : f6;
            afloat1[i] = flag1 ? f6 : f7;
        }

        if (flag2) {
            this.priv_tw(var1, afloat, afloat1, flag1 ? var3 : var2, flag1 ? var2 : var3, flag1, f);
        }

        for (int l = 0; l < 4; l++) {
            int i1 = aint[l];
            float f8 = flag1 ? afloat1[l] : afloat[l];
            float f9 = flag1 ? afloat[l] : afloat1[l];
            if (!flag2 && f < 0.996F) {
                var1.getAlpha = f1 * (1.0F - f);
                PieceStyle.drawHudGlass(var1, f8, f9, 26.0F, 26.0F, 6.0F);
                var1.getAlpha = f1;
            }

            if (!flag2) {
                PieceStyle.rr(var1.penalizedPathLength, f8, f9, 26.0F, 26.0F, 6.0F, flag ? PieceStyle.slotFill() : PieceStyle.tileFill());
            }

            this.pieceLayout.piece(var1, "item" + i1, f8, f9, 26.0F, 26.0F);
            ItemStack itemstack = clientplayerentity != null ? clientplayerentity.getEquippedStack(EQUIPMENT_SLOTS[i1]) : ItemStack.EMPTY;
            if (!itemstack.isEmpty()) {
                var1.item(itemstack, f8 + 4.0F, f9 + 2.0F, 18.0F);
                if (itemstack.isDamageable()) {
                    float f10 = 1.0F - (float)itemstack.getDamage() / (float)itemstack.getMaxDamage();
                    int k = f10 > 0.5F ? -10497185 : (f10 > 0.25F ? -1653942 : -1547697);
                    PieceStyle.rr(var1.penalizedPathLength, f8 + 4.0F, f9 + 21.0F, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                    PieceStyle.rr(var1.penalizedPathLength, f8 + 4.0F, f9 + 21.0F, 18.0F * Math.clamp(f10, 0.0F, 1.0F), 2.0F, 1.0F, k);
                }
            } else if (var1 != null && var1.preview && clientplayerentity == null) {
                ItemStack itemstack1 = switch (i1) {
                    case 0 -> new ItemStack(Items.NETHERITE_HELMET);
                    case 1 -> new ItemStack(Items.NETHERITE_CHESTPLATE);
                    case 2 -> new ItemStack(Items.NETHERITE_LEGGINGS);
                    default -> new ItemStack(Items.NETHERITE_BOOTS);
                };
                var1.item(itemstack1, f8 + 4.0F, f9 + 2.0F, 18.0F);
                PieceStyle.rr(var1.penalizedPathLength, f8 + 4.0F, f9 + 21.0F, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                PieceStyle.rr(var1.penalizedPathLength, f8 + 4.0F, f9 + 21.0F, 18.0F * (float)INT_VALUES[i1] / 100.0F, 2.0F, 1.0F, INT_VALUES_2[i1]);
            } else {
                PieceStyle.missing(var1, this.pieceLayout, f8, f9, 26.0F, 26.0F);
            }
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        boolean flag = this.pieceLayout.vertical();
        return new Measure(flag ? this.priv_jw() : this.priv_cw(), flag ? this.priv_cw() : this.priv_jw());
    }

    private float priv_cw() {
        return this.pieceLayout.merged() ? 121.0F : 116.0F;
    }

    private float priv_jw() {
        return this.pieceLayout.merged() ? 34.0F : 26.0F;
    }

    private void priv_tw(HudContext var1, float[] var2, float[] var3, float var4, float var5, boolean var6, float var7) {
        float f = PieceStyle.glassRadius(26.0F, 26.0F);

        for (int i = 0; i < 4; i++) {
            float f1 = i == 0 ? 0.0F : (var2[i - 1] + 26.0F + var2[i]) / 2.0F;
            float f2 = i == 3 ? var4 : (var2[i] + 26.0F + var2[i + 1]) / 2.0F;
            float f3 = var2[i] + (f1 - var2[i]) * var7;
            float f4 = var2[i] + 26.0F + (f2 - var2[i] - 26.0F) * var7;
            float f5 = var3[i] * (1.0F - var7);
            float f6 = var3[i] + 26.0F + (var5 - var3[i] - 26.0F) * var7;
            float f7 = f + (PieceStyle.glassRadius(f4 - f3, f6 - f5) - f) * var7;
            float f8 = i == 0 ? 0.0F : var7;
            float f9 = i == 3 ? 0.0F : var7;
            Corners corners = var6
                ? new Corners(
                    CornerShape.round(f7 * (1.0F - f8)),
                    CornerShape.round(f7 * (1.0F - f8)),
                    CornerShape.round(f7 * (1.0F - f9)),
                    CornerShape.round(f7 * (1.0F - f9))
                )
                : new Corners(
                    CornerShape.round(f7 * (1.0F - f8)),
                    CornerShape.round(f7 * (1.0F - f9)),
                    CornerShape.round(f7 * (1.0F - f9)),
                    CornerShape.round(f7 * (1.0F - f8))
                );
            if (var6) {
                PieceStyle.drawHudGlass(var1, f5, f3, f6 - f5, f4 - f3, corners);
            } else {
                PieceStyle.drawHudGlass(var1, f3, f5, f4 - f3, f6 - f5, corners);
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
