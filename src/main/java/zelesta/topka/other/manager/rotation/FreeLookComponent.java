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
    private static boolean flag;

    public static void lock(float var0, float var1) {
        freeYaw = var0;
        freePitch = var1;
        active = true;
        flag = true;
    }

    public static void setActive(boolean var0) {
        if (!var0 && forced) {
            FreeLook freelook = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(FreeLook.class) : null;
            if (freelook != null && freelook.isEnabled()) {
                return;
            }

            forced = false;
        }

        active = var0;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        ServerUtil.packet(var1);
    }

    private void priv_roi(double var1, double var3) {
        freePitch = MathHelper.clamp((float)((double)freePitch + var3 * 0.15), -90.0F, 90.0F);
        freeYaw = (float)((double)freeYaw + var1 * 0.15);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        forced = false;
        active = false;
        flag = false;
        freeYaw = 0.0F;
        freePitch = 0.0F;
        TimerSpeedImpl.resetSpeed();
        ServerUtil.reset();
    }

    @Subscribe
    public void onEvent(RotationEvent var1) {
        boolean flagx = active;
        if (flagx && !flag) {
            freeYaw = var1.getYaw();
            freePitch = var1.getPitch();
        }

        flag = flagx;
        if (flagx) {
            var1.setYaw(freeYaw);
            var1.setPitch(freePitch);
        } else {
            freeYaw = var1.getYaw();
            freePitch = var1.getPitch();
        }
    }

    @Subscribe
    public void onEvent(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            ServerUtil.tick();
        }
    }

    @Subscribe
    public void onEvent(LookEvent var1) {
        if (active) {
            this.priv_roi(var1.getYaw(), var1.getPitch());
            var1.cancel();
        }
    }
}
