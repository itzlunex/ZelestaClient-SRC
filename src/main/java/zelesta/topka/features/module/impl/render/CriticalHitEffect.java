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
    private static final Identifier TEXTURE = Identifier.of("client", "textures/particles/glow.png");
    private final NumberSetting duration = new NumberSetting(this, "Duration", 500.0F, 200.0F, 1500.0F, 50.0F);
    private final NumberSetting size = new NumberSetting(this, "Size", 2.5F, 0.5F, 5.0F, 0.1F);
    private final NumberSetting intensity = new NumberSetting(this, "Intensity", 1.0F, 0.2F, 1.0F, 0.05F);
    private final ModeSetting color = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    private final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.color.is("Rainbow"));
    private final ColorSetting color2 = new ColorSetting(this, "Color", ColorUtil.getColor(255, 215, 0)).setVisible(() -> this.color.is("Custom"));
    private final List<CriticalHitEffect.Inner_po> list12 = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator12 = new BufferAllocator(4096);

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null) {
            long now = System.currentTimeMillis();
            long duration = this.duration.getValue().longValue();
            this.list12.removeIf(inner -> now - inner.start > duration || mc.world.getEntityById(inner.entityId) == null);
        }
    }

    private boolean isCriticalHit() {
        return mc.player.fallDistance > 0.0
            && !mc.player.isOnGround()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.hasVehicle();
    }

    private int currentColor() {
        String color = this.color.getValue();

        return switch (color) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.color2.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list12.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (!this.list12.isEmpty()) {
            long now = System.currentTimeMillis();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator12);

            for (CriticalHitEffect.Inner_po inner : this.list12) {
                float f = Math.min(1.0F, (float)((now - inner.start) / this.duration.getValue().longValue()));
                if (!(f >= 1.0F)) {
                    float f1 = 1.0F - (1.0F - f) * (1.0F - f);
                    float f2 = (1.0F - f) * this.intensity.getValue();
                    int currentColor = this.currentColor();
                    int color = ColorUtil.replAlpha(currentColor, (int)(f2 * 255.0F));
                    int color2 = ColorUtil.replAlpha(currentColor, (int)(f2 * 0.45F * 255.0F));
                    float f3 = this.size.getValue() * (0.15F + 1.85F * f1);
                    float angleDegrees = f * 120.0F;
                    BillboardPipeline.draw(
                        consumers,
                        renderEvent.getMatrixStack().peek().getPositionMatrix(),
                        TEXTURE,
                        camera,
                        cameraPos,
                        inner.center,
                        f3 * 5.2F,
                        angleDegrees,
                        color2
                    );
                    BillboardPipeline.draw(
                        consumers,
                        renderEvent.getMatrixStack().peek().getPositionMatrix(),
                        TEXTURE,
                        camera,
                        cameraPos,
                        inner.center,
                        f3 * 2.0F,
                        angleDegrees,
                        color
                    );
                    BillboardPipeline.draw(
                        consumers,
                        renderEvent.getMatrixStack().peek().getPositionMatrix(),
                        TEXTURE,
                        camera,
                        cameraPos,
                        inner.center,
                        f3 * 2.0F,
                        angleDegrees + 45.0F,
                        color
                    );
                }
            }

            consumers.draw();
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null && mc.world != null && attackEvent.getTarget() instanceof LivingEntity living && this.isCriticalHit()) {
            this.list12.add(new CriticalHitEffect.Inner_po(living));
        }
    }

    @Override
    public void onDisable() {
        this.list12.clear();
        super.onDisable();
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_po {
        public final int entityId;
        public final Vec3d center;
        public final long start;

        public Inner_po(Entity entity) {
            this.entityId = entity.getId();
            this.center = entity.getEntityPos().add(0.0, (double)entity.getHeight() * 0.75, 0.0);
            this.start = System.currentTimeMillis();
        }
    }
}
