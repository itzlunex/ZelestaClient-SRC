package zelesta.hud.module.impl.hud;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.render.HudColors;

@Environment(EnvType.CLIENT)
public final class StopwatchModule extends InfoHudElement {
    private long lastTime14 = -1L;
    private long longValue3;

    @Override
    public int tint(HudContext hud) {
        return this.isStopwatchRunning() ? hud.accent() : HudColors.fade(hud.getName, 0.6F);
    }

    public StopwatchModule() {
        super("stopwatch", HudAnchor.BOTTOM_RIGHT, -6.0F, -92.0F, false);
        this.add(new HudButtonSetting("reset", 57910, this::resetStopwatch));
    }

    @Override
    public String value(HudContext hud) {
        return this.delayMs();
    }

    @Override
    public int icon() {
        return 57824;
    }

    public boolean isRunning() {
        return this.isEnabled() && this.isStopwatchRunning();
    }

    @Override
    public void onKeyBind() {
        if (!this.isEnabled()) {
            this.setState(true);
        }

        if (this.isStopwatchRunning()) {
            this.longValue3 = this.longValue3 + (System.currentTimeMillis() - this.lastTime14);
            this.lastTime14 = -1L;
        } else {
            this.lastTime14 = System.currentTimeMillis();
        }
    }

    public String delayMs() {
        long i = this.longValue3 + (this.isStopwatchRunning() ? System.currentTimeMillis() - this.lastTime14 : 0L);
        return String.format(Locale.ROOT, "%02d:%02d.%d", i / 60000L, i / 1000L % 60L, i / 100L % 10L);
    }

    @Override
    public int valueIcon() {
        return this.isStopwatchRunning() ? 57660 : 57646;
    }

    private void resetStopwatch() {
        this.longValue3 = 0L;
        this.lastTime14 = this.isStopwatchRunning() ? System.currentTimeMillis() : -1L;
    }

    private boolean isStopwatchRunning() {
        return this.lastTime14 >= 0L;
    }
}
