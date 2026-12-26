package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "HitBox Expander",
    desc = "Expands target hitboxes",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class HitBoxExpander extends Module {
    public final NumberSetting expandXZ = new NumberSetting(this, "Expand XZ", 0.2F, 0.0F, 3.0F, 0.05F);
    public final NumberSetting expandY = new NumberSetting(this, "Expand Y", 0.0F, 0.0F, 3.0F, 0.05F);
    public final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);

    public Box expand(LivingEntity living, Box returnValue) {
        if (mc.player != null && living == mc.player) {
            return returnValue;
        } else if (this.expandXZ.getValue() <= 0.0F && this.expandY.getValue() <= 0.0F) {
            return returnValue;
        } else {
            if (this.ignoreFriends.getValue() && living instanceof PlayerEntity player && Client.get().friendManager().isFriend(player.getNameForScoreboard())) {
                return returnValue;
            }

            double halfExpandXZ = (double)this.expandXZ.getValue().floatValue() * 0.5;
            double halfExpandY = (double)this.expandY.getValue().floatValue() * 0.5;
            return returnValue.expand(halfExpandXZ, halfExpandY, halfExpandXZ);
        }
    }

    public static HitBoxExpander get() {
        return Modules.get(HitBoxExpander.class);
    }
}
