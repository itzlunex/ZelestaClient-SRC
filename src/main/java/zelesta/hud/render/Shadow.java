package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record Shadow(int getColor, float blur, float getSpread, float x, float y) {
    public static final Shadow NONE = new Shadow(0, 0.0F, 0.0F, 0.0F, 0.0F);

    public static Shadow soft(int getColor, float blur, float y) {
        return new Shadow(getColor, blur, 0.0F, 0.0F, y);
    }

    public boolean visible() {
        return HudColors.getAlpha(this.getColor) > 0 && (this.blur > 0.0F || this.getSpread != 0.0F);
    }

    public static Shadow glow(int getColor, float blur, float getSpread) {
        return new Shadow(getColor, blur, getSpread, 0.0F, 0.0F);
    }
}
