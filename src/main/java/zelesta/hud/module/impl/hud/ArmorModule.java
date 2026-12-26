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
    private static final float FLOAT_VALUE_7 = 121.0F;
    private static final float FLOAT_VALUE_8 = 34.0F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int[] INT_VALUES = new int[]{92, 74, 48, 20};
    private static final int[] INT_VALUES_2 = new int[]{-10497185, -10497185, -1653942, -1547697};
    private final PieceLayout pieceLayout2 = this.pieces().merge().missing().orient().build();
    private static final float FLOAT_VALUE_9 = 26.0F;
    private static final float FLOAT_VALUE_10 = 18.0F;
    private static final float FLOAT_VALUE_11 = 29.0F;
    private static final float FLOAT_VALUE_12 = 116.0F;

    public ArmorModule() {
        super("armor", false, HudAnchor.BOTTOM, 199.5F, -8.0F);
    }

    @Override
    public int icon() {
        return 57688;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        boolean merged = this.pieceLayout2.merged();
        boolean vertical = this.pieceLayout2.vertical();
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        float f = isLiquidGlass ? Math.clamp(hud.animate("armor:merge", merged ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F) : (merged ? 1.0F : 0.0F);
        float getAlpha = hud.getAlpha;
        float width = vertical ? this.armorHeight() : this.armorWidth();
        float height = vertical ? this.armorWidth() : this.armorHeight();
        if (!isLiquidGlass && f > 0.004F) {
            hud.getAlpha = getAlpha * f;
            PieceStyle.drawHudGlass(hud, 0.0F, 0.0F, isLiquidGlass ? innerWidth : width, isLiquidGlass ? contentHeight : height, 8.0F);
            hud.getAlpha = getAlpha;
            if (!isLiquidGlass) {
                PieceStyle.rr(hud.penalizedPathLength, 0.0F, 0.0F, width, height, 8.0F, PieceStyle.tileFill());
            }
        }

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        int[] aint = this.pieceLayout2.order(4);
        this.pieceLayout2.items(4);
        float[] afloat = new float[4];
        float[] afloat1 = new float[4];

        for (int i = 0; i < 4; i++) {
            int j = aint[i];
            float f4 = merged ? 4.0F + (float)i * 29.0F : (float)i * 30.0F;
            float f5 = merged ? 4.0F : 0.0F;
            float f6 = hud.animate("armor:x" + j, vertical ? f5 : f4, 0.34, 0.9);
            float f7 = hud.animate("armor:y" + j, vertical ? f4 : f5, 0.34, 0.9);
            afloat[i] = vertical ? f7 : f6;
            afloat1[i] = vertical ? f6 : f7;
        }

        if (isLiquidGlass) {
            this.drawSlotGlass(hud, afloat, afloat1, vertical ? contentHeight : innerWidth, vertical ? innerWidth : contentHeight, vertical, f);
        }

        for (int l = 0; l < 4; l++) {
            int i1 = aint[l];
            float x = vertical ? afloat1[l] : afloat[l];
            float y = vertical ? afloat[l] : afloat1[l];
            if (!isLiquidGlass && f < 0.996F) {
                hud.getAlpha = getAlpha * (1.0F - f);
                PieceStyle.drawHudGlass(hud, x, y, 26.0F, 26.0F, 6.0F);
                hud.getAlpha = getAlpha;
            }

            if (!isLiquidGlass) {
                PieceStyle.rr(hud.penalizedPathLength, x, y, 26.0F, 26.0F, 6.0F, merged ? PieceStyle.slotFill() : PieceStyle.tileFill());
            }

            this.pieceLayout2.piece(hud, "item" + i1, x, y, 26.0F, 26.0F);
            ItemStack empty = player != null ? player.getEquippedStack(EQUIPMENT_SLOTS[i1]) : ItemStack.EMPTY;
            if (!empty.isEmpty()) {
                hud.item(empty, x + 4.0F, y + 2.0F, 18.0F);
                if (empty.isDamageable()) {
                    float f10 = 1.0F - (float)empty.getDamage() / (float)empty.getMaxDamage();
                    int color = f10 > 0.5F ? -10497185 : (f10 > 0.25F ? -1653942 : -1547697);
                    PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, y + 21.0F, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                    PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, y + 21.0F, 18.0F * Math.clamp(f10, 0.0F, 1.0F), 2.0F, 1.0F, color);
                }
            } else if (hud != null && hud.preview && player == null) {
                ItemStack empty2 = switch (i1) {
                    case 0 -> new ItemStack(Items.NETHERITE_HELMET);
                    case 1 -> new ItemStack(Items.NETHERITE_CHESTPLATE);
                    case 2 -> new ItemStack(Items.NETHERITE_LEGGINGS);
                    default -> new ItemStack(Items.NETHERITE_BOOTS);
                };
                hud.item(empty2, x + 4.0F, y + 2.0F, 18.0F);
                PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, y + 21.0F, 18.0F, 2.0F, 1.0F, PieceStyle.trackFill());
                PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, y + 21.0F, 18.0F * (float)INT_VALUES[i1] / 100.0F, 2.0F, 1.0F, INT_VALUES_2[i1]);
            } else {
                PieceStyle.missing(hud, this.pieceLayout2, x, y, 26.0F, 26.0F);
            }
        }
    }

    @Override
    public Measure measure(HudContext context) {
        boolean vertical = this.pieceLayout2.vertical();
        return new Measure(vertical ? this.armorHeight() : this.armorWidth(), vertical ? this.armorWidth() : this.armorHeight());
    }

    private float armorWidth() {
        return this.pieceLayout2.merged() ? 121.0F : 116.0F;
    }

    private float armorHeight() {
        return this.pieceLayout2.merged() ? 34.0F : 26.0F;
    }

    private void drawSlotGlass(HudContext hud, float[] var2, float[] var3, float var4, float var5, boolean vertical, float var7) {
        float f = PieceStyle.glassRadius(26.0F, 26.0F);

        for (int i = 0; i < 4; i++) {
            float f1 = i == 0 ? 0.0F : (var2[i - 1] + 26.0F + var2[i]) / 2.0F;
            float f2 = i == 3 ? var4 : (var2[i] + 26.0F + var2[i + 1]) / 2.0F;
            float y = var2[i] + (f1 - var2[i]) * var7;
            float f4 = var2[i] + 26.0F + (f2 - var2[i] - 26.0F) * var7;
            float y2 = var3[i] * (1.0F - var7);
            float f6 = var3[i] + 26.0F + (var5 - var3[i] - 26.0F) * var7;
            float f7 = f + (PieceStyle.glassRadius(f4 - y, f6 - y2) - f) * var7;
            float f8 = i == 0 ? 0.0F : var7;
            float f9 = i == 3 ? 0.0F : var7;
            Corners radius = vertical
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
            if (vertical) {
                PieceStyle.drawHudGlass(hud, y2, y, f6 - y2, f4 - y, radius);
            } else {
                PieceStyle.drawHudGlass(hud, y, y2, f4 - y, f6 - y2, radius);
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
