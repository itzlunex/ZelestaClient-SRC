package zelesta.topka.features.module.impl.utils;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ZombieHorseEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.StrayEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.Registry;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZoglinEntity;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Handler;
import zelesta.engine.Client;
import zelesta.mixins.PlayerInteractEntityC2SPacketAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.impl.render.TotemPop;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Fake Player",
    desc = "Spawns a fake test player",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class FakePlayer extends Module {
    public static OtherClientPlayerEntity fakePlayer;
    private int intValue127 = 0;
    private long lastTime69 = 0L;

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && fakePlayer != null) {
            fakePlayer.setMainArm(mc.player.getMainArm());
            if (this.intValue127 > 0) {
                this.intValue127--;
                if (this.intValue127 % 20 == 0) {
                    fakePlayer.setHealth(Math.min(fakePlayer.getHealth() + 1.0F, 20.0F));
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null && mc.world != null && fakePlayer != null) {
            if (!packetEvent.isSend() && packetEvent.getPacket() instanceof ExplosionS2CPacket explosionS2CPacket) {
                mc.execute(() -> {
                    if (fakePlayer != null) {
                        this.handleExplosion(explosionS2CPacket);
                    }
                });
            } else if (packetEvent.isSend()
                && packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket
                && ((PlayerInteractEntityC2SPacketAccessor)playerInteractEntityC2SPacket).getEntityId() == fakePlayer.getId()) {
                packetEvent.cancel();
                playerInteractEntityC2SPacket.handle(new Handler() {
                    public void interactAt(Hand hand, Vec3d vec) {
                    }

                    public void attack() {
                        FakePlayer.this.handleAttack();
                    }

                    public void interact(Hand hand) {
                    }
                });
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        if (fakePlayer != null) {
            fakePlayer = null;
        }

        this.intValue127 = 0;
    }

    private float calculateDamage(PlayerEntity player, LivingEntity fakePlayer, float attackCooldownProgress, boolean var4) {
        ItemStack mainHandStack = player.getMainHandStack();
        double attributeValue = player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        float f = (float)(attributeValue * (double)(0.2F + attackCooldownProgress * attackCooldownProgress * 0.8F));
        if (var4) {
            f *= 1.5F;
        }

        DynamicRegistryManager registryManager = player.getEntityWorld().getRegistryManager();
        var orThrow = registryManager.getOrThrow(RegistryKeys.ENCHANTMENT);
        int i = orThrow.getEntry(Enchantments.SHARPNESS.getValue()).<Integer>map(reference -> EnchantmentHelper.getLevel(reference, mainHandStack)).orElse(0);
        if (i > 0) {
            float f1 = 0.5F + 0.5F * (float)i;
            f += f1;
        }

        int j = orThrow.getEntry(Enchantments.SMITE.getValue()).<Integer>map(reference -> EnchantmentHelper.getLevel(reference, mainHandStack)).orElse(0);
        if (j > 0 && this.isUndead(fakePlayer)) {
            float f2 = 2.5F * (float)j;
            f += f2;
        }

        int k = orThrow.getEntry(Enchantments.BANE_OF_ARTHROPODS.getValue()).<Integer>map(reference -> EnchantmentHelper.getLevel(reference, mainHandStack)).orElse(0);
        if (k > 0 && this.isArthropod(fakePlayer)) {
            float f3 = 2.5F * (float)k;
            f += f3;
        }

        return f;
    }

    private void applyDamage(OtherClientPlayerEntity fakePlayer, float damage) {
        float absorptionAmount = fakePlayer.getAbsorptionAmount();
        if (absorptionAmount > 0.0F) {
            float f1 = Math.min(absorptionAmount, damage);
            fakePlayer.setAbsorptionAmount(absorptionAmount - f1);
            damage -= f1;
        }

        if (damage > 0.0F) {
            float health = fakePlayer.getHealth();
            float f2 = Math.max(fakePlayer.getHealth() - damage, 0.5F);
            fakePlayer.setHealth(f2);
        }

        fakePlayer.hurtTime = 10;
        fakePlayer.timeUntilRegen = 10;
        if (fakePlayer.getHealth() <= 1.0F && fakePlayer.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            this.popTotem(fakePlayer);
        }
    }

    private void popTotem(OtherClientPlayerEntity entity) {
        mc.player.playSound(SoundEvents.ITEM_TOTEM_USE, 1.0F, 1.0F);
        TotemPop totemPop = Client.get().moduleManager().get(TotemPop.class);
        if (totemPop != null) {
            totemPop.spawnGhost(entity);
        }

        mc.particleManager.addEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
        entity.clearStatusEffects();
        entity.setHealth(4.0F);
        entity.setAbsorptionAmount(12.0F);
        entity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
        entity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
        this.intValue127 = 1400;
    }

    private void handleExplosion(ExplosionS2CPacket explosionS2CPacket) {
        Vec3d vec = explosionS2CPacket.center();
        double distance = fakePlayer.getEntityPos().distanceTo(vec);
        if (!(distance > 11.0)) {
            float damage = (float)((1.0 - distance / 11.0) * 12.0);
            this.applyDamage(fakePlayer, damage);
            mc.player.playSound((SoundEvent)SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.7F, 1.0F);
        }
    }

    private boolean isUndead(Entity fakePlayer) {
        return fakePlayer instanceof ZombieEntity
            || fakePlayer instanceof SkeletonEntity
            || fakePlayer instanceof WitherSkeletonEntity
            || fakePlayer instanceof WitherEntity
            || fakePlayer instanceof ZoglinEntity
            || fakePlayer instanceof ZombieHorseEntity
            || fakePlayer instanceof ZombieVillagerEntity
            || fakePlayer instanceof HuskEntity
            || fakePlayer instanceof StrayEntity
            || fakePlayer instanceof DrownedEntity
            || fakePlayer instanceof PhantomEntity;
    }

    public void onToggled(boolean var1) {
        if (mc.player != null && mc.world != null) {
            if (!var1) {
                if (fakePlayer != null) {
                    fakePlayer.discard();
                    fakePlayer = null;
                }
            } else {
                GameProfile gameProfile = new GameProfile(UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000000"), "zelesta");
                fakePlayer = new OtherClientPlayerEntity(mc.world, gameProfile);
                fakePlayer.refreshPositionAndAngles(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    mc.player.getYaw(),
                    mc.player.getPitch()
                );
                fakePlayer.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_SWORD));
                fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
                fakePlayer.setHealth(20.0F);
                fakePlayer.setAbsorptionAmount(0.0F);
                mc.world.addEntity(fakePlayer);
            }
        }
    }

    private boolean isArthropod(Entity fakePlayer) {
        return fakePlayer instanceof SpiderEntity
            || fakePlayer instanceof CaveSpiderEntity
            || fakePlayer instanceof SilverfishEntity
            || fakePlayer instanceof EndermiteEntity
            || fakePlayer instanceof BeeEntity;
    }

    private void handleAttack() {
        if (!(mc.player.squaredDistanceTo(fakePlayer) > 36.0)) {
            float attackCooldownProgress = mc.player.getAttackCooldownProgress(0.5F);
            boolean flag = attackCooldownProgress > 0.9F && mc.player.isCriticalHit(fakePlayer);
            float damage = this.calculateDamage(mc.player, fakePlayer, attackCooldownProgress, flag);
            long now = System.currentTimeMillis();
            if (now - this.lastTime69 >= 100L) {
                mc.player.playSound(flag ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.0F);
                this.lastTime69 = now;
            }

            this.applyDamage(fakePlayer, damage);
        }
    }

    @Override
    public void onDisable() {
        this.onToggled(false);
        super.onDisable();
    }

    @Override
    public void onEnable() {
        this.onToggled(true);
        super.onEnable();
    }
}
