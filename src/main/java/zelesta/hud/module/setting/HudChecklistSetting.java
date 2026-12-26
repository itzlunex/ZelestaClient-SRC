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

    public HudChecklistSetting(String text, Supplier<List<Path>> supplier) {
        super(text, "");
        this.supplier = supplier;
    }

    public String sanitize(String text) {
        return text == null ? "" : text;
    }

    @Override
    public void fromJson(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString()) {
            this.setter(jsonElement.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.get());
    }

    public Path isChecked() {
        List<Path> logs = this.logs();

        for (Path log : logs) {
            if (log.getFileName().toString().equals(this.get())) {
                return log;
            }
        }

        return logs.isEmpty() ? null : logs.getFirst();
    }

    public List<Path> logs() {
        return this.supplier.get();
    }
}
