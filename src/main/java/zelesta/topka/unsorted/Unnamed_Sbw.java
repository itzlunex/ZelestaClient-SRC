package zelesta.topka.unsorted;

import java.util.ArrayDeque;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.impl.render.TeleportEffect;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class Unnamed_Sbw {
    private static final double DOUBLE_VALUE = Math.PI * 2;
    private static final long LONG_VALUE = 2200L;
    private static final int INT_VALUE = 26;
    private static final int INT_VALUE_2 = 28;
    private static final int INT_VALUE_3 = 9437153;
    private final ArrayDeque<Unnamed_Sbw.Data_jm> arrayDeque = new ArrayDeque<>();

    public void clear() {
        this.arrayDeque.clear();
    }

    public void add(Vec3d var1, int var2) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        Unnamed_Sbw.Firefly[] aunnamed_sbw$firefly = new Unnamed_Sbw.Firefly[26];

        for (int i = 0; i < 26; i++) {
            double d0 = threadlocalrandom.nextDouble(Math.PI * 2);
            double d1 = Math.sqrt(threadlocalrandom.nextDouble()) * 3.0;
            aunnamed_sbw$firefly[i] = new Unnamed_Sbw.Firefly(
                Math.cos(d0) * d1,
                Math.sin(d0) * d1,
                threadlocalrandom.nextDouble(0.05, 0.4),
                threadlocalrandom.nextDouble(0.35, 0.85),
                threadlocalrandom.nextDouble(Math.PI * 2),
                threadlocalrandom.nextDouble(0.13, 0.22)
            );
        }

        if (this.arrayDeque.size() >= 12) {
            this.arrayDeque.removeFirst();
        }

        this.arrayDeque.addLast(new Unnamed_Sbw.Data_jm(var1, var2 & 16777215, System.currentTimeMillis(), aunnamed_sbw$firefly));
    }

    public boolean active(long var1) {
        while (!this.arrayDeque.isEmpty() && var1 - this.arrayDeque.getFirst().born() >= 2200L) {
            this.arrayDeque.removeFirst();
        }

        return !this.arrayDeque.isEmpty();
    }

    public void render(Immediate var1, Matrix4f var2, Vec3d var3, long var4) {
        for (Unnamed_Sbw.Data_jm unnamed_sbw$data_jm : this.arrayDeque) {
            double d0 = (double)(var4 - unnamed_sbw$data_jm.born()) / 1000.0;
            double d1 = d0 * 1000.0 / 2200.0;
            priv_bjh(var1, var2, var3, unnamed_sbw$data_jm, d0, d1);
        }
    }

    public static void flight(Immediate var0, Matrix4f var1, Vec3d var2, PotionEntity var3, float var4, long var5) {
        Vec3d vec3d = var3.getLerpedPos(var4).add(0.0, 0.12, 0.0);
        Vec3d vec3d1 = var3.getVelocity();
        int i = ((PotionContentsComponent)var3.getStack().getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT)).getColor() & 16777215;
        Vec3d vec3d2 = vec3d1.lengthSquared() > 1.0E-5 ? vec3d1.normalize() : new Vec3d(0.0, 1.0, 0.0);
        Vec3d vec3d3 = (Math.abs(vec3d2.y) > 0.96 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).crossProduct(vec3d2).normalize();
        Vec3d vec3d4 = vec3d2.crossProduct(vec3d3);
        double d0 = (double)(var5 % 1600L) * (Math.PI * 2) / 1600.0;
        BillboardPipeline.draw(
            var0, var1, TeleportEffect.GLOW, IMinecraft.mc.gameRenderer.getCamera(), var2, vec3d, 0.7F, 0.0F, TeleportEffect.rgba(i, 0.45), true
        );

        for (int j = 0; j < 2; j++) {
            for (int k = 0; k < 9; k++) {
                double d1 = (double)k / 8.0;
                double d2 = d0 + (double)j * Math.PI + d1 * (Math.PI * 2) * 1.2;
                double d3 = 0.12 + 0.14 * Math.sin(Math.PI * d1);
                Vec3d vec3d5 = vec3d.subtract(vec3d2.multiply(0.75 * d1))
                    .add(vec3d3.multiply(d3 * Math.cos(d2)))
                    .add(vec3d4.multiply(d3 * Math.sin(d2)));
                TeleportEffect.glowMote(var0, var1, var2, vec3d5, (float)(0.12 * (1.0 - d1 * 0.6)), j == 0 ? i : priv_tjh(i, 9437153, 0.48), 0.9 * (1.0 - d1));
            }
        }
    }

    private static void priv_bjh(Immediate var0, Matrix4f var1, Vec3d var2, Unnamed_Sbw.Data_jm var3, double var4, double var6) {
        Vec3d vec3d = var3.center();
        int i = var3.color();
        int j = priv_tjh(i, 9437153, 0.45);
        double d0 = 1.0 - Math.pow(1.0 - Math.min(1.0, var6 * 2.5), 3.0);
        double d1 = Math.min(1.0, var6 * 16.0) * (1.0 - var6);
        BillboardPipeline.ground(
            var0,
            var1,
            TeleportEffect.GLOW,
            var2,
            vec3d.add(0.0, 0.03, 0.0),
            (float)(8.0 * d0),
            (float)(8.0 * d0),
            0.0F,
            TeleportEffect.rgba(i, d1 * 0.5)
        );
        TeleportEffect.ring(var0, var1, var2, vec3d.add(0.0, 0.05, 0.0), (float)(4.0 * d0), 0.4F, TeleportEffect.rgba(j, d1 * 0.45));

        for (int k = 0; k < 28; k++) {
            double d2 = (double)k * (Math.PI * 2) / 28.0;
            double d3 = 2.6 * d0;
            double d5 = Math.sin(d2 * 3.0 + var4 * 2.2) * 0.5 + 0.5;
            double d7 = (0.9 + 1.1 * d5) * d0;
            Vec3d vec3d1 = vec3d.add(Math.cos(d2) * d3, 0.1, Math.sin(d2) * d3);
            Vec3d vec3d2 = vec3d1.add(0.0, d7, 0.0);
            int l = (k & 1) == 0 ? i : j;
            BillboardPipeline.streak(var0, var1, TeleportEffect.GLOW, var2, vec3d1, vec3d2, 0.7F, TeleportEffect.rgba(l, d1 * (0.12 + 0.14 * d5)));
        }

        for (int i1 = 0; i1 < 5; i1++) {
            double d11 = 0.3 + (double)i1 * 0.5 + var4 * 0.9;
            double d12 = d1 * (1.0 - (double)i1 * 0.15) * Math.min(1.0, var4 * 4.0);
            BillboardPipeline.draw(
                var0,
                var1,
                TeleportEffect.GLOW,
                IMinecraft.mc.gameRenderer.getCamera(),
                var2,
                vec3d.add(0.0, d11, 0.0),
                (float)(1.3 - (double)i1 * 0.12),
                0.0F,
                TeleportEffect.rgba(priv_tjh(i, 16777215, 0.25), d12 * 0.3),
                true
            );
        }

        for (Unnamed_Sbw.Firefly unnamed_sbw$firefly : var3.fireflies()) {
            double d4 = var4 - unnamed_sbw$firefly.delay();
            if (!(d4 <= 0.0)) {
                double d6 = 2.2 - unnamed_sbw$firefly.delay();
                double d8 = d4 / d6;
                if (!(d8 >= 1.0)) {
                    double d13 = 0.12 * Math.sin(d4 * 3.1 + unnamed_sbw$firefly.phase());
                    Vec3d vec3d3 = vec3d.add(unnamed_sbw$firefly.x() + d13, 0.1 + d4 * unnamed_sbw$firefly.rise(), unnamed_sbw$firefly.z() - d13);
                    double d9 = 0.7 + 0.3 * Math.sin(d4 * 9.0 + unnamed_sbw$firefly.phase() * 3.0);
                    double d10 = Math.min(1.0, d8 * 6.0) * (1.0 - d8) * d9;
                    TeleportEffect.glowMote(var0, var1, var2, vec3d3, (float)unnamed_sbw$firefly.size(), unnamed_sbw$firefly.phase() > Math.PI ? i : j, d10);
                }
            }
        }
    }

    private static int priv_tjh(int var0, int var1, double var2) {
        return ColorUtil.interpolateColor(0xFF000000 | var0, 0xFF000000 | var1, (float)var2) & 16777215;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jm(Vec3d center, int color, long born, Unnamed_Sbw.Firefly[] fireflies) {
    }

    @Environment(EnvType.CLIENT)
    private static record Firefly(double x, double z, double delay, double rise, double phase, double size) {
    }
}
