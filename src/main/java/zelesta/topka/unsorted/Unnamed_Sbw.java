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

    public void add(Vec3d center, int var2) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Unnamed_Sbw.Firefly[] fireflies = new Unnamed_Sbw.Firefly[26];

        for (int i = 0; i < 26; i++) {
            double d0 = threadLocalRandom.nextDouble(Math.PI * 2);
            double d1 = Math.sqrt(threadLocalRandom.nextDouble()) * 3.0;
            fireflies[i] = new Unnamed_Sbw.Firefly(
                Math.cos(d0) * d1,
                Math.sin(d0) * d1,
                threadLocalRandom.nextDouble(0.05, 0.4),
                threadLocalRandom.nextDouble(0.35, 0.85),
                threadLocalRandom.nextDouble(Math.PI * 2),
                threadLocalRandom.nextDouble(0.13, 0.22)
            );
        }

        if (this.arrayDeque.size() >= 12) {
            this.arrayDeque.removeFirst();
        }

        this.arrayDeque.addLast(new Unnamed_Sbw.Data_jm(center, var2 & 16777215, System.currentTimeMillis(), fireflies));
    }

    public boolean active(long now) {
        while (!this.arrayDeque.isEmpty() && now - this.arrayDeque.getFirst().born() >= 2200L) {
            this.arrayDeque.removeFirst();
        }

        return !this.arrayDeque.isEmpty();
    }

    public void render(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now) {
        for (Unnamed_Sbw.Data_jm data : this.arrayDeque) {
            double d0 = (double)(now - data.born()) / 1000.0;
            double d1 = d0 * 1000.0 / 2200.0;
            renderEffect(consumers, matrix, cameraPos, data, d0, d1);
        }
    }

    public static void flight(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, PotionEntity entity, float tickDelta, long now) {
        Vec3d pos = entity.getLerpedPos(tickDelta).add(0.0, 0.12, 0.0);
        Vec3d velocity = entity.getVelocity();
        int from = ((PotionContentsComponent)entity.getStack().getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT)).getColor() & 16777215;
        Vec3d vec = velocity.lengthSquared() > 1.0E-5 ? velocity.normalize() : new Vec3d(0.0, 1.0, 0.0);
        Vec3d cross = (Math.abs(vec.y) > 0.96 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).crossProduct(vec).normalize();
        Vec3d cross2 = vec.crossProduct(cross);
        double d0 = (double)(now % 1600L) * (Math.PI * 2) / 1600.0;
        BillboardPipeline.draw(
            consumers, matrix, TeleportEffect.GLOW, IMinecraft.mc.gameRenderer.getCamera(), cameraPos, pos, 0.7F, 0.0F, TeleportEffect.rgba(from, 0.45), true
        );

        for (int j = 0; j < 2; j++) {
            for (int k = 0; k < 9; k++) {
                double d1 = (double)k / 8.0;
                double d2 = d0 + (double)j * Math.PI + d1 * (Math.PI * 2) * 1.2;
                double d3 = 0.12 + 0.14 * Math.sin(Math.PI * d1);
                Vec3d pos2 = pos.subtract(vec.multiply(0.75 * d1))
                    .add(cross.multiply(d3 * Math.cos(d2)))
                    .add(cross2.multiply(d3 * Math.sin(d2)));
                TeleportEffect.glowMote(consumers, matrix, cameraPos, pos2, (float)(0.12 * (1.0 - d1 * 0.6)), j == 0 ? from : mixColor(from, 9437153, 0.48), 0.9 * (1.0 - d1));
            }
        }
    }

    private static void renderEffect(Immediate consumers, Matrix4f positionMatrix, Vec3d cameraPos, Unnamed_Sbw.Data_jm data, double var4, double var6) {
        Vec3d vec = data.center();
        int from = data.color();
        int from2 = mixColor(from, 9437153, 0.45);
        double d0 = 1.0 - Math.pow(1.0 - Math.min(1.0, var6 * 2.5), 3.0);
        double d1 = Math.min(1.0, var6 * 16.0) * (1.0 - var6);
        BillboardPipeline.ground(
            consumers,
            positionMatrix,
            TeleportEffect.GLOW,
            cameraPos,
            vec.add(0.0, 0.03, 0.0),
            (float)(8.0 * d0),
            (float)(8.0 * d0),
            0.0F,
            TeleportEffect.rgba(from, d1 * 0.5)
        );
        TeleportEffect.ring(consumers, positionMatrix, cameraPos, vec.add(0.0, 0.05, 0.0), (float)(4.0 * d0), 0.4F, TeleportEffect.rgba(from2, d1 * 0.45));

        for (int k = 0; k < 28; k++) {
            double d2 = (double)k * (Math.PI * 2) / 28.0;
            double d3 = 2.6 * d0;
            double d5 = Math.sin(d2 * 3.0 + var4 * 2.2) * 0.5 + 0.5;
            double d7 = (0.9 + 1.1 * d5) * d0;
            Vec3d pos = vec.add(Math.cos(d2) * d3, 0.1, Math.sin(d2) * d3);
            Vec3d pos2 = pos.add(0.0, d7, 0.0);
            int from3 = (k & 1) == 0 ? from : from2;
            BillboardPipeline.streak(consumers, positionMatrix, TeleportEffect.GLOW, cameraPos, pos, pos2, 0.7F, TeleportEffect.rgba(from3, d1 * (0.12 + 0.14 * d5)));
        }

        for (int i1 = 0; i1 < 5; i1++) {
            double d11 = 0.3 + (double)i1 * 0.5 + var4 * 0.9;
            double d12 = d1 * (1.0 - (double)i1 * 0.15) * Math.min(1.0, var4 * 4.0);
            BillboardPipeline.draw(
                consumers,
                positionMatrix,
                TeleportEffect.GLOW,
                IMinecraft.mc.gameRenderer.getCamera(),
                cameraPos,
                vec.add(0.0, d11, 0.0),
                (float)(1.3 - (double)i1 * 0.12),
                0.0F,
                TeleportEffect.rgba(mixColor(from, 16777215, 0.25), d12 * 0.3),
                true
            );
        }

        for (Unnamed_Sbw.Firefly firefly : data.fireflies()) {
            double d4 = var4 - firefly.delay();
            if (!(d4 <= 0.0)) {
                double d6 = 2.2 - firefly.delay();
                double d8 = d4 / d6;
                if (!(d8 >= 1.0)) {
                    double d13 = 0.12 * Math.sin(d4 * 3.1 + firefly.phase());
                    Vec3d pos = vec.add(firefly.x() + d13, 0.1 + d4 * firefly.rise(), firefly.z() - d13);
                    double d9 = 0.7 + 0.3 * Math.sin(d4 * 9.0 + firefly.phase() * 3.0);
                    double d10 = Math.min(1.0, d8 * 6.0) * (1.0 - d8) * d9;
                    TeleportEffect.glowMote(consumers, positionMatrix, cameraPos, pos, (float)firefly.size(), firefly.phase() > Math.PI ? from : from2, d10);
                }
            }
        }
    }

    private static int mixColor(int from, int var1, double progress) {
        return ColorUtil.interpolateColor(0xFF000000 | from, 0xFF000000 | var1, (float)progress) & 16777215;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jm(Vec3d center, int color, long born, Unnamed_Sbw.Firefly[] fireflies) {
    }

    @Environment(EnvType.CLIENT)
    private static record Firefly(double x, double z, double delay, double rise, double phase, double size) {
    }
}
