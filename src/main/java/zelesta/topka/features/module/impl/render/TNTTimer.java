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

    private void priv_tkc(DisplayEvent var1, List<TntEntity> var2) {
        if (var2.isEmpty()) {
            this.panelPosition.size.set(0.0F, 0.0F);
        } else {
            float f = 4.0F;
            float f1 = 12.0F;
            float f2 = 9.0F;
            float f3 = this.icon.getValue() ? 16.0F : 0.0F;
            float f4 = 0.0F;
            ArrayList<String> arraylist = new ArrayList<>();

            for (TntEntity tntentity : var2) {
                int i = Math.max(tntentity.getFuse(), 0);
                arraylist.add(String.format("%.1fs", (double)i / 20.0));
            }

            arraylist.sort(Comparator.comparingDouble(var0 -> (double)Float.parseFloat(var0.substring(0, var0.length() - 1))));

            for (String s1 : arraylist) {
                float f10 = FontRegistry.sf_regular.getWidth(s1, f2);
                if (f10 > f4) {
                    f4 = f10;
                }
            }

            float f8 = f3 + (f3 > 0.0F ? 3.0F : 0.0F) + f4 + f * 2.0F;
            float f9 = (float)arraylist.size() * f1 + f * 2.0F;
            float f11 = this.panelPosition.position.x;
            float f5 = this.panelPosition.position.y;
            this.panelPosition.size.set(f8, f9);
            Unnamed_Ddm.Inner_fn.rect(f11, f5, f8, f9, ColorUtil.getColor(0, 140), 6.0F);
            int j = 0;

            for (String s : arraylist) {
                float f6 = f5 + f + (float)j * f1;
                float f7 = f11 + f;
                if (this.icon.getValue()) {
                    ItemRenderer2D.drawItem(new ItemStack(Items.TNT), f7, f6 - 1.0F, 0.625F, 1.0F);
                    f7 += f3 + 3.0F;
                }

                FontRegistry.sf_regular.draw(s, f7, f6 + 1.0F, f2, ColorUtil.getColor(255, 255, 255));
                j++;
            }

            Client.get().render2D().flushAll();
        }
    }

    private double priv_bkc(TntEntity var1) {
        double d0 = 4.0;
        double d1 = Math.sqrt(mc.player.squaredDistanceTo(var1.getX(), var1.getY(), var1.getZ()));
        if (d1 > d0) {
            return 0.0;
        } else {
            Vec3d vec3d = var1.getEntityPos().add(0.0, 0.0625, 0.0);
            Vec3d vec3d1 = mc.player.getEyePos();
            Vec3d vec3d2 = vec3d1.subtract(vec3d);
            double d2 = vec3d2.length();
            if (d2 == 0.0) {
                d2 = 1.0;
            }

            Vec3d vec3d3 = vec3d2.multiply(1.0 / d2);
            int i = 0;
            int j = 0;

            for (double d3 = 0.0; d3 < d2; d3 += 0.3) {
                BlockPos blockpos = BlockPos.ofFloored(vec3d.add(vec3d3.multiply(d3)));
                if (!mc.world.getBlockState(blockpos).getCollisionShape(mc.world, blockpos).isEmpty()) {
                    i++;
                    j++;
                }
            }

            if (j == 0) {
                j = 1;
            }

            double d4 = 1.0 - (double)i / (double)j;
            double d5 = (1.0 - d1 / d0) * d4;
            return d5 <= 0.0 ? 0.0 : (d5 * d5 + d5) / 2.0 * 7.0 * d0 * 2.0 + 1.0;
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null) {
            ArrayList<TntEntity> arraylist = new ArrayList<>();

            for (TntEntity tntentity : mc.world
                .getEntitiesByClass(TntEntity.class, mc.player.getBoundingBox().expand((double)this.range.getValue().floatValue()), var0 -> true)) {
                double d0 = mc.player.getEntityPos().distanceTo(tntentity.getEntityPos());
                if (!(d0 > (double)this.range.getValue().floatValue())) {
                    arraylist.add(tntentity);
                }
            }

            if (this.panel.getValue()) {
                this.priv_tkc(var1, arraylist);
            }

            for (TntEntity tntentity1 : arraylist) {
                int k = Math.max(tntentity1.getFuse(), 0);
                double d1 = mc.player.getEntityPos().distanceTo(tntentity1.getEntityPos());
                Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(
                    tntentity1.getEntityPos().add(0.0, (double)tntentity1.getHeight() + this.heightOffset.getValue().doubleValue(), 0.0)
                );
                if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                    float f = (float)Math.min(1.0, Math.max(0.15, 1.5 - d1 / (double)this.range.getValue().floatValue()));
                    float f1 = this.fontSize.getValue();
                    if (this.scaleWithDistance.getValue()) {
                        f1 *= (float)MathHelper.clamp(6.0 / Math.max(1.0, d1), 0.45, 1.0);
                    }

                    String s = String.format("%.1fs", (double)k / 20.0);
                    float f2 = FontRegistry.sf_bold.getWidth(s, f1);
                    float f3 = (float)vec3d.x - f2 / 2.0F;
                    float f4 = (float)vec3d.y - f1;
                    int i = this.colorByTime.getValue() && k <= 20
                        ? ColorUtil.getColor(255, 80, 80, (int)(255.0F * f))
                        : ColorUtil.replAlpha(this.textColor.get(), f);
                    if (this.background.getValue()) {
                        Unnamed_Ddm.Inner_fn.rect(f3 - 3.0F, f4 - 1.0F, f2 + 6.0F, f1 + 2.0F, ColorUtil.getColor(0, 0, 0, (int)(90.0F * f)), 2.5F);
                        Client.get().render2D().flushAll();
                    }

                    FontRegistry.sf_bold.draw(s, f3, f4, f1, i);
                    if (this.showDamage.getValue()) {
                        double d2 = this.priv_bkc(tntentity1);
                        if (d2 > 0.0) {
                            boolean flag = (double)(mc.player.getHealth() + mc.player.getAbsorptionAmount()) < d2;
                            String s1 = flag ? "Lethal!" : String.format("%.0f dmg", d2);
                            float f5 = FontRegistry.sf_bold.getWidth(s1, f1);
                            int j = flag ? ColorUtil.getColor(255, 60, 60, (int)(255.0F * f)) : ColorUtil.getColor(255, 200, 90, (int)(255.0F * f));
                            if (this.background.getValue()) {
                                Unnamed_Ddm.Inner_fn.rect(
                                    (float)vec3d.x - f5 / 2.0F - 3.0F,
                                    f4 + f1 + 2.0F,
                                    f5 + 6.0F,
                                    f1 + 2.0F,
                                    ColorUtil.getColor(0, 0, 0, (int)(90.0F * f)),
                                    2.5F
                                );
                                Client.get().render2D().flushAll();
                            }

                            FontRegistry.sf_bold.draw(s1, (float)vec3d.x - f5 / 2.0F, f4 + f1 + 3.0F, f1, j);
                        }
                    }
                }
            }
        }
    }
}
