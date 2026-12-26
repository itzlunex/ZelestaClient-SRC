package zelesta.topka.features.module.impl.combat;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.movement.Jesus;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.TimerUtil;

@ModuleInfo(
    name = "Criticals",
    desc = "Forces critical hits",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class Criticals extends Module {
    private final ModeSetting mode = new ModeSetting(
            this, "Mode", "Jump", "Packet", "NCP", "Updated NCP", "Grim V3", "SpookyTime", "FunSky", "Vulcan", "AnarchiaGG", "RWCollision", "Air packet"
        )
        .alias("Vanilla", "Packet")
        .alias("Packet strict", "Updated NCP")
        .alias("MatrixNCP", "Updated NCP")
        .alias("Strict", "NCP")
        .alias("Grim", "Grim V3")
        .alias("Low hop", "Jump")
        .alias("MetaHvH", "Jump");
    private final BooleanSetting stopSprint = new BooleanSetting(this, "Stop sprint", false);
    private final BooleanSetting moveFix = new BooleanSetting(this, "Move fix", false).setVisible(() -> this.mode.is("Grim V3"));
    private final BooleanSetting syncJesus = new BooleanSetting(this, "Sync Jesus", true).setVisible(() -> this.mode.is("FunSky"));
    private final BooleanSetting onlyOnDamage = new BooleanSetting(this, "Only on damage", false).setVisible(() -> this.mode.is("Vulcan"));
    private final Queue<Packet<?>> queue2 = new ConcurrentLinkedQueue<>();
    private ClientPlayNetworkHandler networkHandler;
    private final TimerUtil timerUtil2 = new TimerUtil();
    private boolean flag28;
    private boolean flag29;

    public static Criticals get() {
        return Modules.get(Criticals.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.mode.is("AnarchiaGG")
            && !this.queue2.isEmpty()
            && mc.player != null
            && mc.world != null
            && !mc.isInSingleplayer()
            && (!this.isInWeb() || this.timerUtil2.isReached(1000L))) {
            this.resetState();
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null) {
            if (packetEvent.isSend()) {
                if (this.mode.is("AnarchiaGG") && !mc.isInSingleplayer() && !this.flag29 && this.isInWeb()) {
                    if (!this.isActionPacket(packetEvent.getPacket()) && !(packetEvent.getPacket() instanceof CommonPongC2SPacket)) {
                        if (this.networkHandler != mc.player.networkHandler) {
                            this.networkHandler = mc.player.networkHandler;
                            this.queue2.clear();
                        }

                        this.queue2.add(packetEvent.getPacket());
                        packetEvent.cancel();
                        return;
                    }

                    this.resetState();
                }

                if (packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket && this.flag28) {
                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                    this.flag28 = false;
                }
            } else if (this.mode.is("AnarchiaGG")
                && !mc.isInSingleplayer()
                && (
                    packetEvent.getPacket() instanceof ExplosionS2CPacket
                        || packetEvent.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
                            && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()
                )) {
                this.resetState();
            }
        }
    }

    private void resetState() {
        this.timerUtil2.reset();
        if (mc.player != null && mc.player.networkHandler == this.networkHandler) {
            this.flag29 = true;

            Packet packet;
            try {
                while ((packet = this.queue2.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag29 = false;
            }
        } else {
            this.queue2.clear();
        }
    }

    private Full createFullPacket(double x, double y, double z, boolean var7) {
        return new Full(x, y, z, mc.player.getYaw(), mc.player.getPitch(), var7, mc.player.horizontalCollision);
    }

    private boolean isActionPacket(Packet<?> packet) {
        return packet instanceof PlayerInteractEntityC2SPacket
            || packet instanceof UpdateSelectedSlotC2SPacket
            || packet instanceof HandSwingC2SPacket
            || packet instanceof PlayerInteractBlockC2SPacket
            || packet instanceof PlayerInteractItemC2SPacket
            || packet instanceof ClickSlotC2SPacket;
    }

    private void sendPosition(double x, double y, double z, boolean var7) {
        mc.player.networkHandler.sendPacket(new PositionAndOnGround(x, y, z, var7, mc.player.horizontalCollision));
    }

    private void sendFull(double x, double y, double z, boolean var7) {
        mc.player.networkHandler.sendPacket(this.createFullPacket(x, y, z, var7));
    }

    private boolean isInWeb() {
        return mc.player != null && mc.world != null && mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.COBWEB);
    }

    private void sendGrimCrit() {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        switch (threadLocalRandom.nextInt(7)) {
            case 0:
                this.sendPosition(x, y + 0.001 + threadLocalRandom.nextDouble() * 0.005, z, false);
                this.sendPosition(x, y, z, false);
                break;
            case 1:
                this.sendPosition(x, y + 0.0025 + threadLocalRandom.nextDouble() * 0.003, z, false);
                this.sendPosition(x, y - 0.001, z, false);
                this.sendPosition(x, y, z, false);
                break;
            case 2:
                float yaw = mc.player.getYaw();
                float pitch = mc.player.getPitch();
                float f2 = (float)(-0.1 + threadLocalRandom.nextDouble() * 0.2);
                mc.player.networkHandler.sendPacket(new Full(x, y + 0.002, z, yaw + 1.0F, pitch + f2, false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(new Full(x, y - 0.001, z, yaw - 1.0F, pitch - f2, false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(this.createFullPacket(x, y, z, false));
                break;
            case 3:
                for (int j = 1; j <= 3; j++) {
                    this.sendPosition(x, y + (0.001 + threadLocalRandom.nextDouble() * 0.002) * (double)j, z, false);
                }

                this.sendPosition(x, y, z, false);
                break;
            case 4:
                for (int i = 0; i < 6; i++) {
                    this.sendPosition(x, y + 7.0E-4 * (double)i, z, false);
                }

                this.sendPosition(x, y, z, false);
                break;
            case 5:
                this.sendPosition(x, y + 0.001, z, true);
                this.sendPosition(x, y + 0.0015, z, false);
                this.sendPosition(x, y, z, true);
                this.sendPosition(x, y, z, false);
                break;
            default:
                double d3 = (threadLocalRandom.nextDouble() - 0.5) * 1.0E-4;
                double d4 = (threadLocalRandom.nextDouble() - 0.5) * 1.0E-4;
                this.sendPosition(x + d3, y + 0.0015, z + d4, false);
                this.sendPosition(x - d3, y + 5.0E-4, z - d4, false);
                this.sendPosition(x, y, z, false);
        }
    }

    private boolean canCrit() {
        if (mc.player.isTouchingWater()) {
            return false;
        } else if (mc.player.isInLava()) {
            return false;
        } else if (mc.player.isClimbing()) {
            return false;
        } else {
            return mc.player.isGliding() ? false : !mc.player.hasStatusEffect(StatusEffects.BLINDNESS);
        }
    }

    public boolean canCritical() {
        return this.isEnabled() && mc.player.fallDistance <= 0.0 && !mc.player.isOnGround();
    }

    @Subscribe
    public void onEvent(UpdateEvent updateEvent) {
        if (this.mode.is("FunSky")
            && this.syncJesus.getValue()
            && mc.player != null
            && mc.player.isTouchingWater()
            && Jesus.get().isEnabled()
            && AttackAura.target != null) {
            mc.player.addVelocity(0.0, 0.04, 0.0);
        } else if (this.mode.is("Jump")
            && !AttackAura.get().usesStrafeCriticals()
            && mc.player != null
            && mc.player.getAttackCooldownProgress(2.0F) >= 1.0F
            && mc.player.isOnGround()
            && AttackAura.target != null) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.04, mc.player.getVelocity().z);
            mc.player.velocityDirty = true;
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null && (attackEvent.getTarget() != AttackAura.target || !AttackAura.get().usesStrafeCriticals())) {
            if (this.mode.is("Air packet")) {
                if (!mc.player.isOnGround() && mc.player.hurtTime <= 0) {
                    this.sendGrimCrit();
                }
            } else if (this.mode.is("AnarchiaGG")) {
                if (this.canCrit()) {
                    this.resetState();
                }
            } else {
                boolean flagx = this.mode.is("Grim V3");
                boolean flag1 = this.mode.is("Packet");
                boolean flag2x = this.mode.is("NCP");
                boolean flag3 = this.mode.is("Updated NCP");
                boolean flag4 = this.mode.is("Vulcan");
                boolean flag5 = this.mode.is("RWCollision");
                boolean flag6 = this.mode.is("SpookyTime");
                boolean flag7 = this.mode.is("FunSky");
                if ((flagx || flag1 || flag2x || flag3 || flag4 || flag5 || flag6 || flag7)
                    && (!this.moveFix.getValue() || !flagx || !(mc.player.input.getMovementInput().length() > 0.01F))
                    && (!flag7 || !mc.options.jumpKey.isPressed())
                    && (flag6 || mc.player.isOnGround())
                    && (!flag2x && !flag4 || this.canCrit())) {
                    double x = mc.player.getX();
                    double y = mc.player.getY();
                    double z = mc.player.getZ();
                    if (this.stopSprint.getValue() && mc.player.isSprinting()) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                        this.flag28 = true;
                    }

                    if (flag1) {
                        double y2 = y + 0.003 + Math.random() * 0.001;
                        double y3 = y - 0.001 - Math.random() * 0.001;
                        this.sendFull(x, y2, z, false);
                        this.sendFull(x, y3, z, false);
                        mc.player.fallDistance = 1.0E-4F;
                    } else if (flag6) {
                        if (mc.player.isOnGround()) {
                            this.sendPosition(x, y - 1.0E-6, z, true);
                        } else {
                            this.sendPosition(x, y + 1.0E-6, z, true);
                            this.sendPosition(x, y, z, true);
                        }
                    } else if (flagx) {
                        if (mc.player.isCrawling()) {
                            return;
                        }

                        this.sendFull(x, y, z, true);
                        this.sendFull(x, y + 0.0625, z, false);
                        this.sendFull(x, y + 0.04535F, z, false);
                    } else if (flag2x) {
                        this.sendFull(x, y + 0.05, z, false);
                        this.sendFull(x, y, z, false);
                        this.sendFull(x, y + 0.012511, z, false);
                        this.sendFull(x, y, z, true);
                    } else if (flag4) {
                        if (this.onlyOnDamage.getValue() && mc.player.hurtTime <= 0) {
                            return;
                        }

                        boolean flag8 = mc.player.hasStatusEffect(StatusEffects.SPEED) && mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() >= 1;
                        double d4 = flag8 ? 0.0391 : 0.0282;
                        this.sendFull(x, y + d4, z, false);
                        this.sendFull(x, y, z, false);
                        this.sendFull(x, y, z, true);
                    } else if (flag3 || flag7) {
                        this.sendFull(x, y + 2.71875E-7, z, false);
                        this.sendFull(x, y, z, false);
                    } else if (flag5 && mc.player.hurtTime == 0) {
                        mc.player.networkHandler.sendPacket(this.createFullPacket(x, y + 1.0E-6, z, true));
                        mc.player.networkHandler.sendPacket(this.createFullPacket(x, y, z, false));
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.mode.is("AnarchiaGG")) {
            this.resetState();
        }
    }
}
