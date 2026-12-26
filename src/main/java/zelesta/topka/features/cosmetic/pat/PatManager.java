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

    public void pat(LivingEntity entity) {
        long now = System.currentTimeMillis();
        PatManager.Pat pat = (PatManager.Pat)this.int2ObjectOpenHashMap.get(entity.getId());
        if (pat != null && pat.entity == entity) {
            pat.lastTime = now;
        } else {
            this.int2ObjectOpenHashMap.put(entity.getId(), new PatManager.Pat(entity, Math.max(entity.getHeight(), 0.05F), now));
        }
    }

    public boolean isPatted(int var1) {
        return this.patFor(var1) != null;
    }

    public void prune(World world, long now, long var4) {
        if (this.world != world) {
            this.world = world;
            this.int2ObjectOpenHashMap.clear();
        } else {
            ObjectIterator objectIterator = this.int2ObjectOpenHashMap.int2ObjectEntrySet().fastIterator();

            while (objectIterator.hasNext()) {
                PatManager.Pat pat = (PatManager.Pat)((Entry)objectIterator.next()).getValue();
                LivingEntity entity = pat.entity;
                if (pat.isExpired(now, var4) || entity.isRemoved() || entity.getEntityWorld() != world) {
                    objectIterator.remove();
                }
            }
        }
    }

    public Iterable<PatManager.Pat> pats() {
        return this.int2ObjectOpenHashMap.values();
    }

    public static float squashOf(float var0, float var1, float height) {
        float f = Math.min(var1 / height, 0.72F);
        return 1.0F - f + f * (1.0F - (float)Math.sin((double)var0 * Math.PI));
    }

    public static int frameOf(float var0) {
        return MathHelper.clamp((int)(var0 * 5.0F), 0, 4);
    }

    private PatManager.Pat patFor(int var1) {
        if (PatHandState.isEnabled() && !this.int2ObjectOpenHashMap.isEmpty()) {
            PatManager.Pat pat = (PatManager.Pat)this.int2ObjectOpenHashMap.get(var1);
            return pat != null && !pat.isExpired(System.currentTimeMillis(), 240L) ? pat : null;
        } else {
            return null;
        }
    }

    public static float eased(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f;
    }

    public float squash(int var1) {
        PatManager.Pat pat = this.patFor(var1);
        return pat == null ? 1.0F : squashOf(eased(pat.linear(System.currentTimeMillis(), 240L)), 0.425F, pat.height);
    }

    @Environment(EnvType.CLIENT)
    public static final class Pat {
        private final LivingEntity entity;
        private final float height;
        private long lastTime;

        private Pat(LivingEntity entity, float height, long lastTime) {
            this.entity = entity;
            this.height = height;
            this.lastTime = lastTime;
        }

        public LivingEntity entity() {
            return this.entity;
        }

        public float height() {
            return this.height;
        }

        public float linear(long now, long var3) {
            if (var3 <= 0L) {
                return 1.0F;
            } else {
                float f = (float)(now - this.lastTime) / (float)var3;
                return f < 0.0F ? 0.0F : Math.min(f, 1.0F);
            }
        }

        private boolean isExpired(long now, long var3) {
            return now - this.lastTime >= var3;
        }
    }
}
