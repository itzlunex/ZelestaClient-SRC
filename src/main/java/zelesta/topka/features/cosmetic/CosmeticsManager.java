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
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(var0, var1, var2, var3) -> {
            if (var1 instanceof PlayerEntityRenderer playerentityrenderer) {
                var2.register(new CosmeticFeatureRenderer(playerentityrenderer));
            }
        });
        Client.eventHandler().subscribe(new CosmeticTicker());
    }

    public static List<? extends CosmeticItem> catalog(CosmeticSlot var0) {
        return MAP.getOrDefault(var0, List.of());
    }

    public static float meleeViewScale() {
        return meleeViewScale;
    }

    public static void setPatPatKey(int var0) {
        patPatKey = var0;
    }

    public static void setInspectKey(int var0) {
        inspectKey = var0;
    }

    public static void setPatPatEnabled(boolean var0) {
        patPatEnabled = var0;
    }

    public static boolean skinWheelEnabled() {
        return skinWheelEnabled;
    }

    public static void setSkinWheelKey(int var0) {
        skinWheelKey = var0;
    }

    public static boolean meleeThirdPerson() {
        return meleeThirdPerson;
    }

    public static void setMeleeViewScale(float var0) {
        meleeViewScale = Math.clamp(var0, 0.5F, 1.5F);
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

    public static void fromJson(JsonObject var0) {
        MAP_2.clear();
        if (var0.has("equipped") && var0.get("equipped").isJsonObject()) {
            for (Entry entry : var0.getAsJsonObject("equipped").entrySet()) {
                CosmeticSlot cosmeticslot = priv_fbj((String)entry.getKey());
                if (cosmeticslot != null) {
                    String s = ((JsonElement)entry.getValue()).getAsString();

                    for (CosmeticItem cosmeticitem : catalog(cosmeticslot)) {
                        if (cosmeticitem.key().equals(s)) {
                            MAP_2.put(cosmeticslot, cosmeticitem);
                            break;
                        }
                    }
                }
            }
        }

        if (var0.has("meleeFirstPerson")) {
            meleeFirstPerson = var0.get("meleeFirstPerson").getAsBoolean();
        }

        if (var0.has("meleeThirdPerson")) {
            meleeThirdPerson = var0.get("meleeThirdPerson").getAsBoolean();
        }

        if (var0.has("meleeViewScale")) {
            setMeleeViewScale(var0.get("meleeViewScale").getAsFloat());
        }

        if (var0.has("inspectKey")) {
            inspectKey = var0.get("inspectKey").getAsInt();
        }

        if (var0.has("patPatEnabled")) {
            patPatEnabled = var0.get("patPatEnabled").getAsBoolean();
        }

        if (var0.has("patPatKey")) {
            patPatKey = var0.get("patPatKey").getAsInt();
        }

        if (var0.has("skinWheelEnabled")) {
            skinWheelEnabled = var0.get("skinWheelEnabled").getAsBoolean();
        }

        if (var0.has("skinWheelKey")) {
            skinWheelKey = var0.get("skinWheelKey").getAsInt();
        }

        for (CosmeticSlot cosmeticslot1 : CosmeticSlot.values()) {
            priv_obj(cosmeticslot1);
        }
    }

    public static JsonObject toJson() {
        JsonObject jsonobject = new JsonObject();
        JsonObject jsonobject1 = new JsonObject();

        for (Entry entry : MAP_2.entrySet()) {
            jsonobject1.addProperty(((CosmeticSlot)entry.getKey()).name(), ((CosmeticItem)entry.getValue()).key());
        }

        jsonobject.add("equipped", jsonobject1);
        jsonobject.addProperty("meleeFirstPerson", meleeFirstPerson);
        jsonobject.addProperty("meleeThirdPerson", meleeThirdPerson);
        jsonobject.addProperty("meleeViewScale", meleeViewScale);
        jsonobject.addProperty("inspectKey", inspectKey);
        jsonobject.addProperty("patPatEnabled", patPatEnabled);
        jsonobject.addProperty("patPatKey", patPatKey);
        jsonobject.addProperty("skinWheelEnabled", skinWheelEnabled);
        jsonobject.addProperty("skinWheelKey", skinWheelKey);
        return jsonobject;
    }

    public static int patPatKey() {
        return patPatKey;
    }

    public static void toggle(CosmeticItem var0) {
        if (isEquipped(var0)) {
            unequip(var0.slot());
        } else {
            equip(var0);
        }
    }

    public static void setSkinWheelEnabled(boolean var0) {
        skinWheelEnabled = var0;
    }

    public static void setMeleeFirstPerson(boolean var0) {
        meleeFirstPerson = var0;
    }

    public static void setMeleeThirdPerson(boolean var0) {
        meleeThirdPerson = var0;
    }

    public static boolean isEquipped(CosmeticItem var0) {
        return MAP_2.get(var0.slot()) == var0;
    }

    private static CosmeticSlot priv_fbj(String var0) {
        for (CosmeticSlot cosmeticslot : CosmeticSlot.values()) {
            if (cosmeticslot.name().equals(var0)) {
                return cosmeticslot;
            }
        }

        return null;
    }

    public static <T extends CosmeticItem> T equipped(CosmeticSlot var0) {
        return (T)MAP_2.get(var0);
    }

    public static void unequip(CosmeticSlot var0) {
        MAP_2.remove(var0);
        priv_obj(var0);
    }

    private static void priv_obj(CosmeticSlot var0) {
        if (var0 == CosmeticSlot.CAPES) {
            CAPE_PHYSICS.reset();
        }

        if (var0 == CosmeticSlot.MELEE) {
            MeleeSkin meleeskin = equipped(CosmeticSlot.MELEE);
            MeleeModels.retainOnly(meleeskin);
            if (meleeskin != null) {
                MeleeModels.preload(meleeskin);
            }

            MeleeController.resetAll();
        }
    }

    public static void equip(CosmeticItem var0) {
        MAP_2.put(var0.slot(), var0);
        priv_obj(var0.slot());
        priv_gbj(var0.slot());
    }

    public static int inspectKey() {
        return inspectKey;
    }

    private static void priv_gbj(CosmeticSlot var0) {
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
