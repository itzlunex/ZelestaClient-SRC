package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.engine.Client;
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
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Dash Trail",
    desc = "Dash trail particles",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class DashTrail extends Module {
    private static DashTrail dashTrail;
    private static final String TEXTURES_DASHTRAIL = "textures/dashtrail/";
    private static final Identifier IDENTIFIER = Identifier.of("zelesta", "dash_trail/soft_bloom");
    private static final Identifier IDENTIFIER_2 = Identifier.of("zelesta", "dash_trail/atlas");
    private static final int INT_VALUE = 1024;
    private static final int INT_VALUE_2 = 2;
    private static final Logger LOGGER = LoggerFactory.getLogger("DashTrail");
    private static final int INT_VALUE_3 = 128;
    private static final float FLOAT_VALUE = 1.5F;
    private static final float FLOAT_VALUE_2 = 0.9F;
    private static final Identifier IDENTIFIER_3 = priv_hhv("dashbloom.png");
    private static final float FLOAT_VALUE_3 = 0.0033F;
    private static final double DOUBLE_VALUE = 0.08;
    private static final int INT_VALUE_4 = 600;
    private static final double DOUBLE_VALUE_2 = 0.004;
    private static final int INT_VALUE_5 = 5;
    private static final float FLOAT_VALUE_4 = 96.0F;
    private static final float FLOAT_VALUE_5 = 0.42F;
    private static final float FLOAT_VALUE_6 = 36.0F;
    private static final DashTrail.Data_nd[] DATA_NDS = new DashTrail.Data_nd[]{
        priv_khv(1, 48, 48),
        priv_khv(2, 48, 48),
        priv_khv(3, 48, 48),
        priv_khv(4, 96, 48),
        priv_khv(5, 96, 48),
        priv_khv(6, 96, 48),
        priv_khv(7, 96, 48),
        priv_khv(8, 96, 48),
        priv_khv(9, 96, 48),
        priv_khv(10, 96, 48),
        priv_khv(11, 96, 48),
        priv_khv(12, 96, 48),
        priv_khv(13, 96, 96),
        priv_khv(14, 96, 96),
        priv_khv(15, 96, 96),
        priv_khv(16, 96, 96),
        priv_khv(17, 44, 48),
        priv_khv(18, 44, 48),
        priv_khv(19, 44, 48),
        priv_khv(20, 44, 48),
        priv_khv(21, 44, 48)
    };
    private static final DashTrail.Data_nd[][] DATA_NDS_2 = new DashTrail.Data_nd[][]{
        priv_dhv(1, 11, 144, 48), priv_dhv(2, 23, 48, 48), priv_dhv(3, 32, 96, 48), priv_dhv(4, 16, 48, 48), priv_dhv(5, 32, 48, 48)
    };
    public final BooleanSetting self = new BooleanSetting(this, "Self", true);
    public final BooleanSetting players = new BooleanSetting(this, "Players", false);
    public final BooleanSetting friends = new BooleanSetting(this, "Friends", true);
    public final BooleanSetting firstPerson = new BooleanSetting(this, "First Person", false).setVisible(() -> this.self.getValue());
    public final NumberSetting maxDistance = new NumberSetting(this, "Max Distance", 25.0F, 10.0F, 80.0F, 1.0F)
        .setVisible(() -> this.players.getValue() || this.friends.getValue());
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom", "Random Palette");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow Speed", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom Color", -5625601).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting scale = new NumberSetting(this, "Scale", 1.0F, 0.5F, 2.0F, 0.05F);
    public final NumberSetting dashLength = new NumberSetting(this, "Dash Length", 0.85F, 0.2F, 8.0F, 0.05F);
    public final NumberSetting height = new NumberSetting(this, "Height", 0.35F, 0.0F, 1.8F, 0.05F);
    public final BooleanSetting motionSmoothing = new BooleanSetting(this, "Motion Smoothing", true);
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", true);
    public final NumberSetting outlineSize = new NumberSetting(this, "Outline Size", 0.02F, 0.005F, 0.06F, 0.005F).setVisible(() -> this.outline.getValue());
    public final BooleanSetting lighting = new BooleanSetting(this, "Lighting Bloom", true);
    public final NumberSetting bloomStrength = new NumberSetting(this, "Bloom Strength", 1.0F, 0.1F, 4.0F, 0.05F).setVisible(() -> this.lighting.getValue());
    public final NumberSetting bloomSize = new NumberSetting(this, "Bloom Size", 0.4F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.lighting.getValue());
    public final BooleanSetting dashDots = new BooleanSetting(this, "Dash Dots", true);
    public final BooleanSetting dashSegments = new BooleanSetting(this, "Dash Segments", false);
    private final Random random = new Random(1234567891L);
    private final List<DashTrail.Inner_lf> list = new ArrayList<>();
    private final Map<Integer, Vec3d> map = new HashMap<>();
    private final Set<Integer> set = new HashSet<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final DashTrail.Inner_ib innerIb = new DashTrail.Inner_ib();
    private final DashTrail.Inner_ib innerIb2 = new DashTrail.Inner_ib();
    private final DashTrail.Inner_lh innerLh = new DashTrail.Inner_lh();
    private final DashTrail.Inner_ib innerIb3 = new DashTrail.Inner_ib();
    private final DashTrail.Inner_ib innerIb4 = new DashTrail.Inner_ib();
    private final Map<Identifier, float[]> map2 = new HashMap<>();
    private boolean flag;
    private boolean flag2;
    private int intValue;
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
    private static final BlendFunction BLEND_FUNCTION_2 = new BlendFunction(
        SourceFactor.ZERO, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ZERO, DestFactor.ONE
    );
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("zelesta", "pipeline/dash_trail_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("zelesta", "pipeline/dash_trail_outline"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION_2)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("zelesta", "pipeline/dash_trail_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final Function<Identifier, RenderLayer> FUNCTION = Util.memoize(
        var0 -> RenderLayer.of(
                "zelesta:dashtrail_glow", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0).expectedBufferSize(16384).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = Util.memoize(
        var0 -> RenderLayer.of(
                "zelesta:dashtrail_outline", RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", var0).expectedBufferSize(16384).build()
            )
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "zelesta:dashtrail_lines", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(8192).build()
    );

    public DashTrail() {
        dashTrail = this;
    }

    public static DashTrail get() {
        if (dashTrail == null) {
            dashTrail = Modules.get(DashTrail.class);
        }

        return dashTrail;
    }

    private void priv_vhu() {
        this.list.clear();
        this.map.clear();
        this.set.clear();
    }

    private void priv_ghu() {
        if (!this.flag) {
            this.flag = true;
            NativeImage nativeimage = new NativeImage(1024, 1024, true);
            int i = 0;
            int j = 0;
            int k = 0;
            ArrayList<DashTrail.Data_nd> arraylist = new ArrayList<>(Arrays.asList(DATA_NDS));

            for (DashTrail.Data_nd[] adashtrail$data_nd : DATA_NDS_2) {
                arraylist.addAll(Arrays.asList(adashtrail$data_nd));
            }

            for (DashTrail.Data_nd dashtrail$data_nd : arraylist) {
                try (InputStream inputstream = mc.getResourceManager().open(dashtrail$data_nd.id())) {
                    NativeImage nativeimage1 = NativeImage.read(inputstream);

                    try {
                        int l = nativeimage1.getWidth();
                        int i1 = nativeimage1.getHeight();
                        if (i + l > 1024) {
                            i = 0;
                            j += k + 2;
                            k = 0;
                        }

                        if (j + i1 > 1024) {
                            LOGGER.warn("Dash trail atlas is full, skipping {}", dashtrail$data_nd.id());
                        } else {
                            nativeimage1.copyRect(nativeimage, 0, 0, i, j, l, i1, false, false);
                            this.map2
                                .put(
                                    dashtrail$data_nd.id(),
                                    new float[]{(float)i / 1024.0F, (float)j / 1024.0F, (float)(i + l) / 1024.0F, (float)(j + i1) / 1024.0F}
                                );
                            i += l + 2;
                            k = Math.max(k, i1);
                        }
                    } catch (Throwable var14) {
                        if (nativeimage1 != null) {
                            try {
                                nativeimage1.close();
                            } catch (Throwable var13) {
                                var14.addSuppressed(var13);
                            }
                        }

                        throw var14;
                    }

                    if (nativeimage1 != null) {
                        nativeimage1.close();
                    }
                } catch (IOException var16) {
                    LOGGER.warn("Dash trail texture {} failed to load", dashtrail$data_nd.id(), var16);
                }
            }

            mc.getTextureManager().registerTexture(IDENTIFIER_2, new DashTrail.Inner_ny(nativeimage));
        }
    }

    private void priv_fhu(DashTrail.Inner_lf var1, float var2, float var3, float var4, float var5, float var6, long var7) {
        boolean flagx = this.dashDots.getValue();
        boolean flag1 = this.dashSegments.getValue();

        for (DashTrail.Inner_lg dashtrail$inner_lg : var1.list) {
            float f = priv_jhv((float)dashtrail$inner_lg.priv_ihs(var7) * var6);
            if (!(f <= 0.01F)) {
                Vec3d vec3d = dashtrail$inner_lg.priv_ehs(var5);
                float f1 = (float)vec3d.x;
                float f2 = (float)vec3d.y;
                float f3 = (float)vec3d.z;
                int i = ColorUtil.multAlpha(ColorUtil.interpolateColor(var1.intValue3, -1, 0.45F), f * 0.75F);
                if (flagx) {
                    float f4 = 0.052F + 0.065F * f;
                    this.innerIb2.priv_uhr(var2 + f1, var3 + f2, var4 + f3, f4, f4, 0.0F, i);
                    this.innerIb2.priv_uhr(var2 - f1, var3 - f2, var4 - f3, f4, f4, 0.0F, i);
                }

                if (flag1) {
                    this.innerLh.priv_yhs(var2 + f1, var3 + f2, var4 + f3, var2 - f1, var3 - f2, var4 - f3, i);
                }
            }
        }
    }

    private static void priv_phu(VertexConsumer var0, DashTrail.Inner_ib var1, Matrix4f var2, Vector3f var3, Vector3f var4) {
        for (int i = 0; i < var1.intValue; i++) {
            int j = i * 10;
            float f = var1.floatValues[j + 3];
            float f1 = var1.floatValues[j + 4];
            int k = var1.intValues[i];
            if (!(f <= 0.001F) && !(f1 <= 0.001F) && (k >>> 24 & 0xFF) > 0) {
                float f2 = var1.floatValues[j];
                float f3 = var1.floatValues[j + 1];
                float f4 = var1.floatValues[j + 2];
                float f5 = f * 0.5F;
                float f6 = f1 * 0.5F;
                float f7 = (float)Math.toRadians((double)var1.floatValues[j + 5]);
                float f8 = MathHelper.cos((double)f7);
                float f9 = MathHelper.sin((double)f7);
                int l = k >>> 24 & 0xFF;
                int i1 = k >> 16 & 0xFF;
                int j1 = k >> 8 & 0xFF;
                int k1 = k & 0xFF;
                float f10 = var1.floatValues[j + 6];
                float f11 = var1.floatValues[j + 7];
                float f12 = var1.floatValues[j + 8];
                float f13 = var1.floatValues[j + 9];
                priv_whu(var0, var2, var3, var4, f2, f3, f4, -f5, -f6, f8, f9, f10, f11, i1, j1, k1, l);
                priv_whu(var0, var2, var3, var4, f2, f3, f4, -f5, f6, f8, f9, f10, f13, i1, j1, k1, l);
                priv_whu(var0, var2, var3, var4, f2, f3, f4, f5, f6, f8, f9, f12, f13, i1, j1, k1, l);
                priv_whu(var0, var2, var3, var4, f2, f3, f4, f5, -f6, f8, f9, f12, f11, i1, j1, k1, l);
            }
        }
    }

    private void priv_lhu(PlayerEntity var1) {
        Vec3d vec3d = var1.getEntityPos();
        Vec3d vec3d1 = this.map.put(var1.getId(), vec3d);
        if (vec3d1 != null) {
            Vec3d vec3d2 = vec3d.subtract(vec3d1);
            double d0 = Math.sqrt(vec3d2.x * vec3d2.x + vec3d2.z * vec3d2.z);
            if (!(d0 < 0.08) && !(vec3d2.lengthSquared() > 36.0)) {
                int i = MathHelper.clamp((int)(vec3d2.length() / 0.12), 1, 8);
                boolean flagx = this.dashSegments.getValue() || this.dashDots.getValue();

                for (int j = 0; j < i; j++) {
                    float f = i == 1 ? 0.0F : (float)j / (float)i;
                    this.priv_mhu(vec3d, vec3d2, f, flagx, var1.getId());
                }

                this.priv_bhv();
            }
        }
    }

    private static float priv_jhv(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return f <= 0.5F ? 2.0F * f * f : 1.0F - (float)Math.pow((double)(-2.0F * f + 2.0F), 2.0) / 2.0F;
    }

    private static void priv_whu(
        VertexConsumer var0,
        Matrix4f var1,
        Vector3f var2,
        Vector3f var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        int var13,
        int var14,
        int var15,
        int var16
    ) {
        float f = var7 * var9 - var8 * var10;
        float f1 = var7 * var10 + var8 * var9;
        var0.vertex(var1, var4 + var2.x * f + var3.x * f1, var5 + var2.y * f + var3.y * f1, var6 + var2.z * f + var3.z * f1)
            .texture(var11, var12)
            .color(var13, var14, var15, var16);
    }

    private void priv_nhu() {
        long i = System.currentTimeMillis();
        boolean flagx = this.dashSegments.getValue();
        boolean flag1 = this.dashDots.getValue();

        for (int j = 0; j < this.list.size(); j++) {
            DashTrail.Inner_lf dashtrail$inner_lf = this.list.get(j);
            DashTrail.Inner_lf dashtrail$inner_lf1 = this.motionSmoothing.getValue()
                    && j + 1 < this.list.size()
                    && this.list.get(j + 1).intValue == dashtrail$inner_lf.intValue
                ? this.list.get(j + 1)
                : null;
            dashtrail$inner_lf.priv_bhs(dashtrail$inner_lf1, this.random, flagx, flag1, i);
        }

        this.list.removeIf(var2 -> var2.priv_jhs(i));
        this.priv_bhv();
    }

    private static float priv_thv(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return priv_chv(0.0F, 0.08F, f) * (1.0F - priv_chv(0.3F, 1.0F, f));
    }

    private void priv_mhu(Vec3d var1, Vec3d var2, float var3, boolean var4, int var5) {
        double d0 = var1.x - var2.x * (double)var3 + (this.random.nextDouble() * 0.16 - 0.08);
        double d1 = var1.y - var2.y * (double)var3 + (double)this.height.getValue().floatValue() + 0.25 * this.random.nextDouble();
        double d2 = var1.z - var2.z * (double)var3 + (this.random.nextDouble() * 0.16 - 0.08);
        Vec3d vec3d = new Vec3d(d0, d1, d2);
        Vec3d vec3d1 = var2.multiply(0.04);
        DashTrail.Inner_nc dashtrail$inner_nc = DashTrail.Inner_nc.priv_fhs(this.random, (long)this.priv_aahu());
        int i = this.priv_aahu();
        float f = 0.88F + this.random.nextFloat() * 0.32F;
        this.list.add(new DashTrail.Inner_lf(var5, vec3d, vec3d1, dashtrail$inner_nc, i, this.priv_bbhu(), f, var4, this.random));
    }

    private boolean priv_yhu(PlayerEntity var1) {
        if (var1 == null || !var1.isAlive()) {
            return false;
        } else if (var1 != mc.player) {
            double d0 = mc.player.squaredDistanceTo(var1);
            double d1 = (double)this.maxDistance.getValue().floatValue();
            if (d0 > d1 * d1) {
                return false;
            } else {
                boolean flagx = Client.get().friendManager().isFriend(var1.getName().getString());
                return flagx ? this.friends.getValue() : this.players.getValue();
            }
        } else {
            return !this.self.getValue() ? false : this.firstPerson.getValue() || !mc.options.getPerspective().isFirstPerson();
        }
    }

    private void priv_ohu() {
        if (!this.flag2) {
            NativeImage nativeimage = new NativeImage(128, 128, false);

            for (int i = 0; i < 128; i++) {
                for (int j = 0; j < 128; j++) {
                    float f = ((float)j + 0.5F) / 128.0F * 2.0F - 1.0F;
                    float f1 = ((float)i + 0.5F) / 128.0F * 2.0F - 1.0F;
                    float f2 = (float)Math.pow((double)Math.max(0.0F, 1.0F - (float)Math.sqrt((double)(f * f + f1 * f1))), 1.5);
                    int k = MathHelper.clamp((int)(f2 * 255.0F), 0, 255);
                    nativeimage.setColorArgb(j, i, 0xFF000000 | k << 16 | k << 8 | k);
                }
            }

            mc.getTextureManager().registerTexture(IDENTIFIER, new NativeImageBackedTexture(IDENTIFIER::toString, nativeimage));
            this.flag2 = true;
        }
    }

    private void priv_bhv() {
        int i = this.list.size() - 600;
        if (i > 0) {
            this.list.subList(0, i).clear();
        }
    }

    private int priv_aahu() {
        return Math.round((float)(550 + this.random.nextInt(280)) * this.dashLength.getValue());
    }

    private static float priv_chv(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static DashTrail.Data_nd[] priv_dhv(int var0, int var1, int var2, int var3) {
        DashTrail.Data_nd[] adashtrail$data_nd = new DashTrail.Data_nd[var1];

        for (int i = 0; i < var1; i++) {
            adashtrail$data_nd[i] = new DashTrail.Data_nd(priv_hhv("dashcubics/group_dashs/group" + var0 + "/dashcubic" + (i + 1) + ".png"), var2, var3);
        }

        return adashtrail$data_nd;
    }

    private static int priv_ahv(int var0, int var1) {
        float[] afloat = Color.RGBtoHSB(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, null);
        int i = Color.HSBtoRGB(afloat[0], Math.min(1.0F, afloat[1] * 1.05F), afloat[2] * 0.72F);
        float f = Math.abs((float)var1 % 36.0F / 36.0F * 2.0F - 1.0F);
        return ColorUtil.interpolateColor(var0 | 0xFF000000, i | 0xFF000000, f);
    }

    private static DashTrail.Data_nd priv_khv(int var0, int var1, int var2) {
        return new DashTrail.Data_nd(priv_hhv("dashcubics/dashcubic" + var0 + ".png"), var1, var2);
    }

    private int priv_bbhu() {
        int i = this.intValue++;
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Random Palette" -> Color.getHSBColor(this.random.nextFloat(), 0.9F, 1.0F).getRGB();
            case "Custom" -> priv_ahv(this.customColor.getValue(), i);
            case "Rainbow" -> Color.getHSBColor(
                ((float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.getValue() + (float)i * 0.012F) % 1.0F, 0.85F, 1.0F
            )
            .getRGB();
            default -> priv_ahv(GlassTheme.getVisualColor(), i);
        };
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            if (!this.self.getValue() && !this.players.getValue() && !this.friends.getValue()) {
                this.map.clear();
            } else {
                this.set.clear();

                for (PlayerEntity playerentity : mc.world.getPlayers()) {
                    if (this.priv_yhu(playerentity)) {
                        this.set.add(playerentity.getId());
                        this.priv_lhu(playerentity);
                    }
                }

                this.map.keySet().removeIf(var1x -> !this.set.contains(var1x));
            }

            this.priv_nhu();
        } else {
            this.list.clear();
            this.map.clear();
        }
    }

    private static Identifier priv_hhv(String var0) {
        return Identifier.of("zelesta", "textures/dashtrail/" + var0);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_vhu();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        long i = System.currentTimeMillis();
        if (!this.list.isEmpty() && mc.gameRenderer != null && mc.player != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                Vec3d vec3d = camera.getCameraPos();
                float f = var1.getTickDelta();
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                Quaternionf quaternionf = camera.getRotation();
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(quaternionf);
                Vector3f vector3f1 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(quaternionf);
                Vector3f vector3f2 = new Vector3f(0.0F, 0.0F, -1.0F).rotate(quaternionf);
                this.innerIb.priv_ihr();
                this.innerIb2.priv_ihr();
                this.innerLh.priv_nhs();
                this.innerIb3.priv_ihr();
                this.innerIb4.priv_ihr();
                this.priv_ohu();
                this.priv_ghu();
                float f1 = this.scale.getValue();
                boolean flagx = this.outline.getValue();
                float f2 = this.outlineSize.getValue();
                boolean flag1 = this.lighting.getValue();
                boolean flag2x = this.dashDots.getValue() || this.dashSegments.getValue();

                for (DashTrail.Inner_lf dashtrail$inner_lf : this.list) {
                    float f3 = dashtrail$inner_lf.priv_chs(i);
                    float f4 = priv_thv(f3);
                    if (!(f4 <= 0.015F)) {
                        Vec3d vec3d1 = dashtrail$inner_lf.priv_ths(f);
                        float f5 = (float)(vec3d1.x - vec3d.x);
                        float f6 = (float)(vec3d1.y - vec3d.y);
                        float f7 = (float)(vec3d1.z - vec3d.z);
                        if (!(f5 * vector3f2.x + f6 * vector3f2.y + f7 * vector3f2.z < -0.6F) && !(f5 * f5 + f6 * f6 + f7 * f7 > 9216.0F)) {
                            DashTrail.Data_nd dashtrail$data_nd = dashtrail$inner_lf.innerNc.priv_phs(i);
                            float[] afloat = this.map2.get(dashtrail$data_nd.id());
                            if (afloat != null) {
                                float f8 = 0.65F + 0.35F * f4;
                                float f9 = (float)dashtrail$data_nd.width() * 0.0033F * dashtrail$inner_lf.floatValue * f1 * f8;
                                float f10 = (float)dashtrail$data_nd.height() * 0.0033F * dashtrail$inner_lf.floatValue * f1 * f8;
                                if (flagx) {
                                    int j = (int)(255.0F * f4 * 0.9F);
                                    this.innerIb4
                                        .priv_vhr(
                                            f5,
                                            f6,
                                            f7,
                                            f9 + f2 * 2.0F,
                                            f10 + f2 * 2.0F,
                                            dashtrail$inner_lf.floatValue2,
                                            0xFF000000 | j << 16 | j << 8 | j,
                                            afloat
                                        );
                                }

                                this.innerIb3
                                    .priv_vhr(
                                        f5,
                                        f6,
                                        f7,
                                        f9,
                                        f10,
                                        dashtrail$inner_lf.floatValue2,
                                        ColorUtil.multAlpha(ColorUtil.interpolateColor(dashtrail$inner_lf.intValue3, -1, 0.2F), f4 * 0.95F),
                                        afloat
                                    );
                                if (flag1) {
                                    float f13 = (float)Math.sqrt((double)(f9 * f9 + f10 * f10));
                                    float f11 = f4 * 0.42F * this.bloomStrength.getValue();
                                    float f12 = 1.2F + this.bloomSize.getValue() * 2.4F;
                                    this.innerIb
                                        .priv_uhr(
                                            f5, f6, f7, f13 * f12, f13 * f12, 0.0F, ColorUtil.multAlpha(dashtrail$inner_lf.intValue3, Math.min(1.0F, f11))
                                        );
                                    this.innerIb
                                        .priv_uhr(
                                            f5,
                                            f6,
                                            f7,
                                            f13 * f12 * 2.2F,
                                            f13 * f12 * 2.2F,
                                            0.0F,
                                            ColorUtil.multAlpha(dashtrail$inner_lf.intValue3, Math.min(1.0F, f11 * 0.45F))
                                        );
                                }

                                if (flag2x) {
                                    this.priv_fhu(dashtrail$inner_lf, f5, f6, f7, f, f4, i);
                                }
                            }
                        }
                    }
                }

                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                if (this.innerIb.intValue > 0) {
                    priv_phu(immediate.getBuffer(FUNCTION.apply(IDENTIFIER)), this.innerIb, matrix4f, vector3f, vector3f1);
                }

                if (this.innerIb4.intValue > 0) {
                    priv_phu(immediate.getBuffer(FUNCTION_2.apply(IDENTIFIER_2)), this.innerIb4, matrix4f, vector3f, vector3f1);
                }

                if (this.innerIb3.intValue > 0) {
                    priv_phu(immediate.getBuffer(FUNCTION.apply(IDENTIFIER_2)), this.innerIb3, matrix4f, vector3f, vector3f1);
                }

                if (this.innerIb2.intValue > 0) {
                    priv_phu(immediate.getBuffer(FUNCTION.apply(IDENTIFIER_3)), this.innerIb2, matrix4f, vector3f, vector3f1);
                }

                if (this.innerLh.intValue > 0) {
                    VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

                    for (int k = 0; k < this.innerLh.intValue; k++) {
                        int l = k * 6;
                        vertexconsumer.vertex(matrix4f, this.innerLh.floatValues[l], this.innerLh.floatValues[l + 1], this.innerLh.floatValues[l + 2])
                            .color(this.innerLh.intValues[k]);
                        vertexconsumer.vertex(matrix4f, this.innerLh.floatValues[l + 3], this.innerLh.floatValues[l + 4], this.innerLh.floatValues[l + 5])
                            .color(this.innerLh.intValues[k] & 16777215);
                    }
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_vhu();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_nd(Identifier id, int width, int height) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ib {
        private static final int INT_VALUE = 10;
        private static final float[] FLOAT_VALUES = new float[]{0.0F, 0.0F, 1.0F, 1.0F};
        private float[] floatValues = new float[640];
        private int[] intValues = new int[64];
        private int intValue;

        private void priv_vhr(float var1, float var2, float var3, float var4, float var5, float var6, int var7, float[] var8) {
            if (this.intValue == this.intValues.length) {
                this.intValues = Arrays.copyOf(this.intValues, this.intValue * 2);
                this.floatValues = Arrays.copyOf(this.floatValues, this.floatValues.length * 2);
            }

            int i = this.intValue * 10;
            this.floatValues[i] = var1;
            this.floatValues[i + 1] = var2;
            this.floatValues[i + 2] = var3;
            this.floatValues[i + 3] = var4;
            this.floatValues[i + 4] = var5;
            this.floatValues[i + 5] = var6;
            this.floatValues[i + 6] = var8[0];
            this.floatValues[i + 7] = var8[1];
            this.floatValues[i + 8] = var8[2];
            this.floatValues[i + 9] = var8[3];
            this.intValues[this.intValue++] = var7;
        }

        private void priv_uhr(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
            this.priv_vhr(var1, var2, var3, var4, var5, var6, var7, FLOAT_VALUES);
        }

        private void priv_ihr() {
            this.intValue = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lf {
        private final int intValue;
        private final DashTrail.Inner_nc innerNc;
        private final long longValue = System.currentTimeMillis();
        private final int intValue2;
        private final int intValue3;
        private final float floatValue;
        private final boolean flag;
        private final List<DashTrail.Inner_lg> list = new ArrayList<>();
        private Vec3d vec3d;
        private Vec3d vec3d2;
        private Vec3d vec3d3;
        private float floatValue2;

        private Inner_lf(int var1, Vec3d var2, Vec3d var3, DashTrail.Inner_nc var4, int var5, int var6, float var7, boolean var8, Random var9) {
            this.intValue = var1;
            this.vec3d = var2;
            this.vec3d2 = var2;
            this.vec3d3 = var3;
            this.innerNc = var4;
            this.intValue2 = Math.max(1, var5);
            this.intValue3 = var6;
            this.floatValue = var7;
            this.flag = var8;
            this.floatValue2 = var9.nextFloat() * 360.0F;
            this.priv_hhs();
        }

        private float priv_chs(long var1) {
            return MathHelper.clamp((float)(var1 - this.longValue) / (float)this.intValue2, 0.0F, 1.0F);
        }

        private void priv_bhs(DashTrail.Inner_lf var1, Random var2, boolean var3, boolean var4, long var5) {
            this.vec3d2 = this.vec3d;
            Vec3d vec3dx = var1 != null ? var1.vec3d3 : this.vec3d3;
            this.vec3d3 = vec3dx.multiply(0.9523809523809523);
            double d0 = this.vec3d3.y < 0.0 ? 1.0 : 3.5;
            this.vec3d = this.vec3d.add(this.vec3d3.x * 5.0, this.vec3d3.y * 5.0 / d0, this.vec3d3.z * 5.0);
            this.priv_hhs();
            if (this.flag && (var3 || var4)) {
                if (this.list.size() < 5 && this.priv_chs(var5) < 0.3F && var2.nextInt(12) > 6) {
                    this.list.add(new DashTrail.Inner_lg(var2));
                }

                for (DashTrail.Inner_lg dashtrail$inner_lg : this.list) {
                    dashtrail$inner_lg.priv_xhs();
                }

                this.list.removeIf(DashTrail.Inner_lg::priv_uhs);
            } else {
                this.list.clear();
            }
        }

        private void priv_hhs() {
            double d0 = Math.sqrt(this.vec3d3.x * this.vec3d3.x + this.vec3d3.z * this.vec3d3.z);
            if (!(d0 < 0.004)) {
                float f = (float)Math.toDegrees(Math.atan2(this.vec3d3.z, this.vec3d3.x) - (Math.PI / 2));
                if (f < 0.0F) {
                    f += 360.0F;
                }

                this.floatValue2 = f - 60.0F;
            }
        }

        private boolean priv_jhs(long var1) {
            if (this.priv_chs(var1) < 1.0F) {
                return false;
            } else {
                for (DashTrail.Inner_lg dashtrail$inner_lg : this.list) {
                    if (!dashtrail$inner_lg.priv_uhs()) {
                        return false;
                    }
                }

                return true;
            }
        }

        private Vec3d priv_ths(float var1) {
            return this.vec3d2.lerp(this.vec3d, (double)MathHelper.clamp(var1, 0.0F, 1.0F));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lg {
        private final double doubleValue;
        private final double doubleValue2;
        private final double doubleValue3;
        private final long longValue = System.currentTimeMillis();
        private Vec3d vec3d = Vec3d.ZERO;
        private Vec3d vec3d2 = Vec3d.ZERO;

        private Inner_lg(Random var1) {
            this.doubleValue = var1.nextDouble() / 50.0;
            this.doubleValue2 = Math.toRadians(var1.nextDouble() * 360.0);
            this.doubleValue3 = Math.toRadians(-180.0 + var1.nextDouble() * 180.0);
        }

        private void priv_xhs() {
            this.vec3d2 = this.vec3d;
            this.vec3d = this.vec3d
                .add(
                    Math.sin(this.doubleValue2) * this.doubleValue,
                    Math.cos(this.doubleValue3) * this.doubleValue,
                    Math.cos(this.doubleValue2) * this.doubleValue
                );
        }

        private double priv_ihs(long var1) {
            return 1.0 - MathHelper.clamp((double)(var1 - this.longValue) / 1000.0, 0.0, 1.0);
        }

        private boolean priv_uhs() {
            return this.priv_ihs(System.currentTimeMillis()) <= 0.0;
        }

        private Vec3d priv_ehs(float var1) {
            return this.vec3d2.lerp(this.vec3d, (double)MathHelper.clamp(var1, 0.0F, 1.0F));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lh {
        private float[] floatValues = new float[192];
        private int[] intValues = new int[32];
        private int intValue;

        private void priv_yhs(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
            if (this.intValue == this.intValues.length) {
                this.intValues = Arrays.copyOf(this.intValues, this.intValue * 2);
                this.floatValues = Arrays.copyOf(this.floatValues, this.floatValues.length * 2);
            }

            int i = this.intValue * 6;
            this.floatValues[i] = var1;
            this.floatValues[i + 1] = var2;
            this.floatValues[i + 2] = var3;
            this.floatValues[i + 3] = var4;
            this.floatValues[i + 4] = var5;
            this.floatValues[i + 5] = var6;
            this.intValues[this.intValue++] = var7;
        }

        private void priv_nhs() {
            this.intValue = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_nc {
        private final DashTrail.Data_nd[] dataNds;
        private final long longValue;
        private final long longValue2;

        private Inner_nc(DashTrail.Data_nd[] var1, long var2, long var4) {
            this.dataNds = var1;
            this.longValue = var2;
            this.longValue2 = Math.max(1L, var4);
        }

        private static DashTrail.Inner_nc priv_fhs(Random var0, long var1) {
            return var0.nextInt(100) > 40
                ? new DashTrail.Inner_nc(DashTrail.DATA_NDS_2[var0.nextInt(DashTrail.DATA_NDS_2.length)], System.currentTimeMillis(), var1)
                : new DashTrail.Inner_nc(new DashTrail.Data_nd[]{DashTrail.DATA_NDS[var0.nextInt(DashTrail.DATA_NDS.length)]}, System.currentTimeMillis(), var1);
        }

        private DashTrail.Data_nd priv_phs(long var1) {
            if (this.dataNds.length <= 1) {
                return this.dataNds[0];
            } else {
                long i = Math.max(0L, var1 - this.longValue);
                int j = MathHelper.clamp((int)((float)i / (float)this.longValue2 * (float)this.dataNds.length), 0, this.dataNds.length - 1);
                return this.dataNds[j];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ny extends NativeImageBackedTexture {
        private Inner_ny(NativeImage var1) {
            super(DashTrail.IDENTIFIER_2::toString, var1);
            this.sampler = RenderSystem.getSamplerCache()
                .get(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.NEAREST, FilterMode.NEAREST, false);
        }
    }
}
