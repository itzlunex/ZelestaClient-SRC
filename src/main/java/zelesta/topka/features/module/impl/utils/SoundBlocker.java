package zelesta.topka.features.module.impl.utils;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import zelesta.engine.Client;
import zelesta.mixins.SoundManagerAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Sound Blocker",
    desc = "Mutes or dampens game sounds",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class SoundBlocker extends Module {
    private final MultiModeSetting categories = new MultiModeSetting(
        this,
        "Categories",
        BooleanSetting.of("Music", false),
        BooleanSetting.of("Records", false),
        BooleanSetting.of("Weather", false),
        BooleanSetting.of("Blocks", false),
        BooleanSetting.of("Hostile", false),
        BooleanSetting.of("Neutral", false),
        BooleanSetting.of("Players", false),
        BooleanSetting.of("Ambient", false),
        BooleanSetting.of("Voice", false),
        BooleanSetting.of("UI", false)
    );
    private final ModeSetting groupAction = new ModeSetting(this, "Group action", "Mute", "Dampen");
    private final NumberSetting dampenVolume = new NumberSetting(this, "Dampen volume", 0.3F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.groupAction.is("Dampen"));
    private final MultiModeSetting soundGroups = new MultiModeSetting(
        this,
        "Sound groups",
        BooleanSetting.of("Splash potion", false),
        BooleanSetting.of("Lingering potion", false),
        BooleanSetting.of("XP orb", true),
        BooleanSetting.of("Creeper", false),
        BooleanSetting.of("TNT", false),
        BooleanSetting.of("Explosions", true),
        BooleanSetting.of("Anvil", true),
        BooleanSetting.of("Bell", false),
        BooleanSetting.of("Arrow", false),
        BooleanSetting.of("Ghast", false),
        BooleanSetting.of("Skeleton", false),
        BooleanSetting.of("Portal", true),
        BooleanSetting.of("Ender dragon", false),
        BooleanSetting.of("Wither", false),
        BooleanSetting.of("Phantom", false),
        BooleanSetting.of("Trident", false),
        BooleanSetting.of("Totem", false),
        BooleanSetting.of("Warden", false),
        BooleanSetting.of("Sculk", false),
        BooleanSetting.of("Steps", false),
        BooleanSetting.of("Block break", false),
        BooleanSetting.of("Block place", false),
        BooleanSetting.of("Water & Lava", false),
        BooleanSetting.of("Fire", false),
        BooleanSetting.of("Hit & Swing", false),
        BooleanSetting.of("Doors & Chests", false),
        BooleanSetting.of("Eating & Drinking", false),
        BooleanSetting.of("Thunder & Rain", true),
        BooleanSetting.of("Minecart", false),
        BooleanSetting.of("UI Clicks", false)
    );
    private static final List<String[]> LIST = List.of(
        new String[]{"Splash potion", "splash_potion"},
        new String[]{"Lingering potion", "lingering_potion"},
        new String[]{"XP orb", "experience_orb", "player.levelup"},
        new String[]{"Creeper", "creeper"},
        new String[]{"TNT", "tnt"},
        new String[]{"Explosions", "explode", "explosion"},
        new String[]{"Anvil", "anvil"},
        new String[]{"Bell", "block.bell"},
        new String[]{"Arrow", "arrow"},
        new String[]{"Ghast", "ghast"},
        new String[]{"Skeleton", "skeleton"},
        new String[]{"Portal", "portal"},
        new String[]{"Ender dragon", "ender_dragon"},
        new String[]{"Wither", "entity.wither."},
        new String[]{"Phantom", "phantom"},
        new String[]{"Trident", "trident"},
        new String[]{"Totem", "totem"},
        new String[]{"Warden", "warden"},
        new String[]{"Sculk", "sculk"},
        new String[]{"Steps", ".step"},
        new String[]{"Block break", ".break"},
        new String[]{"Block place", ".place"},
        new String[]{"Water & Lava", "block.water", "block.lava", ".swim", ".splash", "bucket."},
        new String[]{"Fire", "block.fire", "extinguish_fire", "campfire", "firecharge", "flintandsteel"},
        new String[]{"Hit & Swing", "player.attack", ".hurt"},
        new String[]{"Doors & Chests", "door.", "trapdoor.", "chest.", "barrel.", "shulker_box."},
        new String[]{"Eating & Drinking", "generic.eat", "generic.drink", "burp"},
        new String[]{"Thunder & Rain", "weather.rain", "lightning_bolt"},
        new String[]{"Minecart", "minecart"},
        new String[]{"UI Clicks", "ui.button.click"}
    );
    private static final int INT_VALUE = 10;
    private int intValue;
    private String text = "";

    public static SoundBlocker get() {
        return Client.get() != null && Client.get().moduleManager() != null ? Modules.get(SoundBlocker.class) : null;
    }

    private boolean priv_pmx(SoundCategory var1, String var2) {
        return this.priv_wmx(var1) || this.priv_lmx(var2);
    }

    public static boolean shouldMute(SoundInstance var0) {
        SoundBlocker soundblocker = get();
        return soundblocker != null
            && soundblocker.isEnabled()
            && soundblocker.groupAction.is("Mute")
            && soundblocker.priv_pmx(var0.getCategory(), var0.getId().getPath());
    }

    private boolean priv_wmx(SoundCategory var1) {
        if (var1 == null) {
            return false;
        } else {
            return switch (var1) {
                case MUSIC -> this.categories.getValue("Music");
                case RECORDS -> this.categories.getValue("Records");
                case WEATHER -> this.categories.getValue("Weather");
                case BLOCKS -> this.categories.getValue("Blocks");
                case HOSTILE -> this.categories.getValue("Hostile");
                case NEUTRAL -> this.categories.getValue("Neutral");
                case PLAYERS -> this.categories.getValue("Players");
                case AMBIENT -> this.categories.getValue("Ambient");
                case VOICE -> this.categories.getValue("Voice");
                case UI -> this.categories.getValue("UI");
                default -> false;
            };
        }
    }

    private static void priv_fmx() {
        ((SoundManagerAccessor)mc.getSoundManager()).getSoundSystem().refreshSoundVolumes(SoundCategory.MASTER);
    }

    private boolean priv_lmx(String var1) {
        if (var1 != null && !var1.isEmpty()) {
            for (String[] astring : LIST) {
                if (this.soundGroups.getValue(astring[0])) {
                    for (int i = 1; i < astring.length; i++) {
                        if (var1.contains(astring[i])) {
                            return true;
                        }
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (--this.intValue <= 0) {
            this.intValue = 10;
            String s = this.groupAction.getValue() + this.dampenVolume.getValue() + this.categories.getNames() + "/" + this.soundGroups.getNames();
            if (!s.equals(this.text)) {
                this.text = s;
                priv_fmx();
            }
        }
    }

    public static float scaleVolume(SoundInstance var0, float var1) {
        SoundBlocker soundblocker = get();
        if (!(var1 <= 0.0F) && soundblocker != null && soundblocker.isEnabled() && soundblocker.priv_pmx(var0.getCategory(), var0.getId().getPath())
            )
         {
            return soundblocker.groupAction.is("Mute") ? 0.0F : var1 * soundblocker.dampenVolume.getValue();
        } else {
            return var1;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        priv_fmx();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.intValue = 0;
        this.text = "";
    }
}
