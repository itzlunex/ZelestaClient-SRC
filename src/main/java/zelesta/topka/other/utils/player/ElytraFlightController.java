package zelesta.topka.other.utils.player;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

@Environment(EnvType.CLIENT)
public final class ElytraFlightController {
    private static final int INT_VALUE = 11;
    private static final float FLOAT_VALUE = 90.0F;
    private static final int INT_VALUE_2 = 24;
    private static final double DOUBLE_VALUE = 2.0;
    private static final double DOUBLE_VALUE_2 = -4096.0;
    private static final float[] FLOAT_VALUES = new float[]{-60.0F, -35.0F, -15.0F, 0.0F, 15.0F, 40.0F, 65.0F, 90.0F};
    private final ElytraFlightController.Inner_lx innerLx = new ElytraFlightController.Inner_lx(24, 2.0);
    private final ElytraFlightController.Inner_jx[] innerJxs = createStates();
    private final ElytraFlightController.Inner_jx[] innerJxs2 = createStates();
    private final double[] doubleValues = new double[FLOAT_VALUES.length];
    private final double[] doubleValues2 = new double[FLOAT_VALUES.length];
    private final float[] floatValues = new float[FLOAT_VALUES.length];
    private final float[] floatValues2 = new float[FLOAT_VALUES.length];
    private final float[] floatValues3 = new float[FLOAT_VALUES.length];
    private final ElytraFlightController.Inner_jx innerJx = new ElytraFlightController.Inner_jx();
    private final ElytraFlightController.Inner_jx innerJx2 = new ElytraFlightController.Inner_jx();
    private boolean active;
    private boolean shouldJump;
    private boolean shouldSprint;
    private boolean shouldJump2;
    private boolean flag2;
    private int intValue;
    private float targetPitch;

    public void reset() {
        this.active = false;
        this.shouldJump = false;
        this.shouldSprint = false;
        this.shouldJump2 = false;
        this.flag2 = false;
        this.intValue = 0;
        this.targetPitch = 0.0F;
    }

    public void update(MinecraftClient client) {
        this.active = false;
        this.shouldJump = false;
        this.shouldSprint = false;
        ClientPlayerEntity player = client.player;
        if (player != null && client.world != null && player.networkHandler != null) {
            if (this.canControl(client, player)) {
                boolean isGliding = player.isGliding();
                boolean isOnGround = player.isOnGround();
                if (!isGliding) {
                    if (this.intValue > 0) {
                        this.intValue--;
                    }
                } else {
                    this.intValue = 10;
                }

                if (MovementUtil.isMoving()) {
                    boolean flag2x;
                    if (!isOnGround && (isGliding || !this.isAirborne(player))) {
                        flag2x = false;
                    } else {
                        flag2x = true;
                    }

                    boolean isPressed = client.options.jumpKey.isPressed();
                    boolean shouldJump;
                    if (!this.flag2) {
                        shouldJump = isPressed;
                    } else {
                        shouldJump = this.shouldJump2;
                    }

                    this.active = true;
                    this.flag2 = true;
                    boolean shouldJump2;
                    if (flag2x && !shouldJump) {
                        shouldJump2 = true;
                    } else {
                        shouldJump2 = false;
                    }

                    this.shouldJump = shouldJump2;
                    this.shouldSprint = true;
                    this.shouldJump2 = this.shouldJump;
                    if (isGliding || this.intValue > 0) {
                        this.sampleTerrain(client, player, isGliding, isOnGround);
                    }

                    return;
                }

                this.shouldJump2 = false;
            } else {
                this.shouldJump2 = false;
            }

            this.flag2 = false;
        }
    }

    public boolean isActive() {
        return this.active;
    }

    private double groundHeightAt(MinecraftClient client, ClientPlayerEntity player, double var3, double var5, double var7, double var9) {
        Vec3d vec = new Vec3d(var3, var5, var7);
        RaycastContext raycastContext = new RaycastContext(vec, vec.add(0.0, -var9, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, player);
        ClientWorld world = client.world;
        BlockHitResult hit = world.raycast(raycastContext);
        double y;
        if (hit.getType() != Type.MISS) {
            y = hit.getPos().y;
        } else {
            y = Double.NaN;
        }

        return y;
    }

    public boolean shouldSprint() {
        return this.shouldSprint;
    }

    public static float predictHeight(float var0, float var1, float var2) {
        return var0 + var1 * var2 - 0.04F * var2 * var2;
    }

    public float targetPitch() {
        return this.targetPitch;
    }

    public static float predictPitchDecay(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    private void sampleTerrain(MinecraftClient client, ClientPlayerEntity player, boolean isGliding, boolean isOnGround) {
        double yaw = Math.toRadians((double)player.getYaw());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        this.scanTerrain(client, player, -sin, cos);
        Vec3d velocity = player.getVelocity();
        this.innerJx2.doubleValue = 0.0;
        this.innerJx2.doubleValue2 = player.getY();
        ElytraFlightController.Inner_jx innerJx2 = this.innerJx2;
        double x = velocity.x;
        double z = velocity.z;
        innerJx2.doubleValue3 = Math.max(0.0, cos * z + x * -sin);
        this.innerJx2.doubleValue4 = velocity.y;
        this.innerJx2.isGliding = isGliding;
        this.innerJx2.isOnGround = isOnGround;
        this.innerJx2.shouldJump3 = this.shouldJump2;
        this.innerJx2.intValue2 = -1;
        this.targetPitch = MathHelper.clamp(this.choosePitch(player.getPitch(), this.latency(client)), -90.0F, 0.0F);
    }

    private boolean isAirborne(ClientPlayerEntity player) {
        boolean flagx;
        if (!player.isOnGround() && !player.isTouchingWater() && this.hasGlider(player)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static ElytraFlightController.Inner_jx[] createStates() {
        ElytraFlightController.Inner_jx[] inner_jxs = new ElytraFlightController.Inner_jx[FLOAT_VALUES.length];

        for (int i = 0; i < inner_jxs.length; i++) {
            inner_jxs[i] = new ElytraFlightController.Inner_jx();
        }

        return inner_jxs;
    }

    public boolean shouldJump() {
        return this.shouldJump;
    }

    private boolean canControl(MinecraftClient client, ClientPlayerEntity player) {
        boolean flagx;
        if (client.currentScreen == null
            && !player.isSpectator()
            && !player.hasVehicle()
            && !player.isClimbing()
            && !player.isTouchingWater()
            && !player.isInLava()
            && !player.getAbilities().flying
            && this.hasGlider(player)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean hasGlider(ClientPlayerEntity player) {
        EquipmentSlot[] equipmentSlots = EquipmentSlot.values();
        int i = equipmentSlots.length;
        int j = 0;

        boolean flagx;
        while (true) {
            if (j < i) {
                EquipmentSlot equipmentSlot = equipmentSlots[j];
                if (!LivingEntity.canGlideWith(player.getEquippedStack(equipmentSlot), equipmentSlot)) {
                    j++;
                    continue;
                }

                flagx = true;
                break;
            }

            flagx = false;
            break;
        }

        return flagx;
    }

    private float choosePitch(float pitch, int var2) {
        float[] afloat = FLOAT_VALUES;
        int i = afloat.length;
        int j = 0;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        float pitch2 = pitch;
        int k = 0;

        while (k < i) {
            float pitch3 = shiftPitch(pitch, afloat[k], 90.0F);
            int l = 0;

            boolean flagx;
            while (true) {
                if (l >= j) {
                    flagx = false;
                    break;
                }

                float f2 = this.floatValues3[l];
                if (!(f2 > pitch3) && f2 == pitch3) {
                    flagx = true;
                    break;
                }

                l++;
            }

            double negativeInfinity2;
            float pitch4;
            int i1;
            if (flagx) {
                i1 = j;
                negativeInfinity2 = negativeInfinity;
                pitch4 = pitch2;
            } else {
                this.floatValues3[j] = pitch3;
                double negativeInfinity3 = this.searchBestPitch(pitch3, var2);
                if (!(negativeInfinity3 > negativeInfinity)) {
                    if (negativeInfinity3 == negativeInfinity) {
                        i1 = j + 1;
                        negativeInfinity2 = negativeInfinity;
                        pitch4 = pitch2;
                    } else {
                        i1 = j + 1;
                        negativeInfinity2 = negativeInfinity;
                        pitch4 = pitch2;
                    }
                } else {
                    i1 = j + 1;
                    negativeInfinity2 = negativeInfinity3;
                    pitch4 = pitch3;
                }
            }

            int j1 = k + 1;
            j = i1;
            negativeInfinity = negativeInfinity2;
            pitch2 = pitch4;
            k = j1;
        }

        return pitch2;
    }

    private void scanTerrain(MinecraftClient client, ClientPlayerEntity player, double var3, double cos) {
        this.innerLx.clear();
        Vec3d entityPos = player.getEntityPos();

        for (int i = 0; i < this.innerLx.capacity(); i++) {
            double doubleValue = this.innerLx.getDoubleValue();
            this.innerLx
                .addSample(this.terrainHeight(client, player, entityPos.x + doubleValue * (double)i * var3, entityPos.y, entityPos.z + doubleValue * (double)i * cos));
        }
    }

    private double terrainHeight(MinecraftClient client, ClientPlayerEntity player, double var3, double y, double var7) {
        double d0 = this.groundHeightAt(client, player, var3, y + 2.5, var7, 32.0);
        double d1;
        if (!Double.isNaN(d0)) {
            d1 = d0;
        } else if (!client.world.getBlockState(BlockPos.ofFloored(var3, y + 2.5, var7)).isAir()) {
            double d2 = this.groundHeightAt(client, player, var3, y + 24.0, var7, 21.5);
            double d3;
            if (!Double.isNaN(d2)) {
                d3 = d2;
            } else {
                d3 = y + 24.0;
            }

            d1 = d3;
        } else {
            d1 = -4096.0;
        }

        return d1;
    }

    private int latency(MinecraftClient client) {
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry playerListEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (playerListEntry != null) {
                int latency = playerListEntry.getLatency();
                int l = latency / 50;
                return MathHelper.clamp(l + 1, 1, 6);
            }
        }

        return 2;
    }

    private static boolean isAboveTerrain(ElytraFlightController.Inner_jx innerJx, float pitch, double var2, double y, double y2, int var8) {
        boolean flagx;
        if (!innerJx.isOnGround && innerJx.isGliding) {
            flagx = false;
        } else {
            flagx = true;
        }

        boolean shouldJump;
        if (flagx && !innerJx.shouldJump3) {
            shouldJump = true;
        } else {
            shouldJump = false;
        }

        if (shouldJump && innerJx.isOnGround) {
            innerJx.doubleValue4 = Math.max(0.42, innerJx.doubleValue4);
            innerJx.doubleValue3 += 0.2;
        }

        if (shouldJump && !innerJx.isOnGround && !innerJx.isGliding) {
            innerJx.isGliding = true;
        }

        if (!innerJx.isGliding) {
            if (!innerJx.isOnGround) {
                innerJx.doubleValue3 = (innerJx.doubleValue3 + 0.026) * 0.91;
                innerJx.doubleValue4 = (innerJx.doubleValue4 - 0.08) * 0.98;
            } else {
                innerJx.doubleValue3 = (innerJx.doubleValue3 + 0.13) * 0.546;
                innerJx.doubleValue4 = (innerJx.doubleValue4 - 0.08) * 0.98;
            }
        } else {
            stepPhysics(innerJx, pitch);
        }

        if (innerJx.intValue2 >= 0) {
            int i = innerJx.intValue2--;
            if (i - 1 < 0) {
                innerJx.isGliding = false;
            }
        }

        double y3 = innerJx.doubleValue2;
        double y4 = innerJx.doubleValue4;
        boolean flag2x;
        if (y2 > y + 0.6 && y2 > Math.max(innerJx.doubleValue2, y4 + y3)) {
            flag2x = true;
        } else {
            flag2x = false;
        }

        if (!flag2x) {
            innerJx.doubleValue = innerJx.doubleValue + innerJx.doubleValue3;
        } else {
            innerJx.doubleValue3 = 0.0;
        }

        double y5;
        if (!flag2x) {
            y5 = y2;
        } else {
            y5 = y;
        }

        if (!(y4 + y3 > y5) && (y4 + y3 == y5 || y5 > y4 + y3)) {
            innerJx.doubleValue2 = y5;
            innerJx.doubleValue4 = 0.0;
            innerJx.isOnGround = true;
            if (innerJx.intValue2 < 0 && innerJx.isGliding) {
                innerJx.intValue2 = var8;
            }
        } else {
            innerJx.doubleValue2 = y4 + y3;
            innerJx.isOnGround = false;
        }

        innerJx.shouldJump3 = shouldJump;
        return flag2x;
    }

    private static void stepPhysics(ElytraFlightController.Inner_jx innerJx, float var1) {
        double d0 = Math.toRadians((double)var1);
        double cos = Math.cos(d0);
        double d2 = Math.abs(innerJx.doubleValue3);
        innerJx.doubleValue4 += (cos * cos * 0.75 - 1.0) * 0.08;
        double y = innerJx.doubleValue4;
        if (!(y > 0.0) && y != 0.0 && 0.0 > y && cos > 0.0) {
            double y2 = innerJx.doubleValue4;
            innerJx.doubleValue3 += y2 * -0.1 * cos * cos;
            innerJx.doubleValue4 += y2 * -0.1 * cos * cos;
        }

        if (!(d0 > 0.0) && d0 != 0.0 && 0.0 > d0 && cos > 0.0) {
            double sin = Math.sin(d0);
            innerJx.doubleValue3 -= -sin * d2 * 0.04;
            innerJx.doubleValue4 += -sin * d2 * 0.04 * 3.2;
        }

        if (cos > 0.0) {
            innerJx.doubleValue3 = innerJx.doubleValue3 + (d2 - innerJx.doubleValue3) * 0.1;
        }

        innerJx.doubleValue3 *= 0.99;
        innerJx.doubleValue4 *= 0.98;
    }

    private double searchBestPitch(float pitch, int var2) {
        Arrays.fill(this.doubleValues, Double.NEGATIVE_INFINITY);
        this.innerJxs[0].copyFrom(this.innerJx2);
        this.doubleValues[0] = this.scoreState(this.innerJxs[0], pitch, var2);
        this.floatValues[0] = pitch;

        for (int i = 1; i < 11; i++) {
            Arrays.fill(this.doubleValues2, Double.NEGATIVE_INFINITY);

            for (int j = 0; j < FLOAT_VALUES.length; j++) {
                double d0 = this.doubleValues[j];
                if (d0 > Double.NEGATIVE_INFINITY || d0 != Double.NEGATIVE_INFINITY) {
                    for (int k = 0; k < FLOAT_VALUES.length; k++) {
                        float pitch2 = shiftPitch(this.floatValues[j], FLOAT_VALUES[k], 90.0F);
                        this.innerJx.copyFrom(this.innerJxs[j]);
                        double d1 = this.doubleValues[j];
                        double d2 = this.scoreState(this.innerJx, pitch2, var2);
                        if (d1 + d2 > this.doubleValues2[k]) {
                            this.doubleValues2[k] = d1 + d2;
                            this.floatValues2[k] = pitch2;
                            this.innerJxs2[k].copyFrom(this.innerJx);
                        }
                    }
                }
            }

            for (int l = 0; l < FLOAT_VALUES.length; l++) {
                this.doubleValues[l] = this.doubleValues2[l];
                this.floatValues[l] = this.floatValues2[l];
                double d3 = this.doubleValues2[l];
                if (d3 > Double.NEGATIVE_INFINITY || d3 != Double.NEGATIVE_INFINITY) {
                    this.innerJxs[l].copyFrom(this.innerJxs2[l]);
                }
            }
        }

        double[] adouble = this.doubleValues;
        int i1 = adouble.length;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        int j1 = 0;

        while (j1 < i1) {
            int k1 = j1 + 1;
            negativeInfinity = Math.max(negativeInfinity, adouble[j1]);
            j1 = k1;
        }

        return negativeInfinity;
    }

    public static float shiftPitch(float pitch, float var1, float var2) {
        float limit = Math.abs(var2);
        return MathHelper.clamp(pitch + var1, -limit, limit);
    }

    private double scoreState(ElytraFlightController.Inner_jx innerJx, float pitch, int var3) {
        double d0 = innerJx.doubleValue;
        double d1 = innerJx.doubleValue3;
        double d2 = innerJx.doubleValue3;
        double d3;
        if (!isAboveTerrain(innerJx, pitch, this.innerLx.minHeightAt(d0), this.innerLx.minHeightAt(d1 + d0), this.innerLx.maxHeightAt(d1 + d0), var3)) {
            d3 = 0.0;
        } else {
            d3 = Math.max(0.0, d2) * 100.0 + 50.0;
        }

        return innerJx.doubleValue - d0 - d3;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jx {
        private double doubleValue;
        private double doubleValue2;
        private double doubleValue3;
        private double doubleValue4;
        private boolean isGliding;
        private boolean isOnGround;
        private boolean shouldJump3;
        private int intValue2;

        private void copyFrom(ElytraFlightController.Inner_jx innerJx) {
            this.doubleValue = innerJx.doubleValue;
            this.doubleValue2 = innerJx.doubleValue2;
            this.doubleValue3 = innerJx.doubleValue3;
            this.doubleValue4 = innerJx.doubleValue4;
            this.isGliding = innerJx.isGliding;
            this.isOnGround = innerJx.isOnGround;
            this.shouldJump3 = innerJx.shouldJump3;
            this.intValue2 = innerJx.intValue2;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lx {
        private final double[] doubleValues3;
        private final double doubleValue5;
        private int intValue3;

        private Inner_lx(int var1, double doubleValue) {
            this.doubleValues3 = new double[var1];
            this.doubleValue5 = doubleValue;
        }

        private int capacity() {
            return this.doubleValues3.length;
        }

        private double getDoubleValue() {
            return this.doubleValue5;
        }

        private int indexOf(double var1) {
            double doubleValue = this.doubleValue5;
            if (!(var1 / doubleValue > 0.0)) {
                if (var1 / doubleValue == 0.0) {
                    return -1;
                }

                if (0.0 > var1 / doubleValue) {
                    return -1;
                }
            }

            return (int)(var1 / doubleValue);
        }

        private void clear() {
            this.intValue3 = 0;
        }

        private void addSample(double var1) {
            if (this.intValue3 < this.doubleValues3.length) {
                double[] adouble = this.doubleValues3;
                int i = this.intValue3++;
                adouble[i] = var1;
            }
        }

        private double minHeightAt(double var1) {
            double d1;
            if (this.intValue3 != 0) {
                double d0;
                label18: {
                    int index = this.indexOf(var1);
                    double[] adouble1;
                    int k;
                    if (index >= 0) {
                        if (index < this.intValue3 + -1) {
                            d0 = Math.min(this.doubleValues3[index], this.doubleValues3[index + 1]);
                            break label18;
                        }

                        double[] adouble = this.doubleValues3;
                        int j = this.intValue3;
                        int l = j + -1;
                        adouble1 = adouble;
                        k = l;
                    } else {
                        adouble1 = this.doubleValues3;
                        k = 0;
                    }

                    d0 = adouble1[k];
                }

                d1 = d0;
            } else {
                d1 = -4096.0;
            }

            return d1;
        }

        private double maxHeightAt(double var1) {
            double d1;
            if (this.intValue3 != 0) {
                double d0;
                label18: {
                    int index = this.indexOf(var1);
                    double[] adouble1;
                    int k;
                    if (index >= 0) {
                        if (index < this.intValue3 + -1) {
                            d0 = Math.max(this.doubleValues3[index], this.doubleValues3[index + 1]);
                            break label18;
                        }

                        double[] adouble = this.doubleValues3;
                        int j = this.intValue3;
                        int l = j + -1;
                        adouble1 = adouble;
                        k = l;
                    } else {
                        adouble1 = this.doubleValues3;
                        k = 0;
                    }

                    d0 = adouble1[k];
                }

                d1 = d0;
            } else {
                d1 = -4096.0;
            }

            return d1;
        }
    }
}
