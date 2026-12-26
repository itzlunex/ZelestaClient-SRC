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
    private static final List<String[]> LIST_3 = List.of(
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
    private static final int INT_VALUE_213 = 10;
    private int intValue129;
    private String text = "";

    public static SoundBlocker get() {
        return Client.get() != null && Client.get().moduleManager() != null ? Modules.get(SoundBlocker.class) : null;
    }

    private boolean isBlocked(SoundCategory category, String path) {
        return this.isCategoryBlocked(category) || this.isPathBlocked(path);
    }

    public static boolean shouldMute(SoundInstance soundInstance) {
        SoundBlocker soundBlocker = get();
        return soundBlocker != null
            && soundBlocker.isEnabled()
            && soundBlocker.groupAction.is("Mute")
            && soundBlocker.isBlocked(soundInstance.getCategory(), soundInstance.getId().getPath());
    }

    private boolean isCategoryBlocked(SoundCategory category) {
        if (category == null) {
            return false;
        } else {
            return switch (category) {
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

    private static void refreshVolumes() {
        ((SoundManagerAccessor)mc.getSoundManager()).getSoundSystem().refreshSoundVolumes(SoundCategory.MASTER);
    }

    private boolean isPathBlocked(String path) {
        if (path != null && !path.isEmpty()) {
            for (String[] astring : LIST_3) {
                if (this.soundGroups.getValue(astring[0])) {
                    for (int i = 1; i < astring.length; i++) {
                        if (path.contains(astring[i])) {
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
    public void onTick(TickEvent tickEvent) {
        if (--this.intValue129 <= 0) {
            this.intValue129 = 10;
            String text = this.groupAction.getValue() + this.dampenVolume.getValue() + this.categories.getNames() + "/" + this.soundGroups.getNames();
            if (!text.equals(this.text)) {
                this.text = text;
                refreshVolumes();
            }
        }
    }

    public static float scaleVolume(SoundInstance soundInstance, float var1) {
        SoundBlocker soundBlocker = get();
        if (!(var1 <= 0.0F) && soundBlocker != null && soundBlocker.isEnabled() && soundBlocker.isBlocked(soundInstance.getCategory(), soundInstance.getId().getPath())
            )
         {
            return soundBlocker.groupAction.is("Mute") ? 0.0F : var1 * soundBlocker.dampenVolume.getValue();
        } else {
            return var1;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        refreshVolumes();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.intValue129 = 0;
        this.text = "";
    }
}
