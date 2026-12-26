package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Auto Jump",
    category = Category.MOVEMENT,
    desc = "Auto jumps on move"
)
@Environment(EnvType.CLIENT)
public class AutoJump extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Always", "Parkour");
    public final BooleanSetting onlyForward = new BooleanSetting(this, "Only moving forward", false);
    public final MultiModeSetting jumpIf = new MultiModeSetting(
        this, "Jump if", new BooleanSetting("Attack Aura active", false), new BooleanSetting("Slowness active", true)
    );

    public static AutoJump get() {
        return Modules.get(AutoJump.class);
    }

    private boolean isObstacleAhead() {
        Vec3d velocity = mc.player.getVelocity();
        double d0 = mc.player.getX() + Math.signum(velocity.x) * 0.6;
        double d1 = mc.player.getZ() + Math.signum(velocity.z) * 0.6;
        int i = MathHelper.floor(d0);
        int j = MathHelper.floor(d1);
        int y = mc.player.getBlockPos().getY();
        return mc.world.getBlockState(new BlockPos(i, y - 1, j)).getCollisionShape(mc.world, new BlockPos(i, y - 1, j)).isEmpty()
            && mc.world.getBlockState(new BlockPos(i, y - 2, j)).getCollisionShape(mc.world, new BlockPos(i, y - 2, j)).isEmpty();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null
            && mc.world != null
            && !Speed.isTPAuraActive()
            && mc.player.isAlive()
            && mc.player.isOnGround()
            && !mc.player.isUsingItem()
            && !mc.player.isSneaking()) {
            if (this.mode.is("Parkour")) {
                if (!(mc.player.forwardSpeed <= 0.0F) && this.isObstacleAhead()) {
                    mc.player.jump();
                }
            } else {
                boolean flag = mc.player.forwardSpeed > 0.0F
                    || !this.onlyForward.getValue() && (mc.player.forwardSpeed != 0.0F || mc.player.sidewaysSpeed != 0.0F);
                if (!flag && this.jumpIf.getValue("Attack Aura active") && AttackAura.get().isEnabled() && AttackAura.target != null) {
                    flag = true;
                }

                if (!flag && this.jumpIf.getValue("Slowness active") && mc.player.hasStatusEffect(StatusEffects.SLOWNESS)) {
                    flag = true;
                }

                if (flag) {
                    mc.player.jump();
                }
            }
        }
    }
}
