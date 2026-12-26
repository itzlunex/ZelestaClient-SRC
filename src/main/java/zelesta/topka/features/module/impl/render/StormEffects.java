package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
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
    name = "Storm Effects",
    desc = "Replaces lightning and adds cosmetic strikes in any weather",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class StormEffects extends Module {
    public final ModeSetting style = new ModeSetting(this, "Style", "Realistic", "Column", "Spear");
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Violet", "Blue", "Custom");
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -5010177).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting duration = new NumberSetting(this, "Duration", 1.0F, 0.5F, 3.0F, 0.1F);
    public final NumberSetting thickness = new NumberSetting(this, "Thickness", 1.0F, 0.4F, 3.0F, 0.05F);
    public final BooleanSetting hideVanilla = new BooleanSetting(this, "Hide vanilla bolt", true);
    public final BooleanSetting ambience = new BooleanSetting(this, "Ambience strikes", true);
    private static final float FLOAT_VALUE = 96.0F;
    private static final float FLOAT_VALUE_2 = 0.18F;
    private static final float FLOAT_VALUE_3 = 1.6F;
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "storm_bolt",
        RenderSetup.builder(
                RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                        .withLocation(Identifier.of("client", "pipeline/storm_bolt"))
                        .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                        .withCull(false)
                        .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withBlend(BlendFunction.LIGHTNING)
                        .build()
                )
            )
            .translucent()
            .expectedBufferSize(131072)
            .build()
    );
    private final List<StormEffects.Data_lo> list = new ArrayList<>();
    private final Set<Integer> set = new HashSet<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(131072);
    private final Random random = new Random();
    private long longValue;

    public static StormEffects get() {
        return Modules.get(StormEffects.class);
    }

    private static List<float[]> priv_xjp(Random var0, float[] var1, float[] var2, int var3, float var4) {
        ArrayList arraylist = new ArrayList();
        arraylist.add(var1);
        arraylist.add(var2);
        float f = var4;

        for (int i = 0; i < var3; i++) {
            ArrayList arraylist1 = new ArrayList();

            for (int j = 0; j < arraylist.size() - 1; j++) {
                float[] afloat = (float[])arraylist.get(j);
                float[] afloat1 = (float[])arraylist.get(j + 1);
                arraylist1.add(afloat);
                arraylist1.add(
                    new float[]{
                        (afloat[0] + afloat1[0]) * 0.5F + (var0.nextFloat() - 0.5F) * f,
                        (afloat[1] + afloat1[1]) * 0.5F + (var0.nextFloat() - 0.5F) * f * 0.25F,
                        (afloat[2] + afloat1[2]) * 0.5F + (var0.nextFloat() - 0.5F) * f
                    }
                );
            }

            arraylist1.add((float[])arraylist.get(arraylist.size() - 1));
            arraylist = arraylist1;
            f *= 0.55F;
        }

        return arraylist;
    }

    private void priv_zjp() {
        if (this.ambience.getValue() && mc.world.getDimension().hasSkyLight() && !mc.world.getDimension().hasCeiling()) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera.isReady()) {
                long i = System.currentTimeMillis();
                if (this.longValue == 0L) {
                    this.longValue = i + 1500L;
                }

                if (i >= this.longValue) {
                    double d0 = Math.toRadians((double)camera.getYaw() + this.random.nextDouble(-18.0, 18.0));
                    double d1 = this.random.nextDouble(20.0, 36.0);
                    Vec3d vec3d = camera.getCameraPos();
                    int j = MathHelper.floor(vec3d.x - Math.sin(d0) * d1);
                    int k = MathHelper.floor(vec3d.z + Math.cos(d0) * d1);
                    if (!mc.world.isChunkLoaded(j >> 4, k >> 4)) {
                        this.longValue = i + 500L;
                    } else {
                        this.longValue = i + 4000L + (long)this.random.nextInt(9000);
                        int l = mc.world.getTopY(Type.MOTION_BLOCKING, j, k);
                        Vec3d vec3d1 = new Vec3d((double)j + 0.5, (double)l, (double)k + 0.5);
                        this.priv_sjp(vec3d1, this.random.nextLong());
                        mc.world
                            .playSoundClient(
                                vec3d1.x,
                                vec3d1.y,
                                vec3d1.z,
                                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                                SoundCategory.WEATHER,
                                3.0F,
                                0.8F + this.random.nextFloat() * 0.2F,
                                true
                            );
                    }
                }
            }
        } else {
            this.longValue = 0L;
        }
    }

    private static void priv_gjp(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, int var6) {
        int i = var6 & 16777215;
        byte b0 = 24;

        for (int j = 0; j < b0; j++) {
            float f = (float) (Math.PI * 2) * (float)j / (float)b0;
            float f1 = (float) (Math.PI * 2) * (float)(j + 1) / (float)b0;
            var0.vertex(var1, var2, var3, var4).color(var6);
            var0.vertex(var1, var2 + MathHelper.cos((double)f) * var5, var3, var4 + MathHelper.sin((double)f) * var5).color(i);
            var0.vertex(var1, var2 + MathHelper.cos((double)f1) * var5, var3, var4 + MathHelper.sin((double)f1) * var5).color(i);
            var0.vertex(var1, var2, var3, var4).color(var6);
        }
    }

    private static void priv_fjp(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7, long var8) {
        if (!(var6 <= 0.01F)) {
            float f = 0.8F + 0.2F * MathHelper.sin((double)((float)var8 * 0.008F));
            float f1 = 0.45F;
            float f2 = 3.2F * var5 - 0.4F;
            float f3 = 1.0F * var5 - 0.4F;
            float f4 = -0.4F;
            float[][] afloat = new float[4][];

            for (int i = 0; i < 4; i++) {
                float f5 = (float)i * (float) (Math.PI / 2) + (float)var8 * 6.0E-4F;
                afloat[i] = new float[]{var2 + MathHelper.cos((double)f5) * f1, var3 + f3, var4 + MathHelper.sin((double)f5) * f1};
            }

            int l = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(var7, -1, 0.45F), Math.round(var6 * f * 140.0F));
            int i1 = ColorUtil.reAlphaInt(var7, Math.round(var6 * f * 90.0F));

            for (int j = 0; j < 4; j++) {
                float[] afloat1 = afloat[j];
                float[] afloat2 = afloat[(j + 1) % 4];
                int k = (j & 1) == 0 ? l : i1;
                var0.vertex(var1, var2, var3 + f2, var4).color(k);
                var0.vertex(var1, afloat1[0], afloat1[1], afloat1[2]).color(k);
                var0.vertex(var1, afloat2[0], afloat2[1], afloat2[2]).color(k);
                var0.vertex(var1, var2, var3 + f2, var4).color(k);
                var0.vertex(var1, var2, var3 + f4, var4).color(i1);
                var0.vertex(var1, afloat2[0], afloat2[1], afloat2[2]).color(i1);
                var0.vertex(var1, afloat1[0], afloat1[1], afloat1[2]).color(i1);
                var0.vertex(var1, var2, var3 + f4, var4).color(i1);
            }

            priv_gjp(var0, var1, var2, var3 + 0.04F, var4, 1.6F, ColorUtil.reAlphaInt(var7, Math.round(var6 * f * 120.0F)));
        }
    }

    private void priv_rjp() {
        this.list.clear();
        this.set.clear();
        this.longValue = 0L;
    }

    private int priv_ejp() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Blue" -> -8406785;
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.customColor.getValue();
            default -> -5010177;
        };
    }

    private static void priv_ojp(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float f3 = f1 * var4 - f2 * var3;
        float f4 = f2 * var2 - f * var4;
        float f5 = f * var3 - f1 * var2;
        float f6 = (float)Math.sqrt((double)(f3 * f3 + f4 * f4 + f5 * f5));
        if (!(f6 < 1.0E-5F)) {
            f3 = f3 / f6 * var8;
            f4 = f4 / f6 * var8;
            f5 = f5 / f6 * var8;
            int i = var9 & 16777215;
            var0.vertex(var1, var2 - f3, var3 - f4, var4 - f5).color(i);
            var0.vertex(var1, var2, var3, var4).color(var9);
            var0.vertex(var1, var5, var6, var7).color(var9);
            var0.vertex(var1, var5 - f3, var6 - f4, var7 - f5).color(i);
            var0.vertex(var1, var2, var3, var4).color(var9);
            var0.vertex(var1, var2 + f3, var3 + f4, var4 + f5).color(i);
            var0.vertex(var1, var5 + f3, var6 + f4, var7 + f5).color(i);
            var0.vertex(var1, var5, var6, var7).color(var9);
        }
    }

    private void priv_ijp(VertexConsumer var1, Matrix4f var2, long var3, int var5) {
        float f = 0.0F;

        for (StormEffects.Data_lo stormeffects$data_lo : this.list) {
            float f1 = (float)(var3 - stormeffects$data_lo.born()) / 1000.0F;
            if (!(f1 < 0.18F) && !(f1 > 0.78000003F)) {
                float f2 = (f1 - 0.18F) / 0.6F;
                f = Math.max(f, (1.0F - f2) * (1.0F - f2) * (0.65F + 0.35F * MathHelper.cos((double)(f2 * 40.0F))));
            }
        }

        if (!(f <= 0.01F)) {
            Camera camera = mc.gameRenderer.getCamera();
            float f10 = (float)Math.toRadians((double)camera.getYaw());
            float f11 = (float)Math.toRadians((double)camera.getPitch());
            float f12 = -MathHelper.sin((double)f10) * MathHelper.cos((double)f11);
            float f3 = -MathHelper.sin((double)f11);
            float f4 = MathHelper.cos((double)f10) * MathHelper.cos((double)f11);
            Vector3f vector3f = camera.getRotation().transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f vector3f1 = camera.getRotation().transform(new Vector3f(0.0F, 1.0F, 0.0F));
            float f5 = (float)mc.options.getClampedViewDistance() * 16.0F * 0.9F;
            float f6 = f5 * 3.0F;
            float f7 = f12 * f5;
            float f8 = f3 * f5;
            float f9 = f4 * f5;
            int i = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(var5, -1, 0.6F), Math.round(f * 110.0F));
            var1.vertex(var2, f7 - vector3f.x * f6 - vector3f1.x * f6, f8 - vector3f.y * f6 - vector3f1.y * f6, f9 - vector3f.z * f6 - vector3f1.z * f6)
                .color(i);
            var1.vertex(var2, f7 + vector3f.x * f6 - vector3f1.x * f6, f8 + vector3f.y * f6 - vector3f1.y * f6, f9 + vector3f.z * f6 - vector3f1.z * f6)
                .color(i);
            var1.vertex(var2, f7 + vector3f.x * f6 + vector3f1.x * f6, f8 + vector3f.y * f6 + vector3f1.y * f6, f9 + vector3f.z * f6 + vector3f1.z * f6)
                .color(i);
            var1.vertex(var2, f7 - vector3f.x * f6 + vector3f1.x * f6, f8 - vector3f.y * f6 + vector3f1.y * f6, f9 - vector3f.z * f6 + vector3f1.z * f6)
                .color(i);
        }
    }

    private void priv_sjp(Vec3d var1, long var2) {
        Random randomx = new Random(var2);
        List<float[]> object = new ArrayList<>();
        ArrayList arraylist = new ArrayList();
        String s = this.style.getValue();
        if (s.equals("Realistic")) {
            float[] afloat = new float[]{(randomx.nextFloat() - 0.5F) * 14.0F, 96.0F, (randomx.nextFloat() - 0.5F) * 14.0F};
            object = priv_xjp(randomx, afloat, new float[]{0.0F, 0.0F, 0.0F}, 7, 9.0F);
            int i = 4 + randomx.nextInt(4);

            for (int j = 0; j < i; j++) {
                boolean flag = j < 2;
                int k = flag ? object.size() * 8 / 10 : object.size() / 10;
                int l = flag ? object.size() * 95 / 100 : object.size() * 8 / 10;
                float[] afloat1 = object.get(k + randomx.nextInt(l - k));
                float f = randomx.nextFloat() * (float) (Math.PI * 2);
                float f1 = flag ? 4.0F + randomx.nextFloat() * 6.0F : 8.0F + randomx.nextFloat() * 18.0F;
                float[] afloat2 = new float[]{
                    afloat1[0] + MathHelper.cos((double)f) * f1 * 0.6F,
                    Math.max(0.0F, afloat1[1] - f1),
                    afloat1[2] + MathHelper.sin((double)f) * f1 * 0.6F
                };
                arraylist.add(priv_xjp(randomx, afloat1, afloat2, 4, f1 * 0.18F));
            }
        } else {
            object.add(new float[]{0.0F, 96.0F, 0.0F});
            object.add(new float[]{0.0F, 0.0F, 0.0F});
        }

        this.list.add(new StormEffects.Data_lo(var1, System.currentTimeMillis(), s, object, arraylist));

        while (this.list.size() > 16) {
            this.list.remove(0);
        }
    }

    private static float priv_ujp(float var0, float var1) {
        if (var0 < 0.18F) {
            return 0.55F;
        } else {
            float f = (var0 - 0.18F) / Math.max(0.1F, var1 - 0.18F);
            if (f >= 1.0F) {
                return 0.0F;
            } else {
                float f1 = 0.75F + 0.25F * MathHelper.cos((double)(f * 38.0F));
                float f2 = f < 0.25F ? 1.0F : (f > 0.4F && f < 0.5F ? 0.9F : 0.55F);
                return (1.0F - f * f) * f1 * f2;
            }
        }
    }

    private void priv_vjp(VertexConsumer var1, Matrix4f var2, List<float[]> var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        for (int i = 0; i < var3.size() - 1; i++) {
            float[] afloat = var3.get(i);
            float[] afloat1 = var3.get(i + 1);
            if (!(afloat[1] < var7) || !(afloat1[1] < var7)) {
                float f = afloat[1] < var7 ? (var7 - afloat[1]) / (afloat1[1] - afloat[1]) : 0.0F;
                float f1 = afloat1[1] < var7 ? (var7 - afloat[1]) / (afloat1[1] - afloat[1]) : 1.0F;
                priv_ojp(
                    var1,
                    var2,
                    var4 + MathHelper.lerp(f, afloat[0], afloat1[0]),
                    var5 + MathHelper.lerp(f, afloat[1], afloat1[1]),
                    var6 + MathHelper.lerp(f, afloat[2], afloat1[2]),
                    var4 + MathHelper.lerp(f1, afloat[0], afloat1[0]),
                    var5 + MathHelper.lerp(f1, afloat[1], afloat1[1]),
                    var6 + MathHelper.lerp(f1, afloat[2], afloat1[2]),
                    var8,
                    var9
                );
            }
        }
    }

    public static boolean hidesVanilla() {
        StormEffects stormeffects = get();
        return stormeffects != null && stormeffects.isEnabled() && stormeffects.hideVanilla.getValue();
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            HashSet hashset = new HashSet();

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LightningEntity) {
                    LightningEntity lightningentity = (LightningEntity)entity;
                    hashset.add(lightningentity.getId());
                    if (this.set.add(lightningentity.getId())) {
                        this.priv_sjp(lightningentity.getEntityPos(), lightningentity.seed);
                    }
                }
            }

            this.set.retainAll(hashset);
            this.priv_zjp();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_rjp();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.world != null && !this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            float f = this.duration.getValue();
            this.list.removeIf(var3 -> (float)(i - var3.born()) / 1000.0F > f + (var3.style().equals("Spear") ? 1.6F : 0.0F));
            if (!this.list.isEmpty()) {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
                int j = this.priv_ejp();
                float f1 = this.thickness.getValue();

                for (StormEffects.Data_lo stormeffects$data_lo : this.list) {
                    boolean flag = stormeffects$data_lo.style().equals("Column");
                    boolean flag1 = stormeffects$data_lo.style().equals("Spear");
                    float f2 = (float)(i - stormeffects$data_lo.born()) / 1000.0F;
                    float f3 = (float)(stormeffects$data_lo.pos().x - vec3d.x);
                    float f4 = (float)(stormeffects$data_lo.pos().y - vec3d.y);
                    float f5 = (float)(stormeffects$data_lo.pos().z - vec3d.z);
                    float f6 = priv_ujp(f2, f);
                    float f7 = Math.min(1.0F, f2 / 0.18F);
                    float f8 = 96.0F * (1.0F - f7);
                    if (f6 > 0.01F) {
                        float f9 = (flag ? 0.45F : (flag1 ? 0.1F : 0.09F)) * f1;
                        float f10 = (flag ? 2.2F : (flag1 ? 0.7F : 0.6F)) * f1;
                        int k = ColorUtil.reAlphaInt(j, Math.round(f6 * 110.0F));
                        int l = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(j, -1, 0.8F), Math.round(f6 * 255.0F));
                        this.priv_vjp(vertexconsumer, matrix4f, stormeffects$data_lo.main(), f3, f4, f5, f8, f10, k);
                        this.priv_vjp(vertexconsumer, matrix4f, stormeffects$data_lo.main(), f3, f4, f5, f8, f9, l);

                        for (List listx : stormeffects$data_lo.branches()) {
                            this.priv_vjp(vertexconsumer, matrix4f, listx, f3, f4, f5, f8, f10 * 0.5F, ColorUtil.reAlphaInt(j, Math.round(f6 * 70.0F)));
                            this.priv_vjp(vertexconsumer, matrix4f, listx, f3, f4, f5, f8, f9 * 0.6F, ColorUtil.reAlphaInt(l, Math.round(f6 * 170.0F)));
                        }

                        if (f7 >= 1.0F) {
                            float f14 = f6 * (flag ? 1.4F : 1.0F);
                            priv_gjp(
                                vertexconsumer,
                                matrix4f,
                                f3,
                                f4 + 0.05F,
                                f5,
                                3.5F * f1 * (1.0F + (1.0F - f6) * 0.6F),
                                ColorUtil.reAlphaInt(j, Math.round(Math.min(1.0F, f14) * 150.0F))
                            );
                        }
                    }

                    if (flag1 && f2 > 0.18F) {
                        float f11 = f + 1.6F;
                        float f12 = f2 < f11 * 0.7F ? 1.0F : 1.0F - (f2 - f11 * 0.7F) / (f11 * 0.3F);
                        float f13 = Math.min(1.0F, (f2 - 0.18F) / 0.12F);
                        priv_fjp(vertexconsumer, matrix4f, f3, f4, f5, f13, Math.max(0.0F, f12), j, i);
                    }
                }

                if (ShaderSky.replacesVanilla()) {
                    this.priv_ijp(vertexconsumer, matrix4f, i, j);
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rjp();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lo(Vec3d pos, long born, String style, List<float[]> main, List<List<float[]>> branches) {
    }
}
