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
    private final Vec3d vec3d;
    private final Vec3d vec3d2;
    private final Vec3d vec3d3;
    private final double doubleValue;
    private final float floatValue;
    private final int intValue;
    private final SkinnedFigure.Data_kr dataKr;
    private final SkinnedFigure.Data_kr dataKr2;
    private final boolean flag;
    private final long longValue;
    private final List<KillCam.Inner_ot> list = new ArrayList<>();
    private final List<KillCam.Data_rp> list2 = new ArrayList<>();
    private final List<KillCam.Data_qk> list3 = new ArrayList<>();
    private final boolean flag2;
    private final double doubleValue2;
    private final double doubleValue3;
    private Vec3d vec3d4 = new Vec3d(0.0, 2.499999976158142, 0.0);
    private float floatValue2 = 0.55F;
    private int intValue2;
    private float floatValue3;
    private float floatValue4;
    private long longValue2;
    private boolean flag3;
    private boolean flag4;
    private boolean holdsCamera;
    private Perspective perspective;
    private boolean flag5;
    private double doubleValue4;

    public KillCam(KillEffect var1, LivingEntity var2, boolean var3, boolean var4) {
        this.killEffect = var1;
        this.flag2 = var4;
        this.vec3d = var2.getEntityPos();
        Vec3d vec3dx = this.vec3d.subtract(mc.player.getEntityPos());
        Vec3d vec3d1 = new Vec3d(vec3dx.x, 0.0, vec3dx.z);
        this.vec3d2 = vec3d1.lengthSquared() > 1.0E-4 ? vec3d1.normalize() : Vec3d.fromPolar(0.0F, mc.player.getYaw());
        this.floatValue = (float)Math.toDegrees(Math.atan2(this.vec3d2.x, this.vec3d2.z));
        this.intValue = var2.getId();
        this.dataKr = SkinnedFigure.Data_kr.of(var2, true);
        this.dataKr2 = SkinnedFigure.Data_kr.of(mc.player, false);
        this.flag = var3;
        this.longValue = System.currentTimeMillis();
        Vec3d vec3d2x = new Vec3d(-this.vec3d2.z, 0.0, this.vec3d2.x);
        double d0 = this.priv_vhm(vec3d2x);
        double d1 = this.priv_vhm(vec3d2x.negate());
        this.vec3d3 = d0 >= d1 ? vec3d2x : vec3d2x.negate();
        this.doubleValue = MathHelper.clamp(Math.max(d0, d1) - 0.3, 2.5, 5.0);
        this.doubleValue2 = this.priv_uhm(this.vec3d2.multiply(-3.2F));
        this.doubleValue3 = this.priv_uhm(this.vec3d2.multiply(3.45F));
        if (var3) {
            this.priv_ohm();
        }
    }

    public void close() {
        this.priv_ghm();
    }

    public void tick() {
        float f = this.priv_phm();
        float f1 = priv_whm(f);
        float f2 = f >= 0.62F && f < 1.3533332F ? 0.3F : 1.0F;
        if (!this.flag3 && f1 >= 0.55F) {
            this.flag3 = true;
            this.priv_fhm(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.0F, 0.75F);
            this.priv_fhm(SoundEvents.ENTITY_BREEZE_WHIRL, 0.7F, 1.6F);
        }

        if (this.longValue2 == 0L && f1 >= 0.65599996F) {
            this.priv_zhl();
        }

        while (this.intValue2 < 5 && f1 >= priv_ehl(this.intValue2)) {
            this.priv_xhl(this.intValue2++);
        }

        if (!this.flag4 && f1 >= 1.02F) {
            this.flag4 = true;
            this.priv_fhm(SoundEvents.ITEM_MACE_SMASH_GROUND, 0.35F, 1.5F);
        }

        int i = this.killEffect.bloodTint();
        Vec3d vec3dx = Vec3d.ZERO;

        for (KillCam.Inner_ot killcam$inner_ot : this.list) {
            this.priv_vhl(killcam$inner_ot, f2, i);
            vec3dx = vec3dx.add(killcam$inner_ot.pos);
        }

        if (!this.list.isEmpty()) {
            this.vec3d4 = vec3dx.multiply(1.0 / (double)this.list.size()).add(0.0, 0.3, 0.0);
        }

        if (f >= 2.9133332F) {
            this.priv_ghm();
        }
    }

    public void render(RenderEvent var1, int var2) {
        float f = priv_whm(this.priv_phm());
        float f1 = var1.getTickDelta();
        Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
        int i = WorldRenderer.getLightmapCoordinates(mc.world, BlockPos.ofFloored(this.vec3d.add(0.0, 1.0, 0.0)));
        MatrixStack matrixstack = var1.getMatrixStack();
        matrixstack.push();
        matrixstack.translate(
            this.vec3d.x - vec3dx.x, this.vec3d.y - vec3dx.y, this.vec3d.z - vec3dx.z
        );
        Immediate immediate = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
        Immediate immediate1 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_2);
        Immediate immediate2 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_3);
        VertexConsumer vertexconsumer = immediate1.getBuffer(RENDER_LAYER);
        VertexConsumer vertexconsumer1 = immediate2.getBuffer(KillEffect.FX_LAYER);
        if (this.list.isEmpty()) {
            this.priv_qhl(matrixstack, immediate, vertexconsumer, this.dataKr, this.priv_zhm(f), this.priv_shm(f), this.priv_rhm(f), -1, i, false, 0.0F);
        } else {
            this.priv_rhl(matrixstack, immediate, vertexconsumer, f1, i);
        }

        if (f < 2.4F) {
            this.priv_dhl(matrixstack, immediate, vertexconsumer, vertexconsumer1, f, var2, i);
        }

        this.priv_ohl(f);
        this.priv_ghl(vertexconsumer1, matrixstack.peek().getPositionMatrix(), f, var2);
        this.priv_ihl(vertexconsumer1, matrixstack.peek().getPositionMatrix(), f, var2);
        immediate.draw();
        immediate1.draw();
        immediate2.draw();
        matrixstack.pop();
    }

    public boolean hides(Entity var1) {
        return var1.getId() == this.intValue;
    }

    private float priv_phm() {
        return (float)(System.currentTimeMillis() - this.longValue) / 1000.0F;
    }

    private static void priv_uhl(VertexConsumer var0, Matrix4f var1, Vec3d var2, Vec3d var3, Vec3d var4, int var5, int var6, int var7, int var8) {
        Vec3d vec3dx = var2.subtract(var3);
        Vec3d vec3d1 = var2.add(var3);
        var0.vertex(
                var1, (float)(vec3dx.x - var4.x), (float)(vec3dx.y - var4.y), (float)(vec3dx.z - var4.z)
            )
            .color(var5, var6, var7, 0);
        var0.vertex(
                var1, (float)(var2.x - var4.x), (float)(var2.y - var4.y), (float)(var2.z - var4.z)
            )
            .color(var5, var6, var7, var8);
        var0.vertex(
                var1, (float)(var2.x + var4.x), (float)(var2.y + var4.y), (float)(var2.z + var4.z)
            )
            .color(var5, var6, var7, var8);
        var0.vertex(
                var1, (float)(vec3dx.x + var4.x), (float)(vec3dx.y + var4.y), (float)(vec3dx.z + var4.z)
            )
            .color(var5, var6, var7, 0);
        var0.vertex(
                var1, (float)(var2.x - var4.x), (float)(var2.y - var4.y), (float)(var2.z - var4.z)
            )
            .color(var5, var6, var7, var8);
        var0.vertex(
                var1, (float)(vec3d1.x - var4.x), (float)(vec3d1.y - var4.y), (float)(vec3d1.z - var4.z)
            )
            .color(var5, var6, var7, 0);
        var0.vertex(
                var1, (float)(vec3d1.x + var4.x), (float)(vec3d1.y + var4.y), (float)(vec3d1.z + var4.z)
            )
            .color(var5, var6, var7, 0);
        var0.vertex(
                var1, (float)(var2.x + var4.x), (float)(var2.y + var4.y), (float)(var2.z + var4.z)
            )
            .color(var5, var6, var7, var8);
    }

    private double priv_vhm(Vec3d var1) {
        Vec3d vec3dx = this.vec3d.add(0.0, 1.6, 0.0);
        Vec3d vec3d1 = vec3dx.add(var1.multiply(5.3));
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3dx, vec3d1, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() == Type.BLOCK ? blockhitresult.getPos().distanceTo(vec3dx) : 5.3;
    }

    private void priv_xhl(int var1) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        Vec3d vec3dx = this.priv_zhm(0.65599996F).add(0.0, 1.1, 0.0);
        boolean flagx = var1 % 2 == 0;
        Vec3d vec3d1 = Vec3d.ZERO;
        int i = 0;

        for (KillCam.Inner_ot killcam$inner_ot : this.list) {
            if (killcam$inner_ot.releaseCut == var1) {
                Vec3d vec3d2x = killcam$inner_ot.pos.subtract(vec3dx);
                vec3d2x = vec3d2x.lengthSquared() > 1.0E-4 ? vec3d2x.normalize() : Vec3d.ZERO;
                killcam$inner_ot.velocity = this.vec3d2
                    .multiply(0.05 + threadlocalrandom.nextDouble() * 0.05)
                    .add(vec3d2x.multiply(0.07))
                    .add(
                        (threadlocalrandom.nextDouble() - 0.5) * 0.05,
                        (flagx ? 0.09 : 0.01) + threadlocalrandom.nextDouble() * 0.05,
                        (threadlocalrandom.nextDouble() - 0.5) * 0.05
                    );
                killcam$inner_ot.axis.set(threadlocalrandom.nextFloat() - 0.5F, threadlocalrandom.nextFloat() - 0.5F, threadlocalrandom.nextFloat() - 0.5F);
                if (killcam$inner_ot.axis.lengthSquared() < 1.0E-4F) {
                    killcam$inner_ot.axis.set(1.0F, 0.0F, 0.0F);
                }

                killcam$inner_ot.axis.normalize();
                killcam$inner_ot.spin = 0.15F + threadlocalrandom.nextFloat() * 0.3F;
                killcam$inner_ot.pinned = false;
                vec3d1 = vec3d1.add(killcam$inner_ot.pos);
                i++;
            }
        }

        Vec3d vec3d5 = i > 0 ? vec3d1.multiply(1.0 / (double)i) : vec3dx;
        this.list3.add(new KillCam.Data_qk(priv_ehl(var1), vec3d5, (flagx ? 1.0F : -1.0F) * (0.5F + threadlocalrandom.nextFloat() * 0.5F)));
        if (this.flag2) {
            int k = this.killEffect.bloodTint();
            Vec3d vec3d6 = this.vec3d.add(vec3d5);
            this.killEffect.burstBlood(vec3d6, 0.35F, 0.4F, 35, 0.9F, 1.1F, k);
            Vec3d vec3d3x = new Vec3d(-this.vec3d2.z, 0.0, this.vec3d2.x);

            for (int j = 0; j < 22; j++) {
                Vec3d vec3d4x = this.vec3d2
                    .multiply(0.18 + threadlocalrandom.nextDouble() * 0.25)
                    .add(vec3d3x.multiply((threadlocalrandom.nextDouble() - 0.5) * 0.25))
                    .add(0.0, (flagx ? 0.08 : -0.02) + threadlocalrandom.nextDouble() * 0.12, 0.0);
                this.killEffect
                    .addBloodDrop(
                        vec3d6.add(
                            (threadlocalrandom.nextDouble() - 0.5) * 0.25,
                            (threadlocalrandom.nextDouble() - 0.5) * 0.25,
                            (threadlocalrandom.nextDouble() - 0.5) * 0.25
                        ),
                        vec3d4x,
                        (float)(0.03 + Math.pow(threadlocalrandom.nextDouble(), 2.0) * 0.06),
                        k
                    );
            }
        }

        this.priv_fhm(flagx ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.9F, 1.1F + (float)var1 * 0.08F);
        if (this.flag2) {
            this.priv_fhm(SoundEvents.BLOCK_HONEY_BLOCK_BREAK, 0.8F, 0.6F + (float)var1 * 0.05F);
        }
    }

    private Vec3d priv_khl(Vec3d var1) {
        if (this.perspective != null && !this.perspective.isFirstPerson()) {
            Vec3d vec3dx = Vec3d.fromPolar(this.floatValue4, this.floatValue3);
            Vec3d vec3d1 = this.perspective == Perspective.THIRD_PERSON_FRONT ? vec3dx : vec3dx.negate();
            Vec3d vec3d2x = var1.add(vec3d1.multiply(this.doubleValue4));
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var1, vec3d2x, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
            return blockhitresult.getType() == Type.BLOCK ? blockhitresult.getPos().subtract(vec3d1.multiply(0.1)) : vec3d2x;
        } else {
            return var1;
        }
    }

    private double priv_uhm(Vec3d var1) {
        Vec3d vec3dx = this.vec3d.add(var1).add(0.0, 2.0, 0.0);
        BlockHitResult blockhitresult = mc.world
            .raycast(new RaycastContext(vec3dx, vec3dx.add(0.0, -6.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() == Type.BLOCK ? blockhitresult.getPos().y - this.vec3d.y : 0.0;
    }

    private void priv_qhl(
        MatrixStack var1,
        Immediate var2,
        VertexConsumer var3,
        SkinnedFigure.Data_kr var4,
        Vec3d var5,
        float var6,
        float[] var7,
        int var8,
        int var9,
        boolean var10,
        float var11
    ) {
        for (SkinnedFigure.Limb skinnedfigure$limb : SkinnedFigure.Limb.values()) {
            var1.push();
            this.priv_phl(var1, var5, var6);
            SkinnedFigure.applyLimbTransform(var1, var7, skinnedfigure$limb, var4.slim());
            SkinnedFigure.drawFragment(var1, var2, var4, skinnedfigure$limb, 0.0F, 1.0F, var9, var8);
            if (skinnedfigure$limb == SkinnedFigure.Limb.RIGHT_ARM) {
                if (var10) {
                    priv_whl(var1);
                    priv_lhl(var3, var1.peek().getPositionMatrix(), var8 >>> 24, var11);
                } else {
                    SkinnedFigure.drawHeldItem(var1, var2, var4.mainHand(), (float)(-skinnedfigure$limb.height) * 0.5F, var9, var8);
                }
            } else if (skinnedfigure$limb == SkinnedFigure.Limb.LEFT_ARM) {
                SkinnedFigure.drawHeldItem(var1, var2, var4.offHand(), (float)(-skinnedfigure$limb.height) * 0.5F, var9, var8);
            }

            var1.pop();
        }
    }

    private void priv_rhl(MatrixStack var1, Immediate var2, VertexConsumer var3, float var4, int var5) {
        long i = System.currentTimeMillis() - this.longValue2;
        int j = (int)(255.0F * (1.0F - priv_lhm((float)(i - 5300L) / 1200.0F)));
        if (j > 2) {
            int k = SkinnedFigure.withAlpha(-1, j);
            Quaternionf quaternionf = new Quaternionf();

            for (KillCam.Inner_ot killcam$inner_ot : this.list) {
                var1.push();
                var1.translate(
                    MathHelper.lerp((double)var4, killcam$inner_ot.prevPos.x, killcam$inner_ot.pos.x),
                    MathHelper.lerp((double)var4, killcam$inner_ot.prevPos.y, killcam$inner_ot.pos.y),
                    MathHelper.lerp((double)var4, killcam$inner_ot.prevPos.z, killcam$inner_ot.pos.z)
                );
                var1.multiply(killcam$inner_ot.prevRot.slerp(killcam$inner_ot.rot, var4, quaternionf));
                var1.scale(0.0625F, 0.0625F, 0.0625F);
                SkinnedFigure.drawFragment(var1, var2, this.dataKr, killcam$inner_ot.limb, killcam$inner_ot.from, killcam$inner_ot.to, var5, k);
                SkinnedFigure.drawCutCaps(
                    var3, var1.peek().getPositionMatrix(), killcam$inner_ot.limb, this.dataKr.slim(), killcam$inner_ot.from, killcam$inner_ot.to, j
                );
                float f = -(killcam$inner_ot.to - killcam$inner_ot.from) * (float)killcam$inner_ot.limb.height * 0.5F;
                if (killcam$inner_ot.from == 0.0F && killcam$inner_ot.limb == SkinnedFigure.Limb.RIGHT_ARM) {
                    SkinnedFigure.drawHeldItem(var1, var2, this.dataKr.mainHand(), f, var5, k);
                } else if (killcam$inner_ot.from == 0.0F && killcam$inner_ot.limb == SkinnedFigure.Limb.LEFT_ARM) {
                    SkinnedFigure.drawHeldItem(var1, var2, this.dataKr.offHand(), f, var5, k);
                }

                var1.pop();
            }
        }
    }

    private void priv_zhl() {
        this.longValue2 = System.currentTimeMillis();
        float[] afloat = this.priv_rhm(0.65599996F);
        Vec3d vec3dx = this.priv_zhm(0.65599996F);
        float f = this.priv_shm(0.65599996F);

        for (SkinnedFigure.Limb skinnedfigure$limb : SkinnedFigure.Limb.values()) {
            float[] afloat1 = skinnedfigure$limb == SkinnedFigure.Limb.HEAD ? new float[]{0.0F, 1.0F} : new float[]{0.0F, 0.5F, 1.0F};

            for (int i = 0; i + 1 < afloat1.length; i++) {
                MatrixStack matrixstack = new MatrixStack();
                this.priv_phl(matrixstack, vec3dx, f);
                SkinnedFigure.applyLimbTransform(matrixstack, afloat, skinnedfigure$limb, this.dataKr.slim());
                matrixstack.translate(0.0F, ((afloat1[i] + afloat1[i + 1]) * 0.5F - 0.5F) * (float)skinnedfigure$limb.height, 0.0F);
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                Vector3f vector3f = matrix4f.getTranslation(new Vector3f());
                this.list
                    .add(
                        new KillCam.Inner_ot(
                            skinnedfigure$limb,
                            afloat1[i],
                            afloat1[i + 1],
                            new Vec3d((double)vector3f.x, (double)vector3f.y, (double)vector3f.z),
                            matrix4f.getUnnormalizedRotation(new Quaternionf()),
                            priv_shl(skinnedfigure$limb, afloat1[i])
                        )
                    );
            }
        }
    }

    private Vec3d priv_qhm(float var1) {
        double d0;
        double d1;
        if (var1 < 0.55F) {
            d0 = -3.2F;
            d1 = this.doubleValue2;
        } else if (var1 < 0.64F) {
            float f = priv_mhm((var1 - 0.55F) / 0.089999974F);
            d0 = (double)MathHelper.lerp(f, -3.2F, -0.7F);
            d1 = MathHelper.lerp((double)f, this.doubleValue2, 1.15F);
        } else if (var1 < 0.8F) {
            float f1 = (var1 - 0.64F) / 0.16000003F;
            d0 = (double)MathHelper.lerp(f1, -0.7F, 0.7F);
            d1 = 1.15F + 0.05 * Math.sin((double)f1 * Math.PI);
        } else if (var1 < 0.92F) {
            float f2 = (var1 - 0.8F) / 0.120000005F;
            d0 = (double)MathHelper.lerp(priv_mhm(f2), 0.7F, 3.2F);
            d1 = MathHelper.lerp((double)(f2 * f2), 1.15F, this.doubleValue3);
        } else {
            d0 = (double)(3.2F + 0.5F * priv_mhm((var1 - 0.92F) / 0.25F));
            d1 = this.doubleValue3;
        }

        return this.vec3d2.multiply(d0).add(0.0, d1, 0.0);
    }

    private void priv_ohm() {
        this.holdsCamera = true;
        this.perspective = mc.options.getPerspective();
        this.flag5 = mc.options.hudHidden;
        this.doubleValue4 = mc.gameRenderer.getCamera().getCameraPos().distanceTo(mc.player.getEyePos());
        mc.options.setPerspective(Perspective.FIRST_PERSON);
        mc.options.hudHidden = true;
    }

    private float priv_ihm(float var1) {
        return this.holdsCamera && !(var1 >= 2.9133332F) ? priv_lhm(var1 / 0.3F) * (1.0F - priv_lhm((var1 - 2.4633331F) / 0.45F)) : 0.0F;
    }

    private Vec3d priv_xhm(float var1) {
        float f = MathHelper.clamp(var1 / 2.4F, 0.0F, 1.0F);
        double d0 = MathHelper.lerp((double)priv_lhm(f), -1.8, 1.6);
        double d1 = 1.0 - 0.22 * (double)priv_nhm(var1, 0.52F, 1.04F);
        Vec3d vec3dx = this.priv_ehm(var1);
        Vec3d vec3d1 = this.vec3d
            .add(this.vec3d3.multiply(this.doubleValue * d1))
            .add(this.vec3d2.multiply(d0))
            .add(0.0, 1.55 + 0.35 * (double)f, 0.0);
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3dx, vec3d1, ShapeType.VISUAL, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() != Type.BLOCK
            ? vec3d1
            : blockhitresult.getPos().add(vec3dx.subtract(vec3d1).normalize().multiply(0.25));
    }

    private float priv_shm(float var1) {
        return this.floatValue + 180.0F + 25.0F * var1;
    }

    private void priv_fhm(SoundEvent var1, float var2, float var3) {
        mc.world.playSoundClient(this.vec3d.x, this.vec3d.y + 1.0, this.vec3d.z, var1, SoundCategory.PLAYERS, var2, var3, false);
    }

    private float[] priv_rhm(float var1) {
        return SkinnedFigure.lerpPose(FLOAT_VALUES, FLOAT_VALUES_8, priv_mhm(var1 / 0.22F));
    }

    private void priv_dhl(MatrixStack var1, Immediate var2, VertexConsumer var3, VertexConsumer var4, float var5, int var6, int var7) {
        float f = priv_lhm(var5 / 0.12F) * (1.0F - priv_lhm((var5 - 2.0F) / 0.4000001F));
        float f1 = this.flag2 ? Math.min(1.0F, (float)this.intValue2 / 2.0F) : 0.0F;
        float f2 = 1.0F - priv_lhm((var5 - 0.92F) / 0.25F);
        if (var5 > 0.55F && f2 > 0.0F) {
            for (int i = 4; i >= 1; i--) {
                float f3 = var5 - (float)i * 0.035F;
                if (!(f3 < 0.55F)) {
                    int j = (int)(70.0F * (1.0F - (float)i / 5.0F) * f2 * f);
                    int k = SkinnedFigure.withAlpha(var6, j);
                    this.priv_qhl(var1, var2, var3, this.dataKr2, this.priv_qhm(f3), this.floatValue, priv_khm(f3), k, var7, true, f1);
                }
            }
        }

        this.priv_qhl(
            var1,
            var2,
            var3,
            this.dataKr2,
            this.priv_qhm(var5),
            this.floatValue,
            priv_khm(var5),
            SkinnedFigure.withAlpha(-1, (int)(255.0F * f)),
            var7,
            true,
            f1
        );
        float f4 = priv_lhm((var5 - 0.55F + 0.1F) / 0.1F) * (1.0F - priv_lhm((var5 - 0.92F) / 0.35F)) * f;
        if (f4 > 0.01F) {
            Matrix4f matrix4f = new Matrix4f(var1.peek().getPositionMatrix()).mul(this.priv_fhl(var5));
            priv_nhl(var4, matrix4f, var6, (int)(220.0F * f4));
        }
    }

    private Vec3d priv_ehm(float var1) {
        Vec3d vec3dx = this.priv_zhm(Math.min(var1, 0.65599996F))
            .add(0.0, 1.1, 0.0)
            .lerp(this.vec3d4, (double)priv_lhm((var1 - 0.65599996F) / 0.6F));
        Vec3d vec3d1 = this.priv_qhm(var1).add(0.0, 1.2, 0.0);
        double d0 = 0.35 + 0.25 * (double)priv_lhm((var1 - 0.55F) / 0.65000004F);
        return this.vec3d.add(vec3dx.lerp(vec3d1, d0));
    }

    private void priv_ghl(VertexConsumer var1, Matrix4f var2, float var3, int var4) {
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;

        for (int l = 1; l < this.list2.size(); l++) {
            KillCam.Data_rp killcam$data_rp = this.list2.get(l - 1);
            KillCam.Data_rp killcam$data_rp1 = this.list2.get(l);
            int i1 = (int)(150.0F * (1.0F - (var3 - killcam$data_rp.story) / 0.06F));
            int j1 = (int)(150.0F * (1.0F - (var3 - killcam$data_rp1.story) / 0.06F));
            Vector3f vector3f = new Vector3f(killcam$data_rp.base).lerp(killcam$data_rp.tip, 0.55F);
            Vector3f vector3f1 = new Vector3f(killcam$data_rp1.base).lerp(killcam$data_rp1.tip, 0.55F);
            var1.vertex(var2, vector3f.x, vector3f.y, vector3f.z).color(i, j, k, 0);
            var1.vertex(var2, killcam$data_rp.tip.x, killcam$data_rp.tip.y, killcam$data_rp.tip.z).color(i, j, k, Math.max(0, i1));
            var1.vertex(var2, killcam$data_rp1.tip.x, killcam$data_rp1.tip.y, killcam$data_rp1.tip.z).color(i, j, k, Math.max(0, j1));
            var1.vertex(var2, vector3f1.x, vector3f1.y, vector3f1.z).color(i, j, k, 0);
            Vector3f vector3f2 = new Vector3f(killcam$data_rp.base).lerp(killcam$data_rp.tip, 0.88F);
            Vector3f vector3f3 = new Vector3f(killcam$data_rp1.base).lerp(killcam$data_rp1.tip, 0.88F);
            var1.vertex(var2, vector3f2.x, vector3f2.y, vector3f2.z).color(255, 255, 255, 0);
            var1.vertex(var2, killcam$data_rp.tip.x, killcam$data_rp.tip.y, killcam$data_rp.tip.z).color(255, 255, 255, Math.max(0, i1 * 3 / 4));
            var1.vertex(var2, killcam$data_rp1.tip.x, killcam$data_rp1.tip.y, killcam$data_rp1.tip.z).color(255, 255, 255, Math.max(0, j1 * 3 / 4));
            var1.vertex(var2, vector3f3.x, vector3f3.y, vector3f3.z).color(255, 255, 255, 0);
        }
    }

    private void priv_ghm() {
        if (this.holdsCamera) {
            this.holdsCamera = false;
            mc.options.setPerspective(this.perspective);
            mc.options.hudHidden = this.flag5;
        }
    }

    private void priv_ihl(VertexConsumer var1, Matrix4f var2, float var3, int var4) {
        this.list3.removeIf(var1x -> var3 - var1x.story > 0.05F);
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;

        for (KillCam.Data_qk killcam$data_qk : this.list3) {
            float f = 1.0F - (var3 - killcam$data_qk.story) / 0.05F;
            Vec3d vec3dx = new Vec3d(0.0, Math.cos((double)killcam$data_qk.angle), 0.0)
                .add(this.vec3d2.multiply(Math.sin((double)killcam$data_qk.angle)));
            Vec3d vec3d1 = new Vec3d(0.0, -Math.sin((double)killcam$data_qk.angle), 0.0)
                .add(this.vec3d2.multiply(Math.cos((double)killcam$data_qk.angle)));
            float f1 = 0.9F * (0.6F + 0.4F * (1.0F - f));
            priv_uhl(var1, var2, killcam$data_qk.center, vec3dx.multiply((double)f1), vec3d1.multiply(0.12 * (double)f), i, j, k, (int)(170.0F * f));
            priv_uhl(
                var1,
                var2,
                killcam$data_qk.center,
                vec3dx.multiply((double)f1 * 0.85),
                vec3d1.multiply(0.035 * (double)f),
                255,
                255,
                255,
                (int)(230.0F * f)
            );
        }
    }

    private void priv_vhl(KillCam.Inner_ot var1, float var2, int var3) {
        var1.prevPos = var1.pos;
        var1.prevRot.set(var1.rot);
        if (!var1.pinned) {
            var1.age++;
            Matrix4f matrix4f = new Matrix4f().rotation(var1.rot);
            float f = SkinnedFigure.verticalHalfExtent(var1.limb, this.dataKr.slim(), var1.from, var1.to, matrix4f);
            if (var1.settled) {
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f vector3f3 = new Vector3f();
                float f1 = -1.0F;

                for (Vector3f vector3f : new Vector3f[]{new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(0.0F, 0.0F, 1.0F)}) {
                    Vector3f vector3f1 = var1.rot.transform(vector3f);
                    if (Math.abs(vector3f1.dot(vector3f2)) > f1) {
                        f1 = Math.abs(vector3f1.dot(vector3f2));
                        vector3f3.set(vector3f1);
                    }
                }

                Quaternionf quaternionf = new Quaternionf().rotationTo(vector3f3, new Vector3f(0.0F, Math.signum(vector3f3.y), 0.0F)).mul(var1.rot);
                var1.rot.slerp(quaternionf, 0.25F);
                var1.pos = new Vec3d(var1.pos.x, var1.groundY + (double)f, var1.pos.z);
            } else {
                var1.velocity = var1.velocity.add(0.0, -0.07 * (double)var2, 0.0).multiply(Math.pow(0.99, (double)var2));
                var1.rot.premul(new Quaternionf().rotationAxis(var1.spin * var2, var1.axis));
                Vec3d vec3dx = var1.pos.add(var1.velocity.multiply((double)var2));
                Vec3d vec3d1 = this.vec3d.add(var1.pos);
                BlockHitResult blockhitresult = mc.world
                    .raycast(
                        new RaycastContext(
                            vec3d1,
                            this.vec3d.add(vec3dx).subtract(0.0, (double)f, 0.0),
                            ShapeType.COLLIDER,
                            FluidHandling.NONE,
                            mc.player
                        )
                    );
                if (blockhitresult.getType() != Type.BLOCK) {
                    var1.pos = vec3dx;
                    if (this.flag2 && var1.age % 2 == 0 && var1.age < 30) {
                        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
                        this.killEffect
                            .addBloodDrop(
                                this.vec3d.add(var1.pos),
                                var1.velocity
                                    .multiply(0.3)
                                    .add(
                                        (threadlocalrandom.nextDouble() - 0.5) * 0.06,
                                        threadlocalrandom.nextDouble() * 0.04,
                                        (threadlocalrandom.nextDouble() - 0.5) * 0.06
                                    ),
                                0.035F,
                                var3
                            );
                    }
                } else if (blockhitresult.getSide() != Direction.UP) {
                    Direction direction = blockhitresult.getSide();
                    var1.velocity = new Vec3d(
                        direction.getAxis() == Axis.X ? -var1.velocity.x * 0.3 : var1.velocity.x,
                        var1.velocity.y,
                        direction.getAxis() == Axis.Z ? -var1.velocity.z * 0.3 : var1.velocity.z
                    );
                } else {
                    double d0 = -var1.velocity.y;
                    var1.groundY = blockhitresult.getPos().y - this.vec3d.y;
                    var1.pos = new Vec3d(vec3dx.x, var1.groundY + (double)f, vec3dx.z);
                    var1.velocity = new Vec3d(var1.velocity.x * 0.55, d0 * 0.22, var1.velocity.z * 0.55);
                    var1.spin *= 0.5F;
                    if (!var1.landed && d0 > 0.15) {
                        var1.landed = true;
                        if (this.flag2) {
                            this.killEffect.burstBlood(blockhitresult.getPos().add(0.0, 0.05, 0.0), 0.15F, 0.1F, 6, 0.4F, 0.8F, var3);
                        }

                        mc.world
                            .playSoundClient(
                                blockhitresult.getPos().x,
                                blockhitresult.getPos().y,
                                blockhitresult.getPos().z,
                                SoundEvents.ENTITY_SLIME_SQUISH_SMALL,
                                SoundCategory.PLAYERS,
                                0.4F,
                                0.8F + ThreadLocalRandom.current().nextFloat() * 0.4F,
                                false
                            );
                    }

                    if (var1.velocity.length() < 0.06) {
                        var1.settled = true;
                    }
                }
            }
        }
    }

    private void priv_ohl(float var1) {
        float f = Math.min(var1, 0.97F);

        for (float f1 = this.floatValue2 + 0.006F; f1 <= f; f1 += 0.006F) {
            Matrix4f matrix4f = this.priv_fhl(f1);
            this.list2.add(new KillCam.Data_rp(f1, matrix4f.transformPosition(new Vector3f(VECTOR3F_2)), matrix4f.transformPosition(new Vector3f(VECTOR3F))));
            this.floatValue2 = f1;
        }

        this.list2.removeIf(var1xx -> var1 - var1xx.story > 0.06F);
    }

    private static float priv_lhm(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private Matrix4f priv_fhl(float var1) {
        MatrixStack matrixstack = new MatrixStack();
        this.priv_phl(matrixstack, this.priv_qhm(var1), this.floatValue);
        SkinnedFigure.applyLimbTransform(matrixstack, priv_khm(var1), SkinnedFigure.Limb.RIGHT_ARM, this.dataKr2.slim());
        priv_whl(matrixstack);
        return new Matrix4f(matrixstack.peek().getPositionMatrix());
    }

    private void priv_phl(MatrixStack var1, Vec3d var2, float var3) {
        var1.translate(var2.x, var2.y, var2.z);
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var3));
        var1.scale(0.0625F, 0.0625F, 0.0625F);
    }

    private static void priv_lhl(VertexConsumer var0, Matrix4f var1, int var2, float var3) {
        if (var2 > 2) {
            priv_thm(var0, var1, -0.8F, 2.0F, -0.8F, 0.8F, 3.4F, 0.8F, SkinnedFigure.withAlpha(-12959930, var2));
            priv_thm(var0, var1, -0.65F, -2.0F, -0.65F, 0.65F, 2.0F, 0.65F, SkinnedFigure.withAlpha(-14018028, var2));

            for (float f = -1.4F; f < 1.8F; f++) {
                priv_thm(var0, var1, -0.72F, f, -0.72F, 0.72F, f + 0.3F, 0.72F, SkinnedFigure.withAlpha(-11914202, var2));
            }

            priv_thm(var0, var1, -0.6F, -2.7F, -2.4F, 0.6F, -2.0F, 2.6F, SkinnedFigure.withAlpha(-10854293, var2));
            byte b0 = 12;

            for (int i = 0; i < b0; i++) {
                float f1 = (float)i / (float)b0;
                float f2 = (float)(i + 1) / (float)b0;
                priv_mhl(var0, var1, f1, f2, var2, var3, -1.0F);
                priv_mhl(var0, var1, f1, f2, var2, var3, 1.0F);
            }
        }
    }

    private static int priv_shl(SkinnedFigure.Limb var0, float var1) {
        return switch (var0) {
            case RIGHT_ARM -> 0;
            case HEAD -> 1;
            case LEFT_ARM -> 2;
            case BODY -> var1 > 0.0F ? 3 : 4;
            default -> 4;
        };
    }

    private static float priv_whm(float var0) {
        if (var0 < 0.62F) {
            return var0;
        } else {
            return var0 < 1.3533332F ? 0.62F + (var0 - 0.62F) * 0.3F : 0.84F + var0 - 0.62F - 0.73333323F;
        }
    }

    private static void priv_nhl(VertexConsumer var0, Matrix4f var1, int var2, int var3) {
        int i = var2 >> 16 & 0xFF;
        int j = var2 >> 8 & 0xFF;
        int k = var2 & 0xFF;
        byte b0 = 12;

        for (int l = 0; l < b0; l++) {
            float f = (float)l / (float)b0;
            float f1 = (float)(l + 1) / (float)b0;
            float f2 = priv_bbhl(f);
            float f3 = priv_bbhl(f1);
            var0.vertex(var1, 0.0F, priv_yhl(f), f2 - 0.2F).color(i, j, k, var3);
            var0.vertex(var1, 0.0F, priv_yhl(f), f2 + 0.9F).color(i, j, k, 0);
            var0.vertex(var1, 0.0F, priv_yhl(f1), f3 + 0.9F).color(i, j, k, 0);
            var0.vertex(var1, 0.0F, priv_yhl(f1), f3 - 0.2F).color(i, j, k, var3);
        }
    }

    private Vec3d priv_zhm(float var1) {
        double d0 = var1 > 0.22F ? 0.05 * Math.sin((double)(var1 - 0.22F) * 7.0) : 0.0;
        return new Vec3d(0.0, (double)(1.4F * priv_mhm(var1 / 0.22F)) + d0, 0.0);
    }

    private static float[] priv_khm(float var0) {
        if (var0 < 0.3F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES, FLOAT_VALUES_2, priv_mhm(var0 / 0.3F));
        } else if (var0 < 0.55F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_2, FLOAT_VALUES_3, priv_lhm((var0 - 0.3F) / 0.25F));
        } else if (var0 < 0.64F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_3, FLOAT_VALUES_4, priv_mhm((var0 - 0.55F) / 0.089999974F));
        } else if (var0 < 0.8F) {
            return priv_dhm(var0);
        } else if (var0 < 0.92F) {
            return SkinnedFigure.lerpPose(priv_dhm(0.8F), FLOAT_VALUES_5, priv_lhm((var0 - 0.8F) / 0.120000005F));
        } else if (var0 < 1.07F) {
            return SkinnedFigure.lerpPose(FLOAT_VALUES_5, FLOAT_VALUES_6, priv_mhm((var0 - 0.92F) / 0.15000004F));
        } else if (var0 < 1.75F) {
            float[] afloat1 = (float[])FLOAT_VALUES_6.clone();
            afloat1[1] += 1.5F * MathHelper.sin((double)((var0 - 1.07F) * 6.0F));
            return afloat1;
        } else {
            float[] afloat = (float[])FLOAT_VALUES_6.clone();
            afloat[1] += 1.5F * MathHelper.sin(4.08F);
            return SkinnedFigure.lerpPose(afloat, FLOAT_VALUES_7, priv_lhm((var0 - 1.75F) / 0.6500001F));
        }
    }

    private static float priv_ehl(int var0) {
        return 0.64F + 0.032F * ((float)var0 + 0.5F);
    }

    private static void priv_whl(MatrixStack var0) {
        var0.translate(0.0F, -5.5F, 0.0F);
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20.0F));
    }

    private static float priv_ahm(float var0) {
        return 0.32F * (1.0F - var0 * var0 * var0 * var0) + 0.01F;
    }

    private static int priv_jhm(int var0, float var1) {
        int i = Math.min(255, (int)((float)(var0 >> 16 & 0xFF) * var1));
        int j = Math.min(255, (int)((float)(var0 >> 8 & 0xFF) * var1));
        int k = Math.min(255, (int)((float)(var0 & 0xFF) * var1));
        return var0 & 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static void priv_chm(
        VertexConsumer var0,
        Matrix4f var1,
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
        var0.vertex(var1, var2, var3, var4).color(var14);
        var0.vertex(var1, var5, var6, var7).color(var14);
        var0.vertex(var1, var8, var9, var10).color(var14);
        var0.vertex(var1, var11, var12, var13).color(var14);
    }

    private static float priv_yhl(float var0) {
        return VECTOR3F_2.y - 20.0F * var0;
    }

    private static float priv_aahl(float var0) {
        return -0.9F + 1.1F * var0 * var0 * var0 * var0;
    }

    private static float priv_bbhl(float var0) {
        return 0.2F + 1.3F * (1.0F - var0 * var0);
    }

    private static float priv_mhm(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static int priv_bhm(int var0, float var1, float var2, int var3, float var4) {
        int i = priv_jhm(var0, var2);
        float f = var4 * MathHelper.clamp((var1 - 0.2F) / 0.3F, 0.0F, 1.0F) * (0.75F + 0.25F * MathHelper.sin((double)(var1 * 37.0F)));
        return SkinnedFigure.withAlpha(priv_hhm(i, -9565429, f), var3);
    }

    private static void priv_mhl(VertexConsumer var0, Matrix4f var1, float var2, float var3, int var4, float var5, float var6) {
        float f = priv_yhl(var2);
        float f1 = priv_yhl(var3);
        float f2 = priv_aahl(var2);
        float f3 = priv_aahl(var3);
        float f4 = priv_bbhl(var2);
        float f5 = priv_bbhl(var3);
        float f6 = var6 * priv_ahm(var2);
        float f7 = var6 * priv_ahm(var3);
        float f8 = var6 < 0.0F ? 1.0F : 0.8F;
        int i = priv_bhm(-7431770, var2, f8, var4, var5);
        int j = priv_bhm(-7431770, var3, f8, var4, var5);
        int k = priv_bhm(-1117190, var2, f8, var4, var5);
        int l = priv_bhm(-1117190, var3, f8, var4, var5);
        var0.vertex(var1, f6, f, f2).color(i);
        var0.vertex(var1, 0.0F, f, f4).color(k);
        var0.vertex(var1, 0.0F, f1, f5).color(l);
        var0.vertex(var1, f7, f1, f3).color(j);
        int i1 = priv_bhm(-9471868, var2, 1.0F, var4, var5);
        int j1 = priv_bhm(-9471868, var3, 1.0F, var4, var5);
        var0.vertex(var1, 0.0F, f, f2).color(i1);
        var0.vertex(var1, f6, f, f2).color(i1);
        var0.vertex(var1, f7, f1, f3).color(j1);
        var0.vertex(var1, 0.0F, f1, f3).color(j1);
        if (var3 <= 0.65F) {
            float f9 = 0.35F;
            float f10 = 0.6F;
            int k1 = priv_bhm(-11248538, var2, f8, var4, var5);
            float f11 = MathHelper.lerp(f9, f2, f4);
            float f12 = MathHelper.lerp(f10, f2, f4);
            float f13 = MathHelper.lerp(f10, f3, f5);
            float f14 = MathHelper.lerp(f9, f3, f5);
            float f15 = var6 * 0.03F;
            var0.vertex(var1, f6 * (1.0F - f9) + f15, f, f11).color(k1);
            var0.vertex(var1, f6 * (1.0F - f10) + f15, f, f12).color(k1);
            var0.vertex(var1, f7 * (1.0F - f10) + f15, f1, f13).color(k1);
            var0.vertex(var1, f7 * (1.0F - f9) + f15, f1, f14).color(k1);
        }
    }

    private static int priv_hhm(int var0, int var1, float var2) {
        int i = MathHelper.lerp(var2, var0 >> 16 & 0xFF, var1 >> 16 & 0xFF);
        int j = MathHelper.lerp(var2, var0 >> 8 & 0xFF, var1 >> 8 & 0xFF);
        int k = MathHelper.lerp(var2, var0 & 0xFF, var1 & 0xFF);
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static float priv_nhm(float var0, float var1, float var2) {
        float f = (var0 - var1) / (var2 - var1);
        return !(f <= 0.0F) && !(f >= 1.0F) ? MathHelper.sin((double)(f * (float) Math.PI)) : 0.0F;
    }

    private static float[] priv_dhm(float var0) {
        float f = MathHelper.clamp((var0 - 0.64F) / 0.032F, 0.0F, 5.0F);
        int i = Math.min(4, (int)f);
        float f1 = priv_lhm(f - (float)i);
        boolean flagx = i % 2 == 0;
        float[] afloat = (float[])FLOAT_VALUES_4.clone();
        afloat[1] = 34.0F;
        afloat[2] = MathHelper.lerp(f1, flagx ? -30.0F : 30.0F, flagx ? 30.0F : -30.0F);
        byte b0 = 5;
        afloat[b0] = MathHelper.lerp(f1, flagx ? -35.0F : -175.0F, flagx ? -175.0F : -35.0F);
        afloat[b0 + 1] = flagx ? 30.0F : -30.0F;
        afloat[b0 + 2] = MathHelper.lerp(f1, -10.0F, -40.0F);
        return afloat;
    }

    private static void priv_thm(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
        int i = priv_jhm(var8, 0.82F);
        int j = priv_jhm(var8, 0.68F);
        int k = priv_jhm(var8, 0.5F);
        priv_chm(var0, var1, var2, var6, var4, var5, var6, var4, var5, var6, var7, var2, var6, var7, var8);
        priv_chm(var0, var1, var2, var3, var4, var2, var3, var7, var5, var3, var7, var5, var3, var4, k);
        priv_chm(var0, var1, var2, var3, var7, var2, var6, var7, var5, var6, var7, var5, var3, var7, j);
        priv_chm(var0, var1, var2, var3, var4, var5, var3, var4, var5, var6, var4, var2, var6, var4, j);
        priv_chm(var0, var1, var2, var3, var4, var2, var6, var4, var2, var6, var7, var2, var3, var7, i);
        priv_chm(var0, var1, var5, var3, var4, var5, var3, var7, var5, var6, var7, var5, var6, var4, i);
    }

    public void applyRotation(RotationEvent var1) {
        this.floatValue3 = var1.getYaw();
        this.floatValue4 = var1.getPitch();
        float f = this.priv_phm();
        float f1 = this.priv_ihm(f);
        if (!(f1 <= 0.0F)) {
            float f2 = priv_whm(f);
            Vec3d vec3dx = this.priv_ehm(f2).subtract(this.priv_xhm(f2));
            float f3 = (float)Math.toDegrees(Math.atan2(-vec3dx.x, vec3dx.z));
            float f4 = (float)(
                -Math.toDegrees(Math.atan2(vec3dx.y, Math.sqrt(vec3dx.x * vec3dx.x + vec3dx.z * vec3dx.z)))
            );
            boolean flagx = this.perspective == Perspective.THIRD_PERSON_FRONT;
            float f5 = flagx ? this.floatValue3 + 180.0F : this.floatValue3;
            float f6 = flagx ? -this.floatValue4 : this.floatValue4;
            var1.setYaw(MathHelper.lerpAngleDegrees(f1, f5, f3));
            var1.setPitch(MathHelper.lerp(f1, f6, f4));
        }
    }

    public boolean holdsCamera() {
        return this.holdsCamera;
    }

    public void applyCamera(CameraPositionEvent var1) {
        float f = this.priv_phm();
        float f1 = this.priv_ihm(f);
        if (!(f1 <= 0.0F)) {
            var1.setPos(this.priv_khl(var1.getPos()).lerp(this.priv_xhm(priv_whm(f)), (double)f1));
        }
    }

    public boolean isFinished() {
        float f = this.priv_phm();
        return f >= 2.9133332F && (this.longValue2 == 0L || System.currentTimeMillis() - this.longValue2 >= 6500L);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qk(float story, Vec3d center, float angle) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rp(float story, Vector3f base, Vector3f tip) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ot {
        public final SkinnedFigure.Limb limb;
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

        public Inner_ot(SkinnedFigure.Limb var1, float var2, float var3, Vec3d var4, Quaternionf var5, int var6) {
            this.limb = var1;
            this.from = var2;
            this.to = var3;
            this.pos = var4;
            this.prevPos = var4;
            this.rot = var5;
            this.prevRot = new Quaternionf(var5);
            this.releaseCut = var6;
        }
    }
}
