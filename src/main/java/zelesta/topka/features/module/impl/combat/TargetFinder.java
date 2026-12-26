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

    public TargetFinder(Module parent) {
        this.targetPriority = new ModeSetting(parent, "Target priority", "Nearest", "Low health", "Crosshair");
    }

    public PlayerEntity find(float targetRange) {
        PlayerEntity player = null;
        double maxValue = Double.MAX_VALUE;
        double maxValue2 = Double.MAX_VALUE;

        for (PlayerEntity player2 : mc.world.getPlayers()) {
            double squaredDistance = player2.squaredDistanceTo(mc.player);
            if (player2 != mc.player
                && !(squaredDistance > (double)(targetRange * targetRange))
                && player2.isAlive()
                && !player2.isCreative()
                && !player2.isSpectator()
                && !Client.get().friendManager().isFriend(player2.getName().getString())) {
                double squaredDistance2 = squaredDistance;
                if (this.targetPriority.is("Low health")) {
                    squaredDistance2 = (double)SafetySettings.health(player2);
                }

                if (this.targetPriority.is("Crosshair")) {
                    squaredDistance2 = -mc.player
                        .getRotationVec(1.0F)
                        .dotProduct(player2.getBoundingBox().getCenter().subtract(mc.player.getEyePos()).normalize());
                }

                if (squaredDistance2 < maxValue || squaredDistance2 == maxValue && squaredDistance < maxValue2) {
                    player = player2;
                    maxValue = squaredDistance2;
                    maxValue2 = squaredDistance;
                }
            }
        }

        return player;
    }
}
