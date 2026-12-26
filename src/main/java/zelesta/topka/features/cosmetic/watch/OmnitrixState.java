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
    private static final long MIN_VALUE = Long.MIN_VALUE;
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
    private final List<SkinCosmetic> all = SkinCosmetic.ALL;
    private OmnitrixState.Mode_fx modeFx = OmnitrixState.Mode_fx.CLOSED;
    private long minValue;
    private long minValue2;
    private long lastTime;
    private long minValue3 = Long.MIN_VALUE;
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
        this.minValue3 = Long.MIN_VALUE;
        this.flag = false;
    }

    public void update() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || !CosmeticsManager.skinWheelEnabled()) {
            this.reset();
        } else if (client.currentScreen != null && this.acceptsInput()) {
            this.close();
        } else if (this.modeFx == OmnitrixState.Mode_fx.OPEN && Util.getMeasuringTimeMs() - this.minValue2 > 7000L) {
            this.close();
        }
    }

    public void close() {
        if (this.modeFx != OmnitrixState.Mode_fx.CLOSED && this.modeFx != OmnitrixState.Mode_fx.CLOSING) {
            this.setState(OmnitrixState.Mode_fx.CLOSING);
        }
    }

    public void advance() {
        long now = Util.getMeasuringTimeMs();
        float elapsed = this.lastTime == 0L ? 0.0F : Math.min((float)(now - this.lastTime), 120.0F);
        this.lastTime = now;
        long elapsed2 = now - this.minValue;
        switch (this.modeFx) {
            case CLOSED:
                this.openAmount = 0.0F;
                break;
            case OPENING:
                this.openAmount = WatchArmPose.raise(elapsed2, 500L);
                if (elapsed2 >= 500L) {
                    this.setState(OmnitrixState.Mode_fx.OPEN);
                    this.openAmount = 1.0F;
                }
                break;
            case OPEN:
                this.openAmount = 1.0F;
                break;
            case ACTIVATING:
                this.openAmount = 1.0F;
                if (!this.flag && elapsed2 >= 400L) {
                    this.transform();
                }

                if (elapsed2 >= 1000L) {
                    this.setState(OmnitrixState.Mode_fx.CLOSING);
                }
                break;
            case CLOSING:
                this.openAmount = 1.0F - WatchArmPose.retract(elapsed2, 500L);
                if (elapsed2 >= 500L) {
                    this.modeFx = OmnitrixState.Mode_fx.CLOSED;
                    this.openAmount = 0.0F;
                }
        }

        this.floatValue2 = this.floatValue2 + (this.floatValue - this.floatValue2) * (1.0F - (float)Math.exp((double)(-elapsed * 0.014F)));
    }

    public boolean isActive() {
        return this.modeFx != OmnitrixState.Mode_fx.CLOSED;
    }

    public void renderLabel() {
        float openAmount = this.openAmount;
        if (!(openAmount <= 0.0F) && CosmeticsManager.skinWheelEnabled()) {
            MinecraftClient client = MinecraftClient.getInstance();
            float f1 = 2.0F / (float)client.getWindow().getScaleFactor();
            float f2 = (float)client.getWindow().getScaledWidth() / f1;
            float f3 = (float)client.getWindow().getScaledHeight() / f1;
            Font font = FontRegistry.sf_bold;
            String selectedLabel = this.selectedLabel();
            float width = font.getWidth(selectedLabel, 10.0F) + 12.0F;
            float height = font.getHeight(10.0F) + 7.0F;
            float x = (f2 - width) / 2.0F;
            float y = f3 * 0.6F;
            Draw.rect(x, y, width, height, ColorUtil.reAlphaInt(0, Math.round(114.75F * openAmount)), 3.0F);
            font.draw(selectedLabel, x + 6.0F, y + 3.5F, 10.0F, ColorUtil.reAlphaInt(16777215, Math.round(255.0F * openAmount)));
        }
    }

    private boolean beginActivation() {
        if (!this.acceptsInput()) {
            return false;
        } else {
            this.flag = false;
            this.setState(OmnitrixState.Mode_fx.ACTIVATING);
            return true;
        }
    }

    private void transform() {
        this.flag = true;
        SkinCosmetic selectedSkin = this.selectedSkin();
        if (selectedSkin == null) {
            CosmeticsManager.unequip(CosmeticSlot.SKINS);
        } else {
            CosmeticsManager.equip(selectedSkin);
        }

        playSound("watch.arm_close", 0.5F, 1.0F);
        playSound(selectedSkin == null ? "watch.detransform" : "watch.transform", 0.55F, 1.0F);
    }

    public float openAmount() {
        return this.openAmount;
    }

    private static void playSound(String text, float var1, float var2) {
        CosmeticSounds.play(text, var1, var2);
    }

    private boolean scroll(double var1) {
        if (var1 != 0.0 && this.acceptsInput() && !this.all.isEmpty()) {
            int spinDirection = var1 > 0.0 ? -1 : 1;
            this.intValue2 = this.intValue;
            this.intValue = Math.floorMod(this.intValue + spinDirection, this.all.size() + 1);
            this.spinDirection = spinDirection;
            this.floatValue += 90.0F * (float)spinDirection;
            this.minValue3 = Util.getMeasuringTimeMs();
            this.minValue2 = this.minValue3;
            return true;
        } else {
            return false;
        }
    }

    public float dialAngle() {
        return this.floatValue2 - this.pressProgress() * 8.0F * (float)this.spinDirection;
    }

    private void onKeyPressed() {
        if (this.modeFx == OmnitrixState.Mode_fx.CLOSED || this.modeFx == OmnitrixState.Mode_fx.CLOSING) {
            this.open();
        } else if (this.acceptsInput()) {
            this.close();
        }
    }

    private void syncSelection() {
        SkinCosmetic skinCosmetic = CosmeticsManager.equipped(CosmeticSlot.SKINS);
        this.intValue = skinCosmetic == null ? 0 : this.all.indexOf(skinCosmetic) + 1;
    }

    public boolean onScroll(double var1) {
        if (CosmeticsManager.skinWheelEnabled() && this.acceptsInput() && MinecraftClient.getInstance().currentScreen == null) {
            if (this.scroll(var1)) {
                this.intValue3 = (this.intValue3 + 1) % 4;
                playSound("watch.cycle_" + (this.intValue3 + 1), 0.6F, var1 > 0.0 ? 1.06F : 0.94F);
            }

            return true;
        } else {
            return false;
        }
    }

    private void open() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            this.syncSelection();
            this.intValue2 = this.intValue;
            this.minValue3 = Long.MIN_VALUE;
            this.setState(OmnitrixState.Mode_fx.OPENING);
        }
    }

    private void setState(OmnitrixState.Mode_fx mode) {
        this.modeFx = mode;
        this.minValue = Util.getMeasuringTimeMs();
        this.minValue2 = this.minValue;
    }

    private SkinCosmetic skinAt(int var1) {
        int i = var1 - 1;
        return i >= 0 && i < this.all.size() ? this.all.get(i) : null;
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
            long elapsed = Util.getMeasuringTimeMs() - this.minValue;
            return elapsed >= 400L ? 1.0F : WatchArmPose.ease(elapsed, 400L);
        }
    }

    public float flashAmount() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            return 0.0F;
        } else {
            long elapsed = Util.getMeasuringTimeMs() - this.minValue;
            if (elapsed < 400L) {
                return 0.0F;
            } else {
                long elapsed2 = elapsed - 400L;
                if (elapsed2 < 180L) {
                    return WatchArmPose.ease(elapsed2, 180L);
                } else {
                    long elapsed3 = elapsed2 - 180L;
                    return elapsed3 >= 420L ? 0.0F : 1.0F - WatchArmPose.ease(elapsed3, 420L);
                }
            }
        }
    }

    public float swapProgress() {
        if (this.minValue3 == Long.MIN_VALUE) {
            return 1.0F;
        } else {
            long elapsed = Util.getMeasuringTimeMs() - this.minValue3;
            return elapsed >= 240L ? 1.0F : WatchArmPose.ease(elapsed, 240L);
        }
    }

    public SkinCosmetic selectedSkin() {
        return this.skinAt(this.intValue);
    }

    public String selectedLabel() {
        SkinCosmetic selectedSkin = this.selectedSkin();
        return selectedSkin == null ? "Default" : selectedSkin.displayName();
    }

    public int spinDirection() {
        return this.spinDirection;
    }

    public float chargeProgress() {
        if (this.modeFx != OmnitrixState.Mode_fx.ACTIVATING) {
            return 0.0F;
        } else {
            long elapsed = Util.getMeasuringTimeMs() - this.minValue;
            return elapsed < 400L ? 0.0F : WatchArmPose.ease(elapsed - 400L, 180L);
        }
    }

    public static boolean rendersHands() {
        return CosmeticsManager.skinWheelEnabled() && INSTANCE.isActive();
    }

    public void onKey(int var1) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (CosmeticsManager.skinWheelEnabled() && client.currentScreen == null && client.player != null) {
            int skinWheelKey = CosmeticsManager.skinWheelKey();
            if (skinWheelKey != -1 && var1 == skinWheelKey) {
                boolean flagx = !this.acceptsInput();
                this.onKeyPressed();
                playSound(flagx ? "watch.arm_open" : "watch.arm_close", flagx ? 0.5F : 0.45F, 1.0F);
                playSound(flagx ? "watch.activate" : "watch.deactivate", flagx ? 0.5F : 0.45F, 1.0F);
            } else if (this.acceptsInput()) {
                if (var1 == 0) {
                    if (this.beginActivation()) {
                        playSound("watch.arm_open", 0.5F, 1.0F);
                    }
                } else if (var1 == 1) {
                    this.close();
                    playSound("watch.arm_close", 0.45F, 1.0F);
                    playSound("watch.deactivate", 0.45F, 1.0F);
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
