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

    public static boolean loadedAround(World var0, BlockPos var1) {
        return var0.isChunkLoaded(var1.getX() - 7 >> 4, var1.getZ() - 7 >> 4)
            && var0.isChunkLoaded(var1.getX() + 7 >> 4, var1.getZ() - 7 >> 4)
            && var0.isChunkLoaded(var1.getX() - 7 >> 4, var1.getZ() + 7 >> 4)
            && var0.isChunkLoaded(var1.getX() + 7 >> 4, var1.getZ() + 7 >> 4);
    }

    private static boolean priv_tmw(World var0, Mutable var1, int var2, int var3, int var4) {
        int i = 0;
        int j = 0;

        for (int k = -2; k <= 2; k++) {
            for (int l = -2; l <= 2; l++) {
                String s = priv_bmw(var0, var1, var2 + l, var3 - 1, var4 + k);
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
                        String s1 = priv_bmw(var0, var1, k2 < 2 ? var2 + i2 : var2 + l1, var3 + k1 / 5, k2 < 2 ? var4 + l1 : var4 + i2);
                        j1 += !s1.equals("cobblestone") && !s1.equals("mossy_cobblestone") ? 0 : 1;
                    }

                    flag |= j1 >= 9;
                }

                j2 += flag ? 1 : 0;
            }

            if (j2 < 3 && j2 != 0) {
                int l2 = 0;

                for (int i3 = 0; i3 < 75; i3++) {
                    l2 += priv_bmw(var0, var1, var2 + i3 % 5 - 2, var3 + i3 / 25, var4 + i3 / 5 % 5 - 2).equals("cave_air") ? 1 : 0;
                }

                return i >= 3 && i >= j || j2 == 2 && l2 >= 45;
            } else {
                return j2 > 0;
            }
        }
    }

    private static int priv_cmw(World var0, Mutable var1, int var2, int var3, int var4, boolean var5) {
        int i = 0;

        for (int j = -1; j <= 2; j++) {
            for (int k = -5; k <= 5; k++) {
                for (int l = -5; l <= 5; l++) {
                    String s = priv_bmw(var0, var1, var2 + l, var3 + j, var4 + k);
                    boolean flag = s.equals("cobweb") || var5 && (s.equals("rail") || s.endsWith("_planks") || s.endsWith("_fence"));
                    i += flag ? 1 : 0;
                }
            }
        }

        return i;
    }

    private static String priv_bmw(World var0, Mutable var1, int var2, int var3, int var4) {
        return Registries.BLOCK.getId(var0.getBlockState(var1.set(var2, var3, var4)).getBlock()).getPath();
    }

    private static boolean priv_jmw(World var0, Mutable var1, int var2, int var3, int var4) {
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = -3; l <= 3; l++) {
            for (int i1 = -7; i1 <= 7; i1++) {
                for (int j1 = -7; j1 <= 7; j1++) {
                    String s = priv_bmw(var0, var1, var2 + j1, var3 + l, var4 + i1);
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

    public static boolean natural(World var0, String var1, BlockPos var2) {
        Mutable mutable = new Mutable();
        int i = var2.getX();
        int j = var2.getY();
        int k = var2.getZ();

        return switch (var1) {
            case "zombie", "skeleton" -> priv_tmw(var0, mutable, i, j, k);
            case "spider" -> priv_tmw(var0, mutable, i, j, k) || j > 50 && priv_cmw(var0, mutable, i, j, k, false) >= 5;
            case "cave_spider" -> priv_cmw(var0, mutable, i, j, k, true) >= 5;
            case "silverfish" -> priv_jmw(var0, mutable, i, j, k);
            case "" -> priv_tmw(var0, mutable, i, j, k) || priv_cmw(var0, mutable, i, j, k, false) >= 5 || priv_jmw(var0, mutable, i, j, k);
            default -> false;
        };
    }
}
