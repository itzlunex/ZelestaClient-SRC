package zelesta.hud.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HudChecklistSetting extends HudSetting<String> {
    private final Supplier<List<Path>> supplier;

    public HudChecklistSetting(String var1, Supplier<List<Path>> var2) {
        super(var1, "");
        this.supplier = var2;
    }

    public String sanitize(String var1) {
        return var1 == null ? "" : var1;
    }

    @Override
    public void fromJson(JsonElement var1) {
        if (var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isString()) {
            this.setter(var1.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    public Path isChecked() {
        List<Path> list = this.logs();

        for (Path path : list) {
            if (path.getFileName().toString().equals(this.get())) {
                return path;
            }
        }

        return list.isEmpty() ? null : list.getFirst();
    }

    public List<Path> logs() {
        return this.supplier.get();
    }
}
