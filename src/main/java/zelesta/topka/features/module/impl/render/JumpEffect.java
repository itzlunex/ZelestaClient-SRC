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
    private static final int INT_VALUE = 400;
    private static final float FLOAT_VALUE = 0.001F;
    private final List<JumpEffect.Inner_nh> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private boolean flag = true;

    public static JumpEffect get() {
        return Modules.get(JumpEffect.class);
    }

    private int priv_rit() {
        String s = this.color.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.flag = true;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (!this.list.isEmpty() && mc.world != null) {
            MatrixStack matrixstack = var1.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                if (((JumpEffect.Inner_nh)iterator.next()).priv_pis()) {
                    iterator.remove();
                }
            }

            if (this.fill.getValue()) {
                VertexConsumer vertexconsumer = immediate.getBuffer(EntityEsp.BOX_FILL_LAYER);

                for (JumpEffect.Inner_nh jumpeffect$inner_nh : this.list) {
                    jumpeffect$inner_nh.priv_ois(matrix4f, vec3d, vertexconsumer);
                }
            }

            if (this.outline.getValue()) {
                VertexConsumer vertexconsumer1 = immediate.getBuffer(EntityEsp.BOX_LINE_LAYER);

                for (JumpEffect.Inner_nh jumpeffect$inner_nh1 : this.list) {
                    jumpeffect$inner_nh1.priv_gis(matrix4f, vec3d, vertexconsumer1);
                }
            }

            immediate.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = mc.player.isOnGround();
            if (this.flag && !flagx && mc.player.getVelocity().y > 0.0) {
                Vec3d vec3d = mc.player.getEntityPos();
                BlockPos blockpos = BlockPos.ofFloored(vec3d.x, vec3d.y - 0.1, vec3d.z);
                this.list.add(new JumpEffect.Inner_nh(blockpos, System.currentTimeMillis()));
            }

            this.flag = flagx;
        } else {
            this.flag = true;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
        this.flag = true;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    private interface Callback_ow {
        void accept(Box var1, float var2);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ob(BlockPos pos, Box box, float distance) {
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_nh {
        private final long longValue;
        private final List<JumpEffect.Data_ob> list = new ArrayList<>();

        private Inner_nh(BlockPos var2, long var3) {
            this.longValue = var3;
            int i = JumpEffect.this.maxRadius.getValue().intValue();

            for (int j = -i; j <= i; j++) {
                for (int k = -i; k <= i; k++) {
                    float f = (float)(j * j + k * k);
                    if (!(f > (float)i * (float)i)) {
                        BlockPos blockpos = this.priv_wis(var2.add(j, 0, k));
                        if (blockpos != null) {
                            BlockState blockstate = IMinecraft.mc.world.getBlockState(blockpos);
                            VoxelShape voxelshape = blockstate.getOutlineShape(IMinecraft.mc.world, blockpos);
                            if (!voxelshape.isEmpty()) {
                                this.list.add(new JumpEffect.Data_ob(blockpos, voxelshape.getBoundingBox(), (float)Math.sqrt((double)f)));
                            }
                        }
                    }
                }
            }
        }

        private BlockPos priv_wis(BlockPos var1) {
            for (int i = 2; i >= -4; i--) {
                BlockPos blockpos = var1.up(i);
                BlockState blockstate = IMinecraft.mc.world.getBlockState(blockpos);
                BlockState blockstate1 = IMinecraft.mc.world.getBlockState(blockpos.up());
                boolean flag = !blockstate.getCollisionShape(IMinecraft.mc.world, blockpos).isEmpty();
                boolean flag1 = !blockstate1.getCollisionShape(IMinecraft.mc.world, blockpos.up()).isEmpty();
                if (flag && !flag1) {
                    return blockpos;
                }
            }

            return null;
        }

        private void priv_ois(Matrix4f var1, Vec3d var2, VertexConsumer var3) {
            int i = JumpEffect.this.priv_rit();
            boolean flag = JumpEffect.this.shape.is("Top face");
            this.priv_fis(
                var2,
                flag,
                (var5x, var6) -> {
                    int j = (int)(JumpEffect.this.fillOpacity.getValue() * var6 * 255.0F);
                    if (flag) {
                        int k = ColorUtil.replAlpha(i, j);
                        float f = (float)var5x.maxY;
                        var3.vertex(var1, (float)var5x.minX, f, (float)var5x.minZ).color(k);
                        var3.vertex(var1, (float)var5x.minX, f, (float)var5x.maxZ).color(k);
                        var3.vertex(var1, (float)var5x.maxX, f, (float)var5x.maxZ).color(k);
                        var3.vertex(var1, (float)var5x.maxX, f, (float)var5x.minZ).color(k);
                    } else {
                        EntityEsp.drawBoxFill(
                            var3,
                            var1,
                            var5x.minX,
                            var5x.minY,
                            var5x.minZ,
                            var5x.maxX,
                            var5x.maxY,
                            var5x.maxZ,
                            new int[]{i, i, i, i},
                            j
                        );
                    }
                }
            );
        }

        private void priv_fis(Vec3d var1, boolean var2, JumpEffect.Callback_ow var3) {
            float f = Math.min(1.0F, (float)(System.currentTimeMillis() - this.longValue) / (JumpEffect.this.duration.getValue() * 1000.0F));
            float f1 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
            float f2 = f1 * JumpEffect.this.maxRadius.getValue();
            float f3 = JumpEffect.this.waveWidth.getValue();
            float f4 = Math.max(0.8F, f3 * 0.45F);
            float f5 = (float)Math.pow((double)(1.0F - f), 0.6);
            int i = 0;

            for (JumpEffect.Data_ob jumpeffect$data_ob : this.list) {
                if (i >= 400) {
                    break;
                }

                float f6 = jumpeffect$data_ob.distance - f2;
                if (!(f6 < -f3) && !(f6 > f4)) {
                    i++;
                    float f7 = Math.clamp(f6 >= 0.0F ? 1.0F - f6 / f4 : 1.0F + f6 / f3, 0.0F, 1.0F);
                    f7 = f7 * f7 * (3.0F - 2.0F * f7);
                    float f8 = f7 * f5;
                    if (!(f8 <= 0.02F)) {
                        Box box = jumpeffect$data_ob.box
                            .offset(
                                (double)jumpeffect$data_ob.pos.getX() - var1.x,
                                (double)jumpeffect$data_ob.pos.getY() - var1.y,
                                (double)jumpeffect$data_ob.pos.getZ() - var1.z
                            )
                            .expand(0.001F);
                        var3.accept(var2 ? box.withMinY(box.maxY) : box, f8);
                    }
                }
            }
        }

        private void priv_gis(Matrix4f var1, Vec3d var2, VertexConsumer var3) {
            int i = JumpEffect.this.priv_rit();
            this.priv_fis(
                var2,
                JumpEffect.this.shape.is("Top face"),
                (var3xx, var4x) -> EntityEsp.drawBoxOutline(
                        var3,
                        var1,
                        var3xx.minX,
                        var3xx.minY,
                        var3xx.minZ,
                        var3xx.maxX,
                        var3xx.maxY,
                        var3xx.maxZ,
                        new int[]{i, i, i, i},
                        (int)(var4x * 255.0F),
                        1000000.0,
                        0.0
                    )
            );
        }

        private boolean priv_pis() {
            return System.currentTimeMillis() - this.longValue > (long)((double)JumpEffect.this.duration.getValue().floatValue() * 1000.0);
        }
    }
}
