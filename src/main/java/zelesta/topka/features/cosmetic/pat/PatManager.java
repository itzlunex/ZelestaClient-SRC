package zelesta.topka.features.cosmetic.pat;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class PatManager {
    public static final PatManager INSTANCE = new PatManager();
    public static final int FRAME_COUNT = 5;
    public static final float NO_SQUASH = 1.0F;
    private static final float FLOAT_VALUE = 0.72F;
    private static final float FLOAT_VALUE_2 = 0.05F;
    private final Int2ObjectOpenHashMap<PatManager.Pat> int2ObjectOpenHashMap = new Int2ObjectOpenHashMap(8);
    private World world;

    private PatManager() {
    }

    public void clear() {
        this.int2ObjectOpenHashMap.clear();
        this.world = null;
    }

    public boolean isEmpty() {
        return this.int2ObjectOpenHashMap.isEmpty();
    }

    public void pat(LivingEntity var1) {
        long i = System.currentTimeMillis();
        PatManager.Pat patmanager$pat = (PatManager.Pat)this.int2ObjectOpenHashMap.get(var1.getId());
        if (patmanager$pat != null && patmanager$pat.entity == var1) {
            patmanager$pat.longValue = i;
        } else {
            this.int2ObjectOpenHashMap.put(var1.getId(), new PatManager.Pat(var1, Math.max(var1.getHeight(), 0.05F), i));
        }
    }

    public boolean isPatted(int var1) {
        return this.priv_mbv(var1) != null;
    }

    public void prune(World var1, long var2, long var4) {
        if (this.world != var1) {
            this.world = var1;
            this.int2ObjectOpenHashMap.clear();
        } else {
            ObjectIterator objectiterator = this.int2ObjectOpenHashMap.int2ObjectEntrySet().fastIterator();

            while (objectiterator.hasNext()) {
                PatManager.Pat patmanager$pat = (PatManager.Pat)((Entry)objectiterator.next()).getValue();
                LivingEntity livingentity = patmanager$pat.entity;
                if (patmanager$pat.priv_gbv(var2, var4) || livingentity.isRemoved() || livingentity.getEntityWorld() != var1) {
                    objectiterator.remove();
                }
            }
        }
    }

    public Iterable<PatManager.Pat> pats() {
        return this.int2ObjectOpenHashMap.values();
    }

    public static float squashOf(float var0, float var1, float var2) {
        float f = Math.min(var1 / var2, 0.72F);
        return 1.0F - f + f * (1.0F - (float)Math.sin((double)var0 * Math.PI));
    }

    public static int frameOf(float var0) {
        return MathHelper.clamp((int)(var0 * 5.0F), 0, 4);
    }

    private PatManager.Pat priv_mbv(int var1) {
        if (PatHandState.isEnabled() && !this.int2ObjectOpenHashMap.isEmpty()) {
            PatManager.Pat patmanager$pat = (PatManager.Pat)this.int2ObjectOpenHashMap.get(var1);
            return patmanager$pat != null && !patmanager$pat.priv_gbv(System.currentTimeMillis(), 240L) ? patmanager$pat : null;
        } else {
            return null;
        }
    }

    public static float eased(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f;
    }

    public float squash(int var1) {
        PatManager.Pat patmanager$pat = this.priv_mbv(var1);
        return patmanager$pat == null ? 1.0F : squashOf(eased(patmanager$pat.linear(System.currentTimeMillis(), 240L)), 0.425F, patmanager$pat.height);
    }

    @Environment(EnvType.CLIENT)
    public static final class Pat {
        private final LivingEntity entity;
        private final float height;
        private long longValue;

        private Pat(LivingEntity var1, float var2, long var3) {
            this.entity = var1;
            this.height = var2;
            this.longValue = var3;
        }

        public LivingEntity entity() {
            return this.entity;
        }

        public float height() {
            return this.height;
        }

        public float linear(long var1, long var3) {
            if (var3 <= 0L) {
                return 1.0F;
            } else {
                float f = (float)(var1 - this.longValue) / (float)var3;
                return f < 0.0F ? 0.0F : Math.min(f, 1.0F);
            }
        }

        private boolean priv_gbv(long var1, long var3) {
            return var1 - this.longValue >= var3;
        }
    }
}
