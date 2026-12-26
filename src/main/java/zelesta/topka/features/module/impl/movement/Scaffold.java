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
    private static final long LONG_VALUE = 600L;
    private static final int INT_VALUE = Integer.MIN_VALUE;
    private static final int INT_VALUE_2 = 20;
    private static final int INT_VALUE_3 = 10;
    private static final float FLOAT_VALUE = 45.0F;
    private static final double[] DOUBLE_VALUES = new double[]{0.0, -0.15, 0.15, -0.3, 0.3, -0.42, 0.42};
    private final BufferAllocator bufferAllocator = new BufferAllocator(4096);
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();
    private final List<Scaffold.Data_nv> list = new ArrayList<>();
    private Scaffold.Data_me dataMe;
    private Rotation rotation;
    private int intValue = Integer.MIN_VALUE;
    private int intValue2;
    private int intValue3;
    private long longValue;
    private int intValue4 = -1;
    private int intValue5 = -1;
    private int intValue6 = -1;
    private float floatValue;
    private double doubleValue = 0.45;
    private long longValue2;

    public static Scaffold get() {
        return Modules.get(Scaffold.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (nativeModuleGate && mc.player != null && mc.world != null) {
            boolean flag = this.priv_gfp();
            if (!flag) {
                if (this.technique.is("Breezily")) {
                    this.priv_efq(var1);
                }

                boolean flag1;
                if (!this.autoJump.getValue() && (!this.technique.is("Telly") || !this.priv_rfq())) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                label90:
                if (flag1 && mc.player.isOnGround()) {
                    float f = var1.getForward();
                    if (!(f > 0.0F) && f == 0.0F) {
                        float f1 = var1.getStrafe();
                        if (!(f1 > 0.0F) && f1 == 0.0F) {
                            break label90;
                        }
                    }

                    PlayerInput playerinput = var1.getInput();
                    var1.setInput(
                        new PlayerInput(
                            playerinput.forward(),
                            playerinput.backward(),
                            playerinput.left(),
                            playerinput.right(),
                            true,
                            playerinput.sneak(),
                            playerinput.sprint()
                        )
                    );
                }
            }

            if (RotationComponent.isRotating()) {
                MovementUtil.fixMovement(var1, mc.player.getYaw(), this.priv_ffp());
            }

            if (!flag) {
                PlayerInput playerinput1 = var1.getInput();
                boolean flag2 = playerinput1.sneak();
                boolean flag3 = playerinput1.sprint();
                boolean flag4;
                if (!this.technique.is("Normal") && !this.technique.is("Breezily")) {
                    flag4 = false;
                } else {
                    flag4 = true;
                }

                boolean flag5;
                if (this.intValue2 <= 0) {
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
                } else if (playerinput1.jump()) {
                    flag8 = flag2;
                } else if (!mc.player.isOnGround()) {
                    flag8 = flag2;
                } else if (!this.priv_rfq()) {
                    flag8 = flag2;
                } else {
                    flag8 = !this.priv_sfq() ? flag2 : true;
                }

                var1.setInput(
                    new PlayerInput(
                        playerinput1.forward(),
                        playerinput1.backward(),
                        playerinput1.left(),
                        playerinput1.right(),
                        playerinput1.jump(),
                        flag8,
                        flag5
                    )
                );
            }
        }
    }

    private int priv_ffq(int var1, int var2) {
        int i = -1;
        int j = var1;
        int k = 0;

        while (j < var2) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            int l;
            int i1;
            if (this.priv_ofq(itemstack)) {
                if (itemstack.getCount() <= k) {
                    l = i;
                    i1 = k;
                } else {
                    int j1 = itemstack.getCount();
                    l = j;
                    i1 = j1;
                }
            } else {
                l = i;
                i1 = k;
            }

            int k1 = j + 1;
            i = l;
            j = k1;
            k = i1;
        }

        return i;
    }

    private boolean priv_gfq(BlockState var1) {
        boolean flag1;
        if (!var1.isReplaceable()) {
            boolean flag;
            label15: {
                if (var1.isOf(Blocks.SNOW)) {
                    int j = (Integer)var1.get(SnowBlock.LAYERS);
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

    private int[] priv_wfq(int var1) {
        return new int[]{var1, var1, var1, var1};
    }

    private boolean priv_xfq() {
        boolean flag;
        if (mc.player.isOnGround() && !this.priv_sfq()) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private void priv_efq(MoveInputEvent var1) {
        PlayerInput playerinput = var1.getInput();
        if (playerinput.forward() && !playerinput.sneak()) {
            BlockPos blockpos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() + -0.01, mc.player.getZ());
            long i = System.currentTimeMillis();
            if (!mc.world.getBlockState(blockpos).isAir()) {
                if (i - this.longValue2 > 500L) {
                    return;
                }
            } else {
                this.longValue2 = i;
            }

            float f6;
            label125: {
                float f1;
                label142: {
                    float f2;
                    int k;
                    double d0 = mc.player.getX();
                    double d1 = Math.floor(mc.player.getX());
                    double d2 = mc.player.getZ();
                    double d3 = Math.floor(mc.player.getZ());
                    double d4 = this.doubleValue;
                    int j = Math.floorMod(Math.round(this.priv_ffp() / 90.0F), 4);
                    label122:
                    if (j != 0) {
                        float f4;
                        int l;
                        if (j != 2) {
                            if (j != 3) {
                                float f;
                                if (d2 - d3 > 1.0 - d4) {
                                    f = 1.0F;
                                } else {
                                    f = 0.0F;
                                }

                                if (d2 - d3 > d4) {
                                    f1 = f;
                                    break label142;
                                }

                                if (d2 - d3 == d4) {
                                    f1 = f;
                                    break label142;
                                }

                                int j1 = !(d4 > d2 - d3) ? 1 : -1;
                                f2 = f;
                                k = j1;
                                break label122;
                            }

                            float f3;
                            if (d2 - d3 > 1.0 - d4) {
                                f3 = -1.0F;
                            } else {
                                f3 = 0.0F;
                            }

                            if (d2 - d3 > d4) {
                                f1 = f3;
                                break label142;
                            }

                            if (d2 - d3 == d4) {
                                f1 = f3;
                                break label142;
                            }

                            int i1 = !(d4 > d2 - d3) ? 1 : -1;
                            f4 = f3;
                            l = i1;
                        } else {
                            float f5;
                            if (d0 - d1 > 1.0 - d4) {
                                f5 = -1.0F;
                            } else {
                                f5 = 0.0F;
                            }

                            if (d0 - d1 > d4) {
                                f1 = f5;
                                break label142;
                            }

                            if (d0 - d1 == d4) {
                                f1 = f5;
                                break label142;
                            }

                            int k1 = !(d4 > d0 - d1) ? 1 : -1;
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
                        if (d0 - d1 > 1.0 - d4) {
                            f7 = 1.0F;
                        } else {
                            f7 = 0.0F;
                        }

                        if (d0 - d1 > d4) {
                            f1 = f7;
                            break label142;
                        }

                        if (d0 - d1 == d4) {
                            f1 = f7;
                            break label142;
                        }

                        int l1 = !(d4 > d0 - d1) ? 1 : -1;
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
                float f8 = this.floatValue;
                if (f6 > f8 || f6 != f8) {
                    this.floatValue = f6;
                    this.doubleValue = (double)this.edgeDistance.getValue().floatValue()
                        + ThreadLocalRandom.current()
                            .nextDouble((double)(-this.edgeJitter.getValue()), (double)this.edgeJitter.getValue().floatValue() + 1.0E-6);
                }
            }

            var1.setStrafe(-this.floatValue);
        }
    }

    private boolean priv_sfq() {
        boolean flag;
        if (this.priv_zfq(mc.player.getVelocity().multiply(1.5))) {
            flag = false;
        } else {
            flag = true;
        }

        return flag;
    }

    private boolean priv_vfq(BlockPos var1) {
        Box box = new Box(var1);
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

    private boolean priv_ofq(ItemStack var1) {
        Item item = var1.getItem();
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

    private int priv_ufq() {
        String s = this.colorMode.getValue();
        int i = s.hashCode();
        int j;
        if (i != -1656737386) {
            if (i == 2029746065 && s.equals("Custom")) {
                j = 1;
            } else {
                j = -1;
            }
        } else {
            j = !s.equals("Rainbow") ? -1 : 0;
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

    private void priv_ifq(Immediate var1, Matrix4f var2, Vec3d var3, Box var4, float var5) {
        int i;
        if (!this.colorMode.is("Custom")) {
            i = this.priv_ufq();
        } else {
            i = this.fillColor.getValue();
        }

        int j;
        if (!this.colorMode.is("Custom")) {
            j = this.priv_ufq();
        } else {
            j = this.lineColor.getValue();
        }

        int[] aint = this.priv_wfq(i);
        int[] aint1 = this.priv_wfq(j);
        VertexConsumer vertexconsumer = var1.getBuffer(EntityEsp.BOX_FILL_LAYER);
        double d0 = var4.minX;
        double d1 = var3.x;
        double d2 = var4.minY;
        double d3 = var3.y;
        double d4 = var4.minZ;
        double d5 = var3.z;
        double d6 = var4.maxX;
        double d7 = var3.x;
        double d8 = var4.maxY;
        double d9 = var3.y;
        double d10 = var4.maxZ;
        double d11 = var3.z;
        float f = this.fillOpacity.getValue();
        EntityEsp.drawBoxFill(vertexconsumer, var2, d0 - d1, d2 - d3, d4 - d5, d6 - d7, d8 - d9, d10 - d11, aint, (int)(f * 255.0F * var5));
        VertexConsumer vertexconsumer1 = var1.getBuffer(EntityEsp.BOX_LINE_LAYER);
        double d12 = var4.minX;
        double d13 = var3.x;
        double d14 = var4.minY;
        double d15 = var3.y;
        double d16 = var4.minZ;
        double d17 = var3.z;
        double d18 = var4.maxX;
        double d19 = var3.x;
        double d20 = var4.maxY;
        double d21 = var3.y;
        double d22 = var4.maxZ;
        double d23 = var3.z;
        EntityEsp.drawBoxOutline(
            vertexconsumer1, var2, d12 - d13, d14 - d15, d16 - d17, d18 - d19, d20 - d21, d22 - d23, aint1, (int)(var5 * 230.0F), 1000000.0, 0.0
        );
    }

    private void priv_qfq() {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.intValue4 != -1) {
                this.priv_dfq(this.intValue4, this.intValue5);
            }

            if (this.intValue6 != -1) {
                mc.player.getInventory().setSelectedSlot(this.intValue6);
            }
        }
    }

    private void priv_pfq() {
        this.dataMe = null;
        this.rotation = null;
        this.intValue = Integer.MIN_VALUE;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.longValue = 0L;
        this.cooldownTimer2.reset();
        this.intValue4 = -1;
        this.intValue5 = -1;
        this.intValue6 = -1;
        this.list.clear();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_pfq();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate && mc.player != null && mc.world != null && mc.interactionManager != null) {
            long i = System.currentTimeMillis();
            this.list.removeIf(var2x -> i - var2x.time() >= 600L);
            if (this.intValue2 > 0) {
                this.intValue2--;
            }

            int j;
            if (!mc.player.isOnGround()) {
                j = this.intValue3 + 1;
            } else {
                j = 0;
            }

            this.intValue3 = j;
            this.dataMe = null;
            if (!this.priv_gfp() && this.priv_rfq()) {
                float[] afloat;
                boolean flag;
                label110: {
                    afloat = this.priv_pfp();
                    float f = afloat[0];
                    if (!(f > 0.0F) && f == 0.0F) {
                        float f1 = afloat[1];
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

                int k = this.priv_wfp(flag1, flag2);
                if (!this.technique.is("Eagle")) {
                    if (!flag2 || this.intValue3 >= 2) {
                        boolean flag3 = this.technique.is("Blatant");
                        List listx = this.priv_mfp(k, afloat);
                        float f2;
                        if (!flag) {
                            f2 = this.priv_ffp();
                        } else {
                            f2 = MovementUtil.calcMoveYaw(this.priv_ffp(), afloat[0], afloat[1]);
                        }

                        float f3 = MathHelper.wrapDegrees((float)Math.round(f2 / 45.0F) * 45.0F + 180.0F);
                        Iterator iterator = listx.iterator();

                        while (iterator.hasNext()) {
                            this.dataMe = this.priv_afq((BlockPos)iterator.next(), f3);
                            if (this.dataMe != null) {
                                break;
                            }
                        }

                        if (!flag3) {
                            if (this.dataMe == null) {
                                if (this.intValue2 > 0 && !listx.isEmpty()) {
                                    this.intValue2 = 10;
                                }
                            } else {
                                this.rotation = this.dataMe.rotation();
                                this.intValue2 = 10;
                            }

                            if (this.intValue2 != 0 && this.rotation != null) {
                                float f4;
                                if (!flag2 && !this.priv_xfq()) {
                                    f4 = this.turnSpeed.getValue();
                                } else {
                                    f4 = 180.0F;
                                }

                                RotationComponent.update(this.rotation, f4, 45.0F, 3, 20);
                                BlockHitResult blockhitresult = this.priv_tfq(listx, k);
                                if (blockhitresult != null) {
                                    this.priv_vfp(blockhitresult, flag1);
                                }
                            }
                        } else {
                            this.intValue2 = 0;
                            if (this.dataMe != null) {
                                this.priv_vfp(this.dataMe.hit(), flag1);
                            }
                        }
                    } else if (this.intValue2 > 0) {
                        RotationComponent.update(new Rotation(this.priv_ffp(), mc.player.getPitch()), 180.0F, 45.0F, 3, 20);
                    }
                } else {
                    this.intValue2 = 0;
                    BlockHitResult blockhitresult1 = this.priv_ofp(k);
                    if (blockhitresult1 != null) {
                        this.priv_vfp(blockhitresult1, flag1);
                    }
                }
            } else {
                this.intValue2 = 0;
                this.rotation = null;
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (this.render.getValue() && mc.player != null && mc.world != null && (this.dataMe != null || !this.list.isEmpty())) {
            MatrixStack matrixstack = var1.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            long i = System.currentTimeMillis();

            for (Scaffold.Data_nv scaffold$data_nv : this.list) {
                this.priv_ifq(immediate, matrix4f, vec3d, new Box(scaffold$data_nv.pos()), 1.0F - (float)(i - scaffold$data_nv.time()) / 600.0F);
            }

            if (this.dataMe != null) {
                this.priv_ifq(immediate, matrix4f, vec3d, new Box(this.dataMe.hit().getBlockPos().offset(this.dataMe.hit().getSide())), 1.0F);
            }

            immediate.draw();
        }
    }

    private boolean priv_jfq(BlockHitResult var1) {
        PlayerInventory playerinventory = mc.player.getInventory();
        Hand hand;
        if (!this.priv_ofq(mc.player.getOffHandStack())) {
            if (!this.priv_ofq(mc.player.getMainHandStack())) {
                if (!this.switchMode.is("None")) {
                    int i = playerinventory.getSelectedSlot();
                    int j = this.priv_ffq(0, 9);
                    if (j != -1) {
                        if (this.intValue6 == -1) {
                            this.intValue6 = i;
                        }

                        playerinventory.setSelectedSlot(j);
                        boolean flag = this.priv_hfq(Hand.MAIN_HAND, var1);
                        if (this.switchMode.is("Silent")) {
                            playerinventory.setSelectedSlot(i);
                            this.intValue6 = -1;
                        }

                        return flag;
                    }

                    this.priv_kfq(i);
                }

                return false;
            }

            hand = Hand.MAIN_HAND;
        } else {
            hand = Hand.OFF_HAND;
        }

        return this.priv_hfq(hand, var1);
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (mc.player != null
            && mc.world != null
            && this.technique.is("Blatant")
            && this.safeWalk.getValue()
            && !this.priv_gfp()
            && !mc.options.jumpKey.isPressed()
            && this.priv_rfq()) {
            SafeWalk.clampToLedge(var1);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_qfq();
        this.priv_pfq();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_pfq();
    }

    private boolean priv_gfp() {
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

    private void priv_vfp(BlockHitResult var1, boolean var2) {
        BlockPos blockpos = var1.getBlockPos().offset(var1.getSide());
        if (this.cooldownTimer.finished((double)this.longValue) && !this.priv_vfq(blockpos) && this.priv_jfq(var1)) {
            this.list.add(new Scaffold.Data_nv(blockpos, System.currentTimeMillis()));
            this.cooldownTimer.reset();
            this.longValue = this.placeDelay.getValue().longValue();
            if (this.technique.is("Eagle")) {
                this.longValue = this.longValue + ThreadLocalRandom.current().nextLong(40L, 91L);
            }

            if (var2 && this.technique.is("Blatant")) {
                if (!this.cooldownTimer2.finished(1500.0)) {
                    mc.player.setVelocity(0.0, 0.42, 0.0);
                } else {
                    mc.player.setVelocity(0.0, -0.28, 0.0);
                    this.cooldownTimer2.reset();
                }
            }
        }
    }

    private float[] priv_pfp() {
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

    private float priv_ffp() {
        float f;
        if (!FreeLookComponent.active) {
            f = mc.player.getYaw();
        } else {
            f = FreeLookComponent.freeYaw;
        }

        return f;
    }

    private BlockHitResult priv_ofp(int var1) {
        BlockHitResult blockhitresult = this.priv_bfq(mc.player.getYaw(), mc.player.getPitch());
        if (blockhitresult.getType() == Type.BLOCK && this.priv_cfq(blockhitresult.getBlockPos())) {
            BlockPos blockpos = blockhitresult.getBlockPos().offset(blockhitresult.getSide());
            if (blockpos.getY() == var1 && this.priv_gfq(mc.world.getBlockState(blockpos))) {
                int i = blockpos.getX();
                double d0 = mc.player.getX();
                int j = blockpos.getZ();
                double d1 = mc.player.getZ();
                BlockHitResult blockhitresult1;
                if (!(((double)j + 0.5 - d1) * ((double)j + 0.5 - d1) + ((double)i + 0.5 - d0) * ((double)i + 0.5 - d0) > 2.25)
                    && (
                        ((double)j + 0.5 - d1) * ((double)j + 0.5 - d1) + ((double)i + 0.5 - d0) * ((double)i + 0.5 - d0) == 2.25
                            || 2.25 > ((double)j + 0.5 - d1) * ((double)j + 0.5 - d1) + ((double)i + 0.5 - d0) * ((double)i + 0.5 - d0)
                    )) {
                    blockhitresult1 = blockhitresult;
                } else {
                    blockhitresult1 = null;
                }

                return blockhitresult1;
            }
        }

        return null;
    }

    private int priv_wfp(boolean var1, boolean var2) {
        int i = MathHelper.floor(mc.player.getY() + 0.001);
        if ((!this.sameY.is("Off") || var2) && !var1) {
            int k = this.intValue;
            if (k != Integer.MIN_VALUE
                && i + -1 >= this.intValue
                && !mc.player.isOnGround()
                && (!this.sameY.is("Update on jump") || !mc.options.jumpKey.isPressed())) {
                return this.intValue;
            }
        }

        this.intValue = i + -1;
        return this.intValue;
    }

    private Vec3d priv_lfp() {
        return new Vec3d(mc.player.getX() - mc.player.lastX, 0.0, mc.player.getZ() - mc.player.lastZ);
    }

    private List<BlockPos> priv_mfp(int n, float[] fArray) {
        ArrayList<BlockPos> arrayList = new ArrayList<>();
        Vec3d vec3d = this.priv_lfp();

        for (int i = 0; i <= 2; i++) {
            this.priv_yfp(
                arrayList,
                BlockPos.ofFloored(
                    mc.player.getX() + (double)i * vec3d.x, (double)n, mc.player.getZ() + (double)i * vec3d.z
                )
            );
        }

        float f;
        float f2;
        if (this.technique.is("Blatant") && ((f2 = fArray[0]) > 0.0F || f2 != 0.0F || (f = fArray[1]) > 0.0F || f != 0.0F)) {
            double d = Math.toRadians((double)MovementUtil.calcMoveYaw(this.priv_ffp(), fArray[0], fArray[1]));

            for (int i = 1; i <= this.extend.getValue().intValue(); i++) {
                this.priv_yfp(
                    arrayList,
                    BlockPos.ofFloored(
                        mc.player.getX() - (double)i * Math.sin(d), (double)n, mc.player.getZ() + (double)i * Math.cos(d)
                    )
                );
            }
        }

        int n2 = arrayList.size();

        for (int i = 0; i < n2; i++) {
            Object e = arrayList.get(i);
            if (!this.priv_nfp((BlockPos)e)) {
                ArrayList<BlockPos> arrayList2 = new ArrayList<>();
                Iterator<Direction> iterator = Direction.Type.HORIZONTAL.iterator();

                while (iterator.hasNext()) {
                    arrayList2.add(((BlockPos)e).offset(iterator.next()));
                }

                arrayList2.sort(Comparator.comparingDouble(blockPos -> blockPos.getSquaredDistance(mc.player.getEntityPos())));
                arrayList2.forEach(blockPos -> this.priv_yfp(arrayList, blockPos));
            }
        }

        return arrayList;
    }

    private static float priv_aafp(double var0, double var2) {
        return (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(var2, var0)) - 90.0);
    }

    private static float priv_bbfp(double var0, double var2, double var4) {
        return (float)(-Math.toDegrees(Math.atan2(var2, Math.hypot(var0, var4))));
    }

    private Scaffold.Data_me priv_afq(BlockPos var1, float var2) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = mc.player.getBlockInteractionRange();
        Rotation rotationx = new Rotation(mc.player);
        ArrayList arraylist = new ArrayList();

        for (Direction direction : Direction.values()) {
            BlockPos blockpos = var1.offset(direction);
            if (this.priv_cfq(blockpos)) {
                Direction direction1 = direction.getOpposite();
                Vec3d vec3d1 = Vec3d.of(direction1.getVector());
                Vec3d vec3d2 = Vec3d.ofCenter(blockpos).add(vec3d1.multiply(0.5));
                double d1 = vec3d.subtract(vec3d2).dotProduct(vec3d1);
                if (d1 > 0.02 || d1 != 0.02 && !(0.02 > d1)) {
                    for (double d2 : DOUBLE_VALUES) {
                        for (double d3 : DOUBLE_VALUES) {
                            double d4;
                            if (direction1.getAxis() != Axis.X) {
                                d4 = d2;
                            } else {
                                d4 = 0.0;
                            }

                            double d5;
                            if (direction1.getAxis() != Axis.Y) {
                                if (direction1.getAxis() != Axis.X) {
                                    d5 = d3;
                                } else {
                                    d5 = d2;
                                }
                            } else {
                                d5 = 0.0;
                            }

                            double d6;
                            if (direction1.getAxis() != Axis.Z) {
                                d6 = d3;
                            } else {
                                d6 = 0.0;
                            }

                            Vec3d vec3d3 = vec3d2.add(d4, d5, d6);
                            if (!(vec3d.distanceTo(vec3d3) > d0)) {
                                Vec3d vec3d4 = vec3d3.subtract(vec3d);
                                Rotation rotation1 = new Rotation(
                                    priv_aafp(vec3d4.x, vec3d4.z),
                                    MathHelper.clamp(priv_bbfp(vec3d4.x, vec3d4.y, vec3d4.z), -89.5F, 89.5F)
                                );
                                float f = rotationx.getDelta(rotation1);
                                float f1 = Math.abs(MathHelper.wrapDegrees(rotation1.yaw - var2));
                                BlockHitResult blockhitresult = new BlockHitResult(vec3d3, direction1, blockpos, false);
                                arraylist.add(new Scaffold.Data_me(blockhitresult, rotation1, f1 + f));
                            }
                        }
                    }
                }
            }
        }

        arraylist.sort(Comparator.comparingDouble(Scaffold.Data_me::cost));
        Iterator iterator = arraylist.iterator();

        Object object1;
        while (true) {
            if (iterator.hasNext()) {
                Object object = iterator.next();
                BlockHitResult blockhitresult1 = this.priv_bfq(((Scaffold.Data_me)object).rotation().yaw, ((Scaffold.Data_me)object).rotation().pitch);
                if (blockhitresult1.getType() != Type.BLOCK
                    || !blockhitresult1.getBlockPos().equals(((Scaffold.Data_me)object).hit().getBlockPos())
                    || blockhitresult1.getSide() != ((Scaffold.Data_me)object).hit().getSide()) {
                    continue;
                }

                object1 = object;
                break;
            }

            object1 = null;
            break;
        }

        return (Scaffold.Data_me)object1;
    }

    private void priv_yfp(List<BlockPos> var1, BlockPos var2) {
        if (!var1.contains(var2) && this.priv_gfq(mc.world.getBlockState(var2))) {
            var1.add(var2);
        }
    }

    private boolean priv_nfp(BlockPos var1) {
        Direction[] adirection = Direction.values();
        int i = adirection.length;
        int j = 0;

        boolean flag;
        while (true) {
            if (j < i) {
                if (!this.priv_cfq(var1.offset(adirection[j]))) {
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

    private BlockHitResult priv_bfq(float var1, float var2) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = vec3d.add(Vec3d.fromPolar(var2, var1).multiply(mc.player.getBlockInteractionRange()));
        ClientWorld clientworld = mc.world;
        ShapeType shapetype = ShapeType.OUTLINE;
        FluidHandling fluidhandling = FluidHandling.NONE;
        ClientPlayerEntity clientplayerentity = mc.player;
        return clientworld.raycast(new RaycastContext(vec3d, vec3d1, shapetype, fluidhandling, clientplayerentity));
    }

    private void priv_kfq(int var1) {
        if (this.switchMode.is("Inventory") && mc.currentScreen == null) {
            if (this.intValue4 == -1) {
                int i1 = this.priv_ffq(9, 36);
                if (i1 != -1) {
                    this.priv_dfq(i1, var1);
                    this.intValue4 = i1;
                    this.intValue5 = var1;
                }
            } else {
                this.priv_dfq(this.intValue4, this.intValue5);
                this.intValue4 = -1;
            }
        }
    }

    private void priv_dfq(int var1, int var2) {
        int i = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(i, var1, var2, SlotActionType.SWAP, mc.player);
        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(i));
    }

    private boolean priv_hfq(Hand var1, BlockHitResult var2) {
        boolean flag;
        if (mc.interactionManager.interactBlock(mc.player, var1, var2).isAccepted()) {
            mc.player.swingHand(var1);
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    private BlockHitResult priv_tfq(List<BlockPos> var1, int var2) {
        BlockHitResult blockhitresult = this.priv_bfq(mc.player.getYaw(), mc.player.getPitch());
        BlockHitResult blockhitresult2;
        if (blockhitresult.getType() == Type.BLOCK && this.priv_cfq(blockhitresult.getBlockPos())) {
            BlockPos blockpos = blockhitresult.getBlockPos().offset(blockhitresult.getSide());
            BlockHitResult blockhitresult1;
            if (blockpos.getY() == var2 && var1.contains(blockpos)) {
                blockhitresult1 = blockhitresult;
            } else {
                blockhitresult1 = null;
            }

            blockhitresult2 = blockhitresult1;
        } else {
            blockhitresult2 = null;
        }

        return blockhitresult2;
    }

    private boolean priv_cfq(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        boolean flag1;
        if (blockstate.isReplaceable() || blockstate.getOutlineShape(mc.world, var1).isEmpty()) {
            flag1 = false;
        } else if (!mc.player.isSneaking()) {
            Block block = blockstate.getBlock();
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

    private boolean priv_rfq() {
        boolean flag1;
        if (this.priv_ofq(mc.player.getOffHandStack()) || this.priv_ofq(mc.player.getMainHandStack())) {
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
            if (this.priv_ffq(0, j - i) == -1) {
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

    private boolean priv_zfq(Vec3d var1) {
        return mc.world
            .getBlockCollisions(mc.player, mc.player.getBoundingBox().expand(-0.1, 0.0, -0.1).offset(var1.x, -0.6, var1.z))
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
