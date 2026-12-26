package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class HeaderRow extends SettingRow {
    private final BooleanSetting setting6;
    private final Spring spring7;
    private final Spring spring8 = new Spring(0.0, 0.2, 1.0);

    public HeaderRow(BooleanSetting setting) {
        super(setting);
        this.setting6 = setting;
        this.spring7 = ScrollBar.switchSpring(setting.getValue());
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.lastHeight = 18.8F * scale;
        boolean flag = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, this.lastHeight);
        float clamped = Math.clamp(this.spring8.setOwner(flag ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float progress = this.spring7.setOwner(this.setting6.getValue() ? 1.0 : 0.0).getFloat();
        float centerY = lastY + this.lastHeight / 2.0F;
        float width = 10.5F * scale;
        ScrollBar.checkbox(x + lastWidth - width, centerY - width / 2.0F, width, progress, clamped, scale, a);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting6.getName(),
            x,
            centerY,
            8.6F * scale,
            lastWidth - width - 6.0F * scale,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(clamped, Math.clamp(progress, 0.0F, 1.0F))), a)
        );
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 == 0 && MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            this.setting6.set(!this.setting6.getValue());
            UiSoundPlayer.toggle(this.setting6.getValue());
            return true;
        } else {
            return false;
        }
    }
}
