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
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.mode.is("Sneak") && mc.player != null && mc.world != null && mc.player.isOnGround() && !mc.player.isSneaking()) {
            Vec3d velocity = mc.player.getVelocity();
            double d0 = velocity.x != 0.0
                ? velocity.x
                : (mc.player.forwardSpeed > 0.0F ? -Math.sin(Math.toRadians((double)mc.player.getYaw())) * 0.2 : 0.0);
            double d1 = velocity.z != 0.0
                ? velocity.z
                : (mc.player.forwardSpeed > 0.0F ? Math.cos(Math.toRadians((double)mc.player.getYaw())) * 0.2 : 0.0);
            if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(d0, -1.0, d1))) {
                PlayerInput input = moveInputEvent.getInput();
                moveInputEvent.setInput(
                    new PlayerInput(
                        input.forward(),
                        input.backward(),
                        input.left(),
                        input.right(),
                        input.jump(),
                        true,
                        input.sprint()
                    )
                );
            }
        }
    }

    public static void clampToLedge(MoveEvent moveEvent) {
        if (mc.player != null && mc.world != null && mc.player.isOnGround() && !mc.player.isSneaking()) {
            Vec3d movement = moveEvent.getMovement();
            double x = movement.x;
            double z = movement.z;
            if (x != 0.0 || z != 0.0) {
                while (x != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(x, -1.0, 0.0))) {
                    if (x < 0.05 && x >= -0.05) {
                        x = 0.0;
                    } else if (x > 0.0) {
                        x -= 0.05;
                    } else {
                        x += 0.05;
                    }
                }

                while (z != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, -1.0, z))) {
                    if (z < 0.05 && z >= -0.05) {
                        z = 0.0;
                    } else if (z > 0.0) {
                        z -= 0.05;
                    } else {
                        z += 0.05;
                    }
                }

                while (x != 0.0 && z != 0.0 && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(x, -1.0, z))) {
                    x = x < 0.05 && x >= -0.05 ? 0.0 : (x > 0.0 ? x - 0.05 : x + 0.05);
                    z = z < 0.05 && z >= -0.05 ? 0.0 : (z > 0.0 ? z - 0.05 : z + 0.05);
                }

                moveEvent.setMovement(new Vec3d(x, movement.y, z));
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        clampToLedge(moveEvent);
    }
}
