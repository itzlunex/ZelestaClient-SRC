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

    public boolean active(long var1) {
        while (!this.arrayDeque.isEmpty() && var1 - this.arrayDeque.getFirst().born() >= 1100L) {
            this.arrayDeque.removeFirst();
        }

        return !this.arrayDeque.isEmpty();
    }

    public void render(Immediate var1, Matrix4f var2, Vec3d var3, long var4, String var6, int var7) {
        for (TeleportEffect.Data_qm teleporteffect$data_qm : this.arrayDeque) {
            double d0 = (double)(var4 - teleporteffect$data_qm.born()) / 1100.0;
            Vec3d vec3d = teleporteffect$data_qm.arrival().subtract(teleporteffect$data_qm.departure());
            priv_bbji(var1, var2, var3, teleporteffect$data_qm.departure(), vec3d, d0, false, var6, var7, var4);
            priv_bbji(var1, var2, var3, teleporteffect$data_qm.arrival(), vec3d.negate(), d0, true, var6, var7, var4);
            priv_aaji(var1, var2, var3, teleporteffect$data_qm, d0, var7);
        }
    }

    public void teleport(Vec3d var1, Vec3d var2) {
        if (this.arrayDeque.size() >= 16) {
            this.arrayDeque.removeFirst();
        }

        this.arrayDeque.addLast(new TeleportEffect.Data_qm(var1, var2, System.currentTimeMillis()));
    }

    private static void priv_aaji(Immediate var0, Matrix4f var1, Vec3d var2, TeleportEffect.Data_qm var3, double var4, int var6) {
        Vec3d vec3d = var3.departure().add(0.0, 1.0, 0.0);
        Vec3d vec3d1 = var3.arrival().add(0.0, 1.0, 0.0);
        double d0 = vec3d.distanceTo(vec3d1);
        if (!(d0 < 0.5)) {
            double d1 = Math.min(1.0, var4 * 10.0) * (1.0 - var4) * (1.0 - var4);
            int i = (int)Math.min(48.0, d0 * 2.5);
            double d2 = var4 * 1.6;

            for (int j = 0; j <= i; j++) {
                double d3 = (double)j / (double)i;
                double d4 = Math.sin(Math.PI * d3) * Math.min(3.0, d0 * 0.15);
                Vec3d vec3d2 = vec3d.lerp(vec3d1, d3).add(0.0, d4, 0.0);
                double d5 = Math.exp(-Math.pow((d3 - d2) / 0.08, 2.0));
                glowMote(var0, var1, var2, vec3d2, (float)(0.12 + 0.18 * d5), var6, d1 * (0.35 + 0.65 * d5));
            }
        }
    }

    private static void priv_bbji(
        Immediate var0, Matrix4f var1, Vec3d var2, Vec3d var3, Vec3d var4, double var5, boolean var7, String var8, int var9, long var10
    ) {
        double d0 = Math.min(1.0, var5 * 12.0) * (1.0 - var5);
        double d1 = var7 ? var5 : 1.0 - var5;
        int i = ColorUtil.interpolateColor(var9, -1, 0.55F);
        BillboardPipeline.ground(var0, var1, GLOW, var2, var3.add(0.0, 0.02, 0.0), 2.4F, 2.4F, 0.0F, rgba(var9, d0 * 0.5));
        switch (var8) {
            case "Portal":
                Vec3d vec3d5 = new Vec3d(var4.x, 0.0, var4.z);
                Vec3d vec3d6 = vec3d5.lengthSquared() < 1.0E-5
                    ? new Vec3d(1.0, 0.0, 0.0)
                    : new Vec3d(0.0, 1.0, 0.0).crossProduct(vec3d5).normalize();
                Vec3d vec3d7 = var3.add(0.0, 1.0, 0.0);
                double d10 = Math.sin(Math.PI * Math.min(1.0, var5 * 1.15));
                double d11 = 0.62 * d10;
                double d12 = 1.0 * d10;
                if (d11 < 0.02) {
                    return;
                }

                byte b0 = 32;

                for (int i1 = 0; i1 < b0; i1++) {
                    double d7 = (double)i1 * (Math.PI * 2) / (double)b0;
                    double d8 = (double)(i1 + 1) * (Math.PI * 2) / (double)b0;
                    Vec3d vec3d3 = vec3d7.add(vec3d6.multiply(Math.cos(d7) * d11)).add(0.0, Math.sin(d7) * d12, 0.0);
                    Vec3d vec3d4 = vec3d7.add(vec3d6.multiply(Math.cos(d8) * d11)).add(0.0, Math.sin(d8) * d12, 0.0);
                    BillboardPipeline.streak(var0, var1, GLOW, var2, vec3d3, vec3d4, 0.32F, rgba(var9, d0 * 0.7));
                    BillboardPipeline.streak(var0, var1, GLOW, var2, vec3d3, vec3d4, 0.1F, rgba(i, d0));
                }

                BillboardPipeline.draw(
                    var0, var1, GLOW, IMinecraft.mc.gameRenderer.getCamera(), var2, vec3d7, (float)(1.6 * d10), 0.0F, rgba(var9, d0 * 0.35), true
                );

                for (int j1 = 0; j1 < 10; j1++) {
                    double d13 = ((double)j1 / 10.0 + d1 * 0.6) * (Math.PI * 2);
                    double d14 = var7 ? 1.0 - var5 * 0.6 : 0.4 + var5 * 0.6;
                    Vec3d vec3d8 = vec3d7.add(vec3d6.multiply(Math.cos(d13) * d11 * d14)).add(0.0, Math.sin(d13) * d12 * d14, 0.0);
                    glowMote(var0, var1, var2, vec3d8, 0.16F, var9, d0);
                }
                break;
            case "Rings":
                for (int l = 0; l < 4; l++) {
                    double d9 = (0.15 + (double)l * 0.45) * (0.3 + d1 * 0.9);
                    float f = (float)((0.45 + (double)l * 0.08) * (0.5 + d1 * 0.7));
                    double d3 = d0 * (1.0 - (double)l * 0.15);
                    Vec3d vec3d1 = var3.add(0.0, d9, 0.0);
                    ring(var0, var1, var2, vec3d1, f, 0.22F, rgba(var9, d3 * 0.6));
                    ring(var0, var1, var2, vec3d1, f, 0.07F, rgba(i, d3));
                }
                break;
            default:
                for (int j = 0; j < 3; j++) {
                    Vec3d vec3d = null;

                    for (int k = 0; k <= 24; k++) {
                        double d2 = (double)k / 24.0;
                        double d4 = (double)j * (Math.PI * 2) / 3.0 + d2 * (Math.PI * 2) * 1.6 + d1 * (Math.PI * 2) + (double)var10 * 0.004;
                        double d5 = (0.2 + 0.6 * d2) * (0.5 + d1 * 0.5);
                        Vec3d vec3d2 = var3.add(d5 * Math.cos(d4), 0.05 + d2 * 2.1, d5 * Math.sin(d4));
                        if (vec3d != null) {
                            double d6 = d0 * (1.0 - 0.6 * d2);
                            BillboardPipeline.streak(var0, var1, GLOW, var2, vec3d, vec3d2, 0.26F, rgba(var9, d6 * 0.6));
                            BillboardPipeline.streak(var0, var1, GLOW, var2, vec3d, vec3d2, 0.08F, rgba(i, d6));
                        }

                        vec3d = vec3d2;
                    }
                }
        }
    }

    public static void glowMote(Immediate var0, Matrix4f var1, Vec3d var2, Vec3d var3, float var4, int var5, double var6) {
        if (!(var6 <= 0.01)) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            BillboardPipeline.draw(var0, var1, GLOW, camera, var2, var3, var4 * 2.2F, 0.0F, rgba(var5, var6 * 0.55), true);
            BillboardPipeline.draw(var0, var1, CORE, camera, var2, var3, var4, 0.0F, rgba(ColorUtil.interpolateColor(var5, -1, 0.6F), var6), true);
        }
    }

    public static void ring(Immediate var0, Matrix4f var1, Vec3d var2, Vec3d var3, float var4, float var5, int var6) {
        byte b0 = 28;

        for (int i = 0; i < b0; i++) {
            double d0 = (double)i * (Math.PI * 2) / (double)b0;
            double d1 = (double)(i + 1) * (Math.PI * 2) / (double)b0;
            BillboardPipeline.streak(
                var0,
                var1,
                GLOW,
                var2,
                var3.add(Math.cos(d0) * (double)var4, 0.0, Math.sin(d0) * (double)var4),
                var3.add(Math.cos(d1) * (double)var4, 0.0, Math.sin(d1) * (double)var4),
                var5,
                var6
            );
        }
    }

    public static void preview(Immediate var0, Matrix4f var1, Vec3d var2, Vec3d var3, double var4, int var6) {
        float f = (float)(0.38 + 0.045 * Math.sin(var4 * 5.0));
        ring(var0, var1, var2, var3.add(0.0, 0.06, 0.0), f, 0.07F, rgba(var6, 0.55));

        for (int i = 0; i < 3; i++) {
            double d0 = var4 * 2.1 + (double)i * (Math.PI * 2) / 3.0;
            Vec3d vec3d = var3.add(Math.cos(d0) * (double)f, 0.14, Math.sin(d0) * (double)f);
            glowMote(var0, var1, var2, vec3d, 0.18F, var6, 0.85);
        }
    }

    public static int rgba(int var0, double var1) {
        return (int)(255.0 * Math.max(0.0, Math.min(1.0, var1))) << 24 | var0 & 16777215;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qm(Vec3d departure, Vec3d arrival, long born) {
    }
}
