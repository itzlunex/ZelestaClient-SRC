package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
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
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "Totem Pop",
    desc = "Totem pop effects",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class TotemPop extends Module {
    public final ModeSetting effect = new ModeSetting(this, "Effect", "Both", "Particles", "Ghost");
    public final ModeSetting texture = new ModeSetting(this, "Texture", "Star", "Glow", "Heart", "Snowflake", "Circle").setVisible(this::showsParticles);
    public final NumberSetting amount = new NumberSetting(this, "Amount", 22.0F, 6.0F, 50.0F, 1.0F).setVisible(this::showsParticles);
    public final NumberSetting particleSize = new NumberSetting(this, "Size", 0.2F, 0.05F, 0.6F, 0.01F).setVisible(this::showsParticles);
    public final NumberSetting particleLife = new NumberSetting(this, "Lifetime", 1100.0F, 300.0F, 2500.0F, 50.0F).setVisible(this::showsParticles);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false).setVisible(this::showsParticles);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.55F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.showsParticles() && this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 2.0F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.showsParticles() && this.shaderGlow.getValue());
    public final ModeSetting style = new ModeSetting(this, "Style", "Ghost", "Angel").setVisible(this::showsGhost);
    public final NumberSetting rise = new NumberSetting(this, "Rise height", 2.0F, 0.5F, 4.0F, 0.1F).setVisible(this::showsGhost);
    public final NumberSetting duration = new NumberSetting(this, "Duration", 2.0F, 1.0F, 4.0F, 0.1F).setVisible(this::showsGhost);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    private static final Identifier STAR_3 = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier GLOW_7 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier HEART_3 = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier SNOWFLAKE_3 = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier CIRCLE_3 = Identifier.of("client", "textures/particles/circle.png");
    private static final float FLOAT_VALUE_138 = 0.24F;
    private static final int INT_VALUE_181 = 240;
    private final VisualParticles visualParticles = new VisualParticles();
    private final List<TotemPop.Inner_jp> list44 = new ArrayList<>();
    private final BufferAllocator bufferAllocator44 = new BufferAllocator(16384);
    private final Random random12 = new Random();
    private long lastTime57 = System.nanoTime();

    public static TotemPop get() {
        return Modules.get(TotemPop.class);
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private boolean showsGhost() {
        return !this.effect.is("Particles");
    }

    private boolean showsParticles() {
        return !this.effect.is("Ghost");
    }

    private Identifier particleTexture() {
        String texture = this.texture.getValue();

        return switch (texture) {
            case "Glow" -> GLOW_7;
            case "Heart" -> HEART_3;
            case "Snowflake" -> SNOWFLAKE_3;
            case "Circle" -> CIRCLE_3;
            default -> STAR_3;
        };
    }

    private void spawnParticles(Vec3d pos) {
        if (this.showsParticles()) {
            int amount = this.amount.getValue().intValue();

            while (this.list44.size() + amount > 240 && !this.list44.isEmpty()) {
                this.list44.remove(0);
            }

            long now = System.currentTimeMillis();

            for (int k = 0; k < amount; k++) {
                this.list44
                    .add(
                        new TotemPop.Inner_jp(
                            pos, (this.random12.nextDouble() - 0.5) * 0.24F, this.random12.nextDouble() * 0.24F, (this.random12.nextDouble() - 0.5) * 0.24F, now
                        )
                    );
            }
        }
    }

    private void updateParticles(float var1) {
        long now = System.currentTimeMillis();
        long particleLife = this.particleLife.getValue().longValue();
        double d0 = Math.pow(0.96, (double)var1 * 60.0);
        double d1 = 0.0015 * (double)var1 * 60.0;
        double d2 = (double)var1 * 20.0;
        Iterator iterator = this.list44.iterator();

        while (iterator.hasNext()) {
            TotemPop.Inner_jp inner = (TotemPop.Inner_jp)iterator.next();
            if (now - inner.born >= particleLife) {
                iterator.remove();
            } else {
                inner.vx *= d0;
                inner.vy = inner.vy * d0 - d1;
                inner.vz *= d0;
                inner.pos = inner.pos.add(inner.vx * d2, inner.vy * d2, inner.vz * d2);
            }
        }
    }

    private void renderParticles(RenderEvent renderEvent, int color) {
        if (!this.list44.isEmpty()) {
            long now = System.currentTimeMillis();
            long particleLife = this.particleLife.getValue().longValue();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator44);
            GlowScene glowScene = null;
            if (this.shaderGlow.getValue()) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            Identifier particleTexture = this.particleTexture();

            for (TotemPop.Inner_jp inner : this.list44) {
                float f = (float)(now - inner.born) / (float)particleLife;
                float f1 = (1.0F - f) * 0.9F;
                if (!(f1 <= 0.02F)) {
                    float size = this.particleSize.getValue() * (0.65F + f * 0.5F);
                    int color2 = color & 16777215 | (int)(f1 * 255.0F) << 24;
                    BillboardPipeline.draw(consumers, positionMatrix, particleTexture, mc.gameRenderer.getCamera(), cameraPos, inner.pos, size, f * 180.0F, color2);
                }
            }

            consumers.draw();
            if (glowScene != null) {
                glowScene.finishSolid(color, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.1F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()
            && mc.world != null
            && packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket
            && entityStatusS2CPacket.getStatus() == 35) {
            Entity entity = entityStatusS2CPacket.getEntity(mc.world);
            if (entity != null) {
                this.spawnParticles(entity.getBoundingBox().getCenter());
                this.spawnGhost(entity);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list44.clear();
        this.visualParticles.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.nanoTime();
            float f = Math.min((float)(now - this.lastTime57) / 1.0E9F, 0.05F);
            this.lastTime57 = now;
            int currentColor = this.currentColor();
            boolean showsParticles = this.showsParticles();
            if (showsParticles) {
                this.updateParticles(f);
                this.renderParticles(renderEvent, currentColor);
            } else {
                this.list44.clear();
            }

            if (this.showsGhost()) {
                this.visualParticles.render(renderEvent, this.style.is("Angel"), this.rise.getValue(), this.duration.getValue(), currentColor);
            } else {
                this.visualParticles.clear();
            }
        } else {
            this.list44.clear();
            this.visualParticles.clear();
        }
    }

    public void spawnGhost(Entity fakePlayer) {
        if (this.isEnabled() && this.showsGhost()) {
            this.visualParticles.spawn(fakePlayer);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list44.clear();
        this.visualParticles.clear();
        GlowScene.getInstance().invalidate();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.list44.clear();
        this.visualParticles.clear();
        this.lastTime57 = System.nanoTime();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jp {
        public Vec3d pos;
        public double vx;
        public double vy;
        public double vz;
        public final long born;

        public Inner_jp(Vec3d pos, double vx, double vy, double vz, long born) {
            this.pos = pos;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.born = born;
        }
    }
}
