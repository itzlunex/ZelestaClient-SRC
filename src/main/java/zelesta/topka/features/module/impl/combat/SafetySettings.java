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

    public SafetySettings(Module var1, float var2) {
        this.maxSelfDamage = new NumberSetting(var1, "Max self damage", var2, 0.0F, 36.0F, 0.5F);
        this.keepHealth = new NumberSetting(var1, "Keep health", 1.0F, 0.0F, 20.0F, 0.5F);
        this.protectFriends = new BooleanSetting(var1, "Protect friends", true);
        this.maxFriendDamage = new NumberSetting(var1, "Max friend damage", 4.0F, 0.0F, 20.0F, 0.5F).setVisible(this.protectFriends::getValue);
        this.pauseOnUse = new BooleanSetting(var1, "Pause on use", true);
        this.pauseMining = new BooleanSetting(var1, "Pause mining", true);
    }

    public boolean anchor(BlockPos var1) {
        return ExplosionUtil.anchorsExplode(var1) && this.priv_kdf(var1.toCenterPos(), 5.0F, var1);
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

    private boolean priv_kdf(Vec3d var1, float var2, BlockPos var3) {
        float f = ExplosionUtil.damage(var1, var2, mc.player, var3);
        if (!ChargeDamage.acceptable(f, this.maxSelfDamage.getValue(), health(mc.player), this.keepHealth.getValue())) {
            return false;
        } else if (!this.protectFriends.getValue()) {
            return true;
        } else {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player
                    && playerentity.isAlive()
                    && !playerentity.isSpectator()
                    && !playerentity.isCreative()
                    && ExplosionUtil.inRange(var1, var2, playerentity)
                    && Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                    float f1 = ExplosionUtil.damage(var1, var2, playerentity, var3);
                    if (!ChargeDamage.acceptable(f1, this.maxFriendDamage.getValue(), health(playerentity), 0.0F)) {
                        return false;
                    }
                }
            }

            return true;
        }
    }

    public static float health(PlayerEntity var0) {
        return var0.getHealth() + var0.getAbsorptionAmount();
    }

    public boolean crystal(Vec3d var1) {
        return this.priv_kdf(var1, 6.0F, null);
    }
}
