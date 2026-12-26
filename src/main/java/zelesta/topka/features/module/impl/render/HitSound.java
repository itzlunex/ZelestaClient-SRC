package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.HeaderSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.utils.other.HitSoundPlayer;

@ModuleInfo(
    name = "Hit Sound",
    category = Category.RENDER,
    desc = "Custom hit sound"
)
@Environment(EnvType.CLIENT)
public class HitSound extends Module {
    private final ModeSetting sound = new ModeSetting(
        this,
        "Sound",
        "Orb",
        "Levelup",
        "Pop",
        "Meow",
        "Glass",
        "Bell",
        "Bubble",
        "Drum",
        "Chime",
        "Slime",
        "Pickup",
        "UwU",
        "Bonk",
        "Bonk 2",
        "Signal",
        "Screenshot",
        "Screenshot 2",
        "Oplata",
        "Aura"
    );
    private final BooleanSetting onlyCrits = new BooleanSetting(this, "Only crits", false);
    private final BooleanSetting critSound = new BooleanSetting(this, "Crit sound", false);
    public final BooleanSetting suppressVanilla = new BooleanSetting(this, "Suppress attack sounds", false);
    private final NumberSetting hitWindow = new NumberSetting(this, "Hit window", 0.0F, 0.0F, 1500.0F, 50.0F).setVisible(() -> !this.sound.is("Meow"));
    private long lastTime35;
    private final NumberSetting volume = new NumberSetting(this, "Volume", 80.0F, 1.0F, 100.0F, 1.0F);
    private final NumberSetting pitch = new NumberSetting(this, "Pitch", 1.0F, 0.5F, 2.0F, 0.05F);
    public final HeaderSetting vanillaTitle = new HeaderSetting(this, "Vanilla sounds");
    public final NumberSetting sweepVolume = new NumberSetting(this, "Sweep volume", 1.0F, 0.0F, 2.0F, 0.05F);
    public final NumberSetting critVolume = new NumberSetting(this, "Crit volume", 1.0F, 0.0F, 2.0F, 0.05F);
    public final NumberSetting knockbackVolume = new NumberSetting(this, "Knockback volume", 1.0F, 0.0F, 2.0F, 0.05F);

    public static HitSound get() {
        return Modules.get(HitSound.class);
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null
            && mc.world != null
            && attackEvent.getTarget() instanceof LivingEntity
            && (!this.onlyCrits.getValue() || this.isCriticalHit())
            && (!(this.hitWindow.getValue() > 0.0F) || System.currentTimeMillis() - this.lastTime35 >= this.hitWindow.getValue().longValue())) {
            this.lastTime35 = System.currentTimeMillis();
            if (this.critSound.getValue() && this.isCriticalHit()) {
                mc.world
                    .playSound(
                        mc.player, mc.player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.MASTER, this.volume.getValue() / 100.0F, 1.25F
                    );
            } else if (this.sound.getValue().equals("Meow")) {
                HitSoundPlayer.playSound_wav("meow", this.volume.getValue() / 100.0F, this.pitch.getValue());
            } else {
                String soundName = this.soundName();
                if (soundName != null) {
                    mc.world
                        .playSound(
                            mc.player,
                            mc.player.getBlockPos(),
                            SoundEvent.of(Identifier.of("client", "hits/" + soundName)),
                            SoundCategory.MASTER,
                            this.volume.getValue() / 100.0F,
                            this.pitch.getValue()
                        );
                } else {
                    String sound = this.sound.getValue();

                    SoundEvent soundEvent = switch (sound) {
                        case "Levelup" -> SoundEvents.ENTITY_PLAYER_LEVELUP;
                        case "Pop" -> SoundEvents.ENTITY_CHICKEN_EGG;
                        case "Glass" -> SoundEvents.BLOCK_GLASS_BREAK;
                        case "Bell" -> SoundEvents.BLOCK_BELL_RESONATE;
                        case "Bubble" -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
                        case "Drum" -> (SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM.value();
                        case "Chime" -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
                        case "Slime" -> SoundEvents.BLOCK_SLIME_BLOCK_BREAK;
                        case "Pickup" -> SoundEvents.ENTITY_ITEM_PICKUP;
                        default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
                    };
                    mc.world
                        .playSound(
                            mc.player,
                            mc.player.getBlockPos(),
                            soundEvent,
                            SoundCategory.MASTER,
                            this.volume.getValue() / 100.0F,
                            this.pitch.getValue()
                        );
                }
            }
        }
    }

    private String soundName() {
        String sound = this.sound.getValue();

        return switch (sound) {
            case "UwU" -> "uwu";
            case "Bonk" -> "bonk";
            case "Bonk 2" -> "bonk2";
            case "Signal" -> "signal";
            case "Screenshot" -> "screenshot";
            case "Screenshot 2" -> "screenshot2";
            case "Oplata" -> "oplata";
            case "Aura" -> "aura";
            default -> null;
        };
    }

    private boolean isCriticalHit() {
        return mc.player.fallDistance > 0.0
            && !mc.player.isOnGround()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.hasVehicle();
    }
}
