package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.combat.ExplosionUtil;

@Environment(EnvType.CLIENT)
public final class SafetySettings implements IMinecraft {
    private final NumberSetting maxSelfDamage;
    private final NumberSetting keepHealth;
    private final BooleanSetting protectFriends;
    private final NumberSetting maxFriendDamage;
    private final BooleanSetting pauseOnUse;
    private final BooleanSetting pauseMining;

    public SafetySettings(Module parent, float red) {
        this.maxSelfDamage = new NumberSetting(parent, "Max self damage", red, 0.0F, 36.0F, 0.5F);
        this.keepHealth = new NumberSetting(parent, "Keep health", 1.0F, 0.0F, 20.0F, 0.5F);
        this.protectFriends = new BooleanSetting(parent, "Protect friends", true);
        this.maxFriendDamage = new NumberSetting(parent, "Max friend damage", 4.0F, 0.0F, 20.0F, 0.5F).setVisible(this.protectFriends::getValue);
        this.pauseOnUse = new BooleanSetting(parent, "Pause on use", true);
        this.pauseMining = new BooleanSetting(parent, "Pause mining", true);
    }

    public boolean anchor(BlockPos blockPos) {
        return ExplosionUtil.anchorsExplode(blockPos) && this.isExplosionSafe(blockPos.toCenterPos(), 5.0F, blockPos);
    }

    public boolean paused() {
        return mc.player == null
            || mc.world == null
            || mc.interactionManager == null
            || !mc.player.isAlive()
            || mc.player.isSpectator()
            || mc.currentScreen != null
            || AutoTotem.get().isSwapping()
            || this.pauseOnUse.getValue() && mc.player.isUsingItem()
            || this.pauseMining.getValue() && mc.interactionManager.isBreakingBlock();
    }

    private boolean isExplosionSafe(Vec3d entityPos, float var2, BlockPos pos) {
        float f = ExplosionUtil.damage(entityPos, var2, mc.player, pos);
        if (!ChargeDamage.acceptable(f, this.maxSelfDamage.getValue(), health(mc.player), this.keepHealth.getValue())) {
            return false;
        } else if (!this.protectFriends.getValue()) {
            return true;
        } else {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player
                    && player.isAlive()
                    && !player.isSpectator()
                    && !player.isCreative()
                    && ExplosionUtil.inRange(entityPos, var2, player)
                    && Client.get().friendManager().isFriend(player.getName().getString())) {
                    float f1 = ExplosionUtil.damage(entityPos, var2, player, pos);
                    if (!ChargeDamage.acceptable(f1, this.maxFriendDamage.getValue(), health(player), 0.0F)) {
                        return false;
                    }
                }
            }

            return true;
        }
    }

    public static float health(PlayerEntity player) {
        return player.getHealth() + player.getAbsorptionAmount();
    }

    public boolean crystal(Vec3d entityPos) {
        return this.isExplosionSafe(entityPos, 6.0F, null);
    }
}
