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

    public Font(String name) {
        this.name = name;
    }

    public float getWrappedHeight(String text, float maxWidth, float size) {
        if (text != null && !text.isEmpty()) {
            String[] astring = text.split(" ");
            StringBuilder builder = new StringBuilder();
            int i = 1;

            for (String s : astring) {
                String text2 = builder.length() == 0 ? s : builder + " " + s;
                if (this.getWidth(text2, size) > maxWidth) {
                    builder = new StringBuilder(s);
                    i++;
                } else {
                    builder = new StringBuilder(text2);
                }
            }

            return (float)i * this.getHeight(size);
        } else {
            return 0.0F;
        }
    }

    public void drawWrappedText(String text, float x, float y, float maxWidth, int color, float size) {
        String[] astring = text.split(" ");
        StringBuilder builder = new StringBuilder();
        float y2 = y;

        for (String s : astring) {
            String text2 = builder.length() == 0 ? s : builder + " " + s;
            float width = this.getWidth(text2, size);
            if (width > maxWidth) {
                this.draw(builder.toString(), x, y2, size, color);
                builder = new StringBuilder(s);
                y2 += this.getHeight(size);
            } else {
                builder = new StringBuilder(text2);
            }
        }

        if (builder.length() > 0) {
            this.draw(builder.toString(), x, y2, size, color);
        }
    }

    public void drawFadingText(String text, float x, float y, float maxWidth, int color, float size) {
        Client.get().render2D().getFontRenderer().drawTextFading(this.name, text, x, y, size, maxWidth, color);
    }

    public void drawFadingTextReverse(String text, float x, float y, float maxWidth, int color, float size) {
        Client.get().render2D().getFontRenderer().drawTextFadingReverse(this.name, text, x, y, size, maxWidth, color);
    }

    public String fit(String text, float size, float maxWidth) {
        if (text != null && !text.isEmpty() && !(maxWidth <= 0.0F)) {
            if (this.getWidth(text, size) <= maxWidth) {
                return text;
            } else {
                int i = 0;
                int textLength = text.length();

                while (i < textLength) {
                    int k = i + textLength + 1 >>> 1;
                    if (this.getWidth(text.substring(0, k) + "...", size) <= maxWidth) {
                        i = k;
                    } else {
                        textLength = k - 1;
                    }
                }

                return i <= 0 ? "" : text.substring(0, i) + "...";
            }
        } else {
            return "";
        }
    }

    public void drawGRS(CharSequence charSequence, double var2, double y, int var6, int var7, float size) {
        if (charSequence != null) {
            int length = charSequence.length();
            if (length != 0) {
                float f = 0.0F;
                boolean flag = length == 1;
                float f1 = flag ? 0.0F : 1.0F / (float)(length - 1);
                int j = var6 >>> 24 & 0xFF;
                int k = var6 >>> 16 & 0xFF;
                int l = var6 >>> 8 & 0xFF;
                int i1 = var6 & 0xFF;
                int j1 = var7 >>> 24 & 0xFF;
                int k1 = var7 >>> 16 & 0xFF;
                int l1 = var7 >>> 8 & 0xFF;
                int i2 = var7 & 0xFF;
                StringBuilder builder = new StringBuilder(1);
                builder.append('\u0000');

                for (int j2 = 0; j2 < length; j2++) {
                    char c0 = charSequence.charAt(j2);
                    float f2 = flag ? 0.0F : (float)j2 * f1;
                    int k2 = j + Math.round((float)(j1 - j) * f2);
                    int l2 = k + Math.round((float)(k1 - k) * f2);
                    int i3 = l + Math.round((float)(l1 - l) * f2);
                    int j3 = i1 + Math.round((float)(i2 - i1) * f2);
                    int color = (k2 & 0xFF) << 24 | (l2 & 0xFF) << 16 | (i3 & 0xFF) << 8 | j3 & 0xFF;
                    builder.setCharAt(0, c0);
                    String text = ColorFormatUtil.getColor(color) + builder;
                    this.draw(text, (float)(var2 + (double)f), (float)y, size, -1);
                    f += this.getWidth(text, size);
                }
            }
        }
    }

    public boolean hasGlyph(int var1) {
        FontAtlas font = Client.get().render2D().getFontRenderer().getFont(this.name);
        if (font == null) {
            return false;
        } else {
            font.ensureLoaded();
            return MsdfPipeline.displays(font, var1);
        }
    }

    public void drawRightAlignFadeLeft(String text, float var2, float var3, float var4, int color, float var6) {
        Client.get().render2D().getFontRenderer().drawTextRightAlignFadeLeft(this.name, text, var2, var3, var6, var4, color);
    }

    public void draw(String text, float x, float y, float size, int color) {
        Client.get().render2D().getFontRenderer().drawText(this.name, text, x, y, size, color);
    }

    public float getHeight(float size) {
        return Client.get().render2D().getFontRenderer().getLineHeight(this.name, size);
    }

    public float getWidth(String text, float size) {
        return Client.get().render2D().getFontRenderer().getTextWidth(this.name, text, size);
    }

    public void drawCenterGradient(String text, float var2, float y, float size, int from, int to) {
        this.drawGradient(text, var2 - this.getWidth(text, size) / 2.0F, y, from, to, size);
    }

    public void drawGradientB(String text, float x, float y, int color, int var5, float size) {
        if (text != null && !text.isEmpty()) {
            int length = text.length();
            if (length == 1) {
                this.draw(ColorFormatUtil.getColor(color) + text, x, y, size, -1);
            } else {
                int j = color >> 24 & 0xFF;
                int k = color >> 16 & 0xFF;
                int l = color >> 8 & 0xFF;
                int i1 = color & 0xFF;
                int j1 = var5 >> 24 & 0xFF;
                int k1 = var5 >> 16 & 0xFF;
                int l1 = var5 >> 8 & 0xFF;
                int i2 = var5 & 0xFF;
                float f = 1.0F / (float)(length - 1);
                StringBuilder builder = new StringBuilder(length * 12);

                for (int j2 = 0; j2 < length; j2++) {
                    float f1 = (float)j2 * f;
                    f1 = 0.5F - 0.5F * (float)Math.cos(Math.PI * (double)f1);
                    int k2 = j + Math.round((float)(j1 - j) * f1);
                    int l2 = k + Math.round((float)(k1 - k) * f1);
                    int i3 = l + Math.round((float)(l1 - l) * f1);
                    int j3 = i1 + Math.round((float)(i2 - i1) * f1);
                    int color2 = k2 << 24 | l2 << 16 | i3 << 8 | j3;
                    builder.append(ColorFormatUtil.getColor(color2)).append(text.charAt(j2));
                }

                this.draw(builder.toString(), x, y, size, -1);
            }
        }
    }

    public void drawCentered(String text, float centerX, float y, float size, int color) {
        Client.get().render2D().getFontRenderer().drawCenteredText(this.name, text, centerX, y, size, color);
    }

    public void drawGradient(String text, float x, float y, int clientColor1, int to, float size) {
        this.drawGradient(text, x, y, clientColor1, to, size, 8);
    }

    public void drawGradient(String text, float x, float y, int from, int to, float size, int var7) {
        StringBuilder builder = new StringBuilder(text.length() * 12);

        for (int i = 0; i < text.length(); i++) {
            char c0 = text.charAt(i);
            builder.append(ColorFormatUtil.getColor(ColorUtil.fade(var7, i * var7, from, to))).append(c0);
        }

        this.draw(builder.toString(), x, y, size, -1);
    }

    public float getInkCenterY(String text, float size) {
        return Client.get().render2D().getFontRenderer().getInkCenterY(this.name, text, size);
    }
}
