package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.movement.MoveFix;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class MovementUtil implements IMinecraft {
    private MovementUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static double direction(float var0, float var1, float var2) {
        float f;
        if (!(var1 > 0.0F)) {
            if (var1 != 0.0F) {
                if (0.0F > var1) {
                    f = var0 + 180.0F;
                } else {
                    f = var0;
                }
            } else {
                f = var0;
            }
        } else {
            f = var0;
        }

        float f1;
        if (!(var1 > 0.0F)) {
            if (var1 != 0.0F) {
                if (0.0F > var1) {
                    f1 = -0.5F;
                } else {
                    f1 = 1.0F;
                }
            } else {
                f1 = 1.0F;
            }
        } else {
            f1 = 1.0F;
        }

        float f2;
        if (var1 > 0.0F) {
            f2 = 0.5F;
        } else {
            f2 = f1;
        }

        float f3;
        if (var2 > 0.0F) {
            f3 = f - f2 * 90.0F;
        } else {
            f3 = f;
        }

        float f4;
        if (!(var2 > 0.0F)) {
            if (var2 != 0.0F) {
                if (0.0F > var2) {
                    f4 = f3 + f2 * 90.0F;
                } else {
                    f4 = f3;
                }
            } else {
                f4 = f3;
            }
        } else {
            f4 = f3;
        }

        return Math.toRadians((double)f4);
    }

    public static float[] getMovementFromKeys() {
        float f;
        if (!InputUtil.isKeyPressed(mc.getWindow(), mc.options.forwardKey.getDefaultKey().getCode())) {
            f = 0.0F;
        } else {
            f = 1.0F;
        }

        float f1;
        if (!InputUtil.isKeyPressed(mc.getWindow(), mc.options.backKey.getDefaultKey().getCode())) {
            f1 = f;
        } else {
            f1 = f + -1.0F;
        }

        float f2;
        if (!InputUtil.isKeyPressed(mc.getWindow(), mc.options.leftKey.getDefaultKey().getCode())) {
            f2 = 0.0F;
        } else {
            f2 = 1.0F;
        }

        float f3;
        if (!InputUtil.isKeyPressed(mc.getWindow(), mc.options.rightKey.getDefaultKey().getCode())) {
            f3 = f2;
        } else {
            f3 = f2 + -1.0F;
        }

        return new float[]{f1, f3};
    }

    public static double getDegreesRelativeToView(Vec3d var0, float var1) {
        return Math.toDegrees(
            MathHelper.wrapDegrees((double)((float)Math.atan2(-var0.x, var0.z)) - Math.toRadians((double)MathHelper.wrapDegrees(var1)))
        );
    }

    public static float calcForwardMultiplier(float var0, float var1) {
        float f = (float)Math.toRadians((double)var1);
        return var0 * MathHelper.cos((double)f);
    }

    public static float calcStrafeMultiplier(float var0, float var1) {
        float f = (float)Math.toRadians((double)var1);
        return var0 * MathHelper.sin((double)f);
    }

    public static PlayerInput getDirectionalInputForDegrees(PlayerInput var0, double var1) {
        return getDirectionalInputForDegrees(var0, var1, 20.0F);
    }

    public static PlayerInput getDirectionalInputForDegrees(PlayerInput var0, double var1, float var3) {
        boolean flag = var0.forward();
        boolean flag1 = var0.backward();
        boolean flag2 = var0.left();
        boolean flag3 = var0.right();
        boolean flag4;
        boolean flag5;
        if (!(var1 > (double)(var3 - 90.0F)) && var1 != (double)(var3 - 90.0F)
            || var1 > (double)(90.0F - var3)
            || var1 != (double)(90.0F - var3) && !((double)(90.0F - var3) > var1)) {
            if ((var1 > (double)(-90.0F - var3) || var1 == (double)(-90.0F - var3) || !((double)(-90.0F - var3) > var1)) && !(var1 > (double)(var3 + 90.0F))) {
                flag4 = flag1;
                flag5 = flag;
            } else {
                flag4 = true;
                flag5 = flag;
            }
        } else {
            flag4 = flag1;
            flag5 = true;
        }

        boolean flag6;
        boolean flag7;
        if (!(var1 > (double)(var3 + 0.0F)) && var1 != (double)(var3 + 0.0F)
            || var1 > (double)(180.0F - var3)
            || var1 != (double)(180.0F - var3) && !((double)(180.0F - var3) > var1)) {
            if (!(var1 > (double)(var3 - 180.0F)) && var1 != (double)(var3 - 180.0F)) {
                return new PlayerInput(flag5, flag4, flag2, flag3, var0.jump(), var0.sneak(), var0.sprint());
            }

            if (!(var1 > (double)(0.0F - var3))) {
                if (var1 != (double)(0.0F - var3) && !((double)(0.0F - var3) > var1)) {
                    return new PlayerInput(flag5, flag4, flag2, flag3, var0.jump(), var0.sneak(), var0.sprint());
                }

                flag6 = flag3;
                flag7 = true;
            } else {
                flag6 = flag3;
                flag7 = flag2;
            }
        } else {
            flag6 = true;
            flag7 = flag2;
        }

        return new PlayerInput(flag5, flag4, flag7, flag6, var0.jump(), var0.sneak(), var0.sprint());
    }

    public static boolean isMoving() {
        boolean flag1;
        if (mc.player != null) {
            boolean flag;
            label19: {
                float f = mc.player.input.getMovementInput().y;
                if (!(f > 0.0F) && f == 0.0F) {
                    float f1 = mc.player.input.getMovementInput().x;
                    if (!(f1 > 0.0F) && f1 == 0.0F) {
                        flag = false;
                        break label19;
                    }
                }

                flag = true;
            }

            flag1 = flag;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    public static void remapMovement(MoveInputEvent var0, float var1, float var2) {
        label16: {
            float f = var0.getForward();
            if (!(f > 0.0F) && f == 0.0F) {
                float f1 = var0.getStrafe();
                if (!(f1 > 0.0F) && f1 == 0.0F) {
                    break label16;
                }
            }

            setMovementYaw(var0, var1, calcMoveYaw(var2, var0.getForward(), var0.getStrafe()));
        }

        var0.setFixed(true);
    }

    public static float calcFriction(float var0, float var1, float var2) {
        return var0 * MathHelper.clamp(var1 * var2, 0.0F, 1.0F);
    }

    public static float calcJumpMotion(float var0, float var1) {
        return var0 + var1;
    }

    public static void fixMovement(MoveInputEvent var0, float var1, float var2) {
        MoveFix.get().apply(var0, var1, var2);
    }

    public static void setMovementYaw(MoveInputEvent var0, float var1, float var2) {
        int i = Math.round(MathHelper.wrapDegrees(var2 - var1) / 45.0F);
        var0.setForward((float)Math.round(Math.cos((double)i * Math.PI * 0.25)));
        var0.setStrafe((float)(0L - Math.round(Math.sin((double)i * Math.PI * 0.25))));
    }

    public static void targetMovement() {
        float[] afloat = getMovementFromKeys();
        float f = afloat[0];
        float f1 = afloat[1];
        if (f > 0.0F || f != 0.0F || f1 > 0.0F || f1 != 0.0F) {
            Box box = AttackAura.target.getBoundingBox();
            double d3 = MathHelper.lerp(Math.random(), box.minX, box.maxX);
            double d0 = MathHelper.lerp(Math.random(), box.minY, box.maxY);
            double d4 = MathHelper.lerp(Math.random(), box.minZ, box.maxZ);
            double d1 = AttackAura.target.getY();
            double d2 = AttackAura.target.getY();
            float f2 = AttackAura.target.getHeight();
            Vec3d vec3d = new Vec3d(d3, MathHelper.clamp(d0, d1 + 0.2, (double)f2 + d2 - 0.2), d4)
                .subtract(mc.player.getEyePos())
                .normalize();
            double d5 = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) + -90.0);
            float f3;
            if (!mc.player.isFlyingVehicle()) {
                f3 = (float)d5;
            } else {
                f3 = mc.player.getYaw();
            }

            double d6 = MathHelper.wrapDegrees(Math.toDegrees(direction(f3, f, f1)));
            float f4 = Float.MAX_VALUE;
            float f5 = -1.0F;
            float f6 = 0.0F;
            float f7 = 0.0F;

            while (!(f5 > 1.0F) && (f5 == 1.0F || 1.0F > f5)) {
                float f8 = f4;
                float f9 = -1.0F;
                float f10 = f6;
                float f11 = f7;

                while (!(f9 > 1.0F) && (f9 == 1.0F || 1.0F > f9)) {
                    float f12;
                    float f13;
                    float f14;
                    if (!(f9 > 0.0F) && f9 == 0.0F && !(f5 > 0.0F) && f5 == 0.0F) {
                        f12 = f8;
                        f13 = f10;
                        f14 = f11;
                    } else {
                        double d7 = Math.abs(
                            MathHelper.wrapDegrees(d6 - MathHelper.wrapDegrees(Math.toDegrees(direction(mc.player.getYaw(), f5, f9))))
                        );
                        if (d7 > (double)f8) {
                            f12 = f8;
                            f13 = f10;
                            f14 = f11;
                        } else if (d7 == (double)f8) {
                            f12 = f8;
                            f13 = f10;
                            f14 = f11;
                        } else if ((double)f8 > d7) {
                            f12 = (float)d7;
                            f13 = f9;
                            f14 = f5;
                        } else {
                            f12 = f8;
                            f13 = f10;
                            f14 = f11;
                        }
                    }

                    float f16 = f9 + 1.0F;
                    f8 = f12;
                    f9 = f16;
                    f10 = f13;
                    f11 = f14;
                }

                float f15 = f5 + 1.0F;
                f4 = f8;
                f5 = f15;
                f6 = f10;
                f7 = f11;
            }

            KeyBinding keybinding = mc.options.forwardKey;
            boolean flag;
            if (!(f7 > 0.0F)) {
                flag = false;
            } else {
                flag = true;
            }

            keybinding.setPressed(flag);
            KeyBinding keybinding1 = mc.options.backKey;
            boolean flag1;
            if (!(f7 > 0.0F) && f7 != 0.0F && 0.0F > f7) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            keybinding1.setPressed(flag1);
            KeyBinding keybinding2 = mc.options.leftKey;
            boolean flag2;
            if (!(f6 > 0.0F)) {
                flag2 = false;
            } else {
                flag2 = true;
            }

            keybinding2.setPressed(flag2);
            KeyBinding keybinding3 = mc.options.rightKey;
            boolean flag3;
            if (!(f6 > 0.0F) && f6 != 0.0F && 0.0F > f6) {
                flag3 = true;
            } else {
                flag3 = false;
            }

            keybinding3.setPressed(flag3);
        }
    }

    public static float getDirection() {
        float f = mc.player.getYaw();
        float f1;
        if (!mc.player.input.playerInput.forward()) {
            f1 = 0.0F;
        } else {
            f1 = 1.0F;
        }

        float f2;
        if (!mc.player.input.playerInput.backward()) {
            f2 = f1;
        } else {
            f2 = -1.0F;
        }

        float f4;
        if (!(f2 > 0.0F) && f2 == 0.0F) {
            float f3;
            if (!mc.player.input.playerInput.left()) {
                f3 = f;
            } else {
                f3 = f - 90.0F;
            }

            if (!mc.player.input.playerInput.right()) {
                f4 = f3;
            } else {
                f4 = f3 + 90.0F;
            }
        } else {
            float f5;
            if (!mc.player.input.playerInput.left()) {
                f5 = f;
            } else {
                f5 = f - f2 * 45.0F;
            }

            if (!mc.player.input.playerInput.right()) {
                f4 = f5;
            } else {
                f4 = f5 + f2 * 45.0F;
            }
        }

        float f6;
        if (!(f2 > 0.0F)) {
            if (f2 != 0.0F) {
                if (0.0F > f2) {
                    f6 = f4 + -180.0F;
                } else {
                    f6 = f4;
                }
            } else {
                f6 = f4;
            }
        } else {
            f6 = f4;
        }

        return (float)Math.toRadians((double)f6);
    }

    public static float calcAirResistance(float var0, float var1) {
        return var0 * MathHelper.clamp(var1, 0.0F, 1.0F);
    }

    public static float calcMoveYaw(float var0, float var1, float var2) {
        return var1 == 0.0F && var2 == 0.0F ? var0 : MathHelper.wrapDegrees(var0 - (float)Math.toDegrees(Math.atan2((double)var2, (double)var1)));
    }

    public static double[] calculateDirection(double var0) {
        float[] afloat = getMovementFromKeys();
        return calculateDirection(afloat[0], afloat[1], var0);
    }

    public static double[] calculateDirection(float var0, float var1, double var2) {
        float f = mc.player.getYaw();
        float f1;
        float f2;
        float f3;
        if (!(var0 > 0.0F) && var0 == 0.0F) {
            f1 = f;
            f2 = var1;
            f3 = var0;
        } else {
            float f4;
            if (!(var1 > 0.0F)) {
                if (!(var1 > 0.0F)) {
                    if (var1 != 0.0F) {
                        if (0.0F > var1) {
                            float f5;
                            if (!(var0 > 0.0F)) {
                                f5 = -45.0F;
                            } else {
                                f5 = 45.0F;
                            }

                            f4 = f5 + f;
                        } else {
                            f4 = f;
                        }
                    } else {
                        f4 = f;
                    }
                } else {
                    f4 = f;
                }
            } else {
                float f6;
                if (!(var0 > 0.0F)) {
                    f6 = 45.0F;
                } else {
                    f6 = -45.0F;
                }

                f4 = f6 + f;
            }

            float f7;
            if (!(var0 > 0.0F)) {
                f7 = -1.0F;
            } else {
                f7 = 1.0F;
            }

            f1 = f4;
            f2 = 0.0F;
            f3 = f7;
        }

        double d0 = Math.sin(Math.toRadians((double)(f1 + 90.0F)));
        double d1 = Math.cos(Math.toRadians((double)(f1 + 90.0F)));
        return new double[]{d0 * (double)f2 * var2 + d1 * (double)f3 * var2, d0 * (double)f3 * var2 - d1 * (double)f2 * var2};
    }

    public static void setSpeed(double var0) {
        if (mc.player != null) {
            float f = mc.player.getYaw();
            double d0 = Math.toRadians((double)f);
            Vec2f vec2f = mc.player.input.getMovementInput();
            float f1 = vec2f.y;
            float f2 = vec2f.x;
            double d1;
            double d2;
            if (f1 > 0.0F) {
                d1 = 0.0 + var0 * Math.cos(d0);
                d2 = 0.0 - var0 * Math.sin(d0);
            } else {
                d1 = 0.0;
                d2 = 0.0;
            }

            double d3;
            double d4;
            if (!(f1 > 0.0F)) {
                if (f1 != 0.0F) {
                    if (0.0F > f1) {
                        double d19 = d2 + Math.sin(d0) * var0;
                        d3 = d1 - var0 * Math.cos(d0);
                        d4 = d19;
                    } else {
                        d3 = d1;
                        d4 = d2;
                    }
                } else {
                    d3 = d1;
                    d4 = d2;
                }
            } else {
                d3 = d1;
                d4 = d2;
            }

            double d6;
            double d5;
            if (f2 > 0.0F) {
                double d17 = d4 + var0 * Math.cos(d0);
                d5 = d3 + var0 * Math.sin(d0);
                d6 = d17;
            } else {
                d5 = d3;
                d6 = d4;
            }

            double d8;
            double d7;
            if (!(f2 > 0.0F)) {
                if (f2 != 0.0F) {
                    if (0.0F > f2) {
                        double d18 = d6 - var0 * Math.cos(d0);
                        d7 = d5 - var0 * Math.sin(d0);
                        d8 = d18;
                    } else {
                        d7 = d5;
                        d8 = d6;
                    }
                } else {
                    d7 = d5;
                    d8 = d6;
                }
            } else {
                d7 = d5;
                d8 = d6;
            }

            double d10;
            double d9;
            if (f2 > 0.0F) {
                if (f1 > 0.0F) {
                    d9 = var0 * Math.sin(Math.toRadians((double)(f + 45.0F)));
                    d10 = var0 * Math.cos(Math.toRadians((double)(f + 45.0F)));
                } else {
                    d9 = d7;
                    d10 = d8;
                }
            } else {
                d9 = d7;
                d10 = d8;
            }

            double d11;
            double d12;
            if (!(f2 > 0.0F)) {
                if (f2 != 0.0F) {
                    if (0.0F > f2) {
                        if (f1 > 0.0F) {
                            d11 = -Math.sin(Math.toRadians((double)(f - 45.0F))) * var0;
                            d12 = -Math.cos(Math.toRadians((double)(f - 45.0F))) * var0;
                        } else {
                            d11 = d9;
                            d12 = d10;
                        }
                    } else {
                        d11 = d9;
                        d12 = d10;
                    }
                } else {
                    d11 = d9;
                    d12 = d10;
                }
            } else {
                d11 = d9;
                d12 = d10;
            }

            double d13;
            double d14;
            if (f2 > 0.0F) {
                if (!(f1 > 0.0F)) {
                    if (f1 != 0.0F) {
                        if (0.0F > f1) {
                            d13 = -Math.sin(Math.toRadians((double)(f + 135.0F))) * var0;
                            d14 = -Math.cos(Math.toRadians((double)(f + 135.0F))) * var0;
                        } else {
                            d13 = d11;
                            d14 = d12;
                        }
                    } else {
                        d13 = d11;
                        d14 = d12;
                    }
                } else {
                    d13 = d11;
                    d14 = d12;
                }
            } else {
                d13 = d11;
                d14 = d12;
            }

            double d15;
            double d16;
            if (!(f2 > 0.0F)) {
                if (f2 != 0.0F) {
                    if (0.0F > f2) {
                        if (!(f1 > 0.0F)) {
                            if (f1 != 0.0F) {
                                if (0.0F > f1) {
                                    d15 = var0 * Math.sin(Math.toRadians((double)(f - 135.0F)));
                                    d16 = var0 * Math.cos(Math.toRadians((double)(f - 135.0F)));
                                } else {
                                    d15 = d13;
                                    d16 = d14;
                                }
                            } else {
                                d15 = d13;
                                d16 = d14;
                            }
                        } else {
                            d15 = d13;
                            d16 = d14;
                        }
                    } else {
                        d15 = d13;
                        d16 = d14;
                    }
                } else {
                    d15 = d13;
                    d16 = d14;
                }
            } else {
                d15 = d13;
                d16 = d14;
            }

            mc.player.setVelocity(d16, mc.player.getVelocity().y, d15);
        }
    }
}
