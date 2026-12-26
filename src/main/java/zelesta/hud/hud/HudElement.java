package zelesta.hud.hud;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.hud.module.setting.HudSetting;

@Environment(EnvType.CLIENT)
public abstract class HudElement extends HudModule {
    private static final String ZELESTA_HUD_STYLE = "zelesta.hud.style";
    private static final double DOUBLE_VALUE = 8192.0;
    private static final String ZELESTA_HUD_PLACEMENT = "zelesta.hud.placement";
    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 3.0F;
    private final HudModeSetting<HudAnchor> resetPosition;
    private final HudNumberSetting hudNumberSetting;
    private final HudNumberSetting hudNumberSetting2;
    private final HudNumberSetting scale;
    public final Spring presence = new Spring(0.0, 0.28, 1.0);
    public final Spring animatedWidth = new Spring(0.0, 0.34, 0.9);
    public final Spring animatedHeight = new Spring(0.0, 0.34, 0.9);
    public final Spring animatedX = new Spring(0.0, 0.34, 0.9);
    public final Spring animatedY = new Spring(0.0, 0.34, 0.9);
    public final Spring animatedScale = new Spring(1.0, 0.34, 0.9);
    public final Spring lift = new Spring(0.0, 0.3, 0.58);
    private final Spring spring = new Spring(1.0, 0.24, 1.0);
    private boolean flag;
    private boolean flag2;
    public final Spring dim = new Spring(0.0, 0.3, 0.9);
    public final Spring pushX = new Spring(0.0, 0.36, 0.92);
    public final Spring pushY = new Spring(0.0, 0.36, 0.92);
    public int pushSide;
    public float homeX;
    public float homeY;
    public float drawnScale = 1.0F;
    public float drawnScaleFactor = 1.0F;
    public boolean measured;
    public boolean placed;
    public boolean justEnabled;
    public final float[] bounds = new float[4];
    public float innerWidth;
    public float contentHeight;
    public float restingContentHeight;
    public float smallestContentHeight;
    private PieceLayout pieceLayout;
    private int settingCount;
    private int settingCount2 = -1;
    private boolean customPosition = false;

    public final void markMotion() {
        this.flag2 = true;
    }

    public final float crispness() {
        return Math.clamp(this.spring.getFloat(), 0.0F, 1.0F);
    }

    public final void place(HudAnchor hudAnchor, float var2, float var3) {
        this.customPosition = true;
        this.resetPosition.setter(hudAnchor);
        this.hudNumberSetting.setter(Double.valueOf((double)var2));
        this.hudNumberSetting2.setter(Double.valueOf((double)var3));
    }

    public HudElement(String text, boolean enabledByDefault, HudAnchor hudAnchor, float defaultValue, float defaultValue2) {
        super(text, Category.HUD, enabledByDefault);
        this.section("placement_hud", 57633);
        this.scale = this.add(new HudNumberSetting("scale", 100.0, 50.0, 300.0, 1.0, "zelesta.unit.percent")).translatedAs("zelesta.hud.style");
        this.add(new HudButtonSetting("reset_position", 57672, () -> {
            this.resetPlacement();
            this.setScale(1.0F);
        })).translatedAs("zelesta.hud.placement");
        this.resetPosition = this.add(new HudModeSetting<>("anchor", hudAnchor)).visibleWhen(() -> false);
        this.hudNumberSetting = this.add(new HudNumberSetting("x", (double)defaultValue, -8192.0, 8192.0, 0.5, "")).visibleWhen(() -> false);
        this.hudNumberSetting2 = this.add(new HudNumberSetting("y", (double)defaultValue2, -8192.0, 8192.0, 0.5, "")).visibleWhen(() -> false);
        this.section("");
        this.settingCount = this.settings().size();
    }

    public final float x() {
        return this.hudNumberSetting.floatValue();
    }

    public final float[] bounds() {
        return this.bounds;
    }

    public final HudAnchor anchor() {
        return this.resetPosition.get();
    }

    public final float y() {
        return this.hudNumberSetting2.floatValue();
    }

    public final float scaleFactor() {
        return this.scale.floatValue() / 100.0F;
    }

    public final void setScale(float scale) {
        this.scale.setter(Double.valueOf((double)Math.round(Math.clamp(scale, 0.5F, 3.0F) * 100.0F)));
    }

    public final boolean shadow() {
        return true;
    }

    public HudElement.Background defaultBackground() {
        return HudElement.Background.GLASS;
    }

    public final void setCustomPosition(boolean customPosition) {
        this.customPosition = customPosition;
    }

    public float defaultRoundness() {
        return 0.45F;
    }

    public abstract void render(HudContext context, float innerWidth, float contentHeight);

    @Override
    public void onRegistered() {
        this.settingCount2 = this.settings().size();
    }

    public final int backgroundColor() {
        return -1072425960;
    }

    public final void clearPush() {
        this.pushX.snap(0.0);
        this.pushY.snap(0.0);
        this.pushSide = 0;
    }

    public boolean popsIn() {
        return true;
    }

    public abstract Measure measure(HudContext context);

    public final boolean reshaping() {
        return isMoving(this.animatedX)
            || isMoving(this.animatedY)
            || isMoving(this.animatedWidth)
            || isMoving(this.animatedHeight)
            || isMoving(this.animatedScale);
    }

    public final void rollMotion() {
        this.flag = this.flag2;
        this.flag2 = false;
        if (!this.flag && !this.settling()) {
            this.spring.setOwner(1.0);
        } else {
            this.spring.snap(0.0);
        }
    }

    public final void finishPieces(PieceLayout pieceLayout) {
        this.section("");
        this.pieceLayout = pieceLayout;
    }

    public final void resetPlacement() {
        this.customPosition = false;
        this.resetPosition.clearCurrent();
        this.hudNumberSetting.clearCurrent();
        this.hudNumberSetting2.clearCurrent();
    }

    @Override
    public void onConfigLoaded() {
        super.onConfigLoaded();
        this.placed = false;
        this.measured = false;
        this.restingContentHeight = 0.0F;
        this.smallestContentHeight = 0.0F;
    }

    public final boolean isCustomPosition() {
        return this.customPosition;
    }

    public final HudElement.Background background() {
        return this.defaultBackground();
    }

    public final void kick(double var1) {
        if (Math.abs(this.lift.velocity()) < Math.abs(var1) * 0.5) {
            this.lift.push(var1);
        }
    }

    public float minimumStackHeight() {
        return 1.0F;
    }

    public float[] trackedPosition(HudContext context, float bound, float bound2, float width, float scaledWindowHeight) {
        return null;
    }

    public boolean drawsBackground() {
        return true;
    }

    public final float displayScale(float alpha) {
        return this.popScale(alpha);
    }

    public boolean hasEnoughInfo(HudContext context) {
        return true;
    }

    public final void addPiece(HudSetting<?> hudSetting) {
        this.add(hudSetting);
    }

    public final PieceLayout pieceLayout() {
        return this.pieceLayout;
    }

    public final List<HudSetting<?>> ownSettings() {
        List settings = this.settings();
        return settings.subList(Math.min(this.settingCount, settings.size()), this.settingCount2 < 0 ? settings.size() : this.settingCount2);
    }

    public final void snapPosition(float bound, float bound2) {
        this.animatedX.snap((double)bound);
        this.animatedY.snap((double)bound2);
    }

    public final float roundness() {
        return this.defaultRoundness();
    }

    public final PieceLayout.Pieces pieces() {
        this.section("layout", 58010);
        return new PieceLayout.Pieces(this);
    }

    private static boolean isMoving(Spring spring) {
        return Math.abs(spring.velocity()) > 0.02 || Math.abs(spring.get() - spring.owner()) > 0.01;
    }

    public final boolean settling() {
        return this.reshaping() || isMoving(this.pushX) || isMoving(this.pushY) || isMoving(this.lift) || this.presence.getFloat() < 0.995F;
    }

    public float popScale(float alpha) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    public static enum Background {
        GLASS,
        SOLID,
        NONE;
    }
}
