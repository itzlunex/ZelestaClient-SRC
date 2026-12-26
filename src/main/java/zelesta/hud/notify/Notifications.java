package zelesta.hud.notify;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public class Notifications {
    private static final List<Notifications.Entry> ENTRIES = new ArrayList<>();

    public static List<Notifications.Entry> entries() {
        return ENTRIES;
    }

    private static void addEntry(String text, Notifications.Mode_nr info, String iconGlyph, Identifier effectTexture, ItemStack stack, long var5) {
        synchronized (ENTRIES) {
            ENTRIES.add(new Notifications.Entry(text, info, iconGlyph, effectTexture, stack, var5));
        }
    }

    public static void send(String text, Notifications.Mode_nr info, ItemStack mainHandStack) {
        addEntry(text, info, null, null, mainHandStack, 3000L);
    }

    public static void send(String text, Notifications.Mode_nr info, Identifier effectTexture, long var3) {
        addEntry(text, info, null, effectTexture, null, var3);
    }

    public static void send(String text, Notifications.Mode_nr info, ItemStack mainHandStack, long var3) {
        addEntry(text, info, null, null, mainHandStack, var3);
    }

    public static void send(String text, Notifications.Mode_nr info, Identifier effectTexture) {
        addEntry(text, info, null, effectTexture, null, 3000L);
    }

    public static void send(String text, Notifications.Mode_nr info) {
        addEntry(text, info, null, null, null, 3000L);
    }

    public static void send(String text, Notifications.Mode_nr info, long var2) {
        addEntry(text, info, null, null, null, var2);
    }

    public static void send(String text, Notifications.Mode_nr info, String iconGlyph) {
        addEntry(text, info, iconGlyph, null, null, 3000L);
    }

    public static void send(String text, Notifications.Mode_nr info, String iconGlyph, long var3) {
        addEntry(text, info, iconGlyph, null, null, var3);
    }

    public static void send(String text) {
        addEntry(text, Notifications.Mode_nr.INFO, null, null, null, 3000L);
    }

    @Environment(EnvType.CLIENT)
    public static class Entry {
        public final String text;
        public final Notifications.Mode_nr type;
        public final EasedAnimation anim = new EasedAnimation();
        public boolean removing = false;
        private final long lastTime = System.currentTimeMillis();
        private final long longValue2;
        public final String iconGlyph;
        public final Identifier effectTexture;
        public final ItemStack stack;

        public Entry(String text, Notifications.Mode_nr type, String iconGlyph, Identifier effectTexture, ItemStack mainHandStack, long var6) {
            this.text = text;
            this.type = type;
            this.iconGlyph = iconGlyph;
            this.effectTexture = effectTexture;
            this.stack = mainHandStack;
            this.longValue2 = var6;
        }

        public float getTimeFraction() {
            if (this.longValue2 <= 0L) {
                return 0.0F;
            } else {
                float f = 1.0F - (float)(System.currentTimeMillis() - this.lastTime) / (float)this.longValue2;
                return Math.max(0.0F, Math.min(1.0F, f));
            }
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - this.lastTime >= this.longValue2;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_nr {
        MODULE,
        CONFIG,
        EFFECT,
        INFO,
        WARNING;
    }
}
