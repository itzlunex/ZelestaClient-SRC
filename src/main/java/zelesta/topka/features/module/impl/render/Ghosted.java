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
    private static final long LONG_VALUE = 500L;
    private static final double DOUBLE_VALUE = 0.09;
    private static final int INT_VALUE = 10;
    private static final int INT_VALUE_2 = 6;
    private static final int INT_VALUE_3 = 6;
    public static final int POSE_FLOATS = 37;
    private static final float FLOAT_VALUE = 0.9375F;
    private static final float FLOAT_VALUE_2 = 1.501F;
    private static final float FLOAT_VALUE_3 = 0.0625F;
    private static final float[][] FLOAT_VALUES = new float[][]{
        {-4.0F, -8.0F, -4.0F, 4.0F, 0.0F, 4.0F},
        {-4.0F, 0.0F, -2.0F, 4.0F, 12.0F, 2.0F},
        {-3.0F, -2.0F, -2.0F, 1.0F, 10.0F, 2.0F},
        {-1.0F, -2.0F, -2.0F, 3.0F, 10.0F, 2.0F},
        {-2.0F, 0.0F, -2.0F, 2.0F, 12.0F, 2.0F},
        {-2.0F, 0.0F, -2.0F, 2.0F, 12.0F, 2.0F}
    };
    private static final float[][] FLOAT_VALUES_2 = new float[][]{
        {0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}, {-5.0F, 2.0F, 0.0F}, {5.0F, 2.0F, 0.0F}, {-1.9F, 12.0F, 0.0F}, {1.9F, 12.0F, 0.0F}
    };
    private static final Map<Integer, float[]> MAP = new ConcurrentHashMap<>();
    private final Map<UUID, ArrayDeque<Ghosted.Data_ip>> map = new ConcurrentHashMap<>();
    private final Map<UUID, Vec3d> map2 = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private static final float FLOAT_VALUE_4 = 0.4F;

    public static Ghosted get() {
        return Modules.get(Ghosted.class);
    }

    private static void priv_gii(AbstractClientPlayerEntity var0) {
        if (mc.getEntityRenderDispatcher().getRenderer(var0) instanceof PlayerEntityRenderer playerentityrenderer) {
            PlayerEntityRenderState playerentityrenderstate = (PlayerEntityRenderState)playerentityrenderer.getAndUpdateRenderState(var0, mc.getRenderTickCounter().getTickProgress(false));
            playerentityrenderer.getModel().setAngles(playerentityrenderstate);
        }
    }

    public void clearGhosts(UUID var1) {
        this.map.remove(var1);
    }

    public void clearGhosts() {
        this.map.clear();
    }

    public static void onModelPosed(PlayerEntityRenderState var0, PlayerEntityModel var1) {
        if (MAP.size() > 512) {
            MAP.clear();
        }

        float[] afloat = new float[37];
        afloat[0] = var0.bodyYaw;
        priv_vii(afloat, 0, var1.head);
        priv_vii(afloat, 1, var1.body);
        priv_vii(afloat, 2, var1.rightArm);
        priv_vii(afloat, 3, var1.leftArm);
        priv_vii(afloat, 4, var1.rightLeg);
        priv_vii(afloat, 5, var1.leftLeg);
        MAP.put(var0.id, afloat);
    }

    public static void drawPose(
        MatrixStack var0, Immediate var1, Vec3d var2, Vec3d var3, float[] var4, float var5, int var6, int var7, boolean var8, boolean var9
    ) {
        int[] aint = new int[]{var6, var6, var6, var6};
        var0.push();
        var0.translate(var3.x - var2.x, var3.y - var2.y, var3.z - var2.z);
        var0.scale(var5, var5, var5);
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - var4[0]));
        var0.scale(-0.9375F, -0.9375F, 0.9375F);
        var0.translate(0.0F, -1.501F, 0.0F);
        if (var8) {
            priv_pii(var0, var1.getBuffer(EntityEsp.BOX_FILL_LAYER), var4, aint, Math.round((float)var7 * 0.4F), true);
        }

        if (var9) {
            priv_pii(var0, var1.getBuffer(EntityEsp.BOX_LINE_LAYER), var4, aint, var7, false);
        }

        var0.pop();
    }

    public static float[] poseOrNeutral(PlayerEntity var0) {
        float[] afloat = poseOf(var0);
        return afloat != null ? (float[])afloat.clone() : priv_oii(var0.getBodyYaw());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_uii();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.map.isEmpty() && (this.fill.getValue() || this.outline.getValue())) {
            long i = System.currentTimeMillis();
            long j = this.lifetime.getValue().longValue();
            boolean flag = mc.options.getPerspective().isFirstPerson();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            String s = this.colorMode.getValue();

            int k = switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> GlassTheme.getVisualColor();
            };
            MatrixStack matrixstack = var1.getMatrixStack();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            GlowScene glowscene = null;
            if (this.glow.getValue()) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            ArrayList arraylist = new ArrayList();

            for (Entry entry : this.map.entrySet()) {
                boolean flag1 = mc.player.getUuid().equals(entry.getKey());
                if (!flag1 || !flag || this.firstPerson.getValue()) {
                    for (Ghosted.Data_ip ghosted$data_ip : (ArrayDeque<Ghosted.Data_ip>)entry.getValue()) {
                        float f = (float)(i - ghosted$data_ip.born()) / (float)j;
                        int l = (int)(200.0F * (1.0F - f));
                        if (l >= 10) {
                            arraylist.add(ghosted$data_ip);
                            this.priv_fii(matrixstack, immediate, vec3d, ghosted$data_ip, BabyMod.scaleFor(flag1), k, l);
                        }
                    }
                }
            }

            immediate.draw();
            if (glowscene != null && !arraylist.isEmpty()) {
                glowscene.finishSolid(k, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            long j = this.lifetime.getValue().longValue();
            Iterator iterator = this.map.entrySet().iterator();

            while (iterator.hasNext()) {
                ArrayDeque<Ghosted.Data_ip> arraydeque = (ArrayDeque<Ghosted.Data_ip>)((Entry)iterator.next()).getValue();
                arraydeque.removeIf(var4x -> i - var4x.born() > j);
                if (arraydeque.isEmpty()) {
                    iterator.remove();
                }
            }

            for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
                UUID uuid = abstractclientplayerentity.getUuid();
                if (abstractclientplayerentity.isDead()) {
                    this.map2.remove(uuid);
                } else if (abstractclientplayerentity != mc.player && !this.show.is("Everyone")) {
                    this.map2.remove(uuid);
                } else {
                    Vec3d vec3d = abstractclientplayerentity.getEntityPos();
                    Vec3d vec3d1 = this.map2.put(uuid, vec3d);
                    boolean flag;
                    if (this.trigger.is("Only jumps")) {
                        flag = !abstractclientplayerentity.isOnGround() && abstractclientplayerentity.getVelocity().y > 0.0;
                    } else {
                        flag = vec3d1 != null && vec3d1.squaredDistanceTo(vec3d) > 0.09;
                    }

                    if (flag) {
                        ArrayDeque arraydeque1 = this.map.computeIfAbsent(uuid, var0 -> new ArrayDeque<>());
                        Ghosted.Data_ip ghosted$data_ip = (Ghosted.Data_ip)arraydeque1.peekLast();
                        if (ghosted$data_ip == null || i - ghosted$data_ip.born() >= 500L) {
                            arraydeque1.addLast(new Ghosted.Data_ip(vec3d1 != null ? vec3d1 : vec3d, poseOrNeutral(abstractclientplayerentity), i));

                            while (arraydeque1.size() > 10) {
                                arraydeque1.removeFirst();
                            }
                        }
                    }
                }
            }

            this.map2.keySet().removeIf(var0 -> mc.world.getPlayerByUuid(var0) == null);
        } else {
            this.priv_uii();
        }
    }

    public void spawnGhost(PlayerEntity var1) {
        if (mc.world != null) {
            ArrayDeque arraydeque = this.map.computeIfAbsent(UUID.randomUUID(), var0 -> new ArrayDeque<>());
            arraydeque.addLast(new Ghosted.Data_ip(var1.getEntityPos(), poseOrNeutral(var1), System.currentTimeMillis()));

            while (arraydeque.size() > 10) {
                arraydeque.removeFirst();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_uii();
    }

    public static float[] poseOf(PlayerEntity var0) {
        if (var0 == mc.player && mc.options.getPerspective().isFirstPerson()) {
            priv_gii((AbstractClientPlayerEntity)var0);
        }

        return MAP.get(var0.getId());
    }

    private void priv_fii(MatrixStack var1, Immediate var2, Vec3d var3, Ghosted.Data_ip var4, float var5, int var6, int var7) {
        drawPose(var1, var2, var3, var4.position(), var4.pose(), var5, var6, var7, this.fill.getValue(), this.outline.getValue());
    }

    private static float[] priv_oii(float var0) {
        float[] afloat = new float[37];
        afloat[0] = var0;

        for (int i = 0; i < 6; i++) {
            System.arraycopy(FLOAT_VALUES_2[i], 0, afloat, 1 + i * 6, 3);
        }

        return afloat;
    }

    private static void priv_pii(MatrixStack var0, VertexConsumer var1, float[] var2, int[] var3, int var4, boolean var5) {
        for (int i = 0; i < 6; i++) {
            int j = 1 + i * 6;
            var0.push();
            var0.translate(var2[j] * 0.0625F, var2[j + 1] * 0.0625F, var2[j + 2] * 0.0625F);
            var0.multiply(new Quaternionf().rotationZYX(var2[j + 5], var2[j + 4], var2[j + 3]));
            float[] afloat = FLOAT_VALUES[i];
            priv_wii(
                var1,
                var0.peek().getPositionMatrix(),
                afloat[0] * 0.0625F,
                afloat[1] * 0.0625F,
                afloat[2] * 0.0625F,
                afloat[3] * 0.0625F,
                afloat[4] * 0.0625F,
                afloat[5] * 0.0625F,
                var3,
                var4,
                var5
            );
            var0.pop();
        }
    }

    private static void priv_wii(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, int[] var8, int var9, boolean var10
    ) {
        if (var10) {
            EntityEsp.drawBoxFill(var0, var1, (double)var2, (double)var3, (double)var4, (double)var5, (double)var6, (double)var7, var8, var9);
        } else {
            EntityEsp.drawBoxOutline(var0, var1, (double)var2, (double)var3, (double)var4, (double)var5, (double)var6, (double)var7, var8, var9, 10.0, 0.01);
        }
    }

    private void priv_uii() {
        this.map.clear();
        this.map2.clear();
        MAP.clear();
    }

    private static void priv_vii(float[] var0, int var1, ModelPart var2) {
        int i = 1 + var1 * 6;
        var0[i] = var2.originX;
        var0[i + 1] = var2.originY;
        var0[i + 2] = var2.originZ;
        var0[i + 3] = var2.pitch;
        var0[i + 4] = var2.yaw;
        var0[i + 5] = var2.roll;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ip(Vec3d position, float[] pose, long born) {
    }
}
