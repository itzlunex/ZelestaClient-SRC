package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.ColorFormatUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;
import zelesta.topka.unsorted.Unnamed_Abg;

@ModuleInfo(
    name = "Waypoints",
    desc = "Saved world markers",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Waypoints extends Module {
    public final ModeSetting scope = new ModeSetting(this, "Scope", "Server", "Dimension", "All");
    public final NumberSetting maxDistance = new NumberSetting(this, "Max Distance", 512.0F, 64.0F, 2048.0F, 16.0F);
    public final BooleanSetting connector = new BooleanSetting(this, "Connector Line", true);
    public final ButtonSetting addHere = new ButtonSetting(this, "Add Here", this::priv_hkk);
    private long longValue;

    public boolean shows(Unnamed_Abg.All var1) {
        if (this.scope.is("All")) {
            return true;
        } else if (var1.server().isEmpty() && var1.dim().isEmpty()) {
            return true;
        } else {
            String s = mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
            String s1 = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
            return !var1.server().isEmpty() && !var1.server().equalsIgnoreCase(s1) ? false : var1.dim().isEmpty() || var1.dim().equalsIgnoreCase(s);
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null && !Unnamed_Abg.isEmpty() && !mc.options.hudHidden) {
            Font font = FontRegistry.sf_medium;
            float f = 8.0F;
            float f1 = Math.min(this.maxDistance.getValue(), (float)Math.max(64, (Integer)mc.options.getViewDistance().getValue() * 16 - 16));
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            long i = System.currentTimeMillis() - this.longValue;
            float f2 = MathHelper2.clamp((float)((double)i / 280.0), 0.0F, 1.0F);

            for (Unnamed_Abg.All unnamed_abg$all : Unnamed_Abg.all()) {
                if (this.shows(unnamed_abg$all)) {
                    float f3 = (float)vec3d.distanceTo(unnamed_abg$all.pos());
                    if (!(f3 > f1)) {
                        Vec3d vec3d1 = MathUtil.worldSpaceToScreenSpace(unnamed_abg$all.pos());
                        if (!(vec3d1.z <= 0.0) && !(vec3d1.z >= 1.0)) {
                            int j = unnamed_abg$all.color() == 0 ? ColorUtil.getClientColor1(1) : unnamed_abg$all.color();
                            String s = unnamed_abg$all.name() + " " + ColorFormatUtil.getColor(GlassTheme.getDarkTextColor(1.0F)) + (int)f3 + "m";
                            float f4 = font.getWidth(s, f) + 16.0F;
                            float f5 = 14.0F;
                            float f6 = (float)vec3d1.x - f4 / 2.0F;
                            float f7 = (float)vec3d1.y - f5 - 10.0F;
                            Unnamed_Ddm.Inner_eb.blur(f6, f7, f4, f5, 1.0F * f2, 4.0F, ColorUtil.getRectColor(1.0F));
                            Unnamed_Ddm.Inner_fn.outline(f6, f7, f4, f5, 0.5F, GlassTheme.getOutlineColor(1.0F), 4.0F);
                            Unnamed_Ddm.Inner_fn.rect(f6 + 4.0F, f7 + f5 / 2.0F - 2.0F, 4.0F, 4.0F, j, 1.5F);
                            font.drawCentered(s, f6 + (f4 + 8.0F) / 2.0F, f7 + 1.8F, f, GlassTheme.getTextColor(1.0F));
                            if (this.connector.getValue()) {
                                Unnamed_Ddm.Inner_fn.rect((float)vec3d1.x - 0.5F, f7 + f5, 1.0F, 6.0F, j & -2130706433, 0.5F);
                            }

                            Unnamed_Ddm.Inner_fn.rect((float)vec3d1.x - 1.5F, (float)vec3d1.y - 1.5F, 3.0F, 3.0F, j, 1.5F);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.longValue = System.currentTimeMillis();
    }

    private void priv_hkk() {
        if (mc.player != null && mc.world != null) {
            Vec3d vec3d = mc.player.getEntityPos();
            String s = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
            String s1 = mc.world.getRegistryKey().getValue().toString();
            String s2 = "Point " + (Unnamed_Abg.size() + 1);
            Unnamed_Abg.put(s2, vec3d, ColorUtil.getClientColor1(1), s, s1);
            ChatUtil.addChatMessage(
                "§aWaypoint added: §f" + s2 + " §7(" + (int)vec3d.x + ", " + (int)vec3d.y + ", " + (int)vec3d.z + ")"
            );
        }
    }
}
