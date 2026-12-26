package zelesta.topka.features.cosmetic.melee;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.topka.features.cosmetic.CosmeticItem;
import zelesta.topka.features.cosmetic.CosmeticResources;
import zelesta.topka.features.cosmetic.CosmeticSlot;

@Environment(EnvType.CLIENT)
public final class MeleeSkin implements CosmeticItem {
    public static final List<MeleeSkin> ALL = loadSkins();
    public final String geometryKey;
    public final List<MeleeSkin.Variant> variants;
    public final List<String> holyBones;
    public final Identifier texture;
    public final Identifier icon;
    private final String key;
    private final String displayName;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.MELEE;
    }

    private MeleeSkin(String text, String geometryKey, String displayName, List<MeleeSkin.Variant> variants, List<String> holyBones) {
        this.key = text;
        this.geometryKey = geometryKey;
        this.displayName = displayName;
        this.variants = variants;
        this.holyBones = holyBones;
        this.texture = CosmeticResources.id("textures/cosmetic/melee/" + text + ".png");
        this.icon = CosmeticResources.id("textures/cosmetic/melee/slot/" + text + ".png");
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    private static List<MeleeSkin.Variant> parseVariants(JsonObject json) {
        JsonArray variants = json.getAsJsonArray("variants");
        if (variants != null && !variants.isEmpty()) {
            ArrayList list = new ArrayList(variants.size());

            for (JsonElement variant : variants) {
                JsonObject variant2 = variant.getAsJsonObject();
                list.add(
                    new MeleeSkin.Variant(variant2.has("suffix") ? variant2.get("suffix").getAsString() : "", toStringList(variant2.getAsJsonArray("hidden")))
                );
            }

            return List.copyOf(list);
        } else {
            return List.of(MeleeSkin.Variant.DEFAULT);
        }
    }

    private static List<MeleeSkin> loadSkins() {
        JsonArray melee = JsonParser.parseString(CosmeticResources.read("cosmetic/melee/index.json")).getAsJsonObject().getAsJsonArray("melee");
        ArrayList list = new ArrayList(melee.size());

        for (JsonElement jsonElement : melee) {
            JsonObject json = jsonElement.getAsJsonObject();
            String s = json.get("key").getAsString();
            list.add(
                new MeleeSkin(
                    s,
                    json.has("model") ? json.get("model").getAsString() : s,
                    json.has("name") ? json.get("name").getAsString() : s,
                    parseVariants(json),
                    toStringList(json.getAsJsonArray("holyBones"))
                )
            );
        }

        return List.copyOf(list);
    }

    private static List<String> toStringList(JsonArray holyBones) {
        if (holyBones == null) {
            return List.of();
        } else {
            ArrayList list = new ArrayList(holyBones.size());

            for (JsonElement holyBone : holyBones) {
                list.add(holyBone.getAsString());
            }

            return List.copyOf(list);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Variant(String suffix, List<String> hiddenBones) {
        public static final MeleeSkin.Variant DEFAULT = new MeleeSkin.Variant("", List.of());
    }
}
