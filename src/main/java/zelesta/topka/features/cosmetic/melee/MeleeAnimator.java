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
    private MeleeAnimator.Mode_fu onceStop = MeleeAnimator.Mode_fu.ONCE_STOP;
    private float progress;
    private int intValue;
    private boolean flag = true;

    public void clear() {
        this.stopSounds();
        this.meleeClip = null;
        this.onceStop = MeleeAnimator.Mode_fu.ONCE_STOP;
        this.progress = 0.0F;
        this.intValue = 0;
        this.flag = true;
    }

    public void advance(float frameDelta) {
        if (this.meleeClip != null && !this.flag) {
            float progress = this.meleeClip.length;
            if (progress <= 0.0F) {
                this.playDueSounds(0.0F);
            } else {
                float progress2 = this.progress + frameDelta;
                if (progress2 < progress) {
                    this.progress = progress2;
                    this.playDueSounds(progress2);
                } else {
                    this.playDueSounds(progress);
                    switch (this.onceStop) {
                        case LOOP:
                            this.progress = progress2 % progress;
                            this.intValue = 0;
                            this.playDueSounds(this.progress);
                            break;
                        case ONCE_STOP:
                            this.progress = progress;
                            this.flag = true;
                            break;
                        case ONCE_HOLD:
                            this.progress = progress;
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

    public void play(MeleeClip meleeClip, MeleeAnimator.Mode_fu onceStop) {
        this.stopSounds();
        this.meleeClip = meleeClip;
        this.onceStop = onceStop;
        this.progress = 0.0F;
        this.intValue = 0;
        this.flag = meleeClip == null;
    }

    private void playDueSounds(float progress) {
        int soundCount = this.meleeClip.soundCount();

        while (this.intValue < soundCount && this.meleeClip.soundTime(this.intValue) <= progress) {
            SoundInstance soundInstance = CosmeticSounds.play(this.meleeClip.soundName(this.intValue), 1.0F, 1.0F);
            this.intValue++;
            if (soundInstance != null) {
                this.list.removeIf(soundInstance2 -> !CosmeticSounds.isPlaying(soundInstance2));
                this.list.add(soundInstance);
            }
        }
    }

    public boolean isHolding() {
        return this.meleeClip != null && this.onceStop == MeleeAnimator.Mode_fu.ONCE_HOLD && this.progress >= this.meleeClip.length;
    }

    public void setProgress(float progress) {
        if (this.meleeClip != null && this.meleeClip.length > 0.0F) {
            this.progress = Math.max(0.0F, Math.min(progress, 1.0F)) * this.meleeClip.length;
        }
    }

    private void stopSounds() {
        for (SoundInstance soundInstance : this.list) {
            CosmeticSounds.stop(soundInstance);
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
