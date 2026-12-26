package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuBuffer.MappedView;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.features.module.impl.render.CustomFog;
import zelesta.topka.features.module.impl.render.ShaderSky;

@Environment(EnvType.CLIENT)
public class ShaderSkyRenderer {
    private static final Identifier SHADER_SKY_QUAD = Identifier.of("client", "core/shader_sky_quad");
    private static final Identifier SHADER_SKY_FAR_QUAD = Identifier.of("client", "core/shader_sky_far_quad");
    private static final Map<RenderPipeline, RenderPipeline> MAP = new IdentityHashMap<>();
    private static final Map<String, RenderPipeline> MAP_2 = Map.ofEntries(
        Map.entry("Aurora", createPipeline("aurora")),
        Map.entry("Northern Lights", createPipeline("northernlights")),
        Map.entry("Starry Sky", createPipeline("starry")),
        Map.entry("Misty Night", createPipeline("misty")),
        Map.entry("Milky Way", createPipeline("milkyway")),
        Map.entry("Starfall", createPipeline("starfall")),
        Map.entry("Deep Space", createPipeline("deepspace")),
        Map.entry("Nebula", createPipeline("nebula")),
        Map.entry("Galaxy", createPipeline("galaxy")),
        Map.entry("Star Vortex", createPipeline("vortex")),
        Map.entry("Black Hole", createPipeline("blackhole")),
        Map.entry("Saturn Rings", createPipeline("saturn")),
        Map.entry("Clouds", createPipeline("clouds")),
        Map.entry("Twilight Clouds", createPipeline("twilight")),
        Map.entry("Thunderstorm", createPipeline("thunderstorm")),
        Map.entry("Sun Corona", createPipeline("corona")),
        Map.entry("Light Pillars", createPipeline("pillars")),
        Map.entry("Neon Waves", createPipeline("neon")),
        Map.entry("Contour Lines", createPipeline("contour")),
        Map.entry("Caustics", createPipeline("caustics")),
        Map.entry("Neon Cells", createPipeline("cells")),
        Map.entry("Matrix", createPipeline("matrix")),
        Map.entry("Embers", createPipeline("embers")),
        Map.entry("Halloween", createPipeline("halloween")),
        Map.entry("Sunset", createPipeline("sunset")),
        Map.entry("Plasma", createPipeline("plasma")),
        Map.entry("Voronoi", createPipeline("voronoi")),
        Map.entry("Ocean Water", createPipeline("ocean"))
    );
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final int INT_VALUE = 128;
    private static final int INT_VALUE_2 = 32;
    private static final int INT_VALUE_3 = 8;
    private static final float FLOAT_VALUE = 12.0F;
    private static final int INT_VALUE_4 = 8;
    private static final long LONG_VALUE = 15000000L;
    private static ShaderSkyRenderer shaderSkyRenderer;
    private static volatile long lastTime;
    private GpuTexture texture;
    private GpuTextureView textureView;
    private GpuBuffer buffer;
    private GpuBuffer buffer2;
    private boolean flag;
    private long lastTime2;
    private boolean flag2;
    private boolean defersFogDome;
    private float floatValue;
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private int intValue;
    private long lastTime3;
    private boolean flag3;
    private final MinecraftClient minecraftClient;
    private GpuBuffer buffer3;
    private GpuBuffer buffer4;
    private ByteBuffer byteBuffer;
    private boolean flag4 = false;
    private boolean enabled = false;
    private long lastTime4 = System.currentTimeMillis();

    public void invalidate() {
        this.enabled = false;
        this.close();
    }

    private static void putColor(ByteBuffer buffer, Color color, float var2) {
        buffer.putFloat((float)color.getRed() / 255.0F);
        buffer.putFloat((float)color.getGreen() / 255.0F);
        buffer.putFloat((float)color.getBlue() / 255.0F);
        buffer.putFloat((float)color.getAlpha() / 255.0F * var2);
    }

    private static float cloudScale(float scale) {
        return 1.0F + (scale - 0.45F) / 2.55F * 19.0F;
    }

    private static RenderPipeline createPipeline(String text) {
        return RenderPipelines.register(
            pipelineBuilder("pipeline/shader_sky_" + text, Identifier.of("client", "core/shader_sky_" + text), SHADER_SKY_QUAD, DepthTestFunction.NO_DEPTH_TEST)
                .build()
        );
    }

    private void renderSky(RenderPipeline renderPipeline, ShaderSky shaderSky) {
        long now = System.nanoTime();
        if (!this.flag && (!this.flag3 || now - this.lastTime2 >= 15000000L)) {
            this.lastTime2 = now;
            this.flag = true;
            this.writeUniforms(this.buffer2, 32, 8, this.floatValue, -6.0F, 12.0F, shaderSky);
            this.floatValue = (this.floatValue + 45.0F) % 360.0F;
            this.drawPass(this.textureView, null, renderPipeline, this.buffer2);
            GpuBuffer buffer = this.buffer;
            RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(this.texture, buffer, 0L, () -> this.readTimings(buffer), 0);
        }
    }

    public void renderSky(boolean var1, boolean var2) {
        this.flag2 = var1 && ShaderSky.replacesVanilla();
        this.defersFogDome = this.flag2 && var2;
        if (!this.flag2) {
            this.render(false);
        }
    }

    private void writeUniforms(GpuBuffer buffer, int textureWidth, int textureHeight, float var4, float pitch, float fov, ShaderSky shaderSky) {
        float f = shaderSky.vanillaSky.getValue() ? 0.78F : 1.0F;
        Color color = new Color(ShaderSky.geteColor1(), true);
        Color color2 = new Color(ShaderSky.geteColor2(), true);
        boolean flagx = shaderSky.mode.is("Starry Sky");
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)textureWidth);
        this.byteBuffer.putFloat((float)textureHeight);
        this.byteBuffer.putFloat((float)(System.currentTimeMillis() - this.lastTime4) / 1000.0F);
        this.byteBuffer.putFloat(f);
        putColor(this.byteBuffer, color, f);
        putColor(this.byteBuffer, color2, f);
        CustomFog customFog = CustomFog.get();
        boolean flag1 = customFog != null && customFog.paintsVanilla();
        int resolvedFogColor = flag1 ? customFog.getResolvedFogColor() : 0;
        this.byteBuffer.putFloat((float)(resolvedFogColor >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(resolvedFogColor >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(resolvedFogColor & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(flag1 ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(shaderSky.speed.getValue());
        this.byteBuffer.putFloat(flagx ? cloudScale(shaderSky.scale.getValue()) : shaderSky.scale.getValue());
        this.byteBuffer.putFloat(flagx ? 0.05F * shaderSky.intensity.getValue() : shaderSky.intensity.getValue());
        this.byteBuffer.putFloat(shaderSky.stars.getValue());
        this.byteBuffer.putFloat(shaderSky.vanillaSky.getValue() ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(flag1 ? customFog.skyFog.getValue() : 0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat((float)Math.toRadians((double)var4));
        this.byteBuffer.putFloat((float)Math.toRadians((double)pitch));
        this.byteBuffer.putFloat(fov);
        this.byteBuffer.putFloat(shaderSky.starDensity.getValue());
        this.byteBuffer.putFloat(shaderSky.starBrightness.getValue());
        this.byteBuffer.putFloat(shaderSky.milkyWay.getValue());
        this.byteBuffer.putFloat(shaderSky.starryMoon.is("On") ? 1.0F : 0.0F);
        this.byteBuffer.putFloat((float)(shaderSky.starColor.getValue() & 16777215));
        this.byteBuffer.flip();
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), this.byteBuffer);
    }

    private static Builder pipelineBuilder(String text, Identifier fragmentShader, Identifier shaderSkyQuad, DepthTestFunction noDepthTest) {
        return RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", text))
            .withVertexShader(shaderSkyQuad)
            .withFragmentShader(fragmentShader)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(noDepthTest)
            .withDepthWrite(false)
            .withCull(false);
    }

    private void render(boolean var1) {
        ShaderSky shaderSky = ShaderSky.getInstance();
        if (this.enabled && shaderSky != null && shaderSky.isEnabled()) {
            RenderPipeline renderPipeline = MAP_2.get(shaderSky.mode.getValue());
            if (renderPipeline != null) {
                Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                    this.ensureInitialized();
                    lastTime = System.nanoTime();
                    this.renderSky(renderPipeline, shaderSky);
                    Camera camera = this.minecraftClient.gameRenderer.getCamera();
                    this.writeUniforms(
                        this.buffer3,
                        framebuffer.textureWidth,
                        framebuffer.textureHeight,
                        -camera.getYaw(),
                        camera.getPitch(),
                        ((Integer)this.minecraftClient.options.getFov().getValue()).floatValue(),
                        shaderSky
                    );
                    this.drawPass(framebuffer.getColorAttachmentView(), framebuffer.getDepthAttachmentView(), var1 ? overlayPipelineFor(renderPipeline) : renderPipeline, this.buffer3);
                }
            }
        }
    }

    private void ensureInitialized() {
        if (!this.flag4) {
            this.byteBuffer = MemoryUtil.memAlloc(128);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.putInt(0);
            buffer.flip();
            this.buffer4 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_dummy_vertex", 32, buffer);
            MemoryUtil.memFree(buffer);
            this.buffer3 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_uniform", 136, 128L);
            this.buffer2 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_probe_uniform", 136, 128L);
            this.texture = RenderSystem.getDevice().createTexture(() -> "client:shader_sky_horizon_probe", 10, TextureFormat.RGBA8, 32, 8, 1, 1);
            this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
            this.buffer = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_horizon_readback", 9, 1024L);
            this.flag = false;
            this.vector3f3.zero();
            this.intValue = 0;
            this.flag3 = false;
            this.flag4 = true;
        }
    }

    private void drawPass(GpuTextureView textureView, GpuTextureView depthAttachmentView, RenderPipeline renderPipeline, GpuBuffer buffer) {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "client:shader_sky_pass", textureView, OptionalInt.empty(), depthAttachmentView, OptionalDouble.empty());

        try {
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, this.buffer4);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setUniform("ShaderSkyData", buffer);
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

    private static RenderPipeline overlayPipelineFor(RenderPipeline renderPipeline) {
        return MAP.computeIfAbsent(
            renderPipeline,
            renderPipeline2 -> pipelineBuilder(renderPipeline2.getLocation().getPath() + "_far", renderPipeline2.getFragmentShader(), SHADER_SKY_FAR_QUAD, DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .build()
        );
    }

    private void readTimings(GpuBuffer buffer) {
        this.flag = false;
        if (buffer == this.buffer && !buffer.isClosed()) {
            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer, true, false);

            try {
                ByteBuffer buffer2 = mappedView.data();

                for (int b0 = 0; b0 < 1024; b0 += 4) {
                    f += (float)(buffer2.get(b0) & 255);
                    f1 += (float)(buffer2.get(b0 + 1) & 255);
                    f2 += (float)(buffer2.get(b0 + 2) & 255);
                }
            } catch (Throwable throwable) {
                if (mappedView != null) {
                    try {
                        mappedView.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (mappedView != null) {
                mappedView.close();
            }

            float f3 = 1.9148285E-6F;
            this.vector3f3.add(f * f3, f1 * f3, f2 * f3);
            if (++this.intValue >= 8) {
                this.vector3f2.set(this.vector3f3);
                this.vector3f3.zero();
                this.intValue = 0;
                if (!this.flag3) {
                    this.vector3f.set(this.vector3f2);
                    this.flag3 = true;
                }
            }
        }
    }

    public ShaderSkyRenderer() {
        this.minecraftClient = MinecraftClient.getInstance();
        shaderSkyRenderer = this;
    }

    public static ShaderSkyRenderer getInstance() {
        if (shaderSkyRenderer == null) {
            shaderSkyRenderer = new ShaderSkyRenderer();
        }

        return shaderSkyRenderer;
    }

    public void close() {
        if (this.buffer3 != null) {
            this.buffer3.close();
            this.buffer3 = null;
        }

        if (this.buffer4 != null) {
            this.buffer4.close();
            this.buffer4 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        if (this.textureView != null) {
            this.textureView.close();
            this.textureView = null;
        }

        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }

        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }

        if (this.buffer2 != null) {
            this.buffer2.close();
            this.buffer2 = null;
        }

        this.flag3 = false;
        this.flag4 = false;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) {
            this.ensureInitialized();
            this.lastTime4 = System.currentTimeMillis();
        }
    }

    public void renderBehindTerrain() {
        if (this.flag2) {
            boolean defersFogDome = this.defersFogDome;
            this.flag2 = false;
            this.defersFogDome = false;
            this.render(true);
            if (defersFogDome) {
                FogDomeRenderer.render(true);
            }
        }
    }

    public static Vector4f shaderFogColor(Vector4f vector4f) {
        ShaderSkyRenderer shaderSkyRenderer2 = shaderSkyRenderer;
        if (shaderSkyRenderer2 != null && shaderSkyRenderer2.flag3 && ShaderSky.replacesVanilla() && System.nanoTime() - lastTime <= 250000000L) {
            long now = System.nanoTime();
            float f = Math.min((float)(now - shaderSkyRenderer2.lastTime3) / 1.0E9F, 0.5F);
            shaderSkyRenderer2.lastTime3 = now;
            shaderSkyRenderer2.vector3f.lerp(shaderSkyRenderer2.vector3f2, 1.0F - (float)Math.exp((double)(-f / 1.5F)));
            Camera camera = shaderSkyRenderer2.minecraftClient.gameRenderer.getCamera();
            if (camera.getSubmersionType() != CameraSubmersionType.NONE) {
                return vector4f;
            } else {
                if (camera.getFocusedEntity() instanceof LivingEntity living
                    && (living.hasStatusEffect(StatusEffects.BLINDNESS) || living.hasStatusEffect(StatusEffects.DARKNESS))) {
                    return vector4f;
                }

                return new Vector4f(shaderSkyRenderer2.vector3f, vector4f.w);
            }
        } else {
            return vector4f;
        }
    }

    public boolean defersFogDome() {
        return this.defersFogDome;
    }
}
