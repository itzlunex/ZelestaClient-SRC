package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.text.OrderedText;
import net.minecraft.client.gui.screen.option.TelemetryInfoScreen;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screen.option.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen.WorldEntryReason;
import org.joml.Matrix3x2fStack;
import zelesta.hud.anim.Spring;
import zelesta.mixins.ConfirmScreenAccessor;
import zelesta.mixins.ConnectScreenAccessor;
import zelesta.mixins.DisconnectedScreenAccessor;
import zelesta.mixins.LevelLoadingScreenAccessor;
import zelesta.mixins.ProgressScreenAccessor;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class VanillaScreenRestyle {
    private static final Font REGULAR = FontRegistry.sf_bold;
    private static final Font REGULAR_2 = FontRegistry.sf_regular;
    private static final float FLOAT_VALUE = 18.0F;
    private static final float FLOAT_VALUE_2 = 14.0F;
    private static final float FLOAT_VALUE_3 = 18.0F;
    private static final float FLOAT_VALUE_4 = 10.5F;
    private static final float FLOAT_VALUE_5 = 14.0F;
    private static final float FLOAT_VALUE_6 = 20.0F;
    private static final float FLOAT_VALUE_7 = 6.0F;
    private static final float FLOAT_VALUE_8 = 150.0F;
    private static final float FLOAT_VALUE_9 = 280.0F;
    private static final float FLOAT_VALUE_10 = 260.0F;
    private static final float FLOAT_VALUE_11 = -1.0F;
    private static final float FLOAT_VALUE_12 = 5.0F;
    private static final long LONG_VALUE = 2200L;
    private static final long LONG_VALUE_2 = 250L;
    private static final float FLOAT_VALUE_13 = 0.93F;
    private static final Spring SPRING = new Spring(0.0, 0.44, 0.8);
    private static final Spring SPRING_2 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_3 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_4 = new Spring(0.0, 0.46, 0.84);
    private static final Spring SPRING_5 = new Spring(0.0, 0.46, 0.84);
    private static long lastTime;
    private static Screen currentScreen;
    private static float current;
    private static long lastTime2;
    private static final List<VanillaScreenRestyle.Data_dh> SERVER_NOT_FOUND = List.of(
        new VanillaScreenRestyle.Data_dh("Server not found", "That address doesn't exist. Check the IP for typos.", "unknownhost", "unknown host", "unresolved"),
        new VanillaScreenRestyle.Data_dh("Connection throttled", "You reconnected too fast. Wait a few seconds and try again.", "throttl"),
        new VanillaScreenRestyle.Data_dh("Connection timed out", "The server didn't answer. It may be offline or blocking you.", "timed out", "timeout"),
        new VanillaScreenRestyle.Data_dh(
            "Connection refused", "Nothing answers on that address. The server is offline or the port is wrong.", "connection refused"
        ),
        new VanillaScreenRestyle.Data_dh(
            "No network", "The server can't be reached from your network. Check your internet connection.", "network is unreachable", "no route to host"
        ),
        new VanillaScreenRestyle.Data_dh("Banned", "This account is banned from the server.", "banned"),
        new VanillaScreenRestyle.Data_dh("Not whitelisted", "This server only lets in whitelisted players.", "whitelist", "white-list"),
        new VanillaScreenRestyle.Data_dh("Server is full", "No free slots right now. Try again later.", "server_full", "server is full"),
        new VanillaScreenRestyle.Data_dh("Version mismatch", "The server runs a different Minecraft version.", "outdated", "incompatible"),
        new VanillaScreenRestyle.Data_dh(
            "Authentication failed",
            "This game session is offline, so online servers refuse it. Open Accounts in the main menu and sign in with your Microsoft account.",
            "invalidsession",
            "invalid session",
            "failed to verify",
            "authservers",
            "unverified_username"
        ),
        new VanillaScreenRestyle.Data_dh("Logged in elsewhere", "This account just joined from another location.", "duplicate_login", "another location"),
        new VanillaScreenRestyle.Data_dh("Kicked", "The server removed you.", "kicked"),
        new VanillaScreenRestyle.Data_dh("Connection lost", "The connection dropped unexpectedly.", "connection reset", "endofstream", "end of stream")
    );

    private VanillaScreenRestyle() {
    }

    public static boolean handles(Screen currentScreen) {
        if (!GlassWidgets.enabled()) {
            return false;
        } else if (currentScreen instanceof LevelLoadingScreen levelLoadingScreen) {
            return ((LevelLoadingScreenAccessor)levelLoadingScreen).zelesta$getReason() == WorldEntryReason.OTHER;
        } else {
            if (currentScreen instanceof MenuLayoutHolder menuLayoutHolder && menuLayoutHolder.zelesta$menuLayout() != null) {
                return true;
            }

            if (!(currentScreen instanceof MessageScreen) && !(currentScreen instanceof AccessibilityOnboardingScreen)) {
                return currentScreen instanceof ConfirmScreen ? true : menuContext() && dialog(currentScreen);
            } else {
                return true;
            }
        }
    }

    public static boolean render(Screen currentScreen, DrawContext context, int var2, int var3, float var4) {
        if (!handles(currentScreen)) {
            return false;
        } else if (currentScreen instanceof LevelLoadingScreen levelLoadingScreen) {
            drawPrompt(currentScreen, "Loading world", null, ((LevelLoadingScreenAccessor)levelLoadingScreen).zelesta$getLoadProgress(), context, var2, var3, var4);
            return true;
        } else if (currentScreen instanceof AccessibilityOnboardingScreen) {
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), -15724524);
            MainMenuScreen.Box box = childBounds(currentScreen);
            if (box != null) {
                context.createNewRootLayer();
                GlassWidgets.panel(context, box.x(), box.y(), box.w(), box.h(), 0.0F, true);
            }

            context.createNewRootLayer();
            return false;
        } else if (currentScreen instanceof MenuLayoutHolder menuLayoutHolder) {
            menuLayoutHolder.zelesta$menuLayout().render(currentScreen, context, var2, var3, var4);
            return true;
        } else if (currentScreen instanceof ConfirmScreen currentScreen2) {
            drawPromptCard(
                currentScreen2,
                promptLayout(currentScreen2, currentScreen2.getTitle().getString(), titleText(((ConfirmScreenAccessor)currentScreen2).zelesta$getMessage())),
                context,
                var2,
                var3,
                var4
            );
            return true;
        } else if (currentScreen instanceof DisconnectedScreen currentScreen3) {
            return drawDisconnected(currentScreen3, context, var2, var3, var4);
        } else if (currentScreen instanceof ProgressScreen mdy2) {
            ProgressScreenAccessor mdy = (ProgressScreenAccessor)mdy2;
            drawPrompt(
                currentScreen,
                titleText(mdy.zelesta$getProgressTitle()),
                titleText(mdy.zelesta$getTask()),
                mdy.zelesta$getProgress() > 0 ? (float)mdy.zelesta$getProgress() / 100.0F : -1.0F,
                context,
                var2,
                var3,
                var4
            );
            return true;
        } else if (currentScreen instanceof ConnectScreen connectScreen) {
            drawPrompt(currentScreen, titleText(currentScreen.getTitle()), titleText(((ConnectScreenAccessor)connectScreen).zelesta$getStatus()), -1.0F, context, var2, var3, var4);
            return true;
        } else {
            drawPrompt(currentScreen, titleText(currentScreen.getTitle()), null, -1.0F, context, var2, var3, var4);
            return true;
        }
    }

    public static void layoutDialogButtons(ConfirmScreen currentScreen) {
        if (menuContext() || styled()) {
            layoutButtons(promptLayout(currentScreen, currentScreen.getTitle().getString(), titleText(((ConfirmScreenAccessor)currentScreen).zelesta$getMessage())).card(), pressableWidgets(currentScreen));
        }
    }

    public static boolean settings(Screen currentScreen) {
        return currentScreen instanceof GameOptionsScreen
            || currentScreen instanceof OptionsScreen
            || currentScreen instanceof PackScreen
            || currentScreen instanceof TelemetryInfoScreen
            || currentScreen instanceof CreditsAndAttributionScreen
            || currentScreen instanceof ConfirmScreen;
    }

    public static boolean dialog(Screen currentScreen) {
        return currentScreen instanceof ConfirmScreen
            || currentScreen instanceof ProgressScreen
            || currentScreen instanceof ConnectScreen
            || currentScreen instanceof MessageScreen
            || currentScreen instanceof LevelLoadingScreen
            || currentScreen instanceof DisconnectedScreen;
    }

    public static boolean menuContext() {
        return MinecraftClient.getInstance().world == null && GlassWidgets.enabled();
    }

    private static void drawPrompt(Screen currentScreen, String text, String text2, float var3, DrawContext context, int var5, int var6, float var7) {
        List<PressableWidget> list = pressableWidgets(currentScreen);
        boolean flag = text2 != null && !text2.isBlank();
        float h = 36.0F + (flag ? 18.0F : 0.0F) + 14.0F + 4.0F + 18.0F + (list.isEmpty() ? 0.0F : 32.0F);
        float w = Math.min(260.0F, (float)currentScreen.width - 24.0F);
        MainMenuScreen.Box box = new MainMenuScreen.Box(((float)currentScreen.width - w) / 2.0F, ((float)currentScreen.height - h) / 2.0F, w, h);
        MainMenuScreen.Box box2 = animateCard(box);
        float factor = cardAlpha();
        float centerX = box2.x() + box2.w() / 2.0F;
        float width = box2.w() - 36.0F;
        Render2D.beginGuiOverlay();
        backdrop(currentScreen);
        drawCard(box2, 0.62F, factor);
        float y = box2.y() + 18.0F;
        REGULAR.drawCentered(MainMenuScreen.ellipsize(REGULAR, text == null ? "" : text, 14.0F, width), centerX, y, 14.0F, ColorUtil.multAlpha(-1, factor));
        y += 18.0F;
        if (flag) {
            y += 4.0F;
            REGULAR_2.drawCentered(MainMenuScreen.ellipsize(REGULAR_2, text2, 10.5F, width), centerX, y, 10.5F, ColorUtil.multAlpha(-1275068417, factor));
            y += 14.0F;
        }

        y += 14.0F;
        int color = ColorUtil.multAlpha(ColorUtil.client(), factor);
        float x = box2.x() + 18.0F;
        Draw.rect(x, y, width, 4.0F, ColorUtil.multAlpha(654311423, factor), 2.0F);
        if (var3 >= 0.0F) {
            float width2 = width * transitionAlpha(currentScreen, MathHelper.clamp(var3, 0.0F, 1.0F));
            Draw.glow(x, y, width2, 4.0F, ColorUtil.replAlpha(color, 0.45F * factor), 2.0F, 6.0F, 0.8F);
            Draw.rect(x, y, width2, 4.0F, color, 2.0F);
        } else {
            float f13 = (float)(Util.getMeasuringTimeMs() % 2200L) / 2200.0F;
            float f8 = f13 * f13 * (3.0F - 2.0F * f13);
            float f9 = width * 0.32F;
            float f10 = (width + f9) * f8 - f9;
            float f11 = Math.max(0.0F, f10);
            float f12 = Math.min(width, f10 + f9);
            if (f12 > f11) {
                Draw.rect(x + f11, y, f12 - f11, 4.0F, color, 2.0F);
            }
        }

        Render2D.endGuiOverlay();
        if (!list.isEmpty()) {
            float f14 = box.y() + box.h() - 18.0F - 20.0F;
            int j = (int)Math.min(150.0F, box.w() - 36.0F);

            for (PressableWidget pressableWidget : list) {
                pressableWidget.setWidth(j);
                pressableWidget.setPosition(Math.round(box.x() + (box.w() - (float)j) / 2.0F), Math.round(f14));
            }

            renderButtons(currentScreen, context, var5, var6, var7);
        }
    }

    private static MainMenuScreen.Box childBounds(Screen currentScreen) {
        float maxValue = Float.MAX_VALUE;
        float maxValue2 = Float.MAX_VALUE;
        float f2 = -Float.MAX_VALUE;
        float f3 = -Float.MAX_VALUE;

        for (Element element : currentScreen.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickableWidget = (ClickableWidget)element;
                if (clickableWidget.visible) {
                    maxValue = Math.min(maxValue, (float)clickableWidget.getX());
                    maxValue2 = Math.min(maxValue2, (float)clickableWidget.getY());
                    f2 = Math.max(f2, (float)clickableWidget.getRight());
                    f3 = Math.max(f3, (float)clickableWidget.getBottom());
                }
            }
        }

        if (f2 <= maxValue) {
            return null;
        } else {
            float x = Math.max(8.0F, maxValue - 18.0F);
            float y = Math.max(8.0F, maxValue2 - 18.0F);
            return new MainMenuScreen.Box(
                x, y, Math.min((float)currentScreen.width - 8.0F, f2 + 18.0F) - x, Math.min((float)currentScreen.height - 8.0F, f3 + 18.0F) - y
            );
        }
    }

    private static String titleText(Text title) {
        return title == null ? null : title.getString();
    }

    public static boolean styled() {
        if (!GlassWidgets.enabled()) {
            return false;
        } else {
            MinecraftClient client = MinecraftClient.getInstance();
            return client.world == null || settings(client.currentScreen);
        }
    }

    public static void settingsCard(Screen currentScreen) {
        MainMenuScreen.Box box = childBounds(currentScreen);
        Render2D.beginGuiOverlay();
        backdrop(currentScreen);
        if (box != null) {
            glassCard(box, 0.58F);
        }

        Render2D.endGuiOverlay();
    }

    public static void backdrop(Screen currentScreen) {
        if (MinecraftClient.getInstance().world != null) {
            Draw.rect(0.0F, 0.0F, (float)currentScreen.width, (float)currentScreen.height, -1609954802);
        } else if (!MainMenuScreen.renderSharedBackground()) {
            Draw.rect(0.0F, 0.0F, (float)currentScreen.width, (float)currentScreen.height, -267382764);
        }
    }

    private static VanillaScreenRestyle.Data_cw promptLayout(Screen currentScreen, String text, String text2) {
        List list = pressableWidgets(currentScreen);
        float f = (float)list.size() * 150.0F + (float)Math.max(0, list.size() - 1) * 6.0F;
        float clamped = MathHelper.clamp(f + 36.0F, 280.0F, (float)currentScreen.width - 24.0F);
        float f2 = clamped - 36.0F;
        List title = wrapText(REGULAR, text, 14.0F, f2);
        List message = text2 == null ? List.of() : wrapText(REGULAR_2, text2, 10.5F, f2);
        float h = 18.0F + (float)title.size() * 18.0F + 6.0F + (float)message.size() * 14.0F + 16.0F + 20.0F + 18.0F;
        return new VanillaScreenRestyle.Data_cw(
            new MainMenuScreen.Box(((float)currentScreen.width - clamped) / 2.0F, ((float)currentScreen.height - h) / 2.0F, clamped, h), title, message
        );
    }

    private static void drawPromptCard(Screen currentScreen, VanillaScreenRestyle.Data_cw data, DrawContext context, int var3, int var4, float var5) {
        MainMenuScreen.Box box = animateCard(data.card());
        float cardAlpha = cardAlpha();
        Render2D.beginGuiOverlay();
        backdrop(currentScreen);
        drawCard(box, 0.62F, cardAlpha);
        float centerX = box.x() + box.w() / 2.0F;
        float y = box.y() + 18.0F;

        for (String text : data.title()) {
            REGULAR.drawCentered(text, centerX, y, 14.0F, ColorUtil.multAlpha(-1, cardAlpha));
            y += 18.0F;
        }

        y += 6.0F;

        for (String text : data.message()) {
            REGULAR_2.drawCentered(text, centerX, y, 10.5F, ColorUtil.multAlpha(-1275068417, cardAlpha));
            y += 14.0F;
        }

        Render2D.endGuiOverlay();
        renderButtons(currentScreen, context, var3, var4, var5);
    }

    private static boolean drawDisconnected(DisconnectedScreen currentScreen, DrawContext context, int var2, int var3, float var4) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        Text text = ((DisconnectedScreenAccessor)currentScreen).zelesta$getInfo().reason();
        VanillaScreenRestyle.Data_dh data = dialogKind(text);
        MutableText text2 = (data == null
                ? currentScreen.getTitle().copy()
                : Text.literal(data.title()))
            .formatted(Formatting.BOLD);
        Object object = data == null ? text : Text.literal(data.hint() + "\n\n").append(text);
        float w = Math.min(360.0F, (float)currentScreen.width - 24.0F);
        float f1 = Math.max(1.0F, w - 36.0F);
        float f2 = 1.4F;
        List list = textRenderer.wrapLines(text2, Math.max(1, (int)(f1 / f2)));
        List<OrderedText> list2 = textRenderer.wrapLines((StringVisitable)object, (int)f1);
        float h = 36.0F + (float)list.size() * 18.0F + 9.0F + (float)list2.size() * 14.0F + 16.0F + 20.0F;
        Render2D.beginGuiOverlay();
        backdrop(currentScreen);
        if (!(h > (float)currentScreen.height - 16.0F) && !(w < 68.0F)) {
            MainMenuScreen.Box box = new MainMenuScreen.Box(((float)currentScreen.width - w) / 2.0F, ((float)currentScreen.height - h) / 2.0F, w, h);
            drawCard(box, 0.62F, 1.0F);
            Render2D.endGuiOverlay();
            context.createNewRootLayer();
            float f4 = box.x() + box.w() / 2.0F;
            float f5 = box.y() + 18.0F;
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(f4, f5);
            matrices.scale(f2, f2);

            for (int i = 0; i < list.size(); i++) {
                OrderedText orderedText = (OrderedText)list.get(i);
                context.drawText(textRenderer, orderedText, -textRenderer.getWidth(orderedText) / 2, Math.round((float)i * 18.0F / f2), -1, true);
            }

            matrices.popMatrix();
            f5 += (float)list.size() * 18.0F + 9.0F;

            for (OrderedText orderedText : list2) {
                OrderedText orderedText2 = characterVisitor -> orderedText.accept(
                        (var1xxx, style, var3x) -> characterVisitor.accept(var1xxx, style.isObfuscated() ? style.withObfuscated(false) : style, var3x)
                    );
                context.drawText(
                    textRenderer, orderedText2, Math.round(f4 - (float)textRenderer.getWidth(orderedText2) / 2.0F), Math.round(f5), -1906962, true
                );
                f5 += 14.0F;
            }

            layoutButtons(box, pressableWidgets(currentScreen));
            renderButtons(currentScreen, context, var2, var3, var4);
            return true;
        } else {
            Render2D.endGuiOverlay();
            return false;
        }
    }

    private static float transitionAlpha(Screen currentScreen2, float target) {
        long now = Util.getMeasuringTimeMs();
        if (currentScreen2 != currentScreen) {
            currentScreen = currentScreen2;
            current = 0.0F;
        } else {
            float clamped = MathHelper.clamp((float)(now - lastTime2) / 1000.0F, 0.0F, 0.1F);
            current = MainMenuScreen.approach(current, target, clamped, 5.0F);
        }

        lastTime2 = now;
        return current;
    }

    public static void glassCard(MainMenuScreen.Box box, float var1) {
        drawCard(box, var1, 1.0F);
    }

    private static void drawCard(MainMenuScreen.Box box, float var1, float alpha) {
        Render2D.glass(box.x(), box.y(), box.w(), box.h(), 16.0F, 32.0F, alpha, 26.0F, 0.06F, 0.07F, 0.11F, var1 * alpha);
        GlassBlurRenderer.flush();
        Draw.glassOutline(box.x(), box.y(), box.w(), box.h(), 1.0F, 16.0F, 0.5F * alpha, 0.0F);
    }

    private static MainMenuScreen.Box animateCard(MainMenuScreen.Box box) {
        long now = Util.getMeasuringTimeMs();
        if (now - lastTime > 250L) {
            SPRING_2.snap((double)box.x());
            SPRING_3.snap((double)box.y());
            SPRING_4.snap((double)box.w());
            SPRING_5.snap((double)box.h());
            SPRING.snap(0.0);
        }

        lastTime = now;
        float f = 0.93F + 0.06999999F * SPRING.setOwner(1.0).getFloat();
        float f1 = SPRING_4.setOwner((double)box.w()).getFloat();
        float f2 = SPRING_5.setOwner((double)box.h()).getFloat();
        float x = SPRING_2.setOwner((double)box.x()).getFloat() + f1 * (1.0F - f) / 2.0F;
        float y = SPRING_3.setOwner((double)box.y()).getFloat() + f2 * (1.0F - f) / 2.0F;
        return new MainMenuScreen.Box(x, y, f1 * f, f2 * f);
    }

    private static List<PressableWidget> pressableWidgets(Screen currentScreen) {
        ArrayList list = new ArrayList();

        for (Element element : currentScreen.children()) {
            if (element instanceof PressableWidget pressableWidget) {
                list.add(pressableWidget);
            }
        }

        return list;
    }

    private static float cardAlpha() {
        return MathHelper.clamp(SPRING.getFloat(), 0.0F, 1.0F);
    }

    private static void renderButtons(Screen currentScreen, DrawContext context, int var2, int var3, float var4) {
        for (PressableWidget pressableWidget : pressableWidgets(currentScreen)) {
            pressableWidget.render(context, var2, var3, var4);
        }
    }

    private static List<String> wrapText(Font regular, String text, float size, float var3) {
        ArrayList list = new ArrayList();

        for (String s : text.split("\n")) {
            StringBuilder builder = new StringBuilder();

            for (String text2 : s.split(" ")) {
                String text3;
                if (builder.isEmpty()) {
                    text3 = text2;
                } else {
                    String s3 = String.valueOf(builder);
                    text3 = s3 + " " + text2;
                }

                if (!builder.isEmpty() && regular.getWidth(text3, size) > var3) {
                    list.add(builder.toString());
                    builder = new StringBuilder(text2);
                } else {
                    builder = new StringBuilder(text3);
                }
            }

            list.add(builder.toString());
        }

        return list;
    }

    private static VanillaScreenRestyle.Data_dh dialogKind(Text text) {
        String s = text.getContent() instanceof TranslatableTextContent translatableTextContent ? translatableTextContent.getKey() : "";
        String s2 = text.getString();
        String s3 = (s + " " + s2).toLowerCase(Locale.ROOT);

        for (VanillaScreenRestyle.Data_dh data : SERVER_NOT_FOUND) {
            for (String s1 : data.keys()) {
                if (s3.contains(s1)) {
                    return data;
                }
            }
        }

        return null;
    }

    private static void layoutButtons(MainMenuScreen.Box box, List<PressableWidget> list) {
        if (!list.isEmpty()) {
            float f = box.w() - 36.0F;
            int i = (int)Math.min(150.0F, (f - (float)(list.size() - 1) * 6.0F) / (float)list.size());
            float f1 = (float)(list.size() * i) + (float)(list.size() - 1) * 6.0F;
            float f2 = box.x() + (box.w() - f1) / 2.0F;
            int j = Math.round(box.y() + box.h() - 18.0F - 20.0F);

            for (PressableWidget pressableWidget : list) {
                pressableWidget.setWidth(i);
                pressableWidget.setPosition(Math.round(f2), j);
                f2 += (float)i + 6.0F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cw(MainMenuScreen.Box card, List<String> title, List<String> message) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dh(String title, String hint, String... keys) {
    }
}
