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
    private static final float FLOAT_VALUE_41 = 230.0F;
    private static final float FLOAT_VALUE_42 = 86.0F;
    private static final ItemStack EMPTY = new ItemStack(Items.SHIELD);
    private static final Map<Integer, ItemStack> MAP_3 = new HashMap<>();
    private final HudBooleanSetting showOffhand = this.add(new HudBooleanSetting("show_offhand", true));
    private float alpha = 0.0F;
    private boolean flag4 = false;
    private long lastTime6 = 0L;

    public InventoryModule() {
        super("inventory", false, HudAnchor.TOP_LEFT, 8.0F, 206.0F);
    }

    @Override
    public int icon() {
        return 57641;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        float clamped = this.lastTime6 > 0L ? Math.clamp((float)(now - this.lastTime6) / 1000.0F, 0.001F, 0.1F) : 0.016F;
        this.lastTime6 = now;
        ItemStack empty = client.player != null ? client.player.getOffHandStack() : ItemStack.EMPTY;
        boolean flagx = this.showOffhand.isOn() && (!empty.isEmpty() || hud != null && hud.preview && client.player == null);
        float alpha = flagx ? 1.0F : 0.0F;
        if (!this.flag4) {
            this.alpha = alpha;
            this.flag4 = true;
        } else {
            this.alpha = this.alpha + (alpha - this.alpha) * Math.min(1.0F, clamped * 14.0F);
        }

        boolean isGlass = PieceStyle.isGlass();
        boolean isLiquidGlass = PieceStyle.isLiquidGlass();
        PieceStyle.drawHudGlass(hud, 0.0F, 0.0F, 230.0F, 86.0F, 8.0F);
        if (!isLiquidGlass) {
            PieceStyle.rr(hud.penalizedPathLength, 0.0F, 0.0F, 230.0F, 86.0F, 8.0F, PieceStyle.tileFill());
        }

        for (int j = 0; j < 27; j++) {
            float x = 7.0F + (float)(j % 9) * 24.0F;
            float y = 7.0F + (float)(j / 9) * 24.0F;
            int slotFill = isLiquidGlass ? 150994943 : PieceStyle.slotFill();
            PieceStyle.rr(hud.penalizedPathLength, x, y, 23.0F, 23.0F, 2.0F, slotFill);
            ItemStack empty2 = ItemStack.EMPTY;
            if (client.player != null) {
                int l = 9 + j;
                if (l < client.player.getInventory().size()) {
                    empty2 = client.player.getInventory().getStack(l);
                }
            } else if (hud != null && hud.preview) {
                empty2 = MAP_3.getOrDefault(j, ItemStack.EMPTY);
            }

            if (!empty2.isEmpty()) {
                hud.slotItem(empty2, x, y, 23.0F);
                if (empty2.getCount() > 1) {
                    String text = String.valueOf(empty2.getCount());
                    PieceStyle.txt(hud.penalizedPathLength, hud, text, x + 21.0F, y + 18.0F, 8.5F, -1, true, 1);
                }
            }
        }

        if (this.alpha > 0.005F) {
            float x = 236.0F;
            float y = 26.0F;
            float f6 = 0.72F + 0.28F * this.alpha;
            float alpha2 = this.alpha;
            hud.penalizedPathLength.getMatrices().pushMatrix();
            hud.penalizedPathLength.getMatrices().translate(x + 17.0F, y + 17.0F);
            hud.penalizedPathLength.getMatrices().scale(f6, f6);
            hud.penalizedPathLength.getMatrices().translate(-(x + 17.0F), -(y + 17.0F));
            if (isGlass) {
                float getAlpha = hud.getAlpha;
                hud.getAlpha *= alpha2;
                PieceStyle.drawHudGlass(hud, x, y, 34.0F, 34.0F, 8.0F);
                hud.getAlpha = getAlpha;
            }

            if (!isLiquidGlass) {
                int color = HudColors.fade(PieceStyle.tileFill(), alpha2);
                PieceStyle.rr(hud.penalizedPathLength, x, y, 34.0F, 34.0F, 8.0F, color);
            }

            PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, y + 4.0F, 26.0F, 26.0F, 6.0F, PieceStyle.slotFill());
            if (!empty.isEmpty()) {
                hud.slotItem(empty, x, y, 34.0F);
                if (empty.getCount() > 1) {
                    String text = String.valueOf(empty.getCount());
                    PieceStyle.txt(hud.penalizedPathLength, hud, text, x + 27.0F, y + 23.0F, 7.5F, -1, true, 1);
                }
            } else if (hud.preview && client.player == null) {
                hud.slotItem(EMPTY, x, y, 34.0F);
            }

            hud.penalizedPathLength.getMatrices().popMatrix();
        }
    }

    @Override
    public Measure measure(HudContext context) {
        float f = this.alpha > 0.005F ? 40.0F * this.alpha : 0.0F;
        return new Measure(230.0F + f, 86.0F);
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    static {
        MAP_3.put(0, new ItemStack(Items.OBSIDIAN, 64));
        MAP_3.put(1, new ItemStack(Items.COOKED_BEEF, 32));
        MAP_3.put(2, new ItemStack(Items.GOLDEN_APPLE, 8));
        MAP_3.put(3, new ItemStack(Items.ENDER_PEARL, 16));
        MAP_3.put(4, new ItemStack(Items.SPLASH_POTION, 1));
        MAP_3.put(5, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
        MAP_3.put(6, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
        MAP_3.put(9, new ItemStack(Items.POTION, 1));
        MAP_3.put(10, new ItemStack(Items.OBSIDIAN, 48));
        MAP_3.put(13, new ItemStack(Items.COOKED_BEEF, 16));
        MAP_3.put(14, new ItemStack(Items.DIAMOND_SWORD, 1));
        MAP_3.put(16, new ItemStack(Items.SPLASH_POTION, 1));
        MAP_3.put(18, new ItemStack(Items.ENDER_PEARL, 8));
        MAP_3.put(20, new ItemStack(Items.GOLDEN_APPLE, 4));
        MAP_3.put(22, new ItemStack(Items.SHIELD, 1));
        MAP_3.put(25, new ItemStack(Items.OBSIDIAN, 64));
    }
}
