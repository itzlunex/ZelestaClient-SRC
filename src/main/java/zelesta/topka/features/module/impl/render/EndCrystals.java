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
    private static final Identifier IDENTIFIER = Identifier.ofVanilla("textures/entity/end_crystal/end_crystal.png");
    private static final RenderLayer RENDER_LAYER = RenderLayers.entityTranslucent(IDENTIFIER);
    private final Map<Vec3d, EndCrystals.Data_pp> map = new HashMap<>();
    private final List<EndCrystals.Inner_ql> list = new ArrayList<>();
    private EndCrystalEntityModel endCrystalEntityModel;

    public static EndCrystals get() {
        return Modules.get(EndCrystals.class);
    }

    private void priv_aia(EndCrystalEntityModel var1) {
        var1.base.visible = true;
        var1.outerGlass.visible = this.parts.getValue("Outer glass");
        var1.innerGlass.visible = this.parts.getValue("Inner glass");
        var1.cube.visible = this.parts.getValue("Cube");
    }

    private void priv_bia(EndCrystalEntityModel var1) {
        var1.base.visible = true;
        var1.outerGlass.visible = true;
        var1.innerGlass.visible = true;
        var1.cube.visible = true;
    }

    public int resolveColor() {
        String s = this.colorMode.getValue();

        int i = switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.crystalColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
        return 0xFF000000 | i & 16777215;
    }

    public void checkRemovedEntity(int var1) {
        if (mc.world != null && mc.world.getEntityById(var1) instanceof EndCrystalEntity endcrystalentity) {
            Vec3d vec3d1 = endcrystalentity.getEntityPos();
            Vec3d vec3d = null;
            EndCrystals.Data_pp endcrystals$data_pp = null;
            double d0 = 0.1;

            for (Entry entry : this.map.entrySet()) {
                double d1 = ((Vec3d)entry.getKey()).squaredDistanceTo(vec3d1);
                if (d1 < d0) {
                    d0 = d1;
                    vec3d = (Vec3d)entry.getKey();
                    endcrystals$data_pp = (EndCrystals.Data_pp)entry.getValue();
                }
            }

            if (vec3d != null && endcrystals$data_pp != null) {
                int i = (int)(600.0F / this.breakDuration.getValue());
                this.list.add(new EndCrystals.Inner_ql(vec3d, endcrystals$data_pp.yaw(), endcrystals$data_pp.originY(), i));
                this.map.remove(vec3d);
            }
        }
    }

    public void clearTracking() {
        this.map.clear();
        this.list.clear();
    }

    public void renderCrystal(EndCrystalEntityRenderState var1, MatrixStack var2, EndCrystalEntityModel var3) {
        this.endCrystalEntityModel = var3;
        var2.push();
        var2.translate(0.0F, -0.5F + this.yOffset.getValue(), 0.0F);
        var2.translate(0.0F, 0.5F, 0.0F);
        float f = this.size.getValue();
        var2.scale(f, f, f);
        var2.translate(0.0F, -0.5F, 0.0F);
        float f1 = var1.age;
        var1.age = var1.age * this.spinSpeed.getValue();
        var3.setAngles(var1);
        var1.age = f1;
        this.map
            .put(
                new Vec3d(var1.x, var1.y, var1.z),
                new EndCrystals.Data_pp(var3.outerGlass.yaw, var3.outerGlass.originY)
            );
        Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
        int i = this.resolveColor();
        int j = this.resolveGlassColor();
        var3.base.visible = true;
        var3.outerGlass.visible = false;
        var3.innerGlass.visible = false;
        var3.cube.visible = this.parts.getValue("Cube");
        var3.render(var2, vertexconsumer, 15728880, OverlayTexture.DEFAULT_UV, i);
        var3.cube.visible = false;
        var3.base.visible = false;
        var3.outerGlass.visible = this.parts.getValue("Outer glass");
        var3.innerGlass.visible = this.parts.getValue("Inner glass");
        var3.render(var2, vertexconsumer, 15728880, OverlayTexture.DEFAULT_UV, j);
        this.priv_bia(var3);
        immediate.draw();
        var2.pop();
    }

    public int resolveGlassColor() {
        return this.customGlassColor.getValue() ? 0xFF000000 | this.glassColor.getValue() & 16777215 : this.resolveColor();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.map.clear();
        this.list.clear();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (this.breakGhosts.getValue() && !this.list.isEmpty() && this.endCrystalEntityModel != null) {
            if (mc.player != null && mc.world != null) {
                long i = System.currentTimeMillis();
                this.list.removeIf(var2x -> var2x.isFinished(i));
                if (!this.list.isEmpty()) {
                    Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                    MatrixStack matrixstack = var1.getMatrixStack();
                    Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
                    VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
                    EndCrystalEntityModel endcrystalentitymodel = this.endCrystalEntityModel;
                    int j = this.resolveColor();

                    for (EndCrystals.Inner_ql endcrystals$inner_ql : this.list) {
                        float f = endcrystals$inner_ql.progress(i);
                        float f1 = 1.0F - f;
                        float f2 = this.size.getValue() * (1.0F + this.breakScale.getValue() * f);
                        matrixstack.push();
                        Vec3d vec3d1 = endcrystals$inner_ql.pos.subtract(vec3d);
                        matrixstack.translate(vec3d1.x, vec3d1.y, vec3d1.z);
                        matrixstack.translate(0.0F, -0.5F + this.yOffset.getValue(), 0.0F);
                        matrixstack.translate(0.0F, 0.5F, 0.0F);
                        matrixstack.scale(f2, f2, f2);
                        matrixstack.translate(0.0F, -0.5F, 0.0F);
                        endcrystalentitymodel.outerGlass.yaw = endcrystals$inner_ql.yaw;
                        endcrystalentitymodel.outerGlass.originY = endcrystals$inner_ql.originY;
                        this.priv_aia(endcrystalentitymodel);
                        endcrystalentitymodel.render(matrixstack, vertexconsumer, 15728880, OverlayTexture.DEFAULT_UV, ColorUtil.replAlpha(j, f1));
                        this.priv_bia(endcrystalentitymodel);
                        matrixstack.pop();
                    }

                    immediate.draw();
                }
            } else {
                this.list.clear();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map.clear();
        this.list.clear();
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

        public Inner_ql(Vec3d var1, float var2, float var3, int var4) {
            this.pos = var1;
            this.yaw = var2;
            this.originY = var3;
            this.start = System.currentTimeMillis();
            this.durationMs = Math.max(50, var4);
        }

        public float progress(long var1) {
            return MathHelper.clamp((float)(var1 - this.start) / (float)this.durationMs, 0.0F, 1.0F);
        }

        public boolean isFinished(long var1) {
            return this.progress(var1) >= 1.0F;
        }
    }
}
