package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.LightPipeline;

@Environment(EnvType.CLIENT)
public final class BloomParticles {
    private static final Identifier GHOST_BLOOM = Identifier.of("client", "textures/effects/bk_bloom.png");
    private static final int INT_VALUE = 8;
    private static final long[] LONG_VALUES = new long[]{0L, 130L, 300L};
    private static final float[] FLOAT_VALUES = new float[]{130.0F, 150.0F, 520.0F};
    private static final float FLOAT_VALUE = 820.0F;
    private static final float FLOAT_VALUE_2 = 26.0F;
    private static final float FLOAT_VALUE_3 = 3.5F;
    private static final float FLOAT_VALUE_4 = 0.085F;
    private static final float FLOAT_VALUE_5 = 0.055F;
    private static final int INT_VALUE_2 = 6;
    private static final int INT_VALUE_3 = 7;
    private static final float FLOAT_VALUE_6 = 70.0F;
    private static final int INT_VALUE_4 = 24;
    private static final float FLOAT_VALUE_7 = 0.09F;
    private static final float FLOAT_VALUE_8 = 0.55F;
    private static final float FLOAT_VALUE_9 = 0.34F;
    private static final int INT_VALUE_5 = 3;
    private static final int INT_VALUE_6 = 49;
    private static final int INT_VALUE_7 = 34;
    private final KillEffect killEffect;
    private final Random random = new Random();
    private final List<BloomParticles.Data_km> list = new ArrayList<>();
    private final LightPipeline lightPipeline = new LightPipeline();
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);

    public BloomParticles(KillEffect killEffect) {
        this.killEffect = killEffect;
    }

    public void clear() {
        this.list.clear();
    }

    public void add(boolean beam, Vec3d pos, float height) {
        ArrayList flashes = new ArrayList();
        float[] seeds = new float[beam ? 102 : 0];

        for (int i = 0; i < seeds.length; i++) {
            seeds[i] = this.random.nextFloat();
        }

        for (int j = 0; !beam && j < LONG_VALUES.length; j++) {
            flashes.add(this.createBolts());
        }

        this.list.add(new BloomParticles.Data_km(beam, pos, height, System.currentTimeMillis(), flashes, seeds));
        if (this.list.size() > 8) {
            this.list.removeFirst();
        }
    }

    public void render(RenderEvent renderEvent) {
        long now = System.currentTimeMillis();
        float f = this.killEffect.duration.getValue() * 1000.0F;
        this.list.removeIf(data -> (float)(now - data.born()) > (data.beam() ? f : 820.0F));
        if (!this.list.isEmpty()) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);
            boolean throughWalls = this.killEffect.throughWalls.getValue();

            for (BloomParticles.Data_km data : this.list) {
                if (data.beam()) {
                    this.renderBurst(consumers, positionMatrix, camera, data, (float)(now - data.born()) / f, throughWalls);
                } else {
                    this.renderLightning(consumers, positionMatrix, camera, data, now - data.born(), throughWalls);
                }
            }

            consumers.draw();
        }
    }

    private float randomOffset(float var1) {
        return (this.random.nextFloat() * 2.0F - 1.0F) * var1;
    }

    private void renderLightning(Immediate consumers, Matrix4f positionMatrix, Camera camera, BloomParticles.Data_km data, long elapsed, boolean throughWalls) {
        Vec3d cameraPos = camera.getCameraPos();
        float deltaX = (float)(data.pos().x - cameraPos.x);
        float deltaY = (float)(data.pos().y - cameraPos.y);
        float deltaZ = (float)(data.pos().z - cameraPos.z);
        float boltSize = this.killEffect.boltSize.getValue();
        int color = this.killEffect.getColor();

        for (int j = 0; j < LONG_VALUES.length; j++) {
            float f4 = (float)(elapsed - LONG_VALUES[j]) / FLOAT_VALUES[j];
            if (!(f4 < 0.0F) && !(f4 >= 1.0F)) {
                float f5 = (1.0F - f4) * (1.0F - f4);

                for (BloomParticles.Flashe flashe : data.flashes().get(j)) {
                    this.lightPipeline.begin(flashe.points().length);
                    boolean flag = flashe.width() == 0.055F;

                    for (int k = 0; k < flashe.points().length; k++) {
                        Vector3f vector3f = flashe.points()[k];
                        float f6 = flag ? 1.0F : 1.0F - (float)k / (float)(flashe.points().length - 1);
                        this.lightPipeline
                            .add(
                                deltaX + vector3f.x,
                                deltaY + vector3f.y,
                                deltaZ + vector3f.z,
                                flashe.width() * boltSize * (0.35F + 0.65F * f6) * (0.5F + 0.5F * f5),
                                f5 * (0.3F + 0.7F * f6)
                            );
                    }

                    this.lightPipeline.drawLight(consumers, positionMatrix, color, 1.0F, throughWalls);
                }

                int color2 = ColorUtil.replAlpha(color, LightPipeline.toByte(f5 * 0.75F));
                BillboardPipeline.ground(consumers, positionMatrix, GHOST_BLOOM, cameraPos, data.pos().add(0.0, 0.03, 0.0), 6.0F * boltSize, 6.0F * boltSize, 0.0F, color2);
                BillboardPipeline.draw(
                    consumers, positionMatrix, GHOST_BLOOM, camera, cameraPos, data.pos().add(0.0, (double)data.height() * 0.4, 0.0), 3.4F * boltSize, 0.0F, color2, !throughWalls
                );
            }
        }
    }

    private List<BloomParticles.Flashe> createBolts() {
        ArrayList list = new ArrayList();
        Vector3f point = new Vector3f(this.randomOffset(3.5F), 26.0F, this.randomOffset(3.5F));
        Vector3f[] points = this.subdivideBolt(point, new Vector3f(0.0F, 0.03F, 0.0F), 6);
        list.add(new BloomParticles.Flashe(points, 0.055F));

        for (int i = 0; i < 6; i++) {
            Vector3f point2 = points[8 + this.random.nextInt(points.length - 16)];
            float f = this.random.nextFloat() * (float) (Math.PI * 2);
            float f1 = 1.5F + this.random.nextFloat() * 2.8F;
            Vector3f vector3f = new Vector3f(point2)
                .add(
                    MathHelper.cos((double)f) * f1,
                    -Math.min(point2.y * 0.8F, 1.5F + this.random.nextFloat() * 4.0F),
                    MathHelper.sin((double)f) * f1
                );
            list.add(new BloomParticles.Flashe(this.subdivideBolt(point2, vector3f, 4), 0.02475F));
        }

        for (int j = 0; j < 7; j++) {
            float f2 = (float) (Math.PI * 2) * ((float)j + this.random.nextFloat() * 0.8F) / 7.0F;
            float f3 = 0.9F + this.random.nextFloat() * 1.6F;
            Vector3f[] points2 = this.subdivideBolt(
                new Vector3f(0.0F, 0.04F, 0.0F), new Vector3f(MathHelper.cos((double)f2) * f3, 0.04F, MathHelper.sin((double)f2) * f3), 4
            );

            for (Vector3f point2 : points2) {
                point2.y = 0.04F;
            }

            list.add(new BloomParticles.Flashe(points2, 0.01925F));
        }

        return list;
    }

    private void drawRing(float deltaX, float deltaY, float deltaZ, float var4, float var5, float var6) {
        this.lightPipeline.begin(49);

        for (int i = 0; i < 49; i++) {
            float f = (float) (Math.PI * 2) * (float)i / 48.0F;
            this.lightPipeline.add(deltaX + MathHelper.cos((double)f) * var4, deltaY, deltaZ + MathHelper.sin((double)f) * var4, var5, var6);
        }
    }

    private Vector3f[] subdivideBolt(Vector3f point, Vector3f vector3f, int var3) {
        int i = 1 << var3;
        Vector3f[] vector3fs = new Vector3f[i + 1];
        vector3fs[0] = point;
        vector3fs[i] = vector3f;
        float f = point.distance(vector3f) * 0.085F * 2.0F;

        for (int j = i; j > 1; f *= 0.55F) {
            for (int k = j / 2; k < i; k += j) {
                vector3fs[k] = new Vector3f(vector3fs[k - j / 2])
                    .lerp(vector3fs[k + j / 2], 0.5F)
                    .add(this.randomOffset(f), this.randomOffset(f * 0.5F), this.randomOffset(f));
            }

            j /= 2;
        }

        return vector3fs;
    }

    private void renderBurst(Immediate consumers, Matrix4f positionMatrix, Camera camera, BloomParticles.Data_km data, float var5, boolean throughWalls) {
        Vec3d cameraPos = camera.getCameraPos();
        float deltaX = (float)(data.pos().x - cameraPos.x);
        float deltaY = (float)(data.pos().y - cameraPos.y);
        float deltaZ = (float)(data.pos().z - cameraPos.z);
        float power = this.killEffect.power.getValue();
        int color = this.killEffect.getColor();
        float clamped = MathHelper.clamp(var5 / 0.09F, 0.0F, 1.0F);
        float f5 = 1.0F - LightPipeline.smoothstep((var5 - 0.55F) / 0.45F);
        float f6 = Math.max(0.0F, 1.0F - Math.max(0.0F, var5 - 0.09F) / 0.22F);
        float f7 = 70.0F * (1.0F - clamped) * (1.0F - clamped);
        float f8 = 0.34F * power * f5 * (1.0F + 0.7F * f6 * clamped);
        this.lightPipeline.begin(24);

        for (int j = 0; j < 24; j++) {
            float f9 = (float)j / 23.0F;
            this.lightPipeline.add(deltaX, deltaY + MathHelper.lerp(f9 * f9, f7, 70.0F), deltaZ, f8, (1.0F - f9 * f9) * Math.min(1.0F, f5 * 2.0F));
        }

        this.lightPipeline
            .draw(
                consumers.getBuffer(throughWalls ? LightPipeline.GLOW_XRAY : LightPipeline.GLOW),
                positionMatrix,
                LightPipeline.GLOW_OFFSETS,
                LightPipeline.GLOW_ALPHA,
                3.4F,
                color,
                0.5F
            );
        this.lightPipeline
            .draw(
                consumers.getBuffer(throughWalls ? LightPipeline.FILL_XRAY : LightPipeline.FILL),
                positionMatrix,
                LightPipeline.GLOW_OFFSETS,
                LightPipeline.GLOW_ALPHA,
                1.0F,
                ColorUtil.overCol(color, -1, 0.75F),
                0.95F
            );
        if (!(clamped < 1.0F)) {
            float f20 = (var5 - 0.09F) / 0.90999997F;

            for (int k = 0; k < 3; k++) {
                float clamped2 = MathHelper.clamp((f20 - (float)k * 0.13F) / 0.55F, 0.0F, 1.0F);
                if (!(clamped2 <= 0.0F) && !(clamped2 >= 1.0F)) {
                    float f11 = 1.0F - (1.0F - clamped2) * (1.0F - clamped2);
                    this.drawRing(
                        deltaX,
                        deltaY + 0.05F + (k == 0 ? 0.0F : f11 * data.height() * 1.6F),
                        deltaZ,
                        (k == 0 ? 0.3F + f11 * 3.4F : 0.55F + f11 * 0.5F) * power,
                        0.03F,
                        (1.0F - clamped2) * (1.0F - clamped2)
                    );
                    this.lightPipeline.drawLight(consumers, positionMatrix, color, 1.0F, throughWalls);
                }
            }

            VertexConsumer buffer = consumers.getBuffer(throughWalls ? LightPipeline.FILL_XRAY : LightPipeline.FILL);
            int currentColor = ColorUtil.overCol(color, -1, 0.5F);

            for (int i1 = 0; i1 < 34; i1++) {
                float f12 = data.seeds()[i1 * 3];
                float f13 = (f20 * (1.2F + f12) + data.seeds()[i1 * 3 + 1]) % 1.0F;
                float f14 = data.seeds()[i1 * 3 + 2] * (float) (Math.PI * 2) + f20 * 1.6F;
                float f15 = (0.35F + f12 * 0.75F) * power;
                float deltaX2 = deltaX + MathHelper.cos((double)f14) * f15;
                float deltaZ2 = deltaZ + MathHelper.sin((double)f14) * f15;
                float deltaY2 = deltaY + f13 * data.height() * 2.6F;
                float f19 = MathHelper.sin((double)(f13 * (float) Math.PI)) * f5;
                this.lightPipeline.begin(2);
                this.lightPipeline.add(deltaX2, deltaY2, deltaZ2, 0.006F, 0.0F);
                this.lightPipeline.add(deltaX2, deltaY2 + 0.28F + f12 * 0.3F, deltaZ2, 0.016F, f19);
                this.lightPipeline.draw(buffer, positionMatrix, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, currentColor, 1.0F);
            }

            BillboardPipeline.ground(
                consumers,
                positionMatrix,
                GHOST_BLOOM,
                cameraPos,
                data.pos().add(0.0, 0.03, 0.0),
                (3.0F + 3.0F * f6) * power,
                (3.0F + 3.0F * f6) * power,
                0.0F,
                ColorUtil.replAlpha(color, LightPipeline.toByte(f5 * (0.45F + 0.5F * f6)))
            );
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_km(boolean beam, Vec3d pos, float height, long born, List<List<BloomParticles.Flashe>> flashes, float[] seeds) {
    }

    @Environment(EnvType.CLIENT)
    private static record Flashe(Vector3f[] points, float width) {
    }
}
