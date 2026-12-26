package zelesta.topka.features.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import zelesta.engine.Client;
import zelesta.topka.features.cosmetic.melee.MeleeController;
import zelesta.topka.features.cosmetic.melee.MeleeModels;
import zelesta.topka.features.cosmetic.melee.MeleeSkin;
import zelesta.topka.features.cosmetic.wings.WingCosmetic;
import zelesta.topka.features.module.api.Module;

@Environment(EnvType.CLIENT)
public final class CosmeticsManager {
    private static final Map<CosmeticSlot, List<? extends CosmeticItem>> MAP = new EnumMap<>(CosmeticSlot.class);
    private static final Map<CosmeticSlot, CosmeticItem> MAP_2 = new EnumMap<>(CosmeticSlot.class);
    private static boolean meleeFirstPerson = true;
    private static boolean meleeThirdPerson = true;
    private static float meleeViewScale = 1.0F;
    private static int inspectKey = 72;
    private static boolean patPatEnabled;
    private static int patPatKey = 86;
    private static boolean skinWheelEnabled;
    private static int skinWheelKey = 82;
    private static final CapePhysics CAPE_PHYSICS = new CapePhysics();

    private CosmeticsManager() {
    }

    public static void init() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(entityType, livingEntityRenderer, registrationHelper, context) -> {
            if (livingEntityRenderer instanceof PlayerEntityRenderer playerEntityRenderer) {
                registrationHelper.register(new CosmeticFeatureRenderer(playerEntityRenderer));
            }
        });
        Client.eventHandler().subscribe(new CosmeticTicker());
    }

    public static List<? extends CosmeticItem> catalog(CosmeticSlot cosmeticSlot) {
        return MAP.getOrDefault(cosmeticSlot, List.of());
    }

    public static float meleeViewScale() {
        return meleeViewScale;
    }

    public static void setPatPatKey(int patPatKey2) {
        patPatKey = patPatKey2;
    }

    public static void setInspectKey(int inspectKey2) {
        inspectKey = inspectKey2;
    }

    public static void setPatPatEnabled(boolean patPatEnabled2) {
        patPatEnabled = patPatEnabled2;
    }

    public static boolean skinWheelEnabled() {
        return skinWheelEnabled;
    }

    public static void setSkinWheelKey(int skinWheelKey2) {
        skinWheelKey = skinWheelKey2;
    }

    public static boolean meleeThirdPerson() {
        return meleeThirdPerson;
    }

    public static void setMeleeViewScale(float meleeViewScale2) {
        meleeViewScale = Math.clamp(meleeViewScale2, 0.5F, 1.5F);
    }

    public static int skinWheelKey() {
        return skinWheelKey;
    }

    public static CapePhysics capePhysics() {
        return CAPE_PHYSICS;
    }

    public static boolean meleeFirstPerson() {
        return meleeFirstPerson;
    }

    public static void fromJson(JsonObject cosmetics) {
        MAP_2.clear();
        if (cosmetics.has("equipped") && cosmetics.get("equipped").isJsonObject()) {
            for (Entry entry : cosmetics.getAsJsonObject("equipped").entrySet()) {
                CosmeticSlot cosmeticSlot = slotByName((String)entry.getKey());
                if (cosmeticSlot != null) {
                    String s = ((JsonElement)entry.getValue()).getAsString();

                    for (CosmeticItem cosmeticItem : catalog(cosmeticSlot)) {
                        if (cosmeticItem.key().equals(s)) {
                            MAP_2.put(cosmeticSlot, cosmeticItem);
                            break;
                        }
                    }
                }
            }
        }

        if (cosmetics.has("meleeFirstPerson")) {
            meleeFirstPerson = cosmetics.get("meleeFirstPerson").getAsBoolean();
        }

        if (cosmetics.has("meleeThirdPerson")) {
            meleeThirdPerson = cosmetics.get("meleeThirdPerson").getAsBoolean();
        }

        if (cosmetics.has("meleeViewScale")) {
            setMeleeViewScale(cosmetics.get("meleeViewScale").getAsFloat());
        }

        if (cosmetics.has("inspectKey")) {
            inspectKey = cosmetics.get("inspectKey").getAsInt();
        }

        if (cosmetics.has("patPatEnabled")) {
            patPatEnabled = cosmetics.get("patPatEnabled").getAsBoolean();
        }

        if (cosmetics.has("patPatKey")) {
            patPatKey = cosmetics.get("patPatKey").getAsInt();
        }

        if (cosmetics.has("skinWheelEnabled")) {
            skinWheelEnabled = cosmetics.get("skinWheelEnabled").getAsBoolean();
        }

        if (cosmetics.has("skinWheelKey")) {
            skinWheelKey = cosmetics.get("skinWheelKey").getAsInt();
        }

        for (CosmeticSlot slot : CosmeticSlot.values()) {
            onSlotChanged(slot);
        }
    }

    public static JsonObject toJson() {
        JsonObject json = new JsonObject();
        JsonObject equipped = new JsonObject();

        for (Entry entry : MAP_2.entrySet()) {
            equipped.addProperty(((CosmeticSlot)entry.getKey()).name(), ((CosmeticItem)entry.getValue()).key());
        }

        json.add("equipped", equipped);
        json.addProperty("meleeFirstPerson", meleeFirstPerson);
        json.addProperty("meleeThirdPerson", meleeThirdPerson);
        json.addProperty("meleeViewScale", meleeViewScale);
        json.addProperty("inspectKey", inspectKey);
        json.addProperty("patPatEnabled", patPatEnabled);
        json.addProperty("patPatKey", patPatKey);
        json.addProperty("skinWheelEnabled", skinWheelEnabled);
        json.addProperty("skinWheelKey", skinWheelKey);
        return json;
    }

    public static int patPatKey() {
        return patPatKey;
    }

    public static void toggle(CosmeticItem cosmeticItem) {
        if (isEquipped(cosmeticItem)) {
            unequip(cosmeticItem.slot());
        } else {
            equip(cosmeticItem);
        }
    }

    public static void setSkinWheelEnabled(boolean skinWheelEnabled2) {
        skinWheelEnabled = skinWheelEnabled2;
    }

    public static void setMeleeFirstPerson(boolean meleeFirstPerson2) {
        meleeFirstPerson = meleeFirstPerson2;
    }

    public static void setMeleeThirdPerson(boolean meleeThirdPerson2) {
        meleeThirdPerson = meleeThirdPerson2;
    }

    public static boolean isEquipped(CosmeticItem cosmeticItem) {
        return MAP_2.get(cosmeticItem.slot()) == cosmeticItem;
    }

    private static CosmeticSlot slotByName(String text) {
        for (CosmeticSlot cosmeticSlot : CosmeticSlot.values()) {
            if (cosmeticSlot.name().equals(text)) {
                return cosmeticSlot;
            }
        }

        return null;
    }

    public static <T extends CosmeticItem> T equipped(CosmeticSlot cosmeticSlot) {
        return (T)MAP_2.get(cosmeticSlot);
    }

    public static void unequip(CosmeticSlot slot) {
        MAP_2.remove(slot);
        onSlotChanged(slot);
    }

    private static void onSlotChanged(CosmeticSlot slot) {
        if (slot == CosmeticSlot.CAPES) {
            CAPE_PHYSICS.reset();
        }

        if (slot == CosmeticSlot.MELEE) {
            MeleeSkin meleeSkin = equipped(CosmeticSlot.MELEE);
            MeleeModels.retainOnly(meleeSkin);
            if (meleeSkin != null) {
                MeleeModels.preload(meleeSkin);
            }

            MeleeController.resetAll();
        }
    }

    public static void equip(CosmeticItem selectedSkin) {
        MAP_2.put(selectedSkin.slot(), selectedSkin);
        onSlotChanged(selectedSkin.slot());
        onSlotSaved(selectedSkin.slot());
    }

    public static int inspectKey() {
        return inspectKey;
    }

    private static void onSlotSaved(CosmeticSlot slot) {
        return;
    }

    public static boolean patPatEnabled() {
        return patPatEnabled;
    }

    static {
        MAP.put(CosmeticSlot.CAPES, CapeCosmetic.ALL);
        MAP.put(CosmeticSlot.WINGS, WingCosmetic.ALL);
        MAP.put(CosmeticSlot.BACKPACKS, BackpackCosmetic.ALL);
        MAP.put(CosmeticSlot.HATS, Cosmetic.ALL);
        MAP.put(CosmeticSlot.SKINS, SkinCosmetic.ALL);
        MAP.put(CosmeticSlot.MELEE, MeleeSkin.ALL);
    }
}
