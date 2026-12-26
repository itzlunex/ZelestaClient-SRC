package zelesta.topka.features.module.impl.render;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.engine.Client;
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
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowSprites;
import zelesta.topka.other.utils.render.Unnamed_Dcp;

@ModuleInfo(
    name = "Numbs",
    desc = "Head halos & crowns",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Numbs extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Halo", "Ring", "Atom", "Crown");
    public final ModeSetting targets = new ModeSetting(this, "Targets", "Self", "Friends", "All");
    public final BooleanSetting firstPerson = new BooleanSetting(this, "First person", false);
    public final NumberSetting radius = new NumberSetting(this, "Radius", 0.4F, 0.2F, 1.5F, 0.02F);
    public final NumberSetting heightOffset = new NumberSetting(this, "Height offset", 0.0F, -0.4F, 0.6F, 0.02F);
    public final NumberSetting speed = new NumberSetting(this, "Rotation Speed", 1.0F, 0.2F, 4.0F, 0.1F);
    public final NumberSetting thickness = new NumberSetting(this, "Thickness", 1.0F, 0.3F, 4.0F, 0.05F);
    public final NumberSetting bloom = new NumberSetting(this, "Bloom", 1.0F, 0.0F, 2.0F, 0.05F).setVisible(() -> !this.mode.is("Crown"));
    public final NumberSetting trail = new NumberSetting(this, "Trail", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(this::usesTrail);
    public final BooleanSetting haloTrail = new BooleanSetting(this, "Ghost trail", true).setVisible(() -> this.mode.is("Halo"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom", "Gradient");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow Speed", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting primaryColor = new ColorSetting(this, "Color", -10177034)
        .setVisible(() -> this.colorMode.is("Custom") || this.colorMode.is("Gradient"));
    public final ColorSetting secondaryColor = new ColorSetting(this, "Secondary Color", -2080517).setVisible(() -> this.colorMode.is("Gradient"));
    public final BooleanSetting sparks = new BooleanSetting(this, "Sparks", false);
    private static final float FLOAT_VALUE_96 = (float) (Math.PI * 2);
    private static final float PI = (float) Math.PI;
    private static final double DOUBLE_VALUE_117 = 9216.0;
    private static final long LAST_TIME_2 = System.nanoTime();
    private static final int INT_VALUE_141 = 32;
    private static final int INT_VALUE_142 = 31;
    private static final int INT_VALUE_143 = 8;
    private static final int INT_VALUE_144 = 128;
    private static final int INT_VALUE_145 = 24;
    private static final long LONG_VALUE_42 = 16L;
    private static final int INT_VALUE_146 = 12;
    private static final long LONG_VALUE_43 = 3000L;
    private static final float FLOAT_VALUE_97 = 0.3F;
    private static final float FLOAT_VALUE_98 = 6.0F;
    private static final float FLOAT_VALUE_99 = 220.0F;
    private static final int INT_VALUE_147 = 45;
    private static final int INT_VALUE_148 = 128;
    private static final float FLOAT_VALUE_100 = 0.13F;
    private static final float FLOAT_VALUE_101 = 1.25F;
    private static final float FLOAT_VALUE_102 = 0.11F;
    private static final int INT_VALUE_149 = 3;
    private static final float FLOAT_VALUE_103 = 0.6F;
    private static final float FLOAT_VALUE_104 = 1.6F;
    private static final float FLOAT_VALUE_105 = 0.6F;
    private static final float FLOAT_VALUE_106 = 0.36F;
    private static final float FLOAT_VALUE_107 = 1.1F;
    private static final int INT_VALUE_150 = 27;
    private static final float FLOAT_VALUE_108 = 19.0F;
    private static final int INT_VALUE_151 = 48;
    private static final int INT_VALUE_152 = 6;
    private static final float FLOAT_VALUE_109 = 0.8F;
    private static final float FLOAT_VALUE_110 = 0.13F;
    private static final int INT_VALUE_153 = 384;
    private static final long LONG_VALUE_44 = 2000L;
    private final BufferAllocator bufferAllocator34 = new BufferAllocator(131072);
    private final Immediate immediate2 = VertexConsumerProvider.immediate(this.bufferAllocator34);
    private final GlowSprites glowSprites = new GlowSprites();
    private final Int2ObjectOpenHashMap<Numbs.Inner_gm> int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
    private final int[] intValues4 = new int[32];
    private final float[] floatValues9 = new float[3];
    private final float[] floatValues10 = new float[128];
    private final float[] floatValues11 = new float[128];
    private final float[] floatValues12 = new float[128];
    private final float[] floatValues13 = new float[128];
    private final int[] intValues5 = new int[128];
    private long lastTime43;
    private long lastTime44;
    private float floatValue31;
    private String text;
    private VertexConsumer buffer;
    private Matrix4f positionMatrix;
    private Numbs.Inner_gm innerGm;
    private long seenMs2;
    private long seenMs3;
    private double doubleValue26;
    private double doubleValue27;
    private double doubleValue28;
    private double doubleValue29;
    private double doubleValue30;
    private double doubleValue31;
    private float floatValue32;
    private float floatValue33;
    private float bloom2;
    private float alpha;
    private float speed3;
    private float floatValue34;
    private int intValue118;

    public static Numbs get() {
        return Modules.get(Numbs.class);
    }

    private void drawAtom() {
        float f = this.floatValue32 * 1.2F;
        float f1 = this.floatValue31 * this.speed3 * 2.8F;
        float f2 = this.floatValue31 * this.speed3 * 0.25F;
        float cos = MathHelper.cos(1.05F);
        float sin = MathHelper.sin(1.05F);

        for (int i = 0; i < 3; i++) {
            float f5 = f2 + (float)i * (float) (Math.PI * 2) / 3.0F;
            float cos2 = MathHelper.cos((double)f5);
            float sin2 = MathHelper.sin((double)f5);
            int color = this.paletteColor((float)i / 3.0F);
            this.glowSprites.clear();

            for (int k = 0; k < 64; k++) {
                this.rotatePoint((float)k * (float) (Math.PI * 2) / 64.0F, f, cos, sin, cos2, sin2);
                this.glowSprites
                    .add(
                        this.relativeX(this.floatValues9[0]),
                        this.relativeY(this.floatValues9[1]),
                        this.relativeZ(this.floatValues9[2]),
                        this.floatValue33 * 0.35F,
                        GlowSprites.withAlpha(color, this.alpha * 0.22F)
                    );
            }

            this.glowSprites.draw(this.buffer, this.positionMatrix, true, 1.6F, 1.0F, 0.2F);
            this.rotatePoint(f1 + (float)i * (float) (Math.PI * 2) / 3.0F, f, cos, sin, cos2, sin2);
            this.pushTrail(
                i,
                this.doubleValue29 + (double)this.floatValues9[0],
                this.doubleValue30 + (double)this.floatValues9[1],
                this.doubleValue31 + (double)this.floatValues9[2],
                color,
                this.floatValue33 * 2.8F,
                this.alpha
            );
        }
    }

    private void updatePalette() {
        String colorMode = this.colorMode.getValue();
        int from;
        int to;
        switch (colorMode) {
            case "Rainbow":
                float f = (float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.getValue();

                for (int k = 0; k < 32; k++) {
                    this.intValues4[k] = Color.HSBtoRGB((f + (float)k / 32.0F) % 1.0F, 0.75F, 1.0F);
                }

                return;
            case "Custom":
                from = this.primaryColor.getValue();
                to = ColorUtil.interpolateColor(from, -1, 0.3F);
                break;
            case "Gradient":
                from = this.primaryColor.getValue();
                to = this.secondaryColor.getValue();
                break;
            default:
                from = GlassTheme.getVisualColor();
                to = ColorUtil.interpolateColor(from, -1, 0.3F);
        }

        for (int l = 0; l < 32; l++) {
            float progress = 0.5F - 0.5F * MathHelper.cos((double)((float)l / 32.0F * (float) (Math.PI * 2)));
            this.intValues4[l] = ColorUtil.interpolateColor(from, to, progress);
        }
    }

    private int colorAt(int colorIndex) {
        return this.colorMode.is("Theme") ? ColorUtil.fade(colorIndex) | 0xFF000000 : this.paletteColor((float)colorIndex / 360.0F);
    }

    private void drawCrown() {
        double d0 = (double)this.seenMs2 * (double)this.speed3;
        float f = (float)(d0 % 4000.0 / 4000.0);
        float f1 = this.floatValue32 * 0.8F;
        float f2 = 0.13F * this.thickness.getValue();

        for (int i = 0; i < 48; i++) {
            float f3 = (float)i / 48.0F;
            float f4 = f3 * (float) (Math.PI * 2);
            float f5 = this.relativeX(MathHelper.sin((double)f4) * f1);
            float f6 = this.relativeZ(MathHelper.cos((double)f4) * f1);
            int color = this.gradientColor((f3 + f) % 1.0F);
            float sin = (float)Math.sin(d0 / 320.0 + (double)i * 0.5);

            for (int k = 0; k < 6; k++) {
                float f8 = 0.02F + sin * (0.05F - (float)k * 0.006F) - (float)k * 0.045F;
                float f9 = f2 * (1.0F - (float)k * 0.07F) * 0.5F;
                this.glowSprites
                    .sprite(
                        this.buffer,
                        this.positionMatrix,
                        f5,
                        this.relativeY(f8),
                        f6,
                        f9,
                        GlowSprites.withAlpha(color, this.alpha * (0.5F - (float)k * 0.07F))
                    );
            }
        }
    }

    private void drawSparks(int id) {
        for (int i = 0; i < 12; i++) {
            float f = 0.9F + 0.6F * noise(id * 17 + i);
            float f1 = this.floatValue31 / f + noise(id * 53 + i);
            int j = MathHelper.floor(f1);
            float f2 = f1 - (float)j;
            int k = j * 4099 + i * 97 + id;
            float f3 = noise(k) * (float) (Math.PI * 2);
            float f4 = this.floatValue32 * (0.6F + 0.8F * noise(k + 1));
            float f5 = (noise(k + 2) - 0.3F) * 0.25F + f2 * 0.22F;
            float sin = MathHelper.sin((double)(f2 * (float) Math.PI));
            this.glowSprites
                .orb(
                    this.buffer,
                    this.positionMatrix,
                    this.relativeX(MathHelper.cos((double)f3) * f4),
                    this.relativeY(f5),
                    this.relativeZ(MathHelper.sin((double)f3) * f4),
                    this.floatValue33 * (0.25F + 0.3F * noise(k + 3)),
                    GlowSprites.withAlpha(this.paletteColor(noise(k + 4)), this.alpha * sin),
                    this.bloom2 * 0.5F
                );
        }
    }

    private void drawTrail(int var1, float var2, float var3, float var4, int var5) {
        for (int i = (var1 - 1) / var5 * var5; i >= 0; i -= var5) {
            float alpha = (float)(this.intValues5[i] >>> 24) / 255.0F * var3;
            int color = GlowSprites.mix(this.intValues5[i], -1, var4);
            this.glowSprites
                .sprite(
                    this.buffer,
                    this.positionMatrix,
                    this.floatValues10[i],
                    this.floatValues11[i],
                    this.floatValues12[i],
                    this.floatValues13[i] * var2,
                    GlowSprites.withAlpha(color, alpha)
                );
        }
    }

    private float relativeX(float var1) {
        return (float)(this.doubleValue29 - this.doubleValue26) + var1;
    }

    private int paletteColor(float var1) {
        return this.intValues4[(int)(var1 * 32.0F) & 31] | 0xFF000000;
    }

    private float relativeY(float var1) {
        return (float)(this.doubleValue30 - this.doubleValue27) + var1;
    }

    private float relativeZ(float var1) {
        return (float)(this.doubleValue31 - this.doubleValue28) + var1;
    }

    private void rotatePoint(float var1, float var2, float cos, float sin, float cos2, float sin2) {
        float f = MathHelper.cos((double)var1) * var2;
        float f1 = MathHelper.sin((double)var1) * var2;
        float f2 = f1 * cos;
        this.floatValues9[0] = f * cos2 - f2 * sin2;
        this.floatValues9[1] = f1 * sin;
        this.floatValues9[2] = f * sin2 + f2 * cos2;
    }

    private int gradientColor(float var1) {
        if (this.colorMode.is("Rainbow")) {
            return this.paletteColor(var1);
        } else {
            float progress = var1 <= 0.5F ? var1 * 2.0F : (1.0F - var1) * 2.0F;
            return ColorUtil.interpolateColor(this.intValues4[0], this.intValues4[16], progress) | 0xFF000000;
        }
    }

    private static float noise(int var0) {
        var0 = var0 << 13 ^ var0;
        var0 = var0 * (var0 * var0 * 15731 + 789221) + 1376312589;
        return (float)(var0 & 2147483647) / 2.1474836E9F;
    }

    private void pushTrail(int var1, double x, double var4, double z, int color, float var9, float alpha) {
        Unnamed_Dcp trail = this.innerGm.trails[var1];
        trail.push(x, var4, z, this.seenMs2, 16L, this.intValue118);
        if (!(alpha <= 0.01F)) {
            this.glowSprites
                .comet(
                    this.buffer,
                    this.positionMatrix,
                    trail,
                    this.doubleValue26,
                    this.doubleValue27,
                    this.doubleValue28,
                    var9,
                    GlowSprites.withAlpha(color, alpha),
                    this.bloom2
                );
        }
    }

    private boolean usesTrail() {
        return this.mode.is("Halo") ? this.haloTrail.getValue() : this.mode.is("Atom");
    }

    private void drawRing() {
        byte b0 = 96;
        float f = this.floatValue31 * this.speed3 * 1.6F;
        float f1 = 0.85F + 0.15F * MathHelper.sin((double)(this.floatValue31 * 2.4F));
        float f2 = f * 0.08F;
        this.glowSprites.clear();

        for (int i = 0; i < b0; i++) {
            float f3 = (float)i * (float) (Math.PI * 2) / (float)b0;
            float f4 = 0.5F + 0.5F * MathHelper.cos((double)(f3 - f));
            f4 = f4 * f4 * f4;
            f4 *= f4;
            int color = this.paletteColor((float)i / (float)b0 + f2);
            this.glowSprites
                .add(
                    this.relativeX(MathHelper.cos((double)f3) * this.floatValue32),
                    this.relativeY(0.0F),
                    this.relativeZ(MathHelper.sin((double)f3) * this.floatValue32),
                    this.floatValue33 * (0.8F + 0.7F * f4),
                    GlowSprites.withAlpha(color, this.alpha * (0.55F + 0.45F * f4) * f1)
                );
        }

        this.glowSprites.glow(this.buffer, this.positionMatrix, true, this.bloom2, 1.0F);
        this.glowSprites
            .orb(
                this.buffer,
                this.positionMatrix,
                this.relativeX(MathHelper.cos((double)f) * this.floatValue32),
                this.relativeY(0.0F),
                this.relativeZ(MathHelper.sin((double)f) * this.floatValue32),
                this.floatValue33 * 1.2F,
                GlowSprites.withAlpha(this.paletteColor(f / (float) (Math.PI * 2) + f2), this.alpha),
                this.bloom2
            );
    }

    public boolean appliesTo(PlayerEntity player) {
        if (!player.isAlive() || player.isInvisible()) {
            return false;
        } else if (player != mc.player) {
            String targets = this.targets.getValue();

            return switch (targets) {
                case "Self" -> false;
                case "Friends" -> Client.get().friendManager().isFriend(player.getName().getString());
                default -> true;
            };
        } else {
            return this.firstPerson.getValue() || !mc.options.getPerspective().isFirstPerson();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.int2ObjectOpenHashMap.clear();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                long now = System.nanoTime();
                float f = this.lastTime44 == 0L ? 0.016F : Math.min(0.5F, (float)(now - this.lastTime44) / 1.0E9F);
                this.lastTime44 = now;
                this.floatValue31 = (float)((double)(now - LAST_TIME_2) / 1.0E9 % 3600.0);
                this.seenMs2 = System.currentTimeMillis();
                this.seenMs3 = now / 1000L;
                float clamped = MathHelper.clamp((float)(this.seenMs2 - this.lastTime43) / 350.0F, 0.0F, 1.0F);
                float alpha = 1.0F - (1.0F - clamped) * (1.0F - clamped) * (1.0F - clamped);
                if (!(alpha <= 0.01F)) {
                    String mode = this.mode.getValue();
                    if (!mode.equals(this.text)) {
                        this.int2ObjectOpenHashMap.clear();
                        this.text = mode;
                    }

                    Vec3d cameraPos = camera.getCameraPos();
                    this.doubleValue26 = cameraPos.x;
                    this.doubleValue27 = cameraPos.y;
                    this.doubleValue28 = cameraPos.z;
                    this.glowSprites.camera(camera);
                    this.updatePalette();
                    float tickDelta = renderEvent.getTickDelta();
                    this.floatValue34 = f;
                    this.floatValue32 = this.radius.getValue() * (0.55F + 0.45F * alpha);
                    this.floatValue33 = 0.018F * this.thickness.getValue();
                    this.bloom2 = this.bloom.getValue();
                    this.alpha = alpha;
                    this.speed3 = this.speed.getValue();
                    this.intValue118 = Math.round(24.0F * this.trail.getValue());
                    this.positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                    this.buffer = this.immediate2.getBuffer(GlowSprites.DEPTH_LAYER);

                    for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                        if (this.appliesTo(player)) {
                            Vec3d lerpedPos = player.getLerpedPos(tickDelta);
                            double deltaX = lerpedPos.x - this.doubleValue26;
                            double deltaY = lerpedPos.y - this.doubleValue27;
                            double deltaZ = lerpedPos.z - this.doubleValue28;
                            if (!(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ > 9216.0)) {
                                int id = player.getId();
                                this.innerGm = (Numbs.Inner_gm)this.int2ObjectOpenHashMap.get(id);
                                if (this.innerGm == null) {
                                    this.innerGm = new Numbs.Inner_gm();
                                    this.int2ObjectOpenHashMap.put(id, this.innerGm);
                                }

                                this.innerGm.seenMs = this.seenMs2;
                                this.doubleValue29 = lerpedPos.x;
                                this.doubleValue31 = lerpedPos.z;
                                double d3 = Speed.tpAuraRenderY(player, lerpedPos.y)
                                    + (double)player.getEyeHeight(player.getPose())
                                    + (double)this.heightOffset.getValue().floatValue();
                                switch (mode) {
                                    case "Ring":
                                        this.doubleValue30 = d3 + 0.3;
                                        this.drawRing();
                                        break;
                                    case "Atom":
                                        this.doubleValue30 = d3 + 0.02;
                                        this.drawAtom();
                                        break;
                                    case "Crown":
                                        this.doubleValue30 = d3 + 0.45;
                                        this.drawCrown();
                                        break;
                                    default:
                                        this.doubleValue30 = d3 + 0.22;
                                        this.drawOrbit();
                                }

                                if (this.sparks.getValue()) {
                                    this.drawSparks(id);
                                }
                            }
                        }
                    }

                    this.int2ObjectOpenHashMap.values().removeIf(inner -> this.seenMs2 - inner.seenMs > 3000L);
                    this.immediate2.draw();
                    this.innerGm = null;
                    this.buffer = null;
                    this.positionMatrix = null;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.int2ObjectOpenHashMap.clear();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastTime43 = System.currentTimeMillis();
        this.lastTime44 = 0L;
        this.int2ObjectOpenHashMap.clear();
    }

    private void drawOrbit() {
        float f = 0.3F * this.thickness.getValue();
        float f1 = 6.0F * this.speed3;
        this.innerGm.spin = (this.innerGm.spin + this.floatValue34 * f1) % (float) (Math.PI * 2);
        Unnamed_Dcp centers = this.innerGm.centers;
        centers.push(this.doubleValue29, this.doubleValue30, this.doubleValue31, this.seenMs3, 2000L, 384);
        boolean haloTrail = this.haloTrail.getValue();
        int clamped = haloTrail ? MathHelper.clamp(Math.round(45.0F * this.trail.getValue()), 2, 128) : 27;
        double d0 = (double)(haloTrail ? 4.888889F : 19.0F) * 1000.0;
        float f2 = f * 0.13F;

        for (int j = 0; j < 2; j++) {
            int k = centers.size() - 1;

            for (int l = 0; l < clamped; l++) {
                double d1 = (double)l * d0;
                double x = this.doubleValue29;
                double d3 = this.doubleValue30;
                double z = this.doubleValue31;
                if (haloTrail && centers.size() > 1) {
                    double d5 = (double)this.seenMs3 - d1;

                    while (k > 0 && (double)centers.time(k) > d5) {
                        k--;
                    }

                    int i1 = Math.min(centers.size() - 1, k + 1);
                    long j1 = centers.time(i1) - centers.time(k);
                    double clamped2 = j1 > 0L ? MathHelper.clamp((d5 - (double)centers.time(k)) / (double)j1, 0.0, 1.0) : 0.0;
                    x = MathHelper.lerp(clamped2, centers.x(k), centers.x(i1));
                    d3 = MathHelper.lerp(clamped2, centers.y(k), centers.y(i1));
                    z = MathHelper.lerp(clamped2, centers.z(k), centers.z(i1));
                }

                float f10 = this.innerGm.spin - (float)(d1 * 1.0E-6) * f1 + (float)j * (float) Math.PI;
                this.floatValues10[l] = (float)(x - this.doubleValue26) + MathHelper.sin((double)f10) * this.floatValue32;
                this.floatValues11[l] = (float)(d3 - this.doubleValue27);
                this.floatValues12[l] = (float)(z - this.doubleValue28) + MathHelper.cos((double)f10) * this.floatValue32;
            }

            for (int k1 = 0; k1 < clamped; k1++) {
                float f7 = (float)k1 / (float)clamped;
                float f3 = haloTrail ? (float)Math.pow((double)(1.0F - f7), 1.5) : 1.0F - f7;
                int l1 = k1 == 0 ? 1 : k1 - 1;
                float f4 = this.floatValues10[k1] - this.floatValues10[l1];
                float f8 = this.floatValues11[k1] - this.floatValues11[l1];
                float f5 = this.floatValues12[k1] - this.floatValues12[l1];
                float clamped2 = MathHelper.clamp(MathHelper.sqrt(f4 * f4 + f8 * f8 + f5 * f5) / f2, 0.05F, 1.0F);
                float alpha = f3 * this.alpha * clamped2;
                this.floatValues13[k1] = haloTrail ? f * (1.0F - f7 * 0.5F) : f;
                this.intValues5[k1] = GlowSprites.withAlpha(GlowSprites.vivid(this.colorAt(k1 * (haloTrail ? 15 : 20) + j * 120)), alpha);
            }

            this.drawTrail(clamped, 1.25F, 0.32999998F * this.bloom2, 0.0F, 3);
            this.drawTrail(clamped, 0.6F, 1.6F, 0.0F, 1);
            this.drawTrail(clamped, 0.36F, 1.1F, 0.6F, 1);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gm {
        public final Unnamed_Dcp[] trails = new Unnamed_Dcp[8];
        public final Unnamed_Dcp centers = new Unnamed_Dcp(384);
        public long seenMs;
        public float spin;

        public Inner_gm() {
            for (int i = 0; i < 8; i++) {
                this.trails[i] = new Unnamed_Dcp(128);
            }
        }
    }
}
