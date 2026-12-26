package zelesta.topka.features.module.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public enum Category {
    COMBAT("Combat", "B"),
    MOVEMENT("Movement", "H"),
    PLAYER("Player", "N"),
    RENDER("Render", "Q"),
    OTHER("Misc", "L");

    private final String name;
    private final String icon;
    public Animation alphaS = new DecelerateAnimation(300, 1.0);
    public Animation alphaS2 = new DecelerateAnimation(300, 1.0);
    public EasedAnimation animation = new EasedAnimation();

    public String getName() {
        return this.name;
    }

    private Category(String name, String icon) {
        this.name = name;
        this.icon = icon;
    }

    public EasedAnimation getAnimation() {
        return this.animation;
    }

    public Animation getAlphaS() {
        return this.alphaS;
    }

    public Animation getAlphaS2() {
        return this.alphaS2;
    }

    public String getIcon() {
        return this.icon;
    }
}
