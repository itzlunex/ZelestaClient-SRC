package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.client.util.BufferAllocator;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Logout Spots",
    desc = "Marks logout spots",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class LogoutSpots extends Module {
    public final BooleanSetting labels = new BooleanSetting(this, "Labels", true);
    public final BooleanSetting box = new BooleanSetting(this, "Box", true);
    public final BooleanSetting fill = new BooleanSetting(this, "Fill", true).setVisible(this.box::getValue);
    public final BooleanSetting outline = new BooleanSetting(this, "Outline", true).setVisible(this.box::getValue);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true).setVisible(this.box::getValue);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.45F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.box.getValue() && this.glow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.box.getValue() && this.glow.getValue());
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom").setVisible(this.box::getValue);
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> this.box.getValue() && this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -1).setVisible(() -> this.box.getValue() && this.colorMode.is("Custom"));
    public final BooleanSetting autoDelete = new BooleanSetting(this, "Auto delete", false);
    public final NumberSetting deleteAfter = new NumberSetting(this, "Delete after", 60.0F, 5.0F, 600.0F, 5.0F).setVisible(this.autoDelete::getValue);
    public final NumberSetting fontSize = new NumberSetting(this, "Font size", 8.0F, 5.0F, 14.0F, 0.5F);
    private final Map<UUID, LogoutSpots.Inner_it> map = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);

    public static LogoutSpots get() {
        return Modules.get(LogoutSpots.class);
    }

    private PlayerEntity priv_jiz(UUID var1) {
        if (mc.world != null && mc.player != null) {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player && playerentity.getUuid().equals(var1)) {
                    return playerentity;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private boolean priv_hiz(String var1) {
        return Client.get().friendManager().isFriend(var1);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.world != null && mc.player != null) {
            Iterator iterator = this.map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                if (this.autoDelete.getValue()
                    && (float)(System.currentTimeMillis() - ((LogoutSpots.Inner_it)entry.getValue()).time) > this.deleteAfter.getValue() * 1000.0F) {
                    iterator.remove();
                } else {
                    for (PlayerEntity playerentity : mc.world.getPlayers()) {
                        if (playerentity.getUuid().equals(entry.getKey())) {
                            iterator.remove();
                            break;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof PlayerRemoveS2CPacket playerremoves2cpacket) {
            for (UUID uuid : playerremoves2cpacket.profileIds()) {
                PlayerEntity playerentity = this.priv_jiz(uuid);
                if (playerentity != null) {
                    this.map.put(uuid, new LogoutSpots.Inner_it(playerentity.getName().getString(), playerentity.getEntityPos()));
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.map.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (this.box.getValue() && !this.map.isEmpty() && mc.player != null && mc.world != null && (this.fill.getValue() || this.outline.getValue())) {
            String s = this.colorMode.getValue();

            int i = switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();

            for (LogoutSpots.Inner_it logoutspots$inner_it : this.map.values()) {
                Box boxx = new Box(
                    logoutspots$inner_it.pos.x - 0.3,
                    logoutspots$inner_it.pos.y,
                    logoutspots$inner_it.pos.z - 0.3,
                    logoutspots$inner_it.pos.x + 0.3,
                    logoutspots$inner_it.pos.y + 1.9,
                    logoutspots$inner_it.pos.z + 0.3
                );
                if (this.priv_hiz(logoutspots$inner_it.name)) {
                    arraylist1.add(boxx);
                } else {
                    arraylist.add(boxx);
                }
            }

            BoxPipeline.draw(
                var1,
                this.bufferAllocator,
                arraylist,
                i,
                this.fill.getValue(),
                this.outline.getValue(),
                this.glow.getValue(),
                this.glowRadius.getValue(),
                this.glowStrength.getValue(),
                60,
                200
            );
            if (!arraylist1.isEmpty()) {
                BoxPipeline.draw(
                    var1,
                    this.bufferAllocator,
                    arraylist1,
                    ColorUtil.getColor(85, 255, 85, 255),
                    this.fill.getValue(),
                    this.outline.getValue(),
                    this.glow.getValue(),
                    this.glowRadius.getValue(),
                    this.glowStrength.getValue(),
                    60,
                    200
                );
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.labels.getValue() && !this.map.isEmpty() && mc.player != null && mc.world != null) {
            float f = this.fontSize.getValue();

            for (LogoutSpots.Inner_it logoutspots$inner_it : this.map.values()) {
                Vec3d vec3d = MathUtil.worldSpaceToScreenSpace(logoutspots$inner_it.pos.add(0.0, 2.1, 0.0));
                if (!(vec3d.z <= 0.0) && !(vec3d.z >= 1.0)) {
                    String s = "Logout | " + logoutspots$inner_it.name;
                    float f1 = FontRegistry.sf_medium.getWidth(s, f) + 8.0F;
                    float f2 = (float)vec3d.x - f1 / 2.0F;
                    float f3 = (float)vec3d.y - f;
                    int i = this.priv_hiz(logoutspots$inner_it.name) ? ColorUtil.getColor(40, 120, 40, 150) : ColorUtil.getColor(0, 0, 0, 130);
                    Unnamed_Ddm.Inner_fn.rect(f2, f3, f1, f + 5.0F, i, 2.0F);
                    FontRegistry.sf_medium.draw(s, f2 + 4.0F, f3 + 2.5F, f, ColorUtil.getColor(255, 255, 255, 255));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map.clear();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_it {
        public final String name;
        public final Vec3d pos;
        public final long time;

        public Inner_it(String var1, Vec3d var2) {
            this.name = var1;
            this.pos = var2;
            this.time = System.currentTimeMillis();
        }
    }
}
