package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class ArmorGlassPipeline {
    private static final Identifier SCENE = Identifier.of("client", "liquid_armor/scene");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/armor_glass"))
            .withVertexShader(Identifier.of("client", "core/armor_glass"))
            .withFragmentShader(Identifier.of("client", "core/armor_glass"))
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS)
            .build()
    );
    private static final Map<Identifier, RenderLayer> MAP = new HashMap<>();
    private static ArmorGlassPipeline.Inner_om innerOm;
    private static boolean worldPass;
    private static boolean flag;

    private static int clampByte(float var0) {
        return Math.max(0, Math.min(255, Math.round(var0)));
    }

    private ArmorGlassPipeline() {
    }

    public static RenderLayer layer(Identifier id) {
        flag = true;
        return MAP.computeIfAbsent(
            id,
            id2 -> RenderLayer.of(
                    "liquid_armor_glass",
                    RenderSetup.builder(RENDER_PIPELINE)
                        .texture("Sampler0", id2)
                        .texture("Sampler1", SCENE)
                        .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                        .translucent()
                        .expectedBufferSize(1536)
                        .build()
                )
        );
    }

    public static void captureScene() {
        if (flag) {
            MinecraftClient client = MinecraftClient.getInstance();
            Framebuffer framebuffer = client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
                boolean flagx = innerOm == null;
                if (flagx) {
                    innerOm = new ArmorGlassPipeline.Inner_om();
                }

                innerOm.ensure(framebuffer.textureWidth, framebuffer.textureHeight);
                if (flagx) {
                    client.getTextureManager().registerTexture(SCENE, innerOm);
                }

                RenderSystem.getDevice()
                    .createCommandEncoder()
                    .copyTextureToTexture(framebuffer.getColorAttachment(), innerOm.getGlTexture(), 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
            }
        }
    }

    public static void endWorldPass() {
        worldPass = false;
    }

    public static void beginWorldPass() {
        worldPass = true;
        flag = false;
    }

    public static boolean isWorldPass() {
        return worldPass;
    }

    public static int packMaterial(float refraction, float shine, float edges, float speed) {
        int i = clampByte(refraction * 10.0F) | clampByte(edges * 50.0F) << 8;
        int j = clampByte(shine * 50.0F) | clampByte(speed * 50.0F) << 8;
        return i | j << 16;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_om extends AbstractTexture {
        private int textureWidth;
        private int textureHeight;

        public void ensure(int textureWidth, int textureHeight) {
            if (this.glTexture == null || textureWidth != this.textureWidth || textureHeight != this.textureHeight) {
                if (this.glTextureView != null) {
                    this.glTextureView.close();
                }

                if (this.glTexture != null) {
                    this.glTexture.close();
                }

                this.glTexture = RenderSystem.getDevice().createTexture(() -> "client:liquid_armor_scene", 5, TextureFormat.RGBA8, textureWidth, textureHeight, 1, 1);
                this.glTextureView = RenderSystem.getDevice().createTextureView(this.glTexture);
                this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                this.textureWidth = textureWidth;
                this.textureHeight = textureHeight;
            }
        }
    }
}
