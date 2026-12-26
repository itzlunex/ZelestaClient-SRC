package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.explosion.ExplosionBehavior;
import net.minecraft.util.collection.WeightedPool;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.world.World.ExplosionSourceType;
import net.minecraft.client.world.ClientWorld.Properties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.combat.PearlFeint;
import zelesta.topka.features.module.impl.render.EndCrystals;
import zelesta.topka.features.module.impl.render.ExplosionWave;
import zelesta.topka.features.module.impl.render.HitSound;
import zelesta.topka.features.module.impl.render.PotionEffects;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.other.manager.event_impl.BlockChangeEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@Environment(EnvType.CLIENT)
@Mixin({ClientWorld.class})
public class ClientWorldMixin {
    @Shadow
    @Final
    private Properties clientWorldProperties;

    @Inject(
        method = {"addBlockBreakParticles", "spawnBlockBreakingParticle"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 2
    )
    private void zelesta$hideBreakParticles(CallbackInfo var1) {
        if (Removals.hides("Break particles")) {
            var1.cancel();
        }
    }

    @Inject(
        method = {"<init>"},
        at = {@At("RETURN")}
    )
    public void initHook(CallbackInfo var1) {
        new WorldLoadEvent().hook();
    }

    @Inject(
        method = {"updateListeners"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$publishBlockChange(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var2 != var3 && minecraftclient.world == (Object)this && minecraftclient.isOnThread()) {
            new BlockChangeEvent(var1, var2, var3).hook();
        }
    }

    @Inject(
        method = {"addEntity"},
        at = {@At("RETURN")},
        require = 1
    )
    private void zelesta$trackPearl(Entity var1, CallbackInfo var2) {
        if (var1 instanceof EnderPearlEntity enderpearlentity) {
            PearlFeint pearlfeint = PearlFeint.get();
            if (pearlfeint != null && pearlfeint.isEnabled()) {
                pearlfeint.observeSpawn(enderpearlentity);
            }
        }
    }

    @ModifyVariable(
        method = {"playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZJ)V"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private float zelesta$modifyHitSoundVolume(float var1, double var2, double var4, double var6, SoundEvent var8) {
        HitSound hitsound = HitSound.get();
        if (hitsound != null && hitsound.isEnabled()) {
            boolean flag = var8 == SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP || var8 == SoundEvents.ENTITY_PLAYER_ATTACK_CRIT || var8 == SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK || var8 == SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            if (flag && hitsound.suppressVanilla.getValue()) {
                return 0.0F;
            } else if (var8 == SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP) {
                return var1 * hitsound.sweepVolume.getValue();
            } else if (var8 == SoundEvents.ENTITY_PLAYER_ATTACK_CRIT) {
                return var1 * hitsound.critVolume.getValue();
            } else {
                return var8 == SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK ? var1 * hitsound.knockbackVolume.getValue() : var1;
            }
        } else {
            return var1;
        }
    }

    @Inject(
        method = {"removeEntity"},
        at = {@At("HEAD")}
    )
    private void zelesta$onRemoveEntity(int var1, RemovalReason var2, CallbackInfo var3) {
        EndCrystals endcrystals = EndCrystals.get();
        if (endcrystals != null && endcrystals.isEnabled()) {
            endcrystals.checkRemovedEntity(var1);
        }
    }

    @Inject(
        method = {"syncWorldEvent"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$onPotionSplash(Entity var1, int var2, BlockPos var3, int var4, CallbackInfo var5) {
        if (var2 == 2002 || var2 == 2007) {
            PotionEffects potioneffects = PotionEffects.get();
            if (potioneffects != null && potioneffects.isEnabled()) {
                potioneffects.onPotionSplash(var3, var4);
            }
        }
    }

    @Inject(
        method = {"disconnect"},
        at = {@At("HEAD")}
    )
    private void zelesta$onDisconnect(Text var1, CallbackInfo var2) {
        EndCrystals endcrystals = EndCrystals.get();
        if (endcrystals != null) {
            endcrystals.clearTracking();
        }
    }

    @Inject(
        method = {"createExplosion"},
        at = {@At("HEAD")}
    )
    private void zelesta$onClientExplosion(
        Entity var1,
        DamageSource var2,
        ExplosionBehavior var3,
        double var4,
        double var6,
        double var8,
        float var10,
        boolean var11,
        ExplosionSourceType var12,
        ParticleEffect var13,
        ParticleEffect var14,
        WeightedPool<?> var15,
        RegistryEntry<SoundEvent> var16,
        CallbackInfo var17
    ) {
        ExplosionWave explosionwave = ExplosionWave.get();
        if (explosionwave != null && explosionwave.isEnabled() && var1 != null) {
            explosionwave.onExplosion(var4, var6, var8, var10);
        }
    }
}
