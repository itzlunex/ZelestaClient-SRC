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

    public static void drawItem(ItemStack stack, float x, float y, float var3, float a) {
        drawItem(stack, x, y, var3, a, -1);
    }

    public static void drawItem(ItemStack stack, float x, float y, float var3, float a, int var5) {
        if (!stack.isEmpty() && !(a <= 0.01F) && !needsContextRender(stack)) {
            Sprite spriteForStack = getSpriteForStack(stack);
            if (spriteForStack != null) {
                int color = multiplyAlpha(var5, a);
                float width = 16.0F * var3;
                Render2D.drawSprite(spriteForStack, x, y, width, width, color, true);
            }
        }
    }

    private static float guiUnit() {
        return 2.0F / (float)guiScale();
    }

    private static int guiScale() {
        int guiScale = (Integer)MINECRAFT_CLIENT.options.getGuiScale().getValue();
        if (guiScale == 0) {
            guiScale = MINECRAFT_CLIENT.getWindow().calculateScaleFactor(0, MINECRAFT_CLIENT.forcesUnicodeFont());
        }

        return guiScale;
    }

    private static int multiplyAlpha(int var0, float a) {
        int i = (int)((float)(var0 >> 24 & 0xFF) * a);
        return i << 24 | var0 & 16777215;
    }

    public static boolean hasGlint(ItemStack stack) {
        return stack.hasGlint();
    }

    private static String cacheKey(ItemStack stack) {
        return stack.getItem().toString() + "_" + stack.getComponents().hashCode();
    }

    public static void clearCache() {
        MAP.clear();
    }

    public static void drawItemCenteredWithContext(DrawContext drawContext, ItemStack icon, float var2, float var3, float var4, float var5) {
        float f = 16.0F * var4;
        float f1 = var2 - f / 2.0F;
        float f2 = var3 - f / 2.0F;
        drawItemWithContext(drawContext, icon, f1, f2, var4, var5);
    }

    public static void drawItemWithContext(DrawContext drawContext, ItemStack icon, float var2, float var3, float var4, float var5) {
        if (!icon.isEmpty() && !(var5 <= 0.01F)) {
            float guiUnit = guiUnit();
            float f1 = var4 * guiUnit;
            float f2 = 16.0F * var4;
            float f3 = var2 + f2 / 2.0F;
            float f4 = var3 + f2 / 2.0F;
            Matrix3x2fStack matrices = drawContext.getMatrices();
            matrices.pushMatrix();
            matrices.translate(f3, f4);
            matrices.scale(f1, f1);
            matrices.translate(-8.0F, -8.0F);
            drawContext.drawItem(icon, 0, 0);
            matrices.popMatrix();
        }
    }

    public static void drawBlockItem(DrawContext context, ItemStack stack, float var2, float var3, float var4, float var5) {
        if (!stack.isEmpty() && !(var5 <= 0.01F)) {
            float guiUnit = guiUnit();
            float f1 = var4 * guiUnit;
            float f2 = 16.0F * var4;
            float f3 = var2 + f2 / 2.0F;
            float f4 = var3 + f2 / 2.0F;
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(f3, f4);
            matrices.scale(f1, f1);
            matrices.translate(-8.0F, -8.0F);
            context.drawItem(stack, 0, 0);
            matrices.popMatrix();
        }
    }

    public static void drawItemCentered(ItemStack stack, float var1, float var2, float var3, float a) {
        float f = 16.0F * var3;
        float x = var1 - f / 2.0F;
        float y = var2 - f / 2.0F;
        drawItem(stack, x, y, var3, a);
    }

    public static void drawSpriteIcon(ItemStack stack, float x, float y, float width, float a) {
        if (!stack.isEmpty() && !(a <= 0.01F)) {
            Sprite spriteForStack = getSpriteForStack(stack);
            if (spriteForStack != null) {
                Render2D.drawSprite(spriteForStack, x, y, width, width, multiplyAlpha(-1, a), true);
            }
        }
    }

    public static Sprite getSpriteForStack(ItemStack stack) {
        String s = cacheKey(stack);
        ItemRenderer2D.Data_hw data = MAP.get(s);
        if (data != null) {
            return data.sprite;
        } else {
            try {
                ItemRenderState itemRenderState = new ItemRenderState();
                MINECRAFT_CLIENT.getItemModelManager().clearAndUpdate(itemRenderState, stack, ItemDisplayContext.GUI, MINECRAFT_CLIENT.world, null, 0);
                Sprite particleSprite = itemRenderState.getParticleSprite(RANDOM);
                if (particleSprite != null) {
                    MAP.put(s, new ItemRenderer2D.Data_hw(particleSprite));
                    return particleSprite;
                }
            } catch (Exception exception) {
            }

            return null;
        }
    }

    public static boolean isPotionItem(ItemStack stack) {
        return stack.getItem() == Items.POTION
            || stack.getItem() == Items.SPLASH_POTION
            || stack.getItem() == Items.LINGERING_POTION
            || stack.getItem() == Items.TIPPED_ARROW;
    }

    public static boolean needsContextRender(ItemStack stack) {
        return isBlockItem(stack) || isPotionItem(stack) || hasGlint(stack);
    }

    public static boolean isBlockItem(ItemStack stack) {
        return stack.getItem() instanceof BlockItem;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hw(Sprite sprite) {
    }
}
