package zelesta.topka.features.module.impl.player;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.LookEvent;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "FreeCam",
    desc = "Detached flying camera",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class FreeCam extends Module {
    private static final double DOUBLE_VALUE_101 = 14.0;
    private static final double DOUBLE_VALUE_102 = 20.0;
    private static final float FLOAT_VALUE_37 = 0.2F;
    private static final float FLOAT_VALUE_38 = 5.0F;
    private static final float FLOAT_VALUE_39 = 1.15F;
    public final NumberSetting speedXZ = new NumberSetting(this, "XZ speed", 1.0F, 0.1F, 5.0F, 0.1F);
    public final NumberSetting speedY = new NumberSetting(this, "Y speed", 1.0F, 0.1F, 5.0F, 0.1F);
    public final BooleanSetting freezePackets = new BooleanSetting(this, "Freeze packets in flight", true);
    public final BooleanSetting scrollSpeed = new BooleanSetting(this, "Scroll wheel speed", true);
    public final BooleanSetting interact = new BooleanSetting(this, "Interact from camera", true);
    public final BooleanSetting disableOnDamage = new BooleanSetting(this, "Disable on damage", false);
    public final BooleanSetting disableOnDeath = new BooleanSetting(this, "Disable on death", true);
    public final BooleanSetting reloadChunks = new BooleanSetting(this, "Reload chunks", false);
    private Vec3d pos2;
    private Vec3d zero9 = Vec3d.ZERO;
    private Perspective perspective;
    private float yaw10;
    private float pitch7;
    private float floatValue11;
    private long lastTime22;
    private int hurtTime;
    private boolean flag121;
    private boolean chunkCullingEnabled;

    public static FreeCam get() {
        return Modules.get(FreeCam.class);
    }

    public static boolean isActive() {
        FreeCam freeCam = get();
        return freeCam != null && freeCam.isEnabled() && freeCam.pos2 != null;
    }

    @Subscribe(
        priority = -500
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        moveInputEvent.setForward(0.0F);
        moveInputEvent.setStrafe(0.0F);
        moveInputEvent.setInput(PlayerInput.DEFAULT);
    }

    public boolean onMouseScroll(double var1) {
        if (isActive() && this.scrollSpeed.getValue() && mc.currentScreen == null && var1 != 0.0) {
            this.floatValue11 = MathHelper.clamp(this.floatValue11 * (var1 > 0.0 ? 1.15F : 0.86956525F), 0.2F, 5.0F);
            return true;
        } else {
            return false;
        }
    }

    public HitResult cameraTarget() {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            Vec3d vec = Vec3d.fromPolar(this.pitch7, this.yaw10);
            Vec3d vec2 = this.pos2.add(vec.multiply(mc.player.getBlockInteractionRange()));
            if (this.interact.getValue()) {
                BlockHitResult hit = mc.world
                    .raycast(new RaycastContext(this.pos2, vec2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                if (hit.getType() == Type.BLOCK && mc.player.canInteractWithBlockAt(hit.getBlockPos(), 1.0)) {
                    return hit;
                }
            }

            return BlockHitResult.createMissed(vec2, Direction.getFacing(vec), BlockPos.ofFloored(vec2));
        } else {
            return null;
        }
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent cameraPositionEvent) {
        if (this.pos2 != null) {
            cameraPositionEvent.setPos(this.pos2);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        Packet packet = packetEvent.getPacket();
        Objects.requireNonNull(packet);
        Object packet2 = packet;
        switch (packet2) {
            case PlayerRespawnS2CPacket playerRespawnS2CPacket:
                mc.execute(() -> {
                    if (this.isEnabled()) {
                        this.setEnabled(false);
                    }
                });
                break;
            case GameJoinS2CPacket gameJoinS2CPacket:
                mc.execute(() -> {
                    if (this.isEnabled()) {
                        this.setEnabled(false);
                    }
                });
                break;
            case PlayerMoveC2SPacket playerMoveC2SPacket:
                this.cancelIfFrozen(packetEvent);
                break;
            case PlayerInputC2SPacket playerInputC2SPacket:
                this.cancelIfFrozen(packetEvent);
                break;
            case ClientCommandC2SPacket clientCommandC2SPacket:
                this.cancelIfFrozen(packetEvent);
                break;
            default:
                break;
        }
    }

    private void cancelIfFrozen(PacketEvent packetEvent) {
        if (this.shouldFreezePackets()) {
            packetEvent.cancel();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && this.pos2 != null) {
            boolean flagx = mc.player.hurtTime > this.hurtTime;
            this.hurtTime = mc.player.hurtTime;
            if ((!this.disableOnDeath.getValue() || mc.player.isAlive()) && (!this.disableOnDamage.getValue() || !flagx)) {
                if (!mc.options.getPerspective().isFirstPerson()) {
                    mc.options.setPerspective(Perspective.FIRST_PERSON);
                }

                if (this.shouldFreezePackets()) {
                    mc.player.setVelocity(Vec3d.ZERO);
                }
            } else {
                this.setEnabled(false);
            }
        }
    }

    private static double axisInput(boolean isPressed, boolean isPressed2) {
        return (isPressed ? 1.0 : 0.0) - (isPressed2 ? 1.0 : 0.0);
    }

    private void moveCamera() {
        long now = System.nanoTime();
        double d0 = Math.min((double)(now - this.lastTime22) / 1.0E9, 0.1);
        this.lastTime22 = now;
        Vec3d zero = Vec3d.ZERO;
        if (mc.currentScreen == null) {
            double d1 = axisInput(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
            double d2 = axisInput(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
            double d3 = axisInput(mc.options.jumpKey.isPressed(), mc.options.sneakKey.isPressed());
            double yaw = Math.toRadians((double)this.yaw10);
            double length = Math.max(1.0, Math.sqrt(d1 * d1 + d2 * d2));
            double d6 = (double)(this.speedXZ.getValue() * this.floatValue11) / length;
            zero = new Vec3d(
                (d2 * Math.cos(yaw) - d1 * Math.sin(yaw)) * d6,
                d3 * (double)this.speedY.getValue().floatValue() * (double)this.floatValue11,
                (d1 * Math.cos(yaw) + d2 * Math.sin(yaw)) * d6
            );
        }

        this.zero9 = this.zero9.lerp(zero, 1.0 - Math.exp(-d0 * 14.0));
        this.pos2 = this.pos2.add(this.zero9.multiply(d0 * 20.0));
    }

    @Subscribe(
        priority = 500
    )
    public void onLook(LookEvent lookEvent) {
        this.yaw10 = this.yaw10 + (float)(lookEvent.getYaw() * 0.15);
        this.pitch7 = MathHelper.clamp(this.pitch7 + (float)(lookEvent.getPitch() * 0.15), -90.0F, 90.0F);
        lookEvent.cancel();
    }

    private boolean shouldFreezePackets() {
        return this.pos2 != null && this.flag121 && this.freezePackets.getValue() && mc.player != null && mc.player.isAlive();
    }

    @Subscribe(
        priority = -500
    )
    public void onRotation(RotationEvent rotationEvent) {
        if (this.pos2 != null) {
            this.moveCamera();
            rotationEvent.setYaw(this.yaw10);
            rotationEvent.setPitch(this.pitch7);
        }
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (this.shouldFreezePackets()) {
            moveEvent.setMovement(Vec3d.ZERO);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.pos2 != null) {
            this.pos2 = null;
            mc.options.setPerspective(this.perspective);
            mc.chunkCullingEnabled = this.chunkCullingEnabled;
            mc.worldRenderer.scheduleTerrainUpdate();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null && mc.world != null) {
            this.pos2 = mc.player.getEyePos();
            this.zero9 = Vec3d.ZERO;
            this.yaw10 = mc.player.getYaw();
            this.pitch7 = mc.player.getPitch();
            this.floatValue11 = 1.0F;
            this.lastTime22 = System.nanoTime();
            this.hurtTime = mc.player.hurtTime;
            this.flag121 = !mc.player.isOnGround();
            this.perspective = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.FIRST_PERSON);
            this.chunkCullingEnabled = mc.chunkCullingEnabled;
            mc.chunkCullingEnabled = false;
            if (this.reloadChunks.getValue()) {
                mc.worldRenderer.reload();
            } else {
                mc.worldRenderer.scheduleTerrainUpdate();
            }
        } else {
            this.setEnabled(false);
        }
    }
}
