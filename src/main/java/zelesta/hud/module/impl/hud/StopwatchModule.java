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
    private long longValue = -1L;
    private long longValue2;

    @Override
    public int tint(HudContext var1) {
        return this.priv_naj() ? var1.accent() : HudColors.fade(var1.getName, 0.6F);
    }

    public StopwatchModule() {
        super("stopwatch", HudAnchor.BOTTOM_RIGHT, -6.0F, -92.0F, false);
        this.add(new HudButtonSetting("reset", 57910, this::priv_yaj));
    }

    @Override
    public String value(HudContext var1) {
        return this.delayMs();
    }

    @Override
    public int icon() {
        return 57824;
    }

    public boolean isRunning() {
        return this.isEnabled() && this.priv_naj();
    }

    @Override
    public void onKeyBind() {
        if (!this.isEnabled()) {
            this.setState(true);
        }

        if (this.priv_naj()) {
            this.longValue2 = this.longValue2 + (System.currentTimeMillis() - this.longValue);
            this.longValue = -1L;
        } else {
            this.longValue = System.currentTimeMillis();
        }
    }

    public String delayMs() {
        long i = this.longValue2 + (this.priv_naj() ? System.currentTimeMillis() - this.longValue : 0L);
        return String.format(Locale.ROOT, "%02d:%02d.%d", i / 60000L, i / 1000L % 60L, i / 100L % 10L);
    }

    @Override
    public int valueIcon() {
        return this.priv_naj() ? 57660 : 57646;
    }

    private void priv_yaj() {
        this.longValue2 = 0L;
        this.longValue = this.priv_naj() ? System.currentTimeMillis() : -1L;
    }

    private boolean priv_naj() {
        return this.longValue >= 0L;
    }
}
