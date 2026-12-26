package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlassBlockScene;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Block Highlight",
    desc = "Crosshair block label",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class BlockHighlight extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Both", "Highlight", "Name");
    public final ModeSetting style = new ModeSetting(this, "Style", "Classic", "Smoke", "Glass").setVisible(() -> !this.mode.is("Name"));
    public final BooleanSetting entityHitbox = new BooleanSetting(this, "Entity Hitbox", false).setVisible(() -> !this.mode.is("Name"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom").setVisible(() -> !this.mode.is("Name"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> !this.mode.is("Name") && this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -10040065)
        .setVisible(() -> !this.mode.is("Name") && this.colorMode.is("Custom"));
    public final BooleanSetting fill = new BooleanSetting(this, "Fill", true).setVisible(() -> !this.mode.is("Name") && this.style.is("Classic"));
    public final NumberSetting fillOpacity = new NumberSetting(this, "Fill opacity", 0.2F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Classic") && this.fill.getValue());
    public final ModeSetting fillStyle = new ModeSetting(this, "Fill style", "Solid", "Pulse", "Rainbow")
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Classic") && this.fill.getValue());
    public final NumberSetting waveSpeed = new NumberSetting(this, "Wave speed", 1.5F, 0.2F, 5.0F, 0.1F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Classic") && this.fill.getValue() && !this.fillStyle.is("Solid"));
    public final BooleanSetting smoothTransition = new BooleanSetting(this, "Smooth transition", true).setVisible(() -> !this.mode.is("Name"));
    public final NumberSetting transitionSpeed = new NumberSetting(this, "Transition speed", 16.0F, 1.0F, 30.0F, 1.0F)
        .setVisible(() -> !this.mode.is("Name") && this.smoothTransition.getValue());
    public final NumberSetting smokeAlpha = new NumberSetting(this, "Smoke Alpha", 175.0F, 15.0F, 255.0F, 5.0F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Smoke"));
    public final NumberSetting smokeSpeed = new NumberSetting(this, "Smoke Speed", 0.45F, 0.05F, 2.0F, 0.05F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Smoke"));
    public final NumberSetting smokeScale = new NumberSetting(this, "Smoke Scale", 0.55F, 0.2F, 1.5F, 0.05F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Smoke"));
    public final NumberSetting glassBlur = new NumberSetting(this, "Blur strength", 2.5F, 0.0F, 5.0F, 0.1F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Glass"));
    public final NumberSetting glassTint = new NumberSetting(this, "Tint strength", 0.2F, 0.0F, 0.5F, 0.01F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Glass"));
    public final NumberSetting glassGlow = new NumberSetting(this, "Glow strength", 0.2F, 0.0F, 1.0F, 0.01F)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Glass"));
    public final BooleanSetting glassShimmer = new BooleanSetting(this, "Shimmer", true)
        .setVisible(() -> !this.mode.is("Name") && this.style.is("Glass") && this.glassGlow.getValue() > 0.0F);
    private final List<Box> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private BlockPos blockPos;
    private Box box;
    private Box box2;
    private Box box3;
    private long longValue;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "glass_block_mask"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "glass_block_mask", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(4096).build()
    );

    public static BlockHighlight get() {
        return Modules.get(BlockHighlight.class);
    }

    private void priv_yhn(RenderEvent var1, Box var2) {
        int i = this.priv_aho();
        if (this.style.is("Glass")) {
            this.priv_aahn(var1, i);
        } else {
            GlassBlockScene.getInstance().setEnabled(false);
            if (this.style.is("Smoke")) {
                float f3 = (float)System.currentTimeMillis() / 1000.0F * this.smokeSpeed.getValue();
                float f4 = this.smokeScale.getValue();
                int j = this.smokeAlpha.getValue().intValue();
                float f5 = 0.04F * f4 * (float)Math.sin((double)f3 * 3.5);
                Box boxx = var2.expand(0.02 * (double)f4 + (double)f5);
                BoxPipeline.draw(var1, this.bufferAllocator, boxx, i, true, true, true, 0.6F * f4, 2.2F, j / 3, j);
                float f6 = 0.02F * f4 * (float)Math.cos((double)f3 * 2.8);
                Box box1 = var2.expand(-0.01 * (double)f4 + (double)f6);
                BoxPipeline.draw(var1, this.bufferAllocator, box1, i, true, false, false, 0.3F, 1.0F, j / 4, 0);
            } else {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrixstack = var1.getMatrixStack();
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                float f = this.fillOpacity.getValue();
                if (this.fill.getValue() && !this.fillStyle.is("Solid")) {
                    float f1 = (float)System.currentTimeMillis() / 1000.0F * this.waveSpeed.getValue();
                    float f2 = 0.5F + 0.5F * (float)Math.sin((double)f1 * Math.PI * 2.0);
                    f *= 0.35F + 0.65F * f2;
                    if (this.fillStyle.is("Rainbow") && !this.colorMode.is("Rainbow")) {
                        i = Color.getHSBColor(f1 * 0.35F % 1.0F, 0.75F, 1.0F).getRGB();
                    }
                }

                int[] aint = new int[]{i, i, i, i};
                if (this.fill.getValue()) {
                    EntityEsp.drawBoxFill(
                        immediate.getBuffer(EntityEsp.BOX_FILL_LAYER),
                        matrix4f,
                        var2.minX - vec3d.x,
                        var2.minY - vec3d.y,
                        var2.minZ - vec3d.z,
                        var2.maxX - vec3d.x,
                        var2.maxY - vec3d.y,
                        var2.maxZ - vec3d.z,
                        aint,
                        (int)(f * 255.0F)
                    );
                }

                EntityEsp.drawBoxOutline(
                    immediate.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    matrix4f,
                    var2.minX - vec3d.x,
                    var2.minY - vec3d.y,
                    var2.minZ - vec3d.z,
                    var2.maxX - vec3d.x,
                    var2.maxY - vec3d.y,
                    var2.maxZ - vec3d.z,
                    aint,
                    220,
                    1000000.0,
                    0.0
                );
                immediate.draw();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        GlassBlockScene.getInstance().invalidate();
        this.blockPos = null;
        this.box = null;
        this.longValue = 0L;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (!this.mode.is("Name") && mc.player != null && mc.world != null) {
            if (this.entityHitbox.getValue() && mc.crosshairTarget instanceof EntityHitResult entityhitresult) {
                Box box1 = entityhitresult.getEntity().getBoundingBox();
                this.list.clear();
                this.list.add(box1);
                this.priv_yhn(var1, box1);
            } else if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
                BlockPos blockpos = blockhitresult.getBlockPos();
                VoxelShape voxelshape = mc.world.getBlockState(blockpos).getOutlineShape(mc.world, blockpos);
                if (!voxelshape.isEmpty()) {
                    Box boxx = voxelshape.getBoundingBox().offset(blockpos);
                    if (!(boxx.maxX < boxx.minX) && !(boxx.maxY < boxx.minY) && !(boxx.maxZ < boxx.minZ)) {
                        if (!blockpos.equals(this.blockPos)) {
                            this.blockPos = blockpos;
                            if (this.smoothTransition.getValue() && this.box != null) {
                                this.box2 = this.box;
                                this.box3 = boxx;
                                this.longValue = System.currentTimeMillis();
                            } else {
                                this.box = boxx;
                                this.longValue = 0L;
                            }
                        }

                        if (this.longValue > 0L) {
                            float f = 1500.0F / this.transitionSpeed.getValue();
                            float f1 = MathHelper.clamp((float)(System.currentTimeMillis() - this.longValue) / f, 0.0F, 1.0F);
                            if (f1 >= 1.0F) {
                                this.box = this.box3;
                                this.longValue = 0L;
                            } else {
                                float f2 = 1.0F - (1.0F - f1) * (1.0F - f1);
                                this.box = priv_bho(this.box2, this.box3, f2);
                            }
                        } else {
                            this.box = boxx;
                        }

                        this.list.clear();
                        if (this.longValue > 0L) {
                            this.list.add(this.box);
                        } else {
                            for (Box box2x : voxelshape.getBoundingBoxes()) {
                                this.list.add(box2x.offset(blockpos));
                            }
                        }

                        this.priv_yhn(var1, this.box);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (!this.mode.is("Highlight")
            && mc.player != null
            && mc.world != null
            && mc.crosshairTarget instanceof BlockHitResult blockhitresult
            && blockhitresult.getType() == Type.BLOCK) {
            BlockPos blockpos = blockhitresult.getBlockPos();
            double d0 = (double)blockpos.getX() + 0.5 - mc.player.getX();
            double d1 = (double)blockpos.getY() + 0.5 - mc.player.getY();
            double d2 = (double)blockpos.getZ() + 0.5 - mc.player.getZ();
            if (!(d0 * d0 + d1 * d1 + d2 * d2 > 36.0) && mc.world.getBlockState(blockpos).getBlock() != Blocks.WATER) {
                Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(
                    new Vec3d((double)blockpos.getX() + 0.5, (double)blockpos.getY() + 0.7, (double)blockpos.getZ() + 0.5)
                );
                if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                    String s = mc.world.getBlockState(blockpos).getBlock().getName().getString();
                    float f = 12.0F;
                    float f1 = FontRegistry.sf_medium.getWidth(s, f);
                    float f2 = (float)vec3d.x - f1 / 2.0F;
                    float f3 = (float)vec3d.y;
                    FontRegistry.sf_medium.draw(s, f2, f3, f, -1);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        GlassBlockScene.getInstance().setEnabled(false);
        this.blockPos = null;
        this.box = null;
        this.longValue = 0L;
    }

    @Override
    public void onEnable() {
        GlassBlockScene.getInstance().invalidate();
    }

    private void priv_aahn(RenderEvent var1, int var2) {
        GlassBlockScene glassblockscene = GlassBlockScene.getInstance();
        glassblockscene.setEnabled(true);
        float f = this.glassBlur.getValue();
        glassblockscene.setBlurEnabled(f > 0.0F);
        glassblockscene.setBlurRadius(Math.max(1.0F, f));
        glassblockscene.setBlurIterations(3);
        glassblockscene.setSaturation(0.0F);
        glassblockscene.setReflect(true);
        glassblockscene.setTintColor(var2);
        glassblockscene.setTintIntensity(this.glassTint.getValue());
        float f1 = this.glassGlow.getValue();
        glassblockscene.setOutlineEnabled(f1 > 0.0F);
        if (f1 > 0.0F) {
            glassblockscene.setOutlineGlowStrength(f1 * 20.0F);
            glassblockscene.setOutlineColor(var2);
            glassblockscene.setShimmerEnabled(this.glassShimmer.getValue());
            glassblockscene.setShimmerWidth(0.04F);
            glassblockscene.setShimmerPeriodSec(5.0F);
        }

        if (!this.list.isEmpty() && glassblockscene.captureSceneBeforeBlock()) {
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();

            for (Box boxx : this.list) {
                priv_bbhn(vertexconsumer, matrix4f, boxx.offset(-vec3d.x, -vec3d.y, -vec3d.z));
            }

            immediate.draw();
            glassblockscene.captureSceneAfterBlock();
            glassblockscene.renderGlassEffect();
        }
    }

    private static void priv_bbhn(VertexConsumer var0, Matrix4f var1, Box var2) {
        float f = (float)var2.minX;
        float f1 = (float)var2.maxX;
        float f2 = (float)var2.minY;
        float f3 = (float)var2.maxY;
        float f4 = (float)var2.minZ;
        float f5 = (float)var2.maxZ;
        float[][] afloat = new float[][]{
            {f, f2, f4, f1, f2, f4, f1, f2, f5, f, f2, f5},
            {f, f3, f4, f, f3, f5, f1, f3, f5, f1, f3, f4},
            {f, f2, f5, f1, f2, f5, f1, f3, f5, f, f3, f5},
            {f1, f2, f4, f, f2, f4, f, f3, f4, f1, f3, f4},
            {f, f2, f4, f, f2, f5, f, f3, f5, f, f3, f4},
            {f1, f2, f5, f1, f2, f4, f1, f3, f4, f1, f3, f5}
        };

        for (float[] afloat1 : afloat) {
            for (int b0 = 0; b0 < 12; b0 += 3) {
                var0.vertex(var1, afloat1[b0], afloat1[b0 + 1], afloat1[b0 + 2]).color(-1);
            }
        }
    }

    private static Box priv_bho(Box var0, Box var1, float var2) {
        return new Box(
            MathHelper.lerp((double)var2, var0.minX, var1.minX),
            MathHelper.lerp((double)var2, var0.minY, var1.minY),
            MathHelper.lerp((double)var2, var0.minZ, var1.minZ),
            MathHelper.lerp((double)var2, var0.maxX, var1.maxX),
            MathHelper.lerp((double)var2, var0.maxY, var1.maxY),
            MathHelper.lerp((double)var2, var0.maxZ, var1.maxZ)
        );
    }

    private int priv_aho() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }
}
