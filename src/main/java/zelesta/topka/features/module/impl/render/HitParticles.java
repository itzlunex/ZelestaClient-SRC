package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "Hit Particles",
    category = Category.RENDER,
    desc = "Particles on hit"
)
@Environment(EnvType.CLIENT)
public class HitParticles extends Module {
    public final ModeSetting particleType = new ModeSetting(this, "Type", "Star", "Heart", "Sparkle", "Snowflake", "Circle", "Dollar", "Pumpkin", "Random");
    public final ModeSetting renderMode = new ModeSetting(this, "Render", "Texture", "Glow", "Streak").alias("Outline", "Glow");
    public final BooleanSetting links = new BooleanSetting(this, "Links", false);
    public final NumberSetting linkDistance = new NumberSetting(this, "Link distance", 1.5F, 0.5F, 4.0F, 0.1F).setVisible(() -> this.links.getValue());
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom", "Damage");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -16711681).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting count = new NumberSetting(this, "Count", 12.0F, 1.0F, 50.0F, 1.0F);
    public final NumberSetting size = new NumberSetting(this, "Size", 8.0F, 3.0F, 20.0F, 0.5F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 0.5F, 0.1F, 2.0F, 0.05F);
    public final NumberSetting lifetime = new NumberSetting(this, "Lifetime", 800.0F, 200.0F, 2000.0F, 50.0F);
    public final NumberSetting gravity = new NumberSetting(this, "Gravity", 0.2F, -0.5F, 1.0F, 0.05F);
    public final ModeSetting flightMode = new ModeSetting(this, "Flight", "Random", "Outward", "Upward", "Spiral");
    public final BooleanSetting scaleWithAlpha = new BooleanSetting(this, "Scale with alpha", true);
    public final BooleanSetting onlyPlayers = new BooleanSetting(this, "Only players", false);
    public final BooleanSetting onlyOnCrit = new BooleanSetting(this, "Only on crit", false);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.4F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.6F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    private static final long LONG_VALUE_35 = 220L;
    private static final double DOUBLE_VALUE_111 = 4.0;
    private final List<HitParticles.Data_kl> list24 = new ArrayList<>();
    private final List<HitParticles.Inner_nf> list25 = new ArrayList<>();
    private final BufferAllocator bufferAllocator25 = new BufferAllocator(32768);
    private static final Identifier STAR = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier HEART = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier SPARKLE_3 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final Identifier SNOWFLAKE = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier CIRCLE = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier DOLLAR = Identifier.of("client", "textures/particles/dollar.png");
    private static final Identifier PUMPKIN = Identifier.of("client", "textures/particles/pumpkin.png");
    private static final Identifier GLOW_2 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier FIREFLY_CORE = Identifier.of("client", "textures/particles/firefly_core.png");
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        STAR, HEART, SPARKLE_3, SNOWFLAKE, CIRCLE, DOLLAR, PUMPKIN
    };

    public static HitParticles get() {
        return Modules.get(HitParticles.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            float lifetime = (float)this.lifetime.getValue().longValue();
            float f1 = 0.05F;
            this.list25.removeIf(inner -> (float)(now - inner.spawnTime) > lifetime);

            for (HitParticles.Inner_nf inner : this.list25) {
                inner.vel = inner.vel.multiply(0.95);
                inner.vel = inner.vel.add(0.0, (double)(-this.gravity.getValue()) * 0.4, 0.0);
                inner.prevPos = inner.pos;
                inner.pos = inner.pos
                    .add(
                        inner.vel.x * (double)f1,
                        inner.vel.y * (double)f1,
                        inner.vel.z * (double)f1
                    );
            }
        }
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && (!this.list25.isEmpty() || !this.list24.isEmpty())) {
            long now = System.currentTimeMillis();
            float lifetime = (float)this.lifetime.getValue().longValue();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f matrix = matrixStack.peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator25);
            GlowScene glowScene = null;
            if (this.shaderGlow.getValue()) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            this.list24.removeIf(data -> now - data.born() > 220L);

            for (HitParticles.Data_kl data : this.list24) {
                float f1 = (float)(now - data.born()) / 220.0F;
                float f2 = 1.0F - f1;
                int color = data.color() & 16777215 | (int)(130.0F * f2 * f2) << 24;
                float f3 = this.size.getValue() * 0.04F;
                BillboardPipeline.draw(
                    consumers, matrix, GLOW_2, mc.gameRenderer.getCamera(), cameraPos, data.pos(), f3 * (0.8F + 1.4F * f1), 0.0F, color
                );
            }

            String renderMode = this.renderMode.getValue();
            boolean flag = renderMode.equals("Texture");
            boolean flag1 = renderMode.equals("Streak");
            ArrayList list = new ArrayList();
            Iterator iterator = this.list25.iterator();

            while (iterator.hasNext()) {
                HitParticles.Inner_nf inner = (HitParticles.Inner_nf)iterator.next();
                float f4 = (float)(now - inner.spawnTime) / lifetime;
                if (f4 >= 1.0F) {
                    iterator.remove();
                } else {
                    list.add(inner);
                    float f5 = 1.0F - f4;
                    float f6 = f5 * f5 * (3.0F - 2.0F * f5);
                    float size = (this.scaleWithAlpha.getValue() ? inner.size * (0.4F + 0.6F * f5) : inner.size) * 0.07F;
                    Vec3d pos = inner.prevPos.lerp(inner.pos, (double)renderEvent.getTickDelta());
                    float f8 = 0.88F
                        + 0.12F * MathHelper.sin((double)((float)(now - inner.spawnTime) * 0.02F + (float)inner.seed));
                    int k = inner.color & 16777215;
                    float angleDegrees = f4 * 160.0F + (float)(inner.seed & 0xFF);
                    Identifier texture = this.particleTexture(inner);
                    if (flag) {
                        BillboardPipeline.draw(
                            consumers, matrix, texture, mc.gameRenderer.getCamera(), cameraPos, pos, size, angleDegrees, k | (int)(255.0F * f6) << 24, true
                        );
                    } else if (flag1) {
                        Vec3d pos2 = pos.subtract(inner.vel.multiply(0.14 + 0.1 * (double)f5));
                        BillboardPipeline.streak(consumers, matrix, GLOW_2, cameraPos, pos2, pos, size * 0.35F, k | (int)(190.0F * f6) << 24);
                        BillboardPipeline.draw(
                            consumers, matrix, texture, mc.gameRenderer.getCamera(), cameraPos, pos, size * 0.85F, angleDegrees, k | (int)(255.0F * f6) << 24, true
                        );
                    } else {
                        BillboardPipeline.draw(
                            consumers,
                            matrix,
                            GLOW_2,
                            mc.gameRenderer.getCamera(),
                            cameraPos,
                            pos,
                            size * 1.35F * f8,
                            0.0F,
                            k | (int)(95.0F * f6) << 24,
                            true
                        );
                        BillboardPipeline.draw(
                            consumers, matrix, texture, mc.gameRenderer.getCamera(), cameraPos, pos, size * f8, angleDegrees, k | (int)(255.0F * f6) << 24, true
                        );
                    }
                }
            }

            if (this.links.getValue() && list.size() > 1) {
                float linkDistance = this.linkDistance.getValue();
                float f11 = linkDistance * linkDistance;
                VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_LINE_LAYER);
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

                for (int j1 = 0; j1 < list.size(); j1++) {
                    HitParticles.Inner_nf inner = (HitParticles.Inner_nf)list.get(j1);
                    float f12 = 1.0F - (float)(now - inner.spawnTime) / lifetime;

                    for (int k1 = j1 + 1; k1 < list.size(); k1++) {
                        HitParticles.Inner_nf inner2 = (HitParticles.Inner_nf)list.get(k1);
                        float squaredDistance = (float)inner.pos.squaredDistanceTo(inner2.pos);
                        if (!(squaredDistance > f11)) {
                            float f14 = 1.0F - (float)(now - inner2.spawnTime) / lifetime;
                            int alpha = (int)(160.0F * Math.min(f12, f14) * (1.0F - squaredDistance / f11));
                            if (alpha > 2) {
                                int startColor = ColorUtil.replAlpha(this.currentColor(), alpha);
                                EntityEsp.drawDashedLineSegment(
                                    buffer,
                                    positionMatrix,
                                    inner.pos.x - cameraPos.x,
                                    inner.pos.y - cameraPos.y,
                                    inner.pos.z - cameraPos.z,
                                    inner2.pos.x - cameraPos.x,
                                    inner2.pos.y - cameraPos.y,
                                    inner2.pos.z - cameraPos.z,
                                    startColor,
                                    startColor,
                                    1000000.0,
                                    0.0
                                );
                            }
                        }
                    }
                }
            }

            consumers.draw();
            if (glowScene != null) {
                glowScene.finish(this.currentColor(), this.glowRadius.getValue(), this.glowStrength.getValue(), 1.4F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null
            && mc.world != null
            && attackEvent.getTarget() instanceof LivingEntity living
            && (!this.onlyPlayers.getValue() || living instanceof PlayerEntity)
            && (!this.onlyOnCrit.getValue() || !mc.player.isOnGround())) {
            Vec3d pos = living.getEntityPos().add(0.0, (double)living.getHeight() * 0.6, 0.0);
            if (mc.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() == living) {
                pos = entityHit.getPos();
            }

            int color = this.colorFor(living);
            this.list24.add(new HitParticles.Data_kl(pos, System.currentTimeMillis(), color));
            int count = this.count.getValue().intValue();

            for (int i = 0; i < count; i++) {
                double d0 = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2);
                double d1 = ThreadLocalRandom.current().nextDouble(-Math.PI / 4, Math.PI / 2);
                double d2 = (double)this.speed.getValue().floatValue() * 4.0 * ThreadLocalRandom.current().nextDouble(0.5, 1.2);
                String flightMode = this.flightMode.getValue();

                Vec3d vel = switch (flightMode) {
                    case "Outward" -> new Vec3d(Math.cos(d0) * d2, Math.sin(d1) * d2 * 0.5, Math.sin(d0) * d2);
                    case "Upward" -> new Vec3d(Math.cos(d0) * d2 * 0.3, d2, Math.sin(d0) * d2 * 0.3);
                    case "Spiral" -> new Vec3d(Math.cos(d0 + (double)i * 0.5) * d2, d2 * 0.8, Math.sin(d0 + (double)i * 0.5) * d2);
                    default -> new Vec3d(
                    ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * d2,
                    ThreadLocalRandom.current().nextDouble(-0.3, 1.0) * d2,
                    ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * d2
                );
                };
                Vec3d prevPos = pos.add(
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3),
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3),
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3)
                );
                this.list25
                    .add(
                        new HitParticles.Inner_nf(
                            prevPos,
                            vel,
                            color,
                            this.size.getValue() * (0.7F + ThreadLocalRandom.current().nextFloat() * 0.6F),
                            ThreadLocalRandom.current().nextInt()
                        )
                    );
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list25.clear();
        this.list24.clear();
        GlowScene.getInstance().invalidate();
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            case "Damage" -> ColorUtil.getColor(255, 80, 80);
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private Identifier particleTexture(HitParticles.Inner_nf inner) {
        if (inner.texture != null) {
            return inner.texture;
        } else {
            String particleType = this.particleType.getValue();

            return switch (particleType) {
                case "Heart" -> HEART;
                case "Sparkle" -> SPARKLE_3;
                case "Snowflake" -> SNOWFLAKE;
                case "Circle" -> CIRCLE;
                case "Dollar" -> DOLLAR;
                case "Pumpkin" -> PUMPKIN;
                case "Random" -> IDENTIFIERS[Math.floorMod(inner.seed, IDENTIFIERS.length)];
                default -> STAR;
            };
        }
    }

    private int colorFor(LivingEntity living) {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            case "Damage" -> living.hurtTime > 0 ? ColorUtil.getColor(255, 80, 80) : ColorUtil.getClientColor1(1);
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Environment(EnvType.CLIENT)
    private static record Data_kl(Vec3d pos, long born, int color) {
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_nf {
        public Vec3d prevPos;
        public Vec3d pos;
        public Vec3d vel;
        public final long spawnTime;
        public final int color;
        public final float size;
        public final int seed;
        public final Identifier texture;

        public Inner_nf(Vec3d prevPos, Vec3d vel, int color, float size, int seed) {
            this.prevPos = prevPos;
            this.pos = prevPos;
            this.vel = vel;
            this.spawnTime = System.currentTimeMillis();
            this.color = color;
            this.size = size;
            this.seed = seed;
            this.texture = null;
        }
    }
}
