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
    private static final int INT_VALUE_185 = 200;
    private static final long LONG_VALUE_57 = 20000000L;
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
    private static final int INT_VALUE_186 = 0;
    private final BufferAllocator bufferAllocator47 = new BufferAllocator(131072);
    private final Map<Integer, Trajectories.Inner_qn> map39 = new LinkedHashMap<>();
    private final List<Trajectories.Inner_qn> list47 = new ArrayList<>();
    private final List<Trajectories.Data_px> list48 = new ArrayList<>();
    private long spawn2;
    private long lastTime58 = 0L;
    private long lastTime59;
    private float floatValue52;
    private static final long LONG_VALUE_58 = 900L;
    private static final int INT_VALUE_187 = 300;
    private static final Map<String, String> MAP_4 = Map.ofEntries(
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
    private static final List<Identifier> LIST_2 = List.of(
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
    private static final RenderPipeline RENDER_PIPELINE_41 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_line"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_42 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_35 = RenderLayer.of(
        "trajectories_line", RenderSetup.builder(RENDER_PIPELINE_41).expectedBufferSize(16384).build()
    );
    private static final RenderLayer RENDER_LAYER_36 = RenderLayer.of(
        "trajectories_fill", RenderSetup.builder(RENDER_PIPELINE_42).expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_43 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_37 = RenderLayer.of(
        "trajectories_ribbon", RenderSetup.builder(RENDER_PIPELINE_43).expectedBufferSize(32768).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_44 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "trajectories_glow_ribbon"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_38 = RenderLayer.of(
        "trajectories_glow_ribbon", RenderSetup.builder(RENDER_PIPELINE_44).expectedBufferSize(32768).build()
    );

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && !this.list47.isEmpty() && (this.showIcon.getValue() || this.showTime.getValue())) {
            for (Trajectories.Inner_qn inner : this.list47) {
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(inner.impact.add(0.0, 0.25, 0.0));
                if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                    float x = (float)vec.x;
                    float y = (float)vec.y;
                    float f2 = 10.0F;
                    float w = f2 + 4.0F;
                    if (this.showIcon.getValue() && !inner.icon.isEmpty()) {
                        Unnamed_Ddm.Inner_fn.rect(x - w / 2.0F, y - w / 2.0F, w, w, ColorUtil.getColor(11, 11, 11, 140), 4.0F);
                        ItemRenderer2D.drawItemWithContext(displayEvent.getDrawContext(), inner.icon, x - f2 / 2.0F, y - f2 / 2.0F, f2 / 16.0F, 1.0F);
                    }

                    if (this.showTime.getValue()) {
                        String text = String.format(Locale.ROOT, "%.1fs", (float)inner.ticks / 20.0F);
                        float size = 6.0F;
                        float w2 = FontRegistry.sf_regular.getWidth(text, size) + 6.0F;
                        float x2 = x - w2 / 2.0F;
                        float y2 = y + w / 2.0F + 2.0F;
                        Unnamed_Ddm.Inner_fn.rect(x2, y2, w2, size + 3.0F, ColorUtil.getColor(0, 0, 0, 128), 3.0F);
                        FontRegistry.sf_regular.draw(text, x2 + 3.0F, y2 + 1.5F, size, ColorUtil.getColor(255));
                    }
                }
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            float tickDelta = renderEvent.getTickDelta();
            long lastTime = System.nanoTime();
            float f1 = this.lastTime58 == 0L ? 0.05F : Math.min(0.1F, (float)(lastTime - this.lastTime58) / 1.0E9F);
            this.lastTime58 = lastTime;
            this.floatValue52 += f1;
            if (lastTime - this.lastTime59 >= 20000000L) {
                this.updateTrajectories(tickDelta, this.floatValue52);
                this.lastTime59 = lastTime;
                this.floatValue52 = 0.0F;
            }

            if (!this.list47.isEmpty()) {
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator47);
                if (this.showLine.getValue()) {
                    ArrayList<Trajectories.Inner_pa> list = new ArrayList<>(this.list47.size());

                    for (Trajectories.Inner_qn inner : this.list47) {
                        Trajectories.Inner_pa ribbon = this.buildRibbon(inner, cameraPos);
                        if (ribbon != null) {
                            list.add(ribbon);
                        }
                    }

                    if (this.glow.getValue()) {
                        VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_38);

                        for (Trajectories.Inner_pa inner : list) {
                            drawInnerRibbon(buffer, positionMatrix, inner);
                        }
                    }

                    VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_37);

                    for (Trajectories.Inner_pa inner : list) {
                        drawOuterRibbon(buffer, positionMatrix, inner);
                    }
                }

                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_36);

                for (Trajectories.Inner_qn inner : this.list47) {
                    this.drawImpactDisc(buffer, positionMatrix, cameraPos, inner);
                }

                VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER_35);

                for (Trajectories.Inner_qn inner : this.list47) {
                    this.drawImpactOutline(buffer2, positionMatrix, cameraPos, inner);
                }

                if (this.particles.getValue()) {
                    long now = System.currentTimeMillis();
                    this.updateImpacts(now, cameraPos);
                    this.renderImpacts(consumers, positionMatrix, cameraPos, now);
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.map39.clear();
        this.list47.clear();
        this.list48.clear();
        this.lastTime58 = 0L;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(1);
        };
    }

    private void updateTrajectories(float tickDelta, float var2) {
        for (Trajectories.Inner_qn inner : this.map39.values()) {
            inner.active = false;
        }

        if (this.fromHand.getValue()) {
            this.predictHeldItem(tickDelta, var2);
        }

        if (this.flying.getValue()) {
            this.trackProjectiles(tickDelta, var2);
        }

        this.map39.entrySet().removeIf(entry -> !entry.getValue().active);
        this.list47.clear();
        this.list47.addAll(this.map39.values());
    }

    private void updateImpacts(long spawn, Vec3d cameraPos) {
        Iterator iterator = this.list48.iterator();

        while (iterator.hasNext()) {
            if (spawn - ((Trajectories.Data_px)iterator.next()).spawn() >= 900L) {
                iterator.remove();
            }
        }

        if (!this.list47.isEmpty() && spawn - this.spawn2 >= 55L) {
            this.spawn2 = spawn;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();

            for (Trajectories.Inner_qn inner : this.list47) {
                if (inner.points.size() >= 4) {
                    for (int i = 0; i < 3; i++) {
                        if (this.list48.size() >= 300) {
                            return;
                        }

                        Vec3d vec = inner.points.get(threadLocalRandom.nextInt(inner.points.size()));
                        Identifier texture = this.particleTexture.is("Random")
                            ? LIST_2.get(threadLocalRandom.nextInt(LIST_2.size()))
                            : Identifier.of("client", "textures/predictions/" + MAP_4.get(this.particleTexture.getValue()) + ".png");
                        this.list48
                            .add(
                                new Trajectories.Data_px(
                                    vec.add(
                                        threadLocalRandom.nextDouble(-0.08, 0.08),
                                        threadLocalRandom.nextDouble(0.0, 0.12),
                                        threadLocalRandom.nextDouble(-0.08, 0.08)
                                    ),
                                    spawn,
                                    threadLocalRandom.nextFloat() * 360.0F,
                                    texture
                                )
                            );
                    }
                }
            }
        }
    }

    private void trackProjectiles(float tickDelta, float var2) {
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity.getVelocity().lengthSquared() < 4.0E-4)) {
                double d0;
                ItemStack icon;
                if (entity instanceof EnderPearlEntity) {
                    if (!this.items.getValue("Ender Pearl")) {
                        continue;
                    }

                    d0 = 0.03;
                    icon = new ItemStack(Items.ENDER_PEARL);
                } else if (entity instanceof TridentEntity) {
                    TridentEntity entity2 = (TridentEntity)entity;
                    if (!this.items.getValue("Trident") || entity2.isOnGround() || entity2.isNoClip()) {
                        continue;
                    }

                    d0 = 0.05;
                    icon = new ItemStack(Items.TRIDENT);
                } else {
                    if (!(entity instanceof ArrowEntity) && !(entity instanceof PersistentProjectileEntity) || !this.items.getValue("Arrows")) {
                        continue;
                    }

                    if (entity instanceof ArrowEntity) {
                        ArrowEntity entity2 = (ArrowEntity)entity;
                        if (entity2.isOnGround()) {
                            continue;
                        }
                    }

                    d0 = 0.05;
                    icon = new ItemStack(Items.ARROW);
                }

                Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
                Vec3d velocity = entity.getVelocity();
                Entity owner = entity instanceof ProjectileEntity projectileEntity ? projectileEntity.getOwner() : null;
                this.setTrajectory(entity.getId(), this.simulate(lerpedPos, velocity, d0, entity, owner, icon), var2);
            }
        }
    }

    private void setTrajectory(int id, Trajectories.Data_oz data, float var3) {
        if (data != null) {
            Trajectories.Inner_qn inner = this.map39.get(id);
            if (inner == null) {
                inner = Trajectories.Inner_qn.from(data);
                this.map39.put(id, inner);
            } else {
                inner.blendToward(data, var3, 100.0F);
            }

            inner.active = true;
        }
    }

    private ItemStack loadedProjectile(ItemStack offHandStack) {
        ChargedProjectilesComponent chargedProjectilesComponent = (ChargedProjectilesComponent)offHandStack.get(DataComponentTypes.CHARGED_PROJECTILES);
        return chargedProjectilesComponent != null && !chargedProjectilesComponent.getProjectiles().isEmpty()
            ? (ItemStack)chargedProjectilesComponent.getProjectiles().getFirst()
            : new ItemStack(Items.ARROW);
    }

    private static List<Vec3d> smoothPath(List<Vec3d> list) {
        if (list.size() < 2) {
            return list;
        } else {
            ArrayList list2 = new ArrayList(list.size() * 2);
            list2.add(list.getFirst());

            for (int i = 0; i + 1 < list.size(); i++) {
                Vec3d vec = list.get(i);
                Vec3d vec2 = list.get(i + 1);
                list2.add(vec.lerp(vec2, 0.33));
                list2.add(vec.lerp(vec2, 0.66));
                list2.add(vec2);
            }

            return list2;
        }
    }

    private static int channel(int var0, int var1) {
        return var0 >> var1 & 0xFF;
    }

    private static int brighten(int var0, float var1) {
        return var0 + (int)((float)(255 - var0) * 0.45F * var1);
    }

    private static void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d vec, int cr, int cg, int cb, int var6) {
        buffer.vertex(positionMatrix, (float)vec.x, (float)vec.y, (float)vec.z).color(cr, cg, cb, var6);
    }

    private static void drawOuterRibbon(VertexConsumer buffer, Matrix4f positionMatrix, Trajectories.Inner_pa inner) {
        int relLength = inner.rel.length;

        for (int j = 0; j < relLength - 1; j++) {
            int k = (int)(inner.alpha[j] * 255.0F);
            int l = (int)(inner.alpha[j + 1] * 255.0F);
            if (k > 0 || l > 0) {
                float f = (float)j / (float)(relLength - 1);
                float f1 = (float)(j + 1) / (float)(relLength - 1);
                int cr = brighten(inner.cr, f);
                int cg = brighten(inner.cg, f);
                int cb = brighten(inner.cb, f);
                int cr2 = brighten(inner.cr, f1);
                int cg2 = brighten(inner.cg, f1);
                int cb2 = brighten(inner.cb, f1);
                Vec3d vec = inner.rel[j];
                Vec3d vec2 = inner.rel[j + 1];
                Vec3d vec3 = inner.side[j].multiply((double)inner.halfW[j]);
                Vec3d vec4 = inner.side[j + 1].multiply((double)inner.halfW[j + 1]);
                Vec3d vec5 = vec3.multiply(0.7);
                Vec3d vec6 = vec4.multiply(0.7);
                putVertex(buffer, positionMatrix, vec.subtract(vec5), cr, cg, cb, k);
                putVertex(buffer, positionMatrix, vec2.subtract(vec6), cr2, cg2, cb2, l);
                putVertex(buffer, positionMatrix, vec2.add(vec6), cr2, cg2, cb2, l);
                putVertex(buffer, positionMatrix, vec.add(vec5), cr, cg, cb, k);
                putVertex(buffer, positionMatrix, vec.add(vec5), cr, cg, cb, k);
                putVertex(buffer, positionMatrix, vec2.add(vec6), cr2, cg2, cb2, l);
                putVertex(buffer, positionMatrix, vec2.add(vec4), cr2, cg2, cb2, 0);
                putVertex(buffer, positionMatrix, vec.add(vec3), cr, cg, cb, 0);
                putVertex(buffer, positionMatrix, vec.subtract(vec5), cr, cg, cb, k);
                putVertex(buffer, positionMatrix, vec2.subtract(vec6), cr2, cg2, cb2, l);
                putVertex(buffer, positionMatrix, vec2.subtract(vec4), cr2, cg2, cb2, 0);
                putVertex(buffer, positionMatrix, vec.subtract(vec3), cr, cg, cb, 0);
            }
        }
    }

    private void drawImpactDisc(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Trajectories.Inner_qn inner) {
        float indicatorSize = this.indicatorSize.getValue();
        if (!(indicatorSize <= 0.01F)) {
            Vec3d impact = inner.impact;
            boolean flag = inner.hitEntity instanceof LivingEntity;
            int i = flag ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(this.currentColor(), 0.6F);
            int j = flag ? ColorUtil.getColor(64, 255, 64, 40) : ColorUtil.multAlpha(this.currentColor(), 0.15F);
            float deltaX = (float)(impact.x - cameraPos.x);
            float f2 = (float)(impact.y - cameraPos.y) + 0.02F;
            float deltaZ = (float)(impact.z - cameraPos.z);
            int k = channel(i, 16);
            int l = channel(i, 8);
            int i1 = channel(i, 0);
            int j1 = alphaOrOpaque(i);
            int k1 = channel(j, 16);
            int l1 = channel(j, 8);
            int i2 = channel(j, 0);
            int j2 = alphaOrOpaque(j);

            for (int k2 = 0; k2 < 24; k2++) {
                double d0 = (Math.PI * 2) * (double)k2 / 24.0;
                double d1 = (Math.PI * 2) * (double)(k2 + 1) / 24.0;
                float f4 = deltaX + (float)(Math.cos(d0) * (double)indicatorSize);
                float f5 = deltaZ + (float)(Math.sin(d0) * (double)indicatorSize);
                float f6 = deltaX + (float)(Math.cos(d1) * (double)indicatorSize);
                float f7 = deltaZ + (float)(Math.sin(d1) * (double)indicatorSize);
                buffer.vertex(positionMatrix, deltaX, f2, deltaZ).color(k, l, i1, j1);
                buffer.vertex(positionMatrix, f4, f2, f5).color(k1, l1, i2, j2);
                buffer.vertex(positionMatrix, f6, f2, f7).color(k1, l1, i2, j2);
                buffer.vertex(positionMatrix, deltaX, f2, deltaZ).color(k, l, i1, j1);
            }
        }
    }

    private void renderImpacts(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, long now) {
        if (!this.list48.isEmpty()) {
            Camera camera = mc.gameRenderer.getCamera();
            int i = this.currentColor() & 16777215;
            float particleSize = this.particleSize.getValue();

            for (Trajectories.Data_px data : this.list48) {
                float f1 = (float)(now - data.spawn()) / 900.0F;
                float clamped = MathHelper.clamp(f1 * 6.0F, 0.0F, 1.0F);
                float f3 = clamped * (1.0F - f1);
                if (!(f3 <= 0.02F)) {
                    int color = (int)(f3 * 255.0F) << 24 | i;
                    BillboardPipeline.draw(
                        consumers,
                        matrix,
                        data.texture(),
                        camera,
                        cameraPos,
                        data.pos(),
                        particleSize * (0.85F + 0.15F * clamped),
                        data.rot() + f1 * 90.0F,
                        color
                    );
                }
            }
        }
    }

    private static int alphaOrOpaque(int var0) {
        int i = var0 >> 24 & 0xFF;
        return i == 0 ? 255 : i;
    }

    private static boolean isLoaded(ItemStack offHandStack) {
        ChargedProjectilesComponent chargedProjectilesComponent = (ChargedProjectilesComponent)offHandStack.get(DataComponentTypes.CHARGED_PROJECTILES);
        return chargedProjectilesComponent != null && !chargedProjectilesComponent.isEmpty();
    }

    private Trajectories.Inner_pa buildRibbon(Trajectories.Inner_qn inner, Vec3d cameraPos) {
        List points = inner.points;
        int i = 0;

        while (points.size() - i > 2 && ((Vec3d)points.get(i)).squaredDistanceTo(cameraPos) < 0.16) {
            i++;
        }

        int j = points.size() - i;
        if (j < 2) {
            return null;
        } else {
            boolean flag = inner.hitEntity instanceof LivingEntity;
            int k = flag ? ColorUtil.getColor(64, 255, 64, 255) : this.currentColor();
            Trajectories.Inner_pa inner2 = new Trajectories.Inner_pa();
            inner2.cr = channel(k, 16);
            inner2.cg = channel(k, 8);
            inner2.cb = channel(k, 0);
            inner2.rel = new Vec3d[j];
            inner2.side = new Vec3d[j];
            inner2.alpha = new float[j];
            inner2.halfW = new float[j];
            double d0 = Math.tan(Math.toRadians((double)((Integer)mc.options.getFov().getValue()).floatValue()) / 2.0);
            double d1 = 2.0 * d0 / (double)Math.max(1, mc.getWindow().getFramebufferHeight());
            float lineWidth = this.lineWidth.getValue();

            for (int l = 0; l < j; l++) {
                inner2.rel[l] = ((Vec3d)points.get(i + l)).subtract(cameraPos);
            }

            double d2 = 0.0;
            Vec3d cross = new Vec3d(0.0, 1.0, 0.0);

            for (int i1 = 0; i1 < j; i1++) {
                Vec3d vec = inner2.rel[Math.min(i1 + 1, j - 1)].subtract(inner2.rel[Math.max(i1 - 1, 0)]);
                Vec3d cross2 = vec.crossProduct(inner2.rel[i1]);
                if (cross2.lengthSquared() < 1.0E-8) {
                    cross2 = cross;
                } else {
                    cross2 = cross2.normalize();
                }

                cross = cross2;
                inner2.side[i1] = cross2;
                inner2.halfW[i1] = (float)(0.5 * (double)lineWidth * inner2.rel[i1].length() * d1);
                if (i1 > 0) {
                    d2 += ((Vec3d)points.get(i + i1)).distanceTo((Vec3d)points.get(i + i1 - 1));
                }

                inner2.alpha[i1] = (float)MathHelper.clamp((d2 - 0.1) / 0.55, 0.0, 1.0);
            }

            return inner2;
        }
    }

    private static void putQuad(
        VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float var3, float deltaZ, float deltaX2, float var6, float deltaZ2, int var8, int var9, int var10, int var11
    ) {
        buffer.vertex(positionMatrix, deltaX, var3, deltaZ).color(var8, var9, var10, var11);
        buffer.vertex(positionMatrix, deltaX2, var6, deltaZ2).color(var8, var9, var10, var11);
    }

    private static void drawInnerRibbon(VertexConsumer buffer, Matrix4f positionMatrix, Trajectories.Inner_pa inner) {
        int relLength = inner.rel.length;

        for (int j = 0; j < relLength - 1; j++) {
            int k = (int)(inner.alpha[j] * 0.3F * 255.0F);
            int l = (int)(inner.alpha[j + 1] * 0.3F * 255.0F);
            if (k > 0 || l > 0) {
                Vec3d vec = inner.rel[j];
                Vec3d vec2 = inner.rel[j + 1];
                Vec3d vec3 = inner.side[j].multiply((double)(inner.halfW[j] * 3.0F));
                Vec3d vec4 = inner.side[j + 1].multiply((double)(inner.halfW[j + 1] * 3.0F));
                putVertex(buffer, positionMatrix, vec, inner.cr, inner.cg, inner.cb, k);
                putVertex(buffer, positionMatrix, vec2, inner.cr, inner.cg, inner.cb, l);
                putVertex(buffer, positionMatrix, vec2.add(vec4), inner.cr, inner.cg, inner.cb, 0);
                putVertex(buffer, positionMatrix, vec.add(vec3), inner.cr, inner.cg, inner.cb, 0);
                putVertex(buffer, positionMatrix, vec, inner.cr, inner.cg, inner.cb, k);
                putVertex(buffer, positionMatrix, vec2, inner.cr, inner.cg, inner.cb, l);
                putVertex(buffer, positionMatrix, vec2.subtract(vec4), inner.cr, inner.cg, inner.cb, 0);
                putVertex(buffer, positionMatrix, vec.subtract(vec3), inner.cr, inner.cg, inner.cb, 0);
            }
        }
    }

    private void drawImpactOutline(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Trajectories.Inner_qn inner) {
        float indicatorSize = this.indicatorSize.getValue();
        if (!(indicatorSize <= 0.01F)) {
            Vec3d impact = inner.impact;
            boolean flag = inner.hitEntity instanceof LivingEntity;
            int color = flag ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(this.currentColor(), 0.6F);
            int j = flag ? ColorUtil.getColor(64, 255, 64, 200) : ColorUtil.multAlpha(color, 1.0F);
            float deltaX = (float)(impact.x - cameraPos.x);
            float f2 = (float)(impact.y - cameraPos.y) + 0.02F;
            float deltaZ = (float)(impact.z - cameraPos.z);
            int k = channel(j, 16);
            int l = channel(j, 8);
            int i1 = channel(j, 0);
            int j1 = alphaOrOpaque(j);
            float f4 = Math.max(0.15F, indicatorSize * 0.35F);
            putQuad(buffer, positionMatrix, deltaX - f4, f2, deltaZ, deltaX + f4, f2, deltaZ, k, l, i1, j1);
            putQuad(buffer, positionMatrix, deltaX, f2, deltaZ - f4, deltaX, f2, deltaZ + f4, k, l, i1, j1);
        }
    }

    private void predictHeldItem(float tickDelta, float var2) {
        ItemStack mainHandStack = mc.player.getMainHandStack();
        ItemStack offHandStack = mc.player.getOffHandStack();
        if (this.items.getValue("Ender Pearl")) {
            if (mainHandStack.isOf(Items.ENDER_PEARL)) {
                this.setTrajectory(0, this.predictFromHand(mainHandStack, tickDelta, 1.5, 0.03, false), var2);
            } else if (offHandStack.isOf(Items.ENDER_PEARL)) {
                this.setTrajectory(0, this.predictFromHand(offHandStack, tickDelta, 1.5, 0.03, true), var2);
            }
        }

        if (this.items.getValue("Arrows")) {
            if (mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.BOW) {
                float pullProgress = BowItem.getPullProgress(mc.player.getItemUseTime());
                if (pullProgress >= 0.1F) {
                    boolean flag2 = mc.player.getActiveHand() == Hand.OFF_HAND;
                    this.setTrajectory(0, this.predictFromHand(new ItemStack(Items.ARROW), tickDelta, (double)pullProgress * 3.0, 0.05, flag2), var2);
                }
            } else {
                ItemStack offHandStack2 = null;
                boolean flag = false;
                if (mainHandStack.isOf(Items.CROSSBOW)) {
                    offHandStack2 = mainHandStack;
                } else if (offHandStack.isOf(Items.CROSSBOW)) {
                    offHandStack2 = offHandStack;
                    flag = true;
                }

                if (offHandStack2 != null && isLoaded(offHandStack2)) {
                    this.setTrajectory(0, this.predictFromHand(this.loadedProjectile(offHandStack2), tickDelta, 3.15, 0.05, flag), var2);
                }
            }
        }

        if (this.items.getValue("Trident") && mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.TRIDENT) {
            int itemUseTime = mc.player.getItemUseTime();
            if (itemUseTime > 0) {
                float f1 = Math.min((float)itemUseTime / 10.0F, 1.0F);
                if (f1 < 0.1F) {
                    f1 = 0.1F;
                }

                boolean flag1 = mc.player.getActiveHand() == Hand.OFF_HAND;
                this.setTrajectory(0, this.predictFromHand(new ItemStack(Items.TRIDENT), tickDelta, 2.5 * (double)f1, 0.05, flag1), var2);
            }
        }
    }

    private Trajectories.Data_oz predictFromHand(ItemStack icon, float tickDelta, double var3, double var5, boolean var7) {
        float yaw = mc.player.getYaw(tickDelta);
        float pitch = mc.player.getPitch(tickDelta);
        double d0 = (double)(
            -MathHelper.sin((double)(yaw * (float) (Math.PI / 180.0))) * MathHelper.cos((double)(pitch * (float) (Math.PI / 180.0)))
        );
        double d1 = (double)(-MathHelper.sin((double)(pitch * (float) (Math.PI / 180.0))));
        double d2 = (double)(
            MathHelper.cos((double)(yaw * (float) (Math.PI / 180.0))) * MathHelper.cos((double)(pitch * (float) (Math.PI / 180.0)))
        );
        Vec3d velocity = new Vec3d(d0, d1, d2).normalize().multiply(var3);
        Vec3d velocity2 = mc.player.getVelocity();
        velocity = velocity.add(velocity2.x, mc.player.isOnGround() ? 0.0 : velocity2.y, velocity2.z);
        Vec3d lerpedPos = mc.player.getLerpedPos(tickDelta);
        double d3 = lerpedPos.y + (double)mc.player.getStandingEyeHeight();
        Vec3d lerpedPos2 = new Vec3d(lerpedPos.x, d3, lerpedPos.z).add(new Vec3d(d0, d1, d2).normalize().multiply(0.2));
        Trajectories.Data_oz data = this.simulate(lerpedPos2, velocity, var5, mc.player, mc.player, icon);
        if (data == null) {
            return null;
        } else {
            Vec3d vec = new Vec3d(d0, d1, d2).normalize();
            Vec3d vec2 = Vec3d.fromPolar(0.0F, yaw + 90.0F);
            if (var7) {
                vec2 = vec2.multiply(-1.0);
            }

            Vec3d vec3 = vec2.multiply(0.32).add(0.0, -0.18, 0.0).add(vec.multiply(0.25));
            List points = data.points;
            int pointCount = Math.min(10, points.size());

            for (int j = 0; j < pointCount; j++) {
                float f2 = 1.0F - (float)j / (float)pointCount;
                f2 *= f2;
                points.set(j, ((Vec3d)points.get(j)).add(vec3.multiply((double)f2)));
            }

            return data;
        }
    }

    private Trajectories.Data_oz simulate(Vec3d lerpedPos, Vec3d velocity, double var3, Entity player, Entity player2, ItemStack icon) {
        ArrayList list = new ArrayList(128);
        list.add(lerpedPos);
        double d0 = 0.25;
        double d1 = Math.pow(0.99, d0);
        double d2 = var3 * d0;

        for (int i = 0; i < 200; i++) {
            for (int j = 0; j < 4; j++) {
                Vec3d lerpedPos2 = lerpedPos.add(velocity.multiply(d0));
                BlockHitResult hit = mc.world.raycast(new RaycastContext(lerpedPos, lerpedPos2, ShapeType.COLLIDER, FluidHandling.NONE, player));
                Vec3d impact = hit.getType() == Type.BLOCK ? hit.getPos() : lerpedPos2;
                Entity hitEntity = null;
                Vec3d impact2 = null;
                double maxValue = Double.MAX_VALUE;
                Box box = new Box(lerpedPos, impact).expand(0.25);

                for (Entity otherEntity : mc.world
                    .getOtherEntities(player, box, entity -> entity instanceof LivingEntity && entity.isAlive() && entity != player2 && !entity.isSpectator())) {
                    Vec3d impact3 = (Vec3d)otherEntity.getBoundingBox().expand(0.25).raycast(lerpedPos, impact).orElse(null);
                    if (impact3 != null) {
                        double squaredDistance = impact3.squaredDistanceTo(lerpedPos);
                        if (squaredDistance < maxValue) {
                            maxValue = squaredDistance;
                            hitEntity = otherEntity;
                            impact2 = impact3;
                        }
                    }
                }

                if (hitEntity != null) {
                    list.add(impact2);
                    return new Trajectories.Data_oz(smoothPath(list), impact2, i + 1, hitEntity, icon);
                }

                if (hit.getType() == Type.BLOCK) {
                    list.add(impact);
                    return new Trajectories.Data_oz(smoothPath(list), impact, i + 1, null, icon);
                }

                list.add(lerpedPos2);
                lerpedPos = lerpedPos2;
                velocity = velocity.multiply(d1).subtract(0.0, d2, 0.0);
                if (lerpedPos2.y < (double)(mc.world.getBottomY() - 16)) {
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

        public static Trajectories.Inner_qn from(Trajectories.Data_oz data) {
            Trajectories.Inner_qn inner = new Trajectories.Inner_qn();
            inner.points = new ArrayList<>(data.points());
            inner.impact = data.impact();
            inner.ticks = data.ticks();
            inner.hitEntity = data.hitEntity();
            inner.icon = data.icon().copy();
            return inner;
        }

        private static List<Vec3d> resample(List<Vec3d> points, int pointCount) {
            if (points.isEmpty()) {
                return new ArrayList<>();
            } else if (points.size() != 1 && pointCount > 1) {
                double d0 = 0.0;

                for (int k = 0; k + 1 < points.size(); k++) {
                    d0 += points.get(k).distanceTo(points.get(k + 1));
                }

                ArrayList list = new ArrayList(pointCount);
                list.add(points.getFirst());

                for (int j = 1; j < pointCount - 1; j++) {
                    list.add(pointAtDistance(points, d0 * (double)j / (double)(pointCount - 1)));
                }

                list.add(points.getLast());
                return list;
            } else {
                ArrayList list = new ArrayList(pointCount);
                Vec3d vec = points.getFirst();

                for (int i = 0; i < pointCount; i++) {
                    list.add(vec);
                }

                return list;
            }
        }

        private void blendPoints(List<Vec3d> points, float var2) {
            if (points.isEmpty()) {
                this.points.clear();
            } else {
                int pointCount = Math.max(this.points.size(), points.size());
                if (pointCount <= 1) {
                    this.points = new ArrayList<>(points);
                } else {
                    List list = resample(this.points, pointCount);
                    List list2 = resample(points, pointCount);
                    this.points = new ArrayList<>(pointCount);

                    for (int j = 0; j < pointCount; j++) {
                        float f = var2 * (0.15F + 0.85F * (float)j / (float)(pointCount - 1));
                        this.points.add(((Vec3d)list.get(j)).lerp((Vec3d)list2.get(j), (double)f));
                    }
                }
            }
        }

        private static Vec3d pointAtDistance(List<Vec3d> points, double var1) {
            double d0 = 0.0;

            for (int i = 0; i + 1 < points.size(); i++) {
                Vec3d vec = points.get(i);
                Vec3d vec2 = points.get(i + 1);
                double distance = vec.distanceTo(vec2);
                if (d0 + distance >= var1) {
                    double d2 = distance <= 1.0E-8 ? 0.0 : (var1 - d0) / distance;
                    return vec.lerp(vec2, d2);
                }

                d0 += distance;
            }

            return points.getLast();
        }

        public void blendToward(Trajectories.Data_oz data, float var2, float var3) {
            float f = 1.0F - (float)Math.exp((double)(-var2 * var3));
            if (this.impact.squaredDistanceTo(data.impact()) > 4096.0) {
                this.points = new ArrayList<>(data.points());
                this.impact = data.impact();
            } else {
                this.impact = this.impact.lerp(data.impact(), (double)f);
                this.blendPoints(data.points(), f);
            }

            this.ticks = data.ticks();
            this.hitEntity = data.hitEntity();
            this.icon = data.icon().copy();
        }
    }
}
