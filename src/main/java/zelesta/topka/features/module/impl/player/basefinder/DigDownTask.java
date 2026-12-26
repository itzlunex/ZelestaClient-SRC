package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.features.module.impl.utils.cave.BlockTypes;

@Environment(EnvType.CLIENT)
public final class DigDownTask {
    private static final Direction[] DIRECTIONS = new Direction[]{
        Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST
    };
    private static final double DOUBLE_VALUE = 4.4;
    private static final int INT_VALUE = 14;
    private static final int INT_VALUE_2 = 3;
    private DigDownTask.Mode_qw state = DigDownTask.Mode_qw.IDLE;
    private String why = "";
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private boolean flag;
    private Direction south = Direction.SOUTH;
    private BlockPos blockPos;
    private List<BlockPos> list = List.of();
    private int intValue5;
    private BlockPos blockPos2;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private BlockPos blockPos3;
    private int intValue9;
    private int intValue10;
    private final Map<Long, Integer> map = new HashMap<>();
    private final List<BlockPos> ahead = new ArrayList<>();
    private boolean flag2;

    public boolean working() {
        return this.state == DigDownTask.Mode_qw.WORKING;
    }

    public void to(ClientPlayerEntity player, Supplies supplies, int x, int y, int z, int var6) {
        this.startDigging(player, x, y, z, var6, false);
    }

    public void stop() {
        this.state = DigDownTask.Mode_qw.IDLE;
        this.why = "";
        this.blockPos = null;
        this.list = List.of();
        this.blockPos2 = null;
        this.intValue6 = 0;
        this.intValue5 = 0;
        this.intValue8 = 0;
        this.map.clear();
        this.ahead.clear();
    }

    public DigDownTask.Mode_qw state() {
        return this.state;
    }

    public void tick(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls) {
        this.intValue10++;
        if (this.state == DigDownTask.Mode_qw.WORKING && client.world != null && client.interactionManager != null) {
            BlockPos blockPos = player.getBlockPos();
            int deltaY = this.intValue2 - blockPos.getY();
            boolean flagx = Math.abs(deltaY) <= (this.flag ? 0 : 1);
            double length = Math.hypot((double)this.intValue + 0.5 - player.getX(), (double)this.intValue3 + 0.5 - player.getZ());
            if (this.flag ? blockPos.getY() > this.intValue2 + 1 || !player.isOnGround() : !(length <= (double)this.intValue4) || Math.abs(deltaY) > 1) {
                if (this.blockPos != null || this.chooseNext(client.world, player, blockPos, deltaY)) {
                    if (this.intValue5++ > 120 + (int)supplies.digTicks(player) * 4) {
                        this.markStuck("it took too long");
                    } else {
                        this.checkProtectedGround(client.world);
                        if (this.state != DigDownTask.Mode_qw.STUCK) {
                            for (BlockPos pos : this.list) {
                                BlockState blockState = client.world.getBlockState(pos);
                                byte b0 = BlockTypes.of(blockState);
                                if (b0 != 0) {
                                    this.digBlock(client, player, supplies, botControls, pos, b0);
                                    return;
                                }
                            }

                            this.blockPos2 = null;
                            this.intValue6 = 0;
                            BlockPos pos = this.blockPos;
                            Vec3d vec = Vec3d.ofBottomCenter(pos);
                            float yaw = BotControls.yawTo(player.getX(), player.getZ(), vec.x, vec.z);
                            botControls.look(yaw, 10.0F);
                            boolean flag3 = pos.getY() > blockPos.getY();
                            boolean flag1 = blockPos.equals(pos) || player.getBlockPos().equals(pos) && player.isOnGround();
                            if (flag1) {
                                this.blockPos = null;
                                this.list = List.of();
                                this.intValue5 = 0;
                                this.blockPos3 = null;
                            } else {
                                boolean isTouchingWater = player.isOnGround() && (flag3 || this.flag2 && flagx && player.horizontalCollision);
                                if (!this.hasSafeFloor(client.world, pos)) {
                                    this.markStuck("no floor ahead");
                                } else {
                                    botControls.walk(player, yaw, isTouchingWater, false);
                                    if (!flag3 && player.isOnGround() && BotControls.offYaw(player, yaw) > 50.0F) {
                                        botControls.keys(false, false, false, false, false, false);
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                this.state = DigDownTask.Mode_qw.THERE;
                botControls.keys(false, false, false, false, false, false);
            }
        } else {
            botControls.keys(false, false, false, false, player.isTouchingWater() && !player.isOnGround(), false);
        }
    }

    public void down(ClientPlayerEntity player, Supplies supplies, int y, int var4) {
        this.startDigging(player, player.getBlockX(), y, player.getBlockZ(), var4, true);
    }

    public String why() {
        return this.why;
    }

    public static boolean gravelNearby(ClientWorld world, BlockPos pos) {
        for (BlockPos pos2 : BlockPos.iterate(pos.add(-1, 0, -1), pos.add(1, 3, 1))) {
            if (BlockTypes.of(world.getBlockState(pos2)) == 3) {
                return true;
            }
        }

        return false;
    }

    private void startDigging(ClientPlayerEntity player, int blockX, int y, int blockZ, int var5, boolean var6) {
        this.stop();
        this.intValue = blockX;
        this.intValue2 = y;
        this.intValue3 = blockZ;
        this.intValue4 = var5;
        this.flag = var6;
        this.south = DIRECTIONS[Math.floorMod(Math.round(player.getYaw() / 90.0F), 4)];
        this.state = DigDownTask.Mode_qw.WORKING;
    }

    private boolean chooseNext(ClientWorld world, ClientPlayerEntity player, BlockPos blockPos, int deltaY) {
        int i = this.intValue - blockPos.getX();
        int j = this.intValue3 - blockPos.getZ();
        if (!this.flag) {
            int deltaX = Math.abs(i);
            int deltaZ = Math.abs(j);
            if (deltaX > deltaZ) {
                this.south = i >= 0 ? Direction.EAST : Direction.WEST;
            } else if (deltaZ > deltaX) {
                this.south = j >= 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }

        int i1 = Integer.compare(deltaY, 0);
        if (!this.flag && Math.abs(deltaY) <= 1) {
            i1 = 0;
        }

        if (this.flag && deltaY >= 0) {
            i1 = 0;
        }

        BlockPos pos = blockPos.offset(this.south).up(i1);
        ArrayList<BlockPos> list = new ArrayList<>();
        if (i1 > 0) {
            list.add(blockPos.up(2));
            list.add(pos);
            list.add(pos.up());
        } else if (i1 < 0) {
            list.add(pos.up(2));
            list.add(pos.up());
            list.add(pos);
        } else {
            list.add(pos.up());
            list.add(pos);
        }

        for (BlockPos pos2 : list) {
            String why = this.hazardAt(world, pos2);
            if (why != null) {
                this.markStuck(why);
                return false;
            }
        }

        if (!this.hasSafeFloor(world, pos) && !world.getBlockState(pos.down()).isAir()) {
            this.markStuck("no floor ahead");
            return false;
        } else {
            this.blockPos = pos;
            this.list = List.copyOf(list);
            this.blockPos2 = null;
            this.intValue6 = 0;
            this.intValue5 = 0;
            this.ahead.clear();
            this.ahead.addAll(list);
            return true;
        }
    }

    public List<BlockPos> ahead() {
        return this.ahead;
    }

    private void markStuck(String why) {
        this.state = DigDownTask.Mode_qw.STUCK;
        this.why = why;
        this.blockPos = null;
        this.list = List.of();
        this.blockPos2 = null;
    }

    public void hop(boolean var1) {
        this.flag2 = var1;
    }

    private void checkProtectedGround(ClientWorld world) {
        if (this.blockPos3 != null && this.intValue10 - this.intValue9 > 1 && this.intValue10 - this.intValue9 < 12) {
            BlockState blockState = world.getBlockState(this.blockPos3);
            if (BlockTypes.of(blockState) != 0 && this.blockPos2 == null) {
                this.intValue8++;
                this.blockPos3 = null;
                if (this.intValue8 >= 3) {
                    this.markStuck("protected ground");
                }
            }
        }
    }

    private void digBlock(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls, BlockPos pos, byte var6) {
        botControls.keys(false, false, false, false, false, false);
        if (var6 == 6) {
            this.markStuck("protected ground");
        } else if (var6 == 7) {
            this.markStuck("somebody's blocks in the way");
        } else if (var6 != 9 && var6 != 8) {
            String why = this.hazardAt(client.world, pos);
            if (why != null && !why.equals("somebody's blocks in the way")) {
                this.markStuck(why);
            } else {
                int i = this.map.merge(pos.asLong(), 1, Integer::sum);
                if (i > 560) {
                    this.markStuck("gravel keeps falling");
                } else {
                    Vec3d eyePos = player.getEyePos();
                    Vec3d pos2 = Vec3d.ofCenter(pos);
                    if (eyePos.squaredDistanceTo(pos2) > 19.360000000000003) {
                        botControls.walk(player, BotControls.yawTo(player.getX(), player.getZ(), pos2.x, pos2.z), false, false);
                    } else if (this.equipTool(client, player, supplies)) {
                        botControls.lookAt(player, pos2, false);
                        float angle = BotControls.yawTo(eyePos.x, eyePos.z, pos2.x, pos2.z);
                        double deltaY = pos2.y - eyePos.y;
                        float f1 = (float)(
                            -Math.toDegrees(Math.atan2(deltaY, Math.hypot(pos2.x - eyePos.x, pos2.z - eyePos.z)))
                        );
                        boolean flagx = BotControls.offYaw(player, angle) < 20.0F && Math.abs(MathHelper.wrapDegrees(f1 - player.getPitch())) < 25.0F;
                        if (!pos.equals(this.blockPos2)) {
                            this.blockPos2 = pos;
                            this.intValue6 = 0;
                            this.intValue7 = (int)supplies.digTicks(player) * 3 + 40;
                        }

                        if (flagx) {
                            Direction facing = Direction.getFacing(
                                eyePos.x - pos2.x, eyePos.y - pos2.y, eyePos.z - pos2.z
                            );
                            client.interactionManager.updateBlockBreakingProgress(pos, facing);
                            player.swingHand(Hand.MAIN_HAND);
                            this.blockPos3 = pos;
                            this.intValue9 = this.intValue10;
                            if (++this.intValue6 > this.intValue7) {
                                this.intValue8++;
                                this.intValue6 = 0;
                                if (this.intValue8 >= 3) {
                                    this.markStuck("protected ground");
                                }
                            }
                        }
                    }
                }
            }
        } else {
            this.markStuck(var6 == 9 ? "lava ahead" : "water ahead");
        }
    }

    private String hazardAt(ClientWorld world, BlockPos pos) {
        byte b0 = BlockTypes.of(world.getBlockState(pos));
        if (b0 == 9) {
            return "lava ahead";
        } else if (b0 == 8) {
            return "water ahead";
        } else {
            for (Direction direction : Direction.values()) {
                byte b1 = BlockTypes.of(world.getBlockState(pos.offset(direction)));
                if (b1 == 9) {
                    return "lava ahead";
                }

                if (b1 == 8 && b0 != 0) {
                    return "water ahead";
                }
            }

            if (b0 == 6) {
                return "protected ground";
            } else {
                return b0 == 7 ? "somebody's blocks in the way" : null;
            }
        }
    }

    private boolean equipTool(MinecraftClient client, ClientPlayerEntity player, Supplies supplies) {
        if (supplies.tool == -1) {
            return false;
        } else if (supplies.tool < 9) {
            InventoryActions.select(player, supplies.tool);
            return player.getInventory().getSelectedSlot() == supplies.tool;
        } else {
            int i = supplies.hotbarRoom(player);
            if (InventoryActions.toHotbar(client, player, supplies.tool, i)) {
                InventoryActions.select(player, i);
            }

            return false;
        }
    }

    private boolean hasSafeFloor(ClientWorld world, BlockPos pos) {
        for (int i = 1; i <= 4; i++) {
            byte b0 = BlockTypes.of(world.getBlockState(pos.down(i)));
            if (b0 == 9 || b0 == 8 && i <= 1) {
                return false;
            }

            if (b0 != 0 && b0 != 4) {
                return i <= 3;
            }
        }

        return false;
    }

    public boolean refused() {
        return this.intValue8 >= 3;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_qw {
        IDLE,
        WORKING,
        THERE,
        STUCK;
    }
}
