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
    private final BufferAllocator bufferAllocator45 = new BufferAllocator(131072);
    private final List<Tracers.Data_lq> list45 = new ArrayList<>();
    private static final Identifier ARROW_2 = Identifier.of("client", "textures/arrow.png");
    private static final RenderPipeline RENDER_PIPELINE_37 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_ribbon_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_38 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_ribbon_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_39 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_glow_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_40 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "tracers_glow_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_29 = RenderLayer.of(
        "tracers_ribbon_no_depth", RenderSetup.builder(RENDER_PIPELINE_37).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_30 = RenderLayer.of(
        "tracers_ribbon_depth", RenderSetup.builder(RENDER_PIPELINE_38).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_31 = RenderLayer.of(
        "tracers_glow_no_depth", RenderSetup.builder(RENDER_PIPELINE_39).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_32 = RenderLayer.of(
        "tracers_glow_depth", RenderSetup.builder(RENDER_PIPELINE_40).expectedBufferSize(16384).build()
    );

    public static Tracers get() {
        return Modules.get(Tracers.class);
    }

    private static boolean wearsNetherite(PlayerEntity entity) {
        for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack equippedStack = entity.getEquippedStack(equipmentSlot);
            if (equippedStack.isOf(Items.NETHERITE_HELMET)
                || equippedStack.isOf(Items.NETHERITE_CHESTPLATE)
                || equippedStack.isOf(Items.NETHERITE_LEGGINGS)
                || equippedStack.isOf(Items.NETHERITE_BOOTS)) {
                return true;
            }
        }

        return false;
    }

    private void collectTargets(float tickDelta) {
        this.list45.clear();
        if (mc.world != null && mc.player != null) {
            float f = this.maxDistance.getValue() * this.maxDistance.getValue();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();

            for (Entity entity : mc.world.getEntities()) {
                if (entity != mc.player && entity instanceof LivingEntity) {
                    LivingEntity entity2 = (LivingEntity)entity;
                    if (entity2.isAlive() && !(entity.squaredDistanceTo(cameraPos) > (double)f)) {
                        boolean flag;
                        boolean flag1;
                        boolean flag2;
                        boolean flag3;
                        boolean var10000;
                        label97: {
                            flag = entity2 instanceof PlayerEntity;
                            flag1 = flag && Client.get().friendManager().isFriend(entity2.getNameForScoreboard());
                            flag2 = entity2 instanceof Monster;
                            flag3 = entity2 instanceof AnimalEntity || entity2 instanceof AmbientEntity;
                            if (!flag1
                                && !this.teammates.is("Normal")
                                && entity2 instanceof PlayerEntity target
                                && TeamUtil.isTeammate(mc.player, target)) {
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
                                        && (!this.onlyNetherite.getValue() || wearsNetherite((PlayerEntity)entity2))
                                    : (flag2 ? this.targets.get("Monsters").getValue() : flag3 && this.targets.get("Animals").getValue())
                            )
                            && (!this.onlyNotVisible.getValue() || !MathUtil.isInFrontOfCamera(entity2.getBoundingBox().getCenter()))) {
                            double d2 = entity2.lastRenderX + (entity2.getX() - entity2.lastRenderX) * (double)tickDelta;
                            double d0 = entity2.lastRenderY + (entity2.getY() - entity2.lastRenderY) * (double)tickDelta;
                            double d1 = entity2.lastRenderZ + (entity2.getZ() - entity2.lastRenderZ) * (double)tickDelta;
                            String targetAnchor = this.targetAnchor.getValue();

                            float f1 = switch (targetAnchor) {
                                case "Head" -> entity2.getStandingEyeHeight();
                                case "Center" -> entity2.getHeight() * 0.5F;
                                default -> 0.05F;
                            };
                            Vec3d pos = new Vec3d(d2, d0 + (double)f1, d1);
                            int color = flag4 ? this.teammateColor.getValue() : this.tracerColor(entity2, flag1, flag2);
                            this.list45.add(new Tracers.Data_lq(pos, entity2.getNameForScoreboard(), color));
                        }
                    }
                }
            }
        }
    }

    private int tracerColor(LivingEntity entity, boolean var2, boolean var3) {
        if (this.pinkElytra.getValue() && wearsElytra(entity)) {
            return -38476;
        } else {
            String colorMode = this.colorMode.getValue();

            return switch (colorMode) {
                case "Theme" -> ColorUtil.getClientColor1(1);
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> var2 ? this.friendsColor.getValue() : (var3 ? this.mobsColor.getValue() : this.playersColor.getValue());
            };
        }
    }

    private Vec3d tracerOrigin(Camera camera) {
        Vec3d cameraPos = camera.getCameraPos();
        Vector3f vector3f = new Vector3f(camera.getHorizontalPlane());
        String stemAnchor = this.stemAnchor.getValue();

        return switch (stemAnchor) {
            case "Screen center" -> cameraPos.add(
            (double)camera.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).x,
            (double)camera.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).y,
            (double)camera.getRotation().transform(new Vector3f(0.0F, 0.0F, 1.0F)).z
        );
            case "Feet" -> cameraPos.add(0.0, (double)(-mc.player.getStandingEyeHeight()) * 0.9, 0.0);
            default -> cameraPos.add(new Vec3d(vector3f).multiply(2.0));
        };
    }

    private void drawLine(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d vec, Vec3d pos, Vec3d cameraPos, float var6, int color) {
        Vec3d vec2 = vec.subtract(cameraPos);
        Vec3d vec3 = pos.subtract(cameraPos);
        Vec3d vec4 = vec3.subtract(vec2);
        if (!(vec4.lengthSquared() < 1.0E-5)) {
            Vec3d vec5 = vec2.multiply(-1.0);
            Vec3d cross = vec4.crossProduct(vec5);
            if (cross.lengthSquared() < 1.0E-6) {
                cross = new Vec3d(0.0, 1.0, 0.0);
            } else {
                cross = cross.normalize();
            }

            Vec3d vec6 = cross.multiply((double)var6);
            int i = color >> 16 & 0xFF;
            int j = color >> 8 & 0xFF;
            int k = color & 0xFF;
            int l = color >> 24 & 0xFF;
            if (l == 0) {
                l = 255;
            }

            Vec3d vec7 = vec2.subtract(vec6);
            Vec3d vec8 = vec2.add(vec6);
            Vec3d vec9 = vec3.add(vec6);
            Vec3d vec10 = vec3.subtract(vec6);
            buffer.vertex(positionMatrix, (float)vec7.x, (float)vec7.y, (float)vec7.z).color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec8.x, (float)vec8.y, (float)vec8.z).color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec9.x, (float)vec9.y, (float)vec9.z).color(i, j, k, l);
            buffer.vertex(positionMatrix, (float)vec10.x, (float)vec10.y, (float)vec10.z).color(i, j, k, l);
        }
    }

    private void drawArrow(DrawContext drawContext, float centerX, float var3, float var4, float arrowSize, int color) {
        Matrix3x2fStack matrices = drawContext.getMatrices();
        matrices.pushMatrix();
        matrices.translate(centerX, var3);
        matrices.rotate((float)Math.toRadians((double)var4));
        int arrowSize2 = Math.round(arrowSize);
        int halfArrowSize = arrowSize2 / 2;
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, ARROW_2, -halfArrowSize, -halfArrowSize, 0.0F, 0.0F, arrowSize2, arrowSize2, arrowSize2, arrowSize2, color);
        matrices.popMatrix();
    }

    private static boolean wearsElytra(LivingEntity entity) {
        return entity.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list45.clear();
        this.bufferAllocator45.clear();
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null && this.offscreenArrows.getValue() && !this.list45.isEmpty()) {
            float scaledWidth = (float)mc.getWindow().getScaledWidth();
            float scaledHeight = (float)mc.getWindow().getScaledHeight();
            float halfScaledWidth = scaledWidth * 0.5F;
            float halfScaledHeight = scaledHeight * 0.5F;
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            float yaw = camera.getYaw();
            float arrowRadius = this.arrowRadius.getValue();
            float arrowSize = this.arrowSize.getValue();

            for (Tracers.Data_lq data : this.list45) {
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(data.pos);
                boolean flag = vec.z <= 0.0
                    || vec.x < 0.0
                    || vec.x > (double)scaledWidth
                    || vec.y < 0.0
                    || vec.y > (double)scaledHeight;
                if (flag) {
                    double deltaX = data.pos.x - cameraPos.x;
                    double deltaZ = data.pos.z - cameraPos.z;
                    float f7 = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
                    float f8 = MathHelper.wrapDegrees(f7 - yaw);
                    float f9 = (float)Math.toRadians((double)f8);
                    float centerX = halfScaledWidth + (float)Math.cos((double)f9 - (Math.PI / 2)) * arrowRadius;
                    float f11 = halfScaledHeight + (float)Math.sin((double)f9 - (Math.PI / 2)) * arrowRadius;
                    this.drawArrow(displayEvent.getDrawContext(), centerX, f11, f8, arrowSize, data.color);
                    double distance = cameraPos.distanceTo(data.pos);
                    if (this.showDistance.getValue() || this.showNames.getValue()) {
                        String text = "";
                        if (this.showNames.getValue()) {
                            text = data.name;
                        }

                        if (this.showDistance.getValue()) {
                            String s1 = String.format("%.0fm", distance);
                            text = text.isEmpty() ? s1 : text + " " + s1;
                        }

                        FontRegistry.sf_medium.drawCentered(text, centerX, f11 + arrowSize * 0.8F, 6.5F, -1);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            this.collectTargets(renderEvent.getTickDelta());
            if (!this.list45.isEmpty()) {
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Camera camera = mc.gameRenderer.getCamera();
                Vec3d cameraPos = camera.getCameraPos();
                Vec3d vec = this.tracerOrigin(camera);
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator45);
                RenderLayer renderLayer = this.throughWalls.getValue() ? RENDER_LAYER_29 : RENDER_LAYER_30;
                RenderLayer renderLayer2 = this.throughWalls.getValue() ? RENDER_LAYER_31 : RENDER_LAYER_32;
                if (this.lineGlow.getValue()) {
                    VertexConsumer buffer = consumers.getBuffer(renderLayer2);
                    float f = this.glowWidth.getValue() * 0.008F;

                    for (Tracers.Data_lq data : this.list45) {
                        int color = ColorUtil.multAlpha(data.color, 0.35F);
                        this.drawLine(buffer, positionMatrix, vec, data.pos, cameraPos, f, color);
                    }
                }

                VertexConsumer buffer = consumers.getBuffer(renderLayer);
                float f1 = this.lineWidth.getValue() * 0.004F;

                for (Tracers.Data_lq data : this.list45) {
                    this.drawLine(buffer, positionMatrix, vec, data.pos, cameraPos, f1, data.color);
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.list45.clear();
        this.bufferAllocator45.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lq(Vec3d pos, String name, int color) {
    }
}
