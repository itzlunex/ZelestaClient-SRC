package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;

@ModuleInfo(
    name = "AntiTrap",
    desc = "Hides trap entities",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiTrap extends Module {
    public final BooleanSetting armorStands = new BooleanSetting(this, "Armor stands", true);
    public final BooleanSetting paintings = new BooleanSetting(this, "Paintings", true);
    public final BooleanSetting itemFrames = new BooleanSetting(this, "Item frames", true);
    public final BooleanSetting minecarts = new BooleanSetting(this, "Minecarts", true);
    public final BooleanSetting fallingBlocks = new BooleanSetting(this, "Falling blocks", true);
    public final BooleanSetting villagers = new BooleanSetting(this, "Villagers", false);
    public final BooleanSetting horses = new BooleanSetting(this, "Horses", false);
    public final BooleanSetting boats = new BooleanSetting(this, "Boats", false);
    public final BooleanSetting crystals = new BooleanSetting(this, "End crystals", false);

    public static AntiTrap get() {
        return Modules.get(AntiTrap.class);
    }

    public static boolean shouldIgnore(EntityType<?> type) {
        if (type == null) {
            return false;
        } else {
            AntiTrap antiTrap = get();
            return antiTrap != null && antiTrap.isEnabled() ? antiTrap.isIgnoredType(type) : false;
        }
    }

    public static boolean shouldIgnore(Entity target) {
        if (target == null) {
            return false;
        } else {
            AntiTrap antiTrap = get();
            return antiTrap != null && antiTrap.isEnabled() ? antiTrap.isIgnoredEntity(target) : false;
        }
    }

    public boolean isIgnoredType(EntityType<?> type) {
        if (type == EntityType.ARMOR_STAND) {
            return this.armorStands.getValue();
        } else if (type == EntityType.ITEM_FRAME || type == EntityType.GLOW_ITEM_FRAME) {
            return this.itemFrames.getValue();
        } else if (type == EntityType.PAINTING) {
            return this.paintings.getValue();
        } else if (type == EntityType.FALLING_BLOCK) {
            return this.fallingBlocks.getValue();
        } else if (type == EntityType.VILLAGER) {
            return this.villagers.getValue();
        } else if (type == EntityType.END_CRYSTAL) {
            return this.crystals.getValue();
        } else {
            Class oclass = type.getBaseClass();
            if (oclass != null) {
                if (this.boats.getValue() && AbstractBoatEntity.class.isAssignableFrom(oclass)) {
                    return true;
                }

                if (this.minecarts.getValue() && AbstractMinecartEntity.class.isAssignableFrom(oclass)) {
                    return true;
                }

                if (this.horses.getValue() && AbstractHorseEntity.class.isAssignableFrom(oclass)) {
                    return true;
                }
            }

            return false;
        }
    }

    public boolean isIgnoredEntity(Entity target) {
        return target == null ? false : this.isIgnoredType(target.getType());
    }
}
