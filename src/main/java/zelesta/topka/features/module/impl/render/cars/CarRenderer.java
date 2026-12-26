package zelesta.topka.features.module.impl.render.cars;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.other.utils.render.Unnamed_Daj;

@Environment(EnvType.CLIENT)
public final class CarRenderer {
    private static final float FLOAT_VALUE = 0.08F;
    private static final float FLOAT_VALUE_2 = 0.32F;
    private static final float FLOAT_VALUE_3 = 0.3F;
    private static final float FLOAT_VALUE_4 = 0.6F;
    private static final RenderPipeline RENDER_PIPELINE = priv_dkt("garage_composite", false);
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_dkt("garage_composite_smooth", true);
    private static long longValue;
    private static int intValue;
    private static boolean flag;
    private static final CarBodyPose CAR_BODY_POSE = new CarBodyPose();
    private static final CarBodyPose CAR_BODY_POSE_2 = new CarBodyPose();
    private static final CarPipelines.Inner_rr INNER_RR = new CarPipelines.Inner_rr();
    private static final CarReflections CAR_REFLECTIONS = new CarReflections();
    private static final Vector3f VECTOR3F = new Vector3f();
    private static SimpleFramebuffer simpleFramebuffer;
    private static boolean flag2;
    private static String text;
    private static int intValue2;
    private static int intValue3 = 100;
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();

    private CarRenderer() {
    }

    public static void close() {
        CarPipelines.close();
        CAR_REFLECTIONS.close();
        CarComposite.close();
        if (simpleFramebuffer != null) {
            simpleFramebuffer.delete();
        }

        simpleFramebuffer = null;
        flag2 = false;
        longValue = 0L;
        intValue = 0;
        flag = false;
        text = null;
    }

    public static void render(WorldRenderContext var0) {
        priv_rkt(var0.worldState().cameraRenderState.pos, var0);
    }

    public static float partialTick() {
        return MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
    }

    public static Vec3d cockpitPosition(float var0) {
        if (CarController.entering()) {
            Vector3f vector3f = CarController.entryEye(var0, new Vector3f());
            return worldPoint(vector3f.x, vector3f.y, vector3f.z, var0);
        } else {
            return seatEye(var0);
        }
    }

    public static Vec3d cameraOffset(float var0) {
        return riderOffset(var0);
    }

    public static void frameMatrices(Matrix4f var0, Matrix4f var1) {
        MATRIX4F.set(var0);
        MATRIX4F_2.set(var1);
        CarComposite.frame(var0, var1);
    }

    public static boolean cockpitActive() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return CarController.mounted()
            && minecraftclient.options.getPerspective().isFirstPerson()
            && minecraftclient.getCameraEntity() == minecraftclient.player;
    }

    public static float riderForward() {
        return CarController.spec().kind() == NamesHelper.CarKind.MOTORBIKE ? 0.42F : 0.0F;
    }

    public static boolean inClosedCabin(PlayerEntityRenderState var0) {
        return isRider(var0) && CarController.spec().kind() == NamesHelper.CarKind.CAR && CarController.boarding(partialTick()) > 0.5F;
    }

    public static Vec3d riderOffset(float var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        float f = minecraftclient.player == null ? 1.0F : minecraftclient.player.getScale();
        Vector3f vector3f = CarController.spec().seat();
        Vec3d vec3d = worldPoint(vector3f.x, vector3f.y, vector3f.z, var0).add(0.0, (double)(-0.70406246F * f), 0.0);
        if (minecraftclient.player != null) {
            vec3d = vec3d.subtract(minecraftclient.player.getLerpedPos(var0));
        }

        return vec3d.multiply((double)CarController.boarding(var0));
    }

    private static void priv_xkt(MinecraftClient var0, float var1, Vec3d var2, NamesHelper.Spec var3, float var4, boolean var5) {
        Camera camera = var0.gameRenderer.getCamera();
        BlockPos blockpos = BlockPos.ofFloored(var2.add(0.0, 1.0, 0.0));
        INNER_RR.skyLevel = (float)var0.world.getLightLevel(LightType.SKY, blockpos) / 15.0F;
        INNER_RR.blockLevel = (float)var0.world.getLightLevel(LightType.BLOCK, blockpos) / 15.0F;
        INNER_RR.rain = var0.world.getRainGradient(var1);
        INNER_RR.time = CarController.time(var1);
        boolean flagx = var0.world.getDimension().hasSkyLight();
        float f = (Float)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SUN_ANGLE_VISUAL, var1) * (float) (Math.PI / 180.0);
        float f1 = flagx ? MathHelper.clamp((Float)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_LIGHT_FACTOR_VISUAL, var1), 0.0F, 1.0F) : 0.0F;
        Vector3f vector3f = new Vector3f(-MathHelper.sin((double)f), MathHelper.cos((double)f), 0.22F).normalize();
        float f2 = MathHelper.clamp(-vector3f.y * 4.0F - 0.1F, 0.0F, 1.0F);
        float f3 = flagx ? MathHelper.clamp(vector3f.y * 5.0F + 0.1F, 0.0F, 1.0F) : 0.0F;
        if (f2 > 0.0F && flagx) {
            INNER_RR.sun.set(vector3f).negate();
            INNER_RR.sunStrength = f2 * 0.12F;
            INNER_RR.sunColor.set(0.6F, 0.7F, 1.0F);
        } else {
            INNER_RR.sun.set(vector3f);
            INNER_RR.sunStrength = f3;
            float f4 = 1.0F - MathHelper.clamp(vector3f.y * 2.2F, 0.0F, 1.0F);
            INNER_RR.sunColor.set(1.0F, MathHelper.lerp(f4, 0.96F, 0.62F), MathHelper.lerp(f4, 0.9F, 0.3F));
        }

        CarPipelines.linear((Integer)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_COLOR_VISUAL, var1), INNER_RR.skyTop);
        CarPipelines.linear((Integer)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.FOG_COLOR_VISUAL, var1), INNER_RR.skyEdge);
        if (!flagx) {
            INNER_RR.skyTop.set(INNER_RR.skyEdge);
        }

        RealisticCars realisticcars = RealisticCars.get();
        CarPipelines.linear(realisticcars.paintArgb(var3), INNER_RR.paint);
        CarPipelines.linear(realisticcars.cabinLightArgb(), INNER_RR.cabin);
        INNER_RR.build.set(0.7490196F, 0.56078434F, 0.96862745F);
        INNER_RR.flake = 0.55F;
        float f5 = var5 ? MathHelper.clamp(CarController.boarding(var1), 0.0F, 1.0F) : 0.0F;
        f5 = f5 * f5 * (3.0F - 2.0F * f5);
        INNER_RR.cockpit = f5;
        INNER_RR.exposure = MathHelper.lerp(f5, 0.62F, 1.25F);
        CarHeadlights.apply(INNER_RR, realisticcars, var3, f1, INNER_RR.skyLevel, INNER_RR.blockLevel, var1);
        INNER_RR.openClear = MathHelper.lerp(var4, 0.08F, 0.3F);
        INNER_RR.openSolid = MathHelper.lerp(var4, 0.32F, 0.6F);
        INNER_RR.openOn = var5 && !CarController.entering() ? 0.0F : 1.0F;
        INNER_RR.openInside = var4;
        CAR_REFLECTIONS.update(var0.world, var2, f1, var5);
    }

    public static boolean isRider(PlayerEntityRenderState var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return flag2
            && CarController.visible()
            && (CarController.mounted() || CarController.boarding(partialTick()) > 0.0F)
            && minecraftclient.player != null
            && var0.id == minecraftclient.player.getId();
    }

    private static float priv_ekt(Vec3d var0, Vec3d var1, NamesHelper.Spec var2) {
        Vec3d vec3d = var1.subtract(var0).multiply(1.0 / (double)CarController.scale(var2));
        float f = CAR_BODY_POSE.yaw * (float) (Math.PI / 180.0);
        float f1 = MathHelper.sin((double)f);
        float f2 = MathHelper.cos((double)f);
        double d0 = Math.abs((double)f2 * vec3d.x + (double)f1 * vec3d.z);
        double d1 = (double)(-f1) * vec3d.x + (double)f2 * vec3d.z;
        double d2 = vec3d.y;
        double d3 = var2.bike() ? 0.32 : (double)var2.halfWidth() * 0.88;
        double d4 = Math.max(
            d0 - d3,
            Math.max(Math.max(0.1 - d2, d2 - (double)var2.height() * 0.94), Math.max((double)var2.lo().z * 0.92 - d1, d1 - (double)var2.hi().z * 0.92))
        );
        return (float)Math.clamp(-d4 / 0.25, 0.0, 1.0);
    }

    private static int priv_skt(Framebuffer var0, boolean var1, int var2) {
        boolean flagx = !RealisticCars.get().performance();
        if (!flagx) {
            flag = false;
        }

        boolean flag1 = var0.textureWidth <= var2 / 2 && var0.textureHeight <= var2 / 2;
        if (var1 || !flagx || var0.textureWidth > 2600 || !flag1) {
            longValue = 0L;
            intValue = 0;
            return 1;
        } else if (flag) {
            return 1;
        } else if (overBudget(System.nanoTime())) {
            flag = true;
            CarModels.LOGGER.warn("Realistic Cars: sustained slow Quality frames, using native resolution with edge smoothing");
            return 1;
        } else {
            return 2;
        }
    }

    public static void beginWorld() {
        flag2 = true;
    }

    public static Vec3d seatEye(float var0) {
        Vector3f vector3f = CarController.spec().eye();
        return worldPoint(vector3f.x, vector3f.y, vector3f.z, var0);
    }

    public static boolean overBudget(long var0) {
        long i = var0 - longValue;
        intValue = longValue != 0L && i > 100000000L ? intValue + 1 : 0;
        longValue = var0;
        return intValue >= 4;
    }

    public static Matrix4fc modelView() {
        return RenderSystem.getModelViewMatrix();
    }

    public static void endWorld() {
        flag2 = false;
    }

    public static void warmUp() {
        if (--intValue3 <= 0) {
            intValue3 = 12;
            ArrayList arraylist = new ArrayList<>(CarPipelines.pipelines());
            arraylist.add(RENDER_PIPELINE);
            arraylist.add(RENDER_PIPELINE_2);
            if (intValue2 < arraylist.size()) {
                RenderSystem.getDevice().precompilePipeline((RenderPipeline)arraylist.get(intValue2++));
            }
        }
    }

    public static float riderPitch(float var0) {
        CarBodyPose carbodypose = priv_qkt(var0);
        return carbodypose.groundPitch - carbodypose.bodyPitch + carbodypose.wheelie;
    }

    public static float riderBank(float var0) {
        CarBodyPose carbodypose = priv_qkt(var0);
        return carbodypose.groundRoll + carbodypose.bodyRoll - carbodypose.lean;
    }

    private static void priv_rkt(Vec3d var0, WorldRenderContext var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (CarController.visible() && minecraftclient.world != null && minecraftclient.player != null) {
            try {
                priv_zkt(var1, minecraftclient, var0);
                text = null;
            } catch (RuntimeException var4) {
                if (!var4.toString().equals(text)) {
                    text = var4.toString();
                    CarModels.LOGGER.error("Realistic Cars could not render", var4);
                }
            }
        }
    }

    private static void priv_zkt(WorldRenderContext var0, MinecraftClient var1, Vec3d var2) {
        float f = partialTick();
        NamesHelper.Spec nameshelper$spec = CarController.spec();
        if (!var1.options.getPerspective().isFirstPerson() || !CarController.mounted() || cockpitActive()) {
            CarPipelines.Acquire carpipelines$acquire = CarPipelines.acquire(nameshelper$spec.id());
            if (carpipelines$acquire != null) {
                Vec3d vec3d = CarController.renderPosition(f);
                if (!(vec3d.squaredDistanceTo(var2) > 16384.0)) {
                    GpuDevice gpudevice = RenderSystem.getDevice();
                    if (gpudevice.precompilePipeline(RENDER_PIPELINE).isValid() && gpudevice.precompilePipeline(RENDER_PIPELINE_2).isValid()) {
                        Framebuffer framebuffer = var1.getFramebuffer();
                        if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                            CarController.pose(CAR_BODY_POSE, f);
                            Matrix4f matrix4f = new Matrix4f()
                                .translation(
                                    (float)(vec3d.x - var2.x),
                                    (float)(vec3d.y - var2.y),
                                    (float)(vec3d.z - var2.z)
                                );
                            CAR_BODY_POSE.compute(matrix4f, nameshelper$spec);
                            boolean flagx = cockpitActive();
                            float f1 = flagx ? 0.0F : priv_ekt(vec3d, var2, nameshelper$spec);
                            priv_xkt(var1, f, vec3d, nameshelper$spec, f1, flagx);
                            int i = priv_skt(framebuffer, flagx, gpudevice.getMaxTextureSize());
                            int j = framebuffer.textureWidth * i;
                            int k = framebuffer.textureHeight * i;
                            if (simpleFramebuffer == null) {
                                simpleFramebuffer = new SimpleFramebuffer("Realistic Cars supersampled ride", j, k, true);
                            } else if (simpleFramebuffer.textureWidth != j || simpleFramebuffer.textureHeight != k) {
                                simpleFramebuffer.resize(j, k);
                            }

                            INNER_RR.screenW = 1.0F / (float)j;
                            INNER_RR.screenH = 1.0F / (float)k;
                            INNER_RR.ssaa = (float)i;
                            GpuBufferSlice gpubufferslice = RenderSystem.getDynamicUniforms()
                                .write(modelView(), new Vector4f(1.0F), new Vector3f(), new Matrix4f());
                            CarPipelines.draw(
                                carpipelines$acquire,
                                CAR_BODY_POSE.parts,
                                INNER_RR,
                                CAR_REFLECTIONS,
                                simpleFramebuffer.getColorAttachmentView(),
                                simpleFramebuffer.getDepthAttachmentView(),
                                framebuffer.getDepthAttachmentView(),
                                gpubufferslice,
                                null,
                                flagx && !CarController.entering()
                            );
                            CommandEncoder commandencoder = gpudevice.createCommandEncoder();
                            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                            GpuSampler gpusampler1 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                            CarComposite.render(var0, var1, f, nameshelper$spec, carpipelines$acquire, vec3d, var2, INNER_RR);
                            RenderPass renderpass = commandencoder.createRenderPass(
                                () -> "Realistic Cars composite",
                                framebuffer.getColorAttachmentView(),
                                OptionalInt.empty(),
                                framebuffer.getDepthAttachmentView(),
                                OptionalDouble.empty()
                            );

                            try {
                                renderpass.setPipeline(i == 1 ? RENDER_PIPELINE_2 : RENDER_PIPELINE);
                                renderpass.bindTexture("CarColor", simpleFramebuffer.getColorAttachmentView(), gpusampler);
                                renderpass.bindTexture("CarDepth", simpleFramebuffer.getDepthAttachmentView(), gpusampler1);
                                renderpass.draw(0, 3);
                            } catch (Throwable var23) {
                                if (renderpass != null) {
                                    try {
                                        renderpass.close();
                                    } catch (Throwable var22) {
                                        var23.addSuppressed(var22);
                                    }
                                }

                                throw var23;
                            }

                            if (renderpass != null) {
                                renderpass.close();
                            }

                            if (flagx) {
                                Unnamed_Daj.render(var0, nameshelper$spec, CAR_BODY_POSE, f, CAR_BODY_POSE.body);
                            }

                            Framebuffer framebuffer1 = var0 == null ? null : var0.worldRenderer().getTranslucentFramebuffer();
                            if (framebuffer1 != null) {
                                framebuffer1.copyDepthFrom(framebuffer);
                            }
                        }
                    }
                }
            }
        }
    }

    private static CarBodyPose priv_qkt(float var0) {
        CarController.pose(CAR_BODY_POSE_2, var0);
        CAR_BODY_POSE_2.compute(new Matrix4f(), CarController.spec());
        return CAR_BODY_POSE_2;
    }

    private static RenderPipeline priv_dkt(String var0, boolean var1) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/" + var0))
            .withVertexShader(CarModels.id("core/garage_composite"))
            .withFragmentShader(CarModels.id("core/garage_composite"))
            .withSampler("CarColor")
            .withSampler("CarDepth")
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withCull(false)
            .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES);
        if (var1) {
            builder.withShaderDefine("SMOOTH");
        }

        return builder.build();
    }

    public static Vec3d worldPoint(float var0, float var1, float var2, float var3) {
        priv_qkt(var3).bodyPoint(var0, var1, var2, VECTOR3F);
        return CarController.renderPosition(var3).add((double)VECTOR3F.x, (double)VECTOR3F.y, (double)VECTOR3F.z);
    }
}
