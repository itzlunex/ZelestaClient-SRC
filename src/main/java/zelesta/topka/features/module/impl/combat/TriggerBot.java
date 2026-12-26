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
    private static final float FLOAT_VALUE = 0.999F;
    private static final float FLOAT_VALUE_2 = 0.93F;
    private static final double DOUBLE_VALUE = 1.5;
    private static final double DOUBLE_VALUE_2 = 0.1;
    private static final double DOUBLE_VALUE_3 = 0.5;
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
    private final TimerUtil timerUtil = new TimerUtil();
    private boolean flag;
    public static LivingEntity lastShieldBreakTarget = null;
    public static long lastShieldBreakTime = 0L;

    private static float priv_gea(float var0, boolean var1, boolean var2, boolean var3, boolean var4) {
        return var0 > 0.0F && !var1 && !var2 && !var3 && !var4 ? 1.0F : 0.0F;
    }

    public static TriggerBot get() {
        return Modules.get(TriggerBot.class);
    }

    private int priv_mea() {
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

    private boolean priv_pea() {
        if (RotationMathUtil.canCritEnvironment() && !mc.player.isOnGround()) {
            double d0 = mc.player.getVelocity().y;
            if (!(d0 > 0.1) && d0 != 0.1 && 0.1 > d0) {
                return true;
            }
        }

        return false;
    }

    private void priv_lea(LivingEntity var1, boolean var2) {
        if (var2 && mc.player.isSprinting() && this.typeSprint.is("Packet")) {
            mc.player.setSprinting(false);
            mc.player.sendSprintingPacket();
        }

        Hand hand;
        if (!mc.player.isBlocking()) {
            hand = null;
        } else {
            hand = mc.player.getActiveHand();
        }

        if (hand != null) {
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        }

        int i = mc.player.getInventory().getSelectedSlot();
        int j;
        if (var1 instanceof PlayerEntity && var1.isBlocking()) {
            j = this.priv_mea();
        } else {
            j = -1;
        }

        if (j != -1) {
            mc.player.getInventory().setSelectedSlot(j);
            lastShieldBreakTarget = var1;
            lastShieldBreakTime = System.currentTimeMillis();
        }

        mc.interactionManager.attackEntity(mc.player, var1);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (j != -1) {
            mc.player.getInventory().setSelectedSlot(i);
        }

        if (hand != null) {
            mc.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(hand, 0, mc.player.getYaw(), mc.player.getPitch()));
        }
    }

    private boolean priv_aaea(LivingEntity var1) {
        if (!(var1 instanceof ArmorStandEntity) && (!var1.isInvisible() || this.invisible.getValue())) {
            if (!(var1 instanceof PlayerEntity)) {
                if (var1 instanceof AnimalEntity) {
                    return this.animals.getValue();
                }

                boolean flag1;
                if (var1 instanceof MobEntity && !this.mobs.getValue()) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                return flag1;
            }

            if (this.player.getValue()
                && !((PlayerEntity)var1).isCreative()
                && !AntiBot.isBot((PlayerEntity)var1)
                && (!Client.get().friendManager().isFriend(((PlayerEntity)var1).getName().getString()) || this.friend.getValue())) {
                boolean flagx;
                if (!(((PlayerEntity)var1).getArmorVisibility() > 0.0F) && !this.golyPlayer.getValue()) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private boolean priv_vea() {
        boolean flag1;
        if (mc.player.isAlive()
            && !mc.player.isSpectator()
            && (!this.nohitead.getValue() || !mc.player.isUsingItem())
            && (!this.pauseContainer.getValue() || mc.currentScreen == null)) {
            boolean flagx;
            if (this.requireWeapon.getValue() && !this.priv_nea()) {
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

    private boolean priv_nea() {
        ItemStack itemstack = mc.player.getMainHandStack();
        boolean flagx;
        if (!itemstack.contains(DataComponentTypes.WEAPON) && !(itemstack.getItem() instanceof AxeItem)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static float priv_oea(float var0, float var1) {
        return var0 * 100.0F >= var1 ? 1.0F : 0.0F;
    }

    private LivingEntity priv_yea(double var1) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = mc.player.getCameraPosVec(1.0F);
            Vec3d lookVec = mc.player.getRotationVec(1.0F);
            Vec3d endPos = eyePos.add(lookVec.multiply(var1));
            double maxDistSq = var1 * var1;
            if (!this.hitOfBlock.getValue()) {
                BlockHitResult blockHit = mc.world.raycast(new RaycastContext(eyePos, endPos, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                if (blockHit.getType() != Type.MISS) {
                    maxDistSq = eyePos.squaredDistanceTo(blockHit.getPos());
                }
            }

            Box searchBox = mc.player.getBoundingBox().stretch(lookVec.multiply(var1)).expand(1.0);
            LivingEntity bestTarget = null;
            double bestDistSq = maxDistSq;

            for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox, e -> e instanceof LivingEntity && !e.isSpectator() && e.canHit())) {
                LivingEntity living = (LivingEntity)entity;
                if (living.isAlive() && this.priv_aaea(living)) {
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

    private boolean priv_wea(boolean var1) {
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

    private void priv_uea() {
        if (this.priv_vea()) {
            LivingEntity target = this.priv_yea((double)this.attackRange.getValue().floatValue());
            if (target != null && this.timerUtil.isReached(this.hiddenDelay.getValue().longValue())) {
                this.priv_lea(target, false);
                this.timerUtil.reset();
            }
        }
    }

    private boolean priv_fea(boolean var1, float var2) {
        float f = mc.player.getAttackCooldownProgress(var2);
        if (!this.customCooldown.getValue()) {
            float f1;
            if (!var1) {
                f1 = 0.999F;
            } else {
                f1 = 0.93F;
            }

            if (!(f > f1) && f != f1) {
                return false;
            }
        } else if (!(priv_oea(f, Math.min(this.cooldownPercent.getValue(), 99.9F)) > 0.5F)) {
            return false;
        }

        return true;
    }

    public boolean isSprintPaused() {
        boolean flagx;
        if (this.isEnabled() && this.flag) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate) {
            this.flag = false;
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                if (!this.mode.is("Hidden")) {
                    if (this.priv_vea()) {
                        LivingEntity livingentity = this.priv_yea((double)(this.attackRange.getValue() + this.preRange.getValue()));
                        if (livingentity != null) {
                            boolean flagx;
                            if (RotationMathUtil.canCritEnvironment()
                                && priv_gea(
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

                            if (this.typeSprint.is("Silent") && (flagx || this.priv_pea()) && this.priv_fea(true, 1.5F)) {
                                this.flag = true;
                                if (mc.player.isSprinting()) {
                                    mc.player.setSprinting(false);
                                    return;
                                }
                            }

                            if (this.priv_yea((double)this.attackRange.getValue().floatValue()) == livingentity) {
                                boolean flag1;
                                if (mc.player.getMainHandStack().isOf(Items.MACE)
                                    && !mc.player.isOnGround()
                                    && mc.player.fallDistance > 1.5) {
                                    flag1 = true;
                                } else {
                                    flag1 = false;
                                }

                                if (flag1 || this.priv_fea(flagx, 0.5F) && !this.priv_wea(flagx)) {
                                    this.priv_lea(livingentity, flagx);
                                }
                            }
                        }
                    }
                } else {
                    this.priv_uea();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
    }

    static {
        PreLaunch.confirmNativeTrust(TriggerBot.class);
    }
}
