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
    private final List<Entity> list16 = new ArrayList<>();
    private final BufferAllocator bufferAllocator15 = new BufferAllocator(262144);
    private final BufferAllocator bufferAllocator16 = new BufferAllocator(262144);
    private static final RenderPipeline RENDER_PIPELINE_6 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("minecraft", "rendertype_lequal_depth_test"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_7 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("minecraft", "rendertype_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final int INT_VALUE_110 = 4096;
    public static final RenderLayer BOX_FILL_LAYER = RenderLayer.of(
        "night_esp_box_fill", RenderSetup.builder(RENDER_PIPELINE_6).expectedBufferSize(4096).build()
    );
    public static final RenderLayer BOX_LINE_LAYER = RenderLayer.of(
        "night_esp_box_line", RenderSetup.builder(RENDER_PIPELINE_7).expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_8 = RenderPipelines.register(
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
    private static final RenderPipeline RENDER_PIPELINE_9 = RenderPipelines.register(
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
    private static final RenderPipeline RENDER_PIPELINE_10 = RenderPipelines.register(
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
    private static final RenderPipeline RENDER_PIPELINE_11 = RenderPipelines.register(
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
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "vision_skeleton_no_depth", RenderSetup.builder(RENDER_PIPELINE_8).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_5 = RenderLayer.of(
        "vision_skeleton_depth", RenderSetup.builder(RENDER_PIPELINE_9).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_6 = RenderLayer.of(
        "vision_skeleton_glow_no_depth", RenderSetup.builder(RENDER_PIPELINE_10).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_7 = RenderLayer.of(
        "vision_skeleton_glow_depth", RenderSetup.builder(RENDER_PIPELINE_11).expectedBufferSize(16384).build()
    );

    public static EntityEsp get() {
        return Modules.get(EntityEsp.class);
    }

    private void renderSkeleton(MatrixStack matrixStack, Immediate consumers, Immediate consumers2, PlayerEntity player, float tickDelta, Vec3d cameraPos, Matrix4f positionMatrix) {
        double x = MathHelper.lerp((double)tickDelta, player.lastRenderX, player.getX());
        double d1 = Speed.tpAuraRenderY(player, MathHelper.lerp((double)tickDelta, player.lastRenderY, player.getY()));
        double z = MathHelper.lerp((double)tickDelta, player.lastRenderZ, player.getZ());
        Vec3d vec = new Vec3d(x, d1, z);
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.lastBodyYaw, player.bodyYaw);
        double bodyYaw2 = Math.toRadians((double)bodyYaw);
        Vec3d vec2 = new Vec3d(-Math.cos(bodyYaw2), 0.0, -Math.sin(bodyYaw2));
        Vec3d vec3 = new Vec3d(-Math.sin(bodyYaw2), 0.0, Math.cos(bodyYaw2));
        float scaleXZ = this.scaleXZ.getValue();
        float scaleY = this.scaleY.getValue();
        float lift = this.lift.getValue();
        float animationProgress = player.limbAnimator.getAnimationProgress();
        float speed = MathHelper.clamp(player.limbAnimator.getSpeed(), 0.0F, 1.0F);
        float f6 = MathHelper.sin((double)(animationProgress * 0.6662F + (float) Math.PI)) * speed * 0.75F;
        float f7 = MathHelper.sin((double)(animationProgress * 0.6662F)) * speed * 0.72F;
        Vec3d vec4 = offsetPoint(vec, vec2, vec3, 0.0, 1.78 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec5 = offsetPoint(vec, vec2, vec3, 0.0, 1.48 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec6 = offsetPoint(vec, vec2, vec3, 0.0, 1.35 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec7 = offsetPoint(vec, vec2, vec3, 0.0, 0.78 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec8 = offsetPoint(vec, vec2, vec3, -0.32, 1.38 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec9 = offsetPoint(vec, vec2, vec3, 0.32, 1.38 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec10 = offsetPoint(vec, vec2, vec3, -0.12, 0.76 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec11 = offsetPoint(vec, vec2, vec3, 0.12, 0.76 + (double)lift, 0.0, scaleXZ, scaleY);
        Vec3d vec12 = vec3.multiply(Math.sin((double)f6) * 0.58).add(0.0, -Math.cos((double)f6) * 0.58 * (double)scaleY, 0.0);
        Vec3d vec13 = vec8.add(vec12.multiply(0.5));
        Vec3d vec14 = vec8.add(vec12);
        Vec3d vec15 = vec3.multiply(Math.sin((double)(-f6)) * 0.58).add(0.0, -Math.cos((double)(-f6)) * 0.58 * (double)scaleY, 0.0);
        Vec3d vec16 = vec9.add(vec15.multiply(0.5));
        Vec3d vec17 = vec9.add(vec15);
        Vec3d vec18 = vec3.multiply(Math.sin((double)f7) * 0.68).add(0.0, -Math.cos((double)f7) * 0.68 * (double)scaleY, 0.0);
        Vec3d vec19 = vec10.add(vec18.multiply(0.5));
        Vec3d vec20 = vec10.add(vec18);
        Vec3d vec21 = vec3.multiply(Math.sin((double)(-f7)) * 0.68).add(0.0, -Math.cos((double)(-f7)) * 0.68 * (double)scaleY, 0.0);
        Vec3d vec22 = vec11.add(vec21.multiply(0.5));
        Vec3d vec23 = vec11.add(vec21);
        boolean isFriend = Client.get().friendManager().isFriend(player.getNameForScoreboard());
        int color = isFriend ? ColorUtil.GREEN : this.resolveColor();
        int alpha = (int)(this.boneOpacity.getValue() * 255.0F);
        int k = ColorUtil.replAlpha(color, alpha);
        boolean skeletonThroughWalls = this.skeletonThroughWalls.getValue();
        RenderLayer renderLayer = skeletonThroughWalls ? RENDER_LAYER_6 : RENDER_LAYER_7;
        RenderLayer renderLayer2 = skeletonThroughWalls ? RENDER_LAYER_4 : RENDER_LAYER_5;
        if (this.skeletonGlow.getValue()) {
            VertexConsumer buffer = consumers.getBuffer(renderLayer);
            float f8 = this.glowWidth.getValue() * 0.008F;
            int alpha2 = (int)(this.glowAlpha.getValue() * 255.0F);
            int i1 = ColorUtil.replAlpha(color, alpha2);
            this.drawSkeletonLines(
                buffer,
                positionMatrix,
                cameraPos,
                f8,
                i1,
                vec4,
                vec5,
                vec6,
                vec7,
                vec8,
                vec9,
                vec13,
                vec14,
                vec16,
                vec17,
                vec10,
                vec11,
                vec19,
                vec20,
                vec22,
                vec23
            );
        }

        VertexConsumer buffer = consumers2.getBuffer(renderLayer2);
        float f9 = this.boneThickness.getValue() * 0.004F;
        this.drawSkeletonLines(
            buffer,
            positionMatrix,
            cameraPos,
            f9,
            k,
            vec4,
            vec5,
            vec6,
            vec7,
            vec8,
            vec9,
            vec13,
            vec14,
            vec16,
            vec17,
            vec10,
            vec11,
            vec19,
            vec20,
            vec22,
            vec23
        );
    }

    private static Vec3d offsetPoint(Vec3d vec, Vec3d vec2, Vec3d vec3, double var3, double var5, double var7, float scaleXZ, float scaleY) {
        return vec.add(vec2.multiply(var3 * (double)scaleXZ))
            .add(0.0, var5 * (double)scaleY, 0.0)
            .add(vec3.multiply(var7 * (double)scaleXZ));
    }

    private void drawSkeletonLines(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        float var4,
        int var5,
        Vec3d vec,
        Vec3d vec2,
        Vec3d vec3,
        Vec3d vec4,
        Vec3d vec5,
        Vec3d vec6,
        Vec3d vec7,
        Vec3d vec8,
        Vec3d vec9,
        Vec3d vec10,
        Vec3d vec11,
        Vec3d vec12,
        Vec3d vec13,
        Vec3d vec14,
        Vec3d vec15,
        Vec3d vec16
    ) {
        this.drawThickLine(buffer, positionMatrix, vec2, vec, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec2, vec3, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec3, vec4, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec5, vec6, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec5, vec7, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec7, vec8, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec6, vec9, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec9, vec10, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec11, vec12, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec11, vec13, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec13, vec14, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec12, vec15, cameraPos, var4, var5);
        this.drawThickLine(buffer, positionMatrix, vec15, vec16, cameraPos, var4, var5);
    }

    private void drawThickLine(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d vec, Vec3d vec2, Vec3d cameraPos, float var6, int var7) {
        Vec3d vec3 = vec.subtract(cameraPos);
        Vec3d vec4 = vec2.subtract(cameraPos);
        Vec3d vec5 = vec4.subtract(vec3);
        if (!(vec5.lengthSquared() < 1.0E-5)) {
            Vec3d vec6 = vec3.multiply(-1.0);
            Vec3d cross = vec5.crossProduct(vec6);
            if (cross.lengthSquared() < 1.0E-6) {
                cross = new Vec3d(0.0, 1.0, 0.0);
            } else {
                cross = cross.normalize();
            }

            Vec3d vec7 = cross.multiply((double)var6);
            int i = var7 >> 16 & 0xFF;
            int j = var7 >> 8 & 0xFF;
            int k = var7 & 0xFF;
            int l = var7 >> 24 & 0xFF;
            if (l == 0) {
                l = 255;
            }

            Vec3d vec8 = vec3.subtract(vec7);
            Vec3d vec9 = vec3.add(vec7);
            Vec3d vec10 = vec4.add(vec7);
            Vec3d vec11 = vec4.subtract(vec7);
            buffer.vertex(positionMatrix, (float)vec8.x, (float)vec8.y, (float)vec8.z)
                .texture(-1.0F, 0.0F)
                .color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec9.x, (float)vec9.y, (float)vec9.z)
                .texture(1.0F, 0.0F)
                .color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec10.x, (float)vec10.y, (float)vec10.z)
                .texture(1.0F, 0.0F)
                .color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec11.x, (float)vec11.y, (float)vec11.z)
                .texture(-1.0F, 0.0F)
                .color(i, j, k, l);
        }
    }

    private void renderBox(MatrixStack matrixStack, Immediate consumers, Immediate consumers2, Entity player, float tickDelta) {
        if (player != null) {
            double minX;
            double minY;
            double minZ;
            double maxX;
            double maxY;
            double maxZ;
            int green;
            label14: {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                double d0 = player.lastRenderX + (player.getX() - player.lastRenderX) * (double)tickDelta;
                double d1 = Speed.tpAuraRenderY(player, MathHelper.lerp((double)tickDelta, player.lastRenderY, player.getY()));
                double d2 = player.lastRenderZ + (player.getZ() - player.lastRenderZ) * (double)tickDelta;
                Box boxx = player.getBoundingBox();
                double d3 = 0.0;
                minX = boxx.minX - player.getX() + d0 - d3 - cameraPos.x;
                minY = boxx.minY - player.getY() + d1 - d3 - cameraPos.y;
                minZ = boxx.minZ - player.getZ() + d2 - d3 - cameraPos.z;
                maxX = boxx.maxX - player.getX() + d0 + d3 - cameraPos.x;
                maxY = boxx.maxY - player.getY() + d1 + d3 - cameraPos.y;
                maxZ = boxx.maxZ - player.getZ() + d2 + d3 - cameraPos.z;
                if (player instanceof AbstractClientPlayerEntity player2 && Client.get().friendManager().isFriend(player2.getNameForScoreboard())) {
                    green = ColorUtil.GREEN;
                    break label14;
                }

                green = this.resolveColor();
            }

            int rect = green;
            int[] colors = new int[]{
                ColorUtil.gradient(rect, rect, 0, 7), ColorUtil.gradient(rect, rect, 90, 7), ColorUtil.gradient(rect, rect, 180, 7), ColorUtil.gradient(rect, rect, 270, 7)
            };
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            VertexConsumer buffer = consumers.getBuffer(BOX_FILL_LAYER);
            drawBoxFill(buffer, positionMatrix, minX, minY, minZ, maxX, maxY, maxZ, colors, 10);
            VertexConsumer buffer2 = consumers2.getBuffer(BOX_LINE_LAYER);
            drawBoxOutline(buffer2, positionMatrix, minX, minY, minZ, maxX, maxY, maxZ, colors, 255, 0.12, 0.08);
        }
    }

    public static boolean hasArmor(PlayerEntity player) {
        return !player.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    private void drawHealthBar(boolean var1, Vector4d vector4D, Entity player) {
        int color = var1 ? ColorUtil.getColor(100, 200, 100) : ColorUtil.fade(1);
        float x = (float)vector4D.x;
        float y = (float)vector4D.y;
        float z = (float)vector4D.z;
        float w = (float)vector4D.w;
        float halfFramebufferWidth = (z - x) / 3.0F;
        Unnamed_Ddm.Inner_fn.rect(x - 0.5F, y - 0.5F, halfFramebufferWidth, 0.5F, color);
        Unnamed_Ddm.Inner_fn.rect(x - 0.5F, y, 0.5F, halfFramebufferWidth + 0.5F, color);
        Unnamed_Ddm.Inner_fn.rect(x - 0.5F, w - halfFramebufferWidth - 0.5F, 0.5F, halfFramebufferWidth, color);
        Unnamed_Ddm.Inner_fn.rect(x - 0.5F, w - 0.5F, halfFramebufferWidth, 0.5F, color);
        Unnamed_Ddm.Inner_fn.rect(z - halfFramebufferWidth + 1.0F, y - 0.5F, halfFramebufferWidth, 0.5F, color);
        Unnamed_Ddm.Inner_fn.rect(z + 0.5F, y, 0.5F, halfFramebufferWidth + 0.5F, color);
        Unnamed_Ddm.Inner_fn.rect(z + 0.5F, w - halfFramebufferWidth - 0.5F, 0.5F, halfFramebufferWidth, color);
        Unnamed_Ddm.Inner_fn.rect(z - halfFramebufferWidth + 1.0F, w - 0.5F, halfFramebufferWidth, 0.5F, color);
    }

    private boolean shouldDrawSkeleton(PlayerEntity player) {
        if (player != mc.player) {
            return !this.skeletonTargets.get("Players").getValue() ? false : !this.skeletonTargets.get("Naked only").getValue() || !hasArmor(player);
        } else {
            return this.skeletonTargets.get("Self").getValue() && !mc.options.getPerspective().isFirstPerson();
        }
    }

    public int resolveColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.list16.clear();
        if (mc.world != null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity) {
                    PlayerEntity entity2 = (PlayerEntity)entity;
                    if (this.player.getValue()
                        && (entity2.getCustomName() == null || !entity2.getCustomName().getString().startsWith("Ghost_"))
                        && (!this.ignoreNaked.getValue() || hasArmor(entity2))) {
                        this.list16.add(entity);
                    }
                } else if (entity instanceof LivingEntity) {
                    if (this.mobs.getValue()) {
                        this.list16.add(entity);
                    }
                } else if (entity instanceof ItemEntity && this.items.getValue()) {
                    this.list16.add(entity);
                }
            }
        }
    }

    @Subscribe
    public void onTick(RenderEvent renderEvent) {
        float tickDelta = renderEvent.getTickDelta();
        if (mc.world != null && mc.player != null) {
            boolean flag = this.box.is("3D") && !this.list16.isEmpty();
            boolean skeleton = this.skeleton.getValue();
            if (flag || skeleton) {
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator15);
                Immediate consumers2 = VertexConsumerProvider.immediate(this.bufferAllocator16);
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                if (flag) {
                    for (Entity player : this.list16) {
                        if ((player != mc.player || !mc.options.getPerspective().isFirstPerson())
                            && MathUtil.isInFrontOfCamera(player.getBoundingBox().getCenter())) {
                            this.renderBox(matrixStack, consumers, consumers2, player, tickDelta);
                        }
                    }

                    consumers.draw();
                    consumers2.draw();
                }

                if (skeleton) {
                    for (PlayerEntity player : mc.world.getPlayers()) {
                        if (this.shouldDrawSkeleton(player) && MathUtil.isInFrontOfCamera(player.getBoundingBox().getCenter())) {
                            this.renderSkeleton(matrixStack, consumers, consumers2, player, tickDelta, cameraPos, positionMatrix);
                        }
                    }
                }

                consumers.draw();
                consumers2.draw();
            }
        }
    }

    @Subscribe
    public void onTick(DisplayEvent displayEvent) {
        float partialTicks = displayEvent.getPartialTicks();
        if (mc.world != null && mc.player != null && this.box.is("2D")) {
            for (Entity player : this.list16) {
                Vector4d vector4D = MathUtil.getVector4D(player, partialTicks);
                float distance = (float)mc.gameRenderer.getCamera().getCameraPos().distanceTo(player.getBoundingBox().getCenter());
                if (!MathUtil.cantSee(vector4D) && !(distance < 1.0F)) {
                    boolean var10000;
                    label22: {
                        if (player instanceof PlayerEntity player2 && Client.get().friendManager().isFriend(player2.getName().getString())) {
                            var10000 = true;
                            break label22;
                        }

                        var10000 = false;
                    }

                    boolean flag = var10000;
                    this.drawHealthBar(flag, vector4D, player);
                }
            }
        }
    }

    public static void drawDashedLineSegment(
        VertexConsumer consumer,
        Matrix4f matrix,
        double x1,
        double y1,
        double z1,
        double x2,
        double y2,
        double z2,
        int startColor,
        int endColor,
        double var16,
        double var18
    ) {
        double d0 = x2 - x1;
        double d1 = y2 - y1;
        double d2 = z2 - z1;
        double length = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        if (!(length < 0.001)) {
            double d4 = d0 / length;
            double d5 = d1 / length;
            double d6 = d2 / length;
            int i = startColor >> 16 & 0xFF;
            int j = startColor >> 8 & 0xFF;
            int k = startColor & 0xFF;
            int l = startColor >> 24 & 0xFF;
            int i1 = endColor >> 16 & 0xFF;
            int j1 = endColor >> 8 & 0xFF;
            int k1 = endColor & 0xFF;
            int l1 = endColor >> 24 & 0xFF;
            double d7 = var16 + var18;

            for (double d8 = 0.0; d8 < length; d8 += d7) {
                double d9 = Math.min(d8 + var16, length);
                if (d9 > d8) {
                    double d10 = x1 + d4 * d8;
                    double d11 = y1 + d5 * d8;
                    double d12 = z1 + d6 * d8;
                    double d13 = x1 + d4 * d9;
                    double d14 = y1 + d5 * d9;
                    double d15 = z1 + d6 * d9;
                    double d16 = d8 / length;
                    int i2 = (int)((double)i + (double)(i1 - i) * d16);
                    int j2 = (int)((double)j + (double)(j1 - j) * d16);
                    int k2 = (int)((double)k + (double)(k1 - k) * d16);
                    int l2 = (int)((double)l + (double)(l1 - l) * d16);
                    consumer.vertex(matrix, (float)d10, (float)d11, (float)d12).color(i2, j2, k2, l2);
                    d16 = d9 / length;
                    i2 = (int)((double)i + (double)(i1 - i) * d16);
                    j2 = (int)((double)j + (double)(j1 - j) * d16);
                    k2 = (int)((double)k + (double)(k1 - k) * d16);
                    l2 = (int)((double)l + (double)(l1 - l) * d16);
                    consumer.vertex(matrix, (float)d13, (float)d14, (float)d15).color(i2, j2, k2, l2);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list16.clear();
        this.bufferAllocator15.clear();
        this.bufferAllocator16.clear();
    }

    public static void drawBoxFill(
        VertexConsumer consumer, Matrix4f matrix, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int[] colors, int alpha
    ) {
        int i = ColorUtil.replAlpha(colors[0], alpha);
        int j = ColorUtil.replAlpha(colors[1], alpha);
        int k = ColorUtil.replAlpha(colors[2], alpha);
        int l = ColorUtil.replAlpha(colors[3], alpha);
        float minX2 = (float)minX;
        float maxX2 = (float)maxX;
        float minY2 = (float)minY;
        float maxY2 = (float)maxY;
        float minZ2 = (float)minZ;
        float maxZ2 = (float)maxZ;
        consumer.vertex(matrix, minX2, minY2, minZ2).color(i);
        consumer.vertex(matrix, maxX2, minY2, minZ2).color(j);
        consumer.vertex(matrix, maxX2, minY2, maxZ2).color(k);
        consumer.vertex(matrix, minX2, minY2, maxZ2).color(l);
        consumer.vertex(matrix, minX2, maxY2, minZ2).color(i);
        consumer.vertex(matrix, minX2, maxY2, maxZ2).color(l);
        consumer.vertex(matrix, maxX2, maxY2, maxZ2).color(k);
        consumer.vertex(matrix, maxX2, maxY2, minZ2).color(j);
        consumer.vertex(matrix, minX2, minY2, maxZ2).color(l);
        consumer.vertex(matrix, maxX2, minY2, maxZ2).color(k);
        consumer.vertex(matrix, maxX2, maxY2, maxZ2).color(k);
        consumer.vertex(matrix, minX2, maxY2, maxZ2).color(l);
        consumer.vertex(matrix, maxX2, minY2, minZ2).color(j);
        consumer.vertex(matrix, minX2, minY2, minZ2).color(i);
        consumer.vertex(matrix, minX2, maxY2, minZ2).color(i);
        consumer.vertex(matrix, maxX2, maxY2, minZ2).color(j);
        consumer.vertex(matrix, minX2, minY2, minZ2).color(i);
        consumer.vertex(matrix, minX2, minY2, maxZ2).color(l);
        consumer.vertex(matrix, minX2, maxY2, maxZ2).color(l);
        consumer.vertex(matrix, minX2, maxY2, minZ2).color(i);
        consumer.vertex(matrix, maxX2, minY2, maxZ2).color(k);
        consumer.vertex(matrix, maxX2, minY2, minZ2).color(j);
        consumer.vertex(matrix, maxX2, maxY2, minZ2).color(j);
        consumer.vertex(matrix, maxX2, maxY2, maxZ2).color(k);
    }

    public static void drawBoxOutline(
        VertexConsumer consumer,
        Matrix4f matrix,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        int[] colors,
        int alpha,
        double var16,
        double var18
    ) {
        int[] aint = new int[4];

        for (int i = 0; i < 4; i++) {
            aint[i] = ColorUtil.replAlpha(colors[i], alpha);
        }

        drawDashedLineSegment(consumer, matrix, minX, minY, minZ, maxX, minY, minZ, aint[0], aint[1], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, minY, minZ, maxX, minY, maxZ, aint[1], aint[2], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, minY, maxZ, minX, minY, maxZ, aint[2], aint[3], var16, var18);
        drawDashedLineSegment(consumer, matrix, minX, minY, maxZ, minX, minY, minZ, aint[3], aint[0], var16, var18);
        drawDashedLineSegment(consumer, matrix, minX, maxY, minZ, maxX, maxY, minZ, aint[0], aint[1], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, aint[1], aint[2], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, aint[2], aint[3], var16, var18);
        drawDashedLineSegment(consumer, matrix, minX, maxY, maxZ, minX, maxY, minZ, aint[3], aint[0], var16, var18);
        drawDashedLineSegment(consumer, matrix, minX, minY, minZ, minX, maxY, minZ, aint[0], aint[0], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, aint[1], aint[1], var16, var18);
        drawDashedLineSegment(consumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, aint[2], aint[2], var16, var18);
        drawDashedLineSegment(consumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, aint[3], aint[3], var16, var18);
    }
}
