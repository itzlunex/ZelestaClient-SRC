package zelesta.topka.features.module.impl.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.player.KeyUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Sprint Reset",
    category = Category.COMBAT,
    desc = "Resets sprint on hit"
)
@Environment(EnvType.CLIENT)
public class SprintReset extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Sprint reset", "Packet", "WTap");
    private final NumberSetting chance = new NumberSetting(this, "Chance", 100.0F, 1.0F, 100.0F, 1.0F);
    private final NumberSetting maxTargetHurtTime = new NumberSetting(this, "Max target hurt time", 10.0F, 0.0F, 10.0F, 1.0F);
    private final BooleanSetting onlyWhileMoving = new BooleanSetting(this, "Only while moving", false);
    private final BooleanSetting onlyForward = new BooleanSetting(this, "Only forward", false);
    private final BooleanSetting onlyOnGround = new BooleanSetting(this, "Only on ground", false);
    private final BooleanSetting notInWater = new BooleanSetting(this, "Not in water", true);
    private final BooleanSetting onlyFacing = new BooleanSetting(this, "Only facing", false);
    private final BooleanSetting autoReSprint = new BooleanSetting(this, "Auto re-sprint", true).setVisible(() -> this.mode.is("Sprint reset"));
    private final BooleanSetting keepSprint = new BooleanSetting(this, "Keep sprint", false).setVisible(() -> this.mode.is("Sprint reset"));
    private final BooleanSetting inputReset = new BooleanSetting(this, "Input reset", false).setVisible(() -> this.mode.is("Sprint reset"));
    private final BooleanSetting randomDelay = new BooleanSetting(this, "Random delay", false).setVisible(() -> this.mode.is("Sprint reset"));
    private final NumberSetting minDelay = new NumberSetting(this, "Min delay", 50.0F, 0.0F, 500.0F, 10.0F)
        .setVisible(() -> this.mode.is("Sprint reset") && this.randomDelay.getValue());
    private final NumberSetting maxDelay = new NumberSetting(this, "Max delay", 150.0F, 0.0F, 500.0F, 10.0F)
        .setVisible(() -> this.mode.is("Sprint reset") && this.randomDelay.getValue());
    private final BooleanSetting forceSprintHit = new BooleanSetting(this, "Force sprint hit", true).setVisible(() -> this.mode.is("Packet"));
    private final BooleanSetting keepCrits = new BooleanSetting(this, "Keep crits", true).setVisible(() -> this.mode.is("Packet"));
    private final NumberSetting wTapDelay = new NumberSetting(this, "WTap delay", 0.0F, 0.0F, 10.0F, 1.0F).setVisible(() -> this.mode.is("WTap"));
    private final NumberSetting wTapLength = new NumberSetting(this, "WTap length", 1.0F, 1.0F, 10.0F, 1.0F).setVisible(() -> this.mode.is("WTap"));
    private static final float FLOAT_VALUE_16 = 60.0F;
    private boolean flag39;
    private int intValue29;
    private long longValue10;
    private int intValue30;
    private int wTapDelay2;
    private int wTapLength2;
    private boolean flag40;

    public static SprintReset get() {
        return Modules.get(SprintReset.class);
    }

    @Subscribe
    public void onInput(MoveInputEvent moveInputEvent) {
        if (this.wTapLength2 > 0) {
            if (this.wTapDelay2 > 0) {
                this.wTapDelay2--;
            } else {
                moveInputEvent.setForward(0.0F);
                moveInputEvent.setStrafe(0.0F);
                moveInputEvent.setDirectionalLow(false, false, false, false);
                this.wTapLength2--;
            }
        } else if (this.intValue30 > 0) {
            if (MovementUtil.isMoving()) {
                moveInputEvent.setForward(0.0F);
            }

            this.intValue30--;
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.flag39 && mc.player != null) {
            if (!this.autoReSprint.getValue()) {
                this.flag39 = false;
            } else if (this.randomDelay.getValue()) {
                if (System.currentTimeMillis() >= this.longValue10) {
                    this.longValue10 = 0L;
                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                    this.flag39 = false;
                }
            } else if (this.intValue29 > 0) {
                this.intValue29--;
            } else {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                this.flag39 = false;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null
            && this.mode.is("Sprint reset")
            && this.keepSprint.getValue()
            && packetEvent.isSend()
            && packetEvent.getPacket() instanceof ClientCommandC2SPacket clientCommandC2SPacket
            && clientCommandC2SPacket.getMode() == Mode.STOP_SPRINTING) {
            packetEvent.cancel();
            mc.player.setSprinting(true);
        }
    }

    private boolean canReset(Entity target) {
        if (this.onlyOnGround.getValue() && !mc.player.isOnGround()) {
            return false;
        } else if (!this.notInWater.getValue() || !mc.player.isTouchingWater() && !mc.player.isInLava()) {
            if (!this.onlyForward.getValue()
                || !(mc.player.input.getMovementInput().y <= 0.0F) && mc.player.input.getMovementInput().x == 0.0F) {
                if (this.onlyFacing.getValue() && target != null) {
                    Vec3d vec = target.getEntityPos().subtract(mc.player.getEntityPos());
                    float angle = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
                    if (Math.abs(MathHelper.wrapDegrees(angle - mc.player.getYaw())) > 60.0F) {
                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean isFullyChargedAndFree() {
        if (mc.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return false;
        } else {
            return !mc.player.getAbilities().flying
                    && !mc.player.isGliding()
                    && !mc.player.isClimbing()
                    && !mc.player.isInLava()
                    && !mc.player.isSubmergedInWater()
                    && !mc.player.hasVehicle()
                    && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                    && !mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.COBWEB)
                ? !mc.player.isOnGround() && mc.player.fallDistance > 0.0
                : false;
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null) {
            if (this.mode.is("Sprint reset") && this.keepSprint.getValue()) {
                mc.player.setSprinting(true);
                mc.options.sprintKey.setPressed(true);
                this.flag40 = true;
            } else if (attackEvent.getTarget() instanceof LivingEntity
                && (!this.onlyWhileMoving.getValue() || MovementUtil.isMoving())
                && this.canReset(attackEvent.getTarget())) {
                if (attackEvent.getTarget() instanceof LivingEntity living && living.hurtTime > this.maxTargetHurtTime.getValue().intValue()) {
                    return;
                }

                boolean flagx = this.mode.is("Packet") && this.forceSprintHit.getValue();
                if ((mc.player.isSprinting() || flagx) && ThreadLocalRandom.current().nextInt(100) < this.chance.getValue().intValue()) {
                    if (this.mode.is("Packet")) {
                        if (!this.keepCrits.getValue() || !this.isFullyChargedAndFree()) {
                            if (mc.player.isSprinting()) {
                                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                            }

                            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                            mc.player.setSprinting(true);
                            mc.player.lastSprinting = true;
                        }
                    } else if (this.mode.is("WTap")) {
                        if (this.wTapLength2 <= 0) {
                            this.wTapDelay2 = this.wTapDelay.getValue().intValue();
                            this.wTapLength2 = this.wTapLength.getValue().intValue();
                        }
                    } else {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                        this.flag39 = true;
                        if (this.inputReset.getValue() && mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isInLava()) {
                            this.intValue30 = 1;
                        }

                        if (this.randomDelay.getValue()) {
                            double d1 = (double)Math.min(this.minDelay.getValue(), this.maxDelay.getValue());
                            double d0 = (double)Math.max(this.minDelay.getValue(), this.maxDelay.getValue());
                            this.longValue10 = System.currentTimeMillis() + (long)(d1 + ThreadLocalRandom.current().nextDouble() * (d0 - d1));
                        } else {
                            this.intValue29 = 2;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.flag40) {
            KeyUtil.restore(mc.options.sprintKey);
        }

        this.flag40 = false;
        this.flag39 = false;
        this.intValue29 = 0;
        this.longValue10 = 0L;
        this.intValue30 = 0;
        this.wTapDelay2 = 0;
        this.wTapLength2 = 0;
    }
}
