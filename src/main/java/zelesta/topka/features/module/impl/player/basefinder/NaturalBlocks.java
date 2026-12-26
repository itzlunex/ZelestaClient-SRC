package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos.Mutable;

@Environment(EnvType.CLIENT)
public final class NaturalBlocks {
    private NaturalBlocks() {
    }

    public static boolean loadedAround(World world, BlockPos pos) {
        return world.isChunkLoaded(pos.getX() - 7 >> 4, pos.getZ() - 7 >> 4)
            && world.isChunkLoaded(pos.getX() + 7 >> 4, pos.getZ() - 7 >> 4)
            && world.isChunkLoaded(pos.getX() - 7 >> 4, pos.getZ() + 7 >> 4)
            && world.isChunkLoaded(pos.getX() + 7 >> 4, pos.getZ() + 7 >> 4);
    }

    private static boolean isDungeon(World world, Mutable mutable, int x, int y, int z) {
        int i = 0;
        int j = 0;

        for (int k = -2; k <= 2; k++) {
            for (int l = -2; l <= 2; l++) {
                String s = blockPath(world, mutable, x + l, y - 1, z + k);
                i += s.equals("mossy_cobblestone") ? 1 : 0;
                j += s.equals("cobblestone") ? 1 : 0;
            }
        }

        if (i >= 5 && i + j >= 11) {
            return true;
        } else {
            int j2 = 0;

            for (int k2 = 0; k2 < 4; k2++) {
                boolean flag = false;

                for (int i1 = 3; i1 <= 4; i1++) {
                    int j1 = 0;

                    for (int k1 = 0; k1 < 15; k1++) {
                        int l1 = k1 % 5 - 2;
                        int i2 = k2 % 2 == 0 ? i1 : -i1;
                        String s1 = blockPath(world, mutable, k2 < 2 ? x + i2 : x + l1, y + k1 / 5, k2 < 2 ? z + l1 : z + i2);
                        j1 += !s1.equals("cobblestone") && !s1.equals("mossy_cobblestone") ? 0 : 1;
                    }

                    flag |= j1 >= 9;
                }

                j2 += flag ? 1 : 0;
            }

            if (j2 < 3 && j2 != 0) {
                int l2 = 0;

                for (int i3 = 0; i3 < 75; i3++) {
                    l2 += blockPath(world, mutable, x + i3 % 5 - 2, y + i3 / 25, z + i3 / 5 % 5 - 2).equals("cave_air") ? 1 : 0;
                }

                return i >= 3 && i >= j || j2 == 2 && l2 >= 45;
            } else {
                return j2 > 0;
            }
        }
    }

    private static int countMineshaftBlocks(World world, Mutable mutable, int x, int y, int z, boolean var5) {
        int i = 0;

        for (int j = -1; j <= 2; j++) {
            for (int k = -5; k <= 5; k++) {
                for (int l = -5; l <= 5; l++) {
                    String s = blockPath(world, mutable, x + l, y + j, z + k);
                    boolean flag = s.equals("cobweb") || var5 && (s.equals("rail") || s.endsWith("_planks") || s.endsWith("_fence"));
                    i += flag ? 1 : 0;
                }
            }
        }

        return i;
    }

    private static String blockPath(World world, Mutable mutable, int var2, int var3, int var4) {
        return Registries.BLOCK.getId(world.getBlockState(mutable.set(var2, var3, var4)).getBlock()).getPath();
    }

    private static boolean isStronghold(World world, Mutable mutable, int x, int y, int z) {
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = -3; l <= 3; l++) {
            for (int i1 = -7; i1 <= 7; i1++) {
                for (int j1 = -7; j1 <= 7; j1++) {
                    String s = blockPath(world, mutable, x + j1, y + l, z + i1);
                    i += s.equals("end_portal_frame") ? 1 : 0;
                    if (s.contains("stone_brick") && !s.contains("blackstone")) {
                        j++;
                        k += !s.startsWith("mossy") && !s.startsWith("cracked") && !s.startsWith("infested") ? 0 : 1;
                    }
                }
            }
        }

        return i >= 3 || j >= 24 && k * 6 > j;
    }

    public static boolean natural(World world, String text, BlockPos pos) {
        Mutable mutable = new Mutable();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        return switch (text) {
            case "zombie", "skeleton" -> isDungeon(world, mutable, x, y, z);
            case "spider" -> isDungeon(world, mutable, x, y, z) || y > 50 && countMineshaftBlocks(world, mutable, x, y, z, false) >= 5;
            case "cave_spider" -> countMineshaftBlocks(world, mutable, x, y, z, true) >= 5;
            case "silverfish" -> isStronghold(world, mutable, x, y, z);
            case "" -> isDungeon(world, mutable, x, y, z) || countMineshaftBlocks(world, mutable, x, y, z, false) >= 5 || isStronghold(world, mutable, x, y, z);
            default -> false;
        };
    }
}
