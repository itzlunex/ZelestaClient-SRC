package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.TintSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.PositionSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "TNT Timer",
    category = Category.RENDER,
    desc = "TNT fuse countdown"
)
@Environment(EnvType.CLIENT)
public class TNTTimer extends Module {
    private final NumberSetting range = new NumberSetting(this, "Range", 32.0F, 8.0F, 64.0F, 1.0F);
    private final NumberSetting fontSize = new NumberSetting(this, "Font size", 8.0F, 5.0F, 14.0F, 0.5F);
    private final NumberSetting heightOffset = new NumberSetting(this, "Height offset", 0.35F, 0.0F, 2.0F, 0.05F);
    private final BooleanSetting scaleWithDistance = new BooleanSetting(this, "Scale with distance", false);
    private final BooleanSetting background = new BooleanSetting(this, "Background", false);
    private final TintSettings textColor = new TintSettings(this, "Text color", "Custom text color", -1).defaultTo("Custom");
    private final BooleanSetting colorByTime = new BooleanSetting(this, "Color by time", true);
    private final BooleanSetting showDamage = new BooleanSetting(this, "Show damage", false);
    private final BooleanSetting panel = new BooleanSetting(this, "Panel", false);
    private final BooleanSetting icon = new BooleanSetting(this, "Icon", true).setVisible(() -> this.panel.getValue());
    private final PositionSetting panelPosition = new PositionSetting(this, "Panel position", new Vector2f(10.0F, 10.0F))
        .setVisible(() -> this.panel.getValue());

    public static TNTTimer get() {
        return Modules.get(TNTTimer.class);
    }

    private void drawPanel(DisplayEvent displayEvent, List<TntEntity> list) {
        if (list.isEmpty()) {
            this.panelPosition.size.set(0.0F, 0.0F);
        } else {
            float f = 4.0F;
            float f1 = 12.0F;
            float size = 9.0F;
            float f3 = this.icon.getValue() ? 16.0F : 0.0F;
            float width = 0.0F;
            ArrayList<String> list2 = new ArrayList<>();

            for (TntEntity tntEntity : list) {
                int fuse = Math.max(tntEntity.getFuse(), 0);
                list2.add(String.format("%.1fs", (double)fuse / 20.0));
            }

            list2.sort(Comparator.comparingDouble(text -> (double)Float.parseFloat(text.substring(0, text.length() - 1))));

            for (String text : list2) {
                float width2 = FontRegistry.sf_regular.getWidth(text, size);
                if (width2 > width) {
                    width = width2;
                }
            }

            float w = f3 + (f3 > 0.0F ? 3.0F : 0.0F) + width + f * 2.0F;
            float height = (float)list2.size() * f1 + f * 2.0F;
            float x = this.panelPosition.position.x;
            float y = this.panelPosition.position.y;
            this.panelPosition.size.set(w, height);
            Unnamed_Ddm.Inner_fn.rect(x, y, w, height, ColorUtil.getColor(0, 140), 6.0F);
            int j = 0;

            for (String text : list2) {
                float f6 = y + f + (float)j * f1;
                float x2 = x + f;
                if (this.icon.getValue()) {
                    ItemRenderer2D.drawItem(new ItemStack(Items.TNT), x2, f6 - 1.0F, 0.625F, 1.0F);
                    x2 += f3 + 3.0F;
                }

                FontRegistry.sf_regular.draw(text, x2, f6 + 1.0F, size, ColorUtil.getColor(255, 255, 255));
                j++;
            }

            Client.get().render2D().flushAll();
        }
    }

    private double explosionDamage(TntEntity tntEntity) {
        double d0 = 4.0;
        double length = Math.sqrt(mc.player.squaredDistanceTo(tntEntity.getX(), tntEntity.getY(), tntEntity.getZ()));
        if (length > d0) {
            return 0.0;
        } else {
            Vec3d vec = tntEntity.getEntityPos().add(0.0, 0.0625, 0.0);
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d vec2 = eyePos.subtract(vec);
            double length2 = vec2.length();
            if (length2 == 0.0) {
                length2 = 1.0;
            }

            Vec3d vec3 = vec2.multiply(1.0 / length2);
            int i = 0;
            int j = 0;

            for (double d3 = 0.0; d3 < length2; d3 += 0.3) {
                BlockPos pos = BlockPos.ofFloored(vec.add(vec3.multiply(d3)));
                if (!mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty()) {
                    i++;
                    j++;
                }
            }

            if (j == 0) {
                j = 1;
            }

            double d4 = 1.0 - (double)i / (double)j;
            double d5 = (1.0 - length / d0) * d4;
            return d5 <= 0.0 ? 0.0 : (d5 * d5 + d5) / 2.0 * 7.0 * d0 * 2.0 + 1.0;
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null) {
            ArrayList<TntEntity> list = new ArrayList<>();

            for (TntEntity tntEntity : mc.world
                .getEntitiesByClass(TntEntity.class, mc.player.getBoundingBox().expand((double)this.range.getValue().floatValue()), tntEntity2 -> true)) {
                double distance = mc.player.getEntityPos().distanceTo(tntEntity.getEntityPos());
                if (!(distance > (double)this.range.getValue().floatValue())) {
                    list.add(tntEntity);
                }
            }

            if (this.panel.getValue()) {
                this.drawPanel(displayEvent, list);
            }

            for (TntEntity tntEntity : list) {
                int fuse = Math.max(tntEntity.getFuse(), 0);
                double distance = mc.player.getEntityPos().distanceTo(tntEntity.getEntityPos());
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(
                    tntEntity.getEntityPos().add(0.0, (double)tntEntity.getHeight() + this.heightOffset.getValue().doubleValue(), 0.0)
                );
                if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                    float alpha = (float)Math.min(1.0, Math.max(0.15, 1.5 - distance / (double)this.range.getValue().floatValue()));
                    float size = this.fontSize.getValue();
                    if (this.scaleWithDistance.getValue()) {
                        size *= (float)MathHelper.clamp(6.0 / Math.max(1.0, distance), 0.45, 1.0);
                    }

                    String text = String.format("%.1fs", (double)fuse / 20.0);
                    float width = FontRegistry.sf_bold.getWidth(text, size);
                    float x = (float)vec.x - width / 2.0F;
                    float y = (float)vec.y - size;
                    int color = this.colorByTime.getValue() && fuse <= 20
                        ? ColorUtil.getColor(255, 80, 80, (int)(255.0F * alpha))
                        : ColorUtil.replAlpha(this.textColor.get(), alpha);
                    if (this.background.getValue()) {
                        Unnamed_Ddm.Inner_fn.rect(x - 3.0F, y - 1.0F, width + 6.0F, size + 2.0F, ColorUtil.getColor(0, 0, 0, (int)(90.0F * alpha)), 2.5F);
                        Client.get().render2D().flushAll();
                    }

                    FontRegistry.sf_bold.draw(text, x, y, size, color);
                    if (this.showDamage.getValue()) {
                        double d2 = this.explosionDamage(tntEntity);
                        if (d2 > 0.0) {
                            boolean flag = (double)(mc.player.getHealth() + mc.player.getAbsorptionAmount()) < d2;
                            String text2 = flag ? "Lethal!" : String.format("%.0f dmg", d2);
                            float width2 = FontRegistry.sf_bold.getWidth(text2, size);
                            int color2 = flag ? ColorUtil.getColor(255, 60, 60, (int)(255.0F * alpha)) : ColorUtil.getColor(255, 200, 90, (int)(255.0F * alpha));
                            if (this.background.getValue()) {
                                Unnamed_Ddm.Inner_fn.rect(
                                    (float)vec.x - width2 / 2.0F - 3.0F,
                                    y + size + 2.0F,
                                    width2 + 6.0F,
                                    size + 2.0F,
                                    ColorUtil.getColor(0, 0, 0, (int)(90.0F * alpha)),
                                    2.5F
                                );
                                Client.get().render2D().flushAll();
                            }

                            FontRegistry.sf_bold.draw(text2, (float)vec.x - width2 / 2.0F, y + size + 3.0F, size, color2);
                        }
                    }
                }
            }
        }
    }
}
