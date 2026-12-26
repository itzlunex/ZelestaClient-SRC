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
    private final Font regular;
    private final float size;
    private final float floatValue2;

    public MenuVersionLabel(TextRenderer textRenderer, Font regular, float size) {
        this.textRenderer = textRenderer;
        this.regular = regular;
        this.size = size;
        this.floatValue2 = size * 0.1F;
        this.textHandler = new TextHandler((var3xx, style) -> {
            String text = Character.toString(var3xx);
            Style style2 = this.styleFor(var3xx, style);
            return style2 == null ? regular.getWidth(text, size) : this.textWidth(text, style2);
        });
    }

    public List<OrderedText> lines(StringVisitable stringVisitable, float var2, int var3) {
        int i = (int)var2;
        if (i < 1) {
            return List.of();
        } else {
            List list = this.textHandler.wrapLines(capitalizeWords(stringVisitable), i, Style.EMPTY);
            if (list.size() <= var3) {
                return Language.getInstance().reorder(list);
            } else {
                ArrayList list2 = new ArrayList(list.subList(0, var3));
                int j = i - (int)Math.ceil((double)this.textHandler.getWidth("…"));
                if (j >= 0) {
                    StringVisitable stringVisitable2 = this.textHandler.trimToWidth((StringVisitable)list2.getLast(), j, Style.EMPTY);
                    list2.set(var3 - 1, StringVisitable.concat(new StringVisitable[]{stringVisitable2, StringVisitable.plain("…")}));
                }

                return Language.getInstance().reorder(list2);
            }
        }
    }

    private float textWidth(String text, Style style) {
        return this.textRenderer.getTextHandler().getWidth(StringVisitable.styled(text, style)) * this.floatValue2;
    }

    private void drawText(DrawContext context, MainMenuScreen.Box settingsOverlayBox, OrderedText orderedText, float x, float var5, float var6, int var7) {
        Runnable action = () -> {
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(x, var5);
            matrices.scale(this.floatValue2, this.floatValue2);
            context.drawText(this.textRenderer, orderedText, 0, 0, var7, false);
            matrices.popMatrix();
        };
        if (settingsOverlayBox != null && !(var5 >= settingsOverlayBox.y() + settingsOverlayBox.h()) && !(x + var6 <= settingsOverlayBox.x()) && !(x >= settingsOverlayBox.x() + settingsOverlayBox.w())) {
            int scaledWindowWidth = context.getScaledWindowWidth();
            int scaledWindowHeight = context.getScaledWindowHeight();
            int scaledWindowWidth2 = Math.round(settingsOverlayBox.x());
            int scaledWindowWidth3 = Math.round(settingsOverlayBox.x() + settingsOverlayBox.w());
            int i1 = Math.round(settingsOverlayBox.y() + settingsOverlayBox.h());
            if (x < settingsOverlayBox.x()) {
                drawClipped(context, 0, 0, scaledWindowWidth2, scaledWindowHeight, action);
            }

            if (x + var6 > settingsOverlayBox.x() + settingsOverlayBox.w()) {
                drawClipped(context, scaledWindowWidth3, 0, scaledWindowWidth, scaledWindowHeight, action);
            }

            if (var5 + 9.0F * this.floatValue2 > (float)i1) {
                drawClipped(context, scaledWindowWidth2, i1, scaledWindowWidth3, scaledWindowHeight, action);
            }
        } else {
            action.run();
        }
    }

    private static StringVisitable capitalizeWords(StringVisitable stringVisitable) {
        ArrayList list = new ArrayList();
        boolean[] aboolean = new boolean[]{true};
        stringVisitable.visit((style, text) -> {
            String[] astring = text.split("\n", -1);

            for (int i = 0; i < astring.length; i++) {
                if (i > 0) {
                    list.add(StringVisitable.plain("\n"));
                    aboolean[0] = true;
                }

                String s = aboolean[0] ? astring[i].stripLeading() : astring[i];
                if (!s.isEmpty()) {
                    list.add(StringVisitable.styled(s, style));
                    aboolean[0] = false;
                }
            }

            return Optional.empty();
        }, Style.EMPTY);
        return StringVisitable.concat(list);
    }

    private static void drawClipped(DrawContext context, int scaledWindowWidth, int var2, int scaledWindowWidth2, int scaledWindowHeight, Runnable action) {
        context.enableScissor(scaledWindowWidth, var2, scaledWindowWidth2, scaledWindowHeight);
        action.run();
        context.disableScissor();
    }

    public void draw(DrawContext context, MainMenuScreen.Box settingsOverlayBox, OrderedText orderedText, float var4, float centerY, int var6) {
        if (var6 >>> 24 != 0) {
            ArrayList<MenuVersionLabel.Data_cy> list = new ArrayList<>();
            StringBuilder builder = new StringBuilder();
            orderedText.accept(
                (var4x, style, var6xx) -> {
                    Style fallback = this.styleFor(var6xx, style);
                    int color = style.getColor() == null ? var6 : var6 & 0xFF000000 | style.getColor().getRgb();
                    MenuVersionLabel.Data_cy data = list.isEmpty() ? null : list.getLast();
                    if (data == null
                        || data.color() != color
                        || !Objects.equals(data.fallback(), fallback)) {
                        data = new MenuVersionLabel.Data_cy(new StringBuilder(), fallback, color);
                        list.add(data);
                    }

                    data.text().appendCodePoint(var6xx);
                    builder.appendCodePoint(var6xx);
                    return true;
                }
            );
            float x = var4 - this.textHandler.getWidth(orderedText) / 2.0F;
            float y = centerY - this.regular.getInkCenterY(builder.toString(), this.size);

            for (MenuVersionLabel.Data_cy data : list) {
                String text = data.text().toString();
                if (data.fallback() == null) {
                    this.regular.draw(text, x, y, this.size, data.color());
                    x += this.regular.getWidth(text, this.size);
                } else {
                    float f2 = this.textWidth(text, data.fallback());
                    this.drawText(
                        context,
                        settingsOverlayBox,
                        OrderedText.styledForwardsVisitedString(text, data.fallback()),
                        x,
                        centerY - 9.0F * this.floatValue2 / 2.0F,
                        f2,
                        data.color()
                    );
                    x += f2;
                }
            }
        }
    }

    private Style styleFor(int var1, Style style) {
        if (style.getFont().equals(StyleSpriteSource.DEFAULT)) {
            if (this.regular.hasGlyph(var1)) {
                return null;
            }

            style = style.withFont(ZELESTA);
        }

        return style.withObfuscated(false);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cy(StringBuilder text, Style fallback, int color) {
    }
}
