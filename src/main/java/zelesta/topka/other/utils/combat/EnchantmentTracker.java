package zelesta.topka.other.utils.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.consume.ClearAllEffectsConsumeEffect;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.world.explosion.ExplosionImpl;

@Environment(EnvType.CLIENT)
public final class EnchantmentTracker {
    private static final MinecraftClient MINECRAFT_CLIENT = MinecraftClient.getInstance();
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 4;
    private static final int INT_VALUE_3 = 2002;
    private static final int INT_VALUE_4 = 2007;
    private final Map<Integer, EnchantmentTracker.Inner_ne> map = new HashMap<>();
    private final Map<Integer, EnchantmentTracker.Data_ov> map2 = new HashMap<>();
    private final Queue<Object> queue = new ConcurrentLinkedQueue<>();
    private long longValue;
    private EnchantmentTracker.Data_nz dataNz;

    public void clear() {
        this.map.clear();
        this.map2.clear();
        this.queue.clear();
        this.dataNz = null;
    }

    public float[] get(LivingEntity var1) {
        EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.get(var1.getId());
        return enchantmenttracker$inner_ne != null && !enchantmenttracker$inner_ne.trusted
            ? new float[]{enchantmenttracker$inner_ne.hp, enchantmenttracker$inner_ne.abs}
            : null;
    }

    public void tick(Iterable<? extends PlayerEntity> var1) {
        if (MINECRAFT_CLIENT.world != null && MINECRAFT_CLIENT.player != null) {
            this.longValue++;
            this.priv_yil();
            HashSet hashset = new HashSet();

            for (PlayerEntity playerentity : var1) {
                if (playerentity != MINECRAFT_CLIENT.player) {
                    hashset.add(playerentity.getId());
                    EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.computeIfAbsent(playerentity.getId(), var1x -> {
                        EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne2 = new EnchantmentTracker.Inner_ne();
                        enchantmenttracker$inner_ne2.hp = playerentity.getHealth();
                        enchantmenttracker$inner_ne2.abs = playerentity.getAbsorptionAmount();
                        enchantmenttracker$inner_ne2.peakY = playerentity.getY();
                        enchantmenttracker$inner_ne2.prevX = playerentity.getX();
                        enchantmenttracker$inner_ne2.prevZ = playerentity.getZ();
                        return enchantmenttracker$inner_ne2;
                    });
                    this.priv_nil(playerentity, enchantmenttracker$inner_ne);
                }
            }

            this.map.keySet().retainAll(hashset);
            this.priv_aail();

            for (PlayerEntity playerentity1 : var1) {
                EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne1 = this.map.get(playerentity1.getId());
                if (enchantmenttracker$inner_ne1 != null) {
                    this.priv_dim(playerentity1, enchantmenttracker$inner_ne1);
                }
            }
        }
    }

    private void priv_xim(EnchantmentTracker.Inner_ne var1, StatusEffectInstance var2, float var3) {
        RegistryEntry registryentry = var2.getEffectType();
        int i = var2.getAmplifier();
        if (registryentry.equals(StatusEffects.INSTANT_HEALTH)) {
            var1.hp += (float)((int)((double)(var3 * (float)(4 << i)) + 0.5));
        } else if (registryentry.equals(StatusEffects.INSTANT_DAMAGE)) {
            this.priv_cim(var1, (float)((int)((double)(var3 * (float)(6 << i)) + 0.5)));
        } else {
            int j = var2.isInfinite() ? Integer.MAX_VALUE : (int)((double)(var3 * (float)var2.getDuration()) + 0.5);
            if (j > 20) {
                this.priv_eim(var1, registryentry, i, j);
            }
        }
    }

    private void priv_qim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        boolean flag = var1.isOnGround() || var1.isTouchingWater() || var1.isClimbing() || var1.hasVehicle() || var1.isGliding();
        if (flag) {
            if (var2.airborne) {
                var2.lastFall = Math.max(0.0, var2.peakY - var1.getY());
                var2.landedAt = this.longValue;
            }

            var2.airborne = false;
            var2.peakY = var1.getY();
        } else {
            if (!var2.airborne) {
                var2.airborne = true;
                var2.peakY = var1.getY();
                if (var2.wasOnGround) {
                    this.priv_vim(var2, var1.isSprinting() ? 0.2F : 0.05F);
                }
            }

            var2.peakY = Math.max(var2.peakY, var1.getY());
        }

        var2.wasOnGround = flag;
        if (var1.isSprinting()) {
            double d0 = var1.getX() - var2.prevX;
            double d1 = var1.getZ() - var2.prevZ;
            this.priv_vim(var2, 0.1F * (float)Math.min(1.0, Math.sqrt(d0 * d0 + d1 * d1)));
        }

        var2.prevX = var1.getX();
        var2.prevZ = var1.getZ();
    }

    private void priv_iim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        Iterator iterator = var2.effects.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            int[] aint = (int[])entry.getValue();
            if (((RegistryEntry)entry.getKey()).equals(StatusEffects.REGENERATION)) {
                int i = Math.max(1, 50 >> aint[0]);
                if (aint[1] % i == 0) {
                    var2.hp++;
                }
            }

            if (aint[1] != Integer.MAX_VALUE && --aint[1] <= 0) {
                iterator.remove();
                if (((RegistryEntry)entry.getKey()).equals(StatusEffects.ABSORPTION) && !var2.absTrusted) {
                    var2.abs = 0.0F;
                }
            }
        }
    }

    private void priv_uim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        if (var2.hp >= var1.getMaxHealth()) {
            var2.regenTimer = 0;
        } else {
            var2.regenTimer++;
            if (var2.saturation > 0.0F && var2.food >= 20.0F) {
                if (var2.regenTimer >= 10) {
                    float f = Math.min(var2.saturation, 6.0F);
                    var2.hp += f / 6.0F;
                    this.priv_vim(var2, f);
                    var2.regenTimer = 0;
                }
            } else if (var2.food >= 18.0F && var2.regenTimer >= 80) {
                var2.hp++;
                this.priv_vim(var2, 6.0F);
                var2.regenTimer = 0;
            }
        }
    }

    private void priv_zim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        ItemStack itemstack = var1.isUsingItem() ? var1.getActiveItem() : ItemStack.EMPTY;
        boolean flag = itemstack.contains(DataComponentTypes.CONSUMABLE) && !itemstack.isOf(Items.SHIELD);
        if (!flag) {
            if (!var2.eating.isEmpty()) {
                ConsumableComponent consumablecomponent = (ConsumableComponent)var2.eating.get(DataComponentTypes.CONSUMABLE);
                if (consumablecomponent != null && var2.eatTicks >= consumablecomponent.getConsumeTicks() - 3) {
                    this.priv_sim(var2, var2.eating, consumablecomponent);
                }

                var2.eating = ItemStack.EMPTY;
                var2.eatTicks = 0;
            }
        } else {
            if (var2.eating.isEmpty() || !ItemStack.areItemsEqual(var2.eating, itemstack)) {
                var2.eating = itemstack.copy();
                var2.eatTicks = 0;
            }

            var2.eatTicks++;
        }
    }

    public void onPacket(Packet<?> var1) {
        if (var1 instanceof EntityDamageS2CPacket entitydamages2cpacket) {
            this.queue
                .add(
                    new EnchantmentTracker.Data_ll(
                        entitydamages2cpacket.entityId(),
                        entitydamages2cpacket.sourceType(),
                        entitydamages2cpacket.sourceCauseId(),
                        entitydamages2cpacket.sourceDirectId(),
                        entitydamages2cpacket.sourcePosition()
                    )
                );
        } else if (var1 instanceof EntityAnimationS2CPacket entityanimations2cpacket) {
            this.queue.add(new EnchantmentTracker.Data_mk(entityanimations2cpacket.getEntityId(), entityanimations2cpacket.getAnimationId()));
        } else {
            if (var1 instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getStatus() == 35 && MINECRAFT_CLIENT.world != null) {
                Entity entity = entitystatuss2cpacket.getEntity(MINECRAFT_CLIENT.world);
                if (entity != null) {
                    this.queue.add(new EnchantmentTracker.Data_lm(entity.getId()));
                }

                return;
            }

            if (var1 instanceof WorldEventS2CPacket worldevents2cpacket && (worldevents2cpacket.getEventId() == 2002 || worldevents2cpacket.getEventId() == 2007)) {
                this.queue.add(new EnchantmentTracker.Data_oa(Vec3d.ofCenter(worldevents2cpacket.getPos())));
            }
        }
    }

    private void priv_nil(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        float f = var1.getHealth();
        if (var2.lastServerHp >= 0.0F && f != var2.lastServerHp || f > 0.0F && f < var1.getMaxHealth() - 0.01F) {
            var2.trusted = true;
        }

        var2.lastServerHp = f;
        float f1 = var1.getAbsorptionAmount();
        if (var2.lastServerAbs >= 0.0F && f1 != var2.lastServerAbs) {
            var2.absTrusted = true;
        }

        var2.lastServerAbs = f1;
        if (var2.absTrusted) {
            var2.abs = f1;
        }
    }

    private void priv_bbil(EnchantmentTracker.Data_ll var1, boolean var2) {
        EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.get(var1.target());
        if (enchantmenttracker$inner_ne != null && MINECRAFT_CLIENT.world.getEntityById(var1.target()) instanceof PlayerEntity playerentity) {
            Entity entity1 = var1.cause() >= 0 ? MINECRAFT_CLIENT.world.getEntityById(var1.cause()) : null;
            EnchantmentTracker.Data_ov enchantmenttracker$data_ov = this.map2.get(var1.direct());
            Entity entity = enchantmenttracker$data_ov != null
                ? enchantmenttracker$data_ov.entity()
                : (var1.direct() >= 0 ? MINECRAFT_CLIENT.world.getEntityById(var1.direct()) : null);
            DamageSource damagesource = new DamageSource(var1.type(), entity, entity1);
            float f = this.priv_aim(var1, enchantmenttracker$inner_ne, playerentity, entity1, enchantmenttracker$data_ov, var2);
            float f1 = this.priv_tim(playerentity, enchantmenttracker$inner_ne, damagesource, f);
            this.priv_cim(enchantmenttracker$inner_ne, f1);
            this.priv_vim(enchantmenttracker$inner_ne, 0.1F);
        }
    }

    private void priv_yil() {
        for (Entity entity : MINECRAFT_CLIENT.world.getEntities()) {
            if (entity instanceof EndCrystalEntity
                || entity instanceof TntEntity
                || entity instanceof TntMinecartEntity
                || entity instanceof CreeperEntity
                || entity instanceof PersistentProjectileEntity
                || entity instanceof PotionEntity) {
                this.map2.put(entity.getId(), new EnchantmentTracker.Data_ov(entity, entity.getEntityPos(), entity.getVelocity(), this.longValue));
            }
        }

        this.map2.values().removeIf(var1 -> this.longValue - var1.seen() > 10L);
    }

    private static float priv_gim(float var0, ItemStack var1, float var2, boolean var3) {
        float f = var0 * (0.2F + var2 * var2 * 0.8F);
        if (var3) {
            f *= 1.5F;
        }

        int i = priv_pim(var1, "sharpness");
        return i > 0 ? f + (0.5F * (float)i + 0.5F) * var2 : f;
    }

    private static float priv_fim(ItemStack var0, float var1) {
        if (var0.isOf(Items.MACE) && !(var1 <= 1.5F)) {
            float f = var1 <= 3.0F ? 4.0F * var1 : (var1 <= 8.0F ? 12.0F + 2.0F * (var1 - 3.0F) : 22.0F + var1 - 8.0F);
            return f + 0.5F * (float)priv_pim(var0, "density") * var1;
        } else {
            return 0.0F;
        }
    }

    private void priv_dim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        this.priv_qim(var1, var2);
        this.priv_zim(var1, var2);
        this.priv_iim(var1, var2);
        this.priv_uim(var1, var2);
        var2.hp = MathHelper.clamp(var2.hp, 0.5F, var1.getMaxHealth());
    }

    private void priv_aail() {
        HashSet hashset = new HashSet();

        for (Object object : this.queue) {
            if (object instanceof EnchantmentTracker.Data_mk) {
                EnchantmentTracker.Data_mk enchantmenttracker$data_mk = (EnchantmentTracker.Data_mk)object;
                if (enchantmenttracker$data_mk.id() == 4) {
                    hashset.add(enchantmenttracker$data_mk.entity());
                }
            }
        }

        Iterator iterator = this.queue.iterator();

        while (iterator.hasNext()) {
            Object object1 = iterator.next();
            iterator.remove();
            if (object1 instanceof EnchantmentTracker.Data_ll enchantmenttracker$data_ll) {
                this.priv_bbil(enchantmenttracker$data_ll, hashset.contains(enchantmenttracker$data_ll.target()));
            } else {
                if (object1 instanceof EnchantmentTracker.Data_mk) {
                    EnchantmentTracker.Data_mk enchantmenttracker$data_mk1 = (EnchantmentTracker.Data_mk)object1;
                    if (enchantmenttracker$data_mk1.id() == 0) {
                        EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.get(enchantmenttracker$data_mk1.entity());
                        if (enchantmenttracker$inner_ne != null) {
                            enchantmenttracker$inner_ne.lastSwing = this.longValue;
                        }
                        continue;
                    }
                }

                if (object1 instanceof EnchantmentTracker.Data_lm enchantmenttracker$data_lm) {
                    this.priv_jim(enchantmenttracker$data_lm.entity());
                } else if (object1 instanceof EnchantmentTracker.Data_oa enchantmenttracker$data_oa) {
                    this.priv_him(enchantmenttracker$data_oa.pos());
                }
            }
        }
    }

    private void priv_jim(int var1) {
        EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.get(var1);
        if (enchantmenttracker$inner_ne != null) {
            enchantmenttracker$inner_ne.hp = 1.0F;
            enchantmenttracker$inner_ne.effects.clear();
            enchantmenttracker$inner_ne.abs = 0.0F;
            this.priv_eim(enchantmenttracker$inner_ne, StatusEffects.REGENERATION, 1, 900);
            this.priv_eim(enchantmenttracker$inner_ne, StatusEffects.ABSORPTION, 1, 100);
            this.priv_eim(enchantmenttracker$inner_ne, StatusEffects.FIRE_RESISTANCE, 0, 800);
        }
    }

    private double priv_rim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2) {
        if (var2.airborne) {
            return Math.max(0.0, var2.peakY - var1.getY());
        } else {
            return this.longValue - var2.landedAt <= 3L ? var2.lastFall : 0.0;
        }
    }

    private float priv_bim(PlayerEntity var1, EnchantmentTracker.Data_ll var2, EnchantmentTracker.Data_ov var3) {
        Vec3d vec3d = var2.pos().orElse(var3 != null ? var3.pos() : null);
        if (vec3d == null) {
            return 6.0F;
        } else {
            float f = 5.0F;
            if (var3 != null) {
                Entity entity = var3.entity();
                f = entity instanceof EndCrystalEntity
                    ? 6.0F
                    : (
                        entity instanceof TntEntity || entity instanceof TntMinecartEntity
                            ? 4.0F
                            : (entity instanceof CreeperEntity creeperentity ? (creeperentity.isCharged() ? 6.0F : 3.0F) : 5.0F)
                    );
            }

            float f1 = f * 2.0F;
            double d1 = Math.sqrt(var1.squaredDistanceTo(vec3d)) / (double)f1;
            if (d1 > 1.0) {
                return 1.0F;
            } else {
                double d0 = (1.0 - d1) * (double)ExplosionImpl.calculateReceivedDamage(vec3d, var1);
                return (float)((d0 * d0 + d0) / 2.0 * 7.0 * (double)f1 + 1.0);
            }
        }
    }

    private void priv_him(Vec3d var1) {
        EnchantmentTracker.Data_ov enchantmenttracker$data_ov = null;

        for (EnchantmentTracker.Data_ov enchantmenttracker$data_ov1 : this.map2.values()) {
            if (enchantmenttracker$data_ov1.entity() instanceof PotionEntity
                && enchantmenttracker$data_ov1.pos().squaredDistanceTo(var1) < 6.25
                && (enchantmenttracker$data_ov == null || enchantmenttracker$data_ov1.seen() > enchantmenttracker$data_ov.seen())) {
                enchantmenttracker$data_ov = enchantmenttracker$data_ov1;
            }
        }

        if (enchantmenttracker$data_ov != null) {
            PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)((PotionEntity)enchantmenttracker$data_ov.entity())
                .getStack()
                .get(DataComponentTypes.POTION_CONTENTS);
            if (potioncontentscomponent != null) {
                for (Entry entry : this.map.entrySet()) {
                    Entity f = MINECRAFT_CLIENT.world.getEntityById((Integer)entry.getKey());
                    if (f instanceof PlayerEntity) {
                        PlayerEntity playerentity = (PlayerEntity)f;
                        float fx = priv_kim(enchantmenttracker$data_ov.pos(), playerentity);
                        if (!(fx <= 0.0F)) {
                            for (StatusEffectInstance statuseffectinstance : potioncontentscomponent.getEffects()) {
                                if (!statuseffectinstance.getEffectType().equals(StatusEffects.INSTANT_DAMAGE)) {
                                    this.priv_xim((EnchantmentTracker.Inner_ne)entry.getValue(), statuseffectinstance, fx);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private float priv_aim(
        EnchantmentTracker.Data_ll var1, EnchantmentTracker.Inner_ne var2, PlayerEntity var3, Entity var4, EnchantmentTracker.Data_ov var5, boolean var6
    ) {
        RegistryEntry registryentry = var1.type();
        EnchantmentTracker.Data_nz enchantmenttracker$data_nz = this.dataNz;
        if (var4 == MINECRAFT_CLIENT.player
            && enchantmenttracker$data_nz != null
            && enchantmenttracker$data_nz.target() == var1.target()
            && this.longValue - enchantmenttracker$data_nz.at() <= 6L) {
            this.dataNz = null;
            return enchantmenttracker$data_nz.raw();
        } else if (!registryentry.matchesKey(DamageTypes.PLAYER_ATTACK) && !registryentry.matchesKey(DamageTypes.MACE_SMASH)) {
            if (registryentry.isIn(DamageTypeTags.IS_EXPLOSION)) {
                return this.priv_bim(var3, var1, var5);
            } else if (registryentry.isIn(DamageTypeTags.IS_FALL)) {
                return Math.max(1.0F, (float)MathHelper.ceil(this.priv_rim(var3, var2) - 3.0));
            } else if (registryentry.matchesKey(DamageTypes.TRIDENT)) {
                return 8.0F;
            } else if (registryentry.isIn(DamageTypeTags.IS_PROJECTILE)) {
                if (var5 != null && var5.entity() instanceof PersistentProjectileEntity persistentprojectileentity) {
                    float f4 = 2.0F;
                    if (var4 instanceof LivingEntity livingentity) {
                        int i = priv_pim(livingentity.getMainHandStack(), "power");
                        if (i > 0) {
                            f4 += 0.5F * (float)i + 0.5F;
                        }
                    }

                    float f5 = (float)MathHelper.ceil(MathHelper.clamp(var5.velocity().length() * (double)f4, 0.0, 2.147483647E9));
                    return persistentprojectileentity.isCritical() ? f5 + (f5 / 2.0F + 2.0F) / 2.0F : f5;
                } else {
                    return 4.0F;
                }
            } else if (registryentry.matchesKey(DamageTypes.INDIRECT_MAGIC) && var5 != null && var5.entity() instanceof PotionEntity potionentity) {
                float f3 = priv_kim(var5.pos(), var3);
                float[] afloat = new float[]{0.0F};
                PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)potionentity.getStack().get(DataComponentTypes.POTION_CONTENTS);
                if (potioncontentscomponent != null) {
                    potioncontentscomponent.getEffects().forEach(var2x -> {
                        if (var2x.getEffectType().equals(StatusEffects.INSTANT_DAMAGE)) {
                            afloat[0] += (float)((int)((double)(f3 * (float)(6 << var2x.getAmplifier())) + 0.5));
                        }
                    });
                }

                return afloat[0];
            } else if (registryentry.matchesKey(DamageTypes.LAVA)) {
                return 4.0F;
            } else if (registryentry.matchesKey(DamageTypes.MOB_ATTACK)) {
                return 3.0F;
            } else if (registryentry.matchesKey(DamageTypes.THORNS) || registryentry.matchesKey(DamageTypes.DROWN)) {
                return 2.0F;
            } else if (registryentry.matchesKey(DamageTypes.CRAMMING)) {
                return 6.0F;
            } else {
                return registryentry.matchesKey(DamageTypes.FIREWORKS) ? 5.0F : 1.0F;
            }
        } else if (var4 instanceof PlayerEntity playerentity) {
            EnchantmentTracker.Inner_ne enchantmenttracker$inner_ne = this.map.get(playerentity.getId());
            ItemStack itemstack = playerentity.getMainHandStack();
            AttributeModifiersComponent attributemodifierscomponent = (AttributeModifiersComponent)itemstack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            float f = (float)attributemodifierscomponent.applyOperations(EntityAttributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND)
                + priv_oim(enchantmenttracker$inner_ne);
            float f1 = 1.0F;
            if (enchantmenttracker$inner_ne != null && enchantmenttracker$inner_ne.lastSwing != Long.MIN_VALUE) {
                float f2 = 20.0F / (float)attributemodifierscomponent.applyOperations(EntityAttributes.ATTACK_SPEED, 4.0, EquipmentSlot.MAINHAND);
                f1 = MathHelper.clamp(((float)(this.longValue - enchantmenttracker$inner_ne.lastSwing) + 0.5F) / f2, 0.2F, 1.0F);
            }

            if (var6) {
                f1 = Math.max(f1, 0.95F);
            }

            float f6 = enchantmenttracker$inner_ne == null ? 0.0F : (float)this.priv_rim(playerentity, enchantmenttracker$inner_ne);
            return priv_gim(f, itemstack, f1, var6) + (registryentry.matchesKey(DamageTypes.MACE_SMASH) ? priv_fim(itemstack, f6) : 0.0F);
        } else {
            return 4.0F;
        }
    }

    private float priv_tim(PlayerEntity var1, EnchantmentTracker.Inner_ne var2, DamageSource var3, float var4) {
        if (var3.isScaledWithDifficulty()) {
            var4 = switch (MINECRAFT_CLIENT.world.getDifficulty()) {
                case PEACEFUL -> 0.0F;
                case EASY -> Math.min(var4 / 2.0F + 1.0F, var4);
                case HARD -> var4 * 1.5F;
                default -> var4;
            };
        }

        if (var3.isIn(DamageTypeTags.IS_FIRE) && var2.effects.containsKey(StatusEffects.FIRE_RESISTANCE)) {
            return 0.0F;
        } else {
            if (!var3.isIn(DamageTypeTags.BYPASSES_ARMOR)) {
                var4 = DamageUtil.getDamageLeft(var1, var4, var3, (float)var1.getArmor(), (float)var1.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));
            }

            int[] aint = var2.effects.get(StatusEffects.RESISTANCE);
            if (aint != null && !var3.isIn(DamageTypeTags.BYPASSES_RESISTANCE)) {
                var4 *= Math.max(0.0F, 1.0F - 0.2F * (float)(aint[0] + 1));
            }

            if (!var3.isIn(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
                int i = 0;

                for (EquipmentSlot equipmentslot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack itemstack = var1.getEquippedStack(equipmentslot);
                    i += priv_pim(itemstack, "protection");
                    if (var3.isIn(DamageTypeTags.IS_FIRE)) {
                        i += 2 * priv_pim(itemstack, "fire_protection");
                    }

                    if (var3.isIn(DamageTypeTags.IS_EXPLOSION)) {
                        i += 2 * priv_pim(itemstack, "blast_protection");
                    }

                    if (var3.isIn(DamageTypeTags.IS_PROJECTILE)) {
                        i += 2 * priv_pim(itemstack, "projectile_protection");
                    }

                    if (var3.isIn(DamageTypeTags.IS_FALL)) {
                        i += 3 * priv_pim(itemstack, "feather_falling");
                    }
                }

                var4 *= 1.0F - (float)Math.min(i, 20) / 25.0F;
            }

            return Math.max(0.0F, var4);
        }
    }

    private void priv_cim(EnchantmentTracker.Inner_ne var1, float var2) {
        float f = Math.min(var1.abs, var2);
        var1.abs -= f;
        var1.hp = Math.max(0.5F, var1.hp - (var2 - f));
    }

    private void priv_vim(EnchantmentTracker.Inner_ne var1, float var2) {
        var1.exhaustion += var2;

        while (var1.exhaustion >= 4.0F) {
            var1.exhaustion -= 4.0F;
            if (var1.saturation > 0.0F) {
                var1.saturation = Math.max(0.0F, var1.saturation - 1.0F);
            } else {
                var1.food = Math.max(0.0F, var1.food - 1.0F);
            }
        }
    }

    private static float priv_oim(EnchantmentTracker.Inner_ne var0) {
        int[] aint = var0 == null ? null : var0.effects.get(StatusEffects.STRENGTH);
        return aint == null ? 0.0F : 3.0F * (float)(aint[0] + 1);
    }

    private static int priv_pim(ItemStack var0, String var1) {
        if (var0.isEmpty()) {
            return 0;
        } else {
            ItemEnchantmentsComponent itemenchantmentscomponent = var0.getEnchantments();

            for (RegistryEntry registryentry : itemenchantmentscomponent.getEnchantments()) {
                if (registryentry.getIdAsString().endsWith(":" + var1)) {
                    return itemenchantmentscomponent.getLevel(registryentry);
                }
            }

            return 0;
        }
    }

    private static float priv_kim(Vec3d var0, PlayerEntity var1) {
        double d0 = var1.squaredDistanceTo(var0);
        return d0 >= 16.0 ? 0.0F : (float)(1.0 - Math.sqrt(d0) / 4.0);
    }

    private void priv_eim(EnchantmentTracker.Inner_ne var1, RegistryEntry<StatusEffect> var2, int var3, int var4) {
        int[] aint = var1.effects.get(var2);
        if (aint == null || aint[0] <= var3 && (aint[0] != var3 || aint[1] < var4)) {
            var1.effects.put(var2, new int[]{var3, var4});
            if (var2.equals(StatusEffects.ABSORPTION)) {
                var1.abs = Math.max(var1.abs, 4.0F * (float)(var3 + 1));
            }
        }
    }

    public void onOwnAttack(LivingEntity var1) {
        if (MINECRAFT_CLIENT.player != null) {
            float f = MINECRAFT_CLIENT.player.getAttackCooldownProgress(0.5F);
            boolean flag = f > 0.9F
                && MINECRAFT_CLIENT.player.fallDistance > 0.0
                && !MINECRAFT_CLIENT.player.isOnGround()
                && !MINECRAFT_CLIENT.player.isClimbing()
                && !MINECRAFT_CLIENT.player.isTouchingWater()
                && !MINECRAFT_CLIENT.player.hasVehicle()
                && !MINECRAFT_CLIENT.player.isSprinting();
            ItemStack itemstack = MINECRAFT_CLIENT.player.getMainHandStack();
            float f1 = (float)MINECRAFT_CLIENT.player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
            float f2 = priv_gim(f1, itemstack, f, flag) + priv_fim(itemstack, (float)MINECRAFT_CLIENT.player.fallDistance);
            this.dataNz = new EnchantmentTracker.Data_nz(var1.getId(), f2, this.longValue);
        }
    }

    private void priv_sim(EnchantmentTracker.Inner_ne var1, ItemStack var2, ConsumableComponent var3) {
        FoodComponent foodcomponent = (FoodComponent)var2.get(DataComponentTypes.FOOD);
        if (foodcomponent != null) {
            var1.food = Math.min(20.0F, var1.food + (float)foodcomponent.nutrition());
            var1.saturation = Math.min(var1.food, var1.saturation + foodcomponent.saturation());
        }

        for (ConsumeEffect consumeeffect : var3.onConsumeEffects()) {
            if (consumeeffect instanceof ApplyEffectsConsumeEffect) {
                ApplyEffectsConsumeEffect applyeffectsconsumeeffect = (ApplyEffectsConsumeEffect)consumeeffect;

                for (StatusEffectInstance statuseffectinstance : applyeffectsconsumeeffect.effects()) {
                    this.priv_xim(var1, statuseffectinstance, 1.0F);
                }
            } else if (consumeeffect instanceof ClearAllEffectsConsumeEffect) {
                var1.effects.clear();
                var1.abs = 0.0F;
            }
        }

        PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)var2.get(DataComponentTypes.POTION_CONTENTS);
        if (potioncontentscomponent != null) {
            for (StatusEffectInstance statuseffectinstance1 : potioncontentscomponent.getEffects()) {
                this.priv_xim(var1, statuseffectinstance1, 1.0F);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ll(int target, RegistryEntry<DamageType> type, int cause, int direct, Optional<Vec3d> pos) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_lm(int entity) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mk(int entity, int id) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_nz(int target, float raw, long at) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_oa(Vec3d pos) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ov(Entity entity, Vec3d pos, Vec3d velocity, long seen) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ne {
        public boolean trusted;
        public boolean absTrusted;
        public float hp;
        public float abs;
        public float lastServerHp = -1.0F;
        public float lastServerAbs = -1.0F;
        public float food = 20.0F;
        public float saturation;
        public float exhaustion;
        public int regenTimer;
        public int eatTicks;
        public ItemStack eating = ItemStack.EMPTY;
        public boolean airborne;
        public boolean wasOnGround = true;
        public double peakY;
        public double lastFall;
        public double prevX;
        public double prevZ;
        public long landedAt = Long.MIN_VALUE;
        public long lastSwing = Long.MIN_VALUE;
        public final Map<RegistryEntry<StatusEffect>, int[]> effects = new HashMap<>();
    }
}
