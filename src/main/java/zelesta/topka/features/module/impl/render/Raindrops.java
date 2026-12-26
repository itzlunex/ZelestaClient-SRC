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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/circle.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/glow.png");
    private static final int INT_VALUE = -5719864;
    private static final long LONG_VALUE = 380L;
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = 0.7F;
    private static final long LONG_VALUE_2 = 320L;
    private static final int INT_VALUE_2 = 5;
    private static final int INT_VALUE_3 = 600;
    private final List<Raindrops.Inner_hn> list = new ArrayList<>();
    private final List<Raindrops.Inner_iw> list2 = new ArrayList<>();
    private final List<Raindrops.Inner_jn> list3 = new ArrayList<>();
    private final List<Raindrops.Inner_ho> list4 = new ArrayList<>();
    private final List<Raindrops.Inner_ko> list5 = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private long longValue;
    private long longValue2;
    private float floatValue;
    private float floatValue2;
    private float floatValue3 = 9.0F;

    public static Raindrops get() {
        return Modules.get(Raindrops.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_pjj();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            float f = MathHelper.clamp((float)(i - this.longValue2) / 1000.0F, 0.0F, 0.1F);
            this.longValue2 = i;
            this.floatValue += f;
            boolean flag = mc.world.getRainGradient(var1.getTickDelta()) > 0.01F;
            if (!this.rainOnly.getValue() || flag) {
                this.priv_njj(i);
            } else if (!this.list.isEmpty() || !this.list3.isEmpty() || !this.list4.isEmpty()) {
                this.list.clear();
                this.list3.clear();
                this.list4.clear();
            }

            this.priv_yjj(i, f);
            this.priv_aajj(i, f);
            float f1 = this.opacity.getValue() * MathHelper.clamp(1.0F + this.floatValue2 * 0.95F, 0.0F, 1.75F);
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            this.priv_bbjj(immediate, matrix4f, vec3d, i);
            this.priv_ajk(immediate, matrix4f, vec3d, i, f, this.floatValue, f1);
            this.priv_tjk(immediate, matrix4f, vec3d, i, f);
            this.priv_jjk(immediate, matrix4f, vec3d, i);
            immediate.draw();
            this.priv_cjk(var1, vec3d, i);
        } else {
            this.priv_pjj();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_pjj();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.longValue2 = System.currentTimeMillis();
        this.longValue = this.longValue2;
    }

    private void priv_pjj() {
        this.list.clear();
        this.list2.clear();
        this.list3.clear();
        this.list4.clear();
        this.list5.clear();
        this.floatValue2 = 0.0F;
    }

    private float priv_mjj() {
        String s = this.preset.getValue();

        return switch (s) {
            case "Drizzle" -> 0.55F;
            case "Downpour" -> 1.25F;
            case "Storm" -> 1.5F;
            default -> 1.0F;
        };
    }

    private void priv_njj(long var1) {
        float f = this.spawnRate.getValue() * this.priv_wjj();
        float f1 = 1000.0F / Math.max(1.0F, f);
        float f2 = this.altitude.getValue();

        while ((float)(var1 - this.longValue) >= f1 && this.list.size() < this.maxDrops.getValue().intValue()) {
            double d0 = mc.player.getX() + (Math.random() - 0.5) * 2.0 * (double)this.range.getValue().floatValue();
            double d1 = mc.player.getZ() + (Math.random() - 0.5) * 2.0 * (double)this.range.getValue().floatValue();
            double d2 = mc.player.getY() + (double)f2 * (0.75 + Math.random() * 0.25);
            this.longValue += (long)f1;
            if (!this.skyCheck.getValue() || mc.world.isSkyVisible(BlockPos.ofFloored(d0, d2, d1))) {
                float f3 = (0.08F + (float)Math.random() * 0.1F) * this.dropSize.getValue();
                float f4 = (0.6F + (float)Math.random() * 0.8F) * this.priv_mjj();
                float f5 = (30.0F + f3 * 200.0F) * this.fallSpeed.getValue() * f4;
                this.list
                    .add(
                        new Raindrops.Inner_hn(
                            new Vec3d(d0, d2, d1),
                            f5,
                            f3,
                            f4,
                            (float)Math.random() * 62.8F,
                            0.6F + (float)Math.random() * 0.4F,
                            this.priv_hjk(this.list.size() * 24)
                        )
                    );
            }
        }

        if (var1 - this.longValue > 5000L) {
            this.longValue = var1;
        }
    }

    private void priv_yjj(long var1, float var3) {
        if (this.lightning.getValue()) {
            this.floatValue2 = Math.max(0.0F, this.floatValue2 - var3 * 3.4F);
            this.floatValue3 -= var3;
            if (this.floatValue3 <= 0.0F) {
                this.floatValue2 = 0.65F + (float)Math.random() * 0.6F;
                this.floatValue3 = 6.0F + (float)Math.random() * 10.0F;
                this.list5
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
            this.floatValue2 = 0.0F;
        }

        this.list5.removeIf(var2 -> var1 - var2.born > 320L);
    }

    private float priv_ljj() {
        String s = this.preset.getValue();

        return switch (s) {
            case "Drizzle" -> 0.5F;
            case "Downpour" -> 1.35F;
            case "Storm" -> 2.4F;
            default -> 1.0F;
        };
    }

    private void priv_aajj(long var1, float var3) {
        if (!this.groundMist.getValue()) {
            this.list4.clear();
        } else {
            float f = this.wind.getValue() * this.priv_ljj();
            Iterator iterator = this.list4.iterator();

            while (iterator.hasNext()) {
                Raindrops.Inner_ho raindrops$inner_ho = (Raindrops.Inner_ho)iterator.next();
                if (var1 - raindrops$inner_ho.born > raindrops$inner_ho.life) {
                    iterator.remove();
                } else {
                    raindrops$inner_ho.pos = raindrops$inner_ho.pos
                        .add((double)(raindrops$inner_ho.vx * var3), 0.0, (double)(raindrops$inner_ho.vz * var3));
                }
            }

            int j = MathHelper.clamp((int)(8.0F * this.priv_wjj()), 4, 40);

            while (this.list4.size() < j) {
                double d0 = Math.random() * Math.PI * 2.0;
                double d1 = Math.sqrt(Math.random()) * (double)this.range.getValue().floatValue() * 0.85;
                double d2 = mc.player.getX() + Math.cos(d0) * d1;
                double d3 = mc.player.getZ() + Math.sin(d0) * d1;
                int i = mc.world.getTopY(Type.MOTION_BLOCKING, MathHelper.floor(d2), MathHelper.floor(d3));
                this.list4
                    .add(
                        new Raindrops.Inner_ho(
                            new Vec3d(d2, (double)i + 0.05 + Math.random() * 0.9, d3),
                            (float)(Math.random() - 0.5) * 0.7F * f,
                            (float)(Math.random() - 0.5) * 0.7F * f,
                            2.2F + (float)Math.random() * 3.4F,
                            (long)(2400.0 + Math.random() * 3100.0)
                        )
                    );
            }
        }
    }

    private void priv_bbjj(Immediate var1, Matrix4f var2, Vec3d var3, long var4) {
        if (!this.list4.isEmpty()) {
            for (Raindrops.Inner_ho raindrops$inner_ho : this.list4) {
                float f = (float)(var4 - raindrops$inner_ho.born) / (float)raindrops$inner_ho.life;
                int i = (int)(MathHelper.sin((double)(f * (float) Math.PI)) * 0.055F * this.opacity.getValue() * 255.0F);
                if (i > 1) {
                    int j = this.priv_hjk((int)((raindrops$inner_ho.pos.x + raindrops$inner_ho.pos.z) * 4.0) & 0xFF);
                    BillboardPipeline.draw(
                        var1,
                        var2,
                        IDENTIFIER,
                        mc.gameRenderer.getCamera(),
                        var3,
                        raindrops$inner_ho.pos,
                        raindrops$inner_ho.size,
                        0.0F,
                        ColorUtil.replAlpha(j, i)
                    );
                }
            }
        }
    }

    private void priv_ajk(Immediate var1, Matrix4f var2, Vec3d var3, long var4, float var6, float var7, float var8) {
        float f = this.wind.getValue() * this.priv_ljj();
        Iterator iterator = this.list.iterator();

        while (iterator.hasNext()) {
            Raindrops.Inner_hn raindrops$inner_hn = (Raindrops.Inner_hn)iterator.next();
            double d0 = 0.65
                + 0.35 * Math.sin((double)var7 * 0.55 + (double)raindrops$inner_hn.phase * 0.15)
                + 0.18 * Math.sin((double)var7 * 1.7 + (double)raindrops$inner_hn.phase);
            double d1 = (double)f * 3.1 * d0;
            double d2 = (double)f * 1.7 * Math.sin((double)var7 * 0.31 + (double)raindrops$inner_hn.phase * 0.05) * d0;
            raindrops$inner_hn.vx = raindrops$inner_hn.vx + (float)((d1 - (double)raindrops$inner_hn.vx) * Math.min(1.0, (double)var6 * 3.2));
            raindrops$inner_hn.vz = raindrops$inner_hn.vz + (float)((d2 - (double)raindrops$inner_hn.vz) * Math.min(1.0, (double)var6 * 3.2));
            Vec3d vec3d = raindrops$inner_hn.pos
                .add((double)(raindrops$inner_hn.vx * var6), (double)(-raindrops$inner_hn.vy * var6), (double)(raindrops$inner_hn.vz * var6));
            BlockPos blockpos = BlockPos.ofFloored(vec3d.x, vec3d.y, vec3d.z);
            if (!mc.world.isChunkLoaded(blockpos)) {
                raindrops$inner_hn.pos = vec3d;
            } else if (!mc.world.isOutOfHeightLimit(blockpos) && !mc.world.getBlockState(blockpos).isReplaceable()) {
                if (this.splashes.getValue()) {
                    this.priv_bjk(new Vec3d(vec3d.x, vec3d.y + 0.02, vec3d.z), raindrops$inner_hn);
                }

                iterator.remove();
            } else if (vec3d.y < mc.player.getY() - 40.0) {
                iterator.remove();
            } else {
                raindrops$inner_hn.pos = vec3d;
                int i = ColorUtil.replAlpha(raindrops$inner_hn.color, MathHelper.clamp((int)(185.0F * var8 * raindrops$inner_hn.brightness), 0, 230));
                Vec3d vec3d1 = new Vec3d((double)raindrops$inner_hn.vx, (double)(-raindrops$inner_hn.vy), (double)raindrops$inner_hn.vz);
                Vec3d vec3d2 = vec3d1.lengthSquared() > 1.0E-4
                    ? vec3d1.normalize().multiply(-(0.1 + (double)raindrops$inner_hn.size * 0.6))
                    : Vec3d.ZERO;

                for (int j = 0; j < 5; j++) {
                    float f1 = raindrops$inner_hn.size * (1.0F - (float)j / 5.0F);
                    Vec3d vec3d3 = raindrops$inner_hn.pos.add(vec3d2.multiply((double)j));
                    BillboardPipeline.draw(var1, var2, IDENTIFIER, mc.gameRenderer.getCamera(), var3, vec3d3, f1, 0.0F, i);
                }
            }
        }
    }

    private void priv_tjk(Immediate var1, Matrix4f var2, Vec3d var3, long var4, float var6) {
        Iterator iterator = this.list3.iterator();

        while (iterator.hasNext()) {
            Raindrops.Inner_jn raindrops$inner_jn = (Raindrops.Inner_jn)iterator.next();
            float f = (float)(var4 - raindrops$inner_jn.born) / (float)raindrops$inner_jn.life;
            if (f >= 1.0F) {
                iterator.remove();
            } else {
                raindrops$inner_jn.pos = raindrops$inner_jn.pos
                    .add(
                        raindrops$inner_jn.vel.x * (double)var6,
                        raindrops$inner_jn.vel.y * (double)var6,
                        raindrops$inner_jn.vel.z * (double)var6
                    );
                raindrops$inner_jn.vel = raindrops$inner_jn.vel.add(0.0, -12.1 * (double)var6, 0.0);
                int i = this.priv_hjk((int)((raindrops$inner_jn.pos.x + raindrops$inner_jn.pos.z) * 4.0) & 0xFF);
                BillboardPipeline.draw(
                    var1,
                    var2,
                    IDENTIFIER,
                    mc.gameRenderer.getCamera(),
                    var3,
                    raindrops$inner_jn.pos,
                    0.05F * this.dropSize.getValue() + 0.02F,
                    0.0F,
                    ColorUtil.replAlpha(i, (int)((1.0F - f) * 140.0F * this.opacity.getValue()))
                );
            }
        }
    }

    private void priv_jjk(Immediate var1, Matrix4f var2, Vec3d var3, long var4) {
        if (!this.list5.isEmpty()) {
            for (Raindrops.Inner_ko raindrops$inner_ko : this.list5) {
                float f = (float)(var4 - raindrops$inner_ko.born) / 320.0F;
                int i = (int)((1.0F - f) * this.floatValue2 * 130.0F);
                if (i > 1) {
                    BillboardPipeline.draw(
                        var1,
                        var2,
                        IDENTIFIER_2,
                        mc.gameRenderer.getCamera(),
                        var3,
                        raindrops$inner_ko.pos,
                        raindrops$inner_ko.size * (1.0F - f * 0.4F),
                        0.0F,
                        ColorUtil.replAlpha(-3614465, i)
                    );
                }
            }
        }
    }

    private void priv_cjk(RenderEvent var1, Vec3d var2, long var3) {
        this.list2.removeIf(var2x -> var3 - var2x.born > 380L);
        if (!this.list2.isEmpty()) {
            ArrayList arraylist = new ArrayList(this.list2.size());

            for (Raindrops.Inner_iw raindrops$inner_iw : this.list2) {
                long i = var3 - raindrops$inner_iw.born;
                arraylist.add(JumpWavesRenderer.groundRipple(raindrops$inner_iw.pos, var2, 0.3F, (float)i / 380.0F, (float)i / 1000.0F));
            }

            JumpWavesRenderer.Look jumpwavesrenderer$look = new JumpWavesRenderer.Look(0, 0.7F, 0.0F, this.priv_hjk(0), 0.0F);
            JumpWavesRenderer.renderWorld(arraylist, jumpwavesrenderer$look, var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix());
        }
    }

    private int priv_hjk(int var1) {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Realistic" -> -5719864;
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(var1);
        };
    }

    private void priv_bjk(Vec3d var1, Raindrops.Inner_hn var2) {
        if (this.glassSplash.getValue()) {
            if (this.list2.size() >= 16) {
                this.list2.remove(0);
            }

            this.list2.add(new Raindrops.Inner_iw(var1));
        }

        if (this.splashDroplets.getValue() && this.list3.size() < 600) {
            int i = 3 + (Math.random() < 0.5 ? 1 : 0);

            for (int j = 0; j < i; j++) {
                double d0 = Math.random() * Math.PI * 2.0;
                double d1 = (1.1 + Math.random() * 1.5) * (double)var2.mass;
                this.list3
                    .add(
                        new Raindrops.Inner_jn(
                            var1.add(0.0, 0.02, 0.0),
                            new Vec3d(
                                Math.cos(d0) * d1 * 0.45 + (double)var2.vx * 0.08, 1.9 + Math.random() * 2.2, Math.sin(d0) * d1 * 0.45 + (double)var2.vz * 0.08
                            ),
                            (long)(280.0 + Math.random() * 220.0)
                        )
                    );
            }
        }
    }

    private float priv_wjj() {
        String s = this.preset.getValue();

        return switch (s) {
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

        public Inner_hn(Vec3d var1, float var2, float var3, float var4, float var5, float var6, int var7) {
            this.pos = var1;
            this.vy = var2;
            this.size = var3;
            this.mass = var4;
            this.phase = var5;
            this.brightness = var6;
            this.color = var7;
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

        public Inner_ho(Vec3d var1, float var2, float var3, float var4, long var5) {
            this.pos = var1;
            this.vx = var2;
            this.vz = var3;
            this.size = var4;
            this.born = System.currentTimeMillis();
            this.life = var5;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_iw {
        public final Vec3d pos;
        public final long born;

        public Inner_iw(Vec3d var1) {
            this.pos = var1;
            this.born = System.currentTimeMillis();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jn {
        public Vec3d pos;
        public Vec3d vel;
        public final long born;
        public final long life;

        public Inner_jn(Vec3d var1, Vec3d var2, long var3) {
            this.pos = var1;
            this.vel = var2;
            this.born = System.currentTimeMillis();
            this.life = var3;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ko {
        public final Vec3d pos;
        public final float size;
        public final long born;

        public Inner_ko(Vec3d var1, float var2) {
            this.pos = var1;
            this.size = var2;
            this.born = System.currentTimeMillis();
        }
    }
}
