package zelesta.topka.features.module.impl.combat;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.other.TimerUtil;

@ModuleInfo(
    name = "TriggerBot",
    desc = "Auto-attacks crosshair",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class TriggerBot extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final float FLOAT_VALUE_17 = 0.999F;
    private static final float FLOAT_VALUE_18 = 0.93F;
    private static final double DOUBLE_VALUE_56 = 1.5;
    private static final double DOUBLE_VALUE_57 = 0.1;
    private static final double DOUBLE_VALUE_58 = 0.5;
    public NumberSetting attackRange = new NumberSetting(this, "Attack range", 3.0F, 2.5F, 5.0F, 0.1F);
    public NumberSetting preRange = new NumberSetting(this, "Detection range", 1.0F, 0.0F, 3.0F, 0.1F);
    public BooleanSetting player = new BooleanSetting(this, "Attack players", true);
    public BooleanSetting golyPlayer = new BooleanSetting(this, "Attack unarmored players", true);
    public BooleanSetting mobs = new BooleanSetting(this, "Attack mobs", false);
    public BooleanSetting animals = new BooleanSetting(this, "Attack animals", false);
    public BooleanSetting invisible = new BooleanSetting(this, "Attack invisible", true);
    public BooleanSetting friend = new BooleanSetting(this, "Attack friends", false);
    public ModeSetting typeSprint = new ModeSetting(this, "Sprint mode", "Packet", "Silent", "Legit");
    public BooleanSetting smartCrit = new BooleanSetting(this, "Smart crits", true);
    public BooleanSetting hitOfBlock = new BooleanSetting(this, "Hit through blocks", false);
    public BooleanSetting nohitead = new BooleanSetting(this, "Do not hit while eating", false);
    public BooleanSetting pauseContainer = new BooleanSetting(this, "Do not hit if container is open", false);
    public BooleanSetting requireWeapon = new BooleanSetting(this, "Require weapon", false);
    public BooleanSetting onlyCrits = new BooleanSetting(this, "Only crits", false);
    public BooleanSetting customCooldown = new BooleanSetting(this, "Custom cooldown", false);
    public NumberSetting cooldownPercent = new NumberSetting(this, "Cooldown threshold", 100.0F, 0.0F, 100.0F, 5.0F).setVisible(this.customCooldown::getValue);
    public ModeSetting mode = new ModeSetting(this, "Trigger mode", "Aura", "Hidden");
    public NumberSetting hiddenDelay = new NumberSetting(this, "Click delay", 500.0F, 100.0F, 5000.0F, 100.0F).setVisible(() -> this.mode.is("Hidden"));
    private final TimerUtil timerUtil3 = new TimerUtil();
    private boolean flag43;
    public static LivingEntity lastShieldBreakTarget = null;
    public static long lastShieldBreakTime = 0L;

    private static float fallCritScore(float fallDistance, boolean isOnGround, boolean isTouchingWater, boolean isClimbing, boolean hasVehicle) {
        return fallDistance > 0.0F && !isOnGround && !isTouchingWater && !isClimbing && !hasVehicle ? 1.0F : 0.0F;
    }

    public static TriggerBot get() {
        return Modules.get(TriggerBot.class);
    }

    private int findAxeSlot() {
        int i = 0;

        int l;
        while (true) {
            if (i >= 9) {
                l = -1;
                break;
            }

            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                l = i;
                break;
            }

            i++;
        }

        return l;
    }

    private boolean isFalling() {
        if (RotationMathUtil.canCritEnvironment() && !mc.player.isOnGround()) {
            double y = mc.player.getVelocity().y;
            if (!(y > 0.1) && y != 0.1 && 0.1 > y) {
                return true;
            }
        }

        return false;
    }

    private void attack(LivingEntity lastShieldBreakTarget2, boolean var2) {
        if (var2 && mc.player.isSprinting() && this.typeSprint.is("Packet")) {
            mc.player.setSprinting(false);
            mc.player.sendSprintingPacket();
        }

        Hand activeHand;
        if (!mc.player.isBlocking()) {
            activeHand = null;
        } else {
            activeHand = mc.player.getActiveHand();
        }

        if (activeHand != null) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        }

        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        int axeSlot;
        if (lastShieldBreakTarget2 instanceof PlayerEntity && lastShieldBreakTarget2.isBlocking()) {
            axeSlot = this.findAxeSlot();
        } else {
            axeSlot = -1;
        }

        if (axeSlot != -1) {
            mc.player.getInventory().setSelectedSlot(axeSlot);
            lastShieldBreakTarget = lastShieldBreakTarget2;
            lastShieldBreakTime = System.currentTimeMillis();
        }

        mc.interactionManager.attackEntity(mc.player, lastShieldBreakTarget2);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (axeSlot != -1) {
            mc.player.getInventory().setSelectedSlot(selectedSlot);
        }

        if (activeHand != null) {
            mc.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(activeHand, 0, mc.player.getYaw(), mc.player.getPitch()));
        }
    }

    private boolean isValidTarget(LivingEntity target) {
        if (!(target instanceof ArmorStandEntity) && (!target.isInvisible() || this.invisible.getValue())) {
            if (!(target instanceof PlayerEntity)) {
                if (target instanceof AnimalEntity) {
                    return this.animals.getValue();
                }

                boolean flag1;
                if (target instanceof MobEntity && !this.mobs.getValue()) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                return flag1;
            }

            if (this.player.getValue()
                && !((PlayerEntity)target).isCreative()
                && !AntiBot.isBot((PlayerEntity)target)
                && (!Client.get().friendManager().isFriend(((PlayerEntity)target).getName().getString()) || this.friend.getValue())) {
                boolean flagx;
                if (!(((PlayerEntity)target).getArmorVisibility() > 0.0F) && !this.golyPlayer.getValue()) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private boolean canAttack() {
        boolean flag1;
        if (mc.player.isAlive()
            && !mc.player.isSpectator()
            && (!this.nohitead.getValue() || !mc.player.isUsingItem())
            && (!this.pauseContainer.getValue() || mc.currentScreen == null)) {
            boolean flagx;
            if (this.requireWeapon.getValue() && !this.isHoldingWeapon()) {
                flagx = false;
            } else {
                flagx = true;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private boolean isHoldingWeapon() {
        ItemStack mainHandStack = mc.player.getMainHandStack();
        boolean flagx;
        if (!mainHandStack.contains(DataComponentTypes.WEAPON) && !(mainHandStack.getItem() instanceof AxeItem)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static float cooldownScore(float attackCooldownProgress, float cooldownPercent) {
        return attackCooldownProgress * 100.0F >= cooldownPercent ? 1.0F : 0.0F;
    }

    private LivingEntity findTarget(double attackRange) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = mc.player.getCameraPosVec(1.0F);
            Vec3d lookVec = mc.player.getRotationVec(1.0F);
            Vec3d endPos = eyePos.add(lookVec.multiply(attackRange));
            double maxDistSq = attackRange * attackRange;
            if (!this.hitOfBlock.getValue()) {
                BlockHitResult blockHit = mc.world.raycast(new RaycastContext(eyePos, endPos, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                if (blockHit.getType() != Type.MISS) {
                    maxDistSq = eyePos.squaredDistanceTo(blockHit.getPos());
                }
            }

            Box searchBox = mc.player.getBoundingBox().stretch(lookVec.multiply(attackRange)).expand(1.0);
            LivingEntity bestTarget = null;
            double bestDistSq = maxDistSq;

            for (Entity living2 : mc.world.getOtherEntities(mc.player, searchBox, entity -> entity instanceof LivingEntity && !entity.isSpectator() && entity.canHit())) {
                LivingEntity living = (LivingEntity)living2;
                if (living.isAlive() && this.isValidTarget(living)) {
                    Box entityBox = living.getBoundingBox().expand((double)living.getTargetingMargin());
                    Optional<Vec3d> hit = entityBox.raycast(eyePos, endPos);
                    if (hit.isPresent()) {
                        double distSq = eyePos.squaredDistanceTo(hit.get());
                        if (distSq <= bestDistSq) {
                            bestDistSq = distSq;
                            bestTarget = living;
                        }
                    }
                }
            }

            return bestTarget;
        } else {
            return null;
        }
    }

    private boolean isCritConditionMet(boolean var1) {
        if (!var1) {
            if (this.onlyCrits.getValue()) {
                return true;
            }

            if (this.smartCrit.getValue() && RotationMathUtil.canCritEnvironment()) {
                if (!mc.player.isOnGround()) {
                    return true;
                }

                boolean flagx;
                if (mc.options.jumpKey.isPressed() && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, 0.5, 0.0))) {
                    flagx = true;
                } else {
                    flagx = false;
                }

                return flagx;
            }
        }

        return false;
    }

    private void tryAttack() {
        if (this.canAttack()) {
            LivingEntity target = this.findTarget((double)this.attackRange.getValue().floatValue());
            if (target != null && this.timerUtil3.isReached(this.hiddenDelay.getValue().longValue())) {
                this.attack(target, false);
                this.timerUtil3.reset();
            }
        }
    }

    private boolean isCooldownReady(boolean var1, float var2) {
        float attackCooldownProgress = mc.player.getAttackCooldownProgress(var2);
        if (!this.customCooldown.getValue()) {
            float f1;
            if (!var1) {
                f1 = 0.999F;
            } else {
                f1 = 0.93F;
            }

            if (!(attackCooldownProgress > f1) && attackCooldownProgress != f1) {
                return false;
            }
        } else if (!(cooldownScore(attackCooldownProgress, Math.min(this.cooldownPercent.getValue(), 99.9F)) > 0.5F)) {
            return false;
        }

        return true;
    }

    public boolean isSprintPaused() {
        boolean flagx;
        if (this.isEnabled() && this.flag43) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate) {
            this.flag43 = false;
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                if (!this.mode.is("Hidden")) {
                    if (this.canAttack()) {
                        LivingEntity target = this.findTarget((double)(this.attackRange.getValue() + this.preRange.getValue()));
                        if (target != null) {
                            boolean flagx;
                            if (RotationMathUtil.canCritEnvironment()
                                && fallCritScore(
                                        (float)mc.player.fallDistance,
                                        mc.player.isOnGround(),
                                        mc.player.isTouchingWater(),
                                        mc.player.isClimbing(),
                                        mc.player.hasVehicle()
                                    )
                                    > 0.5F) {
                                flagx = true;
                            } else {
                                flagx = false;
                            }

                            if (this.typeSprint.is("Silent") && (flagx || this.isFalling()) && this.isCooldownReady(true, 1.5F)) {
                                this.flag43 = true;
                                if (mc.player.isSprinting()) {
                                    mc.player.setSprinting(false);
                                    return;
                                }
                            }

                            if (this.findTarget((double)this.attackRange.getValue().floatValue()) == target) {
                                boolean flag1;
                                if (mc.player.getMainHandStack().isOf(Items.MACE)
                                    && !mc.player.isOnGround()
                                    && mc.player.fallDistance > 1.5) {
                                    flag1 = true;
                                } else {
                                    flag1 = false;
                                }

                                if (flag1 || this.isCooldownReady(flagx, 0.5F) && !this.isCritConditionMet(flagx)) {
                                    this.attack(target, flagx);
                                }
                            }
                        }
                    }
                } else {
                    this.tryAttack();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag43 = false;
    }

    static {
        PreLaunch.confirmNativeTrust(TriggerBot.class);
    }
}
