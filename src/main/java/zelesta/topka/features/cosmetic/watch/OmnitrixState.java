package zelesta.topka.features.cosmetic.watch;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.client.MinecraftClient;
import zelesta.topka.features.cosmetic.CosmeticSlot;
import zelesta.topka.features.cosmetic.CosmeticSounds;
import zelesta.topka.features.cosmetic.CosmeticsManager;
import zelesta.topka.features.cosmetic.SkinCosmetic;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class OmnitrixState {
    public static final OmnitrixState INSTANCE = new OmnitrixState();
    private static final long LONG_VALUE = 500L;
    private static final long LONG_VALUE_2 = 500L;
    private static final long LONG_VALUE_3 = 400L;
    private static final long LONG_VALUE_4 = 180L;
    private static final long LONG_VALUE_5 = 420L;
    private static final long LONG_VALUE_6 = 1000L;
    private static final long LONG_VALUE_7 = 240L;
    private static final long LONG_VALUE_8 = 7000L;
    private static final long LONG_VALUE_9 = Long.MIN_VALUE;
    private static final float FLOAT_VALUE = 90.0F;
    private static final float FLOAT_VALUE_2 = 0.014F;
    private static final float FLOAT_VALUE_3 = 120.0F;
    private static final float FLOAT_VALUE_4 = 8.0F;
    private static final String DEFAULT_VALUE = "Default";
    private static final float FLOAT_VALUE_5 = 0.5F;
    private static final float FLOAT_VALUE_6 = 0.45F;
    private static final float FLOAT_VALUE_7 = 0.6F;
    private static final float FLOAT_VALUE_8 = 0.55F;
    private static final float FLOAT_VALUE_9 = 1.06F;
    private static final float FLOAT_VALUE_10 = 0.94F;
    private static final int INT_VALUE = 4;
    private static final float FLOAT_VALUE_11 = 10.0F;
    private static final float FLOAT_VALUE_12 = 6.0F;
    private static final float FLOAT_VALUE_13 = 3.5F;
    private static final float FLOAT_VALUE_14 = 0.6F;
    private static final float FLOAT_VALUE_15 = 0.45F;
    private static final float FLOAT_VALUE_16 = 3.0F;
    private final List<SkinCosmetic> list = SkinCosmetic.ALL;
    private OmnitrixState.Mode_fx modeFx = OmnitrixState.Mode_fx.CLOSED;
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4 = Long.MIN_VALUE;
    private int intValue;
    private int intValue2;
    private int spinDirection = 1;
    private int intValue3;
    private float floatValue;
    private float floatValue2;
    private float openAmount;
    private boolean flag;

    private OmnitrixState() {
    }

    public void reset() {
        this.modeFx = OmnitrixState.Mode_fx.CLOSED;
        this.openAmount = 0.0F;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
        this.longValue4 = Long.MIN_VALUE;
        this.flag = false;
    }

    public void update() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player == null || minecraftclient.world == null || !CosmeticsManager.skinWheelEnabled()) {
            this.reset();
        } else if (minecraftclient.currentScreen != null && this.acceptsInput()) {
            this.close();
        } else if (this.modeFx == OmnitrixState.Mode_fx.OPEN && Util.getMeasuringTimeMs() - this.longValue2 > 7000L) {
            this.close();
        }
    }

    public void close() {
        if (this.modeFx != OmnitrixState.Mode_fx.CLOSED && this.modeFx != OmnitrixState.Mode_fx.CLOSING) {
            this.priv_uca(OmnitrixState.Mode_fx.CLOSING);
        }
    }

    public void advance() {
        long i = Util.getMeasuringTimeMs();
        float f = this.longValue3 == 0L ? 0.0F : Math.min((float)(i - this.longValue3), 120.0F);
        this.longValue3 = i;
        long j = i - this.longValue;
        switch (this.modeFx) {
            case CLOSED:
                this.openAmount = 0.0F;
                break;
            case OPENING:
                this.openAmount = WatchArmPose.raise(j, 500L);
                if (j >= 500L) {
                    this.priv_uca(OmnitrixState.Mode_fx.OPEN);
                    this.openAmount = 1.0F;
                }
                break;
            case OPEN:
                this.openAmount = 1.0F;
                break;
            case ACTIVATING:
                this.openAmount = 1.0F;
                if (!this.flag && j >= 400L) {
                    this.priv_oca();
                }

                if (j >= 1000L) {
                    this.priv_uca(OmnitrixState.Mode_fx.CLOSING);
                }
                break;
            case CLOSING:
                this.openAmount = 1.0F - WatchArmPose.retract(j, 500L);
                if (j >= 500L) {
                    this.modeFx = OmnitrixState.Mode_fx.CLOSED;
                    this.openAmount = 0.0F;
                }
        }

        this.floatValue2 = this.floatValue2 + (this.floatValue - this.floatValue2) * (1.0F - (float)Math.exp((double)(-f * 0.014F)));
    }

    public boolean isActive() {
        return this.modeFx != OmnitrixState.Mode_fx.CLOSED;
    }

    public void renderLabel() {
        float f = this.openAmount;
        if (!(f <= 0.0F) && CosmeticsManager.skinWheelEnabled()) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            float f1 = 2.0F / (float)minecraftclient.getWindow().getScaleFactor();
            float f2 = (float)minecraftclient.getWindow().getScaledWidth() / f1;
            float f3 = (float)minecraftclient.getWindow().getScaledHeight() / f1;
            Font font = FontRegistry.sf_bold;
            String s = this.selectedLabel();
            float f4 = font.getWidth(s, 10.0F) + 12.0F;
            float f5 = font.getHeight(10.0F) + 7.0F;
            float f6 = (f2 - f4) / 2.0F;
            float f7 = f3 * 0.6F;
            Draw.rect(f6, f7, f4, f5, ColorUtil.reAlphaInt(0, Math.round(114.75F * f)), 3.0F);
            font.draw(s, f6 + 6.0F, f7 + 3.5F, 10.0F, ColorUtil.reAlphaInt(16777215, Math.round(255.0F * f)));
        }
    }

    private boolean priv_eca() {
        if (!this.acceptsInput()) {
            return false;
        } else {
            this.flag = false;
            this.priv_uca(OmnitrixState.Mode_fx.ACTIVATING);
            return true;
        }
    }

    private void priv_oca() {
        this.flag = true;
        SkinCosmetic skincosmetic = this.selectedSkin();
        if (skincosmetic == null) {
            CosmeticsManager.unequip(CosmeticSlot.SKINS);
        } else {
            CosmeticsManager.equip(skincosmetic);
        }

        priv_gca("watch.arm_close", 0.5F, 1.0F);
        priv_gca(skincosmetic == null ? "watch.detransform" : "watch.transform", 0.55F, 1.0F);
    }

    public float openAmount() {
        return this.openAmount;
    }

    private static void priv_gca(String var0, float var1, float var2) {
        CosmeticSounds.play(var0, var1, var2);
    }

    private boolean priv_xca(double var1) {
        if (var1 != 0.0 && this.acceptsInput() && !this.list.isEmpty()) {
            int i = var1 > 0.0 ? -1 : 1;
            this.intValue2 = this.intValue;
            this.intValue = Math.floorMod(this.intValue + i, this.list.size() + 1);
            this.spinDirection = i;
            this.floatValue += 90.0F * (float)i;
            this.longValue4 = Util.getMeasuringTimeMs();
            this.longValue2 = this.longValue4;
            return true;
        } else {
            return false;
        }
    }

    public float dialAngle() {
        return this.floatValue2 - this.pressProgress() * 8.0F * (float)this.spinDirection;
    }

    private void priv_zca() {
        if (this.modeFx == OmnitrixState.Mode_fx.CLOSED || this.modeFx == OmnitrixState.Mode_fx.CLOSING) {
            this.priv_sca();
        } else if (this.acceptsInput()) {
            this.close();
        }
    }

    private void priv_vca() {
        SkinCosmetic skincosmetic = CosmeticsManager.equipped(CosmeticSlot.SKINS);
        this.intValue = skincosmetic == null ? 0 : this.list.indexOf(skincosmetic) + 1;
    }

    public boolean onScroll(double var1) {
        if (CosmeticsManager.skinWheelEnabled() && this.acceptsInput() && MinecraftClient.getInstance().currentScreen == null) {
            if (this.priv_xca(var1)) {
                this.intValue3 = (this.intValue3 + 1) % 4;
                priv_gca("watch.cycle_" + (this.intValue3 + 1), 0.6F, var1 > 0.0 ? 1.06F : 0.94F);
            }

            return true;
        } else {
            return false;
        }
    }

    private void priv_sca() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            this.priv_vca();
            this.intValue2 = this.intValue;
            this.longValue4 = Long.MIN_VALUE;
            this.priv_uca(OmnitrixState.Mode_fx.OPENING);
        }
    }

    private void priv_uca(OmnitrixState.Mode_fx var1) {
        this.modeFx = var1;
        this.longValue = Util.getMeasuringTimeMs();
        this.longValue2 = this.longValue;
    }

    private SkinCosmetic priv_ica(int var1) {
        int i = var1 - 1;
        return i >= 0 && i < this.list.size() ? this.list.get(i) : null;
    }

    public static boolean blocksInteraction() {
        return CosmeticsManager.skinWheelEnabled() && INSTANCE.modeFx != OmnitrixState.Mode_fx.CLOSED && INSTANCE.modeFx != OmnitrixState.Mode_fx.CLOSING;
    }

    public boolean acceptsInput() {
        return this.modeFx == OmnitrixState.Mode_fx.OPENING || this.modeFx == OmnitrixState.Mode_fx.OPEN;
    }

    public float pressProgress() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            return 0.0F;
        } else {
            long i = Util.getMeasuringTimeMs() - this.longValue;
            return i >= 400L ? 1.0F : WatchArmPose.ease(i, 400L);
        }
    }

    public float flashAmount() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            return 0.0F;
        } else {
            long i = Util.getMeasuringTimeMs() - this.longValue;
            if (i < 400L) {
                return 0.0F;
            } else {
                long j = i - 400L;
                if (j < 180L) {
                    return WatchArmPose.ease(j, 180L);
                } else {
                    long k = j - 180L;
                    return k >= 420L ? 0.0F : 1.0F - WatchArmPose.ease(k, 420L);
                }
            }
        }
    }

    public float swapProgress() {
        if (this.longValue4 == Long.MIN_VALUE) {
            return 1.0F;
        } else {
            long i = Util.getMeasuringTimeMs() - this.longValue4;
            return i >= 240L ? 1.0F : WatchArmPose.ease(i, 240L);
        }
    }

    public SkinCosmetic selectedSkin() {
        return this.priv_ica(this.intValue);
    }

    public String selectedLabel() {
        SkinCosmetic skincosmetic = this.selectedSkin();
        return skincosmetic == null ? "Default" : skincosmetic.displayName();
    }

    public int spinDirection() {
        return this.spinDirection;
    }

    public float chargeProgress() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            return 0.0F;
        } else {
            long i = Util.getMeasuringTimeMs() - this.longValue;
            return i < 400L ? 0.0F : WatchArmPose.ease(i - 400L, 180L);
        }
    }

    public static boolean rendersHands() {
        return CosmeticsManager.skinWheelEnabled() && INSTANCE.isActive();
    }

    public void onKey(int var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (CosmeticsManager.skinWheelEnabled() && minecraftclient.currentScreen == null && minecraftclient.player != null) {
            int i = CosmeticsManager.skinWheelKey();
            if (i != -1 && var1 == i) {
                boolean flagx = !this.acceptsInput();
                this.priv_zca();
                priv_gca(flagx ? "watch.arm_open" : "watch.arm_close", flagx ? 0.5F : 0.45F, 1.0F);
                priv_gca(flagx ? "watch.activate" : "watch.deactivate", flagx ? 0.5F : 0.45F, 1.0F);
            } else if (this.acceptsInput()) {
                if (var1 == 0) {
                    if (this.priv_eca()) {
                        priv_gca("watch.arm_open", 0.5F, 1.0F);
                    }
                } else if (var1 == 1) {
                    this.close();
                    priv_gca("watch.arm_close", 0.45F, 1.0F);
                    priv_gca("watch.deactivate", 0.45F, 1.0F);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_fx {
        CLOSED,
        OPENING,
        OPEN,
        ACTIVATING,
        CLOSING;
    }
}
