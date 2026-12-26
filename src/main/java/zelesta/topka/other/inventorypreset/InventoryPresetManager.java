package zelesta.topka.other.inventorypreset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.registry.Registries;
import zelesta.engine.Client;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public final class InventoryPresetManager {
    private static final Path PATH = ConfigPaths.ROOT.resolve("inventory-presets");
    private static final Path PATH_2 = PATH.resolve("current.txt");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Pattern PATTERN = Pattern.compile("^\\s*[\\[({<【〖].*?[\\])}>】〗]\\s*");
    private static final Pattern PATTERN_2 = Pattern.compile("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$");
    private final MinecraftClient minecraftClient = MinecraftClient.getInstance();
    private final Map<String, InventoryPreset> map = new LinkedHashMap<>();
    private final ArrayDeque<InventoryPresetManager.Data_qr> arrayDeque = new ArrayDeque<>();
    private final Random random = new Random();
    private String activeName;
    private boolean arranging;
    private int syncId = -1;
    private int slot2 = -1;
    private int intValue3;
    private int intValue4;
    private long longValue;

    public void init() {
        this.loadPresets();
        Client.eventHandler().subscribe(this);
    }

    public void delete(InventoryPreset preset) {
        if (preset != null) {
            this.map.remove(normalizeName(preset.name()));
            if (this.activeName != null && this.activeName.equalsIgnoreCase(preset.name())) {
                this.deactivate();
            }

            try {
                Files.deleteIfExists(this.presetPath(preset.name()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    public void deactivate() {
        this.cancelArrange(false);
        this.activeName = null;
        this.intValue3 = 0;
        this.saveActiveName();
    }

    public void activate(InventoryPreset preset) {
        if (preset != null) {
            this.cancelArrange(false);
            this.activeName = preset.name();
            this.intValue3 = 0;
            this.saveActiveName();
        }
    }

    public String activeName() {
        return this.activeName;
    }

    public List<InventoryPreset> presets() {
        return this.map.values().stream().sorted(Comparator.comparingLong(InventoryPreset::createdAt).reversed()).toList();
    }

    public static String cleanSearchName(String text) {
        if (text == null) {
            return "";
        } else {
            String s = Formatting.strip(text);
            if (s == null) {
                return "";
            } else {
                s = PATTERN.matcher(s).replaceFirst("");
                s = s.replaceAll("\\s+", " ").trim();
                String[] astring = s.split(" ");
                if (astring.length >= 3 && astring[0].equalsIgnoreCase(astring[astring.length - 1])) {
                    s = String.join(" ", Arrays.copyOfRange(astring, 1, astring.length - 1));
                }

                s = PATTERN_2.matcher(s.trim()).replaceAll("").trim();
                return s.replaceAll("\\s+", " ");
            }
        }
    }

    public boolean isComplete() {
        InventoryPreset activePreset = this.activePreset().orElse(null);
        if (activePreset != null && this.minecraftClient.player != null) {
            for (int sourceSlot = 0; sourceSlot < 41; sourceSlot++) {
                InventoryPreset.Entry entry = activePreset.slot(sourceSlot);
                if (!entry.isEmpty() && !entry.matches(this.currentStack(sourceSlot))) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static int logicalToScreenSlot(int sourceSlot) {
        if (sourceSlot >= 0 && sourceSlot < 9) {
            return 36 + sourceSlot;
        } else if (sourceSlot >= 9 && sourceSlot < 36) {
            return sourceSlot;
        } else if (sourceSlot >= 36 && sourceSlot < 40) {
            return 5 + (sourceSlot - 36);
        } else {
            return sourceSlot == 40 ? 45 : -1;
        }
    }

    public static int screenToLogicalSlot(int id) {
        if (id >= 36 && id <= 44) {
            return id - 36;
        } else if (id >= 9 && id <= 35) {
            return id;
        } else if (id >= 5 && id <= 8) {
            return 36 + (id - 5);
        } else {
            return id == 45 ? 40 : -1;
        }
    }

    private int findCursorTargetSlot(ItemStack cursorStack) {
        if (this.slot2 >= 0 && this.slot2 < this.minecraftClient.player.currentScreenHandler.slots.size() && this.canReceive(this.slot2, cursorStack)) {
            return this.slot2;
        } else {
            for (int sourceSlot = 0; sourceSlot < 36; sourceSlot++) {
                int slot = logicalToScreenSlot(sourceSlot);
                if (this.canReceive(slot, cursorStack)) {
                    return slot;
                }
            }

            int slot = logicalToScreenSlot(40);
            return this.canReceive(slot, cursorStack) ? slot : -1;
        }
    }

    private boolean canImproveSlot(InventoryPreset activePreset, InventoryPreset.Entry entry, int button, ItemStack stack) {
        int slot = logicalToScreenSlot(button);
        if (slot < 0) {
            return false;
        } else if (entry.sameItem(stack)) {
            int sourceSlot = this.findSourceSlot(activePreset, entry, button, false);
            if (sourceSlot < 0) {
                return false;
            } else {
                ItemStack stack2 = this.currentStack(sourceSlot);
                int slot2 = logicalToScreenSlot(sourceSlot);
                if (slot2 < 0) {
                    return false;
                } else if (!ItemStack.areItemsAndComponentsEqual(stack2, stack)) {
                    return this.queueSwap(sourceSlot, button, stack2, stack);
                } else {
                    int l = entry.count() - stack.getCount();
                    if (stack2.getCount() > l) {
                        return this.queueSplit(slot2, slot, stack2, stack, l);
                    } else {
                        this.slot2 = slot2;
                        InventoryPresetManager.ExpectedCursor expectedHotbar = InventoryPresetManager.ExpectedCursor.fromStack(stack2);
                        InventoryPresetManager.ExpectedCursor expectedHotbar2 = InventoryPresetManager.ExpectedCursor.fromStack(stack);
                        this.queueLeftClick(slot2, InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR, expectedHotbar);
                        this.queueLeftClick(slot, expectedHotbar, expectedHotbar2);
                        int count = Math.max(0, stack2.getCount() + stack.getCount() - stack.getMaxCount());
                        if (count > 0) {
                            this.queueLeftClick(slot2, expectedHotbar.withCount(count), InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR);
                        }

                        return true;
                    }
                }
            }
        } else {
            int sourceSlot = this.findSourceSlot(activePreset, entry, button, true);
            if (sourceSlot < 0) {
                sourceSlot = this.findSourceSlot(activePreset, entry, button, false);
            }

            if (sourceSlot < 0) {
                return false;
            } else {
                int slot2 = logicalToScreenSlot(sourceSlot);
                if (slot2 < 0) {
                    return false;
                } else {
                    ItemStack stack2 = this.currentStack(sourceSlot);
                    return stack.isEmpty() && stack2.getCount() > entry.count()
                        ? this.queueSplit(slot2, slot, stack2, stack, entry.count())
                        : this.queueSwap(sourceSlot, button, stack2, stack);
                }
            }
        }
    }

    private void loadPreset(Path path) {
        try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject reader = JsonParser.parseReader(bufferedReader).getAsJsonObject();
            String name = reader.has("name") ? reader.get("name").getAsString() : path.getFileName().toString();
            long createdAt = reader.has("createdAt") ? reader.get("createdAt").getAsLong() : 0L;
            ArrayList list = new ArrayList();
            JsonArray slots = reader.getAsJsonArray("slots");
            if (slots != null) {
                for (JsonElement slot : slots) {
                    JsonObject slot2 = slot.getAsJsonObject();
                    String item = slot2.has("item") ? slot2.get("item").getAsString() : "";
                    int count = slot2.has("count") ? slot2.get("count").getAsInt() : 0;
                    String displayName = slot2.has("displayName") ? slot2.get("displayName").getAsString() : "";
                    String potionSignature = slot2.has("potionSignature") ? slot2.get("potionSignature").getAsString() : "";
                    if (potionSignature.isBlank() && InventoryPreset.Entry.canHavePotionContents(item) && !displayName.isBlank()) {
                        potionSignature = "legacy-name:" + displayName;
                    }

                    String potionData = slot2.has("potionData") ? slot2.get("potionData").toString() : "";
                    Identifier id = Identifier.tryParse(item);
                    list.add(
                        id != null && Registries.ITEM.containsId(id)
                            ? new InventoryPreset.Entry(item, count, displayName, potionSignature, potionData)
                            : InventoryPreset.Entry.EMPTY
                    );
                }
            }

            InventoryPreset inventoryPreset = new InventoryPreset(name, createdAt, list);
            this.map.put(normalizeName(name), inventoryPreset);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private int findSourceSlot(InventoryPreset activePreset, InventoryPreset.Entry entry, int sourceSlot, boolean var4) {
        for (int sourceSlot2 = 0; sourceSlot2 < 41; sourceSlot2++) {
            if (sourceSlot2 != sourceSlot) {
                ItemStack stack = this.currentStack(sourceSlot2);
                if (entry.sameItem(stack) && (!var4 || stack.getCount() >= entry.count())) {
                    InventoryPreset.Entry entry2 = activePreset.slot(sourceSlot2);
                    if (entry2.isEmpty() || !entry2.matches(stack)) {
                        return sourceSlot2;
                    }
                }
            }
        }

        return -1;
    }

    private boolean queueSwap(int sourceSlot, int sourceSlot2, ItemStack stack, ItemStack stack2) {
        int slot = logicalToScreenSlot(sourceSlot);
        int slot2 = logicalToScreenSlot(sourceSlot2);
        if (slot >= 0 && slot2 >= 0) {
            this.slot2 = -1;
            InventoryPresetManager.ExpectedCursor expectedSlot = InventoryPresetManager.ExpectedCursor.fromStack(stack);
            InventoryPresetManager.ExpectedCursor expectedSlot2 = InventoryPresetManager.ExpectedCursor.fromStack(stack2);
            if (sourceSlot2 >= 0 && sourceSlot2 < 9) {
                this.queueHotbarSwap(slot, sourceSlot2, expectedSlot, expectedSlot2);
                return true;
            } else if (sourceSlot >= 0 && sourceSlot < 9) {
                this.queueHotbarSwap(slot2, sourceSlot, expectedSlot2, expectedSlot);
                return true;
            } else {
                int firstEmptyHotbarSlot = this.firstEmptyHotbarSlot();
                if (firstEmptyHotbarSlot < 0) {
                    return false;
                } else {
                    int l = logicalToScreenSlot(firstEmptyHotbarSlot);
                    InventoryPresetManager.ExpectedCursor expectedSlot3 = InventoryPresetManager.ExpectedCursor.fromStack(
                        this.currentStack(firstEmptyHotbarSlot)
                    );
                    this.queueHotbarSwap(slot, firstEmptyHotbarSlot, expectedSlot, expectedSlot3);
                    this.queueHotbarSwap(slot2, firstEmptyHotbarSlot, expectedSlot2, expectedSlot);
                    this.queueHotbarSwap(slot, firstEmptyHotbarSlot, expectedSlot3, expectedSlot2);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private void queueLeftClick(int slot, InventoryPresetManager.ExpectedCursor expectedHotbar, InventoryPresetManager.ExpectedCursor expectedHotbar2) {
        this.queueClick(slot, 0, expectedHotbar, expectedHotbar2);
    }

    private void queueHotbarSwap(int slot, int firstEmptyHotbarSlot, InventoryPresetManager.ExpectedCursor expectedSlot, InventoryPresetManager.ExpectedCursor expectedSlot2) {
        this.arrayDeque
            .add(new InventoryPresetManager.Data_qr(slot, firstEmptyHotbarSlot, SlotActionType.SWAP, InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR, expectedSlot, expectedSlot2));
    }

    private boolean queueSplit(int slot, int slot2, ItemStack stack, ItemStack stack2, int var5) {
        if (var5 > 0 && !stack.isEmpty() && stack.getCount() > var5) {
            if (!stack2.isEmpty() && !ItemStack.areItemsAndComponentsEqual(stack, stack2)) {
                return false;
            } else if (stack2.getCount() + var5 > stack.getMaxCount()) {
                return false;
            } else {
                this.slot2 = slot;
                InventoryPresetManager.ExpectedCursor expectedHotbar = InventoryPresetManager.ExpectedCursor.fromStack(stack);
                this.queueLeftClick(slot, InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR, expectedHotbar);

                for (int i = 0; i < var5; i++) {
                    InventoryPresetManager.ExpectedCursor expectedCursor = expectedHotbar.withCount(
                        stack.getCount() - i
                    );
                    int count = stack2.getCount() + i;
                    InventoryPresetManager.ExpectedCursor expectedSlot = count == 0
                        ? InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR
                        : expectedHotbar.withCount(count);
                    this.queueClick(slot2, 1, expectedCursor, expectedSlot);
                }

                int count = stack.getCount() - var5;
                if (count > 0) {
                    this.queueLeftClick(slot, expectedHotbar.withCount(count), InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR);
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private boolean needsRestore(InventoryPreset activePreset, int sourceSlot) {
        InventoryPreset.Entry entry = activePreset.slot(sourceSlot);
        ItemStack stack = this.currentStack(sourceSlot);
        return !entry.isEmpty() && !entry.matches(stack) && this.canImproveSlot(activePreset, entry, sourceSlot, stack);
    }

    private boolean canReceive(int slot, ItemStack cursorStack) {
        if (slot >= 0 && slot < this.minecraftClient.player.currentScreenHandler.slots.size()) {
            Slot slot2 = this.minecraftClient.player.currentScreenHandler.getSlot(slot);
            if (!slot2.canInsert(cursorStack)) {
                return false;
            } else {
                ItemStack stack = slot2.getStack();
                return stack.isEmpty()
                    || ItemStack.areItemsAndComponentsEqual(stack, cursorStack) && stack.getCount() + cursorStack.getCount() <= stack.getMaxCount();
            }
        } else {
            return false;
        }
    }

    private int firstEmptyHotbarSlot() {
        for (int sourceSlot = 0; sourceSlot < 9; sourceSlot++) {
            if (this.currentStack(sourceSlot).isEmpty()) {
                return sourceSlot;
            }
        }

        return 0;
    }

    private void queueClick(int slot, int button, InventoryPresetManager.ExpectedCursor expectedCursor, InventoryPresetManager.ExpectedCursor expectedSlot) {
        this.arrayDeque
            .add(new InventoryPresetManager.Data_qr(slot, button, SlotActionType.PICKUP, expectedCursor, expectedSlot, InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR));
    }

    public InventoryPresetManager.SlotState stateFor(int sourceSlot) {
        InventoryPreset activePreset = this.activePreset().orElse(null);
        if (activePreset == null) {
            return InventoryPresetManager.SlotState.NONE;
        } else {
            InventoryPreset.Entry entry = activePreset.slot(sourceSlot);
            if (entry.isEmpty()) {
                return InventoryPresetManager.SlotState.CORRECT;
            } else if (entry.matches(this.currentStack(sourceSlot))) {
                return InventoryPresetManager.SlotState.CORRECT;
            } else {
                return this.missingItems(activePreset).containsKey(entry.matchKey())
                    ? InventoryPresetManager.SlotState.MISSING
                    : InventoryPresetManager.SlotState.WRONG_SLOT;
            }
        }
    }

    private void writePreset(InventoryPreset inventoryPreset) {
        JsonObject json = new JsonObject();
        json.addProperty("name", inventoryPreset.name());
        json.addProperty("createdAt", inventoryPreset.createdAt());
        JsonArray slots = new JsonArray();

        for (InventoryPreset.Entry slot : inventoryPreset.slots()) {
            JsonObject json2 = new JsonObject();
            json2.addProperty("item", slot.itemId());
            json2.addProperty("count", slot.count());
            if (!slot.displayName().isBlank()) {
                json2.addProperty("displayName", slot.displayName());
            }

            if (!slot.potionSignature().isBlank()) {
                json2.addProperty("potionSignature", slot.potionSignature());
            }

            if (!slot.potionData().isBlank()) {
                json2.add("potionData", JsonParser.parseString(slot.potionData()));
            }

            slots.add(json2);
        }

        json.add("slots", slots);

        try {
            Files.createDirectories(PATH);

            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(
                    this.presetPath(inventoryPreset.name()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
                )) {
                GSON.toJson(json, bufferedWriter);
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    private boolean executeNextAction() {
        if (this.minecraftClient.player != null && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            ItemStack cursorStack = this.minecraftClient.player.currentScreenHandler.getCursorStack();
            int cursorTargetSlot = this.findCursorTargetSlot(cursorStack);
            if (cursorTargetSlot < 0) {
                return false;
            } else {
                this.arrayDeque
                    .add(
                        new InventoryPresetManager.Data_qr(
                            cursorTargetSlot,
                            0,
                            SlotActionType.PICKUP,
                            InventoryPresetManager.ExpectedCursor.fromStack(cursorStack),
                            InventoryPresetManager.ExpectedCursor.fromStack(this.minecraftClient.player.currentScreenHandler.getSlot(cursorTargetSlot).getStack()),
                            InventoryPresetManager.ExpectedCursor.EXPECTED_HOTBAR
                        )
                    );
                this.slot2 = -1;
                return true;
            }
        } else {
            return true;
        }
    }

    private static String normalizeName(String name) {
        return name == null ? "" : name.toLowerCase(Locale.ROOT);
    }

    private static String sanitizeName(String text) {
        if (text == null) {
            return "";
        } else {
            String s = text.replaceAll("[\\\\/:*?\"<>|]", "").replaceAll("\\s+", " ").trim();
            return s.length() > 32 ? s.substring(0, 32).trim() : s;
        }
    }

    private void saveActiveName() {
        try {
            Files.createDirectories(PATH);
            Files.writeString(
                PATH_2, this.activeName == null ? "" : this.activeName, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    private Path presetPath(String name) {
        Path path = PATH;
        String s = sanitizeName(name).toLowerCase(Locale.ROOT).replace(' ', '_');
        return path.resolve(s + ".json");
    }

    private Map<String, Integer> missingItems(InventoryPreset activePreset) {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        HashMap<String, Integer> map2 = new HashMap<>();
        ArrayList<InventoryPreset.Entry> list = new ArrayList<>();

        for (InventoryPreset.Entry slot : activePreset.slots()) {
            if (!slot.isEmpty()) {
                map.merge(slot.matchKey(), Integer.valueOf(slot.count()), Integer::sum);
                if (list.stream().noneMatch(entry -> entry.matchKey().equals(slot.matchKey()))) {
                    list.add(slot);
                }
            }
        }

        for (int sourceSlot = 0; sourceSlot < 41; sourceSlot++) {
            ItemStack stack = this.currentStack(sourceSlot);
            if (!stack.isEmpty()) {
                list.stream()
                    .filter(entry -> entry.sameItem(stack))
                    .findFirst()
                    .ifPresent(entry -> map2.merge(entry.matchKey(), stack.getCount(), Integer::sum));
            }
        }

        if (this.minecraftClient.player != null) {
            ItemStack cursorStack = this.minecraftClient.player.currentScreenHandler.getCursorStack();
            if (!cursorStack.isEmpty()) {
                list.stream()
                    .filter(entry -> entry.sameItem(cursorStack))
                    .findFirst()
                    .ifPresent(entry -> map2.merge(entry.matchKey(), cursorStack.getCount(), Integer::sum));
            }
        }

        LinkedHashMap map3 = new LinkedHashMap();

        for (Entry entry : map.entrySet()) {
            int i = (Integer)entry.getValue() - map2.getOrDefault((String)entry.getKey(), 0);
            if (i > 0) {
                map3.put((String)entry.getKey(), Integer.valueOf(i));
            }
        }

        return map3;
    }

    private void placeCursorStack() {
        if (this.minecraftClient.player != null
            && this.minecraftClient.interactionManager != null
            && this.minecraftClient.currentScreen instanceof InventoryScreen
            && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            int cursorTargetSlot = this.findCursorTargetSlot(this.minecraftClient.player.currentScreenHandler.getCursorStack());
            if (cursorTargetSlot >= 0) {
                this.minecraftClient
                    .interactionManager
                    .clickSlot(this.minecraftClient.player.currentScreenHandler.syncId, cursorTargetSlot, 0, SlotActionType.PICKUP, this.minecraftClient.player);
            }
        }
    }

    private void loadPresets() {
        this.map.clear();

        try {
            Files.createDirectories(PATH);

            try (Stream<Path> stream = Files.list(PATH)) {
                stream.filter(path -> path.getFileName().toString().endsWith(".json")).forEach(this::loadPreset);
            }

            if (Files.exists(PATH_2)) {
                String name = Files.readString(PATH_2, StandardCharsets.UTF_8).trim();
                if (this.map.containsKey(normalizeName(name))) {
                    this.activeName = this.map.get(normalizeName(name)).name();
                }
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    private boolean planNextMove() {
        InventoryPreset activePreset = this.activePreset().orElse(null);
        if (activePreset == null) {
            return false;
        } else {
            for (int sourceSlot = 36; sourceSlot < 40; sourceSlot++) {
                if (this.needsRestore(activePreset, sourceSlot)) {
                    return true;
                }
            }

            if (this.needsRestore(activePreset, 40)) {
                return true;
            } else {
                for (int sourceSlot = 0; sourceSlot < 9; sourceSlot++) {
                    if (this.needsRestore(activePreset, sourceSlot)) {
                        return true;
                    }
                }

                for (int sourceSlot = 9; sourceSlot < 36; sourceSlot++) {
                    if (this.needsRestore(activePreset, sourceSlot)) {
                        return true;
                    }
                }

                return false;
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.activePreset().isPresent()
            && !this.arranging
            && this.minecraftClient.player != null
            && this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()
            && this.isComplete()) {
            this.activeName = null;
            this.saveActiveName();
        }

        if (this.arranging) {
            if (this.minecraftClient.player != null
                && this.minecraftClient.interactionManager != null
                && this.minecraftClient.currentScreen instanceof InventoryScreen
                && this.minecraftClient.player.currentScreenHandler.syncId == this.syncId) {
                if (System.currentTimeMillis() >= this.longValue) {
                    if (this.arrayDeque.isEmpty() && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                        if (!this.executeNextAction()) {
                            this.longValue = System.currentTimeMillis() + 150L;
                        }
                    } else if (!this.arrayDeque.isEmpty() || this.planNextMove()) {
                        InventoryPresetManager.Data_qr data = this.arrayDeque.peekFirst();
                        if (data != null) {
                            if (data.slot() >= 0
                                && data.slot() < this.minecraftClient.player.currentScreenHandler.slots.size()) {
                                if (!data.isSatisfied(
                                    this.minecraftClient.player.currentScreenHandler.getCursorStack(),
                                    this.minecraftClient.player.currentScreenHandler.getSlot(data.slot()).getStack(),
                                    data.actionType() == SlotActionType.SWAP
                                        ? this.minecraftClient
                                            .player
                                            .currentScreenHandler
                                            .getSlot(logicalToScreenSlot(data.button()))
                                            .getStack()
                                        : ItemStack.EMPTY
                                )) {
                                    this.arrayDeque.clear();
                                    if (!this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                                        this.executeNextAction();
                                    }

                                    this.longValue = System.currentTimeMillis() + 150L;
                                } else {
                                    this.arrayDeque.pollFirst();
                                    this.minecraftClient
                                        .interactionManager
                                        .clickSlot(
                                            this.minecraftClient.player.currentScreenHandler.syncId,
                                            data.slot(),
                                            data.button(),
                                            data.actionType(),
                                            this.minecraftClient.player
                                        );
                                    this.intValue4 = 0;
                                    long i = data.actionType() != SlotActionType.SWAP
                                            && data.button() != 1
                                        ? 65L
                                        : 35L;
                                    this.longValue = System.currentTimeMillis() + i + (long)this.random.nextInt(31);
                                    if (this.arrayDeque.isEmpty() && this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                                        this.slot2 = -1;
                                    }
                                }
                            } else {
                                this.arrayDeque.clear();
                                this.longValue = System.currentTimeMillis() + 150L;
                            }
                        }
                    } else if (this.isComplete()) {
                        this.arranging = false;
                        ChatUtil.addChatMessage("Preset fully applied");
                        this.deactivate();
                    } else if (++this.intValue4 >= 20) {
                        this.arranging = false;
                        ChatUtil.addChatMessage("No safe movement: check item counts and a free slot");
                    } else {
                        this.longValue = System.currentTimeMillis() + 100L;
                    }
                }
            } else {
                this.cancelArrange(true);
            }
        }
    }

    public ItemStack currentStack(int sourceSlot) {
        if (this.minecraftClient.player == null) {
            return ItemStack.EMPTY;
        } else if (sourceSlot >= 0 && sourceSlot < 36) {
            return this.minecraftClient.player.getInventory().getStack(sourceSlot);
        } else if (sourceSlot >= 36 && sourceSlot < 40) {
            return this.minecraftClient.player.getEquippedStack(EQUIPMENT_SLOTS[sourceSlot - 36]);
        } else {
            return sourceSlot == 40 ? this.minecraftClient.player.getOffHandStack() : ItemStack.EMPTY;
        }
    }

    public InventoryPreset saveCurrent(String text) {
        if (this.minecraftClient.player == null) {
            return null;
        } else {
            String name = sanitizeName(text);
            if (name.isBlank()) {
                return null;
            } else {
                ArrayList list = new ArrayList(41);

                for (int i = 0; i < 36; i++) {
                    list.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getInventory().getStack(i)));
                }

                for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS) {
                    list.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getEquippedStack(equipmentSlot)));
                }

                list.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getOffHandStack()));
                InventoryPreset inventoryPreset = new InventoryPreset(name, System.currentTimeMillis(), list);
                this.map.put(normalizeName(name), inventoryPreset);
                this.writePreset(inventoryPreset);
                return inventoryPreset;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.cancelArrange(false);
    }

    public void searchAuction(InventoryPresetManager.MissingItem missingItem) {
        if (this.minecraftClient.player != null && missingItem != null) {
            String s = cleanSearchName(missingItem.entry().displayName());
            if (s.isBlank()) {
                ItemStack stack = missingItem.entry().toStack();
                s = stack.isEmpty() ? missingItem.entry().itemId() : stack.getName().getString();
            }

            s = cleanSearchName(s);
            if (!s.isBlank()) {
                this.minecraftClient.player.networkHandler.sendChatCommand("ah search " + s);
            }
        }
    }

    public int missingScroll(int var1, int var2) {
        this.intValue3 = Math.max(0, Math.min(this.intValue3, Math.max(0, var1 - var2)));
        return this.intValue3;
    }

    public void cancelArrange(boolean var1) {
        if (this.arranging && var1) {
            ChatUtil.addChatMessage("Preset applying stopped");
        }

        this.placeCursorStack();
        this.arranging = false;
        this.arrayDeque.clear();
        this.syncId = -1;
        this.slot2 = -1;
        this.intValue4 = 0;
        this.longValue = 0L;
    }

    public boolean startArrange() {
        if (this.activePreset().isEmpty() || this.minecraftClient.player == null || !(this.minecraftClient.currentScreen instanceof InventoryScreen)) {
            return false;
        } else if (!this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            ChatUtil.addChatMessage("First place the item from the cursor into a slot");
            return false;
        } else {
            this.arrayDeque.clear();
            this.arranging = true;
            this.syncId = this.minecraftClient.player.currentScreenHandler.syncId;
            this.slot2 = -1;
            this.intValue4 = 0;
            this.longValue = 0L;
            return true;
        }
    }

    public void scrollMissing(int var1, int missingItemCount, int var3) {
        this.intValue3 = Math.max(0, Math.min(Math.max(0, missingItemCount - var3), this.intValue3 + var1));
    }

    public boolean isArranging() {
        return this.arranging;
    }

    public Optional<InventoryPreset> activePreset() {
        return Optional.ofNullable(this.activeName == null ? null : this.map.get(normalizeName(this.activeName)));
    }

    public Map<String, InventoryPresetManager.MissingItem> missingItems() {
        InventoryPreset activePreset = this.activePreset().orElse(null);
        if (activePreset == null) {
            return Map.of();
        } else {
            Map<?, ?> map = this.missingItems(activePreset);
            LinkedHashMap map2 = new LinkedHashMap();

            for (Entry entry : map.entrySet()) {
                InventoryPreset.Entry entry2 = activePreset.slots()
                    .stream()
                    .filter(entry3 -> entry3.matchKey().equals(entry.getKey()))
                    .findFirst()
                    .orElse(InventoryPreset.Entry.EMPTY);
                map2.put((String)entry.getKey(), new InventoryPresetManager.MissingItem(entry2, (Integer)entry.getValue()));
            }

            return map2;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qr(
        int slot,
        int button,
        SlotActionType actionType,
        InventoryPresetManager.ExpectedCursor expectedCursor,
        InventoryPresetManager.ExpectedCursor expectedSlot,
        InventoryPresetManager.ExpectedCursor expectedHotbar
    ) {
        private boolean isSatisfied(ItemStack stack, ItemStack stack2, ItemStack stack3) {
            return this.expectedCursor.matches(stack)
                && this.expectedSlot.matches(stack2)
                && (this.actionType != SlotActionType.SWAP || this.expectedHotbar.matches(stack3));
        }
    }

    @Environment(EnvType.CLIENT)
    private static record ExpectedCursor(String itemId, int count, String components, boolean empty) {
        private static final InventoryPresetManager.ExpectedCursor EXPECTED_HOTBAR = new InventoryPresetManager.ExpectedCursor("", 0, "", true);

        private static InventoryPresetManager.ExpectedCursor fromStack(ItemStack stack) {
            return stack != null && !stack.isEmpty()
                ? new InventoryPresetManager.ExpectedCursor(
                    Registries.ITEM.getId(stack.getItem()).toString(), stack.getCount(), stack.getComponents().toString(), false
                )
                : EXPECTED_HOTBAR;
        }

        private InventoryPresetManager.ExpectedCursor withCount(int count) {
            return !this.empty && count > 0 ? new InventoryPresetManager.ExpectedCursor(this.itemId, count, this.components, false) : EXPECTED_HOTBAR;
        }

        private boolean matches(ItemStack stack) {
            if (this.empty) {
                return stack == null || stack.isEmpty();
            } else {
                return stack != null && !stack.isEmpty() && stack.getCount() == this.count
                    ? this.itemId.equals(Registries.ITEM.getId(stack.getItem()).toString())
                        && this.components.equals(stack.getComponents().toString())
                    : false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record MissingItem(InventoryPreset.Entry entry, int count) {
        public ItemStack stack() {
            return this.entry.toStack();
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum SlotState {
        NONE,
        CORRECT,
        WRONG_SLOT,
        MISSING;
    }
}
