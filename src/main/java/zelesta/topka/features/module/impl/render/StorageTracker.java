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
    private final Map<BlockPos, Set<Item>> map = new ConcurrentHashMap<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private BlockPos blockPos;

    public static StorageTracker get() {
        return Modules.get(StorageTracker.class);
    }

    private void priv_pjo() {
        int i = this.maxContainers.getValue().intValue();
        if (this.map.size() > i) {
            Iterator iterator = this.map.keySet().iterator();

            while (this.map.size() > i && iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private Set<Item> priv_fjo(GenericContainerScreen var1) {
        HashSet hashset = new HashSet();
        int i = ((GenericContainerScreenHandler)var1.getScreenHandler()).getRows() * 9;
        DefaultedList defaultedlist = ((GenericContainerScreenHandler)var1.getScreenHandler()).slots;

        for (int j = 0; j < i && j < defaultedlist.size(); j++) {
            ItemStack itemstack = ((Slot)defaultedlist.get(j)).getStack();
            if (!itemstack.isEmpty()) {
                hashset.add(itemstack.getItem());
            }
        }

        return hashset;
    }

    private int priv_wjo() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private Box priv_ljo(BlockPos var1) {
        return new Box(
            (double)var1.getX(),
            (double)var1.getY(),
            (double)var1.getZ(),
            (double)(var1.getX() + 1),
            (double)(var1.getY() + 1),
            (double)(var1.getZ() + 1)
        );
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen instanceof GenericContainerScreen genericcontainerscreen
            && this.blockPos != null
            && !this.stopwatchTimer.finished(2000.0)
            && !this.map.containsKey(this.blockPos)) {
            Set set = this.priv_fjo(genericcontainerscreen);
            if (!set.isEmpty()) {
                this.map.put(this.blockPos, set);
                this.priv_pjo();
                this.blockPos = null;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.isSend() && mc.player != null && mc.world != null && var1.getPacket() instanceof PlayerInteractBlockC2SPacket playerinteractblockc2spacket) {
            BlockState blockstate = mc.world.getBlockState(playerinteractblockc2spacket.getBlockHitResult().getBlockPos());
            if (blockstate.getBlock() instanceof BlockWithEntity) {
                this.blockPos = playerinteractblockc2spacket.getBlockHitResult().getBlockPos().toImmutable();
                this.stopwatchTimer.reset();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.map.clear();
        this.blockPos = null;
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.map.isEmpty() && (this.showRemembered.getValue() || this.findKey.getValue() != -1)) {
            boolean flag = this.findKey.getValue() != -1 && InputUtil.isKeyPressed(mc.getWindow(), this.findKey.getValue());
            Item item = mc.player.getMainHandStack().getItem();
            int i = this.priv_wjo();
            int j = ColorUtil.replAlpha(i, 70);
            int k = ColorUtil.replAlpha(i, 220);
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();

            for (Entry entry : this.map.entrySet()) {
                BlockPos blockpos = (BlockPos)entry.getKey();
                if (((Set)entry.getValue()).contains(item)) {
                    arraylist.add(this.priv_ljo(blockpos));
                } else if (this.showRemembered.getValue()) {
                    arraylist1.add(this.priv_ljo(blockpos));
                }
            }

            BoxPipeline.draw(var1, this.bufferAllocator, arraylist1, j, false, true, false, 0.35F, 1.2F, 40, 180);
            if (flag) {
                BoxPipeline.draw(var1, this.bufferAllocator, arraylist, var1x -> k, true, true, true, 0.35F, 1.6F, 40, 180, true);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.map.clear();
        this.blockPos = null;
    }
}
