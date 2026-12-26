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
    private static int intValue;
    private static Identifier[] identifiers;
    private static int[] intValues;
    private static boolean flag;
    private static final Map<Integer, Identifier> MAP = new HashMap<>();
    private static final Map<Integer, Identifier> MAP_2 = new HashMap<>();

    private static boolean priv_qnu() {
        if (identifiers != null) {
            return true;
        } else if (flag) {
            return false;
        } else {
            flag = true;

            try {
                NativeImage nativeimage = priv_knu("/assets/zelesta/textures/boot_glow.png");
                intValue = nativeimage.getWidth();
                identifier = priv_hnu("boot_glow", nativeimage);
                NativeImage nativeimage1 = priv_knu("/assets/zelesta/textures/boot_mark.png");
                Identifier[] aidentifier = new Identifier[4];
                intValues = new int[4];

                for (int i = 0; i < 4; i++) {
                    NativeImage nativeimage2 = i + 1 < 4 ? priv_dnu(nativeimage1) : null;
                    intValues[i] = nativeimage1.getWidth();
                    aidentifier[i] = priv_hnu("boot_mark_" + i, nativeimage1);
                    nativeimage1 = nativeimage2;
                }

                identifiers = aidentifier;
                return true;
            } catch (IOException var5) {
                ZelestaHud.LOGGER.warn("[zelesta] boot art failed: {}", var5.getMessage());
                return false;
            }
        }
    }

    private static void priv_bnu(DrawContext var0, Identifier var1, int var2, float var3, float var4, float var5, int var6) {
        int i = var2 / 2;
        float f = Math.min((float)i, var5 / 2.0F);
        Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var3, var4);
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.scale(f / (float)i, 1.0F);
        var0.drawTexture(RenderPipelines.GUI_TEXTURED, var1, 0, 0, 0.0F, 0.0F, i, var2, var2, var2, var6);
        matrix3x2fstack.popMatrix();
        float f1 = var5 - f * 2.0F;
        if (f1 > 0.0F) {
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(f, 0.0F);
            matrix3x2fstack.scale(f1, 1.0F);
            var0.drawTexture(RenderPipelines.GUI_TEXTURED, var1, 0, 0, (float)i - 0.5F, 0.0F, 1, var2, 1, var2, var2, var2, var6);
            matrix3x2fstack.popMatrix();
        }

        matrix3x2fstack.translate(var5 - f, 0.0F);
        matrix3x2fstack.scale(f / (float)i, 1.0F);
        var0.drawTexture(RenderPipelines.GUI_TEXTURED, var1, 0, 0, (float)i, 0.0F, i, var2, var2, var2, var6);
        matrix3x2fstack.popMatrix();
    }

    private static NativeImage priv_knu(String var0) throws IOException {
        NativeImage nativeimage;
        try (InputStream inputstream = GlowSpriteCache.class.getResourceAsStream(var0)) {
            if (inputstream == null) {
                throw new IOException("missing " + var0);
            }

            nativeimage = NativeImage.read(inputstream);
        }

        return nativeimage;
    }

    private static Identifier priv_tnu(int var0) {
        float f = (float)var0 / 2.0F;
        return priv_jnu(
            "boot_cap_" + var0, var0, (var1x, var2) -> Math.clamp(f - (float)Math.hypot((double)(var1x - f), (double)(var2 - f)) + 0.5F, 0.0F, 1.0F)
        );
    }

    private static Identifier priv_jnu(String var0, int var1, GlowSpriteCache.Callback_bm var2) {
        NativeImage nativeimage = new NativeImage(var1, var1, false);

        for (int i = 0; i < var1; i++) {
            for (int j = 0; j < var1; j++) {
                nativeimage.setColorArgb(j, i, Math.round(var2.at((float)j + 0.5F, (float)i + 0.5F) * 255.0F) << 24 | 16777215);
            }
        }

        return priv_hnu(var0, nativeimage);
    }

    private static void priv_anu(DrawContext var0, Identifier var1, int var2, float var3, float var4, float var5, float var6, int var7) {
        Matrix3x2fStack matrix3x2fstack = var0.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var3, var4);
        matrix3x2fstack.rotate(var6);
        matrix3x2fstack.scale(var5 / (float)var2);
        matrix3x2fstack.translate((float)(-var2) / 2.0F, (float)(-var2) / 2.0F);
        var0.drawTexture(RenderPipelines.GUI_TEXTURED, var1, 0, 0, 0.0F, 0.0F, var2, var2, var2, var2, var7);
        matrix3x2fstack.popMatrix();
    }

    private static Identifier priv_cnu(int var0) {
        int i = var0 * 3;
        int j = var0 + i * 2;
        float f = (float)j / 2.0F;
        Random random = new Random((long)var0);
        return priv_jnu("boot_halo_" + var0, j, (var4x, var5) -> {
            float f1 = Math.max(0.0F, (float)Math.hypot((double)(var4x - f), (double)(var5 - f)) - (float)var0 / 2.0F) / (float)i;
            if (f1 >= 1.0F) {
                return 0.0F;
            } else {
                float f2 = (float)Math.exp((double)(-f1 * f1 * 4.5F)) * (1.0F - f1) * (1.0F - f1);
                return Math.clamp(f2 + (random.nextFloat() - 0.5F) / 255.0F, 0.0F, 1.0F);
            }
        });
    }

    private static NativeImage priv_dnu(NativeImage var0) {
        int i = var0.getWidth() / 2;
        NativeImage nativeimage = new NativeImage(i, i, false);

        for (int j = 0; j < i; j++) {
            for (int k = 0; k < i; k++) {
                int l = (var0.getColorArgb(k * 2, j * 2) >>> 24)
                    + (var0.getColorArgb(k * 2 + 1, j * 2) >>> 24)
                    + (var0.getColorArgb(k * 2, j * 2 + 1) >>> 24)
                    + (var0.getColorArgb(k * 2 + 1, j * 2 + 1) >>> 24);
                nativeimage.setColorArgb(k, j, (l + 2) / 4 << 24 | 16777215);
            }
        }

        return nativeimage;
    }

    private static Identifier priv_hnu(String var0, NativeImage var1) {
        Identifier identifierx = Identifier.of("zelesta", var0);
        MinecraftClient.getInstance().getTextureManager().registerTexture(identifierx, new Unnamed_Dbi(identifierx::toString, var1));
        return identifierx;
    }

    private GlowSpriteCache() {
    }

    public static void mark(DrawContext var0, float var1, float var2, float var3, float var4, int var5) {
        if (var5 >>> 24 != 0 && priv_qnu()) {
            int i = 0;

            while (i + 1 < intValues.length && (float)intValues[i + 1] >= var3) {
                i++;
            }

            priv_anu(var0, identifiers[i], intValues[i], var1, var2, var3, var4, var5);
        }
    }

    public static void glow(DrawContext var0, float var1, float var2, float var3, float var4, int var5) {
        if (var5 >>> 24 != 0 && priv_qnu()) {
            priv_anu(var0, identifier, intValue, var1, var2, var3 * 2.0F, var4, var5);
        }
    }

    public static void preload(int var0) {
        priv_qnu();
        MAP.computeIfAbsent(var0, GlowSpriteCache::priv_tnu);
        MAP_2.computeIfAbsent(var0, GlowSpriteCache::priv_cnu);
    }

    public static void capsule(DrawContext var0, float var1, float var2, float var3, int var4, int var5) {
        if (var5 >>> 24 != 0 && !(var3 <= 0.0F)) {
            priv_bnu(var0, MAP.computeIfAbsent(var4, GlowSpriteCache::priv_tnu), var4, var1, var2, var3, var5);
        }
    }

    public static void halo(DrawContext var0, float var1, float var2, float var3, int var4, int var5) {
        if (var5 >>> 24 != 0 && !(var3 <= 0.0F)) {
            int i = var4 * 3;
            priv_bnu(var0, MAP_2.computeIfAbsent(var4, GlowSpriteCache::priv_cnu), var4 + i * 2, var1 - (float)i, var2 - (float)i, var3 + (float)(i * 2), var5);
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_bm {
        float at(float var1, float var2);
    }
}
