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
    private final BindSetting bindSetting;
    private final Spring spring = new Spring(0.0, 0.2, 1.0);
    private boolean wantsKeyboard;

    public BindRow(BindSetting var1) {
        super(var1);
        this.bindSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.lastHeight = 18.8F * var7;
        boolean flag = MathHelper2.isHovered(var4, var5, var1, var2, var3, this.lastHeight);
        float f = Math.clamp(this.spring.setOwner(!flag && !this.wantsKeyboard ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        String s = shortKey(this.bindSetting.getValue());
        float f1 = ScrollBar.keycapWidth(this.wantsKeyboard ? "..." : s, var7);
        float f2 = 10.7F * var7;
        float f3 = var2 + this.lastHeight / 2.0F;
        ScrollBar.keycap(this, var1 + var3 - f1, f3 - f2 / 2.0F, f1, f2, s, f, this.wantsKeyboard, var7, var6);
        String s1 = this.wantsKeyboard ? "Press a key, Esc clears" : this.bindSetting.getName();
        ScrollBar.label(
            FontRegistry.sf_medium,
            s1,
            var1,
            f3,
            8.6F * var7,
            var3 - f1 - 6.0F * var7,
            ScrollBar.tint(this.wantsKeyboard ? -1962934273 : ScrollBar.mix(-1107296257, -1, f), var6)
        );
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (this.wantsKeyboard && var3 != 0 && var3 != 1) {
            this.bindSetting.set(var3);
            this.wantsKeyboard = false;
            UiSoundPlayer.bindSet();
            return true;
        } else if (MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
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
    public boolean keyPressed(int var1) {
        if (!this.wantsKeyboard) {
            return false;
        } else {
            if (var1 != 256 && var1 != 261 && var1 != 259) {
                this.bindSetting.set(var1);
                UiSoundPlayer.bindSet();
            } else {
                this.bindSetting.set(-1);
                UiSoundPlayer.bindReset();
            }

            this.wantsKeyboard = false;
            return true;
        }
    }

    public static String formatKey(int var0) {
        return var0 == -1 ? "None" : Keyboard.keyName(var0);
    }

    public static String shortKey(int var0) {
        if (var0 == -1) {
            return "";
        } else {
            String s = formatKey(var0);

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
