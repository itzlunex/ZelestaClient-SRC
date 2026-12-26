package zelesta.hud.render.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudColors;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class TextureQuads {
    private static final float[] FLOAT_VALUES = new float[4];
    private static final float[] FLOAT_VALUES_2 = new float[4];

    private TextureQuads() {
    }

    public static void renderPreparedDraws(
        DrawContext var0,
        GpuTextureView var1,
        GpuSampler var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        Corners var11,
        float var12
    ) {
        priv_eau(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, -1, -1);
    }

    public static void renderPreparedDraws(
        DrawContext var0,
        AbstractTexture var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        Corners var10,
        float var11
    ) {
        tinted(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, -1, -1);
    }

    public static void playerFace(DrawContext var0, Identifier var1, float var2, float var3, float var4, Corners var5, float var6) {
        AbstractTexture abstracttexture = MinecraftClient.getInstance().getTextureManager().getTexture(var1);
        renderPreparedDraws(var0, abstracttexture, 0.125F, 0.125F, 0.25F, 0.25F, var2, var3, var4, var4, var5, var6);
        renderPreparedDraws(var0, abstracttexture, 0.625F, 0.125F, 0.75F, 0.25F, var2, var3, var4, var4, var5, var6);
    }

    private static void priv_eau(
        DrawContext var0,
        GpuTextureView var1,
        GpuSampler var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        Corners var11,
        float var12,
        int var13,
        int var14
    ) {
        KawaseBlur kawaseblur = HudPipelines.roundedImage();
        if (!(var9 <= 0.0F) && !(var10 <= 0.0F) && !(var12 <= 0.001F)) {
            var11.writeRadii(FLOAT_VALUES, 0);
            var11.writeShapes(FLOAT_VALUES_2, 0);
            kawaseblur.safeGetUniform("Size").setter(var9, var10);
            kawaseblur.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            kawaseblur.safeGetUniform("Corner").setter(FLOAT_VALUES_2[0], FLOAT_VALUES_2[1], FLOAT_VALUES_2[2], FLOAT_VALUES_2[3]);
            kawaseblur.safeGetUniform("UvRect").setter(var3, var4, var5, var6);
            kawaseblur.setSampler("Sampler0", var1, var2);
            int i = HudColors.fade(var13, var12);
            int j = HudColors.fade(var14, var12);
            int k = var13 == var14 ? i : HudColors.lerp(i, j, 0.5F);
            Matrix4f matrix4f = GuiPrimitives.pose(var0);
            BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
            bufferbuilder.vertex(matrix4f, var7, var8, 0.0F).texture(0.0F, 0.0F).color(i);
            bufferbuilder.vertex(matrix4f, var7, var8 + var10, 0.0F).texture(0.0F, var10).color(k);
            bufferbuilder.vertex(matrix4f, var7 + var9, var8 + var10, 0.0F).texture(var9, var10).color(j);
            bufferbuilder.vertex(matrix4f, var7 + var9, var8, 0.0F).texture(var9, 0.0F).color(k);
            GuiPrimitives.add(var0, kawaseblur, BlendMode.NORMAL, bufferbuilder);
        }
    }

    public static void tinted(
        DrawContext var0,
        AbstractTexture var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        Corners var10,
        float var11,
        int var12,
        int var13
    ) {
        if (var1 != null && var1.getGlTextureView() != null) {
            GpuSampler gpusampler = var1.getSampler() != null ? var1.getSampler() : RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            priv_eau(var0, var1.getGlTextureView(), gpusampler, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13);
        }
    }
}
