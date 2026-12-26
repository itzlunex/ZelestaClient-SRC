package zelesta.topka.unsorted;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.font.MsdfFont;

@Environment(EnvType.CLIENT)
public final class Unnamed_Se {
    private static final float FLOAT_VALUE = 7.0F;

    private Unnamed_Se() {
    }

    private static boolean hasDecoration(Style style) {
        return style.isStrikethrough() || style.isUnderlined() || style.isObfuscated();
    }

    private static List<Unnamed_Se.Data_ac> splitRuns(MsdfFont semibold, Text name) {
        ArrayList list = new ArrayList();
        name.asOrderedText().accept((var2x, style, var4) -> {
            if (var4 != 8205 && var4 != 65038 && var4 != 65039) {
                boolean vanilla = hasDecoration(style) || !style.getFont().equals(StyleSpriteSource.DEFAULT) || !semibold.has(var4);
                Unnamed_Se.Data_ac data = list.isEmpty() ? null : (Unnamed_Se.Data_ac)list.get(list.size() - 1);
                if (data == null || data.vanilla() != vanilla || !data.style().equals(style)) {
                    data = new Unnamed_Se.Data_ac(new StringBuilder(), style, vanilla);
                    list.add(data);
                }

                data.text().appendCodePoint(var4);
                return true;
            } else {
                return true;
            }
        });
        return list;
    }

    private static void trimRuns(List<Unnamed_Se.Data_ac> list, boolean var1) {
        if (var1) {
            for (Unnamed_Se.Data_ac data : list) {
                StringBuilder builder = data.text();

                while (!hasDecoration(data.style()) && !builder.isEmpty() && Character.isWhitespace(builder.charAt(0))) {
                    builder.deleteCharAt(0);
                }

                if (!builder.isEmpty()) {
                    break;
                }
            }
        }

        for (int i = list.size() - 1; i >= 0; i--) {
            Unnamed_Se.Data_ac data = list.get(i);
            StringBuilder builder = data.text();

            while (
                !hasDecoration(data.style())
                    && !builder.isEmpty()
                    && Character.isWhitespace(builder.charAt(builder.length() - 1))
            ) {
                builder.setLength(builder.length() - 1);
            }

            if (!builder.isEmpty()) {
                break;
            }
        }
    }

    public static float draw(
        DrawContext penalizedPathLength,
        MsdfFont semibold,
        Text displayName,
        float var3,
        float var4,
        float size,
        int getName,
        float alpha,
        IntUnaryOperator intUnaryOperator,
        boolean var9,
        Unnamed_Se.Callback_bc callback
    ) {
        List<Unnamed_Se.Data_ac> list = splitRuns(semibold, displayName);
        trimRuns(list, var9);
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        float f = semibold.capHeight(size) / 7.0F;
        float f1 = var3;

        for (Unnamed_Se.Data_ac data : list) {
            String word = data.text().toString();
            if (!word.isEmpty()) {
                TextColor color = data.style().getColor();
                int color2 = color == null ? getName : intUnaryOperator.applyAsInt(0xFF000000 | color.getRgb());
                if (data.vanilla()) {
                    MutableText text = Text.literal(word).setStyle(data.style().withColor(color2 & 16777215));
                    if (penalizedPathLength != null) {
                        penalizedPathLength.getMatrices().pushMatrix();
                        penalizedPathLength.getMatrices().translate(f1, var4 - 7.0F * f);
                        penalizedPathLength.getMatrices().scale(f, f);
                        penalizedPathLength.drawText(textRenderer, text, 0, 0, HudColors.fade(color2, alpha), false);
                        penalizedPathLength.getMatrices().popMatrix();
                    }

                    f1 += (float)textRenderer.getWidth(text) * f;
                } else {
                    if (penalizedPathLength != null) {
                        callback.paint(word, f1, color2);
                    }

                    f1 += semibold.getWidth(word, size);
                }
            }
        }

        return f1 - var3;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_bc {
        void paint(String text, float var2, int color);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ac(StringBuilder text, Style style, boolean vanilla) {
    }
}
