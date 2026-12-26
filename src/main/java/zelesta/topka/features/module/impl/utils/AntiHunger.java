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
    public void onPacket(PacketEvent var1) {
        if (mc.player != null && mc.world != null && var1.isSend() && !mc.player.isGliding() && !mc.player.hasVehicle()) {
            if (var1.getPacket() instanceof PlayerMoveC2SPacket playermovec2spacket && this.ground.getValue()) {
                if (playermovec2spacket.isOnGround()) {
                    return;
                }

                if (mc.player.fallDistance > 3.0) {
                    return;
                }

                Object object;
                if (playermovec2spacket.changesPosition() && playermovec2spacket.changesLook()) {
                    object = new Full(
                        playermovec2spacket.getX(0.0),
                        playermovec2spacket.getY(0.0),
                        playermovec2spacket.getZ(0.0),
                        playermovec2spacket.getYaw(0.0F),
                        playermovec2spacket.getPitch(0.0F),
                        true,
                        playermovec2spacket.horizontalCollision()
                    );
                } else if (playermovec2spacket.changesPosition()) {
                    object = new PositionAndOnGround(
                        playermovec2spacket.getX(0.0),
                        playermovec2spacket.getY(0.0),
                        playermovec2spacket.getZ(0.0),
                        true,
                        playermovec2spacket.horizontalCollision()
                    );
                } else if (playermovec2spacket.changesLook()) {
                    object = new LookAndOnGround(
                        playermovec2spacket.getYaw(0.0F), playermovec2spacket.getPitch(0.0F), true, playermovec2spacket.horizontalCollision()
                    );
                } else {
                    object = new OnGroundOnly(true, playermovec2spacket.horizontalCollision());
                }

                var1.setPacket((Packet<?>)object);
                return;
            }

            if (var1.getPacket() instanceof ClientCommandC2SPacket clientcommandc2spacket
                && this.sprint.getValue()
                && (clientcommandc2spacket.getMode() == Mode.START_SPRINTING || clientcommandc2spacket.getMode() == Mode.STOP_SPRINTING)) {
                var1.cancel();
            }
        }
    }
}
