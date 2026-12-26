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
    private static final Identifier BK_BLOOM = Identifier.of("client", "textures/effects/bk_bloom.png");
    private static final Identifier GHOST_BLOOM = Identifier.of("client", "textures/effects/ghost_bloom.png");
    private static final Function<Identifier, RenderLayer> RENDER_LAYER_33 = createRenderLayer("trail_smoke", BlendFunction.TRANSLUCENT);
    private static final Function<Identifier, RenderLayer> RENDER_LAYER_34 = createRenderLayer("trail_glow_sprites", LightPipeline.ADDITIVE);
    private static final float FLOAT_VALUE_139 = 0.16F;
    private static final float FLOAT_VALUE_140 = 1.8F;
    private static final float FLOAT_VALUE_141 = 14.0F;
    private static final float FLOAT_VALUE_142 = 0.011F;
    private static final float FLOAT_VALUE_143 = 0.74F;
    private static final float FLOAT_VALUE_144 = 0.24F;
    private static final float FLOAT_VALUE_145 = 0.022F;
    private static final float FLOAT_VALUE_146 = 0.55F;
    private static final float FLOAT_VALUE_147 = 0.34F;
    private static final double DOUBLE_VALUE_124 = 2.6;
    private static final double DOUBLE_VALUE_125 = 2.4;
    private static final double DOUBLE_VALUE_126 = 0.3;
    private static final float FLOAT_VALUE_148 = 0.55F;
    private static final double DOUBLE_VALUE_127 = 0.34;
    private static final float FLOAT_VALUE_149 = 0.2F;
    private static final double DOUBLE_VALUE_128 = 0.09;
    private static final int INT_VALUE_182 = 2;
    private static final int INT_VALUE_183 = 260;
    private static final int INT_VALUE_184 = 260;
    private static final double DOUBLE_VALUE_129 = 0.09;
    private static final double DOUBLE_VALUE_130 = 0.12;
    private static final double DOUBLE_VALUE_131 = 0.04;
    private static final double DOUBLE_VALUE_132 = 0.028;
    private static final double DOUBLE_VALUE_133 = 0.985;
    private static final double DOUBLE_VALUE_134 = 0.45;
    private final Unnamed_Scw unnamedScw = new Unnamed_Scw();
    private final List<Trails.Inner_hc> list46 = new ArrayList<>();
    private final GhostParticles ghostParticles = new GhostParticles();
    private final BufferAllocator bufferAllocator46 = new BufferAllocator(1048576);
    private final Immediate consumers2 = VertexConsumerProvider.immediate(this.bufferAllocator46);
    private final Random random13 = new Random();
    private final Vector3f vector3f11 = new Vector3f();
    private final Vector3f vector3f12 = new Vector3f();
    private final LightPipeline lightPipeline = new LightPipeline();
    private final LightPipeline lightPipeline2 = new LightPipeline();
    private Vec3d vec3d8;
    private double doubleValue34;
    private String text;
    private float floatValue51 = 1.0F;
    private double nowSeconds = nowSeconds();

    public static Trails get() {
        return Modules.get(Trails.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            String trailType = this.trailType.getValue();
            if (!trailType.equals(this.text)) {
                this.clearTrails();
                this.text = trailType;
            }

            Vec3d entityPos = mc.player.getEntityPos();
            Vec3d vec = new Vec3d(entityPos.x, Speed.tpAuraRenderY(mc.player, entityPos.y), entityPos.z);
            Vec3d vec2 = this.vec3d8 != null && !(this.vec3d8.squaredDistanceTo(vec) > 36.0) ? this.vec3d8 : vec;
            this.vec3d8 = vec;
            boolean flag = trailType.equals("Sparks");
            this.updateParticles(flag);
            if (trailType.equals("Footsteps")) {
                this.ghostParticles.tick(this.length.getValue().longValue());
            } else if (flag || trailType.equals("Smoke")) {
                this.spawnAlong(vec2, vec, flag);
            }
        } else {
            this.clearTrails();
        }
    }

    private static Function<Identifier, RenderLayer> createRenderLayer(String text, BlendFunction translucent) {
        RenderPipeline renderPipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "pipeline/" + text))
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(translucent)
                .build()
        );
        return Util.memoize(
            id -> RenderLayer.of(
                    text, RenderSetup.builder(renderPipeline).texture("Sampler0", id).translucent().expectedBufferSize(65536).build()
                )
        );
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearTrails();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.options.getPerspective().isFirstPerson() && !this.firstPerson.getValue()) {
                this.unnamedScw.clear();
                this.list46.clear();
            } else {
                Camera camera = mc.gameRenderer.getCamera();
                camera.getRotation().transform(1.0F, 0.0F, 0.0F, this.vector3f11);
                camera.getRotation().transform(0.0F, 1.0F, 0.0F, this.vector3f12);
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                String trailType = this.trailType.getValue();
                switch (trailType) {
                    case "Smoke":
                    case "Sparks":
                        boolean flag = trailType.equals("Sparks");
                        this.renderParticles(positionMatrix, camera.getCameraPos(), renderEvent.getTickDelta(), flag, false);
                        if (flag) {
                            this.renderParticles(positionMatrix, camera.getCameraPos(), renderEvent.getTickDelta(), true, true);
                        }
                        break;
                    case "Footsteps":
                        this.ghostParticles
                            .render(
                                renderEvent, this.consumers2, this.footstepStyle.getValue(), this.size.getValue(), this.length.getValue().longValue(), this.currentColor()
                            );
                        break;
                    default:
                        if (this.unnamedScw.update(this.updatePosition(renderEvent.getTickDelta()), camera.getCameraPos(), this.lifetimeSeconds())) {
                            switch (trailType) {
                                case "Light Lines":
                                    this.renderLightLines(positionMatrix);
                                    break;
                                case "Helix":
                                    this.renderHelix(positionMatrix);
                                    break;
                                case "Lightning":
                                    this.renderLightning(positionMatrix);
                                    break;
                                default:
                                    this.renderRibbon(positionMatrix);
                            }
                        }
                }

                this.consumers2.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearTrails();
    }

    private void updateParticles(boolean var1) {
        double nowSeconds = nowSeconds();
        double lifetimeSeconds = this.lifetimeSeconds();
        this.list46.removeIf(inner -> nowSeconds - inner.born > lifetimeSeconds);

        for (Trails.Inner_hc inner : this.list46) {
            inner.prevX = inner.x;
            inner.prevY = inner.y;
            inner.prevZ = inner.z;
            if (var1) {
                inner.vy -= 0.028;
                inner.vx *= 0.985;
                inner.vz *= 0.985;
            } else {
                inner.vx *= 0.94;
                inner.vz *= 0.94;
                inner.vy = inner.vy * 0.96 + 0.0012;
            }

            if (isSolid(inner.x, inner.y + inner.vy, inner.z)) {
                inner.vy = var1 ? Math.abs(inner.vy) * 0.45 : 0.0;
            } else {
                inner.y = inner.y + inner.vy;
            }

            inner.x = inner.x + inner.vx;
            inner.z = inner.z + inner.vz;
        }
    }

    private void spawnAlong(Vec3d vec, Vec3d vec2, boolean var3) {
        Vec3d vec3 = vec2.subtract(vec);
        double length = vec3.length();
        if (!(length < 0.04)) {
            double d1 = var3 ? 0.12 : 0.09;
            double height = (double)mc.player.getHeight();
            double nowSeconds = nowSeconds();

            for (double d4 = d1 - this.doubleValue34; d4 <= length; d4 += d1) {
                Vec3d vec4 = vec.lerp(vec2, d4 / length);
                double born = nowSeconds - 0.05 * (1.0 - d4 / length);
                double d6 = var3 ? 0.36 : 0.2;
                Vec3d vec5 = vec4.add(
                    (this.random13.nextDouble() - 0.5) * d6, height * (0.15 + this.random13.nextDouble() * 0.6), (this.random13.nextDouble() - 0.5) * d6
                );
                this.list46
                    .add(
                        var3
                            ? new Trails.Inner_hc(
                                vec5,
                                vec3.x * 0.3 + this.randomSpread(0.07),
                                0.04 + this.random13.nextDouble() * 0.09,
                                vec3.z * 0.3 + this.randomSpread(0.07),
                                born,
                                this.random13.nextFloat(),
                                0.6F + this.random13.nextFloat() * 0.8F
                            )
                            : new Trails.Inner_hc(
                                vec5,
                                this.randomSpread(0.014),
                                0.008 + this.random13.nextDouble() * 0.012,
                                this.randomSpread(0.014),
                                born,
                                this.random13.nextFloat(),
                                0.75F + this.random13.nextFloat() * 0.6F
                            )
                    );
            }

            this.doubleValue34 = (this.doubleValue34 + length) % d1;
            int i = var3 ? 260 : 260;
            if (this.list46.size() > i) {
                this.list46.subList(0, this.list46.size() - i).clear();
            }
        }
    }

    private static double nowSeconds() {
        return (double)System.nanoTime() / 1.0E9;
    }

    private static boolean isSolid(double x, double var2, double z) {
        BlockPos pos = BlockPos.ofFloored(x, var2, z);
        return mc.world.getBlockState(pos).isFullCube(mc.world, pos);
    }

    private void renderParticles(Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta, boolean var4, boolean var5) {
        double nowSeconds = nowSeconds();
        double lifetimeSeconds = this.lifetimeSeconds();
        int currentColor = this.currentColor();

        for (Trails.Inner_hc inner : this.list46) {
            float clamped = MathHelper.clamp((float)((nowSeconds - inner.born) / lifetimeSeconds), 0.0F, 1.0F);
            float deltaX = (float)(MathHelper.lerp((double)tickDelta, inner.prevX, inner.x) - cameraPos.x);
            float deltaY = (float)(MathHelper.lerp((double)tickDelta, inner.prevY, inner.y) - cameraPos.y);
            float deltaZ = (float)(MathHelper.lerp((double)tickDelta, inner.prevZ, inner.z) - cameraPos.z);
            if (var4) {
                float f4 = (1.0F - clamped)
                    * (1.0F - clamped)
                    * (0.8F + 0.2F * MathHelper.sin((double)((float)(nowSeconds % 1000.0) * 22.0F + inner.seed * 40.0F)));
                float f5 = 0.05F * this.size.getValue() * inner.scale * (1.0F - 0.5F * clamped);
                if (!var5) {
                    this.drawSprite(positionMatrix, deltaX, deltaY, deltaZ, f5 * 6.0F, 0.0F, ColorUtil.replAlpha(currentColor, LightPipeline.toByte(f4 * 0.4F)), RENDER_LAYER_34.apply(GHOST_BLOOM));
                } else {
                    int currentColor2 = ColorUtil.overCol(currentColor, -1, Math.max(0.0F, 0.9F - clamped * 1.8F));
                    this.lightPipeline.begin(2);
                    this.lightPipeline
                        .add(
                            deltaX - (float)inner.vx * 1.6F,
                            deltaY - (float)inner.vy * 1.6F,
                            deltaZ - (float)inner.vz * 1.6F,
                            f5 * 0.1F,
                            0.0F
                        );
                    this.lightPipeline.add(deltaX, deltaY, deltaZ, f5 * 0.45F, f4);
                    this.lightPipeline
                        .draw(this.consumers2.getBuffer(LightPipeline.FILL), positionMatrix, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, currentColor2, 1.0F);
                }
            } else {
                float f6 = LightPipeline.smoothstep(clamped / 0.12F);
                float f7 = 1.0F - LightPipeline.smoothstep((clamped - 0.2F) / 0.8F);
                float f8 = this.size.getValue() * inner.scale * (0.28F + 0.75F * MathHelper.sqrt(clamped));
                this.drawSprite(
                    positionMatrix,
                    deltaX,
                    deltaY,
                    deltaZ,
                    f8,
                    inner.seed * 6.28F + clamped * (inner.seed > 0.5F ? 1.4F : -1.4F),
                    ColorUtil.replAlpha(ColorUtil.overCol(currentColor, -1, 0.25F * (1.0F - clamped)), LightPipeline.toByte(f6 * f7 * 0.42F)),
                    RENDER_LAYER_33.apply(BK_BLOOM)
                );
            }
        }
    }

    private Unnamed_Scw.Data_hp updatePosition(float tickDelta) {
        double nowSeconds = nowSeconds();
        float deltaNowSeconds = (float)MathHelper.clamp(nowSeconds - this.nowSeconds, 0.0, 0.5);
        this.nowSeconds = nowSeconds;
        this.floatValue51 = this.floatValue51 + (mc.player.getHeight() / 1.8F - this.floatValue51) * (1.0F - (float)Math.exp((double)(-14.0F * deltaNowSeconds)));
        double x = MathHelper.lerp((double)tickDelta, mc.player.lastRenderX, mc.player.getX());
        double y = MathHelper.lerp((double)tickDelta, mc.player.lastRenderY, mc.player.getY());
        double z = MathHelper.lerp((double)tickDelta, mc.player.lastRenderZ, mc.player.getZ());
        double bodyYaw = Math.toRadians((double)MathHelper.lerpAngleDegrees(tickDelta, mc.player.lastBodyYaw, mc.player.bodyYaw));
        double d5 = (double)(0.16F * this.floatValue51);
        return new Unnamed_Scw.Data_hp(x + Math.sin(bodyYaw) * d5, y, z - Math.cos(bodyYaw) * d5, -Math.cos(bodyYaw), -Math.sin(bodyYaw), (double)(1.8F * this.floatValue51), nowSeconds);
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.trailColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private void clearTrails() {
        this.ghostParticles.clear();
        this.unnamedScw.clear();
        this.list46.clear();
        this.vec3d8 = null;
        this.doubleValue34 = 0.0;
        this.floatValue51 = 1.0F;
    }

    private double randomSpread(double var1) {
        return (this.random13.nextDouble() - 0.5) * var1;
    }

    private double lifetimeSeconds() {
        return (double)this.length.getValue().floatValue() / 1000.0;
    }

    private void renderLightLines(Matrix4f positionMatrix) {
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
                        this.pointFade(i) * this.unnamedScw.presence
                    );
            }

            this.lightPipeline.drawLight(this.consumers2, positionMatrix, this.currentColor(), 1.0F, false);
        }
    }

    private void renderHelix(Matrix4f positionMatrix) {
        int currentColor = this.currentColor();
        int currentColor2 = ColorUtil.overCol(currentColor, -1, 0.55F);
        double d0 = nowSeconds() * 2.4 % (Math.PI * 2);
        float f = 0.0176F * this.size.getValue();
        this.lightPipeline.begin(this.unnamedScw.count);
        this.lightPipeline2.begin(this.unnamedScw.count);
        VertexConsumer buffer = this.consumers2.getBuffer(LightPipeline.FILL);
        long minValue = Long.MIN_VALUE;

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
            float f5 = this.pointFade(l) * this.unnamedScw.presence;
            this.lightPipeline.add(this.unnamedScw.x[l] + this.unnamedScw.sideX[l] * f2, f4 + f3, this.unnamedScw.z[l] + this.unnamedScw.sideZ[l] * f2, f, f5);
            this.lightPipeline2.add(this.unnamedScw.x[l] - this.unnamedScw.sideX[l] * f2, f4 - f3, this.unnamedScw.z[l] - this.unnamedScw.sideZ[l] * f2, f, f5);
            long minValue2 = (long)Math.floor(this.unnamedScw.travelled[l] / 0.3);
            if (minValue2 != minValue && l > 0) {
                this.drawHelixRung(
                    buffer, positionMatrix, this.lightPipeline, this.lightPipeline2, l, f * 0.45F, ColorUtil.replAlpha(currentColor2, LightPipeline.toByte(f5 * 0.45F))
                );
            }

            minValue = minValue2;
        }

        this.lightPipeline.drawLight(this.consumers2, positionMatrix, currentColor, 0.9F, false);
        this.lightPipeline2.drawLight(this.consumers2, positionMatrix, currentColor2, 0.9F, false);
    }

    private void drawSprite(Matrix4f positionMatrix, float deltaX, float deltaY, float deltaZ, float var5, float var6, int var7, RenderLayer renderLayer) {
        float f = MathHelper.cos((double)var6) * var5 * 0.5F;
        float f1 = MathHelper.sin((double)var6) * var5 * 0.5F;
        float f2 = this.vector3f11.x * f + this.vector3f12.x * f1;
        float f3 = this.vector3f11.y * f + this.vector3f12.y * f1;
        float f4 = this.vector3f11.z * f + this.vector3f12.z * f1;
        float f5 = this.vector3f12.x * f - this.vector3f11.x * f1;
        float f6 = this.vector3f12.y * f - this.vector3f11.y * f1;
        float f7 = this.vector3f12.z * f - this.vector3f11.z * f1;
        VertexConsumer buffer = this.consumers2.getBuffer(renderLayer);
        buffer.vertex(positionMatrix, deltaX - f2 - f5, deltaY - f3 - f6, deltaZ - f4 - f7).texture(0.0F, 1.0F).color(var7);
        buffer.vertex(positionMatrix, deltaX + f2 - f5, deltaY + f3 - f6, deltaZ + f4 - f7).texture(1.0F, 1.0F).color(var7);
        buffer.vertex(positionMatrix, deltaX + f2 + f5, deltaY + f3 + f6, deltaZ + f4 + f7).texture(1.0F, 0.0F).color(var7);
        buffer.vertex(positionMatrix, deltaX - f2 + f5, deltaY - f3 + f6, deltaZ - f4 + f7).texture(0.0F, 0.0F).color(var7);
    }

    private float pointFade(int var1) {
        return LightPipeline.smoothstep(this.unnamedScw.life[var1]);
    }

    private void drawHelixRung(VertexConsumer buffer, Matrix4f positionMatrix, LightPipeline lightPipeline, LightPipeline lightPipeline2, int var5, float var6, int var7) {
        float f = this.vector3f11.x * var6;
        float f1 = this.vector3f11.y * var6;
        float f2 = this.vector3f11.z * var6;
        float f3 = this.vector3f12.x * var6;
        float f4 = this.vector3f12.y * var6;
        float f5 = this.vector3f12.z * var6;
        float f6 = lightPipeline2.x[var5] - lightPipeline.x[var5];
        float f7 = lightPipeline2.y[var5] - lightPipeline.y[var5];
        float f8 = lightPipeline2.z[var5] - lightPipeline.z[var5];
        boolean flag = Math.abs(f6 * this.vector3f12.x + f7 * this.vector3f12.y + f8 * this.vector3f12.z)
            > Math.abs(f6 * this.vector3f11.x + f7 * this.vector3f11.y + f8 * this.vector3f11.z);
        float f9 = flag ? f : f3;
        float f10 = flag ? f1 : f4;
        float f11 = flag ? f2 : f5;
        buffer.vertex(positionMatrix, lightPipeline.x[var5] - f9, lightPipeline.y[var5] - f10, lightPipeline.z[var5] - f11).color(var7);
        buffer.vertex(positionMatrix, lightPipeline.x[var5] + f9, lightPipeline.y[var5] + f10, lightPipeline.z[var5] + f11).color(var7);
        buffer.vertex(positionMatrix, lightPipeline2.x[var5] + f9, lightPipeline2.y[var5] + f10, lightPipeline2.z[var5] + f11).color(var7);
        buffer.vertex(positionMatrix, lightPipeline2.x[var5] - f9, lightPipeline2.y[var5] - f10, lightPipeline2.z[var5] - f11).color(var7);
    }

    private void drawLightningBranch(Matrix4f positionMatrix, int var2, int var3, float var4, int currentColor) {
        int i = this.lightPipeline.count - 1;
        float f = this.lightPipeline.x[i];
        float f1 = this.lightPipeline.y[i];
        float f2 = this.lightPipeline.z[i];
        this.lightPipeline2.begin(4);

        for (int j = 0; j < 4; j++) {
            float f3 = 0.16F * (float)j * this.size.getValue();
            this.lightPipeline2
                .add(
                    f + smoothNoise(var2, 10, var3, var4) * f3 + smoothNoise(var2, 20 + j, var3, var4) * 0.05F * (float)j,
                    f1 + smoothNoise(var2, 11, var3, var4) * f3 * 1.4F,
                    f2 + smoothNoise(var2, 12, var3, var4) * f3 + smoothNoise(var2, 30 + j, var3, var4) * 0.05F * (float)j,
                    this.lightPipeline.width[i] * (0.7F - 0.2F * (float)j),
                    this.lightPipeline.alpha[i] * (0.8F - 0.24F * (float)j)
                );
        }

        this.lightPipeline2.drawLight(this.consumers2, positionMatrix, currentColor, 0.8F, false);
    }

    private void renderLightning(Matrix4f positionMatrix) {
        int currentColor = this.currentColor();
        double d0 = nowSeconds() / 0.09;
        int j = (int)((long)d0 & 65535L);
        float f = LightPipeline.smoothstep((float)(d0 - Math.floor(d0)));

        for (int k = 0; k < 2; k++) {
            this.lightPipeline.begin(this.unnamedScw.count);
            long minValue = Long.MIN_VALUE;

            for (int i1 = 0; i1 < this.unnamedScw.count; i1++) {
                long minValue2 = (long)Math.floor(this.unnamedScw.travelled[i1] / 0.34);
                boolean flag = i1 == this.unnamedScw.count - 1;
                if (minValue2 != minValue || flag) {
                    minValue = minValue2;
                    float f1 = !flag && i1 != 0 ? 0.2F * this.size.getValue() * (k == 0 ? 1.0F : 1.7F) : 0.0F;
                    int k1 = (int)minValue2 * 31 + k * 7919;
                    this.lightPipeline
                        .add(
                            this.unnamedScw.x[i1] + smoothNoise(k1, 1, j, f) * f1,
                            this.unnamedScw.y[i1] + this.unnamedScw.height[i1] * 0.55F + smoothNoise(k1, 2, j, f) * f1 * 1.3F,
                            this.unnamedScw.z[i1] + smoothNoise(k1, 3, j, f) * f1,
                            0.022F * this.size.getValue() * (k == 0 ? 0.75F : 0.35F),
                            this.pointFade(i1) * this.unnamedScw.presence * (0.75F + 0.25F * smoothNoise(k1, 4, j, f))
                        );
                    if (k == 0 && !flag && smoothNoise(k1, 5, j, f) > 0.55F) {
                        this.drawLightningBranch(positionMatrix, k1, j, f, currentColor);
                    }
                }
            }

            this.lightPipeline.drawLight(this.consumers2, positionMatrix, currentColor, k == 0 ? 1.0F : 0.6F, false);
        }
    }

    private static float smoothNoise(int var0, int var1, int var2, float var3) {
        return MathHelper.lerp(var3, TargetEsp.lightningNoise(var0, var1, var2), TargetEsp.lightningNoise(var0, var1, var2 + 1));
    }

    private void renderRibbon(Matrix4f positionMatrix) {
        int currentColor = this.currentColor();
        float f = this.ribbonHeight.getValue() / 100.0F;
        float f1 = (1.0F - f) * 0.5F;
        float f2 = f1 + f;
        float f3 = this.ribbonOpacity.getValue() / 100.0F * this.unnamedScw.presence;
        VertexConsumer buffer = this.consumers2.getBuffer(LightPipeline.FILL);

        for (int j = 0; j < this.unnamedScw.count - 1; j++) {
            int k = ColorUtil.replAlpha(currentColor, LightPipeline.toByte(f3 * this.pointFade(j + 1)));
            int l = ColorUtil.replAlpha(currentColor, LightPipeline.toByte(f3 * this.pointFade(j)));
            float f4 = this.unnamedScw.y[j] + this.unnamedScw.height[j] * f1;
            float f5 = this.unnamedScw.y[j] + this.unnamedScw.height[j] * f2;
            float f6 = this.unnamedScw.y[j + 1] + this.unnamedScw.height[j + 1] * f1;
            float f7 = this.unnamedScw.y[j + 1] + this.unnamedScw.height[j + 1] * f2;
            buffer.vertex(positionMatrix, this.unnamedScw.x[j], f4, this.unnamedScw.z[j]).color(l);
            buffer.vertex(positionMatrix, this.unnamedScw.x[j], f5, this.unnamedScw.z[j]).color(l);
            buffer.vertex(positionMatrix, this.unnamedScw.x[j + 1], f7, this.unnamedScw.z[j + 1]).color(k);
            buffer.vertex(positionMatrix, this.unnamedScw.x[j + 1], f6, this.unnamedScw.z[j + 1]).color(k);
        }

        if (this.ribbonEdges.getValue()) {
            int currentColor2 = ColorUtil.overCol(currentColor, -1, 0.35F);

            for (float f8 : new float[]{f1, f2}) {
                this.lightPipeline.begin(this.unnamedScw.count);

                for (int j1 = 0; j1 < this.unnamedScw.count; j1++) {
                    this.lightPipeline
                        .add(
                            this.unnamedScw.x[j1],
                            this.unnamedScw.y[j1] + this.unnamedScw.height[j1] * f8,
                            this.unnamedScw.z[j1],
                            0.011F,
                            this.pointFade(j1) * this.unnamedScw.presence
                        );
                }

                this.lightPipeline
                    .draw(this.consumers2.getBuffer(LightPipeline.FILL), positionMatrix, LightPipeline.CORE_OFFSETS, LightPipeline.CORE_ALPHA, 1.0F, currentColor2, 1.0F);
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

        public Inner_hc(Vec3d vec, double vx, double vy, double vz, double born, float seed, float scale) {
            this.x = this.prevX = vec.x;
            this.y = this.prevY = vec.y;
            this.z = this.prevZ = vec.z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.born = born;
            this.seed = seed;
            this.scale = scale;
        }
    }
}
