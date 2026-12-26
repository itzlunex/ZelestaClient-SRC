package zelesta.topka.other.inventorypreset;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

@Environment(EnvType.CLIENT)
public final class InventoryPreset {
    public static final int INVENTORY_SLOTS = 36;
    public static final int ARMOR_SLOTS = 4;
    public static final int OFFHAND_SLOT = 40;
    public static final int SLOT_COUNT = 41;
    private final String name;
    private final long createdAt;
    private final List<InventoryPreset.Entry> slots;

    public InventoryPreset.Entry slot(int var1) {
        return var1 >= 0 && var1 < this.slots.size() ? this.slots.get(var1) : InventoryPreset.Entry.EMPTY;
    }

    public InventoryPreset(String var1, long var2, List<InventoryPreset.Entry> var4) {
        this.name = var1;
        this.createdAt = var2;
        ArrayList arraylist = new ArrayList(41);

        for (int i = 0; i < 41; i++) {
            InventoryPreset.Entry inventorypreset$entry = i < var4.size() ? var4.get(i) : InventoryPreset.Entry.EMPTY;
            arraylist.add(inventorypreset$entry == null ? InventoryPreset.Entry.EMPTY : inventorypreset$entry);
        }

        this.slots = Collections.unmodifiableList(arraylist);
    }

    public String name() {
        return this.name;
    }

    public List<InventoryPreset.Entry> slots() {
        return this.slots;
    }

    public long createdAt() {
        return this.createdAt;
    }

    @Environment(EnvType.CLIENT)
    public static record Entry(String itemId, int count, String displayName, String potionSignature, String potionData) {
        public static final InventoryPreset.Entry EMPTY = new InventoryPreset.Entry("", 0, "", "", "");
        public static final String LEGACY_NAME_PREFIX = "legacy-name:";

        public Entry(String itemId, int count, String displayName, String potionSignature, String potionData) {
            itemId = itemId == null ? "" : itemId;
            count = Math.max(0, count);
            displayName = displayName == null ? "" : displayName;
            potionSignature = potionSignature == null ? "" : potionSignature;
            potionData = potionData == null ? "" : potionData;
            this.itemId = itemId;
            this.count = count;
            this.displayName = displayName;
            this.potionSignature = potionSignature;
            this.potionData = potionData;
        }

        public boolean isEmpty() {
            return this.itemId.isBlank() || this.count <= 0;
        }

        public boolean matches(ItemStack var1) {
            if (!this.isEmpty()) {
                return var1 != null && !var1.isEmpty() && var1.getCount() >= this.count ? this.sameItem(var1) : false;
            } else {
                return var1 == null || var1.isEmpty();
            }
        }

        public String matchKey() {
            String s1 = this.potionSignature;
            String s = this.itemId;
            return s + "\u0000" + s1;
        }

        public ItemStack toStack() {
            if (this.isEmpty()) {
                return ItemStack.EMPTY;
            } else {
                Identifier identifier = Identifier.tryParse(this.itemId);
                if (identifier == null) {
                    return ItemStack.EMPTY;
                } else {
                    ItemStack itemstack = Registries.ITEM
                        .getOptionalValue(identifier)
                        .map(var1x -> new ItemStack(var1x, this.count))
                        .orElse(ItemStack.EMPTY);
                    if (itemstack.isEmpty()) {
                        return itemstack;
                    } else {
                        PotionContentsComponent potioncontentscomponent = priv_lob(this.potionData);
                        if (potioncontentscomponent != null) {
                            itemstack.set(DataComponentTypes.POTION_CONTENTS, potioncontentscomponent);
                        }

                        if (!this.displayName.isBlank() && !this.displayName.equals(itemstack.getName().getString())) {
                            itemstack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(this.displayName));
                        }

                        return itemstack;
                    }
                }
            }
        }

        public static boolean canHavePotionContents(String var0) {
            return var0.equals("minecraft:potion")
                || var0.equals("minecraft:splash_potion")
                || var0.equals("minecraft:lingering_potion")
                || var0.equals("minecraft:tipped_arrow");
        }

        public boolean sameItem(ItemStack var1) {
            if (!this.isEmpty() && var1 != null && !var1.isEmpty()) {
                if (!Registries.ITEM.getId(var1.getItem()).toString().equals(this.itemId)) {
                    return false;
                } else if (this.potionSignature.isBlank()) {
                    return true;
                } else if (this.potionSignature.startsWith("legacy-name:")) {
                    return this.potionSignature.substring("legacy-name:".length()).equals(var1.getName().getString());
                } else if (this.potionSignature.startsWith("bundle:")) {
                    String s2 = this.potionSignature;
                    String s = String.valueOf(var1.getComponents());
                    return s2.equals("bundle:" + s);
                } else {
                    Object object = var1.get(DataComponentTypes.POTION_CONTENTS);
                    if (object == null) {
                        return false;
                    } else {
                        if (!this.potionSignature.equals(object.toString())) {
                            String s3 = this.potionSignature;
                            String s1 = String.valueOf(object);
                            if (!s3.equals("potion:" + s1)) {
                                return false;
                            }
                        }

                        return true;
                    }
                }
            } else {
                return false;
            }
        }

        public static InventoryPreset.Entry fromStack(ItemStack var0) {
            if (var0 != null && !var0.isEmpty()) {
                Identifier identifier = Registries.ITEM.getId(var0.getItem());
                PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)var0.get(DataComponentTypes.POTION_CONTENTS);
                String s;
                if (potioncontentscomponent != null) {
                    String s1 = String.valueOf(potioncontentscomponent);
                    s = "potion:" + s1;
                } else if (identifier.getPath().endsWith("bundle")) {
                    String s2 = String.valueOf(var0.getComponents());
                    s = "bundle:" + s2;
                } else {
                    s = "";
                }

                return new InventoryPreset.Entry(
                    identifier.toString(), var0.getCount(), var0.getName().getString(), s, priv_wob(potioncontentscomponent)
                );
            } else {
                return EMPTY;
            }
        }

        private static String priv_wob(PotionContentsComponent var0) {
            return var0 == null ? "" : PotionContentsComponent.CODEC.encodeStart(JsonOps.INSTANCE, var0).result().<String>map(JsonElement::toString).orElse("");
        }

        private static PotionContentsComponent priv_lob(String var0) {
            if (var0 != null && !var0.isBlank()) {
                try {
                    return (PotionContentsComponent)PotionContentsComponent.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(var0)).result().orElse(null);
                } catch (Exception var2) {
                    return null;
                }
            } else {
                return null;
            }
        }
    }
}
