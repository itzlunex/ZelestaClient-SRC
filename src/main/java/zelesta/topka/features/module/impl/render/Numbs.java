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
    public final NumberSetting trail = new NumberSetting(this, "Trail", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(this::priv_zjd);
    public final BooleanSetting haloTrail = new BooleanSetting(this, "Ghost trail", true).setVisible(() -> this.mode.is("Halo"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom", "Gradient");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow Speed", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting primaryColor = new ColorSetting(this, "Color", -10177034)
        .setVisible(() -> this.colorMode.is("Custom") || this.colorMode.is("Gradient"));
    public final ColorSetting secondaryColor = new ColorSetting(this, "Secondary Color", -2080517).setVisible(() -> this.colorMode.is("Gradient"));
    public final BooleanSetting sparks = new BooleanSetting(this, "Sparks", false);
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final float FLOAT_VALUE_2 = (float) Math.PI;
    private static final double DOUBLE_VALUE = 9216.0;
    private static final long LONG_VALUE = System.nanoTime();
    private static final int INT_VALUE = 32;
    private static final int INT_VALUE_2 = 31;
    private static final int INT_VALUE_3 = 8;
    private static final int INT_VALUE_4 = 128;
    private static final int INT_VALUE_5 = 24;
    private static final long LONG_VALUE_2 = 16L;
    private static final int INT_VALUE_6 = 12;
    private static final long LONG_VALUE_3 = 3000L;
    private static final float FLOAT_VALUE_3 = 0.3F;
    private static final float FLOAT_VALUE_4 = 6.0F;
    private static final float FLOAT_VALUE_5 = 220.0F;
    private static final int INT_VALUE_7 = 45;
    private static final int INT_VALUE_8 = 128;
    private static final float FLOAT_VALUE_6 = 0.13F;
    private static final float FLOAT_VALUE_7 = 1.25F;
    private static final float FLOAT_VALUE_8 = 0.11F;
    private static final int INT_VALUE_9 = 3;
    private static final float FLOAT_VALUE_9 = 0.6F;
    private static final float FLOAT_VALUE_10 = 1.6F;
    private static final float FLOAT_VALUE_11 = 0.6F;
    private static final float FLOAT_VALUE_12 = 0.36F;
    private static final float FLOAT_VALUE_13 = 1.1F;
    private static final int INT_VALUE_10 = 27;
    private static final float FLOAT_VALUE_14 = 19.0F;
    private static final int INT_VALUE_11 = 48;
    private static final int INT_VALUE_12 = 6;
    private static final float FLOAT_VALUE_15 = 0.8F;
    private static final float FLOAT_VALUE_16 = 0.13F;
    private static final int INT_VALUE_13 = 384;
    private static final long LONG_VALUE_4 = 2000L;
    private final BufferAllocator bufferAllocator = new BufferAllocator(131072);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
    private final GlowSprites glowSprites = new GlowSprites();
    private final Int2ObjectOpenHashMap<Numbs.Inner_gm> int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
    private final int[] intValues = new int[32];
    private final float[] floatValues = new float[3];
    private final float[] floatValues2 = new float[128];
    private final float[] floatValues3 = new float[128];
    private final float[] floatValues4 = new float[128];
    private final float[] floatValues5 = new float[128];
    private final int[] intValues2 = new int[128];
    private long longValue;
    private long longValue2;
    private float floatValue;
    private String text;
    private VertexConsumer vertexConsumer;
    private Matrix4f matrix4f;
    private Numbs.Inner_gm innerGm;
    private long longValue3;
    private long longValue4;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private int intValue;

    public static Numbs get() {
        return Modules.get(Numbs.class);
    }

    private void priv_ujd() {
        float f = this.floatValue2 * 1.2F;
        float f1 = this.floatValue * this.floatValue6 * 2.8F;
        float f2 = this.floatValue * this.floatValue6 * 0.25F;
        float f3 = MathHelper.cos(1.05F);
        float f4 = MathHelper.sin(1.05F);

        for (int i = 0; i < 3; i++) {
            float f5 = f2 + (float)i * (float) (Math.PI * 2) / 3.0F;
            float f6 = MathHelper.cos((double)f5);
            float f7 = MathHelper.sin((double)f5);
            int j = this.priv_yjd((float)i / 3.0F);
            this.glowSprites.clear();

            for (int k = 0; k < 64; k++) {
                this.priv_pjd((float)k * (float) (Math.PI * 2) / 64.0F, f, f3, f4, f6, f7);
                this.glowSprites
                    .add(
                        this.priv_wjd(this.floatValues[0]),
                        this.priv_ljd(this.floatValues[1]),
                        this.priv_mjd(this.floatValues[2]),
                        this.floatValue3 * 0.35F,
                        GlowSprites.withAlpha(j, this.floatValue5 * 0.22F)
                    );
            }

            this.glowSprites.draw(this.vertexConsumer, this.matrix4f, true, 1.6F, 1.0F, 0.2F);
            this.priv_pjd(f1 + (float)i * (float) (Math.PI * 2) / 3.0F, f, f3, f4, f6, f7);
            this.priv_fjd(
                i,
                this.doubleValue4 + (double)this.floatValues[0],
                this.doubleValue5 + (double)this.floatValues[1],
                this.doubleValue6 + (double)this.floatValues[2],
                j,
                this.floatValue3 * 2.8F,
                this.floatValue5
            );
        }
    }

    private void priv_njd() {
        String s = this.colorMode.getValue();
        int i;
        int j;
        switch (s) {
            case "Rainbow":
                float f = (float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.getValue();

                for (int k = 0; k < 32; k++) {
                    this.intValues[k] = Color.HSBtoRGB((f + (float)k / 32.0F) % 1.0F, 0.75F, 1.0F);
                }

                return;
            case "Custom":
                i = this.primaryColor.getValue();
                j = ColorUtil.interpolateColor(i, -1, 0.3F);
                break;
            case "Gradient":
                i = this.primaryColor.getValue();
                j = this.secondaryColor.getValue();
                break;
            default:
                i = GlassTheme.getVisualColor();
                j = ColorUtil.interpolateColor(i, -1, 0.3F);
        }

        for (int l = 0; l < 32; l++) {
            float f1 = 0.5F - 0.5F * MathHelper.cos((double)((float)l / 32.0F * (float) (Math.PI * 2)));
            this.intValues[l] = ColorUtil.interpolateColor(i, j, f1);
        }
    }

    private int priv_ejd(int var1) {
        return this.colorMode.is("Theme") ? ColorUtil.fade(var1) | 0xFF000000 : this.priv_yjd((float)var1 / 360.0F);
    }

    private void priv_vjd() {
        double d0 = (double)this.longValue3 * (double)this.floatValue6;
        float f = (float)(d0 % 4000.0 / 4000.0);
        float f1 = this.floatValue2 * 0.8F;
        float f2 = 0.13F * this.thickness.getValue();

        for (int i = 0; i < 48; i++) {
            float f3 = (float)i / 48.0F;
            float f4 = f3 * (float) (Math.PI * 2);
            float f5 = this.priv_wjd(MathHelper.sin((double)f4) * f1);
            float f6 = this.priv_mjd(MathHelper.cos((double)f4) * f1);
            int j = this.priv_ojd((f3 + f) % 1.0F);
            float f7 = (float)Math.sin(d0 / 320.0 + (double)i * 0.5);

            for (int k = 0; k < 6; k++) {
                float f8 = 0.02F + f7 * (0.05F - (float)k * 0.006F) - (float)k * 0.045F;
                float f9 = f2 * (1.0F - (float)k * 0.07F) * 0.5F;
                this.glowSprites
                    .sprite(
                        this.vertexConsumer,
                        this.matrix4f,
                        f5,
                        this.priv_ljd(f8),
                        f6,
                        f9,
                        GlowSprites.withAlpha(j, this.floatValue5 * (0.5F - (float)k * 0.07F))
                    );
            }
        }
    }

    private void priv_gjd(int var1) {
        for (int i = 0; i < 12; i++) {
            float f = 0.9F + 0.6F * priv_aajd(var1 * 17 + i);
            float f1 = this.floatValue / f + priv_aajd(var1 * 53 + i);
            int j = MathHelper.floor(f1);
            float f2 = f1 - (float)j;
            int k = j * 4099 + i * 97 + var1;
            float f3 = priv_aajd(k) * (float) (Math.PI * 2);
            float f4 = this.floatValue2 * (0.6F + 0.8F * priv_aajd(k + 1));
            float f5 = (priv_aajd(k + 2) - 0.3F) * 0.25F + f2 * 0.22F;
            float f6 = MathHelper.sin((double)(f2 * (float) Math.PI));
            this.glowSprites
                .orb(
                    this.vertexConsumer,
                    this.matrix4f,
                    this.priv_wjd(MathHelper.cos((double)f3) * f4),
                    this.priv_ljd(f5),
                    this.priv_mjd(MathHelper.sin((double)f3) * f4),
                    this.floatValue3 * (0.25F + 0.3F * priv_aajd(k + 3)),
                    GlowSprites.withAlpha(this.priv_yjd(priv_aajd(k + 4)), this.floatValue5 * f6),
                    this.floatValue4 * 0.5F
                );
        }
    }

    private void priv_xjd(int var1, float var2, float var3, float var4, int var5) {
        for (int i = (var1 - 1) / var5 * var5; i >= 0; i -= var5) {
            float f = (float)(this.intValues2[i] >>> 24) / 255.0F * var3;
            int j = GlowSprites.mix(this.intValues2[i], -1, var4);
            this.glowSprites
                .sprite(
                    this.vertexConsumer,
                    this.matrix4f,
                    this.floatValues2[i],
                    this.floatValues3[i],
                    this.floatValues4[i],
                    this.floatValues5[i] * var2,
                    GlowSprites.withAlpha(j, f)
                );
        }
    }

    private float priv_wjd(float var1) {
        return (float)(this.doubleValue4 - this.doubleValue) + var1;
    }

    private int priv_yjd(float var1) {
        return this.intValues[(int)(var1 * 32.0F) & 31] | 0xFF000000;
    }

    private float priv_ljd(float var1) {
        return (float)(this.doubleValue5 - this.doubleValue2) + var1;
    }

    private float priv_mjd(float var1) {
        return (float)(this.doubleValue6 - this.doubleValue3) + var1;
    }

    private void priv_pjd(float var1, float var2, float var3, float var4, float var5, float var6) {
        float f = MathHelper.cos((double)var1) * var2;
        float f1 = MathHelper.sin((double)var1) * var2;
        float f2 = f1 * var3;
        this.floatValues[0] = f * var5 - f2 * var6;
        this.floatValues[1] = f1 * var4;
        this.floatValues[2] = f * var6 + f2 * var5;
    }

    private int priv_ojd(float var1) {
        if (this.colorMode.is("Rainbow")) {
            return this.priv_yjd(var1);
        } else {
            float f = var1 <= 0.5F ? var1 * 2.0F : (1.0F - var1) * 2.0F;
            return ColorUtil.interpolateColor(this.intValues[0], this.intValues[16], f) | 0xFF000000;
        }
    }

    private static float priv_aajd(int var0) {
        var0 = var0 << 13 ^ var0;
        var0 = var0 * (var0 * var0 * 15731 + 789221) + 1376312589;
        return (float)(var0 & 2147483647) / 2.1474836E9F;
    }

    private void priv_fjd(int var1, double var2, double var4, double var6, int var8, float var9, float var10) {
        Unnamed_Dcp unnamed_dcp = this.innerGm.trails[var1];
        unnamed_dcp.push(var2, var4, var6, this.longValue3, 16L, this.intValue);
        if (!(var10 <= 0.01F)) {
            this.glowSprites
                .comet(
                    this.vertexConsumer,
                    this.matrix4f,
                    unnamed_dcp,
                    this.doubleValue,
                    this.doubleValue2,
                    this.doubleValue3,
                    var9,
                    GlowSprites.withAlpha(var8, var10),
                    this.floatValue4
                );
        }
    }

    private boolean priv_zjd() {
        return this.mode.is("Halo") ? this.haloTrail.getValue() : this.mode.is("Atom");
    }

    private void priv_ijd() {
        byte b0 = 96;
        float f = this.floatValue * this.floatValue6 * 1.6F;
        float f1 = 0.85F + 0.15F * MathHelper.sin((double)(this.floatValue * 2.4F));
        float f2 = f * 0.08F;
        this.glowSprites.clear();

        for (int i = 0; i < b0; i++) {
            float f3 = (float)i * (float) (Math.PI * 2) / (float)b0;
            float f4 = 0.5F + 0.5F * MathHelper.cos((double)(f3 - f));
            f4 = f4 * f4 * f4;
            f4 *= f4;
            int j = this.priv_yjd((float)i / (float)b0 + f2);
            this.glowSprites
                .add(
                    this.priv_wjd(MathHelper.cos((double)f3) * this.floatValue2),
                    this.priv_ljd(0.0F),
                    this.priv_mjd(MathHelper.sin((double)f3) * this.floatValue2),
                    this.floatValue3 * (0.8F + 0.7F * f4),
                    GlowSprites.withAlpha(j, this.floatValue5 * (0.55F + 0.45F * f4) * f1)
                );
        }

        this.glowSprites.glow(this.vertexConsumer, this.matrix4f, true, this.floatValue4, 1.0F);
        this.glowSprites
            .orb(
                this.vertexConsumer,
                this.matrix4f,
                this.priv_wjd(MathHelper.cos((double)f) * this.floatValue2),
                this.priv_ljd(0.0F),
                this.priv_mjd(MathHelper.sin((double)f) * this.floatValue2),
                this.floatValue3 * 1.2F,
                GlowSprites.withAlpha(this.priv_yjd(f / (float) (Math.PI * 2) + f2), this.floatValue5),
                this.floatValue4
            );
    }

    public boolean appliesTo(PlayerEntity var1) {
        if (!var1.isAlive() || var1.isInvisible()) {
            return false;
        } else if (var1 != mc.player) {
            String s = this.targets.getValue();

            return switch (s) {
                case "Self" -> false;
                case "Friends" -> Client.get().friendManager().isFriend(var1.getName().getString());
                default -> true;
            };
        } else {
            return this.firstPerson.getValue() || !mc.options.getPerspective().isFirstPerson();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.int2ObjectOpenHashMap.clear();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                long i = System.nanoTime();
                float f = this.longValue2 == 0L ? 0.016F : Math.min(0.5F, (float)(i - this.longValue2) / 1.0E9F);
                this.longValue2 = i;
                this.floatValue = (float)((double)(i - LONG_VALUE) / 1.0E9 % 3600.0);
                this.longValue3 = System.currentTimeMillis();
                this.longValue4 = i / 1000L;
                float f1 = MathHelper.clamp((float)(this.longValue3 - this.longValue) / 350.0F, 0.0F, 1.0F);
                float f2 = 1.0F - (1.0F - f1) * (1.0F - f1) * (1.0F - f1);
                if (!(f2 <= 0.01F)) {
                    String s = this.mode.getValue();
                    if (!s.equals(this.text)) {
                        this.int2ObjectOpenHashMap.clear();
                        this.text = s;
                    }

                    Vec3d vec3d = camera.getCameraPos();
                    this.doubleValue = vec3d.x;
                    this.doubleValue2 = vec3d.y;
                    this.doubleValue3 = vec3d.z;
                    this.glowSprites.camera(camera);
                    this.priv_njd();
                    float f3 = var1.getTickDelta();
                    this.floatValue7 = f;
                    this.floatValue2 = this.radius.getValue() * (0.55F + 0.45F * f2);
                    this.floatValue3 = 0.018F * this.thickness.getValue();
                    this.floatValue4 = this.bloom.getValue();
                    this.floatValue5 = f2;
                    this.floatValue6 = this.speed.getValue();
                    this.intValue = Math.round(24.0F * this.trail.getValue());
                    this.matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                    this.vertexConsumer = this.immediate.getBuffer(GlowSprites.DEPTH_LAYER);

                    for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
                        if (this.appliesTo(abstractclientplayerentity)) {
                            Vec3d vec3d1 = abstractclientplayerentity.getLerpedPos(f3);
                            double d0 = vec3d1.x - this.doubleValue;
                            double d1 = vec3d1.y - this.doubleValue2;
                            double d2 = vec3d1.z - this.doubleValue3;
                            if (!(d0 * d0 + d1 * d1 + d2 * d2 > 9216.0)) {
                                int j = abstractclientplayerentity.getId();
                                this.innerGm = (Numbs.Inner_gm)this.int2ObjectOpenHashMap.get(j);
                                if (this.innerGm == null) {
                                    this.innerGm = new Numbs.Inner_gm();
                                    this.int2ObjectOpenHashMap.put(j, this.innerGm);
                                }

                                this.innerGm.seenMs = this.longValue3;
                                this.doubleValue4 = vec3d1.x;
                                this.doubleValue6 = vec3d1.z;
                                double d3 = Speed.tpAuraRenderY(abstractclientplayerentity, vec3d1.y)
                                    + (double)abstractclientplayerentity.getEyeHeight(abstractclientplayerentity.getPose())
                                    + (double)this.heightOffset.getValue().floatValue();
                                switch (s) {
                                    case "Ring":
                                        this.doubleValue5 = d3 + 0.3;
                                        this.priv_ijd();
                                        break;
                                    case "Atom":
                                        this.doubleValue5 = d3 + 0.02;
                                        this.priv_ujd();
                                        break;
                                    case "Crown":
                                        this.doubleValue5 = d3 + 0.45;
                                        this.priv_vjd();
                                        break;
                                    default:
                                        this.doubleValue5 = d3 + 0.22;
                                        this.priv_sjd();
                                }

                                if (this.sparks.getValue()) {
                                    this.priv_gjd(j);
                                }
                            }
                        }
                    }

                    this.int2ObjectOpenHashMap.values().removeIf(var1x -> this.longValue3 - var1x.seenMs > 3000L);
                    this.immediate.draw();
                    this.innerGm = null;
                    this.vertexConsumer = null;
                    this.matrix4f = null;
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
        this.longValue = System.currentTimeMillis();
        this.longValue2 = 0L;
        this.int2ObjectOpenHashMap.clear();
    }

    private void priv_sjd() {
        float f = 0.3F * this.thickness.getValue();
        float f1 = 6.0F * this.floatValue6;
        this.innerGm.spin = (this.innerGm.spin + this.floatValue7 * f1) % (float) (Math.PI * 2);
        Unnamed_Dcp unnamed_dcp = this.innerGm.centers;
        unnamed_dcp.push(this.doubleValue4, this.doubleValue5, this.doubleValue6, this.longValue4, 2000L, 384);
        boolean flag = this.haloTrail.getValue();
        int i = flag ? MathHelper.clamp(Math.round(45.0F * this.trail.getValue()), 2, 128) : 27;
        double d0 = (double)(flag ? 4.888889F : 19.0F) * 1000.0;
        float f2 = f * 0.13F;

        for (int j = 0; j < 2; j++) {
            int k = unnamed_dcp.size() - 1;

            for (int l = 0; l < i; l++) {
                double d1 = (double)l * d0;
                double d2 = this.doubleValue4;
                double d3 = this.doubleValue5;
                double d4 = this.doubleValue6;
                if (flag && unnamed_dcp.size() > 1) {
                    double d5 = (double)this.longValue4 - d1;

                    while (k > 0 && (double)unnamed_dcp.time(k) > d5) {
                        k--;
                    }

                    int i1 = Math.min(unnamed_dcp.size() - 1, k + 1);
                    long j1 = unnamed_dcp.time(i1) - unnamed_dcp.time(k);
                    double d6 = j1 > 0L ? MathHelper.clamp((d5 - (double)unnamed_dcp.time(k)) / (double)j1, 0.0, 1.0) : 0.0;
                    d2 = MathHelper.lerp(d6, unnamed_dcp.x(k), unnamed_dcp.x(i1));
                    d3 = MathHelper.lerp(d6, unnamed_dcp.y(k), unnamed_dcp.y(i1));
                    d4 = MathHelper.lerp(d6, unnamed_dcp.z(k), unnamed_dcp.z(i1));
                }

                float f10 = this.innerGm.spin - (float)(d1 * 1.0E-6) * f1 + (float)j * (float) Math.PI;
                this.floatValues2[l] = (float)(d2 - this.doubleValue) + MathHelper.sin((double)f10) * this.floatValue2;
                this.floatValues3[l] = (float)(d3 - this.doubleValue2);
                this.floatValues4[l] = (float)(d4 - this.doubleValue3) + MathHelper.cos((double)f10) * this.floatValue2;
            }

            for (int k1 = 0; k1 < i; k1++) {
                float f7 = (float)k1 / (float)i;
                float f3 = flag ? (float)Math.pow((double)(1.0F - f7), 1.5) : 1.0F - f7;
                int l1 = k1 == 0 ? 1 : k1 - 1;
                float f4 = this.floatValues2[k1] - this.floatValues2[l1];
                float f8 = this.floatValues3[k1] - this.floatValues3[l1];
                float f5 = this.floatValues4[k1] - this.floatValues4[l1];
                float f9 = MathHelper.clamp(MathHelper.sqrt(f4 * f4 + f8 * f8 + f5 * f5) / f2, 0.05F, 1.0F);
                float f6 = f3 * this.floatValue5 * f9;
                this.floatValues5[k1] = flag ? f * (1.0F - f7 * 0.5F) : f;
                this.intValues2[k1] = GlowSprites.withAlpha(GlowSprites.vivid(this.priv_ejd(k1 * (flag ? 15 : 20) + j * 120)), f6);
            }

            this.priv_xjd(i, 1.25F, 0.32999998F * this.floatValue4, 0.0F, 3);
            this.priv_xjd(i, 0.6F, 1.6F, 0.0F, 1);
            this.priv_xjd(i, 0.36F, 1.1F, 0.6F, 1);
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
