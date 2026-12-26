package zelesta.topka.features.module.impl.render.cars;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.gl.UniformType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class CarComposite {
    private static final int INT_VALUE = 272;
    private static final RenderPipeline RENDER_PIPELINE = priv_hle("shadow", BlendFunction.TRANSLUCENT, "SHADOW");
    private static final RenderPipeline LIGHT = priv_hle("light", new BlendFunction(SourceFactor.ONE, DestFactor.ONE), "LIGHT");
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    private static final Matrix4f VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static boolean flag;

    private static RenderPipeline priv_hle(String var0, BlendFunction var1, String var2) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/garage_decal_" + var0))
            .withVertexShader(CarModels.id("core/garage_composite"))
            .withFragmentShader(CarModels.id("core/garage_decal"))
            .withShaderDefine(var2)
            .withUniform("GarageDecal", UniformType.UNIFORM_BUFFER)
            .withSampler("SceneDepth")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(var1)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES);
        if (var2.equals("SHADOW")) {
            builder.withSampler("GroundMap");
        }

        return builder.build();
    }

    public static Matrix4f projection() {
        return PROJECTION;
    }

    private CarComposite() {
    }

    public static void close() {
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        gpuBuffer = null;
        byteBuffer = null;
        flag = false;
    }

    public static void frame(Matrix4f var0, Matrix4f var1) {
        VIEW.set(var0);
        PROJECTION.set(var1);
        flag = true;
    }

    public static Matrix4f view() {
        return VIEW;
    }

    public static void render(
        WorldRenderContext var0,
        MinecraftClient var1,
        float var2,
        NamesHelper.Spec var3,
        CarPipelines.Acquire var4,
        Vec3d var5,
        Vec3d var6,
        CarPipelines.Inner_rr var7
    ) {
        if (flag) {
            GpuDevice gpudevice = RenderSystem.getDevice();
            if (gpudevice.precompilePipeline(RENDER_PIPELINE).isValid() && gpudevice.precompilePipeline(LIGHT).isValid()) {
                Framebuffer framebuffer = var1.getFramebuffer();
                if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                    if (gpuBuffer == null) {
                        gpuBuffer = gpudevice.createBuffer(() -> "Realistic Cars decals", 136, 272L);
                        byteBuffer = MemoryUtil.memAlloc(272);
                    }

                    MATRIX4F.set(PROJECTION).mul(VIEW).invert();
                    float f = (float)Math.toRadians((double)(-CarController.yaw(var2)));
                    MATRIX4F_2.identity()
                        .scale(1.0F / CarController.scale(var3))
                        .rotateY(-f)
                        .translate(
                            (float)(var6.x - var5.x), (float)(var6.y - var5.y), (float)(var6.z - var5.z)
                        );
                    Vector3f vector3f = new Vector3f(var7.sun);
                    new Matrix4f().rotateY(-f).transformDirection(vector3f);
                    Std140Builder std140builder = Std140Builder.intoBuffer(byteBuffer.clear()).putMat4f(MATRIX4F).putMat4f(MATRIX4F_2);
                    float f1 = var3.bike()
                        ? var3.wheels()[0].halfWidth() + 0.12F
                        : Math.min(var3.halfWidth(), var3.track() / 2.0F + var3.wheels()[0].halfWidth() + 0.03F);
                    float f2 = (var3.hi().z - var3.lo().z) / 2.0F * (var3.bike() ? 0.9F : 0.97F);
                    float f3 = (var3.hi().z + var3.lo().z) / 2.0F;
                    float f4 = Math.clamp(var7.time / 0.62F, 0.0F, 1.0F);
                    f4 *= f4;
                    float f5 = Math.min(1.0F, 0.35F + 0.65F * var7.skyLevel) * (0.5F + 0.5F * var7.sunStrength) * f4;
                    std140builder.putVec4(f1, f2, f3, f5);
                    std140builder.putVec4(vector3f.x, vector3f.y, vector3f.z, var7.sunStrength * (1.0F - 0.7F * var7.rain) * var7.skyLevel * var7.skyLevel * f4);
                    float[] afloat = var4.asset.groundLo;
                    float[] afloat1 = var4.asset.groundHi;
                    std140builder.putVec4(afloat[0], afloat[1], 1.0F / (afloat1[0] - afloat[0]), 1.0F / (afloat1[1] - afloat[1]));
                    int i = Math.min(2, var3.headlights().size());

                    for (int j = 0; j < 2; j++) {
                        if (j < i) {
                            NamesHelper.Headlight nameshelper$headlight = var3.headlights().get(j);
                            std140builder.putVec4(
                                nameshelper$headlight.position().x, nameshelper$headlight.position().y, nameshelper$headlight.position().z, var7.head
                            );
                            std140builder.putVec4(
                                nameshelper$headlight.direction().x, nameshelper$headlight.direction().y, nameshelper$headlight.direction().z, var7.drl * 0.0F
                            );
                        } else {
                            std140builder.putVec4(0.0F, 0.0F, 0.0F, 0.0F);
                            std140builder.putVec4(0.0F, 0.0F, 1.0F, 0.0F);
                        }
                    }

                    std140builder.putVec4(var3.hi().z, var3.lo().z, var7.tail, var7.brake);
                    std140builder.putVec4(var7.reverse, var3.height(), 0.0F, 0.0F);
                    CommandEncoder commandencoder = gpudevice.createCommandEncoder();
                    commandencoder.writeToBuffer(gpuBuffer.slice(), std140builder.get());
                    RenderPass renderpass = commandencoder.createRenderPass(() -> "Realistic Cars ground", framebuffer.getColorAttachmentView(), OptionalInt.empty());

                    try {
                        renderpass.setPipeline(RENDER_PIPELINE);
                        renderpass.setUniform("GarageDecal", gpuBuffer);
                        renderpass.bindTexture("GroundMap", var4.groundView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        renderpass.bindTexture("SceneDepth", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                        renderpass.draw(0, 3);
                        if (var7.head > 0.01F || var7.brake > 0.01F || var7.reverse > 0.01F || var7.tail > 0.01F) {
                            renderpass.setPipeline(LIGHT);
                            renderpass.setUniform("GarageDecal", gpuBuffer);
                            renderpass.bindTexture("SceneDepth", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                            renderpass.draw(0, 3);
                        }
                    } catch (Throwable var26) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var25) {
                                var26.addSuppressed(var25);
                            }
                        }

                        throw var26;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                }
            }
        }
    }
}
