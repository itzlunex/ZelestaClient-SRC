package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.sound.BiomeEffectSoundPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.utils.player.BlockBreaker;

@Environment(EnvType.CLIENT)
@Mixin({BiomeEffectSoundPlayer.class})
public class BiomeEffectSoundPlayerMixin {
    @ModifyExpressionValue(
        method = {"tick"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEntityPos()Lnet/minecraft/util/math/Vec3d;"
        )},
        require = 0
    )
    private Vec3d spectator$ambientPos(Vec3d vec) {
        Entity target = BlockBreaker.getTarget();
        return target != null ? target.getEntityPos() : vec;
    }

    @ModifyExpressionValue(
        method = {"method_75840"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getX()D"
        )},
        require = 0
    )
    private double spectator$moodX(double var1) {
        Entity target = BlockBreaker.getTarget();
        return target != null ? target.getX() : var1;
    }

    @ModifyExpressionValue(
        method = {"method_75840"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEyeY()D"
        )},
        require = 0
    )
    private double spectator$moodY(double var1) {
        Entity target = BlockBreaker.getTarget();
        return target != null ? target.getEyeY() : var1;
    }

    @ModifyExpressionValue(
        method = {"method_75840"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getZ()D"
        )},
        require = 0
    )
    private double spectator$moodZ(double var1) {
        Entity target = BlockBreaker.getTarget();
        return target != null ? target.getZ() : var1;
    }
}
