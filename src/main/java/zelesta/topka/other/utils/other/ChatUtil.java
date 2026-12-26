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

    public static Text solidText(String var0, int var1) {
        TextColor textcolor = TextColor.fromRgb(var1);
        return Text.literal(var0).styled(var1x -> var1x.withColor(textcolor));
    }

    public static Text gradientText(String var0, Color var1, Color var2) {
        MutableText mutabletext = Text.empty();
        int i = var0.length();

        for (int j = 0; j < i; j++) {
            float f = (float)j / (float)(i - 1);
            int k = (int)((float)var1.getRed() * (1.0F - f) + (float)var2.getRed() * f);
            int l = (int)((float)var1.getGreen() * (1.0F - f) + (float)var2.getGreen() * f);
            int i1 = (int)((float)var1.getBlue() * (1.0F - f) + (float)var2.getBlue() * f);
            TextColor textcolor = TextColor.fromRgb(k << 16 | l << 8 | i1);
            MutableText mutabletext1 = Text.literal(String.valueOf(var0.charAt(j)))
                .copy()
                .styled(var1x -> var1x.withColor(textcolor));
            mutabletext = mutabletext.copy().append(mutabletext1);
        }

        return mutabletext;
    }

    public static void addChatMessageDev(String var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.inGameHud != null && minecraftclient.inGameHud.getChatHud() != null) {
            MutableText mutabletext = Text.literal("")
                .append(gradientText("zelesta [Dev]", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
                .append(Text.literal(" » ").formatted(Formatting.GRAY))
                .append(Text.literal(var0).formatted(Formatting.WHITE));
            minecraftclient.inGameHud.getChatHud().addMessage(mutabletext);
        } else {
            System.out.println("[Nightly Logs] " + var0);
        }
    }

    public static void addChatMessage(String var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.inGameHud != null && minecraftclient.inGameHud.getChatHud() != null) {
            MutableText mutabletext = Text.literal("")
                .append(gradientText("zelesta", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
                .append(Text.literal(" » ").formatted(Formatting.GRAY))
                .append(Text.literal(var0).formatted(Formatting.WHITE));
            minecraftclient.inGameHud.getChatHud().addMessage(mutabletext);
        } else {
            System.out.println("[Nightly Logs] " + var0);
        }
    }
}
