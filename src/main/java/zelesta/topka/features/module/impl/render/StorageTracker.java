package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Box;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.other.StopwatchTimer;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Storage Tracker",
    desc = "Tracks chest contents",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class StorageTracker extends Module {
    private final NumberSetting maxContainers = new NumberSetting(this, "Max containers", 128.0F, 16.0F, 512.0F, 8.0F);
    private final BindSetting findKey = new BindSetting(this, "Find key", -1);
    private final BooleanSetting showRemembered = new BooleanSetting(this, "Show remembered", true);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -10040065).setVisible(() -> this.colorMode.is("Custom"));
    private final Map<BlockPos, Set<Item>> map38 = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator40 = new BufferAllocator(16384);
    private final StopwatchTimer stopwatchTimer9 = new StopwatchTimer();
    private BlockPos blockPos11;

    public static StorageTracker get() {
        return Modules.get(StorageTracker.class);
    }

    private void trimContainers() {
        int maxContainers = this.maxContainers.getValue().intValue();
        if (this.map38.size() > maxContainers) {
            Iterator iterator = this.map38.keySet().iterator();

            while (this.map38.size() > maxContainers && iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private Set<Item> containerItems(GenericContainerScreen genericContainerScreen) {
        HashSet set = new HashSet();
        int i = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).getRows() * 9;
        DefaultedList slots = ((GenericContainerScreenHandler)genericContainerScreen.getScreenHandler()).slots;

        for (int j = 0; j < i && j < slots.size(); j++) {
            ItemStack stack = ((Slot)slots.get(j)).getStack();
            if (!stack.isEmpty()) {
                set.add(stack.getItem());
            }
        }

        return set;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private Box blockBox(BlockPos pos) {
        return new Box(
            (double)pos.getX(),
            (double)pos.getY(),
            (double)pos.getZ(),
            (double)(pos.getX() + 1),
            (double)(pos.getY() + 1),
            (double)(pos.getZ() + 1)
        );
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen instanceof GenericContainerScreen genericContainerScreen
            && this.blockPos11 != null
            && !this.stopwatchTimer9.finished(2000.0)
            && !this.map38.containsKey(this.blockPos11)) {
            Set set = this.containerItems(genericContainerScreen);
            if (!set.isEmpty()) {
                this.map38.put(this.blockPos11, set);
                this.trimContainers();
                this.blockPos11 = null;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend() && mc.player != null && mc.world != null && packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
            BlockState blockState = mc.world.getBlockState(playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos());
            if (blockState.getBlock() instanceof BlockWithEntity) {
                this.blockPos11 = playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos().toImmutable();
                this.stopwatchTimer9.reset();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.map38.clear();
        this.blockPos11 = null;
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.map38.isEmpty() && (this.showRemembered.getValue() || this.findKey.getValue() != -1)) {
            boolean flag = this.findKey.getValue() != -1 && InputUtil.isKeyPressed(mc.getWindow(), this.findKey.getValue());
            Item item = mc.player.getMainHandStack().getItem();
            int currentColor = this.currentColor();
            int currentColor2 = ColorUtil.replAlpha(currentColor, 70);
            int k = ColorUtil.replAlpha(currentColor, 220);
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();

            for (Entry entry : this.map38.entrySet()) {
                BlockPos pos = (BlockPos)entry.getKey();
                if (((Set)entry.getValue()).contains(item)) {
                    list.add(this.blockBox(pos));
                } else if (this.showRemembered.getValue()) {
                    list2.add(this.blockBox(pos));
                }
            }

            BoxPipeline.draw(renderEvent, this.bufferAllocator40, list2, currentColor2, false, true, false, 0.35F, 1.2F, 40, 180);
            if (flag) {
                BoxPipeline.draw(renderEvent, this.bufferAllocator40, list, var1x -> k, true, true, true, 0.35F, 1.6F, 40, 180, true);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map38.clear();
        this.blockPos11 = null;
    }
}
