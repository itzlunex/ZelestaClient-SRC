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
    private final Map<UUID, LogoutSpots.Inner_it> map31 = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator32 = new BufferAllocator(32768);

    public static LogoutSpots get() {
        return Modules.get(LogoutSpots.class);
    }

    private PlayerEntity findPlayer(UUID uuid) {
        if (mc.world != null && mc.player != null) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && player.getUuid().equals(uuid)) {
                    return player;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private boolean isFriend(String name) {
        return Client.get().friendManager().isFriend(name);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            Iterator iterator = this.map31.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                if (this.autoDelete.getValue()
                    && (float)(System.currentTimeMillis() - ((LogoutSpots.Inner_it)entry.getValue()).time) > this.deleteAfter.getValue() * 1000.0F) {
                    iterator.remove();
                } else {
                    for (PlayerEntity player : mc.world.getPlayers()) {
                        if (player.getUuid().equals(entry.getKey())) {
                            iterator.remove();
                            break;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerRemoveS2CPacket playerRemoveS2CPacket) {
            for (UUID uuid : playerRemoveS2CPacket.profileIds()) {
                PlayerEntity player = this.findPlayer(uuid);
                if (player != null) {
                    this.map31.put(uuid, new LogoutSpots.Inner_it(player.getName().getString(), player.getEntityPos()));
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.map31.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (this.box.getValue() && !this.map31.isEmpty() && mc.player != null && mc.world != null && (this.fill.getValue() || this.outline.getValue())) {
            String colorMode = this.colorMode.getValue();

            int currentColor = switch (colorMode) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.customColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();

            for (LogoutSpots.Inner_it inner : this.map31.values()) {
                Box boxx = new Box(
                    inner.pos.x - 0.3,
                    inner.pos.y,
                    inner.pos.z - 0.3,
                    inner.pos.x + 0.3,
                    inner.pos.y + 1.9,
                    inner.pos.z + 0.3
                );
                if (this.isFriend(inner.name)) {
                    list2.add(boxx);
                } else {
                    list.add(boxx);
                }
            }

            BoxPipeline.draw(
                renderEvent,
                this.bufferAllocator32,
                list,
                currentColor,
                this.fill.getValue(),
                this.outline.getValue(),
                this.glow.getValue(),
                this.glowRadius.getValue(),
                this.glowStrength.getValue(),
                60,
                200
            );
            if (!list2.isEmpty()) {
                BoxPipeline.draw(
                    renderEvent,
                    this.bufferAllocator32,
                    list2,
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
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.labels.getValue() && !this.map31.isEmpty() && mc.player != null && mc.world != null) {
            float fontSize = this.fontSize.getValue();

            for (LogoutSpots.Inner_it inner : this.map31.values()) {
                Vec3d vec = MathUtil.worldSpaceToScreenSpace(inner.pos.add(0.0, 2.1, 0.0));
                if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                    String text = "Logout | " + inner.name;
                    float w = FontRegistry.sf_medium.getWidth(text, fontSize) + 8.0F;
                    float x = (float)vec.x - w / 2.0F;
                    float y = (float)vec.y - fontSize;
                    int color = this.isFriend(inner.name) ? ColorUtil.getColor(40, 120, 40, 150) : ColorUtil.getColor(0, 0, 0, 130);
                    Unnamed_Ddm.Inner_fn.rect(x, y, w, fontSize + 5.0F, color, 2.0F);
                    FontRegistry.sf_medium.draw(text, x + 4.0F, y + 2.5F, fontSize, ColorUtil.getColor(255, 255, 255, 255));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map31.clear();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_it {
        public final String name;
        public final Vec3d pos;
        public final long time;

        public Inner_it(String name, Vec3d pos) {
            this.name = name;
            this.pos = pos;
            this.time = System.currentTimeMillis();
        }
    }
}
