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
    private static final float FLOAT_VALUE = 320.0F;
    private static final float FLOAT_VALUE_2 = 18.0F;
    private static final float FLOAT_VALUE_3 = 30.0F;
    private static final float FLOAT_VALUE_4 = 3.0F;
    private static final float FLOAT_VALUE_5 = 170.0F;
    private static final float FLOAT_VALUE_6 = 3.5F;
    private static final float FLOAT_VALUE_7 = 15.0F;
    private static final float FLOAT_VALUE_8 = 2.5F;
    private static final float FLOAT_VALUE_9 = 14.0F;
    private static final float FLOAT_VALUE_10 = 2.0F;
    private static final float FLOAT_VALUE_11 = 14.0F;
    private static final float FLOAT_VALUE_12 = 26.0F;
    private static final float FLOAT_VALUE_13 = 13.0F;
    private static final float FLOAT_VALUE_14 = 6.5F;
    private static final float FLOAT_VALUE_15 = 5.5F;
    private static final float FLOAT_VALUE_16 = 260.0F;
    private static final float FLOAT_VALUE_17 = 150.0F;
    private static final float FLOAT_VALUE_18 = 74.0F;
    private static final int INT_VALUE = 1700;
    private static final int INT_VALUE_2 = 10000;
    private static final int INT_VALUE_3 = ColorUtil.getColor(13, 13, 14, 1.0F);
    private static final int INT_VALUE_4 = ColorUtil.getColor(26, 26, 27, 1.0F);
    private static final int INT_VALUE_5 = ColorUtil.getColor(19, 19, 20, 1.0F);
    private static final int INT_VALUE_6 = ColorUtil.getColor(42, 42, 44, 1.0F);
    private static final int INT_VALUE_7 = ColorUtil.getColor(74, 74, 78, 1.0F);
    private static final int INT_VALUE_8 = ColorUtil.getColor(221, 221, 221, 1.0F);
    private static final int INT_VALUE_9 = ColorUtil.getColor(138, 138, 144, 1.0F);
    private static final int INT_VALUE_10 = ColorUtil.getColor(92, 92, 98, 1.0F);
    private static final int INT_VALUE_11 = ColorUtil.getColor(61, 220, 132, 1.0F);
    private static final int INT_VALUE_12 = ColorUtil.getColor(255, 92, 92, 1.0F);
    private static final int INT_VALUE_13 = ColorUtil.getColor(255, 200, 87, 1.0F);
    private static final int INT_VALUE_14 = ColorUtil.getColor(233, 233, 236, 1.0F);
    private static final int INT_VALUE_15 = ColorUtil.getColor(255, 255, 255, 1.0F);
    private static final int INT_VALUE_16 = ColorUtil.getColor(17, 17, 17, 1.0F);
    private final Screen screen;
    private final Map<String, DecelerateAnimation> map = new HashMap<>();
    private final List<ProxyManagerScreen.Data_ei> list = new ArrayList<>();
    private final EasedAnimation easedAnimation = new EasedAnimation();
    private final Random random = new Random();
    private String text = "";
    private boolean flag;
    private boolean flag2;
    private String text2 = "";
    private int intValue;
    private float floatValue;
    private float floatValue2;
    private int intValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private String text3 = "";
    private long longValue;
    private boolean flag3;
    private boolean flag4;
    private long longValue2;
    private ProxyManagerScreen.Inner_eq[] innerEqs;
    private float floatValue6 = -1.0F;
    private float floatValue7;
    private float floatValue8;
    private float floatValue9;
    private float floatValue10 = 1.0F;
    private float floatValue11;
    private float floatValue12;
    private float floatValue13;
    private float floatValue14;
    private float floatValue15;
    private float floatValue16;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float floatValue23;
    private float floatValue24;
    private float floatValue25;
    private float floatValue26;
    private float floatValue27;
    private float floatValue28;
    private float floatValue29;
    private String text4 = "";
    private String text5 = "";
    private long longValue3;

    public ProxyManagerScreen(Screen var1) {
        super(Text.literal("Proxy manager"));
        this.screen = var1;
    }

    private void priv_dpu(float var1, float var2, float var3) {
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, var1, var2, ColorUtil.replAlpha(INT_VALUE_3, 0.97F * var3));
        Unnamed_Ddm.Inner_fn.glow(var1 / 2.0F - 150.0F, -25.0F, 300.0F, 40.0F, ColorUtil.getColor(255, 0.05F * var3), 20.0F, 45.0F, 1.0F);
        if (this.innerEqs == null || Math.abs(this.floatValue6 - var1) > 40.0F || Math.abs(this.floatValue7 - var2) > 40.0F) {
            this.priv_qpu(var1, var2);
        }

        float f = (this.floatValue11 / var1 - 0.5F) * 2.0F;
        float f1 = (this.floatValue12 / var2 - 0.5F) * 2.0F;
        this.floatValue8 = this.floatValue8 + (f - this.floatValue8) * 0.06F;
        this.floatValue9 = this.floatValue9 + (f1 - this.floatValue9) * 0.06F;

        for (ProxyManagerScreen.Inner_eq proxymanagerscreen$inner_eq : this.innerEqs) {
            proxymanagerscreen$inner_eq.floatValue2 = proxymanagerscreen$inner_eq.floatValue2 + proxymanagerscreen$inner_eq.floatValue5;
            proxymanagerscreen$inner_eq.floatValue = (float)(
                (double)proxymanagerscreen$inner_eq.floatValue + Math.sin((double)(proxymanagerscreen$inner_eq.floatValue2 / 20.0F)) * 0.1F
            );
            float f2 = priv_tpv(proxymanagerscreen$inner_eq.floatValue - this.floatValue8 * proxymanagerscreen$inner_eq.floatValue3 * 30.0F, var1);
            float f3 = priv_tpv(proxymanagerscreen$inner_eq.floatValue2 - this.floatValue9 * proxymanagerscreen$inner_eq.floatValue3 * 30.0F, var2);
            Unnamed_Ddm.Inner_fn.rect(
                f2,
                f3,
                proxymanagerscreen$inner_eq.floatValue4,
                proxymanagerscreen$inner_eq.floatValue4,
                ColorUtil.getColor(255, proxymanagerscreen$inner_eq.floatValue6 * var3),
                proxymanagerscreen$inner_eq.floatValue4 / 2.0F
            );
        }
    }

    private void priv_epu(Font var1, String var2, float var3, float var4, float var5, boolean var6, boolean var7) {
        boolean flagx = !var6 && MathHelper2.isHovered(this.floatValue11, this.floatValue12, var3, var4, this.floatValue23, 15.0F);
        float f = this.priv_fpu("tool:" + var2, flagx);
        Unnamed_Ddm.Inner_fn.rect(var3, var4, this.floatValue23, 15.0F, ColorUtil.replAlpha(ColorUtil.getColor(38, 38, 39, 1.0F), var5), 3.5F);
        Unnamed_Ddm.Inner_fn.rect(
            var3, var4, this.floatValue23, 15.0F, var7 ? ColorUtil.getColor(58, 32, 34, var5 * f) : ColorUtil.getColor(50, 50, 52, var5 * f), 3.5F
        );
        int i = var7
            ? (
                f > 0.5F
                    ? ColorUtil.replAlpha(ColorUtil.getColor(255, 144, 144, 1.0F), var5)
                    : ColorUtil.replAlpha(ColorUtil.getColor(255, 176, 176, 1.0F), var5)
            )
            : ColorUtil.replAlpha(INT_VALUE_8, var5 * (var6 ? 0.4F : 1.0F));
        var1.drawCentered(var2, var3 + this.floatValue23 / 2.0F, var4 + (15.0F - var1.getHeight(5.5F)) / 2.0F, 5.5F, i);
    }

    private ProxyManager priv_kpu() {
        return Client.get().proxyManager();
    }

    private void priv_upu(float var1, float var2, float var3) {
        Font font = FontRegistry.sf_medium;
        Font font1 = FontRegistry.sf_regular;
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, var1, var2, ColorUtil.getColor(6, 6, 7, 0.72F * var3));
        this.floatValue28 = var1 / 2.0F - 130.0F;
        this.floatValue29 = var2 / 2.0F - 75.0F + (1.0F - this.priv_gpu().getOutput()) * 5.0F;
        float f = this.floatValue28;
        float f1 = this.floatValue29;
        Unnamed_Ddm.Inner_fn.rect(f, f1, 260.0F, 150.0F, ColorUtil.replAlpha(INT_VALUE_4, var3), 6.5F);
        Unnamed_Ddm.Inner_fn.outline(f, f1, 260.0F, 150.0F, 0.5F, ColorUtil.replAlpha(INT_VALUE_6, var3), 6.5F);
        font.draw("Bulk add", f + 8.0F, f1 + 6.5F, 7.5F, ColorUtil.getColor(255, 0.92F * var3));
        font1.drawWrappedText(
            "One per line. Formats: host:port • user:pass@host:port • socks5://user:pass@host:port • host:port:user:pass",
            f + 8.0F,
            f1 + 17.0F,
            244.0F,
            ColorUtil.replAlpha(INT_VALUE_9, var3),
            5.5F
        );
        float f2 = f + 8.0F;
        float f3 = f1 + 36.0F;
        float f4 = 244.0F;
        Unnamed_Ddm.Inner_fn.rect(f2, f3, f4, 74.0F, ColorUtil.replAlpha(INT_VALUE_5, var3), 4.5F);
        Unnamed_Ddm.Inner_fn.outline(f2, f3, f4, 74.0F, 0.5F, ColorUtil.overCol(INT_VALUE_6, INT_VALUE_7, 1.0F), 4.5F);
        String[] astring = this.text2.isEmpty() ? new String[]{""} : this.text2.split("\n", -1);
        float f5 = font1.getHeight(5.5F) + 1.5F;
        int i = Math.max(1, (int)(68.0F / f5));
        this.intValue2 = Math.max(0, astring.length - i);
        this.floatValue2 = MathHelper2.clamp(this.floatValue2, 0.0F, (float)this.intValue2);
        if (this.text2.length() != this.intValue) {
            this.intValue = this.text2.length();
            this.floatValue2 = (float)this.intValue2;
        }

        RenderStateGuard.enable(f2, f3, f4, 74.0F, 2.0F);
        float f6 = f3 + 3.0F - this.floatValue;

        for (String s : astring) {
            if (!s.isEmpty()) {
                font1.draw(s, f2 + 5.0F, f6, 5.5F, ColorUtil.getColor(255, 0.9F * var3));
            }

            f6 += f5;
        }

        if (System.currentTimeMillis() / 450L % 2L == 0L) {
            String s1 = astring[astring.length - 1];
            Unnamed_Ddm.Inner_fn.rect(
                f2 + 5.0F + font1.getWidth(s1, 5.5F),
                f3 + 3.0F + (float)(astring.length - 1) * f5 - this.floatValue,
                0.6F,
                font1.getHeight(5.5F) - 0.5F,
                ColorUtil.getColor(255, 0.8F * var3),
                0.3F
            );
        }

        RenderStateGuard.disable();
        float f9 = f1 + 150.0F - 8.0F - 16.0F;
        float f10 = f + 260.0F - 8.0F - 40.0F - 3.0F - 44.0F;
        boolean flag1 = MathHelper2.isHovered(this.floatValue11, this.floatValue12, f10, f9, 40.0F, 16.0F);
        float f11 = this.priv_fpu("btn:bulk-cancel", flag1);
        Unnamed_Ddm.Inner_fn.rect(
            f10, f9, 40.0F, 16.0F, ColorUtil.overCol(ColorUtil.getColor(38, 38, 39, 1.0F), ColorUtil.getColor(50, 50, 52, 1.0F), f11), 4.0F
        );
        font.drawCentered("Cancel", f10 + 20.0F, f9 + (16.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, ColorUtil.replAlpha(INT_VALUE_8, var3));
        float f7 = f + 260.0F - 8.0F - 44.0F;
        boolean flagx = MathHelper2.isHovered(this.floatValue11, this.floatValue12, f7, f9, 44.0F, 16.0F);
        float f8 = this.priv_fpu("btn:bulk-ok", flagx);
        Unnamed_Ddm.Inner_fn.rect(f7, f9, 44.0F, 16.0F, ColorUtil.overCol(INT_VALUE_14, INT_VALUE_15, f8), 4.0F);
        font.drawCentered("Add all", f7 + 22.0F, f9 + (16.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, INT_VALUE_16);
    }

    private static float priv_tpv(float var0, float var1) {
        return (var0 % var1 + var1) % var1;
    }

    private void priv_rpu(float var1, float var2) {
        Font font = FontRegistry.sf_bold;
        Font font1 = FontRegistry.sf_medium;
        font.draw("proxy", 8.0F, 6.0F, 11.0F, ColorUtil.getColor(255, 0.92F * var2));
        font1.draw("manager", 8.0F + font.getWidth("proxy", 11.0F) + 1.0F, 6.0F, 11.0F, ColorUtil.replAlpha(INT_VALUE_9, var2));
        font1.draw(this.text4, var1 - 8.0F - font1.getWidth(this.text4, 5.5F), 6.5F, 5.5F, ColorUtil.replAlpha(INT_VALUE_9, 0.7F * var2));
        font.draw(this.text5, var1 - 8.0F - font.getWidth(this.text5, 13.0F), 11.5F, 13.0F, ColorUtil.getColor(255, 0.92F * var2));
    }

    private void priv_ppu(String var1) {
        this.text3 = var1;
        this.longValue = System.currentTimeMillis();
    }

    private void priv_qpu(float var1, float var2) {
        int i = Math.round(var1 * var2 / 1600.0F);
        this.innerEqs = new ProxyManagerScreen.Inner_eq[Math.max(24, i)];

        for (int j = 0; j < this.innerEqs.length; j++) {
            float f = this.random.nextFloat();
            this.innerEqs[j] = new ProxyManagerScreen.Inner_eq(
                this.random.nextFloat() * var1, this.random.nextFloat() * var2, f, f * 0.65F + 0.2F, f * 0.45F + 0.175F, f * 0.5F + 0.28F
            );
        }

        this.floatValue6 = var1;
        this.floatValue7 = var2;
    }

    private void priv_zpu(float var1, float var2) {
        Font font = FontRegistry.sf_medium;
        Font font1 = FontRegistry.sf_regular;
        this.priv_ipu(font1, this.text, "host:port   •   $ = bulk", this.floatValue15, this.floatValue16, this.floatValue17, var2);
        boolean flagx = MathHelper2.isHovered(this.floatValue11, this.floatValue12, this.floatValue18, this.floatValue19, 30.0F, 18.0F);
        float f = this.priv_fpu("btn:add", flagx);
        Unnamed_Ddm.Inner_fn.rect(this.floatValue18, this.floatValue19, 30.0F, 18.0F, ColorUtil.overCol(INT_VALUE_14, INT_VALUE_15, f), 4.0F);
        font.drawCentered("Add", this.floatValue18 + 15.0F, this.floatValue19 + (18.0F - font.getHeight(6.5F)) / 2.0F, 6.5F, INT_VALUE_16);
        Unnamed_Ddm.Inner_fn.glow(this.floatValue20, this.floatValue21, 320.0F, 170.0F, ColorUtil.getColor(0, 0.06F * var2), 6.0F, 12.0F, 1.0F);
        Unnamed_Ddm.Inner_fn.rect(this.floatValue20, this.floatValue21, 320.0F, 170.0F, ColorUtil.replAlpha(INT_VALUE_4, var2), 6.0F);
        Unnamed_Ddm.Inner_fn.outline(this.floatValue20, this.floatValue21, 320.0F, 170.0F, 0.5F, ColorUtil.replAlpha(INT_VALUE_6, var2), 6.0F);
        boolean flag1 = this.priv_kpu().isTesting();
        boolean flag2x = this.priv_kpu().proxies().isEmpty();
        this.priv_epu(font, flag1 ? "Testing…" : "Test all", this.floatValue20 + 3.5F, this.floatValue22, var2, flag1, false);
        this.priv_epu(font, "Remove offline", this.floatValue20 + 3.5F + this.floatValue23 + 2.5F, this.floatValue22, var2, false, true);
        this.priv_epu(
            font, this.flag4 ? "Sure?" : "Clear", this.floatValue20 + 3.5F + (this.floatValue23 + 2.5F) * 2.0F, this.floatValue22, var2, false, this.flag4
        );
        this.floatValue5 = Math.max(0.0F, (float)this.priv_kpu().proxies().size() * 16.0F - this.floatValue27);
        this.floatValue4 = MathHelper2.clamp(this.floatValue4, 0.0F, this.floatValue5);
        RenderStateGuard.enable(this.floatValue24, this.floatValue25, this.floatValue26, this.floatValue27, 2.0F);
        Proxy proxy = this.priv_kpu().getActive();
        this.list.clear();
        float f1 = this.floatValue25 - this.floatValue3;

        for (Proxy proxy1 : this.priv_kpu().proxies()) {
            this.priv_spu(font1, proxy1, proxy1 == proxy, f1, var2);
            f1 += 16.0F;
        }

        RenderStateGuard.disable();
        if (flag2x) {
            font1.drawCentered(
                "No proxies.",
                this.floatValue24 + this.floatValue26 / 2.0F,
                this.floatValue25 + this.floatValue27 / 2.0F - 3.0F,
                5.5F,
                ColorUtil.replAlpha(INT_VALUE_10, var2)
            );
        }
    }

    private void priv_vpu(float var1, float var2) {
        long i = System.currentTimeMillis() - this.longValue;
        if (i <= 1700L) {
            float f = Math.min(1.0F, Math.min((float)i / 200.0F, (float)(1700L - i) / 200.0F));
            Font font = FontRegistry.sf_medium;
            float f1 = font.getWidth(this.text3, 5.5F) + 14.0F;
            float f2 = 13.0F;
            float f3 = var1 / 2.0F - f1 / 2.0F;
            float f4 = 5.0F;
            Unnamed_Ddm.Inner_fn.rect(f3, f4, f1, f2, ColorUtil.replAlpha(ColorUtil.getColor(38, 38, 39, 1.0F), var2 * f), 4.5F);
            Unnamed_Ddm.Inner_fn.outline(f3, f4, f1, f2, 0.5F, ColorUtil.replAlpha(INT_VALUE_6, var2 * f), 4.5F);
            font.drawCentered(this.text3, var1 / 2.0F, f4 + (f2 - font.getHeight(5.5F)) / 2.0F, 5.5F, ColorUtil.getColor(255, 0.92F * var2 * f));
        }
    }

    private void priv_apv() {
        long i = System.currentTimeMillis();
        if (this.text4.isEmpty() || i - this.longValue3 >= 1000L) {
            this.longValue3 = i;
            LocalDate localdate = LocalDate.now();
            String s2 = localdate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            String s3 = localdate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            int j = localdate.getDayOfMonth();
            this.text4 = s2 + ", " + s3 + " " + j;
            this.text5 = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        }
    }

    private void priv_ipu(Font var1, String var2, String var3, float var4, float var5, float var6, float var7) {
        boolean flagx = MathHelper2.isHovered(this.floatValue11, this.floatValue12, var4, var5, var6, 18.0F);
        float f = this.priv_fpu("field:address", flagx);
        float f1 = this.flag ? 1.0F : f;
        Unnamed_Ddm.Inner_fn.rect(var4, var5, var6, 18.0F, ColorUtil.replAlpha(INT_VALUE_5, var7), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(var4, var5, var6, 18.0F, 0.5F, ColorUtil.overCol(INT_VALUE_6, INT_VALUE_7, f1), 4.0F);
        if (var2.isEmpty()) {
            var1.draw(var3, var4 + 5.5F, var5 + (18.0F - var1.getHeight(6.5F)) / 2.0F, 6.5F, ColorUtil.replAlpha(INT_VALUE_10, var7));
        } else {
            var1.drawFadingTextReverse(
                var2, var4 + 5.5F, var5 + (18.0F - var1.getHeight(6.5F)) / 2.0F, var6 - 11.0F, ColorUtil.getColor(255, 0.9F * var7), 6.5F
            );
        }

        if (this.flag && System.currentTimeMillis() / 450L % 2L == 0L) {
            Unnamed_Ddm.Inner_fn.rect(
                var4 + 5.5F + var1.getWidth(var2, 6.5F),
                var5 + (18.0F - var1.getHeight(6.5F)) / 2.0F,
                0.6F,
                var1.getHeight(6.5F) - 1.0F,
                ColorUtil.getColor(255, 0.8F * var7),
                0.3F
            );
        }
    }

    private void priv_xpu(Proxy var1, float var2, float var3, float var4) {
        Proxy.Status proxy$status = var1.getStatus();
        if (proxy$status == Proxy.Status.CHECKING) {
            float f = 0.45F + 0.55F * (0.5F + 0.5F * (float)Math.sin((double)(System.currentTimeMillis() % 1000L) / 1000.0 * Math.PI * 2.0));
            Unnamed_Ddm.Inner_fn.rect(var2, var3, 4.0F, 4.0F, ColorUtil.replAlpha(INT_VALUE_13, var4 * f), 2.0F);
        } else if (proxy$status != Proxy.Status.OK && proxy$status != Proxy.Status.FAIL) {
            Unnamed_Ddm.Inner_fn.rect(var2, var3, 4.0F, 4.0F, ColorUtil.replAlpha(INT_VALUE_7, var4), 2.0F);
        } else {
            int i = proxy$status == Proxy.Status.OK ? INT_VALUE_11 : INT_VALUE_12;
            Unnamed_Ddm.Inner_fn.glow(var2 - 2.5F, var3 - 2.5F, 9.0F, 9.0F, ColorUtil.replAlpha(i, 0.55F * var4), 2.0F, 4.5F, 1.0F);
            Unnamed_Ddm.Inner_fn.rect(var2, var3, 4.0F, 4.0F, ColorUtil.replAlpha(i, var4), 2.0F);
        }
    }

    private float priv_fpu(String var1, boolean var2) {
        DecelerateAnimation decelerateanimation = this.map.computeIfAbsent(var1, var0 -> new DecelerateAnimation(150, 1.0));
        decelerateanimation.setDirection(var2 ? Direction.FORWARDS : Direction.BACKWARDS);
        return decelerateanimation.getOutput();
    }

    private DecelerateAnimation priv_gpu() {
        DecelerateAnimation decelerateanimation = this.map.computeIfAbsent("modal", var0 -> new DecelerateAnimation(220, 1.0));
        decelerateanimation.setDirection(this.flag2 ? Direction.FORWARDS : Direction.BACKWARDS);
        return decelerateanimation;
    }

    private void priv_spu(Font var1, Proxy var2, boolean var3, float var4, float var5) {
        boolean flagx = MathHelper2.isHovered(this.floatValue11, this.floatValue12, this.floatValue24, var4, this.floatValue26, 14.0F);
        String s1 = var2.key();
        float f = this.priv_fpu("row:" + s1, flagx);
        if (f > 0.01F) {
            Unnamed_Ddm.Inner_fn.rect(this.floatValue24, var4, this.floatValue26, 14.0F, ColorUtil.getColor(32, 32, 33, var5 * f), 3.5F);
        }

        if (var3) {
            Unnamed_Ddm.Inner_fn.outline(this.floatValue24, var4, this.floatValue26, 14.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 0.55F * var5), 3.5F);
        }

        float f1 = this.floatValue24 + 4.0F;
        float f2 = var4 + 5.0F;
        this.priv_xpu(var2, f1, f2, var5);
        float f3 = var4 + (14.0F - var1.getHeight(6.5F)) / 2.0F;
        int i = var3 ? ColorUtil.getColor(255, 0.9F * var5) : ColorUtil.replAlpha(INT_VALUE_8, 0.75F * var5);
        var1.drawFadingText(var2.label(), this.floatValue24 + 12.0F, f3, this.floatValue26 - 14.0F - 26.0F - 13.0F - 20.0F, i, 6.5F);
        String s = this.priv_opu(var2);
        if (!s.isEmpty()) {
            float f4 = this.floatValue24 + this.floatValue26 - 14.0F - 26.0F - 13.0F - 4.0F;
            float f5 = f4 - var1.getWidth(s, 5.5F);
            int j = var2.getStatus() == Proxy.Status.FAIL ? ColorUtil.replAlpha(INT_VALUE_12, 0.6F * var5) : ColorUtil.replAlpha(INT_VALUE_9, var5);
            var1.draw(s, f5, var4 + (14.0F - var1.getHeight(5.5F)) / 2.0F, 5.5F, j);
        }

        float f9 = this.floatValue24 + this.floatValue26 - 14.0F - 26.0F - 6.5F;
        float f10 = var4 + 4.0F;
        int i1 = var2.isFavorite() ? ColorUtil.replAlpha(INT_VALUE_13, var5) : ColorUtil.replAlpha(INT_VALUE_10, 0.8F * var5);
        FontRegistry.sf_regular.drawCentered("★", f9, f3, 6.5F, i1);
        float f6 = this.floatValue24 + this.floatValue26 - 14.0F - 26.0F;
        boolean flag1 = MathHelper2.isHovered(this.floatValue11, this.floatValue12, f6, var4, 26.0F, 14.0F);
        String s2 = var2.key();
        float f7 = this.priv_fpu("test:" + s2, flag1);
        if (f7 > 0.01F) {
            Unnamed_Ddm.Inner_fn.rect(f6 + 1.0F, var4 + 2.0F, 24.0F, 10.0F, ColorUtil.getColor(38, 38, 39, var5 * f7), 3.0F);
        }

        int k = ColorUtil.replAlpha(INT_VALUE_8, var5 * (0.6F + 0.4F * f7));
        Font font = FontRegistry.sf_medium;
        font.drawCentered("Test", f6 + 13.0F, var4 + (14.0F - font.getHeight(5.5F)) / 2.0F, 5.5F, k);
        boolean flag2x = MathHelper2.isHovered(this.floatValue11, this.floatValue12, this.floatValue24 + this.floatValue26 - 14.0F, var4, 14.0F, 14.0F);
        String s3 = var2.key();
        float f8 = this.priv_fpu("del:" + s3, flag2x);
        int l = f8 > 0.5F ? ColorUtil.getColor(235, 70, 70, var5) : ColorUtil.getColor(255, var5 * 0.35F);
        FontRegistry.icon.drawCentered("Q", this.floatValue24 + this.floatValue26 - 7.0F, var4 + 7.0F - 2.0F, 4.0F, l);
        this.list.add(new ProxyManagerScreen.Data_ei(var2, this.floatValue24, var4, this.floatValue26, 14.0F));
    }

    private String priv_opu(Proxy var1) {
        return switch (var1.getStatus()) {
            case CHECKING -> "…";
            case OK -> {
                int i = var1.getPing();
                yield i + " ms";
            }
            case FAIL -> "offline";
            case UNKNOWN -> "";
        };
    }

    private void priv_aapu() {
        int i = this.priv_kpu().removeFailed();
        this.priv_ppu(i > 0 ? "Removed " + i : "Nothing to remove");
    }

    private void priv_lpu() {
        ArrayList arraylist = new ArrayList();
        int i = 0;

        for (String s : this.text2.split("\n", -1)) {
            String s1 = s.trim();
            if (!s1.isEmpty() && !s1.startsWith("#")) {
                Proxy proxy = ProxyParser.parse(s1);
                if (proxy == null) {
                    i++;
                } else {
                    arraylist.add(proxy);
                }
            }
        }

        int[] aint = this.priv_kpu().addAll(arraylist);
        int j = aint[0];
        int k = aint[1];
        this.text2 = "";
        this.intValue = 0;
        this.priv_npu();
        if (j > 0) {
            String s4 = k > 0 ? " · skipped " + k : "";
            String s3 = i > 0 ? " · invalid " + i : "";
            this.priv_ppu("Added " + j + s4 + s3);
        } else if (k > 0) {
            this.priv_ppu("All duplicates (" + k + ")");
        } else {
            this.priv_ppu("Nothing added");
        }
    }

    private void priv_mpu() {
        this.flag2 = true;
    }

    private void priv_jpv(String var1) {
        if (!var1.isEmpty()) {
            this.text2 = priv_cpv(this.text2 + var1, 10000);
        }
    }

    private void priv_ypu() {
        if (this.priv_kpu().proxies().isEmpty()) {
            this.priv_ppu("List empty");
        } else {
            this.priv_kpu().testAll();
        }
    }

    private static String priv_cpv(String var0, int var1) {
        return var0.length() > var1 ? var0.substring(0, var1) : var0;
    }

    private boolean priv_bpv() {
        return InputUtil.isKeyPressed(mc.getWindow(), 341) || InputUtil.isKeyPressed(mc.getWindow(), 345);
    }

    private void priv_wpu() {
        String s = this.text.trim();
        if (!s.isEmpty()) {
            int i = 0;
            int j = 0;
            int k = 0;

            for (String s1 : s.split("[\\s,;]+")) {
                Proxy proxy = ProxyParser.parse(s1);
                if (proxy == null) {
                    k++;
                } else if (this.priv_kpu().add(proxy)) {
                    i++;
                } else {
                    j++;
                }
            }

            if (i == 0) {
                this.priv_ppu(j > 0 ? "Already exists" : "Invalid format");
            } else {
                this.text = "";
                this.flag = false;
                String s4 = j > 0 ? " · skipped " + j : "";
                String s3 = k > 0 ? " · invalid " + k : "";
                this.priv_ppu("Added " + i + s4 + s3);
            }
        }
    }

    private void priv_npu() {
        this.flag2 = false;
    }

    private boolean priv_hpv(float var1, float var2, float var3, float var4, float var5, float var6) {
        return MathHelper2.isHovered(var1, var2, var3, var4, var5, var6);
    }

    private void priv_bbpu() {
        if (!this.flag4) {
            if (this.priv_kpu().proxies().isEmpty()) {
                this.priv_ppu("List empty");
            } else {
                this.flag4 = true;
                this.longValue2 = System.currentTimeMillis();
                this.priv_ppu("Click again to confirm");
            }
        } else {
            this.flag4 = false;
            this.priv_ppu(this.priv_kpu().clear() ? "Cleared" : "List empty");
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        float f = 2.0F;
        float f1 = (float)mc.getWindow().getScaleFactor();
        this.floatValue10 = f / f1;
        float f2 = (float)mc.getWindow().getScaledWidth() / this.floatValue10;
        float f3 = (float)mc.getWindow().getScaledHeight() / this.floatValue10;
        this.floatValue11 = (float)var2 / this.floatValue10;
        this.floatValue12 = (float)var3 / this.floatValue10;
        this.easedAnimation.update();
        float f4 = this.easedAnimation.get();
        this.floatValue3 = this.floatValue3 + (this.floatValue4 - this.floatValue3) * 0.2F;
        this.floatValue = this.floatValue + (this.floatValue2 - this.floatValue) * 0.2F;
        this.floatValue13 = f2 / 2.0F - 160.0F;
        float f5 = 191.0F;
        this.floatValue14 = f3 / 2.0F - f5 / 2.0F + (1.0F - f4) * 10.0F;
        this.floatValue15 = this.floatValue13;
        this.floatValue16 = this.floatValue14;
        this.floatValue17 = 287.0F;
        this.floatValue18 = this.floatValue13 + this.floatValue17 + 3.0F;
        this.floatValue19 = this.floatValue14;
        this.floatValue20 = this.floatValue13;
        this.floatValue21 = this.floatValue14 + 18.0F + 3.0F;
        this.floatValue22 = this.floatValue21 + 3.5F;
        this.floatValue23 = 102.666664F;
        this.floatValue24 = this.floatValue20 + 3.5F;
        this.floatValue25 = this.floatValue22 + 15.0F + 3.5F;
        this.floatValue26 = 313.0F;
        this.floatValue27 = this.floatValue21 + 170.0F - 3.5F - this.floatValue25;
        this.priv_apv();
        Render2D.beginOverlay();
        this.priv_dpu(f2, f3, f4);
        this.priv_rpu(f2, f4);
        this.priv_zpu(f2, f4);
        this.priv_vpu(f2, f4);
        float f6 = this.priv_gpu().getOutput();
        if (f6 > 0.01F) {
            this.priv_upu(f2, f3, f4 * f6);
        }

        boolean flagx = this.priv_kpu().isTesting();
        if (this.flag3 && !flagx) {
            this.priv_ppu(this.priv_kpu().countOnline() + "/" + this.priv_kpu().proxies().size() + " online");
        }

        this.flag3 = flagx;
        if (this.flag4 && System.currentTimeMillis() - this.longValue2 > 3000L) {
            this.flag4 = false;
        }

        Render2D.endOverlay();
    }

    public boolean keyPressed(KeyInput var1) {
        if (this.flag2) {
            if (var1.key() == 256) {
                this.priv_npu();
                return true;
            } else if (var1.key() == 257) {
                if (this.priv_bpv()) {
                    this.priv_lpu();
                } else {
                    this.priv_jpv("\n");
                }

                return true;
            } else if (var1.key() == 259 && !this.text2.isEmpty()) {
                this.text2 = this.text2.substring(0, this.text2.length() - 1);
                return true;
            } else if (var1.key() == 86 && this.priv_bpv()) {
                this.priv_jpv(mc.keyboard.getClipboard().replace("\r\n", "\n").replace('\r', '\n'));
                return true;
            } else {
                return true;
            }
        } else if (this.flag) {
            if (var1.key() == 257) {
                this.priv_wpu();
                return true;
            } else if (var1.key() == 259 && !this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
                return true;
            } else if (var1.key() == 256) {
                this.flag = false;
                return true;
            } else {
                return true;
            }
        } else if (var1.key() == 256) {
            this.client.setScreen(this.screen);
            return true;
        } else {
            return super.keyPressed(var1);
        }
    }

    public boolean charTyped(CharInput var1) {
        if (!var1.isValidChar()) {
            return super.charTyped(var1);
        } else if (this.flag2) {
            this.priv_jpv(var1.asString());
            return true;
        } else if (this.flag) {
            if (var1.asString().equals("$")) {
                this.text = "";
                this.priv_mpu();
                return true;
            } else {
                if (this.text.length() < 256) {
                    this.text = this.text + var1.asString();
                }

                return true;
            }
        } else {
            return super.charTyped(var1);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.flag2) {
            float f = FontRegistry.sf_regular.getHeight(5.5F) + 1.5F;
            this.floatValue2 = MathHelper2.clamp((float)((double)this.floatValue2 - var7 * (double)f), 0.0F, (float)this.intValue2);
            return true;
        } else {
            this.floatValue4 = MathHelper2.clamp((float)((double)this.floatValue4 - var7 * 24.0), 0.0F, this.floatValue5);
            return true;
        }
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (var1.button() != 0) {
            return super.mouseClicked(var1, var2);
        } else {
            float f = (float)(var1.x() / (double)this.floatValue10);
            float f1 = (float)(var1.y() / (double)this.floatValue10);
            if (this.priv_gpu().getOutput() > 0.5F) {
                float f5 = this.floatValue28;
                float f6 = this.floatValue29;
                float f2 = f6 + 150.0F - 8.0F - 16.0F;
                float f3 = f5 + 260.0F - 8.0F - 40.0F - 3.0F - 44.0F;
                float f4 = f5 + 260.0F - 8.0F - 44.0F;
                if (this.priv_hpv(f, f1, f4, f2, 44.0F, 16.0F)) {
                    this.priv_lpu();
                    return true;
                } else if (this.priv_hpv(f, f1, f3, f2, 40.0F, 16.0F)) {
                    this.priv_npu();
                    return true;
                } else {
                    if (!this.priv_hpv(f, f1, f5, f6, 260.0F, 150.0F)) {
                        this.priv_npu();
                    }

                    return true;
                }
            } else {
                this.flag = this.priv_hpv(f, f1, this.floatValue15, this.floatValue16, this.floatValue17, 18.0F);
                if (this.flag) {
                    return true;
                } else if (this.priv_hpv(f, f1, this.floatValue18, this.floatValue19, 30.0F, 18.0F)) {
                    this.priv_wpu();
                    return true;
                } else if (this.priv_hpv(f, f1, this.floatValue20 + 3.5F, this.floatValue22, this.floatValue23, 15.0F)) {
                    this.priv_ypu();
                    return true;
                } else if (this.priv_hpv(f, f1, this.floatValue20 + 3.5F + this.floatValue23 + 2.5F, this.floatValue22, this.floatValue23, 15.0F)) {
                    this.priv_aapu();
                    return true;
                } else if (this.priv_hpv(f, f1, this.floatValue20 + 3.5F + (this.floatValue23 + 2.5F) * 2.0F, this.floatValue22, this.floatValue23, 15.0F)) {
                    this.priv_bbpu();
                    return true;
                } else {
                    for (ProxyManagerScreen.Data_ei proxymanagerscreen$data_ei : this.list) {
                        if (this.priv_hpv(
                            f, f1, proxymanagerscreen$data_ei.x, proxymanagerscreen$data_ei.y, proxymanagerscreen$data_ei.w, proxymanagerscreen$data_ei.h
                        )) {
                            if (this.priv_hpv(
                                f, f1, proxymanagerscreen$data_ei.x + proxymanagerscreen$data_ei.w - 14.0F, proxymanagerscreen$data_ei.y, 14.0F, 14.0F
                            )) {
                                this.priv_kpu().remove(proxymanagerscreen$data_ei.proxy);
                                return true;
                            }

                            if (this.priv_hpv(
                                f, f1, proxymanagerscreen$data_ei.x + proxymanagerscreen$data_ei.w - 14.0F - 26.0F, proxymanagerscreen$data_ei.y, 26.0F, 14.0F
                            )) {
                                this.priv_kpu().test(proxymanagerscreen$data_ei.proxy);
                                return true;
                            }

                            if (this.priv_hpv(
                                f,
                                f1,
                                proxymanagerscreen$data_ei.x + proxymanagerscreen$data_ei.w - 14.0F - 26.0F - 13.0F,
                                proxymanagerscreen$data_ei.y,
                                13.0F,
                                14.0F
                            )) {
                                this.priv_kpu().toggleFavorite(proxymanagerscreen$data_ei.proxy);
                                return true;
                            }

                            this.priv_kpu().toggleActive(proxymanagerscreen$data_ei.proxy);
                            return true;
                        }
                    }

                    return true;
                }
            }
        }
    }

    public void close() {
        this.client.setScreen(this.screen);
    }

    public void init() {
        this.easedAnimation.set(0.0);
        this.easedAnimation.run(1.0, 0.45F, Easings.IOS);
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

        private Inner_eq(float var1, float var2, float var3, float var4, float var5, float var6) {
            this.floatValue = var1;
            this.floatValue2 = var2;
            this.floatValue3 = var3;
            this.floatValue4 = var4;
            this.floatValue5 = var5;
            this.floatValue6 = var6;
        }
    }
}
