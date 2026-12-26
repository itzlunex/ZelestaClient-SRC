package zelesta.topka.other.utils.render;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;
import zelesta.hud.ZelestaHud;

@Environment(EnvType.CLIENT)
public final class GlowSpriteCache {
    private static final int INT_VALUE = 4;
    private static final int INT_VALUE_2 = 3;
    private static Identifier identifier;
    private static int width;
    private static Identifier[] identifiers;
    private static int[] intValues;
    private static boolean flag;
    private static final Map<Integer, Identifier> MAP = new HashMap<>();
    private static final Map<Integer, Identifier> MAP_2 = new HashMap<>();

    private static boolean loadTextures() {
        if (identifiers != null) {
            return true;
        } else if (flag) {
            return false;
        } else {
            flag = true;

            try {
                NativeImage image = readImage("/assets/zelesta/textures/boot_glow.png");
                width = image.getWidth();
                identifier = registerTexture("boot_glow", image);
                NativeImage image2 = readImage("/assets/zelesta/textures/boot_mark.png");
                Identifier[] identifiers2 = new Identifier[4];
                intValues = new int[4];

                for (int i = 0; i < 4; i++) {
                    NativeImage image3 = i + 1 < 4 ? halveImage(image2) : null;
                    intValues[i] = image2.getWidth();
                    identifiers2[i] = registerTexture("boot_mark_" + i, image2);
                    image2 = image3;
                }

                identifiers = identifiers2;
                return true;
            } catch (IOException ioException) {
                ZelestaHud.LOGGER.warn("[zelesta] boot art failed: {}", ioException.getMessage());
                return false;
            }
        }
    }

    private static void drawCappedSprite(DrawContext context, Identifier ifAbsent, int var2, float var3, float var4, float var5, int var6) {
        int i = var2 / 2;
        float f = Math.min((float)i, var5 / 2.0F);
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(var3, var4);
        matrices.pushMatrix();
        matrices.scale(f / (float)i, 1.0F);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ifAbsent, 0, 0, 0.0F, 0.0F, i, var2, var2, var2, var6);
        matrices.popMatrix();
        float f1 = var5 - f * 2.0F;
        if (f1 > 0.0F) {
            matrices.pushMatrix();
            matrices.translate(f, 0.0F);
            matrices.scale(f1, 1.0F);
            context.drawTexture(RenderPipelines.GUI_TEXTURED, ifAbsent, 0, 0, (float)i - 0.5F, 0.0F, 1, var2, 1, var2, var2, var2, var6);
            matrices.popMatrix();
        }

        matrices.translate(var5 - f, 0.0F);
        matrices.scale(f / (float)i, 1.0F);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ifAbsent, 0, 0, (float)i, 0.0F, i, var2, var2, var2, var6);
        matrices.popMatrix();
    }

    private static NativeImage readImage(String text) throws IOException {
        NativeImage nativeImage;
        try (InputStream resourceAsStream = GlowSpriteCache.class.getResourceAsStream(text)) {
            if (resourceAsStream == null) {
                throw new IOException("missing " + text);
            }

            nativeImage = NativeImage.read(resourceAsStream);
        }

        return nativeImage;
    }

    private static Identifier capTexture(int var0) {
        float f = (float)var0 / 2.0F;
        return createTexture(
            "boot_cap_" + var0, var0, (var1x, var2) -> Math.clamp(f - (float)Math.hypot((double)(var1x - f), (double)(var2 - f)) + 0.5F, 0.0F, 1.0F)
        );
    }

    private static Identifier createTexture(String text, int var1, GlowSpriteCache.Callback_bm callback) {
        NativeImage image = new NativeImage(var1, var1, false);

        for (int i = 0; i < var1; i++) {
            for (int j = 0; j < var1; j++) {
                image.setColorArgb(j, i, Math.round(callback.at((float)j + 0.5F, (float)i + 0.5F) * 255.0F) << 24 | 16777215);
            }
        }

        return registerTexture(text, image);
    }

    private static void drawRotatedSprite(DrawContext context, Identifier identifier, int width, float x, float y, float size, float angle, int var7) {
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.rotate(angle);
        matrices.scale(size / (float)width);
        matrices.translate((float)(-width) / 2.0F, (float)(-width) / 2.0F);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 0.0F, 0.0F, width, width, width, width, var7);
        matrices.popMatrix();
    }

    private static Identifier haloTexture(int var0) {
        int i = var0 * 3;
        int j = var0 + i * 2;
        float f = (float)j / 2.0F;
        Random random = new Random((long)var0);
        return createTexture("boot_halo_" + var0, j, (var4x, var5) -> {
            float f1 = Math.max(0.0F, (float)Math.hypot((double)(var4x - f), (double)(var5 - f)) - (float)var0 / 2.0F) / (float)i;
            if (f1 >= 1.0F) {
                return 0.0F;
            } else {
                float f2 = (float)Math.exp((double)(-f1 * f1 * 4.5F)) * (1.0F - f1) * (1.0F - f1);
                return Math.clamp(f2 + (random.nextFloat() - 0.5F) / 255.0F, 0.0F, 1.0F);
            }
        });
    }

    private static NativeImage halveImage(NativeImage image) {
        int halfWidth = image.getWidth() / 2;
        NativeImage nativeImage = new NativeImage(halfWidth, halfWidth, false);

        for (int j = 0; j < halfWidth; j++) {
            for (int k = 0; k < halfWidth; k++) {
                int l = (image.getColorArgb(k * 2, j * 2) >>> 24)
                    + (image.getColorArgb(k * 2 + 1, j * 2) >>> 24)
                    + (image.getColorArgb(k * 2, j * 2 + 1) >>> 24)
                    + (image.getColorArgb(k * 2 + 1, j * 2 + 1) >>> 24);
                nativeImage.setColorArgb(k, j, (l + 2) / 4 << 24 | 16777215);
            }
        }

        return nativeImage;
    }

    private static Identifier registerTexture(String text, NativeImage image) {
        Identifier id = Identifier.of("zelesta", text);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new Unnamed_Dbi(id::toString, image));
        return id;
    }

    private GlowSpriteCache() {
    }

    public static void mark(DrawContext context, float x, float y, float size, float angle, int var5) {
        if (var5 >>> 24 != 0 && loadTextures()) {
            int i = 0;

            while (i + 1 < intValues.length && (float)intValues[i + 1] >= size) {
                i++;
            }

            drawRotatedSprite(context, identifiers[i], intValues[i], x, y, size, angle, var5);
        }
    }

    public static void glow(DrawContext context, float x, float y, float size, float angle, int var5) {
        if (var5 >>> 24 != 0 && loadTextures()) {
            drawRotatedSprite(context, identifier, width, x, y, size * 2.0F, angle, var5);
        }
    }

    public static void preload(int var0) {
        loadTextures();
        MAP.computeIfAbsent(var0, GlowSpriteCache::capTexture);
        MAP_2.computeIfAbsent(var0, GlowSpriteCache::haloTexture);
    }

    public static void capsule(DrawContext context, float var1, float var2, float var3, int var4, int var5) {
        if (var5 >>> 24 != 0 && !(var3 <= 0.0F)) {
            drawCappedSprite(context, MAP.computeIfAbsent(var4, GlowSpriteCache::capTexture), var4, var1, var2, var3, var5);
        }
    }

    public static void halo(DrawContext context, float var1, float var2, float var3, int var4, int var5) {
        if (var5 >>> 24 != 0 && !(var3 <= 0.0F)) {
            int i = var4 * 3;
            drawCappedSprite(context, MAP_2.computeIfAbsent(var4, GlowSpriteCache::haloTexture), var4 + i * 2, var1 - (float)i, var2 - (float)i, var3 + (float)(i * 2), var5);
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_bm {
        float at(float var1, float var2);
    }
}
