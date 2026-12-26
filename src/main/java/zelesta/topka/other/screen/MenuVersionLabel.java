package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.Language;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextHandler;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.OrderedText;
import org.joml.Matrix3x2fStack;
import zelesta.topka.other.utils.render.font.Font;

@Environment(EnvType.CLIENT)
public final class MenuVersionLabel {
    private static final StyleSpriteSource ZELESTA = new StyleSpriteSource.Font(Identifier.of("zelesta", "minecraft"));
    private final TextRenderer textRenderer;
    private final TextHandler textHandler;
    private final Font font;
    private final float floatValue;
    private final float floatValue2;

    public MenuVersionLabel(TextRenderer var1, Font var2, float var3) {
        this.textRenderer = var1;
        this.font = var2;
        this.floatValue = var3;
        this.floatValue2 = var3 * 0.1F;
        this.textHandler = new TextHandler((var3xx, var4) -> {
            String s = Character.toString(var3xx);
            Style style = this.priv_opv(var3xx, var4);
            return style == null ? var2.getWidth(s, var3) : this.priv_gpv(s, style);
        });
    }

    public List<OrderedText> lines(StringVisitable var1, float var2, int var3) {
        int i = (int)var2;
        if (i < 1) {
            return List.of();
        } else {
            List list = this.textHandler.wrapLines(priv_vpv(var1), i, Style.EMPTY);
            if (list.size() <= var3) {
                return Language.getInstance().reorder(list);
            } else {
                ArrayList arraylist = new ArrayList(list.subList(0, var3));
                int j = i - (int)Math.ceil((double)this.textHandler.getWidth("…"));
                if (j >= 0) {
                    StringVisitable stringvisitable = this.textHandler.trimToWidth((StringVisitable)arraylist.getLast(), j, Style.EMPTY);
                    arraylist.set(var3 - 1, StringVisitable.concat(new StringVisitable[]{stringvisitable, StringVisitable.plain("…")}));
                }

                return Language.getInstance().reorder(arraylist);
            }
        }
    }

    private float priv_gpv(String var1, Style var2) {
        return this.textRenderer.getTextHandler().getWidth(StringVisitable.styled(var1, var2)) * this.floatValue2;
    }

    private void priv_fpv(DrawContext var1, MainMenuScreen.Box var2, OrderedText var3, float var4, float var5, float var6, int var7) {
        Runnable runnable = () -> {
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(var4, var5);
            matrix3x2fstack.scale(this.floatValue2, this.floatValue2);
            var1.drawText(this.textRenderer, var3, 0, 0, var7, false);
            matrix3x2fstack.popMatrix();
        };
        if (var2 != null && !(var5 >= var2.y() + var2.h()) && !(var4 + var6 <= var2.x()) && !(var4 >= var2.x() + var2.w())) {
            int i = var1.getScaledWindowWidth();
            int j = var1.getScaledWindowHeight();
            int k = Math.round(var2.x());
            int l = Math.round(var2.x() + var2.w());
            int i1 = Math.round(var2.y() + var2.h());
            if (var4 < var2.x()) {
                priv_ppv(var1, 0, 0, k, j, runnable);
            }

            if (var4 + var6 > var2.x() + var2.w()) {
                priv_ppv(var1, l, 0, i, j, runnable);
            }

            if (var5 + 9.0F * this.floatValue2 > (float)i1) {
                priv_ppv(var1, k, i1, l, j, runnable);
            }
        } else {
            runnable.run();
        }
    }

    private static StringVisitable priv_vpv(StringVisitable var0) {
        ArrayList arraylist = new ArrayList();
        boolean[] aboolean = new boolean[]{true};
        var0.visit((var2x, var3) -> {
            String[] astring = var3.split("\n", -1);

            for (int i = 0; i < astring.length; i++) {
                if (i > 0) {
                    arraylist.add(StringVisitable.plain("\n"));
                    aboolean[0] = true;
                }

                String s = aboolean[0] ? astring[i].stripLeading() : astring[i];
                if (!s.isEmpty()) {
                    arraylist.add(StringVisitable.styled(s, var2x));
                    aboolean[0] = false;
                }
            }

            return Optional.empty();
        }, Style.EMPTY);
        return StringVisitable.concat(arraylist);
    }

    private static void priv_ppv(DrawContext var0, int var1, int var2, int var3, int var4, Runnable var5) {
        var0.enableScissor(var1, var2, var3, var4);
        var5.run();
        var0.disableScissor();
    }

    public void draw(DrawContext var1, MainMenuScreen.Box var2, OrderedText var3, float var4, float var5, int var6) {
        if (var6 >>> 24 != 0) {
            ArrayList<MenuVersionLabel.Data_cy> arraylist = new ArrayList<>();
            StringBuilder stringbuilder = new StringBuilder();
            var3.accept(
                (var4x, var5x, var6xx) -> {
                    Style style = this.priv_opv(var6xx, var5x);
                    int i = var5x.getColor() == null ? var6 : var6 & 0xFF000000 | var5x.getColor().getRgb();
                    MenuVersionLabel.Data_cy menuversionlabel$data_cy1 = arraylist.isEmpty() ? null : arraylist.getLast();
                    if (menuversionlabel$data_cy1 == null
                        || menuversionlabel$data_cy1.color() != i
                        || !Objects.equals(menuversionlabel$data_cy1.fallback(), style)) {
                        menuversionlabel$data_cy1 = new MenuVersionLabel.Data_cy(new StringBuilder(), style, i);
                        arraylist.add(menuversionlabel$data_cy1);
                    }

                    menuversionlabel$data_cy1.text().appendCodePoint(var6xx);
                    stringbuilder.appendCodePoint(var6xx);
                    return true;
                }
            );
            float f = var4 - this.textHandler.getWidth(var3) / 2.0F;
            float f1 = var5 - this.font.getInkCenterY(stringbuilder.toString(), this.floatValue);

            for (MenuVersionLabel.Data_cy menuversionlabel$data_cy : arraylist) {
                String s = menuversionlabel$data_cy.text().toString();
                if (menuversionlabel$data_cy.fallback() == null) {
                    this.font.draw(s, f, f1, this.floatValue, menuversionlabel$data_cy.color());
                    f += this.font.getWidth(s, this.floatValue);
                } else {
                    float f2 = this.priv_gpv(s, menuversionlabel$data_cy.fallback());
                    this.priv_fpv(
                        var1,
                        var2,
                        OrderedText.styledForwardsVisitedString(s, menuversionlabel$data_cy.fallback()),
                        f,
                        var5 - 9.0F * this.floatValue2 / 2.0F,
                        f2,
                        menuversionlabel$data_cy.color()
                    );
                    f += f2;
                }
            }
        }
    }

    private Style priv_opv(int var1, Style var2) {
        if (var2.getFont().equals(StyleSpriteSource.DEFAULT)) {
            if (this.font.hasGlyph(var1)) {
                return null;
            }

            var2 = var2.withFont(ZELESTA);
        }

        return var2.withObfuscated(false);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cy(StringBuilder text, Style fallback, int color) {
    }
}
