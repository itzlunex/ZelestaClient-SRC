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
    private final ButtonSetting buttonSetting;
    private final Spring spring = new Spring(0.0, 0.2, 1.0);

    public ModeRow(ButtonSetting var1) {
        super(var1);
        this.buttonSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2 + 1.5F * var7;
        this.lastWidth = var3;
        float f = 16.0F * var7;
        boolean flag = MathHelper2.isHovered(var4, var5, var1, this.lastY, var3, f);
        float f1 = Math.clamp(this.spring.setOwner(flag ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        ScrollBar.card(var1, this.lastY, var3, f, ScrollBar.mix(285212671, 536870911, f1), 352321535, var7, var6);
        ScrollBar.center(
            FontRegistry.sf_medium,
            FontRegistry.sf_medium.fit(this.buttonSetting.getName(), 8.0F * var7, var3 - 10.0F * var7),
            var1 + var3 / 2.0F,
            this.lastY + f / 2.0F,
            8.0F * var7,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, f1), var6)
        );
        this.lastHeight = f;
        return f + 3.0F * var7;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 == 0 && MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            this.buttonSetting.press();
            UiSoundPlayer.button();
            return true;
        } else {
            return false;
        }
    }
}
