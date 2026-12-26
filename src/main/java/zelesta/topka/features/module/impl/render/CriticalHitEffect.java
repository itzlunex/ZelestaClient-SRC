package zelesta.topka.features.module.impl.render;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Critical Hit Effect",
    desc = "Crit hit flash effect",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class CriticalHitEffect extends Module {
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/glow.png");
    private final NumberSetting duration = new NumberSetting(this, "Duration", 500.0F, 200.0F, 1500.0F, 50.0F);
    private final NumberSetting size = new NumberSetting(this, "Size", 2.5F, 0.5F, 5.0F, 0.1F);
    private final NumberSetting intensity = new NumberSetting(this, "Intensity", 1.0F, 0.2F, 1.0F, 0.05F);
    private final ModeSetting color = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    private final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.color.is("Rainbow"));
    private final ColorSetting color2 = new ColorSetting(this, "Color", ColorUtil.getColor(255, 215, 0)).setVisible(() -> this.color.is("Custom"));
    private final List<CriticalHitEffect.Inner_po> list = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(4096);

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null) {
            long i = System.currentTimeMillis();
            long j = this.duration.getValue().longValue();
            this.list.removeIf(var4x -> i - var4x.start > j || mc.world.getEntityById(var4x.entityId) == null);
        }
    }

    private boolean priv_ehp() {
        return mc.player.fallDistance > 0.0
            && !mc.player.isOnGround()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.hasVehicle();
    }

    private int priv_xhp() {
        String s = this.color.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.color2.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (!this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);

            for (CriticalHitEffect.Inner_po criticalhiteffect$inner_po : this.list) {
                float f = Math.min(1.0F, (float)((i - criticalhiteffect$inner_po.start) / this.duration.getValue().longValue()));
                if (!(f >= 1.0F)) {
                    float f1 = 1.0F - (1.0F - f) * (1.0F - f);
                    float f2 = (1.0F - f) * this.intensity.getValue();
                    int j = this.priv_xhp();
                    int k = ColorUtil.replAlpha(j, (int)(f2 * 255.0F));
                    int l = ColorUtil.replAlpha(j, (int)(f2 * 0.45F * 255.0F));
                    float f3 = this.size.getValue() * (0.15F + 1.85F * f1);
                    float f4 = f * 120.0F;
                    BillboardPipeline.draw(
                        immediate,
                        var1.getMatrixStack().peek().getPositionMatrix(),
                        IDENTIFIER,
                        camera,
                        vec3d,
                        criticalhiteffect$inner_po.center,
                        f3 * 5.2F,
                        f4,
                        l
                    );
                    BillboardPipeline.draw(
                        immediate,
                        var1.getMatrixStack().peek().getPositionMatrix(),
                        IDENTIFIER,
                        camera,
                        vec3d,
                        criticalhiteffect$inner_po.center,
                        f3 * 2.0F,
                        f4,
                        k
                    );
                    BillboardPipeline.draw(
                        immediate,
                        var1.getMatrixStack().peek().getPositionMatrix(),
                        IDENTIFIER,
                        camera,
                        vec3d,
                        criticalhiteffect$inner_po.center,
                        f3 * 2.0F,
                        f4 + 45.0F,
                        k
                    );
                }
            }

            immediate.draw();
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null && mc.world != null && var1.getTarget() instanceof LivingEntity livingentity && this.priv_ehp()) {
            this.list.add(new CriticalHitEffect.Inner_po(livingentity));
        }
    }

    @Override
    public void onDisable() {
        this.list.clear();
        super.onDisable();
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_po {
        public final int entityId;
        public final Vec3d center;
        public final long start;

        public Inner_po(Entity var1) {
            this.entityId = var1.getId();
            this.center = var1.getEntityPos().add(0.0, (double)var1.getHeight() * 0.75, 0.0);
            this.start = System.currentTimeMillis();
        }
    }
}
