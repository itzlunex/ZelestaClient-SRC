package zelesta.topka.other.screen.clickgui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record WindowFrame(float x, float y, float w, float h) {
    public float bottom() {
        return this.y + this.h;
    }

    public boolean contains(float var1, float var2) {
        return var1 >= this.x && var1 < this.right() && var2 >= this.y && var2 < this.bottom();
    }

    public float right() {
        return this.x + this.w;
    }

    public float cx() {
        return this.x + this.w / 2.0F;
    }

    public WindowFrame inset(float var1, float var2) {
        return new WindowFrame(this.x + var1, this.y + var2, this.w - 2.0F * var1, this.h - 2.0F * var2);
    }

    public float cy() {
        return this.y + this.h / 2.0F;
    }
}
