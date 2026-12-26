package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface CosmeticItem {
    CosmeticSlot slot();

    String key();

    String displayName();
}
