package zelesta.topka.features.module.impl.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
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
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "Ghosted",
    desc = "Player ghost trails",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Ghosted extends Module {
    public final ModeSetting trigger = new ModeSetting(this, "Trigger", "Always", "Only jumps");
    public final ModeSetting show = new ModeSetting(this, "Show", "Only BiomeAccessAccessor", "Everyone");
    public final BooleanSetting firstPerson = new BooleanSetting(this, "In first person", false);
    public final BooleanSetting fill = new BooleanSetting(this, "Fill", true);
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", true);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -39836).setVisible(() -> this.colorMode.is("Custom"));
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.45F, 0.05F, 1.0F, 0.05F).setVisible(this.glow::getValue);
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F).setVisible(this.glow::getValue);
    public final NumberSetting lifetime = new NumberSetting(this, "Lifetime", 1500.0F, 500.0F, 3000.0F, 50.0F);
    private static final long LONG_VALUE_33 = 500L;
    private static final double DOUBLE_VALUE_108 = 0.09;
    private static final int INT_VALUE_120 = 10;
    private static final int INT_VALUE_121 = 6;
    private static final int INT_VALUE_122 = 6;
    public static final int POSE_FLOATS = 37;
    private static final float FLOAT_VALUE_68 = 0.9375F;
    private static final float FLOAT_VALUE_69 = 1.501F;
    private static final float FLOAT_VALUE_70 = 0.0625F;
    private static final float[][] FLOAT_VALUES_2 = new float[][]{
        {-4.0F, -8.0F, -4.0F, 4.0F, 0.0F, 4.0F},
        {-4.0F, 0.0F, -2.0F, 4.0F, 12.0F, 2.0F},
        {-3.0F, -2.0F, -2.0F, 1.0F, 10.0F, 2.0F},
        {-1.0F, -2.0F, -2.0F, 3.0F, 10.0F, 2.0F},
        {-2.0F, 0.0F, -2.0F, 2.0F, 12.0F, 2.0F},
        {-2.0F, 0.0F, -2.0F, 2.0F, 12.0F, 2.0F}
    };
    private static final float[][] FLOAT_VALUES_3 = new float[][]{
        {0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}, {-5.0F, 2.0F, 0.0F}, {5.0F, 2.0F, 0.0F}, {-1.9F, 12.0F, 0.0F}, {1.9F, 12.0F, 0.0F}
    };
    private static final Map<Integer, float[]> MAP_2 = new ConcurrentHashMap<>();
    private final Map<UUID, ArrayDeque<Ghosted.Data_ip>> map24 = new ConcurrentHashMap<>();
    private final Map<UUID, Vec3d> map25 = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator20 = new BufferAllocator(32768);
    private static final float FLOAT_VALUE_71 = 0.4F;

    public static Ghosted get() {
        return Modules.get(Ghosted.class);
    }

    private static void capturePose(AbstractClientPlayerEntity player) {
        if (mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerEntityRenderer playerEntityRenderer) {
            PlayerEntityRenderState andUpdateRenderState = (PlayerEntityRenderState)playerEntityRenderer.getAndUpdateRenderState(player, mc.getRenderTickCounter().getTickProgress(false));
            playerEntityRenderer.getModel().setAngles(andUpdateRenderState);
        }
    }

    public void clearGhosts(UUID uuid) {
        this.map24.remove(uuid);
    }

    public void clearGhosts() {
        this.map24.clear();
    }

    public static void onModelPosed(PlayerEntityRenderState playerEntityRenderState, PlayerEntityModel playerEntityModel) {
        if (MAP_2.size() > 512) {
            MAP_2.clear();
        }

        float[] afloat = new float[37];
        afloat[0] = playerEntityRenderState.bodyYaw;
        storePart(afloat, 0, playerEntityModel.head);
        storePart(afloat, 1, playerEntityModel.body);
        storePart(afloat, 2, playerEntityModel.rightArm);
        storePart(afloat, 3, playerEntityModel.leftArm);
        storePart(afloat, 4, playerEntityModel.rightLeg);
        storePart(afloat, 5, playerEntityModel.leftLeg);
        MAP_2.put(playerEntityRenderState.id, afloat);
    }

    public static void drawPose(
        MatrixStack matrixStack, Immediate consumers, Vec3d cameraPos, Vec3d zero, float[] var4, float var5, int color, int alpha, boolean fill, boolean outline
    ) {
        int[] colors = new int[]{color, color, color, color};
        matrixStack.push();
        matrixStack.translate(zero.x - cameraPos.x, zero.y - cameraPos.y, zero.z - cameraPos.z);
        matrixStack.scale(var5, var5, var5);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - var4[0]));
        matrixStack.scale(-0.9375F, -0.9375F, 0.9375F);
        matrixStack.translate(0.0F, -1.501F, 0.0F);
        if (fill) {
            renderPose(matrixStack, consumers.getBuffer(EntityEsp.BOX_FILL_LAYER), var4, colors, Math.round((float)alpha * 0.4F), true);
        }

        if (outline) {
            renderPose(matrixStack, consumers.getBuffer(EntityEsp.BOX_LINE_LAYER), var4, colors, alpha, false);
        }

        matrixStack.pop();
    }

    public static float[] poseOrNeutral(PlayerEntity player) {
        float[] afloat = poseOf(player);
        return afloat != null ? (float[])afloat.clone() : createPose(player.getBodyYaw());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearAll();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.map24.isEmpty() && (this.fill.getValue() || this.outline.getValue())) {
            long now = System.currentTimeMillis();
            long lifetime = this.lifetime.getValue().longValue();
            boolean isFirstPerson = mc.options.getPerspective().isFirstPerson();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            String colorMode = this.colorMode.getValue();

            int color = switch (colorMode) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> GlassTheme.getVisualColor();
            };
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator20);
            GlowScene glowScene = null;
            if (this.glow.getValue()) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            ArrayList list = new ArrayList();

            for (Entry entry : this.map24.entrySet()) {
                boolean flag1 = mc.player.getUuid().equals(entry.getKey());
                if (!flag1 || !isFirstPerson || this.firstPerson.getValue()) {
                    for (Ghosted.Data_ip data : (ArrayDeque<Ghosted.Data_ip>)entry.getValue()) {
                        float f = (float)(now - data.born()) / (float)lifetime;
                        int alpha = (int)(200.0F * (1.0F - f));
                        if (alpha >= 10) {
                            list.add(data);
                            this.renderGhost(matrixStack, consumers, cameraPos, data, BabyMod.scaleFor(flag1), color, alpha);
                        }
                    }
                }
            }

            consumers.draw();
            if (glowScene != null && !list.isEmpty()) {
                glowScene.finishSolid(color, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            long lifetime = this.lifetime.getValue().longValue();
            Iterator iterator = this.map24.entrySet().iterator();

            while (iterator.hasNext()) {
                ArrayDeque<Ghosted.Data_ip> arrayDeque = (ArrayDeque<Ghosted.Data_ip>)((Entry)iterator.next()).getValue();
                arrayDeque.removeIf(data -> now - data.born() > lifetime);
                if (arrayDeque.isEmpty()) {
                    iterator.remove();
                }
            }

            for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                UUID uuid = player.getUuid();
                if (player.isDead()) {
                    this.map25.remove(uuid);
                } else if (player != mc.player && !this.show.is("Everyone")) {
                    this.map25.remove(uuid);
                } else {
                    Vec3d entityPos = player.getEntityPos();
                    Vec3d vec = this.map25.put(uuid, entityPos);
                    boolean flag;
                    if (this.trigger.is("Only jumps")) {
                        flag = !player.isOnGround() && player.getVelocity().y > 0.0;
                    } else {
                        flag = vec != null && vec.squaredDistanceTo(entityPos) > 0.09;
                    }

                    if (flag) {
                        ArrayDeque ifAbsent = this.map24.computeIfAbsent(uuid, uuid2 -> new ArrayDeque<>());
                        Ghosted.Data_ip data = (Ghosted.Data_ip)ifAbsent.peekLast();
                        if (data == null || now - data.born() >= 500L) {
                            ifAbsent.addLast(new Ghosted.Data_ip(vec != null ? vec : entityPos, poseOrNeutral(player), now));

                            while (ifAbsent.size() > 10) {
                                ifAbsent.removeFirst();
                            }
                        }
                    }
                }
            }

            this.map25.keySet().removeIf(uuid -> mc.world.getPlayerByUuid(uuid) == null);
        } else {
            this.clearAll();
        }
    }

    public void spawnGhost(PlayerEntity player) {
        if (mc.world != null) {
            ArrayDeque ifAbsent = this.map24.computeIfAbsent(UUID.randomUUID(), uuid -> new ArrayDeque<>());
            ifAbsent.addLast(new Ghosted.Data_ip(player.getEntityPos(), poseOrNeutral(player), System.currentTimeMillis()));

            while (ifAbsent.size() > 10) {
                ifAbsent.removeFirst();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearAll();
    }

    public static float[] poseOf(PlayerEntity player) {
        if (player == mc.player && mc.options.getPerspective().isFirstPerson()) {
            capturePose((AbstractClientPlayerEntity)player);
        }

        return MAP_2.get(player.getId());
    }

    private void renderGhost(MatrixStack matrixStack, Immediate consumers, Vec3d cameraPos, Ghosted.Data_ip data, float var5, int color, int alpha) {
        drawPose(matrixStack, consumers, cameraPos, data.position(), data.pose(), var5, color, alpha, this.fill.getValue(), this.outline.getValue());
    }

    private static float[] createPose(float bodyYaw) {
        float[] afloat = new float[37];
        afloat[0] = bodyYaw;

        for (int i = 0; i < 6; i++) {
            System.arraycopy(FLOAT_VALUES_3[i], 0, afloat, 1 + i * 6, 3);
        }

        return afloat;
    }

    private static void renderPose(MatrixStack matrixStack, VertexConsumer buffer, float[] var2, int[] colors, int alpha, boolean var5) {
        for (int i = 0; i < 6; i++) {
            int j = 1 + i * 6;
            matrixStack.push();
            matrixStack.translate(var2[j] * 0.0625F, var2[j + 1] * 0.0625F, var2[j + 2] * 0.0625F);
            matrixStack.multiply(new Quaternionf().rotationZYX(var2[j + 5], var2[j + 4], var2[j + 3]));
            float[] afloat = FLOAT_VALUES_2[i];
            drawPartBox(
                buffer,
                matrixStack.peek().getPositionMatrix(),
                afloat[0] * 0.0625F,
                afloat[1] * 0.0625F,
                afloat[2] * 0.0625F,
                afloat[3] * 0.0625F,
                afloat[4] * 0.0625F,
                afloat[5] * 0.0625F,
                colors,
                alpha,
                var5
            );
            matrixStack.pop();
        }
    }

    private static void drawPartBox(
        VertexConsumer consumer, Matrix4f matrix, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int[] colors, int alpha, boolean var10
    ) {
        if (var10) {
            EntityEsp.drawBoxFill(consumer, matrix, (double)minX, (double)minY, (double)minZ, (double)maxX, (double)maxY, (double)maxZ, colors, alpha);
        } else {
            EntityEsp.drawBoxOutline(consumer, matrix, (double)minX, (double)minY, (double)minZ, (double)maxX, (double)maxY, (double)maxZ, colors, alpha, 10.0, 0.01);
        }
    }

    private void clearAll() {
        this.map24.clear();
        this.map25.clear();
        MAP_2.clear();
    }

    private static void storePart(float[] var0, int var1, ModelPart modelPart) {
        int i = 1 + var1 * 6;
        var0[i] = modelPart.originX;
        var0[i + 1] = modelPart.originY;
        var0[i + 2] = modelPart.originZ;
        var0[i + 3] = modelPart.pitch;
        var0[i + 4] = modelPart.yaw;
        var0[i + 5] = modelPart.roll;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ip(Vec3d position, float[] pose, long born) {
    }
}
