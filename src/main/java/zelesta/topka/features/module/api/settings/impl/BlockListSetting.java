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

    public BlockListSetting(Module parent, String name) {
        super(parent, name, new ArrayList<>());
    }

    @Override
    public void remove(String id) {
        this.getValue().remove(id);
    }

    @Override
    public List<String> search(String text) {
        if (list == null) {
            loadEntries();
        }

        String text2 = text == null ? "" : text.trim().toLowerCase();
        if (text2.isEmpty()) {
            return list;
        } else {
            ArrayList list2 = new ArrayList();

            for (int i = 0; i < list.size(); i++) {
                if (texts[i].contains(text2)) {
                    list2.add(list.get(i));
                }
            }

            return list2;
        }
    }

    @Override
    public String displayName(String id) {
        return MAP.computeIfAbsent(id, BlockListSetting::displayNameOf);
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
                return id3 != null && Registries.BLOCK.containsId(id3) ? id2 : null;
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
    public int swatchColor(String id) {
        return MAP_2.computeIfAbsent(id, BlockListSetting::colorOf);
    }

    @Override
    public Animation getPickerAnim() {
        return this.pickerAnim;
    }

    public BlockListSetting setVisible(Supplier<Boolean> visible) {
        return (BlockListSetting)super.setVisible(visible);
    }

    public static List<String> allIds() {
        if (list == null) {
            loadEntries();
        }

        return list;
    }

    private static String displayNameOf(String text) {
        Identifier id = Identifier.tryParse(text);
        if (id != null) {
            Optional optionalValue = Registries.BLOCK.getOptionalValue(id);
            if (optionalValue.isPresent()) {
                return ((Block)optionalValue.get()).getName().getString();
            }
        }

        return shortName(text);
    }

    private static int colorOf(String text) {
        Identifier id = Identifier.tryParse(text);
        if (id != null) {
            Optional optionalValue = Registries.BLOCK.getOptionalValue(id);
            if (optionalValue.isPresent()) {
                int color = ((Block)optionalValue.get()).getDefaultMapColor().color;
                if (color != 0) {
                    return 0xFF000000 | color & 16777215;
                }
            }
        }

        return -11184811;
    }

    private static void loadEntries() {
        ArrayList<String> list2 = new ArrayList<>();

        try {
            for (Identifier id : Registries.BLOCK.getIds()) {
                list2.add(id.toString());
            }
        } catch (Exception exception) {
        }

        list2.sort(String::compareTo);
        String[] texts2 = new String[list2.size()];

        for (int j = 0; j < list2.size(); j++) {
            String s = list2.get(j);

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
                i = -11184811;
            }

            MAP.put(s, s1);
            MAP_2.put(s, i);
            String s2 = shortName(s);
            texts2[j] = (s2 + " " + s1 + " " + s).toLowerCase();
        }

        texts = texts2;
        list = list2;
    }

    public Set<Block> resolveBlocks() {
        HashSet set = new HashSet();

        for (String s : this.getValue()) {
            Identifier id = Identifier.tryParse(s);
            if (id != null) {
                Registries.BLOCK.getOptionalValue(id).ifPresent(set::add);
            }
        }

        return set;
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
