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
    private static List<String> list;
    private static String[] texts;
    private static final Map<String, String> MAP = new HashMap<>();
    private static final Map<String, Integer> MAP_2 = new HashMap<>();

    @Override
    public boolean addId(String var1) {
        String s = normalize(var1);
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
    public boolean containsId(String var1) {
        String s = normalize(var1);
        return s != null && this.getValue().contains(s);
    }

    public ItemListSetting(Module var1, String var2) {
        super(var1, var2, new ArrayList<>());
    }

    @Override
    public void remove(String var1) {
        this.getValue().remove(var1);
    }

    @Override
    public List<String> search(String var1) {
        if (list == null) {
            priv_cch();
        }

        String s = var1 == null ? "" : var1.trim().toLowerCase();
        if (s.isEmpty()) {
            return list;
        } else {
            ArrayList arraylist = new ArrayList();

            for (int i = 0; i < list.size(); i++) {
                if (texts[i].contains(s)) {
                    arraylist.add(list.get(i));
                }
            }

            return arraylist;
        }
    }

    @Override
    public String displayName(String var1) {
        return MAP.computeIfAbsent(var1, ItemListSetting::priv_jch);
    }

    public static String normalize(String var0) {
        if (var0 == null) {
            return null;
        } else {
            String s = var0.trim().toLowerCase();
            if (s.isEmpty()) {
                return null;
            } else {
                if (!s.contains(":")) {
                    s = "minecraft:" + s;
                }

                Identifier identifier = Identifier.tryParse(s);
                return identifier != null && Registries.ITEM.containsId(identifier) ? s : null;
            }
        }
    }

    public static String shortName(String var0) {
        int i = var0.indexOf(58);
        return i >= 0 ? var0.substring(i + 1) : var0;
    }

    @Override
    public void setInput(String var1) {
        this.input = var1 == null ? "" : var1;
    }

    public Set<Item> resolveItems() {
        HashSet hashset = new HashSet();

        for (String s : this.getValue()) {
            Identifier identifier = Identifier.tryParse(s);
            if (identifier != null) {
                Registries.ITEM.getOptionalValue(identifier).ifPresent(hashset::add);
            }
        }

        return hashset;
    }

    @Override
    public void setPickerOpen(boolean var1) {
        this.pickerOpen = var1;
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
    public int swatchColor(String var1) {
        return MAP_2.computeIfAbsent(var1, ItemListSetting::priv_hch);
    }

    @Override
    public Animation getPickerAnim() {
        return this.pickerAnim;
    }

    public ItemListSetting setVisible(Supplier<Boolean> var1) {
        return (ItemListSetting)super.setVisible(var1);
    }

    public static List<String> allIds() {
        if (list == null) {
            priv_cch();
        }

        return list;
    }

    private static int priv_hch(String var0) {
        Identifier identifier = Identifier.tryParse(var0);
        if (identifier != null) {
            Optional optional = Registries.ITEM.getOptionalValue(identifier);
            if (optional.isPresent() && optional.get() instanceof BlockItem blockitem) {
                int i = blockitem.getBlock().getDefaultMapColor().color;
                if (i != 0) {
                    return 0xFF000000 | i & 16777215;
                }
            }
        }

        return -7631989;
    }

    private static String priv_jch(String var0) {
        Identifier identifier = Identifier.tryParse(var0);
        if (identifier != null) {
            Optional optional = Registries.ITEM.getOptionalValue(identifier);
            if (optional.isPresent()) {
                return new ItemStack((ItemConvertible)optional.get()).getName().getString();
            }
        }

        return shortName(var0);
    }

    private static void priv_cch() {
        ArrayList<String> arraylist = new ArrayList<>();

        try {
            for (Identifier identifier : Registries.ITEM.getIds()) {
                arraylist.add(identifier.toString());
            }
        } catch (Exception var9) {
        }

        arraylist.sort(String::compareTo);
        String[] astring = new String[arraylist.size()];

        for (int j = 0; j < arraylist.size(); j++) {
            String s = arraylist.get(j);

            String s1;
            try {
                s1 = priv_jch(s);
            } catch (Exception var8) {
                s1 = shortName(s);
            }

            int i;
            try {
                i = priv_hch(s);
            } catch (Exception var7) {
                i = -7631989;
            }

            MAP.put(s, s1);
            MAP_2.put(s, i);
            String s2 = shortName(s);
            astring[j] = (s2 + " " + s1 + " " + s).toLowerCase();
        }

        texts = astring;
        list = arraylist;
    }

    @Override
    public boolean toggle(String var1) {
        String s = normalize(var1);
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
