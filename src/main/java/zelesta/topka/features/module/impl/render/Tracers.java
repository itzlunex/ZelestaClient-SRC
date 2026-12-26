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
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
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
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.player.TeamUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Tracers",
    category = Category.RENDER,
    desc = "Entity tracer lines"
)
@Environment(EnvType.CLIENT)
public class Tracers extends Module {
    public final MultiModeSetting targets = new MultiModeSetting(
        this,
        "Targets",
        BooleanSetting.of("Players", true),
        BooleanSetting.of("Friends", true),
        BooleanSetting.of("Monsters", false),
        BooleanSetting.of("Animals", false)
    );
    public final ModeSetting stemAnchor = new ModeSetting(this, "Start point", "Crosshair", "Screen center", "Feet");
    public final ModeSetting targetAnchor = new ModeSetting(this, "Target point", "Feet", "Center", "Head");
    public final BooleanSetting onlyNotVisible = new BooleanSetting(this, "Only offscreen", false);
    public final BooleanSetting onlyNetherite = new BooleanSetting(this, "Only netherite", false);
    public final BooleanSetting pinkElytra = new BooleanSetting(this, "Pink elytra", false);
    public final BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", true);
    public final BooleanSetting lineGlow = new BooleanSetting(this, "Line glow", true);
    public final NumberSetting lineWidth = new NumberSetting(this, "Line width", 1.5F, 0.5F, 5.0F, 0.1F);
    public final NumberSetting glowWidth = new NumberSetting(this, "Glow width", 3.5F, 1.0F, 8.0F, 0.5F);
    public final NumberSetting maxDistance = new NumberSetting(this, "Max distance", 150.0F, 20.0F, 300.0F, 5.0F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Entity type", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting playersColor = new ColorSetting(this, "Players color", -48060).setVisible(() -> this.colorMode.is("Entity type"));
    public final ColorSetting friendsColor = new ColorSetting(this, "Friends color", -12255420).setVisible(() -> this.colorMode.is("Entity type"));
    public final ColorSetting mobsColor = new ColorSetting(this, "Mobs color", -22016).setVisible(() -> this.colorMode.is("Entity type"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public final ModeSetting teammates = new ModeSetting(this, "Teammates", "Normal", "Team color", "Hide");
    public final ColorSetting teammateColor = new ColorSetting(this, "Teammate color", -13395457).setVisible(() -> this.teammates.is("Team color"));
    public final BooleanSetting offscreenArrows = new BooleanSetting(this, "Offscreen arrows", true);
    public final NumberSetting arrowRadius = new NumberSetting(this, "Arrow radius", 120.0F, 50.0F, 250.0F, 5.0F)
        .setVisible(() -> this.offscreenArrows.getValue());
    public final NumberSetting arrowSize = new NumberSetting(this, "Arrow size", 12.0F, 6.0F, 24.0F, 1.0F).setVisible(() -> this.offscreenArrows.getValue());
    public final BooleanSetting showDistance = new BooleanSetting(this, "Show distance", true).setVisible(() -> this.offscreenArrows.getValue());
    public final BooleanSetting showNames = new BooleanSetting(this, "Show names", false).setVisible(() -> this.offscreenArrows.getValue());
    private final BufferAllocator bufferAllocator = new BufferAllocator(131072);
    private final List<Tracers.Data_lq> list = new ArrayList<>();
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/arrow.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_ribbon_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_ribbon_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_glow_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_glow_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "tracers_ribbon_no_depth", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "tracers_ribbon_depth", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "tracers_glow_no_depth", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "tracers_glow_depth", RenderSetup.builder(RENDER_PIPELINE_4).expectedBufferSize(16384).build()
    );

    public static Tracers get() {
        return Modules.get(Tracers.class);
    }

    private static boolean priv_zke(PlayerEntity var0) {
        for (EquipmentSlot equipmentslot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack itemstack = var0.getEquippedStack(equipmentslot);
            if (itemstack.isOf(Items.NETHERITE_HELMET)
                || itemstack.isOf(Items.NETHERITE_CHESTPLATE)
                || itemstack.isOf(Items.NETHERITE_LEGGINGS)
                || itemstack.isOf(Items.NETHERITE_BOOTS)) {
                return true;
            }
        }

        return false;
    }

    private void priv_dke(float var1) {
        this.list.clear();
        if (mc.world != null && mc.player != null) {
            float f = this.maxDistance.getValue() * this.maxDistance.getValue();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();

            for (Entity entity : mc.world.getEntities()) {
                if (entity != mc.player && entity instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity)entity;
                    if (livingentity.isAlive() && !(entity.squaredDistanceTo(vec3d) > (double)f)) {
                        boolean flag;
                        boolean flag1;
                        boolean flag2;
                        boolean flag3;
                        boolean var10000;
                        label97: {
                            flag = livingentity instanceof PlayerEntity;
                            flag1 = flag && Client.get().friendManager().isFriend(livingentity.getNameForScoreboard());
                            flag2 = livingentity instanceof Monster;
                            flag3 = livingentity instanceof AnimalEntity || livingentity instanceof AmbientEntity;
                            if (!flag1
                                && !this.teammates.is("Normal")
                                && livingentity instanceof PlayerEntity playerentity
                                && TeamUtil.isTeammate(mc.player, playerentity)) {
                                var10000 = true;
                                break label97;
                            }

                            var10000 = false;
                        }

                        boolean flag4 = var10000;
                        if ((!flag4 || !this.teammates.is("Hide"))
                            && (
                                flag
                                    ? (!flag1 || this.targets.get("Friends").getValue())
                                        && (flag1 || this.targets.get("Players").getValue())
                                        && (!this.onlyNetherite.getValue() || priv_zke((PlayerEntity)livingentity))
                                    : (flag2 ? this.targets.get("Monsters").getValue() : flag3 && this.targets.get("Animals").getValue())
                            )
                            && (!this.onlyNotVisible.getValue() || !MathUtil.isInFrontOfCamera(livingentity.getBoundingBox().getCenter()))) {
                            double d2 = livingentity.lastRenderX + (livingentity.getX() - livingentity.lastRenderX) * (double)var1;
                            double d0 = livingentity.lastRenderY + (livingentity.getY() - livingentity.lastRenderY) * (double)var1;
                            double d1 = livingentity.lastRenderZ + (livingentity.getZ() - livingentity.lastRenderZ) * (double)var1;
                            String s = this.targetAnchor.getValue();

                            float f1 = switch (s) {
                                case "Head" -> livingentity.getStandingEyeHeight();
                                case "Center" -> livingentity.getHeight() * 0.5F;
                                default -> 0.05F;
                            };
                            Vec3d vec3d1 = new Vec3d(d2, d0 + (double)f1, d1);
                            int i = flag4 ? this.teammateColor.getValue() : this.priv_rke(livingentity, flag1, flag2);
                            this.list.add(new Tracers.Data_lq(vec3d1, livingentity.getNameForScoreboard(), i));
                        }
                    }
                }
            }
        }
    }

    private int priv_rke(LivingEntity var1, boolean var2, boolean var3) {
        if (this.pinkElytra.getValue() && priv_ske(var1)) {
            return -38476;
        } else {
            String s = this.colorMode.getValue();

            return switch (s) {
                case "Theme" -> ColorUtil.getClientColor1(1);
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> var2 ? this.friendsColor.getValue() : (var3 ? this.mobsColor.getValue() : this.playersColor.getValue());
            };
        }
    }

    private Vec3d priv_qke(Camera var1) {
        Vec3d vec3d = var1.getCameraPos();
        Vector3f vector3f = new Vector3f(var1.getHorizontalPlane());
        String s = this.stemAnchor.getValue();

        return switch (s) {
            case "Screen center" -> vec3d.add(
            (double)var1.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).x,
            (double)var1.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).y,
            (double)var1.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).z
        );
            case "Feet" -> vec3d.add(0.0, (double)(-mc.player.getStandingEyeHeight()) * 0.9, 0.0);
            default -> vec3d.add(new Vec3d(vector3f).multiply(2.0));
        };
    }

    private void priv_xke(VertexConsumer var1, Matrix4f var2, Vec3d var3, Vec3d var4, Vec3d var5, float var6, int var7) {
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
            var1.vertex(var2, (float)vec3d6.x, (float)vec3d6.y, (float)vec3d6.z).color(i, j, k, l);
            var1.vertex(var2, (float)vec3d7.x, (float)vec3d7.y, (float)vec3d7.z).color(i, j, k, l);
            var1.vertex(var2, (float)vec3d8.x, (float)vec3d8.y, (float)vec3d8.z).color(i, j, k, l);
            var1.vertex(var2, (float)vec3d9.x, (float)vec3d9.y, (float)vec3d9.z).color(i, j, k, l);
        }
    }

    private void priv_eke(DrawContext var1, float var2, float var3, float var4, float var5, int var6) {
        Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
        matrix3x2fstack.pushMatrix();
        matrix3x2fstack.translate(var2, var3);
        matrix3x2fstack.rotate((float)Math.toRadians((double)var4));
        int i = Math.round(var5);
        int j = i / 2;
        var1.drawTexture(RenderPipelines.GUI_TEXTURED, IDENTIFIER, -j, -j, 0.0F, 0.0F, i, i, i, i, var6);
        matrix3x2fstack.popMatrix();
    }

    private static boolean priv_ske(LivingEntity var0) {
        return var0.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.bufferAllocator.clear();
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null && this.offscreenArrows.getValue() && !this.list.isEmpty()) {
            float f = (float)mc.getWindow().getScaledWidth();
            float f1 = (float)mc.getWindow().getScaledHeight();
            float f2 = f * 0.5F;
            float f3 = f1 * 0.5F;
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            float f4 = camera.getYaw();
            float f5 = this.arrowRadius.getValue();
            float f6 = this.arrowSize.getValue();

            for (Tracers.Data_lq tracers$data_lq : this.list) {
                Vec3d vec3d1 = MathUtil.worldSpaceToScreenSpace(tracers$data_lq.pos);
                boolean flag = vec3d1.z <= 0.0
                    || vec3d1.x < 0.0
                    || vec3d1.x > (double)f
                    || vec3d1.y < 0.0
                    || vec3d1.y > (double)f1;
                if (flag) {
                    double d0 = tracers$data_lq.pos.x - vec3d.x;
                    double d1 = tracers$data_lq.pos.z - vec3d.z;
                    float f7 = (float)Math.toDegrees(Math.atan2(d1, d0)) - 90.0F;
                    float f8 = MathHelper.wrapDegrees(f7 - f4);
                    float f9 = (float)Math.toRadians((double)f8);
                    float f10 = f2 + (float)Math.cos((double)f9 - (Math.PI / 2)) * f5;
                    float f11 = f3 + (float)Math.sin((double)f9 - (Math.PI / 2)) * f5;
                    this.priv_eke(var1.getDrawContext(), f10, f11, f8, f6, tracers$data_lq.color);
                    double d2 = vec3d.distanceTo(tracers$data_lq.pos);
                    if (this.showDistance.getValue() || this.showNames.getValue()) {
                        String s = "";
                        if (this.showNames.getValue()) {
                            s = tracers$data_lq.name;
                        }

                        if (this.showDistance.getValue()) {
                            String s1 = String.format("%.0fm", d2);
                            s = s.isEmpty() ? s1 : s + " " + s1;
                        }

                        FontRegistry.sf_medium.drawCentered(s, f10, f11 + f6 * 0.8F, 6.5F, -1);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_dke(var1.getTickDelta());
            if (!this.list.isEmpty()) {
                MatrixStack matrixstack = var1.getMatrixStack();
                Camera camera = mc.gameRenderer.getCamera();
                Vec3d vec3d = camera.getCameraPos();
                Vec3d vec3d1 = this.priv_qke(camera);
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                RenderLayer renderlayer = this.throughWalls.getValue() ? RENDER_LAYER : RENDER_LAYER_2;
                RenderLayer renderlayer1 = this.throughWalls.getValue() ? RENDER_LAYER_3 : RENDER_LAYER_4;
                if (this.lineGlow.getValue()) {
                    VertexConsumer vertexconsumer = immediate.getBuffer(renderlayer1);
                    float f = this.glowWidth.getValue() * 0.008F;

                    for (Tracers.Data_lq tracers$data_lq : this.list) {
                        int i = ColorUtil.multAlpha(tracers$data_lq.color, 0.35F);
                        this.priv_xke(vertexconsumer, matrix4f, vec3d1, tracers$data_lq.pos, vec3d, f, i);
                    }
                }

                VertexConsumer vertexconsumer1 = immediate.getBuffer(renderlayer);
                float f1 = this.lineWidth.getValue() * 0.004F;

                for (Tracers.Data_lq tracers$data_lq1 : this.list) {
                    this.priv_xke(vertexconsumer1, matrix4f, vec3d1, tracers$data_lq1.pos, vec3d, f1, tracers$data_lq1.color);
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.list.clear();
        this.bufferAllocator.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lq(Vec3d pos, String name, int color) {
    }
}
