package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.TintSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Fire Flies",
    desc = "Ambient fireflies",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class FireFlies extends Module {
    private static final RenderPipeline RENDER_PIPELINE = priv_dif("fireflies_glow", DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer BLOOM_LAYER = layer("client_fireflies_bloom", RENDER_PIPELINE, "textures/particles/firefly_bloom.png");
    private static final RenderLayer RENDER_LAYER = priv_qif("client_fireflies_soft", RENDER_PIPELINE, "textures/particles/glow.png");
    private static final int INT_VALUE = 200;
    private static final int INT_VALUE_2 = 4;
    private static final int INT_VALUE_3 = 24;
    private static final int INT_VALUE_4 = 40;
    private static final int INT_VALUE_5 = 128;
    private static final int INT_VALUE_6 = 16;
    private static final float FLOAT_VALUE = 12.0F;
    private static final float FLOAT_VALUE_2 = 3.0F;
    private static final float FLOAT_VALUE_3 = 8.0F;
    private static final float FLOAT_VALUE_4 = 8.0F;
    private static final float FLOAT_VALUE_5 = 20.0F;
    private static final float FLOAT_VALUE_6 = 3.0F;
    private static final float FLOAT_VALUE_7 = (float) (Math.PI * 2);
    private static final float FLOAT_VALUE_8 = 14.0F;
    private static final float FLOAT_VALUE_9 = 10.0F;
    private static final double DOUBLE_VALUE = 4096.0;
    private final TintSettings color = new TintSettings(this, "Color", "Custom color", -11686);
    public final NumberSetting count = new NumberSetting(this, "Count", 40.0F, 5.0F, 200.0F, 1.0F);
    public final NumberSetting radius = new NumberSetting(this, "Radius", 18.0F, 6.0F, 48.0F, 1.0F);
    public final NumberSetting size = new NumberSetting(this, "Size", 0.22F, 0.05F, 1.0F, 0.01F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.2F, 3.0F, 0.1F);
    public final NumberSetting trailLength = new NumberSetting(this, "Trail length", 16.0F, 0.0F, 40.0F, 1.0F);
    public final BooleanSetting sparks = new BooleanSetting(this, "Sparks", true);
    public final BooleanSetting blink = new BooleanSetting(this, "Blink", false);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    private final List<FireFlies.Inner_hb> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(1048576);
    private final Mutable mutable = new Mutable();
    private final FireFlies.Inner_jk innerJk = new FireFlies.Inner_jk();
    private final Vector3f vector3f = new Vector3f();
    private double doubleValue;
    private double doubleValue2;
    private long longValue;
    private boolean flag;
    private double doubleValue3;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private double doubleValue7;
    private double doubleValue8;
    private float floatValue = 18.0F;

    public FireFlies() {
        this.color.mode.alias("Firefly", "Theme").alias("Palette", "Rainbow");
    }

    public static RenderLayer layer(String var0, RenderPipeline var1, String var2) {
        return RenderLayer.of(
            var0, RenderSetup.builder(var1).texture("Sampler0", Identifier.of("client", var2)).expectedBufferSize(32768).build()
        );
    }

    private void priv_rif() {
        this.list.clear();
        this.doubleValue = this.doubleValue2 = 0.0;
        this.flag = false;
        this.doubleValue6 = this.doubleValue7 = this.doubleValue8 = 0.0;
        this.floatValue = this.radius.getValue();
    }

    private void priv_zif(ThreadLocalRandom var1, float var2, float var3) {
        double d0 = mc.player.getX();
        double d1 = mc.player.getY();
        double d2 = mc.player.getZ();
        double d3 = 0.0;
        if (var3 > 0.12F) {
            double d4 = (double)var2 * 0.7;
            double d5 = (double)(var3 * 10.0F);
            d3 = d5 > d4 ? d4 / d5 : 1.0;
        }

        double d18 = this.doubleValue6 * 10.0 * d3;
        double d19 = this.doubleValue7 * 10.0 * d3;
        double d6 = this.doubleValue8 * 10.0 * d3;
        double d7 = var3 > 0.25F ? -Math.max(1.5, (double)var2 * 0.28) : -0.6;
        double d8 = var3 > 0.25F ? Math.max(4.5, (double)var2 * 0.36) : 4.2;

        for (int i = 0; i < 8; i++) {
            boolean flagx = var3 > 0.12F && var1.nextFloat() < 0.7F;
            double d9 = flagx ? d0 + d18 : d0;
            double d10 = flagx ? d1 + d19 : d1;
            double d11 = flagx ? d2 + d6 : d2;
            double d12 = var1.nextDouble() * Math.PI * 2.0;
            double d13 = var3 > 0.25F ? 1.5 : 3.0;
            double d14 = d13 + Math.sqrt(var1.nextDouble()) * Math.max(1.0, (double)var2 - d13);
            double d15 = d9 + Math.cos(d12) * d14;
            double d16 = d11 + Math.sin(d12) * d14;
            double d17 = d10 + var1.nextDouble(d7, d8);
            if (mc.world.isChunkLoaded(MathHelper.floor(d15) >> 4, MathHelper.floor(d16) >> 4) && !this.priv_eif(d15, d17, d16)) {
                this.list.add(new FireFlies.Inner_hb(d15, d17, d16, this.longValue++ * 170L, var1));
                return;
            }
        }
    }

    private void priv_sif(VertexConsumer var1, Matrix4f var2, FireFlies.Inner_hb var3, Vec3d var4, float var5, float var6, float var7, int var8) {
        float f = 0.014F + var6 * 0.055F;

        for (int i = 0; i < 16; i++) {
            if (!(var3.floatValues[i] < 0.0F)) {
                float f1 = var3.floatValues[i] + var5;
                if (!(f1 >= 12.0F)) {
                    float f2 = f1 / 12.0F;
                    float f3 = var7 * (1.0F - f2 * f2 * f2) * 0.75F;
                    if (!(f3 <= 0.004F)) {
                        int j = i * 3;
                        double d0 = var3.doubleValues2[j] + var3.doubleValues3[j] * (double)var5 - var4.x;
                        double d1 = var3.doubleValues2[j + 1] + var3.doubleValues3[j + 1] * (double)var5 - var4.y;
                        double d2 = var3.doubleValues2[j + 2] + var3.doubleValues3[j + 2] * (double)var5 - var4.z;
                        int k = ColorUtil.overCol(-1, var8, f2);
                        this.innerJk.priv_bbid(var1, var2, d0, d1, d2, f * (1.0F - 0.5F * f2), ColorUtil.replAlpha(k, f3));
                    }
                }
            }
        }
    }

    private static RenderPipeline priv_dif(String var0, DepthTestFunction var1) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(var1)
                .withDepthWrite(false)
                .withCull(false)
                .build()
        );
    }

    private static float priv_xif(float var0, float var1) {
        float f = var0 - (float)MathHelper.floor(var0);
        if (f >= var1) {
            float f2 = 1.0F - (f - var1) / (1.0F - var1);
            return 0.08F + 0.12F * f2 * f2;
        } else {
            float f1 = MathHelper.sin((double)(f / var1 * (float) Math.PI));
            return 0.2F + 0.8F * f1 * f1;
        }
    }

    private static RenderLayer priv_qif(String var0, RenderPipeline var1, String var2) {
        return RenderLayer.of(
            var0,
            RenderSetup.builder(var1).texture("Sampler0", Identifier.of("client", var2)).translucent().expectedBufferSize(131072).build()
        );
    }

    private boolean priv_eif(double var1, double var3, double var5) {
        this.mutable.set(var1, var3, var5);
        return mc.world.getBlockState(this.mutable).isFullCube(mc.world, this.mutable);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            float f = this.speed.getValue();
            this.doubleValue2 = this.doubleValue;
            this.doubleValue += 0.05 * (double)f;
            double d0 = mc.player.getX();
            double d1 = mc.player.getY();
            double d2 = mc.player.getZ();
            if (this.flag) {
                double d3 = d0 - this.doubleValue3;
                double d4 = d1 - this.doubleValue4;
                double d5 = d2 - this.doubleValue5;
                if (d3 * d3 + d4 * d4 + d5 * d5 > 4096.0) {
                    this.list.clear();
                    this.doubleValue6 = this.doubleValue7 = this.doubleValue8 = 0.0;
                } else {
                    this.doubleValue6 = this.doubleValue6 * 0.5 + d3 * 0.5;
                    this.doubleValue7 = this.doubleValue7 * 0.5 + d4 * 0.5;
                    this.doubleValue8 = this.doubleValue8 * 0.5 + d5 * 0.5;
                }
            } else {
                this.flag = true;
                this.doubleValue6 = this.doubleValue7 = this.doubleValue8 = 0.0;
            }

            this.doubleValue3 = d0;
            this.doubleValue4 = d1;
            this.doubleValue5 = d2;
            float f4 = (float)Math.sqrt(this.doubleValue6 * this.doubleValue6 + this.doubleValue7 * this.doubleValue7 + this.doubleValue8 * this.doubleValue8);
            float f1 = this.radius.getValue();
            float f5 = f1 + Math.min(f4 * 12.0F, 14.0F);
            this.floatValue = this.floatValue + (f5 - this.floatValue) * 0.15F;
            int i = Math.round(this.count.getValue());
            float f6 = this.floatValue;
            float f2 = f6 + 8.0F;
            float f3 = f2 * f2;
            int j = Math.round(this.trailLength.getValue());
            double d6 = d1 + 1.5;
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                FireFlies.Inner_hb fireflies$inner_hb = (FireFlies.Inner_hb)iterator.next();
                fireflies$inner_hb.floatValue14 += f;
                double d7 = fireflies$inner_hb.doubleValue - d0;
                double d8 = fireflies$inner_hb.doubleValue2 - d6;
                double d9 = fireflies$inner_hb.doubleValue3 - d2;
                if (!(fireflies$inner_hb.floatValue14 >= fireflies$inner_hb.floatValue) && !(d7 * d7 + d8 * d8 + d9 * d9 > (double)f3) && this.list.size() <= i
                    )
                 {
                    fireflies$inner_hb.priv_sid(this, threadlocalrandom, f, j, f6, d0, d1, d2);
                } else {
                    iterator.remove();
                }
            }

            int l = i - this.list.size();
            if (l > 0) {
                int i1 = Math.min(l, MathHelper.clamp((int)Math.ceil((double)((float)l * 0.3F)), 4, 24));

                for (int k = 0; k < i1; k++) {
                    this.priv_zif(threadlocalrandom, f6, f4);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_rif();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.list.isEmpty()) {
            float f = var1.getTickDelta();
            float f1 = this.size.getValue();
            float f2 = this.floatValue;
            float f3 = f2 * 0.72F;
            float f4 = Math.max(1.0F, f2 + 8.0F - f3);
            float f5 = (float)MathHelper.lerp((double)f, this.doubleValue2, this.doubleValue);
            int i = Math.round(this.trailLength.getValue());
            boolean flagx = this.blink.getValue();
            boolean flag1 = this.glow.getValue();
            boolean flag2 = this.sparks.getValue();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Vec3d vec3d1 = vec3d.negate();
            Quaternionf quaternionf = camera.getRotation();
            this.innerJk.priv_lid(quaternionf);
            quaternionf.transform(0.0F, 0.0F, -1.0F, this.vector3f);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

            for (FireFlies.Inner_hb fireflies$inner_hb : this.list) {
                double d0 = MathHelper.lerp((double)f, fireflies$inner_hb.doubleValue4, fireflies$inner_hb.doubleValue) - vec3d.x;
                double d1 = MathHelper.lerp((double)f, fireflies$inner_hb.doubleValue5, fireflies$inner_hb.doubleValue2) - vec3d.y;
                double d2 = MathHelper.lerp((double)f, fireflies$inner_hb.doubleValue6, fireflies$inner_hb.doubleValue3) - vec3d.z;
                if (!(d0 * (double)this.vector3f.x + d1 * (double)this.vector3f.y + d2 * (double)this.vector3f.z < -3.0)) {
                    float f6 = fireflies$inner_hb.floatValue14 + f * this.speed.getValue();
                    float f7 = Math.min(1.0F, Math.min(f6 / 8.0F, (fireflies$inner_hb.floatValue - f6) / 20.0F));
                    if (!(f7 <= 0.0F)) {
                        float f8 = (float)Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                        float f9 = f7 * (1.0F - MathHelper.clamp((f8 - f3) / f4, 0.0F, 1.0F));
                        if (!(f9 <= 0.01F)) {
                            float f10 = flagx
                                ? priv_xif(f5 * fireflies$inner_hb.floatValue5 + fireflies$inner_hb.floatValue4, fireflies$inner_hb.floatValue6)
                                : 1.0F;
                            float f11 = f9 * f10;
                            if (!(f11 <= 0.004F)) {
                                int j = this.color.get(fireflies$inner_hb.longValue);
                                if (flag2) {
                                    this.priv_sif(vertexconsumer, matrix4f, fireflies$inner_hb, vec3d, f, f1, f9, j);
                                }

                                float f12 = fireflies$inner_hb.priv_zid(f1);
                                if (i >= 2 && fireflies$inner_hb.intValue2 >= 2) {
                                    this.innerJk
                                        .priv_mid(
                                            vertexconsumer, matrix4f, fireflies$inner_hb, vec3d1, 1.0F, 1.0F, f, d0, d1, d2, f8, f12, f9, f10, i, flag1, j
                                        );
                                }

                                this.innerJk.priv_yid(vertexconsumer, matrix4f, d0, d1, d2, f12 * (0.88F + 0.12F * f11), j, f11, flag1);
                            }
                        }
                    }
                }
            }

            immediate.draw();
        }
    }

    public static void beam(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int var11
    ) {
        float f = (var2 + var5) * 0.5F;
        float f1 = (var3 + var6) * 0.5F;
        float f2 = (var4 + var7) * 0.5F;
        float f3 = var5 - var2;
        float f4 = var6 - var3;
        float f5 = var7 - var4;
        float f6 = f4 * f2 - f5 * f1;
        float f7 = f5 * f - f3 * f2;
        float f8 = f3 * f1 - f4 * f;
        float f9 = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        if (!(f9 < 1.0E-5F)) {
            f6 /= f9;
            f7 /= f9;
            f8 /= f9;
            var0.vertex(var1, var2 - f6 * var8, var3 - f7 * var8, var4 - f8 * var8).texture(0.5F, 0.0F).color(var10);
            var0.vertex(var1, var2 + f6 * var8, var3 + f7 * var8, var4 + f8 * var8).texture(0.5F, 1.0F).color(var10);
            var0.vertex(var1, var5 + f6 * var9, var6 + f7 * var9, var7 + f8 * var9).texture(0.5F, 1.0F).color(var11);
            var0.vertex(var1, var5 - f6 * var9, var6 - f7 * var9, var7 - f8 * var9).texture(0.5F, 0.0F).color(var11);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rif();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hb {
        private final double[] doubleValues = new double[120];
        private final double[] doubleValues2 = new double[48];
        private final double[] doubleValues3 = new double[48];
        private final float[] floatValues = new float[16];
        private final long longValue;
        private final float floatValue;
        private final float floatValue2;
        private final float floatValue3;
        private final float floatValue4;
        private final float floatValue5;
        private final float floatValue6;
        private final float floatValue7;
        private double doubleValue;
        private double doubleValue2;
        private double doubleValue3;
        private double doubleValue4;
        private double doubleValue5;
        private double doubleValue6;
        private float floatValue8;
        private float floatValue9;
        private float floatValue10;
        private float floatValue11;
        private float floatValue12;
        private float floatValue13;
        private float floatValue14;
        private int intValue;
        private int intValue2;
        private int intValue3;

        private Inner_hb(double var1, double var3, double var5, long var7, ThreadLocalRandom var9) {
            this.doubleValue = this.doubleValue4 = var1;
            this.doubleValue2 = this.doubleValue5 = var3;
            this.doubleValue3 = this.doubleValue6 = var5;
            this.longValue = var7;
            this.floatValue = 140.0F + var9.nextFloat() * 200.0F;
            this.floatValue2 = 0.06F + var9.nextFloat() * 0.06F;
            this.floatValue3 = 0.06F + var9.nextFloat() * 0.05F;
            this.floatValue4 = var9.nextFloat() * (float) (Math.PI * 2);
            this.floatValue5 = 0.35F + var9.nextFloat() * 0.75F;
            this.floatValue6 = 0.35F + var9.nextFloat() * 0.35F;
            this.floatValue7 = 0.8F + var9.nextFloat() * 0.4F;
            this.floatValue8 = this.floatValue9 = var9.nextFloat() * (float) (Math.PI * 2);
            this.floatValue10 = this.floatValue11 = this.floatValue2;
            this.floatValue12 = (var9.nextFloat() - 0.4F) * 0.06F;
            this.floatValue13 = 6.0F + var9.nextFloat() * 12.0F;
            Arrays.fill(this.floatValues, -1.0F);
        }

        private float priv_zid(float var1) {
            return (0.045F + var1 * 0.42F) * this.floatValue7;
        }

        private void priv_iid(int var1) {
            if (var1 < 2) {
                this.intValue2 = 0;
            } else {
                if (this.intValue2 == 40) {
                    this.intValue = (this.intValue + 1) % 40;
                    this.intValue2--;
                }

                int i = this.priv_uid(this.intValue2);
                this.doubleValues[i] = this.doubleValue;
                this.doubleValues[i + 1] = this.doubleValue2;
                this.doubleValues[i + 2] = this.doubleValue3;
                this.intValue2++;

                while (this.intValue2 > var1) {
                    this.intValue = (this.intValue + 1) % 40;
                    this.intValue2--;
                }
            }
        }

        private int priv_uid(int var1) {
            return (this.intValue + var1) % 40 * 3;
        }

        private void priv_xid(ThreadLocalRandom var1, float var2, double var3, double var5, double var7) {
            this.floatValue13 = 6.0F + var1.nextFloat() * 12.0F;
            if (var3 * var3 + var7 * var7 > (double)(var2 * var2) * 0.8) {
                this.floatValue9 = (float)Math.atan2(-var7, -var3) + (var1.nextFloat() - 0.5F) * 1.6F;
            } else {
                this.floatValue9 = this.floatValue8 + (var1.nextFloat() - 0.5F) * 3.2F;
            }

            this.floatValue11 = this.floatValue2 * (0.6F + var1.nextFloat() * 0.9F);
            float f = var5 < 0.0 ? 0.03F : (var5 > 3.5 ? -0.03F : 0.0F);
            this.floatValue12 = f + (var1.nextFloat() - 0.5F) * 0.05F;
        }

        private void priv_sid(FireFlies var1, ThreadLocalRandom var2, float var3, int var4, float var5, double var6, double var8, double var10) {
            this.floatValue13 -= var3;
            if (this.floatValue13 <= 0.0F) {
                this.priv_xid(var2, var5, this.doubleValue - var6, this.doubleValue2 - var8, this.doubleValue3 - var10);
            }

            float f = MathHelper.wrapDegrees((this.floatValue9 - this.floatValue8) * (180.0F / (float)Math.PI)) * (float) (Math.PI / 180.0);
            this.floatValue8 = this.floatValue8 + f * Math.min(1.0F, this.floatValue3 * var3);
            this.floatValue10 = this.floatValue10 + (this.floatValue11 - this.floatValue10) * Math.min(1.0F, 0.08F * var3);
            this.floatValue12 *= 0.97F;
            double d0 = (double)(this.floatValue10 * var3);
            double d1 = (double)MathHelper.cos((double)this.floatValue8) * d0;
            double d2 = (double)MathHelper.sin((double)this.floatValue8) * d0;
            double d3 = (double)((this.floatValue12 + MathHelper.sin((double)(this.floatValue14 * 0.21F + this.floatValue4)) * 0.011F) * var3);
            this.doubleValue4 = this.doubleValue;
            this.doubleValue5 = this.doubleValue2;
            this.doubleValue6 = this.doubleValue3;
            if (var1.priv_eif(this.doubleValue + d1, this.doubleValue2, this.doubleValue3)) {
                this.floatValue8 = (float) Math.PI - this.floatValue8;
                this.floatValue9 = this.floatValue8;
            } else {
                this.doubleValue += d1;
            }

            if (var1.priv_eif(this.doubleValue, this.doubleValue2, this.doubleValue3 + d2)) {
                this.floatValue8 = -this.floatValue8;
                this.floatValue9 = this.floatValue8;
            } else {
                this.doubleValue3 += d2;
            }

            if (var1.priv_eif(this.doubleValue, this.doubleValue2 + d3, this.doubleValue3)) {
                this.floatValue12 = d3 < 0.0 ? 0.03F : -0.03F;
            } else {
                this.doubleValue2 += d3;
            }

            this.priv_eid(var2, var3, d1, d2, var1.sparks.getValue());
            this.priv_iid(var4);
        }

        private void priv_eid(ThreadLocalRandom var1, float var2, double var3, double var5, boolean var7) {
            for (int i = 0; i < 16; i++) {
                if (!(this.floatValues[i] < 0.0F)) {
                    int j = i * 3;
                    this.doubleValues2[j] = this.doubleValues2[j] + this.doubleValues3[j];
                    this.doubleValues2[j + 1] = this.doubleValues2[j + 1] + this.doubleValues3[j + 1];
                    this.doubleValues2[j + 2] = this.doubleValues2[j + 2] + this.doubleValues3[j + 2];
                    this.doubleValues3[j] = this.doubleValues3[j] * 0.82;
                    this.doubleValues3[j + 1] = this.doubleValues3[j + 1] * 0.82 - 6.0E-4;
                    this.doubleValues3[j + 2] = this.doubleValues3[j + 2] * 0.82;
                    this.floatValues[i]++;
                    if (this.floatValues[i] >= 12.0F) {
                        this.floatValues[i] = -1.0F;
                    }
                }
            }

            if (var7 && !(var1.nextFloat() >= 0.7F * var2)) {
                int k = this.intValue3;
                this.intValue3 = (this.intValue3 + 1) % 16;
                int l = k * 3;
                this.doubleValues2[l] = this.doubleValue4;
                this.doubleValues2[l + 1] = this.doubleValue5;
                this.doubleValues2[l + 2] = this.doubleValue6;
                double d0 = 0.006 + var1.nextDouble() * 0.018;
                double d1 = var1.nextDouble() * Math.PI * 2.0;
                double d2 = (var1.nextDouble() - 0.5) * Math.PI * 0.6;
                this.doubleValues3[l] = Math.cos(d1) * Math.cos(d2) * d0 - var3 * 0.15;
                this.doubleValues3[l + 1] = Math.sin(d2) * d0;
                this.doubleValues3[l + 2] = Math.sin(d1) * Math.cos(d2) * d0 - var5 * 0.15;
                this.floatValues[k] = 0.0F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jk {
        private final Vector3f vector3f = new Vector3f();
        private final Vector3f vector3f2 = new Vector3f();
        private final float[] floatValues = new float[41];
        private final float[] floatValues2 = new float[41];
        private final float[] floatValues3 = new float[41];
        private final float[] floatValues4 = new float[41];

        private void priv_bbid(VertexConsumer var1, Matrix4f var2, double var3, double var5, double var7, float var9, int var10) {
            if (var10 >>> 24 != 0) {
                float f = (float)var3;
                float f1 = (float)var5;
                float f2 = (float)var7;
                float f3 = this.vector3f.x * var9;
                float f4 = this.vector3f.y * var9;
                float f5 = this.vector3f.z * var9;
                float f6 = this.vector3f2.x * var9;
                float f7 = this.vector3f2.y * var9;
                float f8 = this.vector3f2.z * var9;
                var1.vertex(var2, f - f3 + f6, f1 - f4 + f7, f2 - f5 + f8).texture(0.0F, 1.0F).color(var10);
                var1.vertex(var2, f + f3 + f6, f1 + f4 + f7, f2 + f5 + f8).texture(1.0F, 1.0F).color(var10);
                var1.vertex(var2, f + f3 - f6, f1 + f4 - f7, f2 + f5 - f8).texture(1.0F, 0.0F).color(var10);
                var1.vertex(var2, f - f3 - f6, f1 - f4 - f7, f2 - f5 - f8).texture(0.0F, 0.0F).color(var10);
            }
        }

        private void priv_yid(VertexConsumer var1, Matrix4f var2, double var3, double var5, double var7, float var9, int var10, float var11, boolean var12) {
            if (var12) {
                this.priv_bbid(var1, var2, var3, var5, var7, var9 * 2.5F, ColorUtil.replAlpha(var10, MathHelper.clamp(var11 * 0.28F, 0.0F, 1.0F)));
            }

            this.priv_bbid(
                var1,
                var2,
                var3,
                var5,
                var7,
                var9 * 1.25F,
                ColorUtil.replAlpha(ColorUtil.overCol(var10, -1, 0.25F), MathHelper.clamp(var11 * 0.78F, 0.0F, 1.0F))
            );
            this.priv_bbid(
                var1, var2, var3, var5, var7, var9 * 0.62F, ColorUtil.replAlpha(ColorUtil.overCol(var10, -1, 0.9F), MathHelper.clamp(var11, 0.0F, 1.0F))
            );
        }

        private void priv_lid(Quaternionf var1) {
            var1.transform(1.0F, 0.0F, 0.0F, this.vector3f);
            var1.transform(0.0F, 1.0F, 0.0F, this.vector3f2);
        }

        private void priv_nid(VertexConsumer var1, Matrix4f var2, int var3, float var4, float var5, float var6, float var7, boolean var8, int var9) {
            this.floatValues4[0] = 0.0F;

            for (int i = 1; i < var3; i++) {
                float f = this.floatValues[i] - this.floatValues[i - 1];
                float f1 = this.floatValues2[i] - this.floatValues2[i - 1];
                float f2 = this.floatValues3[i] - this.floatValues3[i - 1];
                this.floatValues4[i] = this.floatValues4[i - 1] + MathHelper.sqrt(f * f + f1 * f1 + f2 * f2);
            }

            float f15 = this.floatValues4[var3 - 1];
            if (!(f15 <= 1.0E-4F)) {
                float f16 = Math.max(Math.max(var5 * 0.14F, 0.004F), var4 * 0.0022F);
                int l1 = MathHelper.clamp((int)Math.ceil((double)(f15 / f16)), 2, 128);
                float f17 = f15 / (float)l1;
                float f3 = MathHelper.clamp(f17 / (var5 * 0.2F), 0.35F, 1.6F);
                float f4 = var6 * (0.45F + 0.55F * var7) * f3;
                int j = 0;

                for (int k = 0; k < l1; k++) {
                    float f5 = (float)k * f17;

                    while (j < var3 - 2 && this.floatValues4[j + 1] < f5) {
                        j++;
                    }

                    float f6 = this.floatValues4[j + 1] - this.floatValues4[j];
                    float f7 = f6 > 1.0E-6F ? MathHelper.clamp((f5 - this.floatValues4[j]) / f6, 0.0F, 1.0F) : 0.0F;
                    int l = Math.max(0, j - 1);
                    int i1 = Math.min(var3 - 1, j + 2);
                    float f8 = priv_aaid(this.floatValues[l], this.floatValues[j], this.floatValues[j + 1], this.floatValues[i1], f7);
                    float f9 = priv_aaid(this.floatValues2[l], this.floatValues2[j], this.floatValues2[j + 1], this.floatValues2[i1], f7);
                    float f10 = priv_aaid(this.floatValues3[l], this.floatValues3[j], this.floatValues3[j + 1], this.floatValues3[i1], f7);
                    float f11 = f5 / f15;
                    float f12 = (float)Math.pow((double)f11, 1.55);
                    float f13 = f4 * f12;
                    if (!(f13 <= 0.004F)) {
                        float f14 = var5 * (0.16F + 0.84F * (float)Math.pow((double)f11, 0.9));
                        int j1 = ColorUtil.overCol(var9, -1, 0.25F * f11 * f11);
                        int k1 = ColorUtil.overCol(var9, -1, 0.55F + 0.4F * f11);
                        if (var8) {
                            this.priv_bbid(
                                var1,
                                var2,
                                (double)f8,
                                (double)f9,
                                (double)f10,
                                f14 * 1.85F,
                                ColorUtil.replAlpha(var9, MathHelper.clamp(f13 * 0.055F, 0.0F, 1.0F))
                            );
                        }

                        this.priv_bbid(
                            var1, var2, (double)f8, (double)f9, (double)f10, f14, ColorUtil.replAlpha(j1, MathHelper.clamp(f13 * 0.14F, 0.0F, 1.0F))
                        );
                        this.priv_bbid(
                            var1,
                            var2,
                            (double)f8,
                            (double)f9,
                            (double)f10,
                            f14 * 0.48F,
                            ColorUtil.replAlpha(k1, MathHelper.clamp(f13 * f11 * 0.24F, 0.0F, 1.0F))
                        );
                    }
                }
            }
        }

        private static float priv_aaid(float var0, float var1, float var2, float var3, float var4) {
            float f = var4 * var4;
            float f1 = f * var4;
            return 0.5F
                * (2.0F * var1 + (var2 - var0) * var4 + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * f + (3.0F * var1 - var0 - 3.0F * var2 + var3) * f1);
        }

        private void priv_mid(
            VertexConsumer var1,
            Matrix4f var2,
            FireFlies.Inner_hb var3,
            Vec3d var4,
            float var5,
            float var6,
            float var7,
            double var8,
            double var10,
            double var12,
            float var14,
            float var15,
            float var16,
            float var17,
            int var18,
            boolean var19,
            int var20
        ) {
            int i = var3.intValue2;
            double[] adouble = var3.doubleValues;
            boolean flag = i >= 3 && i >= var18;
            if (flag) {
                int j = var3.priv_uid(0);
                int k = var3.priv_uid(1);
                this.floatValues[0] = (float)(var4.x + MathHelper.lerp((double)var7, adouble[j], adouble[k]) * (double)var5);
                this.floatValues2[0] = (float)(var4.y + MathHelper.lerp((double)var7, adouble[j + 1], adouble[k + 1]) * (double)var6);
                this.floatValues3[0] = (float)(var4.z + MathHelper.lerp((double)var7, adouble[j + 2], adouble[k + 2]) * (double)var5);
            } else {
                int l = var3.priv_uid(0);
                this.floatValues[0] = (float)(var4.x + adouble[l] * (double)var5);
                this.floatValues2[0] = (float)(var4.y + adouble[l + 1] * (double)var6);
                this.floatValues3[0] = (float)(var4.z + adouble[l + 2] * (double)var5);
            }

            for (int i1 = 1; i1 < i - 1; i1++) {
                int k1 = var3.priv_uid(i1);
                this.floatValues[i1] = (float)(var4.x + adouble[k1] * (double)var5);
                this.floatValues2[i1] = (float)(var4.y + adouble[k1 + 1] * (double)var6);
                this.floatValues3[i1] = (float)(var4.z + adouble[k1 + 2] * (double)var5);
            }

            int j1 = i;
            float f2 = (float)var8 - this.floatValues[i - 2];
            float f = (float)var10 - this.floatValues2[i - 2];
            float f1 = (float)var12 - this.floatValues3[i - 2];
            if (f2 * f2 + f * f + f1 * f1 > 1.0E-8F) {
                this.floatValues[i - 1] = (float)var8;
                this.floatValues2[i - 1] = (float)var10;
                this.floatValues3[i - 1] = (float)var12;
            } else {
                j1 = i - 1;
            }

            if (j1 >= 2) {
                this.priv_nid(var1, var2, j1, var14, var15, var16, var17, var19, var20);
            }
        }
    }
}
