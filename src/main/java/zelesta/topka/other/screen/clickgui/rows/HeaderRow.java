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
    private final BooleanSetting booleanSetting;
    private final Spring spring;
    private final Spring spring2 = new Spring(0.0, 0.2, 1.0);

    public HeaderRow(BooleanSetting var1) {
        super(var1);
        this.booleanSetting = var1;
        this.spring = ScrollBar.switchSpring(var1.getValue());
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.lastHeight = 18.8F * var7;
        boolean flag = MathHelper2.isHovered(var4, var5, var1, var2, var3, this.lastHeight);
        float f = Math.clamp(this.spring2.setOwner(flag ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f1 = this.spring.setOwner(this.booleanSetting.getValue() ? 1.0 : 0.0).getFloat();
        float f2 = var2 + this.lastHeight / 2.0F;
        float f3 = 10.5F * var7;
        ScrollBar.checkbox(var1 + var3 - f3, f2 - f3 / 2.0F, f3, f1, f, var7, var6);
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.booleanSetting.getName(),
            var1,
            f2,
            8.6F * var7,
            var3 - f3 - 6.0F * var7,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(f, Math.clamp(f1, 0.0F, 1.0F))), var6)
        );
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 == 0 && MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, this.lastHeight)) {
            this.booleanSetting.set(!this.booleanSetting.getValue());
            UiSoundPlayer.toggle(this.booleanSetting.getValue());
            return true;
        } else {
            return false;
        }
    }
}
