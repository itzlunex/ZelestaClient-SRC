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

    private static void priv_isa(int var0, float var1, float var2, float var3, int var4) {
        Identifier identifier = GuiIcons.icons();
        GuiIcons.IconCell guiicons$iconcell = GuiIcons.iconCell(var0);
        Draw.texture(
            identifier,
            guiicons$iconcell.left(var1, var3),
            guiicons$iconcell.top(var2, var3),
            var3,
            var3,
            guiicons$iconcell.u0(),
            guiicons$iconcell.v0(),
            guiicons$iconcell.u1(),
            guiicons$iconcell.v1(),
            var4,
            1.0F,
            0.0F,
            FilterMode.LINEAR,
            true
        );
    }

    public static void chevron(float var0, float var1, float var2, float var3, int var4) {
        float f = var2 * 0.33F;
        float f1 = var2 * 0.14F * var3;
        float f2 = 0.075F * var2;
        priv_usa(var0 - f, var1 - f1, var0, var1 + f1, f2, var4);
        priv_usa(var0, var1 + f1, var0 + f, var1 - f1, f2, var4);
    }

    private static void priv_usa(float var0, float var1, float var2, float var3, float var4, int var5) {
        for (int i = 0; i <= 6; i++) {
            float f = (float)i / 6.0F;
            Draw.circle(var0 + (var2 - var0) * f, var1 + (var3 - var1) * f, var4, var5);
        }
    }

    private Unnamed_Dcx() {
    }

    public static void reset(float var0, float var1, float var2, int var3) {
        priv_isa(2, var0, var1, var2, var3);
    }

    public static void copy(float var0, float var1, float var2, int var3) {
        priv_isa(1, var0, var1, var2, var3);
    }

    public static void check(float var0, float var1, float var2, int var3) {
        priv_isa(0, var0, var1, var2, var3);
    }

    public static void draw(String var0, float var1, float var2, float var3, int var4) {
        char c0 = var0.charAt(0);
        if (c0 == '#') {
            priv_isa(Integer.parseInt(var0, 1, var0.length(), 10), var1, var2, var3, var4);
        } else {
            FontRegistry.lucide.drawCentered(var0, var1, var2 - FontRegistry.lucide.getInkCenterY(var0, var3), var3, var4);
        }
    }

    public static void drawGradient(String var0, float var1, float var2, float var3, int var4, int var5) {
        if (var4 != var5 && var0.charAt(0) != '#') {
            FontRenderer fontrenderer = Client.get().render2D().getFontRenderer();
            fontrenderer.setGradientEnd(var5);
            draw(var0, var1, var2, var3, var4);
            fontrenderer.setGradientEnd(0);
        } else {
            draw(var0, var1, var2, var3, var4);
        }
    }
}
