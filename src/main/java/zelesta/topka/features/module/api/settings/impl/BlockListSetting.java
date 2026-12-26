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
import net.minecraft.block.Block;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class BlockListSetting extends Setting<List<String>> implements RegistryListSetting {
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

    public BlockListSetting(Module var1, String var2) {
        super(var1, var2, new ArrayList<>());
    }

    @Override
    public void remove(String var1) {
        this.getValue().remove(var1);
    }

    @Override
    public List<String> search(String var1) {
        if (list == null) {
            priv_fcg();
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
        return MAP.computeIfAbsent(var1, BlockListSetting::priv_pcg);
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
                return identifier != null && Registries.BLOCK.containsId(identifier) ? s : null;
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
        return MAP_2.computeIfAbsent(var1, BlockListSetting::priv_wcg);
    }

    @Override
    public Animation getPickerAnim() {
        return this.pickerAnim;
    }

    public BlockListSetting setVisible(Supplier<Boolean> var1) {
        return (BlockListSetting)super.setVisible(var1);
    }

    public static List<String> allIds() {
        if (list == null) {
            priv_fcg();
        }

        return list;
    }

    private static String priv_pcg(String var0) {
        Identifier identifier = Identifier.tryParse(var0);
        if (identifier != null) {
            Optional optional = Registries.BLOCK.getOptionalValue(identifier);
            if (optional.isPresent()) {
                return ((Block)optional.get()).getName().getString();
            }
        }

        return shortName(var0);
    }

    private static int priv_wcg(String var0) {
        Identifier identifier = Identifier.tryParse(var0);
        if (identifier != null) {
            Optional optional = Registries.BLOCK.getOptionalValue(identifier);
            if (optional.isPresent()) {
                int i = ((Block)optional.get()).getDefaultMapColor().color;
                if (i != 0) {
                    return 0xFF000000 | i & 16777215;
                }
            }
        }

        return -11184811;
    }

    private static void priv_fcg() {
        ArrayList<String> arraylist = new ArrayList<>();

        try {
            for (Identifier identifier : Registries.BLOCK.getIds()) {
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
                s1 = priv_pcg(s);
            } catch (Exception var8) {
                s1 = shortName(s);
            }

            int i;
            try {
                i = priv_wcg(s);
            } catch (Exception var7) {
                i = -11184811;
            }

            MAP.put(s, s1);
            MAP_2.put(s, i);
            String s2 = shortName(s);
            astring[j] = (s2 + " " + s1 + " " + s).toLowerCase();
        }

        texts = astring;
        list = arraylist;
    }

    public Set<Block> resolveBlocks() {
        HashSet hashset = new HashSet();

        for (String s : this.getValue()) {
            Identifier identifier = Identifier.tryParse(s);
            if (identifier != null) {
                Registries.BLOCK.getOptionalValue(identifier).ifPresent(hashset::add);
            }
        }

        return hashset;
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
