package zelesta.topka.features.cosmetic.pat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface PatEntityState {
    int zelesta$getPatEntityId();

    void zelesta$setPatEntityId(int var1);
}
