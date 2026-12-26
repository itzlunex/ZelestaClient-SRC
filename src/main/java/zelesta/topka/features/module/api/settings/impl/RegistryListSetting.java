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
    boolean addId(String id);

    String getInput();

    List<String> getIds();

    default ItemStack stackFor(String id) {
        Identifier id2 = Identifier.tryParse(id);
        return id2 == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)Registries.ITEM.get(id2));
    }

    default boolean containsId(String id) {
        return this.getIds().contains(id);
    }

    void remove(String id);

    List<String> search(String text);

    String displayName(String id);

    void setInput(String input);

    void setPickerOpen(boolean pickerOpen);

    boolean addCurrentInput();

    boolean isPickerOpen();

    int swatchColor(String text);

    Animation getPickerAnim();

    default boolean toggle(String id) {
        if (this.containsId(id)) {
            this.remove(id);
            return false;
        } else {
            this.addId(id);
            return true;
        }
    }
}
