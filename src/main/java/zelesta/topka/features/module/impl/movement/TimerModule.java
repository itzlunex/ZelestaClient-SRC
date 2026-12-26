package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.other.TimerSpeedImpl;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Timer",
    category = Category.MOVEMENT,
    desc = "Manipulates game tick speed"
)
@Environment(EnvType.CLIENT)
public class TimerModule extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Normal", "Smart", "Matrix");
    private final NumberSetting speed = new NumberSetting(this, "Speed", 1.5F, 0.1F, 5.0F, 0.1F).setVisible(() -> !this.mode.is("Matrix"));
    private final BooleanSetting smart = new BooleanSetting(this, "Smart", true).setVisible(() -> this.mode.is("Smart"));
    private final ModeSetting onFlag = new ModeSetting(this, "On flag", "Reset", "Disable", "None").setVisible(() -> this.mode.is("Matrix"));
    private long longValue13 = 0L;
    private long lastTime18 = System.currentTimeMillis();
    private float floatValue9 = 0.0F;

    public static TimerModule get() {
        return Modules.get(TimerModule.class);
    }

    private void tickTimer() {
        if (MovementUtil.isMoving() && this.floatValue9 > 0.0F) {
            float clamped = MathHelper.clamp(0.1F * this.speed.getValue() - 0.1F, 0.0F, 1.0F);
            this.floatValue9 = MathHelper.clamp(this.floatValue9 - clamped, 0.0F, 1.0F);
            if (this.floatValue9 <= 0.0F) {
                TimerSpeedImpl.resetSpeed();
                this.setEnabled(false);
                return;
            }

            TimerSpeedImpl.setSpeed(Math.max(this.speed.getValue(), 1.0F));
        } else {
            TimerSpeedImpl.resetSpeed();
            if (!MovementUtil.isMoving()) {
                this.floatValue9 = MathHelper.clamp(this.floatValue9 + 0.025F, 0.0F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Normal")) {
                TimerSpeedImpl.setSpeed(this.speed.getValue());
            } else if (this.mode.is("Smart")) {
                float speed = this.speed.getValue();
                if (this.smart.getValue()) {
                    float f1 = Math.min(speed, 25.0F / (float)Math.max(mc.player.age % 20, 1) * 20.0F);
                    speed = Math.max(0.5F, Math.min(f1, speed));
                }

                TimerSpeedImpl.setSpeed(speed);
            } else if (this.mode.is("Matrix")) {
                this.tickTimer();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (this.mode.is("Matrix") && mc.player != null && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
            String onFlag = this.onFlag.getValue();
            switch (onFlag) {
                case "Disable":
                    this.setEnabled(false);
                    break;
                case "Reset":
                    this.floatValue9 = 0.0F;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.longValue13 = 0L;
        TimerSpeedImpl.resetSpeed();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.longValue13 = 0L;
        this.lastTime18 = System.currentTimeMillis();
        if (this.mode.is("Normal")) {
            TimerSpeedImpl.setSpeed(this.speed.getValue());
        }
    }
}
