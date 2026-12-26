package zelesta.topka.features.module.impl.movement;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.ArmorSwapUtil;

@ModuleInfo(
    name = "Air Stuck",
    category = Category.MOVEMENT,
    desc = "Freeze in mid-air"
)
@Environment(EnvType.CLIENT)
public class AirStuck extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Default", "Elytra");
    private final BooleanSetting catchMoment = new BooleanSetting(this, "Catch moment", false).setVisible(() -> this.mode.is("Default"));
    private final BooleanSetting timingStuck = new BooleanSetting(this, "Timing stuck", false).setVisible(() -> this.mode.is("Default"));
    private final BooleanSetting rotationBypass = new BooleanSetting(this, "Rotation bypass", true);
    private final BooleanSetting flushOnDisable = new BooleanSetting(this, "Flush on disable", false).setVisible(() -> this.mode.is("Default"));
    private final NumberSetting autoDisable = new NumberSetting(this, "Auto disable", 0.0F, 0.0F, 30.0F, 1.0F).setVisible(() -> this.mode.is("Default"));
    private final BooleanSetting autoSwap = new BooleanSetting(this, "Swap elytra", false).setVisible(() -> this.mode.is("Elytra"));
    private final NumberSetting speed = new NumberSetting(this, "Speed", 2.0F, 0.1F, 10.0F, 0.1F).setVisible(() -> this.mode.is("Elytra"));
    private static final double DOUBLE_VALUE = 6.0;
    private static final double DOUBLE_VALUE_2 = 0.25;
    private static final int INT_VALUE = 120;
    private static final long LONG_VALUE = 600L;
    private final Object packetLock = new Object();
    private final Deque<Packet<?>> heldPackets = new ArrayDeque<>();
    private volatile boolean flushing;
    private volatile boolean resyncRequested;
    private long enabledAt;
    private long lastSwapAt;
    private boolean swappedToChestplate;
    private ClientPlayerEntity boundPlayer;
    private ClientWorld boundWorld;
    private volatile Vec3d stuckPos;
    private Vec3d savedVelocity;
    private double peakY = Double.NaN;
    private volatile boolean stuck;

    public ModeSetting mode() {
        return this.mode;
    }

    public static AirStuck getInstance() {
        return Modules.get(AirStuck.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.stuck && !this.mode.is("Elytra") && this.priv_bfb()) {
            var1.setForward(0.0F);
            var1.setStrafe(0.0F);
            boolean flag = var1.getInput() != null && var1.getInput().sneak();
            var1.setInput(new PlayerInput(false, false, false, false, false, flag, false));
        }
    }

    private void priv_ofa() {
        if (mc.player != null && this.stuckPos != null) {
            mc.player.setVelocity(Vec3d.ZERO);
            mc.player.setPosition(this.stuckPos.x, this.stuckPos.y, this.stuckPos.z);
            mc.player.fallDistance = 0.0;
            if (mc.player.isSprinting()) {
                mc.player.setSprinting(false);
            }
        }
    }

    public Object packetLock() {
        return this.packetLock;
    }

    public ClientWorld boundWorld() {
        return this.boundWorld;
    }

    private static boolean priv_yfa(Vec3d var0) {
        return var0 != null && Double.isFinite(var0.x) && Double.isFinite(var0.y) && Double.isFinite(var0.z);
    }

    private boolean priv_aafa() {
        return mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.currentScreenHandler == mc.player.playerScreenHandler;
    }

    private void priv_nfa() {
        if (!this.flushing) {
            List<Packet<?>> list = this.priv_mfa();
            if (!list.isEmpty() && this.priv_bfb() && mc.player.networkHandler != null) {
                ClientConnection clientconnection = mc.player.networkHandler.getConnection();
                if (clientconnection != null && clientconnection.isOpen()) {
                    this.flushing = true;

                    try {
                        for (Packet<?> packet : list) {
                            if (!this.priv_bfb() || mc.player.networkHandler == null || !clientconnection.isOpen()) {
                                break;
                            }

                            clientconnection.send(packet, null);
                        }
                    } finally {
                        this.flushing = false;
                    }
                }
            }
        }
    }

    private void priv_ufa() {
        if (this.autoSwap.getValue()
            && ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA)
            && !this.swappedToChestplate
            && this.priv_aafa()
            && System.currentTimeMillis() - this.lastSwapAt >= 600L
            && ArmorSwapUtil.releaseChest(Items.ELYTRA)) {
            this.swappedToChestplate = true;
            this.lastSwapAt = System.currentTimeMillis();
        }

        if (mc.player.isGliding()) {
            this.stuck = false;
            this.stuckPos = null;
            this.savedVelocity = null;
        } else if (mc.options.forwardKey.isPressed()) {
            this.stuck = false;
            this.stuckPos = null;
            this.savedVelocity = null;
            double d0 = Math.toRadians((double)mc.player.getYaw());
            double d1 = -Math.sin(d0) * (double)this.speed.getValue().floatValue() * 0.1;
            double d2 = Math.cos(d0) * (double)this.speed.getValue().floatValue() * 0.1;
            mc.player.setVelocity(d1, 0.0, d2);
            mc.player.fallDistance = 0.0;
        } else {
            if (!this.stuck) {
                this.priv_vfa();
            }

            this.priv_ofa();
        }
    }

    private boolean priv_ffa() {
        if (this.mode.is("Elytra") || mc.player == null || mc.world == null) {
            return false;
        } else if (mc.player.isOnGround()) {
            this.peakY = Double.NaN;
            return false;
        } else {
            if (this.timingStuck.getValue()) {
                LivingEntity livingentity = AttackAura.target;
                if (livingentity == null || !livingentity.isAlive()) {
                    return false;
                }

                if ((double)mc.player.distanceTo(livingentity) > 6.0) {
                    return false;
                }

                if (livingentity.getY() + (double)livingentity.getHeight() * 0.5 >= mc.player.getY() - 0.25) {
                    return false;
                }
            }

            if (this.catchMoment.getValue() && !this.stuck) {
                double d0 = mc.player.getY();
                if (Double.isNaN(this.peakY) || d0 > this.peakY) {
                    this.peakY = d0;
                    return false;
                }

                if (d0 >= this.peakY) {
                    return false;
                }
            }

            return true;
        }
    }

    private void priv_gfa(boolean var1) {
        if (var1 && this.savedVelocity != null && this.priv_bfb()) {
            mc.player.setVelocity(this.savedVelocity);
        }

        this.stuck = false;
        this.stuckPos = null;
        this.savedVelocity = null;
    }

    private boolean priv_bfb() {
        return mc.player != null && mc.world != null && mc.player == this.boundPlayer && mc.world == this.boundWorld;
    }

    private void priv_bbfa() {
        if (!ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA) && !ArmorSwapUtil.equipChest(Items.ELYTRA)) {
            int i = this.priv_afb();
            if (i != -1) {
                int j = mc.player.playerScreenHandler.syncId;
                mc.interactionManager.clickSlot(j, i, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(j, 6, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(j, i, 0, SlotActionType.PICKUP, mc.player);
            }
        }
    }

    private boolean priv_wfa() {
        synchronized (this.packetLock) {
            return !this.heldPackets.isEmpty();
        }
    }

    private void priv_pfa(Packet<?> var1) {
        synchronized (this.packetLock) {
            while (this.heldPackets.size() >= 120) {
                this.heldPackets.pollFirst();
            }

            this.heldPackets.addLast(var1);
        }
    }

    private void priv_tfb() {
        this.priv_lfa();
        this.flushing = false;
        this.resyncRequested = false;
        this.swappedToChestplate = false;
        this.lastSwapAt = 0L;
        this.boundPlayer = null;
        this.boundWorld = null;
        this.stuckPos = null;
        this.savedVelocity = null;
        this.peakY = Double.NaN;
        this.stuck = false;
    }

    private int priv_afb() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                return i < 9 ? i + 36 : i;
            }
        }

        return -1;
    }

    public BooleanSetting autoSwap() {
        return this.autoSwap;
    }

    public boolean flushing() {
        return this.flushing;
    }

    public long enabledAt() {
        return this.enabledAt;
    }

    private List<Packet<?>> priv_mfa() {
        synchronized (this.packetLock) {
            if (this.heldPackets.isEmpty()) {
                return List.of();
            } else {
                ArrayList arraylist = new ArrayList<>(this.heldPackets);
                this.heldPackets.clear();
                return arraylist;
            }
        }
    }

    private void priv_lfa() {
        synchronized (this.packetLock) {
            this.heldPackets.clear();
        }
    }

    public long lastSwapAt() {
        return this.lastSwapAt;
    }

    public Vec3d stuckPos() {
        return this.stuckPos;
    }

    public boolean stuck() {
        return this.stuck;
    }

    public boolean swappedToChestplate() {
        return this.swappedToChestplate;
    }

    public NumberSetting autoDisable() {
        return this.autoDisable;
    }

    public NumberSetting speed() {
        return this.speed;
    }

    public BooleanSetting rotationBypass() {
        return this.rotationBypass;
    }

    public BooleanSetting flushOnDisable() {
        return this.flushOnDisable;
    }

    public Deque<Packet<?>> heldPackets() {
        return this.heldPackets;
    }

    public boolean resyncRequested() {
        return this.resyncRequested;
    }

    public BooleanSetting catchMoment() {
        return this.catchMoment;
    }

    public BooleanSetting timingStuck() {
        return this.timingStuck;
    }

    public Vec3d savedVelocity() {
        return this.savedVelocity;
    }

    public ClientPlayerEntity boundPlayer() {
        return this.boundPlayer;
    }

    public double peakY() {
        return this.peakY;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!this.flushing) {
            if (!var1.isSend()) {
                if (this.stuck && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.resyncRequested = true;
                }
            } else if (this.stuck && this.priv_bfb() && mc.player.networkHandler != null) {
                Packet packet = var1.getPacket();
                if (packet instanceof PlayerMoveC2SPacket playermovec2spacket) {
                    if (this.rotationBypass.getValue() && playermovec2spacket instanceof LookAndOnGround) {
                        Vec3d vec3d = this.stuckPos;
                        if (vec3d == null) {
                            vec3d = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        }

                        var1.setPacket(
                            new Full(
                                vec3d.x,
                                vec3d.y,
                                vec3d.z,
                                playermovec2spacket.getYaw(mc.player.getYaw()),
                                playermovec2spacket.getPitch(mc.player.getPitch()),
                                false,
                                mc.player.horizontalCollision
                            )
                        );
                    } else {
                        var1.cancel();
                        if (this.mode.is("Default") && this.flushOnDisable.getValue() && !this.rotationBypass.getValue()) {
                            this.priv_pfa(packet);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_tfb();
    }

    private void priv_vfa() {
        if (mc.player != null) {
            this.savedVelocity = mc.player.getVelocity();
            this.stuckPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            this.peakY = this.stuckPos.y;
            this.stuck = true;
            if (mc.player.isSprinting()) {
                mc.player.setSprinting(false);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.player != this.boundPlayer || mc.world != this.boundWorld) {
                this.priv_tfb();
                this.boundPlayer = mc.player;
                this.boundWorld = mc.world;
                this.enabledAt = System.currentTimeMillis();
            }

            if (mc.player.age >= 2 && !(mc.currentScreen instanceof LevelLoadingScreen)) {
                if (this.resyncRequested) {
                    this.resyncRequested = false;
                    this.priv_gfa(false);
                    this.peakY = mc.player.isOnGround() ? Double.NaN : mc.player.getY();
                }

                if (this.mode.is("Elytra")) {
                    this.priv_ufa();
                } else if (this.autoDisable.getValue() > 0.0F && System.currentTimeMillis() - this.enabledAt >= this.autoDisable.getValue().longValue() * 1000L
                    )
                 {
                    this.setEnabled(false);
                } else if (this.priv_ffa()) {
                    if (!this.stuck) {
                        this.priv_vfa();
                    }

                    this.priv_ofa();
                } else {
                    if (this.stuck) {
                        this.priv_gfa(true);
                    }

                    if (this.priv_wfa()) {
                        this.priv_nfa();
                    }
                }
            }
        } else {
            this.priv_tfb();
        }
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (this.stuck && this.priv_bfb()) {
            var1.setMovement(Vec3d.ZERO);
        }
    }

    @Override
    public void onDisable() {
        boolean flag = this.priv_bfb();
        Vec3d vec3d = flag && this.mode.is("Default") && this.stuck && priv_yfa(this.savedVelocity) ? this.savedVelocity : null;
        boolean flag1 = flag && this.mode.is("Elytra") && this.swappedToChestplate && this.autoSwap.getValue() && this.priv_aafa();
        boolean flag2 = flag && this.flushOnDisable.getValue();
        this.stuck = false;
        this.stuckPos = null;
        this.savedVelocity = null;
        if (flag1) {
            this.priv_bbfa();
        }

        if (flag2) {
            this.priv_nfa();
        } else {
            this.priv_lfa();
        }

        if (vec3d != null && this.priv_bfb()) {
            mc.player.setVelocity(vec3d);
        }

        this.priv_tfb();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_tfb();
        this.enabledAt = System.currentTimeMillis();
        if (mc.player != null && mc.world != null) {
            this.boundPlayer = mc.player;
            this.boundWorld = mc.world;
            if (this.mode.is("Default") && this.catchMoment.getValue()) {
                this.peakY = mc.player.isOnGround() ? Double.NaN : mc.player.getY();
            }
        }
    }
}
