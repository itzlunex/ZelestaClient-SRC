package zelesta.topka.other.utils.render;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.world.BlockRenderView;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.BlockRenderLayers;
import zelesta.topka.features.module.impl.render.WindSway;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dee {
    private static final int INT_VALUE = 254;
    private static final int INT_VALUE_2 = 253;
    private static final int INT_VALUE_3 = 252;
    private static final int INT_VALUE_4 = 0;
    private static final int INT_VALUE_5 = 1;
    private static final int INT_VALUE_6 = 2;
    private static final int INT_VALUE_7 = 3;
    private static final int INT_VALUE_8 = 4;
    private static final int INT_VALUE_9 = 0;
    private static final int INT_VALUE_10 = 1;
    private static final int INT_VALUE_11 = 2;
    private static final Set<Block> SET = Set.of(
        Blocks.SHORT_GRASS,
        Blocks.TALL_GRASS,
        Blocks.FERN,
        Blocks.LARGE_FERN,
        Blocks.DEAD_BUSH,
        Blocks.BUSH,
        Blocks.SHORT_DRY_GRASS,
        Blocks.TALL_DRY_GRASS,
        Blocks.FIREFLY_BUSH,
        Blocks.SUGAR_CANE,
        Blocks.SEAGRASS,
        Blocks.TALL_SEAGRASS,
        Blocks.KELP,
        Blocks.KELP_PLANT,
        Blocks.SWEET_BERRY_BUSH,
        Blocks.NETHER_WART,
        Blocks.CRIMSON_ROOTS,
        Blocks.WARPED_ROOTS,
        Blocks.NETHER_SPROUTS,
        Blocks.TWISTING_VINES,
        Blocks.TWISTING_VINES_PLANT,
        Blocks.SMALL_DRIPLEAF,
        Blocks.MELON_STEM,
        Blocks.PUMPKIN_STEM,
        Blocks.ATTACHED_MELON_STEM,
        Blocks.ATTACHED_PUMPKIN_STEM,
        Blocks.TORCHFLOWER_CROP,
        Blocks.PITCHER_CROP,
        Blocks.PITCHER_PLANT,
        Blocks.SUNFLOWER,
        Blocks.LILAC,
        Blocks.ROSE_BUSH,
        Blocks.PEONY
    );
    private static final Set<Block> SET_2 = Set.of(
        Blocks.WEEPING_VINES,
        Blocks.WEEPING_VINES_PLANT,
        Blocks.CAVE_VINES,
        Blocks.CAVE_VINES_PLANT,
        Blocks.HANGING_ROOTS,
        Blocks.SPORE_BLOSSOM,
        Blocks.PALE_HANGING_MOSS
    );
    private static final Set<Block> SET_3 = Set.of(Blocks.MANGROVE_PROPAGULE, Blocks.CHORUS_FLOWER, Blocks.AZALEA, Blocks.FLOWERING_AZALEA);

    private static int priv_lst(BlockState var0) {
        Block block = var0.getBlock();
        if (SET_3.contains(block)) {
            return 0;
        } else if (var0.isIn(BlockTags.LEAVES)) {
            return 2;
        } else if (block == Blocks.VINE) {
            return 4;
        } else if (SET_2.contains(block)) {
            return 3;
        } else if (SET.contains(block)) {
            return 1;
        } else {
            return !var0.isIn(BlockTags.SMALL_FLOWERS)
                    && !var0.isIn(BlockTags.FLOWERS)
                    && !var0.isIn(BlockTags.CROPS)
                    && !var0.isIn(BlockTags.SAPLINGS)
                ? 0
                : 1;
        }
    }

    private Unnamed_Dee() {
    }

    public static VertexConsumer wrap(VertexConsumer var0, BlockState var1, BlockPos var2, BlockRenderView var3) {
        return wrap(var0, var1, var2, var3, BlockRenderLayers.getBlockLayer(var1));
    }

    public static VertexConsumer wrap(VertexConsumer var0, BlockState var1, BlockPos var2, BlockRenderView var3, BlockRenderLayer var4) {
        if (!WindSway.tagging() || var0 == null || var1 == null) {
            return var0;
        } else if (var4 != BlockRenderLayer.SOLID && var4 != BlockRenderLayer.CUTOUT) {
            return var0;
        } else {
            int i = priv_lst(var1);
            if (i == 0) {
                return var0;
            } else {
                float f = (float)(var2.getY() & 15);

                return switch (i) {
                    case 1 -> new Unnamed_Dee.Inner_hh(var0, 254, priv_lst(var3.getBlockState(var2.down())) != 1 ? 1 : 0, f);
                    case 2 -> new Unnamed_Dee.Inner_hh(var0, 253, 0, f);
                    default -> new Unnamed_Dee.Inner_hh(var0, 254, priv_lst(var3.getBlockState(var2.up())) != 3 ? 2 : 0, f);
                    case 4 -> new Unnamed_Dee.Inner_hh(var0, 252, 0, f);
                };
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hh implements VertexConsumer {
        private final VertexConsumer vertexConsumer;
        private final int intValue;
        private final int intValue2;
        private final float floatValue;
        private boolean flag;

        public Inner_hh(VertexConsumer var1, int var2, int var3, float var4) {
            this.vertexConsumer = var1;
            this.intValue = var2;
            this.intValue2 = var3;
            this.floatValue = var4;
        }

        public VertexConsumer normal(float var1, float var2, float var3) {
            this.vertexConsumer.normal(var1, var2, var3);
            return this;
        }

        public VertexConsumer vertex(float var1, float var2, float var3) {
            float f = var2 - this.floatValue;

            this.flag = switch (this.intValue2) {
                case 1 -> f >= 0.5F;
                case 2 -> f <= 0.5F;
                default -> true;
            };
            this.vertexConsumer.vertex(var1, var2, var3);
            return this;
        }

        public VertexConsumer overlay(int var1, int var2) {
            this.vertexConsumer.overlay(var1, var2);
            return this;
        }

        public VertexConsumer lineWidth(float var1) {
            this.vertexConsumer.lineWidth(var1);
            return this;
        }

        public VertexConsumer light(int var1, int var2) {
            this.vertexConsumer.light(var1, var2);
            return this;
        }

        public VertexConsumer color(int var1, int var2, int var3, int var4) {
            this.vertexConsumer.color(var1, var2, var3, this.flag ? this.intValue : var4);
            return this;
        }

        public VertexConsumer texture(float var1, float var2) {
            this.vertexConsumer.texture(var1, var2);
            return this;
        }

        public VertexConsumer color(int var1) {
            this.vertexConsumer.color(this.flag ? var1 & 16777215 | this.intValue << 24 : var1);
            return this;
        }
    }
}
