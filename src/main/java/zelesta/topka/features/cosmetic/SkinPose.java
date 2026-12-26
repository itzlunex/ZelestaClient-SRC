package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoModel;

@Environment(EnvType.CLIENT)
public final class SkinPose {
    private static final float FLOAT_VALUE = 4.5F;
    private static final float FLOAT_VALUE_2 = 0.2F;
    private final float[] floatValues = new float[3];
    private long lastTime;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4 = 1.0F;
    private SkinState skinState;
    private SkinClips.Blink blink;
    private float floatValue5;

    public void apply(GeoModel model, SkinClips clips, AbstractClientPlayerEntity player) {
        float frameDelta = this.frameDelta();

        for (SkinClips.Blink blink : clips.ambient()) {
            blink.apply(model, blink.time(this.floatValue), this.floatValues, 1.0F);
        }

        SkinState skinState = player == null ? null : SkinState.of(player);
        if (skinState != this.skinState) {
            this.blink = this.skinState == null ? null : clips.forState(this.skinState);
            this.floatValue5 = this.floatValue2;
            this.skinState = skinState;
            this.floatValue2 = 0.0F;
            this.floatValue4 = 0.0F;
        } else {
            this.floatValue2 += frameDelta;
        }

        this.floatValue4 = Math.min(1.0F, this.floatValue4 + frameDelta / 0.2F);
        float f1 = this.floatValue4 * this.floatValue4 * (3.0F - 2.0F * this.floatValue4);
        if (this.blink != null && f1 < 1.0F) {
            this.blink.apply(model, this.blink.time(this.floatValue5), this.floatValues, 1.0F - f1);
        }

        SkinClips.Blink blink = skinState == null ? null : clips.forState(skinState);
        if (blink != null) {
            blink.apply(model, blink.time(this.floatValue2), this.floatValues, f1);
        }

        SkinClips.Blink blink2 = clips.blink();
        if (blink2 != null) {
            this.floatValue3 += frameDelta;
            if (this.floatValue3 >= 4.5F + blink2.length) {
                this.floatValue3 = 0.0F;
            }

            if (this.floatValue3 >= 4.5F) {
                blink2.apply(model, this.floatValue3 - 4.5F, this.floatValues, 1.0F);
            }
        }
    }

    private float frameDelta() {
        long lastTime = System.nanoTime();
        if (this.lastTime == 0L) {
            this.lastTime = lastTime;
            return 0.0F;
        } else {
            float clamped = Math.clamp((float)(lastTime - this.lastTime) / 1.0E9F, 0.0F, 0.25F);
            this.lastTime = lastTime;
            this.floatValue += clamped;
            return clamped;
        }
    }
}
