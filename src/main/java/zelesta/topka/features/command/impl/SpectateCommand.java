package zelesta.topka.features.command.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.player.BlockBreaker;

@Environment(EnvType.CLIENT)
public class SpectateCommand extends Command implements IMinecraft {
    private static final List<String> LIST_6 = List.of("off", "next", "prev", "info");
    private static final int INT_VALUE_3 = 2;
    private boolean isTerrainLoaded = true;

    public SpectateCommand() {
        super("spec", ".spec [nick|id|off|next|prev|info]", "Possess an entity (client side only)");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] texts) {
        if (mc.player != null && mc.world != null) {
            if (texts.length != 0) {
                String s1 = texts[0].toLowerCase(Locale.ROOT);
                switch (s1) {
                    case "off":
                    case "stop":
                    case "exit":
                        if (!BlockBreaker.isActive()) {
                            ChatUtil.addChatMessage("§7You are not spectating anyone");
                            return;
                        }

                        this.stopSpectating();
                        break;
                    case "next":
                        this.listTargets(1);
                        break;
                    case "prev":
                        this.listTargets(-1);
                        break;
                    case "info":
                        this.showStatus();
                        break;
                    default:
                        Entity target = this.findTarget(texts[0]);
                        if (target == null) {
                            String s = texts[0];
                            ChatUtil.addChatMessage("§cNot found: §r" + s);
                            return;
                        }

                        this.spectate(target);
                }
            } else if (BlockBreaker.isActive()) {
                this.stopSpectating();
            } else {
                Entity targetedEntity = mc.targetedEntity;
                if (targetedEntity != null && targetedEntity != mc.player) {
                    this.spectate(targetedEntity);
                } else {
                    ChatUtil.addChatMessage("§7Look at an entity or specify a nick: §f.spec <nick>");
                }
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        String s = text.toLowerCase(Locale.ROOT);
        Stream<String> stream = mc.world == null
            ? Stream.empty()
            : mc.world.getPlayers().stream().filter(player -> player != mc.player).map(player -> player.getName().getString());
        return Stream.concat(stream, LIST_6.stream()).filter(text2 -> text2.toLowerCase(Locale.ROOT).startsWith(s)).distinct().collect(Collectors.toList());
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (BlockBreaker.validate()) {
            ChatUtil.addChatMessage("§7Target lost, camera returned");
            this.isTerrainLoaded = true;
        } else if (BlockBreaker.isActive()) {
            boolean isTerrainLoaded = BlockBreaker.isTerrainLoaded(BlockBreaker.getTarget());
            if (isTerrainLoaded != this.isTerrainLoaded) {
                ChatUtil.addChatMessage(
                    isTerrainLoaded ? "§aTerrain around the target has loaded" : "§eTerrain around the target is not loaded, the server does not send those chunks"
                );
                this.isTerrainLoaded = isTerrainLoaded;
            }
        }
    }

    private void spectate(Entity target) {
        if (target == mc.player) {
            ChatUtil.addChatMessage("§7No point in possessing yourself");
        } else if (!BlockBreaker.start(target)) {
            ChatUtil.addChatMessage("§cFailed to possess");
        } else {
            this.isTerrainLoaded = BlockBreaker.isTerrainLoaded(target);
            String s2 = target.getName().getString();
            int id = target.getId();
            int length = (int)Math.sqrt(mc.player.squaredDistanceTo(target));
            String s1 = this.chunkInfo(target);
            ChatUtil.addChatMessage("§7Possessed §f" + s2 + " §8[" + id + "]§7, §f" + length + " §7blocks §8| §7terrain: " + s1);
            if (!this.isTerrainLoaded) {
                ChatUtil.addChatMessage("§7The server does not send chunks at that point, they cannot be loaded from the client");
            }
        }
    }

    private void listTargets(int var1) {
        ArrayList list = new ArrayList(
            mc.world
                .getPlayers()
                .stream()
                .filter(player -> player != mc.player)
                .sorted(Comparator.comparingDouble(player -> player.squaredDistanceTo(mc.player)))
                .collect(Collectors.toList())
        );
        if (list.isEmpty()) {
            ChatUtil.addChatMessage("§7Nobody nearby");
        } else {
            int index = list.indexOf(BlockBreaker.getTarget());
            int j = index < 0 ? (var1 > 0 ? 0 : list.size() - 1) : Math.floorMod(index + var1, list.size());
            this.spectate((Entity)list.get(j));
        }
    }

    private void stopSpectating() {
        Entity target = BlockBreaker.getTarget();
        BlockBreaker.stop();
        String s2;
        if (target != null) {
            String s = target.getName().getString();
            s2 = " from §f" + s;
        } else {
            s2 = "";
        }

        ChatUtil.addChatMessage("§7Camera returned" + s2);
    }

    private String chunkInfo(Entity target) {
        int i = BlockBreaker.chunksInSquare(2);
        int j = BlockBreaker.loadedChunksAround(target, 2);
        String s = j == i ? "§a" : (j == 0 ? "§c" : "§e");
        return s + j + "§7/§f" + i + " §7chunks";
    }

    private void showStatus() {
        Entity target = BlockBreaker.getTarget();
        if (target == null) {
            ChatUtil.addChatMessage("§7You are not spectating anyone");
        } else {
            String s2 = target.getName().getString();
            int id = target.getId();
            ChatUtil.addChatMessage("§7Target: §f" + s2 + " §8[" + id + "]");
            int length = (int)Math.sqrt(mc.player.squaredDistanceTo(target));
            String s1 = this.chunkInfo(target);
            ChatUtil.addChatMessage("§7Distance: §f" + length + " §8| §7terrain: " + s1);
            int loadedChunkCount = mc.world.getChunkManager().getLoadedChunkCount();
            int viewDistance = (int)mc.worldRenderer.getViewDistance();
            ChatUtil.addChatMessage("§7Total client-side chunks: §f" + loadedChunkCount + " §8| §7render: §f" + viewDistance);
        }
    }

    private Entity findTarget(String text) {
        String s = text.toLowerCase(Locale.ROOT);

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && player.getName().getString().equalsIgnoreCase(text)) {
                return player;
            }
        }

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && player.getName().getString().toLowerCase(Locale.ROOT).startsWith(s)) {
                return player;
            }
        }

        try {
            Entity entityById = mc.world.getEntityById(Integer.parseInt(text));
            if (entityById != null && entityById != mc.player) {
                return entityById;
            }
        } catch (NumberFormatException numberFormatException) {
        }

        for (Entity entity : mc.world.getEntities()) {
            if (entity != mc.player && entity.getName().getString().toLowerCase(Locale.ROOT).startsWith(s)) {
                return entity;
            }
        }

        return null;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        BlockBreaker.reset();
        this.isTerrainLoaded = true;
    }
}
