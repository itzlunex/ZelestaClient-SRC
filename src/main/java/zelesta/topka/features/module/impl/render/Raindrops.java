package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.world.Heightmap.Type;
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
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.JumpWavesRenderer;

@ModuleInfo(
    name = "Raindrops",
    desc = "Volumetric rain FX",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Raindrops extends Module {
    public final NumberSetting maxDrops = new NumberSetting(this, "Max drops", 100.0F, 10.0F, 500.0F, 5.0F);
    public final NumberSetting spawnRate = new NumberSetting(this, "Spawn rate", 10.0F, 1.0F, 60.0F, 1.0F);
    public final NumberSetting range = new NumberSetting(this, "Range", 48.0F, 8.0F, 160.0F, 1.0F);
    public final ModeSetting preset = new ModeSetting(this, "Preset", "Rain", "Drizzle", "Rain", "Downpour", "Storm");
    public final NumberSetting altitude = new NumberSetting(this, "Altitude", 24.0F, 6.0F, 60.0F, 1.0F);
    public final NumberSetting dropSize = new NumberSetting(this, "Drop size", 1.0F, 0.3F, 2.5F, 0.1F);
    public final NumberSetting fallSpeed = new NumberSetting(this, "Fall speed", 1.0F, 0.3F, 2.5F, 0.1F);
    public final NumberSetting wind = new NumberSetting(this, "Wind", 1.0F, 0.0F, 3.0F, 0.1F);
    public final NumberSetting opacity = new NumberSetting(this, "Opacity", 1.0F, 0.1F, 2.0F, 0.05F);
    public final BooleanSetting splashes = new BooleanSetting(this, "Splashes", true);
    public final BooleanSetting splashDroplets = new BooleanSetting(this, "Splash droplets", true).setVisible(this.splashes::getValue);
    public final BooleanSetting glassSplash = new BooleanSetting(this, "Glass splash", true).setVisible(this.splashes::getValue);
    public final BooleanSetting groundMist = new BooleanSetting(this, "Ground mist", true);
    public final BooleanSetting lightning = new BooleanSetting(this, "Lightning", false);
    public final BooleanSetting skyCheck = new BooleanSetting(this, "Sky check", true);
    public final BooleanSetting rainOnly = new BooleanSetting(this, "Rain only", false);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Realistic", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -8406785).setVisible(() -> this.colorMode.is("Custom"));
    private static final Identifier TEXTURE_2 = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier GLOW_5 = Identifier.of("client", "textures/particles/glow.png");
    private static final int INT_VALUE_159 = -5719864;
    private static final long LONG_VALUE_45 = 380L;
    private static final float FLOAT_VALUE_117 = 0.3F;
    private static final float FLOAT_VALUE_118 = 0.7F;
    private static final long LONG_VALUE_46 = 320L;
    private static final int INT_VALUE_160 = 5;
    private static final int INT_VALUE_161 = 600;
    private final List<Raindrops.Inner_hn> list37 = new ArrayList<>();
    private final List<Raindrops.Inner_iw> list38 = new ArrayList<>();
    private final List<Raindrops.Inner_jn> list39 = new ArrayList<>();
    private final List<Raindrops.Inner_ho> list40 = new ArrayList<>();
    private final List<Raindrops.Inner_ko> list41 = new ArrayList<>();
    private final BufferAllocator bufferAllocator39 = new BufferAllocator(65536);
    private long lastTime45;
    private long lastTime46;
    private float floatValue35;
    private float floatValue36;
    private float floatValue37 = 9.0F;

    public static Raindrops get() {
        return Modules.get(Raindrops.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearAll();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            float clamped = MathHelper.clamp((float)(now - this.lastTime46) / 1000.0F, 0.0F, 0.1F);
            this.lastTime46 = now;
            this.floatValue35 += clamped;
            boolean flag = mc.world.getRainGradient(renderEvent.getTickDelta()) > 0.01F;
            if (!this.rainOnly.getValue() || flag) {
                this.spawnDrops(now);
            } else if (!this.list37.isEmpty() || !this.list39.isEmpty() || !this.list40.isEmpty()) {
                this.list37.clear();
                this.list39.clear();
                this.list40.clear();
            }

            this.tickLightning(now, clamped);
            this.tickMist(now, clamped);
            float f1 = this.opacity.getValue() * MathHelper.clamp(1.0F + this.floatValue36 * 0.95F, 0.0F, 1.75F);
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator39);
            Matrix4f matrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            this.renderMist(consumers, matrix, cameraPos, now);
            this.renderDrops(consumers, matrix, cameraPos, now, clamped, this.floatValue35, f1);
            this.renderSplashes(consumers, matrix, cameraPos, now, clamped);
            this.renderFlashes(consumers, matrix, cameraPos, now);
            consumers.draw();
            this.renderGlassSplashes(renderEvent, cameraPos, now);
        } else {
            this.clearAll();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearAll();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastTime46 = System.currentTimeMillis();
        this.lastTime45 = this.lastTime46;
    }

    private void clearAll() {
        this.list37.clear();
        this.list38.clear();
        this.list39.clear();
        this.list40.clear();
        this.list41.clear();
        this.floatValue36 = 0.0F;
    }

    private float fallSpeedFactor() {
        String preset = this.preset.getValue();

        return switch (preset) {
            case "Drizzle" -> 0.55F;
            case "Downpour" -> 1.25F;
            case "Storm" -> 1.5F;
            default -> 1.0F;
        };
    }

    private void spawnDrops(long lastTime) {
        float f = this.spawnRate.getValue() * this.rateFactor();
        float f1 = 1000.0F / Math.max(1.0F, f);
        float altitude = this.altitude.getValue();

        while ((float)(lastTime - this.lastTime45) >= f1 && this.list37.size() < this.maxDrops.getValue().intValue()) {
            double d0 = mc.player.getX() + (Math.random() - 0.5) * 2.0 * (double)this.range.getValue().floatValue();
            double d1 = mc.player.getZ() + (Math.random() - 0.5) * 2.0 * (double)this.range.getValue().floatValue();
            double d2 = mc.player.getY() + (double)altitude * (0.75 + Math.random() * 0.25);
            this.lastTime45 += (long)f1;
            if (!this.skyCheck.getValue() || mc.world.isSkyVisible(BlockPos.ofFloored(d0, d2, d1))) {
                float size = (0.08F + (float)Math.random() * 0.1F) * this.dropSize.getValue();
                float mass = (0.6F + (float)Math.random() * 0.8F) * this.fallSpeedFactor();
                float vy = (30.0F + size * 200.0F) * this.fallSpeed.getValue() * mass;
                this.list37
                    .add(
                        new Raindrops.Inner_hn(
                            new Vec3d(d0, d2, d1),
                            vy,
                            size,
                            mass,
                            (float)Math.random() * 62.8F,
                            0.6F + (float)Math.random() * 0.4F,
                            this.rainColor(this.list37.size() * 24)
                        )
                    );
            }
        }

        if (lastTime - this.lastTime45 > 5000L) {
            this.lastTime45 = lastTime;
        }
    }

    private void tickLightning(long now, float var3) {
        if (this.lightning.getValue()) {
            this.floatValue36 = Math.max(0.0F, this.floatValue36 - var3 * 3.4F);
            this.floatValue37 -= var3;
            if (this.floatValue37 <= 0.0F) {
                this.floatValue36 = 0.65F + (float)Math.random() * 0.6F;
                this.floatValue37 = 6.0F + (float)Math.random() * 10.0F;
                this.list41
                    .add(
                        new Raindrops.Inner_ko(
                            new Vec3d(
                                mc.player.getX() + (Math.random() - 0.5) * (double)this.range.getValue().floatValue(),
                                mc.player.getY() + (double)this.altitude.getValue().floatValue() + 8.0 + Math.random() * 10.0,
                                mc.player.getZ() + (Math.random() - 0.5) * (double)this.range.getValue().floatValue()
                            ),
                            8.0F + (float)Math.random() * 8.0F
                        )
                    );
            }
        } else {
            this.floatValue36 = 0.0F;
        }

        this.list41.removeIf(inner -> now - inner.born > 320L);
    }

    private float windFactor() {
        String preset = this.preset.getValue();

        return switch (preset) {
            case "Drizzle" -> 0.5F;
            case "Downpour" -> 1.35F;
            case "Storm" -> 2.4F;
            default -> 1.0F;
        };
    }

    private void tickMist(long now, float var3) {
        if (!this.groundMist.getValue()) {
            this.list40.clear();
        } else {
            float f = this.wind.getValue() * this.windFactor();
            Iterator iterator = this.list40.iterator();

            while (iterator.hasNext()) {
                Raindrops.Inner_ho inner = (Raindrops.Inner_ho)iterator.next();
                if (now - inner.born > inner.life) {
                    iterator.remove();
                } else {
                    inner.pos = inner.pos
                        .add((double)(inner.vx * var3), 0.0, (double)(inner.vz * var3));
                }
            }

            int clamped = MathHelper.clamp((int)(8.0F * this.rateFactor()), 4, 40);

            while (this.list40.size() < clamped) {
                double d0 = Math.random() * Math.PI * 2.0;
                double d1 = Math.sqrt(Math.random()) * (double)this.range.getValue().floatValue() * 0.85;
                double d2 = mc.player.getX() + Math.cos(d0) * d1;
                double d3 = mc.player.getZ() + Math.sin(d0) * d1;
                int topY = mc.world.getTopY(Type.MOTION_BLOCKING, MathHelper.floor(d2), MathHelper.floor(d3));
                this.list40
                    .add(
                        new Raindrops.Inner_ho(
                            new Vec3d(d2, (double)topY + 0.05 + Math.random() * 0.9, d3),
                            (float)(Math.random() - 0.5) * 0.7F * f,
                            (float)(Math.random() - 0.5) * 0.7F * f,
                            2.2F + (float)Math.random() * 3.4F,
                            (long)(2400.0 + Math.random() * 3100.0)
                        )
                    );
            }
        }
    }

    private void renderMist(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now) {
        if (!this.list40.isEmpty()) {
            for (Raindrops.Inner_ho inner : this.list40) {
                float f = (float)(now - inner.born) / (float)inner.life;
                int alpha = (int)(MathHelper.sin((double)(f * (float) Math.PI)) * 0.055F * this.opacity.getValue() * 255.0F);
                if (alpha > 1) {
                    int color = this.rainColor((int)((inner.pos.x + inner.pos.z) * 4.0) & 0xFF);
                    BillboardPipeline.draw(
                        consumers,
                        matrix,
                        TEXTURE_2,
                        mc.gameRenderer.getCamera(),
                        cameraPos,
                        inner.pos,
                        inner.size,
                        0.0F,
                        ColorUtil.replAlpha(color, alpha)
                    );
                }
            }
        }
    }

    private void renderDrops(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now, float var6, float var7, float var8) {
        float f = this.wind.getValue() * this.windFactor();
        Iterator iterator = this.list37.iterator();

        while (iterator.hasNext()) {
            Raindrops.Inner_hn inner = (Raindrops.Inner_hn)iterator.next();
            double d0 = 0.65
                + 0.35 * Math.sin((double)var7 * 0.55 + (double)inner.phase * 0.15)
                + 0.18 * Math.sin((double)var7 * 1.7 + (double)inner.phase);
            double d1 = (double)f * 3.1 * d0;
            double d2 = (double)f * 1.7 * Math.sin((double)var7 * 0.31 + (double)inner.phase * 0.05) * d0;
            inner.vx = inner.vx + (float)((d1 - (double)inner.vx) * Math.min(1.0, (double)var6 * 3.2));
            inner.vz = inner.vz + (float)((d2 - (double)inner.vz) * Math.min(1.0, (double)var6 * 3.2));
            Vec3d pos = inner.pos
                .add((double)(inner.vx * var6), (double)(-inner.vy * var6), (double)(inner.vz * var6));
            BlockPos pos2 = BlockPos.ofFloored(pos.x, pos.y, pos.z);
            if (!mc.world.isChunkLoaded(pos2)) {
                inner.pos = pos;
            } else if (!mc.world.isOutOfHeightLimit(pos2) && !mc.world.getBlockState(pos2).isReplaceable()) {
                if (this.splashes.getValue()) {
                    this.addSplash(new Vec3d(pos.x, pos.y + 0.02, pos.z), inner);
                }

                iterator.remove();
            } else if (pos.y < mc.player.getY() - 40.0) {
                iterator.remove();
            } else {
                inner.pos = pos;
                int color = ColorUtil.replAlpha(inner.color, MathHelper.clamp((int)(185.0F * var8 * inner.brightness), 0, 230));
                Vec3d vec = new Vec3d((double)inner.vx, (double)(-inner.vy), (double)inner.vz);
                Vec3d vec2 = vec.lengthSquared() > 1.0E-4
                    ? vec.normalize().multiply(-(0.1 + (double)inner.size * 0.6))
                    : Vec3d.ZERO;

                for (int j = 0; j < 5; j++) {
                    float size = inner.size * (1.0F - (float)j / 5.0F);
                    Vec3d pos3 = inner.pos.add(vec2.multiply((double)j));
                    BillboardPipeline.draw(consumers, matrix, TEXTURE_2, mc.gameRenderer.getCamera(), cameraPos, pos3, size, 0.0F, color);
                }
            }
        }
    }

    private void renderSplashes(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now, float var6) {
        Iterator iterator = this.list39.iterator();

        while (iterator.hasNext()) {
            Raindrops.Inner_jn inner = (Raindrops.Inner_jn)iterator.next();
            float f = (float)(now - inner.born) / (float)inner.life;
            if (f >= 1.0F) {
                iterator.remove();
            } else {
                inner.pos = inner.pos
                    .add(
                        inner.vel.x * (double)var6,
                        inner.vel.y * (double)var6,
                        inner.vel.z * (double)var6
                    );
                inner.vel = inner.vel.add(0.0, -12.1 * (double)var6, 0.0);
                int color = this.rainColor((int)((inner.pos.x + inner.pos.z) * 4.0) & 0xFF);
                BillboardPipeline.draw(
                    consumers,
                    matrix,
                    TEXTURE_2,
                    mc.gameRenderer.getCamera(),
                    cameraPos,
                    inner.pos,
                    0.05F * this.dropSize.getValue() + 0.02F,
                    0.0F,
                    ColorUtil.replAlpha(color, (int)((1.0F - f) * 140.0F * this.opacity.getValue()))
                );
            }
        }
    }

    private void renderFlashes(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now) {
        if (!this.list41.isEmpty()) {
            for (Raindrops.Inner_ko inner : this.list41) {
                float f = (float)(now - inner.born) / 320.0F;
                int alpha = (int)((1.0F - f) * this.floatValue36 * 130.0F);
                if (alpha > 1) {
                    BillboardPipeline.draw(
                        consumers,
                        matrix,
                        GLOW_5,
                        mc.gameRenderer.getCamera(),
                        cameraPos,
                        inner.pos,
                        inner.size * (1.0F - f * 0.4F),
                        0.0F,
                        ColorUtil.replAlpha(-3614465, alpha)
                    );
                }
            }
        }
    }

    private void renderGlassSplashes(RenderEvent renderEvent, Vec3d cameraPos, long now) {
        this.list38.removeIf(inner -> now - inner.born > 380L);
        if (!this.list38.isEmpty()) {
            ArrayList list = new ArrayList(this.list38.size());

            for (Raindrops.Inner_iw inner : this.list38) {
                long elapsed = now - inner.born;
                list.add(JumpWavesRenderer.groundRipple(inner.pos, cameraPos, 0.3F, (float)elapsed / 380.0F, (float)elapsed / 1000.0F));
            }

            JumpWavesRenderer.Look look = new JumpWavesRenderer.Look(0, 0.7F, 0.0F, this.rainColor(0), 0.0F);
            JumpWavesRenderer.renderWorld(list, look, renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix());
        }
    }

    private int rainColor(int colorIndex) {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Realistic" -> -5719864;
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(colorIndex);
        };
    }

    private void addSplash(Vec3d pos, Raindrops.Inner_hn inner) {
        if (this.glassSplash.getValue()) {
            if (this.list38.size() >= 16) {
                this.list38.remove(0);
            }

            this.list38.add(new Raindrops.Inner_iw(pos));
        }

        if (this.splashDroplets.getValue() && this.list39.size() < 600) {
            int i = 3 + (Math.random() < 0.5 ? 1 : 0);

            for (int j = 0; j < i; j++) {
                double d0 = Math.random() * Math.PI * 2.0;
                double d1 = (1.1 + Math.random() * 1.5) * (double)inner.mass;
                this.list39
                    .add(
                        new Raindrops.Inner_jn(
                            pos.add(0.0, 0.02, 0.0),
                            new Vec3d(
                                Math.cos(d0) * d1 * 0.45 + (double)inner.vx * 0.08, 1.9 + Math.random() * 2.2, Math.sin(d0) * d1 * 0.45 + (double)inner.vz * 0.08
                            ),
                            (long)(280.0 + Math.random() * 220.0)
                        )
                    );
            }
        }
    }

    private float rateFactor() {
        String preset = this.preset.getValue();

        return switch (preset) {
            case "Drizzle" -> 0.45F;
            case "Downpour" -> 1.9F;
            case "Storm" -> 2.8F;
            default -> 1.0F;
        };
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hn {
        public Vec3d pos;
        public float vx;
        public float vz;
        public final float vy;
        public final float size;
        public final float mass;
        public final float phase;
        public final float brightness;
        public final int color;

        public Inner_hn(Vec3d pos, float vy, float size, float mass, float phase, float brightness, int color) {
            this.pos = pos;
            this.vy = vy;
            this.size = size;
            this.mass = mass;
            this.phase = phase;
            this.brightness = brightness;
            this.color = color;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ho {
        public Vec3d pos;
        public final float vx;
        public final float vz;
        public final float size;
        public final long born;
        public final long life;

        public Inner_ho(Vec3d pos, float vx, float vz, float size, long life) {
            this.pos = pos;
            this.vx = vx;
            this.vz = vz;
            this.size = size;
            this.born = System.currentTimeMillis();
            this.life = life;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_iw {
        public final Vec3d pos;
        public final long born;

        public Inner_iw(Vec3d pos) {
            this.pos = pos;
            this.born = System.currentTimeMillis();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jn {
        public Vec3d pos;
        public Vec3d vel;
        public final long born;
        public final long life;

        public Inner_jn(Vec3d pos, Vec3d vel, long life) {
            this.pos = pos;
            this.vel = vel;
            this.born = System.currentTimeMillis();
            this.life = life;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ko {
        public final Vec3d pos;
        public final float size;
        public final long born;

        public Inner_ko(Vec3d pos, float size) {
            this.pos = pos;
            this.size = size;
            this.born = System.currentTimeMillis();
        }
    }
}
