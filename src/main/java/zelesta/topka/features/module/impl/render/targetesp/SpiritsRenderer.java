package zelesta.topka.features.module.impl.render.targetesp;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public final class SpiritsRenderer {
    public final SpiritsRenderer.Config config = new SpiritsRenderer.Config();
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final int INT_VALUE = 900;
    private static final float FLOAT_VALUE_2 = 0.004166667F;
    private static final double DOUBLE_VALUE = 42.0;
    private static final double DOUBLE_VALUE_2 = 12.0;
    private static final float FLOAT_VALUE_3 = 0.9F;
    private static final int INT_VALUE_2 = 170;
    private static final int INT_VALUE_3 = 32;
    private static final int INT_VALUE_4 = 16766042;
    private static final int INT_VALUE_5 = 8191899;
    private static final int INT_VALUE_6 = 16777215;
    private static final int[] INT_VALUES = new int[]{16774328, 16757820, 16734751, 14163514};
    private static final int[] INT_VALUES_2 = new int[]{8255999, 11122943, 15923199, 8255999};
    private static final int[] INT_VALUES_3 = new int[]{10181887, 4922326, 16732120, 10181887};
    private static final Identifier IDENTIFIER = Identifier.of("client", "spirits/bloom");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "spirits/sparkle");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "spirits/ring");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "spirits/glow");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/spirits"))
            .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/spirits_xray"))
            .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = priv_wmf("bloom", IDENTIFIER);
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "client_spirits_bloom_xray",
        RenderSetup.builder(RENDER_PIPELINE_2)
            .texture("Sampler0", IDENTIFIER, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR))
            .translucent()
            .build()
    );
    private static final RenderLayer RENDER_LAYER_3 = priv_wmf("sparkle", IDENTIFIER_2);
    private static final RenderLayer RENDER_LAYER_4 = priv_wmf("ring", IDENTIFIER_3);
    private static final RenderLayer RENDER_LAYER_5 = priv_wmf("glow", IDENTIFIER_4);
    private static boolean flag;
    private final Random random = new Random();
    private final List<SpiritsRenderer.Inner_sp> list = new ArrayList<>();
    private final List<SpiritsRenderer.Inner_sg> list2 = new ArrayList<>();
    private SpiritsRenderer.Mode_sa modeSa = SpiritsRenderer.Mode_sa.ORBIT;
    private float floatValue;
    private float floatValue2;
    private long longValue;
    private float floatValue3 = 1.0F;
    private LivingEntity livingEntity;
    private boolean flag2;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private float floatValue4 = 1.8F;
    private float floatValue5;
    private boolean flag3;
    private float floatValue6;
    private LivingEntity livingEntity2;
    private float floatValue7;
    private float floatValue8 = 99.0F;
    private int intValue;
    private boolean flag4;
    private double doubleValue7;
    private double doubleValue8;
    private double doubleValue9;
    private double doubleValue10;
    private double doubleValue11;
    private double doubleValue12;
    private float floatValue9 = 1.0F;
    private float floatValue10;
    private boolean flag5;
    private boolean flag6;
    private float floatValue11;
    private float floatValue12;
    private float floatValue13;
    private float floatValue14 = 1.0F;
    private float floatValue15 = -1.0F;
    private float floatValue16;
    private double doubleValue13;
    private double doubleValue14;
    private double doubleValue15;
    private final float[] floatValues = new float[170];
    private final float[] floatValues2 = new float[170];
    private final float[] floatValues3 = new float[170];
    private final float[] floatValues4 = new float[170];
    private final float[] floatValues5 = new float[170];
    private final float[] floatValues6 = new float[170];
    private final float[] floatValues7 = new float[170];
    private final float[] floatValues8 = new float[170];
    private final float[] floatValues9 = new float[170];
    private final int[] intValues = new int[32];
    private final int[] intValues2 = new int[32];
    private final ArrayList<SpiritsRenderer.Inner_sg> arrayList = new ArrayList<>();
    private double doubleValue16;
    private double doubleValue17;
    private double doubleValue18;
    private Matrix4f matrix4f;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private double doubleValue19;
    private double doubleValue20;
    private double doubleValue21;

    public void reset() {
        this.list.clear();
        this.list2.clear();
        this.modeSa = SpiritsRenderer.Mode_sa.ORBIT;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.longValue = 0L;
        this.livingEntity = null;
        this.flag2 = false;
        this.doubleValue4 = this.doubleValue5 = this.doubleValue6 = 0.0;
        this.floatValue6 = 0.0F;
        this.livingEntity2 = null;
        this.floatValue7 = 0.0F;
        this.intValue = 0;
        this.flag4 = false;
        this.floatValue10 = 0.0F;
        this.flag5 = false;
        this.flag6 = false;
        this.floatValue11 = 0.0F;
        this.floatValue12 = 0.0F;
        this.floatValue13 = 0.0F;
        this.floatValue15 = -1.0F;
    }

    public void render(MatrixStack var1, Immediate var2, LivingEntity var3, float var4, float var5) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.world != null && var3 != null) {
            priv_xmh();
            this.floatValue3 = var4;
            this.priv_mmf(var3, var5);
            this.priv_nmg(var1, var2);
        }
    }

    public static RenderLayer bloomLayer(boolean var0) {
        priv_xmh();
        return var0 ? RENDER_LAYER_2 : RENDER_LAYER;
    }

    public void onTotemPop(Entity var1) {
        if (var1 == this.livingEntity && !this.list.isEmpty()) {
            this.floatValue11 = 0.85F;
            this.floatValue12 = 1.0F;
            this.flag5 = false;
            this.floatValue10 = 0.0F;

            for (SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp : this.list) {
                this.priv_umg(0.45);
                double d0 = 10.0 + this.random.nextDouble() * 7.0;
                spiritsrenderer$inner_sp.vx = this.doubleValue16 * d0;
                spiritsrenderer$inner_sp.vy = this.doubleValue17 * d0;
                spiritsrenderer$inner_sp.vz = this.doubleValue18 * d0;
                spiritsrenderer$inner_sp.stun = 0.55F + this.random.nextFloat() * 0.25F;
                spiritsrenderer$inner_sp.recover = 0.0F;
                spiritsrenderer$inner_sp.dashTime = 0.0F;
                spiritsrenderer$inner_sp.flash = 1.0F;
            }

            this.priv_xmg(
                this.doubleValue, this.doubleValue2 + (double)this.floatValue4 * 0.55, this.doubleValue3, 150, 9.0F, 16766042, 8191899, 0.35F, true, 2.4F
            );
            this.priv_img(this.doubleValue, this.doubleValue2 + 0.03, this.doubleValue3, 1.35F);
        }
    }

    private void priv_nmg(MatrixStack var1, Immediate var2) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d vec3d = camera.getCameraPos();
        this.doubleValue19 = vec3d.x;
        this.doubleValue20 = vec3d.y;
        this.doubleValue21 = vec3d.z;
        this.matrix4f = var1.peek().getPositionMatrix();
        Quaternionf quaternionf = camera.getRotation();
        this.floatValue17 = 1.0F - 2.0F * (quaternionf.y * quaternionf.y + quaternionf.z * quaternionf.z);
        this.floatValue18 = 2.0F * (quaternionf.x * quaternionf.y + quaternionf.w * quaternionf.z);
        this.floatValue19 = 2.0F * (quaternionf.x * quaternionf.z - quaternionf.w * quaternionf.y);
        this.floatValue20 = 2.0F * (quaternionf.x * quaternionf.y - quaternionf.w * quaternionf.z);
        this.floatValue21 = 1.0F - 2.0F * (quaternionf.x * quaternionf.x + quaternionf.z * quaternionf.z);
        this.floatValue22 = 2.0F * (quaternionf.y * quaternionf.z + quaternionf.w * quaternionf.x);
        float f = this.config.brightness * this.floatValue3;
        if (this.floatValue10 > 0.01F || this.floatValue15 >= 0.0F) {
            this.priv_ymg(var2.getBuffer(RENDER_LAYER_5), f);
            var2.draw(RENDER_LAYER_5);
            this.priv_aamg(var2.getBuffer(RENDER_LAYER_4), f);
            var2.draw(RENDER_LAYER_4);
        }

        VertexConsumer vertexconsumer = var2.getBuffer(RENDER_LAYER);
        this.priv_bbmg(vertexconsumer, f);
        this.priv_tmh(vertexconsumer, f);
        this.priv_jmh(vertexconsumer, f);
        this.priv_kmh(vertexconsumer, f, false);
        var2.draw(RENDER_LAYER);
        VertexConsumer vertexconsumer1 = var2.getBuffer(RENDER_LAYER_3);
        this.priv_hmh(vertexconsumer1, f);
        this.priv_kmh(vertexconsumer1, f, true);
        var2.draw(RENDER_LAYER_3);
    }

    private static void priv_xmh() {
        if (!flag) {
            flag = true;
            short short1 = 128;
            priv_emh(IDENTIFIER, short1, (var0x, var1, var2) -> {
                float f = (float)((Math.exp((double)(-var2 * var2) * 5.0) - Math.exp(-5.0)) / (1.0 - Math.exp(-5.0)));
                return Math.max(0.0F, f);
            });
            priv_emh(IDENTIFIER_4, short1, (var0x, var1, var2) -> {
                float f = 1.0F - var2;
                return f <= 0.0F ? 0.0F : (float)Math.pow((double)f, 2.2);
            });
            priv_emh(IDENTIFIER_2, short1, (var0x, var1, var2) -> {
                float f = (float)(Math.exp((double)(-var1 * var1) * 600.0) * Math.pow((double)Math.max(0.0F, 1.0F - Math.abs(var0x)), 2.0));
                float f1 = (float)(Math.exp((double)(-var0x * var0x) * 600.0) * Math.pow((double)Math.max(0.0F, 1.0F - Math.abs(var1)), 2.0));
                float f2 = (float)Math.exp((double)(-var2 * var2) * 40.0);
                float f3 = (float)Math.exp((double)(-var2 * var2) * 8.0) * 0.25F;
                return Math.min(1.0F, f + f1 + f2 + f3) * (var2 < 1.0F ? 1.0F : 0.0F);
            });
            priv_emh(IDENTIFIER_3, short1, (var0x, var1, var2) -> {
                float f = priv_imh(0.8F, 0.84F, var2) * (1.0F - priv_imh(0.92F, 0.96F, var2));
                float f1 = priv_imh(0.55F, 0.57F, var2) * (1.0F - priv_imh(0.59F, 0.61F, var2)) * 0.8F;
                float f2 = (float)Math.atan2((double)var1, (double)var0x);
                float f3 = (float)Math.pow(Math.max(0.0, Math.cos((double)f2 * 16.0)), 40.0);
                float f4 = f3 * priv_imh(0.62F, 0.64F, var2) * (1.0F - priv_imh(0.76F, 0.78F, var2)) * 0.9F;
                float f5 = (1.0F - priv_imh(0.0F, 0.96F, var2)) * 0.08F;
                return Math.min(1.0F, f + f1 + f4 + f5);
            });
        }
    }

    private SpiritsRenderer.Inner_sg priv_emg(double var1, double var3, double var5) {
        if (this.list2.size() >= 900) {
            return null;
        } else {
            SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.arrayList.isEmpty()
                ? new SpiritsRenderer.Inner_sg()
                : this.arrayList.remove(this.arrayList.size() - 1);
            spiritsrenderer$inner_sg.x = var1;
            spiritsrenderer$inner_sg.y = var3;
            spiritsrenderer$inner_sg.z = var5;
            spiritsrenderer$inner_sg.vx = spiritsrenderer$inner_sg.vy = spiritsrenderer$inner_sg.vz = 0.0;
            spiritsrenderer$inner_sg.age = 0.0F;
            spiritsrenderer$inner_sg.life = 0.5F;
            spiritsrenderer$inner_sg.size = 0.05F;
            spiritsrenderer$inner_sg.gravity = 0.0F;
            spiritsrenderer$inner_sg.drag = 0.0F;
            spiritsrenderer$inner_sg.color = 16777215;
            spiritsrenderer$inner_sg.star = false;
            spiritsrenderer$inner_sg.rot = this.random.nextFloat() * (float) (Math.PI * 2);
            spiritsrenderer$inner_sg.spin = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.list2.add(spiritsrenderer$inner_sg);
            return spiritsrenderer$inner_sg;
        }
    }

    private static int priv_wmg(int var0, int var1, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = (int)((float)(var0 >> 16 & 0xFF) + (float)((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
        int j = (int)((float)(var0 >> 8 & 0xFF) + (float)((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
        int k = (int)((float)(var0 & 0xFF) + (float)((var1 & 0xFF) - (var0 & 0xFF)) * var2);
        return i << 16 | j << 8 | k;
    }

    private void priv_ymf() {
        int i = MathHelper.clamp(this.config.count, 1, 32);
        boolean flagx = this.list.isEmpty();

        while (this.list.size() < i) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = new SpiritsRenderer.Inner_sp(this.random);
            this.priv_aamf(spiritsrenderer$inner_sp);
            spiritsrenderer$inner_sp.spawnDelay = flagx ? 0.02F + (float)this.list.size() * 0.075F : 0.01F;
            this.list.add(spiritsrenderer$inner_sp);
        }

        while (this.list.size() > i) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp1 = this.list.remove(this.list.size() - 1);
            if (spiritsrenderer$inner_sp1.spawn > 0.2F) {
                this.priv_xmg(
                    spiritsrenderer$inner_sp1.x,
                    spiritsrenderer$inner_sp1.y,
                    spiritsrenderer$inner_sp1.z,
                    10,
                    2.2F,
                    this.priv_omg(this.list.size(), i + 1),
                    16777215,
                    0.2F,
                    true,
                    0.8F
                );
            }
        }
    }

    private void priv_nmf() {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            this.intValues[j] = this.priv_omg(j, i);
            this.intValues2[j] = this.priv_gmg(j, i);
        }
    }

    private void priv_bbmf() {
        for (SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp : this.list) {
            this.priv_aamf(spiritsrenderer$inner_sp);
            spiritsrenderer$inner_sp.dashTime = 0.0F;
            spiritsrenderer$inner_sp.stun = 0.0F;
        }

        this.list2.clear();
    }

    private void priv_lmf() {
        if (this.flag4) {
            for (SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp : this.list) {
                spiritsrenderer$inner_sp.flash = 1.0F;
                spiritsrenderer$inner_sp.dashTime = 0.0F;
            }

            int i = Math.max(1, this.list.size());

            for (int j = 0; j < 80; j++) {
                double d0 = this.random.nextDouble() * (float) (Math.PI * 2);
                double d1 = this.random.nextDouble() * 1.4;
                SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(
                    this.doubleValue7 + Math.cos(d0) * 0.2, this.doubleValue8 - 0.3, this.doubleValue9 + Math.sin(d0) * 0.2
                );
                if (spiritsrenderer$inner_sg == null) {
                    break;
                }

                spiritsrenderer$inner_sg.vx = Math.cos(d0) * d1;
                spiritsrenderer$inner_sg.vz = Math.sin(d0) * d1;
                spiritsrenderer$inner_sg.vy = 3.5 + this.random.nextDouble() * 5.0;
                spiritsrenderer$inner_sg.life = 1.1F + this.random.nextFloat() * 0.8F;
                spiritsrenderer$inner_sg.size = 0.05F + this.random.nextFloat() * 0.07F;
                spiritsrenderer$inner_sg.gravity = 4.0F;
                spiritsrenderer$inner_sg.drag = 1.1F;
                spiritsrenderer$inner_sg.star = this.random.nextFloat() < 0.35F;
                spiritsrenderer$inner_sg.color = priv_wmg(this.intValues[this.random.nextInt(i)], 16777215, this.random.nextFloat() * 0.5F);
            }

            this.priv_img(this.doubleValue7, this.doubleValue8 - (double)this.livingEntity2.getHeight() * 0.55 + 0.03, this.doubleValue9, 0.9F);
            priv_vmg(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, this.doubleValue7, this.doubleValue8, this.doubleValue9, 0.7F, 1.4F);
        }
    }

    private void priv_xmg(double var1, double var3, double var5, int var7, float var8, int var9, int var10, float var11, boolean var12, float var13) {
        var7 = (int)((float)var7 * this.config.sparkDensity);

        for (int i = 0; i < var7; i++) {
            SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(var1, var3, var5);
            if (spiritsrenderer$inner_sg == null) {
                return;
            }

            this.priv_umg((double)var11);
            double d0 = (double)var8 * (0.35 + this.random.nextDouble() * 0.65);
            spiritsrenderer$inner_sg.vx = this.doubleValue16 * d0;
            spiritsrenderer$inner_sg.vy = this.doubleValue17 * d0;
            spiritsrenderer$inner_sg.vz = this.doubleValue18 * d0;
            spiritsrenderer$inner_sg.life = var13 * (0.6F + this.random.nextFloat() * 0.6F);
            spiritsrenderer$inner_sg.size = 0.04F + this.random.nextFloat() * 0.06F;
            spiritsrenderer$inner_sg.gravity = 2.5F;
            spiritsrenderer$inner_sg.drag = 1.8F;
            spiritsrenderer$inner_sg.star = var12 && this.random.nextFloat() < 0.4F;
            spiritsrenderer$inner_sg.color = priv_wmg(var9, var10, this.random.nextFloat() * 0.6F);
        }
    }

    private void priv_mmf(LivingEntity var1, float var2) {
        long i = System.nanoTime();
        float f = this.longValue == 0L ? 0.0F : (float)(i - this.longValue) / 1.0E9F;
        this.longValue = i;
        f = MathHelper.clamp(f, 0.0F, 0.05F);
        if (MinecraftClient.getInstance().isPaused()) {
            f = 0.0F;
        }

        Vec3d vec3d = var1.getLerpedPos(var2);
        this.floatValue4 = var1.getHeight();
        this.floatValue5 = (float)Math.toRadians((double)var1.getBodyYaw());
        this.flag3 = var1.isGliding();
        this.livingEntity = var1;
        boolean flagx = !this.flag2
            || priv_pmh(vec3d.x - this.doubleValue, vec3d.y - this.doubleValue2, vec3d.z - this.doubleValue3) > 144.0;
        if (flagx) {
            this.doubleValue4 = this.doubleValue5 = this.doubleValue6 = 0.0;
        } else if (f > 0.0F) {
            float f1 = 1.0F - (float)Math.exp((double)(-f * 10.0F));
            this.doubleValue4 = this.doubleValue4 + ((vec3d.x - this.doubleValue) / (double)f - this.doubleValue4) * (double)f1;
            this.doubleValue5 = this.doubleValue5 + ((vec3d.y - this.doubleValue2) / (double)f - this.doubleValue5) * (double)f1;
            this.doubleValue6 = this.doubleValue6 + ((vec3d.z - this.doubleValue3) / (double)f - this.doubleValue6) * (double)f1;
        }

        this.doubleValue = vec3d.x;
        this.doubleValue2 = vec3d.y;
        this.doubleValue3 = vec3d.z;
        this.flag2 = true;
        this.priv_ymf();
        this.priv_nmf();
        if (flagx) {
            this.priv_bbmf();
        }

        if (!(f <= 0.0F)) {
            this.floatValue2 += f;
            this.priv_amg(var2, f);
            this.priv_tmg(var1, f);
            this.priv_hmg(f);
            this.priv_smg(f);
            if (this.floatValue15 >= 0.0F) {
                this.floatValue15 += f;
                if (this.floatValue15 > 0.9F) {
                    this.floatValue15 = -1.0F;
                }
            }
        }
    }

    private void priv_amg(float var1, float var2) {
        this.floatValue8 += var2;
        if (this.floatValue7 > 0.0F) {
            this.floatValue7 -= var2;
        }

        if (this.livingEntity2 != null && !(this.floatValue7 <= 0.0F)) {
            Vec3d vec3d = this.livingEntity2.getLerpedPos(var1);
            double d0 = vec3d.x;
            double d1 = vec3d.y + (double)this.livingEntity2.getHeight() * 0.55;
            double d2 = vec3d.z;
            if (this.flag4) {
                float f = 1.0F - (float)Math.exp((double)(-var2 * 10.0F));
                this.doubleValue10 = this.doubleValue10 + ((d0 - this.doubleValue7) / (double)var2 - this.doubleValue10) * (double)f;
                this.doubleValue11 = this.doubleValue11 + ((d1 - this.doubleValue8) / (double)var2 - this.doubleValue11) * (double)f;
                this.doubleValue12 = this.doubleValue12 + ((d2 - this.doubleValue9) / (double)var2 - this.doubleValue12) * (double)f;
            } else {
                this.doubleValue10 = this.doubleValue11 = this.doubleValue12 = 0.0;
            }

            this.doubleValue7 = d0;
            this.doubleValue8 = d1;
            this.doubleValue9 = d2;
            this.flag4 = true;
            this.floatValue9 = this.livingEntity2.getWidth() * 0.7F + 0.5F * this.config.radius;
            if (this.intValue > 0) {
                this.priv_bmg();
            }
        } else {
            this.livingEntity2 = null;
            this.flag4 = false;
            this.intValue = 0;
        }
    }

    private void priv_tmg(LivingEntity var1, float var2) {
        double d0 = Math.sqrt(this.doubleValue4 * this.doubleValue4 + this.doubleValue6 * this.doubleValue6);
        boolean flagx = var1.isOnGround();
        if (d0 < 0.8 && flagx) {
            this.floatValue6 += var2;
        } else {
            this.floatValue6 = 0.0F;
        }

        this.priv_cmg(var1, d0, flagx, var2);
        if (this.floatValue11 > 0.0F) {
            this.floatValue11 -= var2;
        }

        this.floatValue12 = Math.max(0.0F, this.floatValue12 - var2 * 0.55F);
        SpiritsRenderer.Mode_sa spiritsrenderer$mode_sa;
        if (this.floatValue11 > 0.0F) {
            spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.NOVA;
        } else if (this.flag5) {
            spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.CHARGE;
        } else if (this.livingEntity2 != null && this.flag4) {
            spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.HUNT;
        } else if ((!var1.isSprinting() || !(d0 > 4.5)) && (!this.flag3 || !(d0 > 3.0)) && !(d0 > 8.0)) {
            if (this.floatValue6 > 1.6F) {
                spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.HALO;
            } else {
                spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.ORBIT;
            }
        } else {
            spiritsrenderer$mode_sa = SpiritsRenderer.Mode_sa.STREAM;
        }

        if (spiritsrenderer$mode_sa != this.modeSa) {
            this.modeSa = spiritsrenderer$mode_sa;
            this.floatValue = 0.0F;
        } else {
            this.floatValue += var2;
        }
        float f = switch (this.modeSa) {
            case CHARGE -> 0.75F;
            case HALO -> 1.0F;
            default -> 0.0F;
        };
        this.floatValue13 = priv_omh(this.floatValue13, f, var2 * 2.5F);
    }

    private int priv_omg(int var1, int var2) {
        float f = var2 <= 1 ? 0.0F : (float)var1 / (float)var2;
        int i = this.priv_pmg(f);
        if (this.floatValue12 > 0.001F) {
            i = priv_wmg(i, 16766042, this.floatValue12 * 0.8F);
        }

        return this.priv_fmg(i);
    }

    private int priv_gmg(int var1, int var2) {
        float f = (var2 <= 1 ? 0.0F : (float)var1 / (float)var2) + 0.35F;
        int i = this.priv_pmg(f);
        if (this.floatValue12 > 0.001F) {
            i = priv_wmg(i, 8191899, this.floatValue12 * 0.6F);
        }

        return this.priv_fmg(i);
    }

    private void priv_img(double var1, double var3, double var5, float var7) {
        this.doubleValue13 = var1;
        this.doubleValue14 = var3;
        this.doubleValue15 = var5;
        this.floatValue15 = 0.0F;
        this.floatValue16 = var7;
    }

    private void priv_umg(double var1) {
        double d0 = this.random.nextDouble() * (float) (Math.PI * 2);
        double d1 = this.random.nextDouble() * 2.0 - 1.0;
        double d2 = Math.sqrt(1.0 - d1 * d1);
        double d3 = d2 * Math.cos(d0);
        double d4 = d1 + var1;
        double d5 = d2 * Math.sin(d0);
        double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        this.doubleValue16 = d3 / d6;
        this.doubleValue17 = d4 / d6;
        this.doubleValue18 = d5 / d6;
    }

    private static RenderLayer priv_wmf(String var0, Identifier var1) {
        return RenderLayer.of(
            "client_spirits_" + var0,
            RenderSetup.builder(RENDER_PIPELINE)
                .texture("Sampler0", var1, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR))
                .translucent()
                .build()
        );
    }

    private static void priv_vmg(SoundEvent var0, double var1, double var3, double var5, float var7, float var8) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.world != null && minecraftclient.player != null) {
            minecraftclient.world.playSound(minecraftclient.player, var1, var3, var5, var0, SoundCategory.PLAYERS, var7, var8);
        }
    }

    private static double priv_pmh(double var0, double var2, double var4) {
        return var0 * var0 + var2 * var2 + var4 * var4;
    }

    private void priv_hmg(float var1) {
        int i = this.list.size();
        if (i != 0) {
            float f = 46.0F * (0.55F + 0.45F * this.config.speed);
            float f1 = 0.3F + 0.7F * priv_gmh(Math.min(1.0F, this.floatValue / 0.6F));
            float f2 = 0.28F * this.config.size * (1.0F - this.floatValue10 * 0.6F);
            float f3 = f2 * f2;

            for (int j = 0; j < i; j++) {
                this.priv_kmg(this.list.get(j), j, i);
            }

            this.floatValue14 = this.priv_qmg(i);
            int i1 = Math.max(1, Math.min(12, (int)Math.ceil((double)(var1 / 0.004166667F))));
            float f4 = var1 / (float)i1;

            for (int k = 0; k < i1; k++) {
                for (int l = 0; l < i; l++) {
                    SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(l);
                    if (!(spiritsrenderer$inner_sp.spawnDelay > 0.0F)) {
                        double d0;
                        double d1;
                        double d2;
                        if (spiritsrenderer$inner_sp.dashTime > 0.0F) {
                            float f5 = 380.0F;
                            float f6 = 2.0F * MathHelper.sqrt(f5) * 0.42F;
                            d0 = (double)f5 * (spiritsrenderer$inner_sp.dashX - spiritsrenderer$inner_sp.x) - (double)f6 * spiritsrenderer$inner_sp.vx;
                            d1 = (double)f5 * (spiritsrenderer$inner_sp.dashY - spiritsrenderer$inner_sp.y) - (double)f6 * spiritsrenderer$inner_sp.vy;
                            d2 = (double)f5 * (spiritsrenderer$inner_sp.dashZ - spiritsrenderer$inner_sp.z) - (double)f6 * spiritsrenderer$inner_sp.vz;
                        } else if (spiritsrenderer$inner_sp.stun > 0.0F) {
                            d0 = -1.2 * spiritsrenderer$inner_sp.vx;
                            d1 = -1.2 * spiritsrenderer$inner_sp.vy - 6.0;
                            d2 = -1.2 * spiritsrenderer$inner_sp.vz;
                        } else {
                            float f7 = f * spiritsrenderer$inner_sp.kMul * f1 * (0.12F + 0.88F * spiritsrenderer$inner_sp.recover);
                            float f8 = 2.0F * MathHelper.sqrt(f7) * 0.7F;
                            d0 = (double)f7 * (spiritsrenderer$inner_sp.tx - spiritsrenderer$inner_sp.x)
                                + (double)f8 * (spiritsrenderer$inner_sp.tvx - spiritsrenderer$inner_sp.vx);
                            d1 = (double)f7 * (spiritsrenderer$inner_sp.ty - spiritsrenderer$inner_sp.y)
                                + (double)f8 * (spiritsrenderer$inner_sp.tvy - spiritsrenderer$inner_sp.vy);
                            d2 = (double)f7 * (spiritsrenderer$inner_sp.tz - spiritsrenderer$inner_sp.z)
                                + (double)f8 * (spiritsrenderer$inner_sp.tvz - spiritsrenderer$inner_sp.vz);
                        }

                        for (int k1 = 0; k1 < i; k1++) {
                            if (k1 != l) {
                                SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp2 = this.list.get(k1);
                                if (!(spiritsrenderer$inner_sp2.spawnDelay > 0.0F)) {
                                    double d3 = spiritsrenderer$inner_sp.x - spiritsrenderer$inner_sp2.x;
                                    double d4 = spiritsrenderer$inner_sp.y - spiritsrenderer$inner_sp2.y;
                                    double d5 = spiritsrenderer$inner_sp.z - spiritsrenderer$inner_sp2.z;
                                    double d6 = d3 * d3 + d4 * d4 + d5 * d5;
                                    if (!(d6 >= (double)f3) && !(d6 < 1.0E-8)) {
                                        double d7 = Math.sqrt(d6);
                                        double d8 = ((double)f2 - d7) / (double)f2 * 14.0 / d7;
                                        d0 += d3 * d8;
                                        d1 += d4 * d8;
                                        d2 += d5 * d8;
                                    }
                                }
                            }
                        }

                        spiritsrenderer$inner_sp.vx += d0 * (double)f4;
                        spiritsrenderer$inner_sp.vy += d1 * (double)f4;
                        spiritsrenderer$inner_sp.vz += d2 * (double)f4;
                        double d9 = spiritsrenderer$inner_sp.speed();
                        if (d9 > 42.0) {
                            double d10 = 42.0 / d9;
                            spiritsrenderer$inner_sp.vx *= d10;
                            spiritsrenderer$inner_sp.vy *= d10;
                            spiritsrenderer$inner_sp.vz *= d10;
                        }

                        spiritsrenderer$inner_sp.x = spiritsrenderer$inner_sp.x + spiritsrenderer$inner_sp.vx * (double)f4;
                        spiritsrenderer$inner_sp.y = spiritsrenderer$inner_sp.y + spiritsrenderer$inner_sp.vy * (double)f4;
                        spiritsrenderer$inner_sp.z = spiritsrenderer$inner_sp.z + spiritsrenderer$inner_sp.vz * (double)f4;
                        if (spiritsrenderer$inner_sp.dashTime > 0.0F && !spiritsrenderer$inner_sp.dashHit && this.flag4) {
                            double d11 = Math.max(0.45, (double)this.floatValue9 * 0.45);
                            if (priv_pmh(
                                    spiritsrenderer$inner_sp.x - this.doubleValue7,
                                    spiritsrenderer$inner_sp.y - this.doubleValue8,
                                    spiritsrenderer$inner_sp.z - this.doubleValue9
                                )
                                < d11 * d11) {
                                spiritsrenderer$inner_sp.dashHit = true;
                                spiritsrenderer$inner_sp.flash = 1.0F;
                                this.priv_rmg(spiritsrenderer$inner_sp, l, i);
                            }
                        }
                    }
                }
            }

            for (int j1 = 0; j1 < i; j1++) {
                SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp1 = this.list.get(j1);
                if (spiritsrenderer$inner_sp1.spawnDelay > 0.0F) {
                    spiritsrenderer$inner_sp1.spawnDelay -= var1;
                    this.priv_aamf(spiritsrenderer$inner_sp1);
                    if (spiritsrenderer$inner_sp1.spawnDelay <= 0.0F) {
                        this.priv_umg(0.5);
                        spiritsrenderer$inner_sp1.vx = this.doubleValue16 * 4.0;
                        spiritsrenderer$inner_sp1.vy = this.doubleValue17 * 4.0;
                        spiritsrenderer$inner_sp1.vz = this.doubleValue18 * 4.0;
                        spiritsrenderer$inner_sp1.flash = 1.0F;
                        this.priv_xmg(
                            spiritsrenderer$inner_sp1.x,
                            spiritsrenderer$inner_sp1.y,
                            spiritsrenderer$inner_sp1.z,
                            6,
                            1.8F,
                            this.intValues[j1],
                            16777215,
                            0.3F,
                            false,
                            0.6F
                        );
                    }
                } else {
                    spiritsrenderer$inner_sp1.spawn = Math.min(1.0F, spiritsrenderer$inner_sp1.spawn + var1 * 2.2F);
                    spiritsrenderer$inner_sp1.dashTime = Math.max(0.0F, spiritsrenderer$inner_sp1.dashTime - var1);
                    if (spiritsrenderer$inner_sp1.stun > 0.0F) {
                        spiritsrenderer$inner_sp1.stun -= var1;
                    } else if (spiritsrenderer$inner_sp1.recover < 1.0F) {
                        spiritsrenderer$inner_sp1.recover = Math.min(1.0F, spiritsrenderer$inner_sp1.recover + var1 / 0.9F);
                    }

                    spiritsrenderer$inner_sp1.flash = Math.max(0.0F, spiritsrenderer$inner_sp1.flash - var1 * 2.2F);
                    spiritsrenderer$inner_sp1.flareRot = spiritsrenderer$inner_sp1.flareRot
                        + var1 * (spiritsrenderer$inner_sp1.flareSpin + (float)spiritsrenderer$inner_sp1.speed() * 0.25F);
                    spiritsrenderer$inner_sp1.trail
                        .push(spiritsrenderer$inner_sp1.x, spiritsrenderer$inner_sp1.y, spiritsrenderer$inner_sp1.z, this.floatValue2);
                    spiritsrenderer$inner_sp1.trail.trim(this.floatValue2, this.config.trailLength);
                    this.priv_zmg(spiritsrenderer$inner_sp1, j1, i, var1);
                }
            }
        }
    }

    private void priv_smg(float var1) {
        for (int i = this.list2.size() - 1; i >= 0; i--) {
            SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.list2.get(i);
            spiritsrenderer$inner_sg.age += var1;
            if (spiritsrenderer$inner_sg.age >= spiritsrenderer$inner_sg.life) {
                this.arrayList.add(spiritsrenderer$inner_sg);
                int j = this.list2.size() - 1;
                this.list2.set(i, this.list2.get(j));
                this.list2.remove(j);
            } else {
                double d0 = Math.exp((double)(-spiritsrenderer$inner_sg.drag * var1));
                spiritsrenderer$inner_sg.vx *= d0;
                spiritsrenderer$inner_sg.vy = spiritsrenderer$inner_sg.vy * d0 - (double)(spiritsrenderer$inner_sg.gravity * var1);
                spiritsrenderer$inner_sg.vz *= d0;
                spiritsrenderer$inner_sg.x = spiritsrenderer$inner_sg.x + spiritsrenderer$inner_sg.vx * (double)var1;
                spiritsrenderer$inner_sg.y = spiritsrenderer$inner_sg.y + spiritsrenderer$inner_sg.vy * (double)var1;
                spiritsrenderer$inner_sg.z = spiritsrenderer$inner_sg.z + spiritsrenderer$inner_sg.vz * (double)var1;
                spiritsrenderer$inner_sg.rot = spiritsrenderer$inner_sg.rot + spiritsrenderer$inner_sg.spin * var1;
            }
        }
    }

    private static float priv_umh(float var0) {
        return var0 - (float)MathHelper.floor(var0);
    }

    private void priv_kmg(SpiritsRenderer.Inner_sp var1, int var2, int var3) {
        float f = this.config.speed;
        float f1 = this.config.radius;
        float f2 = this.floatValue2;
        float f3 = (float) (Math.PI * 2) * (float)var2 / (float)var3;
        double d0 = this.doubleValue;
        double d1 = this.doubleValue2 + (double)this.floatValue4 * 0.55;
        double d2 = this.doubleValue3;
        var1.tvx = this.doubleValue4;
        var1.tvy = this.doubleValue5;
        var1.tvz = this.doubleValue6;
        var1.kMul = 1.0F;
        switch (this.modeSa) {
            case NOVA:
            case ORBIT:
                float f12 = f2 * 1.35F * f * var1.speedMul + f3;
                priv_dmg(var1, d0, d1, d2, f12, f1 * var1.radiusMul, var1.tilt, var1.azimuth + f2 * 0.25F * f);
                var1.ty = var1.ty + (double)(MathHelper.sin((double)(f2 * 1.6F + var1.phase)) * 0.12F);
                var1.kMul = this.modeSa == SpiritsRenderer.Mode_sa.NOVA ? 0.6F : 1.0F;
                break;
            case CHARGE:
                float f11 = this.floatValue10;
                float f15 = f2 * f * (1.4F + f11 * 8.0F) + f3;
                float f16 = f1 * (1.0F - f11 * 0.7F) * (0.9F + 0.1F * MathHelper.sin((double)(f2 * 5.0F + var1.phase)));
                var1.tx = this.doubleValue + (double)(MathHelper.cos((double)f15) * f16);
                var1.ty = this.doubleValue2
                    + 0.2F
                    + (double)(f11 * this.floatValue4 * 0.42F)
                    + (double)(MathHelper.sin((double)(f15 * 3.0F)) * 0.04F * (1.0F - f11));
                var1.tz = this.doubleValue3 + (double)(MathHelper.sin((double)f15) * f16);
                var1.kMul = 2.2F;
                break;
            case HUNT:
                float f10 = (var2 & 1) == 0 ? 1.0F : -1.0F;
                float f14 = f10 * f2 * 3.4F * f * var1.speedMul + f3;
                priv_dmg(
                    var1,
                    this.doubleValue7,
                    this.doubleValue8,
                    this.doubleValue9,
                    f14,
                    this.floatValue9 * var1.radiusMul,
                    0.35F + var1.tilt * 1.2F,
                    var1.azimuth + f2 * 0.9F
                );
                var1.tvx = this.doubleValue10;
                var1.tvy = this.doubleValue11;
                var1.tvz = this.doubleValue12;
                var1.kMul = 1.7F;
                break;
            case STREAM:
                double d5 = Math.sqrt(this.doubleValue4 * this.doubleValue4 + this.doubleValue6 * this.doubleValue6);
                double d3;
                double d4;
                double d14;
                if (this.flag3) {
                    double d6 = Math.sqrt(this.doubleValue4 * this.doubleValue4 + this.doubleValue5 * this.doubleValue5 + this.doubleValue6 * this.doubleValue6);
                    if (d6 < 0.1) {
                        d14 = -Math.sin((double)this.floatValue5);
                        d3 = 0.0;
                        d4 = Math.cos((double)this.floatValue5);
                    } else {
                        d14 = this.doubleValue4 / d6;
                        d3 = this.doubleValue5 / d6;
                        d4 = this.doubleValue6 / d6;
                    }
                } else if (d5 > 0.1) {
                    d14 = this.doubleValue4 / d5;
                    d3 = 0.0;
                    d4 = this.doubleValue6 / d5;
                } else {
                    d14 = -Math.sin((double)this.floatValue5);
                    d3 = 0.0;
                    d4 = Math.cos((double)this.floatValue5);
                }

                double d15 = -d4;
                double d7 = 0.0;
                double d8 = d14;
                double d9 = Math.sqrt(d15 * d15 + d14 * d14);
                if (d9 < 1.0E-4) {
                    d15 = 1.0;
                    d8 = 0.0;
                    d9 = 1.0;
                }

                d15 /= d9;
                d8 /= d9;
                double d10 = d3 * d8 - d4 * d7;
                double d11 = d4 * d15 - d14 * d8;
                double d12 = d14 * d7 - d3 * d15;
                int i = var2 + 1;
                double d13 = 0.45 + (double)i * 0.3 * (0.65 + (double)f1 * 0.3);
                float f6 = f2 * 7.5F * f + (float)var2 * 1.7F;
                float f7 = 0.1F + 0.045F * (float)i;
                float f8 = MathHelper.cos((double)f6) * f7;
                float f9 = MathHelper.sin((double)f6) * f7;
                var1.tx = d0 - d14 * d13 + d15 * (double)f8 + d10 * (double)f9;
                var1.ty = d1 - 0.05 - d3 * d13 + d7 * (double)f8 + d11 * (double)f9;
                var1.tz = d2 - d4 * d13 + d8 * (double)f8 + d12 * (double)f9;
                var1.kMul = 1.6F;
                break;
            case HALO:
                float f4 = f2 * 0.85F * f + f3;
                float f5 = 0.34F + 0.025F * (float)var3;
                var1.tx = this.doubleValue + (double)(MathHelper.cos((double)f4) * f5);
                var1.ty = this.doubleValue2 + (double)this.floatValue4 + 0.3F + (double)(MathHelper.sin((double)(f2 * 2.4F + f3 * 2.0F)) * 0.035F);
                var1.tz = this.doubleValue3 + (double)(MathHelper.sin((double)f4) * f5);
                var1.kMul = 0.9F;
        }

        float f13 = var1.wander * (this.modeSa == SpiritsRenderer.Mode_sa.HALO ? 0.4F : 1.0F);
        var1.tx = var1.tx + (double)(MathHelper.sin((double)(f2 * 1.9F + var1.phase * 5.0F)) * 0.05F * f13);
        var1.ty = var1.ty + (double)(MathHelper.sin((double)(f2 * 2.3F + var1.phase * 3.0F)) * 0.04F * f13);
        var1.tz = var1.tz + (double)(MathHelper.cos((double)(f2 * 1.7F + var1.phase * 4.0F)) * 0.05F * f13);
    }

    private static int priv_mmg(float var0, float var1, float var2) {
        float f = var2 * var1;
        float f1 = var0 * 6.0F;
        float f2 = f * (1.0F - Math.abs(f1 % 2.0F - 1.0F));
        float f3;
        float f4;
        float f5;
        if (f1 < 1.0F) {
            f3 = f;
            f4 = f2;
            f5 = 0.0F;
        } else if (f1 < 2.0F) {
            f3 = f2;
            f4 = f;
            f5 = 0.0F;
        } else if (f1 < 3.0F) {
            f3 = 0.0F;
            f4 = f;
            f5 = f2;
        } else if (f1 < 4.0F) {
            f3 = 0.0F;
            f4 = f2;
            f5 = f;
        } else if (f1 < 5.0F) {
            f3 = f2;
            f4 = 0.0F;
            f5 = f;
        } else {
            f3 = f;
            f4 = 0.0F;
            f5 = f2;
        }

        float f6 = var2 - f;
        return (int)((f3 + f6) * 255.0F) << 16 | (int)((f4 + f6) * 255.0F) << 8 | (int)((f5 + f6) * 255.0F);
    }

    private static float priv_vmh(float var0) {
        var0 = priv_umh(var0);
        return var0 < 0.5F ? var0 * 2.0F : 2.0F - var0 * 2.0F;
    }

    private int priv_pmg(float var1) {
        String s = this.config.palette;

        return switch (s) {
            case "Rainbow" -> priv_mmg(priv_umh(var1 + this.floatValue2 * 0.12F), 0.62F, 1.0F);
            case "Flame" -> priv_lmg(
            INT_VALUES, priv_vmh(var1 + this.floatValue2 * 0.2F + MathHelper.sin((double)(this.floatValue2 * 3.1F + var1 * 9.0F)) * 0.08F)
        );
            case "Phantom" -> priv_lmg(INT_VALUES_2, priv_umh(var1 * 0.7F + this.floatValue2 * 0.08F));
            case "Abyss" -> priv_lmg(INT_VALUES_3, priv_umh(var1 + this.floatValue2 * 0.1F));
            default -> priv_wmg(this.config.color1 & 16777215, this.config.color2 & 16777215, priv_vmh(var1 + this.floatValue2 * 0.15F));
        };
    }

    private static int priv_lmg(int[] var0, float var1) {
        var1 = MathHelper.clamp(var1, 0.0F, 1.0F) * (float)(var0.length - 1);
        int i = Math.min((int)var1, var0.length - 2);
        return priv_wmg(var0[i], var0[i + 1], var1 - (float)i);
    }

    private void priv_aamf(SpiritsRenderer.Inner_sp var1) {
        var1.x = this.doubleValue + (this.random.nextDouble() - 0.5) * 0.1;
        var1.y = this.doubleValue2 + (double)this.floatValue4 * 0.6;
        var1.z = this.doubleValue3 + (this.random.nextDouble() - 0.5) * 0.1;
        var1.vx = var1.vy = var1.vz = 0.0;
        var1.trail.clear();
    }

    private void priv_ymg(VertexConsumer var1, float var2) {
        int i = Math.max(1, this.list.size());
        if (this.floatValue10 > 0.01F) {
            float f = (float)(this.doubleValue - this.doubleValue19);
            float f1 = (float)(this.doubleValue2 + 0.02 - this.doubleValue20);
            float f2 = (float)(this.doubleValue3 - this.doubleValue21);
            this.priv_qmh(var1, f, f1, f2, 0.8F + this.floatValue10 * 1.6F, 0.0F, this.priv_omg(0, i), this.floatValue10 * 0.45F * var2);
        }

        if (this.floatValue15 >= 0.0F) {
            float f5 = this.floatValue15 / 0.9F;
            float f6 = (float)(this.doubleValue13 - this.doubleValue19);
            float f7 = (float)(this.doubleValue14 - this.doubleValue20);
            float f3 = (float)(this.doubleValue15 - this.doubleValue21);
            float f4 = (1.0F - f5) * (1.0F - f5) * Math.min(1.0F, this.floatValue16) * 0.55F * var2;
            this.priv_qmh(var1, f6, f7, f3, (0.8F + priv_fmh(f5) * 3.0F) * this.floatValue16, 0.0F, this.priv_omg(0, i), f4);
        }
    }

    private void priv_aamg(VertexConsumer var1, float var2) {
        int i = Math.max(1, this.list.size());
        if (this.floatValue10 > 0.01F) {
            float f = (float)(this.doubleValue - this.doubleValue19);
            float f1 = (float)(this.doubleValue2 + 0.025 - this.doubleValue20);
            float f2 = (float)(this.doubleValue3 - this.doubleValue21);
            float f3 = this.floatValue2 * (0.6F + this.floatValue10 * 4.0F);
            float f4 = 0.6F + this.floatValue10 * 1.2F;
            int j = this.priv_omg(0, i);
            int k = this.priv_gmg(i / 2, i);
            this.priv_qmh(var1, f, f1, f2, f4, f3, j, this.floatValue10 * 0.85F * var2);
            this.priv_qmh(var1, f, f1 + 0.003F, f2, f4 * 0.62F, -f3 * 1.7F, k, this.floatValue10 * 0.7F * var2);
            this.priv_qmh(
                var1,
                f,
                f1 + 0.006F,
                f2,
                f4 * 1.25F * (0.97F + 0.03F * MathHelper.sin((double)(this.floatValue2 * 9.0F))),
                f3 * 0.4F,
                priv_wmg(j, 16777215, 0.5F),
                this.floatValue10 * this.floatValue10 * 0.35F * var2
            );
        }

        if (this.floatValue15 >= 0.0F) {
            float f5 = this.floatValue15 / 0.9F;
            float f6 = (float)(this.doubleValue13 - this.doubleValue19);
            float f7 = (float)(this.doubleValue14 + 0.01 - this.doubleValue20);
            float f8 = (float)(this.doubleValue15 - this.doubleValue21);
            float f9 = (0.5F + priv_fmh(f5) * 4.2F) * this.floatValue16;
            float f10 = (1.0F - f5) * (1.0F - f5) * Math.min(1.2F, this.floatValue16) * 0.9F * var2;
            this.priv_qmh(var1, f6, f7, f8, f9, f5 * 2.0F, this.priv_omg(0, i), f10);
            this.priv_qmh(var1, f6, f7 + 0.004F, f8, f9 * 0.7F, -f5 * 3.0F, 16777215, f10 * 0.5F);
        }
    }

    private void priv_rmg(SpiritsRenderer.Inner_sp var1, int var2, int var3) {
        double d0 = Math.max(0.1, var1.speed());
        int i = (int)(16.0F * this.config.sparkDensity);

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(var1.x, var1.y, var1.z);
            if (spiritsrenderer$inner_sg == null) {
                break;
            }

            this.priv_umg(0.0);
            spiritsrenderer$inner_sg.vx = var1.vx / d0 * 3.0 + this.doubleValue16 * 3.0;
            spiritsrenderer$inner_sg.vy = var1.vy / d0 * 3.0 + this.doubleValue17 * 3.0 + 1.0;
            spiritsrenderer$inner_sg.vz = var1.vz / d0 * 3.0 + this.doubleValue18 * 3.0;
            spiritsrenderer$inner_sg.life = 0.35F + this.random.nextFloat() * 0.35F;
            spiritsrenderer$inner_sg.size = 0.04F + this.random.nextFloat() * 0.05F;
            spiritsrenderer$inner_sg.gravity = 5.0F;
            spiritsrenderer$inner_sg.drag = 2.5F;
            spiritsrenderer$inner_sg.star = this.random.nextFloat() < 0.3F;
            spiritsrenderer$inner_sg.color = priv_wmg(this.intValues[var2], 16777215, this.random.nextFloat() * 0.6F);
        }
    }

    private void priv_cmg(LivingEntity var1, double var2, boolean var4, float var5) {
        boolean flagx = var1.isSneaking() && var4 && var2 < 1.2 && this.floatValue11 <= 0.0F;
        if (flagx) {
            this.flag5 = true;
            this.floatValue10 = Math.min(1.0F, this.floatValue10 + var5 / 1.25F);
            if (this.floatValue10 >= 1.0F && !this.flag6) {
                this.flag6 = true;

                for (SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp : this.list) {
                    spiritsrenderer$inner_sp.flash = Math.max(spiritsrenderer$inner_sp.flash, 0.6F);
                }

                this.priv_xmg(
                    this.doubleValue,
                    this.doubleValue2 + (double)this.floatValue4 * 0.45,
                    this.doubleValue3,
                    24,
                    2.5F,
                    this.priv_omg(0, this.list.size()),
                    16777215,
                    0.6F,
                    true,
                    0.8F
                );
                priv_vmg(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, this.doubleValue, this.doubleValue2, this.doubleValue3, 0.9F, 1.6F);
            }

            if (this.random.nextFloat() < var5 * 40.0F * this.floatValue10 * this.config.sparkDensity) {
                double d1 = this.random.nextDouble() * (float) (Math.PI * 2);
                double d0 = 0.6 + (double)this.floatValue10 * 1.3;
                SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(
                    this.doubleValue + Math.cos(d1) * d0, this.doubleValue2 + 0.05, this.doubleValue3 + Math.sin(d1) * d0
                );
                if (spiritsrenderer$inner_sg != null) {
                    spiritsrenderer$inner_sg.vx = -Math.cos(d1) * d0 * 2.2;
                    spiritsrenderer$inner_sg.vz = -Math.sin(d1) * d0 * 2.2;
                    spiritsrenderer$inner_sg.vy = 0.6 + this.random.nextDouble() * 1.2;
                    spiritsrenderer$inner_sg.life = 0.45F;
                    spiritsrenderer$inner_sg.size = 0.04F + this.random.nextFloat() * 0.03F;
                    spiritsrenderer$inner_sg.gravity = 0.0F;
                    spiritsrenderer$inner_sg.drag = 0.4F;
                    spiritsrenderer$inner_sg.color = this.intValues[this.random.nextInt(Math.max(1, this.list.size()))];
                }
            }
        } else {
            if (this.flag5 && this.floatValue10 > 0.3F) {
                this.priv_jmg(this.floatValue10);
            }

            this.flag5 = false;
            this.flag6 = false;
            this.floatValue10 = Math.max(0.0F, this.floatValue10 - var5 * 4.0F);
        }
    }

    private void priv_zmg(SpiritsRenderer.Inner_sp var1, int var2, int var3, float var4) {
        if (!(var1.spawn < 0.5F)) {
            float f = (1.5F + (float)var1.speed() * 0.9F) * this.config.sparkDensity;
            var1.sparkAccumulator += f * var4;

            while (var1.sparkAccumulator >= 1.0F) {
                var1.sparkAccumulator--;
                SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(
                    var1.x + (this.random.nextDouble() - 0.5) * 0.08,
                    var1.y + (this.random.nextDouble() - 0.5) * 0.08,
                    var1.z + (this.random.nextDouble() - 0.5) * 0.08
                );
                if (spiritsrenderer$inner_sg == null) {
                    return;
                }

                spiritsrenderer$inner_sg.vx = -var1.vx * 0.04 + (this.random.nextDouble() - 0.5) * 0.35;
                spiritsrenderer$inner_sg.vy = -var1.vy * 0.04 + (this.random.nextDouble() - 0.5) * 0.35 + 0.25;
                spiritsrenderer$inner_sg.vz = -var1.vz * 0.04 + (this.random.nextDouble() - 0.5) * 0.35;
                spiritsrenderer$inner_sg.life = 0.45F + this.random.nextFloat() * 0.45F;
                spiritsrenderer$inner_sg.size = (0.03F + this.random.nextFloat() * 0.03F) * this.config.size;
                spiritsrenderer$inner_sg.gravity = -0.35F;
                spiritsrenderer$inner_sg.drag = 2.2F;
                spiritsrenderer$inner_sg.star = this.random.nextFloat() < 0.1F;
                spiritsrenderer$inner_sg.color = priv_wmg(this.intValues[var2], 16777215, this.random.nextFloat() * 0.35F);
            }
        }
    }

    private static void priv_dmg(SpiritsRenderer.Inner_sp var0, double var1, double var3, double var5, float var7, float var8, float var9, float var10) {
        double d0 = (double)(MathHelper.cos((double)var7) * var8);
        double d1 = (double)(MathHelper.sin((double)var7) * var8);
        double d2 = d1 * (double)MathHelper.sin((double)var9);
        double d3 = d1 * (double)MathHelper.cos((double)var9);
        float f = MathHelper.cos((double)var10);
        float f1 = MathHelper.sin((double)var10);
        var0.tx = var1 + d0 * (double)f - d3 * (double)f1;
        var0.ty = var3 + d2;
        var0.tz = var5 + d0 * (double)f1 + d3 * (double)f;
    }

    private void priv_bmg() {
        for (int i = 0; i < this.intValue; i++) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = null;
            double d0 = Double.MAX_VALUE;

            for (SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp1 : this.list) {
                if (!(spiritsrenderer$inner_sp1.dashTime > 0.0F) && !(spiritsrenderer$inner_sp1.spawn < 0.9F) && !(spiritsrenderer$inner_sp1.stun > 0.0F)) {
                    double d1 = priv_pmh(
                        spiritsrenderer$inner_sp1.x - this.doubleValue7,
                        spiritsrenderer$inner_sp1.y - this.doubleValue8,
                        spiritsrenderer$inner_sp1.z - this.doubleValue9
                    );
                    if (d1 < d0) {
                        d0 = d1;
                        spiritsrenderer$inner_sp = spiritsrenderer$inner_sp1;
                    }
                }
            }

            if (spiritsrenderer$inner_sp == null) {
                break;
            }

            double d5 = this.doubleValue7 - spiritsrenderer$inner_sp.x;
            double d6 = this.doubleValue8 - spiritsrenderer$inner_sp.y;
            double d2 = this.doubleValue9 - spiritsrenderer$inner_sp.z;
            double d3 = Math.sqrt(d5 * d5 + d6 * d6 + d2 * d2);
            if (d3 < 0.2) {
                this.priv_umg(0.0);
                d5 = this.doubleValue16;
                d6 = this.doubleValue17;
                d2 = this.doubleValue18;
                d3 = 1.0;
            }

            d5 /= d3;
            d6 /= d3;
            d2 /= d3;
            double d4 = (double)this.floatValue9 * 0.9 + 0.6;
            spiritsrenderer$inner_sp.dashX = this.doubleValue7 + d5 * d4;
            spiritsrenderer$inner_sp.dashY = this.doubleValue8 + d6 * d4 * 0.5;
            spiritsrenderer$inner_sp.dashZ = this.doubleValue9 + d2 * d4;
            spiritsrenderer$inner_sp.dashTime = 0.32F;
            spiritsrenderer$inner_sp.dashHit = false;
            spiritsrenderer$inner_sp.vx += d5 * 6.0;
            spiritsrenderer$inner_sp.vy += d6 * 6.0;
            spiritsrenderer$inner_sp.vz += d2 * 6.0;
        }

        this.intValue = 0;
    }

    private static float priv_omh(float var0, float var1, float var2) {
        return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
    }

    private int priv_fmg(int var1) {
        return this.config.hitFlash > 0.0F ? priv_wmg(var1, this.config.hitColor & 16777215, this.config.hitFlash) : var1;
    }

    private static float priv_gmh(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void priv_jmg(float var1) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(j);
            double d0 = (double)((float) (Math.PI * 2) * (float)j / (float)Math.max(1, i)) + this.random.nextDouble() * 0.3;
            double d1 = 7.0 + (double)var1 * 11.0;
            spiritsrenderer$inner_sp.vx = Math.cos(d0) * d1;
            spiritsrenderer$inner_sp.vz = Math.sin(d0) * d1;
            spiritsrenderer$inner_sp.vy = 2.0 + (double)var1 * 3.0;
            spiritsrenderer$inner_sp.stun = 0.25F + var1 * 0.2F;
            spiritsrenderer$inner_sp.recover = 0.0F;
            spiritsrenderer$inner_sp.flash = 1.0F;
            spiritsrenderer$inner_sp.dashTime = 0.0F;
        }

        int k = (int)((30.0F + 70.0F * var1) * this.config.sparkDensity);

        for (int l = 0; l < k; l++) {
            double d2 = this.random.nextDouble() * (float) (Math.PI * 2);
            double d3 = (5.0 + this.random.nextDouble() * 6.0) * (double)var1;
            SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg = this.priv_emg(
                this.doubleValue + Math.cos(d2) * 0.3, this.doubleValue2 + 0.1 + this.random.nextDouble() * 0.2, this.doubleValue3 + Math.sin(d2) * 0.3
            );
            if (spiritsrenderer$inner_sg == null) {
                break;
            }

            spiritsrenderer$inner_sg.vx = Math.cos(d2) * d3;
            spiritsrenderer$inner_sg.vz = Math.sin(d2) * d3;
            spiritsrenderer$inner_sg.vy = this.random.nextDouble() * 1.5;
            spiritsrenderer$inner_sg.life = 0.6F + this.random.nextFloat() * 0.4F;
            spiritsrenderer$inner_sg.size = 0.05F + this.random.nextFloat() * 0.05F;
            spiritsrenderer$inner_sg.gravity = 2.0F;
            spiritsrenderer$inner_sg.drag = 2.0F;
            spiritsrenderer$inner_sg.star = this.random.nextFloat() < 0.25F;
            spiritsrenderer$inner_sg.color = priv_wmg(this.intValues[this.random.nextInt(Math.max(1, i))], 16777215, this.random.nextFloat() * 0.4F);
        }

        this.priv_img(this.doubleValue, this.doubleValue2 + 0.03, this.doubleValue3, 0.5F + var1 * 0.8F);
        priv_vmg(SoundEvents.ENTITY_EVOKER_CAST_SPELL, this.doubleValue, this.doubleValue2, this.doubleValue3, 0.6F + var1 * 0.4F, 1.5F - var1 * 0.4F);
        this.floatValue10 = 0.0F;
    }

    private void priv_cmh(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, float var11) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float f3 = (var2 + var5) * 0.5F;
        float f4 = (var3 + var6) * 0.5F;
        float f5 = (var4 + var7) * 0.5F;
        float f6 = f1 * f5 - f2 * f4;
        float f7 = f2 * f3 - f * f5;
        float f8 = f * f4 - f1 * f3;
        float f9 = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
        if (!(f9 < 1.0E-6F)) {
            f6 = f6 / f9 * var8;
            f7 = f7 / f9 * var8;
            f8 = f8 / f9 * var8;
            float f10 = var11 * priv_zmh(var2, var3, var4);
            float f11 = var11 * priv_zmh(var5, var6, var7);
            this.priv_rmh(var1, var2 - f6, var3 - f7, var4 - f8, 0.0F, 0.5F, var9, f10);
            this.priv_rmh(var1, var2 + f6, var3 + f7, var4 + f8, 1.0F, 0.5F, var9, f10);
            this.priv_rmh(var1, var5 + f6, var6 + f7, var7 + f8, 1.0F, 0.5F, var10, f11);
            this.priv_rmh(var1, var5 - f6, var6 - f7, var7 - f8, 0.0F, 0.5F, var10, f11);
        }
    }

    private static float priv_imh(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private void priv_tmh(VertexConsumer var1, float var2) {
        if (!(this.floatValue13 <= 0.01F) && !(this.floatValue14 <= 0.01F)) {
            int i = this.list.size();

            for (int j = 0; j < i; j++) {
                SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(j);
                if (!(spiritsrenderer$inner_sp.spawn < 0.5F)) {
                    for (int k = j + 1; k < i; k++) {
                        SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp1 = this.list.get(k);
                        if (!(spiritsrenderer$inner_sp1.spawn < 0.5F)) {
                            double d0 = spiritsrenderer$inner_sp1.x - spiritsrenderer$inner_sp.x;
                            double d1 = spiritsrenderer$inner_sp1.y - spiritsrenderer$inner_sp.y;
                            double d2 = spiritsrenderer$inner_sp1.z - spiritsrenderer$inner_sp.z;
                            float f = (float)Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                            if (!(f > this.floatValue14) && !(f < 0.01F)) {
                                float f1 = MathHelper.sqrt(1.0F - f / this.floatValue14)
                                    * this.floatValue13
                                    * Math.min(spiritsrenderer$inner_sp.spawn, spiritsrenderer$inner_sp1.spawn);
                                float f2 = f1 * 0.45F * var2;
                                int l = this.intValues[j];
                                int i1 = this.intValues[k];
                                float f3 = (float)(spiritsrenderer$inner_sp.x - this.doubleValue19);
                                float f4 = (float)(spiritsrenderer$inner_sp.y - this.doubleValue20);
                                float f5 = (float)(spiritsrenderer$inner_sp.z - this.doubleValue21);
                                float f6 = (float)(spiritsrenderer$inner_sp1.x - this.doubleValue19);
                                float f7 = (float)(spiritsrenderer$inner_sp1.y - this.doubleValue20);
                                float f8 = (float)(spiritsrenderer$inner_sp1.z - this.doubleValue21);
                                this.priv_cmh(var1, f3, f4, f5, f6, f7, f8, 0.022F, l, i1, f2);
                                float f9 = priv_umh(this.floatValue2 * 0.7F + (float)(j * 7 + k * 13) * 0.137F);
                                float f10 = f3 + (f6 - f3) * f9;
                                float f11 = f4 + (f7 - f4) * f9;
                                float f12 = f5 + (f8 - f5) * f9;
                                float f13 = MathHelper.sin((double)(f9 * (float) Math.PI));
                                this.priv_dmh(var1, f10, f11, f12, 0.09F, 0.0F, priv_wmg(priv_wmg(l, i1, f9), 16777215, 0.5F), f2 * 1.6F * f13);
                            }
                        }
                    }
                }
            }
        }
    }

    private void priv_qmh(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8) {
        if (!(var8 <= 0.004F) && !(var5 <= 0.001F)) {
            float f = MathHelper.cos((double)var6) * var5;
            float f1 = MathHelper.sin((double)var6) * var5;
            this.priv_rmh(var1, var2 - f + f1, var3, var4 - f1 - f, 0.0F, 0.0F, var7, var8);
            this.priv_rmh(var1, var2 - f - f1, var3, var4 - f1 + f, 0.0F, 1.0F, var7, var8);
            this.priv_rmh(var1, var2 + f - f1, var3, var4 + f1 + f, 1.0F, 1.0F, var7, var8);
            this.priv_rmh(var1, var2 + f + f1, var3, var4 + f1 - f, 1.0F, 0.0F, var7, var8);
        }
    }

    private int priv_amh(SpiritsRenderer.Inner_sp var1, float var2) {
        int i = 0;
        this.floatValues[0] = (float)(var1.x - this.doubleValue19);
        this.floatValues2[0] = (float)(var1.y - this.doubleValue20);
        this.floatValues3[0] = (float)(var1.z - this.doubleValue21);
        this.floatValues4[0] = 0.0F;
        this.floatValues8[0] = 1.0F;
        this.floatValues9[0] = priv_zmh(this.floatValues[0], this.floatValues2[0], this.floatValues3[0]);
        i++;
        SpiritsRenderer.Trail spiritsrenderer$trail = var1.trail;

        for (int j = 0; j < spiritsrenderer$trail.size() && i < 170; j++) {
            float f = (float)(spiritsrenderer$trail.x(j) - this.doubleValue19);
            float f1 = (float)(spiritsrenderer$trail.y(j) - this.doubleValue20);
            float f2 = (float)(spiritsrenderer$trail.z(j) - this.doubleValue21);
            float f3 = f - this.floatValues[i - 1];
            float f4 = f1 - this.floatValues2[i - 1];
            float f5 = f2 - this.floatValues3[i - 1];
            if (!(f3 * f3 + f4 * f4 + f5 * f5 < 1.0E-4F)) {
                float f6 = MathHelper.clamp(spiritsrenderer$trail.age(j, this.floatValue2) / var2, 0.0F, 1.0F);
                this.floatValues[i] = f;
                this.floatValues2[i] = f1;
                this.floatValues3[i] = f2;
                this.floatValues4[i] = f6;
                this.floatValues8[i] = (float)Math.pow((double)(1.0F - f6), 0.7F);
                this.floatValues9[i] = (float)Math.pow((double)(1.0F - f6), 1.6F) * priv_zmh(f, f1, f2);
                i++;
                if (f6 >= 1.0F) {
                    break;
                }
            }
        }

        return i;
    }

    private static float priv_smh(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        float f1 = 2.382212F;
        return 1.0F + (f1 + 1.0F) * (float)Math.pow((double)(f - 1.0F), 3.0) + f1 * (float)Math.pow((double)(f - 1.0F), 2.0);
    }

    private void priv_jmh(VertexConsumer var1, float var2) {
        int i = this.list.size();
        float f = 1.0F + this.floatValue10 * 0.35F;

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(j);
            if (!(spiritsrenderer$inner_sp.spawnDelay > 0.0F) && !(spiritsrenderer$inner_sp.spawn <= 0.01F)) {
                float f1 = (float)(spiritsrenderer$inner_sp.x - this.doubleValue19);
                float f2 = (float)(spiritsrenderer$inner_sp.y - this.doubleValue20);
                float f3 = (float)(spiritsrenderer$inner_sp.z - this.doubleValue21);
                float f4 = priv_zmh(f1, f2, f3);
                if (!(f4 <= 0.01F)) {
                    int k = this.intValues[j];
                    float f5 = 0.88F
                        + 0.12F
                            * MathHelper.sin((double)(this.floatValue2 * 13.0F + spiritsrenderer$inner_sp.phase * 7.0F))
                            * MathHelper.sin((double)(this.floatValue2 * 7.3F + spiritsrenderer$inner_sp.phase));
                    float f6 = this.config.size * spiritsrenderer$inner_sp.sizeMul * priv_smh(spiritsrenderer$inner_sp.spawn) * f;
                    float f7 = var2 * f4 * Math.min(1.0F, spiritsrenderer$inner_sp.spawn * 1.5F) * (1.0F + this.floatValue10 * 0.4F);
                    this.priv_dmh(var1, f1, f2, f3, 1.3F * f6, 0.0F, k, 0.11F * f7);
                    this.priv_dmh(var1, f1, f2, f3, 0.58F * f6 * (1.0F + spiritsrenderer$inner_sp.flash * 0.9F) * f5, 0.0F, k, 0.5F * f7);
                    this.priv_dmh(
                        var1,
                        f1,
                        f2,
                        f3,
                        0.18F * f6 * (1.0F + spiritsrenderer$inner_sp.flash * 0.5F),
                        0.0F,
                        priv_wmg(k, 16777215, 0.75F),
                        Math.min(1.0F, 0.95F * f7)
                    );
                }
            }
        }
    }

    private void priv_bbmg(VertexConsumer var1, float var2) {
        float f = this.config.trailLength;
        if (!(f <= 0.01F)) {
            float f1 = 0.11F * this.config.trailWidth * this.config.size;
            int i = this.list.size();

            for (int j = 0; j < i; j++) {
                SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(j);
                if (!(spiritsrenderer$inner_sp.spawnDelay > 0.0F) && !(spiritsrenderer$inner_sp.spawn <= 0.01F)) {
                    int k = this.priv_amh(spiritsrenderer$inner_sp, f);
                    if (k >= 2) {
                        int l = this.intValues[j];
                        int i1 = this.intValues2[j];
                        float f2 = f1
                            * spiritsrenderer$inner_sp.sizeMul
                            * spiritsrenderer$inner_sp.spawn
                            * (1.0F + spiritsrenderer$inner_sp.flash * 0.6F)
                            * (1.0F + this.floatValue10 * 0.3F);
                        this.priv_bmh(var1, k, f2, l, i1, 0.5F * var2);
                        this.priv_bmh(var1, k, f2 * 0.32F, priv_wmg(l, 16777215, 0.65F), priv_wmg(i1, 16777215, 0.3F), 0.85F * var2);
                    }
                }
            }
        }
    }

    private void priv_kmh(VertexConsumer var1, float var2, boolean var3) {
        for (SpiritsRenderer.Inner_sg spiritsrenderer$inner_sg : this.list2) {
            if (spiritsrenderer$inner_sg.star == var3) {
                float f = spiritsrenderer$inner_sg.age / spiritsrenderer$inner_sg.life;
                float f1 = (f < 0.1F ? f / 0.1F : (float)Math.pow((double)(1.0F - f), 1.3F)) * var2;
                if (!(f1 <= 0.01F)) {
                    float f2 = (float)(spiritsrenderer$inner_sg.x - this.doubleValue19);
                    float f3 = (float)(spiritsrenderer$inner_sg.y - this.doubleValue20);
                    float f4 = (float)(spiritsrenderer$inner_sg.z - this.doubleValue21);
                    f1 *= priv_zmh(f2, f3, f4);
                    float f5 = spiritsrenderer$inner_sg.size * (var3 ? 3.2F : 2.0F) * (0.6F + 0.4F * (1.0F - f));
                    this.priv_dmh(var1, f2, f3, f4, f5, var3 ? spiritsrenderer$inner_sg.rot : 0.0F, spiritsrenderer$inner_sg.color, f1 * (var3 ? 0.9F : 0.8F));
                }
            }
        }
    }

    private void priv_bmh(VertexConsumer var1, int var2, float var3, int var4, int var5, float var6) {
        float f = 0.0F;
        float f1 = 1.0F;
        float f2 = 0.0F;

        for (int i = 0; i < var2; i++) {
            int j = Math.max(0, i - 1);
            int k = Math.min(var2 - 1, i + 1);
            float f3 = this.floatValues[j] - this.floatValues[k];
            float f4 = this.floatValues2[j] - this.floatValues2[k];
            float f5 = this.floatValues3[j] - this.floatValues3[k];
            float f6 = f4 * this.floatValues3[i] - f5 * this.floatValues2[i];
            float f7 = f5 * this.floatValues[i] - f3 * this.floatValues3[i];
            float f8 = f3 * this.floatValues2[i] - f4 * this.floatValues[i];
            float f9 = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
            if (f9 > 1.0E-6F) {
                f = f6 / f9;
                f1 = f7 / f9;
                f2 = f8 / f9;
            }

            float f10 = var3 * this.floatValues8[i];
            this.floatValues5[i] = f * f10;
            this.floatValues6[i] = f1 * f10;
            this.floatValues7[i] = f2 * f10;
        }

        for (int l = 0; l < var2 - 1; l++) {
            float f11 = this.floatValues4[l];
            float f12 = this.floatValues4[l + 1];
            int i1 = priv_wmg(var4, var5, f11);
            int j1 = priv_wmg(var4, var5, f12);
            float f13 = var6 * this.floatValues9[l];
            float f14 = var6 * this.floatValues9[l + 1];
            if (!(f13 <= 0.004F) || !(f14 <= 0.004F)) {
                this.priv_rmh(
                    var1,
                    this.floatValues[l] - this.floatValues5[l],
                    this.floatValues2[l] - this.floatValues6[l],
                    this.floatValues3[l] - this.floatValues7[l],
                    0.0F,
                    0.5F,
                    i1,
                    f13
                );
                this.priv_rmh(
                    var1,
                    this.floatValues[l] + this.floatValues5[l],
                    this.floatValues2[l] + this.floatValues6[l],
                    this.floatValues3[l] + this.floatValues7[l],
                    1.0F,
                    0.5F,
                    i1,
                    f13
                );
                this.priv_rmh(
                    var1,
                    this.floatValues[l + 1] + this.floatValues5[l + 1],
                    this.floatValues2[l + 1] + this.floatValues6[l + 1],
                    this.floatValues3[l + 1] + this.floatValues7[l + 1],
                    1.0F,
                    0.5F,
                    j1,
                    f14
                );
                this.priv_rmh(
                    var1,
                    this.floatValues[l + 1] - this.floatValues5[l + 1],
                    this.floatValues2[l + 1] - this.floatValues6[l + 1],
                    this.floatValues3[l + 1] - this.floatValues7[l + 1],
                    0.0F,
                    0.5F,
                    j1,
                    f14
                );
            }
        }
    }

    private static float priv_zmh(float var0, float var1, float var2) {
        float f = MathHelper.sqrt(var0 * var0 + var1 * var1 + var2 * var2);
        float f1 = MathHelper.clamp((f - 0.3F) / 0.8F, 0.0F, 1.0F);
        return f1 * f1 * (3.0F - 2.0F * f1);
    }

    private void priv_dmh(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8) {
        if (!(var8 <= 0.004F) && !(var5 <= 0.001F)) {
            float f = var5 * 0.5F;
            float f1;
            float f2;
            float f3;
            float f4;
            float f5;
            float f6;
            if (var6 != 0.0F) {
                float f7 = MathHelper.cos((double)var6);
                float f8 = MathHelper.sin((double)var6);
                f1 = (this.floatValue17 * f7 + this.floatValue20 * f8) * f;
                f2 = (this.floatValue18 * f7 + this.floatValue21 * f8) * f;
                f3 = (this.floatValue19 * f7 + this.floatValue22 * f8) * f;
                f4 = (-this.floatValue17 * f8 + this.floatValue20 * f7) * f;
                f5 = (-this.floatValue18 * f8 + this.floatValue21 * f7) * f;
                f6 = (-this.floatValue19 * f8 + this.floatValue22 * f7) * f;
            } else {
                f1 = this.floatValue17 * f;
                f2 = this.floatValue18 * f;
                f3 = this.floatValue19 * f;
                f4 = this.floatValue20 * f;
                f5 = this.floatValue21 * f;
                f6 = this.floatValue22 * f;
            }

            this.priv_rmh(var1, var2 - f1 - f4, var3 - f2 - f5, var4 - f3 - f6, 0.0F, 1.0F, var7, var8);
            this.priv_rmh(var1, var2 - f1 + f4, var3 - f2 + f5, var4 - f3 + f6, 0.0F, 0.0F, var7, var8);
            this.priv_rmh(var1, var2 + f1 + f4, var3 + f2 + f5, var4 + f3 + f6, 1.0F, 0.0F, var7, var8);
            this.priv_rmh(var1, var2 + f1 - f4, var3 + f2 - f5, var4 + f3 - f6, 1.0F, 1.0F, var7, var8);
        }
    }

    private void priv_hmh(VertexConsumer var1, float var2) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp spiritsrenderer$inner_sp = this.list.get(j);
            if (!(spiritsrenderer$inner_sp.spawnDelay > 0.0F) && !(spiritsrenderer$inner_sp.spawn <= 0.01F)) {
                float f = (float)(spiritsrenderer$inner_sp.x - this.doubleValue19);
                float f1 = (float)(spiritsrenderer$inner_sp.y - this.doubleValue20);
                float f2 = (float)(spiritsrenderer$inner_sp.z - this.doubleValue21);
                float f3 = priv_zmh(f, f1, f2);
                if (!(f3 <= 0.01F)) {
                    int k = priv_wmg(this.intValues[j], 16777215, 0.5F);
                    float f4 = this.config.size
                        * spiritsrenderer$inner_sp.sizeMul
                        * priv_smh(spiritsrenderer$inner_sp.spawn)
                        * (1.0F + this.floatValue10 * 0.5F);
                    float f5 = 0.6F + 0.4F * MathHelper.sin((double)(this.floatValue2 * 5.0F + spiritsrenderer$inner_sp.phase * 3.0F));
                    float f6 = var2 * f3 * spiritsrenderer$inner_sp.spawn;
                    this.priv_dmh(
                        var1,
                        f,
                        f1,
                        f2,
                        0.5F * f4 * (1.0F + spiritsrenderer$inner_sp.flash * 1.3F),
                        spiritsrenderer$inner_sp.flareRot,
                        k,
                        0.55F * f6 * f5 + spiritsrenderer$inner_sp.flash * 0.4F * f6
                    );
                    this.priv_dmh(
                        var1, f, f1, f2, 0.3F * f4 * (1.0F + spiritsrenderer$inner_sp.flash), -spiritsrenderer$inner_sp.flareRot * 1.6F + 0.785F, k, 0.35F * f6
                    );
                }
            }
        }
    }

    private static float priv_fmh(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static void priv_emh(Identifier var0, int var1, SpiritsRenderer.Callback_sx var2) {
        NativeImage nativeimage = new NativeImage(var1, var1, false);

        for (int i = 0; i < var1; i++) {
            for (int j = 0; j < var1; j++) {
                float f = ((float)j + 0.5F) / (float)var1 * 2.0F - 1.0F;
                float f1 = ((float)i + 0.5F) / (float)var1 * 2.0F - 1.0F;
                float f2 = MathHelper.sqrt(f * f + f1 * f1);
                int k = MathHelper.clamp((int)(var2.alpha(f, f1, f2) * 255.0F), 0, 255);
                nativeimage.setColorArgb(j, i, k << 24 | 16777215);
            }
        }

        MinecraftClient.getInstance().getTextureManager().registerTexture(var0, new NativeImageBackedTexture(var0::toString, nativeimage));
    }

    public void onTick() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && this.livingEntity2 != null) {
            boolean flagx = this.livingEntity2.isDead() || this.livingEntity2.getHealth() <= 0.0F;
            boolean flag1 = this.livingEntity2.isRemoved() && this.floatValue8 < 1.0F;
            if (!flagx && !flag1) {
                if (this.livingEntity2.isRemoved() || this.livingEntity2.squaredDistanceTo(minecraftclient.player) > 576.0) {
                    this.livingEntity2 = null;
                }
            } else {
                this.priv_lmf();
                this.livingEntity2 = null;
            }
        }
    }

    private void priv_rmh(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8) {
        int i = MathHelper.clamp((int)(var8 * 255.0F), 0, 255);
        var1.vertex(this.matrix4f, var2, var3, var4).texture(var5, var6).color(var7 >> 16 & 0xFF, var7 >> 8 & 0xFF, var7 & 0xFF, i);
    }

    private float priv_qmg(int var1) {
        return switch (this.modeSa) {
            case CHARGE -> 2.0F
                * this.config.radius
                * (1.0F - this.floatValue10 * 0.7F)
                * MathHelper.sin((double)((float) Math.PI / (float)var1))
                * 1.6F
            + 0.1F;
            case HALO -> 2.0F * (0.34F + 0.025F * (float)var1) * MathHelper.sin((double)((float) Math.PI / (float)var1)) * 1.45F + 0.05F;
            default -> this.floatValue14;
        };
    }

    public void onAttack(Entity var1) {
        if (var1 instanceof LivingEntity livingentity && var1 != MinecraftClient.getInstance().player) {
            if (this.livingEntity2 != livingentity) {
                this.flag4 = false;
            }

            this.livingEntity2 = livingentity;
            this.floatValue7 = 4.0F;
            this.floatValue8 = 0.0F;
            this.intValue = MathHelper.clamp(this.list.size() / 3, 1, 4);
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_sx {
        float alpha(float var1, float var2, float var3);
    }

    @Environment(EnvType.CLIENT)
    public static final class Config {
        public int count = 8;
        public String palette = "Theme";
        public int color1 = 8255999;
        public int color2 = 11820287;
        public float size = 1.0F;
        public float speed = 1.0F;
        public float radius = 1.15F;
        public float trailLength = 0.55F;
        public float trailWidth = 1.0F;
        public float brightness = 1.0F;
        public float sparkDensity = 1.0F;
        public int hitColor = 16726843;
        public float hitFlash;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sg {
        public double x;
        public double y;
        public double z;
        public double vx;
        public double vy;
        public double vz;
        public float age;
        public float life;
        public float size;
        public float gravity;
        public float drag;
        public float rot;
        public float spin;
        public int color;
        public boolean star;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sp {
        public final float phase;
        public final float tilt;
        public final float azimuth;
        public final float radiusMul;
        public final float speedMul;
        public final float flareSpin;
        public final float wander;
        public final float sizeMul;
        public double x;
        public double y;
        public double z;
        public double vx;
        public double vy;
        public double vz;
        public double tx;
        public double ty;
        public double tz;
        public double tvx;
        public double tvy;
        public double tvz;
        public float kMul = 1.0F;
        public float spawn;
        public float spawnDelay;
        public float flash;
        public float dashTime;
        public double dashX;
        public double dashY;
        public double dashZ;
        public boolean dashHit;
        public float stun;
        public float recover = 1.0F;
        public float flareRot;
        public float sparkAccumulator;
        public final SpiritsRenderer.Trail trail = new SpiritsRenderer.Trail();

        public Inner_sp(Random var1) {
            this.phase = var1.nextFloat() * (float) (Math.PI * 2);
            this.tilt = 0.25F + var1.nextFloat() * 0.55F;
            this.azimuth = var1.nextFloat() * (float) (Math.PI * 2);
            this.radiusMul = 0.85F + var1.nextFloat() * 0.3F;
            this.speedMul = 0.8F + var1.nextFloat() * 0.45F;
            this.flareSpin = (var1.nextBoolean() ? 1.0F : -1.0F) * (0.6F + var1.nextFloat() * 1.4F);
            this.wander = 0.6F + var1.nextFloat() * 0.8F;
            this.sizeMul = 0.85F + var1.nextFloat() * 0.3F;
            this.flareRot = var1.nextFloat() * (float) (Math.PI * 2);
        }

        public double speed() {
            return Math.sqrt(this.vx * this.vx + this.vy * this.vy + this.vz * this.vz);
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_sa {
        NOVA,
        CHARGE,
        HUNT,
        STREAM,
        HALO,
        ORBIT;
    }

    @Environment(EnvType.CLIENT)
    private static final class Trail {
        private static final int INT_VALUE = 160;
        private static final double DOUBLE_VALUE = 6.250000000000001E-4;
        private final double[] doubleValues = new double[160];
        private final double[] doubleValues2 = new double[160];
        private final double[] doubleValues3 = new double[160];
        private final float[] floatValues = new float[160];
        private int intValue = -1;
        private int size;

        public int size() {
            return this.size;
        }

        public void clear() {
            this.intValue = -1;
            this.size = 0;
        }

        public void trim(float var1, float var2) {
            while (this.size > 0 && var1 - this.floatValues[this.priv_rmc(this.size - 1)] > var2) {
                this.size--;
            }
        }

        public double x(int var1) {
            return this.doubleValues[this.priv_rmc(var1)];
        }

        public double z(int var1) {
            return this.doubleValues3[this.priv_rmc(var1)];
        }

        public double y(int var1) {
            return this.doubleValues2[this.priv_rmc(var1)];
        }

        public void push(double var1, double var3, double var5, float var7) {
            if (this.size > 0) {
                double d0 = var1 - this.doubleValues[this.intValue];
                double d1 = var3 - this.doubleValues2[this.intValue];
                double d2 = var5 - this.doubleValues3[this.intValue];
                if (d0 * d0 + d1 * d1 + d2 * d2 < 6.250000000000001E-4) {
                    return;
                }
            }

            this.intValue = (this.intValue + 1) % 160;
            this.doubleValues[this.intValue] = var1;
            this.doubleValues2[this.intValue] = var3;
            this.doubleValues3[this.intValue] = var5;
            this.floatValues[this.intValue] = var7;
            if (this.size < 160) {
                this.size++;
            }
        }

        public float age(int var1, float var2) {
            return var2 - this.floatValues[this.priv_rmc(var1)];
        }

        private int priv_rmc(int var1) {
            return Math.floorMod(this.intValue - var1, 160);
        }
    }
}
