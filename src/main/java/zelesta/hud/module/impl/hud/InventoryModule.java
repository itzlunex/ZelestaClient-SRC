package zelesta.hud.module.impl.hud;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.HudColors;

@Environment(EnvType.CLIENT)
public final class InventoryModule extends HudElement {
    private static final float FLOAT_VALUE = 230.0F;
    private static final float FLOAT_VALUE_2 = 86.0F;
    private static final ItemStack ITEM_STACK = new ItemStack(Items.SHIELD);
    private static final Map<Integer, ItemStack> MAP = new HashMap<>();
    private final HudBooleanSetting showOffhand = this.add(new HudBooleanSetting("show_offhand", true));
    private float floatValue = 0.0F;
    private boolean flag = false;
    private long longValue = 0L;

    public InventoryModule() {
        super("inventory", false, HudAnchor.TOP_LEFT, 8.0F, 206.0F);
    }

    @Override
    public int icon() {
        return 57641;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        long i = System.currentTimeMillis();
        float f = this.longValue > 0L ? Math.clamp((float)(i - this.longValue) / 1000.0F, 0.001F, 0.1F) : 0.016F;
        this.longValue = i;
        ItemStack itemstack = minecraftclient.player != null ? minecraftclient.player.getOffHandStack() : ItemStack.EMPTY;
        boolean flagx = this.showOffhand.isOn() && (!itemstack.isEmpty() || var1 != null && var1.preview && minecraftclient.player == null);
        float f1 = flagx ? 1.0F : 0.0F;
        if (!this.flag) {
            this.floatValue = f1;
            this.flag = true;
        } else {
            this.floatValue = this.floatValue + (f1 - this.floatValue) * Math.min(1.0F, f * 14.0F);
        }

        boolean flag1 = PieceStyle.isGlass();
        boolean flag2 = PieceStyle.isLiquidGlass();
        PieceStyle.drawHudGlass(var1, 0.0F, 0.0F, 230.0F, 86.0F, 8.0F);
        if (!flag2) {
            PieceStyle.rr(var1.penalizedPathLength, 0.0F, 0.0F, 230.0F, 86.0F, 8.0F, PieceStyle.tileFill());
        }

        for (int j = 0; j < 27; j++) {
            float f2 = 7.0F + (float)(j % 9) * 24.0F;
            float f3 = 7.0F + (float)(j / 9) * 24.0F;
            int k = flag2 ? 150994943 : PieceStyle.slotFill();
            PieceStyle.rr(var1.penalizedPathLength, f2, f3, 23.0F, 23.0F, 2.0F, k);
            ItemStack itemstack1 = ItemStack.EMPTY;
            if (minecraftclient.player != null) {
                int l = 9 + j;
                if (l < minecraftclient.player.getInventory().size()) {
                    itemstack1 = minecraftclient.player.getInventory().getStack(l);
                }
            } else if (var1 != null && var1.preview) {
                itemstack1 = MAP.getOrDefault(j, ItemStack.EMPTY);
            }

            if (!itemstack1.isEmpty()) {
                var1.slotItem(itemstack1, f2, f3, 23.0F);
                if (itemstack1.getCount() > 1) {
                    String s1 = String.valueOf(itemstack1.getCount());
                    PieceStyle.txt(var1.penalizedPathLength, var1, s1, f2 + 21.0F, f3 + 18.0F, 8.5F, -1, true, 1);
                }
            }
        }

        if (this.floatValue > 0.005F) {
            float f4 = 236.0F;
            float f5 = 26.0F;
            float f6 = 0.72F + 0.28F * this.floatValue;
            float f7 = this.floatValue;
            var1.penalizedPathLength.getMatrices().pushMatrix();
            var1.penalizedPathLength.getMatrices().translate(f4 + 17.0F, f5 + 17.0F);
            var1.penalizedPathLength.getMatrices().scale(f6, f6);
            var1.penalizedPathLength.getMatrices().translate(-(f4 + 17.0F), -(f5 + 17.0F));
            if (flag1) {
                float f8 = var1.getAlpha;
                var1.getAlpha *= f7;
                PieceStyle.drawHudGlass(var1, f4, f5, 34.0F, 34.0F, 8.0F);
                var1.getAlpha = f8;
            }

            if (!flag2) {
                int i1 = HudColors.fade(PieceStyle.tileFill(), f7);
                PieceStyle.rr(var1.penalizedPathLength, f4, f5, 34.0F, 34.0F, 8.0F, i1);
            }

            PieceStyle.rr(var1.penalizedPathLength, f4 + 4.0F, f5 + 4.0F, 26.0F, 26.0F, 6.0F, PieceStyle.slotFill());
            if (!itemstack.isEmpty()) {
                var1.slotItem(itemstack, f4, f5, 34.0F);
                if (itemstack.getCount() > 1) {
                    String s = String.valueOf(itemstack.getCount());
                    PieceStyle.txt(var1.penalizedPathLength, var1, s, f4 + 27.0F, f5 + 23.0F, 7.5F, -1, true, 1);
                }
            } else if (var1.preview && minecraftclient.player == null) {
                var1.slotItem(ITEM_STACK, f4, f5, 34.0F);
            }

            var1.penalizedPathLength.getMatrices().popMatrix();
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        float f = this.floatValue > 0.005F ? 40.0F * this.floatValue : 0.0F;
        return new Measure(230.0F + f, 86.0F);
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    static {
        MAP.put(0, new ItemStack(Items.OBSIDIAN, 64));
        MAP.put(1, new ItemStack(Items.COOKED_BEEF, 32));
        MAP.put(2, new ItemStack(Items.GOLDEN_APPLE, 8));
        MAP.put(3, new ItemStack(Items.ENDER_PEARL, 16));
        MAP.put(4, new ItemStack(Items.SPLASH_POTION, 1));
        MAP.put(5, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
        MAP.put(6, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
        MAP.put(9, new ItemStack(Items.POTION, 1));
        MAP.put(10, new ItemStack(Items.OBSIDIAN, 48));
        MAP.put(13, new ItemStack(Items.COOKED_BEEF, 16));
        MAP.put(14, new ItemStack(Items.DIAMOND_SWORD, 1));
        MAP.put(16, new ItemStack(Items.SPLASH_POTION, 1));
        MAP.put(18, new ItemStack(Items.ENDER_PEARL, 8));
        MAP.put(20, new ItemStack(Items.GOLDEN_APPLE, 4));
        MAP.put(22, new ItemStack(Items.SHIELD, 1));
        MAP.put(25, new ItemStack(Items.OBSIDIAN, 64));
    }
}
