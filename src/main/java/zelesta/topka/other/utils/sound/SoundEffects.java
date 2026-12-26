package zelesta.topka.other.utils.sound;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.Channel.SourceManager;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.openal.EXTEfx;
import zelesta.mixins.SourceAccessor;
import zelesta.mixins.SoundSystemAccessor;

@Environment(EnvType.CLIENT)
public final class SoundEffects {
    private static final SoundEffects INSTANCE = new SoundEffects();
    private final SoundEffects.Inner_fr innerFr = new SoundEffects.Inner_fr();
    private final SoundEffects.Inner_gj innerGj = new SoundEffects.Inner_gj();
    private float floatValue;
    private float floatValue2;
    private float floatValue3 = 1.0F;
    private float floatValue4 = 1.0F;
    private int intValue = -1;
    private int intValue2 = -1;
    private int intValue3 = -1;
    private int intValue4 = -1;
    private float bassBoost;
    private boolean flag;
    private boolean flag2;
    private boolean active;
    private boolean flag3;
    private boolean flag4;

    public static SoundEffects getInstance() {
        return INSTANCE;
    }

    private SoundEffects() {
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean var1) {
        this.active = var1;
    }

    public void setBassBoost(float var1) {
        this.bassBoost = Math.max(0.0F, var1);
    }

    public boolean isBassBoostActive() {
        return this.bassBoost > 0.0F;
    }

    private float priv_btc() {
        return MathHelper.clamp((float)Math.pow(10.0, (double)(-this.bassBoost / 20.0F)), 0.125F, 1.0F);
    }

    public void update(float[] var1, boolean var2, boolean var3, boolean var4) {
        float f = var2 ? 0.75F : 1.0F;
        this.floatValue = var1[0] * f;
        this.floatValue2 = var1[1] * (var2 ? 0.4F : 0.8F);
        this.floatValue3 = var1[2];
        this.floatValue4 = var1[3];
        float f1 = this.floatValue;
        float f2 = f1 + this.floatValue2 * 8.000011F;
        this.innerFr.decayTime = f1;
        this.innerFr.reflectionsGain = f2 * (0.05F + 0.05F * f1);
        this.innerFr.reflectionsDelay = 0.125F * f1;
        this.innerFr.lateReverbGain = f2 * (1.26F + 0.2F * f1);
        this.innerFr.lateReverbDelay = 0.01F * f1;
        this.innerFr.clampParameters();
        this.innerGj.gain = priv_ktc(this.innerGj.gain, this.floatValue3, this.innerGj.gainHF > this.floatValue4 ? 0.05F : 0.1F);
        this.innerGj.gainHF = priv_ktc(this.innerGj.gainHF, this.floatValue4, this.innerGj.gainHF > this.floatValue4 ? 0.3F : 0.12F);
        this.innerGj.clampParameters();
        if (var3 && MinecraftClient.getInstance().player != null) {
            this.flag3 = true;
        } else {
            this.flag3 = false;
        }

        this.flag4 = var4;
    }

    public void injectToSource(SoundInstance var1, int var2) {
        boolean flagx = this.isBassBoostActive();
        if (var2 > 0 && (this.active || flagx)) {
            if (!this.flag) {
                this.priv_htc();
                this.flag = true;
            }

            if (this.flag2) {
                try {
                    if (flagx && this.intValue4 != -1) {
                        EXTEfx.alFilterf(this.intValue4, 1, 1.0F);
                        EXTEfx.alFilterf(this.intValue4, 2, this.priv_btc());
                        AL10.alSourcei(var2, 131077, this.intValue4);
                    } else if (this.active && this.intValue3 != -1) {
                        this.priv_ctc();
                        AL10.alSourcei(var2, 131077, this.intValue3);
                    }

                    if (!this.active) {
                        return;
                    }

                    if (this.intValue != -1 && this.intValue2 != -1) {
                        this.priv_ttc();
                        EXTEfx.alAuxiliaryEffectSloti(this.intValue2, 1, this.intValue);
                        if (AL10.alGetError() == 0) {
                            AL11.alSource3i(var2, 131078, this.intValue2, 0, 0);
                        }
                    }

                    if (this.flag3 && var1 != null && !var1.isRelative()) {
                        this.priv_jtc(var1, var2);
                    }

                    if (this.flag4 && var1 != null) {
                        float f = MathHelper.clamp(1.0F + this.floatValue * 0.05F, 0.95F, 1.05F);
                        AL10.alSourcef(var2, 4099, var1.getPitch() * f);
                    }
                } catch (Exception var5) {
                }
            }
        }
    }

    private void priv_ttc() {
        EXTEfx.alEffectf(this.intValue, 1, this.innerFr.density);
        EXTEfx.alEffectf(this.intValue, 2, this.innerFr.diffusion);
        EXTEfx.alEffectf(this.intValue, 3, this.innerFr.gain);
        EXTEfx.alEffectf(this.intValue, 4, this.innerFr.gainHF);
        EXTEfx.alEffectf(this.intValue, 5, this.innerFr.decayTime);
        EXTEfx.alEffectf(this.intValue, 6, this.innerFr.decayHFRatio);
        EXTEfx.alEffectf(this.intValue, 7, this.innerFr.reflectionsGain);
        EXTEfx.alEffectf(this.intValue, 8, this.innerFr.reflectionsDelay);
        EXTEfx.alEffectf(this.intValue, 9, this.innerFr.lateReverbGain);
        EXTEfx.alEffectf(this.intValue, 10, this.innerFr.lateReverbDelay);
        EXTEfx.alEffectf(this.intValue, 11, this.innerFr.airAbsorptionGainHF);
        EXTEfx.alEffectf(this.intValue, 12, this.innerFr.roomRolloffFactor);
    }

    private void priv_ctc() {
        EXTEfx.alFilterf(this.intValue3, 1, this.innerGj.gain);
        EXTEfx.alFilterf(this.intValue3, 2, this.innerGj.gainHF);
    }

    private void priv_jtc(SoundInstance var1, int var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        if (clientplayerentity != null) {
            double d0 = var1.getX() - clientplayerentity.getX();
            double d1 = var1.getY() - clientplayerentity.getY();
            double d2 = var1.getZ() - clientplayerentity.getZ();
            float f = (float)(MathHelper.atan2(d2, d0) * (180.0 / Math.PI)) - 90.0F;
            float f1 = Math.abs(clientplayerentity.getYaw() - f) % 360.0F;
            float f2 = f1 > 180.0F ? 360.0F - f1 : f1;
            float f3 = 1.0F - f2 / 180.0F * 0.3F;
            f3 = MathHelper.clamp(f3, 0.7F, 1.0F);
            AL10.alSourcef(var2, 4106, var1.getVolume() * f3);
        }
    }

    public static float[] scanEnclosure(boolean var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        ClientWorld clientworld = minecraftclient.world;
        if (clientplayerentity != null && clientworld != null) {
            BlockPos blockpos = clientplayerentity.getBlockPos();
            int i = var0 ? 3 : 5;
            int j = var0 ? 2 : 3;
            int k = 0;
            int l = 0;

            for (int i1 = -i; i1 <= i; i1++) {
                for (int j1 = -j; j1 <= j; j1++) {
                    for (int k1 = -i; k1 <= i; k1++) {
                        l++;
                        if (!clientworld.getBlockState(blockpos.add(i1, j1, k1)).isReplaceable()) {
                            k++;
                        }
                    }
                }
            }

            float f2 = l > 0 ? (float)k / (float)l : 0.0F;
            float f3 = MathHelper.clamp(f2 * 2.0F, 0.0F, 1.5F);
            float f4 = MathHelper.clamp(f2 * 1.5F, 0.0F, 1.0F);
            float f = MathHelper.clamp(1.0F - f2 * 0.3F, 0.5F, 1.0F);
            float f1 = MathHelper.clamp(1.0F - f2 * 0.5F, 0.3F, 1.0F);
            if (clientplayerentity.isSubmergedInWater()) {
                f3 *= 0.3F;
                f4 *= 0.5F;
                f *= 0.6F;
                f1 *= 0.4F;
            }

            if (clientplayerentity.isInLava()) {
                f3 *= 0.2F;
                f4 *= 0.3F;
                f *= 0.5F;
                f1 *= 0.3F;
            }

            return new float[]{f3, f4, f, f1};
        } else {
            return new float[]{0.0F, 0.0F, 1.0F, 1.0F};
        }
    }

    public void injectAllSources(SoundSystem var1) {
        if ((this.active || this.isBassBoostActive()) && this.flag2 && var1 != null) {
            Map<?, SourceManager> map = ((SoundSystemAccessor)var1).getSources();
            if (map != null && !map.isEmpty()) {
                for (SourceManager sourcemanager : map.values()) {
                    try {
                        sourcemanager.run(var1x -> this.injectToSource(null, ((SourceAccessor)var1x).getPointer()));
                    } catch (Exception var6) {
                    }
                }
            }
        }
    }

    private void priv_htc() {
        try {
            ALCapabilities alcapabilities = AL.getCapabilities();
            if (alcapabilities == null || !alcapabilities.ALC_EXT_EFX) {
                this.flag2 = false;
                return;
            }

            this.flag2 = true;
            this.intValue = EXTEfx.alGenEffects();
            if (AL10.alGetError() != 0) {
                this.flag2 = false;
                return;
            }

            EXTEfx.alEffecti(this.intValue, 32769, 1);
            this.intValue2 = EXTEfx.alGenAuxiliaryEffectSlots();
            if (AL10.alGetError() != 0) {
                this.flag2 = false;
                return;
            }

            this.intValue3 = EXTEfx.alGenFilters();
            if (AL10.alGetError() != 0) {
                this.flag2 = false;
                return;
            }

            EXTEfx.alFilteri(this.intValue3, 32769, 1);
            this.intValue4 = EXTEfx.alGenFilters();
            if (AL10.alGetError() != 0) {
                this.flag2 = false;
                return;
            }

            EXTEfx.alFilteri(this.intValue4, 32769, 1);
        } catch (Exception var2) {
            this.flag2 = false;
        }
    }

    public void cleanup() {
        try {
            if (this.intValue != -1) {
                EXTEfx.alDeleteEffects(this.intValue);
                this.intValue = -1;
            }

            if (this.intValue2 != -1) {
                EXTEfx.alDeleteAuxiliaryEffectSlots(this.intValue2);
                this.intValue2 = -1;
            }

            if (this.intValue3 != -1) {
                EXTEfx.alDeleteFilters(this.intValue3);
                this.intValue3 = -1;
            }

            if (this.intValue4 != -1) {
                EXTEfx.alDeleteFilters(this.intValue4);
                this.intValue4 = -1;
            }
        } catch (Exception var2) {
        }

        this.flag = false;
    }

    private static float priv_ktc(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * var2;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_fr {
        public float density = 1.0F;
        public float diffusion = 1.0F;
        public float gain = 0.32F;
        public float gainHF = 0.89F;
        public float decayTime = 1.49F;
        public float decayHFRatio = 0.83F;
        public float reflectionsGain = 0.05F;
        public float reflectionsDelay = 0.007F;
        public float lateReverbGain = 1.26F;
        public float lateReverbDelay = 0.011F;
        public float airAbsorptionGainHF = 0.994F;
        public float roomRolloffFactor = 0.0F;

        public void clampParameters() {
            this.density = MathHelper.clamp(this.density, 0.0F, 1.0F);
            this.diffusion = MathHelper.clamp(this.diffusion, 0.0F, 1.0F);
            this.gain = MathHelper.clamp(this.gain, 0.0F, 1.0F);
            this.gainHF = MathHelper.clamp(this.gainHF, 0.0F, 1.0F);
            this.decayTime = MathHelper.clamp(this.decayTime, 0.1F, 20.0F);
            this.decayHFRatio = MathHelper.clamp(this.decayHFRatio, 0.1F, 2.0F);
            this.reflectionsGain = MathHelper.clamp(this.reflectionsGain, 0.0F, 3.16F);
            this.reflectionsDelay = MathHelper.clamp(this.reflectionsDelay, 0.0F, 0.3F);
            this.lateReverbGain = MathHelper.clamp(this.lateReverbGain, 0.0F, 10.0F);
            this.lateReverbDelay = MathHelper.clamp(this.lateReverbDelay, 0.0F, 0.1F);
            this.airAbsorptionGainHF = MathHelper.clamp(this.airAbsorptionGainHF, 0.892F, 1.0F);
            this.roomRolloffFactor = Math.max(0.0F, this.roomRolloffFactor);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gj {
        public float gain = 1.0F;
        public float gainHF = 1.0F;

        public void clampParameters() {
            this.gain = MathHelper.clamp(this.gain, 0.0F, 1.0F);
            this.gainHF = MathHelper.clamp(this.gainHF, 0.0F, 1.0F);
        }
    }
}
