package zelesta.topka.features.cosmetic.melee;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.cosmetic.CosmeticResources;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoParser;

@Environment(EnvType.CLIENT)
public final class MeleeModels {
    private static final Map<String, MeleeModel> MAP = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<GeoModel>> MAP_2 = new ConcurrentHashMap<>();
    private static final Set<String> SET = ConcurrentHashMap.newKeySet();
    private static final Set<String> SET_2 = ConcurrentHashMap.newKeySet();

    private MeleeModels() {
    }

    public static MeleeModel get(MeleeSkin meleeSkin) {
        if (meleeSkin == null) {
            return null;
        } else {
            MeleeModel meleeModel = MAP.get(meleeSkin.geometryKey);
            if (meleeModel == null) {
                preload(meleeSkin);
            }

            return meleeModel;
        }
    }

    public static GeoModel preview(MeleeSkin meleeSkin) {
        CompletableFuture ifAbsent = MAP_2.computeIfAbsent(
            meleeSkin.geometryKey,
            text -> CompletableFuture.<GeoModel>supplyAsync(() -> GeoParser.parse(CosmeticResources.read("cosmetic/melee/" + text + ".geo.json")))
                    .exceptionally(throwable -> {
                        CosmeticResources.LOGGER.warn("Failed to load melee preview model {}", text, throwable);
                        return null;
                    })
        );
        return ifAbsent.isDone() ? (GeoModel)ifAbsent.join() : null;
    }

    private static void loadModel(MeleeSkin meleeSkin) {
        String s = "cosmetic/melee/" + meleeSkin.geometryKey;

        try {
            MAP.put(meleeSkin.geometryKey, MeleeModel.bake(GeoParser.parse(CosmeticResources.read(s + ".geo.json")), CosmeticResources.read(s + ".anim.json")));
        } catch (RuntimeException runtimeException) {
            SET_2.add(meleeSkin.geometryKey);
            CosmeticResources.LOGGER.warn("Failed to load melee skin model {}", meleeSkin.geometryKey, runtimeException);
        } finally {
            SET.remove(meleeSkin.geometryKey);
        }
    }

    public static void preload(MeleeSkin meleeSkin) {
        if (!MAP.containsKey(meleeSkin.geometryKey) && !SET_2.contains(meleeSkin.geometryKey) && SET.add(meleeSkin.geometryKey)) {
            Thread thread = new Thread(() -> loadModel(meleeSkin), "zelesta-melee-loader");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void retainOnly(MeleeSkin meleeSkin) {
        MAP.keySet().removeIf(text -> meleeSkin == null || !text.equals(meleeSkin.geometryKey));
    }
}
