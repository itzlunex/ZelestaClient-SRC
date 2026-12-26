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
    private int trident = -1;
    private int count;
    private int foodLevel;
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

    public void stop(MinecraftClient client) {
        if (this.feeding) {
            this.feeding = false;
            this.releaseUseKey(client);
        }

        this.foe = null;
    }

    public boolean needed(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, AutoEatTask.Data_qg data) {
        return this.feeding
            || this.foe != null
            || !supplies.totemReady && supplies.totemSlot != -1
            || this.intValue >= this.intValue4 && foodUrgency(player, supplies) != -1
            || data.fight() && findAttacker(client, player) != null;
    }

    public boolean tick(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, AutoEatTask.Data_qg data, boolean flying, BotControls botControls) {
        this.intValue++;
        this.updateState(client, player, supplies, data);
        if (!supplies.totemReady && supplies.totemSlot != -1 && !this.feeding && this.intValue >= this.intValue5 && (flying || player.isOnGround())) {
            botControls.keys(false, false, false, false, false, false);
            if (this.checkEatingProgress(InventoryActions.toOffhand(client, player, supplies.totemSlot))) {
                return true;
            }
        }

        return this.tryEat(client, player, supplies, flying, botControls) ? true : !flying && data.fight() && this.fightBack(client, player, supplies, botControls);
    }

    public static boolean eligible(double y, double squaredDistance, double var4, boolean var6, boolean var7) {
        return var7 && y < 0.0 || var6 && squaredDistance <= var4 * var4;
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

    private void releaseUseKey(MinecraftClient client) {
        if (this.flag3) {
            this.flag3 = false;
            client.options.useKey.setPressed(false);
        }
    }

    public List<AutoEatTask.Alarm> alarms() {
        return this.alarms;
    }

    private void updateState(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, AutoEatTask.Data_qg data) {
        this.alarms.clear();
        if ((double)player.getHealth() <= data.health() * 2.0 && !player.isCreative()) {
            this.alarms.add(AutoEatTask.Alarm.HEALTH);
        }

        if (player.isSubmergedInWater() && player.getAir() < 70 && !player.isCreative() && !player.hasStatusEffect(StatusEffects.WATER_BREATHING)) {
            this.alarms.add(AutoEatTask.Alarm.AIR);
        }

        if (this.intValue % 5 == 0 && client.world != null) {
            this.flag2 = false;

            for (Entity entity : client.world.getEntities()) {
                this.flag2 = this.flag2 | (entity instanceof WardenEntity && entity.squaredDistanceTo(player) < 2304.0);
            }
        }

        if (this.flag2 && !player.isCreative()) {
            this.alarms.add(AutoEatTask.Alarm.WARDEN);
        }

        if (supplies.totems > 0) {
            this.flag = true;
        } else if (this.flag) {
            this.alarms.add(AutoEatTask.Alarm.TOTEM);
        }

        PlayerEntity player2 = null;
        if ((data.strangers() || data.underground()) && client.world != null) {
            for (PlayerEntity player3 : client.world.getPlayers()) {
                if (player3 != player
                    && player3.isAlive()
                    && !player3.isSpectator()
                    && !Client.get().friendManager().isFriend(player3.getGameProfile().name())
                    && eligible(player3.getY(), player3.squaredDistanceTo(player), data.range(), data.strangers(), data.underground())
                    && (
                        player2 == null
                            || data.underground() && player3.getY() < 0.0 && player2.getY() >= 0.0
                            || (!data.underground() || player3.getY() < 0.0 == player2.getY() < 0.0)
                                && player3.getUuid().equals(this.uuid)
                    )) {
                    player2 = player3;
                }
            }
        }

        this.intValue2 = player2 == null ? 0 : (player2.getUuid().equals(this.uuid) ? this.intValue2 + 1 : 1);
        this.uuid = player2 == null ? null : player2.getUuid();
        this.below = data.underground() && player2 != null && player2.getY() < 0.0;
        if (player2 != null && this.intValue2 >= 12) {
            this.alarms.add(AutoEatTask.Alarm.PLAYER);
            this.who = player2.getGameProfile().name();
        }
    }

    public MobEntity foe() {
        return this.foe;
    }

    private boolean checkEatingProgress(boolean var1) {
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

    private boolean tryEat(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, boolean flying, BotControls botControls) {
        if (this.feeding) {
            return this.continueEating(client, player);
        } else {
            int i = this.intValue >= this.intValue4 && !player.isUsingItem() && !player.isTouchingWater() && !player.isCreative() ? foodUrgency(player, supplies) : -1;
            if (i != -1 && (flying || player.isOnGround()) && (i < 9 || this.intValue >= this.intValue5)) {
                botControls.keys(false, false, false, false, false, false);
                if (i >= 9) {
                    return this.checkEatingProgress(InventoryActions.toHotbar(client, player, i, supplies.hotbarRoom(player)));
                } else {
                    ItemStack stack = player.getInventory().getStack(i);
                    if (!Supplies.food(stack) && !stack.isOf(Items.GOLDEN_APPLE) && !stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                        return false;
                    } else {
                        InventoryActions.select(player, i);
                        if (player.getInventory().getSelectedSlot() != i) {
                            return true;
                        } else {
                            this.trident = i;
                            this.count = stack.getCount();
                            this.foodLevel = player.getHungerManager().getFoodLevel();
                            this.intValue8 = 0;
                            client.options.useKey.setPressed(true);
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

    public boolean endure(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls) {
        return !this.feeding
                && !supplies.totemReady
                && supplies.totemSlot != -1
                && this.intValue >= this.intValue5
                && this.checkEatingProgress(InventoryActions.toOffhand(client, player, supplies.totemSlot))
            ? true
            : (this.feeding || supplies.appleSlot != -1 && foodUrgency(player, supplies) == supplies.appleSlot) && this.tryEat(client, player, supplies, true, botControls);
    }

    private static int foodUrgency(ClientPlayerEntity player, Supplies supplies) {
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        int foodLevel = player.getHungerManager().getFoodLevel();
        if (supplies.appleSlot != -1 && health <= maxHealth * 0.5F && !player.hasStatusEffect(StatusEffects.REGENERATION)) {
            return supplies.appleSlot;
        } else {
            return supplies.foodSlot == -1 || foodLevel > 14 && (!(health < maxHealth * 0.7F) || foodLevel >= 18) ? -1 : supplies.foodSlot;
        }
    }

    private boolean fightBack(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls) {
        MobEntity foe = this.foe;
        if (foe == null
            || !isHostile(foe)
            || foe.getEntityWorld() != client.world
            || !player.canSee(foe)
            || foe.squaredDistanceTo(player) > 21.16
            || this.intValue3 > 200) {
            if (this.intValue3 > 200) {
                this.intValue4 = this.intValue + 60;
            }

            this.intValue3 = 0;
            foe = this.intValue >= this.intValue4 && this.intValue % 3 == 0 ? findAttacker(client, player) : null;
            this.foe = foe;
        }

        if (foe == null) {
            return false;
        } else {
            this.intValue3++;
            Vec3d pos = foe.getBoundingBox().getCenter().add(0.0, (double)foe.getHeight() * 0.2, 0.0);
            botControls.lookAt(player, pos, true);
            botControls.keys(false, false, false, false, false, false);
            if (supplies.sword >= 0 && supplies.sword < 9) {
                InventoryActions.select(player, supplies.sword);
            }

            if (BotControls.offYaw(player, (float)Math.toDegrees(Math.atan2(-(pos.x - player.getX()), pos.z - player.getZ())))
                    < 25.0F
                && player.getAttackCooldownProgress(0.5F) >= 1.0F
                && player.canInteractWithEntity(foe, 0.0)
                && client.interactionManager != null) {
                client.interactionManager.attackEntity(player, foe);
                player.swingHand(Hand.MAIN_HAND);
            }

            return true;
        }
    }

    private static MobEntity findAttacker(MinecraftClient client, ClientPlayerEntity player) {
        if (client.world == null) {
            return null;
        } else {
            MobEntity otherEntity = null;

            for (Entity otherEntity2 : client.world.getOtherEntities(player, player.getBoundingBox().expand(3.4))) {
                if (otherEntity2 instanceof MobEntity) {
                    MobEntity otherEntity3 = (MobEntity)otherEntity2;
                    if (isHostile(otherEntity3)
                        && otherEntity3.squaredDistanceTo(player) < 11.56
                        && player.canSee(otherEntity3)
                        && (otherEntity == null || otherEntity3.squaredDistanceTo(player) < otherEntity.squaredDistanceTo(player))) {
                        otherEntity = otherEntity3;
                    }
                }
            }

            return otherEntity;
        }
    }

    public boolean burns(ClientPlayerEntity player) {
        if (player.isInLava()) {
            this.intValue7 = 30;
        } else if (this.intValue7 <= 0 || !player.isOnGround() && !player.isTouchingWater()) {
            this.intValue7 = Math.max(0, this.intValue7 - 1);
        } else {
            this.intValue7 = 0;
        }

        return this.intValue7 > 0;
    }

    public boolean below() {
        return this.below;
    }

    private boolean continueEating(MinecraftClient client, ClientPlayerEntity player) {
        this.intValue8++;
        ItemStack stack = this.trident >= 0 ? player.getInventory().getStack(this.trident) : ItemStack.EMPTY;
        boolean flagx = stack.getCount() < this.count || player.getHungerManager().getFoodLevel() > this.foodLevel;
        if (flagx && !player.isUsingItem()) {
            this.feeding = false;
            this.releaseUseKey(client);
            this.intValue12 = 0;
            this.intValue4 = this.intValue + 6;
            return true;
        } else if (this.intValue8 <= 120 && player.getInventory().getSelectedSlot() == this.trident) {
            client.options.useKey.setPressed(true);
            return true;
        } else {
            this.feeding = false;
            this.releaseUseKey(client);
            this.intValue12++;
            if (this.intValue12 >= 4) {
                this.intValue12 = 0;
                this.intValue4 = this.intValue + 600;
            }

            return true;
        }
    }

    private static boolean isHostile(MobEntity otherEntity) {
        return otherEntity instanceof Monster && otherEntity.isAlive() && !otherEntity.isRemoved() && (!(otherEntity instanceof Angerable) || otherEntity.isAttacking());
    }

    public void look(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, AutoEatTask.Data_qg data) {
        this.intValue++;
        this.updateState(client, player, supplies, data);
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
