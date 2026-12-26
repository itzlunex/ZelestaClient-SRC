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
    private static final Path NEURO = ConfigPaths.NEURO;
    private static final Path PATH_2 = NEURO.resolve("records");
    private static final Path LIST_RECORD_FILE = NEURO.resolve("brain.bin");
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
    private static volatile int cached2 = -1;
    private static volatile boolean lambdaTrain3;
    private static long lastTime;

    private NeuroManager() {
    }

    private static DataInputStream openEncrypted(Path listRecordFile, int var1) throws IOException {
        byte[] allBytes = Files.readAllBytes(listRecordFile);
        DataInputStream dataInputStream;
        if (allBytes.length >= 4 && ByteBuffer.wrap(allBytes).getInt() == var1) {
            dataInputStream = new DataInputStream(new ByteArrayInputStream(allBytes));
        } else {
            byte[] abyte1;
            try {
                abyte1 = ConfigManager.decrypt(allBytes);
            } catch (GeneralSecurityException generalSecurityException) {
                IOException ioException = new IOException(listRecordFile.getFileName() + " is damaged", generalSecurityException);
                throw ioException;
            }

            dataInputStream = new DataInputStream(new ByteArrayInputStream(abyte1));
        }

        return dataInputStream;
    }

    public static void trainAsync(NeuroTrainer.Data_sf data) {
        training = true;
        lambdaTrain3 = false;
        showProgress("starting", "loading records", "", 0.0F);
        Thread thread = new Thread(null, () -> runTraining(data), "zelesta-neuro-train", 16777216L);
        thread.setDaemon(true);
        thread.setPriority(1);
        thread.start();
    }

    private static void writeModel(Fqwa trained) throws IOException {
        if (trained != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (DataOutputStream out = new DataOutputStream(baos)) {
                out.writeInt(1312969294);
                out.writeInt(6);
                Lkbt.Wdn shape = trained.shape();
                out.writeInt(shape.features());
                out.writeInt(shape.embed());
                out.writeInt(shape.hidden());
                out.writeInt(shape.heads());
                out.writeInt(shape.window());
                writeFloats(out, trained.scaler().mean());
                writeFloats(out, trained.scaler().std());
                Fqwa.Vzc style = trained.style();
                out.writeFloat(style.yawPeak());
                out.writeFloat(style.pitchPeak());
                out.writeFloat(style.yawAccel());
                out.writeFloat(style.pitchAccel());
                out.writeFloat(style.yawGain());
                out.writeFloat(style.pitchGain());
                out.writeFloat(style.noiseCorrelation());
                out.writeInt(style.maxAttackDelay());
                Fqwa.Xrm meta = trained.meta();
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
                float[][] params = trained.parameters();
                out.writeInt(params.length);

                for (float[] layer : params) {
                    writeFloats(out, layer);
                }
            }

            writeAtomically(LIST_RECORD_FILE, baos.toByteArray());
        }
    }

    private static Fqwa readModel(Path listRecordFile) throws IOException {
        Fqwa fqwa;
        try (DataInputStream in = openEncrypted(listRecordFile, 1312969294)) {
            int magic = in.readInt();
            if (magic != 1312969294) {
                return null;
            }

            int version = in.readInt();
            if (version != 6) {
                return null;
            }

            Lkbt.Wdn shape = new Lkbt.Wdn(in.readInt(), in.readInt(), in.readInt(), in.readInt(), in.readInt());
            float[] mean = readFloats(in, shape.features());
            float[] std = readFloats(in, shape.features());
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
                params[i] = readFloats(in, dims[i][0] * dims[i][1]);
            }

            fqwa = new Fqwa(version, shape, scaler, params, style, meta);
        }

        return fqwa;
    }

    private static void notifyResult(boolean var0, String text) {
        mc.execute(() -> {
            ChatUtil.addChatMessage(text);
            ModuleToast.show(var0 ? ModuleToast.Kind.SUCCESS : ModuleToast.Kind.ERROR, text.replaceAll("§.", ""), null);
        });
    }

    private static List<NeuroRecord> loadRecords() throws IOException {
        List<NeuroRecord> records = new ArrayList<>();

        for (Path listRecordFile : listRecordFiles()) {
            try (DataInputStream in = openEncrypted(listRecordFile, 1314014531)) {
                int version = readVersion(in, listRecordFile);
                boolean hasTargetYaw = version >= 3;
                float sensitivity = in.readFloat();
                int count = in.readInt();
                List<NeuroFrame> frames = new ArrayList<>(Math.max(0, Math.min(count, 100000)));

                for (int i = 0; i < count; i++) {
                    frames.add(NeuroFrame.read(in, hasTargetYaw));
                }

                records.add(new NeuroRecord(listRecordFile.getFileName().toString(), sensitivity, frames));
            }
        }

        return records;
    }

    public static Fqwa brain() {
        if (!flag) {
            flag = true;
            if (!NeuroNative.isBrainAttached()) {
                fqwa = loadBrain();
                attachBrain(fqwa);
            } else {
                fqwa = NeuroNative.getEmbeddedBrain();
            }
        }

        return fqwa;
    }

    public static boolean isTraining() {
        return training;
    }

    private static void runTraining(NeuroTrainer.Data_sf data) {
        try {
            List<NeuroRecord> records = loadRecords();
            int totalFrames = 0;

            for (NeuroRecord rec : records) {
                totalFrames += rec.frames().size();
            }

            if (totalFrames < 1200) {
                showProgress("failed", "not enough recorded frames", "", 1.0F);
                notifyResult(false, "§cNeuro: need at least 1200 frames (have " + totalFrames + ").");
                return;
            }

            Fqwa existing = loadBrain();
            Fqwa trained = NeuroTrainer.train(records, existing, data, NeuroManager::showProgress, () -> lambdaTrain3);
            if (!lambdaTrain3) {
                writeModel(trained);
                fqwa = trained;
                flag = true;
                showProgress("done", "saved brain.bin", "", 1.0F);
                notifyResult(true, String.format(Locale.ROOT, "§aNeuro: training complete (%.1f%% fit, %d frames).", trained.meta().fit() * 100.0F, totalFrames));
                return;
            }

            showProgress("cancelled", "training cancelled", "", 1.0F);
            notifyResult(false, "§eNeuro: training cancelled.");
        } catch (CancellationException cancellationException) {
            showProgress("cancelled", "training cancelled", "", 1.0F);
            notifyResult(false, "§eNeuro: training cancelled.");
            return;
        } catch (Throwable throwable) {
            showProgress("failed", "training failed", "", 1.0F);
            notifyResult(false, "§cNeuro: training failed: " + throwable.getMessage());
            return;
        } finally {
            training = false;
            lambdaTrain3 = false;
        }
    }

    private static void attachBrain(Fqwa fqwa) {
        if (fqwa != null) {
            Lkbt.Wdn wdn = fqwa.shape();
            int[] aint = new int[]{wdn.features(), wdn.embed(), wdn.hidden(), wdn.heads(), wdn.window()};
            NeuroNative.attachBrain(aint, fqwa.parameters());
        }
    }

    private static int readVersion(DataInputStream in, Path listRecordFile) throws IOException {
        int i;
        if (in.readInt() != 1314014531) {
            i = -1;
        } else {
            i = in.readInt();
        }

        if (i != 2 && i != 3) {
            throw new IOException(listRecordFile.getFileName() + " is not a supported neuro record");
        } else {
            return i;
        }
    }

    private static float[] readFloats(DataInputStream in, int var1) throws IOException {
        int i = in.readInt();
        if (i == var1) {
            int j = in.available();
            if (i <= j + (j >> 31 & 3) >> 2) {
                float[] afloat = new float[i];

                for (int k = 0; k < afloat.length; k++) {
                    afloat[k] = in.readFloat();
                }

                return afloat;
            }
        }

        throw new IOException("neuro data is damaged");
    }

    private static void writeAtomically(Path listRecordFile, byte[] var1) throws IOException {
        Path parent = listRecordFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tmp = listRecordFile.resolveSibling(listRecordFile.getFileName().toString() + ".tmp");

        try {
            Files.write(tmp, var1);

            try {
                Files.move(tmp, listRecordFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ioException) {
                Files.move(tmp, listRecordFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static List<Path> listRecordFiles() throws IOException {
        List list;
        if (Files.isDirectory(PATH_2)) {
            Stream stream = Files.list(PATH_2);

            Predicate predicate;
            try {
                predicate = object -> object.toString().endsWith(".nrec");
            } catch (Throwable throwable) {
                if (stream != null) {
                    stream.close();
                }

                throw throwable;
            }

            List list2 = stream.filter(predicate).sorted().toList();
            if (stream != null) {
                stream.close();
            }

            list = list2;
        } else {
            list = List.of();
        }

        return list;
    }

    private static void showProgress(String text, String detail, String extra, float fraction) {
        long now = System.currentTimeMillis();
        if (!(fraction > 1.0F) && fraction != 1.0F && 1.0F > fraction) {
            long lastTime2 = lastTime;
            if (now - lastTime2 != 120L && now - lastTime2 <= 120L) {
                return;
            }
        }

        lastTime = now;
        String title = "Neuro training | " + text;
        String extra2;
        if (!extra.isEmpty()) {
            extra2 = extra;
        } else {
            extra2 = null;
        }

        NotificationsHudModule.setProgress(new NotificationsHudModule.Progress(title, detail, fraction, extra2));
    }

    public static Path saveRecord(List<NeuroFrame> list) throws IOException {
        Files.createDirectories(PATH_2);
        Path listRecordFile = PATH_2.resolve("record-" + System.currentTimeMillis() + ".nrec");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        dataOutputStream.writeInt(1314014531);
        dataOutputStream.writeInt(3);

        float sensitivity;
        try {
            sensitivity = NeuroCalibration.sensitivity();
        } catch (Throwable throwable) {
            dataOutputStream.close();
            throw throwable;
        }

        dataOutputStream.writeFloat(sensitivity);
        dataOutputStream.writeInt(list.size());
        Iterator iterator = list.iterator();

        while (iterator.hasNext()) {
            ((NeuroFrame)iterator.next()).write(dataOutputStream);
        }

        dataOutputStream.close();
        writeAtomically(listRecordFile, byteArrayOutputStream.toByteArray());
        if (cached2 >= 0) {
            cached2 = cached2 + list.size();
        }

        return listRecordFile;
    }

    private static void writeFloats(DataOutputStream out, float[] layer) throws IOException {
        out.writeInt(layer.length);
        int layerLength = layer.length;

        for (int j = 0; j < layerLength; j++) {
            out.writeFloat(layer[j]);
        }
    }

    private static Fqwa loadBrain() {
        if (Files.isRegularFile(LIST_RECORD_FILE)) {
            try {
                Path listRecordFile = LIST_RECORD_FILE;
                Fqwa model = readModel(listRecordFile);
                if (model == null) {
                    ChatUtil.addChatMessage("§cNeuro: saved brain is from an older version and was ignored, run §f.neuro train§c to build a new one");
                }

                return model;
            } catch (IOException ioException) {
                ChatUtil.addChatMessage("§cNeuro brain could not be read: " + ioException.getMessage());
                return null;
            }
        } else {
            return null;
        }
    }

    public static int recordedFrames() {
        int cached = cached2;
        if (cached >= 0) {
            return cached;
        } else {
            try {
                int count = datasetInfo().frames();
                cached2 = count;
                return count;
            } catch (IOException ioException) {
                return 0;
            }
        }
    }

    public static void cancelTraining() {
        lambdaTrain3 = true;
    }

    public static NeuroManager.DatasetInfo datasetInfo() throws IOException {
        Iterator iterator = listRecordFiles().iterator();
        int records = 0;
        int frames = 0;

        while (iterator.hasNext()) {
            Object listRecordFile = iterator.next();
            DataInputStream in = openEncrypted((Path)listRecordFile, 1314014531);

            try {
                readVersion(in, (Path)listRecordFile);
            } catch (Throwable throwable) {
                if (in != null) {
                    in.close();
                }

                throw throwable;
            }

            in.readFloat();
            int k = in.readInt();
            if (in != null) {
                in.close();
            }

            int frames2 = frames + k;
            records++;
            frames = frames2;
        }

        return new NeuroManager.DatasetInfo(records, frames);
    }

    @Environment(EnvType.CLIENT)
    public static record DatasetInfo(int records, int frames) {
    }
}
