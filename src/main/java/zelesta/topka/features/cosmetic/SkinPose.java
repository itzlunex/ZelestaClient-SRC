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
    private long longValue;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4 = 1.0F;
    private SkinState skinState;
    private SkinClips.Blink blink;
    private float floatValue5;

    public void apply(GeoModel var1, SkinClips var2, AbstractClientPlayerEntity var3) {
        float f = this.priv_fbx();

        for (SkinClips.Blink skinclips$blink : var2.ambient()) {
            skinclips$blink.apply(var1, skinclips$blink.time(this.floatValue), this.floatValues, 1.0F);
        }

        SkinState skinstate = var3 == null ? null : SkinState.of(var3);
        if (skinstate != this.skinState) {
            this.blink = this.skinState == null ? null : var2.forState(this.skinState);
            this.floatValue5 = this.floatValue2;
            this.skinState = skinstate;
            this.floatValue2 = 0.0F;
            this.floatValue4 = 0.0F;
        } else {
            this.floatValue2 += f;
        }

        this.floatValue4 = Math.min(1.0F, this.floatValue4 + f / 0.2F);
        float f1 = this.floatValue4 * this.floatValue4 * (3.0F - 2.0F * this.floatValue4);
        if (this.blink != null && f1 < 1.0F) {
            this.blink.apply(var1, this.blink.time(this.floatValue5), this.floatValues, 1.0F - f1);
        }

        SkinClips.Blink skinclips$blink1 = skinstate == null ? null : var2.forState(skinstate);
        if (skinclips$blink1 != null) {
            skinclips$blink1.apply(var1, skinclips$blink1.time(this.floatValue2), this.floatValues, f1);
        }

        SkinClips.Blink skinclips$blink2 = var2.blink();
        if (skinclips$blink2 != null) {
            this.floatValue3 += f;
            if (this.floatValue3 >= 4.5F + skinclips$blink2.length) {
                this.floatValue3 = 0.0F;
            }

            if (this.floatValue3 >= 4.5F) {
                skinclips$blink2.apply(var1, this.floatValue3 - 4.5F, this.floatValues, 1.0F);
            }
        }
    }

    private float priv_fbx() {
        long i = System.nanoTime();
        if (this.longValue == 0L) {
            this.longValue = i;
            return 0.0F;
        } else {
            float f = Math.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.25F);
            this.longValue = i;
            this.floatValue += f;
            return f;
        }
    }
}
