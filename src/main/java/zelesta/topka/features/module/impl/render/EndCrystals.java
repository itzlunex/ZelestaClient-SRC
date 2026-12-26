package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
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
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "End Crystals",
    desc = "Custom end crystals",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class EndCrystals extends Module {
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting crystalColor = new ColorSetting(this, "Crystal color", -6565633).setVisible(() -> this.colorMode.is("Custom"));
    public final BooleanSetting customGlassColor = new BooleanSetting(this, "Separate glass color", false);
    public final ColorSetting glassColor = new ColorSetting(this, "Glass color", -1).setVisible(this.customGlassColor::getValue);
    public final BooleanSetting outerGlass = new BooleanSetting(this, "Outer glass", true);
    public final BooleanSetting innerGlass = new BooleanSetting(this, "Inner glass", true);
    public final BooleanSetting cube = new BooleanSetting(this, "Cube", true);
    public final MultiModeSetting parts = new MultiModeSetting(this, "Parts", this.outerGlass, this.innerGlass, this.cube);
    public final NumberSetting yOffset = new NumberSetting(this, "Y offset", 0.0F, -2.0F, 2.0F, 0.05F);
    public final NumberSetting size = new NumberSetting(this, "Size", 2.0F, 0.5F, 3.0F, 0.05F);
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.0F, 0.1F, 3.0F, 0.05F);
    public final BooleanSetting breakGhosts = new BooleanSetting(this, "Break ghosts", true);
    public final NumberSetting breakDuration = new NumberSetting(this, "Break duration", 1.0F, 0.1F, 3.0F, 0.05F).setVisible(this.breakGhosts::getValue);
    public final NumberSetting breakScale = new NumberSetting(this, "Break scale", 0.5F, 0.0F, 2.0F, 0.05F).setVisible(this.breakGhosts::getValue);
    private static final Identifier END_CRYSTAL = Identifier.ofVanilla("textures/entity/end_crystal/end_crystal.png");
    private static final RenderLayer RENDER_LAYER_3 = RenderLayers.entityTranslucent(END_CRYSTAL);
    private final Map<Vec3d, EndCrystals.Data_pp> map23 = new HashMap<>();
    private final List<EndCrystals.Inner_ql> list15 = new ArrayList<>();
    private EndCrystalEntityModel model;

    public static EndCrystals get() {
        return Modules.get(EndCrystals.class);
    }

    private void applyPartVisibility(EndCrystalEntityModel model) {
        model.base.visible = true;
        model.outerGlass.visible = this.parts.getValue("Outer glass");
        model.innerGlass.visible = this.parts.getValue("Inner glass");
        model.cube.visible = this.parts.getValue("Cube");
    }

    private void restorePartVisibility(EndCrystalEntityModel model) {
        model.base.visible = true;
        model.outerGlass.visible = true;
        model.innerGlass.visible = true;
        model.cube.visible = true;
    }

    public int resolveColor() {
        String colorMode = this.colorMode.getValue();

        int i = switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.crystalColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
        return 0xFF000000 | i & 16777215;
    }

    public void checkRemovedEntity(int var1) {
        if (mc.world != null && mc.world.getEntityById(var1) instanceof EndCrystalEntity endCrystalEntity) {
            Vec3d entityPos = endCrystalEntity.getEntityPos();
            Vec3d pos = null;
            EndCrystals.Data_pp data = null;
            double squaredDistance = 0.1;

            for (Entry entry : this.map23.entrySet()) {
                double squaredDistance2 = ((Vec3d)entry.getKey()).squaredDistanceTo(entityPos);
                if (squaredDistance2 < squaredDistance) {
                    squaredDistance = squaredDistance2;
                    pos = (Vec3d)entry.getKey();
                    data = (EndCrystals.Data_pp)entry.getValue();
                }
            }

            if (pos != null && data != null) {
                int i = (int)(600.0F / this.breakDuration.getValue());
                this.list15.add(new EndCrystals.Inner_ql(pos, data.yaw(), data.originY(), i));
                this.map23.remove(pos);
            }
        }
    }

    public void clearTracking() {
        this.map23.clear();
        this.list15.clear();
    }

    public void renderCrystal(EndCrystalEntityRenderState endCrystalEntityRenderState, MatrixStack matrices, EndCrystalEntityModel model) {
        this.model = model;
        matrices.push();
        matrices.translate(0.0F, -0.5F + this.yOffset.getValue(), 0.0F);
        matrices.translate(0.0F, 0.5F, 0.0F);
        float size = this.size.getValue();
        matrices.scale(size, size, size);
        matrices.translate(0.0F, -0.5F, 0.0F);
        float age = endCrystalEntityRenderState.age;
        endCrystalEntityRenderState.age = endCrystalEntityRenderState.age * this.spinSpeed.getValue();
        model.setAngles(endCrystalEntityRenderState);
        endCrystalEntityRenderState.age = age;
        this.map23
            .put(
                new Vec3d(endCrystalEntityRenderState.x, endCrystalEntityRenderState.y, endCrystalEntityRenderState.z),
                new EndCrystals.Data_pp(model.outerGlass.yaw, model.outerGlass.originY)
            );
        Immediate entityVertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = entityVertexConsumers.getBuffer(RENDER_LAYER_3);
        int color = this.resolveColor();
        int glassColor = this.resolveGlassColor();
        model.base.visible = true;
        model.outerGlass.visible = false;
        model.innerGlass.visible = false;
        model.cube.visible = this.parts.getValue("Cube");
        model.render(matrices, buffer, 15728880, OverlayTexture.DEFAULT_UV, color);
        model.cube.visible = false;
        model.base.visible = false;
        model.outerGlass.visible = this.parts.getValue("Outer glass");
        model.innerGlass.visible = this.parts.getValue("Inner glass");
        model.render(matrices, buffer, 15728880, OverlayTexture.DEFAULT_UV, glassColor);
        this.restorePartVisibility(model);
        entityVertexConsumers.draw();
        matrices.pop();
    }

    public int resolveGlassColor() {
        return this.customGlassColor.getValue() ? 0xFF000000 | this.glassColor.getValue() & 16777215 : this.resolveColor();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.map23.clear();
        this.list15.clear();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (this.breakGhosts.getValue() && !this.list15.isEmpty() && this.model != null) {
            if (mc.player != null && mc.world != null) {
                long now = System.currentTimeMillis();
                this.list15.removeIf(inner -> inner.isFinished(now));
                if (!this.list15.isEmpty()) {
                    Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                    MatrixStack matrixStack = renderEvent.getMatrixStack();
                    Immediate entityVertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
                    VertexConsumer buffer = entityVertexConsumers.getBuffer(RENDER_LAYER_3);
                    EndCrystalEntityModel model = this.model;
                    int color = this.resolveColor();

                    for (EndCrystals.Inner_ql inner : this.list15) {
                        float f = inner.progress(now);
                        float alpha = 1.0F - f;
                        float f2 = this.size.getValue() * (1.0F + this.breakScale.getValue() * f);
                        matrixStack.push();
                        Vec3d vec = inner.pos.subtract(cameraPos);
                        matrixStack.translate(vec.x, vec.y, vec.z);
                        matrixStack.translate(0.0F, -0.5F + this.yOffset.getValue(), 0.0F);
                        matrixStack.translate(0.0F, 0.5F, 0.0F);
                        matrixStack.scale(f2, f2, f2);
                        matrixStack.translate(0.0F, -0.5F, 0.0F);
                        model.outerGlass.yaw = inner.yaw;
                        model.outerGlass.originY = inner.originY;
                        this.applyPartVisibility(model);
                        model.render(matrixStack, buffer, 15728880, OverlayTexture.DEFAULT_UV, ColorUtil.replAlpha(color, alpha));
                        this.restorePartVisibility(model);
                        matrixStack.pop();
                    }

                    entityVertexConsumers.draw();
                }
            } else {
                this.list15.clear();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map23.clear();
        this.list15.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pp(float yaw, float originY) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ql {
        public final Vec3d pos;
        public final float yaw;
        public final float originY;
        public final long start;
        public final int durationMs;

        public Inner_ql(Vec3d pos, float yaw, float originY, int var4) {
            this.pos = pos;
            this.yaw = yaw;
            this.originY = originY;
            this.start = System.currentTimeMillis();
            this.durationMs = Math.max(50, var4);
        }

        public float progress(long now) {
            return MathHelper.clamp((float)(now - this.start) / (float)this.durationMs, 0.0F, 1.0F);
        }

        public boolean isFinished(long now) {
            return this.progress(now) >= 1.0F;
        }
    }
}
