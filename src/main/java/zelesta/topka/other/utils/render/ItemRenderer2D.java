package zelesta.topka.other.utils.render;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.random.Random;
import net.minecraft.item.ItemDisplayContext;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public class ItemRenderer2D {
    private static final MinecraftClient MINECRAFT_CLIENT = MinecraftClient.getInstance();
    private static final Map<String, ItemRenderer2D.Data_hw> MAP = new ConcurrentHashMap<>();
    private static final Random RANDOM = Random.create();
    private static final int INT_VALUE = 2;

    public static void drawItem(ItemStack var0, float var1, float var2, float var3, float var4) {
        drawItem(var0, var1, var2, var3, var4, -1);
    }

    public static void drawItem(ItemStack var0, float var1, float var2, float var3, float var4, int var5) {
        if (!var0.isEmpty() && !(var4 <= 0.01F) && !needsContextRender(var0)) {
            Sprite sprite = getSpriteForStack(var0);
            if (sprite != null) {
                int i = priv_nsa(var5, var4);
                float f = 16.0F * var3;
                Render2D.drawSprite(sprite, var1, var2, f, f, i, true);
            }
        }
    }

    private static float priv_lsa() {
        return 2.0F / (float)priv_wsa();
    }

    private static int priv_wsa() {
        int i = (Integer)MINECRAFT_CLIENT.options.getGuiScale().getValue();
        if (i == 0) {
            i = MINECRAFT_CLIENT.getWindow().calculateScaleFactor(0, MINECRAFT_CLIENT.forcesUnicodeFont());
        }

        return i;
    }

    private static int priv_nsa(int var0, float var1) {
        int i = (int)((float)(var0 >> 24 & 0xFF) * var1);
        return i << 24 | var0 & 16777215;
    }

    public static boolean hasGlint(ItemStack var0) {
        return var0.hasGlint();
    }

    private static String priv_msa(ItemStack var0) {
        return var0.getItem().toString() + "_" + var0.getComponents().hashCode();
    }

    public static void clearCache() {
        MAP.clear();
    }

    public static void drawItemCenteredWithContext(DrawContext var0, ItemStack var1, float var2, float var3, float var4, float var5) {
        float f = 16.0F * var4;
        float f1 = var2 - f / 2.0F;
        float f2 = var3 - f / 2.0F;
        drawItemWithContext(var0, var1, f1, f2, var4, var5);
    }

    public static void drawItemWithContext(DrawContext var0, ItemStack var1, float var2, float var3, float var4, float var5) {
        if (!var1.isEmpty() && !(var5 <= 0.01F)) {
            float f = priv_lsa();
            float f1 = var4 * f;
            float f2 = 16.0F * var4;
            float f3 = var2 + f2 / 2.0F;
            float f4 = var3 + f2 / 2.0F;
            Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(f3, f4);
            matrix3x2fstack.scale(f1, f1);
            matrix3x2fstack.translate(-8.0F, -8.0F);
            var0.drawItem(var1, 0, 0);
            matrix3x2fstack.popMatrix();
        }
    }

    public static void drawBlockItem(DrawContext var0, ItemStack var1, float var2, float var3, float var4, float var5) {
        if (!var1.isEmpty() && !(var5 <= 0.01F)) {
            float f = priv_lsa();
            float f1 = var4 * f;
            float f2 = 16.0F * var4;
            float f3 = var2 + f2 / 2.0F;
            float f4 = var3 + f2 / 2.0F;
            Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(f3, f4);
            matrix3x2fstack.scale(f1, f1);
            matrix3x2fstack.translate(-8.0F, -8.0F);
            var0.drawItem(var1, 0, 0);
            matrix3x2fstack.popMatrix();
        }
    }

    public static void drawItemCentered(ItemStack var0, float var1, float var2, float var3, float var4) {
        float f = 16.0F * var3;
        float f1 = var1 - f / 2.0F;
        float f2 = var2 - f / 2.0F;
        drawItem(var0, f1, f2, var3, var4);
    }

    public static void drawSpriteIcon(ItemStack var0, float var1, float var2, float var3, float var4) {
        if (!var0.isEmpty() && !(var4 <= 0.01F)) {
            Sprite sprite = getSpriteForStack(var0);
            if (sprite != null) {
                Render2D.drawSprite(sprite, var1, var2, var3, var3, priv_nsa(-1, var4), true);
            }
        }
    }

    public static Sprite getSpriteForStack(ItemStack var0) {
        String s = priv_msa(var0);
        ItemRenderer2D.Data_hw itemrenderer2d$data_hw = MAP.get(s);
        if (itemrenderer2d$data_hw != null) {
            return itemrenderer2d$data_hw.sprite;
        } else {
            try {
                ItemRenderState itemrenderstate = new ItemRenderState();
                MINECRAFT_CLIENT.getItemModelManager().clearAndUpdate(itemrenderstate, var0, ItemDisplayContext.GUI, MINECRAFT_CLIENT.world, null, 0);
                Sprite sprite = itemrenderstate.getParticleSprite(RANDOM);
                if (sprite != null) {
                    MAP.put(s, new ItemRenderer2D.Data_hw(sprite));
                    return sprite;
                }
            } catch (Exception var5) {
            }

            return null;
        }
    }

    public static boolean isPotionItem(ItemStack var0) {
        return var0.getItem() == Items.POTION
            || var0.getItem() == Items.SPLASH_POTION
            || var0.getItem() == Items.LINGERING_POTION
            || var0.getItem() == Items.TIPPED_ARROW;
    }

    public static boolean needsContextRender(ItemStack var0) {
        return isBlockItem(var0) || isPotionItem(var0) || hasGlint(var0);
    }

    public static boolean isBlockItem(ItemStack var0) {
        return var0.getItem() instanceof BlockItem;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hw(Sprite sprite) {
    }
}
