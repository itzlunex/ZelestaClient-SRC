package zelesta.topka.features.module.impl.movement;

import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.PaneBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.client.input.Input;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.other.TimerSpeedImpl;
import zelesta.topka.other.utils.player.MovementUtil;
import zelesta.topka.other.utils.player.PlaceUtil;

@ModuleInfo(
    name = "Flight",
    category = Category.MOVEMENT,
    desc = "Creative-like flight"
)
@Environment(EnvType.CLIENT)
public class Flight extends Module {
    private final ModeSetting mode = new ModeSetting(
            this,
            "Mode",
            "Vanilla",
            "Velocity",
            "Glide",
            "RW Dragon",
            "Damage",
            "Grim",
            "Matrix",
            "GrimEntity",
            "BlockFly",
            "Levitation",
            "Ground",
            "FunTime",
            "Polar",
            "Vulcan"
        )
        .onAction(this::priv_tfj);
    private final NumberSetting vulcanSpeed = new NumberSetting(this, "Vulcan speed", 0.27F, 0.15F, 0.32F, 0.01F).setVisible(() -> this.mode.is("Vulcan"));
    private final NumberSetting vulcanLift = new NumberSetting(this, "Vulcan lift", 0.06F, 0.02F, 0.08F, 0.005F).setVisible(() -> this.mode.is("Vulcan"));
    private final BooleanSetting setbackDisable = new BooleanSetting(this, "Setback disable", true).setVisible(() -> this.mode.is("Vulcan"));
    private final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.1F, 5.0F, 0.1F);
    private final NumberSetting verticalSpeed = new NumberSetting(this, "Vertical speed", 0.5F, 0.1F, 2.0F, 0.05F);
    private final BooleanSetting onlyInWeb = new BooleanSetting(this, "Only in web", false);
    private final BooleanSetting antiKick = new BooleanSetting(this, "Anti kick", true).setVisible(() -> this.mode.is("Velocity"));
    private final NumberSetting boostTicks = new NumberSetting(this, "Boost ticks", 8.0F, 1.0F, 40.0F, 1.0F).setVisible(() -> this.mode.is("Damage"));
    private final NumberSetting matrixSpeed = new NumberSetting(this, "Matrix speed", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.mode.is("Matrix"));
    private final NumberSetting divide = new NumberSetting(this, "Divide", 2.0F, 1.0F, 4.0F, 0.5F).setVisible(() -> this.mode.is("Matrix"));
    private final NumberSetting packets = new NumberSetting(this, "Packets", 5.0F, 1.0F, 20.0F, 1.0F).setVisible(() -> this.mode.is("Matrix"));
    private final NumberSetting timerSpeed = new NumberSetting(this, "Timer speed", 0.5F, 0.1F, 1.0F, 0.05F).setVisible(() -> this.mode.is("Matrix"));
    private final BooleanSetting rotationFix = new BooleanSetting(this, "Rotation fix", true).setVisible(() -> this.mode.is("Matrix"));
    private final NumberSetting entityHSpeed = new NumberSetting(this, "Entity H speed", 0.6F, 0.1F, 1.1F, 0.05F).setVisible(() -> this.mode.is("GrimEntity"));
    private final NumberSetting entityVSpeed = new NumberSetting(this, "Entity V speed", 0.3F, 0.05F, 1.1F, 0.05F).setVisible(() -> this.mode.is("GrimEntity"));
    private final NumberSetting entityRange = new NumberSetting(this, "Entity range", 1.0F, 0.5F, 1.0F, 0.1F).setVisible(() -> this.mode.is("GrimEntity"));
    private final BooleanSetting smart = new BooleanSetting(this, "Smart", true).setVisible(() -> this.mode.is("BlockFly"));
    private final NumberSetting interval = new NumberSetting(this, "Interval", 500.0F, 50.0F, 5000.0F, 10.0F)
        .setVisible(() -> this.mode.is("BlockFly") && !this.smart.getValue());
    private final NumberSetting maxQueue = new NumberSetting(this, "Max queue", 1000.0F, 100.0F, 5000.0F, 10.0F).setVisible(() -> this.mode.is("BlockFly"));
    private final BooleanSetting airPlace = new BooleanSetting(this, "AirPlace", false).setVisible(() -> this.mode.is("BlockFly"));
    private final NumberSetting levitationSpeed = new NumberSetting(this, "Levitation speed", 0.6F, 0.1F, 1.5F, 0.05F)
        .setVisible(() -> this.mode.is("Levitation"));
    private static final int INT_VALUE = 8;
    private static final double DOUBLE_VALUE = 1.1;
    private static final double DOUBLE_VALUE_2 = 0.65;
    private static final int INT_VALUE_2 = 150;
    private static final int INT_VALUE_3 = 250;
    private static final int INT_VALUE_4 = 1999;
    private static final int INT_VALUE_5 = 1;
    private static final double DOUBLE_VALUE_3 = 1.01;
    private static final double DOUBLE_VALUE_4 = 0.42;
    private static final float FLOAT_VALUE = 0.1F;
    private static final float FLOAT_VALUE_2 = 80.0F;
    private static final float FLOAT_VALUE_3 = 40.0F;
    private static final double DOUBLE_VALUE_5 = 6.8;
    private static final double DOUBLE_VALUE_6 = 8.25;
    private static final double DOUBLE_VALUE_7 = 0.1;
    private final Queue<Packet<?>> queue = new ConcurrentLinkedQueue<>();
    private final Queue<Packet<?>> queue2 = new ConcurrentLinkedQueue<>();
    private final AtomicInteger atomicInteger = new AtomicInteger();
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final CooldownTimer cooldownTimer2 = new CooldownTimer();
    private final CooldownTimer cooldownTimer3 = new CooldownTimer();
    private final Random random = new Random();
    private final CooldownTimer cooldownTimer4 = new CooldownTimer();
    private final CooldownTimer cooldownTimer5 = new CooldownTimer();
    private final Random random2 = new Random();
    private boolean flag = true;
    private int intValue;
    private int intValue2;
    private double doubleValue;
    private int intValue3;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private int intValue4;
    private boolean flag6;
    private int intValue5;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private double doubleValue2;
    private double doubleValue3;
    private double doubleValue4;
    private double doubleValue5;
    private double doubleValue6;
    private float floatValue;
    private float floatValue2;
    private int intValue9;
    private int intValue10;
    private boolean flag7;

    public static Flight get() {
        return Modules.get(Flight.class);
    }

    private void priv_cfj() {
        if (!mc.world
            .getOtherEntities(
                mc.player,
                mc.player.getBoundingBox().expand((double)this.entityRange.getValue().floatValue()),
                var0 -> var0 instanceof AbstractBoatEntity || var0 instanceof ShulkerEntity
            )
            .isEmpty()) {
            Vec3d vec3d = this.priv_ufj((double)this.entityHSpeed.getValue().floatValue());
            double d0 = Math.hypot(vec3d.x, vec3d.z);
            if (d0 > (double)this.entityHSpeed.getValue().floatValue()) {
                vec3d = vec3d.multiply((double)this.entityHSpeed.getValue().floatValue() / d0);
            }

            double d1 = 0.0;
            if (mc.options.jumpKey.isPressed()) {
                d1 += (double)this.entityVSpeed.getValue().floatValue();
            }

            if (mc.options.sneakKey.isPressed()) {
                d1 -= (double)this.entityVSpeed.getValue().floatValue();
            }

            double d2 = Math.sqrt(vec3d.x * vec3d.x + d1 * d1 + vec3d.z * vec3d.z);
            if (d2 > 1.1) {
                double d3 = 1.1 / d2;
                vec3d = vec3d.multiply(d3);
                d1 *= d3;
            }

            mc.player.setVelocity(vec3d.x, d1, vec3d.z);
            mc.player.fallDistance = 0.0;
        }
    }

    private int priv_yfj() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    private boolean priv_bbfj(Item var1) {
        if (!(var1 instanceof BlockItem blockitem)) {
            return false;
        } else {
            Block block = blockitem.getBlock();
            return block instanceof PaneBlock && block != Blocks.IRON_BARS;
        }
    }

    private void priv_cfk() {
        this.intValue9 = 0;
        this.intValue10 = 8;
        this.flag7 = false;
    }

    private void priv_afj() {
        if (mc.player == null) {
            this.queue.clear();
        } else {
            this.flag4 = true;

            Packet packet;
            try {
                while ((packet = this.queue.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag4 = false;
            }
        }
    }

    private void priv_efj() {
        this.queue2.clear();
        this.flag6 = false;
        this.cooldownTimer3.reset();
        this.intValue4 = this.priv_xfj();
    }

    private void priv_bbfi() {
        if (this.flag2) {
            this.intValue3++;
            if (this.intValue3 >= 8) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                this.intValue3 = 0;
                this.flag2 = false;
            }
        }
    }

    private void priv_hfj() {
        if (mc.interactionManager != null) {
            BlockPos blockpos = BlockPos.ofFloored(mc.player.getEntityPos()).down();
            if (mc.world.getBlockState(blockpos).isReplaceable()) {
                int i = this.priv_kfj();
                if (i != -1) {
                    BlockHitResult blockhitresult = new BlockHitResult(
                        Vec3d.ofCenter(blockpos).add(0.0, 0.5, 0.0), Direction.UP, blockpos, false
                    );
                    PlaceUtil.aimAt(blockhitresult.getPos());
                    CrystalUtil.place(blockhitresult, i, true);
                }
            }
        }
    }

    private int priv_nfj(boolean var1) {
        int i = var1 ? 0 : 9;
        int j = var1 ? 9 : 36;

        for (int k = i; k < j; k++) {
            ItemStack itemstack = mc.player.getInventory().getStack(k);
            if (this.priv_bbfj(itemstack.getItem())) {
                return k;
            }
        }

        return -1;
    }

    private int priv_kfj() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.getItem() instanceof BlockItem blockitem && !blockitem.getBlock().getDefaultState().isReplaceable()) {
                return i;
            }
        }

        return -1;
    }

    private void priv_bfj() {
        this.intValue3 = 0;
        this.flag2 = false;
        this.flag3 = false;
        this.queue.clear();
    }

    private void priv_dfj(PacketEvent var1) {
        if (var1.isSend() && !this.flag6) {
            Packet packet = var1.getPacket();
            if (!priv_sfj(packet) && this.queue2.size() < this.maxQueue.getValue().intValue()) {
                var1.cancel();
                this.queue2.add(packet);
            }
        }
    }

    private boolean priv_ifj() {
        return !this.onlyInWeb.getValue() || RotationMathUtil.isPlayerInWeb();
    }

    private void priv_aafi(PacketEvent var1) {
        if (!this.flag4) {
            Packet packet = var1.getPacket();
            if (var1.isSend()) {
                if (packet instanceof CommonPongC2SPacket && this.flag3) {
                    var1.cancel();
                    if (this.queue.isEmpty()) {
                        this.flag2 = true;
                    }

                    this.queue.add(packet);
                } else if (packet instanceof PlayerInteractEntityC2SPacket && this.flag3 && !this.queue.isEmpty()) {
                    this.priv_afj();
                }
            } else if (packet instanceof PlayerPositionLookS2CPacket && this.flag3 && !this.queue.isEmpty()) {
                this.priv_afj();
            } else if (packet instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket
                && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()) {
                if (this.flag3 || !this.queue.isEmpty()) {
                    return;
                }

                this.intValue3 = 0;
                this.flag3 = true;
                var1.cancel();
            }
        }
    }

    private void priv_vfj() {
        if (mc.player.getAbilities().flying) {
            mc.player.setVelocity(Vec3d.ZERO);
            boolean flagx = InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode());
            boolean flag1 = InputUtil.isKeyPressed(mc.getWindow(), mc.options.sneakKey.getDefaultKey().getCode());
            Input input = mc.player.input;
            boolean flag2x = input != null
                && (input.playerInput.forward() || input.playerInput.backward() || input.playerInput.left() || input.playerInput.right());
            if (flag2x) {
                Vec3d vec3d = this.priv_ufj(!flagx && !flag1 ? 1.09 : 0.7);
                mc.player.setVelocity(vec3d.x, mc.player.getVelocity().y, vec3d.z);
            }

            if (flag1 && !flag2x) {
                mc.player.setVelocity(0.0, -1.0, 0.0);
            } else if (flagx && !flag2x) {
                mc.player.setVelocity(0.0, 1.0, 0.0);
            }

            if (flag1) {
                mc.player.setVelocity(mc.player.getVelocity().x, -0.74, mc.player.getVelocity().z);
            } else if (flagx) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.74, mc.player.getVelocity().z);
            }

            mc.player.fallDistance = 0.0;
        }
    }

    private static boolean priv_sfj(Packet<?> var0) {
        return var0 instanceof PlayerMoveC2SPacket
            || var0 instanceof ClientCommandC2SPacket
            || var0 instanceof PlayerInputC2SPacket
            || var0 instanceof CommonPongC2SPacket
            || var0 instanceof KeepAliveC2SPacket
            || var0 instanceof ClientStatusC2SPacket;
    }

    private int priv_xfj() {
        return !this.smart.getValue() ? this.interval.getValue().intValue() : 150 + this.random.nextInt(101);
    }

    private boolean priv_aafj(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        Block block = blockstate.getBlock();
        return block instanceof PaneBlock && block != Blocks.IRON_BARS;
    }

    private void priv_zfj() {
        if (mc.player == null) {
            this.queue2.clear();
        } else {
            this.flag6 = true;

            Packet packet;
            try {
                while ((packet = this.queue2.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag6 = false;
            }
        }
    }

    private void priv_qfj() {
        if (mc.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 1999, 1));
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x * 1.01, (double)this.levitationSpeed.getValue().floatValue(), vec3d.z * 1.01);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player
                .networkHandler
                .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, mc.player.getBlockPos().offset(Direction.UP), Direction.UP));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
        }
    }

    private void priv_rfj() {
        this.intValue5++;
        if (this.intValue5 % 2 == 0) {
            if (this.intValue5 % 4 == 0) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            } else {
                mc.player.jump();
            }

            mc.player.fallDistance = 0.0;
        }
    }

    private void priv_ffj() {
        float f = 40.0F + this.random2.nextFloat(20.0F);
        if (this.cooldownTimer5.finished((double)f)) {
            BlockPos blockpos = BlockPos.ofFloored(mc.player.getEntityPos());
            BlockPos blockpos1 = blockpos;
            BlockPos blockpos2 = blockpos.down();
            if (!mc.world.getBlockState(blockpos).isAir()) {
                blockpos1 = blockpos.up();
                blockpos2 = blockpos1.down();
            }

            if (mc.world.getBlockState(blockpos1).isAir()) {
                BlockState blockstate = mc.world.getBlockState(blockpos2);
                if ((blockstate.isSolidBlock(mc.world, blockpos2) || this.priv_aafj(blockpos2)) && this.priv_pfj(blockpos2, Direction.UP)) {
                    this.cooldownTimer5.reset();
                }
            }
        }
    }

    private void priv_jfj() {
        if (this.airPlace.getValue()) {
            this.priv_hfj();
        }

        if (!this.queue2.isEmpty() && this.cooldownTimer3.finished((double)this.intValue4)) {
            this.priv_zfj();
            this.cooldownTimer3.reset();
            this.intValue4 = this.priv_xfj();
        }
    }

    private boolean priv_pfj(BlockPos var1, Direction var2) {
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return false;
        } else {
            int i = this.priv_nfj(true);
            if (i != -1) {
                int i1 = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
                boolean flag1 = this.priv_wfj(var1, var2);
                mc.player.getInventory().setSelectedSlot(i1);
                mc.interactionManager.syncSelectedSlot();
                return flag1;
            } else {
                int j = this.priv_nfj(false);
                if (j == -1) {
                    return false;
                } else {
                    int k = this.priv_yfj();
                    if (k == -1) {
                        return false;
                    } else {
                        int l = mc.player.getInventory().getSelectedSlot();
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, k, SlotActionType.SWAP, mc.player);
                        mc.player.getInventory().setSelectedSlot(k);
                        mc.interactionManager.syncSelectedSlot();
                        boolean flagx = this.priv_wfj(var1, var2);
                        mc.player.getInventory().setSelectedSlot(l);
                        mc.interactionManager.syncSelectedSlot();
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, k, SlotActionType.SWAP, mc.player);
                        return flagx;
                    }
                }
            }
        }
    }

    private void priv_tfj() {
        if (!this.mode.is("BlockFly")) {
            this.priv_zfj();
        }
    }

    private void priv_ofj(MotionEvent var1) {
        Direction direction = mc.player.getHorizontalFacing();
        BlockPos blockpos = BlockPos.ofFloored(mc.player.getEntityPos()).offset(direction);
        BlockPos blockpos1 = BlockPos.ofFloored(mc.player.getEntityPos());
        if (this.priv_aafj(blockpos) || this.priv_aafj(blockpos1)) {
            float f = 80.0F + this.random2.nextFloat(25.0F);
            if (this.cooldownTimer4.finished((double)f) && mc.player.horizontalCollision) {
                var1.ground(true);
                mc.player.setOnGround(true);
                mc.player.jump();
                mc.player.fallDistance = 0.0;
                this.cooldownTimer4.reset();
            }
        }
    }

    private void priv_yfi() {
        this.atomicInteger.set(0);
        this.intValue7 = 0;
        this.intValue8 = 0;
        this.doubleValue5 = 0.0;
        this.doubleValue6 = 0.0;
        this.cooldownTimer.reset();
        this.cooldownTimer2.reset();
    }

    private void priv_gfj() {
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed(0.1F);
        }

        this.priv_ffj();
    }

    private void priv_mfi() {
        this.doubleValue2 = mc.player.getX();
        this.doubleValue3 = mc.player.getY();
        this.doubleValue4 = mc.player.getZ();
        this.floatValue = mc.player.getYaw();
        this.floatValue2 = mc.player.getPitch();
        Vec3d vec3d = this.priv_ufj(1.0);
        double d0 = Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
        boolean flagx = d0 > 1.0E-4;
        double d1 = 0.0;
        double d2 = 0.0;
        if (flagx) {
            d1 = vec3d.x / d0;
            d2 = vec3d.z / d0;
        }

        double d3 = 0.0;
        double d4 = 0.0;
        boolean flag1 = mc.options.jumpKey.isPressed();
        boolean flag2x = mc.options.sneakKey.isPressed();
        if (!flag1 && !flag2x) {
            if (flagx) {
                d3 = (double)this.matrixSpeed.getValue().floatValue();
            }
        } else if (flag1) {
            d4 = (double)this.matrixSpeed.getValue().floatValue();
            if (flagx) {
                d4 = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
                d3 = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
            }
        } else {
            d4 = (double)(-this.matrixSpeed.getValue());
            if (flagx) {
                d4 = (double)(-this.matrixSpeed.getValue()) / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
                d3 = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
            }
        }

        int i = this.packets.getValue().intValue();
        if (this.cooldownTimer.finished(4000.0)) {
            this.intValue7 = 3;
        }

        if (this.intValue7 > 0) {
            i = 1;
            d3 = 0.0;
            d4 = 0.0;
        }

        if (this.atomicInteger.get() > 0 && this.cooldownTimer2.finished(1000.0)) {
            this.atomicInteger.set(0);
        }

        if ((d3 != 0.0 || d4 != 0.0 || this.intValue7 > 0) && this.atomicInteger.get() <= 0) {
            if (this.rotationFix.getValue()) {
                mc.player.networkHandler.sendPacket(new PositionAndOnGround(this.doubleValue5, this.doubleValue3, this.doubleValue6, false, false));
                this.intValue6++;
                mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(this.intValue6));
                this.atomicInteger.incrementAndGet();
            }

            this.cooldownTimer.reset();

            for (int j = 0; j < i; j++) {
                this.doubleValue5 = this.doubleValue2 + 90.0 + Math.random() * 90.0;
                this.doubleValue6 = this.doubleValue4 + 90.0 + Math.random() * 90.0;
                if (this.intValue8 > 0) {
                    mc.player
                        .networkHandler
                        .sendPacket(new PositionAndOnGround(this.doubleValue2 + d1 * d3, this.doubleValue3 + d4, this.doubleValue4 + d2 * d3, false, false));
                }

                mc.player
                    .networkHandler
                    .sendPacket(new Full(this.doubleValue5, this.doubleValue3, this.doubleValue6, this.floatValue, this.floatValue2, false, false));
                this.intValue6++;
                mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(this.intValue6));
                this.atomicInteger.incrementAndGet();
                if (this.intValue8 > 0) {
                    mc.player.setPosition(this.doubleValue2 + d1 * d3, this.doubleValue3 + d4, this.doubleValue4 + d2 * d3);
                    this.doubleValue2 = mc.player.getX();
                    this.doubleValue3 = mc.player.getY();
                    this.doubleValue4 = mc.player.getZ();
                }
            }

            if (this.rotationFix.getValue()) {
                mc.player
                    .networkHandler
                    .sendPacket(new Full(this.doubleValue2, this.doubleValue3, this.doubleValue4, this.floatValue, this.floatValue2, false, false));
            }

            this.intValue8++;
        }

        mc.player.setVelocity(Vec3d.ZERO);
        mc.player.fallDistance = 0.0;
        TimerSpeedImpl.setSpeed(this.timerSpeed.getValue());
        this.flag5 = true;
        if (this.intValue7 > 0) {
            this.intValue7--;
        }
    }

    private void priv_afk() {
        double d0 = Math.toRadians((double)mc.player.getYaw());
        double d1 = 0.0;
        double d2 = 0.0;
        if (mc.options.forwardKey.isPressed()) {
            d1 -= Math.sin(d0) * 6.8;
            d2 += Math.cos(d0) * 6.8;
        }

        if (mc.options.backKey.isPressed()) {
            d1 += Math.sin(d0) * 6.8;
            d2 -= Math.cos(d0) * 6.8;
        }

        if (mc.options.leftKey.isPressed()) {
            d1 -= Math.cos(d0) * 6.8;
            d2 -= Math.sin(d0) * 6.8;
        }

        if (mc.options.rightKey.isPressed()) {
            d1 += Math.cos(d0) * 6.8;
            d2 += Math.sin(d0) * 6.8;
        }

        double d3;
        if (mc.options.jumpKey.isPressed()) {
            d3 = 8.25;
        } else if (mc.options.sneakKey.isPressed()) {
            d3 = -1.4;
        } else {
            if (this.flag) {
                d3 = 0.1;
            } else {
                d3 = -0.1;
            }

            if (mc.player.age % 2 == 0) {
                this.flag = !this.flag;
            }
        }

        mc.player.fallDistance = 0.0;
        mc.player.setVelocity(d1, d3, d2);
    }

    private void priv_lfj(BlockPos var1, Direction var2) {
        Vec3d vec3d = Vec3d.ofCenter(var1).add(Vec3d.of(var2.getVector()).multiply(0.5));
        RotationComponent.update(this.priv_mfj(vec3d), 255.0F, 255.0F, 0, 50);
    }

    private boolean priv_wfj(BlockPos var1, Direction var2) {
        if (mc.interactionManager == null) {
            return false;
        } else {
            this.priv_lfj(var1, var2);
            BlockHitResult blockhitresult = new BlockHitResult(Vec3d.ofCenter(var1), var2, var1, false);
            return mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult).isAccepted();
        }
    }

    private Rotation priv_mfj(Vec3d var1) {
        Vec3d vec3d = var1.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0F;
        float f1 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -90.0, 90.0);
        return new Rotation(MathHelper.wrapDegrees(f), f1);
    }

    private Vec3d priv_ufj(double var1) {
        Vec3d vec3d = Vec3d.fromPolar(0.0F, mc.player.getYaw());
        Vec3d vec3d1 = Vec3d.fromPolar(0.0F, mc.player.getYaw() + 90.0F);
        double d0 = 0.0;
        double d1 = 0.0;
        Input input = mc.player.input;
        if (input != null) {
            if (input.playerInput.forward()) {
                d0 += vec3d.x * var1;
                d1 += vec3d.z * var1;
            }

            if (input.playerInput.backward()) {
                d0 -= vec3d.x * var1;
                d1 -= vec3d.z * var1;
            }

            if (input.playerInput.left()) {
                d0 -= vec3d1.x * var1;
                d1 -= vec3d1.z * var1;
            }

            if (input.playerInput.right()) {
                d0 += vec3d1.x * var1;
                d1 += vec3d1.z * var1;
            }
        }

        return new Vec3d(d0, 0.0, d1);
    }

    private void priv_bfk() {
        if (this.intValue10 > 0) {
            this.intValue10--;
        }

        if (mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.isClimbing() || mc.player.isGliding()) {
            this.priv_cfk();
        } else if (mc.player.isOnGround()) {
            this.flag7 = false;
            this.intValue9 = 0;
            this.intValue10 = 8;
            mc.player.jump();
            this.priv_tfk(Math.min(this.vulcanSpeed.getValue(), 0.22F), mc.player.getVelocity().y);
        } else if (!this.flag7) {
            this.priv_tfk(Math.min(this.vulcanSpeed.getValue(), 0.22F), mc.player.getVelocity().y);
            if (mc.player.getVelocity().y <= 0.0) {
                this.flag7 = true;
                this.intValue9 = 0;
            }
        } else {
            this.intValue9++;
            float f = this.vulcanSpeed.getValue();
            if (mc.player.horizontalCollision) {
                f *= 0.55F;
            }

            if (this.intValue9 % 7 == 0) {
                f *= 0.82F;
            }

            double d0;
            if (mc.options.sneakKey.isPressed()) {
                d0 = -0.145;
            } else if (mc.options.jumpKey.isPressed()) {
                d0 = this.intValue9 % 3 == 0 ? (double)this.vulcanLift.getValue().floatValue() : -0.018;
            } else {
                d0 = this.intValue9 % 5 == 0 ? -0.105 : -0.075;
            }

            this.priv_tfk(f, d0);
        }
    }

    private void priv_tfk(float var1, double var2) {
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(0.0, var2, 0.0);
        } else {
            float f = mc.player.getYaw();
            float f1 = mc.player.forwardSpeed;
            float f2 = mc.player.sidewaysSpeed;
            float f3 = f;
            if (f1 != 0.0F) {
                if (f2 > 0.0F) {
                    f3 = f + (f1 > 0.0F ? -45.0F : 45.0F);
                } else if (f2 < 0.0F) {
                    f3 = f + (f1 > 0.0F ? 45.0F : -45.0F);
                }

                f2 = 0.0F;
                f1 = f1 > 0.0F ? 1.0F : -1.0F;
            }

            double d0 = Math.toRadians((double)(f3 + 90.0F));
            double d1 = Math.cos(d0);
            double d2 = Math.sin(d0);
            double d3 = (double)(f1 * var1) * d1 + (double)(f2 * var1) * d2;
            double d4 = (double)(f1 * var1) * d2 - (double)(f2 * var1) * d1;
            mc.player.setVelocity(d3, var2, d4);
        }
    }

    @Subscribe
    public void onMotion(MotionEvent var1) {
        if (mc.player != null) {
            if (this.mode.is("Ground")) {
                if (this.intValue5 % 2 == 0) {
                    var1.ground(true);
                    mc.player.setOnGround(true);
                }
            } else if (this.mode.is("FunTime")) {
                this.priv_ofj(var1);
            } else if (this.priv_ifj() && this.mode.is("Matrix")) {
                var1.cancel();
            }
        }
    }

    private void priv_nfi(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket playerpositionlooks2cpacket) {
            var1.cancel();
            this.intValue6 = playerpositionlooks2cpacket.teleportId();
            mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(playerpositionlooks2cpacket.teleportId()));
            if (this.atomicInteger.get() > 0) {
                this.atomicInteger.decrementAndGet();
                this.cooldownTimer2.reset();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null) {
            if (this.mode.is("Vulcan") && this.setbackDisable.getValue() && this.intValue10 <= 0 && !var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                mc.execute(() -> {
                    if (this.isEnabled() && this.mode.is("Vulcan")) {
                        this.setEnabled(false);
                    }
                });
            }

            if (this.mode.is("BlockFly")) {
                this.priv_dfj(var1);
            } else if (this.priv_ifj()) {
                if (this.mode.is("Damage")) {
                    if (!var1.isSend()
                        && var1.getPacket() instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket
                        && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()) {
                        Vec3d vec3d = entityvelocityupdates2cpacket.getVelocity();
                        double d0 = vec3d.y / 8000.0;
                        if (d0 > 0.2) {
                            this.doubleValue = d0;
                            this.intValue2 = this.boostTicks.getValue().intValue() * 2;
                        }
                    }
                } else {
                    if (this.mode.is("Grim")) {
                        this.priv_aafi(var1);
                    }

                    if (this.mode.is("Matrix")) {
                        this.priv_nfi(var1);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_bfj();
        this.intValue6 = 0;
        this.priv_yfi();
        this.priv_efj();
        this.priv_cfk();
        this.intValue5 = 0;
        this.flag = true;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (!this.mode.is("Matrix") && this.flag5) {
            TimerSpeedImpl.resetSpeed();
            this.flag5 = false;
        }

        if (mc.player != null && mc.world != null) {
            if (this.mode.is("GrimEntity")) {
                this.priv_cfj();
            } else if (this.mode.is("BlockFly")) {
                this.priv_jfj();
            } else if (this.mode.is("Levitation")) {
                this.priv_qfj();
            } else if (this.mode.is("Ground")) {
                this.priv_rfj();
            } else if (this.mode.is("FunTime")) {
                this.priv_gfj();
            } else if (this.mode.is("Polar")) {
                this.priv_afk();
            } else if (this.mode.is("Vulcan")) {
                this.priv_bfk();
            } else if (!this.priv_ifj()) {
                if (this.mode.is("Vanilla")) {
                    mc.player.getAbilities().flying = false;
                    mc.player.getAbilities().allowFlying = false;
                }

                if (this.mode.is("Damage")) {
                    this.intValue2 = 0;
                }

                if (this.mode.is("Grim") && this.flag2) {
                    this.priv_afj();
                }

                if (this.flag5) {
                    TimerSpeedImpl.resetSpeed();
                    this.flag5 = false;
                }
            } else if (this.mode.is("Vanilla")) {
                mc.player.getAbilities().allowFlying = true;
                mc.player.getAbilities().setFlySpeed(this.speed.getValue() / 5.0F);
            } else if (this.mode.is("Glide")) {
                Vec3d vec3d2 = this.priv_ufj((double)this.speed.getValue().floatValue());
                mc.player.setVelocity(vec3d2.x, 0.023, vec3d2.z);
            } else if (this.mode.is("RW Dragon")) {
                this.priv_vfj();
            } else if (!this.mode.is("Damage")) {
                if (this.mode.is("Matrix")) {
                    this.priv_mfi();
                } else {
                    if (this.mode.is("Grim")) {
                        this.priv_bbfi();
                    }

                    Vec3d vec3d1 = this.priv_ufj((double)this.speed.getValue().floatValue());
                    boolean flagx = InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode());
                    boolean flag1 = InputUtil.isKeyPressed(mc.getWindow(), mc.options.sneakKey.getDefaultKey().getCode());
                    double d0 = 0.0;
                    if (flagx) {
                        d0 += (double)this.verticalSpeed.getValue().floatValue();
                    }

                    if (flag1) {
                        d0 -= (double)this.verticalSpeed.getValue().floatValue();
                    }

                    mc.player.setVelocity(vec3d1.x, d0, vec3d1.z);
                    mc.player.fallDistance = 0.0;
                    if (this.mode.is("Velocity") && this.antiKick.getValue()) {
                        this.intValue++;
                        if (this.intValue >= 15) {
                            mc.player.setVelocity(vec3d1.x, -0.04, vec3d1.z);
                            this.intValue = 0;
                        }
                    }
                }
            } else if (this.intValue2 > 0 && this.doubleValue > 0.0) {
                this.intValue2--;
                Vec3d vec3d = this.priv_ufj((double)this.speed.getValue().floatValue());
                mc.player.setVelocity(vec3d.x, this.doubleValue, vec3d.z);
                mc.player.fallDistance = 0.0;
            } else {
                this.intValue2 = 0;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.player.getAbilities().flying = false;
            mc.player.getAbilities().allowFlying = false;
            if (this.mode.is("GrimEntity")) {
                Vec3d vec3d = mc.player.getVelocity();
                mc.player.setVelocity(vec3d.x * 0.65, vec3d.y, vec3d.z * 0.65);
            }
        }

        if (this.mode.is("Polar") && mc.player != null) {
            Vec3d vec3d1 = mc.player.getVelocity();
            mc.player.setVelocity(0.0, vec3d1.y, 0.0);
        }

        this.intValue = 0;
        this.intValue2 = 0;
        this.priv_afj();
        this.priv_zfj();
        this.priv_bfj();
        if (this.flag5) {
            TimerSpeedImpl.resetSpeed();
            this.flag5 = false;
        }

        this.priv_yfi();
        this.priv_cfk();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_bfj();
        this.priv_yfi();
        this.priv_efj();
        this.priv_cfk();
        this.intValue5 = 0;
        this.flag = true;
        if (this.mode.is("Polar") && mc.player != null) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            Vec3d vec3d = mc.player.getVelocity();
            mc.player.setVelocity(vec3d.x, 0.03, vec3d.z);
            mc.player.fallDistance = 0.0;
        }
    }
}
