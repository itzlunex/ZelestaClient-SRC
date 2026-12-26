package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.LightPipeline;

@Environment(EnvType.CLIENT)
public final class KillCubes {
    private static final int INT_VALUE = 9000;
    private static final float FLOAT_VALUE = 50.0F;
    private static final float HALF_PI = (float) (Math.PI / 2);
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    private static final RenderLayer RENDER_LAYER = createRenderLayer("kill_particles", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_2 = createRenderLayer("kill_particles_xray", DepthTestFunction.NO_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "kill_collapse_cubes",
        RenderSetup.builder(
                RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                        .withLocation(Identifier.of("client", "pipeline/kill_collapse_cubes"))
                        .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                        .withCull(false)
                        .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                        .withDepthWrite(true)
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .build()
                )
            )
            .translucent()
            .expectedBufferSize(262144)
            .build()
    );
    private static final Identifier BK_BLOOM = Identifier.of("client", "textures/effects/bk_bloom.png");
    private static final int INT_VALUE_2 = -26052;
    private static final int INT_VALUE_3 = -11909564;
    private static final float FLOAT_VALUE_3 = 0.72F;
    private static final float FLOAT_VALUE_4 = 0.8F;
    private static final float FLOAT_VALUE_5 = 0.44F;
    private static final float FLOAT_VALUE_6 = 0.42F;
    private static final float FLOAT_VALUE_7 = 0.38F;
    private static final int INT_VALUE_4 = 64;
    private static final float[] FLOAT_VALUES = new float[]{1.12F, 1.4F, 1.9F, 2.5F, 3.3F};
    private static final float[] FLOAT_VALUES_2 = new float[]{0.0F, 1.0F, 0.6F, 0.24F, 0.0F};
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 26;
    private static final int INT_VALUE_7 = 700;
    private static final float FLOAT_VALUE_8 = 9.8F;
    private static final int INT_VALUE_8 = 30;
    private static final float FLOAT_VALUE_9 = 0.1F;
    private static final float FLOAT_VALUE_10 = 1.25F;
    private static final float FLOAT_VALUE_11 = 0.45F;
    private static final int INT_VALUE_9 = -14278;
    private static final int INT_VALUE_10 = -4620522;
    private final KillEffect killEffect;
    private final Random random = new Random();
    private final List<KillCubes.Data_mg> list = new ArrayList<>();
    private final Set<Integer> set = new HashSet<>();
    private final Set<Integer> set2 = new HashSet<>();
    private final LightPipeline lightPipeline = new LightPipeline();
    private final BufferAllocator bufferAllocator = new BufferAllocator(1048576);
    private static final int[][] INT_VALUES = new int[][]{{4, 5, 6, 7}, {3, 2, 1, 0}, {0, 1, 5, 4}, {2, 3, 7, 6}, {1, 2, 6, 5}, {3, 0, 4, 7}};
    private static final float[] FLOAT_VALUES_3 = new float[]{1.0F, 0.5F, 0.8F, 0.8F, 0.65F, 0.65F};

    public KillCubes(KillEffect killEffect) {
        this.killEffect = killEffect;
    }

    public void clear() {
        if (IMinecraft.mc.world != null) {
            for (int i : this.set2) {
                Entity entityById = IMinecraft.mc.world.getEntityById(i);
                if (entityById != null) {
                    entityById.setInvisible(false);
                }
            }
        }

        this.set2.clear();
        this.list.clear();
        this.set.clear();
    }

    public void scan(float tickDelta, Predicate<LivingEntity> predicate) {
        this.set.removeIf(var1x -> {
            Entity entityById = IMinecraft.mc.world.getEntityById(var1x);
            if (entityById instanceof LivingEntity living && living.isDead()) {
                return false;
            }

            if (this.set2.remove(var1x) && entityById != null) {
                entityById.setInvisible(false);
            }

            return true;
        });
        if (predicate != null) {
            for (Entity entity : IMinecraft.mc.world.getEntities()) {
                if (entity instanceof LivingEntity) {
                    LivingEntity entity2 = (LivingEntity)entity;
                    if (entity2.isDead() && !this.set.contains(entity2.getId()) && predicate.test(entity2)) {
                        if (entity2.deathTime > 3) {
                            this.captureEntity(entity2);
                        } else {
                            this.spawn(entity2, tickDelta);
                        }
                    }
                }
            }
        }
    }

    public void render(RenderEvent renderEvent) {
        long now = System.currentTimeMillis();
        float f = this.killEffect.duration.getValue() * 1000.0F;
        float f1 = 2050.0F;
        this.list.removeIf(data -> (float)(now - data.born()) > (data.coins().isEmpty() ? f : f1));
        if (!this.list.isEmpty()) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            this.renderCubes(positionMatrix, cameraPos, now, f);
            this.renderCoins(positionMatrix, cameraPos, now, renderEvent.getTickDelta());
            boolean throughWalls = this.killEffect.throughWalls.getValue();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);

            for (KillCubes.Data_mg data : this.list) {
                float f2 = Math.min(1.0F, (float)(now - data.born()) / f);
                if (data.style().equals("Black Hole")) {
                    this.renderDots(consumers, positionMatrix, camera, data, f2, now, throughWalls);
                }

                if (data.ghost() != null) {
                    this.renderGhostSpiral(consumers, positionMatrix, cameraPos, data, f2, throughWalls);
                }
            }

            float yaw = (float)Math.toRadians((double)camera.getYaw());
            float pitch = (float)Math.toRadians((double)camera.getPitch());
            float cos = MathHelper.cos((double)pitch);
            float sin = MathHelper.sin((double)pitch);
            float cos2 = MathHelper.cos((double)yaw);
            float sin2 = MathHelper.sin((double)yaw);
            float f6 = -cos2;
            float f7 = -sin2;
            float f8 = sin2 * sin;
            float f9 = -cos;
            float f10 = -cos2 * sin;
            float power = this.killEffect.power.getValue();
            float hold = this.killEffect.hold.getValue();
            float f13 = 0.028F * this.killEffect.particleSize.getValue();
            boolean glow = this.killEffect.glow.getValue();
            float f14 = f / 1000.0F;
            Vector3f vector3f = new Vector3f();

            for (KillCubes.Data_mg data : this.list) {
                float f15 = Math.min(1.0F, (float)(now - data.born()) / f);
                float deltaX = (float)(data.origin().x - cameraPos.x);
                float deltaY = (float)(data.origin().y - cameraPos.y);
                float deltaZ = (float)(data.origin().z - cameraPos.z);
                if (data.ghost() != null) {
                    this.drawGhost(consumers.getBuffer(throughWalls ? RENDER_LAYER_2 : RENDER_LAYER), positionMatrix, data, deltaX, deltaY, deltaZ, f15, power, now, glow);
                }

                boolean flag2 = data.style().equals("Ashes");
                if (!data.dots().isEmpty()) {
                    VertexConsumer buffer = consumers.getBuffer(
                        flag2 ? (throughWalls ? LightPipeline.FILL_XRAY : LightPipeline.FILL) : (throughWalls ? RENDER_LAYER_2 : RENDER_LAYER)
                    );

                    for (KillCubes.Dot dot : data.dots()) {
                        float f19 = flag2
                            ? Math.min(0.82F, hold * 0.4F + dot.heightFrac() * 0.57F + dot.phase() * 0.07F)
                            : hold * 0.4F + dot.phase() * 0.25F;
                        float f20 = flag2 ? 1.0F : 0.72F;
                        float clamped = MathHelper.clamp((f15 - f19) / Math.max(0.05F, f20 - f19), 0.0F, 1.0F);
                        float f22 = clamped * f14 * (1.0F - f19);
                        updateDotOffset(data.style(), dot, data.height(), f22, clamped, power, vector3f);
                        if (flag2 && vector3f.y < data.ground() + 0.02F) {
                            vector3f.y = data.ground() + 0.02F;
                        }

                        float f23 = flag2
                            ? 1.0F - LightPipeline.smoothstep((clamped - 0.35F) / 0.65F)
                            : 0.42F * (1.0F - LightPipeline.smoothstep((clamped - 0.88F) / 0.12F));
                        if (!(f23 <= 0.01F)) {
                            double d0 = (double)(f13 * dot.size() * (1.0F + clamped * 0.4F));
                            float f24 = 0.75F + 0.25F * (float)Math.sin((double)now * 0.012 + (double)(dot.phase() * 40.0F));
                            int from = this.killEffect
                                .particleColor(dot.heightFrac() * 0.8F + dot.phase() * 0.2F + f15 * 0.3F, data.id());
                            if (flag2 && f15 >= f19) {
                                from = clamped < 0.22F
                                    ? ColorUtil.interpolateColor(from, -26052, LightPipeline.smoothstep(clamped / 0.08F))
                                    : ColorUtil.interpolateColor(-26052, -11909564, LightPipeline.smoothstep((clamped - 0.22F) / 0.2F));
                                d0 *= 1.25;
                                d0 *= 1.0 - (double)clamped * 0.6;
                            }

                            float f25 = deltaX + vector3f.x;
                            float f26 = deltaY + vector3f.y;
                            float f27 = deltaZ + vector3f.z;
                            if (glow && (!flag2 || clamped > 0.0F && clamped < 0.4F)) {
                                drawDisc(
                                    buffer,
                                    positionMatrix,
                                    f25,
                                    f26,
                                    f27,
                                    d0 * 3.2,
                                    f6,
                                    f7,
                                    f8,
                                    f9,
                                    f10,
                                    ColorUtil.reAlphaInt(from, Math.round(f23 * 0.22F * f24 * 255.0F)),
                                    6
                                );
                            }

                            drawDisc(
                                buffer,
                                positionMatrix,
                                f25,
                                f26,
                                f27,
                                d0,
                                f6,
                                f7,
                                f8,
                                f9,
                                f10,
                                ColorUtil.reAlphaInt(ColorUtil.interpolateColor(from, -1, flag2 ? 0.0F : 0.15F), Math.round(f23 * (flag2 ? 1.0F : f24) * 255.0F)),
                                5
                            );
                        }
                    }
                }
            }

            consumers.draw();
        }
    }

    public boolean isCaptured(LivingEntity target) {
        return this.set.contains(target.getId());
    }

    private void renderCubes(Matrix4f positionMatrix, Vec3d cameraPos, long now, float var5) {
        boolean flag = false;

        for (KillCubes.Data_mg data : this.list) {
            if (!data.cubes().isEmpty()) {
                flag = true;
                break;
            }
        }

        if (flag) {
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_3);
            Vector3f vector3f = new Vector3f();
            Quaternionf quaternionf = new Quaternionf();
            Vector3f[] vector3fs = new Vector3f[8];

            for (int i = 0; i < 8; i++) {
                vector3fs[i] = new Vector3f();
            }

            for (KillCubes.Data_mg data : this.list) {
                if (!data.cubes().isEmpty()) {
                    float f = (float)(now - data.born()) / 1000.0F;
                    float f1 = Math.min(1.0F, (float)(now - data.born()) / var5);
                    float f2 = f1 < 0.7F ? 1.0F : 1.0F - (f1 - 0.7F) / 0.3F;
                    if (!(f2 <= 0.01F)) {
                        float deltaX = (float)(data.origin().x - cameraPos.x);
                        float deltaY = (float)(data.origin().y - cameraPos.y);
                        float deltaZ = (float)(data.origin().z - cameraPos.z);

                        for (KillCubes.Cube cube : data.cubes()) {
                            float f6 = Math.max(0.0F, f - cube.delay());
                            float f7 = landingTime(cube);
                            float f8 = Math.min(f6, f7);
                            vector3f.set(
                                cube.pos().x + cube.vel().x * f8,
                                cube.pos().y + cube.vel().y * f8 - 4.9F * f8 * f8,
                                cube.pos().z + cube.vel().z * f8
                            );
                            if (f6 > f7) {
                                float f9 = f6 - f7;
                                float f10 = Math.abs(cube.vel().y - 9.8F * f7);
                                float f11 = 0.22F;
                                if (f9 < f11) {
                                    vector3f.y = cube.rest()
                                        + MathHelper.sin((double)(f9 / f11 * (float) Math.PI)) * Math.min(0.12F, f10 * 0.015F);
                                } else {
                                    vector3f.y = cube.rest();
                                }
                            }

                            float f12 = f6 <= 0.0F ? 0.0F : cube.spin() * f8;
                            quaternionf.identity().rotateAxis(f12, cube.axis().x, cube.axis().y, cube.axis().z);
                            float f13 = cube.size() * 0.5F * (f1 < 0.7F ? 1.0F : 0.4F + 0.6F * f2);
                            int j = this.killEffect.particleColor(cube.heightFrac() * 0.8F + cube.phase() * 0.2F, data.id());
                            putCubeCorners(buffer, positionMatrix, deltaX + vector3f.x, deltaY + vector3f.y, deltaZ + vector3f.z, f13, quaternionf, vector3fs, j, f2);
                        }
                    }
                }
            }

            consumers.draw();
        }
    }

    private void captureEntity(LivingEntity entity) {
        this.set.add(entity.getId());
        if (this.killEffect.hideBody.getValue() && !entity.isInvisible()) {
            entity.setInvisible(true);
            this.set2.add(entity.getId());
        }
    }

    private void renderDots(Immediate consumers, Matrix4f matrix, Camera camera, KillCubes.Data_mg data, float var5, long now, boolean throughWalls) {
        Vec3d cameraPos = camera.getCameraPos();
        Vec3d pos = data.origin().add(0.0, (double)riseHeight(data.height()), 0.0);
        float deltaX = (float)(pos.x - cameraPos.x);
        float deltaY = (float)(pos.y - cameraPos.y);
        float deltaZ = (float)(pos.z - cameraPos.z);
        float power = this.killEffect.power.getValue();
        int to = this.killEffect.particleColor(0.2F, data.id());
        Vector3f vector3f = camera.getRotation().transform(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f vector3f2 = camera.getRotation().transform(new Vector3f(0.0F, 1.0F, 0.0F));
        float f4 = LightPipeline.smoothstep(var5 / 0.18F) * (1.0F - LightPipeline.smoothstep((var5 - 0.72F) / 0.07999998F));
        if (f4 > 0.01F) {
            float f5 = 0.44F * power * f4;
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_3);

            for (int j = 0; j < 64; j++) {
                buffer.vertex(matrix, deltaX, deltaY, deltaZ).color(-16777216);
                buffer.vertex(matrix, deltaX, deltaY, deltaZ).color(-16777216);

                for (int k = 0; k < 2; k++) {
                    float f6 = (float) (Math.PI * 2) * (float)(j + k) / 64.0F;
                    float f7 = MathHelper.cos((double)f6) * f5;
                    float f8 = MathHelper.sin((double)f6) * f5;
                    buffer.vertex(
                            matrix, deltaX + vector3f.x * f7 + vector3f2.x * f8, deltaY + vector3f.y * f7 + vector3f2.y * f8, deltaZ + vector3f.z * f7 + vector3f2.z * f8
                        )
                        .color(-16777216);
                }
            }

            VertexConsumer buffer2 = consumers.getBuffer(throughWalls ? RENDER_LAYER_2 : RENDER_LAYER);
            float f12 = (float)(now % 100000L) / 1000.0F * 5.0F;

            for (int l = 0; l < FLOAT_VALUES.length - 1; l++) {
                for (int i1 = 0; i1 < 64; i1++) {
                    putGhostAuraVertex(buffer2, matrix, deltaX, deltaY, deltaZ, f5, l, i1, f12, f4, to);
                    putGhostAuraVertex(buffer2, matrix, deltaX, deltaY, deltaZ, f5, l + 1, i1, f12, f4, to);
                    putGhostAuraVertex(buffer2, matrix, deltaX, deltaY, deltaZ, f5, l + 1, i1 + 1, f12, f4, to);
                    putGhostAuraVertex(buffer2, matrix, deltaX, deltaY, deltaZ, f5, l, i1 + 1, f12, f4, to);
                }
            }

            this.drawRing(deltaX, deltaY, deltaZ, vector3f, vector3f2, f5 * 1.04F, 0.022F * power, f4);
            this.lightPipeline.drawLight(consumers, matrix, to, 1.0F, throughWalls);
        }

        float f9 = (var5 - 0.72F) / 0.27999997F;
        if (!(f9 <= 0.0F) && !(f9 >= 1.0F)) {
            float f10 = 1.0F - (1.0F - f9) * (1.0F - f9) * (1.0F - f9);
            this.drawRing(deltaX, deltaY, deltaZ, vector3f, vector3f2, 0.1F + f10 * 2.8F * power, 0.05F * (1.0F - f9) + 0.005F, (1.0F - f9) * (1.0F - f9));
            this.lightPipeline.drawLight(consumers, matrix, to, 1.0F, throughWalls);
            float f11 = Math.max(0.0F, 1.0F - f9 * 2.2F);
            if (f11 > 0.0F) {
                BillboardPipeline.draw(
                    consumers,
                    matrix,
                    BK_BLOOM,
                    camera,
                    cameraPos,
                    pos,
                    (1.2F + f10 * 2.4F) * power,
                    0.0F,
                    ColorUtil.replAlpha(ColorUtil.interpolateColor(to, -1, 0.6F), LightPipeline.toByte(f11 * f11)),
                    !throughWalls
                );
            }
        }
    }

    private void createCubes(LivingEntity entity, float height, float ground, float sin, float cos, float sin2, float cos2, List<KillCubes.Cube> cubes) {
        List<KillCubes.Piece> pieces = this.createPieces(entity);
        float f = 0.0F;

        for (KillCubes.Piece piece : pieces) {
            f += Math.abs(
                (piece.maxX() - piece.minX())
                    * (piece.maxY() - piece.minY())
                    * (piece.maxZ() - piece.minZ())
            );
        }

        float f13 = Math.max(0.11F * this.killEffect.cubeSize.getValue(), (float)Math.cbrt((double)(f / 700.0F)));
        float power = this.killEffect.power.getValue();
        String collapseWave = this.killEffect.collapseWave.getValue();
        float f1 = Math.max(0.5F, entity.getWidth() * 1.4F) * (0.8F + 0.4F * power);

        for (KillCubes.Piece piece : pieces) {
            int i = Math.max(1, Math.round(Math.abs(piece.maxX() - piece.minX()) / f13));
            int j = Math.max(1, Math.round(Math.abs(piece.maxY() - piece.minY()) / f13));
            int k = Math.max(1, Math.round(Math.abs(piece.maxZ() - piece.minZ()) / f13));

            for (int l = 0; l < i; l++) {
                for (int i1 = 0; i1 < j; i1++) {
                    for (int j1 = 0; j1 < k; j1++) {
                        if (cubes.size() >= 700) {
                            return;
                        }

                        Vector3f vector3f = piece.point(((float)l + 0.5F) / (float)i, ((float)i1 + 0.5F) / (float)j, ((float)j1 + 0.5F) / (float)k);
                        float y = vector3f.y;
                        Vector3f pos = new Vector3f(vector3f.x * sin + vector3f.z * sin2, y, vector3f.x * cos + vector3f.z * cos2);
                        float clamped = MathHelper.clamp(y / height, 0.0F, 1.0F);
                        float phase = this.random.nextFloat();

                        float delay = switch (collapseWave) {
                            case "Top down" -> (1.0F - clamped) * 0.55F + phase * 0.08F;
                            case "All at once" -> phase * 0.06F;
                            default -> clamped * 0.55F + phase * 0.08F;
                        };
                        float f6 = pos.x + (this.random.nextFloat() - 0.5F) * 0.3F;
                        float f15 = pos.z + (this.random.nextFloat() - 0.5F) * 0.3F;
                        float length = Math.max(0.05F, (float)Math.sqrt((double)(f6 * f6 + f15 * f15)));
                        float f8 = (0.4F + this.random.nextFloat() * 0.9F) * power;
                        Vector3f vel = new Vector3f(f6 / length * f8, (0.3F + this.random.nextFloat() * 1.2F) * power, f15 / length * f8);
                        Vector3f axis = new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.5F);
                        if (axis.lengthSquared() < 1.0E-4F) {
                            axis.set(0.0F, 1.0F, 0.0F);
                        }

                        axis.normalize();
                        float f9 = Math.min(f1, length * 0.6F + f8 * 0.35F);
                        float f10 = Math.max(0.0F, 1.0F - f9 / f1) * height * 0.22F * this.random.nextFloat();
                        float size = f13 * (0.82F + this.random.nextFloat() * 0.12F);
                        float rest = Math.max(ground, -8.0F) + size * 0.5F + f10;
                        cubes.add(
                            new KillCubes.Cube(
                                pos,
                                vel,
                                axis,
                                (2.0F + this.random.nextFloat() * 6.0F) * (this.random.nextBoolean() ? 1.0F : -1.0F),
                                delay,
                                rest,
                                size,
                                clamped,
                                phase
                            )
                        );
                    }
                }
            }
        }
    }

    private float groundOffset(LivingEntity entity, Vec3d lerpedPos) {
        BlockHitResult hit = IMinecraft.mc
            .world
            .raycast(new RaycastContext(lerpedPos.add(0.0, 0.5, 0.0), lerpedPos.subtract(0.0, 8.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, entity));
        return hit.getType() == Type.MISS ? -8.0F : (float)(hit.getPos().y - lerpedPos.y);
    }

    private void spawnCoins(float height, List<KillCubes.Coin> coins) {
        float power = this.killEffect.power.getValue();
        int clamped = MathHelper.clamp(Math.round(10.0F * this.killEffect.density.getValue()), 4, 30);

        for (int j = 0; j < clamped; j++) {
            float f1 = this.random.nextFloat() * (float) (Math.PI * 2);
            float f2 = (0.8F + this.random.nextFloat() * 1.4F) * power;
            Vector3f pos = new Vector3f(0.0F, height * (0.35F + this.random.nextFloat() * 0.4F), 0.0F);
            Vector3f vel = new Vector3f(
                MathHelper.cos((double)f1) * f2, (3.2F + this.random.nextFloat() * 2.2F) * power, MathHelper.sin((double)f1) * f2
            );
            coins.add(
                new KillCubes.Coin(
                    pos, vel, (9.0F + this.random.nextFloat() * 8.0F) * (this.random.nextBoolean() ? 1.0F : -1.0F), this.random.nextFloat()
                )
            );
        }
    }

    private List<KillCubes.Piece> createPieces(LivingEntity entity) {
        float height = Math.max(0.5F, entity.getHeight());
        float halfWidth = Math.max(0.2F, entity.getWidth() * 0.5F);
        float pivotY = height * 0.417F;
        float f3 = height * 0.834F;
        float minX = halfWidth * 0.83F;
        float f5 = halfWidth * 0.55F;
        float maxZ = minX * 0.25F;
        float f7 = (f3 - pivotY) * 1.25F;
        float f8 = entity.isInSneakingPose() ? height * 0.12F : 0.0F;
        float speed = MathHelper.clamp(entity.limbAnimator.getSpeed(), 0.0F, 1.0F);
        float animationProgress = entity.limbAnimator.getAnimationProgress();
        float swing = MathHelper.sin((double)(animationProgress * 0.6662F)) * speed * 0.9F;
        float swing2 = MathHelper.sin((double)(animationProgress * 0.6662F)) * 1.4F * speed;
        ArrayList list = new ArrayList();
        list.add(new KillCubes.Piece(-minX, pivotY - f8, -f5, minX, f3 - f8, f5));
        list.add(new KillCubes.Piece(-minX, f3 - f8, -minX, minX, height - f8 * 0.4F, minX));
        list.add(new KillCubes.Piece(minX, f3 - f7 - f8, -maxZ, minX + maxZ * 2.0F, f3 + maxZ - f8, maxZ, f3 - f8, 0.0F, -swing));
        list.add(new KillCubes.Piece(-minX - maxZ * 2.0F, f3 - f7 - f8, -maxZ, -minX, f3 + maxZ - f8, maxZ, f3 - f8, 0.0F, swing));
        list.add(new KillCubes.Piece(0.0F, 0.0F, -f5 * 0.8F, minX, pivotY, f5 * 0.8F, pivotY, 0.0F, -swing2));
        list.add(new KillCubes.Piece(-minX, 0.0F, -f5 * 0.8F, 0.0F, pivotY, f5 * 0.8F, pivotY, 0.0F, swing2));
        return list;
    }

    private static boolean bounceCoin(KillCubes.Coin coin, float var1, float var2, Vector3f vector3f) {
        float f = Math.max(var1, -8.0F) + 0.03F;
        float y = coin.vel().y;
        float f2 = coin.pos().y - f;
        float f3 = (y + (float)Math.sqrt((double)(y * y + 19.6F * Math.max(0.0F, f2)))) / 9.8F;
        float f4 = 0.35F * Math.abs(y - 9.8F * f3);
        float f5 = 2.0F * f4 / 9.8F;
        float f6 = Math.min(var2, f3 + f5);
        float f7 = Math.min(f6, f3) + Math.max(0.0F, f6 - f3) * 0.35F;
        vector3f.set(coin.pos().x + coin.vel().x * f7, f, coin.pos().z + coin.vel().z * f7);
        if (f6 < f3) {
            vector3f.y = coin.pos().y + y * f6 - 4.9F * f6 * f6;
        } else if (f6 < f3 + f5) {
            float f8 = f6 - f3;
            vector3f.y = f + f4 * f8 - 4.9F * f8 * f8;
        }

        return var2 <= f3 + f5;
    }

    private void renderCoins(Matrix4f positionMatrix, Vec3d cameraPos, long now, float tickDelta) {
        boolean flag = false;

        for (KillCubes.Data_mg data : this.list) {
            if (!data.coins().isEmpty()) {
                flag = true;
                break;
            }
        }

        if (flag && IMinecraft.mc.player != null) {
            Vec3d vec = IMinecraft.mc.player.getLerpedPos(tickDelta).add(0.0, (double)IMinecraft.mc.player.getStandingEyeHeight() * 0.7, 0.0);
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_3);
            Vector3f vector3f = new Vector3f();

            for (KillCubes.Data_mg data : this.list) {
                if (!data.coins().isEmpty()) {
                    float f = (float)(now - data.born()) / 1000.0F;
                    float deltaX = (float)(data.origin().x - cameraPos.x);
                    float deltaY = (float)(data.origin().y - cameraPos.y);
                    float deltaZ = (float)(data.origin().z - cameraPos.z);
                    float deltaX2 = (float)(vec.x - data.origin().x);
                    float deltaY2 = (float)(vec.y - data.origin().y);
                    float deltaZ2 = (float)(vec.z - data.origin().z);

                    for (KillCubes.Coin coin : data.coins()) {
                        float f7 = 1.25F + coin.phase() * 0.35F;
                        float f8 = Math.min(f, f7);
                        boolean flag1 = bounceCoin(coin, data.ground(), f8, vector3f);
                        float f9 = 1.0F;
                        if (f > f7) {
                            float f10 = (f - f7) / 0.45F;
                            if (f10 >= 1.0F) {
                                continue;
                            }

                            float f11 = f10 * f10;
                            vector3f.set(
                                MathHelper.lerp(f11, vector3f.x, deltaX2),
                                MathHelper.lerp(f11, vector3f.y, deltaY2) + MathHelper.sin((double)(f10 * (float) Math.PI)) * 0.6F,
                                MathHelper.lerp(f11, vector3f.z, deltaZ2)
                            );
                            f9 = 1.0F - 0.6F * f11;
                            flag1 = true;
                        }

                        float f12 = flag1 ? coin.spin() * f : coin.spin() * f8 * 0.2F;
                        drawCoin(buffer, positionMatrix, deltaX + vector3f.x, deltaY + vector3f.y, deltaZ + vector3f.z, f12, !flag1, 0.1F * f9);
                    }
                }
            }

            consumers.draw();
        }
    }

    private void drawGhost(
        VertexConsumer buffer, Matrix4f positionMatrix, KillCubes.Data_mg data, float deltaX, float deltaY, float deltaZ, float var7, float power, long now, boolean glow
    ) {
        KillCubes.Ghost ghost = data.ghost();
        float f = 1.0F - (1.0F - var7) * (1.0F - var7);
        float f1 = f * 2.6F * power;
        float f2 = f * 0.35F * power;
        float f3 = MathHelper.sin((double)(var7 * 7.0F + (float)data.id())) * 0.08F * var7;
        float f4 = 1.0F + 0.18F * f;
        float f5 = 0.85F + 0.15F * MathHelper.sin((double)((float)now * 0.02F + (float)data.id() * 3.0F));
        float f6 = (float)Math.pow((double)(1.0F - var7), 1.2) * f5;
        if (!(f6 <= 0.01F)) {
            float f7 = deltaX + ghost.driftX() * f2 + f3;
            float f8 = deltaY + f1;
            float f9 = deltaZ + ghost.driftZ() * f2 - f3;
            float f10 = data.height() * 0.5F;
            Vector3f[] vector3fs = new Vector3f[8];
            float[] afloat = new float[8];

            for (KillCubes.Piece piece : ghost.pieces()) {
                for (int i = 0; i < 8; i++) {
                    Vector3f vector3f = piece.point((i & 1) == (i >> 1 & 1) ? 0.0F : 1.0F, i < 4 ? 0.0F : 1.0F, (i & 2) == 0 ? 0.0F : 1.0F);
                    float f11 = vector3f.x * ghost.sinYaw() + vector3f.z * ghost.sinFwd();
                    float f12 = vector3f.x * ghost.cosYaw() + vector3f.z * ghost.cosFwd();
                    afloat[i] = 1.0F - (1.0F - LightPipeline.smoothstep(vector3f.y / data.height() * 1.6F)) * LightPipeline.smoothstep(var7 * 5.0F);
                    vector3fs[i] = new Vector3f(f7 + f11 * f4, f8 + f10 + (vector3f.y - f10) * f4, f9 + f12 * f4);
                }

                int from = this.killEffect.particleColor(piece.maxY() / Math.max(0.01F, data.height()), data.id());
                int color = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(from, -1, 0.1F), Math.round(f6 * 34.0F));
                drawCubeFaces(buffer, positionMatrix, vector3fs, afloat, color);
                if (glow) {
                    int color2 = ColorUtil.reAlphaInt(from, Math.round(f6 * 14.0F));
                    float f13 = 1.12F;
                    Vector3f vector3f = new Vector3f();

                    for (Vector3f vector3f2 : vector3fs) {
                        vector3f.add(vector3f2);
                    }

                    vector3f.div(8.0F);

                    for (Vector3f vector3f2 : vector3fs) {
                        vector3f2.sub(vector3f).mul(f13).add(vector3f);
                    }

                    drawCubeFaces(buffer, positionMatrix, vector3fs, afloat, color2);
                }
            }
        }
    }

    private static void putGhostAuraVertex(
        VertexConsumer buffer, Matrix4f matrix, float deltaX, float deltaY, float deltaZ, float var5, int var6, int var7, float var8, float var9, int currentColor
    ) {
        float f = (float) (Math.PI * 2) * (float)var7 / 64.0F;
        float f1 = var5 * FLOAT_VALUES[var6];
        float f2 = 0.68F + 0.32F * MathHelper.sin((double)(f * 3.0F + var8 - FLOAT_VALUES[var6] * 2.6F));
        float f3 = MathHelper.cos((double)f) * f1;
        float f4 = MathHelper.sin((double)f) * f1;
        int color = ColorUtil.interpolateColor(-1, currentColor, Math.min(1.0F, (float)var6 * 0.45F));
        buffer.vertex(matrix, deltaX + f3, deltaY + f4 * MathHelper.sin(0.38F), deltaZ + f4 * MathHelper.cos(0.38F))
            .color(ColorUtil.reAlphaInt(color, LightPipeline.toByte(FLOAT_VALUES_2[var6] * f2 * var9 * 0.8F)));
    }

    private static void drawCoin(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, boolean var6, float var7) {
        byte b0 = 10;
        float f = var7 * 0.22F;
        float cos = MathHelper.cos((double)var5);
        float sin = MathHelper.sin((double)var5);
        Vector3f vector3f = var6 ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(cos, 0.0F, sin);
        Vector3f vector3f2 = var6 ? new Vector3f(cos, 0.0F, sin) : new Vector3f(-sin, 0.0F, cos);
        Vector3f vector3f3 = var6 ? new Vector3f(-sin, 0.0F, cos) : new Vector3f(0.0F, 1.0F, 0.0F);
        float f3 = var6 ? var3 + f : var3;
        float f4 = 0.6F + 0.4F * Math.abs(vector3f.x * 0.4F + vector3f.y * 0.8F + vector3f.z * 0.45F);
        int i = scaleColor(-14278, f4);
        int j = scaleColor(-4620522, 0.85F);

        for (int k = 0; k < 10; k++) {
            float f5 = (float) (Math.PI * 2) * (float)k / 10.0F;
            float f6 = (float) (Math.PI * 2) * (float)(k + 1) / 10.0F;
            float f7 = MathHelper.cos((double)f5) * var7;
            float f8 = MathHelper.sin((double)f5) * var7;
            float f9 = MathHelper.cos((double)f6) * var7;
            float f10 = MathHelper.sin((double)f6) * var7;

            for (int b1 = -1; b1 <= 1; b1 += 2) {
                float f11 = vector3f.x * f * (float)b1;
                float f12 = vector3f.y * f * (float)b1;
                float f13 = vector3f.z * f * (float)b1;
                buffer.vertex(positionMatrix, var2 + f11, f3 + f12, var4 + f13).color(i);
                buffer.vertex(
                        positionMatrix, var2 + f11 + vector3f2.x * f7 + vector3f3.x * f8, f3 + f12 + vector3f3.y * f8, var4 + f13 + vector3f2.z * f7 + vector3f3.z * f8
                    )
                    .color(i);
                buffer.vertex(
                        positionMatrix,
                        var2 + f11 + vector3f2.x * f9 + vector3f3.x * f10,
                        f3 + f12 + vector3f3.y * f10,
                        var4 + f13 + vector3f2.z * f9 + vector3f3.z * f10
                    )
                    .color(i);
                buffer.vertex(positionMatrix, var2 + f11, f3 + f12, var4 + f13).color(i);
            }

            float f14 = vector3f.x * f;
            float f15 = vector3f.y * f;
            float f16 = vector3f.z * f;
            buffer.vertex(
                    positionMatrix, var2 + f14 + vector3f2.x * f7 + vector3f3.x * f8, f3 + f15 + vector3f3.y * f8, var4 + f16 + vector3f2.z * f7 + vector3f3.z * f8
                )
                .color(j);
            buffer.vertex(
                    positionMatrix, var2 - f14 + vector3f2.x * f7 + vector3f3.x * f8, f3 - f15 + vector3f3.y * f8, var4 - f16 + vector3f2.z * f7 + vector3f3.z * f8
                )
                .color(j);
            buffer.vertex(
                    positionMatrix, var2 - f14 + vector3f2.x * f9 + vector3f3.x * f10, f3 - f15 + vector3f3.y * f10, var4 - f16 + vector3f2.z * f9 + vector3f3.z * f10
                )
                .color(j);
            buffer.vertex(
                    positionMatrix, var2 + f14 + vector3f2.x * f9 + vector3f3.x * f10, f3 + f15 + vector3f3.y * f10, var4 + f16 + vector3f2.z * f9 + vector3f3.z * f10
                )
                .color(j);
        }
    }

    private static int scaleColor(int var0, float var1) {
        int i = Math.min(255, Math.round((float)(var0 >> 16 & 0xFF) * var1));
        int j = Math.min(255, Math.round((float)(var0 >> 8 & 0xFF) * var1));
        int k = Math.min(255, Math.round((float)(var0 & 0xFF) * var1));
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static float landingTime(KillCubes.Cube cube) {
        float f = cube.pos().y - cube.rest();
        if (f <= 0.0F) {
            return 0.0F;
        } else {
            float y = cube.vel().y;
            return (y + (float)Math.sqrt((double)(y * y + 19.6F * f))) / 9.8F;
        }
    }

    private static void drawCubeFaces(VertexConsumer buffer, Matrix4f positionMatrix, Vector3f[] vector3fs, float[] var3, int color) {
        int i = color >>> 24;

        for (int[] aint : INT_VALUES) {
            for (int j : aint) {
                Vector3f vector3f = vector3fs[j];
                buffer.vertex(positionMatrix, vector3f.x, vector3f.y, vector3f.z).color(ColorUtil.reAlphaInt(color, Math.round((float)i * var3[j])));
            }
        }
    }

    private void renderGhostSpiral(Immediate consumers, Matrix4f positionMatrix, Vec3d cameraPos, KillCubes.Data_mg data, float var5, boolean throughWalls) {
        float f = 1.0F - (1.0F - var5) * (1.0F - var5);
        float f1 = LightPipeline.smoothstep(var5 * 8.0F) * (float)Math.pow((double)(1.0F - var5), 1.1);
        float power = this.killEffect.power.getValue();
        float f3 = Math.max(0.3F, data.height() * 0.28F);
        float f4 = (float)(data.origin().y - cameraPos.y) + f * 2.6F * power - data.height() * 0.45F * f;

        for (int i = 0; i < 4; i++) {
            this.lightPipeline.begin(26);

            for (int j = 0; j < 26; j++) {
                float f5 = (float)j / 25.0F;
                float f6 = f5 * 4.4F + var5 * 8.0F + (float)i * (float) (Math.PI * 2) / 4.0F;
                float f7 = f3 * (1.5F - 0.7F * f5) * (0.6F + 0.4F * MathHelper.sin((double)(f5 * (float) Math.PI)));
                this.lightPipeline
                    .add(
                        (float)(data.origin().x - cameraPos.x) + MathHelper.cos((double)f6) * f7,
                        f4 + f5 * data.height() * 1.1F,
                        (float)(data.origin().z - cameraPos.z) + MathHelper.sin((double)f6) * f7,
                        0.018F * (0.3F + f5),
                        MathHelper.sin((double)(f5 * (float) Math.PI)) * f1
                    );
            }

            this.lightPipeline.drawLight(consumers, positionMatrix, this.killEffect.particleColor((float)i / 4.0F, data.id()), 1.0F, throughWalls);
        }
    }

    private static void drawDisc(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        float var2,
        float var3,
        float var4,
        double var5,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        int var12,
        int var13
    ) {
        float f = 0.0F;
        float f1 = 0.0F;
        float f2 = 0.0F;

        for (int i = 0; i <= var13; i++) {
            double d0 = (Math.PI * 2) * (double)i / (double)var13;
            float f3 = (float)(Math.cos(d0) * var5);
            float f4 = (float)(Math.sin(d0) * var5);
            float f5 = var2 + var7 * f3 + var9 * f4;
            float f6 = var3 + var10 * f4;
            float f7 = var4 + var8 * f3 + var11 * f4;
            if (i > 0) {
                buffer.vertex(positionMatrix, var2, var3, var4).color(var12);
                buffer.vertex(positionMatrix, f, f1, f2).color(var12);
                buffer.vertex(positionMatrix, f5, f6, f7).color(var12);
                buffer.vertex(positionMatrix, var2, var3, var4).color(var12);
            }

            f = f5;
            f1 = f6;
            f2 = f7;
        }
    }

    private static void updateDotOffset(String text, KillCubes.Dot dot, float var2, float var3, float var4, float power, Vector3f vector3f) {
        Vector3f vector3f2 = dot.pos();
        Vector3f vector3f3 = dot.vel();
        if (text.equals("Black Hole")) {
            float length = MathHelper.sqrt(vector3f2.x * vector3f2.x + vector3f2.z * vector3f2.z);
            float f8 = MathHelper.sin((double)(var4 * (float) Math.PI)) * (0.6F + dot.phase() * 0.7F) * power;
            float f2 = length * (1.0F - var4) + f8;
            float f3 = (float)MathHelper.atan2((double)vector3f2.z, (double)vector3f2.x) + var4 * var4 * 8.0F;
            float f4 = MathHelper.cos((double)f3) * f2;
            float f5 = MathHelper.sin((double)f3) * f2;
            float f6 = LightPipeline.smoothstep(var4 * 1.5F);
            vector3f.set(f4, MathHelper.lerp(f6, vector3f2.y, riseHeight(var2) + f5 * MathHelper.sin(0.38F)), f5);
        } else {
            float f = MathHelper.sin((double)(var3 * 3.0F + dot.phase() * (float) (Math.PI * 2))) * var4 * 0.18F;
            float f1 = var3 * var3 * (0.35F + dot.phase() * 0.45F) * power;
            vector3f.set(
                vector3f2.x + vector3f3.x * var3 * 0.2F * power + f + f1 * 0.8F,
                vector3f2.y + var3 * (0.35F + dot.phase() * 0.6F) * power,
                vector3f2.z + vector3f3.z * var3 * 0.2F * power - f + f1 * 0.6F
            );
        }
    }

    private static void putCubeCorners(
        VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, Quaternionf quaternionf, Vector3f[] vector3fs, int var8, float var9
    ) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) == (i >> 1 & 1) ? -var5 : var5;
            float f1 = i < 4 ? -var5 : var5;
            float f2 = (i & 2) == 0 ? -var5 : var5;
            quaternionf.transform(vector3fs[i].set(f, f1, f2)).add(var2, var3, var4);
        }

        int i1 = Math.round(var9 * 255.0F);

        for (int j1 = 0; j1 < 6; j1++) {
            float f3 = FLOAT_VALUES_3[j1];
            int k1 = Math.round((float)(var8 >> 16 & 0xFF) * f3);
            int j = Math.round((float)(var8 >> 8 & 0xFF) * f3);
            int k = Math.round((float)(var8 & 0xFF) * f3);

            for (int l : INT_VALUES[j1]) {
                Vector3f vector3f = vector3fs[l];
                buffer.vertex(positionMatrix, vector3f.x, vector3f.y, vector3f.z).color(k1, j, k, i1);
            }
        }
    }

    private static float riseHeight(float var0) {
        return Math.max(0.6F, var0 * 0.6F);
    }

    private void drawRing(float deltaX, float deltaY, float deltaZ, Vector3f vector3f, Vector3f vector3f2, float var6, float var7, float var8) {
        this.lightPipeline.begin(65);

        for (int i = 0; i <= 64; i++) {
            float f = (float) (Math.PI * 2) * (float)i / 64.0F;
            float f1 = MathHelper.cos((double)f) * var6;
            float f2 = MathHelper.sin((double)f) * var6;
            this.lightPipeline.add(deltaX + vector3f.x * f1 + vector3f2.x * f2, deltaY + vector3f.y * f1 + vector3f2.y * f2, deltaZ + vector3f.z * f1 + vector3f2.z * f2, var7, var8);
        }
    }

    private static RenderLayer createRenderLayer(String text, DepthTestFunction noDepthTest) {
        RenderPipeline renderPipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(noDepthTest)
                .withDepthWrite(false)
                .withBlend(BLEND_FUNCTION)
                .build()
        );
        return RenderLayer.of(text, RenderSetup.builder(renderPipeline).translucent().expectedBufferSize(1048576).build());
    }

    public void spawn(LivingEntity entity, float tickDelta) {
        this.captureEntity(entity);
        Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
        float height = Math.max(0.3F, entity.getHeight());
        Vector3f vector3f = new Vector3f(0.0F, height * 0.5F, 0.0F);
        float f1 = 50.0F * this.killEffect.density.getValue();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.lastBodyYaw, entity.bodyYaw);
        float f3 = (float)Math.toRadians((double)(-bodyYaw + 90.0F));
        float sin = MathHelper.sin((double)f3);
        float cos = MathHelper.cos((double)f3);
        float sin2 = MathHelper.sin((double)(f3 + (float) (Math.PI / 2)));
        float cos2 = MathHelper.cos((double)(f3 + (float) (Math.PI / 2)));
        ArrayList dots = new ArrayList();
        ArrayList cubes = new ArrayList();
        ArrayList coins = new ArrayList();
        KillCubes.Ghost ghost = null;
        float ground = this.groundOffset(entity, lerpedPos);
        boolean isEmpty = true;
        String effect = this.killEffect.effect.getValue();
        if (effect.equals("Collapse")) {
            this.createCubes(entity, height, ground, sin, cos, sin2, cos2, cubes);
            isEmpty = cubes.isEmpty();
        } else if (effect.equals("Coins")) {
            this.spawnCoins(height, coins);
            isEmpty = false;
        } else if (effect.equals("Soul")) {
            float f9 = this.random.nextFloat() * (float) (Math.PI * 2);
            ghost = new KillCubes.Ghost(this.createPieces(entity), sin, cos, sin2, cos2, MathHelper.cos((double)f9), MathHelper.sin((double)f9));
            isEmpty = false;
        }

        for (KillCubes.Piece piece : isEmpty ? this.createPieces(entity) : List.<KillCubes.Piece>of()) {
            float f10 = Math.abs(piece.maxX() - piece.minX());
            float f11 = Math.abs(piece.maxY() - piece.minY());
            float f12 = Math.abs(piece.maxZ() - piece.minZ());
            float f13 = f10 * f11 + f11 * f12 + f10 * f12;
            int i = Math.max(3, Math.round(2.0F * f13 * f1));

            for (int j = 0; j < i; j++) {
                float f14 = this.random.nextFloat();
                float f15 = this.random.nextFloat();
                float f16 = this.random.nextFloat() * f13;
                boolean flag1 = this.random.nextBoolean();
                Vector3f pos;
                if (f16 < f10 * f11) {
                    pos = piece.point(f14, f15, flag1 ? 1.0F : 0.0F);
                } else if (f16 < f10 * f11 + f11 * f12) {
                    pos = piece.point(flag1 ? 1.0F : 0.0F, f14, f15);
                } else {
                    pos = piece.point(f14, flag1 ? 1.0F : 0.0F, f15);
                }

                float y = pos.y;
                pos.set(pos.x * sin + pos.z * sin2, y, pos.x * cos + pos.z * cos2);
                Vector3f vel = new Vector3f(pos).sub(vector3f);
                if (vel.lengthSquared() < 1.0E-4F) {
                    vel.set(this.random.nextFloat() - 0.5F, 0.2F, this.random.nextFloat() - 0.5F);
                }

                vel.normalize()
                    .add((this.random.nextFloat() - 0.5F) * 0.6F, (this.random.nextFloat() - 0.5F) * 0.6F, (this.random.nextFloat() - 0.5F) * 0.6F);
                dots.add(
                    new KillCubes.Dot(
                        pos, vel, MathHelper.clamp(y / height, 0.0F, 1.0F), this.random.nextFloat(), 0.7F + this.random.nextFloat() * 0.6F
                    )
                );
            }
        }

        this.list
            .add(new KillCubes.Data_mg(effect, dots, cubes, coins, ghost, lerpedPos, height, System.currentTimeMillis(), entity.getId(), ground));
        int k = 0;

        for (KillCubes.Data_mg data : this.list) {
            k += data.size();
        }

        while ((k > 9000 || this.list.size() > 24) && this.list.size() > 1) {
            k -= this.list.removeFirst().size();
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Coin(Vector3f pos, Vector3f vel, float spin, float phase) {
    }

    @Environment(EnvType.CLIENT)
    private static record Cube(Vector3f pos, Vector3f vel, Vector3f axis, float spin, float delay, float rest, float size, float heightFrac, float phase) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mg(
        String style,
        List<KillCubes.Dot> dots,
        List<KillCubes.Cube> cubes,
        List<KillCubes.Coin> coins,
        KillCubes.Ghost ghost,
        Vec3d origin,
        float height,
        long born,
        int id,
        float ground
    ) {
        public int size() {
            return this.dots.size() + this.cubes.size() + this.coins.size() + (this.ghost == null ? 0 : this.ghost.pieces().size());
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Dot(Vector3f pos, Vector3f vel, float heightFrac, float phase, float size) {
    }

    @Environment(EnvType.CLIENT)
    private static record Ghost(List<KillCubes.Piece> pieces, float sinYaw, float cosYaw, float sinFwd, float cosFwd, float driftX, float driftZ) {
    }

    @Environment(EnvType.CLIENT)
    private static record Piece(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float pivotY, float pivotZ, float swing) {
        public Piece(float var1, float var2, float var3, float var4, float var5, float var6) {
            this(var1, var2, var3, var4, var5, var6, 0.0F, 0.0F, 0.0F);
        }

        public Vector3f point(float var1, float var2, float var3) {
            float x = MathHelper.lerp(var1, this.minX, this.maxX);
            float y = MathHelper.lerp(var2, this.minY, this.maxY);
            float z = MathHelper.lerp(var3, this.minZ, this.maxZ);
            float f3 = y - this.pivotY;
            float f4 = z - this.pivotZ;
            float cos = MathHelper.cos((double)this.swing);
            float sin = MathHelper.sin((double)this.swing);
            return new Vector3f(x, this.pivotY + f3 * cos - f4 * sin, this.pivotZ + f3 * sin + f4 * cos);
        }
    }
}
