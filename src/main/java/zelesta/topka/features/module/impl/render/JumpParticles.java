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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/star.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/particles/heart.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/particles/dollar.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/particles/snowflake.png");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "textures/particles/client.png");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "textures/particles/pumpkin.png");
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        IDENTIFIER, IDENTIFIER_2, IDENTIFIER_3, IDENTIFIER_4, IDENTIFIER_5, IDENTIFIER_6, IDENTIFIER_7, IDENTIFIER_8, IDENTIFIER_9
    };
    private static final int INT_VALUE = 500;
    private final List<JumpParticles.Inner_oc> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private final Random random = new Random();
    private long longValue = System.nanoTime();

    public static JumpParticles get() {
        return Modules.get(JumpParticles.class);
    }

    private void priv_aait() {
        Vec3d vec3d = mc.player.getEntityPos().add(0.0, 0.08, 0.0);
        int i = this.amount.getValue().intValue();

        while (this.list.size() + i > 500 && !this.list.isEmpty()) {
            this.list.remove(0);
        }

        long j = (long)(this.lifetime.getValue() * 1000.0F);
        float f = 0.22F * this.size.getValue();

        for (int k = 0; k < i; k++) {
            double d0 = this.random.nextDouble() * Math.PI * 2.0;
            double d1 = (0.018 + this.random.nextDouble() * 0.035) * (double)this.speed.getValue().floatValue();
            Vec3d vec3d1 = vec3d.add(
                (this.random.nextDouble() - 0.5) * 0.5, this.random.nextDouble() * 0.18, (this.random.nextDouble() - 0.5) * 0.5
            );
            this.list
                .add(
                    new JumpParticles.Inner_oc(
                        vec3d1,
                        Math.cos(d0) * d1,
                        0.035 + this.random.nextDouble() * 0.055,
                        Math.sin(d0) * d1,
                        System.currentTimeMillis(),
                        j,
                        f * (0.8F + this.random.nextFloat() * 0.4F),
                        vec3d.y,
                        this.priv_yit()
                    )
                );
        }
    }

    private Identifier priv_yit() {
        String s = this.texture.getValue();

        return switch (s) {
            case "Glow" -> IDENTIFIER_2;
            case "Heart" -> IDENTIFIER_3;
            case "Dollar" -> IDENTIFIER_4;
            case "Snowflake" -> IDENTIFIER_5;
            case "Sparkle" -> IDENTIFIER_6;
            case "Circle" -> IDENTIFIER_7;
            case "Client" -> IDENTIFIER_8;
            case "Pumpkin" -> IDENTIFIER_9;
            case "Random" -> IDENTIFIERS[this.random.nextInt(IDENTIFIERS.length)];
            default -> IDENTIFIER;
        };
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_aait();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.nanoTime();
            float f = Math.min((float)(i - this.longValue) / 1.0E9F, 0.05F);
            this.longValue = i;
            boolean flag = this.physics.is("Bounce");
            long j = System.currentTimeMillis();
            double d0 = Math.pow(0.985, (double)f * 60.0);
            double d1 = (double)f * 20.0;
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                JumpParticles.Inner_oc jumpparticles$inner_oc = (JumpParticles.Inner_oc)iterator.next();
                if (j - jumpparticles$inner_oc.born >= jumpparticles$inner_oc.life) {
                    iterator.remove();
                } else {
                    if (flag) {
                        jumpparticles$inner_oc.vy -= 0.18 * (double)f;
                    } else {
                        jumpparticles$inner_oc.vx *= d0;
                        jumpparticles$inner_oc.vy *= d0;
                        jumpparticles$inner_oc.vz *= d0;
                    }

                    double d2 = jumpparticles$inner_oc.pos.x + jumpparticles$inner_oc.vx * d1;
                    double d3 = jumpparticles$inner_oc.pos.y + jumpparticles$inner_oc.vy * d1;
                    double d4 = jumpparticles$inner_oc.pos.z + jumpparticles$inner_oc.vz * d1;
                    if (flag && d3 < jumpparticles$inner_oc.floorY) {
                        jumpparticles$inner_oc.pos = new Vec3d(d2, jumpparticles$inner_oc.floorY, d4);
                        jumpparticles$inner_oc.vx *= 0.72;
                        jumpparticles$inner_oc.vy = Math.abs(jumpparticles$inner_oc.vy) * 0.55;
                        jumpparticles$inner_oc.vz *= 0.72;
                    } else {
                        jumpparticles$inner_oc.pos = new Vec3d(d2, d3, d4);
                    }
                }
            }

            if (!this.list.isEmpty()) {
                int l = this.color.getValue();
                String s = this.colorMode.getValue();

                int i1 = switch (s) {
                    case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                    case "Custom" -> l;
                    default -> GlassTheme.getVisualColor();
                };
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);

                for (JumpParticles.Inner_oc jumpparticles$inner_oc1 : this.list) {
                    float f1 = Math.min(1.0F, (float)(j - jumpparticles$inner_oc1.born) / (float)jumpparticles$inner_oc1.life);
                    float f2 = 1.0F - f1;
                    if (!(f2 <= 0.02F)) {
                        int k = i1 & 16777215 | (int)(f2 * 255.0F) << 24;
                        BillboardPipeline.draw(
                            immediate,
                            matrix4f,
                            jumpparticles$inner_oc1.texture,
                            mc.gameRenderer.getCamera(),
                            vec3d,
                            jumpparticles$inner_oc1.pos,
                            jumpparticles$inner_oc1.size,
                            f1 * 180.0F,
                            k
                        );
                    }
                }

                immediate.draw();
            }
        } else {
            this.list.clear();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.list.clear();
        this.longValue = System.nanoTime();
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

        public Inner_oc(Vec3d var1, double var2, double var4, double var6, long var8, long var10, float var12, double var13, Identifier var15) {
            this.pos = var1;
            this.vx = var2;
            this.vy = var4;
            this.vz = var6;
            this.born = var8;
            this.life = var10;
            this.size = var12;
            this.floorY = var13;
            this.texture = var15;
        }
    }
}
