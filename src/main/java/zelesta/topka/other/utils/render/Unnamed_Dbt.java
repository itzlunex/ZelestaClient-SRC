package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dbt {
    private long lastTime;

    public float step(float var1, float var2, float var3) {
        long now = System.nanoTime();
        float clamped = this.lastTime == 0L ? 0.016F : Math.clamp((float)(now - this.lastTime) / 1.0E9F, 0.001F, 0.1F);
        this.lastTime = now;
        return var1 + (var2 - var1) * (1.0F - (float)Math.exp((double)(-var3 * clamped)));
    }
}
