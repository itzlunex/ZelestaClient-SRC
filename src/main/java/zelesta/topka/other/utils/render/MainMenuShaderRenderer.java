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
    private GpuBuffer uniformBuffer;
    private GpuBuffer uniformBuffer2;
    private GpuBuffer buffer;
    private SimpleFramebuffer simpleFramebuffer;
    private GpuTextureView glTextureView;

    private static float smoothStep(float var0) {
        float clamped = Math.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private GpuBuffer createUniformBuffer(String text) {
        return RenderSystem.getDevice().createBuffer(() -> text, 136, (long)(this.floatValues.length * 4));
    }

    private static float hash(float var0, float var1) {
        float f = fract(var0 * 0.1031F);
        float f1 = fract(var1 * 0.1031F);
        float f2 = f * (f1 + 33.33F) + f1 * (f + 33.33F) + f * (f + 33.33F);
        return fract((f + f2 + f1 + f2) * (f + f2));
    }

    private static float fract(float var0) {
        return var0 - (float)Math.floor((double)var0);
    }

    private void ensureBuffers() {
        if (this.byteBuffer == null) {
            this.byteBuffer = MemoryUtil.memAlloc(this.floatValues.length * 4);
            this.uniformBuffer = this.createUniformBuffer("client:main_menu_world_terrain");
            this.uniformBuffer2 = this.createUniformBuffer("client:main_menu_world_composite");
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0).flip();
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:main_menu_world_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
        }
    }

    private void drawPass(
        GpuBuffer uniformBuffer,
        GpuTextureView colorAttachmentView,
        GpuTextureView glTextureView,
        GpuSampler gpuSampler,
        GpuTextureView glTextureView2,
        GpuSampler gpuSampler2,
        GpuTextureView glTextureView3,
        GpuSampler gpuSampler3
    ) {
        this.byteBuffer.clear();
        this.byteBuffer.asFloatBuffer().put(this.floatValues);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.writeToBuffer(uniformBuffer.slice(), this.byteBuffer);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:main_menu_world", colorAttachmentView, OptionalInt.empty());

        try {
            renderPass.setPipeline(RENDER_PIPELINE);
            renderPass.setVertexBuffer(0, this.buffer);
            renderPass.bindTexture("Sampler0", glTextureView, gpuSampler);
            renderPass.bindTexture("Sampler1", glTextureView2, gpuSampler2);
            renderPass.bindTexture("Sampler2", glTextureView3, gpuSampler3);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("MainMenuWorldData", uniformBuffer);
            renderPass.draw(0, 6);
        } catch (Throwable throwable) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
            }

            throw throwable;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private static float noise(float var0, float var1) {
        float f = (float)Math.floor((double)var0);
        float f1 = (float)Math.floor((double)var1);
        float f2 = var0 - f;
        float f3 = var1 - f1;
        float f4 = f2 * f2 * (3.0F - 2.0F * f2);
        float f5 = f3 * f3 * (3.0F - 2.0F * f3);
        float f6 = hash(f, f1) + (hash(f + 1.0F, f1) - hash(f, f1)) * f4;
        float f7 = hash(f, f1 + 1.0F) + (hash(f + 1.0F, f1 + 1.0F) - hash(f, f1 + 1.0F)) * f4;
        return f6 + (f7 - f6) * f5;
    }

    public MainMenuShaderRenderer() {
        for (int i = 0; i < TEXTS.length; i++) {
            this.identifiers[i] = Identifier.ofVanilla("block/" + TEXTS[i]);
        }
    }

    public void set(int var1, float x, float y, float z, float var5) {
        int i = var1 * 4;
        this.floatValues[i] = x;
        this.floatValues[i + 1] = y;
        this.floatValues[i + 2] = z;
        this.floatValues[i + 3] = var5;
    }

    public void close() {
        if (this.byteBuffer != null) {
            this.uniformBuffer.close();
            this.uniformBuffer2.close();
            this.buffer.close();
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
            if (this.simpleFramebuffer != null) {
                this.simpleFramebuffer.delete();
                this.simpleFramebuffer = null;
            }
        }
    }

    public void render(float var1, boolean var2, float var3, GpuTextureView gpuTextureView) {
        MinecraftClient client = MinecraftClient.getInstance();
        Framebuffer framebuffer = client.getFramebuffer();
        SpriteAtlasTexture atlasTexture = client.getAtlasManager().getAtlasTexture(Atlases.BLOCKS);
        if (framebuffer != null && atlasTexture != null) {
            Batch2D.flushPending();
            this.ensureBuffers();
            int textureWidth = framebuffer.textureWidth;
            int textureHeight = framebuffer.textureHeight;
            int x = Math.max(1, Math.round((float)textureWidth * var1));
            int y = Math.max(1, Math.round((float)textureHeight * var1));
            GpuTextureView glTextureView = atlasTexture.getGlTextureView();
            boolean flag = var2 || glTextureView != this.glTextureView;
            if (this.simpleFramebuffer == null) {
                this.simpleFramebuffer = new SimpleFramebuffer("client_main_menu_world", x, y, false);
                flag = true;
            } else if (this.simpleFramebuffer.textureWidth != x || this.simpleFramebuffer.textureHeight != y) {
                this.simpleFramebuffer.resize(x, y);
                flag = true;
            }

            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST, true);
            if (flag) {
                for (int i1 = 0; i1 < this.identifiers.length; i1++) {
                    Sprite sprite = atlasTexture.getSprite(this.identifiers[i1]);
                    this.set(39 + i1, sprite.getMinU(), sprite.getMinV(), sprite.getMaxU(), sprite.getMaxV());
                }

                this.glTextureView = glTextureView;
                this.set(0, (float)x, (float)y, 0.0F, var3);
                this.set(88, 0.0F, 0.0F, 0.0F, 0.0F);
                this.drawPass(
                    this.uniformBuffer, this.simpleFramebuffer.getColorAttachmentView(), glTextureView, gpuSampler, glTextureView, gpuSampler, glTextureView, gpuSampler
                );
            }

            this.set(0, (float)textureWidth, (float)textureHeight, (float)(Util.getMeasuringTimeMs() % 3600000L) / 1000.0F, var3);
            this.set(88, 1.0F, 0.0F, 0.0F, 0.0F);
            this.drawPass(
                this.uniformBuffer2,
                framebuffer.getColorAttachmentView(),
                glTextureView,
                gpuSampler,
                this.simpleFramebuffer.getColorAttachmentView(),
                RenderSystem.getSamplerCache().get(FilterMode.LINEAR),
                gpuTextureView != null && !gpuTextureView.isClosed() ? gpuTextureView : glTextureView,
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

        public float ground(float x, float z, MainMenuShaderRenderer.Stage stage) {
            float f = (float)Math.floor((double)x) + 0.5F;
            float f1 = (float)Math.floor((double)z) + 0.5F;
            float f2 = Math.max(Math.abs(f - stage.x()) - stage.halfSpan() - 1.0F, 0.0F);
            float f3 = Math.max(Math.abs(f1 - stage.z()) - 3.0F, 0.0F);
            float f4 = 1.0F - MainMenuShaderRenderer.smoothStep((float)Math.sqrt((double)(f2 * f2 + f3 * f3)) / 10.0F);
            float f5 = this.blockHeight(x, z);
            return (float)Math.floor((double)(f5 + (stage.height() - f5) * f4 + 0.5F)) + 1.0F;
        }

        private Biome(String label, float base, float amp, float water, boolean mesa) {
            this.label = label;
            this.base = base;
            this.amp = amp;
            this.water = water;
            this.mesa = mesa;
        }

        public float blockHeight(float x, float z) {
            float x2 = (float)Math.floor((double)x);
            float z2 = (float)Math.floor((double)z);
            float f2 = MainMenuShaderRenderer.smoothStep((-z2 - 18.0F) / 16.0F);
            float f3 = MainMenuShaderRenderer.noise(x2 * 0.035F, z2 * 0.035F) * 0.7F
                + MainMenuShaderRenderer.noise(x2 * 0.09F + 17.0F, z2 * 0.09F + 17.0F) * 0.3F;
            return this.mesa
                ? (float)Math.floor((double)(this.base + (MainMenuShaderRenderer.smoothStep((f3 - 0.42F) / 0.08F) * this.amp + (f3 - 0.5F) * 4.0F) * 0.55F * f2))
                : (float)Math.floor((double)(this.base + (f3 - 0.5F) * 2.0F * this.amp * 0.55F * f2));
        }

        public float waterTop() {
            return this.water + 1.0F;
        }

        public float stageHeight(float x, float z) {
            return Math.max(this.blockHeight(x, z), this.water + 1.0F);
        }

        public float surface(float x, float z, MainMenuShaderRenderer.Stage stage) {
            return Math.max(this.ground(x, z, stage), this.waterTop());
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Stage(float x, float halfSpan, float z, float height) {
    }
}
