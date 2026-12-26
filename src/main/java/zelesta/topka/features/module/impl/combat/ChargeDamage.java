package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ChargeDamage {
    private ChargeDamage() {
    }

    public static boolean acceptable(float var0, float maxSelfDamage, float var2, float keepHealth) {
        return var0 <= maxSelfDamage && var0 < var2 && var2 - var0 >= keepHealth;
    }

    public static float requiredDamage(float minDamage, float var1, boolean facePlace, float facePlaceHP, float facePlaceDamage) {
        return facePlace && var1 <= facePlaceHP ? Math.min(minDamage, facePlaceDamage) : minDamage;
    }

    public static boolean canCharge(int var0, int detonateAt) {
        return var0 >= 0 && var0 < Math.clamp((long)detonateAt, 1, 4);
    }
}
