package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class KillCam implements IMinecraft {
    private static final float FLOAT_VALUE = 0.55F;
    private static final float FLOAT_VALUE_2 = 0.64F;
    private static final float FLOAT_VALUE_3 = 0.032F;
    private static final int INT_VALUE = 5;
    private static final float FLOAT_VALUE_4 = 0.8F;
    private static final float FLOAT_VALUE_5 = 0.65599996F;
    private static final float FLOAT_VALUE_6 = 0.92F;
    private static final float FLOAT_VALUE_7 = 1.07F;
    private static final float FLOAT_VALUE_8 = 2.4F;
    private static final float FLOAT_VALUE_9 = 0.62F;
    private static final float FLOAT_VALUE_10 = 0.84F;
    private static final float FLOAT_VALUE_11 = 0.3F;
    private static final float FLOAT_VALUE_12 = 0.22F;
    private static final float FLOAT_VALUE_13 = 1.15F;
    private static final float FLOAT_VALUE_14 = 0.7F;
    private static final float FLOAT_VALUE_15 = 0.05F;
    private static final float FLOAT_VALUE_16 = 0.73333323F;
    private static final float FLOAT_VALUE_17 = 2.9133332F;
    private static final float FLOAT_VALUE_18 = 0.3F;
    private static final float FLOAT_VALUE_19 = 0.45F;
    private static final float FLOAT_VALUE_20 = 3.2F;
    private static final float FLOAT_VALUE_21 = 0.5F;
    private static final float FLOAT_VALUE_22 = 1.4F;
    private static final float FLOAT_VALUE_23 = 0.06F;
    private static final float FLOAT_VALUE_24 = 0.006F;
    private static final float FLOAT_VALUE_25 = 0.035F;
    private static final int INT_VALUE_2 = 4;
    private static final long LONG_VALUE = 6500L;
    private static final long LONG_VALUE_2 = 1200L;
    private static final double DOUBLE_VALUE = 0.07;
    private static final float FLOAT_VALUE_26 = 20.0F;
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, -22.7F, 0.2F);
    private static final Vector3f VECTOR3F_2 = new Vector3f(0.0F, -2.7F, 0.4F);
    private static final BufferAllocator BUFFER_ALLOCATOR = new BufferAllocator(131072);
    private static final BufferAllocator BUFFER_ALLOCATOR_2 = new BufferAllocator(65536);
    private static final BufferAllocator BUFFER_ALLOCATOR_3 = new BufferAllocator(32768);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/kill_effect_assassin_solid"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "kill_effect_assassin_solid", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(65536).build()
    );
    private static final float[] FLOAT_VALUES = new float[]{
        0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F
    };
    private static final float[] FLOAT_VALUES_2 = new float[]{
        -2.5F, 22.0F, -20.0F, -18.0F, 15.0F, 45.0F, 0.0F, -25.0F, -80.0F, 25.0F, 10.0F, 38.0F, 0.0F, -6.0F, -42.0F, 0.0F, 6.0F
    };
    private static final float[] FLOAT_VALUES_3 = new float[]{
        -3.5F, 30.0F, -35.0F, -22.0F, 25.0F, 70.0F, -10.0F, -35.0F, -90.0F, 35.0F, 15.0F, 45.0F, 0.0F, -8.0F, -55.0F, 0.0F, 8.0F
    };
    private static final float[] FLOAT_VALUES_4 = new float[]{
        0.0F, 42.0F, 25.0F, -30.0F, -15.0F, -100.0F, 15.0F, -15.0F, 55.0F, 0.0F, 15.0F, 55.0F, 0.0F, -5.0F, -70.0F, 0.0F, 5.0F
    };
    private static final float[] FLOAT_VALUES_5 = new float[]{
        0.0F, 30.0F, 40.0F, -20.0F, -25.0F, -165.0F, 30.0F, -25.0F, 65.0F, 0.0F, 20.0F, 10.0F, 0.0F, -10.0F, -55.0F, 0.0F, 10.0F
    };
    private static final float[] FLOAT_VALUES_6 = new float[]{
        -3.0F, 28.0F, 30.0F, -10.0F, -35.0F, -25.0F, 0.0F, -80.0F, -35.0F, 0.0F, 20.0F, 25.0F, 0.0F, -14.0F, -40.0F, 0.0F, 14.0F
    };
    private static final float[] FLOAT_VALUES_7 = new float[]{
        -0.5F, 6.0F, 10.0F, 0.0F, -50.0F, 10.0F, 0.0F, -25.0F, -5.0F, 0.0F, 8.0F, 4.0F, 0.0F, -3.0F, -6.0F, 0.0F, 3.0F
    };
    private static final float[] FLOAT_VALUES_8 = new float[]{
        0.0F, -18.0F, 0.0F, -25.0F, 0.0F, -40.0F, 0.0F, -70.0F, -30.0F, 0.0F, 75.0F, 10.0F, 0.0F, -10.0F, -15.0F, 0.0F, 12.0F
    };
    private final KillEffect killEffect;
    private final Vec3d entityPos;
    private final Vec3d vec3d2;
    private final Vec3d vec3d3;
    private final double doubleValue;
    private final float angle2;
    private final int id;
    private final SkinnedFigure.Data_kr dataKr;
    private final SkinnedFigure.Data_kr dataKr2;
    private final boolean cinematicCamera;
    private final long lastTime;
    private final List<KillCam.Inner_ot> list = new ArrayList<>();
    private final List<KillCam.Data_rp> list2 = new ArrayList<>();
    private final List<KillCam.Data_qk> list3 = new ArrayList<>();
    private final boolean assassinBlood;
    private final double doubleValue2;
    private final double doubleValue3;
    private Vec3d vec3d4 = new Vec3d(0.0, 2.499999976158142, 0.0);
    private float story2 = 0.55F;
    private int intValue2;
    private float yaw;
    private float pitch;
    private long lastTime2;
    private boolean flag3;
    private boolean flag4;
    private boolean holdsCamera;
    private Perspective perspective;
    private boolean hudHidden;
    private double distance;

    public KillCam(KillEffect killEffect, LivingEntity player, boolean cinematicCamera, boolean assassinBlood) {
        this.killEffect = killEffect;
        this.assassinBlood = assassinBlood;
        this.entityPos = player.getEntityPos();
        Vec3d vec = this.entityPos.subtract(mc.player.getEntityPos());
        Vec3d vec2 = new Vec3d(vec.x, 0.0, vec.z);
        this.vec3d2 = vec2.lengthSquared() > 1.0E-4 ? vec2.normalize() : Vec3d.fromPolar(0.0F, mc.player.getYaw());
        this.angle2 = (float)Math.toDegrees(Math.atan2(this.vec3d2.x, this.vec3d2.z));
        this.id = player.getId();
        this.dataKr = SkinnedFigure.Data_kr.of(player, true);
        this.dataKr2 = SkinnedFigure.Data_kr.of(mc.player, false);
        this.cinematicCamera = cinematicCamera;
        this.lastTime = System.currentTimeMillis();
        Vec3d vec3 = new Vec3d(-this.vec3d2.z, 0.0, this.vec3d2.x);
        double d0 = this.cameraClearance(vec3);
        double d1 = this.cameraClearance(vec3.negate());
        this.vec3d3 = d0 >= d1 ? vec3 : vec3.negate();
        this.doubleValue = MathHelper.clamp(Math.max(d0, d1) - 0.3, 2.5, 5.0);
        this.doubleValue2 = this.groundHeight(this.vec3d2.multiply(-3.2F));
        this.doubleValue3 = this.groundHeight(this.vec3d2.multiply(3.45F));
        if (cinematicCamera) {
            this.captureCamera();
        }
    }

    public void close() {
        this.releaseCamera();
    }

    public void tick() {
        float elapsedSeconds = this.elapsedSeconds();
        float f1 = storyTime(elapsedSeconds);
        float f2 = elapsedSeconds >= 0.62F && elapsedSeconds < 1.3533332F ? 0.3F : 1.0F;
        if (!this.flag3 && f1 >= 0.55F) {
            this.flag3 = true;
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.0F, 0.75F);
            this.playSound(SoundEvents.ENTITY_BREEZE_WHIRL, 0.7F, 1.6F);
        }

        if (this.lastTime2 == 0L && f1 >= 0.65599996F) {
            this.shatterVictim();
        }

        while (this.intValue2 < 5 && f1 >= stabTime(this.intValue2)) {
            this.spawnBlood(this.intValue2++);
        }

        if (!this.flag4 && f1 >= 1.02F) {
            this.flag4 = true;
            this.playSound(SoundEvents.ITEM_MACE_SMASH_GROUND, 0.35F, 1.5F);
        }

        int bloodTint = this.killEffect.bloodTint();
        Vec3d zero = Vec3d.ZERO;

        for (KillCam.Inner_ot inner : this.list) {
            this.simulatePiece(inner, f2, bloodTint);
            zero = zero.add(inner.pos);
        }

        if (!this.list.isEmpty()) {
            this.vec3d4 = zero.multiply(1.0 / (double)this.list.size()).add(0.0, 0.3, 0.0);
        }

        if (elapsedSeconds >= 2.9133332F) {
            this.releaseCamera();
        }
    }

    public void render(RenderEvent renderEvent, int color) {
        float story = storyTime(this.elapsedSeconds());
        float tickDelta = renderEvent.getTickDelta();
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        int lightmapCoordinates = WorldRenderer.getLightmapCoordinates(mc.world, BlockPos.ofFloored(this.entityPos.add(0.0, 1.0, 0.0)));
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        matrixStack.push();
        matrixStack.translate(
            this.entityPos.x - cameraPos.x, this.entityPos.y - cameraPos.y, this.entityPos.z - cameraPos.z
        );
        Immediate consumers = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
        Immediate consumers2 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_2);
        Immediate consumers3 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_3);
        VertexConsumer buffer = consumers2.getBuffer(RENDER_LAYER);
        VertexConsumer buffer2 = consumers3.getBuffer(KillEffect.FX_LAYER);
        if (this.list.isEmpty()) {
            this.renderFigure(matrixStack, consumers, buffer, this.dataKr, this.victimPosition(story), this.victimAngle(story), this.assassinPose(story), -1, lightmapCoordinates, false, 0.0F);
        } else {
            this.renderShatteredPieces(matrixStack, consumers, buffer, tickDelta, lightmapCoordinates);
        }

        if (story < 2.4F) {
            this.renderAssassin(matrixStack, consumers, buffer, buffer2, story, color, lightmapCoordinates);
        }

        this.recordSlashTrail(story);
        this.renderSlashTrail(buffer2, matrixStack.peek().getPositionMatrix(), story, color);
        this.renderSlashFlashes(buffer2, matrixStack.peek().getPositionMatrix(), story, color);
        consumers.draw();
        consumers2.draw();
        consumers3.draw();
        matrixStack.pop();
    }

    public boolean hides(Entity entity) {
        return entity.getId() == this.id;
    }

    private float elapsedSeconds() {
        return (float)(System.currentTimeMillis() - this.lastTime) / 1000.0F;
    }

    private static void drawSlashQuad(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d center, Vec3d vec, Vec3d vec2, int var5, int var6, int var7, int var8) {
        Vec3d vec3 = center.subtract(vec);
        Vec3d vec4 = center.add(vec);
        buffer.vertex(
                positionMatrix, (float)(vec3.x - vec2.x), (float)(vec3.y - vec2.y), (float)(vec3.z - vec2.z)
            )
            .color(var5, var6, var7, 0);
        buffer.vertex(
                positionMatrix, (float)(center.x - vec2.x), (float)(center.y - vec2.y), (float)(center.z - vec2.z)
            )
            .color(var5, var6, var7, var8);
        buffer.vertex(
                positionMatrix, (float)(center.x + vec2.x), (float)(center.y + vec2.y), (float)(center.z + vec2.z)
            )
            .color(var5, var6, var7, var8);
        buffer.vertex(
                positionMatrix, (float)(vec3.x + vec2.x), (float)(vec3.y + vec2.y), (float)(vec3.z + vec2.z)
            )
            .color(var5, var6, var7, 0);
        buffer.vertex(
                positionMatrix, (float)(center.x - vec2.x), (float)(center.y - vec2.y), (float)(center.z - vec2.z)
            )
            .color(var5, var6, var7, var8);
        buffer.vertex(
                positionMatrix, (float)(vec4.x - vec2.x), (float)(vec4.y - vec2.y), (float)(vec4.z - vec2.z)
            )
            .color(var5, var6, var7, 0);
        buffer.vertex(
                positionMatrix, (float)(vec4.x + vec2.x), (float)(vec4.y + vec2.y), (float)(vec4.z + vec2.z)
            )
            .color(var5, var6, var7, 0);
        buffer.vertex(
                positionMatrix, (float)(center.x + vec2.x), (float)(center.y + vec2.y), (float)(center.z + vec2.z)
            )
            .color(var5, var6, var7, var8);
    }

    private double cameraClearance(Vec3d vec) {
        Vec3d vec2 = this.entityPos.add(0.0, 1.6, 0.0);
        Vec3d vec3 = vec2.add(vec.multiply(5.3));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(vec2, vec3, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
        return hit.getType() == Type.BLOCK ? hit.getPos().distanceTo(vec2) : 5.3;
    }

    private void spawnBlood(int var1) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Vec3d vec = this.victimPosition(0.65599996F).add(0.0, 1.1, 0.0);
        boolean flagx = var1 % 2 == 0;
        Vec3d zero = Vec3d.ZERO;
        int i = 0;

        for (KillCam.Inner_ot inner : this.list) {
            if (inner.releaseCut == var1) {
                Vec3d vec2 = inner.pos.subtract(vec);
                vec2 = vec2.lengthSquared() > 1.0E-4 ? vec2.normalize() : Vec3d.ZERO;
                inner.velocity = this.vec3d2
                    .multiply(0.05 + threadLocalRandom.nextDouble() * 0.05)
                    .add(vec2.multiply(0.07))
                    .add(
                        (threadLocalRandom.nextDouble() - 0.5) * 0.05,
                        (flagx ? 0.09 : 0.01) + threadLocalRandom.nextDouble() * 0.05,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.05
                    );
                inner.axis.set(threadLocalRandom.nextFloat() - 0.5F, threadLocalRandom.nextFloat() - 0.5F, threadLocalRandom.nextFloat() - 0.5F);
                if (inner.axis.lengthSquared() < 1.0E-4F) {
                    inner.axis.set(1.0F, 0.0F, 0.0F);
                }

                inner.axis.normalize();
                inner.spin = 0.15F + threadLocalRandom.nextFloat() * 0.3F;
                inner.pinned = false;
                zero = zero.add(inner.pos);
                i++;
            }
        }

        Vec3d center = i > 0 ? zero.multiply(1.0 / (double)i) : vec;
        this.list3.add(new KillCam.Data_qk(stabTime(var1), center, (flagx ? 1.0F : -1.0F) * (0.5F + threadLocalRandom.nextFloat() * 0.5F)));
        if (this.assassinBlood) {
            int bloodTint = this.killEffect.bloodTint();
            Vec3d vec2 = this.entityPos.add(center);
            this.killEffect.burstBlood(vec2, 0.35F, 0.4F, 35, 0.9F, 1.1F, bloodTint);
            Vec3d vec3 = new Vec3d(-this.vec3d2.z, 0.0, this.vec3d2.x);

            for (int j = 0; j < 22; j++) {
                Vec3d vel = this.vec3d2
                    .multiply(0.18 + threadLocalRandom.nextDouble() * 0.25)
                    .add(vec3.multiply((threadLocalRandom.nextDouble() - 0.5) * 0.25))
                    .add(0.0, (flagx ? 0.08 : -0.02) + threadLocalRandom.nextDouble() * 0.12, 0.0);
                this.killEffect
                    .addBloodDrop(
                        vec2.add(
                            (threadLocalRandom.nextDouble() - 0.5) * 0.25,
                            (threadLocalRandom.nextDouble() - 0.5) * 0.25,
                            (threadLocalRandom.nextDouble() - 0.5) * 0.25
                        ),
                        vel,
                        (float)(0.03 + Math.pow(threadLocalRandom.nextDouble(), 2.0) * 0.06),
                        bloodTint
                    );
            }
        }

        this.playSound(flagx ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.9F, 1.1F + (float)var1 * 0.08F);
        if (this.assassinBlood) {
            this.playSound(SoundEvents.BLOCK_HONEY_BLOCK_BREAK, 0.8F, 0.6F + (float)var1 * 0.05F);
        }
    }

    private Vec3d clipCamera(Vec3d pos) {
        if (this.perspective != null && !this.perspective.isFirstPerson()) {
            Vec3d vec = Vec3d.fromPolar(this.pitch, this.yaw);
            Vec3d vec2 = this.perspective == Perspective.THIRD_PERSON_FRONT ? vec : vec.negate();
            Vec3d vec3 = pos.add(vec2.multiply(this.distance));
            BlockHitResult hit = mc.world.raycast(new RaycastContext(pos, vec3, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
            return hit.getType() == Type.BLOCK ? hit.getPos().subtract(vec2.multiply(0.1)) : vec3;
        } else {
            return pos;
        }
    }

    private double groundHeight(Vec3d vec) {
        Vec3d vec2 = this.entityPos.add(vec).add(0.0, 2.0, 0.0);
        BlockHitResult hit = mc.world
            .raycast(new RaycastContext(vec2, vec2.add(0.0, -6.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        return hit.getType() == Type.BLOCK ? hit.getPos().y - this.entityPos.y : 0.0;
    }

    private void renderFigure(
        MatrixStack matrixStack,
        Immediate consumers,
        VertexConsumer buffer,
        SkinnedFigure.Data_kr data,
        Vec3d vec,
        float angle,
        float[] var7,
        int var8,
        int lightmapCoordinates,
        boolean var10,
        float var11
    ) {
        for (SkinnedFigure.Limb rightArm : SkinnedFigure.Limb.values()) {
            matrixStack.push();
            this.applyFigureTransform(matrixStack, vec, angle);
            SkinnedFigure.applyLimbTransform(matrixStack, var7, rightArm, data.slim());
            SkinnedFigure.drawFragment(matrixStack, consumers, data, rightArm, 0.0F, 1.0F, lightmapCoordinates, var8);
            if (rightArm == SkinnedFigure.Limb.RIGHT_ARM) {
                if (var10) {
                    applySwordTransform(matrixStack);
                    drawSword(buffer, matrixStack.peek().getPositionMatrix(), var8 >>> 24, var11);
                } else {
                    SkinnedFigure.drawHeldItem(matrixStack, consumers, data.mainHand(), (float)(-rightArm.height) * 0.5F, lightmapCoordinates, var8);
                }
            } else if (rightArm == SkinnedFigure.Limb.LEFT_ARM) {
                SkinnedFigure.drawHeldItem(matrixStack, consumers, data.offHand(), (float)(-rightArm.height) * 0.5F, lightmapCoordinates, var8);
            }

            matrixStack.pop();
        }
    }

    private void renderShatteredPieces(MatrixStack matrixStack, Immediate consumers, VertexConsumer buffer, float tickDelta, int lightmapCoordinates) {
        long elapsed = System.currentTimeMillis() - this.lastTime2;
        int alpha = (int)(255.0F * (1.0F - smoothStep((float)(elapsed - 5300L) / 1200.0F)));
        if (alpha > 2) {
            int k = SkinnedFigure.withAlpha(-1, alpha);
            Quaternionf quaternionf = new Quaternionf();

            for (KillCam.Inner_ot inner : this.list) {
                matrixStack.push();
                matrixStack.translate(
                    MathHelper.lerp((double)tickDelta, inner.prevPos.x, inner.pos.x),
                    MathHelper.lerp((double)tickDelta, inner.prevPos.y, inner.pos.y),
                    MathHelper.lerp((double)tickDelta, inner.prevPos.z, inner.pos.z)
                );
                matrixStack.multiply(inner.prevRot.slerp(inner.rot, tickDelta, quaternionf));
                matrixStack.scale(0.0625F, 0.0625F, 0.0625F);
                SkinnedFigure.drawFragment(matrixStack, consumers, this.dataKr, inner.rightArm, inner.from, inner.to, lightmapCoordinates, k);
                SkinnedFigure.drawCutCaps(
                    buffer, matrixStack.peek().getPositionMatrix(), inner.rightArm, this.dataKr.slim(), inner.from, inner.to, alpha
                );
                float f = -(inner.to - inner.from) * (float)inner.rightArm.height * 0.5F;
                if (inner.from == 0.0F && inner.rightArm == SkinnedFigure.Limb.RIGHT_ARM) {
                    SkinnedFigure.drawHeldItem(matrixStack, consumers, this.dataKr.mainHand(), f, lightmapCoordinates, k);
                } else if (inner.from == 0.0F && inner.rightArm == SkinnedFigure.Limb.LEFT_ARM) {
                    SkinnedFigure.drawHeldItem(matrixStack, consumers, this.dataKr.offHand(), f, lightmapCoordinates, k);
                }

                matrixStack.pop();
            }
        }
    }

    private void shatterVictim() {
        this.lastTime2 = System.currentTimeMillis();
        float[] afloat = this.assassinPose(0.65599996F);
        Vec3d vec = this.victimPosition(0.65599996F);
        float angle = this.victimAngle(0.65599996F);

        for (SkinnedFigure.Limb rightArm : SkinnedFigure.Limb.values()) {
            float[] afloat1 = rightArm == SkinnedFigure.Limb.HEAD ? new float[]{0.0F, 1.0F} : new float[]{0.0F, 0.5F, 1.0F};

            for (int i = 0; i + 1 < afloat1.length; i++) {
                MatrixStack matrixStack = new MatrixStack();
                this.applyFigureTransform(matrixStack, vec, angle);
                SkinnedFigure.applyLimbTransform(matrixStack, afloat, rightArm, this.dataKr.slim());
                matrixStack.translate(0.0F, ((afloat1[i] + afloat1[i + 1]) * 0.5F - 0.5F) * (float)rightArm.height, 0.0F);
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                Vector3f translation = positionMatrix.getTranslation(new Vector3f());
                this.list
                    .add(
                        new KillCam.Inner_ot(
                            rightArm,
                            afloat1[i],
                            afloat1[i + 1],
                            new Vec3d((double)translation.x, (double)translation.y, (double)translation.z),
                            positionMatrix.getUnnormalizedRotation(new Quaternionf()),
                            limbGroup(rightArm, afloat1[i])
                        )
                    );
            }
        }
    }

    private Vec3d assassinPosition(float story) {
        double d0;
        double d1;
        if (story < 0.55F) {
            d0 = -3.2F;
            d1 = this.doubleValue2;
        } else if (story < 0.64F) {
            float f = easeOutCubic((story - 0.55F) / 0.089999974F);
            d0 = (double)MathHelper.lerp(f, -3.2F, -0.7F);
            d1 = MathHelper.lerp((double)f, this.doubleValue2, 1.15F);
        } else if (story < 0.8F) {
            float f1 = (story - 0.64F) / 0.16000003F;
            d0 = (double)MathHelper.lerp(f1, -0.7F, 0.7F);
            d1 = 1.15F + 0.05 * Math.sin((double)f1 * Math.PI);
        } else if (story < 0.92F) {
            float f2 = (story - 0.8F) / 0.120000005F;
            d0 = (double)MathHelper.lerp(easeOutCubic(f2), 0.7F, 3.2F);
            d1 = MathHelper.lerp((double)(f2 * f2), 1.15F, this.doubleValue3);
        } else {
            d0 = (double)(3.2F + 0.5F * easeOutCubic((story - 0.92F) / 0.25F));
            d1 = this.doubleValue3;
        }

        return this.vec3d2.multiply(d0).add(0.0, d1, 0.0);
    }

    private void captureCamera() {
        this.holdsCamera = true;
        this.perspective = mc.options.getPerspective();
        this.hudHidden = mc.options.hudHidden;
        this.distance = mc.gameRenderer.getCamera().getCameraPos().distanceTo(mc.player.getEyePos());
        mc.options.setPerspective(Perspective.FIRST_PERSON);
        mc.options.hudHidden = true;
    }

    private float cameraWeight(float elapsedSeconds) {
        return this.holdsCamera && !(elapsedSeconds >= 2.9133332F) ? smoothStep(elapsedSeconds / 0.3F) * (1.0F - smoothStep((elapsedSeconds - 2.4633331F) / 0.45F)) : 0.0F;
    }

    private Vec3d cameraPosition(float story) {
        float clamped = MathHelper.clamp(story / 2.4F, 0.0F, 1.0F);
        double d0 = MathHelper.lerp((double)smoothStep(clamped), -1.8, 1.6);
        double d1 = 1.0 - 0.22 * (double)pulse(story, 0.52F, 1.04F);
        Vec3d vec = this.cameraTarget(story);
        Vec3d vec2 = this.entityPos
            .add(this.vec3d3.multiply(this.doubleValue * d1))
            .add(this.vec3d2.multiply(d0))
            .add(0.0, 1.55 + 0.35 * (double)clamped, 0.0);
        BlockHitResult hit = mc.world.raycast(new RaycastContext(vec, vec2, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
        return hit.getType() != Type.BLOCK
            ? vec2
            : hit.getPos().add(vec.subtract(vec2).normalize().multiply(0.25));
    }

    private float victimAngle(float story) {
        return this.angle2 + 180.0F + 25.0F * story;
    }

    private void playSound(SoundEvent soundEvent, float var2, float var3) {
        mc.world.playSoundClient(this.entityPos.x, this.entityPos.y + 1.0, this.entityPos.z, soundEvent, SoundCategory.PLAYERS, var2, var3, false);
    }

    private float[] assassinPose(float story) {
        return SkinnedFigure.lerpPose(FLOAT_VALUES, FLOAT_VALUES_8, easeOutCubic(story / 0.22F));
    }

    private void renderAssassin(MatrixStack matrixStack, Immediate consumers, VertexConsumer buffer, VertexConsumer buffer2, float story, int color, int lightmapCoordinates) {
        float f = smoothStep(story / 0.12F) * (1.0F - smoothStep((story - 2.0F) / 0.4000001F));
        float f1 = this.assassinBlood ? Math.min(1.0F, (float)this.intValue2 / 2.0F) : 0.0F;
        float f2 = 1.0F - smoothStep((story - 0.92F) / 0.25F);
        if (story > 0.55F && f2 > 0.0F) {
            for (int i = 4; i >= 1; i--) {
                float story2 = story - (float)i * 0.035F;
                if (!(story2 < 0.55F)) {
                    int alpha = (int)(70.0F * (1.0F - (float)i / 5.0F) * f2 * f);
                    int k = SkinnedFigure.withAlpha(color, alpha);
                    this.renderFigure(matrixStack, consumers, buffer, this.dataKr2, this.assassinPosition(story2), this.angle2, victimPose(story2), k, lightmapCoordinates, true, f1);
                }
            }
        }

        this.renderFigure(
            matrixStack,
            consumers,
            buffer,
            this.dataKr2,
            this.assassinPosition(story),
            this.angle2,
            victimPose(story),
            SkinnedFigure.withAlpha(-1, (int)(255.0F * f)),
            lightmapCoordinates,
            true,
            f1
        );
        float f4 = smoothStep((story - 0.55F + 0.1F) / 0.1F) * (1.0F - smoothStep((story - 0.92F) / 0.35F)) * f;
        if (f4 > 0.01F) {
            Matrix4f matrix = new Matrix4f(matrixStack.peek().getPositionMatrix()).mul(this.swordTransform(story));
            drawSwordGlow(buffer2, matrix, color, (int)(220.0F * f4));
        }
    }

    private Vec3d cameraTarget(float story) {
        Vec3d vec = this.victimPosition(Math.min(story, 0.65599996F))
            .add(0.0, 1.1, 0.0)
            .lerp(this.vec3d4, (double)smoothStep((story - 0.65599996F) / 0.6F));
        Vec3d vec2 = this.assassinPosition(story).add(0.0, 1.2, 0.0);
        double d0 = 0.35 + 0.25 * (double)smoothStep((story - 0.55F) / 0.65000004F);
        return this.entityPos.add(vec.lerp(vec2, d0));
    }

    private void renderSlashTrail(VertexConsumer buffer, Matrix4f positionMatrix, float story, int color) {
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;

        for (int l = 1; l < this.list2.size(); l++) {
            KillCam.Data_rp data = this.list2.get(l - 1);
            KillCam.Data_rp data2 = this.list2.get(l);
            int i1 = (int)(150.0F * (1.0F - (story - data.story) / 0.06F));
            int j1 = (int)(150.0F * (1.0F - (story - data2.story) / 0.06F));
            Vector3f vector3f = new Vector3f(data.base).lerp(data.tip, 0.55F);
            Vector3f vector3f2 = new Vector3f(data2.base).lerp(data2.tip, 0.55F);
            buffer.vertex(positionMatrix, vector3f.x, vector3f.y, vector3f.z).color(i, j, k, 0);
            buffer.vertex(positionMatrix, data.tip.x, data.tip.y, data.tip.z).color(i, j, k, Math.max(0, i1));
            buffer.vertex(positionMatrix, data2.tip.x, data2.tip.y, data2.tip.z).color(i, j, k, Math.max(0, j1));
            buffer.vertex(positionMatrix, vector3f2.x, vector3f2.y, vector3f2.z).color(i, j, k, 0);
            Vector3f vector3f3 = new Vector3f(data.base).lerp(data.tip, 0.88F);
            Vector3f vector3f4 = new Vector3f(data2.base).lerp(data2.tip, 0.88F);
            buffer.vertex(positionMatrix, vector3f3.x, vector3f3.y, vector3f3.z).color(255, 255, 255, 0);
            buffer.vertex(positionMatrix, data.tip.x, data.tip.y, data.tip.z).color(255, 255, 255, Math.max(0, i1 * 3 / 4));
            buffer.vertex(positionMatrix, data2.tip.x, data2.tip.y, data2.tip.z).color(255, 255, 255, Math.max(0, j1 * 3 / 4));
            buffer.vertex(positionMatrix, vector3f4.x, vector3f4.y, vector3f4.z).color(255, 255, 255, 0);
        }
    }

    private void releaseCamera() {
        if (this.holdsCamera) {
            this.holdsCamera = false;
            mc.options.setPerspective(this.perspective);
            mc.options.hudHidden = this.hudHidden;
        }
    }

    private void renderSlashFlashes(VertexConsumer buffer, Matrix4f positionMatrix, float story, int color) {
        this.list3.removeIf(data -> story - data.story > 0.05F);
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;

        for (KillCam.Data_qk data : this.list3) {
            float f = 1.0F - (story - data.story) / 0.05F;
            Vec3d vec = new Vec3d(0.0, Math.cos((double)data.angle), 0.0)
                .add(this.vec3d2.multiply(Math.sin((double)data.angle)));
            Vec3d vec2 = new Vec3d(0.0, -Math.sin((double)data.angle), 0.0)
                .add(this.vec3d2.multiply(Math.cos((double)data.angle)));
            float f1 = 0.9F * (0.6F + 0.4F * (1.0F - f));
            drawSlashQuad(buffer, positionMatrix, data.center, vec.multiply((double)f1), vec2.multiply(0.12 * (double)f), i, j, k, (int)(170.0F * f));
            drawSlashQuad(
                buffer,
                positionMatrix,
                data.center,
                vec.multiply((double)f1 * 0.85),
                vec2.multiply(0.035 * (double)f),
                255,
                255,
                255,
                (int)(230.0F * f)
            );
        }
    }

    private void simulatePiece(KillCam.Inner_ot inner, float var2, int color) {
        inner.prevPos = inner.pos;
        inner.prevRot.set(inner.rot);
        if (!inner.pinned) {
            inner.age++;
            Matrix4f matrix = new Matrix4f().rotation(inner.rot);
            float f = SkinnedFigure.verticalHalfExtent(inner.rightArm, this.dataKr.slim(), inner.from, inner.to, matrix);
            if (inner.settled) {
                Vector3f vector3f = new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f vector3f2 = new Vector3f();
                float f1 = -1.0F;

                for (Vector3f vector3f3 : new Vector3f[]{new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(0.0F, 0.0F, 1.0F)}) {
                    Vector3f vector3f4 = inner.rot.transform(vector3f3);
                    if (Math.abs(vector3f4.dot(vector3f)) > f1) {
                        f1 = Math.abs(vector3f4.dot(vector3f));
                        vector3f2.set(vector3f4);
                    }
                }

                Quaternionf quaternionf = new Quaternionf().rotationTo(vector3f2, new Vector3f(0.0F, Math.signum(vector3f2.y), 0.0F)).mul(inner.rot);
                inner.rot.slerp(quaternionf, 0.25F);
                inner.pos = new Vec3d(inner.pos.x, inner.groundY + (double)f, inner.pos.z);
            } else {
                inner.velocity = inner.velocity.add(0.0, -0.07 * (double)var2, 0.0).multiply(Math.pow(0.99, (double)var2));
                inner.rot.premul(new Quaternionf().rotationAxis(inner.spin * var2, inner.axis));
                Vec3d pos = inner.pos.add(inner.velocity.multiply((double)var2));
                Vec3d vec = this.entityPos.add(inner.pos);
                BlockHitResult hit = mc.world
                    .raycast(
                        new RaycastContext(
                            vec,
                            this.entityPos.add(pos).subtract(0.0, (double)f, 0.0),
                            ShapeType.COLLIDER,
                            FluidHandling.NONE,
                            mc.player
                        )
                    );
                if (hit.getType() != Type.BLOCK) {
                    inner.pos = pos;
                    if (this.assassinBlood && inner.age % 2 == 0 && inner.age < 30) {
                        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                        this.killEffect
                            .addBloodDrop(
                                this.entityPos.add(inner.pos),
                                inner.velocity
                                    .multiply(0.3)
                                    .add(
                                        (threadLocalRandom.nextDouble() - 0.5) * 0.06,
                                        threadLocalRandom.nextDouble() * 0.04,
                                        (threadLocalRandom.nextDouble() - 0.5) * 0.06
                                    ),
                                0.035F,
                                color
                            );
                    }
                } else if (hit.getSide() != Direction.UP) {
                    Direction side = hit.getSide();
                    inner.velocity = new Vec3d(
                        side.getAxis() == Axis.X ? -inner.velocity.x * 0.3 : inner.velocity.x,
                        inner.velocity.y,
                        side.getAxis() == Axis.Z ? -inner.velocity.z * 0.3 : inner.velocity.z
                    );
                } else {
                    double d0 = -inner.velocity.y;
                    inner.groundY = hit.getPos().y - this.entityPos.y;
                    inner.pos = new Vec3d(pos.x, inner.groundY + (double)f, pos.z);
                    inner.velocity = new Vec3d(inner.velocity.x * 0.55, d0 * 0.22, inner.velocity.z * 0.55);
                    inner.spin *= 0.5F;
                    if (!inner.landed && d0 > 0.15) {
                        inner.landed = true;
                        if (this.assassinBlood) {
                            this.killEffect.burstBlood(hit.getPos().add(0.0, 0.05, 0.0), 0.15F, 0.1F, 6, 0.4F, 0.8F, color);
                        }

                        mc.world
                            .playSoundClient(
                                hit.getPos().x,
                                hit.getPos().y,
                                hit.getPos().z,
                                SoundEvents.ENTITY_SLIME_SQUISH_SMALL,
                                SoundCategory.PLAYERS,
                                0.4F,
                                0.8F + ThreadLocalRandom.current().nextFloat() * 0.4F,
                                false
                            );
                    }

                    if (inner.velocity.length() < 0.06) {
                        inner.settled = true;
                    }
                }
            }
        }
    }

    private void recordSlashTrail(float story) {
        float story2 = Math.min(story, 0.97F);

        for (float story3 = this.story2 + 0.006F; story3 <= story2; story3 += 0.006F) {
            Matrix4f matrix = this.swordTransform(story3);
            this.list2.add(new KillCam.Data_rp(story3, matrix.transformPosition(new Vector3f(VECTOR3F_2)), matrix.transformPosition(new Vector3f(VECTOR3F))));
            this.story2 = story3;
        }

        this.list2.removeIf(data -> story - data.story > 0.06F);
    }

    private static float smoothStep(float deltaClamped) {
        deltaClamped = MathHelper.clamp(deltaClamped, 0.0F, 1.0F);
        return deltaClamped * deltaClamped * (3.0F - 2.0F * deltaClamped);
    }

    private Matrix4f swordTransform(float story) {
        MatrixStack matrixStack = new MatrixStack();
        this.applyFigureTransform(matrixStack, this.assassinPosition(story), this.angle2);
        SkinnedFigure.applyLimbTransform(matrixStack, victimPose(story), SkinnedFigure.Limb.RIGHT_ARM, this.dataKr2.slim());
        applySwordTransform(matrixStack);
        return new Matrix4f(matrixStack.peek().getPositionMatrix());
    }

    private void applyFigureTransform(MatrixStack matrixStack, Vec3d vec, float angle) {
        matrixStack.translate(vec.x, vec.y, vec.z);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
        matrixStack.scale(0.0625F, 0.0625F, 0.0625F);
    }

    private static void drawSword(VertexConsumer buffer, Matrix4f positionMatrix, int alpha, float var3) {
        if (alpha > 2) {
            drawBox(buffer, positionMatrix, -0.8F, 2.0F, -0.8F, 0.8F, 3.4F, 0.8F, SkinnedFigure.withAlpha(-12959930, alpha));
            drawBox(buffer, positionMatrix, -0.65F, -2.0F, -0.65F, 0.65F, 2.0F, 0.65F, SkinnedFigure.withAlpha(-14018028, alpha));

            for (float f = -1.4F; f < 1.8F; f++) {
                drawBox(buffer, positionMatrix, -0.72F, f, -0.72F, 0.72F, f + 0.3F, 0.72F, SkinnedFigure.withAlpha(-11914202, alpha));
            }

            drawBox(buffer, positionMatrix, -0.6F, -2.7F, -2.4F, 0.6F, -2.0F, 2.6F, SkinnedFigure.withAlpha(-10854293, alpha));
            byte b0 = 12;

            for (int i = 0; i < b0; i++) {
                float f1 = (float)i / (float)b0;
                float f2 = (float)(i + 1) / (float)b0;
                drawBladeSegment(buffer, positionMatrix, f1, f2, alpha, var3, -1.0F);
                drawBladeSegment(buffer, positionMatrix, f1, f2, alpha, var3, 1.0F);
            }
        }
    }

    private static int limbGroup(SkinnedFigure.Limb rightArm, float var1) {
        return switch (rightArm) {
            case RIGHT_ARM -> 0;
            case HEAD -> 1;
            case LEFT_ARM -> 2;
            case BODY -> var1 > 0.0F ? 3 : 4;
            default -> 4;
        };
    }

    private static float storyTime(float elapsedSeconds) {
        if (elapsedSeconds < 0.62F) {
            return elapsedSeconds;
        } else {
            return elapsedSeconds < 1.3533332F ? 0.62F + (elapsedSeconds - 0.62F) * 0.3F : 0.84F + elapsedSeconds - 0.62F - 0.73333323F;
        }
    }

    private static void drawSwordGlow(VertexConsumer buffer, Matrix4f matrix, int color, int var3) {
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;
        byte b0 = 12;

        for (int l = 0; l < b0; l++) {
            float f = (float)l / (float)b0;
            float f1 = (float)(l + 1) / (float)b0;
            float f2 = bladeOuterDepth(f);
            float f3 = bladeOuterDepth(f1);
            buffer.vertex(matrix, 0.0F, bladeHeight(f), f2 - 0.2F).color(i, j, k, var3);
            buffer.vertex(matrix, 0.0F, bladeHeight(f), f2 + 0.9F).color(i, j, k, 0);
            buffer.vertex(matrix, 0.0F, bladeHeight(f1), f3 + 0.9F).color(i, j, k, 0);
            buffer.vertex(matrix, 0.0F, bladeHeight(f1), f3 - 0.2F).color(i, j, k, var3);
        }
    }

    private Vec3d victimPosition(float story) {
        double d0 = story > 0.22F ? 0.05 * Math.sin((double)(story - 0.22F) * 7.0) : 0.0;
        return new Vec3d(0.0, (double)(1.4F * easeOutCubic(story / 0.22F)) + d0, 0.0);
    }

    private static float[] victimPose(float story) {
        if (story < 0.3F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES, FLOAT_VALUES_2, easeOutCubic(story / 0.3F));
        } else if (story < 0.55F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_2, FLOAT_VALUES_3, smoothStep((story - 0.3F) / 0.25F));
        } else if (story < 0.64F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_3, FLOAT_VALUES_4, easeOutCubic((story - 0.55F) / 0.089999974F));
        } else if (story < 0.8F) {
            return stabPose(story);
        } else if (story < 0.92F) {
            return SkinnedFigure.lerpPose(stabPose(0.8F), FLOAT_VALUES_5, smoothStep((story - 0.8F) / 0.120000005F));
        } else if (story < 1.07F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_5, FLOAT_VALUES_6, easeOutCubic((story - 0.92F) / 0.15000004F));
        } else if (story < 1.75F) {
            float[] afloat1 = (float[])FLOAT_VALUES_6.clone();
            afloat1[1] += 1.5F * MathHelper.sin((double)((story - 1.07F) * 6.0F));
            return afloat1;
        } else {
            float[] afloat = (float[])FLOAT_VALUES_6.clone();
            afloat[1] += 1.5F * MathHelper.sin(4.08F);
            return SkinnedFigure.lerpPose(afloat, FLOAT_VALUES_7, smoothStep((story - 1.75F) / 0.6500001F));
        }
    }

    private static float stabTime(int var0) {
        return 0.64F + 0.032F * ((float)var0 + 0.5F);
    }

    private static void applySwordTransform(MatrixStack matrixStack) {
        matrixStack.translate(0.0F, -5.5F, 0.0F);
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20.0F));
    }

    private static float bladeHalfWidth(float var0) {
        return 0.32F * (1.0F - var0 * var0 * var0 * var0) + 0.01F;
    }

    private static int scaleColor(int var0, float var1) {
        int i = Math.min(255, (int)((float)(var0 >> 16 & 0xFF) * var1));
        int j = Math.min(255, (int)((float)(var0 >> 8 & 0xFF) * var1));
        int k = Math.min(255, (int)((float)(var0 & 0xFF) * var1));
        return var0 & 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static void putQuad(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        int var14
    ) {
        buffer.vertex(positionMatrix, var2, var3, var4).color(var14);
        buffer.vertex(positionMatrix, var5, var6, var7).color(var14);
        buffer.vertex(positionMatrix, var8, var9, var10).color(var14);
        buffer.vertex(positionMatrix, var11, var12, var13).color(var14);
    }

    private static float bladeHeight(float var0) {
        return VECTOR3F_2.y - 20.0F * var0;
    }

    private static float bladeInnerDepth(float var0) {
        return -0.9F + 1.1F * var0 * var0 * var0 * var0;
    }

    private static float bladeOuterDepth(float var0) {
        return 0.2F + 1.3F * (1.0F - var0 * var0);
    }

    private static float easeOutCubic(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static int bladeColor(int var0, float var1, float var2, int alpha, float var4) {
        int i = scaleColor(var0, var2);
        float f = var4 * MathHelper.clamp((var1 - 0.2F) / 0.3F, 0.0F, 1.0F) * (0.75F + 0.25F * MathHelper.sin((double)(var1 * 37.0F)));
        return SkinnedFigure.withAlpha(lerpColor(i, -9565429, f), alpha);
    }

    private static void drawBladeSegment(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, int alpha, float var5, float var6) {
        float f = bladeHeight(var2);
        float f1 = bladeHeight(var3);
        float f2 = bladeInnerDepth(var2);
        float f3 = bladeInnerDepth(var3);
        float f4 = bladeOuterDepth(var2);
        float f5 = bladeOuterDepth(var3);
        float f6 = var6 * bladeHalfWidth(var2);
        float f7 = var6 * bladeHalfWidth(var3);
        float f8 = var6 < 0.0F ? 1.0F : 0.8F;
        int i = bladeColor(-7431770, var2, f8, alpha, var5);
        int j = bladeColor(-7431770, var3, f8, alpha, var5);
        int k = bladeColor(-1117190, var2, f8, alpha, var5);
        int l = bladeColor(-1117190, var3, f8, alpha, var5);
        buffer.vertex(positionMatrix, f6, f, f2).color(i);
        buffer.vertex(positionMatrix, 0.0F, f, f4).color(k);
        buffer.vertex(positionMatrix, 0.0F, f1, f5).color(l);
        buffer.vertex(positionMatrix, f7, f1, f3).color(j);
        int i1 = bladeColor(-9471868, var2, 1.0F, alpha, var5);
        int j1 = bladeColor(-9471868, var3, 1.0F, alpha, var5);
        buffer.vertex(positionMatrix, 0.0F, f, f2).color(i1);
        buffer.vertex(positionMatrix, f6, f, f2).color(i1);
        buffer.vertex(positionMatrix, f7, f1, f3).color(j1);
        buffer.vertex(positionMatrix, 0.0F, f1, f3).color(j1);
        if (var3 <= 0.65F) {
            float f9 = 0.35F;
            float f10 = 0.6F;
            int k1 = bladeColor(-11248538, var2, f8, alpha, var5);
            float f11 = MathHelper.lerp(f9, f2, f4);
            float f12 = MathHelper.lerp(f10, f2, f4);
            float f13 = MathHelper.lerp(f10, f3, f5);
            float f14 = MathHelper.lerp(f9, f3, f5);
            float f15 = var6 * 0.03F;
            buffer.vertex(positionMatrix, f6 * (1.0F - f9) + f15, f, f11).color(k1);
            buffer.vertex(positionMatrix, f6 * (1.0F - f10) + f15, f, f12).color(k1);
            buffer.vertex(positionMatrix, f7 * (1.0F - f10) + f15, f1, f13).color(k1);
            buffer.vertex(positionMatrix, f7 * (1.0F - f9) + f15, f1, f14).color(k1);
        }
    }

    private static int lerpColor(int var0, int var1, float var2) {
        int i = MathHelper.lerp(var2, var0 >> 16 & 0xFF, var1 >> 16 & 0xFF);
        int j = MathHelper.lerp(var2, var0 >> 8 & 0xFF, var1 >> 8 & 0xFF);
        int k = MathHelper.lerp(var2, var0 & 0xFF, var1 & 0xFF);
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static float pulse(float story, float var1, float var2) {
        float f = (story - var1) / (var2 - var1);
        return !(f <= 0.0F) && !(f >= 1.0F) ? MathHelper.sin((double)(f * (float) Math.PI)) : 0.0F;
    }

    private static float[] stabPose(float story) {
        float clamped = MathHelper.clamp((story - 0.64F) / 0.032F, 0.0F, 5.0F);
        int clamped2 = Math.min(4, (int)clamped);
        float f1 = smoothStep(clamped - (float)clamped2);
        boolean flagx = clamped2 % 2 == 0;
        float[] afloat = (float[])FLOAT_VALUES_4.clone();
        afloat[1] = 34.0F;
        afloat[2] = MathHelper.lerp(f1, flagx ? -30.0F : 30.0F, flagx ? 30.0F : -30.0F);
        byte b0 = 5;
        afloat[b0] = MathHelper.lerp(f1, flagx ? -35.0F : -175.0F, flagx ? -175.0F : -35.0F);
        afloat[b0 + 1] = flagx ? 30.0F : -30.0F;
        afloat[b0 + 2] = MathHelper.lerp(f1, -10.0F, -40.0F);
        return afloat;
    }

    private static void drawBox(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
        int i = scaleColor(var8, 0.82F);
        int j = scaleColor(var8, 0.68F);
        int k = scaleColor(var8, 0.5F);
        putQuad(buffer, positionMatrix, var2, var6, var4, var5, var6, var4, var5, var6, var7, var2, var6, var7, var8);
        putQuad(buffer, positionMatrix, var2, var3, var4, var2, var3, var7, var5, var3, var7, var5, var3, var4, k);
        putQuad(buffer, positionMatrix, var2, var3, var7, var2, var6, var7, var5, var6, var7, var5, var3, var7, j);
        putQuad(buffer, positionMatrix, var2, var3, var4, var5, var3, var4, var5, var6, var4, var2, var6, var4, j);
        putQuad(buffer, positionMatrix, var2, var3, var4, var2, var6, var4, var2, var6, var7, var2, var3, var7, i);
        putQuad(buffer, positionMatrix, var5, var3, var4, var5, var3, var7, var5, var6, var7, var5, var6, var4, i);
    }

    public void applyRotation(RotationEvent rotationEvent) {
        this.yaw = rotationEvent.getYaw();
        this.pitch = rotationEvent.getPitch();
        float elapsedSeconds = this.elapsedSeconds();
        float f1 = this.cameraWeight(elapsedSeconds);
        if (!(f1 <= 0.0F)) {
            float story = storyTime(elapsedSeconds);
            Vec3d vec = this.cameraTarget(story).subtract(this.cameraPosition(story));
            float angle = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
            float f4 = (float)(
                -Math.toDegrees(Math.atan2(vec.y, Math.sqrt(vec.x * vec.x + vec.z * vec.z)))
            );
            boolean flagx = this.perspective == Perspective.THIRD_PERSON_FRONT;
            float f5 = flagx ? this.yaw + 180.0F : this.yaw;
            float pitch = flagx ? -this.pitch : this.pitch;
            rotationEvent.setYaw(MathHelper.lerpAngleDegrees(f1, f5, angle));
            rotationEvent.setPitch(MathHelper.lerp(f1, pitch, f4));
        }
    }

    public boolean holdsCamera() {
        return this.holdsCamera;
    }

    public void applyCamera(CameraPositionEvent cameraPositionEvent) {
        float elapsedSeconds = this.elapsedSeconds();
        float f1 = this.cameraWeight(elapsedSeconds);
        if (!(f1 <= 0.0F)) {
            cameraPositionEvent.setPos(this.clipCamera(cameraPositionEvent.getPos()).lerp(this.cameraPosition(storyTime(elapsedSeconds)), (double)f1));
        }
    }

    public boolean isFinished() {
        float elapsedSeconds = this.elapsedSeconds();
        return elapsedSeconds >= 2.9133332F && (this.lastTime2 == 0L || System.currentTimeMillis() - this.lastTime2 >= 6500L);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qk(float story, Vec3d center, float angle) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rp(float story, Vector3f base, Vector3f tip) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ot {
        public final SkinnedFigure.Limb rightArm;
        public final float from;
        public final float to;
        public final int releaseCut;
        public final Quaternionf rot;
        public final Quaternionf prevRot;
        public final Vector3f axis = new Vector3f(1.0F, 0.0F, 0.0F);
        public Vec3d pos;
        public Vec3d prevPos;
        public Vec3d velocity = Vec3d.ZERO;
        public float spin;
        public double groundY;
        public int age;
        public boolean pinned = true;
        public boolean landed;
        public boolean settled;

        public Inner_ot(SkinnedFigure.Limb rightArm, float from, float to, Vec3d prevPos, Quaternionf rot, int releaseCut) {
            this.rightArm = rightArm;
            this.from = from;
            this.to = to;
            this.pos = prevPos;
            this.prevPos = prevPos;
            this.rot = rot;
            this.prevRot = new Quaternionf(rot);
            this.releaseCut = releaseCut;
        }
    }
}
