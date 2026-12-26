package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ChargeDamage {
    private ChargeDamage() {
    }

    public static boolean acceptable(float var0, float var1, float var2, float var3) {
        return var0 <= var1 && var0 < var2 && var2 - var0 >= var3;
    }

    public static float requiredDamage(float var0, float var1, boolean var2, float var3, float var4) {
        return var2 && var1 <= var3 ? Math.min(var0, var4) : var0;
    }

    public static boolean canCharge(int var0, int var1) {
        return var0 >= 0 && var0 < Math.clamp((long)var1, 1, 4);
    }
}
