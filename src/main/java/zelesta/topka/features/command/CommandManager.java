package zelesta.topka.features.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.command.impl.BindCommand;
import zelesta.topka.features.command.impl.BpsCommand;
import zelesta.topka.features.command.impl.CatCommand;
import zelesta.topka.features.command.impl.ConfigCommand;
import zelesta.topka.features.command.impl.DogCommand;
import zelesta.topka.features.command.impl.FriendCommand;
import zelesta.topka.features.command.impl.GpsCommand;
import zelesta.topka.features.command.impl.NeuroCommand;
import zelesta.topka.features.command.impl.PrefixCommand;
import zelesta.topka.features.command.impl.SayCommand;
import zelesta.topka.features.command.impl.SpectateCommand;
import zelesta.topka.features.command.impl.VClipCommand;
import zelesta.topka.features.command.impl.VoidTpCommand;
import zelesta.topka.features.command.impl.WaypointCommand;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class CommandManager {
    private char prefix = '.';
    private boolean commandsEnabled = true;
    private final Map<String, Command> map = new LinkedHashMap<>();

    public void setPrefix(char prefix) {
        this.prefix = prefix;
    }

    public void register(Command command) {
        this.map.put(command.getName().toLowerCase(), command);
    }

    public void init() {
        this.register(new ConfigCommand());
        this.register(new FriendCommand());
        this.register(new PrefixCommand());
        this.register(new BindCommand());
        this.register(new GpsCommand());
        this.register(new WaypointCommand());
        this.register(new SpectateCommand());
        this.register(new VoidTpCommand());
        this.register(new VClipCommand());
        this.register(new SayCommand());
        this.register(new BpsCommand());
        this.register(new DogCommand());
        this.register(new CatCommand());
        this.register(new NeuroCommand());
    }

    public boolean handleMessage(String text) {
        if (this.commandsEnabled && !text.isEmpty() && text.charAt(0) == this.prefix) {
            String[] astring = text.substring(1).trim().split("\\s+");
            if (astring.length != 0 && !astring[0].isEmpty()) {
                String s = astring[0].toLowerCase();
                Command command = this.map.get(s);
                if (command == null) {
                    ChatUtil.addChatMessage("§cUnknown command: §r" + s);
                    this.listCommands();
                    return true;
                } else {
                    command.execute(Arrays.copyOfRange(astring, 1, astring.length));
                    return true;
                }
            } else {
                this.listCommands();
                return true;
            }
        } else {
            return false;
        }
    }

    public char getPrefix() {
        return this.prefix;
    }

    public List<String> getSuggestions(String text) {
        if (this.commandsEnabled && !text.isEmpty() && text.charAt(0) == this.prefix) {
            String s = text.substring(1);
            if (!s.contains(" ")) {
                return this.map
                    .entrySet()
                    .stream()
                    .filter(entry -> entry.getKey().startsWith(s.toLowerCase()))
                    .map(entry -> this.prefix + entry.getKey())
                    .collect(Collectors.toList());
            } else {
                String[] astring = s.split(" ", 2);
                String s1 = astring[0].toLowerCase();
                String s2 = astring.length > 1 ? astring[1] : "";
                Command command = this.map.get(s1);
                return command == null ? Collections.emptyList() : command.getSuggestions(s2).stream().map(text2 -> {
                    char prefix = this.prefix;
                    return prefix + s1 + " " + text2;
                }).collect(Collectors.toList());
            }
        } else {
            return Collections.emptyList();
        }
    }

    public boolean isCommandsEnabled() {
        return this.commandsEnabled;
    }

    public void setCommandsEnabled(boolean commandsEnabled) {
        this.commandsEnabled = commandsEnabled;
    }

    private void listCommands() {
        String s = this.map.keySet().stream().map(text -> {
            char prefix = this.prefix;
            return "§a" + prefix + text;
        }).collect(Collectors.joining("§7, "));
        ChatUtil.addChatMessage("§7Commands: " + s);
    }
}
