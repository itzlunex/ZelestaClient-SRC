package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class TargetFinder implements IMinecraft {
    private final ModeSetting targetPriority;

    public TargetFinder(Module var1) {
        this.targetPriority = new ModeSetting(var1, "Target priority", "Nearest", "Low health", "Crosshair");
    }

    public PlayerEntity find(float var1) {
        PlayerEntity playerentity = null;
        double d0 = Double.MAX_VALUE;
        double d1 = Double.MAX_VALUE;

        for (PlayerEntity playerentity1 : mc.world.getPlayers()) {
            double d2 = playerentity1.squaredDistanceTo(mc.player);
            if (playerentity1 != mc.player
                && !(d2 > (double)(var1 * var1))
                && playerentity1.isAlive()
                && !playerentity1.isCreative()
                && !playerentity1.isSpectator()
                && !Client.get().friendManager().isFriend(playerentity1.getName().getString())) {
                double d3 = d2;
                if (this.targetPriority.is("Low health")) {
                    d3 = (double)SafetySettings.health(playerentity1);
                }

                if (this.targetPriority.is("Crosshair")) {
                    d3 = -mc.player
                        .getRotationVec(1.0F)
                        .dotProduct(playerentity1.getBoundingBox().getCenter().subtract(mc.player.getEyePos()).normalize());
                }

                if (d3 < d0 || d3 == d0 && d2 < d1) {
                    playerentity = playerentity1;
                    d0 = d3;
                    d1 = d2;
                }
            }
        }

        return playerentity;
    }
}
