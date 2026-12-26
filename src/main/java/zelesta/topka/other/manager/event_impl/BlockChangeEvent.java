package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public final class BlockChangeEvent extends Event {
    public final BlockPos pos;
    public final BlockState before;
    public final BlockState after;

    public BlockChangeEvent(BlockPos var1, BlockState var2, BlockState var3) {
        this.pos = var1;
        this.before = var2;
        this.after = var3;
    }
}
