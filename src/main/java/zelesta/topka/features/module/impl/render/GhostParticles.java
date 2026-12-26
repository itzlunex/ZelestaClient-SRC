package zelesta.topka.features.module.impl.render;

import java.util.ArrayDeque;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class GhostParticles {
    private static final double DOUBLE_VALUE = 0.52;
    private static final int INT_VALUE = 96;
    private static final int INT_VALUE_2 = 3;
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/ghost_bloom.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/firefly_core.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/particles/sparkle.png");
    private final ArrayDeque<GhostParticles.Data_kk> arrayDeque = new ArrayDeque<>();
    private Vec3d vec3d;
    private double doubleValue;
    private boolean flag;
    private int intValue;

    public void clear() {
        this.arrayDeque.clear();
        this.priv_xih();
        this.flag = true;
    }

    public void tick(long var1) {
        long i = System.currentTimeMillis();

        while (!this.arrayDeque.isEmpty() && i - this.arrayDeque.getFirst().born() >= var1 * 2L) {
            this.arrayDeque.removeFirst();
        }

        if (IMinecraft.mc.player.isTouchingWater()
            || IMinecraft.mc.player.hasVehicle()
            || IMinecraft.mc.player.isSpectator()
            || IMinecraft.mc.player.isGliding()) {
            this.priv_xih();
        } else if (!IMinecraft.mc.player.isOnGround()) {
            this.intValue++;
        } else {
            boolean flagx = this.intValue >= 3;
            this.intValue = 0;
            Vec3d vec3dx = IMinecraft.mc.player.getEntityPos();
            if (flagx) {
                this.priv_eih(vec3dx, i);
            } else {
                Vec3d vec3d1 = this.vec3d;
                this.vec3d = vec3dx;
                if (vec3d1 != null) {
                    double d0 = vec3dx.x - vec3d1.x;
                    double d1 = vec3dx.z - vec3d1.z;
                    double d2 = Math.hypot(d0, d1);
                    if (d2 > 2.0 || Math.abs(vec3dx.y - vec3d1.y) > 1.0) {
                        this.doubleValue = 0.0;
                    } else if (!(d2 < 1.0E-4)) {
                        double d3 = d0 / d2;
                        double d4 = d1 / d2;

                        for (double d5 = 0.52 - this.doubleValue; d5 <= d2; d5 += 0.52) {
                            this.priv_iih(vec3d1.lerp(vec3dx, d5 / d2), d3, d4, i);
                        }

                        this.doubleValue = (this.doubleValue + d2) % 0.52;
                    }
                }
            }
        }
    }

    public void render(RenderEvent var1, Immediate var2, String var3, float var4, long var5, int var7) {
        if (!this.arrayDeque.isEmpty()) {
            long i = System.currentTimeMillis();
            long j = var5 * 2L;
            Vec3d vec3dx = IMinecraft.mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            int k = ColorUtil.interpolateColor(var7, -1, 0.45F);

            for (GhostParticles.Data_kk ghostparticles$data_kk : this.arrayDeque) {
                double d0 = (double)(i - ghostparticles$data_kk.born()) / (double)j;
                if (!(d0 >= 1.0) && !(ghostparticles$data_kk.position().squaredDistanceTo(vec3dx) > 1024.0)) {
                    float f = (float)Math.min(1.0, d0 * 12.0);
                    float f1 = (float)((1.0 - d0) * (1.0 - d0)) * f;
                    float f2 = (float)Math.atan2(-ghostparticles$data_kk.forwardX(), ghostparticles$data_kk.forwardZ());
                    Vec3d vec3d1 = ghostparticles$data_kk.position();
                    switch (var3) {
                        case "Ripples":
                            BillboardPipeline.ground(
                                var2, matrix4f, IDENTIFIER, vec3dx, vec3d1, 0.32F * var4, 0.32F * var4, f2, priv_oih(var7, (double)f1 * 0.45)
                            );

                            for (int j1 = 0; j1 < 2; j1++) {
                                double d5 = d0 * 1.6 - (double)j1 * 0.25;
                                if (!(d5 < 0.0) && !(d5 >= 1.0)) {
                                    float f5 = (float)(0.08 + d5 * 0.55) * var4;
                                    priv_vih(var2, matrix4f, vec3dx, vec3d1, f5, 0.05F * var4, priv_oih(k, (1.0 - d5) * 0.8 * (double)f));
                                }
                            }
                            break;
                        case "Frost":
                            int i1 = ColorUtil.interpolateColor(var7, -1509633, 0.6F);
                            BillboardPipeline.ground(var2, matrix4f, IDENTIFIER, vec3dx, vec3d1, 0.3F * var4, 0.42F * var4, f2, priv_oih(i1, (double)f1 * 0.5));
                            float f3 = (float)Math.min(1.0, d0 * 6.0);

                            for (int k1 = 0; k1 < 6; k1++) {
                                double d6 = (double)k1 * Math.PI / 3.0 + ghostparticles$data_kk.phase();
                                double d7 = (double)var4 * 0.2 * (double)f3;
                                Vec3d vec3d4 = vec3d1.add(Math.cos(d6) * d7, 0.004, Math.sin(d6) * d7);
                                BillboardPipeline.streak(
                                    var2,
                                    matrix4f,
                                    IDENTIFIER,
                                    vec3dx,
                                    vec3d1.add(0.0, 0.004, 0.0),
                                    vec3d4,
                                    0.05F * var4,
                                    priv_oih(i1, (double)f1 * 0.9)
                                );
                                BillboardPipeline.draw(
                                    var2,
                                    matrix4f,
                                    IDENTIFIER_3,
                                    IMinecraft.mc.gameRenderer.getCamera(),
                                    vec3dx,
                                    vec3d4.add(0.0, 0.03, 0.0),
                                    0.07F * var4,
                                    (float)Math.toDegrees(d6),
                                    priv_oih(-1, (double)f1 * (0.6 + 0.4 * Math.sin((double)i * 0.01 + (double)k1))),
                                    true
                                );
                            }
                            break;
                        case "Sparks":
                            BillboardPipeline.ground(
                                var2, matrix4f, IDENTIFIER, vec3dx, vec3d1, 0.26F * var4, 0.36F * var4, f2, priv_oih(var7, (double)f1 * 0.4)
                            );
                            double d1 = Math.min(1.0, d0 * 2.2);
                            if (d1 < 1.0) {
                                for (int l = 0; l < 6; l++) {
                                    double d2 = ghostparticles$data_kk.phase() + (double)l * 2.399963;
                                    double d3 = (double)var4 * (0.35 + 0.06 * (double)l);
                                    double d4 = d1 * 0.7;
                                    Vec3d vec3d2 = vec3d1.add(
                                        Math.cos(d2) * d3 * d4, (double)var4 * (0.9 * d4 - 1.2 * d4 * d4) + 0.02, Math.sin(d2) * d3 * d4
                                    );
                                    Vec3d vec3d3 = vec3d2.add(
                                        -Math.cos(d2) * 0.06 * (double)var4, -(0.9 - 2.4 * d4) * 0.06 * (double)var4, -Math.sin(d2) * 0.06 * (double)var4
                                    );
                                    float f4 = (float)(1.0 - d1);
                                    BillboardPipeline.streak(var2, matrix4f, IDENTIFIER, vec3dx, vec3d3, vec3d2, 0.05F * var4, priv_oih(var7, (double)f4 * 0.8));
                                    BillboardPipeline.draw(
                                        var2,
                                        matrix4f,
                                        IDENTIFIER_2,
                                        IMinecraft.mc.gameRenderer.getCamera(),
                                        vec3dx,
                                        vec3d2,
                                        0.09F * var4,
                                        0.0F,
                                        priv_oih(k, (double)f4),
                                        true
                                    );
                                }
                            }
                            break;
                        default:
                            BillboardPipeline.ground(
                                var2, matrix4f, IDENTIFIER, vec3dx, vec3d1, 0.34F * var4, 0.5F * var4, f2, priv_oih(var7, (double)f1 * 0.55)
                            );
                            BillboardPipeline.ground(
                                var2,
                                matrix4f,
                                IDENTIFIER,
                                vec3dx,
                                priv_uih(vec3d1, ghostparticles$data_kk, 0.045 * (double)var4),
                                0.15F * var4,
                                0.24F * var4,
                                f2,
                                priv_oih(k, (double)f1)
                            );
                            BillboardPipeline.ground(
                                var2,
                                matrix4f,
                                IDENTIFIER,
                                vec3dx,
                                priv_uih(vec3d1, ghostparticles$data_kk, -0.1 * (double)var4),
                                0.12F * var4,
                                0.13F * var4,
                                f2,
                                priv_oih(k, (double)f1 * 0.9)
                            );
                    }
                }
            }
        }
    }

    private static int priv_oih(int var0, double var1) {
        return (int)(255.0 * Math.max(0.0, Math.min(1.0, var1))) << 24 | var0 & 16777215;
    }

    private static Vec3d priv_uih(Vec3d var0, GhostParticles.Data_kk var1, double var2) {
        return var0.add(var1.forwardX() * var2, 0.0, var1.forwardZ() * var2);
    }

    private static void priv_vih(Immediate var0, Matrix4f var1, Vec3d var2, Vec3d var3, float var4, float var5, int var6) {
        byte b0 = 24;

        for (int i = 0; i < b0; i++) {
            double d0 = (double)(i * 2) * Math.PI / (double)b0;
            double d1 = (double)((i + 1) * 2) * Math.PI / (double)b0;
            Vec3d vec3dx = var3.add(Math.cos(d0) * (double)var4, 0.006, Math.sin(d0) * (double)var4);
            Vec3d vec3d1 = var3.add(Math.cos(d1) * (double)var4, 0.006, Math.sin(d1) * (double)var4);
            BillboardPipeline.streak(var0, var1, IDENTIFIER, var2, vec3dx, vec3d1, var5, var6);
        }
    }

    private void priv_iih(Vec3d var1, double var2, double var4, long var6) {
        double d0 = this.flag ? -0.14 : 0.14;
        this.flag = !this.flag;
        Vec3d vec3dx = var1.add(var4 * d0, 0.0, -var2 * d0);
        BlockHitResult blockhitresult = IMinecraft.mc
            .world
            .raycast(
                new RaycastContext(
                    vec3dx.add(0.0, 0.55, 0.0),
                    vec3dx.add(0.0, -0.75, 0.0),
                    ShapeType.COLLIDER,
                    FluidHandling.NONE,
                    IMinecraft.mc.player
                )
            );
        if (blockhitresult.getType() == Type.BLOCK) {
            if (this.arrayDeque.size() >= 96) {
                this.arrayDeque.removeFirst();
            }

            this.arrayDeque
                .addLast(
                    new GhostParticles.Data_kk(
                        blockhitresult.getPos().add(0.0, 0.012, 0.0), var2, var4, ThreadLocalRandom.current().nextDouble(Math.PI * 2), var6
                    )
                );
        }
    }

    private void priv_xih() {
        this.vec3d = null;
        this.doubleValue = 0.0;
        this.intValue = 0;
    }

    private void priv_eih(Vec3d var1, long var2) {
        double d0 = Math.toRadians((double)IMinecraft.mc.player.getYaw());
        double d1 = -Math.sin(d0);
        double d2 = Math.cos(d0);
        double d3 = IMinecraft.mc.player.getX() - IMinecraft.mc.player.lastX;
        double d4 = IMinecraft.mc.player.getZ() - IMinecraft.mc.player.lastZ;
        double d5 = Math.hypot(d3, d4);
        if (d5 > 0.05) {
            d1 = d3 / d5;
            d2 = d4 / d5;
        }

        this.priv_iih(var1, d1, d2, var2);
        this.priv_iih(var1, d1, d2, var2);
        this.vec3d = var1;
        this.doubleValue = 0.0;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kk(Vec3d position, double forwardX, double forwardZ, double phase, long born) {
    }
}
