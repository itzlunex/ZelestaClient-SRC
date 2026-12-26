package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.ProgressScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({ProgressScreen.class})
public interface ProgressScreenAccessor {
    @Accessor("title")
    Text zelesta$getProgressTitle();

    @Accessor("task")
    Text zelesta$getTask();

    @Accessor("progress")
    int zelesta$getProgress();
}
