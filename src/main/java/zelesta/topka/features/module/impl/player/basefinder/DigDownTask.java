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
    private Direction direction = Direction.SOUTH;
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

    public void to(ClientPlayerEntity var1, Supplies var2, int var3, int var4, int var5, int var6) {
        this.priv_ugv(var1, var3, var4, var5, var6, false);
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

    public void tick(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4) {
        this.intValue10++;
        if (this.state == DigDownTask.Mode_qw.WORKING && var1.world != null && var1.interactionManager != null) {
            BlockPos blockpos = var2.getBlockPos();
            int i = this.intValue2 - blockpos.getY();
            boolean flagx = Math.abs(i) <= (this.flag ? 0 : 1);
            double d0 = Math.hypot((double)this.intValue + 0.5 - var2.getX(), (double)this.intValue3 + 0.5 - var2.getZ());
            if (this.flag ? blockpos.getY() > this.intValue2 + 1 || !var2.isOnGround() : !(d0 <= (double)this.intValue4) || Math.abs(i) > 1) {
                if (this.blockPos != null || this.priv_ogv(var1.world, var2, blockpos, i)) {
                    if (this.intValue5++ > 120 + (int)var3.digTicks(var2) * 4) {
                        this.priv_vgv("it took too long");
                    } else {
                        this.priv_wgv(var1.world);
                        if (this.state != DigDownTask.Mode_qw.STUCK) {
                            for (BlockPos blockpos1 : this.list) {
                                BlockState blockstate = var1.world.getBlockState(blockpos1);
                                byte b0 = BlockTypes.of(blockstate);
                                if (b0 != 0) {
                                    this.priv_pgv(var1, var2, var3, var4, blockpos1, b0);
                                    return;
                                }
                            }

                            this.blockPos2 = null;
                            this.intValue6 = 0;
                            BlockPos blockpos2 = this.blockPos;
                            Vec3d vec3d = Vec3d.ofBottomCenter(blockpos2);
                            float f = BotControls.yawTo(var2.getX(), var2.getZ(), vec3d.x, vec3d.z);
                            var4.look(f, 10.0F);
                            boolean flag3 = blockpos2.getY() > blockpos.getY();
                            boolean flag1 = blockpos.equals(blockpos2) || var2.getBlockPos().equals(blockpos2) && var2.isOnGround();
                            if (flag1) {
                                this.blockPos = null;
                                this.list = List.of();
                                this.intValue5 = 0;
                                this.blockPos3 = null;
                            } else {
                                boolean flag2x = var2.isOnGround() && (flag3 || this.flag2 && flagx && var2.horizontalCollision);
                                if (!this.priv_fgv(var1.world, blockpos2)) {
                                    this.priv_vgv("no floor ahead");
                                } else {
                                    var4.walk(var2, f, flag2x, false);
                                    if (!flag3 && var2.isOnGround() && BotControls.offYaw(var2, f) > 50.0F) {
                                        var4.keys(false, false, false, false, false, false);
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                this.state = DigDownTask.Mode_qw.THERE;
                var4.keys(false, false, false, false, false, false);
            }
        } else {
            var4.keys(false, false, false, false, var2.isTouchingWater() && !var2.isOnGround(), false);
        }
    }

    public void down(ClientPlayerEntity var1, Supplies var2, int var3, int var4) {
        this.priv_ugv(var1, var1.getBlockX(), var3, var1.getBlockZ(), var4, true);
    }

    public String why() {
        return this.why;
    }

    public static boolean gravelNearby(ClientWorld var0, BlockPos var1) {
        for (BlockPos blockpos : BlockPos.iterate(var1.add(-1, 0, -1), var1.add(1, 3, 1))) {
            if (BlockTypes.of(var0.getBlockState(blockpos)) == 3) {
                return true;
            }
        }

        return false;
    }

    private void priv_ugv(ClientPlayerEntity var1, int var2, int var3, int var4, int var5, boolean var6) {
        this.stop();
        this.intValue = var2;
        this.intValue2 = var3;
        this.intValue3 = var4;
        this.intValue4 = var5;
        this.flag = var6;
        this.direction = DIRECTIONS[Math.floorMod(Math.round(var1.getYaw() / 90.0F), 4)];
        this.state = DigDownTask.Mode_qw.WORKING;
    }

    private boolean priv_ogv(ClientWorld var1, ClientPlayerEntity var2, BlockPos var3, int var4) {
        int i = this.intValue - var3.getX();
        int j = this.intValue3 - var3.getZ();
        if (!this.flag) {
            int k = Math.abs(i);
            int l = Math.abs(j);
            if (k > l) {
                this.direction = i >= 0 ? Direction.EAST : Direction.WEST;
            } else if (l > k) {
                this.direction = j >= 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }

        int i1 = Integer.compare(var4, 0);
        if (!this.flag && Math.abs(var4) <= 1) {
            i1 = 0;
        }

        if (this.flag && var4 >= 0) {
            i1 = 0;
        }

        BlockPos blockpos1 = var3.offset(this.direction).up(i1);
        ArrayList<BlockPos> arraylist = new ArrayList<>();
        if (i1 > 0) {
            arraylist.add(var3.up(2));
            arraylist.add(blockpos1);
            arraylist.add(blockpos1.up());
        } else if (i1 < 0) {
            arraylist.add(blockpos1.up(2));
            arraylist.add(blockpos1.up());
            arraylist.add(blockpos1);
        } else {
            arraylist.add(blockpos1.up());
            arraylist.add(blockpos1);
        }

        for (BlockPos blockpos : arraylist) {
            String s = this.priv_ggv(var1, blockpos);
            if (s != null) {
                this.priv_vgv(s);
                return false;
            }
        }

        if (!this.priv_fgv(var1, blockpos1) && !var1.getBlockState(blockpos1.down()).isAir()) {
            this.priv_vgv("no floor ahead");
            return false;
        } else {
            this.blockPos = blockpos1;
            this.list = List.copyOf(arraylist);
            this.blockPos2 = null;
            this.intValue6 = 0;
            this.intValue5 = 0;
            this.ahead.clear();
            this.ahead.addAll(arraylist);
            return true;
        }
    }

    public List<BlockPos> ahead() {
        return this.ahead;
    }

    private void priv_vgv(String var1) {
        this.state = DigDownTask.Mode_qw.STUCK;
        this.why = var1;
        this.blockPos = null;
        this.list = List.of();
        this.blockPos2 = null;
    }

    public void hop(boolean var1) {
        this.flag2 = var1;
    }

    private void priv_wgv(ClientWorld var1) {
        if (this.blockPos3 != null && this.intValue10 - this.intValue9 > 1 && this.intValue10 - this.intValue9 < 12) {
            BlockState blockstate = var1.getBlockState(this.blockPos3);
            if (BlockTypes.of(blockstate) != 0 && this.blockPos2 == null) {
                this.intValue8++;
                this.blockPos3 = null;
                if (this.intValue8 >= 3) {
                    this.priv_vgv("protected ground");
                }
            }
        }
    }

    private void priv_pgv(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4, BlockPos var5, byte var6) {
        var4.keys(false, false, false, false, false, false);
        if (var6 == 6) {
            this.priv_vgv("protected ground");
        } else if (var6 == 7) {
            this.priv_vgv("somebody's blocks in the way");
        } else if (var6 != 9 && var6 != 8) {
            String s = this.priv_ggv(var1.world, var5);
            if (s != null && !s.equals("somebody's blocks in the way")) {
                this.priv_vgv(s);
            } else {
                int i = this.map.merge(var5.asLong(), 1, Integer::sum);
                if (i > 560) {
                    this.priv_vgv("gravel keeps falling");
                } else {
                    Vec3d vec3d = var2.getEyePos();
                    Vec3d vec3d1 = Vec3d.ofCenter(var5);
                    if (vec3d.squaredDistanceTo(vec3d1) > 19.360000000000003) {
                        var4.walk(var2, BotControls.yawTo(var2.getX(), var2.getZ(), vec3d1.x, vec3d1.z), false, false);
                    } else if (this.priv_lgv(var1, var2, var3)) {
                        var4.lookAt(var2, vec3d1, false);
                        float f = BotControls.yawTo(vec3d.x, vec3d.z, vec3d1.x, vec3d1.z);
                        double d0 = vec3d1.y - vec3d.y;
                        float f1 = (float)(
                            -Math.toDegrees(Math.atan2(d0, Math.hypot(vec3d1.x - vec3d.x, vec3d1.z - vec3d.z)))
                        );
                        boolean flagx = BotControls.offYaw(var2, f) < 20.0F && Math.abs(MathHelper.wrapDegrees(f1 - var2.getPitch())) < 25.0F;
                        if (!var5.equals(this.blockPos2)) {
                            this.blockPos2 = var5;
                            this.intValue6 = 0;
                            this.intValue7 = (int)var3.digTicks(var2) * 3 + 40;
                        }

                        if (flagx) {
                            Direction directionx = Direction.getFacing(
                                vec3d.x - vec3d1.x, vec3d.y - vec3d1.y, vec3d.z - vec3d1.z
                            );
                            var1.interactionManager.updateBlockBreakingProgress(var5, directionx);
                            var2.swingHand(Hand.MAIN_HAND);
                            this.blockPos3 = var5;
                            this.intValue9 = this.intValue10;
                            if (++this.intValue6 > this.intValue7) {
                                this.intValue8++;
                                this.intValue6 = 0;
                                if (this.intValue8 >= 3) {
                                    this.priv_vgv("protected ground");
                                }
                            }
                        }
                    }
                }
            }
        } else {
            this.priv_vgv(var6 == 9 ? "lava ahead" : "water ahead");
        }
    }

    private String priv_ggv(ClientWorld var1, BlockPos var2) {
        byte b0 = BlockTypes.of(var1.getBlockState(var2));
        if (b0 == 9) {
            return "lava ahead";
        } else if (b0 == 8) {
            return "water ahead";
        } else {
            for (Direction directionx : Direction.values()) {
                byte b1 = BlockTypes.of(var1.getBlockState(var2.offset(directionx)));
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

    private boolean priv_lgv(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3) {
        if (var3.tool == -1) {
            return false;
        } else if (var3.tool < 9) {
            InventoryActions.select(var2, var3.tool);
            return var2.getInventory().getSelectedSlot() == var3.tool;
        } else {
            int i = var3.hotbarRoom(var2);
            if (InventoryActions.toHotbar(var1, var2, var3.tool, i)) {
                InventoryActions.select(var2, i);
            }

            return false;
        }
    }

    private boolean priv_fgv(ClientWorld var1, BlockPos var2) {
        for (int i = 1; i <= 4; i++) {
            byte b0 = BlockTypes.of(var1.getBlockState(var2.down(i)));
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
