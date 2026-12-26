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
    private static final RenderPipeline PIPELINE = createPipeline("fireflies_glow", DepthTestFunction.LEQUAL_DEPTH_TEST);
    public static final RenderLayer BLOOM_LAYER = layer("client_fireflies_bloom", PIPELINE, "textures/particles/firefly_bloom.png");
    private static final RenderLayer RENDER_LAYER_10 = createRenderLayer("client_fireflies_soft", PIPELINE, "textures/particles/glow.png");
    private static final int INT_VALUE_113 = 200;
    private static final int INT_VALUE_114 = 4;
    private static final int INT_VALUE_115 = 24;
    private static final int INT_VALUE_116 = 40;
    private static final int INT_VALUE_117 = 128;
    private static final int INT_VALUE_118 = 16;
    private static final float FLOAT_VALUE_56 = 12.0F;
    private static final float FLOAT_VALUE_57 = 3.0F;
    private static final float FLOAT_VALUE_58 = 8.0F;
    private static final float FLOAT_VALUE_59 = 8.0F;
    private static final float FLOAT_VALUE_60 = 20.0F;
    private static final float FLOAT_VALUE_61 = 3.0F;
    private static final float FLOAT_VALUE_62 = (float) (Math.PI * 2);
    private static final float FLOAT_VALUE_63 = 14.0F;
    private static final float FLOAT_VALUE_64 = 10.0F;
    private static final double DOUBLE_VALUE_107 = 4096.0;
    private final TintSettings color = new TintSettings(this, "Color", "Custom color", -11686);
    public final NumberSetting count = new NumberSetting(this, "Count", 40.0F, 5.0F, 200.0F, 1.0F);
    public final NumberSetting radius = new NumberSetting(this, "Radius", 18.0F, 6.0F, 48.0F, 1.0F);
    public final NumberSetting size = new NumberSetting(this, "Size", 0.22F, 0.05F, 1.0F, 0.01F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.2F, 3.0F, 0.1F);
    public final NumberSetting trailLength = new NumberSetting(this, "Trail length", 16.0F, 0.0F, 40.0F, 1.0F);
    public final BooleanSetting sparks = new BooleanSetting(this, "Sparks", true);
    public final BooleanSetting blink = new BooleanSetting(this, "Blink", false);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    private final List<FireFlies.Inner_hb> list19 = new ArrayList<>();
    private final BufferAllocator bufferAllocator18 = new BufferAllocator(1048576);
    private final Mutable mutable = new Mutable();
    private final FireFlies.Inner_jk innerJk = new FireFlies.Inner_jk();
    private final Vector3f vector3f2 = new Vector3f();
    private double doubleValue18;
    private double doubleValue19;
    private long longValue29;
    private boolean flag130;
    private double doubleValue20;
    private double doubleValue21;
    private double doubleValue22;
    private double doubleValue23;
    private double doubleValue24;
    private double doubleValue25;
    private float radius2 = 18.0F;

    public FireFlies() {
        this.color.mode.alias("Firefly", "Theme").alias("Palette", "Rainbow");
    }

    public static RenderLayer layer(String text, RenderPipeline pipeline, String text2) {
        return RenderLayer.of(
            text, RenderSetup.builder(pipeline).texture("Sampler0", Identifier.of("client", text2)).expectedBufferSize(32768).build()
        );
    }

    private void resetState() {
        this.list19.clear();
        this.doubleValue18 = this.doubleValue19 = 0.0;
        this.flag130 = false;
        this.doubleValue23 = this.doubleValue24 = this.doubleValue25 = 0.0;
        this.radius2 = this.radius.getValue();
    }

    private void updateFlies(ThreadLocalRandom threadLocalRandom, float radius, float length) {
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        double d3 = 0.0;
        if (length > 0.12F) {
            double d4 = (double)radius * 0.7;
            double d5 = (double)(length * 10.0F);
            d3 = d5 > d4 ? d4 / d5 : 1.0;
        }

        double d18 = this.doubleValue23 * 10.0 * d3;
        double d19 = this.doubleValue24 * 10.0 * d3;
        double d6 = this.doubleValue25 * 10.0 * d3;
        double d7 = length > 0.25F ? -Math.max(1.5, (double)radius * 0.28) : -0.6;
        double d8 = length > 0.25F ? Math.max(4.5, (double)radius * 0.36) : 4.2;

        for (int i = 0; i < 8; i++) {
            boolean flagx = length > 0.12F && threadLocalRandom.nextFloat() < 0.7F;
            double d9 = flagx ? x + d18 : x;
            double d10 = flagx ? y + d19 : y;
            double d11 = flagx ? z + d6 : z;
            double d12 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
            double d13 = length > 0.25F ? 1.5 : 3.0;
            double d14 = d13 + Math.sqrt(threadLocalRandom.nextDouble()) * Math.max(1.0, (double)radius - d13);
            double d15 = d9 + Math.cos(d12) * d14;
            double d16 = d11 + Math.sin(d12) * d14;
            double d17 = d10 + threadLocalRandom.nextDouble(d7, d8);
            if (mc.world.isChunkLoaded(MathHelper.floor(d15) >> 4, MathHelper.floor(d16) >> 4) && !this.isSolidBlock(d15, d17, d16)) {
                this.list19.add(new FireFlies.Inner_hb(d15, d17, d16, this.longValue29++ * 170L, threadLocalRandom));
                return;
            }
        }
    }

    private void renderSparks(VertexConsumer buffer, Matrix4f positionMatrix, FireFlies.Inner_hb inner, Vec3d cameraPos, float tickDelta, float size, float var7, int to) {
        float f = 0.014F + size * 0.055F;

        for (int i = 0; i < 16; i++) {
            if (!(inner.floatValues[i] < 0.0F)) {
                float f1 = inner.floatValues[i] + tickDelta;
                if (!(f1 >= 12.0F)) {
                    float progress = f1 / 12.0F;
                    float alpha = var7 * (1.0F - progress * progress * progress) * 0.75F;
                    if (!(alpha <= 0.004F)) {
                        int j = i * 3;
                        double d0 = inner.doubleValues2[j] + inner.doubleValues3[j] * (double)tickDelta - cameraPos.x;
                        double d1 = inner.doubleValues2[j + 1] + inner.doubleValues3[j + 1] * (double)tickDelta - cameraPos.y;
                        double d2 = inner.doubleValues2[j + 2] + inner.doubleValues3[j + 2] * (double)tickDelta - cameraPos.z;
                        int color = ColorUtil.overCol(-1, to, progress);
                        this.innerJk.putBillboard(buffer, positionMatrix, d0, d1, d2, f * (1.0F - 0.5F * progress), ColorUtil.replAlpha(color, alpha));
                    }
                }
            }
        }
    }

    private static RenderPipeline createPipeline(String text, DepthTestFunction lequalDepthTest) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(lequalDepthTest)
                .withDepthWrite(false)
                .withCull(false)
                .build()
        );
    }

    private static float flicker(float var0, float var1) {
        float f = var0 - (float)MathHelper.floor(var0);
        if (f >= var1) {
            float f2 = 1.0F - (f - var1) / (1.0F - var1);
            return 0.08F + 0.12F * f2 * f2;
        } else {
            float sin = MathHelper.sin((double)(f / var1 * (float) Math.PI));
            return 0.2F + 0.8F * sin * sin;
        }
    }

    private static RenderLayer createRenderLayer(String text, RenderPipeline pipeline, String text2) {
        return RenderLayer.of(
            text,
            RenderSetup.builder(pipeline).texture("Sampler0", Identifier.of("client", text2)).translucent().expectedBufferSize(131072).build()
        );
    }

    private boolean isSolidBlock(double var1, double var3, double var5) {
        this.mutable.set(var1, var3, var5);
        return mc.world.getBlockState(this.mutable).isFullCube(mc.world, this.mutable);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            float speed = this.speed.getValue();
            this.doubleValue19 = this.doubleValue18;
            this.doubleValue18 += 0.05 * (double)speed;
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();
            if (this.flag130) {
                double deltaX = x - this.doubleValue20;
                double deltaY = y - this.doubleValue21;
                double deltaZ = z - this.doubleValue22;
                if (deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ > 4096.0) {
                    this.list19.clear();
                    this.doubleValue23 = this.doubleValue24 = this.doubleValue25 = 0.0;
                } else {
                    this.doubleValue23 = this.doubleValue23 * 0.5 + deltaX * 0.5;
                    this.doubleValue24 = this.doubleValue24 * 0.5 + deltaY * 0.5;
                    this.doubleValue25 = this.doubleValue25 * 0.5 + deltaZ * 0.5;
                }
            } else {
                this.flag130 = true;
                this.doubleValue23 = this.doubleValue24 = this.doubleValue25 = 0.0;
            }

            this.doubleValue20 = x;
            this.doubleValue21 = y;
            this.doubleValue22 = z;
            float length = (float)Math.sqrt(this.doubleValue23 * this.doubleValue23 + this.doubleValue24 * this.doubleValue24 + this.doubleValue25 * this.doubleValue25);
            float radius = this.radius.getValue();
            float f5 = radius + Math.min(length * 12.0F, 14.0F);
            this.radius2 = this.radius2 + (f5 - this.radius2) * 0.15F;
            int count = Math.round(this.count.getValue());
            float radius2 = this.radius2;
            float f2 = radius2 + 8.0F;
            float f3 = f2 * f2;
            int trailLength = Math.round(this.trailLength.getValue());
            double d6 = y + 1.5;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            Iterator iterator = this.list19.iterator();

            while (iterator.hasNext()) {
                FireFlies.Inner_hb inner = (FireFlies.Inner_hb)iterator.next();
                inner.floatValue14 += speed;
                double d7 = inner.doubleValue - x;
                double d8 = inner.doubleValue2 - d6;
                double d9 = inner.doubleValue3 - z;
                if (!(inner.floatValue14 >= inner.floatValue) && !(d7 * d7 + d8 * d8 + d9 * d9 > (double)f3) && this.list19.size() <= count
                    )
                 {
                    inner.tick(this, threadLocalRandom, speed, trailLength, radius2, x, y, z);
                } else {
                    iterator.remove();
                }
            }

            int l = count - this.list19.size();
            if (l > 0) {
                int i1 = Math.min(l, MathHelper.clamp((int)Math.ceil((double)((float)l * 0.3F)), 4, 24));

                for (int k = 0; k < i1; k++) {
                    this.updateFlies(threadLocalRandom, radius2, length);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.list19.isEmpty()) {
            float tickDelta = renderEvent.getTickDelta();
            float size = this.size.getValue();
            float radius = this.radius2;
            float f3 = radius * 0.72F;
            float f4 = Math.max(1.0F, radius + 8.0F - f3);
            float f5 = (float)MathHelper.lerp((double)tickDelta, this.doubleValue19, this.doubleValue18);
            int trailLength = Math.round(this.trailLength.getValue());
            boolean blink = this.blink.getValue();
            boolean glow = this.glow.getValue();
            boolean sparks = this.sparks.getValue();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            Vec3d vec = cameraPos.negate();
            Quaternionf rotation = camera.getRotation();
            this.innerJk.setRotation(rotation);
            rotation.transform(0.0F, 0.0F, -1.0F, this.vector3f2);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator18);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_10);

            for (FireFlies.Inner_hb inner : this.list19) {
                double d0 = MathHelper.lerp((double)tickDelta, inner.doubleValue4, inner.doubleValue) - cameraPos.x;
                double d1 = MathHelper.lerp((double)tickDelta, inner.doubleValue5, inner.doubleValue2) - cameraPos.y;
                double d2 = MathHelper.lerp((double)tickDelta, inner.doubleValue6, inner.doubleValue3) - cameraPos.z;
                if (!(d0 * (double)this.vector3f2.x + d1 * (double)this.vector3f2.y + d2 * (double)this.vector3f2.z < -3.0)) {
                    float f6 = inner.floatValue14 + tickDelta * this.speed.getValue();
                    float f7 = Math.min(1.0F, Math.min(f6 / 8.0F, (inner.floatValue - f6) / 20.0F));
                    if (!(f7 <= 0.0F)) {
                        float length = (float)Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                        float f9 = f7 * (1.0F - MathHelper.clamp((length - f3) / f4, 0.0F, 1.0F));
                        if (!(f9 <= 0.01F)) {
                            float f10 = blink
                                ? flicker(f5 * inner.floatValue5 + inner.floatValue4, inner.floatValue6)
                                : 1.0F;
                            float f11 = f9 * f10;
                            if (!(f11 <= 0.004F)) {
                                int from = this.color.get(inner.longValue);
                                if (sparks) {
                                    this.renderSparks(buffer, positionMatrix, inner, cameraPos, tickDelta, size, f9, from);
                                }

                                float f12 = inner.size(size);
                                if (trailLength >= 2 && inner.intValue2 >= 2) {
                                    this.innerJk
                                        .drawTrail(
                                            buffer, positionMatrix, inner, vec, 1.0F, 1.0F, tickDelta, d0, d1, d2, length, f12, f9, f10, trailLength, glow, from
                                        );
                                }

                                this.innerJk.drawGlow(buffer, positionMatrix, d0, d1, d2, f12 * (0.88F + 0.12F * f11), from, f11, glow);
                            }
                        }
                    }
                }
            }

            consumers.draw();
        }
    }

    public static void beam(
        VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int var11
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
        float length = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        if (!(length < 1.0E-5F)) {
            f6 /= length;
            f7 /= length;
            f8 /= length;
            buffer.vertex(positionMatrix, var2 - f6 * var8, var3 - f7 * var8, var4 - f8 * var8).texture(0.5F, 0.0F).color(var10);
            buffer.vertex(positionMatrix, var2 + f6 * var8, var3 + f7 * var8, var4 + f8 * var8).texture(0.5F, 1.0F).color(var10);
            buffer.vertex(positionMatrix, var5 + f6 * var9, var6 + f7 * var9, var7 + f8 * var9).texture(0.5F, 1.0F).color(var11);
            buffer.vertex(positionMatrix, var5 - f6 * var9, var6 - f7 * var9, var7 - f8 * var9).texture(0.5F, 0.0F).color(var11);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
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

        private Inner_hb(double var1, double var3, double var5, long var7, ThreadLocalRandom threadLocalRandom) {
            this.doubleValue = this.doubleValue4 = var1;
            this.doubleValue2 = this.doubleValue5 = var3;
            this.doubleValue3 = this.doubleValue6 = var5;
            this.longValue = var7;
            this.floatValue = 140.0F + threadLocalRandom.nextFloat() * 200.0F;
            this.floatValue2 = 0.06F + threadLocalRandom.nextFloat() * 0.06F;
            this.floatValue3 = 0.06F + threadLocalRandom.nextFloat() * 0.05F;
            this.floatValue4 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
            this.floatValue5 = 0.35F + threadLocalRandom.nextFloat() * 0.75F;
            this.floatValue6 = 0.35F + threadLocalRandom.nextFloat() * 0.35F;
            this.floatValue7 = 0.8F + threadLocalRandom.nextFloat() * 0.4F;
            this.floatValue8 = this.floatValue9 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
            this.floatValue10 = this.floatValue11 = this.floatValue2;
            this.floatValue12 = (threadLocalRandom.nextFloat() - 0.4F) * 0.06F;
            this.floatValue13 = 6.0F + threadLocalRandom.nextFloat() * 12.0F;
            Arrays.fill(this.floatValues, -1.0F);
        }

        private float size(float size) {
            return (0.045F + size * 0.42F) * this.floatValue7;
        }

        private void recordTrail(int trailLength) {
            if (trailLength < 2) {
                this.intValue2 = 0;
            } else {
                if (this.intValue2 == 40) {
                    this.intValue = (this.intValue + 1) % 40;
                    this.intValue2--;
                }

                int i = this.trailOffset(this.intValue2);
                this.doubleValues[i] = this.doubleValue;
                this.doubleValues[i + 1] = this.doubleValue2;
                this.doubleValues[i + 2] = this.doubleValue3;
                this.intValue2++;

                while (this.intValue2 > trailLength) {
                    this.intValue = (this.intValue + 1) % 40;
                    this.intValue2--;
                }
            }
        }

        private int trailOffset(int var1) {
            return (this.intValue + var1) % 40 * 3;
        }

        private void respawn(ThreadLocalRandom threadLocalRandom, float radius, double var3, double var5, double var7) {
            this.floatValue13 = 6.0F + threadLocalRandom.nextFloat() * 12.0F;
            if (var3 * var3 + var7 * var7 > (double)(radius * radius) * 0.8) {
                this.floatValue9 = (float)Math.atan2(-var7, -var3) + (threadLocalRandom.nextFloat() - 0.5F) * 1.6F;
            } else {
                this.floatValue9 = this.floatValue8 + (threadLocalRandom.nextFloat() - 0.5F) * 3.2F;
            }

            this.floatValue11 = this.floatValue2 * (0.6F + threadLocalRandom.nextFloat() * 0.9F);
            float f = var5 < 0.0 ? 0.03F : (var5 > 3.5 ? -0.03F : 0.0F);
            this.floatValue12 = f + (threadLocalRandom.nextFloat() - 0.5F) * 0.05F;
        }

        private void tick(FireFlies fireFlies, ThreadLocalRandom threadLocalRandom, float speed, int trailLength, float radius, double x, double y, double z) {
            this.floatValue13 -= speed;
            if (this.floatValue13 <= 0.0F) {
                this.respawn(threadLocalRandom, radius, this.doubleValue - x, this.doubleValue2 - y, this.doubleValue3 - z);
            }

            float f = MathHelper.wrapDegrees((this.floatValue9 - this.floatValue8) * (180.0F / (float)Math.PI)) * (float) (Math.PI / 180.0);
            this.floatValue8 = this.floatValue8 + f * Math.min(1.0F, this.floatValue3 * speed);
            this.floatValue10 = this.floatValue10 + (this.floatValue11 - this.floatValue10) * Math.min(1.0F, 0.08F * speed);
            this.floatValue12 *= 0.97F;
            double d0 = (double)(this.floatValue10 * speed);
            double d1 = (double)MathHelper.cos((double)this.floatValue8) * d0;
            double d2 = (double)MathHelper.sin((double)this.floatValue8) * d0;
            double d3 = (double)((this.floatValue12 + MathHelper.sin((double)(this.floatValue14 * 0.21F + this.floatValue4)) * 0.011F) * speed);
            this.doubleValue4 = this.doubleValue;
            this.doubleValue5 = this.doubleValue2;
            this.doubleValue6 = this.doubleValue3;
            if (fireFlies.isSolidBlock(this.doubleValue + d1, this.doubleValue2, this.doubleValue3)) {
                this.floatValue8 = (float) Math.PI - this.floatValue8;
                this.floatValue9 = this.floatValue8;
            } else {
                this.doubleValue += d1;
            }

            if (fireFlies.isSolidBlock(this.doubleValue, this.doubleValue2, this.doubleValue3 + d2)) {
                this.floatValue8 = -this.floatValue8;
                this.floatValue9 = this.floatValue8;
            } else {
                this.doubleValue3 += d2;
            }

            if (fireFlies.isSolidBlock(this.doubleValue, this.doubleValue2 + d3, this.doubleValue3)) {
                this.floatValue12 = d3 < 0.0 ? 0.03F : -0.03F;
            } else {
                this.doubleValue2 += d3;
            }

            this.updateSparks(threadLocalRandom, speed, d1, d2, fireFlies.sparks.getValue());
            this.recordTrail(trailLength);
        }

        private void updateSparks(ThreadLocalRandom threadLocalRandom, float speed, double var3, double var5, boolean sparks) {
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

            if (sparks && !(threadLocalRandom.nextFloat() >= 0.7F * speed)) {
                int k = this.intValue3;
                this.intValue3 = (this.intValue3 + 1) % 16;
                int l = k * 3;
                this.doubleValues2[l] = this.doubleValue4;
                this.doubleValues2[l + 1] = this.doubleValue5;
                this.doubleValues2[l + 2] = this.doubleValue6;
                double d0 = 0.006 + threadLocalRandom.nextDouble() * 0.018;
                double d1 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
                double d2 = (threadLocalRandom.nextDouble() - 0.5) * Math.PI * 0.6;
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
        private final Vector3f vector3f3 = new Vector3f();
        private final float[] floatValues2 = new float[41];
        private final float[] floatValues3 = new float[41];
        private final float[] floatValues4 = new float[41];
        private final float[] floatValues5 = new float[41];

        private void putBillboard(VertexConsumer buffer, Matrix4f positionMatrix, double var3, double var5, double var7, float var9, int var10) {
            if (var10 >>> 24 != 0) {
                float f = (float)var3;
                float f1 = (float)var5;
                float f2 = (float)var7;
                float f3 = this.vector3f.x * var9;
                float f4 = this.vector3f.y * var9;
                float f5 = this.vector3f.z * var9;
                float f6 = this.vector3f3.x * var9;
                float f7 = this.vector3f3.y * var9;
                float f8 = this.vector3f3.z * var9;
                buffer.vertex(positionMatrix, f - f3 + f6, f1 - f4 + f7, f2 - f5 + f8).texture(0.0F, 1.0F).color(var10);
                buffer.vertex(positionMatrix, f + f3 + f6, f1 + f4 + f7, f2 + f5 + f8).texture(1.0F, 1.0F).color(var10);
                buffer.vertex(positionMatrix, f + f3 - f6, f1 + f4 - f7, f2 + f5 - f8).texture(1.0F, 0.0F).color(var10);
                buffer.vertex(positionMatrix, f - f3 - f6, f1 - f4 - f7, f2 - f5 - f8).texture(0.0F, 0.0F).color(var10);
            }
        }

        private void drawGlow(VertexConsumer buffer, Matrix4f positionMatrix, double var3, double var5, double var7, float var9, int from, float var11, boolean glow) {
            if (glow) {
                this.putBillboard(buffer, positionMatrix, var3, var5, var7, var9 * 2.5F, ColorUtil.replAlpha(from, MathHelper.clamp(var11 * 0.28F, 0.0F, 1.0F)));
            }

            this.putBillboard(
                buffer,
                positionMatrix,
                var3,
                var5,
                var7,
                var9 * 1.25F,
                ColorUtil.replAlpha(ColorUtil.overCol(from, -1, 0.25F), MathHelper.clamp(var11 * 0.78F, 0.0F, 1.0F))
            );
            this.putBillboard(
                buffer, positionMatrix, var3, var5, var7, var9 * 0.62F, ColorUtil.replAlpha(ColorUtil.overCol(from, -1, 0.9F), MathHelper.clamp(var11, 0.0F, 1.0F))
            );
        }

        private void setRotation(Quaternionf rotation) {
            rotation.transform(1.0F, 0.0F, 0.0F, this.vector3f);
            rotation.transform(0.0F, 1.0F, 0.0F, this.vector3f3);
        }

        private void drawRibbon(VertexConsumer buffer, Matrix4f positionMatrix, int var3, float length, float var5, float var6, float var7, boolean glow, int from) {
            this.floatValues5[0] = 0.0F;

            for (int i = 1; i < var3; i++) {
                float f = this.floatValues2[i] - this.floatValues2[i - 1];
                float f1 = this.floatValues3[i] - this.floatValues3[i - 1];
                float f2 = this.floatValues4[i] - this.floatValues4[i - 1];
                this.floatValues5[i] = this.floatValues5[i - 1] + MathHelper.sqrt(f * f + f1 * f1 + f2 * f2);
            }

            float f15 = this.floatValues5[var3 - 1];
            if (!(f15 <= 1.0E-4F)) {
                float f16 = Math.max(Math.max(var5 * 0.14F, 0.004F), length * 0.0022F);
                int clamped = MathHelper.clamp((int)Math.ceil((double)(f15 / f16)), 2, 128);
                float f17 = f15 / (float)clamped;
                float clamped2 = MathHelper.clamp(f17 / (var5 * 0.2F), 0.35F, 1.6F);
                float f4 = var6 * (0.45F + 0.55F * var7) * clamped2;
                int j = 0;

                for (int k = 0; k < clamped; k++) {
                    float f5 = (float)k * f17;

                    while (j < var3 - 2 && this.floatValues5[j + 1] < f5) {
                        j++;
                    }

                    float f6 = this.floatValues5[j + 1] - this.floatValues5[j];
                    float clamped3 = f6 > 1.0E-6F ? MathHelper.clamp((f5 - this.floatValues5[j]) / f6, 0.0F, 1.0F) : 0.0F;
                    int l = Math.max(0, j - 1);
                    int i1 = Math.min(var3 - 1, j + 2);
                    float f8 = catmullRom(this.floatValues2[l], this.floatValues2[j], this.floatValues2[j + 1], this.floatValues2[i1], clamped3);
                    float f9 = catmullRom(this.floatValues3[l], this.floatValues3[j], this.floatValues3[j + 1], this.floatValues3[i1], clamped3);
                    float f10 = catmullRom(this.floatValues4[l], this.floatValues4[j], this.floatValues4[j + 1], this.floatValues4[i1], clamped3);
                    float f11 = f5 / f15;
                    float f12 = (float)Math.pow((double)f11, 1.55);
                    float f13 = f4 * f12;
                    if (!(f13 <= 0.004F)) {
                        float f14 = var5 * (0.16F + 0.84F * (float)Math.pow((double)f11, 0.9));
                        int color = ColorUtil.overCol(from, -1, 0.25F * f11 * f11);
                        int color2 = ColorUtil.overCol(from, -1, 0.55F + 0.4F * f11);
                        if (glow) {
                            this.putBillboard(
                                buffer,
                                positionMatrix,
                                (double)f8,
                                (double)f9,
                                (double)f10,
                                f14 * 1.85F,
                                ColorUtil.replAlpha(from, MathHelper.clamp(f13 * 0.055F, 0.0F, 1.0F))
                            );
                        }

                        this.putBillboard(
                            buffer, positionMatrix, (double)f8, (double)f9, (double)f10, f14, ColorUtil.replAlpha(color, MathHelper.clamp(f13 * 0.14F, 0.0F, 1.0F))
                        );
                        this.putBillboard(
                            buffer,
                            positionMatrix,
                            (double)f8,
                            (double)f9,
                            (double)f10,
                            f14 * 0.48F,
                            ColorUtil.replAlpha(color2, MathHelper.clamp(f13 * f11 * 0.24F, 0.0F, 1.0F))
                        );
                    }
                }
            }
        }

        private static float catmullRom(float var0, float var1, float var2, float var3, float var4) {
            float f = var4 * var4;
            float f1 = f * var4;
            return 0.5F
                * (2.0F * var1 + (var2 - var0) * var4 + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * f + (3.0F * var1 - var0 - 3.0F * var2 + var3) * f1);
        }

        private void drawTrail(
            VertexConsumer buffer,
            Matrix4f positionMatrix,
            FireFlies.Inner_hb inner,
            Vec3d vec,
            float var5,
            float var6,
            float tickDelta,
            double var8,
            double var10,
            double var12,
            float length,
            float var15,
            float var16,
            float var17,
            int trailLength,
            boolean glow,
            int from
        ) {
            int i = inner.intValue2;
            double[] adouble = inner.doubleValues;
            boolean flag = i >= 3 && i >= trailLength;
            if (flag) {
                int j = inner.trailOffset(0);
                int k = inner.trailOffset(1);
                this.floatValues2[0] = (float)(vec.x + MathHelper.lerp((double)tickDelta, adouble[j], adouble[k]) * (double)var5);
                this.floatValues3[0] = (float)(vec.y + MathHelper.lerp((double)tickDelta, adouble[j + 1], adouble[k + 1]) * (double)var6);
                this.floatValues4[0] = (float)(vec.z + MathHelper.lerp((double)tickDelta, adouble[j + 2], adouble[k + 2]) * (double)var5);
            } else {
                int l = inner.trailOffset(0);
                this.floatValues2[0] = (float)(vec.x + adouble[l] * (double)var5);
                this.floatValues3[0] = (float)(vec.y + adouble[l + 1] * (double)var6);
                this.floatValues4[0] = (float)(vec.z + adouble[l + 2] * (double)var5);
            }

            for (int i1 = 1; i1 < i - 1; i1++) {
                int k1 = inner.trailOffset(i1);
                this.floatValues2[i1] = (float)(vec.x + adouble[k1] * (double)var5);
                this.floatValues3[i1] = (float)(vec.y + adouble[k1 + 1] * (double)var6);
                this.floatValues4[i1] = (float)(vec.z + adouble[k1 + 2] * (double)var5);
            }

            int j1 = i;
            float f2 = (float)var8 - this.floatValues2[i - 2];
            float f = (float)var10 - this.floatValues3[i - 2];
            float f1 = (float)var12 - this.floatValues4[i - 2];
            if (f2 * f2 + f * f + f1 * f1 > 1.0E-8F) {
                this.floatValues2[i - 1] = (float)var8;
                this.floatValues3[i - 1] = (float)var10;
                this.floatValues4[i - 1] = (float)var12;
            } else {
                j1 = i - 1;
            }

            if (j1 >= 2) {
                this.drawRibbon(buffer, positionMatrix, j1, length, var15, var16, var17, glow, from);
            }
        }
    }
}
