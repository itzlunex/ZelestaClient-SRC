package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.GlassBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;

@ModuleInfo(
    name = "No Delay",
    category = Category.PLAYER,
    desc = "Removes action delays"
)
@Environment(EnvType.CLIENT)
public class NoDelay extends Module {
    public final BooleanSetting jump = new BooleanSetting(this, "Jump", true);
    private final BooleanSetting xpBottle = new BooleanSetting(this, "XP bottle", true);
    public final BooleanSetting attack = new BooleanSetting(this, "Attack", false);
    public final BooleanSetting blockBreak = new BooleanSetting(this, "Block break", true);
    private final BooleanSetting crystal = new BooleanSetting(this, "Crystal", false);
    private final BooleanSetting blockPlace = new BooleanSetting(this, "Block place", false);
    private final BooleanSetting bottles = new BooleanSetting(this, "Bottles", false);
    private final BooleanSetting rightClick = new BooleanSetting(this, "Right click", false);

    private boolean priv_vgr(Item var1) {
        return var1 == Items.EXPERIENCE_BOTTLE && this.xpBottle.getValue()
            || var1 == Items.END_CRYSTAL && this.crystal.getValue()
            || var1 instanceof BlockItem && this.blockPlace.getValue()
            || var1 instanceof GlassBottleItem && this.bottles.getValue();
    }

    public static NoDelay get() {
        return Modules.get(NoDelay.class);
    }

    public boolean skipsUseDelay(ClientPlayerEntity var1) {
        return this.isEnabled()
            && (this.rightClick.getValue() || this.priv_vgr(var1.getMainHandStack().getItem()) || this.priv_vgr(var1.getOffHandStack().getItem()));
    }
}
