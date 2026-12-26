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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/bk_bloom.png");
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

    public BloomParticles(KillEffect var1) {
        this.killEffect = var1;
    }

    public void clear() {
        this.list.clear();
    }

    public void add(boolean var1, Vec3d var2, float var3) {
        ArrayList arraylist = new ArrayList();
        float[] afloat = new float[var1 ? 102 : 0];

        for (int i = 0; i < afloat.length; i++) {
            afloat[i] = this.random.nextFloat();
        }

        for (int j = 0; !var1 && j < LONG_VALUES.length; j++) {
            arraylist.add(this.priv_rix());
        }

        this.list.add(new BloomParticles.Data_km(var1, var2, var3, System.currentTimeMillis(), arraylist, afloat));
        if (this.list.size() > 8) {
            this.list.removeFirst();
        }
    }

    public void render(RenderEvent var1) {
        long i = System.currentTimeMillis();
        float f = this.killEffect.duration.getValue() * 1000.0F;
        this.list.removeIf(var3 -> (float)(i - var3.born()) > (var3.beam() ? f : 820.0F));
        if (!this.list.isEmpty()) {
            Camera camera = IMinecraft.mc.gameRenderer.getCamera();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            boolean flag = this.killEffect.throughWalls.getValue();

            for (BloomParticles.Data_km bloomparticles$data_km : this.list) {
                if (bloomparticles$data_km.beam()) {
                    this.priv_eix(immediate, matrix4f, camera, bloomparticles$data_km, (float)(i - bloomparticles$data_km.born()) / f, flag);
                } else {
                    this.priv_xix(immediate, matrix4f, camera, bloomparticles$data_km, i - bloomparticles$data_km.born(), flag);
                }
            }

            immediate.draw();
        }
    }

    private float priv_six(float var1) {
        return (this.random.nextFloat() * 2.0F - 1.0F) * var1;
    }

    private void priv_xix(Immediate var1, Matrix4f var2, Camera var3, BloomParticles.Data_km var4, long var5, boolean var7) {
        Vec3d vec3d = var3.getCameraPos();
        float f = (float)(var4.pos().x - vec3d.x);
        float f1 = (float)(var4.pos().y - vec3d.y);
        float f2 = (float)(var4.pos().z - vec3d.z);
        float f3 = this.killEffect.boltSize.getValue();
        int i = this.killEffect.getColor();

        for (int j = 0; j < LONG_VALUES.length; j++) {
            float f4 = (float)(var5 - LONG_VALUES[j]) / FLOAT_VALUES[j];
            if (!(f4 < 0.0F) && !(f4 >= 1.0F)) {
                float f5 = (1.0F - f4) * (1.0F - f4);

                for (BloomParticles.Flashe bloomparticles$flashe : var4.flashes().get(j)) {
                    this.lightPipeline.begin(bloomparticles$flashe.points().length);
                    boolean flag = bloomparticles$flashe.width() == 0.055F;

                    for (int k = 0; k < bloomparticles$flashe.points().length; k++) {
                        Vector3f vector3f = bloomparticles$flashe.points()[k];
                        float f6 = flag ? 1.0F : 1.0F - (float)k / (float)(bloomparticles$flashe.points().length - 1);
                        this.lightPipeline
                            .add(
                                f + vector3f.x,
                                f1 + vector3f.y,
                                f2 + vector3f.z,
                                bloomparticles$flashe.width() * f3 * (0.35F + 0.65F * f6) * (0.5F + 0.5F * f5),
                                f5 * (0.3F + 0.7F * f6)
                            );
                    }

                    this.lightPipeline.drawLight(var1, var2, i, 1.0F, var7);
                }

                int l = ColorUtil.replAlpha(i, LightPipeline.toByte(f5 * 0.75F));
                BillboardPipeline.ground(var1, var2, IDENTIFIER, vec3d, var4.pos().add(0.0, 0.03, 0.0), 6.0F * f3, 6.0F * f3, 0.0F, l);
                BillboardPipeline.draw(
                    var1, var2, IDENTIFIER, var3, vec3d, var4.pos().add(0.0, (double)var4.height() * 0.4, 0.0), 3.4F * f3, 0.0F, l, !var7
                );
            }
        }
    }

    private List<BloomParticles.Flashe> priv_rix() {
        ArrayList arraylist = new ArrayList();
        Vector3f vector3f = new Vector3f(this.priv_six(3.5F), 26.0F, this.priv_six(3.5F));
        Vector3f[] avector3f = this.priv_zix(vector3f, new Vector3f(0.0F, 0.03F, 0.0F), 6);
        arraylist.add(new BloomParticles.Flashe(avector3f, 0.055F));

        for (int i = 0; i < 6; i++) {
            Vector3f vector3f1 = avector3f[8 + this.random.nextInt(avector3f.length - 16)];
            float f = this.random.nextFloat() * (float) (Math.PI * 2);
            float f1 = 1.5F + this.random.nextFloat() * 2.8F;
            Vector3f vector3f2 = new Vector3f(vector3f1)
                .add(
                    MathHelper.cos((double)f) * f1,
                    -Math.min(vector3f1.y * 0.8F, 1.5F + this.random.nextFloat() * 4.0F),
                    MathHelper.sin((double)f) * f1
                );
            arraylist.add(new BloomParticles.Flashe(this.priv_zix(vector3f1, vector3f2, 4), 0.02475F));
        }

        for (int j = 0; j < 7; j++) {
            float f2 = (float) (Math.PI * 2) * ((float)j + this.random.nextFloat() * 0.8F) / 7.0F;
            float f3 = 0.9F + this.random.nextFloat() * 1.6F;
            Vector3f[] avector3f1 = this.priv_zix(
                new Vector3f(0.0F, 0.04F, 0.0F), new Vector3f(MathHelper.cos((double)f2) * f3, 0.04F, MathHelper.sin((double)f2) * f3), 4
            );

            for (Vector3f vector3f3 : avector3f1) {
                vector3f3.y = 0.04F;
            }

            arraylist.add(new BloomParticles.Flashe(avector3f1, 0.01925F));
        }

        return arraylist;
    }

    private void priv_iix(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.lightPipeline.begin(49);

        for (int i = 0; i < 49; i++) {
            float f = (float) (Math.PI * 2) * (float)i / 48.0F;
            this.lightPipeline.add(var1 + MathHelper.cos((double)f) * var4, var2, var3 + MathHelper.sin((double)f) * var4, var5, var6);
        }
    }

    private Vector3f[] priv_zix(Vector3f var1, Vector3f var2, int var3) {
        int i = 1 << var3;
        Vector3f[] avector3f = new Vector3f[i + 1];
        avector3f[0] = var1;
        avector3f[i] = var2;
        float f = var1.distance(var2) * 0.085F * 2.0F;

        for (int j = i; j > 1; f *= 0.55F) {
            for (int k = j / 2; k < i; k += j) {
                avector3f[k] = new Vector3f(avector3f[k - j / 2])
                    .lerp(avector3f[k + j / 2], 0.5F)
                    .add(this.priv_six(f), this.priv_six(f * 0.5F), this.priv_six(f));
            }

            j /= 2;
        }

        return avector3f;
    }

    private void priv_eix(Immediate var1, Matrix4f var2, Camera var3, BloomParticles.Data_km var4, float var5, boolean var6) {
        Vec3d vec3d = var3.getCameraPos();
        float f = (float)(var4.pos().x - vec3d.x);
        float f1 = (float)(var4.pos().y - vec3d.y);
        float f2 = (float)(var4.pos().z - vec3d.z);
        float f3 = this.killEffect.power.getValue();
        int i = this.killEffect.getColor();
        float f4 = MathHelper.clamp(var5 / 0.09F, 0.0F, 1.0F);
        float f5 = 1.0F - LightPipeline.smoothstep((var5 - 0.55F) / 0.45F);
        float f6 = Math.max(0.0F, 1.0F - Math.max(0.0F, var5 - 0.09F) / 0.22F);
        float f7 = 70.0F * (1.0F - f4) * (1.0F - f4);
        float f8 = 0.34F * f3 * f5 * (1.0F + 0.7F * f6 * f4);
        this.lightPipeline.begin(24);

        for (int j = 0; j < 24; j++) {
            float f9 = (float)j / 23.0F;
            this.lightPipeline.add(f, f1 + MathHelper.lerp(f9 * f9, f7, 70.0F), f2, f8, (1.0F - f9 * f9) * Math.min(1.0F, f5 * 2.0F));
        }

        this.lightPipeline
            .draw(
                var1.getBuffer(var6 ? LightPipeline.GLOW_XRAY : LightPipeline.GLOW),
                var2,
                LightPipeline.GLOW_OFFSETS,
                LightPipeline.GLOW_ALPHA,
                3.4F,
                i,
                0.5F
            );
        this.lightPipeline
            .draw(
                var1.getBuffer(var6 ? LightPipeline.FILL_XRAY : LightPipeline.FILL),
                var2,
                LightPipeline.GLOW_OFFSETS,
                LightPipeline.GLOW_ALPHA,
                1.0F,
                ColorUtil.overCol(i, -1, 0.75F),
                0.95F
            );
        if (!(f4 < 1.0F)) {
            float f20 = (var5 - 0.09F) / 0.90999997F;

            for (int k = 0; k < 3; k++) {
                float f10 = MathHelper.clamp((f20 - (float)k * 0.13F) / 0.55F, 0.0F, 1.0F);
                if (!(f10 <= 0.0F) && !(f10 >= 1.0F)) {
                    float f11 = 1.0F - (1.0F - f10) * (1.0F - f10);
                    this.priv_iix(
                        f,
                        f1 + 0.05F + (k == 0 ? 0.0F : f11 * var4.height() * 1.6F),
                        f2,
                        (k == 0 ? 0.3F + f11 * 3.4F : 0.55F + f11 * 0.5F) * f3,
                        0.03F,
                        (1.0F - f10) * (1.0F - f10)
                    );
                    this.lightPipeline.drawLight(var1, var2, i, 1.0F, var6);
                }
            }

            VertexConsumer vertexconsumer = var1.getBuffer(var6 ? LightPipeline.FILL_XRAY : LightPipeline.FILL);
            int l = ColorUtil.overCol(i, -1, 0.5F);

            for (int i1 = 0; i1 < 34; i1++) {
                float f12 = var4.seeds()[i1 * 3];
                float f13 = (f20 * (1.2F + f12) + var4.seeds()[i1 * 3 + 1]) % 1.0F;
                float f14 = var4.seeds()[i1 * 3 + 2] * (float) (Math.PI * 2) + f20 * 1.6F;
                float f15 = (0.35F + f12 * 0.75F) * f3;
                float f16 = f + MathHelper.cos((double)f14) * f15;
                float f17 = f2 + MathHelper.sin((double)f14) * f15;
                float f18 = f1 + f13 * var4.height() * 2.6F;
                float f19 = MathHelper.sin((double)(f13 * (float) Math.PI)) * f5;
                this.lightPipeline.begin(2);
                this.lightPipeline.add(f16, f18, f17, 0.006F, 0.0F);
                this.lightPipeline.add(f16, f18 + 0.28F + f12 * 0.3F, f17, 0.016F, f19);
                this.lightPipeline.draw(vertexconsumer, var2, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, l, 1.0F);
            }

            BillboardPipeline.ground(
                var1,
                var2,
                IDENTIFIER,
                vec3d,
                var4.pos().add(0.0, 0.03, 0.0),
                (3.0F + 3.0F * f6) * f3,
                (3.0F + 3.0F * f6) * f3,
                0.0F,
                ColorUtil.replAlpha(i, LightPipeline.toByte(f5 * (0.45F + 0.5F * f6)))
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
