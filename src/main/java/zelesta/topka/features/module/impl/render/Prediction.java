package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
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
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Prediction",
    desc = "Projectile landing spot",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Prediction extends Module {
    private static final int INT_VALUE_158 = 300;
    private static final double DOUBLE_VALUE_118 = 3.0;
    private final MultiModeSetting projectiles = new MultiModeSetting(
        this,
        "Projectiles",
        new BooleanSetting("Ender pearl", true),
        new BooleanSetting("Arrow", true),
        new BooleanSetting("Trident", true),
        new BooleanSetting("Splash potion", true),
        new BooleanSetting("XP bottle", true),
        new BooleanSetting("Snowball", true),
        new BooleanSetting("Egg", true),
        new BooleanSetting("Thrown items", false)
    );
    public final ModeSetting owner = new ModeSetting(this, "Owner", "All", "Only mine", "Only others");
    public final NumberSetting range = new NumberSetting(this, "Range", 128.0F, 16.0F, 256.0F, 1.0F);
    public final BooleanSetting visibleOnly = new BooleanSetting(this, "Visible only", false);
    public final ModeSetting lineStyle = new ModeSetting(this, "Line style", "Ribbon", "Line");
    public final NumberSetting ribbonWidth = new NumberSetting(this, "Ribbon width", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(() -> this.lineStyle.is("Ribbon"));
    public final BooleanSetting landingRing = new BooleanSetting(this, "Landing ring", true);
    public final BooleanSetting landingMarker = new BooleanSetting(this, "Landing marker", true);
    public final ModeSetting teleportEffect = new ModeSetting(this, "Teleport effect", "Portal", "Rings", "Vortex", "Off");
    public final BooleanSetting splashRadius = new BooleanSetting(this, "Splash effect radius", true);
    public final NumberSetting effectRadius = new NumberSetting(this, "Effect radius", 4.0F, 1.0F, 8.0F, 0.5F).setVisible(this.splashRadius::getValue);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -10040065).setVisible(() -> this.colorMode.is("Custom"));
    private static final RenderPipeline RENDER_PIPELINE_27 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "prediction"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_22 = RenderLayer.of(
        "prediction", RenderSetup.builder(RENDER_PIPELINE_27).expectedBufferSize(16384).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_28 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "prediction_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_23 = RenderLayer.of(
        "prediction_ribbon", RenderSetup.builder(RENDER_PIPELINE_28).expectedBufferSize(65536).build()
    );
    private final BufferAllocator bufferAllocator38 = new BufferAllocator(65536);
    private final List<Prediction.Data_iv> list36 = new ArrayList<>();
    private final Map<Integer, Vec3d> map33 = new HashMap<>();
    private final Map<Integer, Prediction.Data_ox> map34 = new HashMap<>();
    private final Map<Integer, Prediction.Data_oy> map35 = new HashMap<>();
    private final TeleportEffect teleportEffect2 = new TeleportEffect();
    private final ItemStack itemStack = new ItemStack(Items.ENDER_PEARL);
    private final ItemStack itemStack2 = new ItemStack(Items.ARROW);
    private final ItemStack itemStack3 = new ItemStack(Items.TRIDENT);
    private final ItemStack itemStack4 = new ItemStack(Items.SPLASH_POTION);
    private final ItemStack itemStack5 = new ItemStack(Items.EXPERIENCE_BOTTLE);
    private final ItemStack itemStack6 = new ItemStack(Items.SNOWBALL);
    private final ItemStack itemStack7 = new ItemStack(Items.EGG);

    public static Prediction get() {
        return Modules.get(Prediction.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null && !this.teleportEffect.is("Off")) {
            long now = System.currentTimeMillis();
            this.map35.values().removeIf(data -> data.expires() <= now);
            if (this.projectiles.getValue("Ender pearl")) {
                for (Entity entity : mc.world.getEntities()) {
                    if (entity instanceof EnderPearlEntity) {
                        EnderPearlEntity entity2 = (EnderPearlEntity)entity;
                        if (entity2.getOwner() != null && this.shouldPredict(entity2)) {
                            this.map35.put(entity2.getOwner().getId(), new Prediction.Data_oy(entity2.getEntityPos(), now + 450L));
                        }
                    }
                }
            }

            HashSet set = new HashSet();
            Vec3d entityPos = mc.player.getEntityPos();
            double d1 = (double)this.range.getValue().floatValue() * (double)this.range.getValue().floatValue();

            for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                boolean flag = player == mc.player;
                if ((flag || !this.owner.is("Only mine")) && (!flag || !this.owner.is("Only others"))) {
                    Vec3d entityPos2 = player.getEntityPos();
                    if (!(entityPos2.squaredDistanceTo(entityPos) > d1)) {
                        int id = player.getId();
                        set.add(id);
                        Prediction.Data_ox data = this.map34.put(id, new Prediction.Data_ox(player, entityPos2));
                        if (data != null
                            && data.player() == player
                            && !player.isSpectator()
                            && player.isAlive()) {
                            double squaredDistance = data.pos().squaredDistanceTo(entityPos2);
                            Prediction.Data_oy data2 = this.map35.get(id);
                            boolean flag1 = data2 != null && squaredDistance > 2.25 && data2.pos().squaredDistanceTo(entityPos2) < 16.0;
                            if (squaredDistance >= 64.0 || flag1) {
                                this.teleportEffect2.teleport(data.pos(), entityPos2);
                                this.map35.remove(id);
                            }
                        }
                    }
                }
            }

            this.map34.keySet().retainAll(set);
        } else {
            this.map34.clear();
            this.map35.clear();
        }
    }

    private boolean isOwn(Entity entity) {
        if (entity instanceof ProjectileEntity projectileEntity) {
            return projectileEntity.getOwner() == mc.player;
        } else {
            return entity instanceof ItemEntity itemEntity ? itemEntity.getOwner() == mc.player : false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        this.list36.clear();
        if (mc.player != null && mc.world != null) {
            HashSet set = new HashSet();

            for (Entity entity : mc.world.getEntities()) {
                if (this.shouldPredict(entity)) {
                    List path = this.predictPath(entity);
                    Vec3d vec = path.isEmpty() ? entity.getEntityPos() : (Vec3d)path.get(path.size() - 1);
                    Vec3d vec2 = this.map33.get(entity.getId());
                    Vec3d landing = vec2 != null && !(vec2.squaredDistanceTo(vec) > 64.0) ? vec2.lerp(vec, 0.35) : vec;
                    this.map33.put(entity.getId(), landing);
                    set.add(entity.getId());
                    this.list36.add(new Prediction.Data_iv(entity, path, landing));
                }
            }

            this.map33.keySet().retainAll(set);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator38);
            int currentColor = this.currentColor();
            int k = currentColor >> 16 & 0xFF;
            int l = currentColor >> 8 & 0xFF;
            int i = currentColor & 0xFF;
            this.renderTeleports(consumers, positionMatrix, cameraPos, currentColor);
            if (!this.list36.isEmpty()) {
                if (this.lineStyle.is("Ribbon")) {
                    VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_23);

                    for (Prediction.Data_iv data : this.list36) {
                        this.drawRibbon(
                            buffer, positionMatrix, cameraPos, data.entity().getLerpedPos(renderEvent.getTickDelta()), data.path(), k, l, i
                        );
                    }

                    consumers.draw();
                }

                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_22);

                for (Prediction.Data_iv data : this.list36) {
                    if (this.lineStyle.is("Line")) {
                        Vec3d vec = null;

                        for (Vec3d vec2 : data.path()) {
                            if (vec != null) {
                                drawLine(buffer, positionMatrix, cameraPos, vec, vec2, k, l, i, 255);
                            }

                            vec = vec2;
                        }
                    }

                    if (this.landingRing.getValue()) {
                        this.drawRadiusRing(buffer, positionMatrix, cameraPos, data.landing(), 0.45, k, l, i, 220);
                    }

                    if (data.entity() instanceof PotionEntity && this.splashRadius.getValue()) {
                        this.drawRadiusRing(
                            buffer, positionMatrix, cameraPos, data.landing(), (double)this.effectRadius.getValue().floatValue(), k, l, i, 140
                        );
                    }
                }

                consumers.draw();
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null && this.landingMarker.getValue()) {
            for (Prediction.Data_iv data : this.list36) {
                Entity entity = data.entity();
                float f = (float)data.path().size() * 0.05F;
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(data.landing().add(0.0, 3.0, 0.0));
                if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                    ItemStack icon = entity instanceof ItemEntity itemEntity
                        ? itemEntity.getStack()
                        : (
                            entity instanceof EnderPearlEntity
                                ? this.itemStack
                                : (
                                    entity instanceof ArrowEntity
                                        ? this.itemStack2
                                        : (
                                            entity instanceof TridentEntity
                                                ? this.itemStack3
                                                : (
                                                    entity instanceof PotionEntity
                                                        ? this.itemStack4
                                                        : (
                                                            entity instanceof ExperienceBottleEntity
                                                                ? this.itemStack5
                                                                : (entity instanceof SnowballEntity ? this.itemStack6 : this.itemStack7)
                                                        )
                                                )
                                        )
                                )
                        );
                    String text = String.format("%.1fs", f);
                    float width = FontRegistry.sf_regular.getWidth(text, 6.0F);
                    float w = 9.0F + width + 8.0F;
                    float x = (float)vec.x - w / 2.0F;
                    float y = (float)vec.y;
                    Unnamed_Ddm.Inner_fn.rect(x, y, w, 12.0F, ColorUtil.getColor(0, 120), 3.0F);
                    Unnamed_Ddm.Inner_fn.rect((float)vec.x - 0.75F, y + 12.0F, 1.5F, 5.0F, ColorUtil.replAlpha(this.currentColor(), 200));
                    Unnamed_Ddm.Inner_fn.rect((float)vec.x - 1.5F, y + 16.5F, 3.0F, 3.0F, ColorUtil.replAlpha(this.currentColor(), 230), 1.5F);
                    ItemRenderer2D.drawItemWithContext(displayEvent.getDrawContext(), icon, x + 3.0F, y + 1.5F, 0.4F, 1.0F);
                    FontRegistry.sf_regular.draw(text, x + 12.0F, y + 3.0F, 6.0F, ColorUtil.getColor(255, 255));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private void renderTeleports(Immediate consumers, Matrix4f positionMatrix, Vec3d cameraPos, int from) {
        if (!this.teleportEffect.is("Off")) {
            long now = System.currentTimeMillis();
            boolean flag = this.teleportEffect2.active(now);
            if (flag || !this.list36.isEmpty()) {
                if (flag) {
                    this.teleportEffect2.render(consumers, positionMatrix, cameraPos, now, this.teleportEffect.getValue(), from);
                }

                int j = 0;

                for (Prediction.Data_iv data : this.list36) {
                    if (j >= 32) {
                        break;
                    }

                    if (data.entity() instanceof EnderPearlEntity && data.landing().y > (double)mc.world.getBottomY()) {
                        TeleportEffect.preview(consumers, positionMatrix, cameraPos, data.landing(), (double)(now % 6000L) / 1000.0, from);
                        j++;
                    }
                }

                consumers.draw();
            }
        }
    }

    private BlockHitResult raycast(Vec3d entityPos, Vec3d entityPos2) {
        RaycastContext raycastContext = new RaycastContext(entityPos, entityPos2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player);
        return mc.world.raycast(raycastContext);
    }

    private boolean shouldPredict(Entity entity) {
        if (entity == null || !entity.isAlive()) {
            return false;
        } else if (!this.isProjectileEnabled(entity)) {
            return false;
        } else {
            double range = (double)this.range.getValue().floatValue();
            if (mc.player.squaredDistanceTo(entity) > range * range) {
                return false;
            } else if (this.visibleOnly.getValue() && !mc.player.canSee(entity)) {
                return false;
            } else {
                if (!this.owner.is("All")) {
                    boolean isOwn = this.isOwn(entity);
                    if (this.owner.is("Only mine") != isOwn) {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    private void drawRibbon(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d lerpedPos, List<Vec3d> list, int var6, int var7, int var8) {
        int i = list.size();
        if (i != 0) {
            float f = 0.045F * this.ribbonWidth.getValue();
            Vec3d lerpedPos2 = lerpedPos;

            for (int j = 0; j < i; j++) {
                Vec3d lerpedPos3 = list.get(j);
                Vec3d vec = lerpedPos3.subtract(lerpedPos2);
                if (vec.lengthSquared() < 1.0E-6) {
                    lerpedPos2 = lerpedPos3;
                } else {
                    Vec3d vec2 = lerpedPos2.add(lerpedPos3).multiply(0.5);
                    Vec3d cross = vec.crossProduct(vec2.subtract(cameraPos));
                    double crossLength = cross.length();
                    if (crossLength < 1.0E-6) {
                        lerpedPos2 = lerpedPos3;
                    } else {
                        cross = cross.multiply((double)f / crossLength);
                        float f1 = (float)j / (float)i;
                        float f2 = (float)(j + 1) / (float)i;
                        int k = Math.round(230.0F * (1.0F - 0.65F * f1));
                        int l = Math.round(230.0F * (1.0F - 0.65F * f2));
                        putVertex(buffer, positionMatrix, cameraPos, lerpedPos2.add(cross), var6, var7, var8, k);
                        putVertex(buffer, positionMatrix, cameraPos, lerpedPos3.add(cross), var6, var7, var8, l);
                        putVertex(buffer, positionMatrix, cameraPos, lerpedPos3.subtract(cross), var6, var7, var8, l);
                        putVertex(buffer, positionMatrix, cameraPos, lerpedPos2.subtract(cross), var6, var7, var8, k);
                        lerpedPos2 = lerpedPos3;
                    }
                }
            }
        }
    }

    private List<Vec3d> predictPath(Entity entity) {
        ArrayList list = new ArrayList();
        Vec3d entityPos = entity.getEntityPos();
        Vec3d velocity = entity.getVelocity();
        boolean flag = entity instanceof EnderPearlEntity;
        boolean flag1 = entity instanceof TridentEntity;
        boolean flag2 = entity instanceof ExperienceBottleEntity;
        boolean flag3 = entity instanceof ItemEntity;
        boolean flag4 = entity instanceof SnowballEntity || entity instanceof EggEntity;
        double d0 = !flag && !flag4 ? (flag2 ? -0.07 : (flag3 ? -0.04 : -0.05)) : -0.03;
        double d1 = flag3 ? 0.98 : 0.99;

        for (int i = 0; i < 300; i++) {
            Vec3d entityPos2 = entityPos.add(velocity);
            if (this.isInWater(entityPos2) && !flag1) {
                velocity = velocity.multiply(flag ? 0.8 : 0.6);
            } else {
                velocity = velocity.multiply(d1);
            }

            if (!entity.hasNoGravity()) {
                velocity = velocity.add(0.0, d0, 0.0);
            }

            BlockHitResult hit = this.raycast(entityPos, entityPos2);
            boolean flag5 = hit.getType() == Type.BLOCK;
            if (flag5 || entityPos2.y <= (double)mc.world.getBottomY()) {
                list.add(flag5 ? hit.getPos() : entityPos2);
                break;
            }

            list.add(entityPos2);
            entityPos = entityPos2;
        }

        return list;
    }

    private void drawRadiusRing(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, double effectRadius, int var7, int var8, int var9, int var10) {
        byte b0 = 32;
        double d0 = vec.x + effectRadius;
        double z = vec.z;
        float f = (float)(vec.y + 0.05 - cameraPos.y);

        for (int i = 1; i <= b0; i++) {
            double d2 = (Math.PI * 2) * (double)i / (double)b0;
            double d3 = vec.x + Math.cos(d2) * effectRadius;
            double z2 = vec.z + Math.sin(d2) * effectRadius;
            buffer.vertex(positionMatrix, (float)(d0 - cameraPos.x), f, (float)(z - cameraPos.z)).color(var7, var8, var9, var10);
            buffer.vertex(positionMatrix, (float)(d3 - cameraPos.x), f, (float)(z2 - cameraPos.z)).color(var7, var8, var9, var10);
            d0 = d3;
            z = z2;
        }
    }

    private boolean isInWater(Vec3d entityPos) {
        return mc.world.getBlockState(BlockPos.ofFloored(entityPos)).isOf(Blocks.WATER);
    }

    private void resetState() {
        this.list36.clear();
        this.map33.clear();
        this.map34.clear();
        this.map35.clear();
        this.teleportEffect2.clear();
    }

    private boolean isProjectileEnabled(Entity entity) {
        if (entity instanceof EnderPearlEntity) {
            return this.projectiles.getValue("Ender pearl");
        } else if (entity instanceof ArrowEntity arrowEntity) {
            return this.projectiles.getValue("Arrow") && !arrowEntity.isOnGround();
        } else if (entity instanceof TridentEntity tridentEntity) {
            return this.projectiles.getValue("Trident") && !tridentEntity.isOnGround();
        } else if (entity instanceof PotionEntity) {
            return this.projectiles.getValue("Splash potion");
        } else if (entity instanceof ExperienceBottleEntity) {
            return this.projectiles.getValue("XP bottle");
        } else if (entity instanceof SnowballEntity) {
            return this.projectiles.getValue("Snowball");
        } else if (entity instanceof EggEntity) {
            return this.projectiles.getValue("Egg");
        } else {
            return entity instanceof ItemEntity itemEntity
                ? this.projectiles.getValue("Thrown items") && !itemEntity.isOnGround() && itemEntity.getVelocity().lengthSquared() > 0.01
                : false;
        }
    }

    private static void drawLine(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, Vec3d vec2, int var5, int var6, int var7, int var8) {
        putVertex(buffer, positionMatrix, cameraPos, vec, var5, var6, var7, var8);
        putVertex(buffer, positionMatrix, cameraPos, vec2, var5, var6, var7, var8);
    }

    private static void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, int var4, int var5, int var6, int var7) {
        buffer.vertex(
                positionMatrix, (float)(vec.x - cameraPos.x), (float)(vec.y - cameraPos.y), (float)(vec.z - cameraPos.z)
            )
            .color(var4, var5, var6, var7);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iv(Entity entity, List<Vec3d> path, Vec3d landing) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ox(Entity player, Vec3d pos) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_oy(Vec3d pos, long expires) {
    }
}
