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
    private final List<Box> list11 = new ArrayList<>();
    private final BufferAllocator bufferAllocator11 = new BufferAllocator(16384);
    private BlockPos blockPos10;
    private Box box;
    private Box box2;
    private Box box3;
    private long lastTime26;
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

    private void renderHighlight(RenderEvent renderEvent, Box box2) {
        int currentColor = this.currentColor();
        if (this.style.is("Glass")) {
            this.renderGlass(renderEvent, currentColor);
        } else {
            GlassBlockScene.getInstance().setEnabled(false);
            if (this.style.is("Smoke")) {
                float f3 = (float)System.currentTimeMillis() / 1000.0F * this.smokeSpeed.getValue();
                float smokeScale = this.smokeScale.getValue();
                int smokeAlpha = this.smokeAlpha.getValue().intValue();
                float f5 = 0.04F * smokeScale * (float)Math.sin((double)f3 * 3.5);
                Box boxx = box2.expand(0.02 * (double)smokeScale + (double)f5);
                BoxPipeline.draw(renderEvent, this.bufferAllocator11, boxx, currentColor, true, true, true, 0.6F * smokeScale, 2.2F, smokeAlpha / 3, smokeAlpha);
                float f6 = 0.02F * smokeScale * (float)Math.cos((double)f3 * 2.8);
                Box box1 = box2.expand(-0.01 * (double)smokeScale + (double)f6);
                BoxPipeline.draw(renderEvent, this.bufferAllocator11, box1, currentColor, true, false, false, 0.3F, 1.0F, smokeAlpha / 4, 0);
            } else {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator11);
                float fillOpacity = this.fillOpacity.getValue();
                if (this.fill.getValue() && !this.fillStyle.is("Solid")) {
                    float f1 = (float)System.currentTimeMillis() / 1000.0F * this.waveSpeed.getValue();
                    float f2 = 0.5F + 0.5F * (float)Math.sin((double)f1 * Math.PI * 2.0);
                    fillOpacity *= 0.35F + 0.65F * f2;
                    if (this.fillStyle.is("Rainbow") && !this.colorMode.is("Rainbow")) {
                        currentColor = Color.getHSBColor(f1 * 0.35F % 1.0F, 0.75F, 1.0F).getRGB();
                    }
                }

                int[] colors = new int[]{currentColor, currentColor, currentColor, currentColor};
                if (this.fill.getValue()) {
                    EntityEsp.drawBoxFill(
                        consumers.getBuffer(EntityEsp.BOX_FILL_LAYER),
                        positionMatrix,
                        box2.minX - cameraPos.x,
                        box2.minY - cameraPos.y,
                        box2.minZ - cameraPos.z,
                        box2.maxX - cameraPos.x,
                        box2.maxY - cameraPos.y,
                        box2.maxZ - cameraPos.z,
                        colors,
                        (int)(fillOpacity * 255.0F)
                    );
                }

                EntityEsp.drawBoxOutline(
                    consumers.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    positionMatrix,
                    box2.minX - cameraPos.x,
                    box2.minY - cameraPos.y,
                    box2.minZ - cameraPos.z,
                    box2.maxX - cameraPos.x,
                    box2.maxY - cameraPos.y,
                    box2.maxZ - cameraPos.z,
                    colors,
                    220,
                    1000000.0,
                    0.0
                );
                consumers.draw();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        GlassBlockScene.getInstance().invalidate();
        this.blockPos10 = null;
        this.box = null;
        this.lastTime26 = 0L;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (!this.mode.is("Name") && mc.player != null && mc.world != null) {
            if (this.entityHitbox.getValue() && mc.crosshairTarget instanceof EntityHitResult entityHit) {
                Box box1 = entityHit.getEntity().getBoundingBox();
                this.list11.clear();
                this.list11.add(box1);
                this.renderHighlight(renderEvent, box1);
            } else if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
                BlockPos blockPos = hit.getBlockPos();
                VoxelShape outlineShape = mc.world.getBlockState(blockPos).getOutlineShape(mc.world, blockPos);
                if (!outlineShape.isEmpty()) {
                    Box boxx = outlineShape.getBoundingBox().offset(blockPos);
                    if (!(boxx.maxX < boxx.minX) && !(boxx.maxY < boxx.minY) && !(boxx.maxZ < boxx.minZ)) {
                        if (!blockPos.equals(this.blockPos10)) {
                            this.blockPos10 = blockPos;
                            if (this.smoothTransition.getValue() && this.box != null) {
                                this.box2 = this.box;
                                this.box3 = boxx;
                                this.lastTime26 = System.currentTimeMillis();
                            } else {
                                this.box = boxx;
                                this.lastTime26 = 0L;
                            }
                        }

                        if (this.lastTime26 > 0L) {
                            float f = 1500.0F / this.transitionSpeed.getValue();
                            float clamped = MathHelper.clamp((float)(System.currentTimeMillis() - this.lastTime26) / f, 0.0F, 1.0F);
                            if (clamped >= 1.0F) {
                                this.box = this.box3;
                                this.lastTime26 = 0L;
                            } else {
                                float f2 = 1.0F - (1.0F - clamped) * (1.0F - clamped);
                                this.box = lerpBox(this.box2, this.box3, f2);
                            }
                        } else {
                            this.box = boxx;
                        }

                        this.list11.clear();
                        if (this.lastTime26 > 0L) {
                            this.list11.add(this.box);
                        } else {
                            for (Box box2x : outlineShape.getBoundingBoxes()) {
                                this.list11.add(box2x.offset(blockPos));
                            }
                        }

                        this.renderHighlight(renderEvent, this.box);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (!this.mode.is("Highlight")
            && mc.player != null
            && mc.world != null
            && mc.crosshairTarget instanceof BlockHitResult hit
            && hit.getType() == Type.BLOCK) {
            BlockPos blockPos = hit.getBlockPos();
            double d0 = (double)blockPos.getX() + 0.5 - mc.player.getX();
            double d1 = (double)blockPos.getY() + 0.5 - mc.player.getY();
            double d2 = (double)blockPos.getZ() + 0.5 - mc.player.getZ();
            if (!(d0 * d0 + d1 * d1 + d2 * d2 > 36.0) && mc.world.getBlockState(blockPos).getBlock() != Blocks.WATER) {
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(
                    new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.7, (double)blockPos.getZ() + 0.5)
                );
                if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                    String text = mc.world.getBlockState(blockPos).getBlock().getName().getString();
                    float size = 12.0F;
                    float width = FontRegistry.sf_medium.getWidth(text, size);
                    float x = (float)vec.x - width / 2.0F;
                    float y = (float)vec.y;
                    FontRegistry.sf_medium.draw(text, x, y, size, -1);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        GlassBlockScene.getInstance().setEnabled(false);
        this.blockPos10 = null;
        this.box = null;
        this.lastTime26 = 0L;
    }

    @Override
    public void onEnable() {
        GlassBlockScene.getInstance().invalidate();
    }

    private void renderGlass(RenderEvent renderEvent, int var2) {
        GlassBlockScene glassBlockScene = GlassBlockScene.getInstance();
        glassBlockScene.setEnabled(true);
        float glassBlur = this.glassBlur.getValue();
        glassBlockScene.setBlurEnabled(glassBlur > 0.0F);
        glassBlockScene.setBlurRadius(Math.max(1.0F, glassBlur));
        glassBlockScene.setBlurIterations(3);
        glassBlockScene.setSaturation(0.0F);
        glassBlockScene.setReflect(true);
        glassBlockScene.setTintColor(var2);
        glassBlockScene.setTintIntensity(this.glassTint.getValue());
        float glassGlow = this.glassGlow.getValue();
        glassBlockScene.setOutlineEnabled(glassGlow > 0.0F);
        if (glassGlow > 0.0F) {
            glassBlockScene.setOutlineGlowStrength(glassGlow * 20.0F);
            glassBlockScene.setOutlineColor(var2);
            glassBlockScene.setShimmerEnabled(this.glassShimmer.getValue());
            glassBlockScene.setShimmerWidth(0.04F);
            glassBlockScene.setShimmerPeriodSec(5.0F);
        }

        if (!this.list11.isEmpty() && glassBlockScene.captureSceneBeforeBlock()) {
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator11);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();

            for (Box boxx : this.list11) {
                putBoxVertices(buffer, positionMatrix, boxx.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z));
            }

            consumers.draw();
            glassBlockScene.captureSceneAfterBlock();
            glassBlockScene.renderGlassEffect();
        }
    }

    private static void putBoxVertices(VertexConsumer buffer, Matrix4f positionMatrix, Box box) {
        float minX = (float)box.minX;
        float maxX = (float)box.maxX;
        float minY = (float)box.minY;
        float maxY = (float)box.maxY;
        float minZ = (float)box.minZ;
        float maxZ = (float)box.maxZ;
        float[][] afloat = new float[][]{
            {minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ},
            {minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ},
            {minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ},
            {maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ},
            {minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ},
            {maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ}
        };

        for (float[] afloat1 : afloat) {
            for (int b0 = 0; b0 < 12; b0 += 3) {
                buffer.vertex(positionMatrix, afloat1[b0], afloat1[b0 + 1], afloat1[b0 + 2]).color(-1);
            }
        }
    }

    private static Box lerpBox(Box box2, Box box3, float var2) {
        return new Box(
            MathHelper.lerp((double)var2, box2.minX, box3.minX),
            MathHelper.lerp((double)var2, box2.minY, box3.minY),
            MathHelper.lerp((double)var2, box2.minZ, box3.minZ),
            MathHelper.lerp((double)var2, box2.maxX, box3.maxX),
            MathHelper.lerp((double)var2, box2.maxY, box3.maxY),
            MathHelper.lerp((double)var2, box2.maxZ, box3.maxZ)
        );
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }
}
