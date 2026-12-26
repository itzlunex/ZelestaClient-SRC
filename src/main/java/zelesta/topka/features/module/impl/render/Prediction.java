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
    private static final int INT_VALUE = 300;
    private static final double DOUBLE_VALUE = 3.0;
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
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "prediction"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "prediction", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(16384).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "prediction_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "prediction_ribbon", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(65536).build()
    );
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final List<Prediction.Data_iv> list = new ArrayList<>();
    private final Map<Integer, Vec3d> map = new HashMap<>();
    private final Map<Integer, Prediction.Data_ox> map2 = new HashMap<>();
    private final Map<Integer, Prediction.Data_oy> map3 = new HashMap<>();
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
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null && !this.teleportEffect.is("Off")) {
            long i = System.currentTimeMillis();
            this.map3.values().removeIf(var2x -> var2x.expires() <= i);
            if (this.projectiles.getValue("Ender pearl")) {
                for (Entity entity : mc.world.getEntities()) {
                    if (entity instanceof EnderPearlEntity) {
                        EnderPearlEntity enderpearlentity = (EnderPearlEntity)entity;
                        if (enderpearlentity.getOwner() != null && this.priv_iji(enderpearlentity)) {
                            this.map3.put(enderpearlentity.getOwner().getId(), new Prediction.Data_oy(enderpearlentity.getEntityPos(), i + 450L));
                        }
                    }
                }
            }

            HashSet hashset = new HashSet();
            Vec3d vec3d1 = mc.player.getEntityPos();
            double d1 = (double)this.range.getValue().floatValue() * (double)this.range.getValue().floatValue();

            for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
                boolean flag = abstractclientplayerentity == mc.player;
                if ((flag || !this.owner.is("Only mine")) && (!flag || !this.owner.is("Only others"))) {
                    Vec3d vec3d = abstractclientplayerentity.getEntityPos();
                    if (!(vec3d.squaredDistanceTo(vec3d1) > d1)) {
                        int j = abstractclientplayerentity.getId();
                        hashset.add(j);
                        Prediction.Data_ox prediction$data_ox = this.map2.put(j, new Prediction.Data_ox(abstractclientplayerentity, vec3d));
                        if (prediction$data_ox != null
                            && prediction$data_ox.player() == abstractclientplayerentity
                            && !abstractclientplayerentity.isSpectator()
                            && abstractclientplayerentity.isAlive()) {
                            double d0 = prediction$data_ox.pos().squaredDistanceTo(vec3d);
                            Prediction.Data_oy prediction$data_oy = this.map3.get(j);
                            boolean flag1 = prediction$data_oy != null && d0 > 2.25 && prediction$data_oy.pos().squaredDistanceTo(vec3d) < 16.0;
                            if (d0 >= 64.0 || flag1) {
                                this.teleportEffect2.teleport(prediction$data_ox.pos(), vec3d);
                                this.map3.remove(j);
                            }
                        }
                    }
                }
            }

            this.map2.keySet().retainAll(hashset);
        } else {
            this.map2.clear();
            this.map3.clear();
        }
    }

    private boolean priv_vji(Entity var1) {
        if (var1 instanceof ProjectileEntity projectileentity) {
            return projectileentity.getOwner() == mc.player;
        } else {
            return var1 instanceof ItemEntity itementity ? itementity.getOwner() == mc.player : false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_dji();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        this.list.clear();
        if (mc.player != null && mc.world != null) {
            HashSet hashset = new HashSet();

            for (Entity entity : mc.world.getEntities()) {
                if (this.priv_iji(entity)) {
                    List listx = this.priv_oji(entity);
                    Vec3d vec3d = listx.isEmpty() ? entity.getEntityPos() : (Vec3d)listx.get(listx.size() - 1);
                    Vec3d vec3d1 = this.map.get(entity.getId());
                    Vec3d vec3d2 = vec3d1 != null && !(vec3d1.squaredDistanceTo(vec3d) > 64.0) ? vec3d1.lerp(vec3d, 0.35) : vec3d;
                    this.map.put(entity.getId(), vec3d2);
                    hashset.add(entity.getId());
                    this.list.add(new Prediction.Data_iv(entity, listx, vec3d2));
                }
            }

            this.map.keySet().retainAll(hashset);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d5 = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            int j = this.priv_xji();
            int k = j >> 16 & 0xFF;
            int l = j >> 8 & 0xFF;
            int i = j & 0xFF;
            this.priv_qji(immediate, matrix4f, vec3d5, j);
            if (!this.list.isEmpty()) {
                if (this.lineStyle.is("Ribbon")) {
                    VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER_2);

                    for (Prediction.Data_iv prediction$data_iv : this.list) {
                        this.priv_rji(
                            vertexconsumer, matrix4f, vec3d5, prediction$data_iv.entity().getLerpedPos(var1.getTickDelta()), prediction$data_iv.path(), k, l, i
                        );
                    }

                    immediate.draw();
                }

                VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER);

                for (Prediction.Data_iv prediction$data_iv1 : this.list) {
                    if (this.lineStyle.is("Line")) {
                        Vec3d vec3d3 = null;

                        for (Vec3d vec3d4 : prediction$data_iv1.path()) {
                            if (vec3d3 != null) {
                                priv_sji(vertexconsumer1, matrix4f, vec3d5, vec3d3, vec3d4, k, l, i, 255);
                            }

                            vec3d3 = vec3d4;
                        }
                    }

                    if (this.landingRing.getValue()) {
                        this.priv_eji(vertexconsumer1, matrix4f, vec3d5, prediction$data_iv1.landing(), 0.45, k, l, i, 220);
                    }

                    if (prediction$data_iv1.entity() instanceof PotionEntity && this.splashRadius.getValue()) {
                        this.priv_eji(
                            vertexconsumer1, matrix4f, vec3d5, prediction$data_iv1.landing(), (double)this.effectRadius.getValue().floatValue(), k, l, i, 140
                        );
                    }
                }

                immediate.draw();
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null && this.landingMarker.getValue()) {
            for (Prediction.Data_iv prediction$data_iv : this.list) {
                Entity entity = prediction$data_iv.entity();
                float f = (float)prediction$data_iv.path().size() * 0.05F;
                Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(prediction$data_iv.landing().add(0.0, 3.0, 0.0));
                if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                    ItemStack itemstack = entity instanceof ItemEntity itementity
                        ? itementity.getStack()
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
                    String s = String.format("%.1fs", f);
                    float f1 = FontRegistry.sf_regular.getWidth(s, 6.0F);
                    float f2 = 9.0F + f1 + 8.0F;
                    float f3 = (float)vec3d.x - f2 / 2.0F;
                    float f4 = (float)vec3d.y;
                    Unnamed_Ddm.Inner_fn.rect(f3, f4, f2, 12.0F, ColorUtil.getColor(0, 120), 3.0F);
                    Unnamed_Ddm.Inner_fn.rect((float)vec3d.x - 0.75F, f4 + 12.0F, 1.5F, 5.0F, ColorUtil.replAlpha(this.priv_xji(), 200));
                    Unnamed_Ddm.Inner_fn.rect((float)vec3d.x - 1.5F, f4 + 16.5F, 3.0F, 3.0F, ColorUtil.replAlpha(this.priv_xji(), 230), 1.5F);
                    ItemRenderer2D.drawItemWithContext(var1.getDrawContext(), itemstack, f3 + 3.0F, f4 + 1.5F, 0.4F, 1.0F);
                    FontRegistry.sf_regular.draw(s, f3 + 12.0F, f4 + 3.0F, 6.0F, ColorUtil.getColor(255, 255));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_dji();
    }

    private int priv_xji() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private void priv_qji(Immediate var1, Matrix4f var2, Vec3d var3, int var4) {
        if (!this.teleportEffect.is("Off")) {
            long i = System.currentTimeMillis();
            boolean flag = this.teleportEffect2.active(i);
            if (flag || !this.list.isEmpty()) {
                if (flag) {
                    this.teleportEffect2.render(var1, var2, var3, i, this.teleportEffect.getValue(), var4);
                }

                int j = 0;

                for (Prediction.Data_iv prediction$data_iv : this.list) {
                    if (j >= 32) {
                        break;
                    }

                    if (prediction$data_iv.entity() instanceof EnderPearlEntity && prediction$data_iv.landing().y > (double)mc.world.getBottomY()) {
                        TeleportEffect.preview(var1, var2, var3, prediction$data_iv.landing(), (double)(i % 6000L) / 1000.0, var4);
                        j++;
                    }
                }

                var1.draw();
            }
        }
    }

    private BlockHitResult priv_fji(Vec3d var1, Vec3d var2) {
        RaycastContext raycastcontext = new RaycastContext(var1, var2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player);
        return mc.world.raycast(raycastcontext);
    }

    private boolean priv_iji(Entity var1) {
        if (var1 == null || !var1.isAlive()) {
            return false;
        } else if (!this.priv_uji(var1)) {
            return false;
        } else {
            double d0 = (double)this.range.getValue().floatValue();
            if (mc.player.squaredDistanceTo(var1) > d0 * d0) {
                return false;
            } else if (this.visibleOnly.getValue() && !mc.player.canSee(var1)) {
                return false;
            } else {
                if (!this.owner.is("All")) {
                    boolean flag = this.priv_vji(var1);
                    if (this.owner.is("Only mine") != flag) {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    private void priv_rji(VertexConsumer var1, Matrix4f var2, Vec3d var3, Vec3d var4, List<Vec3d> var5, int var6, int var7, int var8) {
        int i = var5.size();
        if (i != 0) {
            float f = 0.045F * this.ribbonWidth.getValue();
            Vec3d vec3d = var4;

            for (int j = 0; j < i; j++) {
                Vec3d vec3d1 = var5.get(j);
                Vec3d vec3d2 = vec3d1.subtract(vec3d);
                if (vec3d2.lengthSquared() < 1.0E-6) {
                    vec3d = vec3d1;
                } else {
                    Vec3d vec3d3 = vec3d.add(vec3d1).multiply(0.5);
                    Vec3d vec3d4 = vec3d2.crossProduct(vec3d3.subtract(var3));
                    double d0 = vec3d4.length();
                    if (d0 < 1.0E-6) {
                        vec3d = vec3d1;
                    } else {
                        vec3d4 = vec3d4.multiply((double)f / d0);
                        float f1 = (float)j / (float)i;
                        float f2 = (float)(j + 1) / (float)i;
                        int k = Math.round(230.0F * (1.0F - 0.65F * f1));
                        int l = Math.round(230.0F * (1.0F - 0.65F * f2));
                        priv_zji(var1, var2, var3, vec3d.add(vec3d4), var6, var7, var8, k);
                        priv_zji(var1, var2, var3, vec3d1.add(vec3d4), var6, var7, var8, l);
                        priv_zji(var1, var2, var3, vec3d1.subtract(vec3d4), var6, var7, var8, l);
                        priv_zji(var1, var2, var3, vec3d.subtract(vec3d4), var6, var7, var8, k);
                        vec3d = vec3d1;
                    }
                }
            }
        }
    }

    private List<Vec3d> priv_oji(Entity var1) {
        ArrayList arraylist = new ArrayList();
        Vec3d vec3d = var1.getEntityPos();
        Vec3d vec3d1 = var1.getVelocity();
        boolean flag = var1 instanceof EnderPearlEntity;
        boolean flag1 = var1 instanceof TridentEntity;
        boolean flag2 = var1 instanceof ExperienceBottleEntity;
        boolean flag3 = var1 instanceof ItemEntity;
        boolean flag4 = var1 instanceof SnowballEntity || var1 instanceof EggEntity;
        double d0 = !flag && !flag4 ? (flag2 ? -0.07 : (flag3 ? -0.04 : -0.05)) : -0.03;
        double d1 = flag3 ? 0.98 : 0.99;

        for (int i = 0; i < 300; i++) {
            Vec3d vec3d2 = vec3d.add(vec3d1);
            if (this.priv_gji(vec3d2) && !flag1) {
                vec3d1 = vec3d1.multiply(flag ? 0.8 : 0.6);
            } else {
                vec3d1 = vec3d1.multiply(d1);
            }

            if (!var1.hasNoGravity()) {
                vec3d1 = vec3d1.add(0.0, d0, 0.0);
            }

            BlockHitResult blockhitresult = this.priv_fji(vec3d, vec3d2);
            boolean flag5 = blockhitresult.getType() == Type.BLOCK;
            if (flag5 || vec3d2.y <= (double)mc.world.getBottomY()) {
                arraylist.add(flag5 ? blockhitresult.getPos() : vec3d2);
                break;
            }

            arraylist.add(vec3d2);
            vec3d = vec3d2;
        }

        return arraylist;
    }

    private void priv_eji(VertexConsumer var1, Matrix4f var2, Vec3d var3, Vec3d var4, double var5, int var7, int var8, int var9, int var10) {
        byte b0 = 32;
        double d0 = var4.x + var5;
        double d1 = var4.z;
        float f = (float)(var4.y + 0.05 - var3.y);

        for (int i = 1; i <= b0; i++) {
            double d2 = (Math.PI * 2) * (double)i / (double)b0;
            double d3 = var4.x + Math.cos(d2) * var5;
            double d4 = var4.z + Math.sin(d2) * var5;
            var1.vertex(var2, (float)(d0 - var3.x), f, (float)(d1 - var3.z)).color(var7, var8, var9, var10);
            var1.vertex(var2, (float)(d3 - var3.x), f, (float)(d4 - var3.z)).color(var7, var8, var9, var10);
            d0 = d3;
            d1 = d4;
        }
    }

    private boolean priv_gji(Vec3d var1) {
        return mc.world.getBlockState(BlockPos.ofFloored(var1)).isOf(Blocks.WATER);
    }

    private void priv_dji() {
        this.list.clear();
        this.map.clear();
        this.map2.clear();
        this.map3.clear();
        this.teleportEffect2.clear();
    }

    private boolean priv_uji(Entity var1) {
        if (var1 instanceof EnderPearlEntity) {
            return this.projectiles.getValue("Ender pearl");
        } else if (var1 instanceof ArrowEntity arrowentity) {
            return this.projectiles.getValue("Arrow") && !arrowentity.isOnGround();
        } else if (var1 instanceof TridentEntity tridententity) {
            return this.projectiles.getValue("Trident") && !tridententity.isOnGround();
        } else if (var1 instanceof PotionEntity) {
            return this.projectiles.getValue("Splash potion");
        } else if (var1 instanceof ExperienceBottleEntity) {
            return this.projectiles.getValue("XP bottle");
        } else if (var1 instanceof SnowballEntity) {
            return this.projectiles.getValue("Snowball");
        } else if (var1 instanceof EggEntity) {
            return this.projectiles.getValue("Egg");
        } else {
            return var1 instanceof ItemEntity itementity
                ? this.projectiles.getValue("Thrown items") && !itementity.isOnGround() && itementity.getVelocity().lengthSquared() > 0.01
                : false;
        }
    }

    private static void priv_sji(VertexConsumer var0, Matrix4f var1, Vec3d var2, Vec3d var3, Vec3d var4, int var5, int var6, int var7, int var8) {
        priv_zji(var0, var1, var2, var3, var5, var6, var7, var8);
        priv_zji(var0, var1, var2, var4, var5, var6, var7, var8);
    }

    private static void priv_zji(VertexConsumer var0, Matrix4f var1, Vec3d var2, Vec3d var3, int var4, int var5, int var6, int var7) {
        var0.vertex(
                var1, (float)(var3.x - var2.x), (float)(var3.y - var2.y), (float)(var3.z - var2.z)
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
