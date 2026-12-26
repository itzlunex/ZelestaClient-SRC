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

    public static void render(DrawContext var0, int var1, int var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (Client.get() != null && Client.get().inventoryPresetManager() != null && minecraftclient.currentScreen instanceof HandledScreen handledscreen) {
            InventoryPresetManager inventorypresetmanager = Client.get().inventoryPresetManager();
            HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)handledscreen;
            int i = HandledScreenAccessor.getScreenX();
            int j = HandledScreenAccessor.getScreenY();
            float f = 2.0F / (float)minecraftclient.getWindow().getScaleFactor();
            Render2D.beginOverlay();
            priv_aoe(var0, Items.CHEST.getDefaultStack(), (float)(i + 160) / f, (float)(j - 11) / f, f);
            if (inventorypresetmanager.activePreset().isEmpty()) {
                Render2D.endOverlay();
            } else {
                Map map = inventorypresetmanager.missingItems();
                ArrayList arraylist = new ArrayList(map.values());
                int k = Math.min(8, Math.max(1, arraylist.size()));
                int l = inventorypresetmanager.missingScroll(arraylist.size(), k);
                float f1 = (float)(i + 182) / f;
                float f2 = (float)(j + 8) / f;
                float f3 = 31.0F + (float)k * 21.0F + 27.0F;
                float f4 = (float)var1 / f;
                float f5 = (float)var2 / f;
                Font font = FontRegistry.sf_regular;
                Unnamed_Ddm.Inner_fn.glow(f1, f2, 118.0F, f3 - 0.5F, ColorUtil.getColor(0, 0.15F), 8.0F, 15.0F, 1.0F);
                Unnamed_Ddm.Inner_eb.blur(f1, f2, 118.0F, f3, 1.0F, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), 1.0F));
                Unnamed_Ddm.Inner_fn.outline(f1, f2, 118.0F, f3, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 0.35F), 8.0F);
                FontRegistry.icon.draw("K", f1 + 8.0F, f2 + 11.0F, 6.5F, ColorUtil.client());
                font.draw("Not enough", f1 + 19.0F, f2 + 10.0F, 6.5F, ColorUtil.getColor(200));
                if (arraylist.size() > k) {
                    String s = l + 1 + "–" + Math.min(arraylist.size(), l + k) + " / " + arraylist.size();
                    font.draw(s, f1 + 118.0F - 8.0F - font.getWidth(s, 5.5F), f2 + 10.5F, 5.5F, ColorUtil.getColor(255, 0.35F));
                }

                float f6 = f2 + 25.0F;
                if (map.isEmpty()) {
                    font.draw("All items found", f1 + 8.0F, f6 + 6.0F, 6.0F, ColorUtil.getColor(110, 220, 140, 1.0F));
                } else {
                    for (int i1 = l; i1 < Math.min(arraylist.size(), l + k); i1++) {
                        InventoryPresetManager.MissingItem inventorypresetmanager$missingitem = (InventoryPresetManager.MissingItem)arraylist.get(i1);
                        boolean flag = priv_boe(f4, f5, f1 + 4.0F, f6, 110.0F, 19.0F);
                        Unnamed_Ddm.Inner_fn.rect(f1 + 4.0F, f6, 110.0F, 19.0F, ColorUtil.getColor(40, flag ? 0.3F : 0.15F), 5.0F);
                        if (flag) {
                            Unnamed_Ddm.Inner_fn.outline(f1 + 4.0F, f6, 110.0F, 19.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 1.0F), 5.0F);
                        }

                        ItemStack itemstack = inventorypresetmanager$missingitem.stack();
                        if (!itemstack.isEmpty()) {
                            priv_aoe(var0, itemstack, f1 + 13.0F, f6 + 10.5F - 1.0F, f);
                        }

                        font.draw("x" + inventorypresetmanager$missingitem.count(), f1 + 24.0F, f6 + 5.4F, 8.0F, ColorUtil.getColor(230));
                        f6 += 21.0F;
                    }
                }

                float f7 = f2 + f3 - 23.0F;
                boolean flag1 = priv_boe(f4, f5, f1 + 5.0F, f7, 108.0F, 18.0F);
                boolean flag2 = inventorypresetmanager.isArranging();
                Unnamed_Ddm.Inner_fn.rect(
                    f1 + 5.0F,
                    f7,
                    108.0F,
                    18.0F,
                    flag2 ? ColorUtil.getColor(200, 60, 60, 0.35F) : ColorUtil.replAlpha(ColorUtil.client(), flag1 ? 0.35F : 0.2F),
                    5.0F
                );
                Unnamed_Ddm.Inner_fn.outline(
                    f1 + 5.0F,
                    f7,
                    108.0F,
                    18.0F,
                    0.5F,
                    flag2 ? ColorUtil.getColor(200, 60, 60, 1.0F) : ColorUtil.replAlpha(ColorUtil.client(), flag1 ? 1.0F : 0.4F),
                    5.0F
                );
                font.drawCentered(flag2 ? "Stop" : "Apply all", f1 + 59.0F, f7 + 5.5F, 6.5F, ColorUtil.getColor(255, 0.9F));
                Render2D.endOverlay();
            }
        }
    }

    private static void priv_aoe(DrawContext var0, ItemStack var1, float var2, float var3, float var4) {
        Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var2 * var4, var3 * var4);
        matrix3x2fstack.scale(var4, var4);
        var0.drawItem(var1, -8, -8);
        matrix3x2fstack.popMatrix();
    }

    private static boolean priv_boe(float var0, float var1, float var2, float var3, float var4, float var5) {
        return var0 >= var2 && var0 < var2 + var4 && var1 >= var3 && var1 < var3 + var5;
    }
}
