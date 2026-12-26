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
    public static final List<MeleeSkin> ALL = priv_vbs();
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

    private MeleeSkin(String var1, String var2, String var3, List<MeleeSkin.Variant> var4, List<String> var5) {
        this.key = var1;
        this.geometryKey = var2;
        this.displayName = var3;
        this.variants = var4;
        this.holyBones = var5;
        this.texture = CosmeticResources.id("textures/cosmetic/melee/" + var1 + ".png");
        this.icon = CosmeticResources.id("textures/cosmetic/melee/slot/" + var1 + ".png");
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    private static List<MeleeSkin.Variant> priv_obs(JsonObject var0) {
        JsonArray jsonarray = var0.getAsJsonArray("variants");
        if (jsonarray != null && !jsonarray.isEmpty()) {
            ArrayList arraylist = new ArrayList(jsonarray.size());

            for (JsonElement jsonelement : jsonarray) {
                JsonObject jsonobject = jsonelement.getAsJsonObject();
                arraylist.add(
                    new MeleeSkin.Variant(jsonobject.has("suffix") ? jsonobject.get("suffix").getAsString() : "", priv_gbs(jsonobject.getAsJsonArray("hidden")))
                );
            }

            return List.copyOf(arraylist);
        } else {
            return List.of(MeleeSkin.Variant.DEFAULT);
        }
    }

    private static List<MeleeSkin> priv_vbs() {
        JsonArray jsonarray = JsonParser.parseString(CosmeticResources.read("cosmetic/melee/index.json")).getAsJsonObject().getAsJsonArray("melee");
        ArrayList arraylist = new ArrayList(jsonarray.size());

        for (JsonElement jsonelement : jsonarray) {
            JsonObject jsonobject = jsonelement.getAsJsonObject();
            String s = jsonobject.get("key").getAsString();
            arraylist.add(
                new MeleeSkin(
                    s,
                    jsonobject.has("model") ? jsonobject.get("model").getAsString() : s,
                    jsonobject.has("name") ? jsonobject.get("name").getAsString() : s,
                    priv_obs(jsonobject),
                    priv_gbs(jsonobject.getAsJsonArray("holyBones"))
                )
            );
        }

        return List.copyOf(arraylist);
    }

    private static List<String> priv_gbs(JsonArray var0) {
        if (var0 == null) {
            return List.of();
        } else {
            ArrayList arraylist = new ArrayList(var0.size());

            for (JsonElement jsonelement : var0) {
                arraylist.add(jsonelement.getAsString());
            }

            return List.copyOf(arraylist);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Variant(String suffix, List<String> hiddenBones) {
        public static final MeleeSkin.Variant DEFAULT = new MeleeSkin.Variant("", List.of());
    }
}
