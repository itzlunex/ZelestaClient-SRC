package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.features.module.impl.utils.cave.AccentNames;
import zelesta.topka.features.module.impl.utils.cave.CaveLights;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.BlockChangeEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Cave Analyzer",
    desc = "Seed cave & tunnel ESP",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public final class CaveAnalyzer extends Module {
    public final BooleanSetting light = new BooleanSetting(this, "Cave Light", true);
    public final ModeSetting source = new ModeSetting(this, "Caves From", "Seed", "Loaded Chunks").setVisible(this.light::getValue);
    public final StringSetting seed = new StringSetting(this, "World Seed", "6608149111735331168").setVisible(this::usesSeed);
    public final NumberSetting range = new NumberSetting(this, "Range (chunks)", 12.0F, 3.0F, 30.0F, 1.0F).setVisible(this.light::getValue);
    public final NumberSetting below = new NumberSetting(this, "From Y", 48.0F, -48.0F, 64.0F, 1.0F).setVisible(this.light::getValue);
    public final NumberSetting above = new NumberSetting(this, "Down To Y", -64.0F, -64.0F, 48.0F, 1.0F).setVisible(this.light::getValue);
    public final BooleanSetting tunnels = new BooleanSetting(this, "Drill Tunnels", true);
    public final BooleanSetting narrow = new BooleanSetting(this, "Narrow Tunnels", false).setVisible(this.tunnels::getValue);
    public final BooleanSetting rooms = new BooleanSetting(this, "Dug Rooms", true);
    public final NumberSetting shortest = new NumberSetting(this, "Shortest Tunnel", 12.0F, 8.0F, 80.0F, 1.0F).setVisible(this.tunnels::getValue);
    public final BooleanSetting alerts = new BooleanSetting(this, "Alerts", true).setVisible(this::isStructureScanEnabled);
    public final BooleanSetting toast = new BooleanSetting(this, "Notifications", true);
    public final BooleanSetting sound = new BooleanSetting(this, "Sound Alert", true).setVisible(this::isStructureScanEnabled);
    public final BooleanSetting log = new BooleanSetting(this, "Log to File", true).setVisible(this::isStructureScanEnabled);
    public final ColorSetting dug = new ColorSetting(this, "Dug Color", -15253).setVisible(this::isStructureScanEnabled);
    public final ModeSetting labels = new ModeSetting(this, "Labels", "When You Look", "Always", "Off");
    public final NumberSetting smallest = new NumberSetting(this, "Smallest Cave", 4.0F, 1.0F, 7.0F, 1.0F).setVisible(() -> !this.labels.is("Off"));
    public final NumberSetting most = new NumberSetting(this, "Labels At Once", 4.0F, 1.0F, 12.0F, 1.0F).setVisible(() -> !this.labels.is("Off"));
    public final BooleanSetting nearest = new BooleanSetting(this, "Nearest Big Cave", true).setVisible(() -> !this.labels.is("Off"));
    public final ModeSetting colours = new ModeSetting(this, "Colours", AccentNames.NAMES);
    public final BooleanSetting behind = new BooleanSetting(this, "Only Behind Rock", true);
    public final NumberSetting strength = new NumberSetting(this, "Strength", 0.6F, 0.15F, 1.0F, 0.05F);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.0F, 0.5F, 2.0F, 0.05F);
    public final NumberSetting maxBoxes = new NumberSetting(this, "Max Boxes", 3000.0F, 500.0F, 12000.0F, 250.0F);
    private final BufferAllocator bufferAllocator52 = new BufferAllocator(262144);

    public CaveAnalyzer() {
        new ButtonSetting(
            this,
            "Save last waypoint",
            () -> FinderReport.saveWaypoint("Dug tunnel", zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.lastFinding(), this.dug.getValue())
        );
        new ButtonSetting(this, "Open caves.txt", () -> FinderReport.openLog("caves.txt"));
        ClientChunkEvents.CHUNK_LOAD.register((Load)(world, worldChunk) -> {
            if (this.isEnabled() && world == mc.world) {
                zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.chunkLoaded(worldChunk);
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(world, worldChunk) -> {
            if (world == mc.world) {
                zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.chunkUnloaded(worldChunk);
            }
        });
    }

    public static CaveAnalyzer get() {
        return Modules.get(CaveAnalyzer.class);
    }

    private boolean isStructureScanEnabled() {
        return this.tunnels.getValue() || this.rooms.getValue();
    }

    private boolean usesSeed() {
        return this.source.is("Seed") || this.isStructureScanEnabled();
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.tick(this);
    }

    @Subscribe
    public void onBlockChange(BlockChangeEvent blockChangeEvent) {
        zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.blockChanged(blockChangeEvent.pos);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.stop();
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        CaveLights.render(this);
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.draw(renderEvent, this.bufferAllocator52, this);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        zelesta.topka.features.module.impl.utils.cave.CaveAnalyzer.stop();
    }
}
