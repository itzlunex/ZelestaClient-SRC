package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Atlases;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Util;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class MainMenuShaderRenderer {
    public static final int SLOT_VIEW = 1;
    public static final int SLOT_PARALLAX = 2;
    public static final int SLOT_SUN = 3;
    public static final int SLOT_MATERIAL = 4;
    public static final int SLOT_COLOR_TOP = 5;
    public static final int SLOT_COLOR_BOTTOM = 6;
    public static final int SLOT_LETTER_POS = 140;
    public static final int SLOT_LETTER_ROT = 158;
    public static final int SLOT_EXTRA = 80;
    public static final int SLOT_STAGE = 81;
    public static final int SLOT_PLAYER = 89;
    public static final int SLOT_PLAYER_INFO = 137;
    public static final int SLOT_PLAYER_BOUND = 138;
    public static final int SLOT_WEATHER = 139;
    private static final int INT_VALUE = 39;
    private static final int INT_VALUE_2 = 88;
    private static final int INT_VALUE_3 = 256;
    private static final String[] TEXTS = new String[]{
        "grass_block_top",
        "grass_block_side",
        "dirt",
        "stone",
        "sand",
        "sandstone",
        "snow",
        "grass_block_snow",
        "oak_log",
        "oak_log_top",
        "oak_leaves",
        "spruce_log",
        "spruce_leaves",
        "birch_log",
        "birch_leaves",
        "cherry_log",
        "cherry_leaves",
        "cactus_side",
        "water_still",
        "short_grass",
        "poppy",
        "dandelion",
        "cornflower",
        "dead_bush",
        "red_sand",
        "terracotta",
        "orange_terracotta",
        "yellow_terracotta",
        "white_terracotta",
        "red_terracotta",
        "fern",
        "cactus_top",
        "netherrack",
        "crimson_stem",
        "nether_wart_block",
        "lava_still",
        "crimson_roots",
        "end_stone",
        "chorus_plant",
        "chorus_flower",
        "glowstone"
    };
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/main_menu_world"))
            .withVertexShader(Identifier.of("client", "core/shader_sky_quad"))
            .withFragmentShader(Identifier.of("client", "core/main_menu_world"))
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("MainMenuWorldData", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withSampler("Sampler2")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private final float[] floatValues = new float[INT_VALUE_3 * 4];
    private final Identifier[] identifiers = new Identifier[TEXTS.length];
    private ByteBuffer byteBuffer;
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private GpuBuffer gpuBuffer3;
    private SimpleFramebuffer simpleFramebuffer;
    private GpuTextureView gpuTextureView;

    private static float priv_qse(float var0) {
        float f = Math.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private GpuBuffer priv_sse(String var1) {
        return RenderSystem.getDevice().createBuffer(() -> var1, 136, (long)(this.floatValues.length * 4));
    }

    private static float priv_ese(float var0, float var1) {
        float f = priv_xse(var0 * 0.1031F);
        float f1 = priv_xse(var1 * 0.1031F);
        float f2 = f * (f1 + 33.33F) + f1 * (f + 33.33F) + f * (f + 33.33F);
        return priv_xse((f + f2 + f1 + f2) * (f + f2));
    }

    private static float priv_xse(float var0) {
        return var0 - (float)Math.floor((double)var0);
    }

    private void priv_zse() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(this.floatValues.length * 4);
            this.gpuBuffer = this.priv_sse("client:main_menu_world_terrain");
            this.gpuBuffer2 = this.priv_sse("client:main_menu_world_composite");
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            this.gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "client:main_menu_world_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
        }
    }

    private void priv_rse(
        GpuBuffer var1,
        GpuTextureView var2,
        GpuTextureView var3,
        GpuSampler var4,
        GpuTextureView var5,
        GpuSampler var6,
        GpuTextureView var7,
        GpuSampler var8
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.asFloatBuffer().put(this.floatValues);
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        commandencoder.writeToBuffer(var1.slice(), this.byteBuffer);
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:main_menu_world", var2, OptionalInt.empty());

        try {
            renderpass.setPipeline(RENDER_PIPELINE);
            renderpass.setVertexBuffer(0, this.gpuBuffer3);
            renderpass.bindTexture("Sampler0", var3, var4);
            renderpass.bindTexture("Sampler1", var5, var6);
            renderpass.bindTexture("Sampler2", var7, var8);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("MainMenuWorldData", var1);
            renderpass.draw(0, 6);
        } catch (Throwable var15) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var14) {
                    var15.addSuppressed(var14);
                }
            }

            throw var15;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private static float priv_ise(float var0, float var1) {
        float f = (float)Math.floor((double)var0);
        float f1 = (float)Math.floor((double)var1);
        float f2 = var0 - f;
        float f3 = var1 - f1;
        float f4 = f2 * f2 * (3.0F - 2.0F * f2);
        float f5 = f3 * f3 * (3.0F - 2.0F * f3);
        float f6 = priv_ese(f, f1) + (priv_ese(f + 1.0F, f1) - priv_ese(f, f1)) * f4;
        float f7 = priv_ese(f, f1 + 1.0F) + (priv_ese(f + 1.0F, f1 + 1.0F) - priv_ese(f, f1 + 1.0F)) * f4;
        return f6 + (f7 - f6) * f5;
    }

    public MainMenuShaderRenderer() {
        for (int i = 0; i < TEXTS.length; i++) {
            this.identifiers[i] = Identifier.ofVanilla("block/" + TEXTS[i]);
        }
    }

    public void set(int var1, float var2, float var3, float var4, float var5) {
        int i = var1 * 4;
        this.floatValues[i] = var2;
        this.floatValues[i + 1] = var3;
        this.floatValues[i + 2] = var4;
        this.floatValues[i + 3] = var5;
    }

    public void close() {
        if (this.byteBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer2.close();
            this.gpuBuffer3.close();
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
            if (this.simpleFramebuffer != null) {
                this.simpleFramebuffer.delete();
                this.simpleFramebuffer = null;
            }
        }
    }

    public void render(float var1, boolean var2, float var3, GpuTextureView var4) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Framebuffer framebuffer = minecraftclient.getFramebuffer();
        SpriteAtlasTexture spriteatlastexture = minecraftclient.getAtlasManager().getAtlasTexture(Atlases.BLOCKS);
        if (framebuffer != null && spriteatlastexture != null) {
            Batch2D.flushPending();
            this.priv_zse();
            int i = framebuffer.textureWidth;
            int j = framebuffer.textureHeight;
            int k = Math.max(1, Math.round((float)i * var1));
            int l = Math.max(1, Math.round((float)j * var1));
            GpuTextureView gputextureview = spriteatlastexture.getGlTextureView();
            boolean flag = var2 || gputextureview != this.gpuTextureView;
            if (this.simpleFramebuffer == null) {
                this.simpleFramebuffer = new SimpleFramebuffer("client_main_menu_world", k, l, false);
                flag = true;
            } else if (this.simpleFramebuffer.textureWidth != k || this.simpleFramebuffer.textureHeight != l) {
                this.simpleFramebuffer.resize(k, l);
                flag = true;
            }

            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST, true);
            if (flag) {
                for (int i1 = 0; i1 < this.identifiers.length; i1++) {
                    Sprite sprite = spriteatlastexture.getSprite(this.identifiers[i1]);
                    this.set(39 + i1, sprite.getMinU(), sprite.getMinV(), sprite.getMaxU(), sprite.getMaxV());
                }

                this.gpuTextureView = gputextureview;
                this.set(0, (float)k, (float)l, 0.0F, var3);
                this.set(88, 0.0F, 0.0F, 0.0F, 0.0F);
                this.priv_rse(
                    this.gpuBuffer, this.simpleFramebuffer.getColorAttachmentView(), gputextureview, gpusampler, gputextureview, gpusampler, gputextureview, gpusampler
                );
            }

            this.set(0, (float)i, (float)j, (float)(Util.getMeasuringTimeMs() % 3600000L) / 1000.0F, var3);
            this.set(88, 1.0F, 0.0F, 0.0F, 0.0F);
            this.priv_rse(
                this.gpuBuffer2,
                framebuffer.getColorAttachmentView(),
                gputextureview,
                gpusampler,
                this.simpleFramebuffer.getColorAttachmentView(),
                RenderSystem.getSamplerCache().get(FilterMode.LINEAR),
                var4 != null && !var4.isClosed() ? var4 : gputextureview,
                RenderSystem.getSamplerCache().get(FilterMode.NEAREST)
            );
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Biome {
        PLAINS("Plains", 8.0F, 4.0F, 5.0F, false),
        BIRCH_FOREST("Birch Forest", 8.0F, 5.0F, 3.0F, false),
        CHERRY_GROVE("Cherry Grove", 10.0F, 8.0F, 3.0F, false),
        SNOWY_TAIGA("Snowy Taiga", 8.0F, 7.0F, 3.0F, false),
        DESERT("Desert", 8.0F, 3.5F, -100.0F, false),
        BADLANDS("Badlands", 6.0F, 16.0F, -100.0F, true),
        SWAMP("Swamp", 7.0F, 3.0F, 6.0F, false),
        NETHER("Nether", 7.0F, 5.0F, 6.0F, false),
        END("The End", 8.0F, 3.0F, -100.0F, false),
        DARK("Dark", 8.0F, 4.0F, 5.0F, false);

        public final String label;
        public final float base;
        public final float amp;
        public final float water;
        public final boolean mesa;

        public float ground(float var1, float var2, MainMenuShaderRenderer.Stage var3) {
            float f = (float)Math.floor((double)var1) + 0.5F;
            float f1 = (float)Math.floor((double)var2) + 0.5F;
            float f2 = Math.max(Math.abs(f - var3.x()) - var3.halfSpan() - 1.0F, 0.0F);
            float f3 = Math.max(Math.abs(f1 - var3.z()) - 3.0F, 0.0F);
            float f4 = 1.0F - MainMenuShaderRenderer.priv_qse((float)Math.sqrt((double)(f2 * f2 + f3 * f3)) / 10.0F);
            float f5 = this.blockHeight(var1, var2);
            return (float)Math.floor((double)(f5 + (var3.height() - f5) * f4 + 0.5F)) + 1.0F;
        }

        private Biome(String var3, float var4, float var5, float var6, boolean var7) {
            this.label = var3;
            this.base = var4;
            this.amp = var5;
            this.water = var6;
            this.mesa = var7;
        }

        public float blockHeight(float var1, float var2) {
            float f = (float)Math.floor((double)var1);
            float f1 = (float)Math.floor((double)var2);
            float f2 = MainMenuShaderRenderer.priv_qse((-f1 - 18.0F) / 16.0F);
            float f3 = MainMenuShaderRenderer.priv_ise(f * 0.035F, f1 * 0.035F) * 0.7F
                + MainMenuShaderRenderer.priv_ise(f * 0.09F + 17.0F, f1 * 0.09F + 17.0F) * 0.3F;
            return this.mesa
                ? (float)Math.floor((double)(this.base + (MainMenuShaderRenderer.priv_qse((f3 - 0.42F) / 0.08F) * this.amp + (f3 - 0.5F) * 4.0F) * 0.55F * f2))
                : (float)Math.floor((double)(this.base + (f3 - 0.5F) * 2.0F * this.amp * 0.55F * f2));
        }

        public float waterTop() {
            return this.water + 1.0F;
        }

        public float stageHeight(float var1, float var2) {
            return Math.max(this.blockHeight(var1, var2), this.water + 1.0F);
        }

        public float surface(float var1, float var2, MainMenuShaderRenderer.Stage var3) {
            return Math.max(this.ground(var1, var2, var3), this.waterTop());
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Stage(float x, float halfSpan, float z, float height) {
    }
}
