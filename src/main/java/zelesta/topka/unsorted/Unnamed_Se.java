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

    private static boolean priv_bax(Style var0) {
        return var0.isStrikethrough() || var0.isUnderlined() || var0.isObfuscated();
    }

    private static List<Unnamed_Se.Data_ac> priv_aax(MsdfFont var0, Text var1) {
        ArrayList arraylist = new ArrayList();
        var1.asOrderedText().accept((var2x, var3, var4) -> {
            if (var4 != 8205 && var4 != 65038 && var4 != 65039) {
                boolean flag = priv_bax(var3) || !var3.getFont().equals(StyleSpriteSource.DEFAULT) || !var0.has(var4);
                Unnamed_Se.Data_ac unnamed_se$data_ac = arraylist.isEmpty() ? null : (Unnamed_Se.Data_ac)arraylist.get(arraylist.size() - 1);
                if (unnamed_se$data_ac == null || unnamed_se$data_ac.vanilla() != flag || !unnamed_se$data_ac.style().equals(var3)) {
                    unnamed_se$data_ac = new Unnamed_Se.Data_ac(new StringBuilder(), var3, flag);
                    arraylist.add(unnamed_se$data_ac);
                }

                unnamed_se$data_ac.text().appendCodePoint(var4);
                return true;
            } else {
                return true;
            }
        });
        return arraylist;
    }

    private static void priv_tax(List<Unnamed_Se.Data_ac> var0, boolean var1) {
        if (var1) {
            for (Unnamed_Se.Data_ac unnamed_se$data_ac : var0) {
                StringBuilder stringbuilder = unnamed_se$data_ac.text();

                while (!priv_bax(unnamed_se$data_ac.style()) && !stringbuilder.isEmpty() && Character.isWhitespace(stringbuilder.charAt(0))) {
                    stringbuilder.deleteCharAt(0);
                }

                if (!stringbuilder.isEmpty()) {
                    break;
                }
            }
        }

        for (int i = var0.size() - 1; i >= 0; i--) {
            Unnamed_Se.Data_ac unnamed_se$data_ac1 = var0.get(i);
            StringBuilder stringbuilder1 = unnamed_se$data_ac1.text();

            while (
                !priv_bax(unnamed_se$data_ac1.style())
                    && !stringbuilder1.isEmpty()
                    && Character.isWhitespace(stringbuilder1.charAt(stringbuilder1.length() - 1))
            ) {
                stringbuilder1.setLength(stringbuilder1.length() - 1);
            }

            if (!stringbuilder1.isEmpty()) {
                break;
            }
        }
    }

    public static float draw(
        DrawContext var0,
        MsdfFont var1,
        Text var2,
        float var3,
        float var4,
        float var5,
        int var6,
        float var7,
        IntUnaryOperator var8,
        boolean var9,
        Unnamed_Se.Callback_bc var10
    ) {
        List<Unnamed_Se.Data_ac> list = priv_aax(var1, var2);
        priv_tax(list, var9);
        TextRenderer textrenderer = MinecraftClient.getInstance().textRenderer;
        float f = var1.capHeight(var5) / 7.0F;
        float f1 = var3;

        for (Unnamed_Se.Data_ac unnamed_se$data_ac : list) {
            String s = unnamed_se$data_ac.text().toString();
            if (!s.isEmpty()) {
                TextColor textcolor = unnamed_se$data_ac.style().getColor();
                int i = textcolor == null ? var6 : var8.applyAsInt(0xFF000000 | textcolor.getRgb());
                if (unnamed_se$data_ac.vanilla()) {
                    MutableText mutabletext = Text.literal(s).setStyle(unnamed_se$data_ac.style().withColor(i & 16777215));
                    if (var0 != null) {
                        var0.getMatrices().pushMatrix();
                        var0.getMatrices().translate(f1, var4 - 7.0F * f);
                        var0.getMatrices().scale(f, f);
                        var0.drawText(textrenderer, mutabletext, 0, 0, HudColors.fade(i, var7), false);
                        var0.getMatrices().popMatrix();
                    }

                    f1 += (float)textrenderer.getWidth(mutabletext) * f;
                } else {
                    if (var0 != null) {
                        var10.paint(s, f1, i);
                    }

                    f1 += var1.getWidth(s, var5);
                }
            }
        }

        return f1 - var3;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_bc {
        void paint(String var1, float var2, int var3);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ac(StringBuilder text, Style style, boolean vanilla) {
    }
}
