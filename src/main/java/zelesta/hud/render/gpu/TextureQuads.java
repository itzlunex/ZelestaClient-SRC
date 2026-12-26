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
    private static final float[] LAB = new float[4];

    private TextureQuads() {
    }

    public static void renderPreparedDraws(
        DrawContext penalizedPathLength,
        GpuTextureView view,
        GpuSampler sampler,
        float var3,
        float var4,
        float var5,
        float var6,
        float x,
        float var8,
        float width,
        float width2,
        Corners none,
        float alpha
    ) {
        drawTextureQuad(penalizedPathLength, view, sampler, var3, var4, var5, var6, x, var8, width, width2, none, alpha, -1, -1);
    }

    public static void renderPreparedDraws(
        DrawContext penalizedPathLength,
        AbstractTexture texture,
        float var2,
        float var3,
        float var4,
        float var5,
        float x,
        float y,
        float width,
        float width2,
        Corners none,
        float getAlpha
    ) {
        tinted(penalizedPathLength, texture, var2, var3, var4, var5, x, y, width, width2, none, getAlpha, -1, -1);
    }

    public static void playerFace(DrawContext penalizedPathLength, Identifier skinTexture, float x, float y, float width, Corners none, float getAlpha) {
        AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(skinTexture);
        renderPreparedDraws(penalizedPathLength, texture, 0.125F, 0.125F, 0.25F, 0.25F, x, y, width, width, none, getAlpha);
        renderPreparedDraws(penalizedPathLength, texture, 0.625F, 0.125F, 0.75F, 0.25F, x, y, width, width, none, getAlpha);
    }

    private static void drawTextureQuad(
        DrawContext penalizedPathLength,
        GpuTextureView glTextureView,
        GpuSampler sampler,
        float var3,
        float var4,
        float var5,
        float var6,
        float x,
        float y,
        float width,
        float width2,
        Corners none,
        float alpha,
        int color,
        int color2
    ) {
        KawaseBlur roundedImage = HudPipelines.roundedImage();
        if (!(width <= 0.0F) && !(width2 <= 0.0F) && !(alpha <= 0.001F)) {
            none.writeRadii(FLOAT_VALUES, 0);
            none.writeShapes(LAB, 0);
            roundedImage.safeGetUniform("Size").setter(width, width2);
            roundedImage.safeGetUniform("Radius").setter(FLOAT_VALUES[0], FLOAT_VALUES[1], FLOAT_VALUES[2], FLOAT_VALUES[3]);
            roundedImage.safeGetUniform("Corner").setter(LAB[0], LAB[1], LAB[2], LAB[3]);
            roundedImage.safeGetUniform("UvRect").setter(var3, var4, var5, var6);
            roundedImage.setSampler("Sampler0", glTextureView, sampler);
            int from = HudColors.fade(color, alpha);
            int to = HudColors.fade(color2, alpha);
            int k = color == color2 ? from : HudColors.lerp(from, to, 0.5F);
            Matrix4f matrix = GuiPrimitives.pose(penalizedPathLength);
            BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(roundedImage);
            bufferBuilder.vertex(matrix, x, y, 0.0F).texture(0.0F, 0.0F).color(from);
            bufferBuilder.vertex(matrix, x, y + width2, 0.0F).texture(0.0F, width2).color(k);
            bufferBuilder.vertex(matrix, x + width, y + width2, 0.0F).texture(width, width2).color(to);
            bufferBuilder.vertex(matrix, x + width, y, 0.0F).texture(width, 0.0F).color(k);
            GuiPrimitives.add(penalizedPathLength, roundedImage, BlendMode.NORMAL, bufferBuilder);
        }
    }

    public static void tinted(
        DrawContext penalizedPathLength,
        AbstractTexture texture,
        float var2,
        float var3,
        float var4,
        float var5,
        float x,
        float y,
        float width,
        float width2,
        Corners none,
        float getAlpha,
        int color,
        int color2
    ) {
        if (texture != null && texture.getGlTextureView() != null) {
            GpuSampler sampler = texture.getSampler() != null ? texture.getSampler() : RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            drawTextureQuad(penalizedPathLength, texture.getGlTextureView(), sampler, var2, var3, var4, var5, x, y, width, width2, none, getAlpha, color, color2);
        }
    }
}
