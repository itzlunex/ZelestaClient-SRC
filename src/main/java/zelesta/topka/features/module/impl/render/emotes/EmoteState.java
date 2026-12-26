package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface EmoteState {
    Emote getStampedEmote();

    float getStampedTime();

    float getStampedWeight();

    boolean isStampedPreview();

    void stampEmote(Emote emote, float var2, float var3, boolean var4);
}
