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
    private static final int INT_VALUE = 32;
    public final BooleanSetting inFlight = new BooleanSetting(this, "In flight", true);
    public final BooleanSetting onSplash = new BooleanSetting(this, "On splash", true);
    public final NumberSetting range = new NumberSetting(this, "Range", 64.0F, 8.0F, 128.0F, 1.0F);
    private final Unnamed_Sbw unnamedSbw = new Unnamed_Sbw();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);

    public static PotionEffects get() {
        return Modules.get(PotionEffects.class);
    }

    public void onPotionSplash(BlockPos var1, int var2) {
        if (this.isEnabled() && this.onSplash.getValue() && mc.player != null && mc.world != null) {
            Vec3d vec3d = Vec3d.ofBottomCenter(var1).add(0.0, 0.1, 0.0);
            if (vec3d.squaredDistanceTo(mc.player.getEntityPos()) <= this.priv_djh()) {
                this.unnamedSbw.add(vec3d, var2 & 16777215);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.unnamedSbw.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            boolean flag = this.unnamedSbw.active(i) && this.onSplash.getValue();
            boolean flag1 = this.inFlight.getValue();
            if (flag || flag1) {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                if (flag) {
                    this.unnamedSbw.render(this.immediate, matrix4f, vec3d, i);
                }

                if (flag1) {
                    Vec3d vec3d1 = mc.player.getEntityPos();
                    double d0 = this.priv_djh();
                    int j = 0;

                    for (Entity entity : mc.world.getEntities()) {
                        if (entity instanceof PotionEntity) {
                            PotionEntity potionentity = (PotionEntity)entity;
                            if (!potionentity.isRemoved() && !(potionentity.getEntityPos().squaredDistanceTo(vec3d1) > d0)) {
                                Unnamed_Sbw.flight(this.immediate, matrix4f, vec3d, potionentity, var1.getTickDelta(), i);
                                if (++j >= 32) {
                                    break;
                                }
                            }
                        }
                    }
                }

                this.immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.unnamedSbw.clear();
    }

    private double priv_djh() {
        double d0 = (double)this.range.getValue().floatValue();
        return d0 * d0;
    }
}
