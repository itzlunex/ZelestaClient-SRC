package zelesta.hud.hud;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix3x2fStack;
import org.joml.Vector3f;
import zelesta.hud.anim.Spring;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.Shapes;
import zelesta.hud.render.font.FontWeight;
import zelesta.hud.render.font.Fonts;
import zelesta.hud.render.font.MsdfFont;
import zelesta.hud.render.gpu.TextureQuads;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.MirageGlassPipeline;
import zelesta.topka.other.utils.render.SceneSnapshot;
import zelesta.topka.other.utils.render.Unnamed_Dj;

@Environment(EnvType.CLIENT)
public final class HudContext {
    private static final float FLOAT_VALUE = 0.45F;
    private static final float FLOAT_VALUE_2 = 0.6F;
    public static final float FONT_SCALE = 0.945F;
    public static final float ITEM_SIZE = 16.0F;
    public static final float EFFECT_SIZE = 18.0F;
    public static final float SLOT_ICON_SIZE = 14.0F;
    public final MinecraftClient mc = MinecraftClient.getInstance();
    public DrawContext penalizedPathLength;
    public boolean preview;
    public float partialTick;
    public float getAlpha = 1.0F;
    private float scaleFactor = 1.0F;
    public MsdfFont regular;
    public MsdfFont medium;
    public MsdfFont semibold;
    public MsdfFont bold;
    public MsdfFont sigil;
    public MsdfFont displayBold;
    public MsdfFont textures;
    public GlassMaterial glass;
    public int getName;
    public int secondary;
    private HudElement element;
    private final Deque<Boolean> deque = new ArrayDeque<>();
    private static final float FLOAT_VALUE_3 = 0.02F;
    private static final double DOUBLE_VALUE = 0.05;
    private final Map<String, Map<String, HudContext.Inner_h>> map = new HashMap<>();
    private Map<String, HudContext.Inner_h> ifAbsent;
    private final Map<String, long[]> map3 = new HashMap<>();
    private long longValue;

    private void snapScaleToPixels(Matrix3x2fStack matrices, float x, float x2, float width, float var5) {
        float width2 = width;
        float width3 = width;
        float f2 = matrices.m00() * this.scaleFactor;
        float f3 = matrices.m11() * this.scaleFactor;
        float f4 = this.scaleFactor * (this.element != null ? this.element.scaleFactor() : 1.0F);
        if (matrices.m01() == 0.0F && matrices.m10() == 0.0F && f4 > 0.0F) {
            width2 = snapSize(width * f4, var5) / f4;
            width3 = width2;
            x += (width - width2) / 2.0F;
            x2 += (width - width2) / 2.0F;
        }

        float crispness = this.crispness();
        if (matrices.m01() == 0.0F && matrices.m10() == 0.0F && f2 > 0.0F && f3 > 0.0F && crispness > 0.001F) {
            float f6 = matrices.m20() * this.scaleFactor;
            float f7 = matrices.m21() * this.scaleFactor;
            x += (snapToPixel(x, f6, f2) - x) * crispness;
            x2 += (snapToPixel(x2, f7, f3) - x2) * crispness;
        }

        matrices.translate(x, x2).scale(width2 / var5, width3 / var5);
    }

    public float snapTextX(float x) {
        float crispness = this.crispness();
        if (crispness <= 0.001F) {
            return x;
        } else {
            Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
            float f1 = matrices.m00() * this.scaleFactor;
            if (matrices.m01() == 0.0F && matrices.m10() == 0.0F && !(f1 <= 0.0F)) {
                float f2 = matrices.m20() * this.scaleFactor;
                return x + (snapToPixel(x, f2, f1) - x) * crispness;
            } else {
                return x;
            }
        }
    }

    public float snapTextY(float x) {
        float crispness = this.crispness();
        if (crispness <= 0.001F) {
            return x;
        } else {
            Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
            float f1 = matrices.m11() * this.scaleFactor;
            if (matrices.m01() == 0.0F && matrices.m10() == 0.0F && !(f1 <= 0.0F)) {
                float f2 = matrices.m21() * this.scaleFactor;
                return x + (snapToPixel(x, f2, f1) - x) * crispness;
            } else {
                return x;
            }
        }
    }

    public void slotItem(ItemStack empty, float x, float y, float var4) {
        float f = (var4 - 14.0F) / 2.0F;
        this.item(empty, x + f, y + f, 14.0F);
    }

    private static float snapToPixel(float x, float var1, float var2) {
        return ((float)Math.round(var1 + x * var2) - var1) / var2;
    }

    private float crispness() {
        return this.element != null ? this.element.crispness() : 1.0F;
    }

    private static float snapSize(float var0, float var1) {
        int i = Math.max(1, Math.round(var0 / var1));
        float f = (float)i * var1;
        return Math.abs(f - var0) <= var1 * 0.25F ? f : (float)Math.max(1, Math.round(var0));
    }

    public void getAction(RegistryEntry<StatusEffect> effect, float x, float y, float width) {
        Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
        matrices.pushMatrix();

        try {
            this.snapScaleToPixels(matrices, x, y, width, 18.0F);
            this.penalizedPathLength.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(effect), 0, 0, 18, 18, ColorHelper.getWhite(this.getAlpha));
        } finally {
            matrices.popMatrix();
        }
    }

    public void face(Identifier skinTexture, float x, float y, float width, float boxR) {
        TextureQuads.playerFace(this.penalizedPathLength, skinTexture, x, y, width, Corners.themed(boxR), this.getAlpha);
    }

    public void itemSmooth(ItemStack empty, float var2, float var3) {
        if (empty != null && !empty.isEmpty()) {
            this.penalizedPathLength.getMatrices().pushMatrix();
            this.penalizedPathLength.getMatrices().translate(var2, var3);
            Unnamed_Dj.render(this.penalizedPathLength, empty, 0, 0, this.getAlpha);
            this.penalizedPathLength.getMatrices().popMatrix();
        }
    }

    public void unclip() {
        if (this.deque.poll() != null) {
            this.penalizedPathLength.disableScissor();
        }
    }

    public void resetClips() {
        while (this.deque.poll() != null) {
            this.penalizedPathLength.disableScissor();
        }
    }

    public void quad(float x0, float y0, float x1, float y1, int color) {
        Shapes.quad(this.penalizedPathLength, x0, y0, x1, y1, HudColors.fade(color, this.getAlpha));
    }

    public float animate(String text, float initial, float target, double stiffness, double damping) {
        HudContext.Inner_h inner = this.animationFor(text, (double)initial, stiffness, damping);
        Spring spring = inner.spring;
        long i = inner.longValue2;
        inner.longValue2 = this.longValue;
        long[] along = this.map3.get(this.element.id());
        if (i >= 0L && along != null && i < along[1]) {
            spring.snap((double)initial);
        }

        float f = spring.setOwner((double)target).getFloat();
        if (Math.abs(f - target) > 0.02F || Math.abs(spring.velocity()) > 0.05) {
            this.element.markMotion();
        }

        return f;
    }

    public float animate(String text, float target, double stiffness, double damping) {
        return this.animate(text, target, target, stiffness, damping);
    }

    public void fill(float x, float y, float width, float height, float radius, int color) {
        if (!(width <= 0.0F) && !(height <= 0.0F)) {
            HudDraw.fill(
                this.penalizedPathLength,
                x,
                y,
                width,
                height,
                Corners.round(Math.min(radius, Math.min(width, height) / 2.0F)),
                color,
                color,
                color,
                color,
                this.getAlpha
            );
        }
    }

    public void element(HudElement watermark, float getAlpha) {
        this.element = watermark;
        this.getAlpha = getAlpha;
        this.ifAbsent = this.map.computeIfAbsent(watermark.id(), text -> new HashMap<>());
        long[] ifAbsent = this.map3.computeIfAbsent(watermark.id(), text -> new long[]{-1L, -1L});
        if (ifAbsent[0] != this.longValue) {
            ifAbsent[1] = ifAbsent[0];
            ifAbsent[0] = this.longValue;
        }

        boolean flag = watermark.background() == HudElement.Background.GLASS && PieceStyle.isLiquidGlass();

        this.getName = switch (watermark.background()) {
            case GLASS -> flag ? PieceStyle.txtColor() : this.glass.getName;
            case SOLID -> luminance(watermark.backgroundColor()) > 0.55F ? -14935010 : -1;
            case NONE -> -1;
        };
        this.secondary = HudColors.fade(this.getName, flag ? 0.88F : 0.62F);
    }

    public HudElement element() {
        return this.element;
    }

    public float text(MsdfFont semibold, String text, float x, float var4, float size, int color) {
        size *= 0.945F;
        int to = HudColors.fade(color, this.getAlpha);
        if (this.element.background() == HudElement.Background.NONE) {
            int to2 = HudColors.withAlpha(0, Math.round((float)HudColors.getAlpha(to) * 0.5F));
            semibold.renderPreparedDraws(this.penalizedPathLength, text, x + 0.6F, var4 + 0.6F, size, to2);
        }

        return semibold.renderPreparedDraws(this.penalizedPathLength, text, x, var4, size, to);
    }

    public void item(ItemStack empty, float x, float y, float width) {
        if (empty != null && !empty.isEmpty() && !(width <= 0.0F)) {
            Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
            matrices.pushMatrix();

            try {
                this.snapScaleToPixels(matrices, x, y, width, 16.0F);
                Unnamed_Dj.render(this.penalizedPathLength, empty, 0, 0, this.getAlpha);
            } finally {
                matrices.popMatrix();
            }
        }
    }

    public boolean beginPhase(DrawContext penalizedPathLength, float partialTick, boolean preview) {
        this.penalizedPathLength = penalizedPathLength;
        this.partialTick = partialTick;
        this.preview = preview;
        this.scaleFactor = (float)this.mc.getWindow().getScaleFactor();
        this.longValue++;
        SceneSnapshot.markNewFrame();
        this.regular = Fonts.get(FontWeight.MEDIUM);
        this.medium = Fonts.get(FontWeight.MEDIUM);
        this.semibold = Fonts.get(FontWeight.SEMIBOLD);
        this.bold = Fonts.get(FontWeight.BOLD);
        this.sigil = Fonts.get(FontWeight.DISPLAY);
        this.displayBold = Fonts.get(FontWeight.DISPLAY_BOLD);
        this.textures = Fonts.textures();
        this.glass = Paint.glass();
        return this.regular != null && this.medium != null && this.semibold != null && this.bold != null && this.sigil != null && this.displayBold != null;
    }

    public void forget(HudElement hudElement) {
        Map map = this.map.get(hudElement.id());
        if (map != null) {
            map.clear();
        }

        PieceStyle.forget(hudElement.id());
    }

    public void icon(int icon, float x, float y, float size, int color) {
        if (this.textures != null && icon != 0) {
            int from = HudColors.fade(color, this.getAlpha);
            int to = Paint.gradient(color) ? HudColors.fade(Paint.gradientEnd(), this.getAlpha) : from;
            this.textures.drawIcon(this.penalizedPathLength, icon, x, y, size, from, to);
        }
    }

    public Spring spring(String text, double initial, double stiffness, double damping) {
        return this.animationFor(text, initial, stiffness, damping).spring;
    }

    public boolean alignCenter() {
        return this.element.anchor().fx() == 0.5F;
    }

    public boolean alignBottom() {
        return this.element.anchor().fy() == 1.0F;
    }

    public float centeredText(MsdfFont semibold, String text, float x, float halfContentHeight, float size, int getName) {
        float f = semibold.centeredBaseline(halfContentHeight, size * 0.945F);
        return this.textAtBaseline(semibold, text, x, f, size, getName);
    }

    public float textAtBaseline(MsdfFont semibold, String text, float x, float var4, float size, int var6) {
        size *= 0.945F;
        boolean flag = Paint.gradient(var6);
        var6 = HudColors.fade(var6, this.getAlpha);
        if (this.element.background() == HudElement.Background.NONE) {
            int textColor = HudColors.withAlpha(0, Math.round((float)HudColors.getAlpha(var6) * 0.5F));
            semibold.drawAtBaseline(this.penalizedPathLength, text, x + 0.6F, var4 + 0.6F, size, textColor);
        }

        return flag
            ? semibold.drawGradientAtBaseline(this.penalizedPathLength, text, x, var4, size, var6, HudColors.fade(Paint.gradientEnd(), this.getAlpha))
            : semibold.drawAtBaseline(this.penalizedPathLength, text, x, var4, size, var6);
    }

    public void ring(float x, float centerY, float radius, float thickness, float progress, int color, int color2) {
        float width = radius * 2.0F;
        Corners corners = Corners.round(radius);
        if (HudColors.getAlpha(color2) > 0) {
            HudDraw.border(this.penalizedPathLength, x - radius, centerY - radius, width, width, corners, thickness, color2, this.getAlpha);
        }

        float progress2 = Math.clamp(progress, 0.0F, 1.0F);
        int i = Paint.gradient(color) ? Paint.gradientEnd() : color;
        if (!(progress2 <= 0.001F)) {
            if (progress2 >= 0.999F) {
                Gradient color3 = i == color ? Gradient.solid(color) : Gradient.conic(-90.0F, color, i);
                HudDraw.border(this.penalizedPathLength, x - radius, centerY - radius, width, width, corners, thickness, color3, this.getAlpha);
            } else {
                int j = HudColors.withAlpha(color, 0);
                float inverseProgress = 1.0F - progress2;
                Gradient color3 = Gradient.conic(-90.0F, j, j, color, i).withStops(0.0F, inverseProgress, Math.min(1.0F, inverseProgress + 0.002F), 1.0F);
                HudDraw.border(this.penalizedPathLength, x - radius, centerY - radius, width, width, corners, thickness, color3, this.getAlpha);
            }
        }
    }

    public void background(float x, float y, float width, float height, float smoothing) {
        if (!(width <= 0.0F) && !(height <= 0.0F) && !(this.getAlpha <= 0.004F)) {
            boolean isSmokeGlass = PieceStyle.isSmokeGlass();
            boolean isMirageGlass = PieceStyle.isMirageGlass();
            boolean isLiquidGlass = PieceStyle.isLiquidGlass();
            float x2 = this.toScreenX(x);
            float y2 = this.toScreenY(y);
            float width2 = this.toScreenW(width);
            float height2 = this.toScreenH(height);
            float radius = this.toScreenH(this.cornerRadiusFor(width, height));
            if (isLiquidGlass) {
                float radius2 = this.toScreenH(PieceStyle.glassRadius(width, height));
                PieceStyle.requestLiquidGlass(x2, y2, width2, height2, radius2, radius2, radius2, radius2, this.getAlpha, smoothing);
            } else if (isSmokeGlass) {
                GlassUi.requestSmokeGlass(x2, y2, width2, height2, radius, this.getAlpha, smoothing);
                PieceStyle.smokeSheen(this, x, y, width, height, this.corners(width, height));
            } else if (smoothing > 0.01F) {
                if (isMirageGlass) {
                    GlassBlurRenderer.requestGlass(x2, y2, width2, height2, radius, 18.0F, this.getAlpha, smoothing, 0.557F, 0.576F, 0.69F, 0.29F);
                } else {
                    GlassBlurRenderer.requestGlass(x2, y2, width2, height2, radius, 0.0F, this.getAlpha, smoothing, 0.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                Corners corners = this.corners(width, height);
                if (isMirageGlass) {
                    MirageGlassPipeline.requestPanel(x2, y2, width2, height2, radius, this.getAlpha);
                } else {
                    int backgroundColor = this.element != null ? this.element.backgroundColor() : -14935010;
                    HudDraw.fill(this.penalizedPathLength, x, y, width, height, corners, backgroundColor, backgroundColor, backgroundColor, backgroundColor, this.getAlpha);
                }
            }

            PieceStyle.queueGlint(this.penalizedPathLength, this, x, y, width, height, this.corners(width, height));
        }
    }

    public void background(float x, float y, float width, float height) {
        this.background(x, y, width, height, 0.0F);
    }

    private HudContext.Inner_h animationFor(String text, double initial, double stiffness, double damping) {
        HudContext.Inner_h inner = this.ifAbsent.get(text);
        if (inner == null) {
            inner = new HudContext.Inner_h(new Spring(initial, stiffness, damping));
            this.ifAbsent.put(text, inner);
        }

        return inner;
    }

    private static float luminance(int backgroundColor) {
        return ((float)HudColors.getRed(backgroundColor) * 0.2126F + (float)HudColors.getGreen(backgroundColor) * 0.7152F + (float)HudColors.getBlue(backgroundColor) * 0.0722F) / 255.0F;
    }

    public Corners corners(float width, float height) {
        return Corners.round(this.cornerRadiusFor(width, height));
    }

    private float cornerRadiusFor(float width, float height) {
        float f = Math.min(width, height);
        float f1 = Math.min(8.0F, f * 8.0F / 20.0F);
        float roundness = this.element != null ? this.element.roundness() : 0.45F;
        return roundness <= 0.45F ? f1 * roundness / 0.45F : f1 + (f / 2.0F - f1) * (roundness - 0.45F) / 0.55F;
    }

    public float toScreenX(float x) {
        Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
        return matrices.m20() + x * matrices.m00();
    }

    public float toScreenY(float y) {
        Matrix3x2fStack matrices = this.penalizedPathLength.getMatrices();
        return matrices.m21() + y * matrices.m11();
    }

    public float toScreenW(float width) {
        return width * this.penalizedPathLength.getMatrices().m00();
    }

    public boolean alignRight() {
        return this.element.anchor().fx() == 1.0F;
    }

    public float toScreenH(float height) {
        return height * this.penalizedPathLength.getMatrices().m11();
    }

    public float textWidth(MsdfFont semibold, String text, float var3) {
        return semibold.getWidth(text, var3 * 0.945F);
    }

    public void bar(float x, float y, float width, float height, float var5, int color, int color2) {
        this.fill(x, y, width, height, height / 2.0F, color2);
        float f = width * Math.clamp(var5, 0.0F, 1.0F);
        if (f > 0.2F) {
            this.fill(x, y, Math.max(f, Math.min(height, width)), height, height / 2.0F, color);
        }
    }

    public float textRight(MsdfFont semibold, String text, float var3, float var4, float size, int color) {
        float f = this.textWidth(semibold, text, size);
        this.text(semibold, text, var3 - f, var4, size, color);
        return f;
    }

    public int accent() {
        return Paint.accent();
    }

    public void clip(float x, float var2, float innerWidth, float contentHeight) {
        Vector3f vector3f = GuiPrimitives.pose(this.penalizedPathLength).transformPosition(new Vector3f(x, var2, 0.0F));
        Vector3f vector3f2 = GuiPrimitives.pose(this.penalizedPathLength).transformPosition(new Vector3f(x + innerWidth, var2 + contentHeight, 0.0F));
        GuiPrimitives.scissor(
            this.penalizedPathLength,
            (int)Math.floor((double)Math.min(vector3f.x, vector3f2.x)),
            (int)Math.floor((double)Math.min(vector3f.y, vector3f2.y)),
            (int)Math.ceil((double)Math.max(vector3f.x, vector3f2.x)),
            (int)Math.ceil((double)Math.max(vector3f.y, vector3f2.y))
        );
        this.deque.push(Boolean.TRUE);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_h {
        private final Spring spring;
        private long longValue2 = -1L;

        private Inner_h(Spring spring) {
            this.spring = spring;
        }
    }
}
