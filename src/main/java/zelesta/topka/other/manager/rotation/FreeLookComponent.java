package zelesta.topka.other.manager.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.player.FreeLook;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.LookEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.other.TimerSpeedImpl;

@Environment(EnvType.CLIENT)
public class FreeLookComponent extends Component {
    public static boolean active;
    public static boolean forced;
    public static float freeYaw;
    public static float freePitch;
    private static boolean active2;

    public static void lock(float freeYaw2, float freePitch2) {
        freeYaw = freeYaw2;
        freePitch = freePitch2;
        active = true;
        active2 = true;
    }

    public static void setActive(boolean active2) {
        if (!active2 && forced) {
            FreeLook freeLook = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(FreeLook.class) : null;
            if (freeLook != null && freeLook.isEnabled()) {
                return;
            }

            forced = false;
        }

        active = active2;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        ServerUtil.packet(packetEvent);
    }

    private void applyLookDelta(double yaw, double pitch) {
        freePitch = MathHelper.clamp((float)((double)freePitch + pitch * 0.15), -90.0F, 90.0F);
        freeYaw = (float)((double)freeYaw + yaw * 0.15);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        forced = false;
        active = false;
        active2 = false;
        freeYaw = 0.0F;
        freePitch = 0.0F;
        TimerSpeedImpl.resetSpeed();
        ServerUtil.reset();
    }

    @Subscribe
    public void onEvent(RotationEvent rotationEvent) {
        boolean active3 = active;
        if (active3 && !active2) {
            freeYaw = rotationEvent.getYaw();
            freePitch = rotationEvent.getPitch();
        }

        active2 = active3;
        if (active3) {
            rotationEvent.setYaw(freeYaw);
            rotationEvent.setPitch(freePitch);
        } else {
            freeYaw = rotationEvent.getYaw();
            freePitch = rotationEvent.getPitch();
        }
    }

    @Subscribe
    public void onEvent(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            ServerUtil.tick();
        }
    }

    @Subscribe
    public void onEvent(LookEvent lookEvent) {
        if (active) {
            this.applyLookDelta(lookEvent.getYaw(), lookEvent.getPitch());
            lookEvent.cancel();
        }
    }
}
