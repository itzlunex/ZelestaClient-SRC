package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Trajectories",
    desc = "Projectile arcs",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Trajectories extends Module {
    private static final int INT_VALUE = 200;
    private static final long LONG_VALUE = 20000000L;
    public final MultiModeSetting items = new MultiModeSetting(
        this, "Items", BooleanSetting.of("Ender Pearl", true), BooleanSetting.of("Arrows", true), BooleanSetting.of("Trident", true)
    );
    public final BooleanSetting fromHand = new BooleanSetting(this, "From hand", true);
    public final BooleanSetting flying = new BooleanSetting(this, "Flying projectiles", true);
    public final BooleanSetting showLine = new BooleanSetting(this, "Trajectory line", true);
    public final BooleanSetting glow = new BooleanSetting(this, "Line glow", false).setVisible(() -> this.showLine.getValue());
    public final BooleanSetting showIcon = new BooleanSetting(this, "Item icon", true);
    public final BooleanSetting showTime = new BooleanSetting(this, "Time to landing", true);
    public final BooleanSetting particles = new BooleanSetting(this, "Particles", false);
    public final ModeSetting particleTexture = new ModeSetting(
            this,
            "Particle texture",
            "Glow",
            "Star",
            "Heart",
            "Lightning",
            "Triangle",
            "Cross",
            "Crown",
            "Dollar",
            "Rhombus",
            "Snowflake",
            "Skull",
            "Cube",
            "Square",
            "Random"
        )
        .setVisible(() -> this.particles.getValue());
    public final NumberSetting particleSize = new NumberSetting(this, "Particle size", 0.25F, 0.05F, 0.75F, 0.01F).setVisible(() -> this.particles.getValue());
    public final NumberSetting lineWidth = new NumberSetting(this, "Line thickness", 2.0F, 1.0F, 5.0F, 0.5F).setVisible(() -> this.showLine.getValue());
    public final NumberSetting indicatorSize = new NumberSetting(this, "Marker size", 0.5F, 0.1F, 2.0F, 0.1F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    private static final int INT_VALUE_2 = 0;
    private final BufferAllocator bufferAllocator = new BufferAllocator(131072);
    private final Map<Integer, Trajectories.Inner_qn> map = new LinkedHashMap<>();
    private final List<Trajectories.Inner_qn> list = new ArrayList<>();
    private final List<Trajectories.Data_px> list2 = new ArrayList<>();
    private long longValue;
    private long longValue2 = 0L;
    private long longValue3;
    private float floatValue;
    private static final long LONG_VALUE_2 = 900L;
    private static final int INT_VALUE_3 = 300;
    private static final Map<String, String> MAP = Map.ofEntries(
        Map.entry("Glow", "glow"),
        Map.entry("Star", "star"),
        Map.entry("Heart", "heart"),
        Map.entry("Lightning", "lightning"),
        Map.entry("Triangle", "triangle"),
        Map.entry("Cross", "cross"),
        Map.entry("Crown", "crown"),
        Map.entry("Dollar", "dollar"),
        Map.entry("Rhombus", "square"),
        Map.entry("Snowflake", "snowflake"),
        Map.entry("Skull", "skull"),
        Map.entry("Cube", "cube"),
        Map.entry("Square", "square")
    );
    private static final List<Identifier> LIST = List.of(
        Identifier.of("client", "textures/predictions/glow.png"),
        Identifier.of("client", "textures/predictions/star.png"),
        Identifier.of("client", "textures/predictions/heart.png"),
        Identifier.of("client", "textures/predictions/lightning.png"),
        Identifier.of("client", "textures/predictions/triangle.png"),
        Identifier.of("client", "textures/predictions/cross.png"),
        Identifier.of("client", "textures/predictions/crown.png"),
        Identifier.of("client", "textures/predictions/dollar.png"),
        Identifier.of("client", "textures/predictions/square.png"),
        Identifier.of("client", "textures/predictions/snowflake.png"),
        Identifier.of("client", "textures/predictions/skull.png"),
        Identifier.of("client", "textures/predictions/cube.png")
    );
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_line"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "trajectories_line", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "trajectories_fill", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "trajectories_ribbon", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(32768).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_glow_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "trajectories_glow_ribbon", RenderSetup.builder(RENDER_PIPELINE_4).expectedBufferSize(32768).build()
    );

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && !this.list.isEmpty() && (this.showIcon.getValue() || this.showTime.getValue())) {
            for (Trajectories.Inner_qn trajectories$inner_qn : this.list) {
                Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(trajectories$inner_qn.impact.add(0.0, 0.25, 0.0));
                if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                    float f = (float)vec3d.x;
                    float f1 = (float)vec3d.y;
                    float f2 = 10.0F;
                    float f3 = f2 + 4.0F;
                    if (this.showIcon.getValue() && !trajectories$inner_qn.icon.isEmpty()) {
                        Unnamed_Ddm.Inner_fn.rect(f - f3 / 2.0F, f1 - f3 / 2.0F, f3, f3, ColorUtil.getColor(11, 11, 11, 140), 4.0F);
                        ItemRenderer2D.drawItemWithContext(var1.getDrawContext(), trajectories$inner_qn.icon, f - f2 / 2.0F, f1 - f2 / 2.0F, f2 / 16.0F, 1.0F);
                    }

                    if (this.showTime.getValue()) {
                        String s = String.format(Locale.ROOT, "%.1fs", (float)trajectories$inner_qn.ticks / 20.0F);
                        float f4 = 6.0F;
                        float f5 = FontRegistry.sf_regular.getWidth(s, f4) + 6.0F;
                        float f6 = f - f5 / 2.0F;
                        float f7 = f1 + f3 / 2.0F + 2.0F;
                        Unnamed_Ddm.Inner_fn.rect(f6, f7, f5, f4 + 3.0F, ColorUtil.getColor(0, 0, 0, 128), 3.0F);
                        FontRegistry.sf_regular.draw(s, f6 + 3.0F, f7 + 1.5F, f4, ColorUtil.getColor(255));
                    }
                }
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            float f = var1.getTickDelta();
            long i = System.nanoTime();
            float f1 = this.longValue2 == 0L ? 0.05F : Math.min(0.1F, (float)(i - this.longValue2) / 1.0E9F);
            this.longValue2 = i;
            this.floatValue += f1;
            if (i - this.longValue3 >= 20000000L) {
                this.priv_lki(f, this.floatValue);
                this.longValue3 = i;
                this.floatValue = 0.0F;
            }

            if (!this.list.isEmpty()) {
                MatrixStack matrixstack = var1.getMatrixStack();
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                if (this.showLine.getValue()) {
                    ArrayList<Trajectories.Inner_pa> arraylist = new ArrayList<>(this.list.size());

                    for (Trajectories.Inner_qn trajectories$inner_qn : this.list) {
                        Trajectories.Inner_pa trajectories$inner_pa = this.priv_jkj(trajectories$inner_qn, vec3d);
                        if (trajectories$inner_pa != null) {
                            arraylist.add(trajectories$inner_pa);
                        }
                    }

                    if (this.glow.getValue()) {
                        VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER_4);

                        for (Trajectories.Inner_pa trajectories$inner_pa1 : arraylist) {
                            priv_kkj(vertexconsumer1, matrix4f, trajectories$inner_pa1);
                        }
                    }

                    VertexConsumer vertexconsumer2 = immediate.getBuffer(RENDER_LAYER_3);

                    for (Trajectories.Inner_pa trajectories$inner_pa2 : arraylist) {
                        priv_hkj(vertexconsumer2, matrix4f, trajectories$inner_pa2);
                    }
                }

                VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER_2);

                for (Trajectories.Inner_qn trajectories$inner_qn1 : this.list) {
                    this.priv_rkj(vertexconsumer, matrix4f, vec3d, trajectories$inner_qn1);
                }

                VertexConsumer vertexconsumer3 = immediate.getBuffer(RENDER_LAYER);

                for (Trajectories.Inner_qn trajectories$inner_qn2 : this.list) {
                    this.priv_zkj(vertexconsumer3, matrix4f, vec3d, trajectories$inner_qn2);
                }

                if (this.particles.getValue()) {
                    long j = System.currentTimeMillis();
                    this.priv_bkj(j, vec3d);
                    this.priv_tkj(immediate, matrix4f, vec3d, j);
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.map.clear();
        this.list.clear();
        this.list2.clear();
        this.longValue2 = 0L;
    }

    private int priv_wki() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(1);
        };
    }

    private void priv_lki(float var1, float var2) {
        for (Trajectories.Inner_qn trajectories$inner_qn : this.map.values()) {
            trajectories$inner_qn.active = false;
        }

        if (this.fromHand.getValue()) {
            this.priv_nki(var1, var2);
        }

        if (this.flying.getValue()) {
            this.priv_aaki(var1, var2);
        }

        this.map.entrySet().removeIf(var0 -> !var0.getValue().active);
        this.list.clear();
        this.list.addAll(this.map.values());
    }

    private void priv_bkj(long var1, Vec3d var3) {
        Iterator iterator = this.list2.iterator();

        while (iterator.hasNext()) {
            if (var1 - ((Trajectories.Data_px)iterator.next()).spawn() >= 900L) {
                iterator.remove();
            }
        }

        if (!this.list.isEmpty() && var1 - this.longValue >= 55L) {
            this.longValue = var1;
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();

            for (Trajectories.Inner_qn trajectories$inner_qn : this.list) {
                if (trajectories$inner_qn.points.size() >= 4) {
                    for (int i = 0; i < 3; i++) {
                        if (this.list2.size() >= 300) {
                            return;
                        }

                        Vec3d vec3d = trajectories$inner_qn.points.get(threadlocalrandom.nextInt(trajectories$inner_qn.points.size()));
                        Identifier identifier = this.particleTexture.is("Random")
                            ? LIST.get(threadlocalrandom.nextInt(LIST.size()))
                            : Identifier.of("client", "textures/predictions/" + MAP.get(this.particleTexture.getValue()) + ".png");
                        this.list2
                            .add(
                                new Trajectories.Data_px(
                                    vec3d.add(
                                        threadlocalrandom.nextDouble(-0.08, 0.08),
                                        threadlocalrandom.nextDouble(0.0, 0.12),
                                        threadlocalrandom.nextDouble(-0.08, 0.08)
                                    ),
                                    var1,
                                    threadlocalrandom.nextFloat() * 360.0F,
                                    identifier
                                )
                            );
                    }
                }
            }
        }
    }

    private void priv_aaki(float var1, float var2) {
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity.getVelocity().lengthSquared() < 4.0E-4)) {
                double d0;
                ItemStack itemstack;
                if (entity instanceof EnderPearlEntity) {
                    if (!this.items.getValue("Ender Pearl")) {
                        continue;
                    }

                    d0 = 0.03;
                    itemstack = new ItemStack(Items.ENDER_PEARL);
                } else if (entity instanceof TridentEntity) {
                    TridentEntity tridententity = (TridentEntity)entity;
                    if (!this.items.getValue("Trident") || tridententity.isOnGround() || tridententity.isNoClip()) {
                        continue;
                    }

                    d0 = 0.05;
                    itemstack = new ItemStack(Items.TRIDENT);
                } else {
                    if (!(entity instanceof ArrowEntity) && !(entity instanceof PersistentProjectileEntity) || !this.items.getValue("Arrows")) {
                        continue;
                    }

                    if (entity instanceof ArrowEntity) {
                        ArrowEntity arrowentity = (ArrowEntity)entity;
                        if (arrowentity.isOnGround()) {
                            continue;
                        }
                    }

                    d0 = 0.05;
                    itemstack = new ItemStack(Items.ARROW);
                }

                Vec3d vec3d = entity.getLerpedPos(var1);
                Vec3d vec3d1 = entity.getVelocity();
                Entity entity1 = entity instanceof ProjectileEntity projectileentity ? projectileentity.getOwner() : null;
                this.priv_mki(entity.getId(), this.priv_akj(vec3d, vec3d1, d0, entity, entity1, itemstack), var2);
            }
        }
    }

    private void priv_mki(int var1, Trajectories.Data_oz var2, float var3) {
        if (var2 != null) {
            Trajectories.Inner_qn trajectories$inner_qn = this.map.get(var1);
            if (trajectories$inner_qn == null) {
                trajectories$inner_qn = Trajectories.Inner_qn.from(var2);
                this.map.put(var1, trajectories$inner_qn);
            } else {
                trajectories$inner_qn.blendToward(var2, var3, 100.0F);
            }

            trajectories$inner_qn.active = true;
        }
    }

    private ItemStack priv_yki(ItemStack var1) {
        ChargedProjectilesComponent chargedprojectilescomponent = (ChargedProjectilesComponent)var1.get(DataComponentTypes.CHARGED_PROJECTILES);
        return chargedprojectilescomponent != null && !chargedprojectilescomponent.getProjectiles().isEmpty()
            ? (ItemStack)chargedprojectilescomponent.getProjectiles().getFirst()
            : new ItemStack(Items.ARROW);
    }

    private static List<Vec3d> priv_ckj(List<Vec3d> var0) {
        if (var0.size() < 2) {
            return var0;
        } else {
            ArrayList arraylist = new ArrayList(var0.size() * 2);
            arraylist.add(var0.getFirst());

            for (int i = 0; i + 1 < var0.size(); i++) {
                Vec3d vec3d = var0.get(i);
                Vec3d vec3d1 = var0.get(i + 1);
                arraylist.add(vec3d.lerp(vec3d1, 0.33));
                arraylist.add(vec3d.lerp(vec3d1, 0.66));
                arraylist.add(vec3d1);
            }

            return arraylist;
        }
    }

    private static int priv_xkj(int var0, int var1) {
        return var0 >> var1 & 0xFF;
    }

    private static int priv_dkj(int var0, float var1) {
        return var0 + (int)((float)(255 - var0) * 0.45F * var1);
    }

    private static void priv_qkj(VertexConsumer var0, Matrix4f var1, Vec3d var2, int var3, int var4, int var5, int var6) {
        var0.vertex(var1, (float)var2.x, (float)var2.y, (float)var2.z).color(var3, var4, var5, var6);
    }

    private static void priv_hkj(VertexConsumer var0, Matrix4f var1, Trajectories.Inner_pa var2) {
        int i = var2.rel.length;

        for (int j = 0; j < i - 1; j++) {
            int k = (int)(var2.alpha[j] * 255.0F);
            int l = (int)(var2.alpha[j + 1] * 255.0F);
            if (k > 0 || l > 0) {
                float f = (float)j / (float)(i - 1);
                float f1 = (float)(j + 1) / (float)(i - 1);
                int i1 = priv_dkj(var2.cr, f);
                int j1 = priv_dkj(var2.cg, f);
                int k1 = priv_dkj(var2.cb, f);
                int l1 = priv_dkj(var2.cr, f1);
                int i2 = priv_dkj(var2.cg, f1);
                int j2 = priv_dkj(var2.cb, f1);
                Vec3d vec3d = var2.rel[j];
                Vec3d vec3d1 = var2.rel[j + 1];
                Vec3d vec3d2 = var2.side[j].multiply((double)var2.halfW[j]);
                Vec3d vec3d3 = var2.side[j + 1].multiply((double)var2.halfW[j + 1]);
                Vec3d vec3d4 = vec3d2.multiply(0.7);
                Vec3d vec3d5 = vec3d3.multiply(0.7);
                priv_qkj(var0, var1, vec3d.subtract(vec3d4), i1, j1, k1, k);
                priv_qkj(var0, var1, vec3d1.subtract(vec3d5), l1, i2, j2, l);
                priv_qkj(var0, var1, vec3d1.add(vec3d5), l1, i2, j2, l);
                priv_qkj(var0, var1, vec3d.add(vec3d4), i1, j1, k1, k);
                priv_qkj(var0, var1, vec3d.add(vec3d4), i1, j1, k1, k);
                priv_qkj(var0, var1, vec3d1.add(vec3d5), l1, i2, j2, l);
                priv_qkj(var0, var1, vec3d1.add(vec3d3), l1, i2, j2, 0);
                priv_qkj(var0, var1, vec3d.add(vec3d2), i1, j1, k1, 0);
                priv_qkj(var0, var1, vec3d.subtract(vec3d4), i1, j1, k1, k);
                priv_qkj(var0, var1, vec3d1.subtract(vec3d5), l1, i2, j2, l);
                priv_qkj(var0, var1, vec3d1.subtract(vec3d3), l1, i2, j2, 0);
                priv_qkj(var0, var1, vec3d.subtract(vec3d2), i1, j1, k1, 0);
            }
        }
    }

    private void priv_rkj(VertexConsumer var1, Matrix4f var2, Vec3d var3, Trajectories.Inner_qn var4) {
        float f = this.indicatorSize.getValue();
        if (!(f <= 0.01F)) {
            Vec3d vec3d = var4.impact;
            boolean flag = var4.hitEntity instanceof LivingEntity;
            int i = flag ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(this.priv_wki(), 0.6F);
            int j = flag ? ColorUtil.getColor(64, 255, 64, 40) : ColorUtil.multAlpha(this.priv_wki(), 0.15F);
            float f1 = (float)(vec3d.x - var3.x);
            float f2 = (float)(vec3d.y - var3.y) + 0.02F;
            float f3 = (float)(vec3d.z - var3.z);
            int k = priv_xkj(i, 16);
            int l = priv_xkj(i, 8);
            int i1 = priv_xkj(i, 0);
            int j1 = priv_ekj(i);
            int k1 = priv_xkj(j, 16);
            int l1 = priv_xkj(j, 8);
            int i2 = priv_xkj(j, 0);
            int j2 = priv_ekj(j);

            for (int k2 = 0; k2 < 24; k2++) {
                double d0 = (Math.PI * 2) * (double)k2 / 24.0;
                double d1 = (Math.PI * 2) * (double)(k2 + 1) / 24.0;
                float f4 = f1 + (float)(Math.cos(d0) * (double)f);
                float f5 = f3 + (float)(Math.sin(d0) * (double)f);
                float f6 = f1 + (float)(Math.cos(d1) * (double)f);
                float f7 = f3 + (float)(Math.sin(d1) * (double)f);
                var1.vertex(var2, f1, f2, f3).color(k, l, i1, j1);
                var1.vertex(var2, f4, f2, f5).color(k1, l1, i2, j2);
                var1.vertex(var2, f6, f2, f7).color(k1, l1, i2, j2);
                var1.vertex(var2, f1, f2, f3).color(k, l, i1, j1);
            }
        }
    }

    private void priv_tkj(Immediate var1, Matrix4f var2, Vec3d var3, long var4) {
        if (!this.list2.isEmpty()) {
            Camera camera = mc.gameRenderer.getCamera();
            int i = this.priv_wki() & 16777215;
            float f = this.particleSize.getValue();

            for (Trajectories.Data_px trajectories$data_px : this.list2) {
                float f1 = (float)(var4 - trajectories$data_px.spawn()) / 900.0F;
                float f2 = MathHelper.clamp(f1 * 6.0F, 0.0F, 1.0F);
                float f3 = f2 * (1.0F - f1);
                if (!(f3 <= 0.02F)) {
                    int j = (int)(f3 * 255.0F) << 24 | i;
                    BillboardPipeline.draw(
                        var1,
                        var2,
                        trajectories$data_px.texture(),
                        camera,
                        var3,
                        trajectories$data_px.pos(),
                        f * (0.85F + 0.15F * f2),
                        trajectories$data_px.rot() + f1 * 90.0F,
                        j
                    );
                }
            }
        }
    }

    private static int priv_ekj(int var0) {
        int i = var0 >> 24 & 0xFF;
        return i == 0 ? 255 : i;
    }

    private static boolean priv_ikj(ItemStack var0) {
        ChargedProjectilesComponent chargedprojectilescomponent = (ChargedProjectilesComponent)var0.get(DataComponentTypes.CHARGED_PROJECTILES);
        return chargedprojectilescomponent != null && !chargedprojectilescomponent.isEmpty();
    }

    private Trajectories.Inner_pa priv_jkj(Trajectories.Inner_qn var1, Vec3d var2) {
        List listx = var1.points;
        int i = 0;

        while (listx.size() - i > 2 && ((Vec3d)listx.get(i)).squaredDistanceTo(var2) < 0.16) {
            i++;
        }

        int j = listx.size() - i;
        if (j < 2) {
            return null;
        } else {
            boolean flag = var1.hitEntity instanceof LivingEntity;
            int k = flag ? ColorUtil.getColor(64, 255, 64, 255) : this.priv_wki();
            Trajectories.Inner_pa trajectories$inner_pa = new Trajectories.Inner_pa();
            trajectories$inner_pa.cr = priv_xkj(k, 16);
            trajectories$inner_pa.cg = priv_xkj(k, 8);
            trajectories$inner_pa.cb = priv_xkj(k, 0);
            trajectories$inner_pa.rel = new Vec3d[j];
            trajectories$inner_pa.side = new Vec3d[j];
            trajectories$inner_pa.alpha = new float[j];
            trajectories$inner_pa.halfW = new float[j];
            double d0 = Math.tan(Math.toRadians((double)((Integer)mc.options.getFov().getValue()).floatValue()) / 2.0);
            double d1 = 2.0 * d0 / (double)Math.max(1, mc.getWindow().getFramebufferHeight());
            float f = this.lineWidth.getValue();

            for (int l = 0; l < j; l++) {
                trajectories$inner_pa.rel[l] = ((Vec3d)listx.get(i + l)).subtract(var2);
            }

            double d2 = 0.0;
            Vec3d vec3d = new Vec3d(0.0, 1.0, 0.0);

            for (int i1 = 0; i1 < j; i1++) {
                Vec3d vec3d1 = trajectories$inner_pa.rel[Math.min(i1 + 1, j - 1)].subtract(trajectories$inner_pa.rel[Math.max(i1 - 1, 0)]);
                Vec3d vec3d2 = vec3d1.crossProduct(trajectories$inner_pa.rel[i1]);
                if (vec3d2.lengthSquared() < 1.0E-8) {
                    vec3d2 = vec3d;
                } else {
                    vec3d2 = vec3d2.normalize();
                }

                vec3d = vec3d2;
                trajectories$inner_pa.side[i1] = vec3d2;
                trajectories$inner_pa.halfW[i1] = (float)(0.5 * (double)f * trajectories$inner_pa.rel[i1].length() * d1);
                if (i1 > 0) {
                    d2 += ((Vec3d)listx.get(i + i1)).distanceTo((Vec3d)listx.get(i + i1 - 1));
                }

                trajectories$inner_pa.alpha[i1] = (float)MathHelper.clamp((d2 - 0.1) / 0.55, 0.0, 1.0);
            }

            return trajectories$inner_pa;
        }
    }

    private static void priv_skj(
        VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9, int var10, int var11
    ) {
        var0.vertex(var1, var2, var3, var4).color(var8, var9, var10, var11);
        var0.vertex(var1, var5, var6, var7).color(var8, var9, var10, var11);
    }

    private static void priv_kkj(VertexConsumer var0, Matrix4f var1, Trajectories.Inner_pa var2) {
        int i = var2.rel.length;

        for (int j = 0; j < i - 1; j++) {
            int k = (int)(var2.alpha[j] * 0.3F * 255.0F);
            int l = (int)(var2.alpha[j + 1] * 0.3F * 255.0F);
            if (k > 0 || l > 0) {
                Vec3d vec3d = var2.rel[j];
                Vec3d vec3d1 = var2.rel[j + 1];
                Vec3d vec3d2 = var2.side[j].multiply((double)(var2.halfW[j] * 3.0F));
                Vec3d vec3d3 = var2.side[j + 1].multiply((double)(var2.halfW[j + 1] * 3.0F));
                priv_qkj(var0, var1, vec3d, var2.cr, var2.cg, var2.cb, k);
                priv_qkj(var0, var1, vec3d1, var2.cr, var2.cg, var2.cb, l);
                priv_qkj(var0, var1, vec3d1.add(vec3d3), var2.cr, var2.cg, var2.cb, 0);
                priv_qkj(var0, var1, vec3d.add(vec3d2), var2.cr, var2.cg, var2.cb, 0);
                priv_qkj(var0, var1, vec3d, var2.cr, var2.cg, var2.cb, k);
                priv_qkj(var0, var1, vec3d1, var2.cr, var2.cg, var2.cb, l);
                priv_qkj(var0, var1, vec3d1.subtract(vec3d3), var2.cr, var2.cg, var2.cb, 0);
                priv_qkj(var0, var1, vec3d.subtract(vec3d2), var2.cr, var2.cg, var2.cb, 0);
            }
        }
    }

    private void priv_zkj(VertexConsumer var1, Matrix4f var2, Vec3d var3, Trajectories.Inner_qn var4) {
        float f = this.indicatorSize.getValue();
        if (!(f <= 0.01F)) {
            Vec3d vec3d = var4.impact;
            boolean flag = var4.hitEntity instanceof LivingEntity;
            int i = flag ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(this.priv_wki(), 0.6F);
            int j = flag ? ColorUtil.getColor(64, 255, 64, 200) : ColorUtil.multAlpha(i, 1.0F);
            float f1 = (float)(vec3d.x - var3.x);
            float f2 = (float)(vec3d.y - var3.y) + 0.02F;
            float f3 = (float)(vec3d.z - var3.z);
            int k = priv_xkj(j, 16);
            int l = priv_xkj(j, 8);
            int i1 = priv_xkj(j, 0);
            int j1 = priv_ekj(j);
            float f4 = Math.max(0.15F, f * 0.35F);
            priv_skj(var1, var2, f1 - f4, f2, f3, f1 + f4, f2, f3, k, l, i1, j1);
            priv_skj(var1, var2, f1, f2, f3 - f4, f1, f2, f3 + f4, k, l, i1, j1);
        }
    }

    private void priv_nki(float var1, float var2) {
        ItemStack itemstack = mc.player.getMainHandStack();
        ItemStack itemstack1 = mc.player.getOffHandStack();
        if (this.items.getValue("Ender Pearl")) {
            if (itemstack.isOf(Items.ENDER_PEARL)) {
                this.priv_mki(0, this.priv_bbki(itemstack, var1, 1.5, 0.03, false), var2);
            } else if (itemstack1.isOf(Items.ENDER_PEARL)) {
                this.priv_mki(0, this.priv_bbki(itemstack1, var1, 1.5, 0.03, true), var2);
            }
        }

        if (this.items.getValue("Arrows")) {
            if (mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.BOW) {
                float f = BowItem.getPullProgress(mc.player.getItemUseTime());
                if (f >= 0.1F) {
                    boolean flag2 = mc.player.getActiveHand() == Hand.OFF_HAND;
                    this.priv_mki(0, this.priv_bbki(new ItemStack(Items.ARROW), var1, (double)f * 3.0, 0.05, flag2), var2);
                }
            } else {
                ItemStack itemstack2 = null;
                boolean flag = false;
                if (itemstack.isOf(Items.CROSSBOW)) {
                    itemstack2 = itemstack;
                } else if (itemstack1.isOf(Items.CROSSBOW)) {
                    itemstack2 = itemstack1;
                    flag = true;
                }

                if (itemstack2 != null && priv_ikj(itemstack2)) {
                    this.priv_mki(0, this.priv_bbki(this.priv_yki(itemstack2), var1, 3.15, 0.05, flag), var2);
                }
            }
        }

        if (this.items.getValue("Trident") && mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.TRIDENT) {
            int i = mc.player.getItemUseTime();
            if (i > 0) {
                float f1 = Math.min((float)i / 10.0F, 1.0F);
                if (f1 < 0.1F) {
                    f1 = 0.1F;
                }

                boolean flag1 = mc.player.getActiveHand() == Hand.OFF_HAND;
                this.priv_mki(0, this.priv_bbki(new ItemStack(Items.TRIDENT), var1, 2.5 * (double)f1, 0.05, flag1), var2);
            }
        }
    }

    private Trajectories.Data_oz priv_bbki(ItemStack var1, float var2, double var3, double var5, boolean var7) {
        float f = mc.player.getYaw(var2);
        float f1 = mc.player.getPitch(var2);
        double d0 = (double)(
            -MathHelper.sin((double)(f * (float) (Math.PI / 180.0))) * MathHelper.cos((double)(f1 * (float) (Math.PI / 180.0)))
        );
        double d1 = (double)(-MathHelper.sin((double)(f1 * (float) (Math.PI / 180.0))));
        double d2 = (double)(
            MathHelper.cos((double)(f * (float) (Math.PI / 180.0))) * MathHelper.cos((double)(f1 * (float) (Math.PI / 180.0)))
        );
        Vec3d vec3d = new Vec3d(d0, d1, d2).normalize().multiply(var3);
        Vec3d vec3d1 = mc.player.getVelocity();
        vec3d = vec3d.add(vec3d1.x, mc.player.isOnGround() ? 0.0 : vec3d1.y, vec3d1.z);
        Vec3d vec3d2 = mc.player.getLerpedPos(var2);
        double d3 = vec3d2.y + (double)mc.player.getStandingEyeHeight();
        Vec3d vec3d3 = new Vec3d(vec3d2.x, d3, vec3d2.z).add(new Vec3d(d0, d1, d2).normalize().multiply(0.2));
        Trajectories.Data_oz trajectories$data_oz = this.priv_akj(vec3d3, vec3d, var5, mc.player, mc.player, var1);
        if (trajectories$data_oz == null) {
            return null;
        } else {
            Vec3d vec3d4 = new Vec3d(d0, d1, d2).normalize();
            Vec3d vec3d5 = Vec3d.fromPolar(0.0F, f + 90.0F);
            if (var7) {
                vec3d5 = vec3d5.multiply(-1.0);
            }

            Vec3d vec3d6 = vec3d5.multiply(0.32).add(0.0, -0.18, 0.0).add(vec3d4.multiply(0.25));
            List listx = trajectories$data_oz.points;
            int i = Math.min(10, listx.size());

            for (int j = 0; j < i; j++) {
                float f2 = 1.0F - (float)j / (float)i;
                f2 *= f2;
                listx.set(j, ((Vec3d)listx.get(j)).add(vec3d6.multiply((double)f2)));
            }

            return trajectories$data_oz;
        }
    }

    private Trajectories.Data_oz priv_akj(Vec3d var1, Vec3d var2, double var3, Entity var5, Entity var6, ItemStack var7) {
        ArrayList arraylist = new ArrayList(128);
        arraylist.add(var1);
        double d0 = 0.25;
        double d1 = Math.pow(0.99, d0);
        double d2 = var3 * d0;

        for (int i = 0; i < 200; i++) {
            for (int j = 0; j < 4; j++) {
                Vec3d vec3d = var1.add(var2.multiply(d0));
                BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var1, vec3d, ShapeType.COLLIDER, FluidHandling.NONE, var5));
                Vec3d vec3d1 = blockhitresult.getType() == Type.BLOCK ? blockhitresult.getPos() : vec3d;
                Entity entity = null;
                Vec3d vec3d2 = null;
                double d3 = Double.MAX_VALUE;
                Box box = new Box(var1, vec3d1).expand(0.25);

                for (Entity entity1 : mc.world
                    .getOtherEntities(var5, box, var1x -> var1x instanceof LivingEntity && var1x.isAlive() && var1x != var6 && !var1x.isSpectator())) {
                    Vec3d vec3d3 = (Vec3d)entity1.getBoundingBox().expand(0.25).raycast(var1, vec3d1).orElse(null);
                    if (vec3d3 != null) {
                        double d4 = vec3d3.squaredDistanceTo(var1);
                        if (d4 < d3) {
                            d3 = d4;
                            entity = entity1;
                            vec3d2 = vec3d3;
                        }
                    }
                }

                if (entity != null) {
                    arraylist.add(vec3d2);
                    return new Trajectories.Data_oz(priv_ckj(arraylist), vec3d2, i + 1, entity, var7);
                }

                if (blockhitresult.getType() == Type.BLOCK) {
                    arraylist.add(vec3d1);
                    return new Trajectories.Data_oz(priv_ckj(arraylist), vec3d1, i + 1, null, var7);
                }

                arraylist.add(vec3d);
                var1 = vec3d;
                var2 = var2.multiply(d1).subtract(0.0, d2, 0.0);
                if (vec3d.y < (double)(mc.world.getBottomY() - 16)) {
                    return null;
                }
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_oz(List<Vec3d> points, Vec3d impact, int ticks, Entity hitEntity, ItemStack icon) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_px(Vec3d pos, long spawn, float rot, Identifier texture) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_pa {
        public Vec3d[] rel;
        public Vec3d[] side;
        public float[] alpha;
        public float[] halfW;
        public int cr;
        public int cg;
        public int cb;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_qn {
        public List<Vec3d> points = new ArrayList<>();
        public Vec3d impact = Vec3d.ZERO;
        public int ticks;
        public Entity hitEntity;
        public ItemStack icon = ItemStack.EMPTY;
        public boolean active;

        public static Trajectories.Inner_qn from(Trajectories.Data_oz var0) {
            Trajectories.Inner_qn trajectories$inner_qn = new Trajectories.Inner_qn();
            trajectories$inner_qn.points = new ArrayList<>(var0.points());
            trajectories$inner_qn.impact = var0.impact();
            trajectories$inner_qn.ticks = var0.ticks();
            trajectories$inner_qn.hitEntity = var0.hitEntity();
            trajectories$inner_qn.icon = var0.icon().copy();
            return trajectories$inner_qn;
        }

        private static List<Vec3d> priv_pkh(List<Vec3d> var0, int var1) {
            if (var0.isEmpty()) {
                return new ArrayList<>();
            } else if (var0.size() != 1 && var1 > 1) {
                double d0 = 0.0;

                for (int k = 0; k + 1 < var0.size(); k++) {
                    d0 += var0.get(k).distanceTo(var0.get(k + 1));
                }

                ArrayList arraylist1 = new ArrayList(var1);
                arraylist1.add(var0.getFirst());

                for (int j = 1; j < var1 - 1; j++) {
                    arraylist1.add(priv_wkh(var0, d0 * (double)j / (double)(var1 - 1)));
                }

                arraylist1.add(var0.getLast());
                return arraylist1;
            } else {
                ArrayList arraylist = new ArrayList(var1);
                Vec3d vec3d = var0.getFirst();

                for (int i = 0; i < var1; i++) {
                    arraylist.add(vec3d);
                }

                return arraylist;
            }
        }

        private void priv_fkh(List<Vec3d> var1, float var2) {
            if (var1.isEmpty()) {
                this.points.clear();
            } else {
                int i = Math.max(this.points.size(), var1.size());
                if (i <= 1) {
                    this.points = new ArrayList<>(var1);
                } else {
                    List list = priv_pkh(this.points, i);
                    List list1 = priv_pkh(var1, i);
                    this.points = new ArrayList<>(i);

                    for (int j = 0; j < i; j++) {
                        float f = var2 * (0.15F + 0.85F * (float)j / (float)(i - 1));
                        this.points.add(((Vec3d)list.get(j)).lerp((Vec3d)list1.get(j), (double)f));
                    }
                }
            }
        }

        private static Vec3d priv_wkh(List<Vec3d> var0, double var1) {
            double d0 = 0.0;

            for (int i = 0; i + 1 < var0.size(); i++) {
                Vec3d vec3d = var0.get(i);
                Vec3d vec3d1 = var0.get(i + 1);
                double d1 = vec3d.distanceTo(vec3d1);
                if (d0 + d1 >= var1) {
                    double d2 = d1 <= 1.0E-8 ? 0.0 : (var1 - d0) / d1;
                    return vec3d.lerp(vec3d1, d2);
                }

                d0 += d1;
            }

            return var0.getLast();
        }

        public void blendToward(Trajectories.Data_oz var1, float var2, float var3) {
            float f = 1.0F - (float)Math.exp((double)(-var2 * var3));
            if (this.impact.squaredDistanceTo(var1.impact()) > 4096.0) {
                this.points = new ArrayList<>(var1.points());
                this.impact = var1.impact();
            } else {
                this.impact = this.impact.lerp(var1.impact(), (double)f);
                this.priv_fkh(var1.points(), f);
            }

            this.ticks = var1.ticks();
            this.hitEntity = var1.hitEntity();
            this.icon = var1.icon().copy();
        }
    }
}
