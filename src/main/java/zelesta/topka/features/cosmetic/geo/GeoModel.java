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

    public void add(GeoBone root) {
        this.list.add(root);
        this.map.putIfAbsent(root.name, root);
    }

    public void captureBasePose() {
        HashMap map = new HashMap(this.list.size());

        for (GeoBone geoBone : this.list) {
            map.put(geoBone, geoBone.capture());
        }

        this.map2 = map;
    }

    public List<GeoBone> bones() {
        return Collections.unmodifiableList(this.list);
    }

    public GeoBone bone(String text) {
        return this.map.get(text);
    }

    public void resetToBasePose() {
        for (Entry entry : this.map2.entrySet()) {
            ((GeoBone)entry.getKey()).restore((float[])entry.getValue());
        }
    }

    public float[] basePose(GeoBone root) {
        return this.map2.get(root);
    }
}
