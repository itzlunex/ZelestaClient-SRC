package zelesta.topka.features.module.impl.movement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.MovementUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Scaffold",
    desc = "Auto-bridges below you",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Scaffold extends Module {
    private static volatile boolean nativeModuleGate = true;
    public final ModeSetting technique = new ModeSetting(this, "Technique", "Normal", "Breezily", "Eagle", "Telly", "Blatant");
    public final NumberSetting edgeDistance = new NumberSetting(this, "Edge distance", 0.45F, 0.25F, 0.49F, 0.01F)
        .setVisible(() -> this.technique.is("Breezily"));
    public final NumberSetting edgeJitter = new NumberSetting(this, "Edge jitter", 0.025F, 0.0F, 0.05F, 0.005F).setVisible(() -> this.technique.is("Breezily"));
    public final NumberSetting turnSpeed = new NumberSetting(this, "Turn speed", 80.0F, 20.0F, 180.0F, 5.0F)
        .setVisible(() -> this.technique.is("Normal") || this.technique.is("Breezily"));
    public final NumberSetting extend = new NumberSetting(this, "Extend", 1.0F, 0.0F, 3.0F, 1.0F).setVisible(() -> this.technique.is("Blatant"));
    public final NumberSetting placeDelay = new NumberSetting(this, "Place delay", 0.0F, 0.0F, 500.0F, 10.0F);
    public final ModeSetting switchMode = new ModeSetting(this, "Switch", "Silent", "Normal", "Inventory", "None");
    public final ModeSetting sameY = new ModeSetting(this, "Same Y", "Off", "On", "Update on jump");
    public final BooleanSetting autoJump = new BooleanSetting(this, "Auto jump", false).setVisible(() -> !this.technique.is("Telly"));
    public final BooleanSetting allowSneak = new BooleanSetting(this, "Allow sneaking", false);
    public final BooleanSetting safeWalk = new BooleanSetting(this, "Safe walk", true)
        .setVisible(() -> !this.technique.is("Eagle") && !this.technique.is("Telly"));
    public final BooleanSetting render = new BooleanSetting(this, "Render", true);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom").setVisible(() -> this.render.getValue());
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> this.render.getValue() && this.colorMode.is("Rainbow"));
    public final NumberSetting fillOpacity = new NumberSetting(this, "Fill opacity", 0.3F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.render.getValue());
    public final ColorSetting fillColor = new ColorSetting(this, "Fill color", -11746561)
        .setVisible(() -> this.render.getValue() && this.colorMode.is("Custom"));
    public final ColorSetting lineColor = new ColorSetting(this, "Line color", -1640449)
        .setVisible(() -> this.render.getValue() && this.colorMode.is("Custom"));
    private static final long LONG_VALUE_23 = 600L;
    private static final int MIN_VALUE = Integer.MIN_VALUE;
    private static final int INT_VALUE_58 = 20;
    private static final int INT_VALUE_59 = 10;
    private static final float FLOAT_VALUE_25 = 45.0F;
    private static final double[] DOUBLE_VALUES_2 = new double[]{0.0, -0.15, 0.15, -0.3, 0.3, -0.42, 0.42};
    private final BufferAllocator bufferAllocator6 = new BufferAllocator(4096);
    private final CooldownTimer cooldownTimer16 = new CooldownTimer();
    private final CooldownTimer cooldownTimer17 = new CooldownTimer();
    private final List<Scaffold.Data_nv> list5 = new ArrayList<>();
    private Scaffold.Data_me placement;
    private Rotation rotation3;
    private int minValue = Integer.MIN_VALUE;
    private int intValue60;
    private int intValue61;
    private long placeDelay3;
    private int blockSlot = -1;
    private int selectedSlot12 = -1;
    private int selectedSlot13 = -1;
    private float floatValue7;
    private double doubleValue14 = 0.45;
    private long lastTime16;

    public static Scaffold get() {
        return Modules.get(Scaffold.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (nativeModuleGate && mc.player != null && mc.world != null) {
            boolean isBridging = this.isBridging();
            if (!isBridging) {
                if (this.technique.is("Breezily")) {
                    this.tickSafeWalk(moveInputEvent);
                }

                boolean flag1;
                if (!this.autoJump.getValue() && (!this.technique.is("Telly") || !this.hasBlocks())) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                label90:
                if (flag1 && mc.player.isOnGround()) {
                    float forward = moveInputEvent.getForward();
                    if (!(forward > 0.0F) && forward == 0.0F) {
                        float strafe = moveInputEvent.getStrafe();
                        if (!(strafe > 0.0F) && strafe == 0.0F) {
                            break label90;
                        }
                    }

                    PlayerInput input = moveInputEvent.getInput();
                    moveInputEvent.setInput(
                        new PlayerInput(
                            input.forward(),
                            input.backward(),
                            input.left(),
                            input.right(),
                            true,
                            input.sneak(),
                            input.sprint()
                        )
                    );
                }
            }

            if (RotationComponent.isRotating()) {
                MovementUtil.fixMovement(moveInputEvent, mc.player.getYaw(), this.viewYaw());
            }

            if (!isBridging) {
                PlayerInput input = moveInputEvent.getInput();
                boolean flag2 = input.sneak();
                boolean flag3 = input.sprint();
                boolean flag4;
                if (!this.technique.is("Normal") && !this.technique.is("Breezily")) {
                    flag4 = false;
                } else {
                    flag4 = true;
                }

                boolean flag5;
                if (this.intValue60 <= 0) {
                    flag5 = flag3;
                } else if (!flag4) {
                    flag5 = flag3;
                } else {
                    mc.player.setSprinting(false);
                    flag5 = false;
                }

                boolean flag6 = this.technique.is("Eagle");
                boolean flag7;
                if (!flag6 && (flag4 == flag6 || !this.safeWalk.getValue())) {
                    flag7 = false;
                } else {
                    flag7 = true;
                }

                boolean flag8;
                if (!flag7) {
                    flag8 = flag2;
                } else if (input.jump()) {
                    flag8 = flag2;
                } else if (!mc.player.isOnGround()) {
                    flag8 = flag2;
                } else if (!this.hasBlocks()) {
                    flag8 = flag2;
                } else {
                    flag8 = !this.isNearEdge() ? flag2 : true;
                }

                moveInputEvent.setInput(
                    new PlayerInput(
                        input.forward(),
                        input.backward(),
                        input.left(),
                        input.right(),
                        input.jump(),
                        flag8,
                        flag5
                    )
                );
            }
        }
    }

    private int findBlockSlot(int var1, int var2) {
        int i = -1;
        int j = var1;
        int count = 0;

        while (j < var2) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            int l;
            int count2;
            if (this.isUsableBlock(stack)) {
                if (stack.getCount() <= count) {
                    l = i;
                    count2 = count;
                } else {
                    int count3 = stack.getCount();
                    l = j;
                    count2 = count3;
                }
            } else {
                l = i;
                count2 = count;
            }

            int k1 = j + 1;
            i = l;
            j = k1;
            count = count2;
        }

        return i;
    }

    private boolean isReplaceable(BlockState blockState) {
        boolean flag1;
        if (!blockState.isReplaceable()) {
            boolean flag;
            label15: {
                if (blockState.isOf(Blocks.SNOW)) {
                    int j = (Integer)blockState.get(SnowBlock.LAYERS);
                    if (j < 8) {
                        flag = true;
                        break label15;
                    }
                }

                flag = false;
            }

            flag1 = flag;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private int[] solidColors(int lineColor) {
        return new int[]{lineColor, lineColor, lineColor, lineColor};
    }

    private boolean isUnstable() {
        boolean flag;
        if (mc.player.isOnGround() && !this.isNearEdge()) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private void tickSafeWalk(MoveInputEvent moveInputEvent) {
        PlayerInput input = moveInputEvent.getInput();
        if (input.forward() && !input.sneak()) {
            BlockPos pos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() + -0.01, mc.player.getZ());
            long now = System.currentTimeMillis();
            if (!mc.world.getBlockState(pos).isAir()) {
                if (now - this.lastTime16 > 500L) {
                    return;
                }
            } else {
                this.lastTime16 = now;
            }

            float f6;
            label125: {
                float f1;
                label142: {
                    float f2;
                    int k;
                    double x = mc.player.getX();
                    double x2 = Math.floor(mc.player.getX());
                    double z = mc.player.getZ();
                    double z2 = Math.floor(mc.player.getZ());
                    double d4 = this.doubleValue14;
                    int j = Math.floorMod(Math.round(this.viewYaw() / 90.0F), 4);
                    label122:
                    if (j != 0) {
                        float f4;
                        int l;
                        if (j != 2) {
                            if (j != 3) {
                                float f;
                                if (z - z2 > 1.0 - d4) {
                                    f = 1.0F;
                                } else {
                                    f = 0.0F;
                                }

                                if (z - z2 > d4) {
                                    f1 = f;
                                    break label142;
                                }

                                if (z - z2 == d4) {
                                    f1 = f;
                                    break label142;
                                }

                                int j1 = !(d4 > z - z2) ? 1 : -1;
                                f2 = f;
                                k = j1;
                                break label122;
                            }

                            float f3;
                            if (z - z2 > 1.0 - d4) {
                                f3 = -1.0F;
                            } else {
                                f3 = 0.0F;
                            }

                            if (z - z2 > d4) {
                                f1 = f3;
                                break label142;
                            }

                            if (z - z2 == d4) {
                                f1 = f3;
                                break label142;
                            }

                            int i1 = !(d4 > z - z2) ? 1 : -1;
                            f4 = f3;
                            l = i1;
                        } else {
                            float f5;
                            if (x - x2 > 1.0 - d4) {
                                f5 = -1.0F;
                            } else {
                                f5 = 0.0F;
                            }

                            if (x - x2 > d4) {
                                f1 = f5;
                                break label142;
                            }

                            if (x - x2 == d4) {
                                f1 = f5;
                                break label142;
                            }

                            int k1 = !(d4 > x - x2) ? 1 : -1;
                            f4 = f5;
                            l = k1;
                        }

                        if (l >= 0) {
                            f6 = f4;
                        } else {
                            f6 = 1.0F;
                        }
                        break label125;
                    } else {
                        float f7;
                        if (x - x2 > 1.0 - d4) {
                            f7 = 1.0F;
                        } else {
                            f7 = 0.0F;
                        }

                        if (x - x2 > d4) {
                            f1 = f7;
                            break label142;
                        }

                        if (x - x2 == d4) {
                            f1 = f7;
                            break label142;
                        }

                        int l1 = !(d4 > x - x2) ? 1 : -1;
                        f2 = f7;
                        k = l1;
                    }

                    if (k >= 0) {
                        f6 = f2;
                    } else {
                        f6 = -1.0F;
                    }
                    break label125;
                }

                f6 = f1;
            }

            if (f6 > 0.0F || f6 != 0.0F) {
                float f8 = this.floatValue7;
                if (f6 > f8 || f6 != f8) {
                    this.floatValue7 = f6;
                    this.doubleValue14 = (double)this.edgeDistance.getValue().floatValue()
                        + ThreadLocalRandom.current()
                            .nextDouble((double)(-this.edgeJitter.getValue()), (double)this.edgeJitter.getValue().floatValue() + 1.0E-6);
                }
            }

            moveInputEvent.setStrafe(-this.floatValue7);
        }
    }

    private boolean isNearEdge() {
        boolean flag;
        if (this.hasGroundAt(mc.player.getVelocity().multiply(1.5))) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private boolean isObstructed(BlockPos pos) {
        Box box = new Box(pos);
        Iterator iterator = mc.world.getEntities().iterator();

        boolean flag;
        while (true) {
            if (iterator.hasNext()) {
                Object object = iterator.next();
                if (((Entity)object).isSpectator()
                    || !((Entity)object).isAlive()
                    || object instanceof ItemEntity
                    || object instanceof ExperienceOrbEntity
                    || !((Entity)object).getBoundingBox().intersects(box)) {
                    continue;
                }

                flag = true;
                break;
            }

            flag = false;
            break;
        }

        return flag;
    }

    private boolean isUsableBlock(ItemStack offHandStack) {
        Item item = offHandStack.getItem();
        boolean flag1;
        if (item instanceof BlockItem) {
            Block block = ((BlockItem)item).getBlock();
            boolean flag;
            if (!(block instanceof FallingBlock)
                && !(block instanceof BlockWithEntity)
                && !(block instanceof TntBlock)
                && Block.isShapeFullCube(block.getDefaultState().getCollisionShape(mc.world, BlockPos.ORIGIN))) {
                flag = true;
            } else {
                flag = false;
            }

            flag1 = flag;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();
        int i = colorMode.hashCode();
        int j;
        if (i != -1656737386) {
            if (i == 2029746065 && colorMode.equals("Custom")) {
                j = 1;
            } else {
                j = -1;
            }
        } else {
            j = !colorMode.equals("Rainbow") ? -1 : 0;
        }

        int k;
        if (j != 0) {
            if (j != 1) {
                k = GlassTheme.getVisualColor();
            } else {
                k = this.fillColor.getValue();
            }
        } else {
            k = ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
        }

        return k;
    }

    private void renderBox(Immediate consumers, Matrix4f matrix, Vec3d cameraPos, Box box, float var5) {
        int i;
        if (!this.colorMode.is("Custom")) {
            i = this.currentColor();
        } else {
            i = this.fillColor.getValue();
        }

        int lineColor;
        if (!this.colorMode.is("Custom")) {
            lineColor = this.currentColor();
        } else {
            lineColor = this.lineColor.getValue();
        }

        int[] colors = this.solidColors(i);
        int[] colors2 = this.solidColors(lineColor);
        VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_FILL_LAYER);
        double minX = box.minX;
        double x = cameraPos.x;
        double minY = box.minY;
        double y = cameraPos.y;
        double minZ = box.minZ;
        double z = cameraPos.z;
        double maxX = box.maxX;
        double x2 = cameraPos.x;
        double maxY = box.maxY;
        double y2 = cameraPos.y;
        double maxZ = box.maxZ;
        double z2 = cameraPos.z;
        float fillOpacity = this.fillOpacity.getValue();
        EntityEsp.drawBoxFill(buffer, matrix, minX - x, minY - y, minZ - z, maxX - x2, maxY - y2, maxZ - z2, colors, (int)(fillOpacity * 255.0F * var5));
        VertexConsumer buffer2 = consumers.getBuffer(EntityEsp.BOX_LINE_LAYER);
        double minX2 = box.minX;
        double x3 = cameraPos.x;
        double minY2 = box.minY;
        double y3 = cameraPos.y;
        double minZ2 = box.minZ;
        double z3 = cameraPos.z;
        double maxX2 = box.maxX;
        double x4 = cameraPos.x;
        double maxY2 = box.maxY;
        double y4 = cameraPos.y;
        double maxZ2 = box.maxZ;
        double z4 = cameraPos.z;
        EntityEsp.drawBoxOutline(
            buffer2, matrix, minX2 - x3, minY2 - y3, minZ2 - z3, maxX2 - x4, maxY2 - y4, maxZ2 - z4, colors2, (int)(var5 * 230.0F), 1000000.0, 0.0
        );
    }

    private void restoreSlot() {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.blockSlot != -1) {
                this.swapSlots(this.blockSlot, this.selectedSlot12);
            }

            if (this.selectedSlot13 != -1) {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot13);
            }
        }
    }

    private void resetState() {
        this.placement = null;
        this.rotation3 = null;
        this.minValue = Integer.MIN_VALUE;
        this.intValue60 = 0;
        this.intValue61 = 0;
        this.placeDelay3 = 0L;
        this.cooldownTimer17.reset();
        this.blockSlot = -1;
        this.selectedSlot12 = -1;
        this.selectedSlot13 = -1;
        this.list5.clear();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate && mc.player != null && mc.world != null && mc.interactionManager != null) {
            long now = System.currentTimeMillis();
            this.list5.removeIf(data -> now - data.time() >= 600L);
            if (this.intValue60 > 0) {
                this.intValue60--;
            }

            int j;
            if (!mc.player.isOnGround()) {
                j = this.intValue61 + 1;
            } else {
                j = 0;
            }

            this.intValue61 = j;
            this.placement = null;
            if (!this.isBridging() && this.hasBlocks()) {
                float[] movementInput;
                boolean flag;
                label110: {
                    movementInput = this.movementInput();
                    float f = movementInput[0];
                    if (!(f > 0.0F) && f == 0.0F) {
                        float f1 = movementInput[1];
                        if (!(f1 > 0.0F) && f1 == 0.0F) {
                            flag = false;
                            break label110;
                        }
                    }

                    flag = true;
                }

                boolean flag1;
                if (!flag && mc.options.jumpKey.isPressed()) {
                    flag1 = true;
                } else {
                    flag1 = false;
                }

                boolean flag2;
                if (this.technique.is("Telly") && flag) {
                    flag2 = true;
                } else {
                    flag2 = false;
                }

                int k = this.targetY(flag1, flag2);
                if (!this.technique.is("Eagle")) {
                    if (!flag2 || this.intValue61 >= 2) {
                        boolean flag3 = this.technique.is("Blatant");
                        List list = this.predictPositions(k, movementInput);
                        float viewYaw;
                        if (!flag) {
                            viewYaw = this.viewYaw();
                        } else {
                            viewYaw = MovementUtil.calcMoveYaw(this.viewYaw(), movementInput[0], movementInput[1]);
                        }

                        float f3 = MathHelper.wrapDegrees((float)Math.round(viewYaw / 45.0F) * 45.0F + 180.0F);
                        Iterator iterator = list.iterator();

                        while (iterator.hasNext()) {
                            this.placement = this.findPlacement((BlockPos)iterator.next(), f3);
                            if (this.placement != null) {
                                break;
                            }
                        }

                        if (!flag3) {
                            if (this.placement == null) {
                                if (this.intValue60 > 0 && !list.isEmpty()) {
                                    this.intValue60 = 10;
                                }
                            } else {
                                this.rotation3 = this.placement.rotation();
                                this.intValue60 = 10;
                            }

                            if (this.intValue60 != 0 && this.rotation3 != null) {
                                float turnSpeed;
                                if (!flag2 && !this.isUnstable()) {
                                    turnSpeed = this.turnSpeed.getValue();
                                } else {
                                    turnSpeed = 180.0F;
                                }

                                RotationComponent.update(this.rotation3, turnSpeed, 45.0F, 3, 20);
                                BlockHitResult crosshairHit = this.findCrosshairHit(list, k);
                                if (crosshairHit != null) {
                                    this.tryPlace(crosshairHit, flag1);
                                }
                            }
                        } else {
                            this.intValue60 = 0;
                            if (this.placement != null) {
                                this.tryPlace(this.placement.hit(), flag1);
                            }
                        }
                    } else if (this.intValue60 > 0) {
                        RotationComponent.update(new Rotation(this.viewYaw(), mc.player.getPitch()), 180.0F, 45.0F, 3, 20);
                    }
                } else {
                    this.intValue60 = 0;
                    BlockHitResult rotationHit = this.findRotationHit(k);
                    if (rotationHit != null) {
                        this.tryPlace(rotationHit, flag1);
                    }
                }
            } else {
                this.intValue60 = 0;
                this.rotation3 = null;
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (this.render.getValue() && mc.player != null && mc.world != null && (this.placement != null || !this.list5.isEmpty())) {
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator6);
            long now = System.currentTimeMillis();

            for (Scaffold.Data_nv data : this.list5) {
                this.renderBox(consumers, positionMatrix, cameraPos, new Box(data.pos()), 1.0F - (float)(now - data.time()) / 600.0F);
            }

            if (this.placement != null) {
                this.renderBox(consumers, positionMatrix, cameraPos, new Box(this.placement.hit().getBlockPos().offset(this.placement.hit().getSide())), 1.0F);
            }

            consumers.draw();
        }
    }

    private boolean placeBlock(BlockHitResult rotationHit) {
        PlayerInventory inventory = mc.player.getInventory();
        Hand offHand;
        if (!this.isUsableBlock(mc.player.getOffHandStack())) {
            if (!this.isUsableBlock(mc.player.getMainHandStack())) {
                if (!this.switchMode.is("None")) {
                    int selectedSlot = inventory.getSelectedSlot();
                    int blockSlot = this.findBlockSlot(0, 9);
                    if (blockSlot != -1) {
                        if (this.selectedSlot13 == -1) {
                            this.selectedSlot13 = selectedSlot;
                        }

                        inventory.setSelectedSlot(blockSlot);
                        boolean flag = this.interactBlock(Hand.MAIN_HAND, rotationHit);
                        if (this.switchMode.is("Silent")) {
                            inventory.setSelectedSlot(selectedSlot);
                            this.selectedSlot13 = -1;
                        }

                        return flag;
                    }

                    this.selectSlot(selectedSlot);
                }

                return false;
            }

            offHand = Hand.MAIN_HAND;
        } else {
            offHand = Hand.OFF_HAND;
        }

        return this.interactBlock(offHand, rotationHit);
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (mc.player != null
            && mc.world != null
            && this.technique.is("Blatant")
            && this.safeWalk.getValue()
            && !this.isBridging()
            && !mc.options.jumpKey.isPressed()
            && this.hasBlocks()) {
            SafeWalk.clampToLedge(moveEvent);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreSlot();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    private boolean isBridging() {
        boolean flag;
        if (!mc.player.getAbilities().flying && !mc.player.isSpectator() && (!mc.options.sneakKey.isPressed() || this.allowSneak.getValue())
            )
         {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private void tryPlace(BlockHitResult rotationHit, boolean var2) {
        BlockPos pos = rotationHit.getBlockPos().offset(rotationHit.getSide());
        if (this.cooldownTimer16.finished((double)this.placeDelay3) && !this.isObstructed(pos) && this.placeBlock(rotationHit)) {
            this.list5.add(new Scaffold.Data_nv(pos, System.currentTimeMillis()));
            this.cooldownTimer16.reset();
            this.placeDelay3 = this.placeDelay.getValue().longValue();
            if (this.technique.is("Eagle")) {
                this.placeDelay3 = this.placeDelay3 + ThreadLocalRandom.current().nextLong(40L, 91L);
            }

            if (var2 && this.technique.is("Blatant")) {
                if (!this.cooldownTimer17.finished(1500.0)) {
                    mc.player.setVelocity(0.0, 0.42, 0.0);
                } else {
                    mc.player.setVelocity(0.0, -0.28, 0.0);
                    this.cooldownTimer17.reset();
                }
            }
        }
    }

    private float[] movementInput() {
        float f4;
        float[] afloat1;
        if (mc.currentScreen == null) {
            float f;
            if (!mc.options.forwardKey.isPressed()) {
                f = 0.0F;
            } else {
                f = 1.0F;
            }

            float f1;
            if (!mc.options.backKey.isPressed()) {
                f1 = 0.0F;
            } else {
                f1 = 1.0F;
            }

            float f2;
            if (!mc.options.leftKey.isPressed()) {
                f2 = 0.0F;
            } else {
                f2 = 1.0F;
            }

            float f3;
            if (!mc.options.rightKey.isPressed()) {
                f3 = 0.0F;
            } else {
                f3 = 1.0F;
            }

            float[] afloat = new float[]{f - f1, 0.0F};
            f4 = f2 - f3;
            afloat1 = afloat;
        } else {
            float[] afloat2 = new float[]{0.0F, 0.0F};
            f4 = 0.0F;
            afloat1 = afloat2;
        }

        afloat1[1] = f4;
        return afloat1;
    }

    private float viewYaw() {
        float yaw;
        if (!FreeLookComponent.active) {
            yaw = mc.player.getYaw();
        } else {
            yaw = FreeLookComponent.freeYaw;
        }

        return yaw;
    }

    private BlockHitResult findRotationHit(int var1) {
        BlockHitResult hit = this.raycast(mc.player.getYaw(), mc.player.getPitch());
        if (hit.getType() == Type.BLOCK && this.canPlaceAgainst(hit.getBlockPos())) {
            BlockPos pos = hit.getBlockPos().offset(hit.getSide());
            if (pos.getY() == var1 && this.isReplaceable(mc.world.getBlockState(pos))) {
                int x = pos.getX();
                double x2 = mc.player.getX();
                int z = pos.getZ();
                double z2 = mc.player.getZ();
                BlockHitResult hit2;
                if (!(((double)z + 0.5 - z2) * ((double)z + 0.5 - z2) + ((double)x + 0.5 - x2) * ((double)x + 0.5 - x2) > 2.25)
                    && (
                        ((double)z + 0.5 - z2) * ((double)z + 0.5 - z2) + ((double)x + 0.5 - x2) * ((double)x + 0.5 - x2) == 2.25
                            || 2.25 > ((double)z + 0.5 - z2) * ((double)z + 0.5 - z2) + ((double)x + 0.5 - x2) * ((double)x + 0.5 - x2)
                    )) {
                    hit2 = hit;
                } else {
                    hit2 = null;
                }

                return hit2;
            }
        }

        return null;
    }

    private int targetY(boolean var1, boolean var2) {
        int i = MathHelper.floor(mc.player.getY() + 0.001);
        if ((!this.sameY.is("Off") || var2) && !var1) {
            int minValue = this.minValue;
            if (minValue != Integer.MIN_VALUE
                && i + -1 >= this.minValue
                && !mc.player.isOnGround()
                && (!this.sameY.is("Update on jump") || !mc.options.jumpKey.isPressed())) {
                return this.minValue;
            }
        }

        this.minValue = i + -1;
        return this.minValue;
    }

    private Vec3d horizontalMotion() {
        return new Vec3d(mc.player.getX() - mc.player.lastX, 0.0, mc.player.getZ() - mc.player.lastZ);
    }

    private List<BlockPos> predictPositions(int n, float[] fArray) {
        ArrayList<BlockPos> list = new ArrayList<>();
        Vec3d horizontalMotion = this.horizontalMotion();

        for (int i = 0; i <= 2; i++) {
            this.addIfReplaceable(
                list,
                BlockPos.ofFloored(
                    mc.player.getX() + (double)i * horizontalMotion.x, (double)n, mc.player.getZ() + (double)i * horizontalMotion.z
                )
            );
        }

        float f;
        float f2;
        if (this.technique.is("Blatant") && ((f2 = fArray[0]) > 0.0F || f2 != 0.0F || (f = fArray[1]) > 0.0F || f != 0.0F)) {
            double d = Math.toRadians((double)MovementUtil.calcMoveYaw(this.viewYaw(), fArray[0], fArray[1]));

            for (int i = 1; i <= this.extend.getValue().intValue(); i++) {
                this.addIfReplaceable(
                    list,
                    BlockPos.ofFloored(
                        mc.player.getX() - (double)i * Math.sin(d), (double)n, mc.player.getZ() + (double)i * Math.cos(d)
                    )
                );
            }
        }

        int n2 = list.size();

        for (int i = 0; i < n2; i++) {
            Object object = list.get(i);
            if (!this.hasNeighbor((BlockPos)object)) {
                ArrayList<BlockPos> list2 = new ArrayList<>();
                Iterator<Direction> iterator = Direction.Type.HORIZONTAL.iterator();

                while (iterator.hasNext()) {
                    list2.add(((BlockPos)object).offset(iterator.next()));
                }

                list2.sort(Comparator.comparingDouble(pos -> pos.getSquaredDistance(mc.player.getEntityPos())));
                list2.forEach(pos -> this.addIfReplaceable(list, pos));
            }
        }

        return list;
    }

    private static float yawTowards(double x, double z) {
        return (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90.0);
    }

    private static float pitchTowards(double x, double y, double z) {
        return (float)(-Math.toDegrees(Math.atan2(y, Math.hypot(x, z))));
    }

    private Scaffold.Data_me findPlacement(BlockPos pos, float var2) {
        Vec3d eyePos = mc.player.getEyePos();
        double blockInteractionRange = mc.player.getBlockInteractionRange();
        Rotation rotation = new Rotation(mc.player);
        ArrayList list = new ArrayList();

        for (Direction direction : Direction.values()) {
            BlockPos blockPos = pos.offset(direction);
            if (this.canPlaceAgainst(blockPos)) {
                Direction opposite = direction.getOpposite();
                Vec3d vec = Vec3d.of(opposite.getVector());
                Vec3d vec2 = Vec3d.ofCenter(blockPos).add(vec.multiply(0.5));
                double dot = eyePos.subtract(vec2).dotProduct(vec);
                if (dot > 0.02 || dot != 0.02 && !(0.02 > dot)) {
                    for (double d2 : DOUBLE_VALUES_2) {
                        for (double d3 : DOUBLE_VALUES_2) {
                            double d4;
                            if (opposite.getAxis() != Axis.X) {
                                d4 = d2;
                            } else {
                                d4 = 0.0;
                            }

                            double d5;
                            if (opposite.getAxis() != Axis.Y) {
                                if (opposite.getAxis() != Axis.X) {
                                    d5 = d3;
                                } else {
                                    d5 = d2;
                                }
                            } else {
                                d5 = 0.0;
                            }

                            double d6;
                            if (opposite.getAxis() != Axis.Z) {
                                d6 = d3;
                            } else {
                                d6 = 0.0;
                            }

                            Vec3d vec3 = vec2.add(d4, d5, d6);
                            if (!(eyePos.distanceTo(vec3) > blockInteractionRange)) {
                                Vec3d vec4 = vec3.subtract(eyePos);
                                Rotation rotation2 = new Rotation(
                                    yawTowards(vec4.x, vec4.z),
                                    MathHelper.clamp(pitchTowards(vec4.x, vec4.y, vec4.z), -89.5F, 89.5F)
                                );
                                float delta = rotation.getDelta(rotation2);
                                float f1 = Math.abs(MathHelper.wrapDegrees(rotation2.yaw - var2));
                                BlockHitResult hit = new BlockHitResult(vec3, opposite, blockPos, false);
                                list.add(new Scaffold.Data_me(hit, rotation2, f1 + delta));
                            }
                        }
                    }
                }
            }
        }

        list.sort(Comparator.comparingDouble(Scaffold.Data_me::cost));
        Iterator iterator = list.iterator();

        Object object;
        while (true) {
            if (iterator.hasNext()) {
                Object object2 = iterator.next();
                BlockHitResult hit = this.raycast(((Scaffold.Data_me)object2).rotation().yaw, ((Scaffold.Data_me)object2).rotation().pitch);
                if (hit.getType() != Type.BLOCK
                    || !hit.getBlockPos().equals(((Scaffold.Data_me)object2).hit().getBlockPos())
                    || hit.getSide() != ((Scaffold.Data_me)object2).hit().getSide()) {
                    continue;
                }

                object = object2;
                break;
            }

            object = null;
            break;
        }

        return (Scaffold.Data_me)object;
    }

    private void addIfReplaceable(List<BlockPos> list, BlockPos pos) {
        if (!list.contains(pos) && this.isReplaceable(mc.world.getBlockState(pos))) {
            list.add(pos);
        }
    }

    private boolean hasNeighbor(BlockPos pos) {
        Direction[] directions = Direction.values();
        int i = directions.length;
        int j = 0;

        boolean flag;
        while (true) {
            if (j < i) {
                if (!this.canPlaceAgainst(pos.offset(directions[j]))) {
                    j++;
                    continue;
                }

                flag = true;
                break;
            }

            flag = false;
            break;
        }

        return flag;
    }

    private BlockHitResult raycast(float yaw, float pitch) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = eyePos.add(Vec3d.fromPolar(pitch, yaw).multiply(mc.player.getBlockInteractionRange()));
        ClientWorld world = mc.world;
        ShapeType outline = ShapeType.OUTLINE;
        FluidHandling none = FluidHandling.NONE;
        ClientPlayerEntity player = mc.player;
        return world.raycast(new RaycastContext(eyePos, vec, outline, none, player));
    }

    private void selectSlot(int selectedSlot) {
        if (this.switchMode.is("Inventory") && mc.currentScreen == null) {
            if (this.blockSlot == -1) {
                int blockSlot = this.findBlockSlot(9, 36);
                if (blockSlot != -1) {
                    this.swapSlots(blockSlot, selectedSlot);
                    this.blockSlot = blockSlot;
                    this.selectedSlot12 = selectedSlot;
                }
            } else {
                this.swapSlots(this.blockSlot, this.selectedSlot12);
                this.blockSlot = -1;
            }
        }
    }

    private void swapSlots(int blockSlot, int selectedSlot) {
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, blockSlot, selectedSlot, SlotActionType.SWAP, mc.player);
        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(syncId));
    }

    private boolean interactBlock(Hand mainHand, BlockHitResult rotationHit) {
        boolean flag;
        if (mc.interactionManager.interactBlock(mc.player, mainHand, rotationHit).isAccepted()) {
            mc.player.swingHand(mainHand);
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    private BlockHitResult findCrosshairHit(List<BlockPos> list, int var2) {
        BlockHitResult hit = this.raycast(mc.player.getYaw(), mc.player.getPitch());
        BlockHitResult hit2;
        if (hit.getType() == Type.BLOCK && this.canPlaceAgainst(hit.getBlockPos())) {
            BlockPos pos = hit.getBlockPos().offset(hit.getSide());
            BlockHitResult hit3;
            if (pos.getY() == var2 && list.contains(pos)) {
                hit3 = hit;
            } else {
                hit3 = null;
            }

            hit2 = hit3;
        } else {
            hit2 = null;
        }

        return hit2;
    }

    private boolean canPlaceAgainst(BlockPos blockPos) {
        BlockState blockState = mc.world.getBlockState(blockPos);
        boolean flag1;
        if (blockState.isReplaceable() || blockState.getOutlineShape(mc.world, blockPos).isEmpty()) {
            flag1 = false;
        } else if (!mc.player.isSneaking()) {
            Block block = blockState.getBlock();
            boolean flag;
            if (!(block instanceof BlockWithEntity)
                && !(block instanceof CraftingTableBlock)
                && !(block instanceof AnvilBlock)
                && !(block instanceof BedBlock)
                && !(block instanceof DoorBlock)
                && !(block instanceof TrapdoorBlock)
                && !(block instanceof FenceGateBlock)
                && !(block instanceof ButtonBlock)
                && !(block instanceof LeverBlock)) {
                flag = true;
            } else {
                flag = false;
            }

            flag1 = flag;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private boolean hasBlocks() {
        boolean flag1;
        if (this.isUsableBlock(mc.player.getOffHandStack()) || this.isUsableBlock(mc.player.getMainHandStack())) {
            flag1 = true;
        } else if (!this.switchMode.is("None")) {
            int i;
            int j;
            if (!this.switchMode.is("Inventory")) {
                i = -445012042;
                j = -445012033;
            } else {
                int i1 = -890024120;
                i = -890024156;
                j = i1;
            }

            boolean flag;
            if (this.findBlockSlot(0, j - i) == -1) {
                flag = false;
            } else {
                flag = true;
            }

            flag1 = flag;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private boolean hasGroundAt(Vec3d vec) {
        return mc.world
            .getBlockCollisions(mc.player, mc.player.getBoundingBox().expand(-0.1, 0.0, -0.1).offset(vec.x, -0.6, vec.z))
            .iterator()
            .hasNext();
    }

    static {
        PreLaunch.confirmNativeTrust(Scaffold.class);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_me(BlockHitResult hit, Rotation rotation, float cost) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_nv(BlockPos pos, long time) {
    }
}
