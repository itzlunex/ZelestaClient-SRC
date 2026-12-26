package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.gui.UiSounds;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.module.setting.HudNumberSetting;

@Environment(EnvType.CLIENT)
public final class SoundsModule extends HudModule {
    private final HudNumberSetting master = this.add(new HudNumberSetting("master", 60.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
    private final HudNumberSetting menu;
    private final HudNumberSetting hover;
    private final HudNumberSetting toggles;
    private final HudNumberSetting notifications;
    private final HudNumberSetting character;
    private final HudButtonSetting preview;

    public SoundsModule() {
        super("sounds", Category.SOUNDS, true);
        this.section("categories", 58010);
        this.menu = this.add(new HudNumberSetting("menu", 100.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
        this.hover = this.add(new HudNumberSetting("hover", 70.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
        this.toggles = this.add(new HudNumberSetting("toggles", 100.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
        this.notifications = this.add(new HudNumberSetting("notifications", 45.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
        this.character = this.add(new HudNumberSetting("character", 100.0, 0.0, 100.0, 5.0, "zelesta.unit.percent"));
        this.preview = this.add(new HudButtonSetting("preview", 57660, SoundsModule::playPreviewSounds));
    }

    @Override
    public int icon() {
        return 57771;
    }

    private static void playPreviewSounds() {
        UiSounds.play(UiSounds.Mode_b.TAB);
        UiSounds.play(UiSounds.Mode_b.TOGGLE_ON);
        UiSounds.play(UiSounds.Mode_b.NOTIFY);
    }

    public float volume(UiSounds.Category menu) {
        if (!this.isEnabled()) {
            return 0.0F;
        } else {
            HudNumberSetting hudNumberSetting = switch (menu) {
                case MENU -> this.menu;
                case HOVER -> this.hover;
                case TOGGLES -> this.toggles;
                case NOTIFICATIONS -> this.notifications;
                case CHARACTER -> this.character;
            };
            return this.master.floatValue() / 100.0F * hudNumberSetting.floatValue() / 100.0F;
        }
    }
}
