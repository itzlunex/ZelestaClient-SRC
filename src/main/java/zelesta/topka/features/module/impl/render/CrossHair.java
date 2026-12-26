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
    private float floatValue13 = 0.0F;
    private float progress = 0.0F;
    private float floatValue14 = 0.0F;
    private long lastTime28 = 0L;
    private float yaw11;
    private float pitch8;
    private boolean flag126;

    public void drawRect(DrawContext context, float var2, float var3, float crosshairThick, float crosshairThick2, int color) {
        if (!(crosshairThick <= 0.0F) && !(crosshairThick2 <= 0.0F)) {
            float scaleFactor = (float)mc.getWindow().getScaleFactor();
            float x = (float)Math.round(var2 * scaleFactor) / scaleFactor;
            float y = (float)Math.round(var3 * scaleFactor) / scaleFactor;
            float width = Math.max(1.0F, (float)Math.round((var2 + crosshairThick) * scaleFactor) - x * scaleFactor) / scaleFactor;
            float height = Math.max(1.0F, (float)Math.round((var3 + crosshairThick2) * scaleFactor) - y * scaleFactor) / scaleFactor;
            HudDraw.fill(context, x, y, width, height, Corners.NONE, color, color, color, color, 1.0F);
        }
    }

    public static CrossHair getInstance() {
        return Modules.get(CrossHair.class);
    }

    public void renderCrosshair(DrawContext context, float tickProgress) {
        if (mc.player != null && mc.world != null && mc.options.getPerspective().isFirstPerson()) {
            float halfScaledWindowWidth = (float)context.getScaledWindowWidth() / 2.0F;
            float halfScaledWindowHeight = (float)context.getScaledWindowHeight() / 2.0F;
            float frameDeltaSeconds = this.frameDeltaSeconds();
            this.updateSpin(frameDeltaSeconds, tickProgress);
            String type = this.type.getValue();
            switch (type) {
                case "Classic":
                    this.drawClassic(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Circle & Inertia":
                    this.drawCircleInertia(context, halfScaledWindowWidth, halfScaledWindowHeight, frameDeltaSeconds, tickProgress);
                    break;
                case "Thunder Shuriken":
                    this.drawThunderShuriken(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Spinning Cross":
                    this.drawSpinningCross(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Dynamic Brackets":
                    this.drawDynamicBrackets(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Hitmarker":
                    this.drawHitmarker(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Dot":
                    this.drawDotCrosshair(context, halfScaledWindowWidth, halfScaledWindowHeight);
                    break;
                case "Custom":
                    this.drawCustom(context, halfScaledWindowWidth, halfScaledWindowHeight);
            }
        }
    }

    public void drawPixelCrosshair(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float var4, float alpha) {
        if (!(alpha <= 0.01F)) {
            float pixelSize = Math.max(0.5F, this.pixelSize.getValue());
            int center = this.grid.center();
            if (this.pixelOutline.getValue()) {
                int color = ColorUtil.getColor(0, alpha * 0.85F);
                this.forEachPixel(halfScaledWindowWidth, halfScaledWindowHeight, pixelSize, center, var4, (var4x, var5x, var6x, var7x) -> this.drawRect(context, var4x - 0.5F, var5x - 0.5F, pixelSize + 1.0F, pixelSize + 1.0F, color));
            }

            this.forEachPixel(halfScaledWindowWidth, halfScaledWindowHeight, pixelSize, center, var4, (var4x, var5xx, center2, center3) -> {
                int pixelColor = this.resolvePixelColor(center2, center3, alpha);
                this.drawRect(context, var4x, var5xx, pixelSize, pixelSize, pixelColor);
            });
        }
    }

    public boolean isDynamicCapable() {
        return this.type.is("Classic") || this.type.is("Thunder Shuriken") || this.type.is("Spinning Cross") || this.type.is("Dynamic Brackets");
    }

    public boolean isProcedural() {
        return !this.type.is("Custom");
    }

    public void drawBarWithOutline(DrawContext context, float var2, float var3, float var4, float var5, int color, boolean crosshairOutline) {
        if (crosshairOutline) {
            float f = 0.75F;
            this.drawRect(context, var2 - f, var3 - f, var4 + f * 2.0F, var5 + f * 2.0F, -301989888);
        }

        this.drawRect(context, var2, var3, var4, var5, color);
    }

    public void drawRotatedBar(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float var4, float x, float width, float height, int var8) {
        if (!(width <= 0.0F) && !(height <= 0.0F)) {
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(halfScaledWindowWidth, halfScaledWindowHeight);
            matrices.rotate(var4);
            HudDraw.fill(context, x, -height / 2.0F, width, height, Corners.NONE, var8, var8, var8, var8, 1.0F);
            matrices.popMatrix();
        }
    }

    public int resolvePixelColor(float alpha) {
        return this.resolvePixelColor(this.grid.center(), this.grid.center(), alpha);
    }

    public int resolvePixelColor(int center, int center2, float alpha) {
        int from = this.pixelColor(false, center, center2);
        if (this.targetColorToggle.getValue() && this.progress > 0.01F) {
            from = ColorUtil.interpolateColor(from, this.pixelColor(true, center, center2), this.progress);
        }

        return ColorUtil.replAlpha(from, alpha);
    }

    public int resolveColor() {
        return this.resolvePixelColor(1.0F);
    }

    private void drawBar(DrawContext context, float var2, float var3, float pixelSize, float crosshairThick, int var6, int var7, int color, boolean crosshairOutline) {
        float f = var6 > 0 ? var2 : var2 - pixelSize;
        float f1 = var7 > 0 ? var3 : var3 - crosshairThick;
        float f2 = var6 > 0 ? var2 : var2 - crosshairThick;
        float f3 = var7 > 0 ? var3 : var3 - pixelSize;
        if (crosshairOutline) {
            float f4 = 0.75F;
            this.drawRect(context, f - f4, f1 - f4, pixelSize + f4 * 2.0F, crosshairThick + f4 * 2.0F, -301989888);
            this.drawRect(context, f2 - f4, f3 - f4, crosshairThick + f4 * 2.0F, pixelSize + f4 * 2.0F, -301989888);
        }

        this.drawRect(context, f, f1, pixelSize, crosshairThick, color);
        this.drawRect(context, f2, f3, crosshairThick, pixelSize, color);
    }

    public void drawRotatedBarWithOutline(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float var4, float x, float crosshairSize, float crosshairThick, int color, boolean crosshairOutline) {
        if (crosshairOutline) {
            float f = 0.75F;
            this.drawRotatedBar(context, halfScaledWindowWidth, halfScaledWindowHeight, var4, x - f, crosshairSize + f * 2.0F, crosshairThick + f * 2.0F, -301989888);
        }

        this.drawRotatedBar(context, halfScaledWindowWidth, halfScaledWindowHeight, var4, x, crosshairSize, crosshairThick, color);
    }

    public boolean isEditorSettingVisible() {
        return this.isDrawing();
    }

    private void drawDynamicBrackets(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        ClientPlayerEntity player = mc.player;
        float f = player != null ? (float)player.getVelocity().horizontalLength() : 0.0F;
        float f1 = this.dynamicGap.getValue() ? this.floatValue13 * 8.0F + Math.min(6.0F, f * 18.0F) : 0.0F;
        float f2 = Math.max(4.0F, this.crosshairSize.getValue()) + f1;
        float crosshairThick = Math.max(3.0F, this.crosshairSize.getValue() * 0.65F);
        float crosshairThick2 = Math.max(1.0F, this.crosshairThick.getValue());
        int color = this.resolveColor();
        boolean crosshairOutline = this.crosshairOutline.getValue();
        this.drawBar(context, halfScaledWindowWidth - f2, halfScaledWindowHeight - f2, crosshairThick, crosshairThick2, 1, 1, color, crosshairOutline);
        this.drawBar(context, halfScaledWindowWidth + f2, halfScaledWindowHeight - f2, crosshairThick, crosshairThick2, -1, 1, color, crosshairOutline);
        this.drawBar(context, halfScaledWindowWidth - f2, halfScaledWindowHeight + f2, crosshairThick, crosshairThick2, 1, -1, color, crosshairOutline);
        this.drawBar(context, halfScaledWindowWidth + f2, halfScaledWindowHeight + f2, crosshairThick, crosshairThick2, -1, -1, color, crosshairOutline);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.2F, crosshairThick2), color, crosshairOutline);
        }
    }

    private void forEachPixel(float halfScaledWindowWidth, float halfScaledWindowHeight, float pixelSize, int center, float var5, CrossHair.Callback_ou callback) {
        for (int center2 = 0; center2 < this.grid.size; center2++) {
            for (int center3 = 0; center3 < this.grid.size; center3++) {
                if (this.grid.get(center3, center2)) {
                    int deltaCenter = center3 - center;
                    int deltaCenter2 = center2 - center;
                    float f = halfScaledWindowWidth + (float)deltaCenter * pixelSize + Math.signum((float)deltaCenter) * var5 - pixelSize / 2.0F;
                    float f1 = halfScaledWindowHeight + (float)deltaCenter2 * pixelSize + Math.signum((float)deltaCenter2) * var5 - pixelSize / 2.0F;
                    callback.accept(f, f1, center3, center2);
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

    private void drawClassic(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        float f = this.dynamicGap.getValue() ? this.floatValue13 * this.cooldownStrength.getValue() : 0.0F;
        float f1 = this.crosshairGap.getValue() + f;
        float crosshairThick = Math.max(2.0F, this.crosshairSize.getValue());
        float crosshairThick2 = Math.max(1.0F, this.crosshairThick.getValue());
        float halfCrosshairThick = crosshairThick2 / 2.0F;
        int color = this.resolveColor();
        boolean crosshairOutline = this.crosshairOutline.getValue();
        if (!this.tShape.getValue()) {
            this.drawBarWithOutline(context, halfScaledWindowWidth - halfCrosshairThick, halfScaledWindowHeight - f1 - crosshairThick, crosshairThick2, crosshairThick, color, crosshairOutline);
        }

        this.drawBarWithOutline(context, halfScaledWindowWidth - halfCrosshairThick, halfScaledWindowHeight + f1, crosshairThick2, crosshairThick, color, crosshairOutline);
        this.drawBarWithOutline(context, halfScaledWindowWidth - f1 - crosshairThick, halfScaledWindowHeight - halfCrosshairThick, crosshairThick, crosshairThick2, color, crosshairOutline);
        this.drawBarWithOutline(context, halfScaledWindowWidth + f1, halfScaledWindowHeight - halfCrosshairThick, crosshairThick, crosshairThick2, color, crosshairOutline);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.5F, crosshairThick2), color, crosshairOutline);
        }
    }

    private void drawProgressRing(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float crosshairSize, float var5, int var6, float var7) {
        if (var7 >= 0.999F) {
            float radius = crosshairSize + var5 / 2.0F;
            HudDraw.border(context, halfScaledWindowWidth - radius, halfScaledWindowHeight - radius, radius * 2.0F, radius * 2.0F, Corners.round(radius), var5, var6, 1.0F);
        } else {
            int i = Math.max(32, (int)Math.ceil((double)(crosshairSize * 3.5F)));
            int j = (int)Math.ceil((double)((float)i * var7));
            double d0 = -Math.PI / 2;
            Matrix3x2fStack matrices = context.getMatrices();

            for (int k = 0; k < j; k++) {
                double d1 = d0 + (Math.PI * 2) * (double)var7 * (double)k / (double)j;
                double d2 = d0 + (Math.PI * 2) * (double)var7 * (double)(k + 1) / (double)j;
                float f = halfScaledWindowWidth + (float)Math.cos(d1) * crosshairSize;
                float f1 = halfScaledWindowHeight + (float)Math.sin(d1) * crosshairSize;
                float f2 = halfScaledWindowWidth + (float)Math.cos(d2) * crosshairSize;
                float f3 = halfScaledWindowHeight + (float)Math.sin(d2) * crosshairSize;
                float f4 = f2 - f;
                float f5 = f3 - f1;
                float length = (float)Math.sqrt((double)(f4 * f4 + f5 * f5));
                float f7 = 0.25F;
                matrices.pushMatrix();
                matrices.translate(f, f1);
                matrices.rotate((float)Math.atan2((double)f5, (double)f4));
                HudDraw.fill(context, -f7, -var5 * 0.5F, length + f7 * 2.0F, var5, Corners.NONE, var6, var6, var6, var6, 1.0F);
                matrices.popMatrix();
            }
        }
    }

    private float frameDeltaSeconds() {
        long lastTime = System.nanoTime();
        if (this.lastTime28 == 0L) {
            this.lastTime28 = lastTime;
            return 0.016F;
        } else {
            float f = (float)(lastTime - this.lastTime28) / 1.0E9F;
            this.lastTime28 = lastTime;
            return Math.clamp(f, 0.001F, 0.1F);
        }
    }

    private void drawHitmarker(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        float crosshairSize = Math.max(3.0F, this.crosshairSize.getValue());
        float crosshairThick = Math.max(1.0F, this.crosshairThick.getValue());
        float crosshairGap = this.crosshairGap.getValue();
        int color = this.resolveColor();
        boolean crosshairOutline = this.crosshairOutline.getValue();
        long elapsed = System.currentTimeMillis() - TargetTracker.lastAttackMillis();
        float progress = elapsed < 320L ? 1.0F - (float)elapsed / 320.0F : 0.0F;
        int color2 = progress > 0.01F ? ColorUtil.interpolateColor(color, -52429, progress) : color;

        for (int l = 0; l < 4; l++) {
            float f4 = (float)Math.toRadians((double)(45 + 90 * l));
            this.drawRotatedBarWithOutline(context, halfScaledWindowWidth, halfScaledWindowHeight, f4, crosshairGap, crosshairSize, crosshairThick, color2, crosshairOutline);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.5F, crosshairThick), color, crosshairOutline);
        }
    }

    public float expandFor(float animation) {
        return this.silaAnim.getValue() * animation;
    }

    private void drawDotCrosshair(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        float crosshairThick = Math.max(1.5F, this.crosshairSize.getValue() * 0.4F);
        int color = this.resolveColor();
        this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, crosshairThick, color, this.crosshairOutline.getValue());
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

    private void drawCircleInertia(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float frameDeltaSeconds, float tickProgress) {
        ClientPlayerEntity player = mc.player;
        float halfScaledWindowWidth2 = halfScaledWindowWidth;
        float halfScaledWindowHeight2 = halfScaledWindowHeight;
        if (this.inertia.getValue() && player != null) {
            float yaw = player.getYaw();
            float pitch = player.getPitch();
            if (!this.flag126) {
                this.yaw11 = yaw;
                this.pitch8 = pitch;
                this.flag126 = true;
            }

            halfScaledWindowWidth2 = halfScaledWindowWidth + (yaw - this.yaw11) * 0.5F;
            halfScaledWindowHeight2 = halfScaledWindowHeight + (pitch - this.pitch8) * 0.5F;
            float f4 = 50.0F;
            halfScaledWindowWidth2 = Math.clamp(halfScaledWindowWidth2, f4, (float)context.getScaledWindowWidth() - f4);
            halfScaledWindowHeight2 = Math.clamp(halfScaledWindowHeight2, f4, (float)context.getScaledWindowHeight() - f4);
            float f5 = 1.0F - (float)Math.exp((double)(-frameDeltaSeconds * 3.6F));
            this.yaw11 = this.yaw11 + (yaw - this.yaw11) * f5;
            this.pitch8 = this.pitch8 + (pitch - this.pitch8) * f5;
        } else {
            this.flag126 = false;
        }

        float handSwingProgress = player != null ? player.getHandSwingProgress(tickProgress) : 0.0F;
        if (handSwingProgress > 0.5F) {
            handSwingProgress = 1.0F - handSwingProgress;
        }

        float f7 = Math.max(0.0F, 1.0F - handSwingProgress * 2.0F);
        float crosshairSize = Math.max(3.0F, this.crosshairSize.getValue());
        float crosshairThick = Math.max(1.0F, this.crosshairThick.getValue());
        int color = this.resolveColor();
        this.drawProgressRing(context, halfScaledWindowWidth2, halfScaledWindowHeight2, crosshairSize, crosshairThick + (this.crosshairOutline.getValue() ? 1.5F : 0.0F), -939524096, 1.0F);
        this.drawProgressRing(context, halfScaledWindowWidth2, halfScaledWindowHeight2, crosshairSize, crosshairThick, color, f7);
        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth2, halfScaledWindowHeight2, Math.max(1.2F, crosshairThick * 0.8F), color, this.crosshairOutline.getValue());
        }
    }

    public boolean hasSize() {
        return !this.type.is("Custom");
    }

    public void drawDot(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float crosshairThick, int color, boolean crosshairOutline) {
        float halfCrosshairThick = crosshairThick / 2.0F;
        if (crosshairOutline) {
            float f1 = 0.75F;
            this.drawRect(context, halfScaledWindowWidth - halfCrosshairThick - f1, halfScaledWindowHeight - halfCrosshairThick - f1, crosshairThick + f1 * 2.0F, crosshairThick + f1 * 2.0F, -301989888);
        }

        this.drawRect(context, halfScaledWindowWidth - halfCrosshairThick, halfScaledWindowHeight - halfCrosshairThick, crosshairThick, crosshairThick, color);
    }

    private void drawSpinningCross(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        float f = this.floatValue14;
        float crosshairSize = Math.max(3.0F, this.crosshairSize.getValue());
        float crosshairThick = Math.max(1.0F, this.crosshairThick.getValue());
        float crosshairGap = this.crosshairGap.getValue() + (this.dynamicGap.getValue() ? this.floatValue13 * 5.0F : 0.0F);
        int color = this.resolveColor();
        boolean crosshairOutline = this.crosshairOutline.getValue();

        for (int j = 0; j < 4; j++) {
            float f4 = f + (float)j * (float) (Math.PI / 2);
            this.drawRotatedBarWithOutline(context, halfScaledWindowWidth, halfScaledWindowHeight, f4, crosshairGap, crosshairSize, crosshairThick, color, crosshairOutline);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.5F, crosshairThick), color, crosshairOutline);
        }
    }

    private int pixelColor(boolean var1, int center, int center2) {
        String s = var1 ? this.targetColorMode.getValue() : this.pixelColorMode.getValue();

        return switch (s) {
            case "Red" -> -52429;
            case "Custom" -> var1 ? this.targetTint.getValue() : this.pixelTint.getValue();
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Gradient" -> {
                float progress = (float)(center + center2) / (float)Math.max(1, this.grid.size * 2 - 2);
                String s1 = var1 ? this.targetGradientMode.getValue() : this.gradientMode.getValue();
                float progress2;
                if ("Animated".equalsIgnoreCase(s1)) {
                    double d0 = (var1 ? this.targetGradientSpeed : this.gradientSpeed).getValue().doubleValue();
                    double d1 = (double)System.currentTimeMillis() * d0 / 1000.0;
                    progress2 = (float)((Math.sin(((double)progress + d1) * Math.PI * 2.0) + 1.0) / 2.0);
                } else {
                    progress2 = progress;
                }

                int from = var1 ? this.targetGradient1.getValue() : this.gradientColor1.getValue();
                int to = var1 ? this.targetGradient2.getValue() : this.gradientColor2.getValue();
                yield ColorUtil.interpolateColor(from, to, progress2);
            }
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private void updateSpin(float frameDeltaSeconds, float tickProgress) {
        float inverseAttackCooldownProgress = this.dynamicGap.getValue() && mc.player != null ? 1.0F - mc.player.getAttackCooldownProgress(tickProgress) : 0.0F;
        this.floatValue13 = this.floatValue13 + (inverseAttackCooldownProgress - this.floatValue13) * (1.0F - (float)Math.exp((double)(-18.0F * frameDeltaSeconds)));
        boolean flagx = this.targetColorToggle.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.ENTITY;
        this.progress = this.progress + ((flagx ? 1.0F : 0.0F) - this.progress) * (1.0F - (float)Math.exp((double)(-14.0F * frameDeltaSeconds)));
        float f1 = this.spinSpeed.getValue() * (this.type.is("Spinning Cross") ? 0.75F : 1.0F) * (1.0F + this.floatValue13 * 1.5F);
        this.floatValue14 = (this.floatValue14 + frameDeltaSeconds * f1 * (float) Math.PI * 2.0F) % (float) (Math.PI * 2);
    }

    private void drawThunderShuriken(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        float f = this.floatValue14;
        float crosshairSize = Math.max(4.0F, this.crosshairSize.getValue());
        float crosshairThick = Math.max(1.0F, this.crosshairThick.getValue());
        float crosshairGap = this.crosshairGap.getValue() + (this.dynamicGap.getValue() ? this.floatValue13 * 4.0F : 0.0F);
        int color = this.resolveColor();
        boolean crosshairOutline = this.crosshairOutline.getValue();

        for (int j = 0; j < 4; j++) {
            float f4 = f + (float)j * (float) (Math.PI / 2);
            this.drawRotatedBarWithOutline(context, halfScaledWindowWidth, halfScaledWindowHeight, f4, crosshairGap, crosshairSize, crosshairThick, color, crosshairOutline);
            float halfScaledWindowWidth2 = halfScaledWindowWidth + (crosshairGap + crosshairSize) * (float)Math.cos((double)f4);
            float halfScaledWindowHeight2 = halfScaledWindowHeight + (crosshairGap + crosshairSize) * (float)Math.sin((double)f4);
            float f7 = f4 + (float) (Math.PI / 2);
            float halfCrosshairSize = crosshairSize * 0.5F;
            this.drawRotatedBarWithOutline(context, halfScaledWindowWidth2, halfScaledWindowHeight2, f7, 0.0F, halfCrosshairSize, crosshairThick, color, crosshairOutline);
        }

        if (this.drawCenterDot.getValue()) {
            this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.5F, crosshairThick), color, crosshairOutline);
        }
    }

    private void drawCustom(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight) {
        this.animation.update();
        float inverseAttackCooldownProgress = mc.player != null ? 1.0F - mc.player.getAttackCooldownProgress(0.0F) : 0.0F;
        this.animation.run((double)inverseAttackCooldownProgress, 0.001F);
        this.drawPixelCrosshair(context, halfScaledWindowWidth, halfScaledWindowHeight, this.expandFor(this.animation.get()), 1.0F);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    private interface Callback_ou {
        void accept(float var1, float var2, int center, int center2);
    }
}
