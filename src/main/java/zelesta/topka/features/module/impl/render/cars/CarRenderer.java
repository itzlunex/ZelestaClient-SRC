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
    private static final RenderPipeline PIPELINE = createPipeline("garage_composite", false);
    private static final RenderPipeline PIPELINE_2 = createPipeline("garage_composite_smooth", true);
    private static long lastTime;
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
        lastTime = 0L;
        intValue = 0;
        flag = false;
        text = null;
    }

    public static void render(WorldRenderContext worldRenderContext) {
        renderSafely(worldRenderContext.worldState().cameraRenderState.pos, worldRenderContext);
    }

    public static float partialTick() {
        return MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
    }

    public static Vec3d cockpitPosition(float partialTick) {
        if (CarController.entering()) {
            Vector3f vector3f = CarController.entryEye(partialTick, new Vector3f());
            return worldPoint(vector3f.x, vector3f.y, vector3f.z, partialTick);
        } else {
            return seatEye(partialTick);
        }
    }

    public static Vec3d cameraOffset(float partialTick) {
        return riderOffset(partialTick);
    }

    public static void frameMatrices(Matrix4f matrix, Matrix4f matrix2) {
        MATRIX4F.set(matrix);
        MATRIX4F_2.set(matrix2);
        CarComposite.frame(matrix, matrix2);
    }

    public static boolean cockpitActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        return CarController.mounted()
            && client.options.getPerspective().isFirstPerson()
            && client.getCameraEntity() == client.player;
    }

    public static float riderForward() {
        return CarController.spec().kind() == NamesHelper.CarKind.MOTORBIKE ? 0.42F : 0.0F;
    }

    public static boolean inClosedCabin(PlayerEntityRenderState playerEntityRenderState) {
        return isRider(playerEntityRenderState) && CarController.spec().kind() == NamesHelper.CarKind.CAR && CarController.boarding(partialTick()) > 0.5F;
    }

    public static Vec3d riderOffset(float partialTick) {
        MinecraftClient client = MinecraftClient.getInstance();
        float scale = client.player == null ? 1.0F : client.player.getScale();
        Vector3f vector3f = CarController.spec().seat();
        Vec3d vec = worldPoint(vector3f.x, vector3f.y, vector3f.z, partialTick).add(0.0, (double)(-0.70406246F * scale), 0.0);
        if (client.player != null) {
            vec = vec.subtract(client.player.getLerpedPos(partialTick));
        }

        return vec.multiply((double)CarController.boarding(partialTick));
    }

    private static void renderVehicle(MinecraftClient client, float partialTick, Vec3d vec, NamesHelper.Spec spec, float openInside, boolean cockpitActive) {
        Camera camera = client.gameRenderer.getCamera();
        BlockPos pos = BlockPos.ofFloored(vec.add(0.0, 1.0, 0.0));
        INNER_RR.skyLevel = (float)client.world.getLightLevel(LightType.SKY, pos) / 15.0F;
        INNER_RR.blockLevel = (float)client.world.getLightLevel(LightType.BLOCK, pos) / 15.0F;
        INNER_RR.rain = client.world.getRainGradient(partialTick);
        INNER_RR.time = CarController.time(partialTick);
        boolean hasSkyLight = client.world.getDimension().hasSkyLight();
        float f = (Float)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SUN_ANGLE_VISUAL, partialTick) * (float) (Math.PI / 180.0);
        float clamped = hasSkyLight ? MathHelper.clamp((Float)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_LIGHT_FACTOR_VISUAL, partialTick), 0.0F, 1.0F) : 0.0F;
        Vector3f vector3f = new Vector3f(-MathHelper.sin((double)f), MathHelper.cos((double)f), 0.22F).normalize();
        float clamped2 = MathHelper.clamp(-vector3f.y * 4.0F - 0.1F, 0.0F, 1.0F);
        float clamped3 = hasSkyLight ? MathHelper.clamp(vector3f.y * 5.0F + 0.1F, 0.0F, 1.0F) : 0.0F;
        if (clamped2 > 0.0F && hasSkyLight) {
            INNER_RR.sun.set(vector3f).negate();
            INNER_RR.sunStrength = clamped2 * 0.12F;
            INNER_RR.sunColor.set(0.6F, 0.7F, 1.0F);
        } else {
            INNER_RR.sun.set(vector3f);
            INNER_RR.sunStrength = clamped3;
            float inverseClamped = 1.0F - MathHelper.clamp(vector3f.y * 2.2F, 0.0F, 1.0F);
            INNER_RR.sunColor.set(1.0F, MathHelper.lerp(inverseClamped, 0.96F, 0.62F), MathHelper.lerp(inverseClamped, 0.9F, 0.3F));
        }

        CarPipelines.linear((Integer)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SKY_COLOR_VISUAL, partialTick), INNER_RR.skyTop);
        CarPipelines.linear((Integer)camera.getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.FOG_COLOR_VISUAL, partialTick), INNER_RR.skyEdge);
        if (!hasSkyLight) {
            INNER_RR.skyTop.set(INNER_RR.skyEdge);
        }

        RealisticCars realisticCars = RealisticCars.get();
        CarPipelines.linear(realisticCars.paintArgb(spec), INNER_RR.paint);
        CarPipelines.linear(realisticCars.cabinLightArgb(), INNER_RR.cabin);
        INNER_RR.build.set(0.7490196F, 0.56078434F, 0.96862745F);
        INNER_RR.flake = 0.55F;
        float clamped4 = cockpitActive ? MathHelper.clamp(CarController.boarding(partialTick), 0.0F, 1.0F) : 0.0F;
        clamped4 = clamped4 * clamped4 * (3.0F - 2.0F * clamped4);
        INNER_RR.cockpit = clamped4;
        INNER_RR.exposure = MathHelper.lerp(clamped4, 0.62F, 1.25F);
        CarHeadlights.apply(INNER_RR, realisticCars, spec, clamped, INNER_RR.skyLevel, INNER_RR.blockLevel, partialTick);
        INNER_RR.openClear = MathHelper.lerp(openInside, 0.08F, 0.3F);
        INNER_RR.openSolid = MathHelper.lerp(openInside, 0.32F, 0.6F);
        INNER_RR.openOn = cockpitActive && !CarController.entering() ? 0.0F : 1.0F;
        INNER_RR.openInside = openInside;
        CAR_REFLECTIONS.update(client.world, vec, clamped, cockpitActive);
    }

    public static boolean isRider(PlayerEntityRenderState playerEntityRenderState) {
        MinecraftClient client = MinecraftClient.getInstance();
        return flag2
            && CarController.visible()
            && (CarController.mounted() || CarController.boarding(partialTick()) > 0.0F)
            && client.player != null
            && playerEntityRenderState.id == client.player.getId();
    }

    private static float distanceToBody(Vec3d vec, Vec3d pos, NamesHelper.Spec spec) {
        Vec3d vec2 = pos.subtract(vec).multiply(1.0 / (double)CarController.scale(spec));
        float f = CAR_BODY_POSE.yaw * (float) (Math.PI / 180.0);
        float sin = MathHelper.sin((double)f);
        float cos = MathHelper.cos((double)f);
        double d0 = Math.abs((double)cos * vec2.x + (double)sin * vec2.z);
        double d1 = (double)(-sin) * vec2.x + (double)cos * vec2.z;
        double y = vec2.y;
        double d3 = spec.bike() ? 0.32 : (double)spec.halfWidth() * 0.88;
        double d4 = Math.max(
            d0 - d3,
            Math.max(Math.max(0.1 - y, y - (double)spec.height() * 0.94), Math.max((double)spec.lo().z * 0.92 - d1, d1 - (double)spec.hi().z * 0.92))
        );
        return (float)Math.clamp(-d4 / 0.25, 0.0, 1.0);
    }

    private static int chooseTextureSize(Framebuffer framebuffer, boolean cockpitActive, int maxTextureSize) {
        boolean flagx = !RealisticCars.get().performance();
        if (!flagx) {
            flag = false;
        }

        boolean flag1 = framebuffer.textureWidth <= maxTextureSize / 2 && framebuffer.textureHeight <= maxTextureSize / 2;
        if (cockpitActive || !flagx || framebuffer.textureWidth > 2600 || !flag1) {
            lastTime = 0L;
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

    public static Vec3d seatEye(float lastTickProgress) {
        Vector3f vector3f = CarController.spec().eye();
        return worldPoint(vector3f.x, vector3f.y, vector3f.z, lastTickProgress);
    }

    public static boolean overBudget(long lastTime2) {
        long deltaLastTime = lastTime2 - lastTime;
        intValue = lastTime != 0L && deltaLastTime > 100000000L ? intValue + 1 : 0;
        lastTime = lastTime2;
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
            ArrayList list = new ArrayList<>(CarPipelines.pipelines());
            list.add(PIPELINE);
            list.add(PIPELINE_2);
            if (intValue2 < list.size()) {
                RenderSystem.getDevice().precompilePipeline((RenderPipeline)list.get(intValue2++));
            }
        }
    }

    public static float riderPitch(float partialTick) {
        CarBodyPose pose = computePose(partialTick);
        return pose.groundPitch - pose.bodyPitch + pose.wheelie;
    }

    public static float riderBank(float partialTick) {
        CarBodyPose pose = computePose(partialTick);
        return pose.groundRoll + pose.bodyRoll - pose.lean;
    }

    private static void renderSafely(Vec3d pos, WorldRenderContext worldRenderContext) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (CarController.visible() && client.world != null && client.player != null) {
            try {
                render(worldRenderContext, client, pos);
                text = null;
            } catch (RuntimeException runtimeException) {
                if (!runtimeException.toString().equals(text)) {
                    text = runtimeException.toString();
                    CarModels.LOGGER.error("Realistic Cars could not render", runtimeException);
                }
            }
        }
    }

    private static void render(WorldRenderContext worldRenderContext, MinecraftClient client, Vec3d pos) {
        float partialTick = partialTick();
        NamesHelper.Spec spec = CarController.spec();
        if (!client.options.getPerspective().isFirstPerson() || !CarController.mounted() || cockpitActive()) {
            CarPipelines.Acquire acquire = CarPipelines.acquire(spec.id());
            if (acquire != null) {
                Vec3d vec = CarController.renderPosition(partialTick);
                if (!(vec.squaredDistanceTo(pos) > 16384.0)) {
                    GpuDevice device = RenderSystem.getDevice();
                    if (device.precompilePipeline(PIPELINE).isValid() && device.precompilePipeline(PIPELINE_2).isValid()) {
                        Framebuffer framebuffer = client.getFramebuffer();
                        if (framebuffer.getColorAttachmentView() != null && framebuffer.getDepthAttachmentView() != null) {
                            CarController.pose(CAR_BODY_POSE, partialTick);
                            Matrix4f matrix = new Matrix4f()
                                .translation(
                                    (float)(vec.x - pos.x),
                                    (float)(vec.y - pos.y),
                                    (float)(vec.z - pos.z)
                                );
                            CAR_BODY_POSE.compute(matrix, spec);
                            boolean cockpitActive = cockpitActive();
                            float openInside = cockpitActive ? 0.0F : distanceToBody(vec, pos, spec);
                            renderVehicle(client, partialTick, vec, spec, openInside, cockpitActive);
                            int textureSize = chooseTextureSize(framebuffer, cockpitActive, device.getMaxTextureSize());
                            int j = framebuffer.textureWidth * textureSize;
                            int k = framebuffer.textureHeight * textureSize;
                            if (simpleFramebuffer == null) {
                                simpleFramebuffer = new SimpleFramebuffer("Realistic Cars supersampled ride", j, k, true);
                            } else if (simpleFramebuffer.textureWidth != j || simpleFramebuffer.textureHeight != k) {
                                simpleFramebuffer.resize(j, k);
                            }

                            INNER_RR.screenW = 1.0F / (float)j;
                            INNER_RR.screenH = 1.0F / (float)k;
                            INNER_RR.ssaa = (float)textureSize;
                            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                                .write(modelView(), new Vector4f(1.0F), new Vector3f(), new Matrix4f());
                            CarPipelines.draw(
                                acquire,
                                CAR_BODY_POSE.parts,
                                INNER_RR,
                                CAR_REFLECTIONS,
                                simpleFramebuffer.getColorAttachmentView(),
                                simpleFramebuffer.getDepthAttachmentView(),
                                framebuffer.getDepthAttachmentView(),
                                gpuBufferSlice,
                                null,
                                cockpitActive && !CarController.entering()
                            );
                            CommandEncoder commandEncoder = device.createCommandEncoder();
                            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                            GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                            CarComposite.render(worldRenderContext, client, partialTick, spec, acquire, vec, pos, INNER_RR);
                            RenderPass renderPass = commandEncoder.createRenderPass(
                                () -> "Realistic Cars composite",
                                framebuffer.getColorAttachmentView(),
                                OptionalInt.empty(),
                                framebuffer.getDepthAttachmentView(),
                                OptionalDouble.empty()
                            );

                            try {
                                renderPass.setPipeline(textureSize == 1 ? PIPELINE_2 : PIPELINE);
                                renderPass.bindTexture("CarColor", simpleFramebuffer.getColorAttachmentView(), gpuSampler);
                                renderPass.bindTexture("CarDepth", simpleFramebuffer.getDepthAttachmentView(), gpuSampler2);
                                renderPass.draw(0, 3);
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

                            if (cockpitActive) {
                                Unnamed_Daj.render(worldRenderContext, spec, CAR_BODY_POSE, partialTick, CAR_BODY_POSE.body);
                            }

                            Framebuffer translucentFramebuffer = worldRenderContext == null ? null : worldRenderContext.worldRenderer().getTranslucentFramebuffer();
                            if (translucentFramebuffer != null) {
                                translucentFramebuffer.copyDepthFrom(framebuffer);
                            }
                        }
                    }
                }
            }
        }
    }

    private static CarBodyPose computePose(float partialTick) {
        CarController.pose(CAR_BODY_POSE_2, partialTick);
        CAR_BODY_POSE_2.compute(new Matrix4f(), CarController.spec());
        return CAR_BODY_POSE_2;
    }

    private static RenderPipeline createPipeline(String text, boolean var1) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/" + text))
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

    public static Vec3d worldPoint(float x, float y, float z, float partialTick) {
        computePose(partialTick).bodyPoint(x, y, z, VECTOR3F);
        return CarController.renderPosition(partialTick).add((double)VECTOR3F.x, (double)VECTOR3F.y, (double)VECTOR3F.z);
    }
}
