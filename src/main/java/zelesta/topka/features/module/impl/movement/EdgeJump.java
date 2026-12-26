package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.InputUtil;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Edge Jump",
    category = Category.MOVEMENT,
    desc = "Jumps at block edges"
)
@Environment(EnvType.CLIENT)
public class EdgeJump extends Module {
    private final NumberSetting lookahead = new NumberSetting(this, "Lookahead", 0.3F, 0.1F, 1.0F, 0.05F);

    public static EdgeJump get() {
        return Modules.get(EdgeJump.class);
    }

    private boolean isAtEdge() {
        Vec3d velocity = mc.player.getVelocity();
        double length = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (length < 0.03) {
            return false;
        } else {
            double d1 = (double)this.lookahead.getValue().floatValue() / length;
            Vec3d vec = mc.player.getEntityPos().add(velocity.x * d1, 0.0, velocity.z * d1);
            BlockPos pos = BlockPos.ofFloored(vec.x, mc.player.getY() - 0.6, vec.z);
            return mc.world.getBlockState(pos).isAir();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (mc.player.isOnGround() && this.isAtEdge()) {
                mc.options.jumpKey.setPressed(true);
            } else if (!mc.player.isOnGround()) {
                mc.options.jumpKey.setPressed(InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode()));
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && mc.options != null) {
            mc.options.jumpKey.setPressed(InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode()));
        }
    }
}
