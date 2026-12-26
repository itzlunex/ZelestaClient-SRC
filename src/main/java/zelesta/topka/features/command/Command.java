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

    public Command(String var1, String var2, String var3) {
        this.name = var1;
        this.usage = var2;
        this.description = var3;
    }

    public abstract void execute(String[] var1);

    public String getDescription() {
        return this.description;
    }

    public List<String> getSuggestions(String var1) {
        return Collections.emptyList();
    }

    public String getUsage() {
        return this.usage;
    }
}
