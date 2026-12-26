package zelesta.topka.features.module.api.settings.impl;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemConvertible;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import zelesta.topka.other.utils.animation.Animation;

@Environment(EnvType.CLIENT)
public interface RegistryListSetting {
    boolean addId(String var1);

    String getInput();

    List<String> getIds();

    default ItemStack stackFor(String var1) {
        Identifier identifier = Identifier.tryParse(var1);
        return identifier == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)Registries.ITEM.get(identifier));
    }

    default boolean containsId(String var1) {
        return this.getIds().contains(var1);
    }

    void remove(String var1);

    List<String> search(String var1);

    String displayName(String var1);

    void setInput(String var1);

    void setPickerOpen(boolean var1);

    boolean addCurrentInput();

    boolean isPickerOpen();

    int swatchColor(String var1);

    Animation getPickerAnim();

    default boolean toggle(String var1) {
        if (this.containsId(var1)) {
            this.remove(var1);
            return false;
        } else {
            this.addId(var1);
            return true;
        }
    }
}
