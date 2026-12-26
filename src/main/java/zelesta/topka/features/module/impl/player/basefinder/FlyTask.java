package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.impl.utils.cave.BlockTypes;

@Environment(EnvType.CLIENT)
public final class FlyTask {
    private static final int INT_VALUE = 60;
    private static final int INT_VALUE_2 = 14;
    private static final int INT_VALUE_3 = 60;
    private final AutoTotemTask autoTotemTask = new AutoTotemTask();
    private FlyTask.Mode_rb state = FlyTask.Mode_rb.IDLE;
    private String why = "";
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private double doubleValue4;
    private boolean flag;
    private boolean flag2;
    private double doubleValue5;
    private double doubleValue6;
    private int intValue4;
    private int intValue5;
    private int intValue6 = 1;
    private int intValue7;
    private int intValue8 = 1;
    private BlockPos blockPos;

    public boolean working() {
        return this.state == FlyTask.Mode_rb.WALKING || this.state == FlyTask.Mode_rb.FLYING || this.state == FlyTask.Mode_rb.LANDING;
    }

    public boolean landing() {
        return this.state == FlyTask.Mode_rb.LANDING;
    }

    public double x() {
        return this.doubleValue;
    }

    public void to(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, boolean var4, double var5, double var7, double var9) {
        this.stop(var1);
        this.doubleValue = var5;
        this.doubleValue2 = var7;
        this.doubleValue3 = var9;
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.doubleValue5 = var2.getX();
        this.doubleValue6 = var2.getZ();
        this.intValue4 = 0;
        double d0 = this.left(var2);
        if (var4
            && var3.gliding
            && var3.elytraUses >= 40
            && var3.rockets >= 3
            && d0 > 90.0
            && var1.world != null
            && (var2.isGliding() || var2.isTouchingWater() || openSky(var1.world, var2))) {
            this.state = FlyTask.Mode_rb.FLYING;
            this.doubleValue4 = this.priv_thf(var1.world, var2);
        } else {
            this.state = FlyTask.Mode_rb.WALKING;
        }
    }

    public void stop(MinecraftClient var1) {
        this.autoTotemTask.stop(var1);
        this.state = FlyTask.Mode_rb.IDLE;
        this.why = "";
        this.flag = false;
        this.flag2 = false;
        this.intValue7 = 0;
        this.intValue5 = 0;
    }

    public FlyTask.Mode_rb state() {
        return this.state;
    }

    public double z() {
        return this.doubleValue2;
    }

    public double left(ClientPlayerEntity var1) {
        return Math.hypot(this.doubleValue - var1.getX(), this.doubleValue2 - var1.getZ());
    }

    public void tick(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4) {
        this.intValue++;
        if (var1.world != null && this.working()) {
            if (this.state == FlyTask.Mode_rb.WALKING) {
                this.priv_qhf(var1.world, var2, var4);
            } else {
                this.priv_chf(var1, var2, var3, var4);
            }
        }
    }

    public String why() {
        return this.why;
    }

    private void priv_hhf(String var1) {
        this.state = FlyTask.Mode_rb.FAILED;
        this.why = var1;
    }

    public static boolean openSky(ClientWorld var0, ClientPlayerEntity var1) {
        BlockPos blockpos = var1.getBlockPos().up(2);

        for (int i = 0; i < 28; i++) {
            BlockState blockstate = var0.getBlockState(blockpos.up(i));
            if (!blockstate.getCollisionShape(var0, blockpos.up(i)).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void priv_qhf(ClientWorld var1, ClientPlayerEntity var2, BotControls var3) {
        double d0 = this.left(var2);
        if (d0 <= this.doubleValue3) {
            this.state = FlyTask.Mode_rb.THERE;
            var3.keys(false, false, false, false, false, false);
        } else {
            if (this.intValue - this.intValue4 >= 60) {
                double d1 = Math.hypot(var2.getX() - this.doubleValue5, var2.getZ() - this.doubleValue6);
                this.intValue4 = this.intValue;
                this.doubleValue5 = var2.getX();
                this.doubleValue6 = var2.getZ();
                if (d1 < 2.0) {
                    this.intValue6 = -this.intValue6;
                    this.intValue5 = 30;
                    if (++this.intValue7 > 6) {
                        this.priv_hhf("no way there");
                        return;
                    }
                }
            }

            float f = BotControls.yawTo(var2.getX(), var2.getZ(), this.doubleValue, this.doubleValue2);
            if (this.intValue5 > 0) {
                this.intValue5--;
                f += 75.0F * (float)this.intValue6;
            }

            for (int i = 0; i < 5; i++) {
                BlockPos blockpos = priv_rhf(var2, f, 1.4);
                byte b0 = BlockTypes.of(var1.getBlockState(blockpos.down()));
                byte b1 = BlockTypes.of(var1.getBlockState(blockpos));
                byte b2 = BlockTypes.of(var1.getBlockState(blockpos.down(2)));
                boolean flagx = b1 == 9 || b0 == 9 || b2 == 9 && b0 == 0;
                boolean flag1 = b0 == 0 && b2 == 0 && BlockTypes.of(var1.getBlockState(blockpos.down(3))) == 0;
                if (!flagx && !flag1) {
                    break;
                }

                f += 50.0F * (float)this.intValue6;
            }

            BlockPos blockpos1 = var2.getBlockPos();
            BlockPos blockpos2 = priv_rhf(var2, f, 0.9);
            boolean flag2x = !var1.getBlockState(blockpos2).getCollisionShape(var1, blockpos2).isEmpty();
            boolean flag3 = flag2x
                && var1.getBlockState(blockpos2.up()).getCollisionShape(var1, blockpos2.up()).isEmpty()
                && var1.getBlockState(blockpos1.up(2)).getCollisionShape(var1, blockpos1.up(2)).isEmpty();
            boolean flag4 = var2.isTouchingWater() || var2.isInLava();
            var3.look(f, 6.0F);
            var3.walk(var2, f, flag4 || flag3 && var2.isOnGround() || var2.horizontalCollision && var2.isOnGround(), false);
            if (flag2x && !flag3 && var2.horizontalCollision && this.intValue5 == 0) {
                this.intValue6 = -this.intValue6;
                this.intValue5 = 20;
            }

            if (var2.isTouchingWater() && var1.getFluidState(blockpos1.up()).isIn(FluidTags.WATER)) {
                var3.keys(true, false, false, false, true, false);
            }
        }
    }

    public void pace(String var1) {
        this.intValue8 = var1.equals("Fast") ? 2 : (var1.equals("Save fireworks") ? 0 : 1);
    }

    public boolean flying() {
        return this.state == FlyTask.Mode_rb.FLYING || this.state == FlyTask.Mode_rb.LANDING;
    }

    private double priv_thf(ClientWorld var1, ClientPlayerEntity var2) {
        double d0 = Math.toRadians((double)BotControls.yawTo(var2.getX(), var2.getZ(), this.doubleValue, this.doubleValue2));
        int i = var1.getBottomY();

        for (int j = 0; j <= 12; j++) {
            int k = MathHelper.floor(var2.getX() - Math.sin(d0) * (double)j * 8.0);
            int l = MathHelper.floor(var2.getZ() + Math.cos(d0) * (double)j * 8.0);
            if (var1.getChunkManager().getWorldChunk(k >> 4, l >> 4, false) != null) {
                i = Math.max(i, var1.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, k, l));
            }
        }

        double d1 = (double)(var1.getBottomY() + var1.getHeight() - 8);
        return Math.min(d1, Math.max((double)i + 22.0, var2.getY() + 12.0));
    }

    public void land(ClientPlayerEntity var1) {
        this.state = FlyTask.Mode_rb.LANDING;
        this.doubleValue = var1.getX();
        this.doubleValue2 = var1.getZ();
        this.doubleValue3 = 3.0;
        this.flag = true;
        this.flag2 = var1.isGliding();
    }

    private void priv_khf(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3) {
        if (var1.interactionManager != null) {
            int i = var3.rocketSlot;
            Hand hand = Hand.MAIN_HAND;
            if (i == 40) {
                hand = Hand.OFF_HAND;
            } else {
                if (i >= 9) {
                    InventoryActions.toHotbar(var1, var2, i, var3.hotbarRoom(var2));
                    this.intValue3 = 4;
                    return;
                }

                if (i < 0) {
                    return;
                }

                InventoryActions.select(var2, i);
            }

            if (hand == Hand.MAIN_HAND && var2.getInventory().getSelectedSlot() != i) {
                this.intValue3 = 1;
            } else {
                var1.interactionManager.interactItem(var2, hand);
                var2.swingHand(hand);
                this.intValue3 = 14;
            }
        }
    }

    private double priv_dhf(ClientWorld var1, ClientPlayerEntity var2) {
        BlockHitResult blockhitresult = var1.raycast(
            new RaycastContext(var2.getEntityPos(), var2.getEntityPos().add(0.0, -80.0, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, var2)
        );
        return blockhitresult.getType() == Type.BLOCK ? var2.getY() - blockhitresult.getPos().y : 80.0;
    }

    public static BlockPos dry(ClientWorld var0, int var1, int var2, int var3, boolean var4, SearchedArea var5) {
        for (int b0 = 0; b0 <= var3; b0 += 6) {
            int i = b0 == 0 ? 1 : Math.max(8, b0 / 2);

            for (int j = 0; j < i; j++) {
                double d0 = (Math.PI * 2) * (double)j / (double)i;
                int k = var1 + (int)Math.round(Math.cos(d0) * (double)b0);
                int l = var2 + (int)Math.round(Math.sin(d0) * (double)b0);
                if (var5 == null || var5.contains((double)k, (double)l)) {
                    if (var0.getChunkManager().getWorldChunk(k >> 4, l >> 4, false) == null) {
                        if (b0 == 0) {
                            return new BlockPos(k, 0, l);
                        }
                    } else {
                        int i1 = var0.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, k, l);
                        BlockPos blockpos = new BlockPos(k, i1 - 1, l);
                        if (!var0.getFluidState(blockpos).isIn(FluidTags.WATER)
                            && !var0.getFluidState(blockpos).isIn(FluidTags.LAVA)) {
                            return new BlockPos(k, i1, l);
                        }
                    }
                }
            }

            if (var4) {
                break;
            }
        }

        return null;
    }

    private void priv_jhf(ClientPlayerEntity var1, double var2) {
        if (!(var2 <= this.doubleValue3 + 30.0) && this.state != FlyTask.Mode_rb.LANDING) {
            this.state = FlyTask.Mode_rb.WALKING;
            this.flag2 = false;
            this.flag = false;
            this.intValue = 0;
        } else {
            this.state = FlyTask.Mode_rb.THERE;
        }
    }

    private static BlockPos priv_rhf(ClientPlayerEntity var0, float var1, double var2) {
        double d0 = Math.toRadians((double)var1);
        return BlockPos.ofFloored(var0.getX() - Math.sin(d0) * var2, var0.getY(), var0.getZ() + Math.cos(d0) * var2);
    }

    private void priv_chf(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, BotControls var4) {
        double d0 = this.left(var2);
        float f = BotControls.yawTo(var2.getX(), var2.getZ(), this.doubleValue, this.doubleValue2);
        if (!var2.isGliding()) {
            if (!var2.isOnGround() && !var2.isTouchingWater()) {
                if (this.flag2) {
                    this.priv_jhf(var2, d0);
                } else {
                    var4.look(f, -35.0F);
                    var4.keys(false, false, false, false, false, false);
                    if (++this.intValue2 >= 3 && var2.getVelocity().y < 0.0 && var2.checkGliding()) {
                        var2.networkHandler.sendPacket(new ClientCommandC2SPacket(var2, Mode.START_FALL_FLYING));
                    }

                    if (this.intValue2 > 40) {
                        this.priv_hhf("could not take off");
                    }
                }
            } else if (!this.flag2 && (!this.flag || this.intValue <= 60)) {
                if (!var3.gliding) {
                    this.priv_hhf("no elytra on");
                } else {
                    if (!this.flag2 && !this.flag && this.autoTotemTask.can(var2, var3)) {
                        var4.look(f, -38.0F);
                        var4.keys(false, false, false, false, false, false);
                        if (this.autoTotemTask.tick(var1, var2, var3, this.intValue > 4)) {
                            return;
                        }
                    }

                    if (this.intValue > 180) {
                        this.priv_hhf("could not take off");
                    } else {
                        var4.look(f, -50.0F);
                        var4.keys(false, false, false, false, true, false);
                        this.flag = true;
                        this.intValue2 = 0;
                    }
                }
            } else {
                this.priv_jhf(var2, d0);
            }
        } else {
            this.autoTotemTask.stop(var1);
            this.flag2 = true;
            this.flag = true;
            var4.keys(false, false, false, false, false, false);
            Vec3d vec3d = var2.getVelocity();
            double d1 = vec3d.horizontalLength();
            boolean flagx = this.state == FlyTask.Mode_rb.LANDING || d0 <= this.doubleValue3 + 70.0 || var3.rockets < 1 && d1 < 0.9 || var3.elytraUses < 12;
            if (flagx && this.state == FlyTask.Mode_rb.FLYING && d0 > this.doubleValue3 + 70.0) {
                this.state = FlyTask.Mode_rb.LANDING;
            }

            if (d0 <= this.doubleValue3 + 70.0) {
                this.state = FlyTask.Mode_rb.LANDING;
            }

            double d2 = this.priv_dhf(var1.world, var2);
            float f1;
            if (flagx) {
                double d3 = Math.min(d2, 60.0);
                double d5 = Math.toDegrees(Math.atan2(d3, Math.max(d0, 12.0)));
                f1 = (float)MathHelper.clamp(d5 * 1.3, 6.0, 38.0);
                if (d0 < 14.0 || d2 < 6.0) {
                    f1 = Math.min(f1, 16.0F);
                }
            } else if (var2.getY() < this.doubleValue4 - 4.0) {
                f1 = -34.0F;
            } else if (var2.getY() > this.doubleValue4 + 14.0) {
                f1 = 12.0F;
            } else {
                f1 = -6.0F;
            }

            Vec3d vec3d1 = vec3d.lengthSquared() > 0.04 ? vec3d.normalize() : var2.getRotationVec(1.0F);
            double d4 = Math.min(48.0, 10.0 + vec3d.length() * 14.0);
            BlockHitResult blockhitresult = var1.world
                .raycast(
                    new RaycastContext(
                        var2.getEyePos(), var2.getEyePos().add(vec3d1.multiply(d4)), ShapeType.COLLIDER, FluidHandling.NONE, var2
                    )
                );
            if (blockhitresult.getType() == Type.BLOCK
                && (!flagx || !(d0 < 20.0) || !(blockhitresult.getPos().y < var2.getY() - 3.0))) {
                f1 = -42.0F;
            }

            var4.lookFast(f, f1);
            if (this.intValue3 > 0) {
                this.intValue3--;
            }

            double d6 = this.intValue8 == 2 ? 1.9 : (this.intValue8 == 0 ? 1.0 : 1.45);
            if (!flagx && this.intValue3 == 0 && d1 < d6 && var3.rockets > 0) {
                this.priv_khf(var1, var2, var3);
            }

            if (this.state == FlyTask.Mode_rb.LANDING && d2 < 2.5 && var2.isOnGround()) {
                this.priv_jhf(var2, d0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_rb {
        IDLE,
        WALKING,
        FLYING,
        LANDING,
        THERE,
        FAILED;
    }
}
