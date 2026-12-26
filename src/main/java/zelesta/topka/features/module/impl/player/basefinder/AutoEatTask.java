package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.engine.Client;

@Environment(EnvType.CLIENT)
public final class AutoEatTask {
    private static final double DOUBLE_VALUE = 48.0;
    private static final int INT_VALUE = 70;
    private static final double DOUBLE_VALUE_2 = 3.4;
    private static final int INT_VALUE_2 = 12;
    private static final int INT_VALUE_3 = 120;
    private final List<AutoEatTask.Alarm> alarms = new ArrayList<>();
    private String who = "";
    private UUID uuid;
    private boolean below;
    private boolean flag;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private int intValue6;
    private boolean flag2;
    private int intValue7;
    private boolean feeding;
    private int intValue8;
    private int intValue9 = -1;
    private int intValue10;
    private int intValue11;
    private int intValue12;
    private MobEntity foe;
    private boolean flag3;

    public void reset() {
        this.alarms.clear();
        this.flag = false;
        this.flag2 = false;
        this.intValue2 = 0;
        this.uuid = null;
        this.below = false;
        this.intValue3 = 0;
        this.foe = null;
    }

    public void stop(MinecraftClient var1) {
        if (this.feeding) {
            this.feeding = false;
            this.priv_jgy(var1);
        }

        this.foe = null;
    }

    public boolean needed(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, AutoEatTask.Data_qg var4) {
        return this.feeding
            || this.foe != null
            || !var3.totemReady && var3.totemSlot != -1
            || this.intValue >= this.intValue4 && priv_dgy(var2, var3) != -1
            || var4.fight() && priv_xgy(var1, var2) != null;
    }

    public boolean tick(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, AutoEatTask.Data_qg var4, boolean var5, BotControls var6) {
        this.intValue++;
        this.priv_kgy(var1, var2, var3, var4);
        if (!var3.totemReady && var3.totemSlot != -1 && !this.feeding && this.intValue >= this.intValue5 && (var5 || var2.isOnGround())) {
            var6.keys(false, false, false, false, false, false);
            if (this.priv_hgy(InventoryActions.toOffhand(var1, var2, var3.totemSlot))) {
                return true;
            }
        }

        return this.priv_qgy(var1, var2, var3, var5, var6) ? true : !var5 && var4.fight() && this.priv_zgy(var1, var2, var3, var6);
    }

    public static boolean eligible(double var0, double var2, double var4, boolean var6, boolean var7) {
        return var7 && var0 < 0.0 || var6 && var2 <= var4 * var4;
    }

    public String who() {
        return this.who;
    }

    public boolean feeding() {
        return this.feeding;
    }

    public boolean burning() {
        return this.intValue7 > 0;
    }

    private void priv_jgy(MinecraftClient var1) {
        if (this.flag3) {
            this.flag3 = false;
            var1.options.useKey.setPressed(false);
        }
    }

    public List<AutoEatTask.Alarm> alarms() {
        return this.alarms;
    }

    private void priv_kgy(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, AutoEatTask.Data_qg var4) {
        this.alarms.clear();
        if ((double)var2.getHealth() <= var4.health() * 2.0 && !var2.isCreative()) {
            this.alarms.add(AutoEatTask.Alarm.HEALTH);
        }

        if (var2.isSubmergedInWater() && var2.getAir() < 70 && !var2.isCreative() && !var2.hasStatusEffect(StatusEffects.WATER_BREATHING)) {
            this.alarms.add(AutoEatTask.Alarm.AIR);
        }

        if (this.intValue % 5 == 0 && var1.world != null) {
            this.flag2 = false;

            for (Entity entity : var1.world.getEntities()) {
                this.flag2 = this.flag2 | (entity instanceof WardenEntity && entity.squaredDistanceTo(var2) < 2304.0);
            }
        }

        if (this.flag2 && !var2.isCreative()) {
            this.alarms.add(AutoEatTask.Alarm.WARDEN);
        }

        if (var3.totems > 0) {
            this.flag = true;
        } else if (this.flag) {
            this.alarms.add(AutoEatTask.Alarm.TOTEM);
        }

        PlayerEntity playerentity1 = null;
        if ((var4.strangers() || var4.underground()) && var1.world != null) {
            for (PlayerEntity playerentity : var1.world.getPlayers()) {
                if (playerentity != var2
                    && playerentity.isAlive()
                    && !playerentity.isSpectator()
                    && !Client.get().friendManager().isFriend(playerentity.getGameProfile().name())
                    && eligible(playerentity.getY(), playerentity.squaredDistanceTo(var2), var4.range(), var4.strangers(), var4.underground())
                    && (
                        playerentity1 == null
                            || var4.underground() && playerentity.getY() < 0.0 && playerentity1.getY() >= 0.0
                            || (!var4.underground() || playerentity.getY() < 0.0 == playerentity1.getY() < 0.0)
                                && playerentity.getUuid().equals(this.uuid)
                    )) {
                    playerentity1 = playerentity;
                }
            }
        }

        this.intValue2 = playerentity1 == null ? 0 : (playerentity1.getUuid().equals(this.uuid) ? this.intValue2 + 1 : 1);
        this.uuid = playerentity1 == null ? null : playerentity1.getUuid();
        this.below = var4.underground() && playerentity1 != null && playerentity1.getY() < 0.0;
        if (playerentity1 != null && this.intValue2 >= 12) {
            this.alarms.add(AutoEatTask.Alarm.PLAYER);
            this.who = playerentity1.getGameProfile().name();
        }
    }

    public MobEntity foe() {
        return this.foe;
    }

    private boolean priv_hgy(boolean var1) {
        if (var1) {
            this.intValue6 = 0;
            return true;
        } else if (++this.intValue6 > 14) {
            this.intValue6 = 0;
            this.intValue5 = this.intValue + 80;
            return false;
        } else {
            return true;
        }
    }

    private boolean priv_qgy(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, boolean var4, BotControls var5) {
        if (this.feeding) {
            return this.priv_rgy(var1, var2);
        } else {
            int i = this.intValue >= this.intValue4 && !var2.isUsingItem() && !var2.isTouchingWater() && !var2.isCreative() ? priv_dgy(var2, var3) : -1;
            if (i != -1 && (var4 || var2.isOnGround()) && (i < 9 || this.intValue >= this.intValue5)) {
                var5.keys(false, false, false, false, false, false);
                if (i >= 9) {
                    return this.priv_hgy(InventoryActions.toHotbar(var1, var2, i, var3.hotbarRoom(var2)));
                } else {
                    ItemStack itemstack = var2.getInventory().getStack(i);
                    if (!Supplies.food(itemstack) && !itemstack.isOf(Items.GOLDEN_APPLE) && !itemstack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                        return false;
                    } else {
                        InventoryActions.select(var2, i);
                        if (var2.getInventory().getSelectedSlot() != i) {
                            return true;
                        } else {
                            this.intValue9 = i;
                            this.intValue10 = itemstack.getCount();
                            this.intValue11 = var2.getHungerManager().getFoodLevel();
                            this.intValue8 = 0;
                            var1.options.useKey.setPressed(true);
                            this.flag3 = true;
                            this.feeding = true;
                            return true;
                        }
                    }
                }
            } else {
                return false;
            }
        }
    }

    public boolean endure(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4) {
        return !this.feeding
                && !var3.totemReady
                && var3.totemSlot != -1
                && this.intValue >= this.intValue5
                && this.priv_hgy(InventoryActions.toOffhand(var1, var2, var3.totemSlot))
            ? true
            : (this.feeding || var3.appleSlot != -1 && priv_dgy(var2, var3) == var3.appleSlot) && this.priv_qgy(var1, var2, var3, true, var4);
    }

    private static int priv_dgy(ClientPlayerEntity var0, Supplies var1) {
        float f = var0.getHealth();
        float f1 = var0.getMaxHealth();
        int i = var0.getHungerManager().getFoodLevel();
        if (var1.appleSlot != -1 && f <= f1 * 0.5F && !var0.hasStatusEffect(StatusEffects.REGENERATION)) {
            return var1.appleSlot;
        } else {
            return var1.foodSlot == -1 || i > 14 && (!(f < f1 * 0.7F) || i >= 18) ? -1 : var1.foodSlot;
        }
    }

    private boolean priv_zgy(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4) {
        MobEntity mobentity = this.foe;
        if (mobentity == null
            || !priv_sgy(mobentity)
            || mobentity.getEntityWorld() != var1.world
            || !var2.canSee(mobentity)
            || mobentity.squaredDistanceTo(var2) > 21.16
            || this.intValue3 > 200) {
            if (this.intValue3 > 200) {
                this.intValue4 = this.intValue + 60;
            }

            this.intValue3 = 0;
            mobentity = this.intValue >= this.intValue4 && this.intValue % 3 == 0 ? priv_xgy(var1, var2) : null;
            this.foe = mobentity;
        }

        if (mobentity == null) {
            return false;
        } else {
            this.intValue3++;
            Vec3d vec3d = mobentity.getBoundingBox().getCenter().add(0.0, (double)mobentity.getHeight() * 0.2, 0.0);
            var4.lookAt(var2, vec3d, true);
            var4.keys(false, false, false, false, false, false);
            if (var3.sword >= 0 && var3.sword < 9) {
                InventoryActions.select(var2, var3.sword);
            }

            if (BotControls.offYaw(var2, (float)Math.toDegrees(Math.atan2(-(vec3d.x - var2.getX()), vec3d.z - var2.getZ())))
                    < 25.0F
                && var2.getAttackCooldownProgress(0.5F) >= 1.0F
                && var2.canInteractWithEntity(mobentity, 0.0)
                && var1.interactionManager != null) {
                var1.interactionManager.attackEntity(var2, mobentity);
                var2.swingHand(Hand.MAIN_HAND);
            }

            return true;
        }
    }

    private static MobEntity priv_xgy(MinecraftClient var0, ClientPlayerEntity var1) {
        if (var0.world == null) {
            return null;
        } else {
            MobEntity mobentity = null;

            for (Entity entity : var0.world.getOtherEntities(var1, var1.getBoundingBox().expand(3.4))) {
                if (entity instanceof MobEntity) {
                    MobEntity mobentity1 = (MobEntity)entity;
                    if (priv_sgy(mobentity1)
                        && mobentity1.squaredDistanceTo(var1) < 11.56
                        && var1.canSee(mobentity1)
                        && (mobentity == null || mobentity1.squaredDistanceTo(var1) < mobentity.squaredDistanceTo(var1))) {
                        mobentity = mobentity1;
                    }
                }
            }

            return mobentity;
        }
    }

    public boolean burns(ClientPlayerEntity var1) {
        if (var1.isInLava()) {
            this.intValue7 = 30;
        } else if (this.intValue7 <= 0 || !var1.isOnGround() && !var1.isTouchingWater()) {
            this.intValue7 = Math.max(0, this.intValue7 - 1);
        } else {
            this.intValue7 = 0;
        }

        return this.intValue7 > 0;
    }

    public boolean below() {
        return this.below;
    }

    private boolean priv_rgy(MinecraftClient var1, ClientPlayerEntity var2) {
        this.intValue8++;
        ItemStack itemstack = this.intValue9 >= 0 ? var2.getInventory().getStack(this.intValue9) : ItemStack.EMPTY;
        boolean flagx = itemstack.getCount() < this.intValue10 || var2.getHungerManager().getFoodLevel() > this.intValue11;
        if (flagx && !var2.isUsingItem()) {
            this.feeding = false;
            this.priv_jgy(var1);
            this.intValue12 = 0;
            this.intValue4 = this.intValue + 6;
            return true;
        } else if (this.intValue8 <= 120 && var2.getInventory().getSelectedSlot() == this.intValue9) {
            var1.options.useKey.setPressed(true);
            return true;
        } else {
            this.feeding = false;
            this.priv_jgy(var1);
            this.intValue12++;
            if (this.intValue12 >= 4) {
                this.intValue12 = 0;
                this.intValue4 = this.intValue + 600;
            }

            return true;
        }
    }

    private static boolean priv_sgy(MobEntity var0) {
        return var0 instanceof Monster && var0.isAlive() && !var0.isRemoved() && (!(var0 instanceof Angerable) || var0.isAttacking());
    }

    public void look(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, AutoEatTask.Data_qg var4) {
        this.intValue++;
        this.priv_kgy(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    public static enum Alarm {
        HEALTH,
        WARDEN,
        AIR,
        TOTEM,
        PLAYER;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_qg(double health, boolean strangers, boolean underground, double range, boolean fight) {
    }
}
