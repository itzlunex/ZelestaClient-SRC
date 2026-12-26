package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Anti Void",
    category = Category.MOVEMENT,
    desc = "Stops you from falling into the void"
)
@Environment(EnvType.CLIENT)
public class AntiVoid extends Module {
    private static final double DOUBLE_VALUE_61 = -0.06;
    private static final double DOUBLE_VALUE_62 = -0.04;
    private static final double DOUBLE_VALUE_63 = 5.0;
    private static final int INT_VALUE_48 = 20;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Freeze", "Setback", "Glide");
    private final NumberSetting fallDistance = new NumberSetting(this, "Fall distance", 5.0F, 2.0F, 20.0F, 1.0F);
    private boolean flag45;
    private int intValue34;
    private double negativeInfinity = Double.NEGATIVE_INFINITY;

    public static AntiVoid get() {
        return Modules.get(AntiVoid.class);
    }

    private boolean isAboveVoid() {
        Box box = mc.player.getBoundingBox();
        return mc.world.isSpaceEmpty(mc.player, box.withMinY(Math.min(box.minY, (double)mc.world.getBottomY())));
    }

    private boolean isFalling() {
        return !mc.player.isOnGround()
            && !mc.player.getAbilities().flying
            && !mc.player.isGliding()
            && !mc.player.hasVehicle()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.isCreative()
            && !mc.player.isSpectator();
    }

    private void resetState() {
        this.flag45 = false;
        this.intValue34 = 0;
        this.negativeInfinity = Double.NEGATIVE_INFINITY;
    }

    private void applyMovement(MoveEvent moveEvent, Vec3d movement) {
        moveEvent.setMovement(movement);
        mc.player.setVelocity(movement);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (mc.player != null && mc.world != null) {
            if (!this.isFalling()) {
                this.resetState();
            } else {
                this.negativeInfinity = Math.max(this.negativeInfinity, mc.player.getY());
                boolean flagx = this.negativeInfinity - mc.player.getY() >= (double)this.fallDistance.getValue().floatValue();
                if ((this.flag45 || flagx) && this.isAboveVoid()) {
                    if (!this.flag45) {
                        if (moveEvent.getMovement().y >= 0.0) {
                            return;
                        }

                        this.flag45 = true;
                        this.intValue34 = 0;
                    }

                    Vec3d movement = moveEvent.getMovement();
                    if (this.mode.is("Glide")) {
                        this.applyMovement(moveEvent, new Vec3d(movement.x, Math.max(movement.y, -0.06), movement.z));
                    } else {
                        if (this.mode.is("Setback") && this.intValue34 % 20 == 0) {
                            mc.player
                                .networkHandler
                                .sendPacket(
                                    new PositionAndOnGround(
                                        mc.player.getX(),
                                        mc.player.getY() + 5.0,
                                        mc.player.getZ(),
                                        false,
                                        mc.player.horizontalCollision
                                    )
                                );
                        }

                        this.intValue34++;
                        this.applyMovement(moveEvent, new Vec3d(0.0, this.intValue34 % 20 == 0 ? -0.04 : 0.0, 0.0));
                    }
                } else {
                    this.flag45 = false;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }
}
