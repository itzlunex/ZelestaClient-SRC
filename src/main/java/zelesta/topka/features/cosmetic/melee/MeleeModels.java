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

    public static MeleeModel get(MeleeSkin var0) {
        if (var0 == null) {
            return null;
        } else {
            MeleeModel meleemodel = MAP.get(var0.geometryKey);
            if (meleemodel == null) {
                preload(var0);
            }

            return meleemodel;
        }
    }

    public static GeoModel preview(MeleeSkin var0) {
        CompletableFuture completablefuture = MAP_2.computeIfAbsent(
            var0.geometryKey,
            var0x -> CompletableFuture.<GeoModel>supplyAsync(() -> GeoParser.parse(CosmeticResources.read("cosmetic/melee/" + var0x + ".geo.json")))
                    .exceptionally(var1x -> {
                        CosmeticResources.LOGGER.warn("Failed to load melee preview model {}", var0x, var1x);
                        return null;
                    })
        );
        return completablefuture.isDone() ? (GeoModel)completablefuture.join() : null;
    }

    private static void priv_bbr(MeleeSkin var0) {
        String s = "cosmetic/melee/" + var0.geometryKey;

        try {
            MAP.put(var0.geometryKey, MeleeModel.bake(GeoParser.parse(CosmeticResources.read(s + ".geo.json")), CosmeticResources.read(s + ".anim.json")));
        } catch (RuntimeException var6) {
            SET_2.add(var0.geometryKey);
            CosmeticResources.LOGGER.warn("Failed to load melee skin model {}", var0.geometryKey, var6);
        } finally {
            SET.remove(var0.geometryKey);
        }
    }

    public static void preload(MeleeSkin var0) {
        if (!MAP.containsKey(var0.geometryKey) && !SET_2.contains(var0.geometryKey) && SET.add(var0.geometryKey)) {
            Thread thread = new Thread(() -> priv_bbr(var0), "zelesta-melee-loader");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void retainOnly(MeleeSkin var0) {
        MAP.keySet().removeIf(var1 -> var0 == null || !var1.equals(var0.geometryKey));
    }
}
