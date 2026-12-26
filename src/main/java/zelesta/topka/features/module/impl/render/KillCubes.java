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
    private static final float FLOAT_VALUE_2 = (float) (Math.PI / 2);
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    private static final RenderLayer RENDER_LAYER = priv_hhy("kill_particles", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER_2 = priv_hhy("kill_particles_xray", DepthTestFunction.NO_DEPTH_TEST);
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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/bk_bloom.png");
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

    public KillCubes(KillEffect var1) {
        this.killEffect = var1;
    }

    public void clear() {
        if (IMinecraft.mc.world != null) {
            for (int i : this.set2) {
                Entity entity = IMinecraft.mc.world.getEntityById(i);
                if (entity != null) {
                    entity.setInvisible(false);
                }
            }
        }

        this.set2.clear();
        this.list.clear();
        this.set.clear();
    }

    public void scan(float var1, Predicate<LivingEntity> var2) {
        this.set.removeIf(var1x -> {
            Entity entity1 = IMinecraft.mc.world.getEntityById(var1x);
            if (entity1 instanceof LivingEntity livingentity1 && livingentity1.isDead()) {
                return false;
            }

            if (this.set2.remove(var1x) && entity1 != null) {
                entity1.setInvisible(false);
            }

            return true;
        });
        if (var2 != null) {
            for (Entity entity : IMinecraft.mc.world.getEntities()) {
                if (entity instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity)entity;
                    if (livingentity.isDead() && !this.set.contains(livingentity.getId()) && var2.test(livingentity)) {
                        if (livingentity.deathTime > 3) {
                            this.priv_rhy(livingentity);
                        } else {
                            this.spawn(livingentity, var1);
                        }
                    }
                }
            }
        }
    }

    public void render(RenderEvent var1) {
        long i = System.currentTimeMillis();
        float f = this.killEffect.duration.getValue() * 1000.0F;
        float f1 = 2050.0F;
        this.list.removeIf(var4x -> (float)(i - var4x.born()) > (var4x.coins().isEmpty() ? f : f1));
        if (!this.list.isEmpty()) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            this.priv_xhy(matrix4f, vec3d, i, f);
            this.priv_phy(matrix4f, vec3d, i, var1.getTickDelta());
            boolean flag = this.killEffect.throughWalls.getValue();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);

            for (KillCubes.Data_mg killcubes$data_mg : this.list) {
                float f2 = Math.min(1.0F, (float)(i - killcubes$data_mg.born()) / f);
                if (killcubes$data_mg.style().equals("Black Hole")) {
                    this.priv_vhy(immediate, matrix4f, camera, killcubes$data_mg, f2, i, flag);
                }

                if (killcubes$data_mg.ghost() != null) {
                    this.priv_uhy(immediate, matrix4f, vec3d, killcubes$data_mg, f2, flag);
                }
            }

            float f28 = (float)Math.toRadians((double)camera.getYaw());
            float f29 = (float)Math.toRadians((double)camera.getPitch());
            float f30 = MathHelper.cos((double)f29);
            float f3 = MathHelper.sin((double)f29);
            float f4 = MathHelper.cos((double)f28);
            float f5 = MathHelper.sin((double)f28);
            float f6 = -f4;
            float f7 = -f5;
            float f8 = f5 * f3;
            float f9 = -f30;
            float f10 = -f4 * f3;
            float f11 = this.killEffect.power.getValue();
            float f12 = this.killEffect.hold.getValue();
            float f13 = 0.028F * this.killEffect.particleSize.getValue();
            boolean flag1 = this.killEffect.glow.getValue();
            float f14 = f / 1000.0F;
            Vector3f vector3f = new Vector3f();

            for (KillCubes.Data_mg killcubes$data_mg1 : this.list) {
                float f15 = Math.min(1.0F, (float)(i - killcubes$data_mg1.born()) / f);
                float f16 = (float)(killcubes$data_mg1.origin().x - vec3d.x);
                float f17 = (float)(killcubes$data_mg1.origin().y - vec3d.y);
                float f18 = (float)(killcubes$data_mg1.origin().z - vec3d.z);
                if (killcubes$data_mg1.ghost() != null) {
                    this.priv_ehy(immediate.getBuffer(flag ? RENDER_LAYER_2 : RENDER_LAYER), matrix4f, killcubes$data_mg1, f16, f17, f18, f15, f11, i, flag1);
                }

                boolean flag2 = killcubes$data_mg1.style().equals("Ashes");
                if (!killcubes$data_mg1.dots().isEmpty()) {
                    VertexConsumer vertexconsumer = immediate.getBuffer(
                        flag2 ? (flag ? LightPipeline.FILL_XRAY : LightPipeline.FILL) : (flag ? RENDER_LAYER_2 : RENDER_LAYER)
                    );

                    for (KillCubes.Dot killcubes$dot : killcubes$data_mg1.dots()) {
                        float f19 = flag2
                            ? Math.min(0.82F, f12 * 0.4F + killcubes$dot.heightFrac() * 0.57F + killcubes$dot.phase() * 0.07F)
                            : f12 * 0.4F + killcubes$dot.phase() * 0.25F;
                        float f20 = flag2 ? 1.0F : 0.72F;
                        float f21 = MathHelper.clamp((f15 - f19) / Math.max(0.05F, f20 - f19), 0.0F, 1.0F);
                        float f22 = f21 * f14 * (1.0F - f19);
                        priv_yhy(killcubes$data_mg1.style(), killcubes$dot, killcubes$data_mg1.height(), f22, f21, f11, vector3f);
                        if (flag2 && vector3f.y < killcubes$data_mg1.ground() + 0.02F) {
                            vector3f.y = killcubes$data_mg1.ground() + 0.02F;
                        }

                        float f23 = flag2
                            ? 1.0F - LightPipeline.smoothstep((f21 - 0.35F) / 0.65F)
                            : 0.42F * (1.0F - LightPipeline.smoothstep((f21 - 0.88F) / 0.12F));
                        if (!(f23 <= 0.01F)) {
                            double d0 = (double)(f13 * killcubes$dot.size() * (1.0F + f21 * 0.4F));
                            float f24 = 0.75F + 0.25F * (float)Math.sin((double)i * 0.012 + (double)(killcubes$dot.phase() * 40.0F));
                            int j = this.killEffect
                                .particleColor(killcubes$dot.heightFrac() * 0.8F + killcubes$dot.phase() * 0.2F + f15 * 0.3F, killcubes$data_mg1.id());
                            if (flag2 && f15 >= f19) {
                                j = f21 < 0.22F
                                    ? ColorUtil.interpolateColor(j, -26052, LightPipeline.smoothstep(f21 / 0.08F))
                                    : ColorUtil.interpolateColor(-26052, -11909564, LightPipeline.smoothstep((f21 - 0.22F) / 0.2F));
                                d0 *= 1.25;
                                d0 *= 1.0 - (double)f21 * 0.6;
                            }

                            float f25 = f16 + vector3f.x;
                            float f26 = f17 + vector3f.y;
                            float f27 = f18 + vector3f.z;
                            if (flag1 && (!flag2 || f21 > 0.0F && f21 < 0.4F)) {
                                priv_aahy(
                                    vertexconsumer,
                                    matrix4f,
                                    f25,
                                    f26,
                                    f27,
                                    d0 * 3.2,
                                    f6,
                                    f7,
                                    f8,
                                    f9,
                                    f10,
                                    ColorUtil.reAlphaInt(j, Math.round(f23 * 0.22F * f24 * 255.0F)),
                                    6
                                );
                            }

                            priv_aahy(
                                vertexconsumer,
                                matrix4f,
                                f25,
                                f26,
                                f27,
                                d0,
                                f6,
                                f7,
                                f8,
                                f9,
                                f10,
                                ColorUtil.reAlphaInt(ColorUtil.interpolateColor(j, -1, flag2 ? 0.0F : 0.15F), Math.round(f23 * (flag2 ? 1.0F : f24) * 255.0F)),
                                5
                            );
                        }
                    }
                }
            }

            immediate.draw();
        }
    }

    public boolean isCaptured(LivingEntity var1) {
        return this.set.contains(var1.getId());
    }

    private void priv_xhy(Matrix4f var1, Vec3d var2, long var3, float var5) {
        boolean flag = false;

        for (KillCubes.Data_mg killcubes$data_mg : this.list) {
            if (!killcubes$data_mg.cubes().isEmpty()) {
                flag = true;
                break;
            }
        }

        if (flag) {
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER_3);
            Vector3f vector3f = new Vector3f();
            Quaternionf quaternionf = new Quaternionf();
            Vector3f[] avector3f = new Vector3f[8];

            for (int i = 0; i < 8; i++) {
                avector3f[i] = new Vector3f();
            }

            for (KillCubes.Data_mg killcubes$data_mg1 : this.list) {
                if (!killcubes$data_mg1.cubes().isEmpty()) {
                    float f = (float)(var3 - killcubes$data_mg1.born()) / 1000.0F;
                    float f1 = Math.min(1.0F, (float)(var3 - killcubes$data_mg1.born()) / var5);
                    float f2 = f1 < 0.7F ? 1.0F : 1.0F - (f1 - 0.7F) / 0.3F;
                    if (!(f2 <= 0.01F)) {
                        float f3 = (float)(killcubes$data_mg1.origin().x - var2.x);
                        float f4 = (float)(killcubes$data_mg1.origin().y - var2.y);
                        float f5 = (float)(killcubes$data_mg1.origin().z - var2.z);

                        for (KillCubes.Cube killcubes$cube : killcubes$data_mg1.cubes()) {
                            float f6 = Math.max(0.0F, f - killcubes$cube.delay());
                            float f7 = priv_mhy(killcubes$cube);
                            float f8 = Math.min(f6, f7);
                            vector3f.set(
                                killcubes$cube.pos().x + killcubes$cube.vel().x * f8,
                                killcubes$cube.pos().y + killcubes$cube.vel().y * f8 - 4.9F * f8 * f8,
                                killcubes$cube.pos().z + killcubes$cube.vel().z * f8
                            );
                            if (f6 > f7) {
                                float f9 = f6 - f7;
                                float f10 = Math.abs(killcubes$cube.vel().y - 9.8F * f7);
                                float f11 = 0.22F;
                                if (f9 < f11) {
                                    vector3f.y = killcubes$cube.rest()
                                        + MathHelper.sin((double)(f9 / f11 * (float) Math.PI)) * Math.min(0.12F, f10 * 0.015F);
                                } else {
                                    vector3f.y = killcubes$cube.rest();
                                }
                            }

                            float f12 = f6 <= 0.0F ? 0.0F : killcubes$cube.spin() * f8;
                            quaternionf.identity().rotateAxis(f12, killcubes$cube.axis().x, killcubes$cube.axis().y, killcubes$cube.axis().z);
                            float f13 = killcubes$cube.size() * 0.5F * (f1 < 0.7F ? 1.0F : 0.4F + 0.6F * f2);
                            int j = this.killEffect.particleColor(killcubes$cube.heightFrac() * 0.8F + killcubes$cube.phase() * 0.2F, killcubes$data_mg1.id());
                            priv_nhy(vertexconsumer, var1, f3 + vector3f.x, f4 + vector3f.y, f5 + vector3f.z, f13, quaternionf, avector3f, j, f2);
                        }
                    }
                }
            }

            immediate.draw();
        }
    }

    private void priv_rhy(LivingEntity var1) {
        this.set.add(var1.getId());
        if (this.killEffect.hideBody.getValue() && !var1.isInvisible()) {
            var1.setInvisible(true);
            this.set2.add(var1.getId());
        }
    }

    private void priv_vhy(Immediate var1, Matrix4f var2, Camera var3, KillCubes.Data_mg var4, float var5, long var6, boolean var8) {
        Vec3d vec3d = var3.getCameraPos();
        Vec3d vec3d1 = var4.origin().add(0.0, (double)priv_fhy(var4.height()), 0.0);
        float f = (float)(vec3d1.x - vec3d.x);
        float f1 = (float)(vec3d1.y - vec3d.y);
        float f2 = (float)(vec3d1.z - vec3d.z);
        float f3 = this.killEffect.power.getValue();
        int i = this.killEffect.particleColor(0.2F, var4.id());
        Vector3f vector3f = var3.getRotation().transform(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f vector3f1 = var3.getRotation().transform(new Vector3f(0.0F, 1.0F, 0.0F));
        float f4 = LightPipeline.smoothstep(var5 / 0.18F) * (1.0F - LightPipeline.smoothstep((var5 - 0.72F) / 0.07999998F));
        if (f4 > 0.01F) {
            float f5 = 0.44F * f3 * f4;
            VertexConsumer vertexconsumer = var1.getBuffer(RENDER_LAYER_3);

            for (int j = 0; j < 64; j++) {
                vertexconsumer.vertex(var2, f, f1, f2).color(-16777216);
                vertexconsumer.vertex(var2, f, f1, f2).color(-16777216);

                for (int k = 0; k < 2; k++) {
                    float f6 = (float) (Math.PI * 2) * (float)(j + k) / 64.0F;
                    float f7 = MathHelper.cos((double)f6) * f5;
                    float f8 = MathHelper.sin((double)f6) * f5;
                    vertexconsumer.vertex(
                            var2, f + vector3f.x * f7 + vector3f1.x * f8, f1 + vector3f.y * f7 + vector3f1.y * f8, f2 + vector3f.z * f7 + vector3f1.z * f8
                        )
                        .color(-16777216);
                }
            }

            VertexConsumer vertexconsumer1 = var1.getBuffer(var8 ? RENDER_LAYER_2 : RENDER_LAYER);
            float f12 = (float)(var6 % 100000L) / 1000.0F * 5.0F;

            for (int l = 0; l < FLOAT_VALUES.length - 1; l++) {
                for (int i1 = 0; i1 < 64; i1++) {
                    priv_ohy(vertexconsumer1, var2, f, f1, f2, f5, l, i1, f12, f4, i);
                    priv_ohy(vertexconsumer1, var2, f, f1, f2, f5, l + 1, i1, f12, f4, i);
                    priv_ohy(vertexconsumer1, var2, f, f1, f2, f5, l + 1, i1 + 1, f12, f4, i);
                    priv_ohy(vertexconsumer1, var2, f, f1, f2, f5, l, i1 + 1, f12, f4, i);
                }
            }

            this.priv_ghy(f, f1, f2, vector3f, vector3f1, f5 * 1.04F, 0.022F * f3, f4);
            this.lightPipeline.drawLight(var1, var2, i, 1.0F, var8);
        }

        float f9 = (var5 - 0.72F) / 0.27999997F;
        if (!(f9 <= 0.0F) && !(f9 >= 1.0F)) {
            float f10 = 1.0F - (1.0F - f9) * (1.0F - f9) * (1.0F - f9);
            this.priv_ghy(f, f1, f2, vector3f, vector3f1, 0.1F + f10 * 2.8F * f3, 0.05F * (1.0F - f9) + 0.005F, (1.0F - f9) * (1.0F - f9));
            this.lightPipeline.drawLight(var1, var2, i, 1.0F, var8);
            float f11 = Math.max(0.0F, 1.0F - f9 * 2.2F);
            if (f11 > 0.0F) {
                BillboardPipeline.draw(
                    var1,
                    var2,
                    IDENTIFIER,
                    var3,
                    vec3d,
                    vec3d1,
                    (1.2F + f10 * 2.4F) * f3,
                    0.0F,
                    ColorUtil.replAlpha(ColorUtil.interpolateColor(i, -1, 0.6F), LightPipeline.toByte(f11 * f11)),
                    !var8
                );
            }
        }
    }

    private void priv_khy(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, List<KillCubes.Cube> var8) {
        List<KillCubes.Piece> listx = this.priv_shy(var1);
        float f = 0.0F;

        for (KillCubes.Piece killcubes$piece : listx) {
            f += Math.abs(
                (killcubes$piece.maxX() - killcubes$piece.minX())
                    * (killcubes$piece.maxY() - killcubes$piece.minY())
                    * (killcubes$piece.maxZ() - killcubes$piece.minZ())
            );
        }

        float f13 = Math.max(0.11F * this.killEffect.cubeSize.getValue(), (float)Math.cbrt((double)(f / 700.0F)));
        float f14 = this.killEffect.power.getValue();
        String s = this.killEffect.collapseWave.getValue();
        float f1 = Math.max(0.5F, var1.getWidth() * 1.4F) * (0.8F + 0.4F * f14);

        for (KillCubes.Piece killcubes$piece1 : listx) {
            int i = Math.max(1, Math.round(Math.abs(killcubes$piece1.maxX() - killcubes$piece1.minX()) / f13));
            int j = Math.max(1, Math.round(Math.abs(killcubes$piece1.maxY() - killcubes$piece1.minY()) / f13));
            int k = Math.max(1, Math.round(Math.abs(killcubes$piece1.maxZ() - killcubes$piece1.minZ()) / f13));

            for (int l = 0; l < i; l++) {
                for (int i1 = 0; i1 < j; i1++) {
                    for (int j1 = 0; j1 < k; j1++) {
                        if (var8.size() >= 700) {
                            return;
                        }

                        Vector3f vector3f = killcubes$piece1.point(((float)l + 0.5F) / (float)i, ((float)i1 + 0.5F) / (float)j, ((float)j1 + 0.5F) / (float)k);
                        float f2 = vector3f.y;
                        Vector3f vector3f1 = new Vector3f(vector3f.x * var4 + vector3f.z * var6, f2, vector3f.x * var5 + vector3f.z * var7);
                        float f3 = MathHelper.clamp(f2 / var2, 0.0F, 1.0F);
                        float f4 = this.random.nextFloat();

                        float f5 = switch (s) {
                            case "Top down" -> (1.0F - f3) * 0.55F + f4 * 0.08F;
                            case "All at once" -> f4 * 0.06F;
                            default -> f3 * 0.55F + f4 * 0.08F;
                        };
                        float f6 = vector3f1.x + (this.random.nextFloat() - 0.5F) * 0.3F;
                        float f15 = vector3f1.z + (this.random.nextFloat() - 0.5F) * 0.3F;
                        float f7 = Math.max(0.05F, (float)Math.sqrt((double)(f6 * f6 + f15 * f15)));
                        float f8 = (0.4F + this.random.nextFloat() * 0.9F) * f14;
                        Vector3f vector3f2 = new Vector3f(f6 / f7 * f8, (0.3F + this.random.nextFloat() * 1.2F) * f14, f15 / f7 * f8);
                        Vector3f vector3f3 = new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.5F);
                        if (vector3f3.lengthSquared() < 1.0E-4F) {
                            vector3f3.set(0.0F, 1.0F, 0.0F);
                        }

                        vector3f3.normalize();
                        float f9 = Math.min(f1, f7 * 0.6F + f8 * 0.35F);
                        float f10 = Math.max(0.0F, 1.0F - f9 / f1) * var2 * 0.22F * this.random.nextFloat();
                        float f11 = f13 * (0.82F + this.random.nextFloat() * 0.12F);
                        float f12 = Math.max(var3, -8.0F) + f11 * 0.5F + f10;
                        var8.add(
                            new KillCubes.Cube(
                                vector3f1,
                                vector3f2,
                                vector3f3,
                                (2.0F + this.random.nextFloat() * 6.0F) * (this.random.nextBoolean() ? 1.0F : -1.0F),
                                f5,
                                f12,
                                f11,
                                f3,
                                f4
                            )
                        );
                    }
                }
            }
        }
    }

    private float priv_zhy(LivingEntity var1, Vec3d var2) {
        BlockHitResult blockhitresult = IMinecraft.mc
            .world
            .raycast(new RaycastContext(var2.add(0.0, 0.5, 0.0), var2.subtract(0.0, 8.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, var1));
        return blockhitresult.getType() == Type.MISS ? -8.0F : (float)(blockhitresult.getPos().y - var2.y);
    }

    private void priv_dhy(float var1, List<KillCubes.Coin> var2) {
        float f = this.killEffect.power.getValue();
        int i = MathHelper.clamp(Math.round(10.0F * this.killEffect.density.getValue()), 4, 30);

        for (int j = 0; j < i; j++) {
            float f1 = this.random.nextFloat() * (float) (Math.PI * 2);
            float f2 = (0.8F + this.random.nextFloat() * 1.4F) * f;
            Vector3f vector3f = new Vector3f(0.0F, var1 * (0.35F + this.random.nextFloat() * 0.4F), 0.0F);
            Vector3f vector3f1 = new Vector3f(
                MathHelper.cos((double)f1) * f2, (3.2F + this.random.nextFloat() * 2.2F) * f, MathHelper.sin((double)f1) * f2
            );
            var2.add(
                new KillCubes.Coin(
                    vector3f, vector3f1, (9.0F + this.random.nextFloat() * 8.0F) * (this.random.nextBoolean() ? 1.0F : -1.0F), this.random.nextFloat()
                )
            );
        }
    }

    private List<KillCubes.Piece> priv_shy(LivingEntity var1) {
        float f = Math.max(0.5F, var1.getHeight());
        float f1 = Math.max(0.2F, var1.getWidth() * 0.5F);
        float f2 = f * 0.417F;
        float f3 = f * 0.834F;
        float f4 = f1 * 0.83F;
        float f5 = f1 * 0.55F;
        float f6 = f4 * 0.25F;
        float f7 = (f3 - f2) * 1.25F;
        float f8 = var1.isInSneakingPose() ? f * 0.12F : 0.0F;
        float f9 = MathHelper.clamp(var1.limbAnimator.getSpeed(), 0.0F, 1.0F);
        float f10 = var1.limbAnimator.getAnimationProgress();
        float f11 = MathHelper.sin((double)(f10 * 0.6662F)) * f9 * 0.9F;
        float f12 = MathHelper.sin((double)(f10 * 0.6662F)) * 1.4F * f9;
        ArrayList arraylist = new ArrayList();
        arraylist.add(new KillCubes.Piece(-f4, f2 - f8, -f5, f4, f3 - f8, f5));
        arraylist.add(new KillCubes.Piece(-f4, f3 - f8, -f4, f4, f - f8 * 0.4F, f4));
        arraylist.add(new KillCubes.Piece(f4, f3 - f7 - f8, -f6, f4 + f6 * 2.0F, f3 + f6 - f8, f6, f3 - f8, 0.0F, -f11));
        arraylist.add(new KillCubes.Piece(-f4 - f6 * 2.0F, f3 - f7 - f8, -f6, -f4, f3 + f6 - f8, f6, f3 - f8, 0.0F, f11));
        arraylist.add(new KillCubes.Piece(0.0F, 0.0F, -f5 * 0.8F, f4, f2, f5 * 0.8F, f2, 0.0F, -f12));
        arraylist.add(new KillCubes.Piece(-f4, 0.0F, -f5 * 0.8F, 0.0F, f2, f5 * 0.8F, f2, 0.0F, f12));
        return arraylist;
    }

    private static boolean priv_qhy(KillCubes.Coin var0, float var1, float var2, Vector3f var3) {
        float f = Math.max(var1, -8.0F) + 0.03F;
        float f1 = var0.vel().y;
        float f2 = var0.pos().y - f;
        float f3 = (f1 + (float)Math.sqrt((double)(f1 * f1 + 19.6F * Math.max(0.0F, f2)))) / 9.8F;
        float f4 = 0.35F * Math.abs(f1 - 9.8F * f3);
        float f5 = 2.0F * f4 / 9.8F;
        float f6 = Math.min(var2, f3 + f5);
        float f7 = Math.min(f6, f3) + Math.max(0.0F, f6 - f3) * 0.35F;
        var3.set(var0.pos().x + var0.vel().x * f7, f, var0.pos().z + var0.vel().z * f7);
        if (f6 < f3) {
            var3.y = var0.pos().y + f1 * f6 - 4.9F * f6 * f6;
        } else if (f6 < f3 + f5) {
            float f8 = f6 - f3;
            var3.y = f + f4 * f8 - 4.9F * f8 * f8;
        }

        return var2 <= f3 + f5;
    }

    private void priv_phy(Matrix4f var1, Vec3d var2, long var3, float var5) {
        boolean flag = false;

        for (KillCubes.Data_mg killcubes$data_mg : this.list) {
            if (!killcubes$data_mg.coins().isEmpty()) {
                flag = true;
                break;
            }
        }

        if (flag && IMinecraft.mc.player != null) {
            Vec3d vec3d = IMinecraft.mc.player.getLerpedPos(var5).add(0.0, (double)IMinecraft.mc.player.getStandingEyeHeight() * 0.7, 0.0);
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER_3);
            Vector3f vector3f = new Vector3f();

            for (KillCubes.Data_mg killcubes$data_mg1 : this.list) {
                if (!killcubes$data_mg1.coins().isEmpty()) {
                    float f = (float)(var3 - killcubes$data_mg1.born()) / 1000.0F;
                    float f1 = (float)(killcubes$data_mg1.origin().x - var2.x);
                    float f2 = (float)(killcubes$data_mg1.origin().y - var2.y);
                    float f3 = (float)(killcubes$data_mg1.origin().z - var2.z);
                    float f4 = (float)(vec3d.x - killcubes$data_mg1.origin().x);
                    float f5 = (float)(vec3d.y - killcubes$data_mg1.origin().y);
                    float f6 = (float)(vec3d.z - killcubes$data_mg1.origin().z);

                    for (KillCubes.Coin killcubes$coin : killcubes$data_mg1.coins()) {
                        float f7 = 1.25F + killcubes$coin.phase() * 0.35F;
                        float f8 = Math.min(f, f7);
                        boolean flag1 = priv_qhy(killcubes$coin, killcubes$data_mg1.ground(), f8, vector3f);
                        float f9 = 1.0F;
                        if (f > f7) {
                            float f10 = (f - f7) / 0.45F;
                            if (f10 >= 1.0F) {
                                continue;
                            }

                            float f11 = f10 * f10;
                            vector3f.set(
                                MathHelper.lerp(f11, vector3f.x, f4),
                                MathHelper.lerp(f11, vector3f.y, f5) + MathHelper.sin((double)(f10 * (float) Math.PI)) * 0.6F,
                                MathHelper.lerp(f11, vector3f.z, f6)
                            );
                            f9 = 1.0F - 0.6F * f11;
                            flag1 = true;
                        }

                        float f12 = flag1 ? killcubes$coin.spin() * f : killcubes$coin.spin() * f8 * 0.2F;
                        priv_why(vertexconsumer, var1, f1 + vector3f.x, f2 + vector3f.y, f3 + vector3f.z, f12, !flag1, 0.1F * f9);
                    }
                }
            }

            immediate.draw();
        }
    }

    private void priv_ehy(
        VertexConsumer var1, Matrix4f var2, KillCubes.Data_mg var3, float var4, float var5, float var6, float var7, float var8, long var9, boolean var11
    ) {
        KillCubes.Ghost killcubes$ghost = var3.ghost();
        float f = 1.0F - (1.0F - var7) * (1.0F - var7);
        float f1 = f * 2.6F * var8;
        float f2 = f * 0.35F * var8;
        float f3 = MathHelper.sin((double)(var7 * 7.0F + (float)var3.id())) * 0.08F * var7;
        float f4 = 1.0F + 0.18F * f;
        float f5 = 0.85F + 0.15F * MathHelper.sin((double)((float)var9 * 0.02F + (float)var3.id() * 3.0F));
        float f6 = (float)Math.pow((double)(1.0F - var7), 1.2) * f5;
        if (!(f6 <= 0.01F)) {
            float f7 = var4 + killcubes$ghost.driftX() * f2 + f3;
            float f8 = var5 + f1;
            float f9 = var6 + killcubes$ghost.driftZ() * f2 - f3;
            float f10 = var3.height() * 0.5F;
            Vector3f[] avector3f = new Vector3f[8];
            float[] afloat = new float[8];

            for (KillCubes.Piece killcubes$piece : killcubes$ghost.pieces()) {
                for (int i = 0; i < 8; i++) {
                    Vector3f vector3f = killcubes$piece.point((i & 1) == (i >> 1 & 1) ? 0.0F : 1.0F, i < 4 ? 0.0F : 1.0F, (i & 2) == 0 ? 0.0F : 1.0F);
                    float f11 = vector3f.x * killcubes$ghost.sinYaw() + vector3f.z * killcubes$ghost.sinFwd();
                    float f12 = vector3f.x * killcubes$ghost.cosYaw() + vector3f.z * killcubes$ghost.cosFwd();
                    afloat[i] = 1.0F - (1.0F - LightPipeline.smoothstep(vector3f.y / var3.height() * 1.6F)) * LightPipeline.smoothstep(var7 * 5.0F);
                    avector3f[i] = new Vector3f(f7 + f11 * f4, f8 + f10 + (vector3f.y - f10) * f4, f9 + f12 * f4);
                }

                int j = this.killEffect.particleColor(killcubes$piece.maxY() / Math.max(0.01F, var3.height()), var3.id());
                int k = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(j, -1, 0.1F), Math.round(f6 * 34.0F));
                priv_ihy(var1, var2, avector3f, afloat, k);
                if (var11) {
                    int l = ColorUtil.reAlphaInt(j, Math.round(f6 * 14.0F));
                    float f13 = 1.12F;
                    Vector3f vector3f1 = new Vector3f();

                    for (Vector3f vector3f2 : avector3f) {
                        vector3f1.add(vector3f2);
                    }

                    vector3f1.div(8.0F);

                    for (Vector3f vector3f3 : avector3f) {
                        vector3f3.sub(vector3f1).mul(f13).add(vector3f1);
                    }

                    priv_ihy(var1, var2, avector3f, afloat, l);
                }
            }
        }
    }

    private static void priv_ohy(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, float var9, int var10
    ) {
        float f = (float) (Math.PI * 2) * (float)var7 / 64.0F;
        float f1 = var5 * FLOAT_VALUES[var6];
        float f2 = 0.68F + 0.32F * MathHelper.sin((double)(f * 3.0F + var8 - FLOAT_VALUES[var6] * 2.6F));
        float f3 = MathHelper.cos((double)f) * f1;
        float f4 = MathHelper.sin((double)f) * f1;
        int i = ColorUtil.interpolateColor(-1, var10, Math.min(1.0F, (float)var6 * 0.45F));
        var0.vertex(var1, var2 + f3, var3 + f4 * MathHelper.sin(0.38F), var4 + f4 * MathHelper.cos(0.38F))
            .color(ColorUtil.reAlphaInt(i, LightPipeline.toByte(FLOAT_VALUES_2[var6] * f2 * var9 * 0.8F)));
    }

    private static void priv_why(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, boolean var6, float var7) {
        byte b0 = 10;
        float f = var7 * 0.22F;
        float f1 = MathHelper.cos((double)var5);
        float f2 = MathHelper.sin((double)var5);
        Vector3f vector3f = var6 ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(f1, 0.0F, f2);
        Vector3f vector3f1 = var6 ? new Vector3f(f1, 0.0F, f2) : new Vector3f(-f2, 0.0F, f1);
        Vector3f vector3f2 = var6 ? new Vector3f(-f2, 0.0F, f1) : new Vector3f(0.0F, 1.0F, 0.0F);
        float f3 = var6 ? var3 + f : var3;
        float f4 = 0.6F + 0.4F * Math.abs(vector3f.x * 0.4F + vector3f.y * 0.8F + vector3f.z * 0.45F);
        int i = priv_lhy(-14278, f4);
        int j = priv_lhy(-4620522, 0.85F);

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
                var0.vertex(var1, var2 + f11, f3 + f12, var4 + f13).color(i);
                var0.vertex(
                        var1, var2 + f11 + vector3f1.x * f7 + vector3f2.x * f8, f3 + f12 + vector3f2.y * f8, var4 + f13 + vector3f1.z * f7 + vector3f2.z * f8
                    )
                    .color(i);
                var0.vertex(
                        var1,
                        var2 + f11 + vector3f1.x * f9 + vector3f2.x * f10,
                        f3 + f12 + vector3f2.y * f10,
                        var4 + f13 + vector3f1.z * f9 + vector3f2.z * f10
                    )
                    .color(i);
                var0.vertex(var1, var2 + f11, f3 + f12, var4 + f13).color(i);
            }

            float f14 = vector3f.x * f;
            float f15 = vector3f.y * f;
            float f16 = vector3f.z * f;
            var0.vertex(
                    var1, var2 + f14 + vector3f1.x * f7 + vector3f2.x * f8, f3 + f15 + vector3f2.y * f8, var4 + f16 + vector3f1.z * f7 + vector3f2.z * f8
                )
                .color(j);
            var0.vertex(
                    var1, var2 - f14 + vector3f1.x * f7 + vector3f2.x * f8, f3 - f15 + vector3f2.y * f8, var4 - f16 + vector3f1.z * f7 + vector3f2.z * f8
                )
                .color(j);
            var0.vertex(
                    var1, var2 - f14 + vector3f1.x * f9 + vector3f2.x * f10, f3 - f15 + vector3f2.y * f10, var4 - f16 + vector3f1.z * f9 + vector3f2.z * f10
                )
                .color(j);
            var0.vertex(
                    var1, var2 + f14 + vector3f1.x * f9 + vector3f2.x * f10, f3 + f15 + vector3f2.y * f10, var4 + f16 + vector3f1.z * f9 + vector3f2.z * f10
                )
                .color(j);
        }
    }

    private static int priv_lhy(int var0, float var1) {
        int i = Math.min(255, Math.round((float)(var0 >> 16 & 0xFF) * var1));
        int j = Math.min(255, Math.round((float)(var0 >> 8 & 0xFF) * var1));
        int k = Math.min(255, Math.round((float)(var0 & 0xFF) * var1));
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private static float priv_mhy(KillCubes.Cube var0) {
        float f = var0.pos().y - var0.rest();
        if (f <= 0.0F) {
            return 0.0F;
        } else {
            float f1 = var0.vel().y;
            return (f1 + (float)Math.sqrt((double)(f1 * f1 + 19.6F * f))) / 9.8F;
        }
    }

    private static void priv_ihy(VertexConsumer var0, Matrix4f var1, Vector3f[] var2, float[] var3, int var4) {
        int i = var4 >>> 24;

        for (int[] aint : INT_VALUES) {
            for (int j : aint) {
                Vector3f vector3f = var2[j];
                var0.vertex(var1, vector3f.x, vector3f.y, vector3f.z).color(ColorUtil.reAlphaInt(var4, Math.round((float)i * var3[j])));
            }
        }
    }

    private void priv_uhy(Immediate var1, Matrix4f var2, Vec3d var3, KillCubes.Data_mg var4, float var5, boolean var6) {
        float f = 1.0F - (1.0F - var5) * (1.0F - var5);
        float f1 = LightPipeline.smoothstep(var5 * 8.0F) * (float)Math.pow((double)(1.0F - var5), 1.1);
        float f2 = this.killEffect.power.getValue();
        float f3 = Math.max(0.3F, var4.height() * 0.28F);
        float f4 = (float)(var4.origin().y - var3.y) + f * 2.6F * f2 - var4.height() * 0.45F * f;

        for (int i = 0; i < 4; i++) {
            this.lightPipeline.begin(26);

            for (int j = 0; j < 26; j++) {
                float f5 = (float)j / 25.0F;
                float f6 = f5 * 4.4F + var5 * 8.0F + (float)i * (float) (Math.PI * 2) / 4.0F;
                float f7 = f3 * (1.5F - 0.7F * f5) * (0.6F + 0.4F * MathHelper.sin((double)(f5 * (float) Math.PI)));
                this.lightPipeline
                    .add(
                        (float)(var4.origin().x - var3.x) + MathHelper.cos((double)f6) * f7,
                        f4 + f5 * var4.height() * 1.1F,
                        (float)(var4.origin().z - var3.z) + MathHelper.sin((double)f6) * f7,
                        0.018F * (0.3F + f5),
                        MathHelper.sin((double)(f5 * (float) Math.PI)) * f1
                    );
            }

            this.lightPipeline.drawLight(var1, var2, this.killEffect.particleColor((float)i / 4.0F, var4.id()), 1.0F, var6);
        }
    }

    private static void priv_aahy(
        VertexConsumer var0,
        Matrix4f var1,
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
                var0.vertex(var1, var2, var3, var4).color(var12);
                var0.vertex(var1, f, f1, f2).color(var12);
                var0.vertex(var1, f5, f6, f7).color(var12);
                var0.vertex(var1, var2, var3, var4).color(var12);
            }

            f = f5;
            f1 = f6;
            f2 = f7;
        }
    }

    private static void priv_yhy(String var0, KillCubes.Dot var1, float var2, float var3, float var4, float var5, Vector3f var6) {
        Vector3f vector3f = var1.pos();
        Vector3f vector3f1 = var1.vel();
        if (var0.equals("Black Hole")) {
            float f7 = MathHelper.sqrt(vector3f.x * vector3f.x + vector3f.z * vector3f.z);
            float f8 = MathHelper.sin((double)(var4 * (float) Math.PI)) * (0.6F + var1.phase() * 0.7F) * var5;
            float f2 = f7 * (1.0F - var4) + f8;
            float f3 = (float)MathHelper.atan2((double)vector3f.z, (double)vector3f.x) + var4 * var4 * 8.0F;
            float f4 = MathHelper.cos((double)f3) * f2;
            float f5 = MathHelper.sin((double)f3) * f2;
            float f6 = LightPipeline.smoothstep(var4 * 1.5F);
            var6.set(f4, MathHelper.lerp(f6, vector3f.y, priv_fhy(var2) + f5 * MathHelper.sin(0.38F)), f5);
        } else {
            float f = MathHelper.sin((double)(var3 * 3.0F + var1.phase() * (float) (Math.PI * 2))) * var4 * 0.18F;
            float f1 = var3 * var3 * (0.35F + var1.phase() * 0.45F) * var5;
            var6.set(
                vector3f.x + vector3f1.x * var3 * 0.2F * var5 + f + f1 * 0.8F,
                vector3f.y + var3 * (0.35F + var1.phase() * 0.6F) * var5,
                vector3f.z + vector3f1.z * var3 * 0.2F * var5 - f + f1 * 0.6F
            );
        }
    }

    private static void priv_nhy(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, Quaternionf var6, Vector3f[] var7, int var8, float var9
    ) {
        for (int i = 0; i < 8; i++) {
            float f = (i & 1) == (i >> 1 & 1) ? -var5 : var5;
            float f1 = i < 4 ? -var5 : var5;
            float f2 = (i & 2) == 0 ? -var5 : var5;
            var6.transform(var7[i].set(f, f1, f2)).add(var2, var3, var4);
        }

        int i1 = Math.round(var9 * 255.0F);

        for (int j1 = 0; j1 < 6; j1++) {
            float f3 = FLOAT_VALUES_3[j1];
            int k1 = Math.round((float)(var8 >> 16 & 0xFF) * f3);
            int j = Math.round((float)(var8 >> 8 & 0xFF) * f3);
            int k = Math.round((float)(var8 & 0xFF) * f3);

            for (int l : INT_VALUES[j1]) {
                Vector3f vector3f = var7[l];
                var0.vertex(var1, vector3f.x, vector3f.y, vector3f.z).color(k1, j, k, i1);
            }
        }
    }

    private static float priv_fhy(float var0) {
        return Math.max(0.6F, var0 * 0.6F);
    }

    private void priv_ghy(float var1, float var2, float var3, Vector3f var4, Vector3f var5, float var6, float var7, float var8) {
        this.lightPipeline.begin(65);

        for (int i = 0; i <= 64; i++) {
            float f = (float) (Math.PI * 2) * (float)i / 64.0F;
            float f1 = MathHelper.cos((double)f) * var6;
            float f2 = MathHelper.sin((double)f) * var6;
            this.lightPipeline.add(var1 + var4.x * f1 + var5.x * f2, var2 + var4.y * f1 + var5.y * f2, var3 + var4.z * f1 + var5.z * f2, var7, var8);
        }
    }

    private static RenderLayer priv_hhy(String var0, DepthTestFunction var1) {
        RenderPipeline renderpipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(var1)
                .withDepthWrite(false)
                .withBlend(BLEND_FUNCTION)
                .build()
        );
        return RenderLayer.of(var0, RenderSetup.builder(renderpipeline).translucent().expectedBufferSize(1048576).build());
    }

    public void spawn(LivingEntity var1, float var2) {
        this.priv_rhy(var1);
        Vec3d vec3d = var1.getLerpedPos(var2);
        float f = Math.max(0.3F, var1.getHeight());
        Vector3f vector3f = new Vector3f(0.0F, f * 0.5F, 0.0F);
        float f1 = 50.0F * this.killEffect.density.getValue();
        float f2 = MathHelper.lerpAngleDegrees(var2, var1.lastBodyYaw, var1.bodyYaw);
        float f3 = (float)Math.toRadians((double)(-f2 + 90.0F));
        float f4 = MathHelper.sin((double)f3);
        float f5 = MathHelper.cos((double)f3);
        float f6 = MathHelper.sin((double)(f3 + (float) (Math.PI / 2)));
        float f7 = MathHelper.cos((double)(f3 + (float) (Math.PI / 2)));
        ArrayList arraylist = new ArrayList();
        ArrayList arraylist1 = new ArrayList();
        ArrayList arraylist2 = new ArrayList();
        KillCubes.Ghost killcubes$ghost = null;
        float f8 = this.priv_zhy(var1, vec3d);
        boolean flag = true;
        String s = this.killEffect.effect.getValue();
        if (s.equals("Collapse")) {
            this.priv_khy(var1, f, f8, f4, f5, f6, f7, arraylist1);
            flag = arraylist1.isEmpty();
        } else if (s.equals("Coins")) {
            this.priv_dhy(f, arraylist2);
            flag = false;
        } else if (s.equals("Soul")) {
            float f9 = this.random.nextFloat() * (float) (Math.PI * 2);
            killcubes$ghost = new KillCubes.Ghost(this.priv_shy(var1), f4, f5, f6, f7, MathHelper.cos((double)f9), MathHelper.sin((double)f9));
            flag = false;
        }

        for (KillCubes.Piece killcubes$piece : flag ? this.priv_shy(var1) : List.<KillCubes.Piece>of()) {
            float f10 = Math.abs(killcubes$piece.maxX() - killcubes$piece.minX());
            float f11 = Math.abs(killcubes$piece.maxY() - killcubes$piece.minY());
            float f12 = Math.abs(killcubes$piece.maxZ() - killcubes$piece.minZ());
            float f13 = f10 * f11 + f11 * f12 + f10 * f12;
            int i = Math.max(3, Math.round(2.0F * f13 * f1));

            for (int j = 0; j < i; j++) {
                float f14 = this.random.nextFloat();
                float f15 = this.random.nextFloat();
                float f16 = this.random.nextFloat() * f13;
                boolean flag1 = this.random.nextBoolean();
                Vector3f vector3f1;
                if (f16 < f10 * f11) {
                    vector3f1 = killcubes$piece.point(f14, f15, flag1 ? 1.0F : 0.0F);
                } else if (f16 < f10 * f11 + f11 * f12) {
                    vector3f1 = killcubes$piece.point(flag1 ? 1.0F : 0.0F, f14, f15);
                } else {
                    vector3f1 = killcubes$piece.point(f14, flag1 ? 1.0F : 0.0F, f15);
                }

                float f17 = vector3f1.y;
                vector3f1.set(vector3f1.x * f4 + vector3f1.z * f6, f17, vector3f1.x * f5 + vector3f1.z * f7);
                Vector3f vector3f2 = new Vector3f(vector3f1).sub(vector3f);
                if (vector3f2.lengthSquared() < 1.0E-4F) {
                    vector3f2.set(this.random.nextFloat() - 0.5F, 0.2F, this.random.nextFloat() - 0.5F);
                }

                vector3f2.normalize()
                    .add((this.random.nextFloat() - 0.5F) * 0.6F, (this.random.nextFloat() - 0.5F) * 0.6F, (this.random.nextFloat() - 0.5F) * 0.6F);
                arraylist.add(
                    new KillCubes.Dot(
                        vector3f1, vector3f2, MathHelper.clamp(f17 / f, 0.0F, 1.0F), this.random.nextFloat(), 0.7F + this.random.nextFloat() * 0.6F
                    )
                );
            }
        }

        this.list
            .add(new KillCubes.Data_mg(s, arraylist, arraylist1, arraylist2, killcubes$ghost, vec3d, f, System.currentTimeMillis(), var1.getId(), f8));
        int k = 0;

        for (KillCubes.Data_mg killcubes$data_mg : this.list) {
            k += killcubes$data_mg.size();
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
            float f = MathHelper.lerp(var1, this.minX, this.maxX);
            float f1 = MathHelper.lerp(var2, this.minY, this.maxY);
            float f2 = MathHelper.lerp(var3, this.minZ, this.maxZ);
            float f3 = f1 - this.pivotY;
            float f4 = f2 - this.pivotZ;
            float f5 = MathHelper.cos((double)this.swing);
            float f6 = MathHelper.sin((double)this.swing);
            return new Vector3f(f, this.pivotY + f3 * f5 - f4 * f6, this.pivotZ + f3 * f6 + f4 * f5);
        }
    }
}
