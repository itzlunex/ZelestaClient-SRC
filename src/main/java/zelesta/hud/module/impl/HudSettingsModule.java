package zelesta.hud.module.impl;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.hud.HudPlacements;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;

@Environment(EnvType.CLIENT)
public final class HudSettingsModule extends HudModule {
    private final HudModeSetting<HudSettingsModule.Style> style;
    private final HudBooleanSetting snap;
    private final HudBooleanSetting grid;
    private final HudNumberSetting gridSize;
    private final HudBooleanSetting layoutClassic;
    private final HudBooleanSetting animations;
    private final HudBooleanSetting glint;

    public HudSettingsModule() {
        super("hud", Category.HUD, true, 348);
        this.section("style", 57821);
        this.style = this.add(new HudModeSetting<>("style", HudSettingsModule.Style.CLASSIC));
        this.style.alias("TINT_GLASS", "LIQUID_GLASS");
        this.section("editor", 57633);
        this.snap = this.add(new HudBooleanSetting("snap", true));
        this.grid = this.add(new HudBooleanSetting("grid", false));
        this.gridSize = this.add(new HudNumberSetting("grid_size", 8.0, 4.0, 32.0, 1.0, "zelesta.unit.pixels"));
        this.section("layouts", 57793);
        this.add(new HudButtonSetting("layout_classic", 57793, () -> this.applyPlacements(HudPlacements.Mode_i.CLASSIC)));
        this.add(new HudButtonSetting("layout_minimal", 57793, () -> this.applyPlacements(HudPlacements.Mode_i.MINIMAL)));
        this.add(new HudButtonSetting("layout_focus", 57793, () -> this.applyPlacements(HudPlacements.Mode_i.FOCUS)));
        this.add(new HudButtonSetting("reset_layout", 57672, () -> {
            HudPlacements.resetPlacements();
            ModuleToast.show(ModuleToast.Kind.NEUTRAL, this.name(), I18n.translate("zelesta.hud.editor.reset_done", new Object[0]));
        }));
        this.section("behavior", 57530);
        this.layoutClassic = this.add(new HudBooleanSetting("hide_debug", true));
        this.animations = this.add(new HudBooleanSetting("animations", true));
        this.glint = this.add(new HudBooleanSetting("glint", true));
    }

    public HudSettingsModule.Style style() {
        return this.style.get();
    }

    @Override
    public int icon() {
        return 57793;
    }

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    public void setStyle(HudSettingsModule.Style style) {
        this.style.setter(style);
    }

    public void setGlint(boolean glint) {
        this.glint.setter(Boolean.valueOf(glint));
    }

    public boolean animations() {
        return this.animations.isOn();
    }

    public int gridSize() {
        return this.gridSize.intValue();
    }

    public void setGrid(boolean grid) {
        this.grid.setter(Boolean.valueOf(grid));
    }

    public void setSnap(boolean snap) {
        this.snap.setter(Boolean.valueOf(snap));
    }

    private void applyPlacements(HudPlacements.Mode_i mode) {
        HudPlacements.apply(mode);
        ModuleToast.Kind success = ModuleToast.Kind.SUCCESS;
        String s = mode.name().toLowerCase(Locale.ROOT);
        ModuleToast.show(
            success,
            I18n.translate("zelesta.hud.layout." + s, new Object[0]),
            I18n.translate("zelesta.hud.editor.layout_applied", new Object[0])
        );
    }

    public boolean snap() {
        return this.snap.isOn();
    }

    public boolean grid() {
        return this.grid.isOn();
    }

    public boolean glint() {
        return this.glint.isOn();
    }

    public boolean hideWithDebug() {
        return this.layoutClassic.isOn();
    }

    @Environment(EnvType.CLIENT)
    public static enum Style {
        CLASSIC,
        LIQUID_GLASS;
    }
}
