package zelesta.topka.other.manager.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;

@Environment(EnvType.CLIENT)
public interface InteractItemAccess {
    ActionResult zelesta$interactItemWithRotation(PlayerEntity player, Hand mainHand, Rotation wallRotation);
}
