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
    private static final Identifier BLOOM = Identifier.of("client", "spirits/bloom");
    private static final Identifier SPARKLE = Identifier.of("client", "spirits/sparkle");
    private static final Identifier RING = Identifier.of("client", "spirits/ring");
    private static final Identifier GLOW = Identifier.of("client", "spirits/glow");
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
    private static final RenderLayer RENDER_LAYER = createRenderLayer("bloom", BLOOM);
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "client_spirits_bloom_xray",
        RenderSetup.builder(RENDER_PIPELINE_2)
            .texture("Sampler0", BLOOM, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR))
            .translucent()
            .build()
    );
    private static final RenderLayer RENDER_LAYER_3 = createRenderLayer("sparkle", SPARKLE);
    private static final RenderLayer RENDER_LAYER_4 = createRenderLayer("ring", RING);
    private static final RenderLayer RENDER_LAYER_5 = createRenderLayer("glow", GLOW);
    private static boolean flag;
    private final Random random = new Random();
    private final List<SpiritsRenderer.Inner_sp> list = new ArrayList<>();
    private final List<SpiritsRenderer.Inner_sg> list2 = new ArrayList<>();
    private SpiritsRenderer.Mode_sa orbit = SpiritsRenderer.Mode_sa.ORBIT;
    private float floatValue;
    private float floatValue2;
    private long lastTime;
    private float floatValue3 = 1.0F;
    private LivingEntity player;
    private boolean flag2;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double tvx2;
    private double tvy2;
    private double tvz2;
    private float height = 1.8F;
    private float bodyYaw;
    private boolean isGliding;
    private float floatValue6;
    private LivingEntity livingEntity2;
    private float floatValue7;
    private float floatValue8 = 99.0F;
    private int intValue;
    private boolean flag4;
    private double doubleValue7;
    private double doubleValue8;
    private double doubleValue9;
    private double tvx3;
    private double tvy3;
    private double tvz3;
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
    private double deltaX;
    private double deltaY;
    private double deltaZ;
    private Matrix4f positionMatrix;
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
        this.orbit = SpiritsRenderer.Mode_sa.ORBIT;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.lastTime = 0L;
        this.player = null;
        this.flag2 = false;
        this.tvx2 = this.tvy2 = this.tvz2 = 0.0;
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

    public void render(MatrixStack matrixStack, Immediate consumers, LivingEntity player, float var4, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null && player != null) {
            createTextures();
            this.floatValue3 = var4;
            this.update(player, tickDelta);
            this.render(matrixStack, consumers);
        }
    }

    public static RenderLayer bloomLayer(boolean var0) {
        createTextures();
        return var0 ? RENDER_LAYER_2 : RENDER_LAYER;
    }

    public void onTotemPop(Entity entity) {
        if (entity == this.player && !this.list.isEmpty()) {
            this.floatValue11 = 0.85F;
            this.floatValue12 = 1.0F;
            this.flag5 = false;
            this.floatValue10 = 0.0F;

            for (SpiritsRenderer.Inner_sp inner : this.list) {
                this.randomizeDirection(0.45);
                double d0 = 10.0 + this.random.nextDouble() * 7.0;
                inner.vx = this.deltaX * d0;
                inner.vy = this.deltaY * d0;
                inner.vz = this.deltaZ * d0;
                inner.stun = 0.55F + this.random.nextFloat() * 0.25F;
                inner.recover = 0.0F;
                inner.dashTime = 0.0F;
                inner.flash = 1.0F;
            }

            this.emitSparks(
                this.doubleValue, this.doubleValue2 + (double)this.height * 0.55, this.doubleValue3, 150, 9.0F, 16766042, 8191899, 0.35F, true, 2.4F
            );
            this.startShockwave(this.doubleValue, this.doubleValue2 + 0.03, this.doubleValue3, 1.35F);
        }
    }

    private void render(MatrixStack matrixStack, Immediate consumers) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();
        this.doubleValue19 = cameraPos.x;
        this.doubleValue20 = cameraPos.y;
        this.doubleValue21 = cameraPos.z;
        this.positionMatrix = matrixStack.peek().getPositionMatrix();
        Quaternionf rotation = camera.getRotation();
        this.floatValue17 = 1.0F - 2.0F * (rotation.y * rotation.y + rotation.z * rotation.z);
        this.floatValue18 = 2.0F * (rotation.x * rotation.y + rotation.w * rotation.z);
        this.floatValue19 = 2.0F * (rotation.x * rotation.z - rotation.w * rotation.y);
        this.floatValue20 = 2.0F * (rotation.x * rotation.y - rotation.w * rotation.z);
        this.floatValue21 = 1.0F - 2.0F * (rotation.x * rotation.x + rotation.z * rotation.z);
        this.floatValue22 = 2.0F * (rotation.y * rotation.z + rotation.w * rotation.x);
        float f = this.config.brightness * this.floatValue3;
        if (this.floatValue10 > 0.01F || this.floatValue15 >= 0.0F) {
            this.renderAura(consumers.getBuffer(RENDER_LAYER_5), f);
            consumers.draw(RENDER_LAYER_5);
            this.renderCharge(consumers.getBuffer(RENDER_LAYER_4), f);
            consumers.draw(RENDER_LAYER_4);
        }

        VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER);
        this.renderTrails(buffer, f);
        this.renderLinks(buffer, f);
        this.renderBodies(buffer, f);
        this.renderSparks(buffer, f, false);
        consumers.draw(RENDER_LAYER);
        VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER_3);
        this.renderHighlights(buffer2, f);
        this.renderSparks(buffer2, f, true);
        consumers.draw(RENDER_LAYER_3);
    }

    private static void createTextures() {
        if (!flag) {
            flag = true;
            short short1 = 128;
            registerTexture(BLOOM, short1, (var0x, var1, var2) -> {
                float f = (float)((Math.exp((double)(-var2 * var2) * 5.0) - Math.exp(-5.0)) / (1.0 - Math.exp(-5.0)));
                return Math.max(0.0F, f);
            });
            registerTexture(GLOW, short1, (var0x, var1, var2) -> {
                float f = 1.0F - var2;
                return f <= 0.0F ? 0.0F : (float)Math.pow((double)f, 2.2);
            });
            registerTexture(SPARKLE, short1, (var0x, var1, var2) -> {
                float f = (float)(Math.exp((double)(-var1 * var1) * 600.0) * Math.pow((double)Math.max(0.0F, 1.0F - Math.abs(var0x)), 2.0));
                float f1 = (float)(Math.exp((double)(-var0x * var0x) * 600.0) * Math.pow((double)Math.max(0.0F, 1.0F - Math.abs(var1)), 2.0));
                float f2 = (float)Math.exp((double)(-var2 * var2) * 40.0);
                float f3 = (float)Math.exp((double)(-var2 * var2) * 8.0) * 0.25F;
                return Math.min(1.0F, f + f1 + f2 + f3) * (var2 < 1.0F ? 1.0F : 0.0F);
            });
            registerTexture(RING, short1, (var0x, var1, var2) -> {
                float f = smoothStep(0.8F, 0.84F, var2) * (1.0F - smoothStep(0.92F, 0.96F, var2));
                float f1 = smoothStep(0.55F, 0.57F, var2) * (1.0F - smoothStep(0.59F, 0.61F, var2)) * 0.8F;
                float angle = (float)Math.atan2((double)var1, (double)var0x);
                float f3 = (float)Math.pow(Math.max(0.0, Math.cos((double)angle * 16.0)), 40.0);
                float f4 = f3 * smoothStep(0.62F, 0.64F, var2) * (1.0F - smoothStep(0.76F, 0.78F, var2)) * 0.9F;
                float f5 = (1.0F - smoothStep(0.0F, 0.96F, var2)) * 0.08F;
                return Math.min(1.0F, f + f1 + f4 + f5);
            });
        }
    }

    private SpiritsRenderer.Inner_sg spawnSpark(double x, double y, double z) {
        if (this.list2.size() >= 900) {
            return null;
        } else {
            SpiritsRenderer.Inner_sg inner = this.arrayList.isEmpty()
                ? new SpiritsRenderer.Inner_sg()
                : this.arrayList.remove(this.arrayList.size() - 1);
            inner.x = x;
            inner.y = y;
            inner.z = z;
            inner.vx = inner.vy = inner.vz = 0.0;
            inner.age = 0.0F;
            inner.life = 0.5F;
            inner.size = 0.05F;
            inner.gravity = 0.0F;
            inner.drag = 0.0F;
            inner.color = 16777215;
            inner.star = false;
            inner.rot = this.random.nextFloat() * (float) (Math.PI * 2);
            inner.spin = (this.random.nextFloat() - 0.5F) * 8.0F;
            this.list2.add(inner);
            return inner;
        }
    }

    private static int lerpColor(int color, int color2, float hitFlash) {
        hitFlash = MathHelper.clamp(hitFlash, 0.0F, 1.0F);
        int i = (int)((float)(color >> 16 & 0xFF) + (float)((color2 >> 16 & 0xFF) - (color >> 16 & 0xFF)) * hitFlash);
        int j = (int)((float)(color >> 8 & 0xFF) + (float)((color2 >> 8 & 0xFF) - (color >> 8 & 0xFF)) * hitFlash);
        int k = (int)((float)(color & 0xFF) + (float)((color2 & 0xFF) - (color & 0xFF)) * hitFlash);
        return i << 16 | j << 8 | k;
    }

    private void syncSpiritCount() {
        int count = MathHelper.clamp(this.config.count, 1, 32);
        boolean isEmpty = this.list.isEmpty();

        while (this.list.size() < count) {
            SpiritsRenderer.Inner_sp inner = new SpiritsRenderer.Inner_sp(this.random);
            this.placeAtCenter(inner);
            inner.spawnDelay = isEmpty ? 0.02F + (float)this.list.size() * 0.075F : 0.01F;
            this.list.add(inner);
        }

        while (this.list.size() > count) {
            SpiritsRenderer.Inner_sp inner = this.list.remove(this.list.size() - 1);
            if (inner.spawn > 0.2F) {
                this.emitSparks(
                    inner.x,
                    inner.y,
                    inner.z,
                    10,
                    2.2F,
                    this.primaryColor(this.list.size(), count + 1),
                    16777215,
                    0.2F,
                    true,
                    0.8F
                );
            }
        }
    }

    private void updateColors() {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            this.intValues[j] = this.primaryColor(j, i);
            this.intValues2[j] = this.secondaryColor(j, i);
        }
    }

    private void resetSpirits() {
        for (SpiritsRenderer.Inner_sp inner : this.list) {
            this.placeAtCenter(inner);
            inner.dashTime = 0.0F;
            inner.stun = 0.0F;
        }

        this.list2.clear();
    }

    private void triggerBurst() {
        if (this.flag4) {
            for (SpiritsRenderer.Inner_sp inner : this.list) {
                inner.flash = 1.0F;
                inner.dashTime = 0.0F;
            }

            int i = Math.max(1, this.list.size());

            for (int j = 0; j < 80; j++) {
                double d0 = this.random.nextDouble() * (float) (Math.PI * 2);
                double d1 = this.random.nextDouble() * 1.4;
                SpiritsRenderer.Inner_sg inner = this.spawnSpark(
                    this.doubleValue7 + Math.cos(d0) * 0.2, this.doubleValue8 - 0.3, this.doubleValue9 + Math.sin(d0) * 0.2
                );
                if (inner == null) {
                    break;
                }

                inner.vx = Math.cos(d0) * d1;
                inner.vz = Math.sin(d0) * d1;
                inner.vy = 3.5 + this.random.nextDouble() * 5.0;
                inner.life = 1.1F + this.random.nextFloat() * 0.8F;
                inner.size = 0.05F + this.random.nextFloat() * 0.07F;
                inner.gravity = 4.0F;
                inner.drag = 1.1F;
                inner.star = this.random.nextFloat() < 0.35F;
                inner.color = lerpColor(this.intValues[this.random.nextInt(i)], 16777215, this.random.nextFloat() * 0.5F);
            }

            this.startShockwave(this.doubleValue7, this.doubleValue8 - (double)this.livingEntity2.getHeight() * 0.55 + 0.03, this.doubleValue9, 0.9F);
            playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, this.doubleValue7, this.doubleValue8, this.doubleValue9, 0.7F, 1.4F);
        }
    }

    private void emitSparks(double x, double y, double z, int var7, float var8, int color, int color2, float var11, boolean var12, float var13) {
        var7 = (int)((float)var7 * this.config.sparkDensity);

        for (int i = 0; i < var7; i++) {
            SpiritsRenderer.Inner_sg inner = this.spawnSpark(x, y, z);
            if (inner == null) {
                return;
            }

            this.randomizeDirection((double)var11);
            double d0 = (double)var8 * (0.35 + this.random.nextDouble() * 0.65);
            inner.vx = this.deltaX * d0;
            inner.vy = this.deltaY * d0;
            inner.vz = this.deltaZ * d0;
            inner.life = var13 * (0.6F + this.random.nextFloat() * 0.6F);
            inner.size = 0.04F + this.random.nextFloat() * 0.06F;
            inner.gravity = 2.5F;
            inner.drag = 1.8F;
            inner.star = var12 && this.random.nextFloat() < 0.4F;
            inner.color = lerpColor(color, color2, this.random.nextFloat() * 0.6F);
        }
    }

    private void update(LivingEntity player, float tickDelta) {
        long now = System.nanoTime();
        float clamped = this.lastTime == 0L ? 0.0F : (float)(now - this.lastTime) / 1.0E9F;
        this.lastTime = now;
        clamped = MathHelper.clamp(clamped, 0.0F, 0.05F);
        if (MinecraftClient.getInstance().isPaused()) {
            clamped = 0.0F;
        }

        Vec3d lerpedPos = player.getLerpedPos(tickDelta);
        this.height = player.getHeight();
        this.bodyYaw = (float)Math.toRadians((double)player.getBodyYaw());
        this.isGliding = player.isGliding();
        this.player = player;
        boolean flagx = !this.flag2
            || lengthSquared(lerpedPos.x - this.doubleValue, lerpedPos.y - this.doubleValue2, lerpedPos.z - this.doubleValue3) > 144.0;
        if (flagx) {
            this.tvx2 = this.tvy2 = this.tvz2 = 0.0;
        } else if (clamped > 0.0F) {
            float f1 = 1.0F - (float)Math.exp((double)(-clamped * 10.0F));
            this.tvx2 = this.tvx2 + ((lerpedPos.x - this.doubleValue) / (double)clamped - this.tvx2) * (double)f1;
            this.tvy2 = this.tvy2 + ((lerpedPos.y - this.doubleValue2) / (double)clamped - this.tvy2) * (double)f1;
            this.tvz2 = this.tvz2 + ((lerpedPos.z - this.doubleValue3) / (double)clamped - this.tvz2) * (double)f1;
        }

        this.doubleValue = lerpedPos.x;
        this.doubleValue2 = lerpedPos.y;
        this.doubleValue3 = lerpedPos.z;
        this.flag2 = true;
        this.syncSpiritCount();
        this.updateColors();
        if (flagx) {
            this.resetSpirits();
        }

        if (!(clamped <= 0.0F)) {
            this.floatValue2 += clamped;
            this.updateAnchor(tickDelta, clamped);
            this.updateMovement(player, clamped);
            this.updateSpirits(clamped);
            this.updateSparks(clamped);
            if (this.floatValue15 >= 0.0F) {
                this.floatValue15 += clamped;
                if (this.floatValue15 > 0.9F) {
                    this.floatValue15 = -1.0F;
                }
            }
        }
    }

    private void updateAnchor(float tickDelta, float var2) {
        this.floatValue8 += var2;
        if (this.floatValue7 > 0.0F) {
            this.floatValue7 -= var2;
        }

        if (this.livingEntity2 != null && !(this.floatValue7 <= 0.0F)) {
            Vec3d lerpedPos = this.livingEntity2.getLerpedPos(tickDelta);
            double x = lerpedPos.x;
            double y = lerpedPos.y + (double)this.livingEntity2.getHeight() * 0.55;
            double z = lerpedPos.z;
            if (this.flag4) {
                float f = 1.0F - (float)Math.exp((double)(-var2 * 10.0F));
                this.tvx3 = this.tvx3 + ((x - this.doubleValue7) / (double)var2 - this.tvx3) * (double)f;
                this.tvy3 = this.tvy3 + ((y - this.doubleValue8) / (double)var2 - this.tvy3) * (double)f;
                this.tvz3 = this.tvz3 + ((z - this.doubleValue9) / (double)var2 - this.tvz3) * (double)f;
            } else {
                this.tvx3 = this.tvy3 = this.tvz3 = 0.0;
            }

            this.doubleValue7 = x;
            this.doubleValue8 = y;
            this.doubleValue9 = z;
            this.flag4 = true;
            this.floatValue9 = this.livingEntity2.getWidth() * 0.7F + 0.5F * this.config.radius;
            if (this.intValue > 0) {
                this.assignSlots();
            }
        } else {
            this.livingEntity2 = null;
            this.flag4 = false;
            this.intValue = 0;
        }
    }

    private void updateMovement(LivingEntity player, float var2) {
        double length = Math.sqrt(this.tvx2 * this.tvx2 + this.tvz2 * this.tvz2);
        boolean isOnGround = player.isOnGround();
        if (length < 0.8 && isOnGround) {
            this.floatValue6 += var2;
        } else {
            this.floatValue6 = 0.0F;
        }

        this.updateOrbitMode(player, length, isOnGround, var2);
        if (this.floatValue11 > 0.0F) {
            this.floatValue11 -= var2;
        }

        this.floatValue12 = Math.max(0.0F, this.floatValue12 - var2 * 0.55F);
        SpiritsRenderer.Mode_sa orbit;
        if (this.floatValue11 > 0.0F) {
            orbit = SpiritsRenderer.Mode_sa.NOVA;
        } else if (this.flag5) {
            orbit = SpiritsRenderer.Mode_sa.CHARGE;
        } else if (this.livingEntity2 != null && this.flag4) {
            orbit = SpiritsRenderer.Mode_sa.HUNT;
        } else if ((!player.isSprinting() || !(length > 4.5)) && (!this.isGliding || !(length > 3.0)) && !(length > 8.0)) {
            if (this.floatValue6 > 1.6F) {
                orbit = SpiritsRenderer.Mode_sa.HALO;
            } else {
                orbit = SpiritsRenderer.Mode_sa.ORBIT;
            }
        } else {
            orbit = SpiritsRenderer.Mode_sa.STREAM;
        }

        if (orbit != this.orbit) {
            this.orbit = orbit;
            this.floatValue = 0.0F;
        } else {
            this.floatValue += var2;
        }
        float f = switch (this.orbit) {
            case CHARGE -> 0.75F;
            case HALO -> 1.0F;
            default -> 0.0F;
        };
        this.floatValue13 = approach(this.floatValue13, f, var2 * 2.5F);
    }

    private int primaryColor(int var1, int var2) {
        float f = var2 <= 1 ? 0.0F : (float)var1 / (float)var2;
        int color = this.paletteColor(f);
        if (this.floatValue12 > 0.001F) {
            color = lerpColor(color, 16766042, this.floatValue12 * 0.8F);
        }

        return this.applyHitFlash(color);
    }

    private int secondaryColor(int var1, int var2) {
        float f = (var2 <= 1 ? 0.0F : (float)var1 / (float)var2) + 0.35F;
        int color = this.paletteColor(f);
        if (this.floatValue12 > 0.001F) {
            color = lerpColor(color, 8191899, this.floatValue12 * 0.6F);
        }

        return this.applyHitFlash(color);
    }

    private void startShockwave(double x, double var3, double z, float var7) {
        this.doubleValue13 = x;
        this.doubleValue14 = var3;
        this.doubleValue15 = z;
        this.floatValue15 = 0.0F;
        this.floatValue16 = var7;
    }

    private void randomizeDirection(double var1) {
        double d0 = this.random.nextDouble() * (float) (Math.PI * 2);
        double d1 = this.random.nextDouble() * 2.0 - 1.0;
        double length = Math.sqrt(1.0 - d1 * d1);
        double d3 = length * Math.cos(d0);
        double d4 = d1 + var1;
        double d5 = length * Math.sin(d0);
        double length2 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        this.deltaX = d3 / length2;
        this.deltaY = d4 / length2;
        this.deltaZ = d5 / length2;
    }

    private static RenderLayer createRenderLayer(String text, Identifier id) {
        return RenderLayer.of(
            "client_spirits_" + text,
            RenderSetup.builder(RENDER_PIPELINE)
                .texture("Sampler0", id, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR))
                .translucent()
                .build()
        );
    }

    private static void playSound(SoundEvent soundEvent, double x, double y, double z, float var7, float var8) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null && client.player != null) {
            client.world.playSound(client.player, x, y, z, soundEvent, SoundCategory.PLAYERS, var7, var8);
        }
    }

    private static double lengthSquared(double deltaX, double deltaY, double deltaZ) {
        return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
    }

    private void updateSpirits(float var1) {
        int i = this.list.size();
        if (i != 0) {
            float f = 46.0F * (0.55F + 0.45F * this.config.speed);
            float f1 = 0.3F + 0.7F * smoothCurve(Math.min(1.0F, this.floatValue / 0.6F));
            float f2 = 0.28F * this.config.size * (1.0F - this.floatValue10 * 0.6F);
            float f3 = f2 * f2;

            for (int j = 0; j < i; j++) {
                this.computeOrbitTarget(this.list.get(j), j, i);
            }

            this.floatValue14 = this.orbitHeight(i);
            int i1 = Math.max(1, Math.min(12, (int)Math.ceil((double)(var1 / 0.004166667F))));
            float f4 = var1 / (float)i1;

            for (int k = 0; k < i1; k++) {
                for (int l = 0; l < i; l++) {
                    SpiritsRenderer.Inner_sp inner = this.list.get(l);
                    if (!(inner.spawnDelay > 0.0F)) {
                        double d0;
                        double d1;
                        double d2;
                        if (inner.dashTime > 0.0F) {
                            float f5 = 380.0F;
                            float f6 = 2.0F * MathHelper.sqrt(f5) * 0.42F;
                            d0 = (double)f5 * (inner.dashX - inner.x) - (double)f6 * inner.vx;
                            d1 = (double)f5 * (inner.dashY - inner.y) - (double)f6 * inner.vy;
                            d2 = (double)f5 * (inner.dashZ - inner.z) - (double)f6 * inner.vz;
                        } else if (inner.stun > 0.0F) {
                            d0 = -1.2 * inner.vx;
                            d1 = -1.2 * inner.vy - 6.0;
                            d2 = -1.2 * inner.vz;
                        } else {
                            float f7 = f * inner.kMul * f1 * (0.12F + 0.88F * inner.recover);
                            float f8 = 2.0F * MathHelper.sqrt(f7) * 0.7F;
                            d0 = (double)f7 * (inner.tx - inner.x)
                                + (double)f8 * (inner.tvx - inner.vx);
                            d1 = (double)f7 * (inner.ty - inner.y)
                                + (double)f8 * (inner.tvy - inner.vy);
                            d2 = (double)f7 * (inner.tz - inner.z)
                                + (double)f8 * (inner.tvz - inner.vz);
                        }

                        for (int k1 = 0; k1 < i; k1++) {
                            if (k1 != l) {
                                SpiritsRenderer.Inner_sp inner2 = this.list.get(k1);
                                if (!(inner2.spawnDelay > 0.0F)) {
                                    double deltaX = inner.x - inner2.x;
                                    double deltaY = inner.y - inner2.y;
                                    double deltaZ = inner.z - inner2.z;
                                    double d6 = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
                                    if (!(d6 >= (double)f3) && !(d6 < 1.0E-8)) {
                                        double length = Math.sqrt(d6);
                                        double d8 = ((double)f2 - length) / (double)f2 * 14.0 / length;
                                        d0 += deltaX * d8;
                                        d1 += deltaY * d8;
                                        d2 += deltaZ * d8;
                                    }
                                }
                            }
                        }

                        inner.vx += d0 * (double)f4;
                        inner.vy += d1 * (double)f4;
                        inner.vz += d2 * (double)f4;
                        double speed = inner.speed();
                        if (speed > 42.0) {
                            double d10 = 42.0 / speed;
                            inner.vx *= d10;
                            inner.vy *= d10;
                            inner.vz *= d10;
                        }

                        inner.x = inner.x + inner.vx * (double)f4;
                        inner.y = inner.y + inner.vy * (double)f4;
                        inner.z = inner.z + inner.vz * (double)f4;
                        if (inner.dashTime > 0.0F && !inner.dashHit && this.flag4) {
                            double d11 = Math.max(0.45, (double)this.floatValue9 * 0.45);
                            if (lengthSquared(
                                    inner.x - this.doubleValue7,
                                    inner.y - this.doubleValue8,
                                    inner.z - this.doubleValue9
                                )
                                < d11 * d11) {
                                inner.dashHit = true;
                                inner.flash = 1.0F;
                                this.burstSparks(inner, l, i);
                            }
                        }
                    }
                }
            }

            for (int j1 = 0; j1 < i; j1++) {
                SpiritsRenderer.Inner_sp inner = this.list.get(j1);
                if (inner.spawnDelay > 0.0F) {
                    inner.spawnDelay -= var1;
                    this.placeAtCenter(inner);
                    if (inner.spawnDelay <= 0.0F) {
                        this.randomizeDirection(0.5);
                        inner.vx = this.deltaX * 4.0;
                        inner.vy = this.deltaY * 4.0;
                        inner.vz = this.deltaZ * 4.0;
                        inner.flash = 1.0F;
                        this.emitSparks(
                            inner.x,
                            inner.y,
                            inner.z,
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
                    inner.spawn = Math.min(1.0F, inner.spawn + var1 * 2.2F);
                    inner.dashTime = Math.max(0.0F, inner.dashTime - var1);
                    if (inner.stun > 0.0F) {
                        inner.stun -= var1;
                    } else if (inner.recover < 1.0F) {
                        inner.recover = Math.min(1.0F, inner.recover + var1 / 0.9F);
                    }

                    inner.flash = Math.max(0.0F, inner.flash - var1 * 2.2F);
                    inner.flareRot = inner.flareRot
                        + var1 * (inner.flareSpin + (float)inner.speed() * 0.25F);
                    inner.trail
                        .push(inner.x, inner.y, inner.z, this.floatValue2);
                    inner.trail.trim(this.floatValue2, this.config.trailLength);
                    this.emitTrailSparks(inner, j1, i, var1);
                }
            }
        }
    }

    private void updateSparks(float var1) {
        for (int i = this.list2.size() - 1; i >= 0; i--) {
            SpiritsRenderer.Inner_sg inner = this.list2.get(i);
            inner.age += var1;
            if (inner.age >= inner.life) {
                this.arrayList.add(inner);
                int j = this.list2.size() - 1;
                this.list2.set(i, this.list2.get(j));
                this.list2.remove(j);
            } else {
                double d0 = Math.exp((double)(-inner.drag * var1));
                inner.vx *= d0;
                inner.vy = inner.vy * d0 - (double)(inner.gravity * var1);
                inner.vz *= d0;
                inner.x = inner.x + inner.vx * (double)var1;
                inner.y = inner.y + inner.vy * (double)var1;
                inner.z = inner.z + inner.vz * (double)var1;
                inner.rot = inner.rot + inner.spin * var1;
            }
        }
    }

    private static float fract(float var0) {
        return var0 - (float)MathHelper.floor(var0);
    }

    private void computeOrbitTarget(SpiritsRenderer.Inner_sp inner, int var2, int var3) {
        float speed = this.config.speed;
        float radius = this.config.radius;
        float f2 = this.floatValue2;
        float f3 = (float) (Math.PI * 2) * (float)var2 / (float)var3;
        double x = this.doubleValue;
        double y = this.doubleValue2 + (double)this.height * 0.55;
        double z = this.doubleValue3;
        inner.tvx = this.tvx2;
        inner.tvy = this.tvy2;
        inner.tvz = this.tvz2;
        inner.kMul = 1.0F;
        switch (this.orbit) {
            case NOVA:
            case ORBIT:
                float f12 = f2 * 1.35F * speed * inner.speedMul + f3;
                setOrbitPoint(inner, x, y, z, f12, radius * inner.radiusMul, inner.tilt, inner.azimuth + f2 * 0.25F * speed);
                inner.ty = inner.ty + (double)(MathHelper.sin((double)(f2 * 1.6F + inner.phase)) * 0.12F);
                inner.kMul = this.orbit == SpiritsRenderer.Mode_sa.NOVA ? 0.6F : 1.0F;
                break;
            case CHARGE:
                float f11 = this.floatValue10;
                float f15 = f2 * speed * (1.4F + f11 * 8.0F) + f3;
                float f16 = radius * (1.0F - f11 * 0.7F) * (0.9F + 0.1F * MathHelper.sin((double)(f2 * 5.0F + inner.phase)));
                inner.tx = this.doubleValue + (double)(MathHelper.cos((double)f15) * f16);
                inner.ty = this.doubleValue2
                    + 0.2F
                    + (double)(f11 * this.height * 0.42F)
                    + (double)(MathHelper.sin((double)(f15 * 3.0F)) * 0.04F * (1.0F - f11));
                inner.tz = this.doubleValue3 + (double)(MathHelper.sin((double)f15) * f16);
                inner.kMul = 2.2F;
                break;
            case HUNT:
                float f10 = (var2 & 1) == 0 ? 1.0F : -1.0F;
                float f14 = f10 * f2 * 3.4F * speed * inner.speedMul + f3;
                setOrbitPoint(
                    inner,
                    this.doubleValue7,
                    this.doubleValue8,
                    this.doubleValue9,
                    f14,
                    this.floatValue9 * inner.radiusMul,
                    0.35F + inner.tilt * 1.2F,
                    inner.azimuth + f2 * 0.9F
                );
                inner.tvx = this.tvx3;
                inner.tvy = this.tvy3;
                inner.tvz = this.tvz3;
                inner.kMul = 1.7F;
                break;
            case STREAM:
                double length = Math.sqrt(this.tvx2 * this.tvx2 + this.tvz2 * this.tvz2);
                double d3;
                double cos;
                double d14;
                if (this.isGliding) {
                    double length2 = Math.sqrt(this.tvx2 * this.tvx2 + this.tvy2 * this.tvy2 + this.tvz2 * this.tvz2);
                    if (length2 < 0.1) {
                        d14 = -Math.sin((double)this.bodyYaw);
                        d3 = 0.0;
                        cos = Math.cos((double)this.bodyYaw);
                    } else {
                        d14 = this.tvx2 / length2;
                        d3 = this.tvy2 / length2;
                        cos = this.tvz2 / length2;
                    }
                } else if (length > 0.1) {
                    d14 = this.tvx2 / length;
                    d3 = 0.0;
                    cos = this.tvz2 / length;
                } else {
                    d14 = -Math.sin((double)this.bodyYaw);
                    d3 = 0.0;
                    cos = Math.cos((double)this.bodyYaw);
                }

                double d15 = -cos;
                double d7 = 0.0;
                double d8 = d14;
                double length2 = Math.sqrt(d15 * d15 + d14 * d14);
                if (length2 < 1.0E-4) {
                    d15 = 1.0;
                    d8 = 0.0;
                    length2 = 1.0;
                }

                d15 /= length2;
                d8 /= length2;
                double d10 = d3 * d8 - cos * d7;
                double d11 = cos * d15 - d14 * d8;
                double d12 = d14 * d7 - d3 * d15;
                int i = var2 + 1;
                double d13 = 0.45 + (double)i * 0.3 * (0.65 + (double)radius * 0.3);
                float f6 = f2 * 7.5F * speed + (float)var2 * 1.7F;
                float f7 = 0.1F + 0.045F * (float)i;
                float f8 = MathHelper.cos((double)f6) * f7;
                float f9 = MathHelper.sin((double)f6) * f7;
                inner.tx = x - d14 * d13 + d15 * (double)f8 + d10 * (double)f9;
                inner.ty = y - 0.05 - d3 * d13 + d7 * (double)f8 + d11 * (double)f9;
                inner.tz = z - cos * d13 + d8 * (double)f8 + d12 * (double)f9;
                inner.kMul = 1.6F;
                break;
            case HALO:
                float f4 = f2 * 0.85F * speed + f3;
                float f5 = 0.34F + 0.025F * (float)var3;
                inner.tx = this.doubleValue + (double)(MathHelper.cos((double)f4) * f5);
                inner.ty = this.doubleValue2 + (double)this.height + 0.3F + (double)(MathHelper.sin((double)(f2 * 2.4F + f3 * 2.0F)) * 0.035F);
                inner.tz = this.doubleValue3 + (double)(MathHelper.sin((double)f4) * f5);
                inner.kMul = 0.9F;
        }

        float f13 = inner.wander * (this.orbit == SpiritsRenderer.Mode_sa.HALO ? 0.4F : 1.0F);
        inner.tx = inner.tx + (double)(MathHelper.sin((double)(f2 * 1.9F + inner.phase * 5.0F)) * 0.05F * f13);
        inner.ty = inner.ty + (double)(MathHelper.sin((double)(f2 * 2.3F + inner.phase * 3.0F)) * 0.04F * f13);
        inner.tz = inner.tz + (double)(MathHelper.cos((double)(f2 * 1.7F + inner.phase * 4.0F)) * 0.05F * f13);
    }

    private static int hsvToRgb(float var0, float var1, float var2) {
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

    private static float triangleWave(float var0) {
        var0 = fract(var0);
        return var0 < 0.5F ? var0 * 2.0F : 2.0F - var0 * 2.0F;
    }

    private int paletteColor(float var1) {
        String palette = this.config.palette;

        return switch (palette) {
            case "Rainbow" -> hsvToRgb(fract(var1 + this.floatValue2 * 0.12F), 0.62F, 1.0F);
            case "Flame" -> gradientColor(
            INT_VALUES, triangleWave(var1 + this.floatValue2 * 0.2F + MathHelper.sin((double)(this.floatValue2 * 3.1F + var1 * 9.0F)) * 0.08F)
        );
            case "Phantom" -> gradientColor(INT_VALUES_2, fract(var1 * 0.7F + this.floatValue2 * 0.08F));
            case "Abyss" -> gradientColor(INT_VALUES_3, fract(var1 + this.floatValue2 * 0.1F));
            default -> lerpColor(this.config.color1 & 16777215, this.config.color2 & 16777215, triangleWave(var1 + this.floatValue2 * 0.15F));
        };
    }

    private static int gradientColor(int[] var0, float var1) {
        var1 = MathHelper.clamp(var1, 0.0F, 1.0F) * (float)(var0.length - 1);
        int i = Math.min((int)var1, var0.length - 2);
        return lerpColor(var0[i], var0[i + 1], var1 - (float)i);
    }

    private void placeAtCenter(SpiritsRenderer.Inner_sp inner) {
        inner.x = this.doubleValue + (this.random.nextDouble() - 0.5) * 0.1;
        inner.y = this.doubleValue2 + (double)this.height * 0.6;
        inner.z = this.doubleValue3 + (this.random.nextDouble() - 0.5) * 0.1;
        inner.vx = inner.vy = inner.vz = 0.0;
        inner.trail.clear();
    }

    private void renderAura(VertexConsumer buffer, float var2) {
        int i = Math.max(1, this.list.size());
        if (this.floatValue10 > 0.01F) {
            float deltaX = (float)(this.doubleValue - this.doubleValue19);
            float f1 = (float)(this.doubleValue2 + 0.02 - this.doubleValue20);
            float deltaZ = (float)(this.doubleValue3 - this.doubleValue21);
            this.drawGroundRing(buffer, deltaX, f1, deltaZ, 0.8F + this.floatValue10 * 1.6F, 0.0F, this.primaryColor(0, i), this.floatValue10 * 0.45F * var2);
        }

        if (this.floatValue15 >= 0.0F) {
            float f5 = this.floatValue15 / 0.9F;
            float deltaX = (float)(this.doubleValue13 - this.doubleValue19);
            float f7 = (float)(this.doubleValue14 - this.doubleValue20);
            float deltaZ = (float)(this.doubleValue15 - this.doubleValue21);
            float f4 = (1.0F - f5) * (1.0F - f5) * Math.min(1.0F, this.floatValue16) * 0.55F * var2;
            this.drawGroundRing(buffer, deltaX, f7, deltaZ, (0.8F + easeOutCubic(f5) * 3.0F) * this.floatValue16, 0.0F, this.primaryColor(0, i), f4);
        }
    }

    private void renderCharge(VertexConsumer buffer, float var2) {
        int i = Math.max(1, this.list.size());
        if (this.floatValue10 > 0.01F) {
            float deltaX = (float)(this.doubleValue - this.doubleValue19);
            float f1 = (float)(this.doubleValue2 + 0.025 - this.doubleValue20);
            float deltaZ = (float)(this.doubleValue3 - this.doubleValue21);
            float f3 = this.floatValue2 * (0.6F + this.floatValue10 * 4.0F);
            float f4 = 0.6F + this.floatValue10 * 1.2F;
            int color = this.primaryColor(0, i);
            int color2 = this.secondaryColor(i / 2, i);
            this.drawGroundRing(buffer, deltaX, f1, deltaZ, f4, f3, color, this.floatValue10 * 0.85F * var2);
            this.drawGroundRing(buffer, deltaX, f1 + 0.003F, deltaZ, f4 * 0.62F, -f3 * 1.7F, color2, this.floatValue10 * 0.7F * var2);
            this.drawGroundRing(
                buffer,
                deltaX,
                f1 + 0.006F,
                deltaZ,
                f4 * 1.25F * (0.97F + 0.03F * MathHelper.sin((double)(this.floatValue2 * 9.0F))),
                f3 * 0.4F,
                lerpColor(color, 16777215, 0.5F),
                this.floatValue10 * this.floatValue10 * 0.35F * var2
            );
        }

        if (this.floatValue15 >= 0.0F) {
            float f5 = this.floatValue15 / 0.9F;
            float deltaX = (float)(this.doubleValue13 - this.doubleValue19);
            float f7 = (float)(this.doubleValue14 + 0.01 - this.doubleValue20);
            float deltaZ = (float)(this.doubleValue15 - this.doubleValue21);
            float f9 = (0.5F + easeOutCubic(f5) * 4.2F) * this.floatValue16;
            float f10 = (1.0F - f5) * (1.0F - f5) * Math.min(1.2F, this.floatValue16) * 0.9F * var2;
            this.drawGroundRing(buffer, deltaX, f7, deltaZ, f9, f5 * 2.0F, this.primaryColor(0, i), f10);
            this.drawGroundRing(buffer, deltaX, f7 + 0.004F, deltaZ, f9 * 0.7F, -f5 * 3.0F, 16777215, f10 * 0.5F);
        }
    }

    private void burstSparks(SpiritsRenderer.Inner_sp inner, int var2, int var3) {
        double speed = Math.max(0.1, inner.speed());
        int i = (int)(16.0F * this.config.sparkDensity);

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sg inner2 = this.spawnSpark(inner.x, inner.y, inner.z);
            if (inner2 == null) {
                break;
            }

            this.randomizeDirection(0.0);
            inner2.vx = inner.vx / speed * 3.0 + this.deltaX * 3.0;
            inner2.vy = inner.vy / speed * 3.0 + this.deltaY * 3.0 + 1.0;
            inner2.vz = inner.vz / speed * 3.0 + this.deltaZ * 3.0;
            inner2.life = 0.35F + this.random.nextFloat() * 0.35F;
            inner2.size = 0.04F + this.random.nextFloat() * 0.05F;
            inner2.gravity = 5.0F;
            inner2.drag = 2.5F;
            inner2.star = this.random.nextFloat() < 0.3F;
            inner2.color = lerpColor(this.intValues[var2], 16777215, this.random.nextFloat() * 0.6F);
        }
    }

    private void updateOrbitMode(LivingEntity player, double length, boolean isOnGround, float var5) {
        boolean flagx = player.isSneaking() && isOnGround && length < 1.2 && this.floatValue11 <= 0.0F;
        if (flagx) {
            this.flag5 = true;
            this.floatValue10 = Math.min(1.0F, this.floatValue10 + var5 / 1.25F);
            if (this.floatValue10 >= 1.0F && !this.flag6) {
                this.flag6 = true;

                for (SpiritsRenderer.Inner_sp inner : this.list) {
                    inner.flash = Math.max(inner.flash, 0.6F);
                }

                this.emitSparks(
                    this.doubleValue,
                    this.doubleValue2 + (double)this.height * 0.45,
                    this.doubleValue3,
                    24,
                    2.5F,
                    this.primaryColor(0, this.list.size()),
                    16777215,
                    0.6F,
                    true,
                    0.8F
                );
                playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, this.doubleValue, this.doubleValue2, this.doubleValue3, 0.9F, 1.6F);
            }

            if (this.random.nextFloat() < var5 * 40.0F * this.floatValue10 * this.config.sparkDensity) {
                double d1 = this.random.nextDouble() * (float) (Math.PI * 2);
                double d0 = 0.6 + (double)this.floatValue10 * 1.3;
                SpiritsRenderer.Inner_sg inner = this.spawnSpark(
                    this.doubleValue + Math.cos(d1) * d0, this.doubleValue2 + 0.05, this.doubleValue3 + Math.sin(d1) * d0
                );
                if (inner != null) {
                    inner.vx = -Math.cos(d1) * d0 * 2.2;
                    inner.vz = -Math.sin(d1) * d0 * 2.2;
                    inner.vy = 0.6 + this.random.nextDouble() * 1.2;
                    inner.life = 0.45F;
                    inner.size = 0.04F + this.random.nextFloat() * 0.03F;
                    inner.gravity = 0.0F;
                    inner.drag = 0.4F;
                    inner.color = this.intValues[this.random.nextInt(Math.max(1, this.list.size()))];
                }
            }
        } else {
            if (this.flag5 && this.floatValue10 > 0.3F) {
                this.updateDashes(this.floatValue10);
            }

            this.flag5 = false;
            this.flag6 = false;
            this.floatValue10 = Math.max(0.0F, this.floatValue10 - var5 * 4.0F);
        }
    }

    private void emitTrailSparks(SpiritsRenderer.Inner_sp inner, int var2, int var3, float var4) {
        if (!(inner.spawn < 0.5F)) {
            float f = (1.5F + (float)inner.speed() * 0.9F) * this.config.sparkDensity;
            inner.sparkAccumulator += f * var4;

            while (inner.sparkAccumulator >= 1.0F) {
                inner.sparkAccumulator--;
                SpiritsRenderer.Inner_sg inner2 = this.spawnSpark(
                    inner.x + (this.random.nextDouble() - 0.5) * 0.08,
                    inner.y + (this.random.nextDouble() - 0.5) * 0.08,
                    inner.z + (this.random.nextDouble() - 0.5) * 0.08
                );
                if (inner2 == null) {
                    return;
                }

                inner2.vx = -inner.vx * 0.04 + (this.random.nextDouble() - 0.5) * 0.35;
                inner2.vy = -inner.vy * 0.04 + (this.random.nextDouble() - 0.5) * 0.35 + 0.25;
                inner2.vz = -inner.vz * 0.04 + (this.random.nextDouble() - 0.5) * 0.35;
                inner2.life = 0.45F + this.random.nextFloat() * 0.45F;
                inner2.size = (0.03F + this.random.nextFloat() * 0.03F) * this.config.size;
                inner2.gravity = -0.35F;
                inner2.drag = 2.2F;
                inner2.star = this.random.nextFloat() < 0.1F;
                inner2.color = lerpColor(this.intValues[var2], 16777215, this.random.nextFloat() * 0.35F);
            }
        }
    }

    private static void setOrbitPoint(SpiritsRenderer.Inner_sp inner, double x, double y, double z, float var7, float var8, float tilt, float var10) {
        double d0 = (double)(MathHelper.cos((double)var7) * var8);
        double d1 = (double)(MathHelper.sin((double)var7) * var8);
        double d2 = d1 * (double)MathHelper.sin((double)tilt);
        double d3 = d1 * (double)MathHelper.cos((double)tilt);
        float cos = MathHelper.cos((double)var10);
        float sin = MathHelper.sin((double)var10);
        inner.tx = x + d0 * (double)cos - d3 * (double)sin;
        inner.ty = y + d2;
        inner.tz = z + d0 * (double)sin + d3 * (double)cos;
    }

    private void assignSlots() {
        for (int i = 0; i < this.intValue; i++) {
            SpiritsRenderer.Inner_sp inner = null;
            double maxValue = Double.MAX_VALUE;

            for (SpiritsRenderer.Inner_sp inner2 : this.list) {
                if (!(inner2.dashTime > 0.0F) && !(inner2.spawn < 0.9F) && !(inner2.stun > 0.0F)) {
                    double maxValue2 = lengthSquared(
                        inner2.x - this.doubleValue7,
                        inner2.y - this.doubleValue8,
                        inner2.z - this.doubleValue9
                    );
                    if (maxValue2 < maxValue) {
                        maxValue = maxValue2;
                        inner = inner2;
                    }
                }
            }

            if (inner == null) {
                break;
            }

            double deltaX = this.doubleValue7 - inner.x;
            double deltaY = this.doubleValue8 - inner.y;
            double deltaZ = this.doubleValue9 - inner.z;
            double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
            if (length < 0.2) {
                this.randomizeDirection(0.0);
                deltaX = this.deltaX;
                deltaY = this.deltaY;
                deltaZ = this.deltaZ;
                length = 1.0;
            }

            deltaX /= length;
            deltaY /= length;
            deltaZ /= length;
            double d4 = (double)this.floatValue9 * 0.9 + 0.6;
            inner.dashX = this.doubleValue7 + deltaX * d4;
            inner.dashY = this.doubleValue8 + deltaY * d4 * 0.5;
            inner.dashZ = this.doubleValue9 + deltaZ * d4;
            inner.dashTime = 0.32F;
            inner.dashHit = false;
            inner.vx += deltaX * 6.0;
            inner.vy += deltaY * 6.0;
            inner.vz += deltaZ * 6.0;
        }

        this.intValue = 0;
    }

    private static float approach(float var0, float var1, float var2) {
        return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
    }

    private int applyHitFlash(int color) {
        return this.config.hitFlash > 0.0F ? lerpColor(color, this.config.hitColor & 16777215, this.config.hitFlash) : color;
    }

    private static float smoothCurve(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void updateDashes(float var1) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp inner = this.list.get(j);
            double d0 = (double)((float) (Math.PI * 2) * (float)j / (float)Math.max(1, i)) + this.random.nextDouble() * 0.3;
            double d1 = 7.0 + (double)var1 * 11.0;
            inner.vx = Math.cos(d0) * d1;
            inner.vz = Math.sin(d0) * d1;
            inner.vy = 2.0 + (double)var1 * 3.0;
            inner.stun = 0.25F + var1 * 0.2F;
            inner.recover = 0.0F;
            inner.flash = 1.0F;
            inner.dashTime = 0.0F;
        }

        int k = (int)((30.0F + 70.0F * var1) * this.config.sparkDensity);

        for (int l = 0; l < k; l++) {
            double d2 = this.random.nextDouble() * (float) (Math.PI * 2);
            double d3 = (5.0 + this.random.nextDouble() * 6.0) * (double)var1;
            SpiritsRenderer.Inner_sg inner = this.spawnSpark(
                this.doubleValue + Math.cos(d2) * 0.3, this.doubleValue2 + 0.1 + this.random.nextDouble() * 0.2, this.doubleValue3 + Math.sin(d2) * 0.3
            );
            if (inner == null) {
                break;
            }

            inner.vx = Math.cos(d2) * d3;
            inner.vz = Math.sin(d2) * d3;
            inner.vy = this.random.nextDouble() * 1.5;
            inner.life = 0.6F + this.random.nextFloat() * 0.4F;
            inner.size = 0.05F + this.random.nextFloat() * 0.05F;
            inner.gravity = 2.0F;
            inner.drag = 2.0F;
            inner.star = this.random.nextFloat() < 0.25F;
            inner.color = lerpColor(this.intValues[this.random.nextInt(Math.max(1, i))], 16777215, this.random.nextFloat() * 0.4F);
        }

        this.startShockwave(this.doubleValue, this.doubleValue2 + 0.03, this.doubleValue3, 0.5F + var1 * 0.8F);
        playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, this.doubleValue, this.doubleValue2, this.doubleValue3, 0.6F + var1 * 0.4F, 1.5F - var1 * 0.4F);
        this.floatValue10 = 0.0F;
    }

    private void drawLink(VertexConsumer buffer, float deltaX, float deltaY, float deltaZ, float deltaX2, float deltaY2, float deltaZ2, float var8, int color, int color2, float var11) {
        float f = deltaX2 - deltaX;
        float f1 = deltaY2 - deltaY;
        float f2 = deltaZ2 - deltaZ;
        float f3 = (deltaX + deltaX2) * 0.5F;
        float f4 = (deltaY + deltaY2) * 0.5F;
        float f5 = (deltaZ + deltaZ2) * 0.5F;
        float f6 = f1 * f5 - f2 * f4;
        float f7 = f2 * f3 - f * f5;
        float f8 = f * f4 - f1 * f3;
        float length = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
        if (!(length < 1.0E-6F)) {
            f6 = f6 / length * var8;
            f7 = f7 / length * var8;
            f8 = f8 / length * var8;
            float f10 = var11 * cameraFade(deltaX, deltaY, deltaZ);
            float f11 = var11 * cameraFade(deltaX2, deltaY2, deltaZ2);
            this.putVertex(buffer, deltaX - f6, deltaY - f7, deltaZ - f8, 0.0F, 0.5F, color, f10);
            this.putVertex(buffer, deltaX + f6, deltaY + f7, deltaZ + f8, 1.0F, 0.5F, color, f10);
            this.putVertex(buffer, deltaX2 + f6, deltaY2 + f7, deltaZ2 + f8, 1.0F, 0.5F, color2, f11);
            this.putVertex(buffer, deltaX2 - f6, deltaY2 - f7, deltaZ2 - f8, 0.0F, 0.5F, color2, f11);
        }
    }

    private static float smoothStep(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private void renderLinks(VertexConsumer buffer, float var2) {
        if (!(this.floatValue13 <= 0.01F) && !(this.floatValue14 <= 0.01F)) {
            int i = this.list.size();

            for (int j = 0; j < i; j++) {
                SpiritsRenderer.Inner_sp inner = this.list.get(j);
                if (!(inner.spawn < 0.5F)) {
                    for (int k = j + 1; k < i; k++) {
                        SpiritsRenderer.Inner_sp inner2 = this.list.get(k);
                        if (!(inner2.spawn < 0.5F)) {
                            double deltaX = inner2.x - inner.x;
                            double deltaY = inner2.y - inner.y;
                            double deltaZ = inner2.z - inner.z;
                            float length = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
                            if (!(length > this.floatValue14) && !(length < 0.01F)) {
                                float f1 = MathHelper.sqrt(1.0F - length / this.floatValue14)
                                    * this.floatValue13
                                    * Math.min(inner.spawn, inner2.spawn);
                                float f2 = f1 * 0.45F * var2;
                                int color = this.intValues[j];
                                int color2 = this.intValues[k];
                                float deltaX2 = (float)(inner.x - this.doubleValue19);
                                float deltaY2 = (float)(inner.y - this.doubleValue20);
                                float deltaZ2 = (float)(inner.z - this.doubleValue21);
                                float deltaX3 = (float)(inner2.x - this.doubleValue19);
                                float deltaY3 = (float)(inner2.y - this.doubleValue20);
                                float deltaZ3 = (float)(inner2.z - this.doubleValue21);
                                this.drawLink(buffer, deltaX2, deltaY2, deltaZ2, deltaX3, deltaY3, deltaZ3, 0.022F, color, color2, f2);
                                float hitFlash = fract(this.floatValue2 * 0.7F + (float)(j * 7 + k * 13) * 0.137F);
                                float deltaX4 = deltaX2 + (deltaX3 - deltaX2) * hitFlash;
                                float deltaY4 = deltaY2 + (deltaY3 - deltaY2) * hitFlash;
                                float deltaZ4 = deltaZ2 + (deltaZ3 - deltaZ2) * hitFlash;
                                float sin = MathHelper.sin((double)(hitFlash * (float) Math.PI));
                                this.drawBillboard(buffer, deltaX4, deltaY4, deltaZ4, 0.09F, 0.0F, lerpColor(lerpColor(color, color2, hitFlash), 16777215, 0.5F), f2 * 1.6F * sin);
                            }
                        }
                    }
                }
            }
        }
    }

    private void drawGroundRing(VertexConsumer buffer, float deltaX, float var3, float deltaZ, float var5, float var6, int color, float var8) {
        if (!(var8 <= 0.004F) && !(var5 <= 0.001F)) {
            float f = MathHelper.cos((double)var6) * var5;
            float f1 = MathHelper.sin((double)var6) * var5;
            this.putVertex(buffer, deltaX - f + f1, var3, deltaZ - f1 - f, 0.0F, 0.0F, color, var8);
            this.putVertex(buffer, deltaX - f - f1, var3, deltaZ - f1 + f, 0.0F, 1.0F, color, var8);
            this.putVertex(buffer, deltaX + f - f1, var3, deltaZ + f1 + f, 1.0F, 1.0F, color, var8);
            this.putVertex(buffer, deltaX + f + f1, var3, deltaZ + f1 - f, 1.0F, 0.0F, color, var8);
        }
    }

    private int buildTrail(SpiritsRenderer.Inner_sp inner, float trailLength) {
        int i = 0;
        this.floatValues[0] = (float)(inner.x - this.doubleValue19);
        this.floatValues2[0] = (float)(inner.y - this.doubleValue20);
        this.floatValues3[0] = (float)(inner.z - this.doubleValue21);
        this.floatValues4[0] = 0.0F;
        this.floatValues8[0] = 1.0F;
        this.floatValues9[0] = cameraFade(this.floatValues[0], this.floatValues2[0], this.floatValues3[0]);
        i++;
        SpiritsRenderer.Trail trail = inner.trail;

        for (int j = 0; j < trail.size() && i < 170; j++) {
            float deltaX = (float)(trail.x(j) - this.doubleValue19);
            float deltaY = (float)(trail.y(j) - this.doubleValue20);
            float deltaZ = (float)(trail.z(j) - this.doubleValue21);
            float f3 = deltaX - this.floatValues[i - 1];
            float f4 = deltaY - this.floatValues2[i - 1];
            float f5 = deltaZ - this.floatValues3[i - 1];
            if (!(f3 * f3 + f4 * f4 + f5 * f5 < 1.0E-4F)) {
                float clamped = MathHelper.clamp(trail.age(j, this.floatValue2) / trailLength, 0.0F, 1.0F);
                this.floatValues[i] = deltaX;
                this.floatValues2[i] = deltaY;
                this.floatValues3[i] = deltaZ;
                this.floatValues4[i] = clamped;
                this.floatValues8[i] = (float)Math.pow((double)(1.0F - clamped), 0.7F);
                this.floatValues9[i] = (float)Math.pow((double)(1.0F - clamped), 1.6F) * cameraFade(deltaX, deltaY, deltaZ);
                i++;
                if (clamped >= 1.0F) {
                    break;
                }
            }
        }

        return i;
    }

    private static float easeOutBack(float spawn) {
        float spawn2 = MathHelper.clamp(spawn, 0.0F, 1.0F);
        float f1 = 2.382212F;
        return 1.0F + (f1 + 1.0F) * (float)Math.pow((double)(spawn2 - 1.0F), 3.0) + f1 * (float)Math.pow((double)(spawn2 - 1.0F), 2.0);
    }

    private void renderBodies(VertexConsumer buffer, float var2) {
        int i = this.list.size();
        float f = 1.0F + this.floatValue10 * 0.35F;

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp inner = this.list.get(j);
            if (!(inner.spawnDelay > 0.0F) && !(inner.spawn <= 0.01F)) {
                float deltaX = (float)(inner.x - this.doubleValue19);
                float deltaY = (float)(inner.y - this.doubleValue20);
                float deltaZ = (float)(inner.z - this.doubleValue21);
                float f4 = cameraFade(deltaX, deltaY, deltaZ);
                if (!(f4 <= 0.01F)) {
                    int color = this.intValues[j];
                    float f5 = 0.88F
                        + 0.12F
                            * MathHelper.sin((double)(this.floatValue2 * 13.0F + inner.phase * 7.0F))
                            * MathHelper.sin((double)(this.floatValue2 * 7.3F + inner.phase));
                    float f6 = this.config.size * inner.sizeMul * easeOutBack(inner.spawn) * f;
                    float f7 = var2 * f4 * Math.min(1.0F, inner.spawn * 1.5F) * (1.0F + this.floatValue10 * 0.4F);
                    this.drawBillboard(buffer, deltaX, deltaY, deltaZ, 1.3F * f6, 0.0F, color, 0.11F * f7);
                    this.drawBillboard(buffer, deltaX, deltaY, deltaZ, 0.58F * f6 * (1.0F + inner.flash * 0.9F) * f5, 0.0F, color, 0.5F * f7);
                    this.drawBillboard(
                        buffer,
                        deltaX,
                        deltaY,
                        deltaZ,
                        0.18F * f6 * (1.0F + inner.flash * 0.5F),
                        0.0F,
                        lerpColor(color, 16777215, 0.75F),
                        Math.min(1.0F, 0.95F * f7)
                    );
                }
            }
        }
    }

    private void renderTrails(VertexConsumer buffer, float var2) {
        float trailLength = this.config.trailLength;
        if (!(trailLength <= 0.01F)) {
            float f1 = 0.11F * this.config.trailWidth * this.config.size;
            int i = this.list.size();

            for (int j = 0; j < i; j++) {
                SpiritsRenderer.Inner_sp inner = this.list.get(j);
                if (!(inner.spawnDelay > 0.0F) && !(inner.spawn <= 0.01F)) {
                    int trail = this.buildTrail(inner, trailLength);
                    if (trail >= 2) {
                        int color = this.intValues[j];
                        int color2 = this.intValues2[j];
                        float f2 = f1
                            * inner.sizeMul
                            * inner.spawn
                            * (1.0F + inner.flash * 0.6F)
                            * (1.0F + this.floatValue10 * 0.3F);
                        this.drawTrailRibbon(buffer, trail, f2, color, color2, 0.5F * var2);
                        this.drawTrailRibbon(buffer, trail, f2 * 0.32F, lerpColor(color, 16777215, 0.65F), lerpColor(color2, 16777215, 0.3F), 0.85F * var2);
                    }
                }
            }
        }
    }

    private void renderSparks(VertexConsumer buffer, float var2, boolean var3) {
        for (SpiritsRenderer.Inner_sg inner : this.list2) {
            if (inner.star == var3) {
                float f = inner.age / inner.life;
                float f1 = (f < 0.1F ? f / 0.1F : (float)Math.pow((double)(1.0F - f), 1.3F)) * var2;
                if (!(f1 <= 0.01F)) {
                    float deltaX = (float)(inner.x - this.doubleValue19);
                    float deltaY = (float)(inner.y - this.doubleValue20);
                    float deltaZ = (float)(inner.z - this.doubleValue21);
                    f1 *= cameraFade(deltaX, deltaY, deltaZ);
                    float f5 = inner.size * (var3 ? 3.2F : 2.0F) * (0.6F + 0.4F * (1.0F - f));
                    this.drawBillboard(buffer, deltaX, deltaY, deltaZ, f5, var3 ? inner.rot : 0.0F, inner.color, f1 * (var3 ? 0.9F : 0.8F));
                }
            }
        }
    }

    private void drawTrailRibbon(VertexConsumer buffer, int trail, float var3, int color, int color2, float var6) {
        float f = 0.0F;
        float f1 = 1.0F;
        float f2 = 0.0F;

        for (int i = 0; i < trail; i++) {
            int j = Math.max(0, i - 1);
            int k = Math.min(trail - 1, i + 1);
            float f3 = this.floatValues[j] - this.floatValues[k];
            float f4 = this.floatValues2[j] - this.floatValues2[k];
            float f5 = this.floatValues3[j] - this.floatValues3[k];
            float f6 = f4 * this.floatValues3[i] - f5 * this.floatValues2[i];
            float f7 = f5 * this.floatValues[i] - f3 * this.floatValues3[i];
            float f8 = f3 * this.floatValues2[i] - f4 * this.floatValues[i];
            float length = MathHelper.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
            if (length > 1.0E-6F) {
                f = f6 / length;
                f1 = f7 / length;
                f2 = f8 / length;
            }

            float f10 = var3 * this.floatValues8[i];
            this.floatValues5[i] = f * f10;
            this.floatValues6[i] = f1 * f10;
            this.floatValues7[i] = f2 * f10;
        }

        for (int l = 0; l < trail - 1; l++) {
            float hitFlash = this.floatValues4[l];
            float hitFlash2 = this.floatValues4[l + 1];
            int color3 = lerpColor(color, color2, hitFlash);
            int color4 = lerpColor(color, color2, hitFlash2);
            float f13 = var6 * this.floatValues9[l];
            float f14 = var6 * this.floatValues9[l + 1];
            if (!(f13 <= 0.004F) || !(f14 <= 0.004F)) {
                this.putVertex(
                    buffer,
                    this.floatValues[l] - this.floatValues5[l],
                    this.floatValues2[l] - this.floatValues6[l],
                    this.floatValues3[l] - this.floatValues7[l],
                    0.0F,
                    0.5F,
                    color3,
                    f13
                );
                this.putVertex(
                    buffer,
                    this.floatValues[l] + this.floatValues5[l],
                    this.floatValues2[l] + this.floatValues6[l],
                    this.floatValues3[l] + this.floatValues7[l],
                    1.0F,
                    0.5F,
                    color3,
                    f13
                );
                this.putVertex(
                    buffer,
                    this.floatValues[l + 1] + this.floatValues5[l + 1],
                    this.floatValues2[l + 1] + this.floatValues6[l + 1],
                    this.floatValues3[l + 1] + this.floatValues7[l + 1],
                    1.0F,
                    0.5F,
                    color4,
                    f14
                );
                this.putVertex(
                    buffer,
                    this.floatValues[l + 1] - this.floatValues5[l + 1],
                    this.floatValues2[l + 1] - this.floatValues6[l + 1],
                    this.floatValues3[l + 1] - this.floatValues7[l + 1],
                    0.0F,
                    0.5F,
                    color4,
                    f14
                );
            }
        }
    }

    private static float cameraFade(float deltaX, float deltaY, float deltaZ) {
        float length = MathHelper.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
        float clamped = MathHelper.clamp((length - 0.3F) / 0.8F, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private void drawBillboard(VertexConsumer buffer, float deltaX, float deltaY, float deltaZ, float var5, float rot, int color, float var8) {
        if (!(var8 <= 0.004F) && !(var5 <= 0.001F)) {
            float f = var5 * 0.5F;
            float f1;
            float f2;
            float f3;
            float f4;
            float f5;
            float f6;
            if (rot != 0.0F) {
                float cos = MathHelper.cos((double)rot);
                float sin = MathHelper.sin((double)rot);
                f1 = (this.floatValue17 * cos + this.floatValue20 * sin) * f;
                f2 = (this.floatValue18 * cos + this.floatValue21 * sin) * f;
                f3 = (this.floatValue19 * cos + this.floatValue22 * sin) * f;
                f4 = (-this.floatValue17 * sin + this.floatValue20 * cos) * f;
                f5 = (-this.floatValue18 * sin + this.floatValue21 * cos) * f;
                f6 = (-this.floatValue19 * sin + this.floatValue22 * cos) * f;
            } else {
                f1 = this.floatValue17 * f;
                f2 = this.floatValue18 * f;
                f3 = this.floatValue19 * f;
                f4 = this.floatValue20 * f;
                f5 = this.floatValue21 * f;
                f6 = this.floatValue22 * f;
            }

            this.putVertex(buffer, deltaX - f1 - f4, deltaY - f2 - f5, deltaZ - f3 - f6, 0.0F, 1.0F, color, var8);
            this.putVertex(buffer, deltaX - f1 + f4, deltaY - f2 + f5, deltaZ - f3 + f6, 0.0F, 0.0F, color, var8);
            this.putVertex(buffer, deltaX + f1 + f4, deltaY + f2 + f5, deltaZ + f3 + f6, 1.0F, 0.0F, color, var8);
            this.putVertex(buffer, deltaX + f1 - f4, deltaY + f2 - f5, deltaZ + f3 - f6, 1.0F, 1.0F, color, var8);
        }
    }

    private void renderHighlights(VertexConsumer buffer, float var2) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            SpiritsRenderer.Inner_sp inner = this.list.get(j);
            if (!(inner.spawnDelay > 0.0F) && !(inner.spawn <= 0.01F)) {
                float deltaX = (float)(inner.x - this.doubleValue19);
                float deltaY = (float)(inner.y - this.doubleValue20);
                float deltaZ = (float)(inner.z - this.doubleValue21);
                float f3 = cameraFade(deltaX, deltaY, deltaZ);
                if (!(f3 <= 0.01F)) {
                    int color = lerpColor(this.intValues[j], 16777215, 0.5F);
                    float f4 = this.config.size
                        * inner.sizeMul
                        * easeOutBack(inner.spawn)
                        * (1.0F + this.floatValue10 * 0.5F);
                    float f5 = 0.6F + 0.4F * MathHelper.sin((double)(this.floatValue2 * 5.0F + inner.phase * 3.0F));
                    float f6 = var2 * f3 * inner.spawn;
                    this.drawBillboard(
                        buffer,
                        deltaX,
                        deltaY,
                        deltaZ,
                        0.5F * f4 * (1.0F + inner.flash * 1.3F),
                        inner.flareRot,
                        color,
                        0.55F * f6 * f5 + inner.flash * 0.4F * f6
                    );
                    this.drawBillboard(
                        buffer, deltaX, deltaY, deltaZ, 0.3F * f4 * (1.0F + inner.flash), -inner.flareRot * 1.6F + 0.785F, color, 0.35F * f6
                    );
                }
            }
        }
    }

    private static float easeOutCubic(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static void registerTexture(Identifier id, int var1, SpiritsRenderer.Callback_sx callback) {
        NativeImage nativeImage = new NativeImage(var1, var1, false);

        for (int i = 0; i < var1; i++) {
            for (int j = 0; j < var1; j++) {
                float f = ((float)j + 0.5F) / (float)var1 * 2.0F - 1.0F;
                float f1 = ((float)i + 0.5F) / (float)var1 * 2.0F - 1.0F;
                float length = MathHelper.sqrt(f * f + f1 * f1);
                int clamped = MathHelper.clamp((int)(callback.alpha(f, f1, length) * 255.0F), 0, 255);
                nativeImage.setColorArgb(j, i, clamped << 24 | 16777215);
            }
        }

        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, nativeImage));
    }

    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && this.livingEntity2 != null) {
            boolean flagx = this.livingEntity2.isDead() || this.livingEntity2.getHealth() <= 0.0F;
            boolean flag1 = this.livingEntity2.isRemoved() && this.floatValue8 < 1.0F;
            if (!flagx && !flag1) {
                if (this.livingEntity2.isRemoved() || this.livingEntity2.squaredDistanceTo(client.player) > 576.0) {
                    this.livingEntity2 = null;
                }
            } else {
                this.triggerBurst();
                this.livingEntity2 = null;
            }
        }
    }

    private void putVertex(VertexConsumer buffer, float var2, float var3, float var4, float var5, float var6, int color, float var8) {
        int clamped = MathHelper.clamp((int)(var8 * 255.0F), 0, 255);
        buffer.vertex(this.positionMatrix, var2, var3, var4).texture(var5, var6).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, clamped);
    }

    private float orbitHeight(int var1) {
        return switch (this.orbit) {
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

    public void onAttack(Entity target) {
        if (target instanceof LivingEntity living && target != MinecraftClient.getInstance().player) {
            if (this.livingEntity2 != living) {
                this.flag4 = false;
            }

            this.livingEntity2 = living;
            this.floatValue7 = 4.0F;
            this.floatValue8 = 0.0F;
            this.intValue = MathHelper.clamp(this.list.size() / 3, 1, 4);
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_sx {
        float alpha(float var1, float var2, float length);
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

        public Inner_sp(Random random) {
            this.phase = random.nextFloat() * (float) (Math.PI * 2);
            this.tilt = 0.25F + random.nextFloat() * 0.55F;
            this.azimuth = random.nextFloat() * (float) (Math.PI * 2);
            this.radiusMul = 0.85F + random.nextFloat() * 0.3F;
            this.speedMul = 0.8F + random.nextFloat() * 0.45F;
            this.flareSpin = (random.nextBoolean() ? 1.0F : -1.0F) * (0.6F + random.nextFloat() * 1.4F);
            this.wander = 0.6F + random.nextFloat() * 0.8F;
            this.sizeMul = 0.85F + random.nextFloat() * 0.3F;
            this.flareRot = random.nextFloat() * (float) (Math.PI * 2);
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
        private static final int INT_VALUE_7 = 160;
        private static final double DOUBLE_VALUE_3 = 6.250000000000001E-4;
        private final double[] doubleValues = new double[160];
        private final double[] doubleValues2 = new double[160];
        private final double[] doubleValues3 = new double[160];
        private final float[] floatValues10 = new float[160];
        private int intValue2 = -1;
        private int size;

        public int size() {
            return this.size;
        }

        public void clear() {
            this.intValue2 = -1;
            this.size = 0;
        }

        public void trim(float var1, float trailLength) {
            while (this.size > 0 && var1 - this.floatValues10[this.wrapIndex(this.size - 1)] > trailLength) {
                this.size--;
            }
        }

        public double x(int var1) {
            return this.doubleValues[this.wrapIndex(var1)];
        }

        public double z(int var1) {
            return this.doubleValues3[this.wrapIndex(var1)];
        }

        public double y(int var1) {
            return this.doubleValues2[this.wrapIndex(var1)];
        }

        public void push(double x, double y, double z, float var7) {
            if (this.size > 0) {
                double d0 = x - this.doubleValues[this.intValue2];
                double d1 = y - this.doubleValues2[this.intValue2];
                double d2 = z - this.doubleValues3[this.intValue2];
                if (d0 * d0 + d1 * d1 + d2 * d2 < 6.250000000000001E-4) {
                    return;
                }
            }

            this.intValue2 = (this.intValue2 + 1) % 160;
            this.doubleValues[this.intValue2] = x;
            this.doubleValues2[this.intValue2] = y;
            this.doubleValues3[this.intValue2] = z;
            this.floatValues10[this.intValue2] = var7;
            if (this.size < 160) {
                this.size++;
            }
        }

        public float age(int var1, float var2) {
            return var2 - this.floatValues10[this.wrapIndex(var1)];
        }

        private int wrapIndex(int var1) {
            return Math.floorMod(this.intValue2 - var1, 160);
        }
    }
}
