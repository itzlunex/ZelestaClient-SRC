package zelesta.topka.other.utils.player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class PlaceFinder implements IMinecraft {
    private static final double DOUBLE_VALUE = 0.15;
    private static final double DOUBLE_VALUE_2 = 0.85;
    private static final double DOUBLE_VALUE_3 = 0.1;
    private static final Direction[] DIRECTIONS = new Direction[]{
        Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH
    };

    private PlaceFinder() {
    }

    public static BlockHitResult find(BlockPos var0, String var1, float var2, float var3, Predicate<BlockPos> var4) {
        Vec3d vec3d = mc.player.getEyePos();
        if (var1.equalsIgnoreCase("AirPlace")) {
            return priv_xrg(var0, vec3d, var2);
        } else {
            boolean flag = var1.equalsIgnoreCase("GRIM");
            boolean flag1 = flag || var1.equalsIgnoreCase("Strict");

            for (Direction direction : DIRECTIONS) {
                BlockPos blockpos = var0.offset(direction.getOpposite());
                if (!mc.world.getBlockState(blockpos).isReplaceable() || var4.test(blockpos)) {
                    if (flag1) {
                        List list = priv_erg(blockpos, vec3d);
                        if (list.isEmpty()) {
                            return null;
                        }

                        if (!list.contains(direction)) {
                            continue;
                        }
                    }

                    Vec3d vec3d1 = priv_urg(direction, blockpos, vec3d, var2, var3, flag);
                    if (vec3d1 != null) {
                        return new BlockHitResult(vec3d1, direction, blockpos, false);
                    }
                }
            }

            return null;
        }
    }

    private static boolean priv_vrg(Vec3d var0, BlockPos var1, Vec3d var2, float var3, float var4) {
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var2, var0, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        double d0 = var2.squaredDistanceTo(var0);
        return blockhitresult.getType() == Type.BLOCK && !blockhitresult.getBlockPos().equals(var1) && d0 > (double)(var4 * var4)
            ? true
            : d0 > (double)(var3 * var3);
    }

    private static BlockHitResult priv_xrg(BlockPos var0, Vec3d var1, float var2) {
        BlockHitResult blockhitresult = VoxelShapes.fullCube().raycast(var1, var0.toCenterPos(), var0);
        return blockhitresult != null && !(var1.squaredDistanceTo(blockhitresult.getPos()) > (double)(var2 * var2)) ? blockhitresult : null;
    }

    private static Vec3d priv_urg(Direction var0, BlockPos var1, Vec3d var2, float var3, float var4, boolean var5) {
        double d0 = switch (var0) {
            case DOWN, WEST, NORTH -> 0.0;
            default -> 1.0;
        };
        ArrayList<Vec3d> arraylist = new ArrayList<>();

        for (double d1 = 0.15; d1 < 0.85; d1 += 0.1) {
            for (double d2 = 0.15; d2 < 0.85; d2 += 0.1) {
                Vec3d vec3d = switch (var0.getAxis()) {
                    case X -> new Vec3d((double)var1.getX() + d0, (double)var1.getY() + d1, (double)var1.getZ() + d2);
                    case Y -> new Vec3d((double)var1.getX() + d1, (double)var1.getY() + d0, (double)var1.getZ() + d2);
                    case Z -> new Vec3d((double)var1.getX() + d1, (double)var1.getY() + d2, (double)var1.getZ() + d0);
                    default -> throw new MatchException(null, null);
                };
                if (!priv_vrg(vec3d, var1, var2, var3, var4)) {
                    arraylist.add(vec3d);
                }
            }
        }

        if (arraylist.isEmpty()) {
            return null;
        } else if (var5) {
            return arraylist.get(ThreadLocalRandom.current().nextInt(arraylist.size()));
        } else {
            Vec3d vec3d1 = arraylist.get(0);

            for (Vec3d vec3d2 : arraylist) {
                if (var2.squaredDistanceTo(vec3d2) < var2.squaredDistanceTo(vec3d1)) {
                    vec3d1 = vec3d2;
                }
            }

            return vec3d1;
        }
    }

    private static List<Direction> priv_erg(BlockPos var0, Vec3d var1) {
        Vec3d vec3d = var0.toCenterPos();
        ArrayList arraylist = new ArrayList();
        if (var1.x - (vec3d.x + 0.5) > 0.0 && priv_irg(var0.east())) {
            arraylist.add(Direction.EAST);
        }

        if (var1.x - (vec3d.x - 0.5) < 0.0 && priv_irg(var0.west())) {
            arraylist.add(Direction.WEST);
        }

        if (var1.z - (vec3d.z + 0.5) > 0.0 && priv_irg(var0.south())) {
            arraylist.add(Direction.SOUTH);
        }

        if (var1.z - (vec3d.z - 0.5) < 0.0 && priv_irg(var0.north())) {
            arraylist.add(Direction.NORTH);
        }

        if (var1.y - (vec3d.y + 0.5) > 0.0 && priv_irg(var0.up())) {
            arraylist.add(Direction.UP);
        }

        if (var1.y - (vec3d.y - 0.5) < 0.0 && priv_irg(var0.down())) {
            arraylist.add(Direction.DOWN);
        }

        return arraylist;
    }

    private static boolean priv_irg(BlockPos var0) {
        return mc.world.getBlockState(var0).isReplaceable();
    }
}
