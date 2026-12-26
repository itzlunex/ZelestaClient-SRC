package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.HoldMyItems;
import zelesta.topka.features.module.impl.render.ViewModel;

@Environment(EnvType.CLIENT)
public interface ItemPose {
    void resetPose(Arm var1);

    Module poseModule();

    NumberSetting poseScale(Arm var1);

    NumberSetting poseX(Arm var1);

    NumberSetting poseY(Arm var1);

    static ItemPose active() {
        ViewModel viewmodel = ViewModel.get();
        if (viewmodel != null && viewmodel.isEnabled()) {
            return viewmodel;
        } else {
            HoldMyItems holdmyitems = HoldMyItems.get();
            return holdmyitems != null && holdmyitems.isEnabled() ? holdmyitems : null;
        }
    }

    default float poseXDirection(Arm var1) {
        return 1.0F;
    }
}
