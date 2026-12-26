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
    private static final long LONG_VALUE = 220L;
    private static final double DOUBLE_VALUE = 4.0;
    private final List<HitParticles.Data_kl> list = new ArrayList<>();
    private final List<HitParticles.Inner_nf> list2 = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "textures/particles/dollar.png");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "textures/particles/pumpkin.png");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "textures/particles/firefly_core.png");
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        IDENTIFIER, IDENTIFIER_2, IDENTIFIER_3, IDENTIFIER_4, IDENTIFIER_5, IDENTIFIER_6, IDENTIFIER_7
    };

    public static HitParticles get() {
        return Modules.get(HitParticles.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            float f = (float)this.lifetime.getValue().longValue();
            float f1 = 0.05F;
            this.list2.removeIf(var3 -> (float)(i - var3.spawnTime) > f);

            for (HitParticles.Inner_nf hitparticles$inner_nf : this.list2) {
                hitparticles$inner_nf.vel = hitparticles$inner_nf.vel.multiply(0.95);
                hitparticles$inner_nf.vel = hitparticles$inner_nf.vel.add(0.0, (double)(-this.gravity.getValue()) * 0.4, 0.0);
                hitparticles$inner_nf.prevPos = hitparticles$inner_nf.pos;
                hitparticles$inner_nf.pos = hitparticles$inner_nf.pos
                    .add(
                        hitparticles$inner_nf.vel.x * (double)f1,
                        hitparticles$inner_nf.vel.y * (double)f1,
                        hitparticles$inner_nf.vel.z * (double)f1
                    );
            }
        }
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && (!this.list2.isEmpty() || !this.list.isEmpty())) {
            long i = System.currentTimeMillis();
            float f = (float)this.lifetime.getValue().longValue();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrixstack = var1.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            GlowScene glowscene = null;
            if (this.shaderGlow.getValue()) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            this.list.removeIf(var2x -> i - var2x.born() > 220L);

            for (HitParticles.Data_kl hitparticles$data_kl : this.list) {
                float f1 = (float)(i - hitparticles$data_kl.born()) / 220.0F;
                float f2 = 1.0F - f1;
                int j = hitparticles$data_kl.color() & 16777215 | (int)(130.0F * f2 * f2) << 24;
                float f3 = this.size.getValue() * 0.04F;
                BillboardPipeline.draw(
                    immediate, matrix4f, IDENTIFIER_8, mc.gameRenderer.getCamera(), vec3d, hitparticles$data_kl.pos(), f3 * (0.8F + 1.4F * f1), 0.0F, j
                );
            }

            String s = this.renderMode.getValue();
            boolean flag = s.equals("Texture");
            boolean flag1 = s.equals("Streak");
            ArrayList arraylist = new ArrayList();
            Iterator iterator = this.list2.iterator();

            while (iterator.hasNext()) {
                HitParticles.Inner_nf hitparticles$inner_nf = (HitParticles.Inner_nf)iterator.next();
                float f4 = (float)(i - hitparticles$inner_nf.spawnTime) / f;
                if (f4 >= 1.0F) {
                    iterator.remove();
                } else {
                    arraylist.add(hitparticles$inner_nf);
                    float f5 = 1.0F - f4;
                    float f6 = f5 * f5 * (3.0F - 2.0F * f5);
                    float f7 = (this.scaleWithAlpha.getValue() ? hitparticles$inner_nf.size * (0.4F + 0.6F * f5) : hitparticles$inner_nf.size) * 0.07F;
                    Vec3d vec3d1 = hitparticles$inner_nf.prevPos.lerp(hitparticles$inner_nf.pos, (double)var1.getTickDelta());
                    float f8 = 0.88F
                        + 0.12F * MathHelper.sin((double)((float)(i - hitparticles$inner_nf.spawnTime) * 0.02F + (float)hitparticles$inner_nf.seed));
                    int k = hitparticles$inner_nf.color & 16777215;
                    float f9 = f4 * 160.0F + (float)(hitparticles$inner_nf.seed & 0xFF);
                    Identifier identifier = this.priv_kip(hitparticles$inner_nf);
                    if (flag) {
                        BillboardPipeline.draw(
                            immediate, matrix4f, identifier, mc.gameRenderer.getCamera(), vec3d, vec3d1, f7, f9, k | (int)(255.0F * f6) << 24, true
                        );
                    } else if (flag1) {
                        Vec3d vec3d2 = vec3d1.subtract(hitparticles$inner_nf.vel.multiply(0.14 + 0.1 * (double)f5));
                        BillboardPipeline.streak(immediate, matrix4f, IDENTIFIER_8, vec3d, vec3d2, vec3d1, f7 * 0.35F, k | (int)(190.0F * f6) << 24);
                        BillboardPipeline.draw(
                            immediate, matrix4f, identifier, mc.gameRenderer.getCamera(), vec3d, vec3d1, f7 * 0.85F, f9, k | (int)(255.0F * f6) << 24, true
                        );
                    } else {
                        BillboardPipeline.draw(
                            immediate,
                            matrix4f,
                            IDENTIFIER_8,
                            mc.gameRenderer.getCamera(),
                            vec3d,
                            vec3d1,
                            f7 * 1.35F * f8,
                            0.0F,
                            k | (int)(95.0F * f6) << 24,
                            true
                        );
                        BillboardPipeline.draw(
                            immediate, matrix4f, identifier, mc.gameRenderer.getCamera(), vec3d, vec3d1, f7 * f8, f9, k | (int)(255.0F * f6) << 24, true
                        );
                    }
                }
            }

            if (this.links.getValue() && arraylist.size() > 1) {
                float f10 = this.linkDistance.getValue();
                float f11 = f10 * f10;
                VertexConsumer vertexconsumer = immediate.getBuffer(EntityEsp.BOX_LINE_LAYER);
                Matrix4f matrix4f1 = matrixstack.peek().getPositionMatrix();

                for (int j1 = 0; j1 < arraylist.size(); j1++) {
                    HitParticles.Inner_nf hitparticles$inner_nf1 = (HitParticles.Inner_nf)arraylist.get(j1);
                    float f12 = 1.0F - (float)(i - hitparticles$inner_nf1.spawnTime) / f;

                    for (int k1 = j1 + 1; k1 < arraylist.size(); k1++) {
                        HitParticles.Inner_nf hitparticles$inner_nf2 = (HitParticles.Inner_nf)arraylist.get(k1);
                        float f13 = (float)hitparticles$inner_nf1.pos.squaredDistanceTo(hitparticles$inner_nf2.pos);
                        if (!(f13 > f11)) {
                            float f14 = 1.0F - (float)(i - hitparticles$inner_nf2.spawnTime) / f;
                            int l = (int)(160.0F * Math.min(f12, f14) * (1.0F - f13 / f11));
                            if (l > 2) {
                                int i1 = ColorUtil.replAlpha(this.priv_dip(), l);
                                EntityEsp.drawDashedLineSegment(
                                    vertexconsumer,
                                    matrix4f1,
                                    hitparticles$inner_nf1.pos.x - vec3d.x,
                                    hitparticles$inner_nf1.pos.y - vec3d.y,
                                    hitparticles$inner_nf1.pos.z - vec3d.z,
                                    hitparticles$inner_nf2.pos.x - vec3d.x,
                                    hitparticles$inner_nf2.pos.y - vec3d.y,
                                    hitparticles$inner_nf2.pos.z - vec3d.z,
                                    i1,
                                    i1,
                                    1000000.0,
                                    0.0
                                );
                            }
                        }
                    }
                }
            }

            immediate.draw();
            if (glowscene != null) {
                glowscene.finish(this.priv_dip(), this.glowRadius.getValue(), this.glowStrength.getValue(), 1.4F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null
            && mc.world != null
            && var1.getTarget() instanceof LivingEntity livingentity
            && (!this.onlyPlayers.getValue() || livingentity instanceof PlayerEntity)
            && (!this.onlyOnCrit.getValue() || !mc.player.isOnGround())) {
            Vec3d vec3d1 = livingentity.getEntityPos().add(0.0, (double)livingentity.getHeight() * 0.6, 0.0);
            if (mc.crosshairTarget instanceof EntityHitResult entityhitresult && entityhitresult.getEntity() == livingentity) {
                vec3d1 = entityhitresult.getPos();
            }

            int j = this.priv_qip(livingentity);
            this.list.add(new HitParticles.Data_kl(vec3d1, System.currentTimeMillis(), j));
            int k = this.count.getValue().intValue();

            for (int i = 0; i < k; i++) {
                double d0 = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2);
                double d1 = ThreadLocalRandom.current().nextDouble(-Math.PI / 4, Math.PI / 2);
                double d2 = (double)this.speed.getValue().floatValue() * 4.0 * ThreadLocalRandom.current().nextDouble(0.5, 1.2);
                String s = this.flightMode.getValue();

                Vec3d vec3d = switch (s) {
                    case "Outward" -> new Vec3d(Math.cos(d0) * d2, Math.sin(d1) * d2 * 0.5, Math.sin(d0) * d2);
                    case "Upward" -> new Vec3d(Math.cos(d0) * d2 * 0.3, d2, Math.sin(d0) * d2 * 0.3);
                    case "Spiral" -> new Vec3d(Math.cos(d0 + (double)i * 0.5) * d2, d2 * 0.8, Math.sin(d0 + (double)i * 0.5) * d2);
                    default -> new Vec3d(
                    ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * d2,
                    ThreadLocalRandom.current().nextDouble(-0.3, 1.0) * d2,
                    ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * d2
                );
                };
                Vec3d vec3d2 = vec3d1.add(
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3),
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3),
                    ThreadLocalRandom.current().nextDouble(-0.3, 0.3)
                );
                this.list2
                    .add(
                        new HitParticles.Inner_nf(
                            vec3d2,
                            vec3d,
                            j,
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
        this.list2.clear();
        this.list.clear();
        GlowScene.getInstance().invalidate();
    }

    private int priv_dip() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            case "Damage" -> ColorUtil.getColor(255, 80, 80);
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private Identifier priv_kip(HitParticles.Inner_nf var1) {
        if (var1.texture != null) {
            return var1.texture;
        } else {
            String s = this.particleType.getValue();

            return switch (s) {
                case "Heart" -> IDENTIFIER_2;
                case "Sparkle" -> IDENTIFIER_3;
                case "Snowflake" -> IDENTIFIER_4;
                case "Circle" -> IDENTIFIER_5;
                case "Dollar" -> IDENTIFIER_6;
                case "Pumpkin" -> IDENTIFIER_7;
                case "Random" -> IDENTIFIERS[Math.floorMod(var1.seed, IDENTIFIERS.length)];
                default -> IDENTIFIER;
            };
        }
    }

    private int priv_qip(LivingEntity var1) {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            case "Damage" -> var1.hurtTime > 0 ? ColorUtil.getColor(255, 80, 80) : ColorUtil.getClientColor1(1);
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

        public Inner_nf(Vec3d var1, Vec3d var2, int var3, float var4, int var5) {
            this.prevPos = var1;
            this.pos = var1;
            this.vel = var2;
            this.spawnTime = System.currentTimeMillis();
            this.color = var3;
            this.size = var4;
            this.seed = var5;
            this.texture = null;
        }
    }
}
