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
    private static final int INT_VALUE = 45;
    private static final int INT_VALUE_2 = -16728065;
    private static final int[] INT_VALUES = new int[]{-16728065, -16728065, -16728065, -16728065};
    private static final int INT_VALUE_3 = 63;
    private final CopyOnWriteArrayList<BlockPos> copyOnWriteArrayList = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private boolean flag = false;
    private final TimerUtil timerUtil = new TimerUtil();
    private final TimerUtil timerUtil2 = new TimerUtil();
    private final TimerUtil timerUtil3 = new TimerUtil();
    private int intValue;
    private boolean flag2;

    private void priv_dfu() {
        BlockPos blockpos = BlockPos.ofFloored(mc.player.getEntityPos());
        boolean flagx = mc.world.getBlockState(blockpos.offset(Direction.EAST)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(blockpos.offset(Direction.WEST)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(blockpos.offset(Direction.SOUTH)).isOf(Blocks.SLIME_BLOCK)
            || mc.world.getBlockState(blockpos.offset(Direction.NORTH)).isOf(Blocks.SLIME_BLOCK);
        if (flagx
            && !(mc.player.getVelocity().y <= -1.0)
            && mc.crosshairTarget instanceof BlockHitResult blockhitresult
            && blockhitresult.getType() == Type.BLOCK
            && !mc.world.getBlockState(blockhitresult.getBlockPos()).isAir()) {
            int j = InventoryUtil.getItemInHotBar(Items.SLIME_BLOCK);
            if (j != -1) {
                BlockHitResult blockhitresult1 = new BlockHitResult(blockhitresult.getPos(), blockhitresult.getSide(), blockhitresult.getBlockPos(), true);
                int i = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(j);
                mc.interactionManager.syncSelectedSlot();
                this.flag2 = true;
                if (this.intValue >= 1) {
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult1);
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.62, mc.player.getVelocity().z);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    this.intValue = 0;
                } else {
                    this.intValue++;
                }

                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
            }
        }
    }

    private void priv_kfu(MotionEvent var1) {
        if (!mc.player.isOnGround()) {
            int i = this.priv_zfu();
            if (i != -1) {
                RotationComponent.update(new Rotation(mc.gameRenderer.getCamera().getYaw(), 62.0F), 255.0F, 255.0F, 0, 50);
                if (mc.crosshairTarget instanceof BlockHitResult blockhitresult
                    && blockhitresult.getType() == Type.BLOCK
                    && !mc.world.getBlockState(blockhitresult.getBlockPos()).isReplaceable()) {
                    long k = this.delayMs.getValue().longValue();
                    if (this.timerUtil2.hasTimeElapsed(k)) {
                        int j = mc.player.getInventory().getSelectedSlot();
                        mc.player.getInventory().setSelectedSlot(i);
                        mc.interactionManager.syncSelectedSlot();
                        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.player.getInventory().setSelectedSlot(j);
                        mc.interactionManager.syncSelectedSlot();
                        this.timerUtil2.reset();
                    }

                    if (this.timerUtil.finished(Math.max(80L, k + 20L))) {
                        var1.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil.reset();
                    }
                }
            }
        }
    }

    private void priv_rfu() {
        if (mc.world != null) {
            for (BlockPos blockpos : this.copyOnWriteArrayList) {
                if (mc.world.getBlockState(blockpos).isOf(Blocks.WATER)) {
                    mc.world.setBlockState(blockpos, Blocks.AIR.getDefaultState());
                }
            }
        }

        this.copyOnWriteArrayList.clear();
    }

    public boolean hozColl() {
        return mc.player.horizontalCollision;
    }

    private int priv_zfu() {
        if (mc.player == null) {
            return -1;
        } else {
            int i = -1;

            for (int j = 0; j < 9; j++) {
                ItemStack itemstack = mc.player.getInventory().getStack(j);
                if (itemstack.isOf(Items.COPPER_TRAPDOOR) || itemstack.isOf(Items.LIGHTNING_ROD)) {
                    return j;
                }

                if (i == -1 && itemstack.getItem() instanceof BlockItem) {
                    i = j;
                }
            }

            return i;
        }
    }

    @Subscribe
    public void onMotion(MotionEvent var1) {
        if (mc.player != null && mc.world != null && this.hozColl()) {
            String s = this.modeSpider.getValue();
            switch (s) {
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
                    long j = this.delayMs.getValue().longValue();
                    if (this.timerUtil.finished(j)) {
                        var1.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil.reset();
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
                    long i = (long)MathHelper.clamp(320.0 / Math.max(0.5, (double)this.speed.getValue().floatValue()), 60.0, 480.0);
                    if (this.timerUtil.finished(i)) {
                        var1.ground(true);
                        mc.player.setOnGround(true);
                        mc.player.verticalCollision = true;
                        mc.player.horizontalCollision = true;
                        mc.player.jump();
                        mc.player.fallDistance = 0.0;
                        this.timerUtil.reset();
                    }
                    break;
                case "Blocks":
                    this.priv_kfu(var1);
                    break;
                case "Slime":
                    this.priv_dfu();
                    break;
                case "Water Bucket":
                    if (mc.player.getMainHandStack().isOf(Items.WATER_BUCKET) && this.timerUtil3.finished(310L)) {
                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.player.setVelocity(mc.player.getVelocity().x, 0.35, mc.player.getVelocity().z);
                        mc.player.fallDistance = 0.0;
                        this.timerUtil3.reset();
                    }
            }
        }
    }

    private void priv_qfu() {
        if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
            float f = this.radius.getValue();
            if (!(mc.player.squaredDistanceTo(blockhitresult.getBlockPos().toCenterPos()) > (double)(f * f))) {
                BlockPos blockpos = blockhitresult.getBlockPos().offset(blockhitresult.getSide());
                if (mc.world.getBlockState(blockpos).isAir()
                    && !this.copyOnWriteArrayList.contains(blockpos)
                    && mc.player.getMainHandStack().isOf(Items.WATER_BUCKET)) {
                    mc.world.setBlockState(blockpos, Blocks.WATER.getDefaultState(), 3);
                    this.copyOnWriteArrayList.add(blockpos);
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
    public void onWorldLoad(WorldLoadEvent var1) {
        this.copyOnWriteArrayList.clear();
        this.flag = false;
        this.flag2 = false;
        this.intValue = 0;
        this.bufferAllocator.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.copyOnWriteArrayList.isEmpty() && this.modeSpider.is("Phantom Water")) {
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();

            for (BlockPos blockpos : this.copyOnWriteArrayList) {
                EntityEsp.drawBoxOutline(
                    immediate.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    matrix4f,
                    (double)blockpos.getX() - vec3d.getX(),
                    (double)blockpos.getY() - vec3d.getY(),
                    (double)blockpos.getZ() - vec3d.getZ(),
                    (double)(blockpos.getX() + 1) - vec3d.getX(),
                    (double)(blockpos.getY() + 1) - vec3d.getY(),
                    (double)(blockpos.getZ() + 1) - vec3d.getZ(),
                    INT_VALUES,
                    63,
                    1.0,
                    0.0
                );
            }

            immediate.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.flag2) {
                mc.player.setPitch(60.0F);
                this.flag2 = false;
            }

            if (!this.modeSpider.is("Phantom Water")) {
                this.priv_rfu();
                this.flag = false;
            } else {
                int i = this.placeKey.get();
                boolean flagx = i > 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), i) == 1;
                if (flagx && !this.flag) {
                    this.priv_qfu();
                }

                this.flag = flagx;

                for (BlockPos blockpos : this.copyOnWriteArrayList) {
                    mc.world.setBlockState(blockpos, Blocks.WATER.getDefaultState(), 3);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_rfu();
        this.flag = false;
        this.flag2 = false;
        this.intValue = 0;
        super.onDisable();
    }
}
