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
    private final Queue<Packet<?>> queue = new ConcurrentLinkedQueue<>();
    private ClientPlayNetworkHandler clientPlayNetworkHandler;
    private final TimerUtil timerUtil = new TimerUtil();
    private boolean flag;
    private boolean flag2;

    public static Criticals get() {
        return Modules.get(Criticals.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.mode.is("AnarchiaGG")
            && !this.queue.isEmpty()
            && mc.player != null
            && mc.world != null
            && !mc.isInSingleplayer()
            && (!this.priv_odh() || this.timerUtil.isReached(1000L))) {
            this.priv_gdh();
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null) {
            if (var1.isSend()) {
                if (this.mode.is("AnarchiaGG") && !mc.isInSingleplayer() && !this.flag2 && this.priv_odh()) {
                    if (!this.priv_vdh(var1.getPacket()) && !(var1.getPacket() instanceof CommonPongC2SPacket)) {
                        if (this.clientPlayNetworkHandler != mc.player.networkHandler) {
                            this.clientPlayNetworkHandler = mc.player.networkHandler;
                            this.queue.clear();
                        }

                        this.queue.add(var1.getPacket());
                        var1.cancel();
                        return;
                    }

                    this.priv_gdh();
                }

                if (var1.getPacket() instanceof PlayerInteractEntityC2SPacket && this.flag) {
                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
                    this.flag = false;
                }
            } else if (this.mode.is("AnarchiaGG")
                && !mc.isInSingleplayer()
                && (
                    var1.getPacket() instanceof ExplosionS2CPacket
                        || var1.getPacket() instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket
                            && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()
                )) {
                this.priv_gdh();
            }
        }
    }

    private void priv_gdh() {
        this.timerUtil.reset();
        if (mc.player != null && mc.player.networkHandler == this.clientPlayNetworkHandler) {
            this.flag2 = true;

            Packet packet;
            try {
                while ((packet = this.queue.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag2 = false;
            }
        } else {
            this.queue.clear();
        }
    }

    private Full priv_ldh(double var1, double var3, double var5, boolean var7) {
        return new Full(var1, var3, var5, mc.player.getYaw(), mc.player.getPitch(), var7, mc.player.horizontalCollision);
    }

    private boolean priv_vdh(Packet<?> var1) {
        return var1 instanceof PlayerInteractEntityC2SPacket
            || var1 instanceof UpdateSelectedSlotC2SPacket
            || var1 instanceof HandSwingC2SPacket
            || var1 instanceof PlayerInteractBlockC2SPacket
            || var1 instanceof PlayerInteractItemC2SPacket
            || var1 instanceof ClickSlotC2SPacket;
    }

    private void priv_wdh(double var1, double var3, double var5, boolean var7) {
        mc.player.networkHandler.sendPacket(new PositionAndOnGround(var1, var3, var5, var7, mc.player.horizontalCollision));
    }

    private void priv_pdh(double var1, double var3, double var5, boolean var7) {
        mc.player.networkHandler.sendPacket(this.priv_ldh(var1, var3, var5, var7));
    }

    private boolean priv_odh() {
        return mc.player != null && mc.world != null && mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.COBWEB);
    }

    private void priv_fdh() {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        double d0 = mc.player.getX();
        double d1 = mc.player.getY();
        double d2 = mc.player.getZ();
        switch (threadlocalrandom.nextInt(7)) {
            case 0:
                this.priv_wdh(d0, d1 + 0.001 + threadlocalrandom.nextDouble() * 0.005, d2, false);
                this.priv_wdh(d0, d1, d2, false);
                break;
            case 1:
                this.priv_wdh(d0, d1 + 0.0025 + threadlocalrandom.nextDouble() * 0.003, d2, false);
                this.priv_wdh(d0, d1 - 0.001, d2, false);
                this.priv_wdh(d0, d1, d2, false);
                break;
            case 2:
                float f1 = mc.player.getYaw();
                float f = mc.player.getPitch();
                float f2 = (float)(-0.1 + threadlocalrandom.nextDouble() * 0.2);
                mc.player.networkHandler.sendPacket(new Full(d0, d1 + 0.002, d2, f1 + 1.0F, f + f2, false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(new Full(d0, d1 - 0.001, d2, f1 - 1.0F, f - f2, false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(this.priv_ldh(d0, d1, d2, false));
                break;
            case 3:
                for (int j = 1; j <= 3; j++) {
                    this.priv_wdh(d0, d1 + (0.001 + threadlocalrandom.nextDouble() * 0.002) * (double)j, d2, false);
                }

                this.priv_wdh(d0, d1, d2, false);
                break;
            case 4:
                for (int i = 0; i < 6; i++) {
                    this.priv_wdh(d0, d1 + 7.0E-4 * (double)i, d2, false);
                }

                this.priv_wdh(d0, d1, d2, false);
                break;
            case 5:
                this.priv_wdh(d0, d1 + 0.001, d2, true);
                this.priv_wdh(d0, d1 + 0.0015, d2, false);
                this.priv_wdh(d0, d1, d2, true);
                this.priv_wdh(d0, d1, d2, false);
                break;
            default:
                double d3 = (threadlocalrandom.nextDouble() - 0.5) * 1.0E-4;
                double d4 = (threadlocalrandom.nextDouble() - 0.5) * 1.0E-4;
                this.priv_wdh(d0 + d3, d1 + 0.0015, d2 + d4, false);
                this.priv_wdh(d0 - d3, d1 + 5.0E-4, d2 - d4, false);
                this.priv_wdh(d0, d1, d2, false);
        }
    }

    private boolean priv_udh() {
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
    public void onEvent(UpdateEvent var1) {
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
    public void onAttack(AttackEvent var1) {
        if (mc.player != null && (var1.getTarget() != AttackAura.target || !AttackAura.get().usesStrafeCriticals())) {
            if (this.mode.is("Air packet")) {
                if (!mc.player.isOnGround() && mc.player.hurtTime <= 0) {
                    this.priv_fdh();
                }
            } else if (this.mode.is("AnarchiaGG")) {
                if (this.priv_udh()) {
                    this.priv_gdh();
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
                    && (!flag2x && !flag4 || this.priv_udh())) {
                    double d0 = mc.player.getX();
                    double d1 = mc.player.getY();
                    double d2 = mc.player.getZ();
                    if (this.stopSprint.getValue() && mc.player.isSprinting()) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                        this.flag = true;
                    }

                    if (flag1) {
                        double d3 = d1 + 0.003 + Math.random() * 0.001;
                        double d5 = d1 - 0.001 - Math.random() * 0.001;
                        this.priv_pdh(d0, d3, d2, false);
                        this.priv_pdh(d0, d5, d2, false);
                        mc.player.fallDistance = 1.0E-4F;
                    } else if (flag6) {
                        if (mc.player.isOnGround()) {
                            this.priv_wdh(d0, d1 - 1.0E-6, d2, true);
                        } else {
                            this.priv_wdh(d0, d1 + 1.0E-6, d2, true);
                            this.priv_wdh(d0, d1, d2, true);
                        }
                    } else if (flagx) {
                        if (mc.player.isCrawling()) {
                            return;
                        }

                        this.priv_pdh(d0, d1, d2, true);
                        this.priv_pdh(d0, d1 + 0.0625, d2, false);
                        this.priv_pdh(d0, d1 + 0.04535F, d2, false);
                    } else if (flag2x) {
                        this.priv_pdh(d0, d1 + 0.05, d2, false);
                        this.priv_pdh(d0, d1, d2, false);
                        this.priv_pdh(d0, d1 + 0.012511, d2, false);
                        this.priv_pdh(d0, d1, d2, true);
                    } else if (flag4) {
                        if (this.onlyOnDamage.getValue() && mc.player.hurtTime <= 0) {
                            return;
                        }

                        boolean flag8 = mc.player.hasStatusEffect(StatusEffects.SPEED) && mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() >= 1;
                        double d4 = flag8 ? 0.0391 : 0.0282;
                        this.priv_pdh(d0, d1 + d4, d2, false);
                        this.priv_pdh(d0, d1, d2, false);
                        this.priv_pdh(d0, d1, d2, true);
                    } else if (flag3 || flag7) {
                        this.priv_pdh(d0, d1 + 2.71875E-7, d2, false);
                        this.priv_pdh(d0, d1, d2, false);
                    } else if (flag5 && mc.player.hurtTime == 0) {
                        mc.player.networkHandler.sendPacket(this.priv_ldh(d0, d1 + 1.0E-6, d2, true));
                        mc.player.networkHandler.sendPacket(this.priv_ldh(d0, d1, d2, false));
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.mode.is("AnarchiaGG")) {
            this.priv_gdh();
        }
    }
}
