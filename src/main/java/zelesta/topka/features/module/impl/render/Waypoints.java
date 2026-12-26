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
    public final ButtonSetting addHere = new ButtonSetting(this, "Add Here", this::addWaypointHere);
    private long lastTime60;

    public boolean shows(Unnamed_Abg.All all) {
        if (this.scope.is("All")) {
            return true;
        } else if (all.server().isEmpty() && all.dim().isEmpty()) {
            return true;
        } else {
            String registryKey = mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
            String address = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
            return !all.server().isEmpty() && !all.server().equalsIgnoreCase(address) ? false : all.dim().isEmpty() || all.dim().equalsIgnoreCase(registryKey);
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null && !Unnamed_Abg.isEmpty() && !mc.options.hudHidden) {
            Font font = FontRegistry.sf_medium;
            float size = 8.0F;
            float f1 = Math.min(this.maxDistance.getValue(), (float)Math.max(64, (Integer)mc.options.getViewDistance().getValue() * 16 - 16));
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            long elapsed = System.currentTimeMillis() - this.lastTime60;
            float clamped = MathHelper2.clamp((float)((double)elapsed / 280.0), 0.0F, 1.0F);

            for (Unnamed_Abg.All all : Unnamed_Abg.all()) {
                if (this.shows(all)) {
                    float distance = (float)cameraPos.distanceTo(all.pos());
                    if (!(distance > f1)) {
                        Vec3d vec = MathUtil.worldSpaceToScreenSpace(all.pos());
                        if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                            int color = all.color() == 0 ? ColorUtil.getClientColor1(1) : all.color();
                            String text = all.name() + " " + ColorFormatUtil.getColor(GlassTheme.getDarkTextColor(1.0F)) + (int)distance + "m";
                            float w = font.getWidth(text, size) + 16.0F;
                            float height = 14.0F;
                            float x = (float)vec.x - w / 2.0F;
                            float y = (float)vec.y - height - 10.0F;
                            Unnamed_Ddm.Inner_eb.blur(x, y, w, height, 1.0F * clamped, 4.0F, ColorUtil.getRectColor(1.0F));
                            Unnamed_Ddm.Inner_fn.outline(x, y, w, height, 0.5F, GlassTheme.getOutlineColor(1.0F), 4.0F);
                            Unnamed_Ddm.Inner_fn.rect(x + 4.0F, y + height / 2.0F - 2.0F, 4.0F, 4.0F, color, 1.5F);
                            font.drawCentered(text, x + (w + 8.0F) / 2.0F, y + 1.8F, size, GlassTheme.getTextColor(1.0F));
                            if (this.connector.getValue()) {
                                Unnamed_Ddm.Inner_fn.rect((float)vec.x - 0.5F, y + height, 1.0F, 6.0F, color & -2130706433, 0.5F);
                            }

                            Unnamed_Ddm.Inner_fn.rect((float)vec.x - 1.5F, (float)vec.y - 1.5F, 3.0F, 3.0F, color, 1.5F);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastTime60 = System.currentTimeMillis();
    }

    private void addWaypointHere() {
        if (mc.player != null && mc.world != null) {
            Vec3d entityPos = mc.player.getEntityPos();
            String address = mc.getCurrentServerEntry() == null ? "" : mc.getCurrentServerEntry().address;
            String registryKey = mc.world.getRegistryKey().getValue().toString();
            String name = "Point " + (Unnamed_Abg.size() + 1);
            Unnamed_Abg.put(name, entityPos, ColorUtil.getClientColor1(1), address, registryKey);
            ChatUtil.addChatMessage(
                "§aWaypoint added: §f" + name + " §7(" + (int)entityPos.x + ", " + (int)entityPos.y + ", " + (int)entityPos.z + ")"
            );
        }
    }
}
