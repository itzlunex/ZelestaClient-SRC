package zelesta.topka.other.manager;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public enum Theme {
    NIGHT(
        "Blue",
        new Color(9151231).getRGB(),
        new Color(-1726867157, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(9151231).getRGB()
    ),
    AKAR(
        "Red",
        new Color(16747403).getRGB(),
        new Color(-1726280692, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(16747403).getRGB()
    ),
    VIOLKA(
        "Violet",
        new Color(10521599).getRGB(),
        new Color(-1726672860, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(10521599).getRGB()
    ),
    TOXIS(
        "Toxis",
        new Color(9961355).getRGB(),
        new Color(-1726996979, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(12189579).getRGB()
    ),
    White(
        "White",
        new Color(14671839).getRGB(),
        new Color(-1728053248, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(14671839).getRGB()
    ),
    RAINBOW(
        "Rainbow",
        new Color(151, 71, 255).getRGB(),
        new Color(-1726801621, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(151, 71, 255).getRGB()
    ),
    Purple(
        "Purple",
        new Color(216, 68, 234).getRGB(),
        new Color(-1725690581, true).getRGB(),
        ColorUtil.getColor(240),
        ColorUtil.getColor(160),
        ColorUtil.getColor(24, 24, 27),
        new Color(216, 68, 234).getRGB()
    );

    private final String name;
    private final int intValue;
    private final int intValue2;
    private final int text;
    private final int textDark;
    private final int rectTwo;
    private final int textClientC;
    public Animation animation = new DecelerateAnimation(300, 1.0);

    public String getName() {
        return this.name;
    }

    private Theme(String var3, int var4, int var5, int var6, int var7, int var8, int var9) {
        this.name = var3;
        this.intValue = var4;
        this.intValue2 = var5;
        this.text = var6;
        this.textDark = var7;
        this.rectTwo = var8;
        this.textClientC = var9;
    }

    public int getText() {
        return this.text;
    }

    public int getText_dark() {
        return this.textDark;
    }

    public int getText_client_c() {
        return this.textClientC;
    }

    public int getRect_two() {
        return this.rectTwo;
    }

    public int getRect() {
        return this == RAINBOW ? -1728053248 | ColorUtil.multDark(ColorUtil.getGlobalRainbow(1.0F), 0.18F) & 16777215 : this.intValue2;
    }

    public int getClient() {
        return this == RAINBOW ? ColorUtil.getGlobalRainbow(1.0F) : this.intValue;
    }
}
