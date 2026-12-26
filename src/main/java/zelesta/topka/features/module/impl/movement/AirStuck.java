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
    private static final double DOUBLE_VALUE_59 = 6.0;
    private static final double DOUBLE_VALUE_60 = 0.25;
    private static final int INT_VALUE_47 = 120;
    private static final long LONG_VALUE_21 = 600L;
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
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.stuck && !this.mode.is("Elytra") && this.isSameSession()) {
            moveInputEvent.setForward(0.0F);
            moveInputEvent.setStrafe(0.0F);
            boolean flag = moveInputEvent.getInput() != null && moveInputEvent.getInput().sneak();
            moveInputEvent.setInput(new PlayerInput(false, false, false, false, false, flag, false));
        }
    }

    private void freezePlayer() {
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

    private static boolean isFinite(Vec3d savedVelocity) {
        return savedVelocity != null && Double.isFinite(savedVelocity.x) && Double.isFinite(savedVelocity.y) && Double.isFinite(savedVelocity.z);
    }

    private boolean canClickInventory() {
        return mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.currentScreenHandler == mc.player.playerScreenHandler;
    }

    private void flushHeldPackets() {
        if (!this.flushing) {
            List<Packet<?>> drainHeldPackets = this.drainHeldPackets();
            if (!drainHeldPackets.isEmpty() && this.isSameSession() && mc.player.networkHandler != null) {
                ClientConnection connection = mc.player.networkHandler.getConnection();
                if (connection != null && connection.isOpen()) {
                    this.flushing = true;

                    try {
                        for (Packet<?> drainHeldPacket : drainHeldPackets) {
                            if (!this.isSameSession() || mc.player.networkHandler == null || !connection.isOpen()) {
                                break;
                            }

                            connection.send(drainHeldPacket, null);
                        }
                    } finally {
                        this.flushing = false;
                    }
                }
            }
        }
    }

    private void tickElytraSwap() {
        if (this.autoSwap.getValue()
            && ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA)
            && !this.swappedToChestplate
            && this.canClickInventory()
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
            double yaw = Math.toRadians((double)mc.player.getYaw());
            double d1 = -Math.sin(yaw) * (double)this.speed.getValue().floatValue() * 0.1;
            double d2 = Math.cos(yaw) * (double)this.speed.getValue().floatValue() * 0.1;
            mc.player.setVelocity(d1, 0.0, d2);
            mc.player.fallDistance = 0.0;
        } else {
            if (!this.stuck) {
                this.freeze();
            }

            this.freezePlayer();
        }
    }

    private boolean shouldRelease() {
        if (this.mode.is("Elytra") || mc.player == null || mc.world == null) {
            return false;
        } else if (mc.player.isOnGround()) {
            this.peakY = Double.NaN;
            return false;
        } else {
            if (this.timingStuck.getValue()) {
                LivingEntity target = AttackAura.target;
                if (target == null || !target.isAlive()) {
                    return false;
                }

                if ((double)mc.player.distanceTo(target) > 6.0) {
                    return false;
                }

                if (target.getY() + (double)target.getHeight() * 0.5 >= mc.player.getY() - 0.25) {
                    return false;
                }
            }

            if (this.catchMoment.getValue() && !this.stuck) {
                double y = mc.player.getY();
                if (Double.isNaN(this.peakY) || y > this.peakY) {
                    this.peakY = y;
                    return false;
                }

                if (y >= this.peakY) {
                    return false;
                }
            }

            return true;
        }
    }

    private void unfreeze(boolean var1) {
        if (var1 && this.savedVelocity != null && this.isSameSession()) {
            mc.player.setVelocity(this.savedVelocity);
        }

        this.stuck = false;
        this.stuckPos = null;
        this.savedVelocity = null;
    }

    private boolean isSameSession() {
        return mc.player != null && mc.world != null && mc.player == this.boundPlayer && mc.world == this.boundWorld;
    }

    private void equipElytra() {
        if (!ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA) && !ArmorSwapUtil.equipChest(Items.ELYTRA)) {
            int elytraSlot = this.findElytraSlot();
            if (elytraSlot != -1) {
                int syncId = mc.player.playerScreenHandler.syncId;
                mc.interactionManager.clickSlot(syncId, elytraSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, 6, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, elytraSlot, 0, SlotActionType.PICKUP, mc.player);
            }
        }
    }

    private boolean hasHeldPackets() {
        synchronized (this.packetLock) {
            return !this.heldPackets.isEmpty();
        }
    }

    private void holdPacket(Packet<?> packet) {
        synchronized (this.packetLock) {
            while (this.heldPackets.size() >= 120) {
                this.heldPackets.pollFirst();
            }

            this.heldPackets.addLast(packet);
        }
    }

    private void resetState() {
        this.clearHeldPackets();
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

    private int findElytraSlot() {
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

    private List<Packet<?>> drainHeldPackets() {
        synchronized (this.packetLock) {
            if (this.heldPackets.isEmpty()) {
                return List.of();
            } else {
                ArrayList list = new ArrayList<>(this.heldPackets);
                this.heldPackets.clear();
                return list;
            }
        }
    }

    private void clearHeldPackets() {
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
    public void onPacket(PacketEvent packetEvent) {
        if (!this.flushing) {
            if (!packetEvent.isSend()) {
                if (this.stuck && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.resyncRequested = true;
                }
            } else if (this.stuck && this.isSameSession() && mc.player.networkHandler != null) {
                Packet packet = packetEvent.getPacket();
                if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
                    if (this.rotationBypass.getValue() && playerMoveC2SPacket instanceof LookAndOnGround) {
                        Vec3d stuckPos = this.stuckPos;
                        if (stuckPos == null) {
                            stuckPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        }

                        packetEvent.setPacket(
                            new Full(
                                stuckPos.x,
                                stuckPos.y,
                                stuckPos.z,
                                playerMoveC2SPacket.getYaw(mc.player.getYaw()),
                                playerMoveC2SPacket.getPitch(mc.player.getPitch()),
                                false,
                                mc.player.horizontalCollision
                            )
                        );
                    } else {
                        packetEvent.cancel();
                        if (this.mode.is("Default") && this.flushOnDisable.getValue() && !this.rotationBypass.getValue()) {
                            this.holdPacket(packet);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    private void freeze() {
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
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.player != this.boundPlayer || mc.world != this.boundWorld) {
                this.resetState();
                this.boundPlayer = mc.player;
                this.boundWorld = mc.world;
                this.enabledAt = System.currentTimeMillis();
            }

            if (mc.player.age >= 2 && !(mc.currentScreen instanceof LevelLoadingScreen)) {
                if (this.resyncRequested) {
                    this.resyncRequested = false;
                    this.unfreeze(false);
                    this.peakY = mc.player.isOnGround() ? Double.NaN : mc.player.getY();
                }

                if (this.mode.is("Elytra")) {
                    this.tickElytraSwap();
                } else if (this.autoDisable.getValue() > 0.0F && System.currentTimeMillis() - this.enabledAt >= this.autoDisable.getValue().longValue() * 1000L
                    )
                 {
                    this.setEnabled(false);
                } else if (this.shouldRelease()) {
                    if (!this.stuck) {
                        this.freeze();
                    }

                    this.freezePlayer();
                } else {
                    if (this.stuck) {
                        this.unfreeze(true);
                    }

                    if (this.hasHeldPackets()) {
                        this.flushHeldPackets();
                    }
                }
            }
        } else {
            this.resetState();
        }
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (this.stuck && this.isSameSession()) {
            moveEvent.setMovement(Vec3d.ZERO);
        }
    }

    @Override
    public void onDisable() {
        boolean isSameSession = this.isSameSession();
        Vec3d savedVelocity = isSameSession && this.mode.is("Default") && this.stuck && isFinite(this.savedVelocity) ? this.savedVelocity : null;
        boolean flag1 = isSameSession && this.mode.is("Elytra") && this.swappedToChestplate && this.autoSwap.getValue() && this.canClickInventory();
        boolean flag2 = isSameSession && this.flushOnDisable.getValue();
        this.stuck = false;
        this.stuckPos = null;
        this.savedVelocity = null;
        if (flag1) {
            this.equipElytra();
        }

        if (flag2) {
            this.flushHeldPackets();
        } else {
            this.clearHeldPackets();
        }

        if (savedVelocity != null && this.isSameSession()) {
            mc.player.setVelocity(savedVelocity);
        }

        this.resetState();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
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
