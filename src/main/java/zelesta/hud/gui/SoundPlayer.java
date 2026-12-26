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
    private static final Identifier IDENTIFIER = Identifier.of("zelesta", "synth");
    private static final AudioFormat AUDIO_FORMAT = new AudioFormat(44100.0F, 16, 1, true, false);
    private static final Map<UiSound, ByteBuffer> MAP = new HashMap<>();
    private static final Map<HitSounds, List<SoundPlayer.Data_bf>> MAP_2 = new HashMap<>();
    private static final Map<HitSounds, Integer> MAP_3 = new HashMap<>();
    private static final int INT_VALUE = 8;
    private static List<String> list = List.of();
    private static long longValue;

    private SoundPlayer() {
    }

    private static AudioStream priv_aabd(Path var0) throws IOException {
        String s = var0.getFileName().toString().toLowerCase(Locale.ROOT);
        return (AudioStream)(s.endsWith(".ogg") ? new OggAudioStream(new BufferedInputStream(Files.newInputStream(var0))) : priv_bbbd(var0));
    }

    private static AudioStream priv_bbbd(Path var0) throws IOException {
        ByteBuffer bytebuffer = ByteBuffer.wrap(Files.readAllBytes(var0)).order(ByteOrder.LITTLE_ENDIAN);
        if (bytebuffer.remaining() >= 12 && bytebuffer.getInt(0) == 1179011410 && bytebuffer.getInt(8) == 1163280727) {
            int i = 12;
            short short1 = 1;
            int j = 44100;
            short short2 = 16;
            ByteBuffer bytebuffer1 = null;

            while (i + 8 <= bytebuffer.limit()) {
                int k = bytebuffer.getInt(i);
                int l = bytebuffer.getInt(i + 4);
                int i1 = i + 8;
                if (k == 544501094) {
                    if (bytebuffer.getShort(i1) != 1) {
                        throw new IOException("compressed WAV is not supported");
                    }

                    short1 = bytebuffer.getShort(i1 + 2);
                    j = bytebuffer.getInt(i1 + 4);
                    short2 = bytebuffer.getShort(i1 + 14);
                } else if (k == 1635017060) {
                    int j1 = Math.min(l, bytebuffer.limit() - i1);
                    bytebuffer1 = BufferUtils.createByteBuffer(j1);
                    bytebuffer1.put(bytebuffer.array(), i1, j1).flip();
                }

                i = i1 + l + (l & 1);
            }

            if (bytebuffer1 != null && (short2 == 8 || short2 == 16) && short1 >= 1 && short1 <= 2) {
                return new SoundPlayer.Inner_bg(bytebuffer1, new AudioFormat((float)j, short2, short1, short2 == 16, false));
            } else {
                throw new IOException("unsupported WAV format");
            }
        } else {
            throw new IOException("not a WAV file");
        }
    }

    public static void play(String var0, float var1, float var2) {
        if (var0 != null && !var0.equals("none") && !(var1 <= 0.001F)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            SoundPlayer.Callback_ak soundplayer$callback_ak;
            if (var0.startsWith("file:")) {
                Path path = FOLDER.resolve(var0.substring(5)).normalize();
                if (!path.startsWith(FOLDER) || !Files.isRegularFile(path)) {
                    return;
                }

                soundplayer$callback_ak = () -> priv_aabd(path);
            } else {
                HitSounds hitsounds = HitSounds.get(var0);
                if (hitsounds != null) {
                    if (hitsounds.name().startsWith("UI_")) {
                        soundplayer$callback_ak = () -> {
                            SoundPlayer.Data_bf soundplayer$data_bf = priv_ybd(minecraftclient, hitsounds);
                            return new SoundPlayer.Inner_bg(soundplayer$data_bf.data().duplicate(), soundplayer$data_bf.format());
                        };
                    } else {
                        soundplayer$callback_ak = () -> new OggAudioStream(new BufferedInputStream(minecraftclient.getResourceManager().open(hitsounds.file())));
                    }
                } else {
                    UiSound uisound = UiSound.get(var0);
                    if (uisound == null) {
                        return;
                    }

                    ByteBuffer bytebuffer;
                    synchronized (MAP) {
                        bytebuffer = MAP.computeIfAbsent(uisound, var0x -> SoundSynth.toPcm(var0x.render()));
                    }

                    soundplayer$callback_ak = () -> new SoundPlayer.Inner_bg(bytebuffer.duplicate(), AUDIO_FORMAT);
                }
            }

            minecraftclient.getSoundManager().play(new SoundPlayer.Inner_ba(soundplayer$callback_ak, Math.min(var1, 2.0F), Math.clamp(var2, 0.5F, 2.0F)));
        }
    }

    private static SoundPlayer.Data_bf priv_ybd(MinecraftClient var0, HitSounds var1) throws IOException {
        List listx;
        synchronized (MAP_2) {
            listx = MAP_2.get(var1);
        }

        if (listx == null) {
            ArrayList arraylist = new ArrayList();

            for (int i = 1; i <= 8; i++) {
                Identifier identifier = i == 1 ? var1.file() : Identifier.of("zelesta", "sounds/" + var1.id() + "_" + i + ".ogg");
                if (var0.getResourceManager().getResource(identifier).isEmpty()) {
                    break;
                }

                OggAudioStream oggaudiostream = new OggAudioStream(new BufferedInputStream(var0.getResourceManager().open(identifier)));

                try {
                    arraylist.add(new SoundPlayer.Data_bf(oggaudiostream.readAll(), oggaudiostream.getFormat()));
                } catch (Throwable var14) {
                    try {
                        oggaudiostream.close();
                    } catch (Throwable var11) {
                        var14.addSuppressed(var11);
                    }

                    throw var14;
                }

                oggaudiostream.close();
            }

            if (arraylist.isEmpty()) {
                throw new IOException("Missing sound " + var1.file());
            }

            synchronized (MAP_2) {
                listx = MAP_2.computeIfAbsent(var1, var1x -> List.copyOf(arraylist));
            }
        }

        if (listx.size() == 1) {
            return (SoundPlayer.Data_bf)listx.get(0);
        } else {
            synchronized (MAP_2) {
                int j = MAP_3.getOrDefault(var1, -1);
                int k = ThreadLocalRandom.current().nextInt(listx.size() - (j >= 0 ? 1 : 0));
                if (j >= 0 && k >= j) {
                    k++;
                }

                MAP_3.put(var1, k);
                return (SoundPlayer.Data_bf)listx.get(k);
            }
        }
    }

    public static List<String> logs() {
        long i = System.currentTimeMillis();
        if (i - longValue < 2000L) {
            return list;
        } else {
            longValue = i;

            try {
                Files.createDirectories(FOLDER);

                try (Stream<Path> stream = Files.list(FOLDER)) {
                    list = stream.<String>map(var0x -> var0x.getFileName().toString())
                        .filter(var0x -> var0x.toLowerCase(Locale.ROOT).endsWith(".ogg") || var0x.toLowerCase(Locale.ROOT).endsWith(".wav"))
                        .sorted(Comparator.reverseOrder())
                        .toList();
                }
            } catch (IOException var7) {
                list = List.of();
            }

            return list;
        }
    }

    public static void prerender(HitSounds... var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient != null && minecraftclient.getResourceManager() != null) {
            CompletableFuture.runAsync(() -> {
                for (HitSounds hitsounds : var0) {
                    try {
                        priv_ybd(minecraftclient, hitsounds);
                    } catch (IOException var7) {
                        ZelestaHud.LOGGER.warn("[zelesta] cannot prerender sound {}: {}", hitsounds.id(), var7.getMessage());
                    }
                }
            }, Util.getMainWorkerExecutor());
        }
    }

    public static void prerender(UiSound... var0) {
        CompletableFuture.runAsync(() -> {
            for (UiSound uisound : var0) {
                synchronized (MAP) {
                    MAP.computeIfAbsent(uisound, var0xx -> SoundSynth.toPcm(var0xx.render()));
                }
            }
        }, Util.getMainWorkerExecutor());
    }

    public static List<String> friendlyFlags() {
        ArrayList arraylist = new ArrayList();
        arraylist.add("none");

        for (HitSounds hitsounds : HitSounds.choosable()) {
            arraylist.add(hitsounds.id());
        }

        for (UiSound uisound : UiSound.values()) {
            arraylist.add(uisound.id());
        }

        for (String s : logs()) {
            arraylist.add("file:" + s);
        }

        return arraylist;
    }

    public static SoundInstance playResource(Identifier var0, float var1) {
        if (var1 <= 0.001F) {
            return null;
        } else {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            SoundPlayer.Inner_ba soundplayer$inner_ba = new SoundPlayer.Inner_ba(
                () -> new OggAudioStream(new BufferedInputStream(minecraftclient.getResourceManager().open(var0))), Math.min(var1, 2.0F), 1.0F
            );
            return minecraftclient.getSoundManager().play(soundplayer$inner_ba) != PlayResult.NOT_STARTED ? soundplayer$inner_ba : null;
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
        private static final WeightedSoundSet WEIGHTED_SOUND_SET = new WeightedSoundSet(SoundPlayer.IDENTIFIER, null);
        private final SoundPlayer.Callback_ak callbackAk;

        public Inner_ba(SoundPlayer.Callback_ak var1, float var2, float var3) {
            super(SoundPlayer.IDENTIFIER, SoundCategory.MASTER, Random.create());
            this.callbackAk = var1;
            this.volume = var2;
            this.pitch = var3;
            this.relative = true;
            this.attenuationType = AttenuationType.NONE;
        }

        public WeightedSoundSet getSoundSet(SoundManager var1) {
            this.sound = new Sound(
                SoundPlayer.IDENTIFIER, ConstantFloatProvider.create(1.0F), ConstantFloatProvider.create(1.0F), 1, RegistrationType.FILE, true, false, 16
            );
            return WEIGHTED_SOUND_SET;
        }

        public CompletableFuture<AudioStream> getAudioStream(SoundLoader var1, Identifier var2, boolean var3) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return this.callbackAk.open();
                } catch (IOException var2x) {
                    ZelestaHud.LOGGER.warn("[zelesta] cannot play sound: {}", var2x.getMessage());
                    return new SoundPlayer.Inner_bg(BufferUtils.createByteBuffer(0), SoundPlayer.AUDIO_FORMAT);
                }
            }, Util.getMainWorkerExecutor());
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_bg implements AudioStream {
        private final ByteBuffer byteBuffer;
        private final AudioFormat method19719;

        public Inner_bg(ByteBuffer var1, AudioFormat var2) {
            this.byteBuffer = var1;
            this.method19719 = var2;
        }

        public void close() {
        }

        public ByteBuffer read(int var1) {
            if (!this.byteBuffer.hasRemaining()) {
                return null;
            } else {
                int i = this.method19719.getFrameSize();
                int j = Math.min(this.byteBuffer.remaining(), Math.max(i, var1 - var1 % i));
                ByteBuffer bytebuffer = BufferUtils.createByteBuffer(j);
                ByteBuffer bytebuffer1 = this.byteBuffer.slice();
                bytebuffer1.limit(j);
                bytebuffer.put(bytebuffer1).flip();
                this.byteBuffer.position(this.byteBuffer.position() + j);
                return bytebuffer;
            }
        }

        public AudioFormat getFormat() {
            return this.method19719;
        }
    }
}
