package zelesta.topka.other.utils.roles;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public final class CommandBudget {
    private static final int INT_VALUE = 2;
    private static final Pattern PATTERN = Pattern.compile(
        "^(?:you sent ([a-z0-9_]{3,16}) an? (?:tpahere|tpa|teleport(?: here)? request)|(?:teleport )?request sent to ([a-z0-9_]{3,16}))\\.?$", 2
    );
    private static final Pattern PATTERN_2 = Pattern.compile(
        "^(?:user disabled tpa(?:here)? requests|[a-z0-9_]{3,16} has teleportation disabled|this (?:user|player) is not accepting (?:teleport |tpa |tpahere )?requests)\\.?$",
        2
    );
    private static final Pattern PATTERN_3 = Pattern.compile("^(?:this (?:user|player) is not online|(?:error: )?player not found)\\.?$", 2);
    private static final Pattern PATTERN_4 = Pattern.compile("^you cannot tpa(?:here)? because .{1,60}$", 2);
    private static final Pattern PATTERN_5 = Pattern.compile("^you cannot do this right now, on cooldown\\.?$", 2);
    private static final Pattern PATTERN_6 = Pattern.compile("^you need to wait another ([0-9]+(?:\\.[0-9]+)?) seconds? to execute a command\\.?$", 2);

    private CommandBudget() {
    }

    public static String key(String var0) {
        return var0.toLowerCase(Locale.ROOT);
    }

    public static CommandBudget.Read read(String var0) {
        String s = Formatting.strip(var0);
        if (s == null) {
            return null;
        } else {
            s = s.strip();
            if (s.length() > 120) {
                return null;
            } else {
                Matcher matcher = PATTERN.matcher(s);
                if (matcher.find()) {
                    return new CommandBudget.Read(CommandBudget.Status.SENT, matcher.group(1) != null ? matcher.group(1) : matcher.group(2), 0.0);
                } else {
                    matcher = PATTERN_6.matcher(s);
                    if (matcher.find()) {
                        return new CommandBudget.Read(CommandBudget.Status.WAIT, null, Double.parseDouble(matcher.group(1)));
                    } else if (PATTERN_2.matcher(s).find()) {
                        return new CommandBudget.Read(CommandBudget.Status.OFF, null, 0.0);
                    } else if (PATTERN_3.matcher(s).find()) {
                        return new CommandBudget.Read(CommandBudget.Status.OFFLINE, null, 0.0);
                    } else if (PATTERN_4.matcher(s).find()) {
                        return new CommandBudget.Read(CommandBudget.Status.UNSAFE, null, 0.0);
                    } else {
                        return PATTERN_5.matcher(s).find() ? new CommandBudget.Read(CommandBudget.Status.COOLDOWN, null, 0.0) : null;
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Read(CommandBudget.Status kind, String name, double seconds) {
    }

    @Environment(EnvType.CLIENT)
    public static enum Status {
        SENT,
        OFF,
        OFFLINE,
        UNSAFE,
        COOLDOWN,
        WAIT;
    }
}
