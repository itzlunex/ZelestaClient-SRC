package zelesta.topka.other.inventorypreset;

import java.util.ArrayList;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.joml.Matrix3x2fStack;
import zelesta.engine.Client;
import zelesta.mixins.HandledScreenAccessor;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class InventoryPresetOverlay {
    private static final float FLOAT_VALUE = 118.0F;
    private static final float FLOAT_VALUE_2 = 21.0F;

    private InventoryPresetOverlay() {
    }

    public static void render(DrawContext context, int scaledX, int scaledY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (Client.get() != null && Client.get().inventoryPresetManager() != null && client.currentScreen instanceof HandledScreen handledScreen) {
            InventoryPresetManager inventoryPresetManager = Client.get().inventoryPresetManager();
            HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)handledScreen;
            int screenX = handledScreenAccessor.getScreenX();
            int screenY = handledScreenAccessor.getScreenY();
            float f = 2.0F / (float)client.getWindow().getScaleFactor();
            Render2D.beginOverlay();
            drawItem(context, Items.CHEST.getDefaultStack(), (float)(screenX + 160) / f, (float)(screenY - 11) / f, f);
            if (inventoryPresetManager.activePreset().isEmpty()) {
                Render2D.endOverlay();
            } else {
                Map missingItems = inventoryPresetManager.missingItems();
                ArrayList list = new ArrayList(missingItems.values());
                int k = Math.min(8, Math.max(1, list.size()));
                int l = inventoryPresetManager.missingScroll(list.size(), k);
                float x = (float)(screenX + 182) / f;
                float y = (float)(screenY + 8) / f;
                float height = 31.0F + (float)k * 21.0F + 27.0F;
                float f4 = (float)scaledX / f;
                float f5 = (float)scaledY / f;
                Font font = FontRegistry.sf_regular;
                Unnamed_Ddm.Inner_fn.glow(x, y, 118.0F, height - 0.5F, ColorUtil.getColor(0, 0.15F), 8.0F, 15.0F, 1.0F);
                Unnamed_Ddm.Inner_eb.blur(x, y, 118.0F, height, 1.0F, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), 1.0F));
                Unnamed_Ddm.Inner_fn.outline(x, y, 118.0F, height, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 0.35F), 8.0F);
                FontRegistry.icon.draw("K", x + 8.0F, y + 11.0F, 6.5F, ColorUtil.client());
                font.draw("Not enough", x + 19.0F, y + 10.0F, 6.5F, ColorUtil.getColor(200));
                if (list.size() > k) {
                    String text = l + 1 + "–" + Math.min(list.size(), l + k) + " / " + list.size();
                    font.draw(text, x + 118.0F - 8.0F - font.getWidth(text, 5.5F), y + 10.5F, 5.5F, ColorUtil.getColor(255, 0.35F));
                }

                float y2 = y + 25.0F;
                if (missingItems.isEmpty()) {
                    font.draw("All items found", x + 8.0F, y2 + 6.0F, 6.0F, ColorUtil.getColor(110, 220, 140, 1.0F));
                } else {
                    for (int i1 = l; i1 < Math.min(list.size(), l + k); i1++) {
                        InventoryPresetManager.MissingItem missingItem = (InventoryPresetManager.MissingItem)list.get(i1);
                        boolean isInside = isInside(f4, f5, x + 4.0F, y2, 110.0F, 19.0F);
                        Unnamed_Ddm.Inner_fn.rect(x + 4.0F, y2, 110.0F, 19.0F, ColorUtil.getColor(40, isInside ? 0.3F : 0.15F), 5.0F);
                        if (isInside) {
                            Unnamed_Ddm.Inner_fn.outline(x + 4.0F, y2, 110.0F, 19.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 1.0F), 5.0F);
                        }

                        ItemStack stack = missingItem.stack();
                        if (!stack.isEmpty()) {
                            drawItem(context, stack, x + 13.0F, y2 + 10.5F - 1.0F, f);
                        }

                        font.draw("x" + missingItem.count(), x + 24.0F, y2 + 5.4F, 8.0F, ColorUtil.getColor(230));
                        y2 += 21.0F;
                    }
                }

                float y3 = y + height - 23.0F;
                boolean isInside = isInside(f4, f5, x + 5.0F, y3, 108.0F, 18.0F);
                boolean isArranging = inventoryPresetManager.isArranging();
                Unnamed_Ddm.Inner_fn.rect(
                    x + 5.0F,
                    y3,
                    108.0F,
                    18.0F,
                    isArranging ? ColorUtil.getColor(200, 60, 60, 0.35F) : ColorUtil.replAlpha(ColorUtil.client(), isInside ? 0.35F : 0.2F),
                    5.0F
                );
                Unnamed_Ddm.Inner_fn.outline(
                    x + 5.0F,
                    y3,
                    108.0F,
                    18.0F,
                    0.5F,
                    isArranging ? ColorUtil.getColor(200, 60, 60, 1.0F) : ColorUtil.replAlpha(ColorUtil.client(), isInside ? 1.0F : 0.4F),
                    5.0F
                );
                font.drawCentered(isArranging ? "Stop" : "Apply all", x + 59.0F, y3 + 5.5F, 6.5F, ColorUtil.getColor(255, 0.9F));
                Render2D.endOverlay();
            }
        }
    }

    private static void drawItem(DrawContext context, ItemStack stack, float var2, float var3, float var4) {
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(var2 * var4, var3 * var4);
        matrices.scale(var4, var4);
        context.drawItem(stack, -8, -8);
        matrices.popMatrix();
    }

    private static boolean isInside(float var0, float var1, float var2, float y, float var4, float var5) {
        return var0 >= var2 && var0 < var2 + var4 && var1 >= y && var1 < y + var5;
    }
}
