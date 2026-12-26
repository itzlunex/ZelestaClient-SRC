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

    public static double direction(float yaw, float movementFromKey, float movementFromKey2) {
        float yaw2;
        if (!(movementFromKey > 0.0F)) {
            if (movementFromKey != 0.0F) {
                if (0.0F > movementFromKey) {
                    yaw2 = yaw + 180.0F;
                } else {
                    yaw2 = yaw;
                }
            } else {
                yaw2 = yaw;
            }
        } else {
            yaw2 = yaw;
        }

        float f1;
        if (!(movementFromKey > 0.0F)) {
            if (movementFromKey != 0.0F) {
                if (0.0F > movementFromKey) {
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
        if (movementFromKey > 0.0F) {
            f2 = 0.5F;
        } else {
            f2 = f1;
        }

        float yaw3;
        if (movementFromKey2 > 0.0F) {
            yaw3 = yaw2 - f2 * 90.0F;
        } else {
            yaw3 = yaw2;
        }

        float yaw4;
        if (!(movementFromKey2 > 0.0F)) {
            if (movementFromKey2 != 0.0F) {
                if (0.0F > movementFromKey2) {
                    yaw4 = yaw3 + f2 * 90.0F;
                } else {
                    yaw4 = yaw3;
                }
            } else {
                yaw4 = yaw3;
            }
        } else {
            yaw4 = yaw3;
        }

        return Math.toRadians((double)yaw4);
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

    public static double getDegreesRelativeToView(Vec3d vec, float var1) {
        return Math.toDegrees(
            MathHelper.wrapDegrees((double)((float)Math.atan2(-vec.x, vec.z)) - Math.toRadians((double)MathHelper.wrapDegrees(var1)))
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

    public static PlayerInput getDirectionalInputForDegrees(PlayerInput playerInput, double var1) {
        return getDirectionalInputForDegrees(playerInput, var1, 20.0F);
    }

    public static PlayerInput getDirectionalInputForDegrees(PlayerInput playerInput, double var1, float var3) {
        boolean flag = playerInput.forward();
        boolean flag1 = playerInput.backward();
        boolean flag2 = playerInput.left();
        boolean flag3 = playerInput.right();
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
                return new PlayerInput(flag5, flag4, flag2, flag3, playerInput.jump(), playerInput.sneak(), playerInput.sprint());
            }

            if (!(var1 > (double)(0.0F - var3))) {
                if (var1 != (double)(0.0F - var3) && !((double)(0.0F - var3) > var1)) {
                    return new PlayerInput(flag5, flag4, flag2, flag3, playerInput.jump(), playerInput.sneak(), playerInput.sprint());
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

        return new PlayerInput(flag5, flag4, flag7, flag6, playerInput.jump(), playerInput.sneak(), playerInput.sprint());
    }

    public static boolean isMoving() {
        boolean flag1;
        if (mc.player != null) {
            boolean flag;
            label19: {
                float y = mc.player.input.getMovementInput().y;
                if (!(y > 0.0F) && y == 0.0F) {
                    float x = mc.player.input.getMovementInput().x;
                    if (!(x > 0.0F) && x == 0.0F) {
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

    public static void remapMovement(MoveInputEvent moveInputEvent, float yaw, float centerYaw) {
        label16: {
            float forward = moveInputEvent.getForward();
            if (!(forward > 0.0F) && forward == 0.0F) {
                float strafe = moveInputEvent.getStrafe();
                if (!(strafe > 0.0F) && strafe == 0.0F) {
                    break label16;
                }
            }

            setMovementYaw(moveInputEvent, yaw, calcMoveYaw(centerYaw, moveInputEvent.getForward(), moveInputEvent.getStrafe()));
        }

        moveInputEvent.setFixed(true);
    }

    public static float calcFriction(float var0, float var1, float var2) {
        return var0 * MathHelper.clamp(var1 * var2, 0.0F, 1.0F);
    }

    public static float calcJumpMotion(float var0, float var1) {
        return var0 + var1;
    }

    public static void fixMovement(MoveInputEvent moveInputEvent, float yaw, float yaw2) {
        MoveFix.get().apply(moveInputEvent, yaw, yaw2);
    }

    public static void setMovementYaw(MoveInputEvent moveInputEvent, float yaw, float var2) {
        int i = Math.round(MathHelper.wrapDegrees(var2 - yaw) / 45.0F);
        moveInputEvent.setForward((float)Math.round(Math.cos((double)i * Math.PI * 0.25)));
        moveInputEvent.setStrafe((float)(0L - Math.round(Math.sin((double)i * Math.PI * 0.25))));
    }

    public static void targetMovement() {
        float[] movementFromKeys = getMovementFromKeys();
        float movementFromKey = movementFromKeys[0];
        float movementFromKey2 = movementFromKeys[1];
        if (movementFromKey > 0.0F || movementFromKey != 0.0F || movementFromKey2 > 0.0F || movementFromKey2 != 0.0F) {
            Box box = AttackAura.target.getBoundingBox();
            double x = MathHelper.lerp(Math.random(), box.minX, box.maxX);
            double y = MathHelper.lerp(Math.random(), box.minY, box.maxY);
            double z = MathHelper.lerp(Math.random(), box.minZ, box.maxZ);
            double y2 = AttackAura.target.getY();
            double y3 = AttackAura.target.getY();
            float height = AttackAura.target.getHeight();
            Vec3d vec = new Vec3d(x, MathHelper.clamp(y, y2 + 0.2, (double)height + y3 - 0.2), z)
                .subtract(mc.player.getEyePos())
                .normalize();
            double yaw = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec.z, vec.x)) + -90.0);
            float yaw2;
            if (!mc.player.isFlyingVehicle()) {
                yaw2 = (float)yaw;
            } else {
                yaw2 = mc.player.getYaw();
            }

            double d6 = MathHelper.wrapDegrees(Math.toDegrees(direction(yaw2, movementFromKey, movementFromKey2)));
            float maxValue = Float.MAX_VALUE;
            float movementFromKey3 = -1.0F;
            float movementFromKey4 = 0.0F;
            float movementFromKey5 = 0.0F;

            while (!(movementFromKey3 > 1.0F) && (movementFromKey3 == 1.0F || 1.0F > movementFromKey3)) {
                float maxValue2 = maxValue;
                float movementFromKey6 = -1.0F;
                float movementFromKey7 = movementFromKey4;
                float movementFromKey8 = movementFromKey5;

                while (!(movementFromKey6 > 1.0F) && (movementFromKey6 == 1.0F || 1.0F > movementFromKey6)) {
                    float maxValue3;
                    float movementFromKey9;
                    float movementFromKey10;
                    if (!(movementFromKey6 > 0.0F) && movementFromKey6 == 0.0F && !(movementFromKey3 > 0.0F) && movementFromKey3 == 0.0F) {
                        maxValue3 = maxValue2;
                        movementFromKey9 = movementFromKey7;
                        movementFromKey10 = movementFromKey8;
                    } else {
                        double maxValue4 = Math.abs(
                            MathHelper.wrapDegrees(d6 - MathHelper.wrapDegrees(Math.toDegrees(direction(mc.player.getYaw(), movementFromKey3, movementFromKey6))))
                        );
                        if (maxValue4 > (double)maxValue2) {
                            maxValue3 = maxValue2;
                            movementFromKey9 = movementFromKey7;
                            movementFromKey10 = movementFromKey8;
                        } else if (maxValue4 == (double)maxValue2) {
                            maxValue3 = maxValue2;
                            movementFromKey9 = movementFromKey7;
                            movementFromKey10 = movementFromKey8;
                        } else if ((double)maxValue2 > maxValue4) {
                            maxValue3 = (float)maxValue4;
                            movementFromKey9 = movementFromKey6;
                            movementFromKey10 = movementFromKey3;
                        } else {
                            maxValue3 = maxValue2;
                            movementFromKey9 = movementFromKey7;
                            movementFromKey10 = movementFromKey8;
                        }
                    }

                    float movementFromKey11 = movementFromKey6 + 1.0F;
                    maxValue2 = maxValue3;
                    movementFromKey6 = movementFromKey11;
                    movementFromKey7 = movementFromKey9;
                    movementFromKey8 = movementFromKey10;
                }

                float movementFromKey9 = movementFromKey3 + 1.0F;
                maxValue = maxValue2;
                movementFromKey3 = movementFromKey9;
                movementFromKey4 = movementFromKey7;
                movementFromKey5 = movementFromKey8;
            }

            KeyBinding forwardKey = mc.options.forwardKey;
            boolean flag;
            if (!(movementFromKey5 > 0.0F)) {
                flag = false;
            } else {
                flag = true;
            }

            forwardKey.setPressed(flag);
            KeyBinding backKey = mc.options.backKey;
            boolean flag1;
            if (!(movementFromKey5 > 0.0F) && movementFromKey5 != 0.0F && 0.0F > movementFromKey5) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            backKey.setPressed(flag1);
            KeyBinding leftKey = mc.options.leftKey;
            boolean flag2;
            if (!(movementFromKey4 > 0.0F)) {
                flag2 = false;
            } else {
                flag2 = true;
            }

            leftKey.setPressed(flag2);
            KeyBinding rightKey = mc.options.rightKey;
            boolean flag3;
            if (!(movementFromKey4 > 0.0F) && movementFromKey4 != 0.0F && 0.0F > movementFromKey4) {
                flag3 = true;
            } else {
                flag3 = false;
            }

            rightKey.setPressed(flag3);
        }
    }

    public static float getDirection() {
        float yaw = mc.player.getYaw();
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

        float yaw2;
        if (!(f2 > 0.0F) && f2 == 0.0F) {
            float yaw3;
            if (!mc.player.input.playerInput.left()) {
                yaw3 = yaw;
            } else {
                yaw3 = yaw - 90.0F;
            }

            if (!mc.player.input.playerInput.right()) {
                yaw2 = yaw3;
            } else {
                yaw2 = yaw3 + 90.0F;
            }
        } else {
            float yaw3;
            if (!mc.player.input.playerInput.left()) {
                yaw3 = yaw;
            } else {
                yaw3 = yaw - f2 * 45.0F;
            }

            if (!mc.player.input.playerInput.right()) {
                yaw2 = yaw3;
            } else {
                yaw2 = yaw3 + f2 * 45.0F;
            }
        }

        float yaw3;
        if (!(f2 > 0.0F)) {
            if (f2 != 0.0F) {
                if (0.0F > f2) {
                    yaw3 = yaw2 + -180.0F;
                } else {
                    yaw3 = yaw2;
                }
            } else {
                yaw3 = yaw2;
            }
        } else {
            yaw3 = yaw2;
        }

        return (float)Math.toRadians((double)yaw3);
    }

    public static float calcAirResistance(float var0, float var1) {
        return var0 * MathHelper.clamp(var1, 0.0F, 1.0F);
    }

    public static float calcMoveYaw(float viewYaw, float forward, float strafe) {
        return forward == 0.0F && strafe == 0.0F ? viewYaw : MathHelper.wrapDegrees(viewYaw - (float)Math.toDegrees(Math.atan2((double)strafe, (double)forward)));
    }

    public static double[] calculateDirection(double vulcanSpeed) {
        float[] movementFromKeys = getMovementFromKeys();
        return calculateDirection(movementFromKeys[0], movementFromKeys[1], vulcanSpeed);
    }

    public static double[] calculateDirection(float movementFromKey, float movementFromKey2, double vulcanSpeed) {
        float yaw = mc.player.getYaw();
        float yaw2;
        float movementFromKey3;
        float movementFromKey4;
        if (!(movementFromKey > 0.0F) && movementFromKey == 0.0F) {
            yaw2 = yaw;
            movementFromKey3 = movementFromKey2;
            movementFromKey4 = movementFromKey;
        } else {
            float yaw3;
            if (!(movementFromKey2 > 0.0F)) {
                if (!(movementFromKey2 > 0.0F)) {
                    if (movementFromKey2 != 0.0F) {
                        if (0.0F > movementFromKey2) {
                            float f5;
                            if (!(movementFromKey > 0.0F)) {
                                f5 = -45.0F;
                            } else {
                                f5 = 45.0F;
                            }

                            yaw3 = f5 + yaw;
                        } else {
                            yaw3 = yaw;
                        }
                    } else {
                        yaw3 = yaw;
                    }
                } else {
                    yaw3 = yaw;
                }
            } else {
                float f6;
                if (!(movementFromKey > 0.0F)) {
                    f6 = 45.0F;
                } else {
                    f6 = -45.0F;
                }

                yaw3 = f6 + yaw;
            }

            float movementFromKey5;
            if (!(movementFromKey > 0.0F)) {
                movementFromKey5 = -1.0F;
            } else {
                movementFromKey5 = 1.0F;
            }

            yaw2 = yaw3;
            movementFromKey3 = 0.0F;
            movementFromKey4 = movementFromKey5;
        }

        double sin = Math.sin(Math.toRadians((double)(yaw2 + 90.0F)));
        double cos = Math.cos(Math.toRadians((double)(yaw2 + 90.0F)));
        return new double[]{sin * (double)movementFromKey3 * vulcanSpeed + cos * (double)movementFromKey4 * vulcanSpeed, sin * (double)movementFromKey4 * vulcanSpeed - cos * (double)movementFromKey3 * vulcanSpeed};
    }

    public static void setSpeed(double speed) {
        if (mc.player != null) {
            float yaw = mc.player.getYaw();
            double yaw2 = Math.toRadians((double)yaw);
            Vec2f movementInput = mc.player.input.getMovementInput();
            float y = movementInput.y;
            float x = movementInput.x;
            double d1;
            double d2;
            if (y > 0.0F) {
                d1 = 0.0 + speed * Math.cos(yaw2);
                d2 = 0.0 - speed * Math.sin(yaw2);
            } else {
                d1 = 0.0;
                d2 = 0.0;
            }

            double d3;
            double d4;
            if (!(y > 0.0F)) {
                if (y != 0.0F) {
                    if (0.0F > y) {
                        double d19 = d2 + Math.sin(yaw2) * speed;
                        d3 = d1 - speed * Math.cos(yaw2);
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
            if (x > 0.0F) {
                double d17 = d4 + speed * Math.cos(yaw2);
                d5 = d3 + speed * Math.sin(yaw2);
                d6 = d17;
            } else {
                d5 = d3;
                d6 = d4;
            }

            double d8;
            double d7;
            if (!(x > 0.0F)) {
                if (x != 0.0F) {
                    if (0.0F > x) {
                        double d18 = d6 - speed * Math.cos(yaw2);
                        d7 = d5 - speed * Math.sin(yaw2);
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
            if (x > 0.0F) {
                if (y > 0.0F) {
                    d9 = speed * Math.sin(Math.toRadians((double)(yaw + 45.0F)));
                    d10 = speed * Math.cos(Math.toRadians((double)(yaw + 45.0F)));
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
            if (!(x > 0.0F)) {
                if (x != 0.0F) {
                    if (0.0F > x) {
                        if (y > 0.0F) {
                            d11 = -Math.sin(Math.toRadians((double)(yaw - 45.0F))) * speed;
                            d12 = -Math.cos(Math.toRadians((double)(yaw - 45.0F))) * speed;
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
            if (x > 0.0F) {
                if (!(y > 0.0F)) {
                    if (y != 0.0F) {
                        if (0.0F > y) {
                            d13 = -Math.sin(Math.toRadians((double)(yaw + 135.0F))) * speed;
                            d14 = -Math.cos(Math.toRadians((double)(yaw + 135.0F))) * speed;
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
            if (!(x > 0.0F)) {
                if (x != 0.0F) {
                    if (0.0F > x) {
                        if (!(y > 0.0F)) {
                            if (y != 0.0F) {
                                if (0.0F > y) {
                                    d15 = speed * Math.sin(Math.toRadians((double)(yaw - 135.0F)));
                                    d16 = speed * Math.cos(Math.toRadians((double)(yaw - 135.0F)));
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
