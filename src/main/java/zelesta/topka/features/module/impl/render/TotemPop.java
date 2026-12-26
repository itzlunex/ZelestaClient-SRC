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
    public final ModeSetting texture = new ModeSetting(this, "Texture", "Star", "Glow", "Heart", "Snowflake", "Circle").setVisible(this::priv_zkd);
    public final NumberSetting amount = new NumberSetting(this, "Amount", 22.0F, 6.0F, 50.0F, 1.0F).setVisible(this::priv_zkd);
    public final NumberSetting particleSize = new NumberSetting(this, "Size", 0.2F, 0.05F, 0.6F, 0.01F).setVisible(this::priv_zkd);
    public final NumberSetting particleLife = new NumberSetting(this, "Lifetime", 1100.0F, 300.0F, 2500.0F, 50.0F).setVisible(this::priv_zkd);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false).setVisible(this::priv_zkd);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.55F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.priv_zkd() && this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 2.0F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.priv_zkd() && this.shaderGlow.getValue());
    public final ModeSetting style = new ModeSetting(this, "Style", "Ghost", "Angel").setVisible(this::priv_skd);
    public final NumberSetting rise = new NumberSetting(this, "Rise height", 2.0F, 0.5F, 4.0F, 0.1F).setVisible(this::priv_skd);
    public final NumberSetting duration = new NumberSetting(this, "Duration", 2.0F, 1.0F, 4.0F, 0.1F).setVisible(this::priv_skd);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/particles/circle.png");
    private static final float FLOAT_VALUE = 0.24F;
    private static final int INT_VALUE = 240;
    private final VisualParticles visualParticles = new VisualParticles();
    private final List<TotemPop.Inner_jp> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private final Random random = new Random();
    private long longValue = System.nanoTime();

    public static TotemPop get() {
        return Modules.get(TotemPop.class);
    }

    private int priv_xkd() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private boolean priv_skd() {
        return !this.effect.is("Particles");
    }

    private boolean priv_zkd() {
        return !this.effect.is("Ghost");
    }

    private Identifier priv_ekd() {
        String s = this.texture.getValue();

        return switch (s) {
            case "Glow" -> IDENTIFIER_2;
            case "Heart" -> IDENTIFIER_3;
            case "Snowflake" -> IDENTIFIER_4;
            case "Circle" -> IDENTIFIER_5;
            default -> IDENTIFIER;
        };
    }

    private void priv_ikd(Vec3d var1) {
        if (this.priv_zkd()) {
            int i = this.amount.getValue().intValue();

            while (this.list.size() + i > 240 && !this.list.isEmpty()) {
                this.list.remove(0);
            }

            long j = System.currentTimeMillis();

            for (int k = 0; k < i; k++) {
                this.list
                    .add(
                        new TotemPop.Inner_jp(
                            var1, (this.random.nextDouble() - 0.5) * 0.24F, this.random.nextDouble() * 0.24F, (this.random.nextDouble() - 0.5) * 0.24F, j
                        )
                    );
            }
        }
    }

    private void priv_ukd(float var1) {
        long i = System.currentTimeMillis();
        long j = this.particleLife.getValue().longValue();
        double d0 = Math.pow(0.96, (double)var1 * 60.0);
        double d1 = 0.0015 * (double)var1 * 60.0;
        double d2 = (double)var1 * 20.0;
        Iterator iterator = this.list.iterator();

        while (iterator.hasNext()) {
            TotemPop.Inner_jp totempop$inner_jp = (TotemPop.Inner_jp)iterator.next();
            if (i - totempop$inner_jp.born >= j) {
                iterator.remove();
            } else {
                totempop$inner_jp.vx *= d0;
                totempop$inner_jp.vy = totempop$inner_jp.vy * d0 - d1;
                totempop$inner_jp.vz *= d0;
                totempop$inner_jp.pos = totempop$inner_jp.pos.add(totempop$inner_jp.vx * d2, totempop$inner_jp.vy * d2, totempop$inner_jp.vz * d2);
            }
        }
    }

    private void priv_vkd(RenderEvent var1, int var2) {
        if (!this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            long j = this.particleLife.getValue().longValue();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            GlowScene glowscene = null;
            if (this.shaderGlow.getValue()) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            Identifier identifier = this.priv_ekd();

            for (TotemPop.Inner_jp totempop$inner_jp : this.list) {
                float f = (float)(i - totempop$inner_jp.born) / (float)j;
                float f1 = (1.0F - f) * 0.9F;
                if (!(f1 <= 0.02F)) {
                    float f2 = this.particleSize.getValue() * (0.65F + f * 0.5F);
                    int k = var2 & 16777215 | (int)(f1 * 255.0F) << 24;
                    BillboardPipeline.draw(immediate, matrix4f, identifier, mc.gameRenderer.getCamera(), vec3d, totempop$inner_jp.pos, f2, f * 180.0F, k);
                }
            }

            immediate.draw();
            if (glowscene != null) {
                glowscene.finishSolid(var2, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.1F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend()
            && mc.world != null
            && var1.getPacket() instanceof EntityStatusS2CPacket entitystatuss2cpacket
            && entitystatuss2cpacket.getStatus() == 35) {
            Entity entity = entitystatuss2cpacket.getEntity(mc.world);
            if (entity != null) {
                this.priv_ikd(entity.getBoundingBox().getCenter());
                this.spawnGhost(entity);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.visualParticles.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.nanoTime();
            float f = Math.min((float)(i - this.longValue) / 1.0E9F, 0.05F);
            this.longValue = i;
            int j = this.priv_xkd();
            boolean flag = this.priv_zkd();
            if (flag) {
                this.priv_ukd(f);
                this.priv_vkd(var1, j);
            } else {
                this.list.clear();
            }

            if (this.priv_skd()) {
                this.visualParticles.render(var1, this.style.is("Angel"), this.rise.getValue(), this.duration.getValue(), j);
            } else {
                this.visualParticles.clear();
            }
        } else {
            this.list.clear();
            this.visualParticles.clear();
        }
    }

    public void spawnGhost(Entity var1) {
        if (this.isEnabled() && this.priv_skd()) {
            this.visualParticles.spawn(var1);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
        this.visualParticles.clear();
        GlowScene.getInstance().invalidate();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.list.clear();
        this.visualParticles.clear();
        this.longValue = System.nanoTime();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jp {
        public Vec3d pos;
        public double vx;
        public double vy;
        public double vz;
        public final long born;

        public Inner_jp(Vec3d var1, double var2, double var4, double var6, long var8) {
            this.pos = var1;
            this.vx = var2;
            this.vy = var4;
            this.vz = var6;
            this.born = var8;
        }
    }
}
