package zelesta.hud.gui;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public enum HitSounds {
    HIT_SOFT,
    HIT_PUNCH,
    HIT_METAL,
    HIT_WOOD,
    HIT_GLASS,
    HIT_BELL,
    HIT_PLATE,
    HIT_PLUCK,
    HIT_TICK,
    HIT_DROP,
    SLICE,
    CRIT_ZAP,
    CRIT_PHASER,
    CRIT_GLASS,
    CRIT_HIGH,
    WIN_STEEL,
    WIN_PIZZI,
    WIN_NES,
    WIN_POWER,
    COINS,
    JOIN_CONFIRM,
    DEATH_DOWN,
    ALARM,
    TOTEM_CHIME,
    LEVEL_UP,
    PAGE,
    UI_CLICK,
    UI_HOVER,
    UI_TOGGLE_ON,
    UI_TOGGLE_OFF,
    UI_OPEN,
    UI_CLOSE,
    UI_SELECT,
    UI_SCROLL,
    UI_SLIDER,
    UI_TYPE,
    UI_TAB,
    UI_NOTIFY;

    private static final List<HitSounds> CHOOSABLE = List.of(values()).stream().filter(hitSounds -> !hitSounds.name().startsWith("UI_")).toList();

    public static HitSounds get(String id) {
        for (HitSounds hitSounds : values()) {
            if (hitSounds.id().equals(id)) {
                return hitSounds;
            }
        }

        return null;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public Identifier file() {
        return Identifier.of("zelesta", "sounds/" + this.id() + ".ogg");
    }

    public static List<HitSounds> choosable() {
        return CHOOSABLE;
    }
}
