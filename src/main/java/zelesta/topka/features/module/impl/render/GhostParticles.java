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
    private static final Identifier GHOST_BLOOM = Identifier.of("client", "textures/effects/ghost_bloom.png");
    private static final Identifier FIREFLY_CORE = Identifier.of("client", "textures/particles/firefly_core.png");
    private static final Identifier SPARKLE = Identifier.of("client", "textures/particles/sparkle.png");
    private final ArrayDeque<GhostParticles.Data_kk> arrayDeque = new ArrayDeque<>();
    private Vec3d entityPos;
    private double doubleValue;
    private boolean flag;
    private int intValue;

    public void clear() {
        this.arrayDeque.clear();
        this.resetTracking();
        this.flag = true;
    }

    public void tick(long var1) {
        long now = System.currentTimeMillis();

        while (!this.arrayDeque.isEmpty() && now - this.arrayDeque.getFirst().born() >= var1 * 2L) {
            this.arrayDeque.removeFirst();
        }

        if (IMinecraft.mc.player.isTouchingWater()
            || IMinecraft.mc.player.hasVehicle()
            || IMinecraft.mc.player.isSpectator()
            || IMinecraft.mc.player.isGliding()) {
            this.resetTracking();
        } else if (!IMinecraft.mc.player.isOnGround()) {
            this.intValue++;
        } else {
            boolean flagx = this.intValue >= 3;
            this.intValue = 0;
            Vec3d entityPos = IMinecraft.mc.player.getEntityPos();
            if (flagx) {
                this.trackMovement(entityPos, now);
            } else {
                Vec3d entityPos2 = this.entityPos;
                this.entityPos = entityPos;
                if (entityPos2 != null) {
                    double deltaX = entityPos.x - entityPos2.x;
                    double deltaZ = entityPos.z - entityPos2.z;
                    double length = Math.hypot(deltaX, deltaZ);
                    if (length > 2.0 || Math.abs(entityPos.y - entityPos2.y) > 1.0) {
                        this.doubleValue = 0.0;
                    } else if (!(length < 1.0E-4)) {
                        double forwardX = deltaX / length;
                        double cos = deltaZ / length;

                        for (double d5 = 0.52 - this.doubleValue; d5 <= length; d5 += 0.52) {
                            this.addFootprint(entityPos2.lerp(entityPos, d5 / length), forwardX, cos, now);
                        }

                        this.doubleValue = (this.doubleValue + length) % 0.52;
                    }
                }
            }
        }
    }

    public void render(RenderEvent renderEvent, Immediate consumers, String footstepStyle, float size, long var5, int currentColor) {
        if (!this.arrayDeque.isEmpty()) {
            long now = System.currentTimeMillis();
            long j = var5 * 2L;
            Vec3d cameraPos = IMinecraft.mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            int currentColor2 = ColorUtil.interpolateColor(currentColor, -1, 0.45F);

            for (GhostParticles.Data_kk data : this.arrayDeque) {
                double d0 = (double)(now - data.born()) / (double)j;
                if (!(d0 >= 1.0) && !(data.position().squaredDistanceTo(cameraPos) > 1024.0)) {
                    float f = (float)Math.min(1.0, d0 * 12.0);
                    float f1 = (float)((1.0 - d0) * (1.0 - d0)) * f;
                    float angle = (float)Math.atan2(-data.forwardX(), data.forwardZ());
                    Vec3d vec = data.position();
                    switch (footstepStyle) {
                        case "Ripples":
                            BillboardPipeline.ground(
                                consumers, positionMatrix, GHOST_BLOOM, cameraPos, vec, 0.32F * size, 0.32F * size, angle, withAlpha(currentColor, (double)f1 * 0.45)
                            );

                            for (int j1 = 0; j1 < 2; j1++) {
                                double d5 = d0 * 1.6 - (double)j1 * 0.25;
                                if (!(d5 < 0.0) && !(d5 >= 1.0)) {
                                    float f5 = (float)(0.08 + d5 * 0.55) * size;
                                    drawGroundRing(consumers, positionMatrix, cameraPos, vec, f5, 0.05F * size, withAlpha(currentColor2, (1.0 - d5) * 0.8 * (double)f));
                                }
                            }
                            break;
                        case "Frost":
                            int currentColor3 = ColorUtil.interpolateColor(currentColor, -1509633, 0.6F);
                            BillboardPipeline.ground(consumers, positionMatrix, GHOST_BLOOM, cameraPos, vec, 0.3F * size, 0.42F * size, angle, withAlpha(currentColor3, (double)f1 * 0.5));
                            float f3 = (float)Math.min(1.0, d0 * 6.0);

                            for (int k1 = 0; k1 < 6; k1++) {
                                double d6 = (double)k1 * Math.PI / 3.0 + data.phase();
                                double d7 = (double)size * 0.2 * (double)f3;
                                Vec3d pos = vec.add(Math.cos(d6) * d7, 0.004, Math.sin(d6) * d7);
                                BillboardPipeline.streak(
                                    consumers,
                                    positionMatrix,
                                    GHOST_BLOOM,
                                    cameraPos,
                                    vec.add(0.0, 0.004, 0.0),
                                    pos,
                                    0.05F * size,
                                    withAlpha(currentColor3, (double)f1 * 0.9)
                                );
                                BillboardPipeline.draw(
                                    consumers,
                                    positionMatrix,
                                    SPARKLE,
                                    IMinecraft.mc.gameRenderer.getCamera(),
                                    cameraPos,
                                    pos.add(0.0, 0.03, 0.0),
                                    0.07F * size,
                                    (float)Math.toDegrees(d6),
                                    withAlpha(-1, (double)f1 * (0.6 + 0.4 * Math.sin((double)now * 0.01 + (double)k1))),
                                    true
                                );
                            }
                            break;
                        case "Sparks":
                            BillboardPipeline.ground(
                                consumers, positionMatrix, GHOST_BLOOM, cameraPos, vec, 0.26F * size, 0.36F * size, angle, withAlpha(currentColor, (double)f1 * 0.4)
                            );
                            double d1 = Math.min(1.0, d0 * 2.2);
                            if (d1 < 1.0) {
                                for (int l = 0; l < 6; l++) {
                                    double d2 = data.phase() + (double)l * 2.399963;
                                    double d3 = (double)size * (0.35 + 0.06 * (double)l);
                                    double d4 = d1 * 0.7;
                                    Vec3d pos = vec.add(
                                        Math.cos(d2) * d3 * d4, (double)size * (0.9 * d4 - 1.2 * d4 * d4) + 0.02, Math.sin(d2) * d3 * d4
                                    );
                                    Vec3d pos2 = pos.add(
                                        -Math.cos(d2) * 0.06 * (double)size, -(0.9 - 2.4 * d4) * 0.06 * (double)size, -Math.sin(d2) * 0.06 * (double)size
                                    );
                                    float f4 = (float)(1.0 - d1);
                                    BillboardPipeline.streak(consumers, positionMatrix, GHOST_BLOOM, cameraPos, pos2, pos, 0.05F * size, withAlpha(currentColor, (double)f4 * 0.8));
                                    BillboardPipeline.draw(
                                        consumers,
                                        positionMatrix,
                                        FIREFLY_CORE,
                                        IMinecraft.mc.gameRenderer.getCamera(),
                                        cameraPos,
                                        pos,
                                        0.09F * size,
                                        0.0F,
                                        withAlpha(currentColor2, (double)f4),
                                        true
                                    );
                                }
                            }
                            break;
                        default:
                            BillboardPipeline.ground(
                                consumers, positionMatrix, GHOST_BLOOM, cameraPos, vec, 0.34F * size, 0.5F * size, angle, withAlpha(currentColor, (double)f1 * 0.55)
                            );
                            BillboardPipeline.ground(
                                consumers,
                                positionMatrix,
                                GHOST_BLOOM,
                                cameraPos,
                                offsetForward(vec, data, 0.045 * (double)size),
                                0.15F * size,
                                0.24F * size,
                                angle,
                                withAlpha(currentColor2, (double)f1)
                            );
                            BillboardPipeline.ground(
                                consumers,
                                positionMatrix,
                                GHOST_BLOOM,
                                cameraPos,
                                offsetForward(vec, data, -0.1 * (double)size),
                                0.12F * size,
                                0.13F * size,
                                angle,
                                withAlpha(currentColor2, (double)f1 * 0.9)
                            );
                    }
                }
            }
        }
    }

    private static int withAlpha(int from, double var1) {
        return (int)(255.0 * Math.max(0.0, Math.min(1.0, var1))) << 24 | from & 16777215;
    }

    private static Vec3d offsetForward(Vec3d vec, GhostParticles.Data_kk data, double var2) {
        return vec.add(data.forwardX() * var2, 0.0, data.forwardZ() * var2);
    }

    private static void drawGroundRing(Immediate consumers, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, float var4, float var5, int var6) {
        byte b0 = 24;

        for (int i = 0; i < b0; i++) {
            double d0 = (double)(i * 2) * Math.PI / (double)b0;
            double d1 = (double)((i + 1) * 2) * Math.PI / (double)b0;
            Vec3d pos = vec.add(Math.cos(d0) * (double)var4, 0.006, Math.sin(d0) * (double)var4);
            Vec3d pos2 = vec.add(Math.cos(d1) * (double)var4, 0.006, Math.sin(d1) * (double)var4);
            BillboardPipeline.streak(consumers, positionMatrix, GHOST_BLOOM, cameraPos, pos, pos2, var5, var6);
        }
    }

    private void addFootprint(Vec3d entityPos, double forwardX, double forwardZ, long born) {
        double d0 = this.flag ? -0.14 : 0.14;
        this.flag = !this.flag;
        Vec3d vec = entityPos.add(forwardZ * d0, 0.0, -forwardX * d0);
        BlockHitResult hit = IMinecraft.mc
            .world
            .raycast(
                new RaycastContext(
                    vec.add(0.0, 0.55, 0.0),
                    vec.add(0.0, -0.75, 0.0),
                    ShapeType.COLLIDER,
                    FluidHandling.NONE,
                    IMinecraft.mc.player
                )
            );
        if (hit.getType() == Type.BLOCK) {
            if (this.arrayDeque.size() >= 96) {
                this.arrayDeque.removeFirst();
            }

            this.arrayDeque
                .addLast(
                    new GhostParticles.Data_kk(
                        hit.getPos().add(0.0, 0.012, 0.0), forwardX, forwardZ, ThreadLocalRandom.current().nextDouble(Math.PI * 2), born
                    )
                );
        }
    }

    private void resetTracking() {
        this.entityPos = null;
        this.doubleValue = 0.0;
        this.intValue = 0;
    }

    private void trackMovement(Vec3d entityPos, long born) {
        double yaw = Math.toRadians((double)IMinecraft.mc.player.getYaw());
        double forwardX = -Math.sin(yaw);
        double cos = Math.cos(yaw);
        double d3 = IMinecraft.mc.player.getX() - IMinecraft.mc.player.lastX;
        double d4 = IMinecraft.mc.player.getZ() - IMinecraft.mc.player.lastZ;
        double length = Math.hypot(d3, d4);
        if (length > 0.05) {
            forwardX = d3 / length;
            cos = d4 / length;
        }

        this.addFootprint(entityPos, forwardX, cos, born);
        this.addFootprint(entityPos, forwardX, cos, born);
        this.entityPos = entityPos;
        this.doubleValue = 0.0;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kk(Vec3d position, double forwardX, double forwardZ, double phase, long born) {
    }
}
