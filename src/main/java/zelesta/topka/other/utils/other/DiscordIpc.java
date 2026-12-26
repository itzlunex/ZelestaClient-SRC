package zelesta.topka.other.utils.other;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DiscordIpc implements Closeable {
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 10;
    private static final int INT_VALUE_7 = 65528;
    private final DiscordIpc.Callback_do callbackDo;
    private JsonObject user;

    private DiscordIpc(DiscordIpc.Callback_do callback) {
        this.callbackDo = callback;
    }

    @Override
    public void close() throws IOException {
        this.callbackDo.close();
    }

    public static DiscordIpc open(String clientId) throws IOException {
        IOException ioException = new IOException("Discord is not running");

        for (int i = 0; i < 10; i++) {
            DiscordIpc.Callback_do callback;
            try {
                callback = openPipe(i);
            } catch (IOException ioException2) {
                continue;
            }

            DiscordIpc discordIpc = new DiscordIpc(callback);

            try {
                JsonObject json = new JsonObject();
                json.addProperty("v", 1);
                json.addProperty("client_id", clientId);
                discordIpc.writeFrame(0, json);
                JsonObject frame = discordIpc.readFrame();
                discordIpc.checkError(frame);
                if (frame.has("data") && frame.get("data").isJsonObject() && frame.getAsJsonObject("data").has("user")) {
                    discordIpc.user = frame.getAsJsonObject("data").getAsJsonObject("user");
                }

                return discordIpc;
            } catch (IOException | RuntimeException exception) {
                ioException = exception instanceof IOException ioException2 ? ioException2 : new IOException("Malformed Discord handshake", exception);
                discordIpc.close();
            }
        }

        throw ioException;
    }

    public JsonObject user() {
        return this.user;
    }

    public void setActivity(JsonObject activity) throws IOException {
        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        args.add("activity", activity);
        JsonObject json = new JsonObject();
        json.addProperty("cmd", "SET_ACTIVITY");
        json.addProperty("nonce", UUID.randomUUID().toString());
        json.add("args", args);
        this.writeFrame(1, json);
        this.checkError(this.readFrame());
    }

    private JsonObject readFrame() throws IOException {
        while (true) {
            byte[] abyte = new byte[8];
            this.callbackDo.readFully(abyte);
            ByteBuffer buffer = ByteBuffer.wrap(abyte).order(ByteOrder.LITTLE_ENDIAN);
            int i = buffer.getInt();
            int j = buffer.getInt();
            if (j < 0 || j > 65528) {
                throw new IOException("Invalid Discord frame length: " + j);
            }

            byte[] abyte1 = new byte[j];
            this.callbackDo.readFully(abyte1);

            JsonObject json;
            try {
                json = JsonParser.parseString(new String(abyte1, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (RuntimeException runtimeException) {
                throw new IOException("Malformed Discord frame payload", runtimeException);
            }

            switch (i) {
                case 2:
                    String s = String.valueOf(json);
                    throw new IOException("Discord closed the connection: " + s);
                case 3:
                    this.writeFrame(4, json);
                    break;
                default:
                    return json;
            }
        }
    }

    private static DiscordIpc.Callback_do openPipe(int var0) throws IOException {
        String s = "discord-ipc-" + var0;
        if (System.getProperty("os.name", "").startsWith("Windows")) {
            return new DiscordIpc.Data_gr(new RandomAccessFile("\\\\.\\pipe\\" + s, "rw"));
        } else {
            for (String s1 : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
                String s2 = System.getenv(s1);
                if (s2 != null && Files.exists(Path.of(s2, s))) {
                    return DiscordIpc.Data_fd.open(Path.of(s2, s));
                }
            }

            return DiscordIpc.Data_fd.open(Path.of("/tmp", s));
        }
    }

    private void checkError(JsonObject frame) throws IOException {
        if (frame.has("evt") && frame.get("evt").isJsonPrimitive() && "ERROR".equals(frame.get("evt").getAsString())) {
            String s = String.valueOf(frame.get("data"));
            throw new IOException("Discord refused: " + s);
        }
    }

    private void writeFrame(int var1, JsonObject json) throws IOException {
        byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 65528) {
            throw new IOException("Discord frame exceeds payload limit");
        } else {
            ByteBuffer buffer = ByteBuffer.allocate(8 + bytes.length).order(ByteOrder.LITTLE_ENDIAN);
            buffer.putInt(var1).putInt(bytes.length).put(bytes);
            this.callbackDo.write(buffer.array());
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_do extends Closeable {
        void write(byte[] var1) throws IOException;

        void readFully(byte[] var1) throws IOException;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fd(SocketChannel channel) implements DiscordIpc.Callback_do {
        @Override
        public void write(byte[] var1) throws IOException {
            ByteBuffer buffer = ByteBuffer.wrap(var1);

            while (buffer.hasRemaining()) {
                this.channel.write(buffer);
            }
        }

        @Override
        public void close() throws IOException {
            this.channel.close();
        }

        public static DiscordIpc.Data_fd open(Path path) throws IOException {
            SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX);

            try {
                channel.connect(UnixDomainSocketAddress.of(path));
            } catch (IOException ioException) {
                channel.close();
                throw ioException;
            }

            return new DiscordIpc.Data_fd(channel);
        }

        @Override
        public void readFully(byte[] var1) throws IOException {
            ByteBuffer buffer = ByteBuffer.wrap(var1);

            while (buffer.hasRemaining()) {
                if (this.channel.read(buffer) < 0) {
                    throw new EOFException("Discord pipe closed");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gr(RandomAccessFile file) implements DiscordIpc.Callback_do {
        @Override
        public void write(byte[] var1) throws IOException {
            this.file.write(var1);
        }

        @Override
        public void close() throws IOException {
            this.file.close();
        }

        @Override
        public void readFully(byte[] var1) throws IOException {
            this.file.readFully(var1);
        }
    }
}
