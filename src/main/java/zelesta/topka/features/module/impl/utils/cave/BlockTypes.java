package zelesta.topka.features.module.impl.utils.cave;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.PaleMossCarpetBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.Direction.Axis;
import zelesta.topka.features.module.impl.player.basefinder.BaseKind;

@Environment(EnvType.CLIENT)
public final class BlockTypes {
    public static final byte AIR = 0;
    public static final byte SOLID = 1;
    public static final byte HARD = 2;
    public static final byte FALLING = 3;
    public static final byte THIN = 4;
    public static final byte SPIKE = 5;
    public static final byte UNBREAKABLE = 6;
    public static final byte KEPT = 7;
    public static final byte WATER = 8;
    public static final byte LAVA = 9;
    public static final byte WEB = 10;
    private static final Set<Block> SET = Set.of(
        Blocks.POWDER_SNOW, Blocks.SWEET_BERRY_BUSH, Blocks.LILY_PAD, Blocks.BIG_DRIPLEAF, Blocks.CACTUS
    );
    private static final double DOUBLE_VALUE = 0.24;
    private static BlockTypes blockTypes;
    public final byte[] space;
    public final byte[] evidence;

    private BlockTypes() {
        int stateIdCount = Block.STATE_IDS.size();
        this.space = new byte[stateIdCount];
        this.evidence = new byte[stateIdCount];

        for (int j = 0; j < stateIdCount; j++) {
            BlockState state = (BlockState)Block.STATE_IDS.get(j);
            if (state != null) {
                boolean flag = state.isOf(Blocks.DEEPSLATE) && state.get(PillarBlock.AXIS) != Axis.Y;
                String path = Registries.BLOCK.getId(state.getBlock()).getPath();
                BaseKind baseKind = flag ? BaseKind.BUILT : BaseKind.of(path);
                byte b0 = classify(state);
                this.evidence[j] = (byte)baseKind.ordinal();
                this.space[j] = solid(b0) && b0 != 5 && BaseKind.keep(baseKind, path) ? 7 : b0;
            }
        }
    }

    public static BlockTypes get() {
        BlockTypes blockTypes2 = blockTypes;
        if (blockTypes2 == null) {
            blockTypes2 = blockTypes = new BlockTypes();
        }

        return blockTypes2;
    }

    public static byte of(BlockState blockState) {
        return get().space[Block.getRawIdFromState(blockState)];
    }

    public static boolean solid(byte var0) {
        return var0 == 1 || var0 == 2 || var0 == 3 || var0 == 5 || var0 == 6 || var0 == 7;
    }

    private static byte classify(BlockState state) {
        if (state.isAir()) {
            return 0;
        } else if (state.getFluidState().isIn(FluidTags.LAVA)) {
            return 9;
        } else {
            Block block = state.getBlock();
            if (block == Blocks.COBWEB) {
                return 10;
            } else if (!SET.contains(block) && !(block instanceof AbstractFireBlock) && !(block instanceof CampfireBlock)) {
                boolean flag = true;
                boolean flag1 = false;

                try {
                    VoxelShape collisionShape = state.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
                    flag = !collisionShape.isEmpty();
                    double max = flag ? collisionShape.getMax(Axis.Y) : 0.0;
                    flag1 = max > 1.01;
                    if (flag && max < 0.24) {
                        return (byte)(
                            !(block instanceof CarpetBlock)
                                    && !(block instanceof PaleMossCarpetBlock)
                                    && !(block instanceof SnowBlock)
                                    && !(block instanceof AbstractRedstoneGateBlock)
                                ? 4
                                : 0
                        );
                    }
                } catch (RuntimeException runtimeException) {
                    flag = true;
                }

                if (!flag) {
                    return (byte)(state.getFluidState().isEmpty() ? 0 : 8);
                } else if (state.isOf(Blocks.POINTED_DRIPSTONE)) {
                    return 5;
                } else {
                    float hardness = block.getHardness();
                    return !(hardness < 0.0F) && !(hardness >= 40.0F)
                        ? (byte)(flag1 ? 5 : (block instanceof FallingBlock ? 3 : (hardness >= 1.5F && !state.isIn(BlockTags.PICKAXE_MINEABLE) ? 2 : 1)))
                        : 6;
                }
            } else {
                return 4;
            }
        }
    }
}
