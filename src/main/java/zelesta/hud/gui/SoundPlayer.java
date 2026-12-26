package zelesta.hud.gui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.sound.OggAudioStream;
import net.minecraft.client.sound.AudioStream;
import net.minecraft.client.sound.SoundLoader;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.math.floatprovider.ConstantFloatProvider;
import net.minecraft.client.sound.Sound.RegistrationType;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import org.lwjgl.BufferUtils;
import zelesta.hud.ZelestaHud;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class SoundPlayer {
    public static final String NONE = "none";
    public static final Path FOLDER = ConfigPaths.HUD.resolve("sounds");
    private static final Identifier SYNTH = Identifier.of("zelesta", "synth");
    private static final AudioFormat METHOD19719 = new AudioFormat(44100.0F, 16, 1, true, false);
    private static final Map<UiSound, ByteBuffer> MAP = new HashMap<>();
    private static final Map<HitSounds, List<SoundPlayer.Data_bf>> MAP_2 = new HashMap<>();
    private static final Map<HitSounds, Integer> MAP_3 = new HashMap<>();
    private static final int INT_VALUE = 8;
    private static List<String> list = List.of();
    private static long lastTime;

    private SoundPlayer() {
    }

    private static AudioStream openAudio(Path path) throws IOException {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return (AudioStream)(fileName.endsWith(".ogg") ? new OggAudioStream(new BufferedInputStream(Files.newInputStream(path))) : readWav(path));
    }

    private static AudioStream readWav(Path path) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(Files.readAllBytes(path)).order(ByteOrder.LITTLE_ENDIAN);
        if (buffer.remaining() >= 12 && buffer.getInt(0) == 1179011410 && buffer.getInt(8) == 1163280727) {
            int i = 12;
            short short1 = 1;
            int j = 44100;
            short short2 = 16;
            ByteBuffer byteBuffer = null;

            while (i + 8 <= buffer.limit()) {
                int k = buffer.getInt(i);
                int l = buffer.getInt(i + 4);
                int i1 = i + 8;
                if (k == 544501094) {
                    if (buffer.getShort(i1) != 1) {
                        throw new IOException("compressed WAV is not supported");
                    }

                    short1 = buffer.getShort(i1 + 2);
                    j = buffer.getInt(i1 + 4);
                    short2 = buffer.getShort(i1 + 14);
                } else if (k == 1635017060) {
                    int j1 = Math.min(l, buffer.limit() - i1);
                    byteBuffer = BufferUtils.createByteBuffer(j1);
                    byteBuffer.put(buffer.array(), i1, j1).flip();
                }

                i = i1 + l + (l & 1);
            }

            if (byteBuffer != null && (short2 == 8 || short2 == 16) && short1 >= 1 && short1 <= 2) {
                return new SoundPlayer.Inner_bg(byteBuffer, new AudioFormat((float)j, short2, short1, short2 == 16, false));
            } else {
                throw new IOException("unsupported WAV format");
            }
        } else {
            throw new IOException("not a WAV file");
        }
    }

    public static void play(String id, float var1, float var2) {
        if (id != null && !id.equals("none") && !(var1 <= 0.001F)) {
            MinecraftClient client = MinecraftClient.getInstance();
            SoundPlayer.Callback_ak callback;
            if (id.startsWith("file:")) {
                Path path = FOLDER.resolve(id.substring(5)).normalize();
                if (!path.startsWith(FOLDER) || !Files.isRegularFile(path)) {
                    return;
                }

                callback = () -> openAudio(path);
            } else {
                HitSounds hitSounds = HitSounds.get(id);
                if (hitSounds != null) {
                    if (hitSounds.name().startsWith("UI_")) {
                        callback = () -> {
                            SoundPlayer.Data_bf soundVariants = loadSoundVariants(client, hitSounds);
                            return new SoundPlayer.Inner_bg(soundVariants.data().duplicate(), soundVariants.format());
                        };
                    } else {
                        callback = () -> new OggAudioStream(new BufferedInputStream(client.getResourceManager().open(hitSounds.file())));
                    }
                } else {
                    UiSound uiSound = UiSound.get(id);
                    if (uiSound == null) {
                        return;
                    }

                    ByteBuffer ifAbsent;
                    synchronized (MAP) {
                        ifAbsent = MAP.computeIfAbsent(uiSound, uiSound2 -> SoundSynth.toPcm(uiSound2.render()));
                    }

                    callback = () -> new SoundPlayer.Inner_bg(ifAbsent.duplicate(), METHOD19719);
                }
            }

            client.getSoundManager().play(new SoundPlayer.Inner_ba(callback, Math.min(var1, 2.0F), Math.clamp(var2, 0.5F, 2.0F)));
        }
    }

    private static SoundPlayer.Data_bf loadSoundVariants(MinecraftClient client, HitSounds hitSounds) throws IOException {
        List ifAbsent;
        synchronized (MAP_2) {
            ifAbsent = MAP_2.get(hitSounds);
        }

        if (ifAbsent == null) {
            ArrayList list = new ArrayList();

            for (int i = 1; i <= 8; i++) {
                Identifier id = i == 1 ? hitSounds.file() : Identifier.of("zelesta", "sounds/" + hitSounds.id() + "_" + i + ".ogg");
                if (client.getResourceManager().getResource(id).isEmpty()) {
                    break;
                }

                OggAudioStream oggAudioStream = new OggAudioStream(new BufferedInputStream(client.getResourceManager().open(id)));

                try {
                    list.add(new SoundPlayer.Data_bf(oggAudioStream.readAll(), oggAudioStream.getFormat()));
                } catch (Throwable throwable) {
                    try {
                        oggAudioStream.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }

                    throw throwable;
                }

                oggAudioStream.close();
            }

            if (list.isEmpty()) {
                throw new IOException("Missing sound " + hitSounds.file());
            }

            synchronized (MAP_2) {
                ifAbsent = MAP_2.computeIfAbsent(hitSounds, hitSounds2 -> List.copyOf(list));
            }
        }

        if (ifAbsent.size() == 1) {
            return (SoundPlayer.Data_bf)ifAbsent.get(0);
        } else {
            synchronized (MAP_2) {
                int orDefault = MAP_3.getOrDefault(hitSounds, -1);
                int k = ThreadLocalRandom.current().nextInt(ifAbsent.size() - (orDefault >= 0 ? 1 : 0));
                if (orDefault >= 0 && k >= orDefault) {
                    k++;
                }

                MAP_3.put(hitSounds, k);
                return (SoundPlayer.Data_bf)ifAbsent.get(k);
            }
        }
    }

    public static List<String> logs() {
        long now = System.currentTimeMillis();
        if (now - lastTime < 2000L) {
            return list;
        } else {
            lastTime = now;

            try {
                Files.createDirectories(FOLDER);

                try (Stream<Path> stream = Files.list(FOLDER)) {
                    list = stream.<String>map(path -> path.getFileName().toString())
                        .filter(text -> text.toLowerCase(Locale.ROOT).endsWith(".ogg") || text.toLowerCase(Locale.ROOT).endsWith(".wav"))
                        .sorted(Comparator.reverseOrder())
                        .toList();
                }
            } catch (IOException ioException) {
                list = List.of();
            }

            return list;
        }
    }

    public static void prerender(HitSounds... hitSounds) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getResourceManager() != null) {
            CompletableFuture.runAsync(() -> {
                for (HitSounds hitSounds2 : hitSounds) {
                    try {
                        loadSoundVariants(client, hitSounds2);
                    } catch (IOException ioException) {
                        ZelestaHud.LOGGER.warn("[zelesta] cannot prerender sound {}: {}", hitSounds2.id(), ioException.getMessage());
                    }
                }
            }, Util.getMainWorkerExecutor());
        }
    }

    public static void prerender(UiSound... uiSounds) {
        CompletableFuture.runAsync(() -> {
            for (UiSound uiSound : uiSounds) {
                synchronized (MAP) {
                    MAP.computeIfAbsent(uiSound, uiSound2 -> SoundSynth.toPcm(uiSound2.render()));
                }
            }
        }, Util.getMainWorkerExecutor());
    }

    public static List<String> friendlyFlags() {
        ArrayList list = new ArrayList();
        list.add("none");

        for (HitSounds hitSounds : HitSounds.choosable()) {
            list.add(hitSounds.id());
        }

        for (UiSound uiSound : UiSound.values()) {
            list.add(uiSound.id());
        }

        for (String log : logs()) {
            list.add("file:" + log);
        }

        return list;
    }

    public static SoundInstance playResource(Identifier id, float volume) {
        if (volume <= 0.001F) {
            return null;
        } else {
            MinecraftClient client = MinecraftClient.getInstance();
            SoundPlayer.Inner_ba inner = new SoundPlayer.Inner_ba(
                () -> new OggAudioStream(new BufferedInputStream(client.getResourceManager().open(id))), Math.min(volume, 2.0F), 1.0F
            );
            return client.getSoundManager().play(inner) != PlayResult.NOT_STARTED ? inner : null;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    private interface Callback_ak {
        AudioStream open() throws IOException;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bf(ByteBuffer data, AudioFormat format) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ba extends AbstractSoundInstance implements FabricSoundInstance {
        private static final WeightedSoundSet WEIGHTED_SOUND_SET = new WeightedSoundSet(SoundPlayer.SYNTH, null);
        private final SoundPlayer.Callback_ak callbackAk;

        public Inner_ba(SoundPlayer.Callback_ak callback, float volume, float pitch) {
            super(SoundPlayer.SYNTH, SoundCategory.MASTER, Random.create());
            this.callbackAk = callback;
            this.volume = volume;
            this.pitch = pitch;
            this.relative = true;
            this.attenuationType = AttenuationType.NONE;
        }

        public WeightedSoundSet getSoundSet(SoundManager soundManager) {
            this.sound = new Sound(
                SoundPlayer.SYNTH, ConstantFloatProvider.create(1.0F), ConstantFloatProvider.create(1.0F), 1, RegistrationType.FILE, true, false, 16
            );
            return WEIGHTED_SOUND_SET;
        }

        public CompletableFuture<AudioStream> getAudioStream(SoundLoader soundLoader, Identifier id, boolean var3) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return this.callbackAk.open();
                } catch (IOException ioException) {
                    ZelestaHud.LOGGER.warn("[zelesta] cannot play sound: {}", ioException.getMessage());
                    return new SoundPlayer.Inner_bg(BufferUtils.createByteBuffer(0), SoundPlayer.METHOD19719);
                }
            }, Util.getMainWorkerExecutor());
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_bg implements AudioStream {
        private final ByteBuffer byteBuffer;
        private final AudioFormat method19719;

        public Inner_bg(ByteBuffer byteBuffer, AudioFormat method19719) {
            this.byteBuffer = byteBuffer;
            this.method19719 = method19719;
        }

        public void close() {
        }

        public ByteBuffer read(int var1) {
            if (!this.byteBuffer.hasRemaining()) {
                return null;
            } else {
                int frameSize = this.method19719.getFrameSize();
                int j = Math.min(this.byteBuffer.remaining(), Math.max(frameSize, var1 - var1 % frameSize));
                ByteBuffer byteBuffer = BufferUtils.createByteBuffer(j);
                ByteBuffer buffer = this.byteBuffer.slice();
                buffer.limit(j);
                byteBuffer.put(buffer).flip();
                this.byteBuffer.position(this.byteBuffer.position() + j);
                return byteBuffer;
            }
        }

        public AudioFormat getFormat() {
            return this.method19719;
        }
    }
}
