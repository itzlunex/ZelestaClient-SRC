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
    private final StringSetting stringSetting;
    private final Spring spring = new Spring(0.0, 0.2, 1.0);
    private boolean wantsKeyboard;

    public StringRow(StringSetting var1) {
        super(var1);
        this.stringSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.lastHeight = 18.8F * var7;
        boolean flag = MathHelper2.isHovered(var4, var5, var1, var2, var3, this.lastHeight);
        float f = Math.clamp(this.spring.setOwner(this.wantsKeyboard ? 1.0 : (flag ? 0.4 : 0.0)).getFloat(), 0.0F, 1.0F);
        float f1 = Math.min(var3 * 0.52F, 78.0F * var7);
        float f2 = 12.7F * var7;
        float f3 = var1 + var3 - f1;
        float f4 = var2 + (this.lastHeight - f2) / 2.0F;
        float f5 = var2 + this.lastHeight / 2.0F;
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.stringSetting.getName(),
            var1,
            f5,
            8.6F * var7,
            f3 - var1 - 6.0F * var7,
            ScrollBar.tint(!flag && !this.wantsKeyboard ? -1107296257 : -1, var6)
        );
        ScrollBar.card(f3, f4, f1, f2, -1946157056, ScrollBar.mix(352321535, 1090519039, f), var7, var6);
        float f6 = f3 + f1 - 7.0F * var7;
        Unnamed_Dcx.draw("#37", f6, f5, 6.5F * var7, ScrollBar.tint(-1962934273, var6));
        String s = this.stringSetting.getValue();
        float f7 = 8.0F * var7;
        float f8 = f3 + 5.0F * var7;
        float f9 = f6 - 5.0F * var7 - f8;
        if (s != null && !s.isEmpty()) {
            FontRegistry.sf_medium.drawFadingTextReverse(s, f8, ScrollBar.capY(FontRegistry.sf_medium, f5, f7), f9, ScrollBar.tint(-1, var6), f7);
        } else if (!this.wantsKeyboard) {
            ScrollBar.label(FontRegistry.sf_regular, "Empty", f8, f5, f7, f9, ScrollBar.tint(1728053247, var6));
        }

        if (this.wantsKeyboard && System.currentTimeMillis() / 500L % 2L == 0L) {
            float f10 = s == null ? 0.0F : FontRegistry.sf_medium.getWidth(s, f7);
            Draw.rect(Math.min(f8 + f10 + var7, f6 - 5.0F * var7), f5 - 4.0F * var7, 0.6F * var7, 8.0F * var7, ScrollBar.tint(-1, var6), 0.3F * var7);
        }

        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else {
            boolean flag = MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight);
            if (flag && !this.wantsKeyboard) {
                UiSoundPlayer.editStart();
            }

            this.wantsKeyboard = flag;
            return flag;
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
                String s = this.stringSetting.getValue();
                this.stringSetting.set((s == null ? "" : s) + var1);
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
                String s = this.stringSetting.getValue();
                if (s != null && !s.isEmpty()) {
                    this.stringSetting.set(s.substring(0, s.length() - 1));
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
