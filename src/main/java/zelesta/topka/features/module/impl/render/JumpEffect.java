package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Jump Effect",
    desc = "Jump block wave",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class JumpEffect extends Module {
    private final BooleanSetting fill = new BooleanSetting(this, "Fill", true);
    private final BooleanSetting outline = new BooleanSetting(this, "Outline", true);
    private final ModeSetting shape = new ModeSetting(this, "Shape", "Block", "Top face");
    private final NumberSetting fillOpacity = new NumberSetting(this, "Fill opacity", 0.15F, 0.01F, 1.0F, 0.01F).setVisible(this.fill::getValue);
    private final NumberSetting duration = new NumberSetting(this, "Duration", 1.5F, 0.5F, 3.0F, 0.1F);
    private final NumberSetting maxRadius = new NumberSetting(this, "Max radius", 12.0F, 5.0F, 20.0F, 1.0F);
    private final NumberSetting waveWidth = new NumberSetting(this, "Wave width", 2.5F, 1.0F, 5.0F, 0.5F);
    private final ModeSetting color = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    private final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.color.is("Custom"));
    private final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.color.is("Rainbow"));
    private static final int INT_VALUE_132 = 400;
    private static final float FLOAT_VALUE_91 = 0.001F;
    private final List<JumpEffect.Inner_nh> list27 = new ArrayList<>();
    private final BufferAllocator bufferAllocator27 = new BufferAllocator(65536);
    private boolean isOnGround4 = true;

    public static JumpEffect get() {
        return Modules.get(JumpEffect.class);
    }

    private int currentColor() {
        String color = this.color.getValue();

        return switch (color) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list27.clear();
        this.isOnGround4 = true;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (!this.list27.isEmpty() && mc.world != null) {
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator27);
            Iterator iterator = this.list27.iterator();

            while (iterator.hasNext()) {
                if (((JumpEffect.Inner_nh)iterator.next()).isExpired()) {
                    iterator.remove();
                }
            }

            if (this.fill.getValue()) {
                VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_FILL_LAYER);

                for (JumpEffect.Inner_nh inner : this.list27) {
                    inner.renderFill(positionMatrix, cameraPos, buffer);
                }
            }

            if (this.outline.getValue()) {
                VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_LINE_LAYER);

                for (JumpEffect.Inner_nh inner : this.list27) {
                    inner.renderOutline(positionMatrix, cameraPos, buffer);
                }
            }

            consumers.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            boolean isOnGround = mc.player.isOnGround();
            if (this.isOnGround4 && !isOnGround && mc.player.getVelocity().y > 0.0) {
                Vec3d entityPos = mc.player.getEntityPos();
                BlockPos pos = BlockPos.ofFloored(entityPos.x, entityPos.y - 0.1, entityPos.z);
                this.list27.add(new JumpEffect.Inner_nh(pos, System.currentTimeMillis()));
            }

            this.isOnGround4 = isOnGround;
        } else {
            this.isOnGround4 = true;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list27.clear();
        this.isOnGround4 = true;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    private interface Callback_ow {
        void accept(Box box, float var2);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ob(BlockPos pos, Box box, float distance) {
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_nh {
        private final long lastTime;
        private final List<JumpEffect.Data_ob> list = new ArrayList<>();

        private Inner_nh(BlockPos pos, long lastTime) {
            this.lastTime = lastTime;
            int maxRadius = JumpEffect.this.maxRadius.getValue().intValue();

            for (int j = -maxRadius; j <= maxRadius; j++) {
                for (int k = -maxRadius; k <= maxRadius; k++) {
                    float f = (float)(j * j + k * k);
                    if (!(f > (float)maxRadius * (float)maxRadius)) {
                        BlockPos ground = this.findGround(pos.add(j, 0, k));
                        if (ground != null) {
                            BlockState blockState = IMinecraft.mc.world.getBlockState(ground);
                            VoxelShape outlineShape = blockState.getOutlineShape(IMinecraft.mc.world, ground);
                            if (!outlineShape.isEmpty()) {
                                this.list.add(new JumpEffect.Data_ob(ground, outlineShape.getBoundingBox(), (float)Math.sqrt((double)f)));
                            }
                        }
                    }
                }
            }
        }

        private BlockPos findGround(BlockPos pos) {
            for (int i = 2; i >= -4; i--) {
                BlockPos pos2 = pos.up(i);
                BlockState blockState = IMinecraft.mc.world.getBlockState(pos2);
                BlockState blockState2 = IMinecraft.mc.world.getBlockState(pos2.up());
                boolean flag = !blockState.getCollisionShape(IMinecraft.mc.world, pos2).isEmpty();
                boolean flag1 = !blockState2.getCollisionShape(IMinecraft.mc.world, pos2.up()).isEmpty();
                if (flag && !flag1) {
                    return pos2;
                }
            }

            return null;
        }

        private void renderFill(Matrix4f matrix, Vec3d cameraPos, VertexConsumer consumer) {
            int currentColor = JumpEffect.this.currentColor();
            boolean flag = JumpEffect.this.shape.is("Top face");
            this.forEachBox(
                cameraPos,
                flag,
                (box, var6) -> {
                    int alpha = (int)(JumpEffect.this.fillOpacity.getValue() * var6 * 255.0F);
                    if (flag) {
                        int k = ColorUtil.replAlpha(currentColor, alpha);
                        float maxY = (float)box.maxY;
                        consumer.vertex(matrix, (float)box.minX, maxY, (float)box.minZ).color(k);
                        consumer.vertex(matrix, (float)box.minX, maxY, (float)box.maxZ).color(k);
                        consumer.vertex(matrix, (float)box.maxX, maxY, (float)box.maxZ).color(k);
                        consumer.vertex(matrix, (float)box.maxX, maxY, (float)box.minZ).color(k);
                    } else {
                        EntityEsp.drawBoxFill(
                            consumer,
                            matrix,
                            box.minX,
                            box.minY,
                            box.minZ,
                            box.maxX,
                            box.maxY,
                            box.maxZ,
                            new int[]{currentColor, currentColor, currentColor, currentColor},
                            alpha
                        );
                    }
                }
            );
        }

        private void forEachBox(Vec3d cameraPos, boolean var2, JumpEffect.Callback_ow callback) {
            float f = Math.min(1.0F, (float)(System.currentTimeMillis() - this.lastTime) / (JumpEffect.this.duration.getValue() * 1000.0F));
            float f1 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
            float f2 = f1 * JumpEffect.this.maxRadius.getValue();
            float waveWidth = JumpEffect.this.waveWidth.getValue();
            float f4 = Math.max(0.8F, waveWidth * 0.45F);
            float f5 = (float)Math.pow((double)(1.0F - f), 0.6);
            int i = 0;

            for (JumpEffect.Data_ob data : this.list) {
                if (i >= 400) {
                    break;
                }

                float f6 = data.distance - f2;
                if (!(f6 < -waveWidth) && !(f6 > f4)) {
                    i++;
                    float clamped = Math.clamp(f6 >= 0.0F ? 1.0F - f6 / f4 : 1.0F + f6 / waveWidth, 0.0F, 1.0F);
                    clamped = clamped * clamped * (3.0F - 2.0F * clamped);
                    float f8 = clamped * f5;
                    if (!(f8 <= 0.02F)) {
                        Box box = data.box
                            .offset(
                                (double)data.pos.getX() - cameraPos.x,
                                (double)data.pos.getY() - cameraPos.y,
                                (double)data.pos.getZ() - cameraPos.z
                            )
                            .expand(0.001F);
                        callback.accept(var2 ? box.withMinY(box.maxY) : box, f8);
                    }
                }
            }
        }

        private void renderOutline(Matrix4f matrix, Vec3d cameraPos, VertexConsumer consumer) {
            int currentColor = JumpEffect.this.currentColor();
            this.forEachBox(
                cameraPos,
                JumpEffect.this.shape.is("Top face"),
                (box, var4x) -> EntityEsp.drawBoxOutline(
                        consumer,
                        matrix,
                        box.minX,
                        box.minY,
                        box.minZ,
                        box.maxX,
                        box.maxY,
                        box.maxZ,
                        new int[]{currentColor, currentColor, currentColor, currentColor},
                        (int)(var4x * 255.0F),
                        1000000.0,
                        0.0
                    )
            );
        }

        private boolean isExpired() {
            return System.currentTimeMillis() - this.lastTime > (long)((double)JumpEffect.this.duration.getValue().floatValue() * 1000.0);
        }
    }
}
