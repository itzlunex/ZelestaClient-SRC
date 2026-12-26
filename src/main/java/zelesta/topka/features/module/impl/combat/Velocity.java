package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.player.KeyUtil;

@ModuleInfo(
    name = "Velocity",
    category = Category.COMBAT,
    desc = "Modifies incoming knockback"
)
@Environment(EnvType.CLIENT)
public class Velocity extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Packet", "Scale", "Legit", "Grim", "Intave", "Matrix")
        .alias("Jump Reset", "Legit")
        .alias("Grim Confirm", "Grim")
        .alias("NewGrim", "Grim")
        .alias("Grim Skip", "Grim");
    private final NumberSetting horizontal = new NumberSetting(this, "Horizontal", 0.0F, 0.0F, 100.0F, 1.0F).setVisible(() -> this.mode.is("Scale"));
    private final NumberSetting vertical = new NumberSetting(this, "Vertical", 100.0F, 0.0F, 100.0F, 1.0F).setVisible(() -> this.mode.is("Scale"));
    private final BooleanSetting explosions = new BooleanSetting(this, "Explosions", true);
    private final BooleanSetting windCharges = new BooleanSetting(this, "Wind charges", true);
    private final BooleanSetting legitJump = new BooleanSetting(this, "Legit jump", true).setVisible(() -> this.mode.is("Legit"));
    private final NumberSetting slowCount = new NumberSetting(this, "Slow count", 4.0F, 1.0F, 6.0F, 1.0F).setVisible(() -> this.mode.is("Intave"));
    private final NumberSetting skipCount = new NumberSetting(this, "Skip count", 4.0F, 2.0F, 10.0F, 1.0F).setVisible(() -> this.mode.is("Intave"));
    private final BooleanSetting slowMotion = new BooleanSetting(this, "Slow motion", true).setVisible(() -> this.mode.is("Intave"));
    private final NumberSetting slowdownPower = new NumberSetting(this, "Slowdown power", 0.03F, 0.01F, 0.1F, 0.001F)
        .setVisible(() -> this.mode.is("Intave") && this.slowMotion.getValue());
    private Vec3d zero6 = Vec3d.ZERO;
    private int intValue33;
    private boolean flag44;

    public static Velocity get() {
        return Modules.get(Velocity.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if ((this.mode.is("Legit") || this.mode.is("Grim")) && mc.player != null && mc.currentScreen == null) {
            if (mc.player.hurtTime > 0 && !(this.zero6.lengthSquared() <= 0.0)) {
                float forward = 0.0F;
                float strafe = 0.0F;
                double knockbackYawOffset = this.knockbackYawOffset();
                if (knockbackYawOffset > -45.0 && knockbackYawOffset < 45.0) {
                    forward = 1.0F;
                } else if (knockbackYawOffset >= 45.0 && knockbackYawOffset <= 135.0) {
                    strafe = -1.0F;
                } else if (knockbackYawOffset <= -45.0 && knockbackYawOffset >= -135.0) {
                    strafe = 1.0F;
                } else {
                    forward = -1.0F;
                }

                moveInputEvent.setForward(forward);
                moveInputEvent.setStrafe(strafe);
                if ((this.mode.is("Grim") || this.legitJump.getValue()) && mc.player.isOnGround()) {
                    this.pressForward(moveInputEvent);
                }
            } else if (mc.player.hurtTime <= 0) {
                this.zero6 = Vec3d.ZERO;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null && !packetEvent.isSend()) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof BundleS2CPacket bundleS2CPacket) {
                this.handleBundle(packetEvent, bundleS2CPacket);
            } else {
                if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
                    this.handleVelocity(packetEvent, entityVelocityUpdateS2CPacket, null);
                    return;
                }

                ExplosionS2CPacket packet2 = packet instanceof ExplosionS2CPacket ? (ExplosionS2CPacket)packet : null;
                if (packet2 != null
                    && packet2.playerKnockback().isPresent()
                    && this.isWindBurst(packet2) ? this.windCharges.getValue() : this.explosions.getValue()) {
                    this.handleVelocity(packetEvent, null, packet2);
                }
            }
        }
    }

    private void handleBundle(PacketEvent packetEvent, BundleS2CPacket bundleS2CPacket) {
        ArrayList list = new ArrayList();
        boolean flagx = false;

        for (Packet packet : bundleS2CPacket.getPackets()) {
            label48: {
                if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
                    PacketEvent packetEvent2 = new PacketEvent(packet, PacketEvent.Mode_hf.RECEIVE);
                    this.handleVelocity(packetEvent2, entityVelocityUpdateS2CPacket, null);
                    if (packetEvent2.isCancelled()) {
                        flagx = true;
                        continue;
                    }

                    if (packetEvent2.getPacket() != packet) {
                        list.add(packetEvent2.getPacket());
                        flagx = true;
                        continue;
                    }
                    break label48;
                }

                if (packet instanceof ExplosionS2CPacket packet2
                    && packet2.playerKnockback().isPresent()
                    && (this.isWindBurst(packet2) ? this.windCharges.getValue() : this.explosions.getValue())) {
                    PacketEvent packetEvent2 = new PacketEvent(packet, PacketEvent.Mode_hf.RECEIVE);
                    this.handleVelocity(packetEvent2, null, packet2);
                    if (packetEvent2.isCancelled()) {
                        flagx = true;
                        continue;
                    }

                    if (packetEvent2.getPacket() != packet) {
                        list.add(packetEvent2.getPacket());
                        flagx = true;
                        continue;
                    }
                }
            }

            list.add(packet);
        }

        if (flagx) {
            if (list.isEmpty()) {
                packetEvent.cancel();
            } else {
                packetEvent.setPacket(new BundleS2CPacket(list));
            }
        }
    }

    private void handleVelocity(PacketEvent packetEvent, EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket, ExplosionS2CPacket packet) {
        String mode = this.mode.getValue();
        switch (mode) {
            case "Grim":
                if (entityVelocityUpdateS2CPacket != null) {
                    this.zero6 = entityVelocityUpdateS2CPacket.getVelocity();
                } else if (packet != null && packet.playerKnockback().isPresent()) {
                    this.zero6 = (Vec3d)packet.playerKnockback().get();
                }
                break;
            case "Scale":
                this.scaleVelocity(packetEvent, entityVelocityUpdateS2CPacket, packet);
                break;
            case "Packet":
                packetEvent.cancel();
                break;
            case "Legit":
                if (entityVelocityUpdateS2CPacket != null) {
                    this.zero6 = entityVelocityUpdateS2CPacket.getVelocity();
                }
                break;
            case "Intave":
                this.zero6 = entityVelocityUpdateS2CPacket != null ? entityVelocityUpdateS2CPacket.getVelocity() : Vec3d.ZERO;
        }
    }

    private void releaseJump() {
        if (this.flag44) {
            this.flag44 = false;
            KeyUtil.restore(mc.options.jumpKey);
        }
    }

    private void scaleVelocity(PacketEvent packetEvent, EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket, ExplosionS2CPacket packet) {
        if (entityVelocityUpdateS2CPacket != null) {
            Vec3d velocity = entityVelocityUpdateS2CPacket.getVelocity();
            packetEvent.setPacket(
                new EntityVelocityUpdateS2CPacket(
                    entityVelocityUpdateS2CPacket.getEntityId(),
                    new Vec3d(
                        velocity.x * (double)this.horizontal.getValue().floatValue() / 100.0,
                        velocity.y * (double)this.vertical.getValue().floatValue() / 100.0,
                        velocity.z * (double)this.horizontal.getValue().floatValue() / 100.0
                    )
                )
            );
        } else if (packet != null) {
            Vec3d vec = (Vec3d)packet.playerKnockback().get();
            packetEvent.setPacket(
                new ExplosionS2CPacket(
                    packet.center(),
                    packet.radius(),
                    packet.blockCount(),
                    Optional.of(
                        new Vec3d(
                            vec.x * (double)this.horizontal.getValue().floatValue() / 100.0,
                            vec.y * (double)this.vertical.getValue().floatValue() / 100.0,
                            vec.z * (double)this.horizontal.getValue().floatValue() / 100.0
                        )
                    ),
                    packet.explosionParticle(),
                    packet.explosionSound(),
                    packet.blockParticles()
                )
            );
        }
    }

    private boolean isWindBurst(ExplosionS2CPacket packet) {
        return ((SoundEvent)packet.explosionSound().value()).id().equals(((SoundEvent)SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST.value()).id());
    }

    private double knockbackYawOffset() {
        double yaw = (double)mc.player.getYaw();
        double d1 = Math.toDegrees(Math.atan2(-this.zero6.z, -this.zero6.x)) - 90.0;
        return MathHelper.wrapDegrees(d1 - yaw);
    }

    private void pressForward(MoveInputEvent moveInputEvent) {
        PlayerInput input = moveInputEvent.getInput();
        moveInputEvent.setInput(
            new PlayerInput(
                input.forward(),
                input.backward(),
                input.left(),
                input.right(),
                true,
                input.sneak(),
                input.sprint()
            )
        );
    }

    private void tickJumpReset() {
        ClientPlayerEntity player = mc.player;
        if (player.hurtTime == 9) {
            this.intValue33++;
        }

        if ((float)this.intValue33 > this.slowCount.getValue() + this.skipCount.getValue()) {
            this.intValue33 = 0;
        }

        if (this.canReset()) {
            if (this.slowMotion.getValue()) {
                double inverseSlowdownPower = (double)(1.0F - this.slowdownPower.getValue());
                player.setVelocity(
                    player.getVelocity().x * inverseSlowdownPower,
                    player.getVelocity().y,
                    player.getVelocity().z * inverseSlowdownPower
                );
            }

            if (player.getVelocity().y > 0.0 && player.getVelocity().y < 0.1F
                || player.fallDistance > 0.3F && player.fallDistance < 0.4F) {
                player.setVelocity(
                    player.getVelocity().x * 0.83F,
                    player.getVelocity().y,
                    player.getVelocity().z * 0.83F
                );
            }

            if (player.isOnGround()) {
                mc.options.jumpKey.setPressed(true);
                this.flag44 = true;
            }
        }
    }

    private boolean canReset() {
        ClientPlayerEntity player = mc.player;
        return player.hurtTime > 0
            && !player.isTouchingWater()
            && !player.isInLava()
            && !player.isGliding()
            && (float)this.intValue33 <= this.slowCount.getValue();
    }

    public boolean isPacketMode() {
        return this.isEnabled() && (this.mode.is("Packet") || this.mode.is("Scale") && this.horizontal.getValue() <= 0.0F && this.vertical.getValue() <= 0.0F);
    }

    @Subscribe
    public void onIntaveInput(MoveInputEvent moveInputEvent) {
        if (this.mode.is("Intave") && mc.player != null && this.canReset()) {
            ClientPlayerEntity player = mc.player;
            boolean isSolidBlock = mc.world
                .getBlockState(player.getBlockPos().down())
                .isSolidBlock(mc.world, player.getBlockPos().down());
            if (!player.isOnGround() || isSolidBlock) {
                moveInputEvent.setForward(1.0F);
            }

            if (player.isOnGround() && player.hurtTime >= 9 && !mc.options.jumpKey.isPressed()) {
                this.pressForward(moveInputEvent);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null) {
            this.releaseJump();
        }

        if (mc.player != null && mc.player.isAlive()) {
            if (this.mode.is("Matrix") && mc.player.hurtTime > 0 && mc.player.isOnGround()) {
                ClientPlayerEntity player = mc.player;
                double yaw = Math.toRadians((double)player.getYaw());
                double d1 = player.getVelocity().horizontalLength();
                player.setVelocity(-Math.sin(yaw) * d1, player.getVelocity().y, Math.cos(yaw) * d1);
                player.setSprinting(player.age % 2 == 0);
            }

            if (this.mode.is("Intave")) {
                this.tickJumpReset();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.zero6 = Vec3d.ZERO;
        this.intValue33 = 0;
        this.releaseJump();
    }
}
