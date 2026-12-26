package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.Heightmap.Type;

@Environment(EnvType.CLIENT)
public final class BlockKinds {
    private static final byte FIELD = 0;
    private static final byte FIELD_2 = 1;
    private static final byte FIELD_3 = 2;
    private static final byte FIELD_4 = 3;
    private static final byte FIELD_5 = 4;
    private static final byte FIELD_6 = 8;

    private BlockKinds() {
    }

    public static BlockKinds.Take take(WorldChunk chunk) {
        PalettedContainer[] sections = new PalettedContainer[8];
        ChunkSection[] sectionArray = chunk.getSectionArray();

        for (int i = 0; i < sections.length && i < sectionArray.length; i++) {
            sections[i] = sectionArray[i].getBlockStateContainer().copy();
        }

        short[] surface = new short[256];

        for (int j = 0; j < 256; j++) {
            surface[j] = (short)chunk.sampleHeightmap(Type.WORLD_SURFACE, j & 15, j >> 4);
        }

        return new BlockKinds.Take(chunk.getPos().x, chunk.getPos().z, chunk.getBottomY(), sections, surface);
    }

    public static int surface(WorldChunk chunk, int var1, int var2) {
        int i = chunk.sampleHeightmap(Type.WORLD_SURFACE, var1, var2);
        Mutable mutable = new Mutable();

        for (int j = 0; j < 80 && i > chunk.getBottomY(); i--) {
            BlockState blockState = chunk.getBlockState(
                mutable.set((chunk.getPos().x << 4) + var1, i, (chunk.getPos().z << 4) + var2)
            );
            if (!blockState.isAir()
                && blockState.getFluidState().isEmpty()
                && !blockState.isIn(BlockTags.LEAVES)
                && !blockState.isIn(BlockTags.LOGS)
                && !blockState.isOf(Blocks.SNOW)
                && !blockState.isOf(Blocks.ICE)
                && !blockState.isIn(BlockTags.REPLACEABLE)
                && !blockState.isIn(BlockTags.FLOWERS)
                && !blockState.isIn(BlockTags.SAPLINGS)) {
                return !blockState.isIn(BlockTags.BASE_STONE_OVERWORLD)
                        && !blockState.isIn(BlockTags.DIRT)
                        && !blockState.isIn(BlockTags.SAND)
                        && !blockState.isIn(BlockTags.TERRACOTTA)
                        && !blockState.isOf(Blocks.GRAVEL)
                        && !blockState.isOf(Blocks.SANDSTONE)
                        && !blockState.isOf(Blocks.RED_SANDSTONE)
                        && !blockState.isOf(Blocks.SNOW_BLOCK)
                        && !blockState.isOf(Blocks.CALCITE)
                        && !blockState.isOf(Blocks.CLAY)
                        && !blockState.isOf(Blocks.PACKED_ICE)
                    ? Integer.MIN_VALUE
                    : i + 1;
            }

            j++;
        }

        return Integer.MIN_VALUE;
    }

    public static byte kindOf(BlockState state) {
        if (state.isAir()) {
            return (byte)(state.isOf(Blocks.CAVE_AIR) ? 9 : 1);
        } else {
            int i;
            if (!state.getFluidState().isIn(FluidTags.LAVA) && !state.isOf(Blocks.LAVA)) {
                boolean isEmpty;
                try {
                    isEmpty = state.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty();
                } catch (RuntimeException runtimeException) {
                    isEmpty = false;
                }

                i = !isEmpty ? 0 : (state.getFluidState().isEmpty() ? 1 : 2);
            } else {
                i = 3;
            }

            String path = Registries.BLOCK.getId(state.getBlock()).getPath();
            if (path.equals("cobweb")) {
                i = (byte)(i | 12);
            } else if (path.equals("rail")
                || path.equals("oak_fence")
                || path.equals("dark_oak_fence")
                || path.endsWith("chain")
                || path.equals("oak_planks")
                || path.equals("dark_oak_planks")
                || path.equals("oak_log")
                || path.equals("dark_oak_log")) {
                i = (byte)(i | 4);
            } else if (isStructureBlock(path)) {
                i = (byte)(i | 8);
            }

            return (byte)i;
        }
    }

    private static boolean isStructureBlock(String path) {
        return path.startsWith("sculk")
            || path.contains("stone_brick")
            || path.equals("iron_bars")
            || path.equals("spawner")
            || path.equals("mossy_cobblestone")
            || path.contains("tuff_brick")
            || path.startsWith("polished_tuff")
            || path.startsWith("chiseled_tuff")
            || path.startsWith("waxed_")
            || path.equals("trial_spawner")
            || path.equals("vault")
            || path.contains("deepslate_tile")
            || path.contains("deepslate_brick")
            || path.startsWith("polished_deepslate")
            || path.equals("reinforced_deepslate")
            || path.contains("amethyst")
            || path.equals("calcite")
            || path.equals("smooth_basalt");
    }

    private static boolean isEmptySection(PalettedContainer<BlockState> section) {
        return section == null || !section.hasAny(state -> !state.isAir());
    }

    public static int blank(WorldChunk worldChunk) {
        ChunkSection[] sectionArray = worldChunk.getSectionArray();
        int i = 0;

        for (int j = 0; j < 8; j++) {
            if (j >= sectionArray.length || isEmptySection(sectionArray[j].getBlockStateContainer())) {
                i |= 1 << j;
            }
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_pz {
        private final Reference2ByteOpenHashMap<BlockState> reference2ByteOpenHashMap = new Reference2ByteOpenHashMap();

        public Inner_pz() {
            this.reference2ByteOpenHashMap.defaultReturnValue((byte)-1);
        }

        public CaveLabels read(BlockKinds.Take take, CaveLabels caveLabels) {
            CaveLabels caveLabels2 = new CaveLabels(take.cx, take.cz, take.base, true);

            for (int i = 0; i < 256; i++) {
                caveLabels2.cover[i] = (byte)Math.clamp((long)(take.surface[i] - take.base - 4), 0, 127);
            }

            for (int j = 0; j < 8; j++) {
                PalettedContainer section = take.sections[j];
                if (BlockKinds.isEmptySection(section)) {
                    this.applyLayers(caveLabels2, caveLabels, j);
                } else {
                    this.readSection(caveLabels2, section, j << 4);
                }
            }

            return caveLabels2;
        }

        private void applyLayers(CaveLabels caveLabels, CaveLabels caveLabels2, int var3) {
            int i = var3 >> 2;
            long j = 65535L << ((var3 & 3) << 4);
            if (caveLabels2 != null && (caveLabels2.hidden >> var3 & 1) == 0) {
                for (int l = i; l < 512; l += 2) {
                    caveLabels.air[l] = caveLabels.air[l] | caveLabels2.air[l] & j;
                    caveLabels.water[l] = caveLabels.water[l] | caveLabels2.water[l] & j;
                    caveLabels.lava[l] = caveLabels.lava[l] | caveLabels2.lava[l] & j;
                    caveLabels.shaft[l] = caveLabels.shaft[l] | caveLabels2.shaft[l] & j;
                    caveLabels.hall[l] = caveLabels.hall[l] | caveLabels2.hall[l] & j;
                }
            } else {
                caveLabels.hidden |= 1 << var3;

                for (int k = i; k < 512; k += 2) {
                    caveLabels.air[k] = caveLabels.air[k] | j;
                }
            }
        }

        private void readSection(CaveLabels caveLabels, PalettedContainer<BlockState> section, int var3) {
            int i = var3 >> 6;
            BlockState state = null;
            int j = 0;

            for (int k = 0; k < 16; k++) {
                long l = 1L << var3 + k;

                for (int i1 = 0; i1 < 16; i1++) {
                    for (int j1 = 0; j1 < 16; j1++) {
                        BlockState state2 = (BlockState)section.get(j1, k, i1);
                        if (state2 != state) {
                            state = state2;
                            j = this.cachedKindOf(state2);
                        }

                        if (j != 0) {
                            int k1 = ((i1 << 4 | j1) << 1) + i;
                            switch (j & 3) {
                                case 1:
                                    caveLabels.air[k1] = caveLabels.air[k1] | l;
                                    break;
                                case 2:
                                    caveLabels.water[k1] = caveLabels.water[k1] | l;
                                    break;
                                case 3:
                                    caveLabels.lava[k1] = caveLabels.lava[k1] | l;
                            }

                            if ((j & 4) != 0) {
                                caveLabels.shaft[k1] = caveLabels.shaft[k1] | l;
                            }

                            if ((j & 8) != 0) {
                                caveLabels.hall[k1] = caveLabels.hall[k1] | l;
                            }
                        }
                    }
                }
            }
        }

        private byte cachedKindOf(BlockState state) {
            byte b0 = this.reference2ByteOpenHashMap.getByte(state);
            if (b0 < 0) {
                b0 = BlockKinds.kindOf(state);
                this.reference2ByteOpenHashMap.put(state, b0);
            }

            return b0;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Take(int cx, int cz, int base, PalettedContainer<BlockState>[] sections, short[] surface) {
    }
}
