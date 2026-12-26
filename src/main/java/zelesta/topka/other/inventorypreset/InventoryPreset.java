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

    public InventoryPreset.Entry slot(int sourceSlot) {
        return sourceSlot >= 0 && sourceSlot < this.slots.size() ? this.slots.get(sourceSlot) : InventoryPreset.Entry.EMPTY;
    }

    public InventoryPreset(String name, long createdAt, List<InventoryPreset.Entry> list) {
        this.name = name;
        this.createdAt = createdAt;
        ArrayList list2 = new ArrayList(41);

        for (int i = 0; i < 41; i++) {
            InventoryPreset.Entry entry = i < list.size() ? list.get(i) : InventoryPreset.Entry.EMPTY;
            list2.add(entry == null ? InventoryPreset.Entry.EMPTY : entry);
        }

        this.slots = Collections.unmodifiableList(list2);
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

        public boolean matches(ItemStack stack) {
            if (!this.isEmpty()) {
                return stack != null && !stack.isEmpty() && stack.getCount() >= this.count ? this.sameItem(stack) : false;
            } else {
                return stack == null || stack.isEmpty();
            }
        }

        public String matchKey() {
            String potionSignature = this.potionSignature;
            String itemId = this.itemId;
            return itemId + "\u0000" + potionSignature;
        }

        public ItemStack toStack() {
            if (this.isEmpty()) {
                return ItemStack.EMPTY;
            } else {
                Identifier id = Identifier.tryParse(this.itemId);
                if (id == null) {
                    return ItemStack.EMPTY;
                } else {
                    ItemStack stack = Registries.ITEM
                        .getOptionalValue(id)
                        .map(item -> new ItemStack(item, this.count))
                        .orElse(ItemStack.EMPTY);
                    if (stack.isEmpty()) {
                        return stack;
                    } else {
                        PotionContentsComponent potionContentsComponent = decodePotion(this.potionData);
                        if (potionContentsComponent != null) {
                            stack.set(DataComponentTypes.POTION_CONTENTS, potionContentsComponent);
                        }

                        if (!this.displayName.isBlank() && !this.displayName.equals(stack.getName().getString())) {
                            stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(this.displayName));
                        }

                        return stack;
                    }
                }
            }
        }

        public static boolean canHavePotionContents(String item) {
            return item.equals("minecraft:potion")
                || item.equals("minecraft:splash_potion")
                || item.equals("minecraft:lingering_potion")
                || item.equals("minecraft:tipped_arrow");
        }

        public boolean sameItem(ItemStack stack) {
            if (!this.isEmpty() && stack != null && !stack.isEmpty()) {
                if (!Registries.ITEM.getId(stack.getItem()).toString().equals(this.itemId)) {
                    return false;
                } else if (this.potionSignature.isBlank()) {
                    return true;
                } else if (this.potionSignature.startsWith("legacy-name:")) {
                    return this.potionSignature.substring("legacy-name:".length()).equals(stack.getName().getString());
                } else if (this.potionSignature.startsWith("bundle:")) {
                    String potionSignature = this.potionSignature;
                    String s = String.valueOf(stack.getComponents());
                    return potionSignature.equals("bundle:" + s);
                } else {
                    Object object = stack.get(DataComponentTypes.POTION_CONTENTS);
                    if (object == null) {
                        return false;
                    } else {
                        if (!this.potionSignature.equals(object.toString())) {
                            String potionSignature = this.potionSignature;
                            String s1 = String.valueOf(object);
                            if (!potionSignature.equals("potion:" + s1)) {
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

        public static InventoryPreset.Entry fromStack(ItemStack stack) {
            if (stack != null && !stack.isEmpty()) {
                Identifier id = Registries.ITEM.getId(stack.getItem());
                PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
                String potionSignature;
                if (potionContentsComponent != null) {
                    String s1 = String.valueOf(potionContentsComponent);
                    potionSignature = "potion:" + s1;
                } else if (id.getPath().endsWith("bundle")) {
                    String s2 = String.valueOf(stack.getComponents());
                    potionSignature = "bundle:" + s2;
                } else {
                    potionSignature = "";
                }

                return new InventoryPreset.Entry(
                    id.toString(), stack.getCount(), stack.getName().getString(), potionSignature, encodePotion(potionContentsComponent)
                );
            } else {
                return EMPTY;
            }
        }

        private static String encodePotion(PotionContentsComponent potionContentsComponent) {
            return potionContentsComponent == null ? "" : PotionContentsComponent.CODEC.encodeStart(JsonOps.INSTANCE, potionContentsComponent).result().<String>map(JsonElement::toString).orElse("");
        }

        private static PotionContentsComponent decodePotion(String potionData) {
            if (potionData != null && !potionData.isBlank()) {
                try {
                    return (PotionContentsComponent)PotionContentsComponent.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(potionData)).result().orElse(null);
                } catch (Exception exception) {
                    return null;
                }
            } else {
                return null;
            }
        }
    }
}
