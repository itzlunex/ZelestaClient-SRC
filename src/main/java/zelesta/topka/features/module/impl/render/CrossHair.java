package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import org.joml.Matrix3x2fStack;
import zelesta.hud.hud.TargetTracker;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudDraw;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.GridSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Cross Hair",
    desc = "Custom crosshair",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class CrossHair extends Module {
    public static final int GRID_SIZE = 21;
    public ModeSetting type = new ModeSetting(
        this, "Mode", "Classic", "Circle & Inertia", "Thunder Shuriken", "Spinning Cross", "Dynamic Brackets", "Hitmarker", "Dot", "Custom"
    );
    public final NumberSetting crosshairSize = new NumberSetting(this, "Size", 5.0F, 1.0F, 20.0F, 0.5F).setVisible(this::hasSize);
    public final NumberSetting crosshairThick = new NumberSetting(this, "Thickness", 1.5F, 0.5F, 4.0F, 0.25F)
        .setVisible(() -> this.isProcedural() && !this.type.is("Dot"));
    public final NumberSetting crosshairGap = new NumberSetting(this, "Gap", 2.5F, 0.0F, 15.0F, 0.5F).setVisible(this::hasGap);
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.5F, 0.2F, 5.0F, 0.1F).setVisible(this::isSpinning);
    public final BooleanSetting dynamicGap = new BooleanSetting(this, "Dynamic cooldown", true).setVisible(this::isDynamicCapable);
    public final NumberSetting cooldownStrength = new NumberSetting(this, "Cooldown strength", 8.0F, 1.0F, 20.0F, 1.0F)
        .setVisible(() -> this.isClassic() && this.dynamicGap.getValue());
    public final BooleanSetting inertia = new BooleanSetting(this, "Camera inertia", true).setVisible(this::isCircle);
    public final BooleanSetting tShape = new BooleanSetting(this, "T-Mode", false).setVisible(this::isClassic);
    public final BooleanSetting crosshairOutline = new BooleanSetting(this, "Outline", true).setVisible(this::isProcedural);
    public final BooleanSetting drawCenterDot = new BooleanSetting(this, "Center dot", true).setVisible(() -> this.isProcedural() && !this.type.is("Dot"));
    public final GridSetting grid = new GridSetting(this, "Drawing", 21);
    public final NumberSetting pixelSize = new NumberSetting(this, "Pixel size", 1.0F, 0.5F, 4.0F, 0.5F).setVisible(this::isEditorSettingVisible);
    public final BooleanSetting pixelOutline = new BooleanSetting(this, "Drawing outline", true).setVisible(this::isEditorSettingVisible);
    public final ModeSetting pixelColorMode = new ModeSetting(this, "Color mode", "Theme", "Rainbow", "Custom", "Gradient");
    public final ColorSetting pixelTint = new ColorSetting(this, "Custom color", -1)
        .setVisible(() -> "Custom".equalsIgnoreCase(this.pixelColorMode.getValue()));
    public final ModeSetting gradientMode = new ModeSetting(this, "Gradient mode", "Static", "Animated")
        .setVisible(() -> "Gradient".equalsIgnoreCase(this.pixelColorMode.getValue()));
    public final ColorSetting gradientColor1 = new ColorSetting(this, "Gradient color 1", -65536)
        .setVisible(() -> "Gradient".equalsIgnoreCase(this.pixelColorMode.getValue()));
    public final ColorSetting gradientColor2 = new ColorSetting(this, "Gradient color 2", -16776961)
        .setVisible(() -> "Gradient".equalsIgnoreCase(this.pixelColorMode.getValue()));
    public final NumberSetting gradientSpeed = new NumberSetting(this, "Gradient speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> "Gradient".equalsIgnoreCase(this.pixelColorMode.getValue()) && "Animated".equalsIgnoreCase(this.gradientMode.getValue()));
    public final BooleanSetting targetColorToggle = new BooleanSetting(this, "Hover entity color", true);
    public final ModeSetting targetColorMode = new ModeSetting(this, "Entity color mode", "Theme", "Red", "Rainbow", "Custom", "Gradient")
        .setVisible(this.targetColorToggle::getValue);
    public final ColorSetting targetTint = new ColorSetting(this, "Entity custom color", -65536)
        .setVisible(() -> this.targetColorToggle.getValue() && "Custom".equalsIgnoreCase(this.targetColorMode.getValue()));
    public final ModeSetting targetGradientMode = new ModeSetting(this, "Entity gradient", "Static", "Animated")
        .setVisible(() -> this.targetColorToggle.getValue() && "Gradient".equalsIgnoreCase(this.targetColorMode.getValue()));
    public final ColorSetting targetGradient1 = new ColorSetting(this, "Entity color 1", -65536)
        .setVisible(() -> this.targetColorToggle.getValue() && "Gradient".equalsIgnoreCase(this.targetColorMode.getValue()));
    public final ColorSetting targetGradient2 = new ColorSetting(this, "Entity color 2", -256)
        .setVisible(() -> this.targetColorToggle.getValue() && "Gradient".equalsIgnoreCase(this.targetColorMode.getValue()));
    public final NumberSetting targetGradientSpeed = new NumberSetting(this, "Entity speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(
            () -> this.targetColorToggle.getValue()
                    && "Gradient".equalsIgnoreCase(this.targetColorMode.getValue())
                    && "Animated".equalsIgnoreCase(this.targetGradientMode.getValue())
        );
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(
            () -> "Rainbow".equalsIgnoreCase(this.pixelColorMode.getValue())
                    || this.targetColorToggle.getValue() && "Rainbow".equalsIgnoreCase(this.targetColorMode.getValue())
        );
    public final NumberSetting silaAnim = new NumberSetting(this, "Animation strength on hit", 5.0F, 0.0F, 10.0F, 1.0F)
        .setVisible(this::isEditorSettingVisible);
    public EasedAnimation animation = new EasedAnimation();
    private float floatValue = 0.0F;
    private float floatValue2 = 0.0F;
    private float floatValue3 = 0.0F;
    private long longValue = 0L;
    private float floatValue4;
    private float floatValue5;
    private boolean flag;

    public void drawRect(DrawContext var1, float var2, float var3, float var4, float var5, int var6) {
        if (!(var4 <= 0.0F) && !(var5 <= 0.0F)) {
            float f = (float)mc.getWindow().getScaleFactor();
            float f1 = (float)Math.round(var2 * f) / f;
            float f2 = (float)Math.round(var3 * f) / f;
            float f3 = Math.max(1.0F, (float)Math.round((var2 + var4) * f) - f1 * f) / f;
            float f4 = Math.max(1.0F, (float)Math.round((var3 + var5) * f) - f2 * f) / f;
            HudDraw.fill(var1, f1, f2, f3, f4, Corners.NONE, var6, var6, var6, var6, 1.0F);
        }
    }

    public static CrossHair getInstance() {
        return Modules.get(CrossHair.class);
    }

    public void renderCrosshair(DrawContext var1, float var2) {
        if (mc.player != null && mc.world != null && mc.options.getPerspective().isFirstPerson()) {
            float f = (float)var1.getScaledWindowWidth() / 2.0F;
            float f1 = (float)var1.getScaledWindowHeight() / 2.0F;
            float f2 = this.priv_whp();
            this.priv_lhp(f2, var2);
            String s = this.type.getValue();
            switch (s) {
                case "Classic":
                    this.priv_mhp(var1, f, f1);
                    break;
                case "Circle & Inertia":
                    this.priv_nhp(var1, f, f1, f2, var2);
                    break;
                case "Thunder Shuriken":
                    this.priv_yhp(var1, f, f1);
                    break;
                case "Spinning Cross":
                    this.priv_aahp(var1, f, f1);
                    break;
                case "Dynamic Brackets":
                    this.priv_bbhp(var1, f, f1);
                    break;
                case "Hitmarker":
                    this.priv_bhq(var1, f, f1);
                    break;
                case "Dot":
                    this.priv_thq(var1, f, f1);
                    break;
                case "Custom":
                    this.priv_chq(var1, f, f1);
            }
        }
    }

    public void drawPixelCrosshair(DrawContext var1, float var2, float var3, float var4, float var5) {
        if (!(var5 <= 0.01F)) {
            float f = Math.max(0.5F, this.pixelSize.getValue());
            int i = this.grid.center();
            if (this.pixelOutline.getValue()) {
                int j = ColorUtil.getColor(0, var5 * 0.85F);
                this.priv_hhq(var2, var3, f, i, var4, (var4x, var5x, var6x, var7x) -> this.drawRect(var1, var4x - 0.5F, var5x - 0.5F, f + 1.0F, f + 1.0F, j));
            }

            this.priv_hhq(var2, var3, f, i, var4, (var4x, var5xx, var6x, var7x) -> {
                int k = this.resolvePixelColor(var6x, var7x, var5);
                this.drawRect(var1, var4x, var5xx, f, f, k);
            });
        }
    }

    public boolean isDynamicCapable() {
        return this.type.is("Classic") || this.type.is("Thunder Shuriken") || this.type.is("Spinning Cross") || this.type.is("Dynamic Brackets");
    }

    public boolean isProcedural() {
        return !this.type.is("Custom");
    }

    public void drawBarWithOutline(DrawContext var1, float var2, float var3, float var4, float var5, int var6, boolean var7) {
        if (var7) {
            float f = 0.75F;
            this.drawRect(var1, var2 - f, var3 - f, var4 + f * 2.0F, var5 + f * 2.0F, -301989888);
        }

        this.drawRect(var1, var2, var3, var4, var5, var6);
    }

    public void drawRotatedBar(DrawContext var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
        if (!(var6 <= 0.0F) && !(var7 <= 0.0F)) {
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(var2, var3);
            matrix3x2fstack.rotate(var4);
            HudDraw.fill(var1, var5, -var7 / 2.0F, var6, var7, Corners.NONE, var8, var8, var8, var8, 1.0F);
            matrix3x2fstack.popMatrix();
        }
    }

    public int resolvePixelColor(float var1) {
        return this.resolvePixelColor(this.grid.center(), this.grid.center(), var1);
    }

    public int resolvePixelColor(int var1, int var2, float var3) {
        int i = this.priv_khq(false, var1, var2);
        if (this.targetColorToggle.getValue() && this.floatValue2 > 0.01F) {
            i = ColorUtil.interpolateColor(i, this.priv_khq(true, var1, var2), this.floatValue2);
        }

        return ColorUtil.replAlpha(i, var3);
    }

    public int resolveColor() {
        return this.resolvePixelColor(1.0F);
    }

    private void priv_ahq(DrawContext var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, boolean var9) {
        float f = var6 > 0 ? var2 : var2 - var4;
        float f1 = var7 > 0 ? var3 : var3 - var5;
        float f2 = var6 > 0 ? var2 : var2 - var5;
        float f3 = var7 > 0 ? var3 : var3 - var4;
        if (var9) {
            float f4 = 0.75F;
            this.drawRect(var1, f - f4, f1 - f4, var4 + f4 * 2.0F, var5 + f4 * 2.0F, -301989888);
            this.drawRect(var1, f2 - f4, f3 - f4, var5 + f4 * 2.0F, var4 + f4 * 2.0F, -301989888);
        }

        this.drawRect(var1, f, f1, var4, var5, var8);
        this.drawRect(var1, f2, f3, var5, var4, var8);
    }

    public void drawRotatedBarWithOutline(DrawContext var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, boolean var9) {
        if (var9) {
            float f = 0.75F;
            this.drawRotatedBar(var1, var2, var3, var4, var5 - f, var6 + f * 2.0F, var7 + f * 2.0F, -301989888);
        }

        this.drawRotatedBar(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    public boolean isEditorSettingVisible() {
        return this.isDrawing();
    }

    private void priv_bbhp(DrawContext var1, float var2, float var3) {
        ClientPlayerEntity clientplayerentity = mc.player;
        float f = clientplayerentity != null ? (float)clientplayerentity.getVelocity().horizontalLength() : 0.0F;
        float f1 = this.dynamicGap.getValue() ? this.floatValue * 8.0F + Math.min(6.0F, f * 18.0F) : 0.0F;
        float f2 = Math.max(4.0F, this.crosshairSize.getValue()) + f1;
        float f3 = Math.max(3.0F, this.crosshairSize.getValue() * 0.65F);
        float f4 = Math.max(1.0F, this.crosshairThick.getValue());
        int i = this.resolveColor();
        boolean flagx = this.crosshairOutline.getValue();
        this.priv_ahq(var1, var2 - f2, var3 - f2, f3, f4, 1, 1, i, flagx);
        this.priv_ahq(var1, var2 + f2, var3 - f2, f3, f4, -1, 1, i, flagx);
        this.priv_ahq(var1, var2 - f2, var3 + f2, f3, f4, 1, -1, i, flagx);
        this.priv_ahq(var1, var2 + f2, var3 + f2, f3, f4, -1, -1, i, flagx);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, var2, var3, Math.max(1.2F, f4), i, flagx);
        }
    }

    private void priv_hhq(float var1, float var2, float var3, int var4, float var5, CrossHair.Callback_ou var6) {
        for (int i = 0; i < this.grid.size; i++) {
            for (int j = 0; j < this.grid.size; j++) {
                if (this.grid.get(j, i)) {
                    int k = j - var4;
                    int l = i - var4;
                    float f = var1 + (float)k * var3 + Math.signum((float)k) * var5 - var3 / 2.0F;
                    float f1 = var2 + (float)l * var3 + Math.signum((float)l) * var5 - var3 / 2.0F;
                    var6.accept(f, f1, j, i);
                }
            }
        }
    }

    public boolean hasGap() {
        return this.type.is("Classic") || this.type.is("Thunder Shuriken") || this.type.is("Spinning Cross") || this.type.is("Hitmarker");
    }

    public boolean isCircle() {
        return this.type.is("Circle & Inertia");
    }

    private void priv_mhp(DrawContext var1, float var2, float var3) {
        float f = this.dynamicGap.getValue() ? this.floatValue * this.cooldownStrength.getValue() : 0.0F;
        float f1 = this.crosshairGap.getValue() + f;
        float f2 = Math.max(2.0F, this.crosshairSize.getValue());
        float f3 = Math.max(1.0F, this.crosshairThick.getValue());
        float f4 = f3 / 2.0F;
        int i = this.resolveColor();
        boolean flagx = this.crosshairOutline.getValue();
        if (!this.tShape.getValue()) {
            this.drawBarWithOutline(var1, var2 - f4, var3 - f1 - f2, f3, f2, i, flagx);
        }

        this.drawBarWithOutline(var1, var2 - f4, var3 + f1, f3, f2, i, flagx);
        this.drawBarWithOutline(var1, var2 - f1 - f2, var3 - f4, f2, f3, i, flagx);
        this.drawBarWithOutline(var1, var2 + f1, var3 - f4, f2, f3, i, flagx);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, var2, var3, Math.max(1.5F, f3), i, flagx);
        }
    }

    private void priv_jhq(DrawContext var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        if (var7 >= 0.999F) {
            float f8 = var4 + var5 / 2.0F;
            HudDraw.border(var1, var2 - f8, var3 - f8, f8 * 2.0F, f8 * 2.0F, Corners.round(f8), var5, var6, 1.0F);
        } else {
            int i = Math.max(32, (int)Math.ceil((double)(var4 * 3.5F)));
            int j = (int)Math.ceil((double)((float)i * var7));
            double d0 = -Math.PI / 2;
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();

            for (int k = 0; k < j; k++) {
                double d1 = d0 + (Math.PI * 2) * (double)var7 * (double)k / (double)j;
                double d2 = d0 + (Math.PI * 2) * (double)var7 * (double)(k + 1) / (double)j;
                float f = var2 + (float)Math.cos(d1) * var4;
                float f1 = var3 + (float)Math.sin(d1) * var4;
                float f2 = var2 + (float)Math.cos(d2) * var4;
                float f3 = var3 + (float)Math.sin(d2) * var4;
                float f4 = f2 - f;
                float f5 = f3 - f1;
                float f6 = (float)Math.sqrt((double)(f4 * f4 + f5 * f5));
                float f7 = 0.25F;
                matrix3x2fstack.pushMatrix();
                matrix3x2fstack.translate(f, f1);
                matrix3x2fstack.rotate((float)Math.atan2((double)f5, (double)f4));
                HudDraw.fill(var1, -f7, -var5 * 0.5F, f6 + f7 * 2.0F, var5, Corners.NONE, var6, var6, var6, var6, 1.0F);
                matrix3x2fstack.popMatrix();
            }
        }
    }

    private float priv_whp() {
        long i = System.nanoTime();
        if (this.longValue == 0L) {
            this.longValue = i;
            return 0.016F;
        } else {
            float f = (float)(i - this.longValue) / 1.0E9F;
            this.longValue = i;
            return Math.clamp(f, 0.001F, 0.1F);
        }
    }

    private void priv_bhq(DrawContext var1, float var2, float var3) {
        float f = Math.max(3.0F, this.crosshairSize.getValue());
        float f1 = Math.max(1.0F, this.crosshairThick.getValue());
        float f2 = this.crosshairGap.getValue();
        int i = this.resolveColor();
        boolean flagx = this.crosshairOutline.getValue();
        long j = System.currentTimeMillis() - TargetTracker.lastAttackMillis();
        float f3 = j < 320L ? 1.0F - (float)j / 320.0F : 0.0F;
        int k = f3 > 0.01F ? ColorUtil.interpolateColor(i, -52429, f3) : i;

        for (int l = 0; l < 4; l++) {
            float f4 = (float)Math.toRadians((double)(45 + 90 * l));
            this.drawRotatedBarWithOutline(var1, var2, var3, f4, f2, f, f1, k, flagx);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, var2, var3, Math.max(1.5F, f1), i, flagx);
        }
    }

    public float expandFor(float var1) {
        return this.silaAnim.getValue() * var1;
    }

    private void priv_thq(DrawContext var1, float var2, float var3) {
        float f = Math.max(1.5F, this.crosshairSize.getValue() * 0.4F);
        int i = this.resolveColor();
        this.drawDot(var1, var2, var3, f, i, this.crosshairOutline.getValue());
    }

    public boolean isClassic() {
        return this.type.is("Classic");
    }

    public boolean isSpinning() {
        return this.type.is("Thunder Shuriken") || this.type.is("Spinning Cross");
    }

    public boolean isDrawing() {
        return this.type.is("Custom");
    }

    private void priv_nhp(DrawContext var1, float var2, float var3, float var4, float var5) {
        ClientPlayerEntity clientplayerentity = mc.player;
        float f = var2;
        float f1 = var3;
        if (this.inertia.getValue() && clientplayerentity != null) {
            float f2 = clientplayerentity.getYaw();
            float f3 = clientplayerentity.getPitch();
            if (!this.flag) {
                this.floatValue4 = f2;
                this.floatValue5 = f3;
                this.flag = true;
            }

            f = var2 + (f2 - this.floatValue4) * 0.5F;
            f1 = var3 + (f3 - this.floatValue5) * 0.5F;
            float f4 = 50.0F;
            f = Math.clamp(f, f4, (float)var1.getScaledWindowWidth() - f4);
            f1 = Math.clamp(f1, f4, (float)var1.getScaledWindowHeight() - f4);
            float f5 = 1.0F - (float)Math.exp((double)(-var4 * 3.6F));
            this.floatValue4 = this.floatValue4 + (f2 - this.floatValue4) * f5;
            this.floatValue5 = this.floatValue5 + (f3 - this.floatValue5) * f5;
        } else {
            this.flag = false;
        }

        float f6 = clientplayerentity != null ? clientplayerentity.getHandSwingProgress(var5) : 0.0F;
        if (f6 > 0.5F) {
            f6 = 1.0F - f6;
        }

        float f7 = Math.max(0.0F, 1.0F - f6 * 2.0F);
        float f8 = Math.max(3.0F, this.crosshairSize.getValue());
        float f9 = Math.max(1.0F, this.crosshairThick.getValue());
        int i = this.resolveColor();
        this.priv_jhq(var1, f, f1, f8, f9 + (this.crosshairOutline.getValue() ? 1.5F : 0.0F), -939524096, 1.0F);
        this.priv_jhq(var1, f, f1, f8, f9, i, f7);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, f, f1, Math.max(1.2F, f9 * 0.8F), i, this.crosshairOutline.getValue());
        }
    }

    public boolean hasSize() {
        return !this.type.is("Custom");
    }

    public void drawDot(DrawContext var1, float var2, float var3, float var4, int var5, boolean var6) {
        float f = var4 / 2.0F;
        if (var6) {
            float f1 = 0.75F;
            this.drawRect(var1, var2 - f - f1, var3 - f - f1, var4 + f1 * 2.0F, var4 + f1 * 2.0F, -301989888);
        }

        this.drawRect(var1, var2 - f, var3 - f, var4, var4, var5);
    }

    private void priv_aahp(DrawContext var1, float var2, float var3) {
        float f = this.floatValue3;
        float f1 = Math.max(3.0F, this.crosshairSize.getValue());
        float f2 = Math.max(1.0F, this.crosshairThick.getValue());
        float f3 = this.crosshairGap.getValue() + (this.dynamicGap.getValue() ? this.floatValue * 5.0F : 0.0F);
        int i = this.resolveColor();
        boolean flagx = this.crosshairOutline.getValue();

        for (int j = 0; j < 4; j++) {
            float f4 = f + (float)j * (float) (Math.PI / 2);
            this.drawRotatedBarWithOutline(var1, var2, var3, f4, f3, f1, f2, i, flagx);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, var2, var3, Math.max(1.5F, f2), i, flagx);
        }
    }

    private int priv_khq(boolean var1, int var2, int var3) {
        String s = var1 ? this.targetColorMode.getValue() : this.pixelColorMode.getValue();

        return switch (s) {
            case "Red" -> -52429;
            case "Custom" -> var1 ? this.targetTint.getValue() : this.pixelTint.getValue();
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Gradient" -> {
                float f = (float)(var2 + var3) / (float)Math.max(1, this.grid.size * 2 - 2);
                String s1 = var1 ? this.targetGradientMode.getValue() : this.gradientMode.getValue();
                float f1;
                if ("Animated".equalsIgnoreCase(s1)) {
                    double d0 = (var1 ? this.targetGradientSpeed : this.gradientSpeed).getValue().doubleValue();
                    double d1 = (double)System.currentTimeMillis() * d0 / 1000.0;
                    f1 = (float)((Math.sin(((double)f + d1) * Math.PI * 2.0) + 1.0) / 2.0);
                } else {
                    f1 = f;
                }

                int j = var1 ? this.targetGradient1.getValue() : this.gradientColor1.getValue();
                int i = var1 ? this.targetGradient2.getValue() : this.gradientColor2.getValue();
                yield ColorUtil.interpolateColor(j, i, f1);
            }
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private void priv_lhp(float var1, float var2) {
        float f = this.dynamicGap.getValue() && mc.player != null ? 1.0F - mc.player.getAttackCooldownProgress(var2) : 0.0F;
        this.floatValue = this.floatValue + (f - this.floatValue) * (1.0F - (float)Math.exp((double)(-18.0F * var1)));
        boolean flagx = this.targetColorToggle.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.ENTITY;
        this.floatValue2 = this.floatValue2 + ((flagx ? 1.0F : 0.0F) - this.floatValue2) * (1.0F - (float)Math.exp((double)(-14.0F * var1)));
        float f1 = this.spinSpeed.getValue() * (this.type.is("Spinning Cross") ? 0.75F : 1.0F) * (1.0F + this.floatValue * 1.5F);
        this.floatValue3 = (this.floatValue3 + var1 * f1 * (float) Math.PI * 2.0F) % (float) (Math.PI * 2);
    }

    private void priv_yhp(DrawContext var1, float var2, float var3) {
        float f = this.floatValue3;
        float f1 = Math.max(4.0F, this.crosshairSize.getValue());
        float f2 = Math.max(1.0F, this.crosshairThick.getValue());
        float f3 = this.crosshairGap.getValue() + (this.dynamicGap.getValue() ? this.floatValue * 4.0F : 0.0F);
        int i = this.resolveColor();
        boolean flagx = this.crosshairOutline.getValue();

        for (int j = 0; j < 4; j++) {
            float f4 = f + (float)j * (float) (Math.PI / 2);
            this.drawRotatedBarWithOutline(var1, var2, var3, f4, f3, f1, f2, i, flagx);
            float f5 = var2 + (f3 + f1) * (float)Math.cos((double)f4);
            float f6 = var3 + (f3 + f1) * (float)Math.sin((double)f4);
            float f7 = f4 + (float) (Math.PI / 2);
            float f8 = f1 * 0.5F;
            this.drawRotatedBarWithOutline(var1, f5, f6, f7, 0.0F, f8, f2, i, flagx);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(var1, var2, var3, Math.max(1.5F, f2), i, flagx);
        }
    }

    private void priv_chq(DrawContext var1, float var2, float var3) {
        this.animation.update();
        float f = mc.player != null ? 1.0F - mc.player.getAttackCooldownProgress(0.0F) : 0.0F;
        this.animation.run((double)f, 0.001F);
        this.drawPixelCrosshair(var1, var2, var3, this.expandFor(this.animation.get()), 1.0F);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    private interface Callback_ou {
        void accept(float var1, float var2, int var3, int var4);
    }
}
