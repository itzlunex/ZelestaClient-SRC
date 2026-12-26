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

    private static void priv_nrb(String var0, Notifications.Mode_nr var1, String var2, Identifier var3, ItemStack var4, long var5) {
        synchronized (ENTRIES) {
            ENTRIES.add(new Notifications.Entry(var0, var1, var2, var3, var4, var5));
        }
    }

    public static void send(String var0, Notifications.Mode_nr var1, ItemStack var2) {
        priv_nrb(var0, var1, null, null, var2, 3000L);
    }

    public static void send(String var0, Notifications.Mode_nr var1, Identifier var2, long var3) {
        priv_nrb(var0, var1, null, var2, null, var3);
    }

    public static void send(String var0, Notifications.Mode_nr var1, ItemStack var2, long var3) {
        priv_nrb(var0, var1, null, null, var2, var3);
    }

    public static void send(String var0, Notifications.Mode_nr var1, Identifier var2) {
        priv_nrb(var0, var1, null, var2, null, 3000L);
    }

    public static void send(String var0, Notifications.Mode_nr var1) {
        priv_nrb(var0, var1, null, null, null, 3000L);
    }

    public static void send(String var0, Notifications.Mode_nr var1, long var2) {
        priv_nrb(var0, var1, null, null, null, var2);
    }

    public static void send(String var0, Notifications.Mode_nr var1, String var2) {
        priv_nrb(var0, var1, var2, null, null, 3000L);
    }

    public static void send(String var0, Notifications.Mode_nr var1, String var2, long var3) {
        priv_nrb(var0, var1, var2, null, null, var3);
    }

    public static void send(String var0) {
        priv_nrb(var0, Notifications.Mode_nr.INFO, null, null, null, 3000L);
    }

    @Environment(EnvType.CLIENT)
    public static class Entry {
        public final String text;
        public final Notifications.Mode_nr type;
        public final EasedAnimation anim = new EasedAnimation();
        public boolean removing = false;
        private final long longValue = System.currentTimeMillis();
        private final long longValue2;
        public final String iconGlyph;
        public final Identifier effectTexture;
        public final ItemStack itemStack;

        public Entry(String var1, Notifications.Mode_nr var2, String var3, Identifier var4, ItemStack var5, long var6) {
            this.text = var1;
            this.type = var2;
            this.iconGlyph = var3;
            this.effectTexture = var4;
            this.itemStack = var5;
            this.longValue2 = var6;
        }

        public float getTimeFraction() {
            if (this.longValue2 <= 0L) {
                return 0.0F;
            } else {
                float f = 1.0F - (float)(System.currentTimeMillis() - this.longValue) / (float)this.longValue2;
                return Math.max(0.0F, Math.min(1.0F, f));
            }
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - this.longValue >= this.longValue2;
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
