package zelesta.topka.features.command;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Command {
    private final String name;
    private final String usage;
    private final String description;

    public String getName() {
        return this.name;
    }

    public Command(String name, String usage, String description) {
        this.name = name;
        this.usage = usage;
        this.description = description;
    }

    public abstract void execute(String[] texts);

    public String getDescription() {
        return this.description;
    }

    public List<String> getSuggestions(String text) {
        return Collections.emptyList();
    }

    public String getUsage() {
        return this.usage;
    }
}
