package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModeRow extends SettingRow {
    private final ButtonSetting setting7;
    private final Spring spring9 = new Spring(0.0, 0.2, 1.0);

    public ModeRow(ButtonSetting setting) {
        super(setting);
        this.setting7 = setting;
    }

    @Override
    public float render(float x, float var2, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = var2 + 1.5F * scale;
        this.lastWidth = lastWidth;
        float lastHeight = 16.0F * scale;
        boolean flag = MathHelper2.isHovered(x2, y, x, this.lastY, lastWidth, lastHeight);
        float clamped = Math.clamp(this.spring9.setOwner(flag ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        ScrollBar.card(x, this.lastY, lastWidth, lastHeight, ScrollBar.mix(285212671, 536870911, clamped), 352321535, scale, a);
        ScrollBar.center(
            FontRegistry.sf_medium,
            FontRegistry.sf_medium.fit(this.setting7.getName(), 8.0F * scale, lastWidth - 10.0F * scale),
            x + lastWidth / 2.0F,
            this.lastY + lastHeight / 2.0F,
            8.0F * scale,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, clamped), a)
        );
        this.lastHeight = lastHeight;
        return lastHeight + 3.0F * scale;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 == 0 && MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            this.setting7.press();
            UiSoundPlayer.button();
            return true;
        } else {
            return false;
        }
    }
}
