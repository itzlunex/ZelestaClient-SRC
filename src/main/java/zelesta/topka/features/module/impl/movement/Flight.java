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
        .onAction(this::disableBlink);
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
    private static final int INT_VALUE_49 = 8;
    private static final double DOUBLE_VALUE_65 = 1.1;
    private static final double DOUBLE_VALUE_66 = 0.65;
    private static final int INT_VALUE_50 = 150;
    private static final int INT_VALUE_51 = 250;
    private static final int INT_VALUE_52 = 1999;
    private static final int INT_VALUE_53 = 1;
    private static final double DOUBLE_VALUE_67 = 1.01;
    private static final double DOUBLE_VALUE_68 = 0.42;
    private static final float FLOAT_VALUE_19 = 0.1F;
    private static final float FLOAT_VALUE_20 = 80.0F;
    private static final float FLOAT_VALUE_21 = 40.0F;
    private static final double DOUBLE_VALUE_69 = 6.8;
    private static final double DOUBLE_VALUE_70 = 8.25;
    private static final double DOUBLE_VALUE_71 = 0.1;
    private final Queue<Packet<?>> queue6 = new ConcurrentLinkedQueue<>();
    private final Queue<Packet<?>> queue7 = new ConcurrentLinkedQueue<>();
    private final AtomicInteger atomicInteger = new AtomicInteger();
    private final CooldownTimer cooldownTimer11 = new CooldownTimer();
    private final CooldownTimer cooldownTimer12 = new CooldownTimer();
    private final CooldownTimer cooldownTimer13 = new CooldownTimer();
    private final Random random = new Random();
    private final CooldownTimer cooldownTimer14 = new CooldownTimer();
    private final CooldownTimer cooldownTimer15 = new CooldownTimer();
    private final Random random2 = new Random();
    private boolean flag52 = true;
    private int intValue40;
    private int intValue41;
    private double doubleValue5;
    private int intValue42;
    private boolean flag53;
    private boolean flag54;
    private boolean flag55;
    private boolean flag56;
    private int delay;
    private boolean flag57;
    private int intValue43;
    private int intValue44;
    private int intValue45;
    private int intValue46;
    private double doubleValue6;
    private double doubleValue7;
    private double doubleValue8;
    private double doubleValue9;
    private double doubleValue10;
    private float yaw7;
    private float pitch4;
    private int intValue47;
    private int intValue48;
    private boolean flag58;

    public static Flight get() {
        return Modules.get(Flight.class);
    }

    private void tickEntityBoost() {
        if (!mc.world
            .getOtherEntities(
                mc.player,
                mc.player.getBoundingBox().expand((double)this.entityRange.getValue().floatValue()),
                entity -> entity instanceof AbstractBoatEntity || entity instanceof ShulkerEntity
            )
            .isEmpty()) {
            Vec3d vec = this.inputDirection((double)this.entityHSpeed.getValue().floatValue());
            double length = Math.hypot(vec.x, vec.z);
            if (length > (double)this.entityHSpeed.getValue().floatValue()) {
                vec = vec.multiply((double)this.entityHSpeed.getValue().floatValue() / length);
            }

            double d1 = 0.0;
            if (mc.options.jumpKey.isPressed()) {
                d1 += (double)this.entityVSpeed.getValue().floatValue();
            }

            if (mc.options.sneakKey.isPressed()) {
                d1 -= (double)this.entityVSpeed.getValue().floatValue();
            }

            double length2 = Math.sqrt(vec.x * vec.x + d1 * d1 + vec.z * vec.z);
            if (length2 > 1.1) {
                double d3 = 1.1 / length2;
                vec = vec.multiply(d3);
                d1 *= d3;
            }

            mc.player.setVelocity(vec.x, d1, vec.z);
            mc.player.fallDistance = 0.0;
        }
    }

    private int findEmptyHotbarSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    private boolean isPlaceableBlock(Item item) {
        if (!(item instanceof BlockItem blockItem)) {
            return false;
        } else {
            Block block = blockItem.getBlock();
            return block instanceof PaneBlock && block != Blocks.IRON_BARS;
        }
    }

    private void resetBlockFly() {
        this.intValue47 = 0;
        this.intValue48 = 8;
        this.flag58 = false;
    }

    private void flushOutgoing() {
        if (mc.player == null) {
            this.queue6.clear();
        } else {
            this.flag55 = true;

            Packet packet;
            try {
                while ((packet = this.queue6.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag55 = false;
            }
        }
    }

    private void resetBlink() {
        this.queue7.clear();
        this.flag57 = false;
        this.cooldownTimer13.reset();
        this.delay = this.nextBlinkInterval();
    }

    private void tickFlightToggle() {
        if (this.flag53) {
            this.intValue42++;
            if (this.intValue42 >= 8) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                this.intValue42 = 0;
                this.flag53 = false;
            }
        }
    }

    private void placeBlockBelow() {
        if (mc.interactionManager != null) {
            BlockPos pos = BlockPos.ofFloored(mc.player.getEntityPos()).down();
            if (mc.world.getBlockState(pos).isReplaceable()) {
                int replaceableBlockSlot = this.findReplaceableBlockSlot();
                if (replaceableBlockSlot != -1) {
                    BlockHitResult hit = new BlockHitResult(
                        Vec3d.ofCenter(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false
                    );
                    PlaceUtil.aimAt(hit.getPos());
                    CrystalUtil.place(hit, replaceableBlockSlot, true);
                }
            }
        }
    }

    private int findBlockSlot(boolean var1) {
        int i = var1 ? 0 : 9;
        int j = var1 ? 9 : 36;

        for (int k = i; k < j; k++) {
            ItemStack stack = mc.player.getInventory().getStack(k);
            if (this.isPlaceableBlock(stack.getItem())) {
                return k;
            }
        }

        return -1;
    }

    private int findReplaceableBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem blockItem && !blockItem.getBlock().getDefaultState().isReplaceable()) {
                return i;
            }
        }

        return -1;
    }

    private void resetGrim() {
        this.intValue42 = 0;
        this.flag53 = false;
        this.flag54 = false;
        this.queue6.clear();
    }

    private void queueBlinkPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend() && !this.flag57) {
            Packet packet = packetEvent.getPacket();
            if (!isBlinkable(packet) && this.queue7.size() < this.maxQueue.getValue().intValue()) {
                packetEvent.cancel();
                this.queue7.add(packet);
            }
        }
    }

    private boolean isWebConditionMet() {
        return !this.onlyInWeb.getValue() || RotationMathUtil.isPlayerInWeb();
    }

    private void handleGrimPacket(PacketEvent packetEvent) {
        if (!this.flag55) {
            Packet packet = packetEvent.getPacket();
            if (packetEvent.isSend()) {
                if (packet instanceof CommonPongC2SPacket && this.flag54) {
                    packetEvent.cancel();
                    if (this.queue6.isEmpty()) {
                        this.flag53 = true;
                    }

                    this.queue6.add(packet);
                } else if (packet instanceof PlayerInteractEntityC2SPacket && this.flag54 && !this.queue6.isEmpty()) {
                    this.flushOutgoing();
                }
            } else if (packet instanceof PlayerPositionLookS2CPacket && this.flag54 && !this.queue6.isEmpty()) {
                this.flushOutgoing();
            } else if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
                && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
                if (this.flag54 || !this.queue6.isEmpty()) {
                    return;
                }

                this.intValue42 = 0;
                this.flag54 = true;
                packetEvent.cancel();
            }
        }
    }

    private void tickCreative() {
        if (mc.player.getAbilities().flying) {
            mc.player.setVelocity(Vec3d.ZERO);
            boolean isKeyPressed = InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode());
            boolean isKeyPressed2 = InputUtil.isKeyPressed(mc.getWindow(), mc.options.sneakKey.getDefaultKey().getCode());
            Input input = mc.player.input;
            boolean flag2x = input != null
                && (input.playerInput.forward() || input.playerInput.backward() || input.playerInput.left() || input.playerInput.right());
            if (flag2x) {
                Vec3d vec = this.inputDirection(!isKeyPressed && !isKeyPressed2 ? 1.09 : 0.7);
                mc.player.setVelocity(vec.x, mc.player.getVelocity().y, vec.z);
            }

            if (isKeyPressed2 && !flag2x) {
                mc.player.setVelocity(0.0, -1.0, 0.0);
            } else if (isKeyPressed && !flag2x) {
                mc.player.setVelocity(0.0, 1.0, 0.0);
            }

            if (isKeyPressed2) {
                mc.player.setVelocity(mc.player.getVelocity().x, -0.74, mc.player.getVelocity().z);
            } else if (isKeyPressed) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.74, mc.player.getVelocity().z);
            }

            mc.player.fallDistance = 0.0;
        }
    }

    private static boolean isBlinkable(Packet<?> packet) {
        return packet instanceof PlayerMoveC2SPacket
            || packet instanceof ClientCommandC2SPacket
            || packet instanceof PlayerInputC2SPacket
            || packet instanceof CommonPongC2SPacket
            || packet instanceof KeepAliveC2SPacket
            || packet instanceof ClientStatusC2SPacket;
    }

    private int nextBlinkInterval() {
        return !this.smart.getValue() ? this.interval.getValue().intValue() : 150 + this.random.nextInt(101);
    }

    private boolean isGlassPane(BlockPos pos) {
        BlockState blockState = mc.world.getBlockState(pos);
        Block block = blockState.getBlock();
        return block instanceof PaneBlock && block != Blocks.IRON_BARS;
    }

    private void flushBlink() {
        if (mc.player == null) {
            this.queue7.clear();
        } else {
            this.flag57 = true;

            Packet packet;
            try {
                while ((packet = this.queue7.poll()) != null) {
                    mc.player.networkHandler.sendPacket(packet);
                }
            } finally {
                this.flag57 = false;
            }
        }
    }

    private void tickMatrix() {
        if (mc.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 1999, 1));
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x * 1.01, (double)this.levitationSpeed.getValue().floatValue(), velocity.z * 1.01);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player
                .networkHandler
                .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, mc.player.getBlockPos().offset(Direction.UP), Direction.UP));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
        }
    }

    private void tickJumpFly() {
        this.intValue43++;
        if (this.intValue43 % 2 == 0) {
            if (this.intValue43 % 4 == 0) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            } else {
                mc.player.jump();
            }

            mc.player.fallDistance = 0.0;
        }
    }

    private void tickAirPlace() {
        float delay = 40.0F + this.random2.nextFloat(20.0F);
        if (this.cooldownTimer15.finished((double)delay)) {
            BlockPos pos = BlockPos.ofFloored(mc.player.getEntityPos());
            BlockPos pos2 = pos;
            BlockPos pos3 = pos.down();
            if (!mc.world.getBlockState(pos).isAir()) {
                pos2 = pos.up();
                pos3 = pos2.down();
            }

            if (mc.world.getBlockState(pos2).isAir()) {
                BlockState blockState = mc.world.getBlockState(pos3);
                if ((blockState.isSolidBlock(mc.world, pos3) || this.isGlassPane(pos3)) && this.placeWithSwap(pos3, Direction.UP)) {
                    this.cooldownTimer15.reset();
                }
            }
        }
    }

    private void tickBlink() {
        if (this.airPlace.getValue()) {
            this.placeBlockBelow();
        }

        if (!this.queue7.isEmpty() && this.cooldownTimer13.finished((double)this.delay)) {
            this.flushBlink();
            this.cooldownTimer13.reset();
            this.delay = this.nextBlinkInterval();
        }
    }

    private boolean placeWithSwap(BlockPos pos, Direction up) {
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return false;
        } else {
            int blockSlot = this.findBlockSlot(true);
            if (blockSlot != -1) {
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(blockSlot);
                mc.interactionManager.syncSelectedSlot();
                boolean flag1 = this.placeAgainst(pos, up);
                mc.player.getInventory().setSelectedSlot(selectedSlot);
                mc.interactionManager.syncSelectedSlot();
                return flag1;
            } else {
                int blockSlot2 = this.findBlockSlot(false);
                if (blockSlot2 == -1) {
                    return false;
                } else {
                    int emptyHotbarSlot = this.findEmptyHotbarSlot();
                    if (emptyHotbarSlot == -1) {
                        return false;
                    } else {
                        int selectedSlot = mc.player.getInventory().getSelectedSlot();
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, blockSlot2, emptyHotbarSlot, SlotActionType.SWAP, mc.player);
                        mc.player.getInventory().setSelectedSlot(emptyHotbarSlot);
                        mc.interactionManager.syncSelectedSlot();
                        boolean flagx = this.placeAgainst(pos, up);
                        mc.player.getInventory().setSelectedSlot(selectedSlot);
                        mc.interactionManager.syncSelectedSlot();
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, blockSlot2, emptyHotbarSlot, SlotActionType.SWAP, mc.player);
                        return flagx;
                    }
                }
            }
        }
    }

    private void disableBlink() {
        if (!this.mode.is("BlockFly")) {
            this.flushBlink();
        }
    }

    private void applyPlaceRotation(MotionEvent motionEvent) {
        Direction horizontalFacing = mc.player.getHorizontalFacing();
        BlockPos pos = BlockPos.ofFloored(mc.player.getEntityPos()).offset(horizontalFacing);
        BlockPos pos2 = BlockPos.ofFloored(mc.player.getEntityPos());
        if (this.isGlassPane(pos) || this.isGlassPane(pos2)) {
            float delay = 80.0F + this.random2.nextFloat(25.0F);
            if (this.cooldownTimer14.finished((double)delay) && mc.player.horizontalCollision) {
                motionEvent.ground(true);
                mc.player.setOnGround(true);
                mc.player.jump();
                mc.player.fallDistance = 0.0;
                this.cooldownTimer14.reset();
            }
        }
    }

    private void resetPacketFly() {
        this.atomicInteger.set(0);
        this.intValue45 = 0;
        this.intValue46 = 0;
        this.doubleValue9 = 0.0;
        this.doubleValue10 = 0.0;
        this.cooldownTimer11.reset();
        this.cooldownTimer12.reset();
    }

    private void tickGlide() {
        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed(0.1F);
        }

        this.tickAirPlace();
    }

    private void tickPacketFly() {
        this.doubleValue6 = mc.player.getX();
        this.doubleValue7 = mc.player.getY();
        this.doubleValue8 = mc.player.getZ();
        this.yaw7 = mc.player.getYaw();
        this.pitch4 = mc.player.getPitch();
        Vec3d vec = this.inputDirection(1.0);
        double length = Math.sqrt(vec.x * vec.x + vec.z * vec.z);
        boolean flagx = length > 1.0E-4;
        double d1 = 0.0;
        double d2 = 0.0;
        if (flagx) {
            d1 = vec.x / length;
            d2 = vec.z / length;
        }

        double matrixSpeed = 0.0;
        double matrixSpeed2 = 0.0;
        boolean isPressed = mc.options.jumpKey.isPressed();
        boolean isPressed2 = mc.options.sneakKey.isPressed();
        if (!isPressed && !isPressed2) {
            if (flagx) {
                matrixSpeed = (double)this.matrixSpeed.getValue().floatValue();
            }
        } else if (isPressed) {
            matrixSpeed2 = (double)this.matrixSpeed.getValue().floatValue();
            if (flagx) {
                matrixSpeed2 = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
                matrixSpeed = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
            }
        } else {
            matrixSpeed2 = (double)(-this.matrixSpeed.getValue());
            if (flagx) {
                matrixSpeed2 = (double)(-this.matrixSpeed.getValue()) / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
                matrixSpeed = (double)this.matrixSpeed.getValue().floatValue() / Math.sqrt(2.0) / (double)this.divide.getValue().floatValue();
            }
        }

        int packets = this.packets.getValue().intValue();
        if (this.cooldownTimer11.finished(4000.0)) {
            this.intValue45 = 3;
        }

        if (this.intValue45 > 0) {
            packets = 1;
            matrixSpeed = 0.0;
            matrixSpeed2 = 0.0;
        }

        if (this.atomicInteger.get() > 0 && this.cooldownTimer12.finished(1000.0)) {
            this.atomicInteger.set(0);
        }

        if ((matrixSpeed != 0.0 || matrixSpeed2 != 0.0 || this.intValue45 > 0) && this.atomicInteger.get() <= 0) {
            if (this.rotationFix.getValue()) {
                mc.player.networkHandler.sendPacket(new PositionAndOnGround(this.doubleValue9, this.doubleValue7, this.doubleValue10, false, false));
                this.intValue44++;
                mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(this.intValue44));
                this.atomicInteger.incrementAndGet();
            }

            this.cooldownTimer11.reset();

            for (int j = 0; j < packets; j++) {
                this.doubleValue9 = this.doubleValue6 + 90.0 + Math.random() * 90.0;
                this.doubleValue10 = this.doubleValue8 + 90.0 + Math.random() * 90.0;
                if (this.intValue46 > 0) {
                    mc.player
                        .networkHandler
                        .sendPacket(new PositionAndOnGround(this.doubleValue6 + d1 * matrixSpeed, this.doubleValue7 + matrixSpeed2, this.doubleValue8 + d2 * matrixSpeed, false, false));
                }

                mc.player
                    .networkHandler
                    .sendPacket(new Full(this.doubleValue9, this.doubleValue7, this.doubleValue10, this.yaw7, this.pitch4, false, false));
                this.intValue44++;
                mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(this.intValue44));
                this.atomicInteger.incrementAndGet();
                if (this.intValue46 > 0) {
                    mc.player.setPosition(this.doubleValue6 + d1 * matrixSpeed, this.doubleValue7 + matrixSpeed2, this.doubleValue8 + d2 * matrixSpeed);
                    this.doubleValue6 = mc.player.getX();
                    this.doubleValue7 = mc.player.getY();
                    this.doubleValue8 = mc.player.getZ();
                }
            }

            if (this.rotationFix.getValue()) {
                mc.player
                    .networkHandler
                    .sendPacket(new Full(this.doubleValue6, this.doubleValue7, this.doubleValue8, this.yaw7, this.pitch4, false, false));
            }

            this.intValue46++;
        }

        mc.player.setVelocity(Vec3d.ZERO);
        mc.player.fallDistance = 0.0;
        TimerSpeedImpl.setSpeed(this.timerSpeed.getValue());
        this.flag56 = true;
        if (this.intValue45 > 0) {
            this.intValue45--;
        }
    }

    private void tickFreeMotion() {
        double yaw = Math.toRadians((double)mc.player.getYaw());
        double d1 = 0.0;
        double d2 = 0.0;
        if (mc.options.forwardKey.isPressed()) {
            d1 -= Math.sin(yaw) * 6.8;
            d2 += Math.cos(yaw) * 6.8;
        }

        if (mc.options.backKey.isPressed()) {
            d1 += Math.sin(yaw) * 6.8;
            d2 -= Math.cos(yaw) * 6.8;
        }

        if (mc.options.leftKey.isPressed()) {
            d1 -= Math.cos(yaw) * 6.8;
            d2 -= Math.sin(yaw) * 6.8;
        }

        if (mc.options.rightKey.isPressed()) {
            d1 += Math.cos(yaw) * 6.8;
            d2 += Math.sin(yaw) * 6.8;
        }

        double d3;
        if (mc.options.jumpKey.isPressed()) {
            d3 = 8.25;
        } else if (mc.options.sneakKey.isPressed()) {
            d3 = -1.4;
        } else {
            if (this.flag52) {
                d3 = 0.1;
            } else {
                d3 = -0.1;
            }

            if (mc.player.age % 2 == 0) {
                this.flag52 = !this.flag52;
            }
        }

        mc.player.fallDistance = 0.0;
        mc.player.setVelocity(d1, d3, d2);
    }

    private void aimAtBlock(BlockPos pos, Direction up) {
        Vec3d vec = Vec3d.ofCenter(pos).add(Vec3d.of(up.getVector()).multiply(0.5));
        RotationComponent.update(this.rotationTo(vec), 255.0F, 255.0F, 0, 50);
    }

    private boolean placeAgainst(BlockPos pos, Direction up) {
        if (mc.interactionManager == null) {
            return false;
        } else {
            this.aimAtBlock(pos, up);
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), up, pos, false);
            return mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted();
        }
    }

    private Rotation rotationTo(Vec3d vec) {
        Vec3d vec2 = vec.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec2.z, vec2.x)) - 90.0F;
        float clamped = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))), -90.0, 90.0);
        return new Rotation(MathHelper.wrapDegrees(f), clamped);
    }

    private Vec3d inputDirection(double speed) {
        Vec3d vec = Vec3d.fromPolar(0.0F, mc.player.getYaw());
        Vec3d vec2 = Vec3d.fromPolar(0.0F, mc.player.getYaw() + 90.0F);
        double d0 = 0.0;
        double d1 = 0.0;
        Input input = mc.player.input;
        if (input != null) {
            if (input.playerInput.forward()) {
                d0 += vec.x * speed;
                d1 += vec.z * speed;
            }

            if (input.playerInput.backward()) {
                d0 -= vec.x * speed;
                d1 -= vec.z * speed;
            }

            if (input.playerInput.left()) {
                d0 -= vec2.x * speed;
                d1 -= vec2.z * speed;
            }

            if (input.playerInput.right()) {
                d0 += vec2.x * speed;
                d1 += vec2.z * speed;
            }
        }

        return new Vec3d(d0, 0.0, d1);
    }

    private void tickBlockFly() {
        if (this.intValue48 > 0) {
            this.intValue48--;
        }

        if (mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.isClimbing() || mc.player.isGliding()) {
            this.resetBlockFly();
        } else if (mc.player.isOnGround()) {
            this.flag58 = false;
            this.intValue47 = 0;
            this.intValue48 = 8;
            mc.player.jump();
            this.setHorizontalSpeed(Math.min(this.vulcanSpeed.getValue(), 0.22F), mc.player.getVelocity().y);
        } else if (!this.flag58) {
            this.setHorizontalSpeed(Math.min(this.vulcanSpeed.getValue(), 0.22F), mc.player.getVelocity().y);
            if (mc.player.getVelocity().y <= 0.0) {
                this.flag58 = true;
                this.intValue47 = 0;
            }
        } else {
            this.intValue47++;
            float vulcanSpeed = this.vulcanSpeed.getValue();
            if (mc.player.horizontalCollision) {
                vulcanSpeed *= 0.55F;
            }

            if (this.intValue47 % 7 == 0) {
                vulcanSpeed *= 0.82F;
            }

            double y;
            if (mc.options.sneakKey.isPressed()) {
                y = -0.145;
            } else if (mc.options.jumpKey.isPressed()) {
                y = this.intValue47 % 3 == 0 ? (double)this.vulcanLift.getValue().floatValue() : -0.018;
            } else {
                y = this.intValue47 % 5 == 0 ? -0.105 : -0.075;
            }

            this.setHorizontalSpeed(vulcanSpeed, y);
        }
    }

    private void setHorizontalSpeed(float vulcanSpeed, double y) {
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(0.0, y, 0.0);
        } else {
            float yaw = mc.player.getYaw();
            float forwardSpeed = mc.player.forwardSpeed;
            float sidewaysSpeed = mc.player.sidewaysSpeed;
            float yaw2 = yaw;
            if (forwardSpeed != 0.0F) {
                if (sidewaysSpeed > 0.0F) {
                    yaw2 = yaw + (forwardSpeed > 0.0F ? -45.0F : 45.0F);
                } else if (sidewaysSpeed < 0.0F) {
                    yaw2 = yaw + (forwardSpeed > 0.0F ? 45.0F : -45.0F);
                }

                sidewaysSpeed = 0.0F;
                forwardSpeed = forwardSpeed > 0.0F ? 1.0F : -1.0F;
            }

            double d0 = Math.toRadians((double)(yaw2 + 90.0F));
            double cos = Math.cos(d0);
            double sin = Math.sin(d0);
            double d3 = (double)(forwardSpeed * vulcanSpeed) * cos + (double)(sidewaysSpeed * vulcanSpeed) * sin;
            double d4 = (double)(forwardSpeed * vulcanSpeed) * sin - (double)(sidewaysSpeed * vulcanSpeed) * cos;
            mc.player.setVelocity(d3, y, d4);
        }
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (mc.player != null) {
            if (this.mode.is("Ground")) {
                if (this.intValue43 % 2 == 0) {
                    motionEvent.ground(true);
                    mc.player.setOnGround(true);
                }
            } else if (this.mode.is("FunTime")) {
                this.applyPlaceRotation(motionEvent);
            } else if (this.isWebConditionMet() && this.mode.is("Matrix")) {
                motionEvent.cancel();
            }
        }
    }

    private void handleTeleportPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
            packetEvent.cancel();
            this.intValue44 = playerPositionLookS2CPacket.teleportId();
            mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(playerPositionLookS2CPacket.teleportId()));
            if (this.atomicInteger.get() > 0) {
                this.atomicInteger.decrementAndGet();
                this.cooldownTimer12.reset();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null) {
            if (this.mode.is("Vulcan") && this.setbackDisable.getValue() && this.intValue48 <= 0 && !packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                mc.execute(() -> {
                    if (this.isEnabled() && this.mode.is("Vulcan")) {
                        this.setEnabled(false);
                    }
                });
            }

            if (this.mode.is("BlockFly")) {
                this.queueBlinkPacket(packetEvent);
            } else if (this.isWebConditionMet()) {
                if (this.mode.is("Damage")) {
                    if (!packetEvent.isSend()
                        && packetEvent.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
                        && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
                        Vec3d velocity = entityVelocityUpdateS2CPacket.getVelocity();
                        double d0 = velocity.y / 8000.0;
                        if (d0 > 0.2) {
                            this.doubleValue5 = d0;
                            this.intValue41 = this.boostTicks.getValue().intValue() * 2;
                        }
                    }
                } else {
                    if (this.mode.is("Grim")) {
                        this.handleGrimPacket(packetEvent);
                    }

                    if (this.mode.is("Matrix")) {
                        this.handleTeleportPacket(packetEvent);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetGrim();
        this.intValue44 = 0;
        this.resetPacketFly();
        this.resetBlink();
        this.resetBlockFly();
        this.intValue43 = 0;
        this.flag52 = true;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (!this.mode.is("Matrix") && this.flag56) {
            TimerSpeedImpl.resetSpeed();
            this.flag56 = false;
        }

        if (mc.player != null && mc.world != null) {
            if (this.mode.is("GrimEntity")) {
                this.tickEntityBoost();
            } else if (this.mode.is("BlockFly")) {
                this.tickBlink();
            } else if (this.mode.is("Levitation")) {
                this.tickMatrix();
            } else if (this.mode.is("Ground")) {
                this.tickJumpFly();
            } else if (this.mode.is("FunTime")) {
                this.tickGlide();
            } else if (this.mode.is("Polar")) {
                this.tickFreeMotion();
            } else if (this.mode.is("Vulcan")) {
                this.tickBlockFly();
            } else if (!this.isWebConditionMet()) {
                if (this.mode.is("Vanilla")) {
                    mc.player.getAbilities().flying = false;
                    mc.player.getAbilities().allowFlying = false;
                }

                if (this.mode.is("Damage")) {
                    this.intValue41 = 0;
                }

                if (this.mode.is("Grim") && this.flag53) {
                    this.flushOutgoing();
                }

                if (this.flag56) {
                    TimerSpeedImpl.resetSpeed();
                    this.flag56 = false;
                }
            } else if (this.mode.is("Vanilla")) {
                mc.player.getAbilities().allowFlying = true;
                mc.player.getAbilities().setFlySpeed(this.speed.getValue() / 5.0F);
            } else if (this.mode.is("Glide")) {
                Vec3d vec = this.inputDirection((double)this.speed.getValue().floatValue());
                mc.player.setVelocity(vec.x, 0.023, vec.z);
            } else if (this.mode.is("RW Dragon")) {
                this.tickCreative();
            } else if (!this.mode.is("Damage")) {
                if (this.mode.is("Matrix")) {
                    this.tickPacketFly();
                } else {
                    if (this.mode.is("Grim")) {
                        this.tickFlightToggle();
                    }

                    Vec3d vec = this.inputDirection((double)this.speed.getValue().floatValue());
                    boolean isKeyPressed = InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode());
                    boolean isKeyPressed2 = InputUtil.isKeyPressed(mc.getWindow(), mc.options.sneakKey.getDefaultKey().getCode());
                    double d0 = 0.0;
                    if (isKeyPressed) {
                        d0 += (double)this.verticalSpeed.getValue().floatValue();
                    }

                    if (isKeyPressed2) {
                        d0 -= (double)this.verticalSpeed.getValue().floatValue();
                    }

                    mc.player.setVelocity(vec.x, d0, vec.z);
                    mc.player.fallDistance = 0.0;
                    if (this.mode.is("Velocity") && this.antiKick.getValue()) {
                        this.intValue40++;
                        if (this.intValue40 >= 15) {
                            mc.player.setVelocity(vec.x, -0.04, vec.z);
                            this.intValue40 = 0;
                        }
                    }
                }
            } else if (this.intValue41 > 0 && this.doubleValue5 > 0.0) {
                this.intValue41--;
                Vec3d vec = this.inputDirection((double)this.speed.getValue().floatValue());
                mc.player.setVelocity(vec.x, this.doubleValue5, vec.z);
                mc.player.fallDistance = 0.0;
            } else {
                this.intValue41 = 0;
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
                Vec3d velocity = mc.player.getVelocity();
                mc.player.setVelocity(velocity.x * 0.65, velocity.y, velocity.z * 0.65);
            }
        }

        if (this.mode.is("Polar") && mc.player != null) {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(0.0, velocity.y, 0.0);
        }

        this.intValue40 = 0;
        this.intValue41 = 0;
        this.flushOutgoing();
        this.flushBlink();
        this.resetGrim();
        if (this.flag56) {
            TimerSpeedImpl.resetSpeed();
            this.flag56 = false;
        }

        this.resetPacketFly();
        this.resetBlockFly();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetGrim();
        this.resetPacketFly();
        this.resetBlink();
        this.resetBlockFly();
        this.intValue43 = 0;
        this.flag52 = true;
        if (this.mode.is("Polar") && mc.player != null) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, 0.03, velocity.z);
            mc.player.fallDistance = 0.0;
        }
    }
}
