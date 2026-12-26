package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;

@ModuleInfo(
    name = "Safe Walk",
    desc = "Prevents edge falls",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class SafeWalk extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Clamp", "Sneak");

    public static SafeWalk get() {
        return Modules.get(SafeWalk.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.mode.is("Sneak") && mc.player != null && mc.world != null && mc.player.isOnGround() && !mc.player.isSneaking()) {
            Vec3d vec3d = mc.player.getVelocity();
            double d0 = vec3d.x != 0.0
                ? vec3d.x
                : (mc.player.forwardSpeed > 0.0F ? -Math.sin(Math.toRadians((double)mc.player.getYaw())) * 0.2 : 0.0);
            double d1 = vec3d.z != 0.0
                ? vec3d.z
                : (mc.player.forwardSpeed > 0.0F ? Math.cos(Math.toRadians((double)mc.player.getYaw())) * 0.2 : 0.0);
            if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(d0, -1.0, d1))) {
                PlayerInput playerinput = var1.getInput();
                var1.setInput(
                    new PlayerInput(
                        playerinput.forward(),
                        playerinput.backward(),
                        playerinput.left(),
                        playerinput.right(),
                        playerinput.jump(),
                        true,
                        playerinput.sprint()
                    )
                );
            }
        }
    }

    public static void clampToLedge(MoveEvent var0) {
        if (mc.player != null && mc.world != null && mc.player.isOnGround() && !mc.player.isSneaking()) {
            Vec3d vec3d = var0.getMovement();
            double d0 = vec3d.x;
            double d1 = vec3d.z;
            if (d0 != 0.0 || d1 != 0.0) {
                while (d0 != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(d0, -1.0, 0.0))) {
                    if (d0 < 0.05 && d0 >= -0.05) {
                        d0 = 0.0;
                    } else if (d0 > 0.0) {
                        d0 -= 0.05;
                    } else {
                        d0 += 0.05;
                    }
                }

                while (d1 != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, -1.0, d1))) {
                    if (d1 < 0.05 && d1 >= -0.05) {
                        d1 = 0.0;
                    } else if (d1 > 0.0) {
                        d1 -= 0.05;
                    } else {
                        d1 += 0.05;
                    }
                }

                while (d0 != 0.0 && d1 != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(d0, -1.0, d1))) {
                    d0 = d0 < 0.05 && d0 >= -0.05 ? 0.0 : (d0 > 0.0 ? d0 - 0.05 : d0 + 0.05);
                    d1 = d1 < 0.05 && d1 >= -0.05 ? 0.0 : (d1 > 0.0 ? d1 - 0.05 : d1 + 0.05);
                }

                var0.setMovement(new Vec3d(d0, vec3d.y, d1));
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        clampToLedge(var1);
    }
}
