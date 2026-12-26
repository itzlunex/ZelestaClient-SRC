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
    private static final RenderPipeline PIPELINE = createPipeline("shadow", BlendFunction.TRANSLUCENT, "SHADOW");
    private static final RenderPipeline LIGHT = createPipeline("light", new BlendFunction(SourceFactor.ONE, DestFactor.ONE), "LIGHT");
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    private static final Matrix4f VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static boolean flag;

    private static RenderPipeline createPipeline(String text, BlendFunction translucent, String text2) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/garage_decal_" + text))
            .withVertexShader(CarModels.id("core/garage_composite"))
            .withFragmentShader(CarModels.id("core/garage_decal"))
            .withShaderDefine(text2)
            .withUniform("GarageDecal", UniformType.UNIFORM_BUFFER)
            .withSampler("SceneDepth")
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(translucent)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES);
        if (text2.equals("SHADOW")) {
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
        if (buffer != null) {
            buffer.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        buffer = null;
        byteBuffer = null;
        flag = false;
    }

    public static void frame(Matrix4f matrix, Matrix4f matrix2) {
        VIEW.set(matrix);
        PROJECTION.set(matrix2);
        flag = true;
    }

    public static Matrix4f view() {
        return VIEW;
    }

    public static void render(
        WorldRenderContext worldRenderContext,
        MinecraftClient client,
        float partialTick,
        NamesHelper.Spec spec,
        CarPipelines.Acquire acquire,
        Vec3d vec,
        Vec3d pos,
        CarPipelines.Inner_rr inner
    ) {
        if (flag) {
            GpuDevice device = RenderSystem.getDevice();
            if (device.precompilePipeline(PIPELINE).isValid() && device.precompilePipeline(LIGHT).isValid()) {
                Framebuffer framebuffer = client.getFramebuffer();
                if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                    if (buffer == null) {
                        buffer = device.createBuffer(() -> "Realistic Cars decals", 136, 272L);
                        byteBuffer = MemoryUtil.memAlloc(272);
                    }

                    MATRIX4F.set(PROJECTION).mul(VIEW).invert();
                    float f = (float)Math.toRadians((double)(-CarController.yaw(partialTick)));
                    MATRIX4F_2.identity()
                        .scale(1.0F / CarController.scale(spec))
                        .rotateY(-f)
                        .translate(
                            (float)(pos.x - vec.x), (float)(pos.y - vec.y), (float)(pos.z - vec.z)
                        );
                    Vector3f vector3f = new Vector3f(inner.sun);
                    new Matrix4f().rotateY(-f).transformDirection(vector3f);
                    Std140Builder std140Builder = Std140Builder.intoBuffer(byteBuffer.clear()).putMat4f(MATRIX4F).putMat4f(MATRIX4F_2);
                    float f1 = spec.bike()
                        ? spec.wheels()[0].halfWidth() + 0.12F
                        : Math.min(spec.halfWidth(), spec.track() / 2.0F + spec.wheels()[0].halfWidth() + 0.03F);
                    float f2 = (spec.hi().z - spec.lo().z) / 2.0F * (spec.bike() ? 0.9F : 0.97F);
                    float f3 = (spec.hi().z + spec.lo().z) / 2.0F;
                    float clamped = Math.clamp(inner.time / 0.62F, 0.0F, 1.0F);
                    clamped *= clamped;
                    float f5 = Math.min(1.0F, 0.35F + 0.65F * inner.skyLevel) * (0.5F + 0.5F * inner.sunStrength) * clamped;
                    std140Builder.putVec4(f1, f2, f3, f5);
                    std140Builder.putVec4(vector3f.x, vector3f.y, vector3f.z, inner.sunStrength * (1.0F - 0.7F * inner.rain) * inner.skyLevel * inner.skyLevel * clamped);
                    float[] groundLo = acquire.asset.groundLo;
                    float[] groundHi = acquire.asset.groundHi;
                    std140Builder.putVec4(groundLo[0], groundLo[1], 1.0F / (groundHi[0] - groundLo[0]), 1.0F / (groundHi[1] - groundLo[1]));
                    int i = Math.min(2, spec.headlights().size());

                    for (int j = 0; j < 2; j++) {
                        if (j < i) {
                            NamesHelper.Headlight headlight = spec.headlights().get(j);
                            std140Builder.putVec4(
                                headlight.position().x, headlight.position().y, headlight.position().z, inner.head
                            );
                            std140Builder.putVec4(
                                headlight.direction().x, headlight.direction().y, headlight.direction().z, inner.drl * 0.0F
                            );
                        } else {
                            std140Builder.putVec4(0.0F, 0.0F, 0.0F, 0.0F);
                            std140Builder.putVec4(0.0F, 0.0F, 1.0F, 0.0F);
                        }
                    }

                    std140Builder.putVec4(spec.hi().z, spec.lo().z, inner.tail, inner.brake);
                    std140Builder.putVec4(inner.reverse, spec.height(), 0.0F, 0.0F);
                    CommandEncoder commandEncoder = device.createCommandEncoder();
                    commandEncoder.writeToBuffer(buffer.slice(), std140Builder.get());
                    RenderPass renderPass = commandEncoder.createRenderPass(() -> "Realistic Cars ground", framebuffer.getColorAttachmentView(), OptionalInt.empty());

                    try {
                        renderPass.setPipeline(PIPELINE);
                        renderPass.setUniform("GarageDecal", buffer);
                        renderPass.bindTexture("GroundMap", acquire.groundView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                        renderPass.bindTexture("SceneDepth", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                        renderPass.draw(0, 3);
                        if (inner.head > 0.01F || inner.brake > 0.01F || inner.reverse > 0.01F || inner.tail > 0.01F) {
                            renderPass.setPipeline(LIGHT);
                            renderPass.setUniform("GarageDecal", buffer);
                            renderPass.bindTexture("SceneDepth", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                            renderPass.draw(0, 3);
                        }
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
}
