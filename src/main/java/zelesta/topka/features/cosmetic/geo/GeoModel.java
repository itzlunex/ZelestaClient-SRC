package zelesta.topka.features.cosmetic.geo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GeoModel {
    public final List<GeoBone> roots = new ArrayList<>();
    private final List<GeoBone> list = new ArrayList<>();
    private final Map<String, GeoBone> map = new HashMap<>();
    private Map<GeoBone, float[]> map2 = Map.of();

    public void add(GeoBone var1) {
        this.list.add(var1);
        this.map.putIfAbsent(var1.name, var1);
    }

    public void captureBasePose() {
        HashMap hashmap = new HashMap(this.list.size());

        for (GeoBone geobone : this.list) {
            hashmap.put(geobone, geobone.capture());
        }

        this.map2 = hashmap;
    }

    public List<GeoBone> bones() {
        return Collections.unmodifiableList(this.list);
    }

    public GeoBone bone(String var1) {
        return this.map.get(var1);
    }

    public void resetToBasePose() {
        for (Entry entry : this.map2.entrySet()) {
            ((GeoBone)entry.getKey()).restore((float[])entry.getValue());
        }
    }

    public float[] basePose(GeoBone var1) {
        return this.map2.get(var1);
    }
}
