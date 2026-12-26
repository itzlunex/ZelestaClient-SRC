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
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class JumpWavesRenderer {
    public static final int MAX_RIPPLES = 16;
    public static final String[] RING_ANIMATIONS = new String[]{"Expand", "Pulse", "Double Ring", "Implode", "Bounce", "Grow"};
    private static final int INT_VALUE = 1;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 3;
    private static final int INT_VALUE_4 = 4;
    private static final int INT_VALUE_5 = 5;
    private static final float FLOAT_VALUE = 0.22F;
    private static final float FLOAT_VALUE_2 = 0.3F;
    private static final float FLOAT_VALUE_3 = 0.035F;
    private static final float FLOAT_VALUE_4 = 0.0F;
    private static final float FLOAT_VALUE_5 = 1.0F;
    private static final RenderPipeline RENDER_PIPELINE = priv_wrt("glass_ripple");
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_wrt("water_ripple");
    private static final RenderPipeline RENDER_PIPELINE_3 = priv_wrt("hit_bubble");
    private static final RenderPipeline RENDER_PIPELINE_4 = priv_wrt("jump_shockwave");
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    private static final Matrix4f MATRIX4F_3 = new Matrix4f();
    private static final int INT_VALUE_6 = 64;
    private static final int INT_VALUE_7 = 16;
    private static final int INT_VALUE_8 = 704;
    private static final int INT_VALUE_9 = 16;
    private static GpuBuffer[] gpuBuffers;
    private static int intValue;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture gpuTexture;
    private static GpuTextureView gpuTextureView;
    private static GpuTexture gpuTexture2;
    private static GpuTextureView gpuTextureView2;
    private static int intValue2;
    private static int intValue3;

    private JumpWavesRenderer() {
    }

    public static void renderWorld(List<JumpWavesRenderer.Bubble> var0, JumpWavesRenderer.Look var1, Matrix4f var2, Matrix4f var3) {
        priv_prt(RENDER_PIPELINE, var0, var1, var2, var3);
    }

    public static void renderJumpWaves(List<JumpWavesRenderer.JumpWave> var0, int var1, Matrix4f var2, Matrix4f var3) {
        priv_prt(RENDER_PIPELINE_4, var0, new JumpWavesRenderer.Look(0, 0.0F, 0.0F, var1, 1.0F), var2, var3);
    }

    public static List<JumpWavesRenderer.Bubble> screenRings(float var0, float var1, float var2, float var3, float var4, int var5) {
        JumpWavesRenderer.Bubble jumpwavesrenderer$bubble = priv_grt(var0, var1, var2, var3, var4, var5);
        if (var5 == 2 && !(var4 <= 0.22F)) {
            float f = (var4 - 0.22F) / 0.78F;
            return List.of(jumpwavesrenderer$bubble, priv_grt(var0, var1, var2, var3, f, var5));
        } else {
            return List.of(jumpwavesrenderer$bubble);
        }
    }

    public static void renderBubbles(List<JumpWavesRenderer.Bubble> var0, JumpWavesRenderer.Data_ns var1, Matrix4f var2, Matrix4f var3) {
        priv_prt(RENDER_PIPELINE_3, var0, var1, var2, var3);
    }

    public static void renderWater(List<JumpWavesRenderer.Splash> var0, JumpWavesRenderer.Data_mu var1, Matrix4f var2, Matrix4f var3) {
        priv_prt(RENDER_PIPELINE_2, var0, var1, var2, var3);
    }

    public static void renderScreen(List<JumpWavesRenderer.Bubble> var0, JumpWavesRenderer.Look var1) {
        MATRIX4F_2.identity();
        MATRIX4F_3.identity();
        priv_lrt(RENDER_PIPELINE, var0, var1, 1.0F);
    }

    public static JumpWavesRenderer.Bubble groundRipple(Vec3d var0, Vec3d var1, float var2, float var3, float var4) {
        return new JumpWavesRenderer.Bubble(
            (float)(var0.x - var1.x),
            (float)(var0.y - var1.y),
            (float)(var0.z - var1.z),
            var2,
            var2 * priv_frt(var3),
            (float)Math.pow((double)(1.0F - var3), 1.2),
            var4,
            0.0F
        );
    }

    private static void priv_bbrt() {
        if (byteBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(704);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0).flip();
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_ripple_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            gpuBuffers = new GpuBuffer[16];
        }
    }

    private static float priv_yrt() {
        return (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
    }

    private static void priv_mrt(List<? extends JumpWavesRenderer.Callback_jy> var0, JumpWavesRenderer.Callback_jy var1, float var2, int var3, int var4) {
        int i = Math.max(0, var0.size() - 16);
        byteBuffer.clear();
        priv_aart(MATRIX4F_2);
        priv_aart(MATRIX4F_3);
        byteBuffer.putFloat((float)var3).putFloat((float)var4).putFloat((float)(var0.size() - i)).putFloat(var2);
        var1.write(byteBuffer);

        for (int j = i; j < var0.size(); j++) {
            var0.get(j).write(byteBuffer);
        }

        while (byteBuffer.position() < 704) {
            byteBuffer.putFloat(0.0F);
        }

        byteBuffer.flip();
    }

    private static void priv_tru() {
        if (gpuTextureView != null) {
            gpuTextureView.close();
            gpuTextureView = null;
        }

        if (gpuTexture != null) {
            gpuTexture.close();
            gpuTexture = null;
        }

        if (gpuTextureView2 != null) {
            gpuTextureView2.close();
            gpuTextureView2 = null;
        }

        if (gpuTexture2 != null) {
            gpuTexture2.close();
            gpuTexture2 = null;
        }
    }

    public static JumpWavesRenderer.Splash splash(Vec3d var0, Vec3d var1, float var2, float var3, float var4, int var5, float var6) {
        return new JumpWavesRenderer.Splash(
            (float)(var0.x - var1.x),
            (float)(var0.y - var1.y),
            (float)(var0.z - var1.z),
            var2,
            var3,
            var4,
            var5,
            var6
        );
    }

    private static void priv_nrt(ByteBuffer var0, int var1, float var2) {
        var0.putFloat((float)(var1 >> 16 & 0xFF) / 255.0F).putFloat((float)(var1 >> 8 & 0xFF) / 255.0F).putFloat((float)(var1 & 0xFF) / 255.0F).putFloat(var2);
    }

    public static JumpWavesRenderer.Bubble bubble(Vec3d var0, Vec3d var1, float var2, float var3, float var4, float var5, float var6) {
        return new JumpWavesRenderer.Bubble(
            (float)(var0.x - var1.x),
            (float)(var0.y - var1.y),
            (float)(var0.z - var1.z),
            var2,
            var3,
            var4,
            var5,
            var6
        );
    }

    private static void priv_aart(Matrix4f var0) {
        var0.get(byteBuffer.position(), byteBuffer);
        byteBuffer.position(byteBuffer.position() + 64);
    }

    private static void priv_prt(
        RenderPipeline var0, List<? extends JumpWavesRenderer.Callback_jy> var1, JumpWavesRenderer.Callback_jy var2, Matrix4f var3, Matrix4f var4
    ) {
        MATRIX4F_2.set(var3).invert();
        MATRIX4F_3.set(var4).invert();
        priv_lrt(var0, var1, var2, 0.0F);
    }

    private static JumpWavesRenderer.Bubble priv_grt(float var0, float var1, float var2, float var3, float var4, int var5) {
        float f = 1.0F - var4;
        float f1 = var2 * (1.0F - f * f);
        float f2 = (float)Math.pow((double)f, 1.3) * Math.min(1.0F, var4 * 8.0F);
        float f3 = Math.min(1.0F, var4 / 0.3F);
        float f4 = var3 * f3 * f3 * (3.0F - 2.0F * f3);
        if (var5 == 1) {
            f1 = var2 * (1.0F - (float)Math.pow((double)f, 5.0));
            f2 = (float)Math.pow((double)f, 1.6) * Math.min(1.0F, var4 * 20.0F);
            f4 *= 0.5F;
        } else if (var5 == 3) {
            f1 = var2 * (1.0F - var4 * var4);
            f2 = (float)Math.pow((double)f, 0.8) * Math.min(1.0F, var4 * 8.0F);
            f4 = var3;
        } else if (var5 == 4) {
            float f5 = var4 - 1.0F;
            f1 = var2 * (1.0F + 2.70158F * f5 * f5 * f5 + 1.70158F * f5 * f5);
        } else if (var5 == 5) {
            f1 = var2 * priv_frt(var4);
            return new JumpWavesRenderer.Bubble(var0, var1, 0.0F, var2, f1, (float)Math.pow((double)f, 1.3), 0.0F, f1);
        }

        return new JumpWavesRenderer.Bubble(var0, var1, 0.0F, var2, f1, f2, 0.0F, Math.min(f4, f1 * 0.5F));
    }

    public static JumpWavesRenderer.JumpWave jumpWave(Vec3d var0, Vec3d var1, float var2, float var3, float var4, float var5) {
        return new JumpWavesRenderer.JumpWave(
            (float)(var0.x - var1.x),
            (float)(var0.y - var1.y),
            (float)(var0.z - var1.z),
            var2,
            var3,
            var4,
            var5
        );
    }

    private static float priv_frt(float var0) {
        return 0.035F + 0.965F * var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static void priv_bru(int var0, int var1) {
        if (gpuTexture == null || var0 != intValue2 || var1 != intValue3) {
            priv_tru();
            gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:glass_ripple_color_copy", 5, TextureFormat.RGBA8, var0, var1, 1, 1);
            gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
            gpuTexture2 = RenderSystem.getDevice().createTexture(() -> "client:glass_ripple_depth_copy", 5, TextureFormat.DEPTH32, var0, var1, 1, 1);
            gpuTextureView2 = RenderSystem.getDevice().createTextureView(gpuTexture2);
            intValue2 = var0;
            intValue3 = var1;
        }
    }

    private static GpuBuffer priv_aru() {
        GpuBuffer gpubuffer = gpuBuffers[intValue];
        if (gpubuffer == null) {
            int i = intValue;
            gpubuffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_ripple_uniform_" + i, 136, 704L);
            gpuBuffers[intValue] = gpubuffer;
        }

        intValue = (intValue + 1) % 16;
        return gpubuffer;
    }

    private static RenderPipeline priv_wrt(String var0) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexShader(Identifier.of("client", "core/shockwave"))
                .withFragmentShader(Identifier.of("client", "core/" + var0))
                .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                .withUniform("RippleData", UniformType.UNIFORM_BUFFER)
                .withSampler("Sampler0")
                .withSampler("Sampler1")
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .build()
        );
    }

    private static void priv_lrt(RenderPipeline var0, List<? extends JumpWavesRenderer.Callback_jy> var1, JumpWavesRenderer.Callback_jy var2, float var3) {
        if (!var1.isEmpty()) {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getDepthAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                int i = framebuffer.textureWidth;
                int j = framebuffer.textureHeight;
                if (i > 0 && j > 0) {
                    priv_bbrt();
                    priv_bru(i, j);
                    priv_mrt(var1, var2, var3, i, j);
                    GpuBuffer gpubuffer = priv_aru();
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                    commandencoder.copyTextureToTexture(framebuffer.getColorAttachment(), gpuTexture, 0, 0, 0, 0, 0, i, j);
                    if (var3 != 1.0F) {
                        commandencoder.copyTextureToTexture(framebuffer.getDepthAttachment(), gpuTexture2, 0, 0, 0, 0, 0, i, j);
                    }

                    commandencoder.writeToBuffer(gpubuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                    GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    RenderPass renderpass = commandencoder.createRenderPass(() -> "client:glass_ripple_pass", framebuffer.getColorAttachmentView(), OptionalInt.empty());

                    try {
                        renderpass.setPipeline(var0);
                        renderpass.setVertexBuffer(0, gpuBuffer);
                        renderpass.bindTexture("Sampler0", gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        renderpass.bindTexture("Sampler1", gpuTextureView2, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                        RenderSystem.bindDefaultUniforms(renderpass);
                        renderpass.setUniform("DynamicTransforms", gpubufferslice);
                        renderpass.setUniform("RippleData", gpubuffer);
                        renderpass.draw(0, 6);
                    } catch (Throwable var14) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var13) {
                                var14.addSuppressed(var13);
                            }
                        }

                        throw var14;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Bubble(float x, float y, float z, float maxRadius, float front, float amplitude, float ageSeconds, float width)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.maxRadius);
            var1.putFloat(this.front).putFloat(this.amplitude).putFloat(this.ageSeconds).putFloat(this.width);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_jy {
        void write(ByteBuffer var1);
    }

    @Environment(EnvType.CLIENT)
    public static record Data_mu(float refraction, float blurPx, int tint, float tintAmount, float chromatic, int droplets)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat(this.refraction).putFloat(this.blurPx).putFloat(this.tintAmount).putFloat(0.0F);
            JumpWavesRenderer.priv_nrt(var1, this.tint, this.chromatic);
            var1.putFloat(JumpWavesRenderer.priv_yrt()).putFloat((float)this.droplets).putFloat(0.0F).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_ns(int surface, float refraction, float frostPx, int tint, float tintAmount, float wallShift, float chromatic, float rim)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat((float)this.surface).putFloat(this.refraction).putFloat(this.frostPx).putFloat(this.tintAmount);
            JumpWavesRenderer.priv_nrt(var1, this.tint, this.chromatic);
            var1.putFloat(JumpWavesRenderer.priv_yrt()).putFloat(this.wallShift).putFloat(this.rim).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record JumpWave(float x, float y, float z, float radius, float thickness, float strength, float glow)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.radius);
            var1.putFloat(this.thickness).putFloat(this.strength).putFloat(this.glow).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Look(int style, float refraction, float blurPx, int tint, float tintAmount) implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat((float)this.style).putFloat(this.refraction).putFloat(this.blurPx).putFloat(this.tintAmount);
            JumpWavesRenderer.priv_nrt(var1, this.tint, 0.0F);
            var1.putFloat(JumpWavesRenderer.priv_yrt()).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Splash(float x, float y, float z, float radius, float ageSeconds, float amplitude, int animation, float fade)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer var1) {
            var1.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.radius);
            var1.putFloat(this.ageSeconds).putFloat(this.amplitude).putFloat((float)this.animation).putFloat(this.fade);
        }
    }
}
