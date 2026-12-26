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
    private long longValue = 0L;
    private long longValue2 = System.currentTimeMillis();
    private float floatValue = 0.0F;

    public static TimerModule get() {
        return Modules.get(TimerModule.class);
    }

    private void priv_aafx() {
        if (MovementUtil.isMoving() && this.floatValue > 0.0F) {
            float f = MathHelper.clamp(0.1F * this.speed.getValue() - 0.1F, 0.0F, 1.0F);
            this.floatValue = MathHelper.clamp(this.floatValue - f, 0.0F, 1.0F);
            if (this.floatValue <= 0.0F) {
                TimerSpeedImpl.resetSpeed();
                this.setEnabled(false);
                return;
            }

            TimerSpeedImpl.setSpeed(Math.max(this.speed.getValue(), 1.0F));
        } else {
            TimerSpeedImpl.resetSpeed();
            if (!MovementUtil.isMoving()) {
                this.floatValue = MathHelper.clamp(this.floatValue + 0.025F, 0.0F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Normal")) {
                TimerSpeedImpl.setSpeed(this.speed.getValue());
            } else if (this.mode.is("Smart")) {
                float f = this.speed.getValue();
                if (this.smart.getValue()) {
                    float f1 = Math.min(f, 25.0F / (float)Math.max(mc.player.age % 20, 1) * 20.0F);
                    f = Math.max(0.5F, Math.min(f1, f));
                }

                TimerSpeedImpl.setSpeed(f);
            } else if (this.mode.is("Matrix")) {
                this.priv_aafx();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (this.mode.is("Matrix") && mc.player != null && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
            String s = this.onFlag.getValue();
            switch (s) {
                case "Disable":
                    this.setEnabled(false);
                    break;
                case "Reset":
                    this.floatValue = 0.0F;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.longValue = 0L;
        TimerSpeedImpl.resetSpeed();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.longValue = 0L;
        this.longValue2 = System.currentTimeMillis();
        if (this.mode.is("Normal")) {
            TimerSpeedImpl.setSpeed(this.speed.getValue());
        }
    }
}
