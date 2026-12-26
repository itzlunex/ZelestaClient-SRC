package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector4d;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@ModuleInfo(
    name = "Entity Esp",
    category = Category.RENDER,
    desc = "Entity boxes through walls"
)
@Environment(EnvType.CLIENT)
public class EntityEsp extends Module {
    public BooleanSetting player = new BooleanSetting(this, "Display players", true);
    public BooleanSetting ignoreNaked = new BooleanSetting(this, "Ignore unarmored players", false).setVisible(() -> this.player.getValue());
    public BooleanSetting mobs = new BooleanSetting(this, "Display mobs", true);
    public BooleanSetting items = new BooleanSetting(this, "Display items", true);
    public ModeSetting box = new ModeSetting(this, "Box style", "2D", "3D");
    public ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public BooleanSetting skeleton = new BooleanSetting(this, "Skeleton", false);
    public MultiModeSetting skeletonTargets = new MultiModeSetting(
        this, "Skeleton targets", BooleanSetting.of("Players", true), BooleanSetting.of("Self", false), BooleanSetting.of("Naked only", false)
    );
    public NumberSetting boneThickness = new NumberSetting(this, "Bone thickness", 1.8F, 0.5F, 5.0F, 0.1F).setVisible(() -> this.skeleton.getValue());
    public NumberSetting boneOpacity = new NumberSetting(this, "Bone opacity", 0.9F, 0.1F, 1.0F, 0.05F).setVisible(() -> this.skeleton.getValue());
    public BooleanSetting skeletonGlow = new BooleanSetting(this, "Skeleton glow", true).setVisible(() -> this.skeleton.getValue());
    public NumberSetting glowWidth = new NumberSetting(this, "Glow width", 3.5F, 1.0F, 8.0F, 0.5F)
        .setVisible(() -> this.skeleton.getValue() && this.skeletonGlow.getValue());
    public NumberSetting glowAlpha = new NumberSetting(this, "Glow opacity", 0.35F, 0.05F, 0.8F, 0.05F)
        .setVisible(() -> this.skeleton.getValue() && this.skeletonGlow.getValue());
    public NumberSetting scaleXZ = new NumberSetting(this, "Skeleton scale XZ", 1.0F, 0.5F, 1.5F, 0.05F).setVisible(() -> this.skeleton.getValue());
    public NumberSetting scaleY = new NumberSetting(this, "Skeleton scale Y", 1.0F, 0.5F, 1.5F, 0.05F).setVisible(() -> this.skeleton.getValue());
    public NumberSetting lift = new NumberSetting(this, "Skeleton lift", 0.0F, -0.5F, 0.5F, 0.05F).setVisible(() -> this.skeleton.getValue());
    public BooleanSetting skeletonThroughWalls = new BooleanSetting(this, "Skeleton through walls", true).setVisible(() -> this.skeleton.getValue());
    private final List<Entity> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final BufferAllocator bufferAllocator2 = new BufferAllocator(262144);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("minecraft", "rendertype_lequal_depth_test"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("minecraft", "rendertype_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final int INT_VALUE = 4096;
    public static final RenderLayer BOX_FILL_LAYER = RenderLayer.of(
        "night_esp_box_fill", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(4096).build()
    );
    public static final RenderLayer BOX_LINE_LAYER = RenderLayer.of(
        "night_esp_box_line", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/vision_skeleton_no_depth"))
            .withVertexShader(Identifier.of("client", "core/vision_skeleton"))
            .withFragmentShader(Identifier.of("client", "core/vision_skeleton"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/vision_skeleton_depth"))
            .withVertexShader(Identifier.of("client", "core/vision_skeleton"))
            .withFragmentShader(Identifier.of("client", "core/vision_skeleton"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_5 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/vision_skeleton_glow_no_depth"))
            .withVertexShader(Identifier.of("client", "core/vision_skeleton_glow"))
            .withFragmentShader(Identifier.of("client", "core/vision_skeleton_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_6 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/vision_skeleton_glow_depth"))
            .withVertexShader(Identifier.of("client", "core/vision_skeleton_glow"))
            .withFragmentShader(Identifier.of("client", "core/vision_skeleton_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "vision_skeleton_no_depth", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "vision_skeleton_depth", RenderSetup.builder(RENDER_PIPELINE_4).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "vision_skeleton_glow_no_depth", RenderSetup.builder(RENDER_PIPELINE_5).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "vision_skeleton_glow_depth", RenderSetup.builder(RENDER_PIPELINE_6).expectedBufferSize(16384).build()
    );

    public static EntityEsp get() {
        return Modules.get(EntityEsp.class);
    }

    private void priv_fia(MatrixStack var1, Immediate var2, Immediate var3, PlayerEntity var4, float var5, Vec3d var6, Matrix4f var7) {
        double d0 = MathHelper.lerp((double)var5, var4.lastRenderX, var4.getX());
        double d1 = Speed.tpAuraRenderY(var4, MathHelper.lerp((double)var5, var4.lastRenderY, var4.getY()));
        double d2 = MathHelper.lerp((double)var5, var4.lastRenderZ, var4.getZ());
        Vec3d vec3d = new Vec3d(d0, d1, d2);
        float f = MathHelper.lerpAngleDegrees(var5, var4.lastBodyYaw, var4.bodyYaw);
        double d3 = Math.toRadians((double)f);
        Vec3d vec3d1 = new Vec3d(-Math.cos(d3), 0.0, -Math.sin(d3));
        Vec3d vec3d2 = new Vec3d(-Math.sin(d3), 0.0, Math.cos(d3));
        float f1 = this.scaleXZ.getValue();
        float f2 = this.scaleY.getValue();
        float f3 = this.lift.getValue();
        float f4 = var4.limbAnimator.getAnimationProgress();
        float f5 = MathHelper.clamp(var4.limbAnimator.getSpeed(), 0.0F, 1.0F);
        float f6 = MathHelper.sin((double)(f4 * 0.6662F + (float) Math.PI)) * f5 * 0.75F;
        float f7 = MathHelper.sin((double)(f4 * 0.6662F)) * f5 * 0.72F;
        Vec3d vec3d3 = priv_pia(vec3d, vec3d1, vec3d2, 0.0, 1.78 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d4 = priv_pia(vec3d, vec3d1, vec3d2, 0.0, 1.48 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d5 = priv_pia(vec3d, vec3d1, vec3d2, 0.0, 1.35 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d6 = priv_pia(vec3d, vec3d1, vec3d2, 0.0, 0.78 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d7 = priv_pia(vec3d, vec3d1, vec3d2, -0.32, 1.38 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d8 = priv_pia(vec3d, vec3d1, vec3d2, 0.32, 1.38 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d9 = priv_pia(vec3d, vec3d1, vec3d2, -0.12, 0.76 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d10 = priv_pia(vec3d, vec3d1, vec3d2, 0.12, 0.76 + (double)f3, 0.0, f1, f2);
        Vec3d vec3d11 = vec3d2.multiply(Math.sin((double)f6) * 0.58).add(0.0, -Math.cos((double)f6) * 0.58 * (double)f2, 0.0);
        Vec3d vec3d12 = vec3d7.add(vec3d11.multiply(0.5));
        Vec3d vec3d13 = vec3d7.add(vec3d11);
        Vec3d vec3d14 = vec3d2.multiply(Math.sin((double)(-f6)) * 0.58).add(0.0, -Math.cos((double)(-f6)) * 0.58 * (double)f2, 0.0);
        Vec3d vec3d15 = vec3d8.add(vec3d14.multiply(0.5));
        Vec3d vec3d16 = vec3d8.add(vec3d14);
        Vec3d vec3d17 = vec3d2.multiply(Math.sin((double)f7) * 0.68).add(0.0, -Math.cos((double)f7) * 0.68 * (double)f2, 0.0);
        Vec3d vec3d18 = vec3d9.add(vec3d17.multiply(0.5));
        Vec3d vec3d19 = vec3d9.add(vec3d17);
        Vec3d vec3d20 = vec3d2.multiply(Math.sin((double)(-f7)) * 0.68).add(0.0, -Math.cos((double)(-f7)) * 0.68 * (double)f2, 0.0);
        Vec3d vec3d21 = vec3d10.add(vec3d20.multiply(0.5));
        Vec3d vec3d22 = vec3d10.add(vec3d20);
        boolean flag = Client.get().friendManager().isFriend(var4.getNameForScoreboard());
        int i = flag ? ColorUtil.GREEN : this.resolveColor();
        int j = (int)(this.boneOpacity.getValue() * 255.0F);
        int k = ColorUtil.replAlpha(i, j);
        boolean flag1 = this.skeletonThroughWalls.getValue();
        RenderLayer renderlayer = flag1 ? RENDER_LAYER_3 : RENDER_LAYER_4;
        RenderLayer renderlayer1 = flag1 ? RENDER_LAYER : RENDER_LAYER_2;
        if (this.skeletonGlow.getValue()) {
            VertexConsumer vertexconsumer = var2.getBuffer(renderlayer);
            float f8 = this.glowWidth.getValue() * 0.008F;
            int l = (int)(this.glowAlpha.getValue() * 255.0F);
            int i1 = ColorUtil.replAlpha(i, l);
            this.priv_wia(
                vertexconsumer,
                var7,
                var6,
                f8,
                i1,
                vec3d3,
                vec3d4,
                vec3d5,
                vec3d6,
                vec3d7,
                vec3d8,
                vec3d12,
                vec3d13,
                vec3d15,
                vec3d16,
                vec3d9,
                vec3d10,
                vec3d18,
                vec3d19,
                vec3d21,
                vec3d22
            );
        }

        VertexConsumer vertexconsumer1 = var3.getBuffer(renderlayer1);
        float f9 = this.boneThickness.getValue() * 0.004F;
        this.priv_wia(
            vertexconsumer1,
            var7,
            var6,
            f9,
            k,
            vec3d3,
            vec3d4,
            vec3d5,
            vec3d6,
            vec3d7,
            vec3d8,
            vec3d12,
            vec3d13,
            vec3d15,
            vec3d16,
            vec3d9,
            vec3d10,
            vec3d18,
            vec3d19,
            vec3d21,
            vec3d22
        );
    }

    private static Vec3d priv_pia(Vec3d var0, Vec3d var1, Vec3d var2, double var3, double var5, double var7, float var9, float var10) {
        return var0.add(var1.multiply(var3 * (double)var9))
            .add(0.0, var5 * (double)var10, 0.0)
            .add(var2.multiply(var7 * (double)var9));
    }

    private void priv_wia(
        VertexConsumer var1,
        Matrix4f var2,
        Vec3d var3,
        float var4,
        int var5,
        Vec3d var6,
        Vec3d var7,
        Vec3d var8,
        Vec3d var9,
        Vec3d var10,
        Vec3d var11,
        Vec3d var12,
        Vec3d var13,
        Vec3d var14,
        Vec3d var15,
        Vec3d var16,
        Vec3d var17,
        Vec3d var18,
        Vec3d var19,
        Vec3d var20,
        Vec3d var21
    ) {
        this.priv_lia(var1, var2, var7, var6, var3, var4, var5);
        this.priv_lia(var1, var2, var7, var8, var3, var4, var5);
        this.priv_lia(var1, var2, var8, var9, var3, var4, var5);
        this.priv_lia(var1, var2, var10, var11, var3, var4, var5);
        this.priv_lia(var1, var2, var10, var12, var3, var4, var5);
        this.priv_lia(var1, var2, var12, var13, var3, var4, var5);
        this.priv_lia(var1, var2, var11, var14, var3, var4, var5);
        this.priv_lia(var1, var2, var14, var15, var3, var4, var5);
        this.priv_lia(var1, var2, var16, var17, var3, var4, var5);
        this.priv_lia(var1, var2, var16, var18, var3, var4, var5);
        this.priv_lia(var1, var2, var18, var19, var3, var4, var5);
        this.priv_lia(var1, var2, var17, var20, var3, var4, var5);
        this.priv_lia(var1, var2, var20, var21, var3, var4, var5);
    }

    private void priv_lia(VertexConsumer var1, Matrix4f var2, Vec3d var3, Vec3d var4, Vec3d var5, float var6, int var7) {
        Vec3d vec3d = var3.subtract(var5);
        Vec3d vec3d1 = var4.subtract(var5);
        Vec3d vec3d2 = vec3d1.subtract(vec3d);
        if (!(vec3d2.lengthSquared() < 1.0E-5)) {
            Vec3d vec3d3 = vec3d.multiply(-1.0);
            Vec3d vec3d4 = vec3d2.crossProduct(vec3d3);
            if (vec3d4.lengthSquared() < 1.0E-6) {
                vec3d4 = new Vec3d(0.0, 1.0, 0.0);
            } else {
                vec3d4 = vec3d4.normalize();
            }

            Vec3d vec3d5 = vec3d4.multiply((double)var6);
            int i = var7 >> 16 & 0xFF;
            int j = var7 >> 8 & 0xFF;
            int k = var7 & 0xFF;
            int l = var7 >> 24 & 0xFF;
            if (l == 0) {
                l = 255;
            }

            Vec3d vec3d6 = vec3d.subtract(vec3d5);
            Vec3d vec3d7 = vec3d.add(vec3d5);
            Vec3d vec3d8 = vec3d1.add(vec3d5);
            Vec3d vec3d9 = vec3d1.subtract(vec3d5);
            var1.vertex(var2, (float)vec3d6.x, (float)vec3d6.y, (float)vec3d6.z)
                .texture(-1.0F, 0.0F)
                .color(i, j, k, l);
            var1.vertex(var2, (float)vec3d7.x, (float)vec3d7.y, (float)vec3d7.z)
                .texture(1.0F, 0.0F)
                .color(i, j, k, l);
            var1.vertex(var2, (float)vec3d8.x, (float)vec3d8.y, (float)vec3d8.z)
                .texture(1.0F, 0.0F)
                .color(i, j, k, l);
            var1.vertex(var2, (float)vec3d9.x, (float)vec3d9.y, (float)vec3d9.z)
                .texture(-1.0F, 0.0F)
                .color(i, j, k, l);
        }
    }

    private void priv_oia(MatrixStack var1, Immediate var2, Immediate var3, Entity var4, float var5) {
        if (var4 != null) {
            double d4;
            double d5;
            double d6;
            double d7;
            double d8;
            double d9;
            int var10000;
            label14: {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                double d0 = var4.lastRenderX + (var4.getX() - var4.lastRenderX) * (double)var5;
                double d1 = Speed.tpAuraRenderY(var4, MathHelper.lerp((double)var5, var4.lastRenderY, var4.getY()));
                double d2 = var4.lastRenderZ + (var4.getZ() - var4.lastRenderZ) * (double)var5;
                Box boxx = var4.getBoundingBox();
                double d3 = 0.0;
                d4 = boxx.minX - var4.getX() + d0 - d3 - vec3d.x;
                d5 = boxx.minY - var4.getY() + d1 - d3 - vec3d.y;
                d6 = boxx.minZ - var4.getZ() + d2 - d3 - vec3d.z;
                d7 = boxx.maxX - var4.getX() + d0 + d3 - vec3d.x;
                d8 = boxx.maxY - var4.getY() + d1 + d3 - vec3d.y;
                d9 = boxx.maxZ - var4.getZ() + d2 + d3 - vec3d.z;
                if (var4 instanceof AbstractClientPlayerEntity abstractclientplayerentity && Client.get().friendManager().isFriend(abstractclientplayerentity.getNameForScoreboard())) {
                    var10000 = ColorUtil.GREEN;
                    break label14;
                }

                var10000 = this.resolveColor();
            }

            int i = var10000;
            int[] aint = new int[]{
                ColorUtil.gradient(i, i, 0, 7), ColorUtil.gradient(i, i, 90, 7), ColorUtil.gradient(i, i, 180, 7), ColorUtil.gradient(i, i, 270, 7)
            };
            Matrix4f matrix4f = var1.peek().getPositionMatrix();
            VertexConsumer vertexconsumer = var2.getBuffer(BOX_FILL_LAYER);
            drawBoxFill(vertexconsumer, matrix4f, d4, d5, d6, d7, d8, d9, aint, 10);
            VertexConsumer vertexconsumer1 = var3.getBuffer(BOX_LINE_LAYER);
            drawBoxOutline(vertexconsumer1, matrix4f, d4, d5, d6, d7, d8, d9, aint, 255, 0.12, 0.08);
        }
    }

    public static boolean hasArmor(PlayerEntity var0) {
        return !var0.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    private void priv_via(boolean var1, Vector4d var2, Entity var3) {
        int i = var1 ? ColorUtil.getColor(100, 200, 100) : ColorUtil.fade(1);
        float f = (float)var2.x;
        float f1 = (float)var2.y;
        float f2 = (float)var2.z;
        float f3 = (float)var2.w;
        float f4 = (f2 - f) / 3.0F;
        Unnamed_Ddm.Inner_fn.rect(f - 0.5F, f1 - 0.5F, f4, 0.5F, i);
        Unnamed_Ddm.Inner_fn.rect(f - 0.5F, f1, 0.5F, f4 + 0.5F, i);
        Unnamed_Ddm.Inner_fn.rect(f - 0.5F, f3 - f4 - 0.5F, 0.5F, f4, i);
        Unnamed_Ddm.Inner_fn.rect(f - 0.5F, f3 - 0.5F, f4, 0.5F, i);
        Unnamed_Ddm.Inner_fn.rect(f2 - f4 + 1.0F, f1 - 0.5F, f4, 0.5F, i);
        Unnamed_Ddm.Inner_fn.rect(f2 + 0.5F, f1, 0.5F, f4 + 0.5F, i);
        Unnamed_Ddm.Inner_fn.rect(f2 + 0.5F, f3 - f4 - 0.5F, 0.5F, f4, i);
        Unnamed_Ddm.Inner_fn.rect(f2 - f4 + 1.0F, f3 - 0.5F, f4, 0.5F, i);
    }

    private boolean priv_gia(PlayerEntity var1) {
        if (var1 != mc.player) {
            return !this.skeletonTargets.get("Players").getValue() ? false : !this.skeletonTargets.get("Naked only").getValue() || !hasArmor(var1);
        } else {
            return this.skeletonTargets.get("Self").getValue() && !mc.options.getPerspective().isFirstPerson();
        }
    }

    public int resolveColor() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.list.clear();
        if (mc.world != null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity) {
                    PlayerEntity playerentity = (PlayerEntity)entity;
                    if (this.player.getValue()
                        && (playerentity.getCustomName() == null || !playerentity.getCustomName().getString().startsWith("Ghost_"))
                        && (!this.ignoreNaked.getValue() || hasArmor(playerentity))) {
                        this.list.add(entity);
                    }
                } else if (entity instanceof LivingEntity) {
                    if (this.mobs.getValue()) {
                        this.list.add(entity);
                    }
                } else if (entity instanceof ItemEntity && this.items.getValue()) {
                    this.list.add(entity);
                }
            }
        }
    }

    @Subscribe
    public void onTick(RenderEvent var1) {
        float f = var1.getTickDelta();
        if (mc.world != null && mc.player != null) {
            boolean flag = this.box.is("3D") && !this.list.isEmpty();
            boolean flag1 = this.skeleton.getValue();
            if (flag || flag1) {
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                Immediate immediate1 = VertexConsumerProvider.immediate(this.bufferAllocator2);
                MatrixStack matrixstack = var1.getMatrixStack();
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                if (flag) {
                    for (Entity entity : this.list) {
                        if ((entity != mc.player || !mc.options.getPerspective().isFirstPerson())
                            && MathUtil.isInFrontOfCamera(entity.getBoundingBox().getCenter())) {
                            this.priv_oia(matrixstack, immediate, immediate1, entity, f);
                        }
                    }

                    immediate.draw();
                    immediate1.draw();
                }

                if (flag1) {
                    for (PlayerEntity playerentity : mc.world.getPlayers()) {
                        if (this.priv_gia(playerentity) && MathUtil.isInFrontOfCamera(playerentity.getBoundingBox().getCenter())) {
                            this.priv_fia(matrixstack, immediate, immediate1, playerentity, f, vec3d, matrix4f);
                        }
                    }
                }

                immediate.draw();
                immediate1.draw();
            }
        }
    }

    @Subscribe
    public void onTick(DisplayEvent var1) {
        float f = var1.getPartialTicks();
        if (mc.world != null && mc.player != null && this.box.is("2D")) {
            for (Entity entity : this.list) {
                Vector4d vector4d = MathUtil.getVector4D(entity, f);
                float f1 = (float)mc.gameRenderer.getCamera().getCameraPos().distanceTo(entity.getBoundingBox().getCenter());
                if (!MathUtil.cantSee(vector4d) && !(f1 < 1.0F)) {
                    boolean var10000;
                    label22: {
                        if (entity instanceof PlayerEntity playerentity && Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                            var10000 = true;
                            break label22;
                        }

                        var10000 = false;
                    }

                    boolean flag = var10000;
                    this.priv_via(flag, vector4d, entity);
                }
            }
        }
    }

    public static void drawDashedLineSegment(
        VertexConsumer var0,
        Matrix4f var1,
        double var2,
        double var4,
        double var6,
        double var8,
        double var10,
        double var12,
        int var14,
        int var15,
        double var16,
        double var18
    ) {
        double d0 = var8 - var2;
        double d1 = var10 - var4;
        double d2 = var12 - var6;
        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        if (!(d3 < 0.001)) {
            double d4 = d0 / d3;
            double d5 = d1 / d3;
            double d6 = d2 / d3;
            int i = var14 >> 16 & 0xFF;
            int j = var14 >> 8 & 0xFF;
            int k = var14 & 0xFF;
            int l = var14 >> 24 & 0xFF;
            int i1 = var15 >> 16 & 0xFF;
            int j1 = var15 >> 8 & 0xFF;
            int k1 = var15 & 0xFF;
            int l1 = var15 >> 24 & 0xFF;
            double d7 = var16 + var18;

            for (double d8 = 0.0; d8 < d3; d8 += d7) {
                double d9 = Math.min(d8 + var16, d3);
                if (d9 > d8) {
                    double d10 = var2 + d4 * d8;
                    double d11 = var4 + d5 * d8;
                    double d12 = var6 + d6 * d8;
                    double d13 = var2 + d4 * d9;
                    double d14 = var4 + d5 * d9;
                    double d15 = var6 + d6 * d9;
                    double d16 = d8 / d3;
                    int i2 = (int)((double)i + (double)(i1 - i) * d16);
                    int j2 = (int)((double)j + (double)(j1 - j) * d16);
                    int k2 = (int)((double)k + (double)(k1 - k) * d16);
                    int l2 = (int)((double)l + (double)(l1 - l) * d16);
                    var0.vertex(var1, (float)d10, (float)d11, (float)d12).color(i2, j2, k2, l2);
                    d16 = d9 / d3;
                    i2 = (int)((double)i + (double)(i1 - i) * d16);
                    j2 = (int)((double)j + (double)(j1 - j) * d16);
                    k2 = (int)((double)k + (double)(k1 - k) * d16);
                    l2 = (int)((double)l + (double)(l1 - l) * d16);
                    var0.vertex(var1, (float)d13, (float)d14, (float)d15).color(i2, j2, k2, l2);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.bufferAllocator.clear();
        this.bufferAllocator2.clear();
    }

    public static void drawBoxFill(
        VertexConsumer var0, Matrix4f var1, double var2, double var4, double var6, double var8, double var10, double var12, int[] var14, int var15
    ) {
        int i = ColorUtil.replAlpha(var14[0], var15);
        int j = ColorUtil.replAlpha(var14[1], var15);
        int k = ColorUtil.replAlpha(var14[2], var15);
        int l = ColorUtil.replAlpha(var14[3], var15);
        float f = (float)var2;
        float f1 = (float)var8;
        float f2 = (float)var4;
        float f3 = (float)var10;
        float f4 = (float)var6;
        float f5 = (float)var12;
        var0.vertex(var1, f, f2, f4).color(i);
        var0.vertex(var1, f1, f2, f4).color(j);
        var0.vertex(var1, f1, f2, f5).color(k);
        var0.vertex(var1, f, f2, f5).color(l);
        var0.vertex(var1, f, f3, f4).color(i);
        var0.vertex(var1, f, f3, f5).color(l);
        var0.vertex(var1, f1, f3, f5).color(k);
        var0.vertex(var1, f1, f3, f4).color(j);
        var0.vertex(var1, f, f2, f5).color(l);
        var0.vertex(var1, f1, f2, f5).color(k);
        var0.vertex(var1, f1, f3, f5).color(k);
        var0.vertex(var1, f, f3, f5).color(l);
        var0.vertex(var1, f1, f2, f4).color(j);
        var0.vertex(var1, f, f2, f4).color(i);
        var0.vertex(var1, f, f3, f4).color(i);
        var0.vertex(var1, f1, f3, f4).color(j);
        var0.vertex(var1, f, f2, f4).color(i);
        var0.vertex(var1, f, f2, f5).color(l);
        var0.vertex(var1, f, f3, f5).color(l);
        var0.vertex(var1, f, f3, f4).color(i);
        var0.vertex(var1, f1, f2, f5).color(k);
        var0.vertex(var1, f1, f2, f4).color(j);
        var0.vertex(var1, f1, f3, f4).color(j);
        var0.vertex(var1, f1, f3, f5).color(k);
    }

    public static void drawBoxOutline(
        VertexConsumer var0,
        Matrix4f var1,
        double var2,
        double var4,
        double var6,
        double var8,
        double var10,
        double var12,
        int[] var14,
        int var15,
        double var16,
        double var18
    ) {
        int[] aint = new int[4];

        for (int i = 0; i < 4; i++) {
            aint[i] = ColorUtil.replAlpha(var14[i], var15);
        }

        drawDashedLineSegment(var0, var1, var2, var4, var6, var8, var4, var6, aint[0], aint[1], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var4, var6, var8, var4, var12, aint[1], aint[2], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var4, var12, var2, var4, var12, aint[2], aint[3], var16, var18);
        drawDashedLineSegment(var0, var1, var2, var4, var12, var2, var4, var6, aint[3], aint[0], var16, var18);
        drawDashedLineSegment(var0, var1, var2, var10, var6, var8, var10, var6, aint[0], aint[1], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var10, var6, var8, var10, var12, aint[1], aint[2], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var10, var12, var2, var10, var12, aint[2], aint[3], var16, var18);
        drawDashedLineSegment(var0, var1, var2, var10, var12, var2, var10, var6, aint[3], aint[0], var16, var18);
        drawDashedLineSegment(var0, var1, var2, var4, var6, var2, var10, var6, aint[0], aint[0], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var4, var6, var8, var10, var6, aint[1], aint[1], var16, var18);
        drawDashedLineSegment(var0, var1, var8, var4, var12, var8, var10, var12, aint[2], aint[2], var16, var18);
        drawDashedLineSegment(var0, var1, var2, var4, var12, var2, var10, var12, aint[3], aint[3], var16, var18);
    }
}
