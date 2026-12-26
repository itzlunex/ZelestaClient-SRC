package zelesta.topka.features.cosmetic.melee;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import zelesta.topka.features.cosmetic.CosmeticSounds;

@Environment(EnvType.CLIENT)
public final class MeleeAnimator {
    private final List<SoundInstance> list = new ArrayList<>(4);
    private MeleeClip meleeClip;
    private MeleeAnimator.Mode_fu modeFu = MeleeAnimator.Mode_fu.ONCE_STOP;
    private float progress;
    private int intValue;
    private boolean flag = true;

    public void clear() {
        this.priv_zbo();
        this.meleeClip = null;
        this.modeFu = MeleeAnimator.Mode_fu.ONCE_STOP;
        this.progress = 0.0F;
        this.intValue = 0;
        this.flag = true;
    }

    public void advance(float var1) {
        if (this.meleeClip != null && !this.flag) {
            float f = this.meleeClip.length;
            if (f <= 0.0F) {
                this.priv_sbo(0.0F);
            } else {
                float f1 = this.progress + var1;
                if (f1 < f) {
                    this.progress = f1;
                    this.priv_sbo(f1);
                } else {
                    this.priv_sbo(f);
                    switch (this.modeFu) {
                        case LOOP:
                            this.progress = f1 % f;
                            this.intValue = 0;
                            this.priv_sbo(this.progress);
                            break;
                        case ONCE_STOP:
                            this.progress = f;
                            this.flag = true;
                            break;
                        case ONCE_HOLD:
                            this.progress = f;
                    }
                }
            }
        }
    }

    public boolean isActive() {
        return this.meleeClip != null && !this.flag;
    }

    public void evaluate(float[] var1) {
        if (this.meleeClip != null) {
            this.meleeClip.evaluate(this.progress, var1);
        }
    }

    public boolean isStopped() {
        return this.flag || this.meleeClip == null;
    }

    public void play(MeleeClip var1, MeleeAnimator.Mode_fu var2) {
        this.priv_zbo();
        this.meleeClip = var1;
        this.modeFu = var2;
        this.progress = 0.0F;
        this.intValue = 0;
        this.flag = var1 == null;
    }

    private void priv_sbo(float var1) {
        int i = this.meleeClip.soundCount();

        while (this.intValue < i && this.meleeClip.soundTime(this.intValue) <= var1) {
            SoundInstance soundinstance = CosmeticSounds.play(this.meleeClip.soundName(this.intValue), 1.0F, 1.0F);
            this.intValue++;
            if (soundinstance != null) {
                this.list.removeIf(var0 -> !CosmeticSounds.isPlaying(var0));
                this.list.add(soundinstance);
            }
        }
    }

    public boolean isHolding() {
        return this.meleeClip != null && this.modeFu == MeleeAnimator.Mode_fu.ONCE_HOLD && this.progress >= this.meleeClip.length;
    }

    public void setProgress(float var1) {
        if (this.meleeClip != null && this.meleeClip.length > 0.0F) {
            this.progress = Math.max(0.0F, Math.min(var1, 1.0F)) * this.meleeClip.length;
        }
    }

    private void priv_zbo() {
        for (SoundInstance soundinstance : this.list) {
            CosmeticSounds.stop(soundinstance);
        }

        this.list.clear();
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_fu {
        LOOP,
        ONCE_STOP,
        ONCE_HOLD;
    }
}
