package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record TextureStrip(int frames, long frameMillis) {
    public static final TextureStrip STATIC = new TextureStrip(1, 1L);

    public float vScale() {
        return 1.0F / (float)this.frames;
    }

    public float vOffset() {
        return (float)(System.currentTimeMillis() / this.frameMillis % (long)this.frames) / (float)this.frames;
    }
}
