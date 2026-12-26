package zelesta.topka.other.utils.render.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.other.utils.render.ColorFormatUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class Font {
    private final String name;

    public String getName() {
        return this.name;
    }

    public Font(String var1) {
        this.name = var1;
    }

    public float getWrappedHeight(String var1, float var2, float var3) {
        if (var1 != null && !var1.isEmpty()) {
            String[] astring = var1.split(" ");
            StringBuilder stringbuilder = new StringBuilder();
            int i = 1;

            for (String s : astring) {
                String s1 = stringbuilder.length() == 0 ? s : stringbuilder + " " + s;
                if (this.getWidth(s1, var3) > var2) {
                    stringbuilder = new StringBuilder(s);
                    i++;
                } else {
                    stringbuilder = new StringBuilder(s1);
                }
            }

            return (float)i * this.getHeight(var3);
        } else {
            return 0.0F;
        }
    }

    public void drawWrappedText(String var1, float var2, float var3, float var4, int var5, float var6) {
        String[] astring = var1.split(" ");
        StringBuilder stringbuilder = new StringBuilder();
        float f = var3;

        for (String s : astring) {
            String s1 = stringbuilder.length() == 0 ? s : stringbuilder + " " + s;
            float f1 = this.getWidth(s1, var6);
            if (f1 > var4) {
                this.draw(stringbuilder.toString(), var2, f, var6, var5);
                stringbuilder = new StringBuilder(s);
                f += this.getHeight(var6);
            } else {
                stringbuilder = new StringBuilder(s1);
            }
        }

        if (stringbuilder.length() > 0) {
            this.draw(stringbuilder.toString(), var2, f, var6, var5);
        }
    }

    public void drawFadingText(String var1, float var2, float var3, float var4, int var5, float var6) {
        Client.get().render2D().getFontRenderer().drawTextFading(this.name, var1, var2, var3, var6, var4, var5);
    }

    public void drawFadingTextReverse(String var1, float var2, float var3, float var4, int var5, float var6) {
        Client.get().render2D().getFontRenderer().drawTextFadingReverse(this.name, var1, var2, var3, var6, var4, var5);
    }

    public String fit(String var1, float var2, float var3) {
        if (var1 != null && !var1.isEmpty() && !(var3 <= 0.0F)) {
            if (this.getWidth(var1, var2) <= var3) {
                return var1;
            } else {
                int i = 0;
                int j = var1.length();

                while (i < j) {
                    int k = i + j + 1 >>> 1;
                    if (this.getWidth(var1.substring(0, k) + "...", var2) <= var3) {
                        i = k;
                    } else {
                        j = k - 1;
                    }
                }

                return i <= 0 ? "" : var1.substring(0, i) + "...";
            }
        } else {
            return "";
        }
    }

    public void drawGRS(CharSequence var1, double var2, double var4, int var6, int var7, float var8) {
        if (var1 != null) {
            int i = var1.length();
            if (i != 0) {
                float f = 0.0F;
                boolean flag = i == 1;
                float f1 = flag ? 0.0F : 1.0F / (float)(i - 1);
                int j = var6 >>> 24 & 0xFF;
                int k = var6 >>> 16 & 0xFF;
                int l = var6 >>> 8 & 0xFF;
                int i1 = var6 & 0xFF;
                int j1 = var7 >>> 24 & 0xFF;
                int k1 = var7 >>> 16 & 0xFF;
                int l1 = var7 >>> 8 & 0xFF;
                int i2 = var7 & 0xFF;
                StringBuilder stringbuilder = new StringBuilder(1);
                stringbuilder.append('\u0000');

                for (int j2 = 0; j2 < i; j2++) {
                    char c0 = var1.charAt(j2);
                    float f2 = flag ? 0.0F : (float)j2 * f1;
                    int k2 = j + Math.round((float)(j1 - j) * f2);
                    int l2 = k + Math.round((float)(k1 - k) * f2);
                    int i3 = l + Math.round((float)(l1 - l) * f2);
                    int j3 = i1 + Math.round((float)(i2 - i1) * f2);
                    int k3 = (k2 & 0xFF) << 24 | (l2 & 0xFF) << 16 | (i3 & 0xFF) << 8 | j3 & 0xFF;
                    stringbuilder.setCharAt(0, c0);
                    String s = ColorFormatUtil.getColor(k3) + stringbuilder;
                    this.draw(s, (float)(var2 + (double)f), (float)var4, var8, -1);
                    f += this.getWidth(s, var8);
                }
            }
        }
    }

    public boolean hasGlyph(int var1) {
        FontAtlas fontatlas = Client.get().render2D().getFontRenderer().getFont(this.name);
        if (fontatlas == null) {
            return false;
        } else {
            fontatlas.ensureLoaded();
            return MsdfPipeline.displays(fontatlas, var1);
        }
    }

    public void drawRightAlignFadeLeft(String var1, float var2, float var3, float var4, int var5, float var6) {
        Client.get().render2D().getFontRenderer().drawTextRightAlignFadeLeft(this.name, var1, var2, var3, var6, var4, var5);
    }

    public void draw(String var1, float var2, float var3, float var4, int var5) {
        Client.get().render2D().getFontRenderer().drawText(this.name, var1, var2, var3, var4, var5);
    }

    public float getHeight(float var1) {
        return Client.get().render2D().getFontRenderer().getLineHeight(this.name, var1);
    }

    public float getWidth(String var1, float var2) {
        return Client.get().render2D().getFontRenderer().getTextWidth(this.name, var1, var2);
    }

    public void drawCenterGradient(String var1, float var2, float var3, float var4, int var5, int var6) {
        this.drawGradient(var1, var2 - this.getWidth(var1, var4) / 2.0F, var3, var5, var6, var4);
    }

    public void drawGradientB(String var1, float var2, float var3, int var4, int var5, float var6) {
        if (var1 != null && !var1.isEmpty()) {
            int i = var1.length();
            if (i == 1) {
                this.draw(ColorFormatUtil.getColor(var4) + var1, var2, var3, var6, -1);
            } else {
                int j = var4 >> 24 & 0xFF;
                int k = var4 >> 16 & 0xFF;
                int l = var4 >> 8 & 0xFF;
                int i1 = var4 & 0xFF;
                int j1 = var5 >> 24 & 0xFF;
                int k1 = var5 >> 16 & 0xFF;
                int l1 = var5 >> 8 & 0xFF;
                int i2 = var5 & 0xFF;
                float f = 1.0F / (float)(i - 1);
                StringBuilder stringbuilder = new StringBuilder(i * 12);

                for (int j2 = 0; j2 < i; j2++) {
                    float f1 = (float)j2 * f;
                    f1 = 0.5F - 0.5F * (float)Math.cos(Math.PI * (double)f1);
                    int k2 = j + Math.round((float)(j1 - j) * f1);
                    int l2 = k + Math.round((float)(k1 - k) * f1);
                    int i3 = l + Math.round((float)(l1 - l) * f1);
                    int j3 = i1 + Math.round((float)(i2 - i1) * f1);
                    int k3 = k2 << 24 | l2 << 16 | i3 << 8 | j3;
                    stringbuilder.append(ColorFormatUtil.getColor(k3)).append(var1.charAt(j2));
                }

                this.draw(stringbuilder.toString(), var2, var3, var6, -1);
            }
        }
    }

    public void drawCentered(String var1, float var2, float var3, float var4, int var5) {
        Client.get().render2D().getFontRenderer().drawCenteredText(this.name, var1, var2, var3, var4, var5);
    }

    public void drawGradient(String var1, float var2, float var3, int var4, int var5, float var6) {
        this.drawGradient(var1, var2, var3, var4, var5, var6, 8);
    }

    public void drawGradient(String var1, float var2, float var3, int var4, int var5, float var6, int var7) {
        StringBuilder stringbuilder = new StringBuilder(var1.length() * 12);

        for (int i = 0; i < var1.length(); i++) {
            char c0 = var1.charAt(i);
            stringbuilder.append(ColorFormatUtil.getColor(ColorUtil.fade(var7, i * var7, var4, var5))).append(c0);
        }

        this.draw(stringbuilder.toString(), var2, var3, var6, -1);
    }

    public float getInkCenterY(String var1, float var2) {
        return Client.get().render2D().getFontRenderer().getInkCenterY(this.name, var1, var2);
    }
}
