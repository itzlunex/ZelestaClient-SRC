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
    private float floatValue = 1.0F;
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
    private Map<String, HudContext.Inner_h> map2;
    private final Map<String, long[]> map3 = new HashMap<>();
    private long longValue;

    private void priv_qk(Matrix3x2fStack var1, float var2, float var3, float var4, float var5) {
        float f = var4;
        float f1 = var4;
        float f2 = var1.m00() * this.floatValue;
        float f3 = var1.m11() * this.floatValue;
        float f4 = this.floatValue * (this.element != null ? this.element.scaleFactor() : 1.0F);
        if (var1.m01() == 0.0F && var1.m10() == 0.0F && f4 > 0.0F) {
            f = priv_rk(var4 * f4, var5) / f4;
            f1 = f;
            var2 += (var4 - f) / 2.0F;
            var3 += (var4 - f) / 2.0F;
        }

        float f5 = this.priv_kk();
        if (var1.m01() == 0.0F && var1.m10() == 0.0F && f2 > 0.0F && f3 > 0.0F && f5 > 0.001F) {
            float f6 = var1.m20() * this.floatValue;
            float f7 = var1.m21() * this.floatValue;
            var2 += (priv_dk(var2, f6, f2) - var2) * f5;
            var3 += (priv_dk(var3, f7, f3) - var3) * f5;
        }

        var1.translate(var2, var3).scale(f / var5, f1 / var5);
    }

    public float snapTextX(float var1) {
        float f = this.priv_kk();
        if (f <= 0.001F) {
            return var1;
        } else {
            Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
            float f1 = matrix3x2fstack.m00() * this.floatValue;
            if (matrix3x2fstack.m01() == 0.0F && matrix3x2fstack.m10() == 0.0F && !(f1 <= 0.0F)) {
                float f2 = matrix3x2fstack.m20() * this.floatValue;
                return var1 + (priv_dk(var1, f2, f1) - var1) * f;
            } else {
                return var1;
            }
        }
    }

    public float snapTextY(float var1) {
        float f = this.priv_kk();
        if (f <= 0.001F) {
            return var1;
        } else {
            Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
            float f1 = matrix3x2fstack.m11() * this.floatValue;
            if (matrix3x2fstack.m01() == 0.0F && matrix3x2fstack.m10() == 0.0F && !(f1 <= 0.0F)) {
                float f2 = matrix3x2fstack.m21() * this.floatValue;
                return var1 + (priv_dk(var1, f2, f1) - var1) * f;
            } else {
                return var1;
            }
        }
    }

    public void slotItem(ItemStack var1, float var2, float var3, float var4) {
        float f = (var4 - 14.0F) / 2.0F;
        this.item(var1, var2 + f, var3 + f, 14.0F);
    }

    private static float priv_dk(float var0, float var1, float var2) {
        return ((float)Math.round(var1 + var0 * var2) - var1) / var2;
    }

    private float priv_kk() {
        return this.element != null ? this.element.crispness() : 1.0F;
    }

    private static float priv_rk(float var0, float var1) {
        int i = Math.max(1, Math.round(var0 / var1));
        float f = (float)i * var1;
        return Math.abs(f - var0) <= var1 * 0.25F ? f : (float)Math.max(1, Math.round(var0));
    }

    public void getAction(RegistryEntry<StatusEffect> var1, float var2, float var3, float var4) {
        Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
        matrix3x2fstack.pushMatrix();

        try {
            this.priv_qk(matrix3x2fstack, var2, var3, var4, 18.0F);
            this.penalizedPathLength.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(var1), 0, 0, 18, 18, ColorHelper.getWhite(this.getAlpha));
        } finally {
            matrix3x2fstack.popMatrix();
        }
    }

    public void face(Identifier var1, float var2, float var3, float var4, float var5) {
        TextureQuads.playerFace(this.penalizedPathLength, var1, var2, var3, var4, Corners.themed(var5), this.getAlpha);
    }

    public void itemSmooth(ItemStack var1, float var2, float var3) {
        if (var1 != null && !var1.isEmpty()) {
            this.penalizedPathLength.getMatrices().pushMatrix();
            this.penalizedPathLength.getMatrices().translate(var2, var3);
            Unnamed_Dj.render(this.penalizedPathLength, var1, 0, 0, this.getAlpha);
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

    public void quad(float var1, float var2, float var3, float var4, int var5) {
        Shapes.quad(this.penalizedPathLength, var1, var2, var3, var4, HudColors.fade(var5, this.getAlpha));
    }

    public float animate(String var1, float var2, float var3, double var4, double var6) {
        HudContext.Inner_h hudcontext$inner_h = this.priv_zk(var1, (double)var2, var4, var6);
        Spring spring = hudcontext$inner_h.spring;
        long i = hudcontext$inner_h.longValue;
        hudcontext$inner_h.longValue = this.longValue;
        long[] along = this.map3.get(this.element.id());
        if (i >= 0L && along != null && i < along[1]) {
            spring.snap((double)var2);
        }

        float f = spring.setOwner((double)var3).getFloat();
        if (Math.abs(f - var3) > 0.02F || Math.abs(spring.velocity()) > 0.05) {
            this.element.markMotion();
        }

        return f;
    }

    public float animate(String var1, float var2, double var3, double var5) {
        return this.animate(var1, var2, var2, var3, var5);
    }

    public void fill(float var1, float var2, float var3, float var4, float var5, int var6) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
            HudDraw.fill(
                this.penalizedPathLength,
                var1,
                var2,
                var3,
                var4,
                Corners.round(Math.min(var5, Math.min(var3, var4) / 2.0F)),
                var6,
                var6,
                var6,
                var6,
                this.getAlpha
            );
        }
    }

    public void element(HudElement var1, float var2) {
        this.element = var1;
        this.getAlpha = var2;
        this.map2 = this.map.computeIfAbsent(var1.id(), var0 -> new HashMap<>());
        long[] along = this.map3.computeIfAbsent(var1.id(), var0 -> new long[]{-1L, -1L});
        if (along[0] != this.longValue) {
            along[1] = along[0];
            along[0] = this.longValue;
        }

        boolean flag = var1.background() == HudElement.Background.GLASS && PieceStyle.isLiquidGlass();

        this.getName = switch (var1.background()) {
            case GLASS -> flag ? PieceStyle.txtColor() : this.glass.getName;
            case SOLID -> priv_sk(var1.backgroundColor()) > 0.55F ? -14935010 : -1;
            case NONE -> -1;
        };
        this.secondary = HudColors.fade(this.getName, flag ? 0.88F : 0.62F);
    }

    public HudElement element() {
        return this.element;
    }

    public float text(MsdfFont var1, String var2, float var3, float var4, float var5, int var6) {
        var5 *= 0.945F;
        int i = HudColors.fade(var6, this.getAlpha);
        if (this.element.background() == HudElement.Background.NONE) {
            int j = HudColors.withAlpha(0, Math.round((float)HudColors.getAlpha(i) * 0.5F));
            var1.renderPreparedDraws(this.penalizedPathLength, var2, var3 + 0.6F, var4 + 0.6F, var5, j);
        }

        return var1.renderPreparedDraws(this.penalizedPathLength, var2, var3, var4, var5, i);
    }

    public void item(ItemStack var1, float var2, float var3, float var4) {
        if (var1 != null && !var1.isEmpty() && !(var4 <= 0.0F)) {
            Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
            matrix3x2fstack.pushMatrix();

            try {
                this.priv_qk(matrix3x2fstack, var2, var3, var4, 16.0F);
                Unnamed_Dj.render(this.penalizedPathLength, var1, 0, 0, this.getAlpha);
            } finally {
                matrix3x2fstack.popMatrix();
            }
        }
    }

    public boolean beginPhase(DrawContext var1, float var2, boolean var3) {
        this.penalizedPathLength = var1;
        this.partialTick = var2;
        this.preview = var3;
        this.floatValue = (float)this.mc.getWindow().getScaleFactor();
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

    public void forget(HudElement var1) {
        Map mapx = this.map.get(var1.id());
        if (mapx != null) {
            mapx.clear();
        }

        PieceStyle.forget(var1.id());
    }

    public void icon(int var1, float var2, float var3, float var4, int var5) {
        if (this.textures != null && var1 != 0) {
            int i = HudColors.fade(var5, this.getAlpha);
            int j = Paint.gradient(var5) ? HudColors.fade(Paint.gradientEnd(), this.getAlpha) : i;
            this.textures.drawIcon(this.penalizedPathLength, var1, var2, var3, var4, i, j);
        }
    }

    public Spring spring(String var1, double var2, double var4, double var6) {
        return this.priv_zk(var1, var2, var4, var6).spring;
    }

    public boolean alignCenter() {
        return this.element.anchor().fx() == 0.5F;
    }

    public boolean alignBottom() {
        return this.element.anchor().fy() == 1.0F;
    }

    public float centeredText(MsdfFont var1, String var2, float var3, float var4, float var5, int var6) {
        float f = var1.centeredBaseline(var4, var5 * 0.945F);
        return this.textAtBaseline(var1, var2, var3, f, var5, var6);
    }

    public float textAtBaseline(MsdfFont var1, String var2, float var3, float var4, float var5, int var6) {
        var5 *= 0.945F;
        boolean flag = Paint.gradient(var6);
        var6 = HudColors.fade(var6, this.getAlpha);
        if (this.element.background() == HudElement.Background.NONE) {
            int i = HudColors.withAlpha(0, Math.round((float)HudColors.getAlpha(var6) * 0.5F));
            var1.drawAtBaseline(this.penalizedPathLength, var2, var3 + 0.6F, var4 + 0.6F, var5, i);
        }

        return flag
            ? var1.drawGradientAtBaseline(this.penalizedPathLength, var2, var3, var4, var5, var6, HudColors.fade(Paint.gradientEnd(), this.getAlpha))
            : var1.drawAtBaseline(this.penalizedPathLength, var2, var3, var4, var5, var6);
    }

    public void ring(float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        float f = var3 * 2.0F;
        Corners corners = Corners.round(var3);
        if (HudColors.getAlpha(var7) > 0) {
            HudDraw.border(this.penalizedPathLength, var1 - var3, var2 - var3, f, f, corners, var4, var7, this.getAlpha);
        }

        float f1 = Math.clamp(var5, 0.0F, 1.0F);
        int i = Paint.gradient(var6) ? Paint.gradientEnd() : var6;
        if (!(f1 <= 0.001F)) {
            if (f1 >= 0.999F) {
                Gradient gradient = i == var6 ? Gradient.solid(var6) : Gradient.conic(-90.0F, var6, i);
                HudDraw.border(this.penalizedPathLength, var1 - var3, var2 - var3, f, f, corners, var4, gradient, this.getAlpha);
            } else {
                int j = HudColors.withAlpha(var6, 0);
                float f2 = 1.0F - f1;
                Gradient gradient1 = Gradient.conic(-90.0F, j, j, var6, i).withStops(0.0F, f2, Math.min(1.0F, f2 + 0.002F), 1.0F);
                HudDraw.border(this.penalizedPathLength, var1 - var3, var2 - var3, f, f, corners, var4, gradient1, this.getAlpha);
            }
        }
    }

    public void background(float var1, float var2, float var3, float var4, float var5) {
        if (!(var3 <= 0.0F) && !(var4 <= 0.0F) && !(this.getAlpha <= 0.004F)) {
            boolean flag = PieceStyle.isSmokeGlass();
            boolean flag1 = PieceStyle.isMirageGlass();
            boolean flag2 = PieceStyle.isLiquidGlass();
            float f = this.toScreenX(var1);
            float f1 = this.toScreenY(var2);
            float f2 = this.toScreenW(var3);
            float f3 = this.toScreenH(var4);
            float f4 = this.toScreenH(this.priv_hk(var3, var4));
            if (flag2) {
                float f5 = this.toScreenH(PieceStyle.glassRadius(var3, var4));
                PieceStyle.requestLiquidGlass(f, f1, f2, f3, f5, f5, f5, f5, this.getAlpha, var5);
            } else if (flag) {
                GlassUi.requestSmokeGlass(f, f1, f2, f3, f4, this.getAlpha, var5);
                PieceStyle.smokeSheen(this, var1, var2, var3, var4, this.corners(var3, var4));
            } else if (var5 > 0.01F) {
                if (flag1) {
                    GlassBlurRenderer.requestGlass(f, f1, f2, f3, f4, 18.0F, this.getAlpha, var5, 0.557F, 0.576F, 0.69F, 0.29F);
                } else {
                    GlassBlurRenderer.requestGlass(f, f1, f2, f3, f4, 0.0F, this.getAlpha, var5, 0.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                Corners corners = this.corners(var3, var4);
                if (flag1) {
                    MirageGlassPipeline.requestPanel(f, f1, f2, f3, f4, this.getAlpha);
                } else {
                    int i = this.element != null ? this.element.backgroundColor() : -14935010;
                    HudDraw.fill(this.penalizedPathLength, var1, var2, var3, var4, corners, i, i, i, i, this.getAlpha);
                }
            }

            PieceStyle.queueGlint(this.penalizedPathLength, this, var1, var2, var3, var4, this.corners(var3, var4));
        }
    }

    public void background(float var1, float var2, float var3, float var4) {
        this.background(var1, var2, var3, var4, 0.0F);
    }

    private HudContext.Inner_h priv_zk(String var1, double var2, double var4, double var6) {
        HudContext.Inner_h hudcontext$inner_h = this.map2.get(var1);
        if (hudcontext$inner_h == null) {
            hudcontext$inner_h = new HudContext.Inner_h(new Spring(var2, var4, var6));
            this.map2.put(var1, hudcontext$inner_h);
        }

        return hudcontext$inner_h;
    }

    private static float priv_sk(int var0) {
        return ((float)HudColors.getRed(var0) * 0.2126F + (float)HudColors.getGreen(var0) * 0.7152F + (float)HudColors.getBlue(var0) * 0.0722F) / 255.0F;
    }

    public Corners corners(float var1, float var2) {
        return Corners.round(this.priv_hk(var1, var2));
    }

    private float priv_hk(float var1, float var2) {
        float f = Math.min(var1, var2);
        float f1 = Math.min(8.0F, f * 8.0F / 20.0F);
        float f2 = this.element != null ? this.element.roundness() : 0.45F;
        return f2 <= 0.45F ? f1 * f2 / 0.45F : f1 + (f / 2.0F - f1) * (f2 - 0.45F) / 0.55F;
    }

    public float toScreenX(float var1) {
        Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
        return matrix3x2fstack.m20() + var1 * matrix3x2fstack.m00();
    }

    public float toScreenY(float var1) {
        Matrix3x2fStack matrix3x2fstack = this.penalizedPathLength.getMatrices();
        return matrix3x2fstack.m21() + var1 * matrix3x2fstack.m11();
    }

    public float toScreenW(float var1) {
        return var1 * this.penalizedPathLength.getMatrices().m00();
    }

    public boolean alignRight() {
        return this.element.anchor().fx() == 1.0F;
    }

    public float toScreenH(float var1) {
        return var1 * this.penalizedPathLength.getMatrices().m11();
    }

    public float textWidth(MsdfFont var1, String var2, float var3) {
        return var1.getWidth(var2, var3 * 0.945F);
    }

    public void bar(float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
        this.fill(var1, var2, var3, var4, var4 / 2.0F, var7);
        float f = var3 * Math.clamp(var5, 0.0F, 1.0F);
        if (f > 0.2F) {
            this.fill(var1, var2, Math.max(f, Math.min(var4, var3)), var4, var4 / 2.0F, var6);
        }
    }

    public float textRight(MsdfFont var1, String var2, float var3, float var4, float var5, int var6) {
        float f = this.textWidth(var1, var2, var5);
        this.text(var1, var2, var3 - f, var4, var5, var6);
        return f;
    }

    public int accent() {
        return Paint.accent();
    }

    public void clip(float var1, float var2, float var3, float var4) {
        Vector3f vector3f = GuiPrimitives.pose(this.penalizedPathLength).transformPosition(new Vector3f(var1, var2, 0.0F));
        Vector3f vector3f1 = GuiPrimitives.pose(this.penalizedPathLength).transformPosition(new Vector3f(var1 + var3, var2 + var4, 0.0F));
        GuiPrimitives.scissor(
            this.penalizedPathLength,
            (int)Math.floor((double)Math.min(vector3f.x, vector3f1.x)),
            (int)Math.floor((double)Math.min(vector3f.y, vector3f1.y)),
            (int)Math.ceil((double)Math.max(vector3f.x, vector3f1.x)),
            (int)Math.ceil((double)Math.max(vector3f.y, vector3f1.y))
        );
        this.deque.push(Boolean.TRUE);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_h {
        private final Spring spring;
        private long longValue = -1L;

        private Inner_h(Spring var1) {
            this.spring = var1;
        }
    }
}
