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
    private void zelesta$hideBreakParticles(CallbackInfo ci) {
        if (Removals.hides("Break particles")) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"<init>"},
        at = {@At("RETURN")}
    )
    public void initHook(CallbackInfo ci) {
        new WorldLoadEvent().hook();
    }

    @Inject(
        method = {"updateListeners"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$publishBlockChange(BlockPos pos, BlockState before, BlockState after, int var4, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (before != after && client.world == (Object)this && client.isOnThread()) {
            new BlockChangeEvent(pos, before, after).hook();
        }
    }

    @Inject(
        method = {"addEntity"},
        at = {@At("RETURN")},
        require = 1
    )
    private void zelesta$trackPearl(Entity entity, CallbackInfo ci) {
        if (entity instanceof EnderPearlEntity player) {
            PearlFeint pearlFeint = PearlFeint.get();
            if (pearlFeint != null && pearlFeint.isEnabled()) {
                pearlFeint.observeSpawn(player);
            }
        }
    }

    @ModifyVariable(
        method = {"playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZJ)V"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private float zelesta$modifyHitSoundVolume(float var1, double var2, double var4, double var6, SoundEvent soundEvent) {
        HitSound hitSound = HitSound.get();
        if (hitSound != null && hitSound.isEnabled()) {
            boolean flag = soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP || soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_CRIT || soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK || soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            if (flag && hitSound.suppressVanilla.getValue()) {
                return 0.0F;
            } else if (soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP) {
                return var1 * hitSound.sweepVolume.getValue();
            } else if (soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_CRIT) {
                return var1 * hitSound.critVolume.getValue();
            } else {
                return soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK ? var1 * hitSound.knockbackVolume.getValue() : var1;
            }
        } else {
            return var1;
        }
    }

    @Inject(
        method = {"removeEntity"},
        at = {@At("HEAD")}
    )
    private void zelesta$onRemoveEntity(int var1, RemovalReason removalReason, CallbackInfo ci) {
        EndCrystals endCrystals = EndCrystals.get();
        if (endCrystals != null && endCrystals.isEnabled()) {
            endCrystals.checkRemovedEntity(var1);
        }
    }

    @Inject(
        method = {"syncWorldEvent"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$onPotionSplash(Entity entity, int var2, BlockPos pos, int var4, CallbackInfo ci) {
        if (var2 == 2002 || var2 == 2007) {
            PotionEffects potionEffects = PotionEffects.get();
            if (potionEffects != null && potionEffects.isEnabled()) {
                potionEffects.onPotionSplash(pos, var4);
            }
        }
    }

    @Inject(
        method = {"disconnect"},
        at = {@At("HEAD")}
    )
    private void zelesta$onDisconnect(Text text, CallbackInfo ci) {
        EndCrystals endCrystals = EndCrystals.get();
        if (endCrystals != null) {
            endCrystals.clearTracking();
        }
    }

    @Inject(
        method = {"createExplosion"},
        at = {@At("HEAD")}
    )
    private void zelesta$onClientExplosion(
        Entity entity,
        DamageSource damageSource,
        ExplosionBehavior explosionBehavior,
        double x,
        double y,
        double z,
        float var10,
        boolean var11,
        ExplosionSourceType explosionSourceType,
        ParticleEffect particleEffect,
        ParticleEffect particleEffect2,
        WeightedPool<?> weightedPool,
        RegistryEntry<SoundEvent> registryEntry,
        CallbackInfo ci
    ) {
        ExplosionWave explosionWave = ExplosionWave.get();
        if (explosionWave != null && explosionWave.isEnabled() && entity != null) {
            explosionWave.onExplosion(x, y, z, var10);
        }
    }
}
