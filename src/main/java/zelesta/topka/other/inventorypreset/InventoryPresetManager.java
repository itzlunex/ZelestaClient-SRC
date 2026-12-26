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
    private int intValue = -1;
    private int intValue2 = -1;
    private int intValue3;
    private int intValue4;
    private long longValue;

    public void init() {
        this.priv_fod();
        Client.eventHandler().subscribe(this);
    }

    public void delete(InventoryPreset var1) {
        if (var1 != null) {
            this.map.remove(priv_yod(var1.name()));
            if (this.activeName != null && this.activeName.equalsIgnoreCase(var1.name())) {
                this.deactivate();
            }

            try {
                Files.deleteIfExists(this.priv_mod(var1.name()));
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }
    }

    public void deactivate() {
        this.cancelArrange(false);
        this.activeName = null;
        this.intValue3 = 0;
        this.priv_lod();
    }

    public void activate(InventoryPreset var1) {
        if (var1 != null) {
            this.cancelArrange(false);
            this.activeName = var1.name();
            this.intValue3 = 0;
            this.priv_lod();
        }
    }

    public String activeName() {
        return this.activeName;
    }

    public List<InventoryPreset> presets() {
        return this.map.values().stream().sorted(Comparator.comparingLong(InventoryPreset::createdAt).reversed()).toList();
    }

    public static String cleanSearchName(String var0) {
        if (var0 == null) {
            return "";
        } else {
            String s = Formatting.strip(var0);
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
        InventoryPreset inventorypreset = this.activePreset().orElse(null);
        if (inventorypreset != null && this.minecraftClient.player != null) {
            for (int i = 0; i < 41; i++) {
                InventoryPreset.Entry inventorypreset$entry = inventorypreset.slot(i);
                if (!inventorypreset$entry.isEmpty() && !inventorypreset$entry.matches(this.currentStack(i))) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static int logicalToScreenSlot(int var0) {
        if (var0 >= 0 && var0 < 9) {
            return 36 + var0;
        } else if (var0 >= 9 && var0 < 36) {
            return var0;
        } else if (var0 >= 36 && var0 < 40) {
            return 5 + (var0 - 36);
        } else {
            return var0 == 40 ? 45 : -1;
        }
    }

    public static int screenToLogicalSlot(int var0) {
        if (var0 >= 36 && var0 <= 44) {
            return var0 - 36;
        } else if (var0 >= 9 && var0 <= 35) {
            return var0;
        } else if (var0 >= 5 && var0 <= 8) {
            return 36 + (var0 - 5);
        } else {
            return var0 == 45 ? 40 : -1;
        }
    }

    private int priv_vod(ItemStack var1) {
        if (this.intValue2 >= 0 && this.intValue2 < this.minecraftClient.player.currentScreenHandler.slots.size() && this.priv_ood(this.intValue2, var1)) {
            return this.intValue2;
        } else {
            for (int i = 0; i < 36; i++) {
                int j = logicalToScreenSlot(i);
                if (this.priv_ood(j, var1)) {
                    return j;
                }
            }

            int k = logicalToScreenSlot(40);
            return this.priv_ood(k, var1) ? k : -1;
        }
    }

    private boolean priv_kod(InventoryPreset var1, InventoryPreset.Entry var2, int var3, ItemStack var4) {
        int i = logicalToScreenSlot(var3);
        if (i < 0) {
            return false;
        } else if (var2.sameItem(var4)) {
            int j1 = this.priv_zod(var1, var2, var3, false);
            if (j1 < 0) {
                return false;
            } else {
                ItemStack itemstack1 = this.currentStack(j1);
                int k1 = logicalToScreenSlot(j1);
                if (k1 < 0) {
                    return false;
                } else if (!ItemStack.areItemsAndComponentsEqual(itemstack1, var4)) {
                    return this.priv_dod(j1, var3, itemstack1, var4);
                } else {
                    int l = var2.count() - var4.getCount();
                    if (itemstack1.getCount() > l) {
                        return this.priv_rod(k1, i, itemstack1, var4, l);
                    } else {
                        this.intValue2 = k1;
                        InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor = InventoryPresetManager.ExpectedCursor.priv_xoc(itemstack1);
                        InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor1 = InventoryPresetManager.ExpectedCursor.priv_xoc(var4);
                        this.priv_sod(k1, InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR, inventorypresetmanager$expectedcursor);
                        this.priv_sod(i, inventorypresetmanager$expectedcursor, inventorypresetmanager$expectedcursor1);
                        int i1 = Math.max(0, itemstack1.getCount() + var4.getCount() - var4.getMaxCount());
                        if (i1 > 0) {
                            this.priv_sod(k1, inventorypresetmanager$expectedcursor.priv_eoc(i1), InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR);
                        }

                        return true;
                    }
                }
            }
        } else {
            int j = this.priv_zod(var1, var2, var3, true);
            if (j < 0) {
                j = this.priv_zod(var1, var2, var3, false);
            }

            if (j < 0) {
                return false;
            } else {
                int k = logicalToScreenSlot(j);
                if (k < 0) {
                    return false;
                } else {
                    ItemStack itemstack = this.currentStack(j);
                    return var4.isEmpty() && itemstack.getCount() > var2.count()
                        ? this.priv_rod(k, i, itemstack, var4, var2.count())
                        : this.priv_dod(j, var3, itemstack, var4);
                }
            }
        }
    }

    private void priv_pod(Path var1) {
        try (BufferedReader bufferedreader = Files.newBufferedReader(var1, StandardCharsets.UTF_8)) {
            JsonObject jsonobject = JsonParser.parseReader(bufferedreader).getAsJsonObject();
            String s = jsonobject.has("name") ? jsonobject.get("name").getAsString() : var1.getFileName().toString();
            long i = jsonobject.has("createdAt") ? jsonobject.get("createdAt").getAsLong() : 0L;
            ArrayList arraylist = new ArrayList();
            JsonArray jsonarray = jsonobject.getAsJsonArray("slots");
            if (jsonarray != null) {
                for (JsonElement jsonelement : jsonarray) {
                    JsonObject jsonobject1 = jsonelement.getAsJsonObject();
                    String s1 = jsonobject1.has("item") ? jsonobject1.get("item").getAsString() : "";
                    int j = jsonobject1.has("count") ? jsonobject1.get("count").getAsInt() : 0;
                    String s2 = jsonobject1.has("displayName") ? jsonobject1.get("displayName").getAsString() : "";
                    String s3 = jsonobject1.has("potionSignature") ? jsonobject1.get("potionSignature").getAsString() : "";
                    if (s3.isBlank() && InventoryPreset.Entry.canHavePotionContents(s1) && !s2.isBlank()) {
                        s3 = "legacy-name:" + s2;
                    }

                    String s4 = jsonobject1.has("potionData") ? jsonobject1.get("potionData").toString() : "";
                    Identifier identifier = Identifier.tryParse(s1);
                    arraylist.add(
                        identifier != null && Registries.ITEM.containsId(identifier)
                            ? new InventoryPreset.Entry(s1, j, s2, s3, s4)
                            : InventoryPreset.Entry.EMPTY
                    );
                }
            }

            InventoryPreset inventorypreset = new InventoryPreset(s, i, arraylist);
            this.map.put(priv_yod(s), inventorypreset);
        } catch (Exception var20) {
            var20.printStackTrace();
        }
    }

    private int priv_zod(InventoryPreset var1, InventoryPreset.Entry var2, int var3, boolean var4) {
        for (int i = 0; i < 41; i++) {
            if (i != var3) {
                ItemStack itemstack = this.currentStack(i);
                if (var2.sameItem(itemstack) && (!var4 || itemstack.getCount() >= var2.count())) {
                    InventoryPreset.Entry inventorypreset$entry = var1.slot(i);
                    if (inventorypreset$entry.isEmpty() || !inventorypreset$entry.matches(itemstack)) {
                        return i;
                    }
                }
            }
        }

        return -1;
    }

    private boolean priv_dod(int var1, int var2, ItemStack var3, ItemStack var4) {
        int i = logicalToScreenSlot(var1);
        int j = logicalToScreenSlot(var2);
        if (i >= 0 && j >= 0) {
            this.intValue2 = -1;
            InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor = InventoryPresetManager.ExpectedCursor.priv_xoc(var3);
            InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor1 = InventoryPresetManager.ExpectedCursor.priv_xoc(var4);
            if (var2 >= 0 && var2 < 9) {
                this.priv_eod(i, var2, inventorypresetmanager$expectedcursor, inventorypresetmanager$expectedcursor1);
                return true;
            } else if (var1 >= 0 && var1 < 9) {
                this.priv_eod(j, var1, inventorypresetmanager$expectedcursor1, inventorypresetmanager$expectedcursor);
                return true;
            } else {
                int k = this.priv_qod();
                if (k < 0) {
                    return false;
                } else {
                    int l = logicalToScreenSlot(k);
                    InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor2 = InventoryPresetManager.ExpectedCursor.priv_xoc(
                        this.currentStack(k)
                    );
                    this.priv_eod(i, k, inventorypresetmanager$expectedcursor, inventorypresetmanager$expectedcursor2);
                    this.priv_eod(j, k, inventorypresetmanager$expectedcursor1, inventorypresetmanager$expectedcursor);
                    this.priv_eod(i, k, inventorypresetmanager$expectedcursor2, inventorypresetmanager$expectedcursor1);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private void priv_sod(int var1, InventoryPresetManager.ExpectedCursor var2, InventoryPresetManager.ExpectedCursor var3) {
        this.priv_xod(var1, 0, var2, var3);
    }

    private void priv_eod(int var1, int var2, InventoryPresetManager.ExpectedCursor var3, InventoryPresetManager.ExpectedCursor var4) {
        this.arrayDeque
            .add(new InventoryPresetManager.Data_qr(var1, var2, SlotActionType.SWAP, InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR, var3, var4));
    }

    private boolean priv_rod(int var1, int var2, ItemStack var3, ItemStack var4, int var5) {
        if (var5 > 0 && !var3.isEmpty() && var3.getCount() > var5) {
            if (!var4.isEmpty() && !ItemStack.areItemsAndComponentsEqual(var3, var4)) {
                return false;
            } else if (var4.getCount() + var5 > var3.getMaxCount()) {
                return false;
            } else {
                this.intValue2 = var1;
                InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor = InventoryPresetManager.ExpectedCursor.priv_xoc(var3);
                this.priv_sod(var1, InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR, inventorypresetmanager$expectedcursor);

                for (int i = 0; i < var5; i++) {
                    InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor1 = inventorypresetmanager$expectedcursor.priv_eoc(
                        var3.getCount() - i
                    );
                    int j = var4.getCount() + i;
                    InventoryPresetManager.ExpectedCursor inventorypresetmanager$expectedcursor2 = j == 0
                        ? InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR
                        : inventorypresetmanager$expectedcursor.priv_eoc(j);
                    this.priv_xod(var2, 1, inventorypresetmanager$expectedcursor1, inventorypresetmanager$expectedcursor2);
                }

                int k = var3.getCount() - var5;
                if (k > 0) {
                    this.priv_sod(var1, inventorypresetmanager$expectedcursor.priv_eoc(k), InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR);
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private boolean priv_hod(InventoryPreset var1, int var2) {
        InventoryPreset.Entry inventorypreset$entry = var1.slot(var2);
        ItemStack itemstack = this.currentStack(var2);
        return !inventorypreset$entry.isEmpty() && !inventorypreset$entry.matches(itemstack) && this.priv_kod(var1, inventorypreset$entry, var2, itemstack);
    }

    private boolean priv_ood(int var1, ItemStack var2) {
        if (var1 >= 0 && var1 < this.minecraftClient.player.currentScreenHandler.slots.size()) {
            Slot slot = this.minecraftClient.player.currentScreenHandler.getSlot(var1);
            if (!slot.canInsert(var2)) {
                return false;
            } else {
                ItemStack itemstack = slot.getStack();
                return itemstack.isEmpty()
                    || ItemStack.areItemsAndComponentsEqual(itemstack, var2) && itemstack.getCount() + var2.getCount() <= itemstack.getMaxCount();
            }
        } else {
            return false;
        }
    }

    private int priv_qod() {
        for (int i = 0; i < 9; i++) {
            if (this.currentStack(i).isEmpty()) {
                return i;
            }
        }

        return 0;
    }

    private void priv_xod(int var1, int var2, InventoryPresetManager.ExpectedCursor var3, InventoryPresetManager.ExpectedCursor var4) {
        this.arrayDeque
            .add(new InventoryPresetManager.Data_qr(var1, var2, SlotActionType.PICKUP, var3, var4, InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR));
    }

    public InventoryPresetManager.SlotState stateFor(int var1) {
        InventoryPreset inventorypreset = this.activePreset().orElse(null);
        if (inventorypreset == null) {
            return InventoryPresetManager.SlotState.NONE;
        } else {
            InventoryPreset.Entry inventorypreset$entry = inventorypreset.slot(var1);
            if (inventorypreset$entry.isEmpty()) {
                return InventoryPresetManager.SlotState.CORRECT;
            } else if (inventorypreset$entry.matches(this.currentStack(var1))) {
                return InventoryPresetManager.SlotState.CORRECT;
            } else {
                return this.priv_god(inventorypreset).containsKey(inventorypreset$entry.matchKey())
                    ? InventoryPresetManager.SlotState.MISSING
                    : InventoryPresetManager.SlotState.WRONG_SLOT;
            }
        }
    }

    private void priv_wod(InventoryPreset var1) {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("name", var1.name());
        jsonobject.addProperty("createdAt", var1.createdAt());
        JsonArray jsonarray = new JsonArray();

        for (InventoryPreset.Entry inventorypreset$entry : var1.slots()) {
            JsonObject jsonobject1 = new JsonObject();
            jsonobject1.addProperty("item", inventorypreset$entry.itemId());
            jsonobject1.addProperty("count", inventorypreset$entry.count());
            if (!inventorypreset$entry.displayName().isBlank()) {
                jsonobject1.addProperty("displayName", inventorypreset$entry.displayName());
            }

            if (!inventorypreset$entry.potionSignature().isBlank()) {
                jsonobject1.addProperty("potionSignature", inventorypreset$entry.potionSignature());
            }

            if (!inventorypreset$entry.potionData().isBlank()) {
                jsonobject1.add("potionData", JsonParser.parseString(inventorypreset$entry.potionData()));
            }

            jsonarray.add(jsonobject1);
        }

        jsonobject.add("slots", jsonarray);

        try {
            Files.createDirectories(PATH);

            try (BufferedWriter bufferedwriter = Files.newBufferedWriter(
                    this.priv_mod(var1.name()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
                )) {
                GSON.toJson(jsonobject, bufferedwriter);
            }
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    private boolean priv_uod() {
        if (this.minecraftClient.player != null && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            ItemStack itemstack = this.minecraftClient.player.currentScreenHandler.getCursorStack();
            int i = this.priv_vod(itemstack);
            if (i < 0) {
                return false;
            } else {
                this.arrayDeque
                    .add(
                        new InventoryPresetManager.Data_qr(
                            i,
                            0,
                            SlotActionType.PICKUP,
                            InventoryPresetManager.ExpectedCursor.priv_xoc(itemstack),
                            InventoryPresetManager.ExpectedCursor.priv_xoc(this.minecraftClient.player.currentScreenHandler.getSlot(i).getStack()),
                            InventoryPresetManager.ExpectedCursor.EXPECTED_CURSOR
                        )
                    );
                this.intValue2 = -1;
                return true;
            }
        } else {
            return true;
        }
    }

    private static String priv_yod(String var0) {
        return var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
    }

    private static String priv_nod(String var0) {
        if (var0 == null) {
            return "";
        } else {
            String s = var0.replaceAll("[\\\\/:*?\"<>|]", "").replaceAll("\\s+", " ").trim();
            return s.length() > 32 ? s.substring(0, 32).trim() : s;
        }
    }

    private void priv_lod() {
        try {
            Files.createDirectories(PATH);
            Files.writeString(
                PATH_2, this.activeName == null ? "" : this.activeName, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException var2) {
            var2.printStackTrace();
        }
    }

    private Path priv_mod(String var1) {
        Path path = PATH;
        String s = priv_nod(var1).toLowerCase(Locale.ROOT).replace(' ', '_');
        return path.resolve(s + ".json");
    }

    private Map<String, Integer> priv_god(InventoryPreset var1) {
        LinkedHashMap<String, Integer> linkedhashmap = new LinkedHashMap<>();
        HashMap<String, Integer> hashmap = new HashMap<>();
        ArrayList<InventoryPreset.Entry> arraylist = new ArrayList<>();

        for (InventoryPreset.Entry inventorypreset$entry : var1.slots()) {
            if (!inventorypreset$entry.isEmpty()) {
                linkedhashmap.merge(inventorypreset$entry.matchKey(), Integer.valueOf(inventorypreset$entry.count()), Integer::sum);
                if (arraylist.stream().noneMatch(var1x -> var1x.matchKey().equals(inventorypreset$entry.matchKey()))) {
                    arraylist.add(inventorypreset$entry);
                }
            }
        }

        for (int j = 0; j < 41; j++) {
            ItemStack itemstack1 = this.currentStack(j);
            if (!itemstack1.isEmpty()) {
                arraylist.stream()
                    .filter(var1x -> var1x.sameItem(itemstack1))
                    .findFirst()
                    .ifPresent(var2x -> hashmap.merge(var2x.matchKey(), itemstack1.getCount(), Integer::sum));
            }
        }

        if (this.minecraftClient.player != null) {
            ItemStack itemstack = this.minecraftClient.player.currentScreenHandler.getCursorStack();
            if (!itemstack.isEmpty()) {
                arraylist.stream()
                    .filter(var1x -> var1x.sameItem(itemstack))
                    .findFirst()
                    .ifPresent(var2x -> hashmap.merge(var2x.matchKey(), itemstack.getCount(), Integer::sum));
            }
        }

        LinkedHashMap linkedhashmap1 = new LinkedHashMap();

        for (Entry entry : linkedhashmap.entrySet()) {
            int i = (Integer)entry.getValue() - hashmap.getOrDefault((String)entry.getKey(), 0);
            if (i > 0) {
                linkedhashmap1.put((String)entry.getKey(), Integer.valueOf(i));
            }
        }

        return linkedhashmap1;
    }

    private void priv_iod() {
        if (this.minecraftClient.player != null
            && this.minecraftClient.interactionManager != null
            && this.minecraftClient.currentScreen instanceof InventoryScreen
            && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            int i = this.priv_vod(this.minecraftClient.player.currentScreenHandler.getCursorStack());
            if (i >= 0) {
                this.minecraftClient
                    .interactionManager
                    .clickSlot(this.minecraftClient.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, this.minecraftClient.player);
            }
        }
    }

    private void priv_fod() {
        this.map.clear();

        try {
            Files.createDirectories(PATH);

            try (Stream<Path> stream = Files.list(PATH)) {
                stream.filter(var0 -> var0.getFileName().toString().endsWith(".json")).forEach(this::priv_pod);
            }

            if (Files.exists(PATH_2)) {
                String s = Files.readString(PATH_2, StandardCharsets.UTF_8).trim();
                if (this.map.containsKey(priv_yod(s))) {
                    this.activeName = this.map.get(priv_yod(s)).name();
                }
            }
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    private boolean priv_jod() {
        InventoryPreset inventorypreset = this.activePreset().orElse(null);
        if (inventorypreset == null) {
            return false;
        } else {
            for (int i = 36; i < 40; i++) {
                if (this.priv_hod(inventorypreset, i)) {
                    return true;
                }
            }

            if (this.priv_hod(inventorypreset, 40)) {
                return true;
            } else {
                for (int j = 0; j < 9; j++) {
                    if (this.priv_hod(inventorypreset, j)) {
                        return true;
                    }
                }

                for (int k = 9; k < 36; k++) {
                    if (this.priv_hod(inventorypreset, k)) {
                        return true;
                    }
                }

                return false;
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.activePreset().isPresent()
            && !this.arranging
            && this.minecraftClient.player != null
            && this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()
            && this.isComplete()) {
            this.activeName = null;
            this.priv_lod();
        }

        if (this.arranging) {
            if (this.minecraftClient.player != null
                && this.minecraftClient.interactionManager != null
                && this.minecraftClient.currentScreen instanceof InventoryScreen
                && this.minecraftClient.player.currentScreenHandler.syncId == this.intValue) {
                if (System.currentTimeMillis() >= this.longValue) {
                    if (this.arrayDeque.isEmpty() && !this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                        if (!this.priv_uod()) {
                            this.longValue = System.currentTimeMillis() + 150L;
                        }
                    } else if (!this.arrayDeque.isEmpty() || this.priv_jod()) {
                        InventoryPresetManager.Data_qr inventorypresetmanager$data_qr = this.arrayDeque.peekFirst();
                        if (inventorypresetmanager$data_qr != null) {
                            if (inventorypresetmanager$data_qr.slot() >= 0
                                && inventorypresetmanager$data_qr.slot() < this.minecraftClient.player.currentScreenHandler.slots.size()) {
                                if (!inventorypresetmanager$data_qr.priv_joc(
                                    this.minecraftClient.player.currentScreenHandler.getCursorStack(),
                                    this.minecraftClient.player.currentScreenHandler.getSlot(inventorypresetmanager$data_qr.slot()).getStack(),
                                    inventorypresetmanager$data_qr.actionType() == SlotActionType.SWAP
                                        ? this.minecraftClient
                                            .player
                                            .currentScreenHandler
                                            .getSlot(logicalToScreenSlot(inventorypresetmanager$data_qr.button()))
                                            .getStack()
                                        : ItemStack.EMPTY
                                )) {
                                    this.arrayDeque.clear();
                                    if (!this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                                        this.priv_uod();
                                    }

                                    this.longValue = System.currentTimeMillis() + 150L;
                                } else {
                                    this.arrayDeque.pollFirst();
                                    this.minecraftClient
                                        .interactionManager
                                        .clickSlot(
                                            this.minecraftClient.player.currentScreenHandler.syncId,
                                            inventorypresetmanager$data_qr.slot(),
                                            inventorypresetmanager$data_qr.button(),
                                            inventorypresetmanager$data_qr.actionType(),
                                            this.minecraftClient.player
                                        );
                                    this.intValue4 = 0;
                                    long i = inventorypresetmanager$data_qr.actionType() != SlotActionType.SWAP
                                            && inventorypresetmanager$data_qr.button() != 1
                                        ? 65L
                                        : 35L;
                                    this.longValue = System.currentTimeMillis() + i + (long)this.random.nextInt(31);
                                    if (this.arrayDeque.isEmpty() && this.minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                                        this.intValue2 = -1;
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

    public ItemStack currentStack(int var1) {
        if (this.minecraftClient.player == null) {
            return ItemStack.EMPTY;
        } else if (var1 >= 0 && var1 < 36) {
            return this.minecraftClient.player.getInventory().getStack(var1);
        } else if (var1 >= 36 && var1 < 40) {
            return this.minecraftClient.player.getEquippedStack(EQUIPMENT_SLOTS[var1 - 36]);
        } else {
            return var1 == 40 ? this.minecraftClient.player.getOffHandStack() : ItemStack.EMPTY;
        }
    }

    public InventoryPreset saveCurrent(String var1) {
        if (this.minecraftClient.player == null) {
            return null;
        } else {
            String s = priv_nod(var1);
            if (s.isBlank()) {
                return null;
            } else {
                ArrayList arraylist = new ArrayList(41);

                for (int i = 0; i < 36; i++) {
                    arraylist.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getInventory().getStack(i)));
                }

                for (EquipmentSlot equipmentslot : EQUIPMENT_SLOTS) {
                    arraylist.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getEquippedStack(equipmentslot)));
                }

                arraylist.add(InventoryPreset.Entry.fromStack(this.minecraftClient.player.getOffHandStack()));
                InventoryPreset inventorypreset = new InventoryPreset(s, System.currentTimeMillis(), arraylist);
                this.map.put(priv_yod(s), inventorypreset);
                this.priv_wod(inventorypreset);
                return inventorypreset;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.cancelArrange(false);
    }

    public void searchAuction(InventoryPresetManager.MissingItem var1) {
        if (this.minecraftClient.player != null && var1 != null) {
            String s = cleanSearchName(var1.entry().displayName());
            if (s.isBlank()) {
                ItemStack itemstack = var1.entry().toStack();
                s = itemstack.isEmpty() ? var1.entry().itemId() : itemstack.getName().getString();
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

        this.priv_iod();
        this.arranging = false;
        this.arrayDeque.clear();
        this.intValue = -1;
        this.intValue2 = -1;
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
            this.intValue = this.minecraftClient.player.currentScreenHandler.syncId;
            this.intValue2 = -1;
            this.intValue4 = 0;
            this.longValue = 0L;
            return true;
        }
    }

    public void scrollMissing(int var1, int var2, int var3) {
        this.intValue3 = Math.max(0, Math.min(Math.max(0, var2 - var3), this.intValue3 + var1));
    }

    public boolean isArranging() {
        return this.arranging;
    }

    public Optional<InventoryPreset> activePreset() {
        return Optional.ofNullable(this.activeName == null ? null : this.map.get(priv_yod(this.activeName)));
    }

    public Map<String, InventoryPresetManager.MissingItem> missingItems() {
        InventoryPreset inventorypreset = this.activePreset().orElse(null);
        if (inventorypreset == null) {
            return Map.of();
        } else {
            Map<?, ?> mapx = this.priv_god(inventorypreset);
            LinkedHashMap linkedhashmap = new LinkedHashMap();

            for (Entry entry : mapx.entrySet()) {
                InventoryPreset.Entry inventorypreset$entry = inventorypreset.slots()
                    .stream()
                    .filter(var1x -> var1x.matchKey().equals(entry.getKey()))
                    .findFirst()
                    .orElse(InventoryPreset.Entry.EMPTY);
                linkedhashmap.put((String)entry.getKey(), new InventoryPresetManager.MissingItem(inventorypreset$entry, (Integer)entry.getValue()));
            }

            return linkedhashmap;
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
        private boolean priv_joc(ItemStack var1, ItemStack var2, ItemStack var3) {
            return this.expectedCursor.priv_ioc(var1)
                && this.expectedSlot.priv_ioc(var2)
                && (this.actionType != SlotActionType.SWAP || this.expectedHotbar.priv_ioc(var3));
        }
    }

    @Environment(EnvType.CLIENT)
    private static record ExpectedCursor(String itemId, int count, String components, boolean empty) {
        private static final InventoryPresetManager.ExpectedCursor EXPECTED_CURSOR = new InventoryPresetManager.ExpectedCursor("", 0, "", true);

        private static InventoryPresetManager.ExpectedCursor priv_xoc(ItemStack var0) {
            return var0 != null && !var0.isEmpty()
                ? new InventoryPresetManager.ExpectedCursor(
                    Registries.ITEM.getId(var0.getItem()).toString(), var0.getCount(), var0.getComponents().toString(), false
                )
                : EXPECTED_CURSOR;
        }

        private InventoryPresetManager.ExpectedCursor priv_eoc(int var1) {
            return !this.empty && var1 > 0 ? new InventoryPresetManager.ExpectedCursor(this.itemId, var1, this.components, false) : EXPECTED_CURSOR;
        }

        private boolean priv_ioc(ItemStack var1) {
            if (this.empty) {
                return var1 == null || var1.isEmpty();
            } else {
                return var1 != null && !var1.isEmpty() && var1.getCount() == this.count
                    ? this.itemId.equals(Registries.ITEM.getId(var1.getItem()).toString())
                        && this.components.equals(var1.getComponents().toString())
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
