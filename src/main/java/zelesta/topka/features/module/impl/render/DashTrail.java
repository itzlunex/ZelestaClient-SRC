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
    private static final Identifier SOFT_BLOOM = Identifier.of("zelesta", "dash_trail/soft_bloom");
    private static final Identifier ATLAS = Identifier.of("zelesta", "dash_trail/atlas");
    private static final int INT_VALUE_105 = 1024;
    private static final int INT_VALUE_106 = 2;
    private static final Logger LOGGER_3 = LoggerFactory.getLogger("DashTrail");
    private static final int INT_VALUE_107 = 128;
    private static final float FLOAT_VALUE_47 = 1.5F;
    private static final float FLOAT_VALUE_48 = 0.9F;
    private static final Identifier IDENTIFIER_3 = textureId("dashbloom.png");
    private static final float FLOAT_VALUE_49 = 0.0033F;
    private static final double DOUBLE_VALUE_105 = 0.08;
    private static final int INT_VALUE_108 = 600;
    private static final double DOUBLE_VALUE_106 = 0.004;
    private static final int INT_VALUE_109 = 5;
    private static final float FLOAT_VALUE_50 = 96.0F;
    private static final float FLOAT_VALUE_51 = 0.42F;
    private static final float FLOAT_VALUE_52 = 36.0F;
    private static final DashTrail.Data_nd[] DATA_NDS = new DashTrail.Data_nd[]{
        loadFrame(1, 48, 48),
        loadFrame(2, 48, 48),
        loadFrame(3, 48, 48),
        loadFrame(4, 96, 48),
        loadFrame(5, 96, 48),
        loadFrame(6, 96, 48),
        loadFrame(7, 96, 48),
        loadFrame(8, 96, 48),
        loadFrame(9, 96, 48),
        loadFrame(10, 96, 48),
        loadFrame(11, 96, 48),
        loadFrame(12, 96, 48),
        loadFrame(13, 96, 96),
        loadFrame(14, 96, 96),
        loadFrame(15, 96, 96),
        loadFrame(16, 96, 96),
        loadFrame(17, 44, 48),
        loadFrame(18, 44, 48),
        loadFrame(19, 44, 48),
        loadFrame(20, 44, 48),
        loadFrame(21, 44, 48)
    };
    private static final DashTrail.Data_nd[][] DATA_NDS_2 = new DashTrail.Data_nd[][]{
        loadGroupFrames(1, 11, 144, 48), loadGroupFrames(2, 23, 48, 48), loadGroupFrames(3, 32, 96, 48), loadGroupFrames(4, 16, 48, 48), loadGroupFrames(5, 32, 48, 48)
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
    private final Random random6 = new Random(1234567891L);
    private final List<DashTrail.Inner_lf> list14 = new ArrayList<>();
    private final Map<Integer, Vec3d> map21 = new HashMap<>();
    private final Set<Integer> set11 = new HashSet<>();
    private final BufferAllocator bufferAllocator14 = new BufferAllocator(262144);
    private final DashTrail.Inner_ib innerIb = new DashTrail.Inner_ib();
    private final DashTrail.Inner_ib innerIb2 = new DashTrail.Inner_ib();
    private final DashTrail.Inner_lh innerLh = new DashTrail.Inner_lh();
    private final DashTrail.Inner_ib innerIb3 = new DashTrail.Inner_ib();
    private final DashTrail.Inner_ib innerIb4 = new DashTrail.Inner_ib();
    private final Map<Identifier, float[]> map22 = new HashMap<>();
    private boolean flag128;
    private boolean flag129;
    private int intValue110;
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
    private static final BlendFunction BLEND_FUNCTION_2 = new BlendFunction(
        SourceFactor.ZERO, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ZERO, DestFactor.ONE
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("zelesta", "pipeline/dash_trail_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("zelesta", "pipeline/dash_trail_outline"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION_2)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_5 = RenderPipelines.register(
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
        id -> RenderLayer.of(
                "zelesta:dashtrail_glow", RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", id).expectedBufferSize(16384).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = Util.memoize(
        id -> RenderLayer.of(
                "zelesta:dashtrail_outline", RenderSetup.builder(RENDER_PIPELINE_4).texture("Sampler0", id).expectedBufferSize(16384).build()
            )
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "zelesta:dashtrail_lines", RenderSetup.builder(RENDER_PIPELINE_5).expectedBufferSize(8192).build()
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

    private void clearTrails() {
        this.list14.clear();
        this.map21.clear();
        this.set11.clear();
    }

    private void loadTextures() {
        if (!this.flag128) {
            this.flag128 = true;
            NativeImage nativeImage = new NativeImage(1024, 1024, true);
            int i = 0;
            int j = 0;
            int k = 0;
            ArrayList<DashTrail.Data_nd> list = new ArrayList<>(Arrays.asList(DATA_NDS));

            for (DashTrail.Data_nd[] data_nds : DATA_NDS_2) {
                list.addAll(Arrays.asList(data_nds));
            }

            for (DashTrail.Data_nd data : list) {
                try (InputStream input = mc.getResourceManager().open(data.id())) {
                    NativeImage nativeImage2 = NativeImage.read(input);

                    try {
                        int width = nativeImage2.getWidth();
                        int height = nativeImage2.getHeight();
                        if (i + width > 1024) {
                            i = 0;
                            j += k + 2;
                            k = 0;
                        }

                        if (j + height > 1024) {
                            LOGGER_3.warn("Dash trail atlas is full, skipping {}", data.id());
                        } else {
                            nativeImage2.copyRect(nativeImage, 0, 0, i, j, width, height, false, false);
                            this.map22
                                .put(
                                    data.id(),
                                    new float[]{(float)i / 1024.0F, (float)j / 1024.0F, (float)(i + width) / 1024.0F, (float)(j + height) / 1024.0F}
                                );
                            i += width + 2;
                            k = Math.max(k, height);
                        }
                    } catch (Throwable throwable) {
                        if (nativeImage2 != null) {
                            try {
                                nativeImage2.close();
                            } catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }

                        throw throwable;
                    }

                    if (nativeImage2 != null) {
                        nativeImage2.close();
                    }
                } catch (IOException ioException) {
                    LOGGER_3.warn("Dash trail texture {} failed to load", data.id(), ioException);
                }
            }

            mc.getTextureManager().registerTexture(ATLAS, new DashTrail.Inner_ny(nativeImage));
        }
    }

    private void renderDots(DashTrail.Inner_lf inner, float deltaX, float deltaY, float deltaZ, float tickDelta, float var6, long now) {
        boolean dashDots = this.dashDots.getValue();
        boolean dashSegments = this.dashSegments.getValue();

        for (DashTrail.Inner_lg inner2 : inner.list) {
            float f = easeInOutQuad((float)inner2.remaining(now) * var6);
            if (!(f <= 0.01F)) {
                Vec3d vec = inner2.interpolatedPosition(tickDelta);
                float x = (float)vec.x;
                float y = (float)vec.y;
                float z = (float)vec.z;
                int i = ColorUtil.multAlpha(ColorUtil.interpolateColor(inner.from, -1, 0.45F), f * 0.75F);
                if (dashDots) {
                    float f4 = 0.052F + 0.065F * f;
                    this.innerIb2.add(deltaX + x, deltaY + y, deltaZ + z, f4, f4, 0.0F, i);
                    this.innerIb2.add(deltaX - x, deltaY - y, deltaZ - z, f4, f4, 0.0F, i);
                }

                if (dashSegments) {
                    this.innerLh.add(deltaX + x, deltaY + y, deltaZ + z, deltaX - x, deltaY - y, deltaZ - z, i);
                }
            }
        }
    }

    private static void renderRibbon(VertexConsumer buffer, DashTrail.Inner_ib inner, Matrix4f positionMatrix, Vector3f vector3f, Vector3f vector3f2) {
        for (int i = 0; i < inner.intValue; i++) {
            int j = i * 10;
            float f = inner.floatValues[j + 3];
            float f1 = inner.floatValues[j + 4];
            int k = inner.intValues[i];
            if (!(f <= 0.001F) && !(f1 <= 0.001F) && (k >>> 24 & 0xFF) > 0) {
                float f2 = inner.floatValues[j];
                float f3 = inner.floatValues[j + 1];
                float f4 = inner.floatValues[j + 2];
                float f5 = f * 0.5F;
                float f6 = f1 * 0.5F;
                float f7 = (float)Math.toRadians((double)inner.floatValues[j + 5]);
                float cos = MathHelper.cos((double)f7);
                float sin = MathHelper.sin((double)f7);
                int l = k >>> 24 & 0xFF;
                int i1 = k >> 16 & 0xFF;
                int j1 = k >> 8 & 0xFF;
                int k1 = k & 0xFF;
                float f10 = inner.floatValues[j + 6];
                float f11 = inner.floatValues[j + 7];
                float f12 = inner.floatValues[j + 8];
                float f13 = inner.floatValues[j + 9];
                putBillboard(buffer, positionMatrix, vector3f, vector3f2, f2, f3, f4, -f5, -f6, cos, sin, f10, f11, i1, j1, k1, l);
                putBillboard(buffer, positionMatrix, vector3f, vector3f2, f2, f3, f4, -f5, f6, cos, sin, f10, f13, i1, j1, k1, l);
                putBillboard(buffer, positionMatrix, vector3f, vector3f2, f2, f3, f4, f5, f6, cos, sin, f12, f13, i1, j1, k1, l);
                putBillboard(buffer, positionMatrix, vector3f, vector3f2, f2, f3, f4, f5, -f6, cos, sin, f12, f11, i1, j1, k1, l);
            }
        }
    }

    private void trackPlayer(PlayerEntity player) {
        Vec3d entityPos = player.getEntityPos();
        Vec3d vec = this.map21.put(player.getId(), entityPos);
        if (vec != null) {
            Vec3d vec2 = entityPos.subtract(vec);
            double length = Math.sqrt(vec2.x * vec2.x + vec2.z * vec2.z);
            if (!(length < 0.08) && !(vec2.lengthSquared() > 36.0)) {
                int clamped = MathHelper.clamp((int)(vec2.length() / 0.12), 1, 8);
                boolean flagx = this.dashSegments.getValue() || this.dashDots.getValue();

                for (int j = 0; j < clamped; j++) {
                    float f = clamped == 1 ? 0.0F : (float)j / (float)clamped;
                    this.spawnSegment(entityPos, vec2, f, flagx, player.getId());
                }

                this.trimSegments();
            }
        }
    }

    private static float easeInOutQuad(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        return clamped <= 0.5F ? 2.0F * clamped * clamped : 1.0F - (float)Math.pow((double)(-2.0F * clamped + 2.0F), 2.0) / 2.0F;
    }

    private static void putBillboard(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vector3f vector3f,
        Vector3f vector3f2,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float cos,
        float sin,
        float var11,
        float var12,
        int var13,
        int var14,
        int var15,
        int var16
    ) {
        float f = var7 * cos - var8 * sin;
        float f1 = var7 * sin + var8 * cos;
        buffer.vertex(positionMatrix, var4 + vector3f.x * f + vector3f2.x * f1, var5 + vector3f.y * f + vector3f2.y * f1, var6 + vector3f.z * f + vector3f2.z * f1)
            .texture(var11, var12)
            .color(var13, var14, var15, var16);
    }

    private void removeExpired() {
        long now = System.currentTimeMillis();
        boolean dashSegments = this.dashSegments.getValue();
        boolean dashDots = this.dashDots.getValue();

        for (int j = 0; j < this.list14.size(); j++) {
            DashTrail.Inner_lf inner = this.list14.get(j);
            DashTrail.Inner_lf inner2 = this.motionSmoothing.getValue()
                    && j + 1 < this.list14.size()
                    && this.list14.get(j + 1).id2 == inner.id2
                ? this.list14.get(j + 1)
                : null;
            inner.linkTo(inner2, this.random6, dashSegments, dashDots, now);
        }

        this.list14.removeIf(inner -> inner.isFinished(now));
        this.trimSegments();
    }

    private static float fadeInOut(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        return smoothStep(0.0F, 0.08F, clamped) * (1.0F - smoothStep(0.3F, 1.0F, clamped));
    }

    private void spawnSegment(Vec3d entityPos, Vec3d vec, float var3, boolean var4, int id) {
        double d0 = entityPos.x - vec.x * (double)var3 + (this.random6.nextDouble() * 0.16 - 0.08);
        double d1 = entityPos.y - vec.y * (double)var3 + (double)this.height.getValue().floatValue() + 0.25 * this.random6.nextDouble();
        double d2 = entityPos.z - vec.z * (double)var3 + (this.random6.nextDouble() * 0.16 - 0.08);
        Vec3d vec2 = new Vec3d(d0, d1, d2);
        Vec3d vec3 = vec.multiply(0.04);
        DashTrail.Inner_nc random = DashTrail.Inner_nc.createRandom(this.random6, (long)this.randomLifetime());
        int randomLifetime = this.randomLifetime();
        float f = 0.88F + this.random6.nextFloat() * 0.32F;
        this.list14.add(new DashTrail.Inner_lf(id, vec2, vec3, random, randomLifetime, this.nextColor(), f, var4, this.random6));
    }

    private boolean isValidPlayer(PlayerEntity player) {
        if (player == null || !player.isAlive()) {
            return false;
        } else if (player != mc.player) {
            double squaredDistance = mc.player.squaredDistanceTo(player);
            double maxDistance = (double)this.maxDistance.getValue().floatValue();
            if (squaredDistance > maxDistance * maxDistance) {
                return false;
            } else {
                boolean isFriend = Client.get().friendManager().isFriend(player.getName().getString());
                return isFriend ? this.friends.getValue() : this.players.getValue();
            }
        } else {
            return !this.self.getValue() ? false : this.firstPerson.getValue() || !mc.options.getPerspective().isFirstPerson();
        }
    }

    private void createGlowTexture() {
        if (!this.flag129) {
            NativeImage nativeImage = new NativeImage(128, 128, false);

            for (int i = 0; i < 128; i++) {
                for (int j = 0; j < 128; j++) {
                    float f = ((float)j + 0.5F) / 128.0F * 2.0F - 1.0F;
                    float f1 = ((float)i + 0.5F) / 128.0F * 2.0F - 1.0F;
                    float f2 = (float)Math.pow((double)Math.max(0.0F, 1.0F - (float)Math.sqrt((double)(f * f + f1 * f1))), 1.5);
                    int clamped = MathHelper.clamp((int)(f2 * 255.0F), 0, 255);
                    nativeImage.setColorArgb(j, i, 0xFF000000 | clamped << 16 | clamped << 8 | clamped);
                }
            }

            mc.getTextureManager().registerTexture(SOFT_BLOOM, new NativeImageBackedTexture(SOFT_BLOOM::toString, nativeImage));
            this.flag129 = true;
        }
    }

    private void trimSegments() {
        int i = this.list14.size() - 600;
        if (i > 0) {
            this.list14.subList(0, i).clear();
        }
    }

    private int randomLifetime() {
        return Math.round((float)(550 + this.random6.nextInt(280)) * this.dashLength.getValue());
    }

    private static float smoothStep(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static DashTrail.Data_nd[] loadGroupFrames(int var0, int var1, int width, int height) {
        DashTrail.Data_nd[] data_nds = new DashTrail.Data_nd[var1];

        for (int i = 0; i < var1; i++) {
            data_nds[i] = new DashTrail.Data_nd(textureId("dashcubics/group_dashs/group" + var0 + "/dashcubic" + (i + 1) + ".png"), width, height);
        }

        return data_nds;
    }

    private static int shiftHue(int visualColor, int var1) {
        float[] afloat = Color.RGBtoHSB(visualColor >> 16 & 0xFF, visualColor >> 8 & 0xFF, visualColor & 0xFF, null);
        int i = Color.HSBtoRGB(afloat[0], Math.min(1.0F, afloat[1] * 1.05F), afloat[2] * 0.72F);
        float progress = Math.abs((float)var1 % 36.0F / 36.0F * 2.0F - 1.0F);
        return ColorUtil.interpolateColor(visualColor | 0xFF000000, i | 0xFF000000, progress);
    }

    private static DashTrail.Data_nd loadFrame(int var0, int width, int height) {
        return new DashTrail.Data_nd(textureId("dashcubics/dashcubic" + var0 + ".png"), width, height);
    }

    private int nextColor() {
        int i = this.intValue110++;
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Random Palette" -> Color.getHSBColor(this.random6.nextFloat(), 0.9F, 1.0F).getRGB();
            case "Custom" -> shiftHue(this.customColor.getValue(), i);
            case "Rainbow" -> Color.getHSBColor(
                ((float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.getValue() + (float)i * 0.012F) % 1.0F, 0.85F, 1.0F
            )
            .getRGB();
            default -> shiftHue(GlassTheme.getVisualColor(), i);
        };
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            if (!this.self.getValue() && !this.players.getValue() && !this.friends.getValue()) {
                this.map21.clear();
            } else {
                this.set11.clear();

                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (this.isValidPlayer(player)) {
                        this.set11.add(player.getId());
                        this.trackPlayer(player);
                    }
                }

                this.map21.keySet().removeIf(var1x -> !this.set11.contains(var1x));
            }

            this.removeExpired();
        } else {
            this.list14.clear();
            this.map21.clear();
        }
    }

    private static Identifier textureId(String text) {
        return Identifier.of("zelesta", "textures/dashtrail/" + text);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearTrails();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        long now = System.currentTimeMillis();
        if (!this.list14.isEmpty() && mc.gameRenderer != null && mc.player != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                Vec3d cameraPos = camera.getCameraPos();
                float tickDelta = renderEvent.getTickDelta();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                Quaternionf rotation = camera.getRotation();
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(rotation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(rotation);
                Vector3f vector3f3 = new Vector3f(0.0F, 0.0F, -1.0F).rotate(rotation);
                this.innerIb.clear();
                this.innerIb2.clear();
                this.innerLh.clear();
                this.innerIb3.clear();
                this.innerIb4.clear();
                this.createGlowTexture();
                this.loadTextures();
                float scale = this.scale.getValue();
                boolean outline = this.outline.getValue();
                float outlineSize = this.outlineSize.getValue();
                boolean lighting = this.lighting.getValue();
                boolean flag2x = this.dashDots.getValue() || this.dashSegments.getValue();

                for (DashTrail.Inner_lf inner : this.list14) {
                    float f3 = inner.progress(now);
                    float f4 = fadeInOut(f3);
                    if (!(f4 <= 0.015F)) {
                        Vec3d vec = inner.interpolatedPosition(tickDelta);
                        float deltaX = (float)(vec.x - cameraPos.x);
                        float deltaY = (float)(vec.y - cameraPos.y);
                        float deltaZ = (float)(vec.z - cameraPos.z);
                        if (!(deltaX * vector3f3.x + deltaY * vector3f3.y + deltaZ * vector3f3.z < -0.6F) && !(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ > 9216.0F)) {
                            DashTrail.Data_nd data = inner.random.currentFrame(now);
                            float[] afloat = this.map22.get(data.id());
                            if (afloat != null) {
                                float f8 = 0.65F + 0.35F * f4;
                                float f9 = (float)data.width() * 0.0033F * inner.floatValue * scale * f8;
                                float f10 = (float)data.height() * 0.0033F * inner.floatValue * scale * f8;
                                if (outline) {
                                    int j = (int)(255.0F * f4 * 0.9F);
                                    this.innerIb4
                                        .add(
                                            deltaX,
                                            deltaY,
                                            deltaZ,
                                            f9 + outlineSize * 2.0F,
                                            f10 + outlineSize * 2.0F,
                                            inner.floatValue2,
                                            0xFF000000 | j << 16 | j << 8 | j,
                                            afloat
                                        );
                                }

                                this.innerIb3
                                    .add(
                                        deltaX,
                                        deltaY,
                                        deltaZ,
                                        f9,
                                        f10,
                                        inner.floatValue2,
                                        ColorUtil.multAlpha(ColorUtil.interpolateColor(inner.from, -1, 0.2F), f4 * 0.95F),
                                        afloat
                                    );
                                if (lighting) {
                                    float length = (float)Math.sqrt((double)(f9 * f9 + f10 * f10));
                                    float f11 = f4 * 0.42F * this.bloomStrength.getValue();
                                    float f12 = 1.2F + this.bloomSize.getValue() * 2.4F;
                                    this.innerIb
                                        .add(
                                            deltaX, deltaY, deltaZ, length * f12, length * f12, 0.0F, ColorUtil.multAlpha(inner.from, Math.min(1.0F, f11))
                                        );
                                    this.innerIb
                                        .add(
                                            deltaX,
                                            deltaY,
                                            deltaZ,
                                            length * f12 * 2.2F,
                                            length * f12 * 2.2F,
                                            0.0F,
                                            ColorUtil.multAlpha(inner.from, Math.min(1.0F, f11 * 0.45F))
                                        );
                                }

                                if (flag2x) {
                                    this.renderDots(inner, deltaX, deltaY, deltaZ, tickDelta, f4, now);
                                }
                            }
                        }
                    }
                }

                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator14);
                if (this.innerIb.intValue > 0) {
                    renderRibbon(consumers.getBuffer(FUNCTION.apply(SOFT_BLOOM)), this.innerIb, positionMatrix, vector3f, vector3f2);
                }

                if (this.innerIb4.intValue > 0) {
                    renderRibbon(consumers.getBuffer(FUNCTION_2.apply(ATLAS)), this.innerIb4, positionMatrix, vector3f, vector3f2);
                }

                if (this.innerIb3.intValue > 0) {
                    renderRibbon(consumers.getBuffer(FUNCTION.apply(ATLAS)), this.innerIb3, positionMatrix, vector3f, vector3f2);
                }

                if (this.innerIb2.intValue > 0) {
                    renderRibbon(consumers.getBuffer(FUNCTION.apply(IDENTIFIER_3)), this.innerIb2, positionMatrix, vector3f, vector3f2);
                }

                if (this.innerLh.intValue2 > 0) {
                    VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_2);

                    for (int k = 0; k < this.innerLh.intValue2; k++) {
                        int l = k * 6;
                        buffer.vertex(positionMatrix, this.innerLh.floatValues2[l], this.innerLh.floatValues2[l + 1], this.innerLh.floatValues2[l + 2])
                            .color(this.innerLh.intValues2[k]);
                        buffer.vertex(positionMatrix, this.innerLh.floatValues2[l + 3], this.innerLh.floatValues2[l + 4], this.innerLh.floatValues2[l + 5])
                            .color(this.innerLh.intValues2[k] & 16777215);
                    }
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearTrails();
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

        private void add(float deltaX, float deltaY, float deltaZ, float var4, float var5, float var6, int var7, float[] var8) {
            if (this.intValue == this.intValues.length) {
                this.intValues = Arrays.copyOf(this.intValues, this.intValue * 2);
                this.floatValues = Arrays.copyOf(this.floatValues, this.floatValues.length * 2);
            }

            int i = this.intValue * 10;
            this.floatValues[i] = deltaX;
            this.floatValues[i + 1] = deltaY;
            this.floatValues[i + 2] = deltaZ;
            this.floatValues[i + 3] = var4;
            this.floatValues[i + 4] = var5;
            this.floatValues[i + 5] = var6;
            this.floatValues[i + 6] = var8[0];
            this.floatValues[i + 7] = var8[1];
            this.floatValues[i + 8] = var8[2];
            this.floatValues[i + 9] = var8[3];
            this.intValues[this.intValue++] = var7;
        }

        private void add(float deltaX, float deltaY, float deltaZ, float var4, float var5, float var6, int var7) {
            this.add(deltaX, deltaY, deltaZ, var4, var5, var6, var7, FLOAT_VALUES);
        }

        private void clear() {
            this.intValue = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lf {
        private final int id2;
        private final DashTrail.Inner_nc random;
        private final long lastTime = System.currentTimeMillis();
        private final int randomLifetime;
        private final int from;
        private final float floatValue;
        private final boolean flag;
        private final List<DashTrail.Inner_lg> list = new ArrayList<>();
        private Vec3d vec3d;
        private Vec3d vec3d2;
        private Vec3d vec3d3;
        private float floatValue2;

        private Inner_lf(int id, Vec3d vec, Vec3d vec2, DashTrail.Inner_nc random, int randomLifetime, int from, float var7, boolean var8, Random random2) {
            this.id2 = id;
            this.vec3d = vec;
            this.vec3d2 = vec;
            this.vec3d3 = vec2;
            this.random = random;
            this.randomLifetime = Math.max(1, randomLifetime);
            this.from = from;
            this.floatValue = var7;
            this.flag = var8;
            this.floatValue2 = random2.nextFloat() * 360.0F;
            this.updateYaw();
        }

        private float progress(long now) {
            return MathHelper.clamp((float)(now - this.lastTime) / (float)this.randomLifetime, 0.0F, 1.0F);
        }

        private void linkTo(DashTrail.Inner_lf inner, Random random, boolean dashSegments, boolean dashDots, long now) {
            this.vec3d2 = this.vec3d;
            Vec3d vec = inner != null ? inner.vec3d3 : this.vec3d3;
            this.vec3d3 = vec.multiply(0.9523809523809523);
            double d0 = this.vec3d3.y < 0.0 ? 1.0 : 3.5;
            this.vec3d = this.vec3d.add(this.vec3d3.x * 5.0, this.vec3d3.y * 5.0 / d0, this.vec3d3.z * 5.0);
            this.updateYaw();
            if (this.flag && (dashSegments || dashDots)) {
                if (this.list.size() < 5 && this.progress(now) < 0.3F && random.nextInt(12) > 6) {
                    this.list.add(new DashTrail.Inner_lg(random));
                }

                for (DashTrail.Inner_lg inner2 : this.list) {
                    inner2.tick();
                }

                this.list.removeIf(DashTrail.Inner_lg::isExpired);
            } else {
                this.list.clear();
            }
        }

        private void updateYaw() {
            double length = Math.sqrt(this.vec3d3.x * this.vec3d3.x + this.vec3d3.z * this.vec3d3.z);
            if (!(length < 0.004)) {
                float f = (float)Math.toDegrees(Math.atan2(this.vec3d3.z, this.vec3d3.x) - (Math.PI / 2));
                if (f < 0.0F) {
                    f += 360.0F;
                }

                this.floatValue2 = f - 60.0F;
            }
        }

        private boolean isFinished(long now) {
            if (this.progress(now) < 1.0F) {
                return false;
            } else {
                for (DashTrail.Inner_lg inner : this.list) {
                    if (!inner.isExpired()) {
                        return false;
                    }
                }

                return true;
            }
        }

        private Vec3d interpolatedPosition(float tickDelta) {
            return this.vec3d2.lerp(this.vec3d, (double)MathHelper.clamp(tickDelta, 0.0F, 1.0F));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lg {
        private final double doubleValue;
        private final double doubleValue2;
        private final double doubleValue3;
        private final long lastTime2 = System.currentTimeMillis();
        private Vec3d zero = Vec3d.ZERO;
        private Vec3d zero2 = Vec3d.ZERO;

        private Inner_lg(Random random) {
            this.doubleValue = random.nextDouble() / 50.0;
            this.doubleValue2 = Math.toRadians(random.nextDouble() * 360.0);
            this.doubleValue3 = Math.toRadians(-180.0 + random.nextDouble() * 180.0);
        }

        private void tick() {
            this.zero2 = this.zero;
            this.zero = this.zero
                .add(
                    Math.sin(this.doubleValue2) * this.doubleValue,
                    Math.cos(this.doubleValue3) * this.doubleValue,
                    Math.cos(this.doubleValue2) * this.doubleValue
                );
        }

        private double remaining(long now) {
            return 1.0 - MathHelper.clamp((double)(now - this.lastTime2) / 1000.0, 0.0, 1.0);
        }

        private boolean isExpired() {
            return this.remaining(System.currentTimeMillis()) <= 0.0;
        }

        private Vec3d interpolatedPosition(float tickDelta) {
            return this.zero2.lerp(this.zero, (double)MathHelper.clamp(tickDelta, 0.0F, 1.0F));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lh {
        private float[] floatValues2 = new float[192];
        private int[] intValues2 = new int[32];
        private int intValue2;

        private void add(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
            if (this.intValue2 == this.intValues2.length) {
                this.intValues2 = Arrays.copyOf(this.intValues2, this.intValue2 * 2);
                this.floatValues2 = Arrays.copyOf(this.floatValues2, this.floatValues2.length * 2);
            }

            int i = this.intValue2 * 6;
            this.floatValues2[i] = var1;
            this.floatValues2[i + 1] = var2;
            this.floatValues2[i + 2] = var3;
            this.floatValues2[i + 3] = var4;
            this.floatValues2[i + 4] = var5;
            this.floatValues2[i + 5] = var6;
            this.intValues2[this.intValue2++] = var7;
        }

        private void clear() {
            this.intValue2 = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_nc {
        private final DashTrail.Data_nd[] dataNds;
        private final long lastTime3;
        private final long randomLifetime2;

        private Inner_nc(DashTrail.Data_nd[] dataNds, long lastTime, long randomLifetime) {
            this.dataNds = dataNds;
            this.lastTime3 = lastTime;
            this.randomLifetime2 = Math.max(1L, randomLifetime);
        }

        private static DashTrail.Inner_nc createRandom(Random random, long randomLifetime) {
            return random.nextInt(100) > 40
                ? new DashTrail.Inner_nc(DashTrail.DATA_NDS_2[random.nextInt(DashTrail.DATA_NDS_2.length)], System.currentTimeMillis(), randomLifetime)
                : new DashTrail.Inner_nc(new DashTrail.Data_nd[]{DashTrail.DATA_NDS[random.nextInt(DashTrail.DATA_NDS.length)]}, System.currentTimeMillis(), randomLifetime);
        }

        private DashTrail.Data_nd currentFrame(long now) {
            if (this.dataNds.length <= 1) {
                return this.dataNds[0];
            } else {
                long elapsed = Math.max(0L, now - this.lastTime3);
                int clamped = MathHelper.clamp((int)((float)elapsed / (float)this.randomLifetime2 * (float)this.dataNds.length), 0, this.dataNds.length - 1);
                return this.dataNds[clamped];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ny extends NativeImageBackedTexture {
        private Inner_ny(NativeImage nativeImage) {
            super(DashTrail.ATLAS::toString, nativeImage);
            this.sampler = RenderSystem.getSamplerCache()
                .get(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.NEAREST, FilterMode.NEAREST, false);
        }
    }
}
