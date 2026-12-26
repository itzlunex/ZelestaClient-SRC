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
    private static final RenderPipeline PIPELINE = createPipeline("glass_ripple");
    private static final RenderPipeline PIPELINE_2 = createPipeline("water_ripple");
    private static final RenderPipeline PIPELINE_3 = createPipeline("hit_bubble");
    private static final RenderPipeline PIPELINE_4 = createPipeline("jump_shockwave");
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
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture texture;
    private static GpuTextureView textureView;
    private static GpuTexture texture2;
    private static GpuTextureView textureView2;
    private static int textureWidth;
    private static int textureHeight;

    private JumpWavesRenderer() {
    }

    public static void renderWorld(List<JumpWavesRenderer.Bubble> list, JumpWavesRenderer.Look look, Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        renderWaves(PIPELINE, list, look, positionMatrix, projectionMatrix);
    }

    public static void renderJumpWaves(List<JumpWavesRenderer.JumpWave> list, int tint, Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        renderWaves(PIPELINE_4, list, new JumpWavesRenderer.Look(0, 0.0F, 0.0F, tint, 1.0F), positionMatrix, projectionMatrix);
    }

    public static List<JumpWavesRenderer.Bubble> screenRings(float x, float y, float maxRadius, float var3, float var4, int index) {
        JumpWavesRenderer.Bubble wave = createWave(x, y, maxRadius, var3, var4, index);
        if (index == 2 && !(var4 <= 0.22F)) {
            float f = (var4 - 0.22F) / 0.78F;
            return List.of(wave, createWave(x, y, maxRadius, var3, f, index));
        } else {
            return List.of(wave);
        }
    }

    public static void renderBubbles(List<JumpWavesRenderer.Bubble> list, JumpWavesRenderer.Data_ns data, Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        renderWaves(PIPELINE_3, list, data, positionMatrix, projectionMatrix);
    }

    public static void renderWater(List<JumpWavesRenderer.Splash> list, JumpWavesRenderer.Data_mu data, Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        renderWaves(PIPELINE_2, list, data, positionMatrix, projectionMatrix);
    }

    public static void renderScreen(List<JumpWavesRenderer.Bubble> list, JumpWavesRenderer.Look look) {
        MATRIX4F_2.identity();
        MATRIX4F_3.identity();
        renderScreenRipples(PIPELINE, list, look, 1.0F);
    }

    public static JumpWavesRenderer.Bubble groundRipple(Vec3d pos, Vec3d cameraPos, float maxRadius, float var3, float ageSeconds) {
        return new JumpWavesRenderer.Bubble(
            (float)(pos.x - cameraPos.x),
            (float)(pos.y - cameraPos.y),
            (float)(pos.z - cameraPos.z),
            maxRadius,
            maxRadius * smoothFront(var3),
            (float)Math.pow((double)(1.0F - var3), 1.2),
            ageSeconds,
            0.0F
        );
    }

    private static void ensureBuffers() {
        if (byteBuffer == null) {
            byteBuffer = MemoryUtil.memAlloc(704);
            ByteBuffer buffer2 = MemoryUtil.memAlloc(4);
            buffer2.putInt(0).flip();
            buffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_ripple_dummy_vertex", 32, buffer2);
            MemoryUtil.memFree(buffer2);
            gpuBuffers = new GpuBuffer[16];
        }
    }

    private static float timeSeconds() {
        return (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
    }

    private static void writeRippleUniforms(List<? extends JumpWavesRenderer.Callback_jy> list, JumpWavesRenderer.Callback_jy callback, float var2, int textureWidth, int textureHeight) {
        int i = Math.max(0, list.size() - 16);
        byteBuffer.clear();
        putMatrix(MATRIX4F_2);
        putMatrix(MATRIX4F_3);
        byteBuffer.putFloat((float)textureWidth).putFloat((float)textureHeight).putFloat((float)(list.size() - i)).putFloat(var2);
        callback.write(byteBuffer);

        for (int j = i; j < list.size(); j++) {
            list.get(j).write(byteBuffer);
        }

        while (byteBuffer.position() < 704) {
            byteBuffer.putFloat(0.0F);
        }

        byteBuffer.flip();
    }

    private static void closeTexture() {
        if (textureView != null) {
            textureView.close();
            textureView = null;
        }

        if (texture != null) {
            texture.close();
            texture = null;
        }

        if (textureView2 != null) {
            textureView2.close();
            textureView2 = null;
        }

        if (texture2 != null) {
            texture2.close();
            texture2 = null;
        }
    }

    public static JumpWavesRenderer.Splash splash(Vec3d vec, Vec3d cameraPos, float radius, float ageSeconds, float amplitude, int animation, float fade) {
        return new JumpWavesRenderer.Splash(
            (float)(vec.x - cameraPos.x),
            (float)(vec.y - cameraPos.y),
            (float)(vec.z - cameraPos.z),
            radius,
            ageSeconds,
            amplitude,
            animation,
            fade
        );
    }

    private static void putTint(ByteBuffer buffer, int tint, float chromatic) {
        buffer.putFloat((float)(tint >> 16 & 0xFF) / 255.0F).putFloat((float)(tint >> 8 & 0xFF) / 255.0F).putFloat((float)(tint & 0xFF) / 255.0F).putFloat(chromatic);
    }

    public static JumpWavesRenderer.Bubble bubble(Vec3d vec, Vec3d cameraPos, float maxRadius, float front, float amplitude, float ageSeconds, float width) {
        return new JumpWavesRenderer.Bubble(
            (float)(vec.x - cameraPos.x),
            (float)(vec.y - cameraPos.y),
            (float)(vec.z - cameraPos.z),
            maxRadius,
            front,
            amplitude,
            ageSeconds,
            width
        );
    }

    private static void putMatrix(Matrix4f matrix) {
        matrix.get(byteBuffer.position(), byteBuffer);
        byteBuffer.position(byteBuffer.position() + 64);
    }

    private static void renderWaves(
        RenderPipeline pipeline, List<? extends JumpWavesRenderer.Callback_jy> list, JumpWavesRenderer.Callback_jy callback, Matrix4f positionMatrix, Matrix4f projectionMatrix
    ) {
        MATRIX4F_2.set(positionMatrix).invert();
        MATRIX4F_3.set(projectionMatrix).invert();
        renderScreenRipples(pipeline, list, callback, 0.0F);
    }

    private static JumpWavesRenderer.Bubble createWave(float x, float y, float maxRadius, float var3, float var4, int index) {
        float f = 1.0F - var4;
        float front = maxRadius * (1.0F - f * f);
        float amplitude = (float)Math.pow((double)f, 1.3) * Math.min(1.0F, var4 * 8.0F);
        float f3 = Math.min(1.0F, var4 / 0.3F);
        float f4 = var3 * f3 * f3 * (3.0F - 2.0F * f3);
        if (index == 1) {
            front = maxRadius * (1.0F - (float)Math.pow((double)f, 5.0));
            amplitude = (float)Math.pow((double)f, 1.6) * Math.min(1.0F, var4 * 20.0F);
            f4 *= 0.5F;
        } else if (index == 3) {
            front = maxRadius * (1.0F - var4 * var4);
            amplitude = (float)Math.pow((double)f, 0.8) * Math.min(1.0F, var4 * 8.0F);
            f4 = var3;
        } else if (index == 4) {
            float f5 = var4 - 1.0F;
            front = maxRadius * (1.0F + 2.70158F * f5 * f5 * f5 + 1.70158F * f5 * f5);
        } else if (index == 5) {
            front = maxRadius * smoothFront(var4);
            return new JumpWavesRenderer.Bubble(x, y, 0.0F, maxRadius, front, (float)Math.pow((double)f, 1.3), 0.0F, front);
        }

        return new JumpWavesRenderer.Bubble(x, y, 0.0F, maxRadius, front, amplitude, 0.0F, Math.min(f4, front * 0.5F));
    }

    public static JumpWavesRenderer.JumpWave jumpWave(Vec3d vec, Vec3d cameraPos, float radius, float thickness, float strength, float glow) {
        return new JumpWavesRenderer.JumpWave(
            (float)(vec.x - cameraPos.x),
            (float)(vec.y - cameraPos.y),
            (float)(vec.z - cameraPos.z),
            radius,
            thickness,
            strength,
            glow
        );
    }

    private static float smoothFront(float var0) {
        return 0.035F + 0.965F * var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static void ensureTexture(int textureWidth2, int textureHeight2) {
        if (texture == null || textureWidth2 != textureWidth || textureHeight2 != textureHeight) {
            closeTexture();
            texture = RenderSystem.getDevice().createTexture(() -> "client:glass_ripple_color_copy", 5, TextureFormat.RGBA8, textureWidth2, textureHeight2, 1, 1);
            textureView = RenderSystem.getDevice().createTextureView(texture);
            texture2 = RenderSystem.getDevice().createTexture(() -> "client:glass_ripple_depth_copy", 5, TextureFormat.DEPTH32, textureWidth2, textureHeight2, 1, 1);
            textureView2 = RenderSystem.getDevice().createTextureView(texture2);
            textureWidth = textureWidth2;
            textureHeight = textureHeight2;
        }
    }

    private static GpuBuffer nextUniformBuffer() {
        GpuBuffer gpuBuffer = gpuBuffers[intValue];
        if (gpuBuffer == null) {
            int i = intValue;
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:glass_ripple_uniform_" + i, 136, 704L);
            gpuBuffers[intValue] = gpuBuffer;
        }

        intValue = (intValue + 1) % 16;
        return gpuBuffer;
    }

    private static RenderPipeline createPipeline(String text) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexShader(Identifier.of("client", "core/shockwave"))
                .withFragmentShader(Identifier.of("client", "core/" + text))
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

    private static void renderScreenRipples(RenderPipeline pipeline, List<? extends JumpWavesRenderer.Callback_jy> list, JumpWavesRenderer.Callback_jy callback, float var3) {
        if (!list.isEmpty()) {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.getDepthAttachment() != null && framebuffer.getColorAttachmentView() != null) {
                int textureWidth = framebuffer.textureWidth;
                int textureHeight = framebuffer.textureHeight;
                if (textureWidth > 0 && textureHeight > 0) {
                    ensureBuffers();
                    ensureTexture(textureWidth, textureHeight);
                    writeRippleUniforms(list, callback, var3, textureWidth, textureHeight);
                    GpuBuffer gpuBuffer = nextUniformBuffer();
                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                    commandEncoder.copyTextureToTexture(framebuffer.getColorAttachment(), texture, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                    if (var3 != 1.0F) {
                        commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), texture2, 0, 0, 0, 0, 0, textureWidth, textureHeight);
                    }

                    commandEncoder.writeToBuffer(gpuBuffer.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                    GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                        .write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
                    RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:glass_ripple_pass", framebuffer.getColorAttachmentView(), OptionalInt.empty());

                    try {
                        renderPass.setPipeline(pipeline);
                        renderPass.setVertexBuffer(0, buffer);
                        renderPass.bindTexture("Sampler0", textureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        renderPass.bindTexture("Sampler1", textureView2, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                        RenderSystem.bindDefaultUniforms(renderPass);
                        renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                        renderPass.setUniform("RippleData", gpuBuffer);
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
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Bubble(float x, float y, float z, float maxRadius, float front, float amplitude, float ageSeconds, float width)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.maxRadius);
            buffer.putFloat(this.front).putFloat(this.amplitude).putFloat(this.ageSeconds).putFloat(this.width);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_jy {
        void write(ByteBuffer buffer);
    }

    @Environment(EnvType.CLIENT)
    public static record Data_mu(float refraction, float blurPx, int tint, float tintAmount, float chromatic, int droplets)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat(this.refraction).putFloat(this.blurPx).putFloat(this.tintAmount).putFloat(0.0F);
            JumpWavesRenderer.putTint(buffer, this.tint, this.chromatic);
            buffer.putFloat(JumpWavesRenderer.timeSeconds()).putFloat((float)this.droplets).putFloat(0.0F).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_ns(int surface, float refraction, float frostPx, int tint, float tintAmount, float wallShift, float chromatic, float rim)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat((float)this.surface).putFloat(this.refraction).putFloat(this.frostPx).putFloat(this.tintAmount);
            JumpWavesRenderer.putTint(buffer, this.tint, this.chromatic);
            buffer.putFloat(JumpWavesRenderer.timeSeconds()).putFloat(this.wallShift).putFloat(this.rim).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record JumpWave(float x, float y, float z, float radius, float thickness, float strength, float glow)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.radius);
            buffer.putFloat(this.thickness).putFloat(this.strength).putFloat(this.glow).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Look(int style, float refraction, float blurPx, int tint, float tintAmount) implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat((float)this.style).putFloat(this.refraction).putFloat(this.blurPx).putFloat(this.tintAmount);
            JumpWavesRenderer.putTint(buffer, this.tint, 0.0F);
            buffer.putFloat(JumpWavesRenderer.timeSeconds()).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Splash(float x, float y, float z, float radius, float ageSeconds, float amplitude, int animation, float fade)
        implements JumpWavesRenderer.Callback_jy {
        @Override
        public void write(ByteBuffer buffer) {
            buffer.putFloat(this.x).putFloat(this.y).putFloat(this.z).putFloat(this.radius);
            buffer.putFloat(this.ageSeconds).putFloat(this.amplitude).putFloat((float)this.animation).putFloat(this.fade);
        }
    }
}
