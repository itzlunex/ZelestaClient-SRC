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

    public static BlockKinds.Take take(WorldChunk var0) {
        PalettedContainer[] apalettedcontainer = new PalettedContainer[8];
        ChunkSection[] achunksection = var0.getSectionArray();

        for (int i = 0; i < apalettedcontainer.length && i < achunksection.length; i++) {
            apalettedcontainer[i] = achunksection[i].getBlockStateContainer().copy();
        }

        short[] ashort = new short[256];

        for (int j = 0; j < 256; j++) {
            ashort[j] = (short)var0.sampleHeightmap(Type.WORLD_SURFACE, j & 15, j >> 4);
        }

        return new BlockKinds.Take(var0.getPos().x, var0.getPos().z, var0.getBottomY(), apalettedcontainer, ashort);
    }

    public static int surface(WorldChunk var0, int var1, int var2) {
        int i = var0.sampleHeightmap(Type.WORLD_SURFACE, var1, var2);
        Mutable mutable = new Mutable();

        for (int j = 0; j < 80 && i > var0.getBottomY(); i--) {
            BlockState blockstate = var0.getBlockState(
                mutable.set((var0.getPos().x << 4) + var1, i, (var0.getPos().z << 4) + var2)
            );
            if (!blockstate.isAir()
                && blockstate.getFluidState().isEmpty()
                && !blockstate.isIn(BlockTags.LEAVES)
                && !blockstate.isIn(BlockTags.LOGS)
                && !blockstate.isOf(Blocks.SNOW)
                && !blockstate.isOf(Blocks.ICE)
                && !blockstate.isIn(BlockTags.REPLACEABLE)
                && !blockstate.isIn(BlockTags.FLOWERS)
                && !blockstate.isIn(BlockTags.SAPLINGS)) {
                return !blockstate.isIn(BlockTags.BASE_STONE_OVERWORLD)
                        && !blockstate.isIn(BlockTags.DIRT)
                        && !blockstate.isIn(BlockTags.SAND)
                        && !blockstate.isIn(BlockTags.TERRACOTTA)
                        && !blockstate.isOf(Blocks.GRAVEL)
                        && !blockstate.isOf(Blocks.SANDSTONE)
                        && !blockstate.isOf(Blocks.RED_SANDSTONE)
                        && !blockstate.isOf(Blocks.SNOW_BLOCK)
                        && !blockstate.isOf(Blocks.CALCITE)
                        && !blockstate.isOf(Blocks.CLAY)
                        && !blockstate.isOf(Blocks.PACKED_ICE)
                    ? Integer.MIN_VALUE
                    : i + 1;
            }

            j++;
        }

        return Integer.MIN_VALUE;
    }

    public static byte kindOf(BlockState var0) {
        if (var0.isAir()) {
            return (byte)(var0.isOf(Blocks.CAVE_AIR) ? 9 : 1);
        } else {
            int i;
            if (!var0.getFluidState().isIn(FluidTags.LAVA) && !var0.isOf(Blocks.LAVA)) {
                boolean flag;
                try {
                    flag = var0.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty();
                } catch (RuntimeException var4) {
                    flag = false;
                }

                i = !flag ? 0 : (var0.getFluidState().isEmpty() ? 1 : 2);
            } else {
                i = 3;
            }

            String s = Registries.BLOCK.getId(var0.getBlock()).getPath();
            if (s.equals("cobweb")) {
                i = (byte)(i | 12);
            } else if (s.equals("rail")
                || s.equals("oak_fence")
                || s.equals("dark_oak_fence")
                || s.endsWith("chain")
                || s.equals("oak_planks")
                || s.equals("dark_oak_planks")
                || s.equals("oak_log")
                || s.equals("dark_oak_log")) {
                i = (byte)(i | 4);
            } else if (priv_enl(s)) {
                i = (byte)(i | 8);
            }

            return (byte)i;
        }
    }

    private static boolean priv_enl(String var0) {
        return var0.startsWith("sculk")
            || var0.contains("stone_brick")
            || var0.equals("iron_bars")
            || var0.equals("spawner")
            || var0.equals("mossy_cobblestone")
            || var0.contains("tuff_brick")
            || var0.startsWith("polished_tuff")
            || var0.startsWith("chiseled_tuff")
            || var0.startsWith("waxed_")
            || var0.equals("trial_spawner")
            || var0.equals("vault")
            || var0.contains("deepslate_tile")
            || var0.contains("deepslate_brick")
            || var0.startsWith("polished_deepslate")
            || var0.equals("reinforced_deepslate")
            || var0.contains("amethyst")
            || var0.equals("calcite")
            || var0.equals("smooth_basalt");
    }

    private static boolean priv_xnl(PalettedContainer<BlockState> var0) {
        return var0 == null || !var0.hasAny(var0x -> !var0x.isAir());
    }

    public static int blank(WorldChunk var0) {
        ChunkSection[] achunksection = var0.getSectionArray();
        int i = 0;

        for (int j = 0; j < 8; j++) {
            if (j >= achunksection.length || priv_xnl(achunksection[j].getBlockStateContainer())) {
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

        public CaveLabels read(BlockKinds.Take var1, CaveLabels var2) {
            CaveLabels cavelabels = new CaveLabels(var1.cx, var1.cz, var1.base, true);

            for (int i = 0; i < 256; i++) {
                cavelabels.cover[i] = (byte)Math.clamp((long)(var1.surface[i] - var1.base - 4), 0, 127);
            }

            for (int j = 0; j < 8; j++) {
                PalettedContainer palettedcontainer = var1.sections[j];
                if (BlockKinds.priv_xnl(palettedcontainer)) {
                    this.priv_aank(cavelabels, var2, j);
                } else {
                    this.priv_bbnk(cavelabels, palettedcontainer, j << 4);
                }
            }

            return cavelabels;
        }

        private void priv_aank(CaveLabels var1, CaveLabels var2, int var3) {
            int i = var3 >> 2;
            long j = 65535L << ((var3 & 3) << 4);
            if (var2 != null && (var2.hidden >> var3 & 1) == 0) {
                for (int l = i; l < 512; l += 2) {
                    var1.air[l] = var1.air[l] | var2.air[l] & j;
                    var1.water[l] = var1.water[l] | var2.water[l] & j;
                    var1.lava[l] = var1.lava[l] | var2.lava[l] & j;
                    var1.shaft[l] = var1.shaft[l] | var2.shaft[l] & j;
                    var1.hall[l] = var1.hall[l] | var2.hall[l] & j;
                }
            } else {
                var1.hidden |= 1 << var3;

                for (int k = i; k < 512; k += 2) {
                    var1.air[k] = var1.air[k] | j;
                }
            }
        }

        private void priv_bbnk(CaveLabels var1, PalettedContainer<BlockState> var2, int var3) {
            int i = var3 >> 6;
            BlockState blockstate = null;
            int j = 0;

            for (int k = 0; k < 16; k++) {
                long l = 1L << var3 + k;

                for (int i1 = 0; i1 < 16; i1++) {
                    for (int j1 = 0; j1 < 16; j1++) {
                        BlockState blockstate1 = (BlockState)var2.get(j1, k, i1);
                        if (blockstate1 != blockstate) {
                            blockstate = blockstate1;
                            j = this.priv_anl(blockstate1);
                        }

                        if (j != 0) {
                            int k1 = ((i1 << 4 | j1) << 1) + i;
                            switch (j & 3) {
                                case 1:
                                    var1.air[k1] = var1.air[k1] | l;
                                    break;
                                case 2:
                                    var1.water[k1] = var1.water[k1] | l;
                                    break;
                                case 3:
                                    var1.lava[k1] = var1.lava[k1] | l;
                            }

                            if ((j & 4) != 0) {
                                var1.shaft[k1] = var1.shaft[k1] | l;
                            }

                            if ((j & 8) != 0) {
                                var1.hall[k1] = var1.hall[k1] | l;
                            }
                        }
                    }
                }
            }
        }

        private byte priv_anl(BlockState var1) {
            byte b0 = this.reference2ByteOpenHashMap.getByte(var1);
            if (b0 < 0) {
                b0 = BlockKinds.kindOf(var1);
                this.reference2ByteOpenHashMap.put(var1, b0);
            }

            return b0;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Take(int cx, int cz, int base, PalettedContainer<BlockState>[] sections, short[] surface) {
    }
}
