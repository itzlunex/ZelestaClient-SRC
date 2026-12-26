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

    public float[] get(LivingEntity living) {
        EnchantmentTracker.Inner_ne inner = this.map.get(living.getId());
        return inner != null && !inner.trusted
            ? new float[]{inner.hp, inner.abs}
            : null;
    }

    public void tick(Iterable<? extends PlayerEntity> players) {
        if (MINECRAFT_CLIENT.world != null && MINECRAFT_CLIENT.player != null) {
            this.longValue++;
            this.trackCrystals();
            HashSet set = new HashSet();

            for (PlayerEntity player : players) {
                if (player != MINECRAFT_CLIENT.player) {
                    set.add(player.getId());
                    EnchantmentTracker.Inner_ne ifAbsent = this.map.computeIfAbsent(player.getId(), var1x -> {
                        EnchantmentTracker.Inner_ne inner = new EnchantmentTracker.Inner_ne();
                        inner.hp = player.getHealth();
                        inner.abs = player.getAbsorptionAmount();
                        inner.peakY = player.getY();
                        inner.prevX = player.getX();
                        inner.prevZ = player.getZ();
                        return inner;
                    });
                    this.syncHealth(player, ifAbsent);
                }
            }

            this.map.keySet().retainAll(set);
            this.processPackets();

            for (PlayerEntity player : players) {
                EnchantmentTracker.Inner_ne inner = this.map.get(player.getId());
                if (inner != null) {
                    this.tickPlayer(player, inner);
                }
            }
        }
    }

    private void applyEffect(EnchantmentTracker.Inner_ne inner, StatusEffectInstance effect, float var3) {
        RegistryEntry effectType = effect.getEffectType();
        int amplifier = effect.getAmplifier();
        if (effectType.equals(StatusEffects.INSTANT_HEALTH)) {
            inner.hp += (float)((int)((double)(var3 * (float)(4 << amplifier)) + 0.5));
        } else if (effectType.equals(StatusEffects.INSTANT_DAMAGE)) {
            this.applyDamage(inner, (float)((int)((double)(var3 * (float)(6 << amplifier)) + 0.5)));
        } else {
            int j = effect.isInfinite() ? Integer.MAX_VALUE : (int)((double)(var3 * (float)effect.getDuration()) + 0.5);
            if (j > 20) {
                this.addEffect(inner, effectType, amplifier, j);
            }
        }
    }

    private void updateMovement(PlayerEntity player, EnchantmentTracker.Inner_ne inner) {
        boolean wasOnGround = player.isOnGround() || player.isTouchingWater() || player.isClimbing() || player.hasVehicle() || player.isGliding();
        if (wasOnGround) {
            if (inner.airborne) {
                inner.lastFall = Math.max(0.0, inner.peakY - player.getY());
                inner.landedAt = this.longValue;
            }

            inner.airborne = false;
            inner.peakY = player.getY();
        } else {
            if (!inner.airborne) {
                inner.airborne = true;
                inner.peakY = player.getY();
                if (inner.wasOnGround) {
                    this.addExhaustion(inner, player.isSprinting() ? 0.2F : 0.05F);
                }
            }

            inner.peakY = Math.max(inner.peakY, player.getY());
        }

        inner.wasOnGround = wasOnGround;
        if (player.isSprinting()) {
            double d0 = player.getX() - inner.prevX;
            double d1 = player.getZ() - inner.prevZ;
            this.addExhaustion(inner, 0.1F * (float)Math.min(1.0, Math.sqrt(d0 * d0 + d1 * d1)));
        }

        inner.prevX = player.getX();
        inner.prevZ = player.getZ();
    }

    private void tickEffects(PlayerEntity player, EnchantmentTracker.Inner_ne inner) {
        Iterator iterator = inner.effects.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            int[] aint = (int[])entry.getValue();
            if (((RegistryEntry)entry.getKey()).equals(StatusEffects.REGENERATION)) {
                int i = Math.max(1, 50 >> aint[0]);
                if (aint[1] % i == 0) {
                    inner.hp++;
                }
            }

            if (aint[1] != Integer.MAX_VALUE && --aint[1] <= 0) {
                iterator.remove();
                if (((RegistryEntry)entry.getKey()).equals(StatusEffects.ABSORPTION) && !inner.absTrusted) {
                    inner.abs = 0.0F;
                }
            }
        }
    }

    private void tickRegeneration(PlayerEntity player, EnchantmentTracker.Inner_ne inner) {
        if (inner.hp >= player.getMaxHealth()) {
            inner.regenTimer = 0;
        } else {
            inner.regenTimer++;
            if (inner.saturation > 0.0F && inner.food >= 20.0F) {
                if (inner.regenTimer >= 10) {
                    float saturation = Math.min(inner.saturation, 6.0F);
                    inner.hp += saturation / 6.0F;
                    this.addExhaustion(inner, saturation);
                    inner.regenTimer = 0;
                }
            } else if (inner.food >= 18.0F && inner.regenTimer >= 80) {
                inner.hp++;
                this.addExhaustion(inner, 6.0F);
                inner.regenTimer = 0;
            }
        }
    }

    private void tickEating(PlayerEntity player, EnchantmentTracker.Inner_ne inner) {
        ItemStack stack = player.isUsingItem() ? player.getActiveItem() : ItemStack.EMPTY;
        boolean flag = stack.contains(DataComponentTypes.CONSUMABLE) && !stack.isOf(Items.SHIELD);
        if (!flag) {
            if (!inner.eating.isEmpty()) {
                ConsumableComponent consumableComponent = (ConsumableComponent)inner.eating.get(DataComponentTypes.CONSUMABLE);
                if (consumableComponent != null && inner.eatTicks >= consumableComponent.getConsumeTicks() - 3) {
                    this.finishEating(inner, inner.eating, consumableComponent);
                }

                inner.eating = ItemStack.EMPTY;
                inner.eatTicks = 0;
            }
        } else {
            if (inner.eating.isEmpty() || !ItemStack.areItemsEqual(inner.eating, stack)) {
                inner.eating = stack.copy();
                inner.eatTicks = 0;
            }

            inner.eatTicks++;
        }
    }

    public void onPacket(Packet<?> packet) {
        if (packet instanceof EntityDamageS2CPacket entityDamageS2CPacket) {
            this.queue
                .add(
                    new EnchantmentTracker.Data_ll(
                        entityDamageS2CPacket.entityId(),
                        entityDamageS2CPacket.sourceType(),
                        entityDamageS2CPacket.sourceCauseId(),
                        entityDamageS2CPacket.sourceDirectId(),
                        entityDamageS2CPacket.sourcePosition()
                    )
                );
        } else if (packet instanceof EntityAnimationS2CPacket entityAnimationS2CPacket) {
            this.queue.add(new EnchantmentTracker.Data_mk(entityAnimationS2CPacket.getEntityId(), entityAnimationS2CPacket.getAnimationId()));
        } else {
            if (packet instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 35 && MINECRAFT_CLIENT.world != null) {
                Entity entity = entityStatusS2CPacket.getEntity(MINECRAFT_CLIENT.world);
                if (entity != null) {
                    this.queue.add(new EnchantmentTracker.Data_lm(entity.getId()));
                }

                return;
            }

            if (packet instanceof WorldEventS2CPacket worldEventS2CPacket && (worldEventS2CPacket.getEventId() == 2002 || worldEventS2CPacket.getEventId() == 2007)) {
                this.queue.add(new EnchantmentTracker.Data_oa(Vec3d.ofCenter(worldEventS2CPacket.getPos())));
            }
        }
    }

    private void syncHealth(PlayerEntity player, EnchantmentTracker.Inner_ne ifAbsent) {
        float health = player.getHealth();
        if (ifAbsent.lastServerHp >= 0.0F && health != ifAbsent.lastServerHp || health > 0.0F && health < player.getMaxHealth() - 0.01F) {
            ifAbsent.trusted = true;
        }

        ifAbsent.lastServerHp = health;
        float absorptionAmount = player.getAbsorptionAmount();
        if (ifAbsent.lastServerAbs >= 0.0F && absorptionAmount != ifAbsent.lastServerAbs) {
            ifAbsent.absTrusted = true;
        }

        ifAbsent.lastServerAbs = absorptionAmount;
        if (ifAbsent.absTrusted) {
            ifAbsent.abs = absorptionAmount;
        }
    }

    private void handleDamage(EnchantmentTracker.Data_ll data, boolean var2) {
        EnchantmentTracker.Inner_ne inner = this.map.get(data.target());
        if (inner != null && MINECRAFT_CLIENT.world.getEntityById(data.target()) instanceof PlayerEntity entityById) {
            Entity entityById2 = data.cause() >= 0 ? MINECRAFT_CLIENT.world.getEntityById(data.cause()) : null;
            EnchantmentTracker.Data_ov data2 = this.map2.get(data.direct());
            Entity entity = data2 != null
                ? data2.entity()
                : (data.direct() >= 0 ? MINECRAFT_CLIENT.world.getEntityById(data.direct()) : null);
            DamageSource damageSource = new DamageSource(data.type(), entity, entityById2);
            float damageLeft = this.damageFor(data, inner, entityById, entityById2, data2, var2);
            float f1 = this.reduceDamage(entityById, inner, damageSource, damageLeft);
            this.applyDamage(inner, f1);
            this.addExhaustion(inner, 0.1F);
        }
    }

    private void trackCrystals() {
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

        this.map2.values().removeIf(data -> this.longValue - data.seen() > 10L);
    }

    private static float meleeDamage(float attributeValue, ItemStack mainHandStack, float attackCooldownProgress, boolean var3) {
        float f = attributeValue * (0.2F + attackCooldownProgress * attackCooldownProgress * 0.8F);
        if (var3) {
            f *= 1.5F;
        }

        int i = enchantmentLevel(mainHandStack, "sharpness");
        return i > 0 ? f + (0.5F * (float)i + 0.5F) * attackCooldownProgress : f;
    }

    private static float maceBonus(ItemStack mainHandStack, float fallDistance) {
        if (mainHandStack.isOf(Items.MACE) && !(fallDistance <= 1.5F)) {
            float f = fallDistance <= 3.0F ? 4.0F * fallDistance : (fallDistance <= 8.0F ? 12.0F + 2.0F * (fallDistance - 3.0F) : 22.0F + fallDistance - 8.0F);
            return f + 0.5F * (float)enchantmentLevel(mainHandStack, "density") * fallDistance;
        } else {
            return 0.0F;
        }
    }

    private void tickPlayer(PlayerEntity player, EnchantmentTracker.Inner_ne inner) {
        this.updateMovement(player, inner);
        this.tickEating(player, inner);
        this.tickEffects(player, inner);
        this.tickRegeneration(player, inner);
        inner.hp = MathHelper.clamp(inner.hp, 0.5F, player.getMaxHealth());
    }

    private void processPackets() {
        HashSet set = new HashSet();

        for (Object object : this.queue) {
            if (object instanceof EnchantmentTracker.Data_mk) {
                EnchantmentTracker.Data_mk data = (EnchantmentTracker.Data_mk)object;
                if (data.id() == 4) {
                    set.add(data.entity());
                }
            }
        }

        Iterator iterator = this.queue.iterator();

        while (iterator.hasNext()) {
            Object object = iterator.next();
            iterator.remove();
            if (object instanceof EnchantmentTracker.Data_ll data) {
                this.handleDamage(data, set.contains(data.target()));
            } else {
                if (object instanceof EnchantmentTracker.Data_mk) {
                    EnchantmentTracker.Data_mk data2 = (EnchantmentTracker.Data_mk)object;
                    if (data2.id() == 0) {
                        EnchantmentTracker.Inner_ne inner = this.map.get(data2.entity());
                        if (inner != null) {
                            inner.lastSwing = this.longValue;
                        }
                        continue;
                    }
                }

                if (object instanceof EnchantmentTracker.Data_lm data2) {
                    this.handleTotem(data2.entity());
                } else if (object instanceof EnchantmentTracker.Data_oa data3) {
                    this.handleExplosion(data3.pos());
                }
            }
        }
    }

    private void handleTotem(int var1) {
        EnchantmentTracker.Inner_ne inner = this.map.get(var1);
        if (inner != null) {
            inner.hp = 1.0F;
            inner.effects.clear();
            inner.abs = 0.0F;
            this.addEffect(inner, StatusEffects.REGENERATION, 1, 900);
            this.addEffect(inner, StatusEffects.ABSORPTION, 1, 100);
            this.addEffect(inner, StatusEffects.FIRE_RESISTANCE, 0, 800);
        }
    }

    private double fallDistance(PlayerEntity entityById, EnchantmentTracker.Inner_ne inner) {
        if (inner.airborne) {
            return Math.max(0.0, inner.peakY - entityById.getY());
        } else {
            return this.longValue - inner.landedAt <= 3L ? inner.lastFall : 0.0;
        }
    }

    private float explosionDamage(PlayerEntity entityById, EnchantmentTracker.Data_ll data, EnchantmentTracker.Data_ov data2) {
        Vec3d vec = data.pos().orElse(data2 != null ? data2.pos() : null);
        if (vec == null) {
            return 6.0F;
        } else {
            float f = 5.0F;
            if (data2 != null) {
                Entity entity = data2.entity();
                f = entity instanceof EndCrystalEntity
                    ? 6.0F
                    : (
                        entity instanceof TntEntity || entity instanceof TntMinecartEntity
                            ? 4.0F
                            : (entity instanceof CreeperEntity creeperEntity ? (creeperEntity.isCharged() ? 6.0F : 3.0F) : 5.0F)
                    );
            }

            float f1 = f * 2.0F;
            double d1 = Math.sqrt(entityById.squaredDistanceTo(vec)) / (double)f1;
            if (d1 > 1.0) {
                return 1.0F;
            } else {
                double d0 = (1.0 - d1) * (double)ExplosionImpl.calculateReceivedDamage(vec, entityById);
                return (float)((d0 * d0 + d0) / 2.0 * 7.0 * (double)f1 + 1.0);
            }
        }
    }

    private void handleExplosion(Vec3d vec) {
        EnchantmentTracker.Data_ov data = null;

        for (EnchantmentTracker.Data_ov data2 : this.map2.values()) {
            if (data2.entity() instanceof PotionEntity
                && data2.pos().squaredDistanceTo(vec) < 6.25
                && (data == null || data2.seen() > data.seen())) {
                data = data2;
            }
        }

        if (data != null) {
            PotionContentsComponent potionContentsComponent = (PotionContentsComponent)((PotionEntity)data.entity())
                .getStack()
                .get(DataComponentTypes.POTION_CONTENTS);
            if (potionContentsComponent != null) {
                for (Entry entry : this.map.entrySet()) {
                    Entity entityById = MINECRAFT_CLIENT.world.getEntityById((Integer)entry.getKey());
                    if (entityById instanceof PlayerEntity) {
                        PlayerEntity entityById2 = (PlayerEntity)entityById;
                        float fx = exposureFactor(data.pos(), entityById2);
                        if (!(fx <= 0.0F)) {
                            for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                                if (!effect.getEffectType().equals(StatusEffects.INSTANT_DAMAGE)) {
                                    this.applyEffect((EnchantmentTracker.Inner_ne)entry.getValue(), effect, fx);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private float damageFor(
        EnchantmentTracker.Data_ll data, EnchantmentTracker.Inner_ne inner, PlayerEntity entityById, Entity entityById2, EnchantmentTracker.Data_ov data2, boolean var6
    ) {
        RegistryEntry registryEntry = data.type();
        EnchantmentTracker.Data_nz data3 = this.dataNz;
        if (entityById2 == MINECRAFT_CLIENT.player
            && data3 != null
            && data3.target() == data.target()
            && this.longValue - data3.at() <= 6L) {
            this.dataNz = null;
            return data3.raw();
        } else if (!registryEntry.matchesKey(DamageTypes.PLAYER_ATTACK) && !registryEntry.matchesKey(DamageTypes.MACE_SMASH)) {
            if (registryEntry.isIn(DamageTypeTags.IS_EXPLOSION)) {
                return this.explosionDamage(entityById, data, data2);
            } else if (registryEntry.isIn(DamageTypeTags.IS_FALL)) {
                return Math.max(1.0F, (float)MathHelper.ceil(this.fallDistance(entityById, inner) - 3.0));
            } else if (registryEntry.matchesKey(DamageTypes.TRIDENT)) {
                return 8.0F;
            } else if (registryEntry.isIn(DamageTypeTags.IS_PROJECTILE)) {
                if (data2 != null && data2.entity() instanceof PersistentProjectileEntity persistentProjectileEntity) {
                    float f4 = 2.0F;
                    if (entityById2 instanceof LivingEntity living) {
                        int i = enchantmentLevel(living.getMainHandStack(), "power");
                        if (i > 0) {
                            f4 += 0.5F * (float)i + 0.5F;
                        }
                    }

                    float clamped = (float)MathHelper.ceil(MathHelper.clamp(data2.velocity().length() * (double)f4, 0.0, 2.147483647E9));
                    return persistentProjectileEntity.isCritical() ? clamped + (clamped / 2.0F + 2.0F) / 2.0F : clamped;
                } else {
                    return 4.0F;
                }
            } else if (registryEntry.matchesKey(DamageTypes.INDIRECT_MAGIC) && data2 != null && data2.entity() instanceof PotionEntity potionEntity) {
                float f3 = exposureFactor(data2.pos(), entityById);
                float[] afloat = new float[]{0.0F};
                PotionContentsComponent potionContentsComponent = (PotionContentsComponent)potionEntity.getStack().get(DataComponentTypes.POTION_CONTENTS);
                if (potionContentsComponent != null) {
                    potionContentsComponent.getEffects().forEach(statusEffectInstance -> {
                        if (statusEffectInstance.getEffectType().equals(StatusEffects.INSTANT_DAMAGE)) {
                            afloat[0] += (float)((int)((double)(f3 * (float)(6 << statusEffectInstance.getAmplifier())) + 0.5));
                        }
                    });
                }

                return afloat[0];
            } else if (registryEntry.matchesKey(DamageTypes.LAVA)) {
                return 4.0F;
            } else if (registryEntry.matchesKey(DamageTypes.MOB_ATTACK)) {
                return 3.0F;
            } else if (registryEntry.matchesKey(DamageTypes.THORNS) || registryEntry.matchesKey(DamageTypes.DROWN)) {
                return 2.0F;
            } else if (registryEntry.matchesKey(DamageTypes.CRAMMING)) {
                return 6.0F;
            } else {
                return registryEntry.matchesKey(DamageTypes.FIREWORKS) ? 5.0F : 1.0F;
            }
        } else if (entityById2 instanceof PlayerEntity entityById3) {
            EnchantmentTracker.Inner_ne inner2 = this.map.get(entityById3.getId());
            ItemStack mainHandStack = entityById3.getMainHandStack();
            AttributeModifiersComponent orDefault = (AttributeModifiersComponent)mainHandStack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            float attributeValue = (float)orDefault.applyOperations(EntityAttributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND)
                + strengthBonus(inner2);
            float clamped = 1.0F;
            if (inner2 != null && inner2.lastSwing != Long.MIN_VALUE) {
                float f2 = 20.0F / (float)orDefault.applyOperations(EntityAttributes.ATTACK_SPEED, 4.0, EquipmentSlot.MAINHAND);
                clamped = MathHelper.clamp(((float)(this.longValue - inner2.lastSwing) + 0.5F) / f2, 0.2F, 1.0F);
            }

            if (var6) {
                clamped = Math.max(clamped, 0.95F);
            }

            float fallDistance = inner2 == null ? 0.0F : (float)this.fallDistance(entityById3, inner2);
            return meleeDamage(attributeValue, mainHandStack, clamped, var6) + (registryEntry.matchesKey(DamageTypes.MACE_SMASH) ? maceBonus(mainHandStack, fallDistance) : 0.0F);
        } else {
            return 4.0F;
        }
    }

    private float reduceDamage(PlayerEntity entityById, EnchantmentTracker.Inner_ne inner, DamageSource damageSource, float damageLeft) {
        if (damageSource.isScaledWithDifficulty()) {
            damageLeft = switch (MINECRAFT_CLIENT.world.getDifficulty()) {
                case PEACEFUL -> 0.0F;
                case EASY -> Math.min(damageLeft / 2.0F + 1.0F, damageLeft);
                case HARD -> damageLeft * 1.5F;
                default -> damageLeft;
            };
        }

        if (damageSource.isIn(DamageTypeTags.IS_FIRE) && inner.effects.containsKey(StatusEffects.FIRE_RESISTANCE)) {
            return 0.0F;
        } else {
            if (!damageSource.isIn(DamageTypeTags.BYPASSES_ARMOR)) {
                damageLeft = DamageUtil.getDamageLeft(entityById, damageLeft, damageSource, (float)entityById.getArmor(), (float)entityById.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));
            }

            int[] aint = inner.effects.get(StatusEffects.RESISTANCE);
            if (aint != null && !damageSource.isIn(DamageTypeTags.BYPASSES_RESISTANCE)) {
                damageLeft *= Math.max(0.0F, 1.0F - 0.2F * (float)(aint[0] + 1));
            }

            if (!damageSource.isIn(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
                int i = 0;

                for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack equippedStack = entityById.getEquippedStack(equipmentSlot);
                    i += enchantmentLevel(equippedStack, "protection");
                    if (damageSource.isIn(DamageTypeTags.IS_FIRE)) {
                        i += 2 * enchantmentLevel(equippedStack, "fire_protection");
                    }

                    if (damageSource.isIn(DamageTypeTags.IS_EXPLOSION)) {
                        i += 2 * enchantmentLevel(equippedStack, "blast_protection");
                    }

                    if (damageSource.isIn(DamageTypeTags.IS_PROJECTILE)) {
                        i += 2 * enchantmentLevel(equippedStack, "projectile_protection");
                    }

                    if (damageSource.isIn(DamageTypeTags.IS_FALL)) {
                        i += 3 * enchantmentLevel(equippedStack, "feather_falling");
                    }
                }

                damageLeft *= 1.0F - (float)Math.min(i, 20) / 25.0F;
            }

            return Math.max(0.0F, damageLeft);
        }
    }

    private void applyDamage(EnchantmentTracker.Inner_ne inner, float var2) {
        float f = Math.min(inner.abs, var2);
        inner.abs -= f;
        inner.hp = Math.max(0.5F, inner.hp - (var2 - f));
    }

    private void addExhaustion(EnchantmentTracker.Inner_ne inner, float saturation) {
        inner.exhaustion += saturation;

        while (inner.exhaustion >= 4.0F) {
            inner.exhaustion -= 4.0F;
            if (inner.saturation > 0.0F) {
                inner.saturation = Math.max(0.0F, inner.saturation - 1.0F);
            } else {
                inner.food = Math.max(0.0F, inner.food - 1.0F);
            }
        }
    }

    private static float strengthBonus(EnchantmentTracker.Inner_ne inner) {
        int[] aint = inner == null ? null : inner.effects.get(StatusEffects.STRENGTH);
        return aint == null ? 0.0F : 3.0F * (float)(aint[0] + 1);
    }

    private static int enchantmentLevel(ItemStack mainHandStack, String text) {
        if (mainHandStack.isEmpty()) {
            return 0;
        } else {
            ItemEnchantmentsComponent enchantments = mainHandStack.getEnchantments();

            for (RegistryEntry enchantment : enchantments.getEnchantments()) {
                if (enchantment.getIdAsString().endsWith(":" + text)) {
                    return enchantments.getLevel(enchantment);
                }
            }

            return 0;
        }
    }

    private static float exposureFactor(Vec3d vec, PlayerEntity entityById) {
        double squaredDistance = entityById.squaredDistanceTo(vec);
        return squaredDistance >= 16.0 ? 0.0F : (float)(1.0 - Math.sqrt(squaredDistance) / 4.0);
    }

    private void addEffect(EnchantmentTracker.Inner_ne inner, RegistryEntry<StatusEffect> registryEntry, int amplifier, int var4) {
        int[] aint = inner.effects.get(registryEntry);
        if (aint == null || aint[0] <= amplifier && (aint[0] != amplifier || aint[1] < var4)) {
            inner.effects.put(registryEntry, new int[]{amplifier, var4});
            if (registryEntry.equals(StatusEffects.ABSORPTION)) {
                inner.abs = Math.max(inner.abs, 4.0F * (float)(amplifier + 1));
            }
        }
    }

    public void onOwnAttack(LivingEntity living) {
        if (MINECRAFT_CLIENT.player != null) {
            float attackCooldownProgress = MINECRAFT_CLIENT.player.getAttackCooldownProgress(0.5F);
            boolean flag = attackCooldownProgress > 0.9F
                && MINECRAFT_CLIENT.player.fallDistance > 0.0
                && !MINECRAFT_CLIENT.player.isOnGround()
                && !MINECRAFT_CLIENT.player.isClimbing()
                && !MINECRAFT_CLIENT.player.isTouchingWater()
                && !MINECRAFT_CLIENT.player.hasVehicle()
                && !MINECRAFT_CLIENT.player.isSprinting();
            ItemStack mainHandStack = MINECRAFT_CLIENT.player.getMainHandStack();
            float attributeValue = (float)MINECRAFT_CLIENT.player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
            float raw = meleeDamage(attributeValue, mainHandStack, attackCooldownProgress, flag) + maceBonus(mainHandStack, (float)MINECRAFT_CLIENT.player.fallDistance);
            this.dataNz = new EnchantmentTracker.Data_nz(living.getId(), raw, this.longValue);
        }
    }

    private void finishEating(EnchantmentTracker.Inner_ne inner, ItemStack eating, ConsumableComponent consumableComponent) {
        FoodComponent foodComponent = (FoodComponent)eating.get(DataComponentTypes.FOOD);
        if (foodComponent != null) {
            inner.food = Math.min(20.0F, inner.food + (float)foodComponent.nutrition());
            inner.saturation = Math.min(inner.food, inner.saturation + foodComponent.saturation());
        }

        for (ConsumeEffect consumeEffect : consumableComponent.onConsumeEffects()) {
            if (consumeEffect instanceof ApplyEffectsConsumeEffect) {
                ApplyEffectsConsumeEffect applyEffectsConsumeEffect = (ApplyEffectsConsumeEffect)consumeEffect;

                for (StatusEffectInstance effect : applyEffectsConsumeEffect.effects()) {
                    this.applyEffect(inner, effect, 1.0F);
                }
            } else if (consumeEffect instanceof ClearAllEffectsConsumeEffect) {
                inner.effects.clear();
                inner.abs = 0.0F;
            }
        }

        PotionContentsComponent potionContentsComponent = (PotionContentsComponent)eating.get(DataComponentTypes.POTION_CONTENTS);
        if (potionContentsComponent != null) {
            for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                this.applyEffect(inner, effect, 1.0F);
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
