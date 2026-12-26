package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Util;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.LightPipeline;
import zelesta.topka.unsorted.Unnamed_Scw;

@ModuleInfo(
    name = "Trails",
    desc = "Custom movement trails",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Trails extends Module {
    public final ModeSetting trailType = new ModeSetting(this, "Style", "Ribbon", "Light Lines", "Helix", "Lightning", "Smoke", "Sparks", "Footsteps")
        .alias("Embers", "Sparks")
        .alias("Breadcrumbs", "Footsteps");
    public final ModeSetting footstepStyle = new ModeSetting(this, "Footstep style", "Glow", "Ripples", "Frost", "Sparks")
        .setVisible(() -> this.trailType.is("Footsteps"));
    public final NumberSetting length = new NumberSetting(this, "Length", 1500.0F, 300.0F, 3000.0F, 10.0F);
    public final NumberSetting ribbonHeight = new NumberSetting(this, "Body height", 84.0F, 10.0F, 100.0F, 1.0F).setVisible(() -> this.trailType.is("Ribbon"));
    public final NumberSetting ribbonOpacity = new NumberSetting(this, "Opacity", 55.0F, 10.0F, 100.0F, 1.0F).setVisible(() -> this.trailType.is("Ribbon"));
    public final BooleanSetting ribbonEdges = new BooleanSetting(this, "Edge lines", true).setVisible(() -> this.trailType.is("Ribbon"));
    public final NumberSetting size = new NumberSetting(this, "Size", 1.0F, 0.5F, 3.0F, 0.1F).setVisible(() -> !this.trailType.is("Ribbon"));
    public final BooleanSetting firstPerson = new BooleanSetting(this, "In first person", true);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting trailColor = new ColorSetting(this, "Trail color", -49088).setVisible(() -> this.colorMode.is("Custom"));
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/bk_bloom.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/effects/ghost_bloom.png");
    private static final Function<Identifier, RenderLayer> FUNCTION = priv_ekh("trail_smoke", BlendFunction.TRANSLUCENT);
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = priv_ekh("trail_glow_sprites", LightPipeline.ADDITIVE);
    private static final float FLOAT_VALUE = 0.16F;
    private static final float FLOAT_VALUE_2 = 1.8F;
    private static final float FLOAT_VALUE_3 = 14.0F;
    private static final float FLOAT_VALUE_4 = 0.011F;
    private static final float FLOAT_VALUE_5 = 0.74F;
    private static final float FLOAT_VALUE_6 = 0.24F;
    private static final float FLOAT_VALUE_7 = 0.022F;
    private static final float FLOAT_VALUE_8 = 0.55F;
    private static final float FLOAT_VALUE_9 = 0.34F;
    private static final double DOUBLE_VALUE = 2.6;
    private static final double DOUBLE_VALUE_2 = 2.4;
    private static final double DOUBLE_VALUE_3 = 0.3;
    private static final float FLOAT_VALUE_10 = 0.55F;
    private static final double DOUBLE_VALUE_4 = 0.34;
    private static final float FLOAT_VALUE_11 = 0.2F;
    private static final double DOUBLE_VALUE_5 = 0.09;
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 260;
    private static final int INT_VALUE_3 = 260;
    private static final double DOUBLE_VALUE_6 = 0.09;
    private static final double DOUBLE_VALUE_7 = 0.12;
    private static final double DOUBLE_VALUE_8 = 0.04;
    private static final double DOUBLE_VALUE_9 = 0.028;
    private static final double DOUBLE_VALUE_10 = 0.985;
    private static final double DOUBLE_VALUE_11 = 0.45;
    private final Unnamed_Scw unnamedScw = new Unnamed_Scw();
    private final List<Trails.Inner_hc> list = new ArrayList<>();
    private final GhostParticles ghostParticles = new GhostParticles();
    private final BufferAllocator bufferAllocator = new BufferAllocator(1048576);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
    private final Random random = new Random();
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final LightPipeline lightPipeline = new LightPipeline();
    private final LightPipeline lightPipeline2 = new LightPipeline();
    private Vec3d vec3d;
    private double doubleValue;
    private String text;
    private float floatValue = 1.0F;
    private double doubleValue2 = priv_mkg();

    public static Trails get() {
        return Modules.get(Trails.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            String s = this.trailType.getValue();
            if (!s.equals(this.text)) {
                this.priv_lkg();
                this.text = s;
            }

            Vec3d vec3dx = mc.player.getEntityPos();
            Vec3d vec3d1 = new Vec3d(vec3dx.x, Speed.tpAuraRenderY(mc.player, vec3dx.y), vec3dx.z);
            Vec3d vec3d2 = this.vec3d != null && !(this.vec3d.squaredDistanceTo(vec3d1) > 36.0) ? this.vec3d : vec3d1;
            this.vec3d = vec3d1;
            boolean flag = s.equals("Sparks");
            this.priv_bbkg(flag);
            if (s.equals("Footsteps")) {
                this.ghostParticles.tick(this.length.getValue().longValue());
            } else if (flag || s.equals("Smoke")) {
                this.priv_ykg(vec3d2, vec3d1, flag);
            }
        } else {
            this.priv_lkg();
        }
    }

    private static Function<Identifier, RenderLayer> priv_ekh(String var0, BlendFunction var1) {
        RenderPipeline renderpipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + var0))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(var1)
                .build()
        );
        return Util.memoize(
            var2x -> RenderLayer.of(
                    var0, RenderSetup.builder(renderpipeline).texture("Sampler0", var2x).translucent().expectedBufferSize(65536).build()
                )
        );
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_lkg();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.options.getPerspective().isFirstPerson() && !this.firstPerson.getValue()) {
                this.unnamedScw.clear();
                this.list.clear();
            } else {
                Camera camera = mc.gameRenderer.getCamera();
                camera.getRotation().transform(1.0F, 0.0F, 0.0F, this.vector3f);
                camera.getRotation().transform(0.0F, 1.0F, 0.0F, this.vector3f2);
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                String s = this.trailType.getValue();
                switch (s) {
                    case "Smoke":
                    case "Sparks":
                        boolean flag = s.equals("Sparks");
                        this.priv_zkh(matrix4f, camera.getCameraPos(), var1.getTickDelta(), flag, false);
                        if (flag) {
                            this.priv_zkh(matrix4f, camera.getCameraPos(), var1.getTickDelta(), true, true);
                        }
                        break;
                    case "Footsteps":
                        this.ghostParticles
                            .render(
                                var1, this.immediate, this.footstepStyle.getValue(), this.size.getValue(), this.length.getValue().longValue(), this.priv_xkh()
                            );
                        break;
                    default:
                        if (this.unnamedScw.update(this.priv_bkh(var1.getTickDelta()), camera.getCameraPos(), this.priv_nkg())) {
                            switch (s) {
                                case "Light Lines":
                                    this.priv_ckh(matrix4f);
                                    break;
                                case "Helix":
                                    this.priv_jkh(matrix4f);
                                    break;
                                case "Lightning":
                                    this.priv_kkh(matrix4f);
                                    break;
                                default:
                                    this.priv_tkh(matrix4f);
                            }
                        }
                }

                this.immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_lkg();
    }

    private void priv_bbkg(boolean var1) {
        double d0 = priv_mkg();
        double d1 = this.priv_nkg();
        this.list.removeIf(var4x -> d0 - var4x.born > d1);

        for (Trails.Inner_hc trails$inner_hc : this.list) {
            trails$inner_hc.prevX = trails$inner_hc.x;
            trails$inner_hc.prevY = trails$inner_hc.y;
            trails$inner_hc.prevZ = trails$inner_hc.z;
            if (var1) {
                trails$inner_hc.vy -= 0.028;
                trails$inner_hc.vx *= 0.985;
                trails$inner_hc.vz *= 0.985;
            } else {
                trails$inner_hc.vx *= 0.94;
                trails$inner_hc.vz *= 0.94;
                trails$inner_hc.vy = trails$inner_hc.vy * 0.96 + 0.0012;
            }

            if (priv_akh(trails$inner_hc.x, trails$inner_hc.y + trails$inner_hc.vy, trails$inner_hc.z)) {
                trails$inner_hc.vy = var1 ? Math.abs(trails$inner_hc.vy) * 0.45 : 0.0;
            } else {
                trails$inner_hc.y = trails$inner_hc.y + trails$inner_hc.vy;
            }

            trails$inner_hc.x = trails$inner_hc.x + trails$inner_hc.vx;
            trails$inner_hc.z = trails$inner_hc.z + trails$inner_hc.vz;
        }
    }

    private void priv_ykg(Vec3d var1, Vec3d var2, boolean var3) {
        Vec3d vec3dx = var2.subtract(var1);
        double d0 = vec3dx.length();
        if (!(d0 < 0.04)) {
            double d1 = var3 ? 0.12 : 0.09;
            double d2 = (double)mc.player.getHeight();
            double d3 = priv_mkg();

            for (double d4 = d1 - this.doubleValue; d4 <= d0; d4 += d1) {
                Vec3d vec3d1 = var1.lerp(var2, d4 / d0);
                double d5 = d3 - 0.05 * (1.0 - d4 / d0);
                double d6 = var3 ? 0.36 : 0.2;
                Vec3d vec3d2 = vec3d1.add(
                    (this.random.nextDouble() - 0.5) * d6, d2 * (0.15 + this.random.nextDouble() * 0.6), (this.random.nextDouble() - 0.5) * d6
                );
                this.list
                    .add(
                        var3
                            ? new Trails.Inner_hc(
                                vec3d2,
                                vec3dx.x * 0.3 + this.priv_aakg(0.07),
                                0.04 + this.random.nextDouble() * 0.09,
                                vec3dx.z * 0.3 + this.priv_aakg(0.07),
                                d5,
                                this.random.nextFloat(),
                                0.6F + this.random.nextFloat() * 0.8F
                            )
                            : new Trails.Inner_hc(
                                vec3d2,
                                this.priv_aakg(0.014),
                                0.008 + this.random.nextDouble() * 0.012,
                                this.priv_aakg(0.014),
                                d5,
                                this.random.nextFloat(),
                                0.75F + this.random.nextFloat() * 0.6F
                            )
                    );
            }

            this.doubleValue = (this.doubleValue + d0) % d1;
            int i = var3 ? 260 : 260;
            if (this.list.size() > i) {
                this.list.subList(0, this.list.size() - i).clear();
            }
        }
    }

    private static double priv_mkg() {
        return (double)System.nanoTime() / 1.0E9;
    }

    private static boolean priv_akh(double var0, double var2, double var4) {
        BlockPos blockpos = BlockPos.ofFloored(var0, var2, var4);
        return mc.world.getBlockState(blockpos).isFullCube(mc.world, blockpos);
    }

    private void priv_zkh(Matrix4f var1, Vec3d var2, float var3, boolean var4, boolean var5) {
        double d0 = priv_mkg();
        double d1 = this.priv_nkg();
        int i = this.priv_xkh();

        for (Trails.Inner_hc trails$inner_hc : this.list) {
            float f = MathHelper.clamp((float)((d0 - trails$inner_hc.born) / d1), 0.0F, 1.0F);
            float f1 = (float)(MathHelper.lerp((double)var3, trails$inner_hc.prevX, trails$inner_hc.x) - var2.x);
            float f2 = (float)(MathHelper.lerp((double)var3, trails$inner_hc.prevY, trails$inner_hc.y) - var2.y);
            float f3 = (float)(MathHelper.lerp((double)var3, trails$inner_hc.prevZ, trails$inner_hc.z) - var2.z);
            if (var4) {
                float f4 = (1.0F - f)
                    * (1.0F - f)
                    * (0.8F + 0.2F * MathHelper.sin((double)((float)(d0 % 1000.0) * 22.0F + trails$inner_hc.seed * 40.0F)));
                float f5 = 0.05F * this.size.getValue() * trails$inner_hc.scale * (1.0F - 0.5F * f);
                if (!var5) {
                    this.priv_skh(var1, f1, f2, f3, f5 * 6.0F, 0.0F, ColorUtil.replAlpha(i, LightPipeline.toByte(f4 * 0.4F)), FUNCTION_2.apply(IDENTIFIER_2));
                } else {
                    int j = ColorUtil.overCol(i, -1, Math.max(0.0F, 0.9F - f * 1.8F));
                    this.lightPipeline.begin(2);
                    this.lightPipeline
                        .add(
                            f1 - (float)trails$inner_hc.vx * 1.6F,
                            f2 - (float)trails$inner_hc.vy * 1.6F,
                            f3 - (float)trails$inner_hc.vz * 1.6F,
                            f5 * 0.1F,
                            0.0F
                        );
                    this.lightPipeline.add(f1, f2, f3, f5 * 0.45F, f4);
                    this.lightPipeline
                        .draw(this.immediate.getBuffer(LightPipeline.FILL), var1, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, j, 1.0F);
                }
            } else {
                float f6 = LightPipeline.smoothstep(f / 0.12F);
                float f7 = 1.0F - LightPipeline.smoothstep((f - 0.2F) / 0.8F);
                float f8 = this.size.getValue() * trails$inner_hc.scale * (0.28F + 0.75F * MathHelper.sqrt(f));
                this.priv_skh(
                    var1,
                    f1,
                    f2,
                    f3,
                    f8,
                    trails$inner_hc.seed * 6.28F + f * (trails$inner_hc.seed > 0.5F ? 1.4F : -1.4F),
                    ColorUtil.replAlpha(ColorUtil.overCol(i, -1, 0.25F * (1.0F - f)), LightPipeline.toByte(f6 * f7 * 0.42F)),
                    FUNCTION.apply(IDENTIFIER)
                );
            }
        }
    }

    private Unnamed_Scw.Data_hp priv_bkh(float var1) {
        double d0 = priv_mkg();
        float f = (float)MathHelper.clamp(d0 - this.doubleValue2, 0.0, 0.5);
        this.doubleValue2 = d0;
        this.floatValue = this.floatValue + (mc.player.getHeight() / 1.8F - this.floatValue) * (1.0F - (float)Math.exp((double)(-14.0F * f)));
        double d1 = MathHelper.lerp((double)var1, mc.player.lastRenderX, mc.player.getX());
        double d2 = MathHelper.lerp((double)var1, mc.player.lastRenderY, mc.player.getY());
        double d3 = MathHelper.lerp((double)var1, mc.player.lastRenderZ, mc.player.getZ());
        double d4 = Math.toRadians((double)MathHelper.lerpAngleDegrees(var1, mc.player.lastBodyYaw, mc.player.bodyYaw));
        double d5 = (double)(0.16F * this.floatValue);
        return new Unnamed_Scw.Data_hp(d1 + Math.sin(d4) * d5, d2, d3 - Math.cos(d4) * d5, -Math.cos(d4), -Math.sin(d4), (double)(1.8F * this.floatValue), d0);
    }

    private int priv_xkh() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.trailColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private void priv_lkg() {
        this.ghostParticles.clear();
        this.unnamedScw.clear();
        this.list.clear();
        this.vec3d = null;
        this.doubleValue = 0.0;
        this.floatValue = 1.0F;
    }

    private double priv_aakg(double var1) {
        return (this.random.nextDouble() - 0.5) * var1;
    }

    private double priv_nkg() {
        return (double)this.length.getValue().floatValue() / 1000.0;
    }

    private void priv_ckh(Matrix4f var1) {
        for (int b0 = -1; b0 <= 1; b0 += 2) {
            this.lightPipeline.begin(this.unnamedScw.count);

            for (int i = 0; i < this.unnamedScw.count; i++) {
                float f = this.unnamedScw.life[i];
                float f1 = 0.24F * (float)b0 * this.unnamedScw.height[i] / 1.8F;
                this.lightPipeline
                    .add(
                        this.unnamedScw.x[i] + this.unnamedScw.sideX[i] * f1,
                        this.unnamedScw.y[i] + this.unnamedScw.height[i] * 0.74F,
                        this.unnamedScw.z[i] + this.unnamedScw.sideZ[i] * f1,
                        0.022F * this.size.getValue() * (0.15F + 0.85F * MathHelper.sin((double)(f * (float) (Math.PI / 2)))),
                        this.priv_rkh(i) * this.unnamedScw.presence
                    );
            }

            this.lightPipeline.drawLight(this.immediate, var1, this.priv_xkh(), 1.0F, false);
        }
    }

    private void priv_jkh(Matrix4f var1) {
        int i = this.priv_xkh();
        int j = ColorUtil.overCol(i, -1, 0.55F);
        double d0 = priv_mkg() * 2.4 % (Math.PI * 2);
        float f = 0.0176F * this.size.getValue();
        this.lightPipeline.begin(this.unnamedScw.count);
        this.lightPipeline2.begin(this.unnamedScw.count);
        VertexConsumer vertexconsumer = this.immediate.getBuffer(LightPipeline.FILL);
        long k = Long.MIN_VALUE;

        for (int l = 0; l < this.unnamedScw.count; l++) {
            double d1 = this.unnamedScw.travelled[l] * 2.6 + d0;
            float f1 = 0.34F
                * this.size.getValue()
                * this.unnamedScw.height[l]
                / 1.8F
                * (0.3F + 0.7F * LightPipeline.smoothstep(this.unnamedScw.life[l] * 1.6F));
            float f2 = (float)Math.cos(d1) * f1;
            float f3 = (float)Math.sin(d1) * f1;
            float f4 = this.unnamedScw.y[l] + this.unnamedScw.height[l] * 0.55F;
            float f5 = this.priv_rkh(l) * this.unnamedScw.presence;
            this.lightPipeline.add(this.unnamedScw.x[l] + this.unnamedScw.sideX[l] * f2, f4 + f3, this.unnamedScw.z[l] + this.unnamedScw.sideZ[l] * f2, f, f5);
            this.lightPipeline2.add(this.unnamedScw.x[l] - this.unnamedScw.sideX[l] * f2, f4 - f3, this.unnamedScw.z[l] - this.unnamedScw.sideZ[l] * f2, f, f5);
            long i1 = (long)Math.floor(this.unnamedScw.travelled[l] / 0.3);
            if (i1 != k && l > 0) {
                this.priv_hkh(
                    vertexconsumer, var1, this.lightPipeline, this.lightPipeline2, l, f * 0.45F, ColorUtil.replAlpha(j, LightPipeline.toByte(f5 * 0.45F))
                );
            }

            k = i1;
        }

        this.lightPipeline.drawLight(this.immediate, var1, i, 0.9F, false);
        this.lightPipeline2.drawLight(this.immediate, var1, j, 0.9F, false);
    }

    private void priv_skh(Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, RenderLayer var8) {
        float f = MathHelper.cos((double)var6) * var5 * 0.5F;
        float f1 = MathHelper.sin((double)var6) * var5 * 0.5F;
        float f2 = this.vector3f.x * f + this.vector3f2.x * f1;
        float f3 = this.vector3f.y * f + this.vector3f2.y * f1;
        float f4 = this.vector3f.z * f + this.vector3f2.z * f1;
        float f5 = this.vector3f2.x * f - this.vector3f.x * f1;
        float f6 = this.vector3f2.y * f - this.vector3f.y * f1;
        float f7 = this.vector3f2.z * f - this.vector3f.z * f1;
        VertexConsumer vertexconsumer = this.immediate.getBuffer(var8);
        vertexconsumer.vertex(var1, var2 - f2 - f5, var3 - f3 - f6, var4 - f4 - f7).texture(0.0F, 1.0F).color(var7);
        vertexconsumer.vertex(var1, var2 + f2 - f5, var3 + f3 - f6, var4 + f4 - f7).texture(1.0F, 1.0F).color(var7);
        vertexconsumer.vertex(var1, var2 + f2 + f5, var3 + f3 + f6, var4 + f4 + f7).texture(1.0F, 0.0F).color(var7);
        vertexconsumer.vertex(var1, var2 - f2 + f5, var3 - f3 + f6, var4 - f4 + f7).texture(0.0F, 0.0F).color(var7);
    }

    private float priv_rkh(int var1) {
        return LightPipeline.smoothstep(this.unnamedScw.life[var1]);
    }

    private void priv_hkh(VertexConsumer var1, Matrix4f var2, LightPipeline var3, LightPipeline var4, int var5, float var6, int var7) {
        float f = this.vector3f.x * var6;
        float f1 = this.vector3f.y * var6;
        float f2 = this.vector3f.z * var6;
        float f3 = this.vector3f2.x * var6;
        float f4 = this.vector3f2.y * var6;
        float f5 = this.vector3f2.z * var6;
        float f6 = var4.x[var5] - var3.x[var5];
        float f7 = var4.y[var5] - var3.y[var5];
        float f8 = var4.z[var5] - var3.z[var5];
        boolean flag = Math.abs(f6 * this.vector3f2.x + f7 * this.vector3f2.y + f8 * this.vector3f2.z)
            > Math.abs(f6 * this.vector3f.x + f7 * this.vector3f.y + f8 * this.vector3f.z);
        float f9 = flag ? f : f3;
        float f10 = flag ? f1 : f4;
        float f11 = flag ? f2 : f5;
        var1.vertex(var2, var3.x[var5] - f9, var3.y[var5] - f10, var3.z[var5] - f11).color(var7);
        var1.vertex(var2, var3.x[var5] + f9, var3.y[var5] + f10, var3.z[var5] + f11).color(var7);
        var1.vertex(var2, var4.x[var5] + f9, var4.y[var5] + f10, var4.z[var5] + f11).color(var7);
        var1.vertex(var2, var4.x[var5] - f9, var4.y[var5] - f10, var4.z[var5] - f11).color(var7);
    }

    private void priv_dkh(Matrix4f var1, int var2, int var3, float var4, int var5) {
        int i = this.lightPipeline.count - 1;
        float f = this.lightPipeline.x[i];
        float f1 = this.lightPipeline.y[i];
        float f2 = this.lightPipeline.z[i];
        this.lightPipeline2.begin(4);

        for (int j = 0; j < 4; j++) {
            float f3 = 0.16F * (float)j * this.size.getValue();
            this.lightPipeline2
                .add(
                    f + priv_qkh(var2, 10, var3, var4) * f3 + priv_qkh(var2, 20 + j, var3, var4) * 0.05F * (float)j,
                    f1 + priv_qkh(var2, 11, var3, var4) * f3 * 1.4F,
                    f2 + priv_qkh(var2, 12, var3, var4) * f3 + priv_qkh(var2, 30 + j, var3, var4) * 0.05F * (float)j,
                    this.lightPipeline.width[i] * (0.7F - 0.2F * (float)j),
                    this.lightPipeline.alpha[i] * (0.8F - 0.24F * (float)j)
                );
        }

        this.lightPipeline2.drawLight(this.immediate, var1, var5, 0.8F, false);
    }

    private void priv_kkh(Matrix4f var1) {
        int i = this.priv_xkh();
        double d0 = priv_mkg() / 0.09;
        int j = (int)((long)d0 & 65535L);
        float f = LightPipeline.smoothstep((float)(d0 - Math.floor(d0)));

        for (int k = 0; k < 2; k++) {
            this.lightPipeline.begin(this.unnamedScw.count);
            long l = Long.MIN_VALUE;

            for (int i1 = 0; i1 < this.unnamedScw.count; i1++) {
                long j1 = (long)Math.floor(this.unnamedScw.travelled[i1] / 0.34);
                boolean flag = i1 == this.unnamedScw.count - 1;
                if (j1 != l || flag) {
                    l = j1;
                    float f1 = !flag && i1 != 0 ? 0.2F * this.size.getValue() * (k == 0 ? 1.0F : 1.7F) : 0.0F;
                    int k1 = (int)j1 * 31 + k * 7919;
                    this.lightPipeline
                        .add(
                            this.unnamedScw.x[i1] + priv_qkh(k1, 1, j, f) * f1,
                            this.unnamedScw.y[i1] + this.unnamedScw.height[i1] * 0.55F + priv_qkh(k1, 2, j, f) * f1 * 1.3F,
                            this.unnamedScw.z[i1] + priv_qkh(k1, 3, j, f) * f1,
                            0.022F * this.size.getValue() * (k == 0 ? 0.75F : 0.35F),
                            this.priv_rkh(i1) * this.unnamedScw.presence * (0.75F + 0.25F * priv_qkh(k1, 4, j, f))
                        );
                    if (k == 0 && !flag && priv_qkh(k1, 5, j, f) > 0.55F) {
                        this.priv_dkh(var1, k1, j, f, i);
                    }
                }
            }

            this.lightPipeline.drawLight(this.immediate, var1, i, k == 0 ? 1.0F : 0.6F, false);
        }
    }

    private static float priv_qkh(int var0, int var1, int var2, float var3) {
        return MathHelper.lerp(var3, TargetEsp.lightningNoise(var0, var1, var2), TargetEsp.lightningNoise(var0, var1, var2 + 1));
    }

    private void priv_tkh(Matrix4f var1) {
        int i = this.priv_xkh();
        float f = this.ribbonHeight.getValue() / 100.0F;
        float f1 = (1.0F - f) * 0.5F;
        float f2 = f1 + f;
        float f3 = this.ribbonOpacity.getValue() / 100.0F * this.unnamedScw.presence;
        VertexConsumer vertexconsumer = this.immediate.getBuffer(LightPipeline.FILL);

        for (int j = 0; j < this.unnamedScw.count - 1; j++) {
            int k = ColorUtil.replAlpha(i, LightPipeline.toByte(f3 * this.priv_rkh(j + 1)));
            int l = ColorUtil.replAlpha(i, LightPipeline.toByte(f3 * this.priv_rkh(j)));
            float f4 = this.unnamedScw.y[j] + this.unnamedScw.height[j] * f1;
            float f5 = this.unnamedScw.y[j] + this.unnamedScw.height[j] * f2;
            float f6 = this.unnamedScw.y[j + 1] + this.unnamedScw.height[j + 1] * f1;
            float f7 = this.unnamedScw.y[j + 1] + this.unnamedScw.height[j + 1] * f2;
            vertexconsumer.vertex(var1, this.unnamedScw.x[j], f4, this.unnamedScw.z[j]).color(l);
            vertexconsumer.vertex(var1, this.unnamedScw.x[j], f5, this.unnamedScw.z[j]).color(l);
            vertexconsumer.vertex(var1, this.unnamedScw.x[j + 1], f7, this.unnamedScw.z[j + 1]).color(k);
            vertexconsumer.vertex(var1, this.unnamedScw.x[j + 1], f6, this.unnamedScw.z[j + 1]).color(k);
        }

        if (this.ribbonEdges.getValue()) {
            int i1 = ColorUtil.overCol(i, -1, 0.35F);

            for (float f8 : new float[]{f1, f2}) {
                this.lightPipeline.begin(this.unnamedScw.count);

                for (int j1 = 0; j1 < this.unnamedScw.count; j1++) {
                    this.lightPipeline
                        .add(
                            this.unnamedScw.x[j1],
                            this.unnamedScw.y[j1] + this.unnamedScw.height[j1] * f8,
                            this.unnamedScw.z[j1],
                            0.011F,
                            this.priv_rkh(j1) * this.unnamedScw.presence
                        );
                }

                this.lightPipeline
                    .draw(this.immediate.getBuffer(LightPipeline.FILL), var1, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, i1, 1.0F);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hc {
        public double x;
        public double y;
        public double z;
        public double prevX;
        public double prevY;
        public double prevZ;
        public double vx;
        public double vy;
        public double vz;
        public final double born;
        public final float seed;
        public final float scale;

        public Inner_hc(Vec3d var1, double var2, double var4, double var6, double var8, float var10, float var11) {
            this.x = this.prevX = var1.x;
            this.y = this.prevY = var1.y;
            this.z = this.prevZ = var1.z;
            this.vx = var2;
            this.vy = var4;
            this.vz = var6;
            this.born = var8;
            this.seed = var10;
            this.scale = var11;
        }
    }
}
