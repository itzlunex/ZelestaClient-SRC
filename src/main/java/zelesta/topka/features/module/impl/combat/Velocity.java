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
    private Vec3d vec3d = Vec3d.ZERO;
    private int intValue;
    private boolean flag;

    public static Velocity get() {
        return Modules.get(Velocity.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if ((this.mode.is("Legit") || this.mode.is("Grim")) && mc.player != null && mc.currentScreen == null) {
            if (mc.player.hurtTime > 0 && !(this.vec3d.lengthSquared() <= 0.0)) {
                float f = 0.0F;
                float f1 = 0.0F;
                double d0 = this.priv_sed();
                if (d0 > -45.0 && d0 < 45.0) {
                    f = 1.0F;
                } else if (d0 >= 45.0 && d0 <= 135.0) {
                    f1 = -1.0F;
                } else if (d0 <= -45.0 && d0 >= -135.0) {
                    f1 = 1.0F;
                } else {
                    f = -1.0F;
                }

                var1.setForward(f);
                var1.setStrafe(f1);
                if ((this.mode.is("Grim") || this.legitJump.getValue()) && mc.player.isOnGround()) {
                    this.priv_zed(var1);
                }
            } else if (mc.player.hurtTime <= 0) {
                this.vec3d = Vec3d.ZERO;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null && !var1.isSend()) {
            Packet packet = var1.getPacket();
            if (packet instanceof BundleS2CPacket bundles2cpacket) {
                this.priv_ked(var1, bundles2cpacket);
            } else {
                if (packet instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()) {
                    this.priv_ded(var1, entityvelocityupdates2cpacket, null);
                    return;
                }

                ExplosionS2CPacket explosions2cpacket = packet instanceof ExplosionS2CPacket ? (ExplosionS2CPacket)packet : null;
                if (explosions2cpacket != null
                    && explosions2cpacket.playerKnockback().isPresent()
                    && this.priv_qed(explosions2cpacket) ? this.windCharges.getValue() : this.explosions.getValue()) {
                    this.priv_ded(var1, null, explosions2cpacket);
                }
            }
        }
    }

    private void priv_ked(PacketEvent var1, BundleS2CPacket var2) {
        ArrayList arraylist = new ArrayList();
        boolean flagx = false;

        for (Packet packet : var2.getPackets()) {
            label48: {
                if (packet instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()) {
                    PacketEvent packetevent1 = new PacketEvent(packet, PacketEvent.Mode_hf.RECEIVE);
                    this.priv_ded(packetevent1, entityvelocityupdates2cpacket, null);
                    if (packetevent1.isCancelled()) {
                        flagx = true;
                        continue;
                    }

                    if (packetevent1.getPacket() != packet) {
                        arraylist.add(packetevent1.getPacket());
                        flagx = true;
                        continue;
                    }
                    break label48;
                }

                if (packet instanceof ExplosionS2CPacket explosions2cpacket
                    && explosions2cpacket.playerKnockback().isPresent()
                    && (this.priv_qed(explosions2cpacket) ? this.windCharges.getValue() : this.explosions.getValue())) {
                    PacketEvent packetevent = new PacketEvent(packet, PacketEvent.Mode_hf.RECEIVE);
                    this.priv_ded(packetevent, null, explosions2cpacket);
                    if (packetevent.isCancelled()) {
                        flagx = true;
                        continue;
                    }

                    if (packetevent.getPacket() != packet) {
                        arraylist.add(packetevent.getPacket());
                        flagx = true;
                        continue;
                    }
                }
            }

            arraylist.add(packet);
        }

        if (flagx) {
            if (arraylist.isEmpty()) {
                var1.cancel();
            } else {
                var1.setPacket(new BundleS2CPacket(arraylist));
            }
        }
    }

    private void priv_ded(PacketEvent var1, EntityVelocityUpdateS2CPacket var2, ExplosionS2CPacket var3) {
        String s = this.mode.getValue();
        switch (s) {
            case "Grim":
                if (var2 != null) {
                    this.vec3d = var2.getVelocity();
                } else if (var3 != null && var3.playerKnockback().isPresent()) {
                    this.vec3d = (Vec3d)var3.playerKnockback().get();
                }
                break;
            case "Scale":
                this.priv_red(var1, var2, var3);
                break;
            case "Packet":
                var1.cancel();
                break;
            case "Legit":
                if (var2 != null) {
                    this.vec3d = var2.getVelocity();
                }
                break;
            case "Intave":
                this.vec3d = var2 != null ? var2.getVelocity() : Vec3d.ZERO;
        }
    }

    private void priv_xed() {
        if (this.flag) {
            this.flag = false;
            KeyUtil.restore(mc.options.jumpKey);
        }
    }

    private void priv_red(PacketEvent var1, EntityVelocityUpdateS2CPacket var2, ExplosionS2CPacket var3) {
        if (var2 != null) {
            Vec3d vec3dx = var2.getVelocity();
            var1.setPacket(
                new EntityVelocityUpdateS2CPacket(
                    var2.getEntityId(),
                    new Vec3d(
                        vec3dx.x * (double)this.horizontal.getValue().floatValue() / 100.0,
                        vec3dx.y * (double)this.vertical.getValue().floatValue() / 100.0,
                        vec3dx.z * (double)this.horizontal.getValue().floatValue() / 100.0
                    )
                )
            );
        } else if (var3 != null) {
            Vec3d vec3d1 = (Vec3d)var3.playerKnockback().get();
            var1.setPacket(
                new ExplosionS2CPacket(
                    var3.center(),
                    var3.radius(),
                    var3.blockCount(),
                    Optional.of(
                        new Vec3d(
                            vec3d1.x * (double)this.horizontal.getValue().floatValue() / 100.0,
                            vec3d1.y * (double)this.vertical.getValue().floatValue() / 100.0,
                            vec3d1.z * (double)this.horizontal.getValue().floatValue() / 100.0
                        )
                    ),
                    var3.explosionParticle(),
                    var3.explosionSound(),
                    var3.blockParticles()
                )
            );
        }
    }

    private boolean priv_qed(ExplosionS2CPacket var1) {
        return ((SoundEvent)var1.explosionSound().value()).id().equals(((SoundEvent)SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST.value()).id());
    }

    private double priv_sed() {
        double d0 = (double)mc.player.getYaw();
        double d1 = Math.toDegrees(Math.atan2(-this.vec3d.z, -this.vec3d.x)) - 90.0;
        return MathHelper.wrapDegrees(d1 - d0);
    }

    private void priv_zed(MoveInputEvent var1) {
        PlayerInput playerinput = var1.getInput();
        var1.setInput(
            new PlayerInput(
                playerinput.forward(),
                playerinput.backward(),
                playerinput.left(),
                playerinput.right(),
                true,
                playerinput.sneak(),
                playerinput.sprint()
            )
        );
    }

    private void priv_eed() {
        ClientPlayerEntity clientplayerentity = mc.player;
        if (clientplayerentity.hurtTime == 9) {
            this.intValue++;
        }

        if ((float)this.intValue > this.slowCount.getValue() + this.skipCount.getValue()) {
            this.intValue = 0;
        }

        if (this.priv_ied()) {
            if (this.slowMotion.getValue()) {
                double d0 = (double)(1.0F - this.slowdownPower.getValue());
                clientplayerentity.setVelocity(
                    clientplayerentity.getVelocity().x * d0,
                    clientplayerentity.getVelocity().y,
                    clientplayerentity.getVelocity().z * d0
                );
            }

            if (clientplayerentity.getVelocity().y > 0.0 && clientplayerentity.getVelocity().y < 0.1F
                || clientplayerentity.fallDistance > 0.3F && clientplayerentity.fallDistance < 0.4F) {
                clientplayerentity.setVelocity(
                    clientplayerentity.getVelocity().x * 0.83F,
                    clientplayerentity.getVelocity().y,
                    clientplayerentity.getVelocity().z * 0.83F
                );
            }

            if (clientplayerentity.isOnGround()) {
                mc.options.jumpKey.setPressed(true);
                this.flag = true;
            }
        }
    }

    private boolean priv_ied() {
        ClientPlayerEntity clientplayerentity = mc.player;
        return clientplayerentity.hurtTime > 0
            && !clientplayerentity.isTouchingWater()
            && !clientplayerentity.isInLava()
            && !clientplayerentity.isGliding()
            && (float)this.intValue <= this.slowCount.getValue();
    }

    public boolean isPacketMode() {
        return this.isEnabled() && (this.mode.is("Packet") || this.mode.is("Scale") && this.horizontal.getValue() <= 0.0F && this.vertical.getValue() <= 0.0F);
    }

    @Subscribe
    public void onIntaveInput(MoveInputEvent var1) {
        if (this.mode.is("Intave") && mc.player != null && this.priv_ied()) {
            ClientPlayerEntity clientplayerentity = mc.player;
            boolean flagx = mc.world
                .getBlockState(clientplayerentity.getBlockPos().down())
                .isSolidBlock(mc.world, clientplayerentity.getBlockPos().down());
            if (!clientplayerentity.isOnGround() || flagx) {
                var1.setForward(1.0F);
            }

            if (clientplayerentity.isOnGround() && clientplayerentity.hurtTime >= 9 && !mc.options.jumpKey.isPressed()) {
                this.priv_zed(var1);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null) {
            this.priv_xed();
        }

        if (mc.player != null && mc.player.isAlive()) {
            if (this.mode.is("Matrix") && mc.player.hurtTime > 0 && mc.player.isOnGround()) {
                ClientPlayerEntity clientplayerentity = mc.player;
                double d0 = Math.toRadians((double)clientplayerentity.getYaw());
                double d1 = clientplayerentity.getVelocity().horizontalLength();
                clientplayerentity.setVelocity(-Math.sin(d0) * d1, clientplayerentity.getVelocity().y, Math.cos(d0) * d1);
                clientplayerentity.setSprinting(clientplayerentity.age % 2 == 0);
            }

            if (this.mode.is("Intave")) {
                this.priv_eed();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.vec3d = Vec3d.ZERO;
        this.intValue = 0;
        this.priv_xed();
    }
}
