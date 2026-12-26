package zelesta.topka.other.utils.other;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class ChatUtil implements IMinecraft {
    private ChatUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Text solidText(String text, int var1) {
        TextColor textColor = TextColor.fromRgb(var1);
        return Text.literal(text).styled(style -> style.withColor(textColor));
    }

    public static Text gradientText(String text, Color color, Color color2) {
        MutableText text2 = Text.empty();
        int length = text.length();

        for (int j = 0; j < length; j++) {
            float f = (float)j / (float)(length - 1);
            int k = (int)((float)color.getRed() * (1.0F - f) + (float)color2.getRed() * f);
            int l = (int)((float)color.getGreen() * (1.0F - f) + (float)color2.getGreen() * f);
            int i1 = (int)((float)color.getBlue() * (1.0F - f) + (float)color2.getBlue() * f);
            TextColor textColor = TextColor.fromRgb(k << 16 | l << 8 | i1);
            MutableText text3 = Text.literal(String.valueOf(text.charAt(j)))
                .copy()
                .styled(style -> style.withColor(textColor));
            text2 = text2.copy().append(text3);
        }

        return text2;
    }

    public static void addChatMessageDev(String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud != null && client.inGameHud.getChatHud() != null) {
            MutableText text2 = Text.literal("")
                .append(gradientText("zelesta [Dev]", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
                .append(Text.literal(" » ").formatted(Formatting.GRAY))
                .append(Text.literal(text).formatted(Formatting.WHITE));
            client.inGameHud.getChatHud().addMessage(text2);
        } else {
            System.out.println("[Nightly Logs] " + text);
        }
    }

    public static void addChatMessage(String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud != null && client.inGameHud.getChatHud() != null) {
            MutableText text2 = Text.literal("")
                .append(gradientText("zelesta", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
                .append(Text.literal(" » ").formatted(Formatting.GRAY))
                .append(Text.literal(text).formatted(Formatting.WHITE));
            client.inGameHud.getChatHud().addMessage(text2);
        } else {
            System.out.println("[Nightly Logs] " + text);
        }
    }
}
