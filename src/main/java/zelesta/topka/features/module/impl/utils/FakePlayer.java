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
    private int intValue = 0;
    private long longValue = 0L;

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && fakePlayer != null) {
            fakePlayer.setMainArm(mc.player.getMainArm());
            if (this.intValue > 0) {
                this.intValue--;
                if (this.intValue % 20 == 0) {
                    fakePlayer.setHealth(Math.min(fakePlayer.getHealth() + 1.0F, 20.0F));
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null && mc.world != null && fakePlayer != null) {
            if (!var1.isSend() && var1.getPacket() instanceof ExplosionS2CPacket explosions2cpacket) {
                mc.execute(() -> {
                    if (fakePlayer != null) {
                        this.priv_bbmt(explosions2cpacket);
                    }
                });
            } else if (var1.isSend()
                && var1.getPacket() instanceof PlayerInteractEntityC2SPacket playerinteractentityc2spacket
                && ((PlayerInteractEntityC2SPacketAccessor)playerinteractentityc2spacket).getEntityId() == fakePlayer.getId()) {
                var1.cancel();
                playerinteractentityc2spacket.handle(new Handler() {
                    public void interactAt(Hand var1, Vec3d var2) {
                    }

                    public void attack() {
                        FakePlayer.this.priv_wmt();
                    }

                    public void interact(Hand var1) {
                    }
                });
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        if (fakePlayer != null) {
            fakePlayer = null;
        }

        this.intValue = 0;
    }

    private float priv_lmt(PlayerEntity var1, LivingEntity var2, float var3, boolean var4) {
        ItemStack itemstack = var1.getMainHandStack();
        double d0 = var1.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        float f = (float)(d0 * (double)(0.2F + var3 * var3 * 0.8F));
        if (var4) {
            f *= 1.5F;
        }

        DynamicRegistryManager dynamicregistrymanager = var1.getEntityWorld().getRegistryManager();
        var registry = dynamicregistrymanager.getOrThrow(RegistryKeys.ENCHANTMENT);
        int i = registry.getEntry(Enchantments.SHARPNESS.getValue()).<Integer>map(var1x -> EnchantmentHelper.getLevel(var1x, itemstack)).orElse(0);
        if (i > 0) {
            float f1 = 0.5F + 0.5F * (float)i;
            f += f1;
        }

        int j = registry.getEntry(Enchantments.SMITE.getValue()).<Integer>map(var1x -> EnchantmentHelper.getLevel(var1x, itemstack)).orElse(0);
        if (j > 0 && this.priv_mmt(var2)) {
            float f2 = 2.5F * (float)j;
            f += f2;
        }

        int k = registry.getEntry(Enchantments.BANE_OF_ARTHROPODS.getValue()).<Integer>map(var1x -> EnchantmentHelper.getLevel(var1x, itemstack)).orElse(0);
        if (k > 0 && this.priv_nmt(var2)) {
            float f3 = 2.5F * (float)k;
            f += f3;
        }

        return f;
    }

    private void priv_ymt(OtherClientPlayerEntity var1, float var2) {
        float f = var1.getAbsorptionAmount();
        if (f > 0.0F) {
            float f1 = Math.min(f, var2);
            var1.setAbsorptionAmount(f - f1);
            var2 -= f1;
        }

        if (var2 > 0.0F) {
            float f3 = var1.getHealth();
            float f2 = Math.max(var1.getHealth() - var2, 0.5F);
            var1.setHealth(f2);
        }

        var1.hurtTime = 10;
        var1.timeUntilRegen = 10;
        if (var1.getHealth() <= 1.0F && var1.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            this.priv_aamt(var1);
        }
    }

    private void priv_aamt(OtherClientPlayerEntity var1) {
        mc.player.playSound(SoundEvents.ITEM_TOTEM_USE, 1.0F, 1.0F);
        TotemPop totempop = Client.get().moduleManager().get(TotemPop.class);
        if (totempop != null) {
            totempop.spawnGhost(var1);
        }

        mc.particleManager.addEmitter(var1, ParticleTypes.TOTEM_OF_UNDYING, 30);
        var1.clearStatusEffects();
        var1.setHealth(4.0F);
        var1.setAbsorptionAmount(12.0F);
        var1.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
        var1.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
        this.intValue = 1400;
    }

    private void priv_bbmt(ExplosionS2CPacket var1) {
        Vec3d vec3d = var1.center();
        double d0 = fakePlayer.getEntityPos().distanceTo(vec3d);
        if (!(d0 > 11.0)) {
            float f = (float)((1.0 - d0 / 11.0) * 12.0);
            this.priv_ymt(fakePlayer, f);
            mc.player.playSound((SoundEvent)SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.7F, 1.0F);
        }
    }

    private boolean priv_mmt(Entity var1) {
        return var1 instanceof ZombieEntity
            || var1 instanceof SkeletonEntity
            || var1 instanceof WitherSkeletonEntity
            || var1 instanceof WitherEntity
            || var1 instanceof ZoglinEntity
            || var1 instanceof ZombieHorseEntity
            || var1 instanceof ZombieVillagerEntity
            || var1 instanceof HuskEntity
            || var1 instanceof StrayEntity
            || var1 instanceof DrownedEntity
            || var1 instanceof PhantomEntity;
    }

    public void onToggled(boolean var1) {
        if (mc.player != null && mc.world != null) {
            if (!var1) {
                if (fakePlayer != null) {
                    fakePlayer.discard();
                    fakePlayer = null;
                }
            } else {
                GameProfile gameprofile = new GameProfile(UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000000"), "zelesta");
                fakePlayer = new OtherClientPlayerEntity(mc.world, gameprofile);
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

    private boolean priv_nmt(Entity var1) {
        return var1 instanceof SpiderEntity
            || var1 instanceof CaveSpiderEntity
            || var1 instanceof SilverfishEntity
            || var1 instanceof EndermiteEntity
            || var1 instanceof BeeEntity;
    }

    private void priv_wmt() {
        if (!(mc.player.squaredDistanceTo(fakePlayer) > 36.0)) {
            float f = mc.player.getAttackCooldownProgress(0.5F);
            boolean flag = f > 0.9F && mc.player.isCriticalHit(fakePlayer);
            float f1 = this.priv_lmt(mc.player, fakePlayer, f, flag);
            long i = System.currentTimeMillis();
            if (i - this.longValue >= 100L) {
                mc.player.playSound(flag ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.0F);
                this.longValue = i;
            }

            this.priv_ymt(fakePlayer, f1);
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
