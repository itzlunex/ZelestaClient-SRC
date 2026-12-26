package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;

@ModuleInfo(
    name = "Anti Hunger",
    desc = "Reduces sprint hunger loss",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AntiHunger extends Module {
    public final BooleanSetting sprint = new BooleanSetting(this, "Sprint", true);
    public final BooleanSetting ground = new BooleanSetting(this, "Ground", true);

    public static AntiHunger get() {
        return Modules.get(AntiHunger.class);
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null && mc.world != null && packetEvent.isSend() && !mc.player.isGliding() && !mc.player.hasVehicle()) {
            if (packetEvent.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket && this.ground.getValue()) {
                if (playerMoveC2SPacket.isOnGround()) {
                    return;
                }

                if (mc.player.fallDistance > 3.0) {
                    return;
                }

                Object packet;
                if (playerMoveC2SPacket.changesPosition() && playerMoveC2SPacket.changesLook()) {
                    packet = new Full(
                        playerMoveC2SPacket.getX(0.0),
                        playerMoveC2SPacket.getY(0.0),
                        playerMoveC2SPacket.getZ(0.0),
                        playerMoveC2SPacket.getYaw(0.0F),
                        playerMoveC2SPacket.getPitch(0.0F),
                        true,
                        playerMoveC2SPacket.horizontalCollision()
                    );
                } else if (playerMoveC2SPacket.changesPosition()) {
                    packet = new PositionAndOnGround(
                        playerMoveC2SPacket.getX(0.0),
                        playerMoveC2SPacket.getY(0.0),
                        playerMoveC2SPacket.getZ(0.0),
                        true,
                        playerMoveC2SPacket.horizontalCollision()
                    );
                } else if (playerMoveC2SPacket.changesLook()) {
                    packet = new LookAndOnGround(
                        playerMoveC2SPacket.getYaw(0.0F), playerMoveC2SPacket.getPitch(0.0F), true, playerMoveC2SPacket.horizontalCollision()
                    );
                } else {
                    packet = new OnGroundOnly(true, playerMoveC2SPacket.horizontalCollision());
                }

                packetEvent.setPacket((Packet<?>)packet);
                return;
            }

            if (packetEvent.getPacket() instanceof ClientCommandC2SPacket clientCommandC2SPacket
                && this.sprint.getValue()
                && (clientCommandC2SPacket.getMode() == Mode.START_SPRINTING || clientCommandC2SPacket.getMode() == Mode.STOP_SPRINTING)) {
                packetEvent.cancel();
            }
        }
    }
}
