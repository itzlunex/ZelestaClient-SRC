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
    private static final Identifier IDENTIFIER = Identifier.of("client", "core/shader_sky_quad");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "core/shader_sky_far_quad");
    private static final Map<RenderPipeline, RenderPipeline> MAP = new IdentityHashMap<>();
    private static final Map<String, RenderPipeline> MAP_2 = Map.ofEntries(
        Map.entry("Aurora", priv_usn("aurora")),
        Map.entry("Northern Lights", priv_usn("northernlights")),
        Map.entry("Starry Sky", priv_usn("starry")),
        Map.entry("Misty Night", priv_usn("misty")),
        Map.entry("Milky Way", priv_usn("milkyway")),
        Map.entry("Starfall", priv_usn("starfall")),
        Map.entry("Deep Space", priv_usn("deepspace")),
        Map.entry("Nebula", priv_usn("nebula")),
        Map.entry("Galaxy", priv_usn("galaxy")),
        Map.entry("Star Vortex", priv_usn("vortex")),
        Map.entry("Black Hole", priv_usn("blackhole")),
        Map.entry("Saturn Rings", priv_usn("saturn")),
        Map.entry("Clouds", priv_usn("clouds")),
        Map.entry("Twilight Clouds", priv_usn("twilight")),
        Map.entry("Thunderstorm", priv_usn("thunderstorm")),
        Map.entry("Sun Corona", priv_usn("corona")),
        Map.entry("Light Pillars", priv_usn("pillars")),
        Map.entry("Neon Waves", priv_usn("neon")),
        Map.entry("Contour Lines", priv_usn("contour")),
        Map.entry("Caustics", priv_usn("caustics")),
        Map.entry("Neon Cells", priv_usn("cells")),
        Map.entry("Matrix", priv_usn("matrix")),
        Map.entry("Embers", priv_usn("embers")),
        Map.entry("Halloween", priv_usn("halloween")),
        Map.entry("Sunset", priv_usn("sunset")),
        Map.entry("Plasma", priv_usn("plasma")),
        Map.entry("Voronoi", priv_usn("voronoi")),
        Map.entry("Ocean Water", priv_usn("ocean"))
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
    private static volatile long longValue;
    private GpuTexture gpuTexture;
    private GpuTextureView gpuTextureView;
    private GpuBuffer gpuBuffer;
    private GpuBuffer gpuBuffer2;
    private boolean flag;
    private long longValue2;
    private boolean flag2;
    private boolean defersFogDome;
    private float floatValue;
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private int intValue;
    private long longValue3;
    private boolean flag3;
    private final MinecraftClient minecraftClient;
    private GpuBuffer gpuBuffer3;
    private GpuBuffer gpuBuffer4;
    private ByteBuffer byteBuffer;
    private boolean flag4 = false;
    private boolean flag5 = false;
    private long longValue4 = System.currentTimeMillis();

    public void invalidate() {
        this.flag5 = false;
        this.close();
    }

    private static void priv_esn(ByteBuffer var0, Color var1, float var2) {
        var0.putFloat((float)var1.getRed() / 255.0F);
        var0.putFloat((float)var1.getGreen() / 255.0F);
        var0.putFloat((float)var1.getBlue() / 255.0F);
        var0.putFloat((float)var1.getAlpha() / 255.0F * var2);
    }

    private static float priv_osn(float var0) {
        return 1.0F + (var0 - 0.45F) / 2.55F * 19.0F;
    }

    private static RenderPipeline priv_usn(String var0) {
        return RenderPipelines.register(
            priv_isn("pipeline/shader_sky_" + var0, Identifier.of("client", "core/shader_sky_" + var0), IDENTIFIER, DepthTestFunction.NO_DEPTH_TEST)
                .build()
        );
    }

    private void priv_zsn(RenderPipeline var1, ShaderSky var2) {
        long i = System.nanoTime();
        if (!this.flag && (!this.flag3 || i - this.longValue2 >= 15000000L)) {
            this.longValue2 = i;
            this.flag = true;
            this.priv_xsn(this.gpuBuffer2, 32, 8, this.floatValue, -6.0F, 12.0F, var2);
            this.floatValue = (this.floatValue + 45.0F) % 360.0F;
            this.priv_gsn(this.gpuTextureView, null, var1, this.gpuBuffer2);
            GpuBuffer gpubuffer = this.gpuBuffer;
            RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(this.gpuTexture, gpubuffer, 0L, () -> this.priv_ssn(gpubuffer), 0);
        }
    }

    public void renderSky(boolean var1, boolean var2) {
        this.flag2 = var1 && ShaderSky.replacesVanilla();
        this.defersFogDome = this.flag2 && var2;
        if (!this.flag2) {
            this.priv_rsn(false);
        }
    }

    private void priv_xsn(GpuBuffer var1, int var2, int var3, float var4, float var5, float var6, ShaderSky var7) {
        float f = var7.vanillaSky.getValue() ? 0.78F : 1.0F;
        Color color = new Color(ShaderSky.geteColor1(), true);
        Color color1 = new Color(ShaderSky.geteColor2(), true);
        boolean flagx = var7.mode.is("Starry Sky");
        this.byteBuffer.clear();
        this.byteBuffer.putFloat((float)var2);
        this.byteBuffer.putFloat((float)var3);
        this.byteBuffer.putFloat((float)(System.currentTimeMillis() - this.longValue4) / 1000.0F);
        this.byteBuffer.putFloat(f);
        priv_esn(this.byteBuffer, color, f);
        priv_esn(this.byteBuffer, color1, f);
        CustomFog customfog = CustomFog.get();
        boolean flag1 = customfog != null && customfog.paintsVanilla();
        int i = flag1 ? customfog.getResolvedFogColor() : 0;
        this.byteBuffer.putFloat((float)(i >> 16 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(i >> 8 & 0xFF) / 255.0F);
        this.byteBuffer.putFloat((float)(i & 0xFF) / 255.0F);
        this.byteBuffer.putFloat(flag1 ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat(var7.speed.getValue());
        this.byteBuffer.putFloat(flagx ? priv_osn(var7.scale.getValue()) : var7.scale.getValue());
        this.byteBuffer.putFloat(flagx ? 0.05F * var7.intensity.getValue() : var7.intensity.getValue());
        this.byteBuffer.putFloat(var7.stars.getValue());
        this.byteBuffer.putFloat(var7.vanillaSky.getValue() ? 1.0F : 0.0F);
        this.byteBuffer.putFloat(flag1 ? customfog.skyFog.getValue() : 0.0F);
        this.byteBuffer.putFloat(0.0F);
        this.byteBuffer.putFloat((float)Math.toRadians((double)var4));
        this.byteBuffer.putFloat((float)Math.toRadians((double)var5));
        this.byteBuffer.putFloat(var6);
        this.byteBuffer.putFloat(var7.starDensity.getValue());
        this.byteBuffer.putFloat(var7.starBrightness.getValue());
        this.byteBuffer.putFloat(var7.milkyWay.getValue());
        this.byteBuffer.putFloat(var7.starryMoon.is("On") ? 1.0F : 0.0F);
        this.byteBuffer.putFloat((float)(var7.starColor.getValue() & 16777215));
        this.byteBuffer.flip();
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(var1.slice(), this.byteBuffer);
    }

    private static Builder priv_isn(String var0, Identifier var1, Identifier var2, DepthTestFunction var3) {
        return RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", var0))
            .withVertexShader(var2)
            .withFragmentShader(var1)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
            .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(var3)
            .withDepthWrite(false)
            .withCull(false);
    }

    private void priv_rsn(boolean var1) {
        ShaderSky shadersky = ShaderSky.getInstance();
        if (this.flag5 && shadersky != null && shadersky.isEnabled()) {
            RenderPipeline renderpipeline = MAP_2.get(shadersky.mode.getValue());
            if (renderpipeline != null) {
                Framebuffer framebuffer = this.minecraftClient.getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachmentView() != null) {
                    this.priv_qsn();
                    longValue = System.nanoTime();
                    this.priv_zsn(renderpipeline, shadersky);
                    Camera camera = this.minecraftClient.gameRenderer.getCamera();
                    this.priv_xsn(
                        this.gpuBuffer3,
                        framebuffer.textureWidth,
                        framebuffer.textureHeight,
                        -camera.getYaw(),
                        camera.getPitch(),
                        ((Integer)this.minecraftClient.options.getFov().getValue()).floatValue(),
                        shadersky
                    );
                    this.priv_gsn(framebuffer.getColorAttachmentView(), framebuffer.getDepthAttachmentView(), var1 ? priv_vsn(renderpipeline) : renderpipeline, this.gpuBuffer3);
                }
            }
        }
    }

    private void priv_qsn() {
        if (!this.flag4) {
            this.byteBuffer = MemoryUtil.memAlloc(128);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.putInt(0);
            bytebuffer.flip();
            this.gpuBuffer4 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_dummy_vertex", 32, bytebuffer);
            MemoryUtil.memFree(bytebuffer);
            this.gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_uniform", 136, 128L);
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_probe_uniform", 136, 128L);
            this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "client:shader_sky_horizon_probe", 10, TextureFormat.RGBA8, 32, 8, 1, 1);
            this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
            this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:shader_sky_horizon_readback", 9, 1024L);
            this.flag = false;
            this.vector3f3.zero();
            this.intValue = 0;
            this.flag3 = false;
            this.flag4 = true;
        }
    }

    private void priv_gsn(GpuTextureView var1, GpuTextureView var2, RenderPipeline var3, GpuBuffer var4) {
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
        RenderPass renderpass = commandencoder.createRenderPass(() -> "client:shader_sky_pass", var1, OptionalInt.empty(), var2, OptionalDouble.empty());

        try {
            renderpass.setPipeline(var3);
            renderpass.setVertexBuffer(0, this.gpuBuffer4);
            RenderSystem.bindDefaultUniforms(renderpass);
            renderpass.setUniform("DynamicTransforms", gpubufferslice);
            renderpass.setUniform("ShaderSkyData", var4);
            renderpass.draw(0, 6);
        } catch (Throwable var11) {
            if (renderpass != null) {
                try {
                    renderpass.close();
                } catch (Throwable var10) {
                    var11.addSuppressed(var10);
                }
            }

            throw var11;
        }

        if (renderpass != null) {
            renderpass.close();
        }
    }

    private static RenderPipeline priv_vsn(RenderPipeline var0) {
        return MAP.computeIfAbsent(
            var0,
            var0x -> priv_isn(var0x.getLocation().getPath() + "_far", var0x.getFragmentShader(), IDENTIFIER_2, DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .build()
        );
    }

    private void priv_ssn(GpuBuffer var1) {
        this.flag = false;
        if (var1 == this.gpuBuffer && !var1.isClosed()) {
            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            MappedView mappedview = RenderSystem.getDevice().createCommandEncoder().mapBuffer(var1, true, false);

            try {
                ByteBuffer bytebuffer = mappedview.data();

                for (int b0 = 0; b0 < 1024; b0 += 4) {
                    f += (float)(bytebuffer.get(b0) & 255);
                    f1 += (float)(bytebuffer.get(b0 + 1) & 255);
                    f2 += (float)(bytebuffer.get(b0 + 2) & 255);
                }
            } catch (Throwable var9) {
                if (mappedview != null) {
                    try {
                        mappedview.close();
                    } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                    }
                }

                throw var9;
            }

            if (mappedview != null) {
                mappedview.close();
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
        if (this.gpuBuffer3 != null) {
            this.gpuBuffer3.close();
            this.gpuBuffer3 = null;
        }

        if (this.gpuBuffer4 != null) {
            this.gpuBuffer4.close();
            this.gpuBuffer4 = null;
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
            this.byteBuffer = null;
        }

        if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
        }

        if (this.gpuBuffer != null) {
            this.gpuBuffer.close();
            this.gpuBuffer = null;
        }

        if (this.gpuBuffer2 != null) {
            this.gpuBuffer2.close();
            this.gpuBuffer2 = null;
        }

        this.flag3 = false;
        this.flag4 = false;
    }

    public void setEnabled(boolean var1) {
        this.flag5 = var1;
        if (var1) {
            this.priv_qsn();
            this.longValue4 = System.currentTimeMillis();
        }
    }

    public void renderBehindTerrain() {
        if (this.flag2) {
            boolean flagx = this.defersFogDome;
            this.flag2 = false;
            this.defersFogDome = false;
            this.priv_rsn(true);
            if (flagx) {
                FogDomeRenderer.render(true);
            }
        }
    }

    public static Vector4f shaderFogColor(Vector4f var0) {
        ShaderSkyRenderer shaderskyrenderer = shaderSkyRenderer;
        if (shaderskyrenderer != null && shaderskyrenderer.flag3 && ShaderSky.replacesVanilla() && System.nanoTime() - longValue <= 250000000L) {
            long i = System.nanoTime();
            float f = Math.min((float)(i - shaderskyrenderer.longValue3) / 1.0E9F, 0.5F);
            shaderskyrenderer.longValue3 = i;
            shaderskyrenderer.vector3f.lerp(shaderskyrenderer.vector3f2, 1.0F - (float)Math.exp((double)(-f / 1.5F)));
            Camera camera = shaderskyrenderer.minecraftClient.gameRenderer.getCamera();
            if (camera.getSubmersionType() != CameraSubmersionType.NONE) {
                return var0;
            } else {
                if (camera.getFocusedEntity() instanceof LivingEntity livingentity
                    && (livingentity.hasStatusEffect(StatusEffects.BLINDNESS) || livingentity.hasStatusEffect(StatusEffects.DARKNESS))) {
                    return var0;
                }

                return new Vector4f(shaderskyrenderer.vector3f, var0.w);
            }
        } else {
            return var0;
        }
    }

    public boolean defersFogDome() {
        return this.defersFogDome;
    }
}
