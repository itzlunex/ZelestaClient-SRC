package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class StringRow extends SettingRow {
    private final StringSetting setting11;
    private final Spring spring15 = new Spring(0.0, 0.2, 1.0);
    private boolean wantsKeyboard;

    public StringRow(StringSetting setting) {
        super(setting);
        this.setting11 = setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.lastHeight = 18.8F * scale;
        boolean flag = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, this.lastHeight);
        float clamped = Math.clamp(this.spring15.setOwner(this.wantsKeyboard ? 1.0 : (flag ? 0.4 : 0.0)).getFloat(), 0.0F, 1.0F);
        float width = Math.min(lastWidth * 0.52F, 78.0F * scale);
        float height = 12.7F * scale;
        float x3 = x + lastWidth - width;
        float y2 = lastY + (this.lastHeight - height) / 2.0F;
        float centerY = lastY + this.lastHeight / 2.0F;
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting11.getName(),
            x,
            centerY,
            8.6F * scale,
            x3 - x - 6.0F * scale,
            ScrollBar.tint(!flag && !this.wantsKeyboard ? -1107296257 : -1, a)
        );
        ScrollBar.card(x3, y2, width, height, -1946157056, ScrollBar.mix(352321535, 1090519039, clamped), scale, a);
        float centerX = x3 + width - 7.0F * scale;
        Unnamed_Dcx.draw("#37", centerX, centerY, 6.5F * scale, ScrollBar.tint(-1962934273, a));
        String setting = this.setting11.getValue();
        float size = 8.0F * scale;
        float x4 = x3 + 5.0F * scale;
        float maxWidth = centerX - 5.0F * scale - x4;
        if (setting != null && !setting.isEmpty()) {
            FontRegistry.sf_medium.drawFadingTextReverse(setting, x4, ScrollBar.capY(FontRegistry.sf_medium, centerY, size), maxWidth, ScrollBar.tint(-1, a), size);
        } else if (!this.wantsKeyboard) {
            ScrollBar.label(FontRegistry.sf_regular, "Empty", x4, centerY, size, maxWidth, ScrollBar.tint(1728053247, a));
        }

        if (this.wantsKeyboard && System.currentTimeMillis() / 500L % 2L == 0L) {
            float width2 = setting == null ? 0.0F : FontRegistry.sf_medium.getWidth(setting, size);
            Draw.rect(Math.min(x4 + width2 + scale, centerX - 5.0F * scale), centerY - 4.0F * scale, 0.6F * scale, 8.0F * scale, ScrollBar.tint(-1, a), 0.3F * scale);
        }

        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else {
            boolean wantsKeyboard = MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight);
            if (wantsKeyboard && !this.wantsKeyboard) {
                UiSoundPlayer.editStart();
            }

            this.wantsKeyboard = wantsKeyboard;
            return wantsKeyboard;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.wantsKeyboard = false;
    }

    @Override
    public boolean wantsKeyboard() {
        return this.wantsKeyboard;
    }

    @Override
    public boolean charTyped(char var1) {
        if (!this.wantsKeyboard) {
            return false;
        } else {
            if (var1 >= ' ' && var1 != 127) {
                String setting = this.setting11.getValue();
                this.setting11.set((setting == null ? "" : setting) + var1);
                UiSoundPlayer.type();
            }

            return true;
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.wantsKeyboard) {
            return false;
        } else if (var1 != 256 && var1 != 257 && var1 != 335) {
            if (var1 == 259) {
                String setting = this.setting11.getValue();
                if (setting != null && !setting.isEmpty()) {
                    this.setting11.set(setting.substring(0, setting.length() - 1));
                    UiSoundPlayer.erase();
                }
            }

            return true;
        } else {
            this.wantsKeyboard = false;
            UiSoundPlayer.editCommit();
            return true;
        }
    }
}
