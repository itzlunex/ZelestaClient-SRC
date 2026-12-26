package zelesta.topka.other.proxy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.Screen;
import zelesta.engine.Client;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ProxyManagerScreen extends Screen implements IMinecraft {
    private static final float FLOAT_VALUE_47 = 320.0F;
    private static final float FLOAT_VALUE_48 = 18.0F;
    private static final float FLOAT_VALUE_49 = 30.0F;
    private static final float FLOAT_VALUE_50 = 3.0F;
    private static final float FLOAT_VALUE_51 = 170.0F;
    private static final float FLOAT_VALUE_52 = 3.5F;
    private static final float FLOAT_VALUE_53 = 15.0F;
    private static final float FLOAT_VALUE_54 = 2.5F;
    private static final float FLOAT_VALUE_55 = 14.0F;
    private static final float FLOAT_VALUE_56 = 2.0F;
    private static final float FLOAT_VALUE_57 = 14.0F;
    private static final float FLOAT_VALUE_58 = 26.0F;
    private static final float FLOAT_VALUE_59 = 13.0F;
    private static final float FLOAT_VALUE_60 = 6.5F;
    private static final float FLOAT_VALUE_61 = 5.5F;
    private static final float FLOAT_VALUE_62 = 260.0F;
    private static final float FLOAT_VALUE_63 = 150.0F;
    private static final float FLOAT_VALUE_64 = 74.0F;
    private static final int INT_VALUE_16 = 1700;
    private static final int INT_VALUE_17 = 10000;
    private static final int COLOR = ColorUtil.getColor(13, 13, 14, 1.0F);
    private static final int COLOR_2 = ColorUtil.getColor(26, 26, 27, 1.0F);
    private static final int COLOR_3 = ColorUtil.getColor(19, 19, 20, 1.0F);
    private static final int COLOR_4 = ColorUtil.getColor(42, 42, 44, 1.0F);
    private static final int COLOR_5 = ColorUtil.getColor(74, 74, 78, 1.0F);
    private static final int COLOR_6 = ColorUtil.getColor(221, 221, 221, 1.0F);
    private static final int COLOR_7 = ColorUtil.getColor(138, 138, 144, 1.0F);
    private static final int COLOR_8 = ColorUtil.getColor(92, 92, 98, 1.0F);
    private static final int COLOR_9 = ColorUtil.getColor(61, 220, 132, 1.0F);
    private static final int COLOR_10 = ColorUtil.getColor(255, 92, 92, 1.0F);
    private static final int COLOR_11 = ColorUtil.getColor(255, 200, 87, 1.0F);
    private static final int FROM = ColorUtil.getColor(233, 233, 236, 1.0F);
    private static final int TO = ColorUtil.getColor(255, 255, 255, 1.0F);
    private static final int COLOR_12 = ColorUtil.getColor(17, 17, 17, 1.0F);
    private final Screen screen3;
    private final Map<String, DecelerateAnimation> map7 = new HashMap<>();
    private final List<ProxyManagerScreen.Data_ei> list3 = new ArrayList<>();
    private final EasedAnimation easedAnimation3 = new EasedAnimation();
    private final Random random = new Random();
    private String text = "";
    private boolean isHovered2;
    private boolean flag10;
    private String text3 = "";
    private int length;
    private float floatValue33;
    private float floatValue34;
    private int intValue4;
    private float floatValue39;
    private float floatValue41;
    private float floatValue42;
    private String text4 = "";
    private long lastTime5;
    private boolean isTesting;
    private boolean flag11;
    private long lastTime6;
    private ProxyManagerScreen.Inner_eq[] innerEqs;
    private float halfFramebufferWidth = -1.0F;
    private float halfFramebufferHeight;
    private float floatValue43;
    private float floatValue44;
    private float floatValue45 = 1.0F;
    private float floatValue46;
    private float floatValue47;
    private float floatValue48;
    private float floatValue49;
    private float floatValue50;
    private float floatValue51;
    private float floatValue52;
    private float floatValue53;
    private float floatValue54;
    private float floatValue55;
    private float floatValue56;
    private float floatValue57;
    private float floatValue58;
    private float floatValue59;
    private float floatValue60;
    private float floatValue61;
    private float floatValue62;
    private float floatValue63;
    private float floatValue64;
    private String text5 = "";
    private String text6 = "";
    private long lastTime7;

    public ProxyManagerScreen(Screen screen) {
        super(Text.literal("Proxy manager"));
        this.screen3 = screen;
    }

    private void drawBackground(float halfFramebufferWidth, float halfFramebufferHeight, float alpha) {
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.replAlpha(COLOR, 0.97F * alpha));
        Unnamed_Ddm.Inner_fn.glow(halfFramebufferWidth / 2.0F - 150.0F, -25.0F, 300.0F, 40.0F, ColorUtil.getColor(255, 0.05F * alpha), 20.0F, 45.0F, 1.0F);
        if (this.innerEqs == null || Math.abs(this.halfFramebufferWidth - halfFramebufferWidth) > 40.0F || Math.abs(this.halfFramebufferHeight - halfFramebufferHeight) > 40.0F) {
            this.createParticles(halfFramebufferWidth, halfFramebufferHeight);
        }

        float f = (this.floatValue46 / halfFramebufferWidth - 0.5F) * 2.0F;
        float f1 = (this.floatValue47 / halfFramebufferHeight - 0.5F) * 2.0F;
        this.floatValue43 = this.floatValue43 + (f - this.floatValue43) * 0.06F;
        this.floatValue44 = this.floatValue44 + (f1 - this.floatValue44) * 0.06F;

        for (ProxyManagerScreen.Inner_eq innerEq : this.innerEqs) {
            innerEq.floatValue2 = innerEq.floatValue2 + innerEq.floatValue5;
            innerEq.floatValue = (float)(
                (double)innerEq.floatValue + Math.sin((double)(innerEq.floatValue2 / 20.0F)) * 0.1F
            );
            float x = wrapCoordinate(innerEq.floatValue - this.floatValue43 * innerEq.floatValue3 * 30.0F, halfFramebufferWidth);
            float y = wrapCoordinate(innerEq.floatValue2 - this.floatValue44 * innerEq.floatValue3 * 30.0F, halfFramebufferHeight);
            Unnamed_Ddm.Inner_fn.rect(
                x,
                y,
                innerEq.floatValue4,
                innerEq.floatValue4,
                ColorUtil.getColor(255, innerEq.floatValue6 * alpha),
                innerEq.floatValue4 / 2.0F
            );
        }
    }

    private void drawButton(Font font, String text, float x, float y, float alpha, boolean isTesting, boolean var7) {
        boolean flagx = !isTesting && MathHelper2.isHovered(this.floatValue46, this.floatValue47, x, y, this.floatValue58, 15.0F);
        float f = this.hoverProgress("tool:" + text, flagx);
        Unnamed_Ddm.Inner_fn.rect(x, y, this.floatValue58, 15.0F, ColorUtil.replAlpha(ColorUtil.getColor(38, 38, 39, 1.0F), alpha), 3.5F);
        Unnamed_Ddm.Inner_fn.rect(
            x, y, this.floatValue58, 15.0F, var7 ? ColorUtil.getColor(58, 32, 34, alpha * f) : ColorUtil.getColor(50, 50, 52, alpha * f), 3.5F
        );
        int color = var7
            ? (
                f > 0.5F
                    ? ColorUtil.replAlpha(ColorUtil.getColor(255, 144, 144, 1.0F), alpha)
                    : ColorUtil.replAlpha(ColorUtil.getColor(255, 176, 176, 1.0F), alpha)
            )
            : ColorUtil.replAlpha(COLOR_6, alpha * (isTesting ? 0.4F : 1.0F));
        font.drawCentered(text, x + this.floatValue58 / 2.0F, y + (15.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, color);
    }

    private ProxyManager manager() {
        return Client.get().proxyManager();
    }

    private void drawBulkModal(float halfFramebufferWidth, float halfFramebufferHeight, float alpha) {
        Font font = FontRegistry.sf_medium;
        Font font2 = FontRegistry.sf_regular;
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.getColor(6, 6, 7, 0.72F * alpha));
        this.floatValue63 = halfFramebufferWidth / 2.0F - 130.0F;
        this.floatValue64 = halfFramebufferHeight / 2.0F - 75.0F + (1.0F - this.modalAnimation().getOutput()) * 5.0F;
        float x = this.floatValue63;
        float y = this.floatValue64;
        Unnamed_Ddm.Inner_fn.rect(x, y, 260.0F, 150.0F, ColorUtil.replAlpha(COLOR_2, alpha), 6.5F);
        Unnamed_Ddm.Inner_fn.outline(x, y, 260.0F, 150.0F, 0.5F, ColorUtil.replAlpha(COLOR_4, alpha), 6.5F);
        font.draw("Bulk add", x + 8.0F, y + 6.5F, 7.5F, ColorUtil.getColor(255, 0.92F * alpha));
        font2.drawWrappedText(
            "One per line. Formats: host:port • user:pass@host:port • socks5://user:pass@host:port • host:port:user:pass",
            x + 8.0F,
            y + 17.0F,
            244.0F,
            ColorUtil.replAlpha(COLOR_7, alpha),
            5.5F
        );
        float x2 = x + 8.0F;
        float y2 = y + 36.0F;
        float w = 244.0F;
        Unnamed_Ddm.Inner_fn.rect(x2, y2, w, 74.0F, ColorUtil.replAlpha(COLOR_3, alpha), 4.5F);
        Unnamed_Ddm.Inner_fn.outline(x2, y2, w, 74.0F, 0.5F, ColorUtil.overCol(COLOR_4, COLOR_5, 1.0F), 4.5F);
        String[] astring = this.text3.isEmpty() ? new String[]{""} : this.text3.split("\n", -1);
        float f5 = font2.getHeight(5.5F) + 1.5F;
        int i = Math.max(1, (int)(68.0F / f5));
        this.intValue4 = Math.max(0, astring.length - i);
        this.floatValue34 = MathHelper2.clamp(this.floatValue34, 0.0F, (float)this.intValue4);
        if (this.text3.length() != this.length) {
            this.length = this.text3.length();
            this.floatValue34 = (float)this.intValue4;
        }

        RenderStateGuard.enable(x2, y2, w, 74.0F, 2.0F);
        float y3 = y2 + 3.0F - this.floatValue33;

        for (String text : astring) {
            if (!text.isEmpty()) {
                font2.draw(text, x2 + 5.0F, y3, 5.5F, ColorUtil.getColor(255, 0.9F * alpha));
            }

            y3 += f5;
        }

        if (System.currentTimeMillis() / 450L % 2L == 0L) {
            String text = astring[astring.length - 1];
            Unnamed_Ddm.Inner_fn.rect(
                x2 + 5.0F + font2.getWidth(text, 5.5F),
                y2 + 3.0F + (float)(astring.length - 1) * f5 - this.floatValue33,
                0.6F,
                font2.getHeight(5.5F) - 0.5F,
                ColorUtil.getColor(255, 0.8F * alpha),
                0.3F
            );
        }

        RenderStateGuard.disable();
        float y4 = y + 150.0F - 8.0F - 16.0F;
        float x3 = x + 260.0F - 8.0F - 40.0F - 3.0F - 44.0F;
        boolean flag1 = MathHelper2.isHovered(this.floatValue46, this.floatValue47, x3, y4, 40.0F, 16.0F);
        float progress = this.hoverProgress("btn:bulk-cancel", flag1);
        Unnamed_Ddm.Inner_fn.rect(
            x3, y4, 40.0F, 16.0F, ColorUtil.overCol(ColorUtil.getColor(38, 38, 39, 1.0F), ColorUtil.getColor(50, 50, 52, 1.0F), progress), 4.0F
        );
        font.drawCentered("Cancel", x3 + 20.0F, y4 + (16.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, ColorUtil.replAlpha(COLOR_6, alpha));
        float x4 = x + 260.0F - 8.0F - 44.0F;
        boolean flagx = MathHelper2.isHovered(this.floatValue46, this.floatValue47, x4, y4, 44.0F, 16.0F);
        float progress2 = this.hoverProgress("btn:bulk-ok", flagx);
        Unnamed_Ddm.Inner_fn.rect(x4, y4, 44.0F, 16.0F, ColorUtil.overCol(FROM, TO, progress2), 4.0F);
        font.drawCentered("Add all", x4 + 22.0F, y4 + (16.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, COLOR_12);
    }

    private static float wrapCoordinate(float var0, float halfFramebufferWidth) {
        return (var0 % halfFramebufferWidth + halfFramebufferWidth) % halfFramebufferWidth;
    }

    private void drawHeader(float halfFramebufferWidth, float alpha) {
        Font font = FontRegistry.sf_bold;
        Font font2 = FontRegistry.sf_medium;
        font.draw("proxy", 8.0F, 6.0F, 11.0F, ColorUtil.getColor(255, 0.92F * alpha));
        font2.draw("manager", 8.0F + font.getWidth("proxy", 11.0F) + 1.0F, 6.0F, 11.0F, ColorUtil.replAlpha(COLOR_7, alpha));
        font2.draw(this.text5, halfFramebufferWidth - 8.0F - font2.getWidth(this.text5, 5.5F), 6.5F, 5.5F, ColorUtil.replAlpha(COLOR_7, 0.7F * alpha));
        font.draw(this.text6, halfFramebufferWidth - 8.0F - font.getWidth(this.text6, 13.0F), 11.5F, 13.0F, ColorUtil.getColor(255, 0.92F * alpha));
    }

    private void showToast(String text) {
        this.text4 = text;
        this.lastTime5 = System.currentTimeMillis();
    }

    private void createParticles(float halfFramebufferWidth, float halfFramebufferHeight) {
        int i = Math.round(halfFramebufferWidth * halfFramebufferHeight / 1600.0F);
        this.innerEqs = new ProxyManagerScreen.Inner_eq[Math.max(24, i)];

        for (int j = 0; j < this.innerEqs.length; j++) {
            float f = this.random.nextFloat();
            this.innerEqs[j] = new ProxyManagerScreen.Inner_eq(
                this.random.nextFloat() * halfFramebufferWidth, this.random.nextFloat() * halfFramebufferHeight, f, f * 0.65F + 0.2F, f * 0.45F + 0.175F, f * 0.5F + 0.28F
            );
        }

        this.halfFramebufferWidth = halfFramebufferWidth;
        this.halfFramebufferHeight = halfFramebufferHeight;
    }

    private void drawControls(float halfFramebufferWidth, float alpha) {
        Font font = FontRegistry.sf_medium;
        Font font2 = FontRegistry.sf_regular;
        this.drawInput(font2, this.text, "host:port   •   $ = bulk", this.floatValue50, this.floatValue51, this.floatValue52, alpha);
        boolean flagx = MathHelper2.isHovered(this.floatValue46, this.floatValue47, this.floatValue53, this.floatValue54, 30.0F, 18.0F);
        float progress = this.hoverProgress("btn:add", flagx);
        Unnamed_Ddm.Inner_fn.rect(this.floatValue53, this.floatValue54, 30.0F, 18.0F, ColorUtil.overCol(FROM, TO, progress), 4.0F);
        font.drawCentered("Add", this.floatValue53 + 15.0F, this.floatValue54 + (18.0F - font.getHeight(6.5F)) / 2.0F, 6.5F, COLOR_12);
        Unnamed_Ddm.Inner_fn.glow(this.floatValue55, this.floatValue56, 320.0F, 170.0F, ColorUtil.getColor(0, 0.06F * alpha), 6.0F, 12.0F, 1.0F);
        Unnamed_Ddm.Inner_fn.rect(this.floatValue55, this.floatValue56, 320.0F, 170.0F, ColorUtil.replAlpha(COLOR_2, alpha), 6.0F);
        Unnamed_Ddm.Inner_fn.outline(this.floatValue55, this.floatValue56, 320.0F, 170.0F, 0.5F, ColorUtil.replAlpha(COLOR_4, alpha), 6.0F);
        boolean isTesting = this.manager().isTesting();
        boolean isEmpty = this.manager().proxies().isEmpty();
        this.drawButton(font, isTesting ? "Testing…" : "Test all", this.floatValue55 + 3.5F, this.floatValue57, alpha, isTesting, false);
        this.drawButton(font, "Remove offline", this.floatValue55 + 3.5F + this.floatValue58 + 2.5F, this.floatValue57, alpha, false, true);
        this.drawButton(
            font, this.flag11 ? "Sure?" : "Clear", this.floatValue55 + 3.5F + (this.floatValue58 + 2.5F) * 2.0F, this.floatValue57, alpha, false, this.flag11
        );
        this.floatValue42 = Math.max(0.0F, (float)this.manager().proxies().size() * 16.0F - this.floatValue62);
        this.floatValue41 = MathHelper2.clamp(this.floatValue41, 0.0F, this.floatValue42);
        RenderStateGuard.enable(this.floatValue59, this.floatValue60, this.floatValue61, this.floatValue62, 2.0F);
        Proxy active = this.manager().getActive();
        this.list3.clear();
        float y = this.floatValue60 - this.floatValue39;

        for (Proxy proxy : this.manager().proxies()) {
            this.drawProxyRow(font2, proxy, proxy == active, y, alpha);
            y += 16.0F;
        }

        RenderStateGuard.disable();
        if (isEmpty) {
            font2.drawCentered(
                "No proxies.",
                this.floatValue59 + this.floatValue61 / 2.0F,
                this.floatValue60 + this.floatValue62 / 2.0F - 3.0F,
                5.5F,
                ColorUtil.replAlpha(COLOR_8, alpha)
            );
        }
    }

    private void drawToast(float halfFramebufferWidth, float alpha) {
        long elapsed = System.currentTimeMillis() - this.lastTime5;
        if (elapsed <= 1700L) {
            float f = Math.min(1.0F, Math.min((float)elapsed / 200.0F, (float)(1700L - elapsed) / 200.0F));
            Font font = FontRegistry.sf_medium;
            float w = font.getWidth(this.text4, 5.5F) + 14.0F;
            float height = 13.0F;
            float x = halfFramebufferWidth / 2.0F - w / 2.0F;
            float y = 5.0F;
            Unnamed_Ddm.Inner_fn.rect(x, y, w, height, ColorUtil.replAlpha(ColorUtil.getColor(38, 38, 39, 1.0F), alpha * f), 4.5F);
            Unnamed_Ddm.Inner_fn.outline(x, y, w, height, 0.5F, ColorUtil.replAlpha(COLOR_4, alpha * f), 4.5F);
            font.drawCentered(this.text4, halfFramebufferWidth / 2.0F, y + (height - font.getHeight(5.5F)) / 2.0F, 5.5F, ColorUtil.getColor(255, 0.92F * alpha * f));
        }
    }

    private void updateClock() {
        long now = System.currentTimeMillis();
        if (this.text5.isEmpty() || now - this.lastTime7 >= 1000L) {
            this.lastTime7 = now;
            LocalDate localDate = LocalDate.now();
            String displayName = localDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            String displayName2 = localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            int dayOfMonth = localDate.getDayOfMonth();
            this.text5 = displayName + ", " + displayName2 + " " + dayOfMonth;
            this.text6 = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        }
    }

    private void drawInput(Font font, String text, String text2, float x, float y, float w, float alpha) {
        boolean flagx = MathHelper2.isHovered(this.floatValue46, this.floatValue47, x, y, w, 18.0F);
        float f = this.hoverProgress("field:address", flagx);
        float progress = this.isHovered2 ? 1.0F : f;
        Unnamed_Ddm.Inner_fn.rect(x, y, w, 18.0F, ColorUtil.replAlpha(COLOR_3, alpha), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(x, y, w, 18.0F, 0.5F, ColorUtil.overCol(COLOR_4, COLOR_5, progress), 4.0F);
        if (text.isEmpty()) {
            font.draw(text2, x + 5.5F, y + (18.0F - font.getHeight(6.5F)) / 2.0F, 6.5F, ColorUtil.replAlpha(COLOR_8, alpha));
        } else {
            font.drawFadingTextReverse(
                text, x + 5.5F, y + (18.0F - font.getHeight(6.5F)) / 2.0F, w - 11.0F, ColorUtil.getColor(255, 0.9F * alpha), 6.5F
            );
        }

        if (this.isHovered2 && System.currentTimeMillis() / 450L % 2L == 0L) {
            Unnamed_Ddm.Inner_fn.rect(
                x + 5.5F + font.getWidth(text, 6.5F),
                y + (18.0F - font.getHeight(6.5F)) / 2.0F,
                0.6F,
                font.getHeight(6.5F) - 1.0F,
                ColorUtil.getColor(255, 0.8F * alpha),
                0.3F
            );
        }
    }

    private void drawStatusDot(Proxy proxy, float x, float y, float alpha) {
        Proxy.Status status = proxy.getStatus();
        if (status == Proxy.Status.CHECKING) {
            float f = 0.45F + 0.55F * (0.5F + 0.5F * (float)Math.sin((double)(System.currentTimeMillis() % 1000L) / 1000.0 * Math.PI * 2.0));
            Unnamed_Ddm.Inner_fn.rect(x, y, 4.0F, 4.0F, ColorUtil.replAlpha(COLOR_11, alpha * f), 2.0F);
        } else if (status != Proxy.Status.OK && status != Proxy.Status.FAIL) {
            Unnamed_Ddm.Inner_fn.rect(x, y, 4.0F, 4.0F, ColorUtil.replAlpha(COLOR_5, alpha), 2.0F);
        } else {
            int color = status == Proxy.Status.OK ? COLOR_9 : COLOR_10;
            Unnamed_Ddm.Inner_fn.glow(x - 2.5F, y - 2.5F, 9.0F, 9.0F, ColorUtil.replAlpha(color, 0.55F * alpha), 2.0F, 4.5F, 1.0F);
            Unnamed_Ddm.Inner_fn.rect(x, y, 4.0F, 4.0F, ColorUtil.replAlpha(color, alpha), 2.0F);
        }
    }

    private float hoverProgress(String text, boolean var2) {
        DecelerateAnimation ifAbsent = this.map7.computeIfAbsent(text, text2 -> new DecelerateAnimation(150, 1.0));
        ifAbsent.setDirection(var2 ? Direction.FORWARDS : Direction.BACKWARDS);
        return ifAbsent.getOutput();
    }

    private DecelerateAnimation modalAnimation() {
        DecelerateAnimation ifAbsent = this.map7.computeIfAbsent("modal", text -> new DecelerateAnimation(220, 1.0));
        ifAbsent.setDirection(this.flag10 ? Direction.FORWARDS : Direction.BACKWARDS);
        return ifAbsent;
    }

    private void drawProxyRow(Font font, Proxy proxy, boolean var3, float y, float alpha) {
        boolean flagx = MathHelper2.isHovered(this.floatValue46, this.floatValue47, this.floatValue59, y, this.floatValue61, 14.0F);
        String s1 = proxy.key();
        float f = this.hoverProgress("row:" + s1, flagx);
        if (f > 0.01F) {
            Unnamed_Ddm.Inner_fn.rect(this.floatValue59, y, this.floatValue61, 14.0F, ColorUtil.getColor(32, 32, 33, alpha * f), 3.5F);
        }

        if (var3) {
            Unnamed_Ddm.Inner_fn.outline(this.floatValue59, y, this.floatValue61, 14.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 0.55F * alpha), 3.5F);
        }

        float x = this.floatValue59 + 4.0F;
        float y2 = y + 5.0F;
        this.drawStatusDot(proxy, x, y2, alpha);
        float y3 = y + (14.0F - font.getHeight(6.5F)) / 2.0F;
        int color = var3 ? ColorUtil.getColor(255, 0.9F * alpha) : ColorUtil.replAlpha(COLOR_6, 0.75F * alpha);
        font.drawFadingText(proxy.label(), this.floatValue59 + 12.0F, y3, this.floatValue61 - 14.0F - 26.0F - 13.0F - 20.0F, color, 6.5F);
        String text = this.statusText(proxy);
        if (!text.isEmpty()) {
            float f4 = this.floatValue59 + this.floatValue61 - 14.0F - 26.0F - 13.0F - 4.0F;
            float x2 = f4 - font.getWidth(text, 5.5F);
            int color2 = proxy.getStatus() == Proxy.Status.FAIL ? ColorUtil.replAlpha(COLOR_10, 0.6F * alpha) : ColorUtil.replAlpha(COLOR_7, alpha);
            font.draw(text, x2, y + (14.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, color2);
        }

        float centerX = this.floatValue59 + this.floatValue61 - 14.0F - 26.0F - 6.5F;
        float f10 = y + 4.0F;
        int color2 = proxy.isFavorite() ? ColorUtil.replAlpha(COLOR_11, alpha) : ColorUtil.replAlpha(COLOR_8, 0.8F * alpha);
        FontRegistry.sf_regular.drawCentered("★", centerX, y3, 6.5F, color2);
        float f6 = this.floatValue59 + this.floatValue61 - 14.0F - 26.0F;
        boolean flag1 = MathHelper2.isHovered(this.floatValue46, this.floatValue47, f6, y, 26.0F, 14.0F);
        String s2 = proxy.key();
        float f7 = this.hoverProgress("test:" + s2, flag1);
        if (f7 > 0.01F) {
            Unnamed_Ddm.Inner_fn.rect(f6 + 1.0F, y + 2.0F, 24.0F, 10.0F, ColorUtil.getColor(38, 38, 39, alpha * f7), 3.0F);
        }

        int color3 = ColorUtil.replAlpha(COLOR_6, alpha * (0.6F + 0.4F * f7));
        Font font2 = FontRegistry.sf_medium;
        font2.drawCentered("Test", f6 + 13.0F, y + (14.0F - font2.getHeight(5.5F)) / 2.0F, 5.5F, color3);
        boolean flag2x = MathHelper2.isHovered(this.floatValue46, this.floatValue47, this.floatValue59 + this.floatValue61 - 14.0F, y, 14.0F, 14.0F);
        String s3 = proxy.key();
        float f8 = this.hoverProgress("del:" + s3, flag2x);
        int color4 = f8 > 0.5F ? ColorUtil.getColor(235, 70, 70, alpha) : ColorUtil.getColor(255, alpha * 0.35F);
        FontRegistry.icon.drawCentered("Q", this.floatValue59 + this.floatValue61 - 7.0F, y + 7.0F - 2.0F, 4.0F, color4);
        this.list3.add(new ProxyManagerScreen.Data_ei(proxy, this.floatValue59, y, this.floatValue61, 14.0F));
    }

    private String statusText(Proxy proxy) {
        return switch (proxy.getStatus()) {
            case CHECKING -> "…";
            case OK -> {
                int ping = proxy.getPing();
                yield ping + " ms";
            }
            case FAIL -> "offline";
            case UNKNOWN -> "";
        };
    }

    private void removeOffline() {
        int removeFailed = this.manager().removeFailed();
        this.showToast(removeFailed > 0 ? "Removed " + removeFailed : "Nothing to remove");
    }

    private void importBulk() {
        ArrayList list = new ArrayList();
        int i = 0;

        for (String s : this.text3.split("\n", -1)) {
            String s1 = s.trim();
            if (!s1.isEmpty() && !s1.startsWith("#")) {
                Proxy proxy = ProxyParser.parse(s1);
                if (proxy == null) {
                    i++;
                } else {
                    list.add(proxy);
                }
            }
        }

        int[] aint = this.manager().addAll(list);
        int j = aint[0];
        int k = aint[1];
        this.text3 = "";
        this.length = 0;
        this.closeBulkModal();
        if (j > 0) {
            String s4 = k > 0 ? " · skipped " + k : "";
            String s3 = i > 0 ? " · invalid " + i : "";
            this.showToast("Added " + j + s4 + s3);
        } else if (k > 0) {
            this.showToast("All duplicates (" + k + ")");
        } else {
            this.showToast("Nothing added");
        }
    }

    private void openBulkModal() {
        this.flag10 = true;
    }

    private void appendBulkText(String text) {
        if (!text.isEmpty()) {
            this.text3 = truncate(this.text3 + text, 10000);
        }
    }

    private void testAll() {
        if (this.manager().proxies().isEmpty()) {
            this.showToast("List empty");
        } else {
            this.manager().testAll();
        }
    }

    private static String truncate(String text, int var1) {
        return text.length() > var1 ? text.substring(0, var1) : text;
    }

    private boolean isControlDown() {
        return InputUtil.isKeyPressed(mc.getWindow(), 341) || InputUtil.isKeyPressed(mc.getWindow(), 345);
    }

    private void addProxies() {
        String text = this.text.trim();
        if (!text.isEmpty()) {
            int i = 0;
            int j = 0;
            int k = 0;

            for (String s1 : text.split("[\\s,;]+")) {
                Proxy proxy = ProxyParser.parse(s1);
                if (proxy == null) {
                    k++;
                } else if (this.manager().add(proxy)) {
                    i++;
                } else {
                    j++;
                }
            }

            if (i == 0) {
                this.showToast(j > 0 ? "Already exists" : "Invalid format");
            } else {
                this.text = "";
                this.isHovered2 = false;
                String s4 = j > 0 ? " · skipped " + j : "";
                String s3 = k > 0 ? " · invalid " + k : "";
                this.showToast("Added " + i + s4 + s3);
            }
        }
    }

    private void closeBulkModal() {
        this.flag10 = false;
    }

    private boolean isHovered(float var1, float var2, float x, float y, float w, float h) {
        return MathHelper2.isHovered(var1, var2, x, y, w, h);
    }

    private void clearAll() {
        if (!this.flag11) {
            if (this.manager().proxies().isEmpty()) {
                this.showToast("List empty");
            } else {
                this.flag11 = true;
                this.lastTime6 = System.currentTimeMillis();
                this.showToast("Click again to confirm");
            }
        } else {
            this.flag11 = false;
            this.showToast(this.manager().clear() ? "Cleared" : "List empty");
        }
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        float f = 2.0F;
        float scaleFactor = (float)mc.getWindow().getScaleFactor();
        this.floatValue45 = f / scaleFactor;
        float halfFramebufferWidth = (float)mc.getWindow().getScaledWidth() / this.floatValue45;
        float halfFramebufferHeight = (float)mc.getWindow().getScaledHeight() / this.floatValue45;
        this.floatValue46 = (float)var2 / this.floatValue45;
        this.floatValue47 = (float)var3 / this.floatValue45;
        this.easedAnimation3.update();
        float alpha = this.easedAnimation3.get();
        this.floatValue39 = this.floatValue39 + (this.floatValue41 - this.floatValue39) * 0.2F;
        this.floatValue33 = this.floatValue33 + (this.floatValue34 - this.floatValue33) * 0.2F;
        this.floatValue48 = halfFramebufferWidth / 2.0F - 160.0F;
        float f5 = 191.0F;
        this.floatValue49 = halfFramebufferHeight / 2.0F - f5 / 2.0F + (1.0F - alpha) * 10.0F;
        this.floatValue50 = this.floatValue48;
        this.floatValue51 = this.floatValue49;
        this.floatValue52 = 287.0F;
        this.floatValue53 = this.floatValue48 + this.floatValue52 + 3.0F;
        this.floatValue54 = this.floatValue49;
        this.floatValue55 = this.floatValue48;
        this.floatValue56 = this.floatValue49 + 18.0F + 3.0F;
        this.floatValue57 = this.floatValue56 + 3.5F;
        this.floatValue58 = 102.666664F;
        this.floatValue59 = this.floatValue55 + 3.5F;
        this.floatValue60 = this.floatValue57 + 15.0F + 3.5F;
        this.floatValue61 = 313.0F;
        this.floatValue62 = this.floatValue56 + 170.0F - 3.5F - this.floatValue60;
        this.updateClock();
        Render2D.beginOverlay();
        this.drawBackground(halfFramebufferWidth, halfFramebufferHeight, alpha);
        this.drawHeader(halfFramebufferWidth, alpha);
        this.drawControls(halfFramebufferWidth, alpha);
        this.drawToast(halfFramebufferWidth, alpha);
        float output = this.modalAnimation().getOutput();
        if (output > 0.01F) {
            this.drawBulkModal(halfFramebufferWidth, halfFramebufferHeight, alpha * output);
        }

        boolean isTesting = this.manager().isTesting();
        if (this.isTesting && !isTesting) {
            this.showToast(this.manager().countOnline() + "/" + this.manager().proxies().size() + " online");
        }

        this.isTesting = isTesting;
        if (this.flag11 && System.currentTimeMillis() - this.lastTime6 > 3000L) {
            this.flag11 = false;
        }

        Render2D.endOverlay();
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (this.flag10) {
            if (keyInput.key() == 256) {
                this.closeBulkModal();
                return true;
            } else if (keyInput.key() == 257) {
                if (this.isControlDown()) {
                    this.importBulk();
                } else {
                    this.appendBulkText("\n");
                }

                return true;
            } else if (keyInput.key() == 259 && !this.text3.isEmpty()) {
                this.text3 = this.text3.substring(0, this.text3.length() - 1);
                return true;
            } else if (keyInput.key() == 86 && this.isControlDown()) {
                this.appendBulkText(mc.keyboard.getClipboard().replace("\r\n", "\n").replace('\r', '\n'));
                return true;
            } else {
                return true;
            }
        } else if (this.isHovered2) {
            if (keyInput.key() == 257) {
                this.addProxies();
                return true;
            } else if (keyInput.key() == 259 && !this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
                return true;
            } else if (keyInput.key() == 256) {
                this.isHovered2 = false;
                return true;
            } else {
                return true;
            }
        } else if (keyInput.key() == 256) {
            this.client.setScreen(this.screen3);
            return true;
        } else {
            return super.keyPressed(keyInput);
        }
    }

    public boolean charTyped(CharInput charInput) {
        if (!charInput.isValidChar()) {
            return super.charTyped(charInput);
        } else if (this.flag10) {
            this.appendBulkText(charInput.asString());
            return true;
        } else if (this.isHovered2) {
            if (charInput.asString().equals("$")) {
                this.text = "";
                this.openBulkModal();
                return true;
            } else {
                if (this.text.length() < 256) {
                    this.text = this.text + charInput.asString();
                }

                return true;
            }
        } else {
            return super.charTyped(charInput);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.flag10) {
            float f = FontRegistry.sf_regular.getHeight(5.5F) + 1.5F;
            this.floatValue34 = MathHelper2.clamp((float)((double)this.floatValue34 - var7 * (double)f), 0.0F, (float)this.intValue4);
            return true;
        } else {
            this.floatValue41 = MathHelper2.clamp((float)((double)this.floatValue41 - var7 * 24.0), 0.0F, this.floatValue42);
            return true;
        }
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (click.button() != 0) {
            return super.mouseClicked(click, var2);
        } else {
            float f = (float)(click.x() / (double)this.floatValue45);
            float f1 = (float)(click.y() / (double)this.floatValue45);
            if (this.modalAnimation().getOutput() > 0.5F) {
                float x = this.floatValue63;
                float y = this.floatValue64;
                float y2 = y + 150.0F - 8.0F - 16.0F;
                float x2 = x + 260.0F - 8.0F - 40.0F - 3.0F - 44.0F;
                float x3 = x + 260.0F - 8.0F - 44.0F;
                if (this.isHovered(f, f1, x3, y2, 44.0F, 16.0F)) {
                    this.importBulk();
                    return true;
                } else if (this.isHovered(f, f1, x2, y2, 40.0F, 16.0F)) {
                    this.closeBulkModal();
                    return true;
                } else {
                    if (!this.isHovered(f, f1, x, y, 260.0F, 150.0F)) {
                        this.closeBulkModal();
                    }

                    return true;
                }
            } else {
                this.isHovered2 = this.isHovered(f, f1, this.floatValue50, this.floatValue51, this.floatValue52, 18.0F);
                if (this.isHovered2) {
                    return true;
                } else if (this.isHovered(f, f1, this.floatValue53, this.floatValue54, 30.0F, 18.0F)) {
                    this.addProxies();
                    return true;
                } else if (this.isHovered(f, f1, this.floatValue55 + 3.5F, this.floatValue57, this.floatValue58, 15.0F)) {
                    this.testAll();
                    return true;
                } else if (this.isHovered(f, f1, this.floatValue55 + 3.5F + this.floatValue58 + 2.5F, this.floatValue57, this.floatValue58, 15.0F)) {
                    this.removeOffline();
                    return true;
                } else if (this.isHovered(f, f1, this.floatValue55 + 3.5F + (this.floatValue58 + 2.5F) * 2.0F, this.floatValue57, this.floatValue58, 15.0F)) {
                    this.clearAll();
                    return true;
                } else {
                    for (ProxyManagerScreen.Data_ei data : this.list3) {
                        if (this.isHovered(
                            f, f1, data.x, data.y, data.w, data.h
                        )) {
                            if (this.isHovered(
                                f, f1, data.x + data.w - 14.0F, data.y, 14.0F, 14.0F
                            )) {
                                this.manager().remove(data.proxy);
                                return true;
                            }

                            if (this.isHovered(
                                f, f1, data.x + data.w - 14.0F - 26.0F, data.y, 26.0F, 14.0F
                            )) {
                                this.manager().test(data.proxy);
                                return true;
                            }

                            if (this.isHovered(
                                f,
                                f1,
                                data.x + data.w - 14.0F - 26.0F - 13.0F,
                                data.y,
                                13.0F,
                                14.0F
                            )) {
                                this.manager().toggleFavorite(data.proxy);
                                return true;
                            }

                            this.manager().toggleActive(data.proxy);
                            return true;
                        }
                    }

                    return true;
                }
            }
        }
    }

    public void close() {
        this.client.setScreen(this.screen3);
    }

    public void init() {
        this.easedAnimation3.set(0.0);
        this.easedAnimation3.run(1.0, 0.45F, Easings.IOS);
    }

    public boolean shouldPause() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ei(Proxy proxy, float x, float y, float w, float h) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_eq {
        private float floatValue;
        private float floatValue2;
        private final float floatValue3;
        private final float floatValue4;
        private final float floatValue5;
        private final float floatValue6;

        private Inner_eq(float var1, float var2, float var3, float w, float var5, float var6) {
            this.floatValue = var1;
            this.floatValue2 = var2;
            this.floatValue3 = var3;
            this.floatValue4 = w;
            this.floatValue5 = var5;
            this.floatValue6 = var6;
        }
    }
}
