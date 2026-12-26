package zelesta.mixins;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayNetworkHandler.class})
public class ClientPlayNetworkHandlerMixin {
    @WrapWithCondition(
        method = {"onExplosion"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientWorld;addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"
        )}
    )
    private boolean zelesta$explosionParticle(ClientWorld world, ParticleEffect particleEffect, double var3, double var5, double var7, double var9, double var11, double var13) {
        return !Removals.hides("Explosions");
    }

    @WrapWithCondition(
        method = {"onExplosion"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientWorld;addBlockParticleEffects(Lnet/minecraft/util/math/Vec3d;FILnet/minecraft/util/collection/WeightedPool;)V"
        )}
    )
    private boolean zelesta$explosionBlockParticles(ClientWorld world, Vec3d vec, float var3, int var4, WeightedPool<?> weightedPool) {
        return !Removals.hides("Explosions");
    }
}
