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
    private static final float FLOAT_VALUE_123 = 96.0F;
    private static final float FLOAT_VALUE_124 = 0.18F;
    private static final float FLOAT_VALUE_125 = 1.6F;
    private static final RenderLayer RENDER_LAYER_24 = RenderLayer.of(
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
    private final List<StormEffects.Data_lo> list42 = new ArrayList<>();
    private final Set<Integer> set13 = new HashSet<>();
    private final BufferAllocator bufferAllocator41 = new BufferAllocator(131072);
    private final Random random10 = new Random();
    private long longValue32;

    public static StormEffects get() {
        return Modules.get(StormEffects.class);
    }

    private static List<float[]> createBolt(Random random, float[] var1, float[] var2, int var3, float var4) {
        ArrayList list = new ArrayList();
        list.add(var1);
        list.add(var2);
        float f = var4;

        for (int i = 0; i < var3; i++) {
            ArrayList list2 = new ArrayList();

            for (int j = 0; j < list.size() - 1; j++) {
                float[] afloat = (float[])list.get(j);
                float[] afloat1 = (float[])list.get(j + 1);
                list2.add(afloat);
                list2.add(
                    new float[]{
                        (afloat[0] + afloat1[0]) * 0.5F + (random.nextFloat() - 0.5F) * f,
                        (afloat[1] + afloat1[1]) * 0.5F + (random.nextFloat() - 0.5F) * f * 0.25F,
                        (afloat[2] + afloat1[2]) * 0.5F + (random.nextFloat() - 0.5F) * f
                    }
                );
            }

            list2.add((float[])list.get(list.size() - 1));
            list = list2;
            f *= 0.55F;
        }

        return list;
    }

    private void updateStorm() {
        if (this.ambience.getValue() && mc.world.getDimension().hasSkyLight() && !mc.world.getDimension().hasCeiling()) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera.isReady()) {
                long now = System.currentTimeMillis();
                if (this.longValue32 == 0L) {
                    this.longValue32 = now + 1500L;
                }

                if (now >= this.longValue32) {
                    double d0 = Math.toRadians((double)camera.getYaw() + this.random10.nextDouble(-18.0, 18.0));
                    double d1 = this.random10.nextDouble(20.0, 36.0);
                    Vec3d cameraPos = camera.getCameraPos();
                    int j = MathHelper.floor(cameraPos.x - Math.sin(d0) * d1);
                    int k = MathHelper.floor(cameraPos.z + Math.cos(d0) * d1);
                    if (!mc.world.isChunkLoaded(j >> 4, k >> 4)) {
                        this.longValue32 = now + 500L;
                    } else {
                        this.longValue32 = now + 4000L + (long)this.random10.nextInt(9000);
                        int topY = mc.world.getTopY(Type.MOTION_BLOCKING, j, k);
                        Vec3d pos = new Vec3d((double)j + 0.5, (double)topY, (double)k + 0.5);
                        this.addStrike(pos, this.random10.nextLong());
                        mc.world
                            .playSoundClient(
                                pos.x,
                                pos.y,
                                pos.z,
                                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                                SoundCategory.WEATHER,
                                3.0F,
                                0.8F + this.random10.nextFloat() * 0.2F,
                                true
                            );
                    }
                }
            }
        } else {
            this.longValue32 = 0L;
        }
    }

    private static void drawGroundGlow(VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float var3, float deltaZ, float var5, int var6) {
        int i = var6 & 16777215;
        byte b0 = 24;

        for (int j = 0; j < b0; j++) {
            float f = (float) (Math.PI * 2) * (float)j / (float)b0;
            float f1 = (float) (Math.PI * 2) * (float)(j + 1) / (float)b0;
            buffer.vertex(positionMatrix, deltaX, var3, deltaZ).color(var6);
            buffer.vertex(positionMatrix, deltaX + MathHelper.cos((double)f) * var5, var3, deltaZ + MathHelper.sin((double)f) * var5).color(i);
            buffer.vertex(positionMatrix, deltaX + MathHelper.cos((double)f1) * var5, var3, deltaZ + MathHelper.sin((double)f1) * var5).color(i);
            buffer.vertex(positionMatrix, deltaX, var3, deltaZ).color(var6);
        }
    }

    private static void drawImpactEffect(VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float deltaY, float deltaZ, float var5, float var6, int color, long now) {
        if (!(var6 <= 0.01F)) {
            float f = 0.8F + 0.2F * MathHelper.sin((double)((float)now * 0.008F));
            float f1 = 0.45F;
            float f2 = 3.2F * var5 - 0.4F;
            float f3 = 1.0F * var5 - 0.4F;
            float f4 = -0.4F;
            float[][] afloat = new float[4][];

            for (int i = 0; i < 4; i++) {
                float f5 = (float)i * (float) (Math.PI / 2) + (float)now * 6.0E-4F;
                afloat[i] = new float[]{deltaX + MathHelper.cos((double)f5) * f1, deltaY + f3, deltaZ + MathHelper.sin((double)f5) * f1};
            }

            int l = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(color, -1, 0.45F), Math.round(var6 * f * 140.0F));
            int i1 = ColorUtil.reAlphaInt(color, Math.round(var6 * f * 90.0F));

            for (int j = 0; j < 4; j++) {
                float[] afloat1 = afloat[j];
                float[] afloat2 = afloat[(j + 1) % 4];
                int k = (j & 1) == 0 ? l : i1;
                buffer.vertex(positionMatrix, deltaX, deltaY + f2, deltaZ).color(k);
                buffer.vertex(positionMatrix, afloat1[0], afloat1[1], afloat1[2]).color(k);
                buffer.vertex(positionMatrix, afloat2[0], afloat2[1], afloat2[2]).color(k);
                buffer.vertex(positionMatrix, deltaX, deltaY + f2, deltaZ).color(k);
                buffer.vertex(positionMatrix, deltaX, deltaY + f4, deltaZ).color(i1);
                buffer.vertex(positionMatrix, afloat2[0], afloat2[1], afloat2[2]).color(i1);
                buffer.vertex(positionMatrix, afloat1[0], afloat1[1], afloat1[2]).color(i1);
                buffer.vertex(positionMatrix, deltaX, deltaY + f4, deltaZ).color(i1);
            }

            drawGroundGlow(buffer, positionMatrix, deltaX, deltaY + 0.04F, deltaZ, 1.6F, ColorUtil.reAlphaInt(color, Math.round(var6 * f * 120.0F)));
        }
    }

    private void clearAll() {
        this.list42.clear();
        this.set13.clear();
        this.longValue32 = 0L;
    }

    private int boltColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Blue" -> -8406785;
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.customColor.getValue();
            default -> -5010177;
        };
    }

    private static void drawBoltSegment(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int color) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float f3 = f1 * var4 - f2 * var3;
        float f4 = f2 * var2 - f * var4;
        float f5 = f * var3 - f1 * var2;
        float length = (float)Math.sqrt((double)(f3 * f3 + f4 * f4 + f5 * f5));
        if (!(length < 1.0E-5F)) {
            f3 = f3 / length * var8;
            f4 = f4 / length * var8;
            f5 = f5 / length * var8;
            int i = color & 16777215;
            buffer.vertex(positionMatrix, var2 - f3, var3 - f4, var4 - f5).color(i);
            buffer.vertex(positionMatrix, var2, var3, var4).color(color);
            buffer.vertex(positionMatrix, var5, var6, var7).color(color);
            buffer.vertex(positionMatrix, var5 - f3, var6 - f4, var7 - f5).color(i);
            buffer.vertex(positionMatrix, var2, var3, var4).color(color);
            buffer.vertex(positionMatrix, var2 + f3, var3 + f4, var4 + f5).color(i);
            buffer.vertex(positionMatrix, var5 + f3, var6 + f4, var7 + f5).color(i);
            buffer.vertex(positionMatrix, var5, var6, var7).color(color);
        }
    }

    private void renderStrikes(VertexConsumer buffer, Matrix4f positionMatrix, long now, int from) {
        float f = 0.0F;

        for (StormEffects.Data_lo data : this.list42) {
            float f1 = (float)(now - data.born()) / 1000.0F;
            if (!(f1 < 0.18F) && !(f1 > 0.78000003F)) {
                float f2 = (f1 - 0.18F) / 0.6F;
                f = Math.max(f, (1.0F - f2) * (1.0F - f2) * (0.65F + 0.35F * MathHelper.cos((double)(f2 * 40.0F))));
            }
        }

        if (!(f <= 0.01F)) {
            Camera camera = mc.gameRenderer.getCamera();
            float yaw = (float)Math.toRadians((double)camera.getYaw());
            float pitch = (float)Math.toRadians((double)camera.getPitch());
            float f12 = -MathHelper.sin((double)yaw) * MathHelper.cos((double)pitch);
            float f3 = -MathHelper.sin((double)pitch);
            float f4 = MathHelper.cos((double)yaw) * MathHelper.cos((double)pitch);
            Vector3f vector3f = camera.getRotation().transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f vector3f2 = camera.getRotation().transform(new Vector3f(0.0F, 1.0F, 0.0F));
            float f5 = (float)mc.options.getClampedViewDistance() * 16.0F * 0.9F;
            float f6 = f5 * 3.0F;
            float f7 = f12 * f5;
            float f8 = f3 * f5;
            float f9 = f4 * f5;
            int i = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(from, -1, 0.6F), Math.round(f * 110.0F));
            buffer.vertex(positionMatrix, f7 - vector3f.x * f6 - vector3f2.x * f6, f8 - vector3f.y * f6 - vector3f2.y * f6, f9 - vector3f.z * f6 - vector3f2.z * f6)
                .color(i);
            buffer.vertex(positionMatrix, f7 + vector3f.x * f6 - vector3f2.x * f6, f8 + vector3f.y * f6 - vector3f2.y * f6, f9 + vector3f.z * f6 - vector3f2.z * f6)
                .color(i);
            buffer.vertex(positionMatrix, f7 + vector3f.x * f6 + vector3f2.x * f6, f8 + vector3f.y * f6 + vector3f2.y * f6, f9 + vector3f.z * f6 + vector3f2.z * f6)
                .color(i);
            buffer.vertex(positionMatrix, f7 - vector3f.x * f6 + vector3f2.x * f6, f8 - vector3f.y * f6 + vector3f2.y * f6, f9 - vector3f.z * f6 + vector3f2.z * f6)
                .color(i);
        }
    }

    private void addStrike(Vec3d pos, long seed) {
        Random random = new Random(seed);
        List<float[]> object = new ArrayList<>();
        ArrayList branches = new ArrayList();
        String style = this.style.getValue();
        if (style.equals("Realistic")) {
            float[] afloat = new float[]{(random.nextFloat() - 0.5F) * 14.0F, 96.0F, (random.nextFloat() - 0.5F) * 14.0F};
            object = createBolt(random, afloat, new float[]{0.0F, 0.0F, 0.0F}, 7, 9.0F);
            int i = 4 + random.nextInt(4);

            for (int j = 0; j < i; j++) {
                boolean flag = j < 2;
                int k = flag ? object.size() * 8 / 10 : object.size() / 10;
                int l = flag ? object.size() * 95 / 100 : object.size() * 8 / 10;
                float[] afloat1 = object.get(k + random.nextInt(l - k));
                float f = random.nextFloat() * (float) (Math.PI * 2);
                float f1 = flag ? 4.0F + random.nextFloat() * 6.0F : 8.0F + random.nextFloat() * 18.0F;
                float[] afloat2 = new float[]{
                    afloat1[0] + MathHelper.cos((double)f) * f1 * 0.6F,
                    Math.max(0.0F, afloat1[1] - f1),
                    afloat1[2] + MathHelper.sin((double)f) * f1 * 0.6F
                };
                branches.add(createBolt(random, afloat1, afloat2, 4, f1 * 0.18F));
            }
        } else {
            object.add(new float[]{0.0F, 96.0F, 0.0F});
            object.add(new float[]{0.0F, 0.0F, 0.0F});
        }

        this.list42.add(new StormEffects.Data_lo(pos, System.currentTimeMillis(), style, object, branches));

        while (this.list42.size() > 16) {
            this.list42.remove(0);
        }
    }

    private static float strikeAlpha(float var0, float duration) {
        if (var0 < 0.18F) {
            return 0.55F;
        } else {
            float f = (var0 - 0.18F) / Math.max(0.1F, duration - 0.18F);
            if (f >= 1.0F) {
                return 0.0F;
            } else {
                float f1 = 0.75F + 0.25F * MathHelper.cos((double)(f * 38.0F));
                float f2 = f < 0.25F ? 1.0F : (f > 0.4F && f < 0.5F ? 0.9F : 0.55F);
                return (1.0F - f * f) * f1 * f2;
            }
        }
    }

    private void drawBolt(VertexConsumer buffer, Matrix4f positionMatrix, List<float[]> list, float deltaX, float deltaY, float deltaZ, float var7, float var8, int color) {
        for (int i = 0; i < list.size() - 1; i++) {
            float[] afloat = list.get(i);
            float[] afloat1 = list.get(i + 1);
            if (!(afloat[1] < var7) || !(afloat1[1] < var7)) {
                float f = afloat[1] < var7 ? (var7 - afloat[1]) / (afloat1[1] - afloat[1]) : 0.0F;
                float f1 = afloat1[1] < var7 ? (var7 - afloat[1]) / (afloat1[1] - afloat[1]) : 1.0F;
                drawBoltSegment(
                    buffer,
                    positionMatrix,
                    deltaX + MathHelper.lerp(f, afloat[0], afloat1[0]),
                    deltaY + MathHelper.lerp(f, afloat[1], afloat1[1]),
                    deltaZ + MathHelper.lerp(f, afloat[2], afloat1[2]),
                    deltaX + MathHelper.lerp(f1, afloat[0], afloat1[0]),
                    deltaY + MathHelper.lerp(f1, afloat[1], afloat1[1]),
                    deltaZ + MathHelper.lerp(f1, afloat[2], afloat1[2]),
                    var8,
                    color
                );
            }
        }
    }

    public static boolean hidesVanilla() {
        StormEffects stormEffects = get();
        return stormEffects != null && stormEffects.isEnabled() && stormEffects.hideVanilla.getValue();
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            HashSet set = new HashSet();

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LightningEntity) {
                    LightningEntity entity2 = (LightningEntity)entity;
                    set.add(entity2.getId());
                    if (this.set13.add(entity2.getId())) {
                        this.addStrike(entity2.getEntityPos(), entity2.seed);
                    }
                }
            }

            this.set13.retainAll(set);
            this.updateStorm();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearAll();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.world != null && !this.list42.isEmpty()) {
            long now = System.currentTimeMillis();
            float duration = this.duration.getValue();
            this.list42.removeIf(data -> (float)(now - data.born()) / 1000.0F > duration + (data.style().equals("Spear") ? 1.6F : 0.0F));
            if (!this.list42.isEmpty()) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator41);
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_24);
                int color = this.boltColor();
                float thickness = this.thickness.getValue();

                for (StormEffects.Data_lo data : this.list42) {
                    boolean flag = data.style().equals("Column");
                    boolean flag1 = data.style().equals("Spear");
                    float f2 = (float)(now - data.born()) / 1000.0F;
                    float deltaX = (float)(data.pos().x - cameraPos.x);
                    float deltaY = (float)(data.pos().y - cameraPos.y);
                    float deltaZ = (float)(data.pos().z - cameraPos.z);
                    float f6 = strikeAlpha(f2, duration);
                    float f7 = Math.min(1.0F, f2 / 0.18F);
                    float f8 = 96.0F * (1.0F - f7);
                    if (f6 > 0.01F) {
                        float f9 = (flag ? 0.45F : (flag1 ? 0.1F : 0.09F)) * thickness;
                        float f10 = (flag ? 2.2F : (flag1 ? 0.7F : 0.6F)) * thickness;
                        int color2 = ColorUtil.reAlphaInt(color, Math.round(f6 * 110.0F));
                        int color3 = ColorUtil.reAlphaInt(ColorUtil.interpolateColor(color, -1, 0.8F), Math.round(f6 * 255.0F));
                        this.drawBolt(buffer, positionMatrix, data.main(), deltaX, deltaY, deltaZ, f8, f10, color2);
                        this.drawBolt(buffer, positionMatrix, data.main(), deltaX, deltaY, deltaZ, f8, f9, color3);

                        for (List list : data.branches()) {
                            this.drawBolt(buffer, positionMatrix, list, deltaX, deltaY, deltaZ, f8, f10 * 0.5F, ColorUtil.reAlphaInt(color, Math.round(f6 * 70.0F)));
                            this.drawBolt(buffer, positionMatrix, list, deltaX, deltaY, deltaZ, f8, f9 * 0.6F, ColorUtil.reAlphaInt(color3, Math.round(f6 * 170.0F)));
                        }

                        if (f7 >= 1.0F) {
                            float f14 = f6 * (flag ? 1.4F : 1.0F);
                            drawGroundGlow(
                                buffer,
                                positionMatrix,
                                deltaX,
                                deltaY + 0.05F,
                                deltaZ,
                                3.5F * thickness * (1.0F + (1.0F - f6) * 0.6F),
                                ColorUtil.reAlphaInt(color, Math.round(Math.min(1.0F, f14) * 150.0F))
                            );
                        }
                    }

                    if (flag1 && f2 > 0.18F) {
                        float f11 = duration + 1.6F;
                        float f12 = f2 < f11 * 0.7F ? 1.0F : 1.0F - (f2 - f11 * 0.7F) / (f11 * 0.3F);
                        float f13 = Math.min(1.0F, (f2 - 0.18F) / 0.12F);
                        drawImpactEffect(buffer, positionMatrix, deltaX, deltaY, deltaZ, f13, Math.max(0.0F, f12), color, now);
                    }
                }

                if (ShaderSky.replacesVanilla()) {
                    this.renderStrikes(buffer, positionMatrix, now, color);
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearAll();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lo(Vec3d pos, long born, String style, List<float[]> main, List<List<float[]>> branches) {
    }
}
