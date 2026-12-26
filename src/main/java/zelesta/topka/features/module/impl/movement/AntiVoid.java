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
    private static final double DOUBLE_VALUE = -0.06;
    private static final double DOUBLE_VALUE_2 = -0.04;
    private static final double DOUBLE_VALUE_3 = 5.0;
    private static final int INT_VALUE = 20;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Freeze", "Setback", "Glide");
    private final NumberSetting fallDistance = new NumberSetting(this, "Fall distance", 5.0F, 2.0F, 20.0F, 1.0F);
    private boolean flag;
    private int intValue;
    private double doubleValue = Double.NEGATIVE_INFINITY;

    public static AntiVoid get() {
        return Modules.get(AntiVoid.class);
    }

    private boolean priv_ifb() {
        Box box = mc.player.getBoundingBox();
        return mc.world.isSpaceEmpty(mc.player, box.withMinY(Math.min(box.minY, (double)mc.world.getBottomY())));
    }

    private boolean priv_efb() {
        return !mc.player.isOnGround()
            && !mc.player.getAbilities().flying
            && !mc.player.isGliding()
            && !mc.player.hasVehicle()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.isCreative()
            && !mc.player.isSpectator();
    }

    private void priv_ufb() {
        this.flag = false;
        this.intValue = 0;
        this.doubleValue = Double.NEGATIVE_INFINITY;
    }

    private void priv_xfb(MoveEvent var1, Vec3d var2) {
        var1.setMovement(var2);
        mc.player.setVelocity(var2);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ufb();
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (!this.priv_efb()) {
                this.priv_ufb();
            } else {
                this.doubleValue = Math.max(this.doubleValue, mc.player.getY());
                boolean flagx = this.doubleValue - mc.player.getY() >= (double)this.fallDistance.getValue().floatValue();
                if ((this.flag || flagx) && this.priv_ifb()) {
                    if (!this.flag) {
                        if (var1.getMovement().y >= 0.0) {
                            return;
                        }

                        this.flag = true;
                        this.intValue = 0;
                    }

                    Vec3d vec3d = var1.getMovement();
                    if (this.mode.is("Glide")) {
                        this.priv_xfb(var1, new Vec3d(vec3d.x, Math.max(vec3d.y, -0.06), vec3d.z));
                    } else {
                        if (this.mode.is("Setback") && this.intValue % 20 == 0) {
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

                        this.intValue++;
                        this.priv_xfb(var1, new Vec3d(0.0, this.intValue % 20 == 0 ? -0.04 : 0.0, 0.0));
                    }
                } else {
                    this.flag = false;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_ufb();
    }
}
