package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudNumberSetting;

@Environment(EnvType.CLIENT)
public final class NotificationSettingsModule extends HudModule {
    private final HudBooleanSetting toggles = this.add(new HudBooleanSetting("toggles", true));
    private final HudNumberSetting duration = this.add(new HudNumberSetting("duration", 2.2, 0.8, 8.0, 0.1, "zelesta.unit.seconds"));
    private final HudBooleanSetting updates = this.add(new HudBooleanSetting("updates", true));

    public NotificationSettingsModule() {
        super("notification_settings", Category.INTERFACE, true);
    }

    @Override
    public int icon() {
        return 57433;
    }

    public boolean checkUpdates() {
        return this.updates.isOn();
    }

    public boolean showToggles() {
        return this.toggles.isOn();
    }

    public long durationMs() {
        return Math.round(this.duration.get() * 1000.0);
    }
}
