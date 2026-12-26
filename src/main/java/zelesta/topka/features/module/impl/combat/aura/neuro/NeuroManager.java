package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public final class NeuroManager implements IMinecraft {
    public static final int TICKS_PER_MINUTE = 1200;
    private static final Path PATH = ConfigPaths.NEURO;
    private static final Path PATH_2 = PATH.resolve("records");
    private static final Path PATH_3 = PATH.resolve("brain.bin");
    private static final String NREC = ".nrec";
    private static final int INT_VALUE = 1314014531;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 3;
    private static final int INT_VALUE_4 = 1312969294;
    private static final String NEURO_TRAINING = "Neuro training";
    private static final long LONG_VALUE = 120L;
    private static volatile Fqwa fqwa;
    private static volatile boolean flag;
    private static volatile boolean training;
    private static volatile int intValue = -1;
    private static volatile boolean lambdaTrain3;
    private static long longValue;

    private NeuroManager() {
    }

    private static DataInputStream priv_oeo(Path var0, int var1) throws IOException {
        byte[] abyte = Files.readAllBytes(var0);
        DataInputStream datainputstream;
        if (abyte.length >= 4 && ByteBuffer.wrap(abyte).getInt() == var1) {
            datainputstream = new DataInputStream(new ByteArrayInputStream(abyte));
        } else {
            byte[] abyte1;
            try {
                abyte1 = ConfigManager.decrypt(abyte);
            } catch (GeneralSecurityException var7) {
                IOException ioexception = new IOException(var0.getFileName() + " is damaged", var7);
                throw ioexception;
            }

            datainputstream = new DataInputStream(new ByteArrayInputStream(abyte1));
        }

        return datainputstream;
    }

    public static void trainAsync(NeuroTrainer.Data_sf var0) {
        training = true;
        lambdaTrain3 = false;
        priv_bep("starting", "loading records", "", 0.0F);
        Thread thread = new Thread(null, () -> priv_aep(var0), "zelesta-neuro-train", 16777216L);
        thread.setDaemon(true);
        thread.setPriority(1);
        thread.start();
    }

    private static void priv_yeo(Fqwa var0) throws IOException {
        if (var0 != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (DataOutputStream out = new DataOutputStream(baos)) {
                out.writeInt(1312969294);
                out.writeInt(6);
                Lkbt.Wdn shape = var0.shape();
                out.writeInt(shape.features());
                out.writeInt(shape.embed());
                out.writeInt(shape.hidden());
                out.writeInt(shape.heads());
                out.writeInt(shape.window());
                priv_bbeo(out, var0.scaler().mean());
                priv_bbeo(out, var0.scaler().std());
                Fqwa.Vzc style = var0.style();
                out.writeFloat(style.yawPeak());
                out.writeFloat(style.pitchPeak());
                out.writeFloat(style.yawAccel());
                out.writeFloat(style.pitchAccel());
                out.writeFloat(style.yawGain());
                out.writeFloat(style.pitchGain());
                out.writeFloat(style.noiseCorrelation());
                out.writeInt(style.maxAttackDelay());
                Fqwa.Xrm meta = var0.meta();
                out.writeInt(meta.generation());
                out.writeLong(meta.epochs());
                out.writeLong(meta.steps());
                out.writeInt(meta.frames());
                out.writeInt(meta.records());
                out.writeLong(meta.trainedAt());
                out.writeLong(meta.trainMillis());
                out.writeInt(meta.parameterCount());
                out.writeFloat(meta.fit());
                out.writeFloat(meta.error());
                out.writeFloat(meta.aimError());
                out.writeFloat(meta.timingAccuracy());
                out.writeFloat(meta.onTarget());
                out.writeFloat(meta.humanOnTarget());
                float[][] params = var0.parameters();
                out.writeInt(params.length);

                for (float[] layer : params) {
                    priv_bbeo(out, layer);
                }
            }

            priv_geo(PATH_3, baos.toByteArray());
        }
    }

    private static Fqwa priv_neo(Path var0) throws IOException {
        Fqwa var19;
        try (DataInputStream in = priv_oeo(var0, 1312969294)) {
            int magic = in.readInt();
            if (magic != 1312969294) {
                return null;
            }

            int version = in.readInt();
            if (version != 6) {
                return null;
            }

            Lkbt.Wdn shape = new Lkbt.Wdn(in.readInt(), in.readInt(), in.readInt(), in.readInt(), in.readInt());
            float[] mean = priv_aaeo(in, shape.features());
            float[] std = priv_aaeo(in, shape.features());
            Zhq scaler = new Zhq(mean, std);
            Fqwa.Vzc style = new Fqwa.Vzc(
                in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readFloat(), in.readInt()
            );
            Fqwa.Xrm meta = new Fqwa.Xrm(
                in.readInt(),
                in.readLong(),
                in.readLong(),
                in.readInt(),
                in.readInt(),
                in.readLong(),
                in.readLong(),
                in.readInt(),
                in.readFloat(),
                in.readFloat(),
                in.readFloat(),
                in.readFloat(),
                in.readFloat(),
                in.readFloat()
            );
            int[][] dims = shape.dimensions();
            int paramCount = in.readInt();
            if (paramCount != dims.length) {
                return null;
            }

            float[][] params = new float[paramCount][];

            for (int i = 0; i < paramCount; i++) {
                params[i] = priv_aaeo(in, dims[i][0] * dims[i][1]);
            }

            var19 = new Fqwa(version, shape, scaler, params, style, meta);
        }

        return var19;
    }

    private static void priv_tep(boolean var0, String var1) {
        mc.execute(() -> {
            ChatUtil.addChatMessage(var1);
            ModuleToast.show(var0 ? ModuleToast.Kind.SUCCESS : ModuleToast.Kind.ERROR, var1.replaceAll("§.", ""), null);
        });
    }

    private static List<NeuroRecord> priv_weo() throws IOException {
        List<NeuroRecord> records = new ArrayList<>();

        for (Path path : priv_feo()) {
            try (DataInputStream in = priv_oeo(path, 1314014531)) {
                int version = priv_peo(in, path);
                boolean hasTargetYaw = version >= 3;
                float sensitivity = in.readFloat();
                int count = in.readInt();
                List<NeuroFrame> frames = new ArrayList<>(Math.max(0, Math.min(count, 100000)));

                for (int i = 0; i < count; i++) {
                    frames.add(NeuroFrame.read(in, hasTargetYaw));
                }

                records.add(new NeuroRecord(path.getFileName().toString(), sensitivity, frames));
            }
        }

        return records;
    }

    public static Fqwa brain() {
        if (!flag) {
            flag = true;
            if (!NeuroNative.isBrainAttached()) {
                fqwa = priv_meo();
                priv_leo(fqwa);
            } else {
                fqwa = NeuroNative.getEmbeddedBrain();
            }
        }

        return fqwa;
    }

    public static boolean isTraining() {
        return training;
    }

    private static void priv_aep(NeuroTrainer.Data_sf var0) {
        try {
            List<NeuroRecord> records = priv_weo();
            int totalFrames = 0;

            for (NeuroRecord rec : records) {
                totalFrames += rec.frames().size();
            }

            if (totalFrames < 1200) {
                priv_bep("failed", "not enough recorded frames", "", 1.0F);
                priv_tep(false, "§cNeuro: need at least 1200 frames (have " + totalFrames + ").");
                return;
            }

            Fqwa existing = priv_meo();
            Fqwa trained = NeuroTrainer.train(records, existing, var0, NeuroManager::priv_bep, () -> lambdaTrain3);
            if (!lambdaTrain3) {
                priv_yeo(trained);
                fqwa = trained;
                flag = true;
                priv_bep("done", "saved brain.bin", "", 1.0F);
                priv_tep(true, String.format(Locale.ROOT, "§aNeuro: training complete (%.1f%% fit, %d frames).", trained.meta().fit() * 100.0F, totalFrames));
                return;
            }

            priv_bep("cancelled", "training cancelled", "", 1.0F);
            priv_tep(false, "§eNeuro: training cancelled.");
        } catch (CancellationException var9) {
            priv_bep("cancelled", "training cancelled", "", 1.0F);
            priv_tep(false, "§eNeuro: training cancelled.");
            return;
        } catch (Throwable var10) {
            priv_bep("failed", "training failed", "", 1.0F);
            priv_tep(false, "§cNeuro: training failed: " + var10.getMessage());
            return;
        } finally {
            training = false;
            lambdaTrain3 = false;
        }
    }

    private static void priv_leo(Fqwa var0) {
        if (var0 != null) {
            Lkbt.Wdn lkbt$wdn = var0.shape();
            int[] aint = new int[]{lkbt$wdn.features(), lkbt$wdn.embed(), lkbt$wdn.hidden(), lkbt$wdn.heads(), lkbt$wdn.window()};
            NeuroNative.attachBrain(aint, var0.parameters());
        }
    }

    private static int priv_peo(DataInputStream var0, Path var1) throws IOException {
        int i;
        if (var0.readInt() != 1314014531) {
            i = -1;
        } else {
            i = var0.readInt();
        }

        if (i != 2 && i != 3) {
            throw new IOException(var1.getFileName() + " is not a supported neuro record");
        } else {
            return i;
        }
    }

    private static float[] priv_aaeo(DataInputStream var0, int var1) throws IOException {
        int i = var0.readInt();
        if (i == var1) {
            int j = var0.available();
            if (i <= j + (j >> 31 & 3) >> 2) {
                float[] afloat = new float[i];

                for (int k = 0; k < afloat.length; k++) {
                    afloat[k] = var0.readFloat();
                }

                return afloat;
            }
        }

        throw new IOException("neuro data is damaged");
    }

    private static void priv_geo(Path var0, byte[] var1) throws IOException {
        Path parent = var0.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tmp = var0.resolveSibling(var0.getFileName().toString() + ".tmp");

        try {
            Files.write(tmp, var1);

            try {
                Files.move(tmp, var0, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException var8) {
                Files.move(tmp, var0, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static List<Path> priv_feo() throws IOException {
        List list1;
        if (Files.isDirectory(PATH_2)) {
            Stream stream = Files.list(PATH_2);

            Predicate predicate;
            try {
                predicate = var0x -> var0x.toString().endsWith(".nrec");
            } catch (Throwable var4) {
                if (stream != null) {
                    stream.close();
                }

                throw var4;
            }

            List list = stream.filter(predicate).sorted().toList();
            if (stream != null) {
                stream.close();
            }

            list1 = list;
        } else {
            list1 = List.of();
        }

        return list1;
    }

    private static void priv_bep(String var0, String var1, String var2, float var3) {
        long i = System.currentTimeMillis();
        if (!(var3 > 1.0F) && var3 != 1.0F && 1.0F > var3) {
            long j = longValue;
            if (i - j != 120L && i - j <= 120L) {
                return;
            }
        }

        longValue = i;
        String s = "Neuro training | " + var0;
        String s1;
        if (!var2.isEmpty()) {
            s1 = var2;
        } else {
            s1 = null;
        }

        NotificationsHudModule.setProgress(new NotificationsHudModule.Progress(s, var1, var3, s1));
    }

    public static Path saveRecord(List<NeuroFrame> var0) throws IOException {
        Files.createDirectories(PATH_2);
        Path path = PATH_2.resolve("record-" + System.currentTimeMillis() + ".nrec");
        ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();
        DataOutputStream dataoutputstream = new DataOutputStream(bytearrayoutputstream);
        dataoutputstream.writeInt(1314014531);
        dataoutputstream.writeInt(3);

        float f;
        try {
            f = NeuroCalibration.sensitivity();
        } catch (Throwable var6) {
            dataoutputstream.close();
            throw var6;
        }

        dataoutputstream.writeFloat(f);
        dataoutputstream.writeInt(var0.size());
        Iterator iterator = var0.iterator();

        while (iterator.hasNext()) {
            ((NeuroFrame)iterator.next()).write(dataoutputstream);
        }

        dataoutputstream.close();
        priv_geo(path, bytearrayoutputstream.toByteArray());
        if (intValue >= 0) {
            intValue = intValue + var0.size();
        }

        return path;
    }

    private static void priv_bbeo(DataOutputStream var0, float[] var1) throws IOException {
        var0.writeInt(var1.length);
        int i = var1.length;

        for (int j = 0; j < i; j++) {
            var0.writeFloat(var1[j]);
        }
    }

    private static Fqwa priv_meo() {
        if (Files.isRegularFile(PATH_3)) {
            try {
                Path path = PATH_3;
                Fqwa fqwax = priv_neo(path);
                if (fqwax == null) {
                    ChatUtil.addChatMessage("§cNeuro: saved brain is from an older version and was ignored, run §f.neuro train§c to build a new one");
                }

                return fqwax;
            } catch (IOException var2) {
                ChatUtil.addChatMessage("§cNeuro brain could not be read: " + var2.getMessage());
                return null;
            }
        } else {
            return null;
        }
    }

    public static int recordedFrames() {
        int cached = intValue;
        if (cached >= 0) {
            return cached;
        } else {
            try {
                int count = datasetInfo().frames();
                intValue = count;
                return count;
            } catch (IOException var2) {
                return 0;
            }
        }
    }

    public static void cancelTraining() {
        lambdaTrain3 = true;
    }

    public static NeuroManager.DatasetInfo datasetInfo() throws IOException {
        Iterator iterator = priv_feo().iterator();
        int i = 0;
        int j = 0;

        while (iterator.hasNext()) {
            Object object = iterator.next();
            DataInputStream datainputstream = priv_oeo((Path)object, 1314014531);

            try {
                priv_peo(datainputstream, (Path)object);
            } catch (Throwable var7) {
                if (datainputstream != null) {
                    datainputstream.close();
                }

                throw var7;
            }

            datainputstream.readFloat();
            int k = datainputstream.readInt();
            if (datainputstream != null) {
                datainputstream.close();
            }

            int l = j + k;
            i++;
            j = l;
        }

        return new NeuroManager.DatasetInfo(i, j);
    }

    @Environment(EnvType.CLIENT)
    public static record DatasetInfo(int records, int frames) {
    }
}
