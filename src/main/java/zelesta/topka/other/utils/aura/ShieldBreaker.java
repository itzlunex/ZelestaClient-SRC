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
    private static int axeSwapDelay;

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

    public static Runnable[] hitShieldBreakTaskForUse(LivingEntity target, boolean var1) {
        shieldBreakArmed = false;
        Runnable[] actions = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var1 && MINECRAFT_CLIENT.player != null) {
            if (target instanceof PlayerEntity player) {
                if (!player.isBlocking()) {
                    return actions;
                }

                ItemStack mainHandStack = player.getMainHandStack();
                ItemStack offHandStack = player.getOffHandStack();
                Item item = mainHandStack.isEmpty() ? null : mainHandStack.getItem();
                Item item2 = offHandStack.isEmpty() ? null : offHandStack.getItem();
                if (item == Items.SHIELD || item2 == Items.SHIELD) {
                    int selectedSlot = MINECRAFT_CLIENT.player.getInventory().getSelectedSlot();
                    int axeSlot = getAxeSlot();
                    if (axeSlot != -1 && axeSlot != selectedSlot) {
                        shieldBreakArmed = true;
                        actions[0] = () -> {
                            if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                                MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(axeSlot));
                            }
                        };
                        actions[1] = () -> {
                            if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                                MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                            }
                        };
                    } else if (axeSlot == -1) {
                        int axeInventorySlot = getAxeInventorySlot();
                        if (axeInventorySlot != -1 && MINECRAFT_CLIENT.player.currentScreenHandler.getCursorStack().isEmpty()) {
                            shieldBreakArmed = true;
                            ScreenHandler currentScreenHandler = MINECRAFT_CLIENT.player.currentScreenHandler;
                            int l = 36 + selectedSlot;
                            actions[0] = () -> {
                                MINECRAFT_CLIENT.interactionManager.clickSlot(currentScreenHandler.syncId, axeInventorySlot, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                                MINECRAFT_CLIENT.interactionManager.clickSlot(currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                            };
                            actions[1] = () -> {
                                MINECRAFT_CLIENT.interactionManager.clickSlot(currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                                MINECRAFT_CLIENT.interactionManager.clickSlot(currentScreenHandler.syncId, axeInventorySlot, 0, SlotActionType.PICKUP, MINECRAFT_CLIENT.player);
                            };
                        }
                    } else {
                        shieldBreakArmed = true;
                    }
                }
            }

            return actions;
        } else {
            return actions;
        }
    }

    public static void antiMissesHittingUpdate(LivingEntity target, boolean var1, boolean var2, boolean var3) {
        if (target == null || axeSwapDelay == 0 || !var3 || target.hurtTime != 0) {
            antiMissesHittingReset();
        }

        if (var3 && target != null && msCooldownHasMs(cpsBypassTrigger() ? 250L : 150L) && MINECRAFT_CLIENT.player.handSwinging) {
            if (!flag && axeSwapDelay == 0 && target.hurtTime == 0) {
                flag = true;
                axeSwapDelay = axeSwapDelay();
            }

            if (flag && axeSwapDelay > 0 && target != null && (!var2 || anyEntityOnRay(target, 6.0)) && useEntity(target, () -> {
            }, () -> {
            }, Hand.MAIN_HAND, var1)) {
                axeSwapDelay--;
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
        axeSwapDelay = 0;
    }

    public static Runnable[] skipSilentSprintingTaskForUse(boolean var0) {
        Runnable[] actions = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var0 && MINECRAFT_CLIENT.player != null) {
            if (MINECRAFT_CLIENT.player.isSprinting() && !MINECRAFT_CLIENT.player.isOnGround() && !PlayerIntersectionUtil.hasMovementRestrictions()) {
                actions[0] = () -> {
                    if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                        MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(MINECRAFT_CLIENT.player, Mode.STOP_SPRINTING));
                    }

                    MINECRAFT_CLIENT.player.setSprinting(false);
                };
                actions[1] = () -> {
                    MINECRAFT_CLIENT.player.setSprinting(true);
                    if (MINECRAFT_CLIENT.getNetworkHandler() != null) {
                        MINECRAFT_CLIENT.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(MINECRAFT_CLIENT.player, Mode.START_SPRINTING));
                    }
                };
            }

            return actions;
        } else {
            return actions;
        }
    }

    public static Runnable[] resetShieldSilentTaskForUse(boolean var0) {
        Runnable[] actions = new Runnable[]{() -> {
        }, () -> {
        }};
        if (var0 && MINECRAFT_CLIENT.player != null) {
            if (MINECRAFT_CLIENT.player.isBlocking()) {
                Hand activeHand = MINECRAFT_CLIENT.player.getActiveHand();
                if (activeHand == null) {
                    return actions;
                }

                actions[0] = () -> MINECRAFT_CLIENT.getNetworkHandler()
                        .sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                actions[1] = () -> MINECRAFT_CLIENT.getNetworkHandler()
                        .sendPacket(new PlayerInteractItemC2SPacket(activeHand, 0, MINECRAFT_CLIENT.player.getYaw(), MINECRAFT_CLIENT.player.getPitch()));
            }

            return actions;
        } else {
            return actions;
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

    public static boolean resetSprintTick(LivingEntity target, float[] var1) {
        return target != null
            && shouldAttack(target, false, false, -50L, var1)
            && !MINECRAFT_CLIENT.player.isOnGround()
            && !MINECRAFT_CLIENT.player.isSubmergedIn(FluidTags.WATER)
            && MINECRAFT_CLIENT.player.getVelocity().y <= 0.0030162615090425808;
    }

    public static float msCooldownPC01() {
        return Math.min((float)COOLDOWN_TIMER.elapsedTime() / (float)getMsCooldown(), 1.0F);
    }

    public static boolean msCooldownHasMs(long delay) {
        return COOLDOWN_TIMER.finished((double)delay);
    }

    public static float randomFloat() {
        return randomFloat(0.0F, 1.0F);
    }

    public static float randomFloat(float var0, float var1) {
        return SECURE_RANDOM.nextFloat(var0, var1);
    }

    public static boolean anyEntityOnRay(LivingEntity target, double var1) {
        return target != null
            && RayTraceUtil.rayTraceEntity(
                MathHelper.wrapDegrees(MINECRAFT_CLIENT.player.getYaw()), MINECRAFT_CLIENT.player.getPitch(), (double)((float)var1), target
            );
    }

    public static long getMsCooldown() {
        if (MINECRAFT_CLIENT.player == null) {
            return 500L;
        } else {
            double attributeValue = MINECRAFT_CLIENT.player.getAttributeValue(EntityAttributes.ATTACK_SPEED);
            return attributeValue <= 0.0 ? 500L : (long)(1.0 / attributeValue * 1000.0) + 25L;
        }
    }

    public static CooldownTimer getCooldownTimer() {
        return COOLDOWN_TIMER;
    }

    public static boolean cpsBypassTrigger() {
        return hitCounterCPSBypass % 7L == 3L;
    }

    public static boolean resetSprintTickP(LivingEntity target, float[] var1) {
        return target != null
            && shouldAttack(target, false, false, -20L, var1)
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
            String crits = AttackAura.get().crits.getValue();
            if (crits.equals("Off")) {
                return true;
            } else {
                boolean canCrit = RotationMathUtil.canCrit();
                boolean flag1 = !RotationMathUtil.canCritEnvironment();
                if (crits.equals("Always")) {
                    return canCrit || flag1;
                } else {
                    boolean flag2 = MINECRAFT_CLIENT.options.jumpKey.isPressed() || !MINECRAFT_CLIENT.player.isOnGround();
                    if (!flag2) {
                        return true;
                    } else {
                        return !canCrit && !flag1 ? msCooldownReached(300L) : true;
                    }
                }
            }
        }
    }

    public static boolean shouldAttack(LivingEntity target, boolean var1, boolean var2, boolean var3, long var4, float[] var6) {
        if (var2 && target != null && !RotationMathUtil.validDistance(target, var6[0], true)) {
            return false;
        } else {
            if (var4 >= 0L) {
                if (MINECRAFT_CLIENT.player.getAttackCooldownProgress(0.0F) < 1.0F) {
                    return false;
                }
            } else if (!msCooldownReached(var4)) {
                return false;
            }

            boolean isBestMomentToHit = isBestMomentToHit(var3);
            if (isBestMomentToHit && var1 && !anyEntityOnRay(target, (double)var6[0])) {
                isBestMomentToHit = false;
            }

            return isBestMomentToHit;
        }
    }

    public static boolean shouldAttack(LivingEntity target, boolean var1, boolean var2, long var3, float[] var5) {
        return shouldAttack(target, var1, true, var2, var3, var5);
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

    public static boolean useEntity(LivingEntity target, Runnable action, Runnable action2, Hand mainHand, boolean var4) {
        if (action != null) {
            action.run();
        }

        if (target != null && MINECRAFT_CLIENT.interactionManager != null && MINECRAFT_CLIENT.player != null) {
            MINECRAFT_CLIENT.interactionManager.attackEntity(MINECRAFT_CLIENT.player, target);
            if (mainHand != null) {
                MINECRAFT_CLIENT.player.swingHand(mainHand);
            }

            if (var4) {
                hitCounterCPSBypassNext();
            } else {
                hitCounterCPSBypassReset();
            }

            COOLDOWN_TIMER.reset();
        }

        if (action2 != null) {
            action2.run();
        }

        return target != null;
    }

    private static int axeSwapDelay() {
        return 3;
    }
}
