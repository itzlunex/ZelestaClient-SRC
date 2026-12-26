package zelesta.topka.other.utils.aura;

import java.security.SecureRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.PlayerIntersectionUtil;

@Environment(EnvType.CLIENT)
public final class ShieldBreaker implements IMinecraft {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final MinecraftClient MINECRAFT_CLIENT = MinecraftClient.getInstance();
    public static long hitCounterCPSBypass;
    public static boolean shieldBreakArmed = false;
    private static final CooldownTimer COOLDOWN_TIMER = new CooldownTimer();
    private static boolean flag;
    private static int intValue;

    private ShieldBreaker() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static int randomInt1PosibleOrNot() {
        return randomBoolean() ? 1 : -1;
    }

    public static int getAxeInventorySlot() {
        if (MINECRAFT_CLIENT.player == null) {
            return -1;
        } else {
            for (int i = 9; i < 36; i++) {
                if (MINECRAFT_CLIENT.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                    return i;
                }
            }

            return -1;
        }
    }

    public static float applyGaussianJitter(float var0) {
        float f = 0.2F;
        return (float)((double)var0 + (SECURE_RANDOM.nextGaussian() * 0.2F * 2.0 - 0.2F));
    }

    public static Runnable[] hitShieldBreakTaskForUse(LivingEntity var0, boolean var1) {
        shieldBreakArmed = false;
        Runnable[] arunnable = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var1 && MINECRAFT_CLIENT.player != null) {
            if (var0 instanceof PlayerEntity playerentity) {
                if (!playerentity.isBlocking()) {
                    return arunnable;
                }

                ItemStack itemstack = playerentity.getMainHandStack();
                ItemStack itemstack1 = playerentity.getOffHandStack();
                Item item = itemstack.isEmpty() ? null : itemstack.getItem();
                Item item1 = itemstack1.isEmpty() ? null : itemstack1.getItem();
                if (item == Items.SHIELD || item1 == Items.SHIELD) {
                    int i = MINECRAFT_CLIENT.player.getInventory().getSelectedSlot();
                    int j = getAxeSlot();
                    if (j != -1 && j != i) {
                        shieldBreakArmed = true;
                        arunnable[0] = () -> {
                            if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                                MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(j));
                            }
                        };
                        arunnable[1] = () -> {
                            if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                                MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(i));
                            }
                        };
                    } else if (j == -1) {
                        int k = getAxeInventorySlot();
                        if (k != -1 && MINECRAFT_CLIENT.player.currentScreenHandler.getCursorStack().isEmpty()) {
                            shieldBreakArmed = true;
                            ScreenHandler screenhandler = MINECRAFT_CLIENT.player.currentScreenHandler;
                            int l = 36 + i;
                            arunnable[0] = () -> {
                                MINECRAFT_CLIENT.interactionManager.clickSlot(screenhandler.syncId, k, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                                MINECRAFT_CLIENT.interactionManager.clickSlot(screenhandler.syncId, l, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                            };
                            arunnable[1] = () -> {
                                MINECRAFT_CLIENT.interactionManager.clickSlot(screenhandler.syncId, l, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                                MINECRAFT_CLIENT.interactionManager.clickSlot(screenhandler.syncId, k, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                            };
                        }
                    } else {
                        shieldBreakArmed = true;
                    }
                }
            }

            return arunnable;
        } else {
            return arunnable;
        }
    }

    public static void antiMissesHittingUpdate(LivingEntity var0, boolean var1, boolean var2, boolean var3) {
        if (var0 == null || intValue == 0 || !var3 || var0.hurtTime != 0) {
            antiMissesHittingReset();
        }

        if (var3 && var0 != null && msCooldownHasMs(cpsBypassTrigger() ? 250L : 150L) && MINECRAFT_CLIENT.player.handSwinging) {
            if (!flag && intValue == 0 && var0.hurtTime == 0) {
                flag = true;
                intValue = priv_zqz();
            }

            if (flag && intValue > 0 && var0 != null && (!var2 || anyEntityOnRay(var0, 6.0)) && useEntity(var0, () -> {
            }, () -> {
            }, Hand.MAIN_HAND, var1)) {
                intValue--;
            }
        }
    }

    public static void hitCounterCPSBypassReset() {
        hitCounterCPSBypass = 0L;
    }

    public static void hitCounterCPSBypassNext() {
        hitCounterCPSBypass++;
    }

    public static void antiMissesHittingReset() {
        flag = false;
        intValue = 0;
    }

    public static Runnable[] skipSilentSprintingTaskForUse(boolean var0) {
        Runnable[] arunnable = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var0 && MINECRAFT_CLIENT.player != null) {
            if (MINECRAFT_CLIENT.player.isSprinting() && !MINECRAFT_CLIENT.player.isOnGround() && !PlayerIntersectionUtil.hasMovementRestrictions()) {
                arunnable[0] = () -> {
                    if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                        MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(MINECRAFT_CLIENT.player, Mode.STOP_SPRINTING));
                    }

                    MINECRAFT_CLIENT.player.setSprinting(false);
                };
                arunnable[1] = () -> {
                    MINECRAFT_CLIENT.player.setSprinting(true);
                    if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                        MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(MINECRAFT_CLIENT.player, Mode.START_SPRINTING));
                    }
                };
            }

            return arunnable;
        } else {
            return arunnable;
        }
    }

    public static Runnable[] resetShieldSilentTaskForUse(boolean var0) {
        Runnable[] arunnable = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var0 && MINECRAFT_CLIENT.player != null) {
            if (MINECRAFT_CLIENT.player.isBlocking()) {
                Hand hand = MINECRAFT_CLIENT.player.getActiveHand();
                if (hand == null) {
                    return arunnable;
                }

                arunnable[0] = () -> MINECRAFT_CLIENT.getNetworkHandler()
                        .sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                arunnable[1] = () -> MINECRAFT_CLIENT.getNetworkHandler()
                        .sendPacket(new PlayerInteractItemC2SPacket(hand, 0, MINECRAFT_CLIENT.player.getYaw(), MINECRAFT_CLIENT.player.getPitch()));
            }

            return arunnable;
        } else {
            return arunnable;
        }
    }

    public static float msCooldownReach() {
        return (float)COOLDOWN_TIMER.elapsedTime();
    }

    public static boolean randomBoolean(int var0) {
        return (float)SECURE_RANDOM.nextInt(var0 + 1) >= 1.0F * (1.0F / Math.max((float)var0, 1.0F));
    }

    public static boolean randomBoolean() {
        return SECURE_RANDOM.nextInt(2) == 1;
    }

    public static boolean resetSprintTick(LivingEntity var0, float[] var1) {
        return var0 != null
            && shouldAttack(var0, false, false, -50L, var1)
            && !MINECRAFT_CLIENT.player.isOnGround()
            && !MINECRAFT_CLIENT.player.isSubmergedIn(FluidTags.WATER)
            && MINECRAFT_CLIENT.player.getVelocity().y <= 0.0030162615090425808;
    }

    public static float msCooldownPC01() {
        return Math.min((float)COOLDOWN_TIMER.elapsedTime() / (float)getMsCooldown(), 1.0F);
    }

    public static boolean msCooldownHasMs(long var0) {
        return COOLDOWN_TIMER.finished((double)var0);
    }

    public static float randomFloat() {
        return randomFloat(0.0F, 1.0F);
    }

    public static float randomFloat(float var0, float var1) {
        return SECURE_RANDOM.nextFloat(var0, var1);
    }

    public static boolean anyEntityOnRay(LivingEntity var0, double var1) {
        return var0 != null
            && RayTraceUtil.rayTraceEntity(
                MathHelper.wrapDegrees(MINECRAFT_CLIENT.player.getYaw()), MINECRAFT_CLIENT.player.getPitch(), (double)((float)var1), var0
            );
    }

    public static long getMsCooldown() {
        if (MINECRAFT_CLIENT.player == null) {
            return 500L;
        } else {
            double d0 = MINECRAFT_CLIENT.player.getAttributeValue(EntityAttributes.ATTACK_SPEED);
            return d0 <= 0.0 ? 500L : (long)(1.0 / d0 * 1000.0) + 25L;
        }
    }

    public static CooldownTimer getCooldownTimer() {
        return COOLDOWN_TIMER;
    }

    public static boolean cpsBypassTrigger() {
        return hitCounterCPSBypass % 7L == 3L;
    }

    public static boolean resetSprintTickP(LivingEntity var0, float[] var1) {
        return var0 != null
            && shouldAttack(var0, false, false, -20L, var1)
            && !MINECRAFT_CLIENT.player.isOnGround()
            && !MINECRAFT_CLIENT.player.isSubmergedIn(FluidTags.WATER)
            && MINECRAFT_CLIENT.player.getVelocity().y <= 0.0030162615090425808;
    }

    public static boolean isBestMomentToHit(boolean var0) {
        if (MINECRAFT_CLIENT.player == null) {
            return true;
        } else if (MINECRAFT_CLIENT.player.getMainHandStack().getItem() == Items.MACE) {
            return true;
        } else if (!var0) {
            return true;
        } else if (PlayerIntersectionUtil.hasMovementRestrictions()) {
            return true;
        } else {
            String s = AttackAura.get().crits.getValue();
            if (s.equals("Off")) {
                return true;
            } else {
                boolean flagx = RotationMathUtil.canCrit();
                boolean flag1 = !RotationMathUtil.canCritEnvironment();
                if (s.equals("Always")) {
                    return flagx || flag1;
                } else {
                    boolean flag2 = MINECRAFT_CLIENT.options.jumpKey.isPressed() || !MINECRAFT_CLIENT.player.isOnGround();
                    if (!flag2) {
                        return true;
                    } else {
                        return !flagx && !flag1 ? msCooldownReached(300L) : true;
                    }
                }
            }
        }
    }

    public static boolean shouldAttack(LivingEntity var0, boolean var1, boolean var2, boolean var3, long var4, float[] var6) {
        if (var2 && var0 != null && !RotationMathUtil.validDistance(var0, var6[0], true)) {
            return false;
        } else {
            if (var4 >= 0L) {
                if (MINECRAFT_CLIENT.player.getAttackCooldownProgress(0.0F) < 1.0F) {
                    return false;
                }
            } else if (!msCooldownReached(var4)) {
                return false;
            }

            boolean flagx = isBestMomentToHit(var3);
            if (flagx && var1 && !anyEntityOnRay(var0, (double)var6[0])) {
                flagx = false;
            }

            return flagx;
        }
    }

    public static boolean shouldAttack(LivingEntity var0, boolean var1, boolean var2, long var3, float[] var5) {
        return shouldAttack(var0, var1, true, var2, var3, var5);
    }

    public static boolean msCooldownReached() {
        return msCooldownReached(0L);
    }

    public static boolean msCooldownReached(long var0) {
        return COOLDOWN_TIMER.finished((double)(getMsCooldown() + var0));
    }

    public static World getWorld() {
        return MINECRAFT_CLIENT.world;
    }

    public static int getAxeSlot() {
        if (MINECRAFT_CLIENT.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                if (MINECRAFT_CLIENT.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                    return i;
                }
            }

            return -1;
        }
    }

    public static PlayerEntity getSelf() {
        return MINECRAFT_CLIENT.player;
    }

    public static boolean useEntity(LivingEntity var0, Runnable var1, Runnable var2, Hand var3, boolean var4) {
        if (var1 != null) {
            var1.run();
        }

        if (var0 != null && MINECRAFT_CLIENT.interactionManager != null && MINECRAFT_CLIENT.player != null) {
            MINECRAFT_CLIENT.interactionManager.attackEntity(MINECRAFT_CLIENT.player, var0);
            if (var3 != null) {
                MINECRAFT_CLIENT.player.swingHand(var3);
            }

            if (var4) {
                hitCounterCPSBypassNext();
            } else {
                hitCounterCPSBypassReset();
            }

            COOLDOWN_TIMER.reset();
        }

        if (var2 != null) {
            var2.run();
        }

        return var0 != null;
    }

    private static int priv_zqz() {
        return 3;
    }
}
