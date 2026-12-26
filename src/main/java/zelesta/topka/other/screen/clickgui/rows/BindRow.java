package zelesta.topka.other.screen.clickgui.rows;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.other.Keyboard;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class BindRow extends SettingRow {
    private final BindSetting setting;
    private final Spring spring = new Spring(0.0, 0.2, 1.0);
    private boolean wantsKeyboard;

    public BindRow(BindSetting setting) {
        super(setting);
        this.setting = setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.lastHeight = 18.8F * scale;
        boolean flag = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, this.lastHeight);
        float clamped = Math.clamp(this.spring.setOwner(!flag && !this.wantsKeyboard ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        String text = shortKey(this.setting.getValue());
        float width = ScrollBar.keycapWidth(this.wantsKeyboard ? "..." : text, scale);
        float height = 10.7F * scale;
        float centerY = lastY + this.lastHeight / 2.0F;
        ScrollBar.keycap(this, x + lastWidth - width, centerY - height / 2.0F, width, height, text, clamped, this.wantsKeyboard, scale, a);
        String name = this.wantsKeyboard ? "Press a key, Esc clears" : this.setting.getName();
        ScrollBar.label(
            FontRegistry.sf_medium,
            name,
            x,
            centerY,
            8.6F * scale,
            lastWidth - width - 6.0F * scale,
            ScrollBar.tint(this.wantsKeyboard ? -1962934273 : ScrollBar.mix(-1107296257, -1, clamped), a)
        );
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int red, float scale) {
        if (this.wantsKeyboard && red != 0 && red != 1) {
            this.setting.set(red);
            this.wantsKeyboard = false;
            UiSoundPlayer.bindSet();
            return true;
        } else if (MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            this.wantsKeyboard = !this.wantsKeyboard;
            if (this.wantsKeyboard) {
                UiSoundPlayer.bindStart();
            }

            return true;
        } else {
            this.wantsKeyboard = false;
            return false;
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
    public boolean keyPressed(int red) {
        if (!this.wantsKeyboard) {
            return false;
        } else {
            if (red != 256 && red != 261 && red != 259) {
                this.setting.set(red);
                UiSoundPlayer.bindSet();
            } else {
                this.setting.set(-1);
                UiSoundPlayer.bindReset();
            }

            this.wantsKeyboard = false;
            return true;
        }
    }

    public static String formatKey(int boardKey) {
        return boardKey == -1 ? "None" : Keyboard.keyName(boardKey);
    }

    public static String shortKey(int boardKey) {
        if (boardKey == -1) {
            return "";
        } else {
            String s = formatKey(boardKey);

            return switch (s) {
                case "LSHIFT" -> "LSh";
                case "RSHIFT" -> "RSh";
                case "LCONTROL" -> "LCtl";
                case "RCONTROL" -> "RCtl";
                case "LALT" -> "LAlt";
                case "RALT" -> "RAlt";
                case "LSUPER" -> "LSup";
                case "RSUPER" -> "RSup";
                case "ESCAPE" -> "Esc";
                case "BACKSPACE" -> "Bksp";
                case "CAPSLOCK" -> "Caps";
                case "PAGEUP" -> "PgUp";
                case "PAGEDOWN" -> "PgDn";
                case "SPACE" -> "Spc";
                case "ENTER" -> "Ret";
                case "INSERT" -> "Ins";
                case "DELETE" -> "Del";
                case "KPDECIMAL" -> "N.";
                case "KPDIVIDE" -> "N/";
                case "KPMULTIPLY" -> "N*";
                case "KPSUBTRACT" -> "N-";
                case "KPADD" -> "N+";
                case "KPEQUAL" -> "N=";
                case "KPENTER" -> "NRet";
                case "MOUSE3", "MOUSEMIDDLE" -> "MMB";
                default -> s.replace("NUMPAD", "N").replaceFirst("^MOUSE", "M");
            };
        }
    }
}
