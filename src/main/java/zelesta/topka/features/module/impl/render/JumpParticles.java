package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Jump Particles",
    desc = "Particles on jump",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class JumpParticles extends Module {
    public final ModeSetting texture = new ModeSetting(
        this, "Texture", "Star", "Glow", "Heart", "Dollar", "Snowflake", "Sparkle", "Circle", "Client", "Pumpkin", "Random"
    );
    public final ModeSetting physics = new ModeSetting(this, "Physics", "Bounce", "Fly");
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting color = new ColorSetting(this, "Particle color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting amount = new NumberSetting(this, "Amount", 20.0F, 1.0F, 30.0F, 1.0F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 3.0F, 1.0F, 10.0F, 0.5F);
    public final NumberSetting lifetime = new NumberSetting(this, "Lifetime", 3.0F, 0.5F, 5.0F, 0.25F);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.0F, 0.2F, 3.0F, 0.05F);
    private static final Identifier STAR_2 = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier GLOW_3 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier HEART_2 = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier DOLLAR_2 = Identifier.of("client", "textures/particles/dollar.png");
    private static final Identifier SNOWFLAKE_2 = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier SPARKLE_4 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final Identifier CIRCLE_2 = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier CLIENT = Identifier.of("client", "textures/particles/client.png");
    private static final Identifier PUMPKIN_2 = Identifier.of("client", "textures/particles/pumpkin.png");
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        STAR_2, GLOW_3, HEART_2, DOLLAR_2, SNOWFLAKE_2, SPARKLE_4, CIRCLE_2, CLIENT, PUMPKIN_2
    };
    private static final int INT_VALUE_133 = 500;
    private final List<JumpParticles.Inner_oc> list28 = new ArrayList<>();
    private final BufferAllocator bufferAllocator28 = new BufferAllocator(32768);
    private final Random random8 = new Random();
    private long lastTime37 = System.nanoTime();

    public static JumpParticles get() {
        return Modules.get(JumpParticles.class);
    }

    private void spawnParticles() {
        Vec3d vec = mc.player.getEntityPos().add(0.0, 0.08, 0.0);
        int amount = this.amount.getValue().intValue();

        while (this.list28.size() + amount > 500 && !this.list28.isEmpty()) {
            this.list28.remove(0);
        }

        long life = (long)(this.lifetime.getValue() * 1000.0F);
        float f = 0.22F * this.size.getValue();

        for (int k = 0; k < amount; k++) {
            double d0 = this.random8.nextDouble() * Math.PI * 2.0;
            double d1 = (0.018 + this.random8.nextDouble() * 0.035) * (double)this.speed.getValue().floatValue();
            Vec3d pos = vec.add(
                (this.random8.nextDouble() - 0.5) * 0.5, this.random8.nextDouble() * 0.18, (this.random8.nextDouble() - 0.5) * 0.5
            );
            this.list28
                .add(
                    new JumpParticles.Inner_oc(
                        pos,
                        Math.cos(d0) * d1,
                        0.035 + this.random8.nextDouble() * 0.055,
                        Math.sin(d0) * d1,
                        System.currentTimeMillis(),
                        life,
                        f * (0.8F + this.random8.nextFloat() * 0.4F),
                        vec.y,
                        this.particleTexture()
                    )
                );
        }
    }

    private Identifier particleTexture() {
        String texture = this.texture.getValue();

        return switch (texture) {
            case "Glow" -> GLOW_3;
            case "Heart" -> HEART_2;
            case "Dollar" -> DOLLAR_2;
            case "Snowflake" -> SNOWFLAKE_2;
            case "Sparkle" -> SPARKLE_4;
            case "Circle" -> CIRCLE_2;
            case "Client" -> CLIENT;
            case "Pumpkin" -> PUMPKIN_2;
            case "Random" -> IDENTIFIERS[this.random8.nextInt(IDENTIFIERS.length)];
            default -> STAR_2;
        };
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        if (mc.player != null && mc.world != null) {
            this.spawnParticles();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list28.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.nanoTime();
            float f = Math.min((float)(now - this.lastTime37) / 1.0E9F, 0.05F);
            this.lastTime37 = now;
            boolean flag = this.physics.is("Bounce");
            long now2 = System.currentTimeMillis();
            double d0 = Math.pow(0.985, (double)f * 60.0);
            double d1 = (double)f * 20.0;
            Iterator iterator = this.list28.iterator();

            while (iterator.hasNext()) {
                JumpParticles.Inner_oc inner = (JumpParticles.Inner_oc)iterator.next();
                if (now2 - inner.born >= inner.life) {
                    iterator.remove();
                } else {
                    if (flag) {
                        inner.vy -= 0.18 * (double)f;
                    } else {
                        inner.vx *= d0;
                        inner.vy *= d0;
                        inner.vz *= d0;
                    }

                    double d2 = inner.pos.x + inner.vx * d1;
                    double d3 = inner.pos.y + inner.vy * d1;
                    double d4 = inner.pos.z + inner.vz * d1;
                    if (flag && d3 < inner.floorY) {
                        inner.pos = new Vec3d(d2, inner.floorY, d4);
                        inner.vx *= 0.72;
                        inner.vy = Math.abs(inner.vy) * 0.55;
                        inner.vz *= 0.72;
                    } else {
                        inner.pos = new Vec3d(d2, d3, d4);
                    }
                }
            }

            if (!this.list28.isEmpty()) {
                int color = this.color.getValue();
                String colorMode = this.colorMode.getValue();

                int i1 = switch (colorMode) {
                    case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                    case "Custom" -> color;
                    default -> GlassTheme.getVisualColor();
                };
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator28);

                for (JumpParticles.Inner_oc inner : this.list28) {
                    float f1 = Math.min(1.0F, (float)(now2 - inner.born) / (float)inner.life);
                    float f2 = 1.0F - f1;
                    if (!(f2 <= 0.02F)) {
                        int color2 = i1 & 16777215 | (int)(f2 * 255.0F) << 24;
                        BillboardPipeline.draw(
                            consumers,
                            positionMatrix,
                            inner.texture,
                            mc.gameRenderer.getCamera(),
                            cameraPos,
                            inner.pos,
                            inner.size,
                            f1 * 180.0F,
                            color2
                        );
                    }
                }

                consumers.draw();
            }
        } else {
            this.list28.clear();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list28.clear();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.list28.clear();
        this.lastTime37 = System.nanoTime();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_oc {
        public Vec3d pos;
        public double vx;
        public double vy;
        public double vz;
        public final long born;
        public final long life;
        public final float size;
        public final double floorY;
        public final Identifier texture;

        public Inner_oc(Vec3d pos, double vx, double vy, double vz, long born, long life, float size, double floorY, Identifier texture) {
            this.pos = pos;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.born = born;
            this.life = life;
            this.size = size;
            this.floorY = floorY;
            this.texture = texture;
        }
    }
}
