package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.engine.Client;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.utils.render.font.FontRegistry;
import zelesta.topka.other.utils.render.font.FontRenderer;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dcx {
    public static final String SWORDS = "A";
    public static final String FOOTPRINTS = "B";
    public static final String USER = "C";
    public static final String EYE = "D";
    public static final String GRID = "E";
    public static final String USERS = "F";
    public static final String SPARKLES = "G";
    public static final String SETTINGS = "H";
    public static final String SEARCH = "I";
    public static final String CLOSE = "J";
    public static final String ACCOUNT = "K";
    public static final String POWER = "L";
    public static final String SERVER = "M";
    public static final String EARTH = "N";
    public static final String MONITOR = "O";
    public static final String KEYBOARD = "P";
    public static final String VOLUME = "Q";
    public static final String CHAT = "R";
    public static final String SHIRT = "S";
    public static final String LANGUAGES = "T";
    public static final String PACKAGE = "U";
    public static final String ACCESSIBILITY = "V";
    public static final String GLOBE = "W";
    public static final String CHART = "X";
    public static final String TARGET = "#3";
    public static final String WORLD = "#4";
    public static final String FOLDER = "#5";
    public static final String SLIDERS = "#6";
    public static final String PALETTE = "#7";
    public static final String EFFECTS = "#8";
    public static final String VIEW = "#9";
    public static final String CLOUD = "#10";
    public static final String PASTE = "#11";
    public static final String SUN = "#12";
    public static final String MAP_PIN = "#13";
    public static final String BOX = "#14";
    public static final String LAYERS = "#15";
    public static final String PANELS = "#16";
    public static final String ORBIT = "#17";
    public static final String SHIELD = "#18";
    public static final String GEM = "#19";
    public static final String CROSSHAIR = "#20";
    public static final String WIND = "#21";
    public static final String ZAP = "#22";
    public static final String MOUNTAIN = "#23";
    public static final String BACKPACK = "#24";
    public static final String BLOCKS = "#25";
    public static final String LOG_OUT = "#26";
    public static final String MOUSE = "#27";
    public static final String WAND = "#28";
    public static final String PICKAXE = "#29";
    public static final String MESSAGE = "#30";
    public static final String PLUS = "#31";
    public static final String MINUS = "#32";
    public static final String CHEVRON_DOWN = "#33";
    public static final String TRASH = "#34";
    public static final String SAVE = "#35";
    public static final String PENCIL = "#36";
    public static final String TYPE = "#37";
    public static final String X = "#38";
    public static final String STAR = "#39";
    public static final String FOLDER_OPEN = "#40";
    public static final String USER_ROUND = "#41";
    public static final String CROWN = "#42";
    public static final String SLIDERS_H = "#43";
    public static final String CHEVRON_RIGHT = "#44";
    public static final String CLOCK = "#45";
    public static final String HARD_DRIVE = "#46";
    public static final String FLAG = "#47";
    public static final String SWORD = "#48";
    public static final String RAINBOW = "#49";
    public static final String LOCK = "#50";
    public static final String SWATCH_BOOK = "#51";
    public static final String CIRCLE_CHECK = "#52";
    public static final String NAVIGATION = "#53";
    public static final String SHIELD_HALF = "#54";
    public static final String TAG = "#55";
    public static final String COPY = "#1";

    private static void drawIconCell(int var0, float centerX, float centerY, float width, int color) {
        Identifier icons = GuiIcons.icons();
        GuiIcons.IconCell iconCell = GuiIcons.iconCell(var0);
        Draw.texture(
            icons,
            iconCell.left(centerX, width),
            iconCell.top(centerY, width),
            width,
            width,
            iconCell.u0(),
            iconCell.v0(),
            iconCell.u1(),
            iconCell.v1(),
            color,
            1.0F,
            0.0F,
            FilterMode.LINEAR,
            true
        );
    }

    public static void chevron(float var0, float centerY, float var2, float var3, int color) {
        float f = var2 * 0.33F;
        float f1 = var2 * 0.14F * var3;
        float radius = 0.075F * var2;
        drawDottedLine(var0 - f, centerY - f1, var0, centerY + f1, radius, color);
        drawDottedLine(var0, centerY + f1, var0 + f, centerY - f1, radius, color);
    }

    private static void drawDottedLine(float var0, float var1, float var2, float var3, float radius, int color) {
        for (int i = 0; i <= 6; i++) {
            float f = (float)i / 6.0F;
            Draw.circle(var0 + (var2 - var0) * f, var1 + (var3 - var1) * f, radius, color);
        }
    }

    private Unnamed_Dcx() {
    }

    public static void reset(float centerX, float centerY, float size, int color) {
        drawIconCell(2, centerX, centerY, size, color);
    }

    public static void copy(float centerX, float centerY, float size, int color) {
        drawIconCell(1, centerX, centerY, size, color);
    }

    public static void check(float centerX, float centerY, float size, int color) {
        drawIconCell(0, centerX, centerY, size, color);
    }

    public static void draw(String icon, float centerX, float centerY, float size, int color) {
        char c0 = icon.charAt(0);
        if (c0 == '#') {
            drawIconCell(Integer.parseInt(icon, 1, icon.length(), 10), centerX, centerY, size, color);
        } else {
            FontRegistry.lucide.drawCentered(icon, centerX, centerY - FontRegistry.lucide.getInkCenterY(icon, size), size, color);
        }
    }

    public static void drawGradient(String icon, float centerX, float centerY, float size, int color, int gradientEnd) {
        if (color != gradientEnd && icon.charAt(0) != '#') {
            FontRenderer fontRenderer = Client.get().render2D().getFontRenderer();
            fontRenderer.setGradientEnd(gradientEnd);
            draw(icon, centerX, centerY, size, color);
            fontRenderer.setGradientEnd(0);
        } else {
            draw(icon, centerX, centerY, size, color);
        }
    }
}
