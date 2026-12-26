package zelesta.topka.features.module.impl.movement;

import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Spider",
    desc = "Lets you climb walls",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Spider extends Module {
    public ModeSetting modeSpider = new ModeSetting(
            this, "Mode", "Default", "Matrix", "Ground Pulse", "FunTime", "Blocks", "Slime", "Water Bucket", "Phantom Water"
        )
        .alias("FT - 2", "Blocks")
        .alias("FT - 2 2", "Blocks")
        .alias("SpookyTime", "Water Bucket")
        .alias("Water", "Phantom Water");
    private final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.5F, 4.0F, 0.05F)
        .setVisible(() -> this.modeSpider.is("Default") || this.modeSpider.is("FunTime"));
    private final NumberSetting delayMs = new NumberSetting(this, "Delay ms", 90.0F, 40.0F, 400.0F, 10.0F)
        .setVisible(() -> this.modeSpider.is("Matrix") || this.modeSpider.is("Blocks"));
    private final NumberSetting radius = new NumberSetting(this, "Radius", 5.0F, 1.0F, 10.0F, 0.5F).setVisible(() -> this.modeSpider.is("Phantom Water"));
    private final BooleanSetting autoBucket = new BooleanSetting(this, "Auto bucket", true).setVisible(() -> this.modeSpider.is("Phantom Water"));
    private final BindSetting placeKey = new BindSetting(this, "Place key").setVisible(() -> this.modeSpider.is("Phantom Water"));
    private static final int INT_VALUE_64 = 45;
    private static final int INT_VALUE_65 = -16728065;
    private static final int[] COLORS = new int[]{-16728065, -16728065, -16728065, -16728065};
    private static final int INT_VALUE_66 = 63;
    private final CopyOnWriteArrayList<BlockPos> copyOnWriteArrayList = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator7 = new BufferAllocator(65536);
    private boolean flag85 = false;
    private final TimerUtil timerUtil5 = new TimerUtil();
    private final TimerUtil timerUtil6 = new TimerUtil();
    private final TimerUtil timerUtil7 = new TimerUtil();
    private int intValue73;
    private boolean flag86;

    private void tickSlimeClimb() {
        BlockPos pos = BlockPos.ofFloored(mc.player.getEntityPos());
        boolean flagx = mc.world.getBlockState(pos.offset(Direction.EAST)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(pos.offset(Direction.WEST)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(pos.offset(Direction.SOUTH)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(pos.offset(Direction.NORTH)).isOf(Blocks.SLIME_BLOCK);
        if (flagx
            && !(mc.player.getVelocity().y <= -1.0)
            && mc.crosshairTarget instanceof BlockHitResult hit
            && hit.getType() == Type.BLOCK
            && !mc.world.getBlockState(hit.getBlockPos()).isAir()) {
            int itemInHotBar = InventoryUtil.getItemInHotBar(Items.SLIME_BLOCK);
            if (itemInHotBar != -1) {
                BlockHitResult hit2 = new BlockHitResult(hit.getPos(), hit.getSide(), hit.getBlockPos(), true);
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(itemInHotBar);
                mc.interactionManager.syncSelectedSlot();
                this.flag86 = true;
                if (this.intValue73 >= 1) {
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit2);
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.62, mc.player.getVelocity().z);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    this.intValue73 = 0;
                } else {
                    this.intValue73++;
                }

                mc.player.getInventory().setSelectedSlot(selectedSlot);
                mc.interactionManager.syncSelectedSlot();
            }
        }
    }

    private void tickBlockClimb(MotionEvent motionEvent) {
        if (!mc.player.isOnGround()) {
            int climbItemSlot = this.findClimbItemSlot();
            if (climbItemSlot != -1) {
                RotationComponent.update(new Rotation(mc.gameRenderer.getCamera().getYaw(), 62.0F), 255.0F, 255.0F, 0, 50);
                if (mc.crosshairTarget instanceof BlockHitResult hit
                    && hit.getType() == Type.BLOCK
                    && !mc.world.getBlockState(hit.getBlockPos()).isReplaceable()) {
                    long delayMs = this.delayMs.getValue().longValue();
                    if (this.timerUtil6.hasTimeElapsed(delayMs)) {
                        int selectedSlot = mc.player.getInventory().getSelectedSlot();
                        mc.player.getInventory().setSelectedSlot(climbItemSlot);
                        mc.interactionManager.syncSelectedSlot();
                        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.player.getInventory().setSelectedSlot(selectedSlot);
                        mc.interactionManager.syncSelectedSlot();
                        this.timerUtil6.reset();
                    }

                    if (this.timerUtil5.finished(Math.max(80L, delayMs + 20L))) {
                        motionEvent.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil5.reset();
                    }
                }
            }
        }
    }

    private void restoreBlocks() {
        if (mc.world != null) {
            for (BlockPos pos : this.copyOnWriteArrayList) {
                if (mc.world.getBlockState(pos).isOf(Blocks.WATER)) {
                    mc.world.setBlockState(pos, Blocks.AIR.getDefaultState());
                }
            }
        }

        this.copyOnWriteArrayList.clear();
    }

    public boolean hozColl() {
        return mc.player.horizontalCollision;
    }

    private int findClimbItemSlot() {
        if (mc.player == null) {
            return -1;
        } else {
            int i = -1;

            for (int j = 0; j < 9; j++) {
                ItemStack stack = mc.player.getInventory().getStack(j);
                if (stack.isOf(Items.COPPER_TRAPDOOR) || stack.isOf(Items.LIGHTNING_ROD)) {
                    return j;
                }

                if (i == -1 && stack.getItem() instanceof BlockItem) {
                    i = j;
                }
            }

            return i;
        }
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (mc.player != null && mc.world != null && this.hozColl()) {
            String modeSpider = this.modeSpider.getValue();
            switch (modeSpider) {
                case "Default":
                    if (!mc.player.isOnGround()) {
                        mc.player
                            .setVelocity(
                                mc.player.getVelocity().x,
                                0.21 * (double)this.speed.getValue().floatValue(),
                                mc.player.getVelocity().z
                            );
                        mc.player.fallDistance = 0.0;
                    }
                    break;
                case "Matrix":
                    long delayMs = this.delayMs.getValue().longValue();
                    if (this.timerUtil5.finished(delayMs)) {
                        motionEvent.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil5.reset();
                    }
                    break;
                case "Ground Pulse":
                    mc.player.setOnGround(mc.player.age % 3 == 0);
                    if (mc.player.isOnGround()) {
                        mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                        mc.player.fallDistance = 0.0;
                    }
                    break;
                case "FunTime":
                    long clamped = (long)MathHelper.clamp(320.0 / Math.max(0.5, (double)this.speed.getValue().floatValue()), 60.0, 480.0);
                    if (this.timerUtil5.finished(clamped)) {
                        motionEvent.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.verticalCollision = true;
                        mc.player.horizontalCollision = true;
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil5.reset();
                    }
                    break;
                case "Blocks":
                    this.tickBlockClimb(motionEvent);
                    break;
                case "Slime":
                    this.tickSlimeClimb();
                    break;
                case "Water Bucket":
                    if (mc.player.getMainHandStack().isOf(Items.WATER_BUCKET) && this.timerUtil7.finished(310L)) {
                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.player.setVelocity(mc.player.getVelocity().x, 0.35, mc.player.getVelocity().z);
                        mc.player.fallDistance = 0.0;
                        this.timerUtil7.reset();
                    }
            }
        }
    }

    private void tickPlaceClimb() {
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
            float radius = this.radius.getValue();
            if (!(mc.player.squaredDistanceTo(hit.getBlockPos().toCenterPos()) > (double)(radius * radius))) {
                BlockPos pos = hit.getBlockPos().offset(hit.getSide());
                if (mc.world.getBlockState(pos).isAir()
                    && !this.copyOnWriteArrayList.contains(pos)
                    && mc.player.getMainHandStack().isOf(Items.WATER_BUCKET)) {
                    mc.world.setBlockState(pos, Blocks.WATER.getDefaultState(), 3);
                    this.copyOnWriteArrayList.add(pos);
                    Notifications.send("Water placed", Notifications.Mode_nr.INFO, mc.player.getMainHandStack().copy(), 2000L);
                    if (this.autoBucket.getValue()
                        && !mc.player.getOffHandStack().isOf(Items.WATER_BUCKET)
                        && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                        mc.interactionManager
                            .clickSlot(
                                mc.player.playerScreenHandler.syncId, 45, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player
                            );
                    }
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.copyOnWriteArrayList.clear();
        this.flag85 = false;
        this.flag86 = false;
        this.intValue73 = 0;
        this.bufferAllocator7.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.copyOnWriteArrayList.isEmpty() && this.modeSpider.is("Phantom Water")) {
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator7);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();

            for (BlockPos pos : this.copyOnWriteArrayList) {
                EntityEsp.drawBoxOutline(
                    consumers.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    positionMatrix,
                    (double)pos.getX() - cameraPos.getX(),
                    (double)pos.getY() - cameraPos.getY(),
                    (double)pos.getZ() - cameraPos.getZ(),
                    (double)(pos.getX() + 1) - cameraPos.getX(),
                    (double)(pos.getY() + 1) - cameraPos.getY(),
                    (double)(pos.getZ() + 1) - cameraPos.getZ(),
                    COLORS,
                    63,
                    1.0,
                    0.0
                );
            }

            consumers.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.flag86) {
                mc.player.setPitch(60.0F);
                this.flag86 = false;
            }

            if (!this.modeSpider.is("Phantom Water")) {
                this.restoreBlocks();
                this.flag85 = false;
            } else {
                int placeKey = this.placeKey.get();
                boolean flagx = placeKey > 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), placeKey) == 1;
                if (flagx && !this.flag85) {
                    this.tickPlaceClimb();
                }

                this.flag85 = flagx;

                for (BlockPos pos : this.copyOnWriteArrayList) {
                    mc.world.setBlockState(pos, Blocks.WATER.getDefaultState(), 3);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.restoreBlocks();
        this.flag85 = false;
        this.flag86 = false;
        this.intValue73 = 0;
        super.onDisable();
    }
}
