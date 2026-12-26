package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemConvertible;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class ItemListSetting extends Setting<List<String>> implements RegistryListSetting {
    public String input = "";
    public boolean pickerOpen = false;
    public final Animation pickerAnim = new DecelerateAnimation(220, 1.0);
    private static List<String> list2;
    private static String[] texts;
    private static final Map<String, String> MAP_3 = new HashMap<>();
    private static final Map<String, Integer> MAP_4 = new HashMap<>();

    @Override
    public boolean addId(String id) {
        String s = normalize(id);
        if (s != null && !this.getValue().contains(s)) {
            this.getValue().add(s);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public String getInput() {
        return this.input;
    }

    @Override
    public List<String> getIds() {
        return this.getValue();
    }

    @Override
    public boolean containsId(String id) {
        String s = normalize(id);
        return s != null && this.getValue().contains(s);
    }

    public ItemListSetting(Module parent, String name) {
        super(parent, name, new ArrayList<>());
    }

    @Override
    public void remove(String id) {
        this.getValue().remove(id);
    }

    @Override
    public List<String> search(String text) {
        if (list2 == null) {
            loadEntries();
        }

        String text2 = text == null ? "" : text.trim().toLowerCase();
        if (text2.isEmpty()) {
            return list2;
        } else {
            ArrayList list = new ArrayList();

            for (int i = 0; i < list2.size(); i++) {
                if (texts[i].contains(text2)) {
                    list.add(list2.get(i));
                }
            }

            return list;
        }
    }

    @Override
    public String displayName(String id) {
        return MAP_3.computeIfAbsent(id, ItemListSetting::displayNameOf);
    }

    public static String normalize(String id) {
        if (id == null) {
            return null;
        } else {
            String id2 = id.trim().toLowerCase();
            if (id2.isEmpty()) {
                return null;
            } else {
                if (!id2.contains(":")) {
                    id2 = "minecraft:" + id2;
                }

                Identifier id3 = Identifier.tryParse(id2);
                return id3 != null && Registries.ITEM.containsId(id3) ? id2 : null;
            }
        }
    }

    public static String shortName(String text) {
        int index = text.indexOf(58);
        return index >= 0 ? text.substring(index + 1) : text;
    }

    @Override
    public void setInput(String input) {
        this.input = input == null ? "" : input;
    }

    public Set<Item> resolveItems() {
        HashSet set = new HashSet();

        for (String s : this.getValue()) {
            Identifier id = Identifier.tryParse(s);
            if (id != null) {
                Registries.ITEM.getOptionalValue(id).ifPresent(set::add);
            }
        }

        return set;
    }

    @Override
    public void setPickerOpen(boolean pickerOpen) {
        this.pickerOpen = pickerOpen;
    }

    @Override
    public boolean addCurrentInput() {
        if (this.addId(this.input)) {
            this.input = "";
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean isPickerOpen() {
        return this.pickerOpen;
    }

    @Override
    public int swatchColor(String text) {
        return MAP_4.computeIfAbsent(text, ItemListSetting::colorOf);
    }

    @Override
    public Animation getPickerAnim() {
        return this.pickerAnim;
    }

    public ItemListSetting setVisible(Supplier<Boolean> visible) {
        return (ItemListSetting)super.setVisible(visible);
    }

    public static List<String> allIds() {
        if (list2 == null) {
            loadEntries();
        }

        return list2;
    }

    private static int colorOf(String text) {
        Identifier id = Identifier.tryParse(text);
        if (id != null) {
            Optional optionalValue = Registries.ITEM.getOptionalValue(id);
            if (optionalValue.isPresent() && optionalValue.get() instanceof BlockItem blockItem) {
                int color = blockItem.getBlock().getDefaultMapColor().color;
                if (color != 0) {
                    return 0xFF000000 | color & 16777215;
                }
            }
        }

        return -7631989;
    }

    private static String displayNameOf(String text) {
        Identifier id = Identifier.tryParse(text);
        if (id != null) {
            Optional optionalValue = Registries.ITEM.getOptionalValue(id);
            if (optionalValue.isPresent()) {
                return new ItemStack((ItemConvertible)optionalValue.get()).getName().getString();
            }
        }

        return shortName(text);
    }

    private static void loadEntries() {
        ArrayList<String> list = new ArrayList<>();

        try {
            for (Identifier id : Registries.ITEM.getIds()) {
                list.add(id.toString());
            }
        } catch (Exception exception) {
        }

        list.sort(String::compareTo);
        String[] texts2 = new String[list.size()];

        for (int j = 0; j < list.size(); j++) {
            String s = list.get(j);

            String s1;
            try {
                s1 = displayNameOf(s);
            } catch (Exception exception) {
                s1 = shortName(s);
            }

            int i;
            try {
                i = colorOf(s);
            } catch (Exception exception) {
                i = -7631989;
            }

            MAP_3.put(s, s1);
            MAP_4.put(s, i);
            String s2 = shortName(s);
            texts2[j] = (s2 + " " + s1 + " " + s).toLowerCase();
        }

        texts = texts2;
        list2 = list;
    }

    @Override
    public boolean toggle(String id) {
        String s = normalize(id);
        if (s == null) {
            return false;
        } else if (this.getValue().contains(s)) {
            this.getValue().remove(s);
            return false;
        } else {
            this.getValue().add(s);
            return true;
        }
    }
}
