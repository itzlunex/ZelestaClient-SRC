package zelesta.topka.features.module.impl.render;

import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class TeleportEffect {
    public static final Identifier GLOW = Identifier.of("client", "textures/effects/ghost_bloom.png");
    public static final Identifier CORE = Identifier.of("client", "textures/particles/firefly_core.png");
    private static final double DOUBLE_VALUE = Math.PI * 2;
    private static final long LONG_VALUE = 1100L;
    private final ArrayDeque<TeleportEffect.Data_qm> arrayDeque = new ArrayDeque<>();

    public void clear() {
        this.arrayDeque.clear();
    }

    public boolean active(long now) {
        while (!this.arrayDeque.isEmpty() && now - this.arrayDeque.getFirst().born() >= 1100L) {
            this.arrayDeque.removeFirst();
        }

        return !this.arrayDeque.isEmpty();
    }

    public void render(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now, String teleportEffect, int from) {
        for (TeleportEffect.Data_qm data : this.arrayDeque) {
            double d0 = (double)(now - data.born()) / 1100.0;
            Vec3d vec = data.arrival().subtract(data.departure());
            renderPortal(consumers, matrix, cameraPos, data.departure(), vec, d0, false, teleportEffect, from, now);
            renderPortal(consumers, matrix, cameraPos, data.arrival(), vec.negate(), d0, true, teleportEffect, from, now);
            renderConnection(consumers, matrix, cameraPos, data, d0, from);
        }
    }

    public void teleport(Vec3d departure, Vec3d arrival) {
        if (this.arrayDeque.size() >= 16) {
            this.arrayDeque.removeFirst();
        }

        this.arrayDeque.addLast(new TeleportEffect.Data_qm(departure, arrival, System.currentTimeMillis()));
    }

    private static void renderConnection(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, TeleportEffect.Data_qm data, double var4, int from) {
        Vec3d vec = data.departure().add(0.0, 1.0, 0.0);
        Vec3d vec2 = data.arrival().add(0.0, 1.0, 0.0);
        double distance = vec.distanceTo(vec2);
        if (!(distance < 0.5)) {
            double d1 = Math.min(1.0, var4 * 10.0) * (1.0 - var4) * (1.0 - var4);
            int i = (int)Math.min(48.0, distance * 2.5);
            double d2 = var4 * 1.6;

            for (int j = 0; j <= i; j++) {
                double d3 = (double)j / (double)i;
                double d4 = Math.sin(Math.PI * d3) * Math.min(3.0, distance * 0.15);
                Vec3d pos = vec.lerp(vec2, d3).add(0.0, d4, 0.0);
                double d5 = Math.exp(-Math.pow((d3 - d2) / 0.08, 2.0));
                glowMote(consumers, matrix, cameraPos, pos, (float)(0.12 + 0.18 * d5), from, d1 * (0.35 + 0.65 * d5));
            }
        }
    }

    private static void renderPortal(
        Immediate consumers, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, Vec3d vec2, double var5, boolean var7, String teleportEffect, int from, long now
    ) {
        double d0 = Math.min(1.0, var5 * 12.0) * (1.0 - var5);
        double d1 = var7 ? var5 : 1.0 - var5;
        int from2 = ColorUtil.interpolateColor(from, -1, 0.55F);
        BillboardPipeline.ground(consumers, positionMatrix, GLOW, cameraPos, vec.add(0.0, 0.02, 0.0), 2.4F, 2.4F, 0.0F, rgba(from, d0 * 0.5));
        switch (teleportEffect) {
            case "Portal":
                Vec3d vec3 = new Vec3d(vec2.x, 0.0, vec2.z);
                Vec3d vec4 = vec3.lengthSquared() < 1.0E-5
                    ? new Vec3d(1.0, 0.0, 0.0)
                    : new Vec3d(0.0, 1.0, 0.0).crossProduct(vec3).normalize();
                Vec3d pos = vec.add(0.0, 1.0, 0.0);
                double sin = Math.sin(Math.PI * Math.min(1.0, var5 * 1.15));
                double d11 = 0.62 * sin;
                double d12 = 1.0 * sin;
                if (d11 < 0.02) {
                    return;
                }

                byte b0 = 32;

                for (int i1 = 0; i1 < b0; i1++) {
                    double d7 = (double)i1 * (Math.PI * 2) / (double)b0;
                    double d8 = (double)(i1 + 1) * (Math.PI * 2) / (double)b0;
                    Vec3d pos2 = pos.add(vec4.multiply(Math.cos(d7) * d11)).add(0.0, Math.sin(d7) * d12, 0.0);
                    Vec3d pos3 = pos.add(vec4.multiply(Math.cos(d8) * d11)).add(0.0, Math.sin(d8) * d12, 0.0);
                    BillboardPipeline.streak(consumers, positionMatrix, GLOW, cameraPos, pos2, pos3, 0.32F, rgba(from, d0 * 0.7));
                    BillboardPipeline.streak(consumers, positionMatrix, GLOW, cameraPos, pos2, pos3, 0.1F, rgba(from2, d0));
                }

                BillboardPipeline.draw(
                    consumers, positionMatrix, GLOW, IMinecraft.mc.gameRenderer.getCamera(), cameraPos, pos, (float)(1.6 * sin), 0.0F, rgba(from, d0 * 0.35), true
                );

                for (int j1 = 0; j1 < 10; j1++) {
                    double d13 = ((double)j1 / 10.0 + d1 * 0.6) * (Math.PI * 2);
                    double d14 = var7 ? 1.0 - var5 * 0.6 : 0.4 + var5 * 0.6;
                    Vec3d pos2 = pos.add(vec4.multiply(Math.cos(d13) * d11 * d14)).add(0.0, Math.sin(d13) * d12 * d14, 0.0);
                    glowMote(consumers, positionMatrix, cameraPos, pos2, 0.16F, from, d0);
                }
                break;
            case "Rings":
                for (int l = 0; l < 4; l++) {
                    double d9 = (0.15 + (double)l * 0.45) * (0.3 + d1 * 0.9);
                    float f = (float)((0.45 + (double)l * 0.08) * (0.5 + d1 * 0.7));
                    double d3 = d0 * (1.0 - (double)l * 0.15);
                    Vec3d vec5 = vec.add(0.0, d9, 0.0);
                    ring(consumers, positionMatrix, cameraPos, vec5, f, 0.22F, rgba(from, d3 * 0.6));
                    ring(consumers, positionMatrix, cameraPos, vec5, f, 0.07F, rgba(from2, d3));
                }
                break;
            default:
                for (int j = 0; j < 3; j++) {
                    Vec3d pos2 = null;

                    for (int k = 0; k <= 24; k++) {
                        double d2 = (double)k / 24.0;
                        double d4 = (double)j * (Math.PI * 2) / 3.0 + d2 * (Math.PI * 2) * 1.6 + d1 * (Math.PI * 2) + (double)now * 0.004;
                        double d5 = (0.2 + 0.6 * d2) * (0.5 + d1 * 0.5);
                        Vec3d pos3 = vec.add(d5 * Math.cos(d4), 0.05 + d2 * 2.1, d5 * Math.sin(d4));
                        if (pos2 != null) {
                            double d6 = d0 * (1.0 - 0.6 * d2);
                            BillboardPipeline.streak(consumers, positionMatrix, GLOW, cameraPos, pos2, pos3, 0.26F, rgba(from, d6 * 0.6));
                            BillboardPipeline.streak(consumers, positionMatrix, GLOW, cameraPos, pos2, pos3, 0.08F, rgba(from2, d6));
                        }

                        pos2 = pos3;
                    }
                }
        }
    }

    public static void glowMote(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, Vec3d pos, float size, int from, double var6) {
        if (!(var6 <= 0.01)) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            BillboardPipeline.draw(consumers, matrix, GLOW, camera, cameraPos, pos, size * 2.2F, 0.0F, rgba(from, var6 * 0.55), true);
            BillboardPipeline.draw(consumers, matrix, CORE, camera, cameraPos, pos, size, 0.0F, rgba(ColorUtil.interpolateColor(from, -1, 0.6F), var6), true);
        }
    }

    public static void ring(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, Vec3d vec, float var4, float var5, int var6) {
        byte b0 = 28;

        for (int i = 0; i < b0; i++) {
            double d0 = (double)i * (Math.PI * 2) / (double)b0;
            double d1 = (double)(i + 1) * (Math.PI * 2) / (double)b0;
            BillboardPipeline.streak(
                consumers,
                matrix,
                GLOW,
                cameraPos,
                vec.add(Math.cos(d0) * (double)var4, 0.0, Math.sin(d0) * (double)var4),
                vec.add(Math.cos(d1) * (double)var4, 0.0, Math.sin(d1) * (double)var4),
                var5,
                var6
            );
        }
    }

    public static void preview(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, Vec3d vec, double var4, int from) {
        float f = (float)(0.38 + 0.045 * Math.sin(var4 * 5.0));
        ring(consumers, matrix, cameraPos, vec.add(0.0, 0.06, 0.0), f, 0.07F, rgba(from, 0.55));

        for (int i = 0; i < 3; i++) {
            double d0 = var4 * 2.1 + (double)i * (Math.PI * 2) / 3.0;
            Vec3d pos = vec.add(Math.cos(d0) * (double)f, 0.14, Math.sin(d0) * (double)f);
            glowMote(consumers, matrix, cameraPos, pos, 0.18F, from, 0.85);
        }
    }

    public static int rgba(int from, double var1) {
        return (int)(255.0 * Math.max(0.0, Math.min(1.0, var1))) << 24 | from & 16777215;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qm(Vec3d departure, Vec3d arrival, long born) {
    }
}
