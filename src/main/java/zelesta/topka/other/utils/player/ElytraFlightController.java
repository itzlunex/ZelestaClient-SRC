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
    private final ElytraFlightController.Inner_jx[] innerJxs = priv_jrg();
    private final ElytraFlightController.Inner_jx[] innerJxs2 = priv_jrg();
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
    private boolean flag;
    private boolean flag2;
    private int intValue;
    private float targetPitch;

    public void reset() {
        this.active = false;
        this.shouldJump = false;
        this.shouldSprint = false;
        this.flag = false;
        this.flag2 = false;
        this.intValue = 0;
        this.targetPitch = 0.0F;
    }

    public void update(MinecraftClient var1) {
        this.active = false;
        this.shouldJump = false;
        this.shouldSprint = false;
        ClientPlayerEntity clientplayerentity = var1.player;
        if (clientplayerentity != null && var1.world != null && clientplayerentity.networkHandler != null) {
            if (this.priv_frf(var1, clientplayerentity)) {
                boolean flagx = clientplayerentity.isGliding();
                boolean flag1 = clientplayerentity.isOnGround();
                if (!flagx) {
                    if (this.intValue > 0) {
                        this.intValue--;
                    }
                } else {
                    this.intValue = 10;
                }

                if (MovementUtil.isMoving()) {
                    boolean flag2x;
                    if (!flag1 && (flagx || !this.priv_prf(clientplayerentity))) {
                        flag2x = false;
                    } else {
                        flag2x = true;
                    }

                    boolean flag3 = var1.options.jumpKey.isPressed();
                    boolean flag4;
                    if (!this.flag2) {
                        flag4 = flag3;
                    } else {
                        flag4 = this.flag;
                    }

                    this.active = true;
                    this.flag2 = true;
                    boolean flag5;
                    if (flag2x && !flag4) {
                        flag5 = true;
                    } else {
                        flag5 = false;
                    }

                    this.shouldJump = flag5;
                    this.shouldSprint = true;
                    this.flag = this.shouldJump;
                    if (flagx || this.intValue > 0) {
                        this.priv_lrf(var1, clientplayerentity, flagx, flag1);
                    }

                    return;
                }

                this.flag = false;
            } else {
                this.flag = false;
            }

            this.flag2 = false;
        }
    }

    public boolean isActive() {
        return this.active;
    }

    private double priv_yrf(MinecraftClient var1, ClientPlayerEntity var2, double var3, double var5, double var7, double var9) {
        Vec3d vec3d = new Vec3d(var3, var5, var7);
        RaycastContext raycastcontext = new RaycastContext(vec3d, vec3d.add(0.0, -var9, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, var2);
        ClientWorld clientworld = var1.world;
        BlockHitResult blockhitresult = clientworld.raycast(raycastcontext);
        double d0;
        if (blockhitresult.getType() != Type.MISS) {
            d0 = blockhitresult.getPos().y;
        } else {
            d0 = Double.NaN;
        }

        return d0;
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

    private void priv_lrf(MinecraftClient var1, ClientPlayerEntity var2, boolean var3, boolean var4) {
        double d0 = Math.toRadians((double)var2.getYaw());
        double d1 = Math.sin(d0);
        double d2 = Math.cos(d0);
        this.priv_mrf(var1, var2, -d1, d2);
        Vec3d vec3d = var2.getVelocity();
        this.innerJx2.doubleValue = 0.0;
        this.innerJx2.doubleValue2 = var2.getY();
        ElytraFlightController.Inner_jx elytraflightcontroller$inner_jx = this.innerJx2;
        double d3 = vec3d.x;
        double d4 = vec3d.z;
        elytraflightcontroller$inner_jx.doubleValue3 = Math.max(0.0, d2 * d4 + d3 * -d1);
        this.innerJx2.doubleValue4 = vec3d.y;
        this.innerJx2.flag = var3;
        this.innerJx2.flag2 = var4;
        this.innerJx2.flag3 = this.flag;
        this.innerJx2.intValue = -1;
        this.targetPitch = MathHelper.clamp(this.priv_bbrf(var2.getPitch(), this.priv_aarf(var1)), -90.0F, 0.0F);
    }

    private boolean priv_prf(ClientPlayerEntity var1) {
        boolean flagx;
        if (!var1.isOnGround() && !var1.isTouchingWater() && this.priv_wrf(var1)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static ElytraFlightController.Inner_jx[] priv_jrg() {
        ElytraFlightController.Inner_jx[] aelytraflightcontroller$inner_jx = new ElytraFlightController.Inner_jx[FLOAT_VALUES.length];

        for (int i = 0; i < aelytraflightcontroller$inner_jx.length; i++) {
            aelytraflightcontroller$inner_jx[i] = new ElytraFlightController.Inner_jx();
        }

        return aelytraflightcontroller$inner_jx;
    }

    public boolean shouldJump() {
        return this.shouldJump;
    }

    private boolean priv_frf(MinecraftClient var1, ClientPlayerEntity var2) {
        boolean flagx;
        if (var1.currentScreen == null
            && !var2.isSpectator()
            && !var2.hasVehicle()
            && !var2.isClimbing()
            && !var2.isTouchingWater()
            && !var2.isInLava()
            && !var2.getAbilities().flying
            && this.priv_wrf(var2)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean priv_wrf(ClientPlayerEntity var1) {
        EquipmentSlot[] aequipmentslot = EquipmentSlot.values();
        int i = aequipmentslot.length;
        int j = 0;

        boolean flagx;
        while (true) {
            if (j < i) {
                EquipmentSlot equipmentslot = aequipmentslot[j];
                if (!LivingEntity.canGlideWith(var1.getEquippedStack(equipmentslot), equipmentslot)) {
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

    private float priv_bbrf(float var1, int var2) {
        float[] afloat = FLOAT_VALUES;
        int i = afloat.length;
        int j = 0;
        double d0 = Double.NEGATIVE_INFINITY;
        float f = var1;
        int k = 0;

        while (k < i) {
            float f1 = shiftPitch(var1, afloat[k], 90.0F);
            int l = 0;

            boolean flagx;
            while (true) {
                if (l >= j) {
                    flagx = false;
                    break;
                }

                float f2 = this.floatValues3[l];
                if (!(f2 > f1) && f2 == f1) {
                    flagx = true;
                    break;
                }

                l++;
            }

            double d1;
            float f3;
            int i1;
            if (flagx) {
                i1 = j;
                d1 = d0;
                f3 = f;
            } else {
                this.floatValues3[j] = f1;
                double d2 = this.priv_arg(f1, var2);
                if (!(d2 > d0)) {
                    if (d2 == d0) {
                        i1 = j + 1;
                        d1 = d0;
                        f3 = f;
                    } else {
                        i1 = j + 1;
                        d1 = d0;
                        f3 = f;
                    }
                } else {
                    i1 = j + 1;
                    d1 = d2;
                    f3 = f1;
                }
            }

            int j1 = k + 1;
            j = i1;
            d0 = d1;
            f = f3;
            k = j1;
        }

        return f;
    }

    private void priv_mrf(MinecraftClient var1, ClientPlayerEntity var2, double var3, double var5) {
        this.innerLx.priv_zre();
        Vec3d vec3d = var2.getEntityPos();

        for (int i = 0; i < this.innerLx.priv_qre(); i++) {
            double d0 = this.innerLx.getDoubleValue();
            this.innerLx
                .priv_sre(this.priv_nrf(var1, var2, vec3d.x + d0 * (double)i * var3, vec3d.y, vec3d.z + d0 * (double)i * var5));
        }
    }

    private double priv_nrf(MinecraftClient var1, ClientPlayerEntity var2, double var3, double var5, double var7) {
        double d0 = this.priv_yrf(var1, var2, var3, var5 + 2.5, var7, 32.0);
        double d1;
        if (!Double.isNaN(d0)) {
            d1 = d0;
        } else if (!var1.world.getBlockState(BlockPos.ofFloored(var3, var5 + 2.5, var7)).isAir()) {
            double d2 = this.priv_yrf(var1, var2, var3, var5 + 24.0, var7, 21.5);
            double d3;
            if (!Double.isNaN(d2)) {
                d3 = d2;
            } else {
                d3 = var5 + 24.0;
            }

            d1 = d3;
        } else {
            d1 = -4096.0;
        }

        return d1;
    }

    private int priv_aarf(MinecraftClient var1) {
        if (var1.getNetworkHandler() != null && var1.player != null) {
            PlayerListEntry playerlistentry = var1.getNetworkHandler().getPlayerListEntry(var1.player.getUuid());
            if (playerlistentry != null) {
                int i = playerlistentry.getLatency();
                int l = i / 50;
                return MathHelper.clamp(l + 1, 1, 6);
            }
        }

        return 2;
    }

    private static boolean priv_trg(ElytraFlightController.Inner_jx var0, float var1, double var2, double var4, double var6, int var8) {
        boolean flagx;
        if (!var0.flag2 && var0.flag) {
            flagx = false;
        } else {
            flagx = true;
        }

        boolean flag1;
        if (flagx && !var0.flag3) {
            flag1 = true;
        } else {
            flag1 = false;
        }

        if (flag1 && var0.flag2) {
            var0.doubleValue4 = Math.max(0.42, var0.doubleValue4);
            var0.doubleValue3 += 0.2;
        }

        if (flag1 && !var0.flag2 && !var0.flag) {
            var0.flag = true;
        }

        if (!var0.flag) {
            if (!var0.flag2) {
                var0.doubleValue3 = (var0.doubleValue3 + 0.026) * 0.91;
                var0.doubleValue4 = (var0.doubleValue4 - 0.08) * 0.98;
            } else {
                var0.doubleValue3 = (var0.doubleValue3 + 0.13) * 0.546;
                var0.doubleValue4 = (var0.doubleValue4 - 0.08) * 0.98;
            }
        } else {
            priv_crg(var0, var1);
        }

        if (var0.intValue >= 0) {
            int i = var0.intValue--;
            if (i - 1 < 0) {
                var0.flag = false;
            }
        }

        double d0 = var0.doubleValue2;
        double d1 = var0.doubleValue4;
        boolean flag2x;
        if (var6 > var4 + 0.6 && var6 > Math.max(var0.doubleValue2, d1 + d0)) {
            flag2x = true;
        } else {
            flag2x = false;
        }

        if (!flag2x) {
            var0.doubleValue = var0.doubleValue + var0.doubleValue3;
        } else {
            var0.doubleValue3 = 0.0;
        }

        double d2;
        if (!flag2x) {
            d2 = var6;
        } else {
            d2 = var4;
        }

        if (!(d1 + d0 > d2) && (d1 + d0 == d2 || d2 > d1 + d0)) {
            var0.doubleValue2 = d2;
            var0.doubleValue4 = 0.0;
            var0.flag2 = true;
            if (var0.intValue < 0 && var0.flag) {
                var0.intValue = var8;
            }
        } else {
            var0.doubleValue2 = d1 + d0;
            var0.flag2 = false;
        }

        var0.flag3 = flag1;
        return flag2x;
    }

    private static void priv_crg(ElytraFlightController.Inner_jx var0, float var1) {
        double d0 = Math.toRadians((double)var1);
        double d1 = Math.cos(d0);
        double d2 = Math.abs(var0.doubleValue3);
        var0.doubleValue4 += (d1 * d1 * 0.75 - 1.0) * 0.08;
        double d3 = var0.doubleValue4;
        if (!(d3 > 0.0) && d3 != 0.0 && 0.0 > d3 && d1 > 0.0) {
            double d4 = var0.doubleValue4;
            var0.doubleValue3 += d4 * -0.1 * d1 * d1;
            var0.doubleValue4 += d4 * -0.1 * d1 * d1;
        }

        if (!(d0 > 0.0) && d0 != 0.0 && 0.0 > d0 && d1 > 0.0) {
            double d5 = Math.sin(d0);
            var0.doubleValue3 -= -d5 * d2 * 0.04;
            var0.doubleValue4 += -d5 * d2 * 0.04 * 3.2;
        }

        if (d1 > 0.0) {
            var0.doubleValue3 = var0.doubleValue3 + (d2 - var0.doubleValue3) * 0.1;
        }

        var0.doubleValue3 *= 0.99;
        var0.doubleValue4 *= 0.98;
    }

    private double priv_arg(float var1, int var2) {
        Arrays.fill(this.doubleValues, Double.NEGATIVE_INFINITY);
        this.innerJxs[0].priv_mre(this.innerJx2);
        this.doubleValues[0] = this.priv_brg(this.innerJxs[0], var1, var2);
        this.floatValues[0] = var1;

        for (int i = 1; i < 11; i++) {
            Arrays.fill(this.doubleValues2, Double.NEGATIVE_INFINITY);

            for (int j = 0; j < FLOAT_VALUES.length; j++) {
                double d0 = this.doubleValues[j];
                if (d0 > Double.NEGATIVE_INFINITY || d0 != Double.NEGATIVE_INFINITY) {
                    for (int k = 0; k < FLOAT_VALUES.length; k++) {
                        float f = shiftPitch(this.floatValues[j], FLOAT_VALUES[k], 90.0F);
                        this.innerJx.priv_mre(this.innerJxs[j]);
                        double d1 = this.doubleValues[j];
                        double d2 = this.priv_brg(this.innerJx, f, var2);
                        if (d1 + d2 > this.doubleValues2[k]) {
                            this.doubleValues2[k] = d1 + d2;
                            this.floatValues2[k] = f;
                            this.innerJxs2[k].priv_mre(this.innerJx);
                        }
                    }
                }
            }

            for (int l = 0; l < FLOAT_VALUES.length; l++) {
                this.doubleValues[l] = this.doubleValues2[l];
                this.floatValues[l] = this.floatValues2[l];
                double d3 = this.doubleValues2[l];
                if (d3 > Double.NEGATIVE_INFINITY || d3 != Double.NEGATIVE_INFINITY) {
                    this.innerJxs[l].priv_mre(this.innerJxs2[l]);
                }
            }
        }

        double[] adouble = this.doubleValues;
        int i1 = adouble.length;
        double d4 = Double.NEGATIVE_INFINITY;
        int j1 = 0;

        while (j1 < i1) {
            int k1 = j1 + 1;
            d4 = Math.max(d4, adouble[j1]);
            j1 = k1;
        }

        return d4;
    }

    public static float shiftPitch(float var0, float var1, float var2) {
        float limit = Math.abs(var2);
        return MathHelper.clamp(var0 + var1, -limit, limit);
    }

    private double priv_brg(ElytraFlightController.Inner_jx var1, float var2, int var3) {
        double d0 = var1.doubleValue;
        double d1 = var1.doubleValue3;
        double d2 = var1.doubleValue3;
        double d3;
        if (!priv_trg(var1, var2, this.innerLx.priv_xre(d0), this.innerLx.priv_xre(d1 + d0), this.innerLx.priv_ere(d1 + d0), var3)) {
            d3 = 0.0;
        } else {
            d3 = Math.max(0.0, d2) * 100.0 + 50.0;
        }

        return var1.doubleValue - d0 - d3;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jx {
        private double doubleValue;
        private double doubleValue2;
        private double doubleValue3;
        private double doubleValue4;
        private boolean flag;
        private boolean flag2;
        private boolean flag3;
        private int intValue;

        private void priv_mre(ElytraFlightController.Inner_jx var1) {
            this.doubleValue = var1.doubleValue;
            this.doubleValue2 = var1.doubleValue2;
            this.doubleValue3 = var1.doubleValue3;
            this.doubleValue4 = var1.doubleValue4;
            this.flag = var1.flag;
            this.flag2 = var1.flag2;
            this.flag3 = var1.flag3;
            this.intValue = var1.intValue;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lx {
        private final double[] doubleValues;
        private final double doubleValue;
        private int intValue;

        private Inner_lx(int var1, double var2) {
            this.doubleValues = new double[var1];
            this.doubleValue = var2;
        }

        private int priv_qre() {
            return this.doubleValues.length;
        }

        private double getDoubleValue() {
            return this.doubleValue;
        }

        private int priv_ire(double var1) {
            double d0 = this.doubleValue;
            if (!(var1 / d0 > 0.0)) {
                if (var1 / d0 == 0.0) {
                    return -1;
                }

                if (0.0 > var1 / d0) {
                    return -1;
                }
            }

            return (int)(var1 / d0);
        }

        private void priv_zre() {
            this.intValue = 0;
        }

        private void priv_sre(double var1) {
            if (this.intValue < this.doubleValues.length) {
                double[] adouble = this.doubleValues;
                int i = this.intValue++;
                adouble[i] = var1;
            }
        }

        private double priv_xre(double var1) {
            double d1;
            if (this.intValue != 0) {
                double d0;
                label18: {
                    int i = this.priv_ire(var1);
                    double[] adouble1;
                    int k;
                    if (i >= 0) {
                        if (i < this.intValue + -1) {
                            d0 = Math.min(this.doubleValues[i], this.doubleValues[i + 1]);
                            break label18;
                        }

                        double[] adouble = this.doubleValues;
                        int j = this.intValue;
                        int l = j + -1;
                        adouble1 = adouble;
                        k = l;
                    } else {
                        adouble1 = this.doubleValues;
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

        private double priv_ere(double var1) {
            double d1;
            if (this.intValue != 0) {
                double d0;
                label18: {
                    int i = this.priv_ire(var1);
                    double[] adouble1;
                    int k;
                    if (i >= 0) {
                        if (i < this.intValue + -1) {
                            d0 = Math.max(this.doubleValues[i], this.doubleValues[i + 1]);
                            break label18;
                        }

                        double[] adouble = this.doubleValues;
                        int j = this.intValue;
                        int l = j + -1;
                        adouble1 = adouble;
                        k = l;
                    } else {
                        adouble1 = this.doubleValues;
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
