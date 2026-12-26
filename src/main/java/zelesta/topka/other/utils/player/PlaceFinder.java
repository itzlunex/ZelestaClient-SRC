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

    public static BlockHitResult find(BlockPos pos, String text, float blockInteractionRange, float blockInteractionRange2, Predicate<BlockPos> predicate) {
        Vec3d eyePos = mc.player.getEyePos();
        if (text.equalsIgnoreCase("AirPlace")) {
            return raycastBlock(pos, eyePos, blockInteractionRange);
        } else {
            boolean flag = text.equalsIgnoreCase("GRIM");
            boolean flag1 = flag || text.equalsIgnoreCase("Strict");

            for (Direction direction : DIRECTIONS) {
                BlockPos pos2 = pos.offset(direction.getOpposite());
                if (!mc.world.getBlockState(pos2).isReplaceable() || predicate.test(pos2)) {
                    if (flag1) {
                        List list = visibleFaces(pos2, eyePos);
                        if (list.isEmpty()) {
                            return null;
                        }

                        if (!list.contains(direction)) {
                            continue;
                        }
                    }

                    Vec3d vec = facePoint(direction, pos2, eyePos, blockInteractionRange, blockInteractionRange2, flag);
                    if (vec != null) {
                        return new BlockHitResult(vec, direction, pos2, false);
                    }
                }
            }

            return null;
        }
    }

    private static boolean canSeePoint(Vec3d vec, BlockPos pos, Vec3d eyePos, float blockInteractionRange, float blockInteractionRange2) {
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        double squaredDistance = eyePos.squaredDistanceTo(vec);
        return hit.getType() == Type.BLOCK && !hit.getBlockPos().equals(pos) && squaredDistance > (double)(blockInteractionRange2 * blockInteractionRange2)
            ? true
            : squaredDistance > (double)(blockInteractionRange * blockInteractionRange);
    }

    private static BlockHitResult raycastBlock(BlockPos pos, Vec3d eyePos, float blockInteractionRange) {
        BlockHitResult hit = VoxelShapes.fullCube().raycast(eyePos, pos.toCenterPos(), pos);
        return hit != null && !(eyePos.squaredDistanceTo(hit.getPos()) > (double)(blockInteractionRange * blockInteractionRange)) ? hit : null;
    }

    private static Vec3d facePoint(Direction direction, BlockPos pos, Vec3d eyePos, float blockInteractionRange, float blockInteractionRange2, boolean var5) {
        double d0 = switch (direction) {
            case DOWN, WEST, NORTH -> 0.0;
            default -> 1.0;
        };
        ArrayList<Vec3d> list = new ArrayList<>();

        for (double d1 = 0.15; d1 < 0.85; d1 += 0.1) {
            for (double d2 = 0.15; d2 < 0.85; d2 += 0.1) {
                Vec3d vec = switch (direction.getAxis()) {
                    case X -> new Vec3d((double)pos.getX() + d0, (double)pos.getY() + d1, (double)pos.getZ() + d2);
                    case Y -> new Vec3d((double)pos.getX() + d1, (double)pos.getY() + d0, (double)pos.getZ() + d2);
                    case Z -> new Vec3d((double)pos.getX() + d1, (double)pos.getY() + d2, (double)pos.getZ() + d0);
                    default -> throw new MatchException(null, null);
                };
                if (!canSeePoint(vec, pos, eyePos, blockInteractionRange, blockInteractionRange2)) {
                    list.add(vec);
                }
            }
        }

        if (list.isEmpty()) {
            return null;
        } else if (var5) {
            return list.get(ThreadLocalRandom.current().nextInt(list.size()));
        } else {
            Vec3d vec = list.get(0);

            for (Vec3d vec2 : list) {
                if (eyePos.squaredDistanceTo(vec2) < eyePos.squaredDistanceTo(vec)) {
                    vec = vec2;
                }
            }

            return vec;
        }
    }

    private static List<Direction> visibleFaces(BlockPos pos, Vec3d eyePos) {
        Vec3d vec = pos.toCenterPos();
        ArrayList list = new ArrayList();
        if (eyePos.x - (vec.x + 0.5) > 0.0 && isReplaceable(pos.east())) {
            list.add(Direction.EAST);
        }

        if (eyePos.x - (vec.x - 0.5) < 0.0 && isReplaceable(pos.west())) {
            list.add(Direction.WEST);
        }

        if (eyePos.z - (vec.z + 0.5) > 0.0 && isReplaceable(pos.south())) {
            list.add(Direction.SOUTH);
        }

        if (eyePos.z - (vec.z - 0.5) < 0.0 && isReplaceable(pos.north())) {
            list.add(Direction.NORTH);
        }

        if (eyePos.y - (vec.y + 0.5) > 0.0 && isReplaceable(pos.up())) {
            list.add(Direction.UP);
        }

        if (eyePos.y - (vec.y - 0.5) < 0.0 && isReplaceable(pos.down())) {
            list.add(Direction.DOWN);
        }

        return list;
    }

    private static boolean isReplaceable(BlockPos pos) {
        return mc.world.getBlockState(pos).isReplaceable();
    }
}
