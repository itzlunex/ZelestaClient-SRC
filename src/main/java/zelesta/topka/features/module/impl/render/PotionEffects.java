package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.unsorted.Unnamed_Sbw;

@ModuleInfo(
    name = "Potion Effects",
    desc = "Fancy potion trails",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public final class PotionEffects extends Module {
    private static final int INT_VALUE_157 = 32;
    public final BooleanSetting inFlight = new BooleanSetting(this, "In flight", true);
    public final BooleanSetting onSplash = new BooleanSetting(this, "On splash", true);
    public final NumberSetting range = new NumberSetting(this, "Range", 64.0F, 8.0F, 128.0F, 1.0F);
    private final Unnamed_Sbw unnamedSbw = new Unnamed_Sbw();
    private final BufferAllocator bufferAllocator37 = new BufferAllocator(65536);
    private final Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator37);

    public static PotionEffects get() {
        return Modules.get(PotionEffects.class);
    }

    public void onPotionSplash(BlockPos pos, int var2) {
        if (this.isEnabled() && this.onSplash.getValue() && mc.player != null && mc.world != null) {
            Vec3d center = Vec3d.ofBottomCenter(pos).add(0.0, 0.1, 0.0);
            if (center.squaredDistanceTo(mc.player.getEntityPos()) <= this.rangeSquared()) {
                this.unnamedSbw.add(center, var2 & 16777215);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.unnamedSbw.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            boolean flag = this.unnamedSbw.active(now) && this.onSplash.getValue();
            boolean inFlight = this.inFlight.getValue();
            if (flag || inFlight) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                if (flag) {
                    this.unnamedSbw.render(this.consumers, positionMatrix, cameraPos, now);
                }

                if (inFlight) {
                    Vec3d entityPos = mc.player.getEntityPos();
                    double rangeSquared = this.rangeSquared();
                    int j = 0;

                    for (Entity entity : mc.world.getEntities()) {
                        if (entity instanceof PotionEntity) {
                            PotionEntity entity2 = (PotionEntity)entity;
                            if (!entity2.isRemoved() && !(entity2.getEntityPos().squaredDistanceTo(entityPos) > rangeSquared)) {
                                Unnamed_Sbw.flight(this.consumers, positionMatrix, cameraPos, entity2, renderEvent.getTickDelta(), now);
                                if (++j >= 32) {
                                    break;
                                }
                            }
                        }
                    }
                }

                this.consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.unnamedSbw.clear();
    }

    private double rangeSquared() {
        double range = (double)this.range.getValue().floatValue();
        return range * range;
    }
}
