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
    private static final double DOUBLE_VALUE = 14.0;
    private static final double DOUBLE_VALUE_2 = 20.0;
    private static final float FLOAT_VALUE = 0.2F;
    private static final float FLOAT_VALUE_2 = 5.0F;
    private static final float FLOAT_VALUE_3 = 1.15F;
    public final NumberSetting speedXZ = new NumberSetting(this, "XZ speed", 1.0F, 0.1F, 5.0F, 0.1F);
    public final NumberSetting speedY = new NumberSetting(this, "Y speed", 1.0F, 0.1F, 5.0F, 0.1F);
    public final BooleanSetting freezePackets = new BooleanSetting(this, "Freeze packets in flight", true);
    public final BooleanSetting scrollSpeed = new BooleanSetting(this, "Scroll wheel speed", true);
    public final BooleanSetting interact = new BooleanSetting(this, "Interact from camera", true);
    public final BooleanSetting disableOnDamage = new BooleanSetting(this, "Disable on damage", false);
    public final BooleanSetting disableOnDeath = new BooleanSetting(this, "Disable on death", true);
    public final BooleanSetting reloadChunks = new BooleanSetting(this, "Reload chunks", false);
    private Vec3d vec3d;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private Perspective perspective;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long longValue;
    private int intValue;
    private boolean flag;
    private boolean flag2;

    public static FreeCam get() {
        return Modules.get(FreeCam.class);
    }

    public static boolean isActive() {
        FreeCam freecam = get();
        return freecam != null && freecam.isEnabled() && freecam.vec3d != null;
    }

    @Subscribe(
        priority = -500
    )
    public void onMoveInput(MoveInputEvent var1) {
        var1.setForward(0.0F);
        var1.setStrafe(0.0F);
        var1.setInput(PlayerInput.DEFAULT);
    }

    public boolean onMouseScroll(double var1) {
        if (isActive() && this.scrollSpeed.getValue() && mc.currentScreen == null && var1 != 0.0) {
            this.floatValue3 = MathHelper.clamp(this.floatValue3 * (var1 > 0.0 ? 1.15F : 0.86956525F), 0.2F, 5.0F);
            return true;
        } else {
            return false;
        }
    }

    public HitResult cameraTarget() {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            Vec3d vec3dx = Vec3d.fromPolar(this.floatValue2, this.floatValue);
            Vec3d vec3d1 = this.vec3d.add(vec3dx.multiply(mc.player.getBlockInteractionRange()));
            if (this.interact.getValue()) {
                BlockHitResult blockhitresult = mc.world
                    .raycast(new RaycastContext(this.vec3d, vec3d1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                if (blockhitresult.getType() == Type.BLOCK && mc.player.canInteractWithBlockAt(blockhitresult.getBlockPos(), 1.0)) {
                    return blockhitresult;
                }
            }

            return BlockHitResult.createMissed(vec3d1, Direction.getFacing(vec3dx), BlockPos.ofFloored(vec3d1));
        } else {
            return null;
        }
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent var1) {
        if (this.vec3d != null) {
            var1.setPos(this.vec3d);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        Packet var10000 = var1.getPacket();
        Objects.requireNonNull(var10000);
        Object var2 = var10000;
        switch (var2) {
            case PlayerRespawnS2CPacket playerrespawns2cpacket:
                mc.execute(() -> {
                    if (this.isEnabled()) {
                        this.setEnabled(false);
                    }
                });
                break;
            case GameJoinS2CPacket gamejoins2cpacket:
                mc.execute(() -> {
                    if (this.isEnabled()) {
                        this.setEnabled(false);
                    }
                });
                break;
            case PlayerMoveC2SPacket playermovec2spacket:
                this.priv_tgq(var1);
                break;
            case PlayerInputC2SPacket playerinputc2spacket:
                this.priv_tgq(var1);
                break;
            case ClientCommandC2SPacket clientcommandc2spacket:
                this.priv_tgq(var1);
                break;
            default:
                break;
        }
    }

    private void priv_tgq(PacketEvent var1) {
        if (this.priv_cgq()) {
            var1.cancel();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && this.vec3d != null) {
            boolean flagx = mc.player.hurtTime > this.intValue;
            this.intValue = mc.player.hurtTime;
            if ((!this.disableOnDeath.getValue() || mc.player.isAlive()) && (!this.disableOnDamage.getValue() || !flagx)) {
                if (!mc.options.getPerspective().isFirstPerson()) {
                    mc.options.setPerspective(Perspective.FIRST_PERSON);
                }

                if (this.priv_cgq()) {
                    mc.player.setVelocity(Vec3d.ZERO);
                }
            } else {
                this.setEnabled(false);
            }
        }
    }

    private static double priv_hgq(boolean var0, boolean var1) {
        return (var0 ? 1.0 : 0.0) - (var1 ? 1.0 : 0.0);
    }

    private void priv_jgq() {
        long i = System.nanoTime();
        double d0 = Math.min((double)(i - this.longValue) / 1.0E9, 0.1);
        this.longValue = i;
        Vec3d vec3dx = Vec3d.ZERO;
        if (mc.currentScreen == null) {
            double d1 = priv_hgq(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
            double d2 = priv_hgq(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
            double d3 = priv_hgq(mc.options.jumpKey.isPressed(), mc.options.sneakKey.isPressed());
            double d4 = Math.toRadians((double)this.floatValue);
            double d5 = Math.max(1.0, Math.sqrt(d1 * d1 + d2 * d2));
            double d6 = (double)(this.speedXZ.getValue() * this.floatValue3) / d5;
            vec3dx = new Vec3d(
                (d2 * Math.cos(d4) - d1 * Math.sin(d4)) * d6,
                d3 * (double)this.speedY.getValue().floatValue() * (double)this.floatValue3,
                (d1 * Math.cos(d4) + d2 * Math.sin(d4)) * d6
            );
        }

        this.vec3d2 = this.vec3d2.lerp(vec3dx, 1.0 - Math.exp(-d0 * 14.0));
        this.vec3d = this.vec3d.add(this.vec3d2.multiply(d0 * 20.0));
    }

    @Subscribe(
        priority = 500
    )
    public void onLook(LookEvent var1) {
        this.floatValue = this.floatValue + (float)(var1.getYaw() * 0.15);
        this.floatValue2 = MathHelper.clamp(this.floatValue2 + (float)(var1.getPitch() * 0.15), -90.0F, 90.0F);
        var1.cancel();
    }

    private boolean priv_cgq() {
        return this.vec3d != null && this.flag && this.freezePackets.getValue() && mc.player != null && mc.player.isAlive();
    }

    @Subscribe(
        priority = -500
    )
    public void onRotation(RotationEvent var1) {
        if (this.vec3d != null) {
            this.priv_jgq();
            var1.setYaw(this.floatValue);
            var1.setPitch(this.floatValue2);
        }
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (this.priv_cgq()) {
            var1.setMovement(Vec3d.ZERO);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.vec3d != null) {
            this.vec3d = null;
            mc.options.setPerspective(this.perspective);
            mc.chunkCullingEnabled = this.flag2;
            mc.worldRenderer.scheduleTerrainUpdate();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null && mc.world != null) {
            this.vec3d = mc.player.getEyePos();
            this.vec3d2 = Vec3d.ZERO;
            this.floatValue = mc.player.getYaw();
            this.floatValue2 = mc.player.getPitch();
            this.floatValue3 = 1.0F;
            this.longValue = System.nanoTime();
            this.intValue = mc.player.hurtTime;
            this.flag = !mc.player.isOnGround();
            this.perspective = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.FIRST_PERSON);
            this.flag2 = mc.chunkCullingEnabled;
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
