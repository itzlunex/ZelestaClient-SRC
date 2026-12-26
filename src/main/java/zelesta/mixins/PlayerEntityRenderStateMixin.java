package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zelesta.topka.features.module.impl.render.emotes.Emote;
import zelesta.topka.features.module.impl.render.emotes.EmoteState;

@Environment(EnvType.CLIENT)
@Mixin({PlayerEntityRenderState.class})
public class PlayerEntityRenderStateMixin implements EmoteState {
    @Unique
    private Emote stampedEmote;
    @Unique
    private float stampedTime;
    @Unique
    private float stampedWeight;
    @Unique
    private boolean stampedPreview;

    @Override
    public Emote getStampedEmote() {
        return this.stampedEmote;
    }

    @Override
    public float getStampedTime() {
        return this.stampedTime;
    }

    @Override
    public float getStampedWeight() {
        return this.stampedWeight;
    }

    @Override
    public boolean isStampedPreview() {
        return this.stampedPreview;
    }

    @Override
    public void stampEmote(Emote var1, float var2, float var3, boolean var4) {
        this.stampedEmote = var1;
        this.stampedTime = var2;
        this.stampedWeight = var3;
        this.stampedPreview = var4;
    }
}
