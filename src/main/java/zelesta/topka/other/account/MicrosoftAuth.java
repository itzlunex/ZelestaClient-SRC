package zelesta.topka.other.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MicrosoftAuth {
    private static final String TEXT = System.getProperty("zelesta.msa.clientId", "54fd49e4-2103-4044-9603-2b028c814ec3");
    private static final String TEXT_2 = TEXT.equals("54fd49e4-2103-4044-9603-2b028c814ec3")
        ? "/in_game_account_switcher_long_enough_uri_to_prevent_accidental_leaks_on_screensharing_even_if_you_have_like_extremely_big_screen_though_it_might_not_mork_but_we_will_try_it_anyway_to_prevent_funny_things_from_happening_or_something"
        : "/signin";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();

    private MicrosoftAuth() {
    }

    public static MicrosoftAuth.Begin begin() throws IOException {
        return new MicrosoftAuth.Begin();
    }

    public static String describe(String message) {
        String message2 = message == null ? "" : message;

        return switch (message2) {
            case "expired_token" -> "Sign-in took too long. Try again.";
            case "authorization_declined", "access_denied" -> "Sign-in was declined in the browser.";
            case "GAME_NOT_OWNED" -> "This Microsoft account doesn't own Minecraft.";
            case "NO_XBOX_ACCOUNT" -> "This Microsoft account has no Xbox profile. Create one at xbox.com.";
            case "XBOX_UNAVAILABLE_IN_REGION" -> "Xbox Live isn't available in this account's country.";
            case "ADULT_VERIFICATION_REQUIRED" -> "Microsoft needs age verification for this account.";
            case "CHILD_ACCOUNT_NEEDS_FAMILY" -> "A parent must add this account to a Microsoft family group.";
            case "MICROSOFT_REAUTH_REQUIRED" -> "This saved sign-in expired. Remove the account and add it again.";
            case "NETWORK" -> "Couldn't reach Microsoft. Check your connection.";
            default -> "Microsoft sign-in failed (" + message + ").";
        };
    }

    private static JsonObject parseObject(String text) {
        try {
            JsonElement jsonElement = JsonParser.parseString(text);
            return jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException runtimeException) {
            return new JsonObject();
        }
    }

    private static JsonObject postJson(String text, JsonObject json, boolean var2) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        HttpResponse response = send(
            HttpRequest.newBuilder(URI.create(text))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15L))
                .POST(BodyPublishers.ofString(json.toString()))
                .build()
        );
        JsonObject json2 = parseObject((String)response.body());
        if (response.statusCode() >= 400 && (!var2 || !json2.has("XErr"))) {
            throw new MicrosoftAuth.Inner_ig(errorCode(json2, response.statusCode()));
        } else {
            return json2;
        }
    }

    private static String errorCode(JsonObject json, int var1) {
        return json.has("error") && json.get("error").isJsonPrimitive() ? json.get("error").getAsString() : "HTTP_" + var1;
    }

    private static String resultPage(boolean var0) {
        String s = var0 ? "You're signed in" : "Sign-in didn't finish";
        String s1 = var0 ? "Go back to Zelesta. You can close this tab." : "Go back to Zelesta and try again.";
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>Zelesta</title><style>body{margin:0;height:100vh;display:flex;align-items:center;justify-content:center;background:#0e0e11;color:#ececf1;font-family:Segoe UI,system-ui,sans-serif}div{text-align:center}h1{font-size:22px;font-weight:600;margin:0 0 8px}p{margin:0;color:#9a9aa6;font-size:14px}</style></head><body><div><h1>"
            + s
            + "</h1><p>"
            + s1
            + "</p></div></body></html>";
    }

    public static Account renew(Account account) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        if (account.refreshToken().isBlank()) {
            throw new MicrosoftAuth.Inner_ig("MICROSOFT_REAUTH_REQUIRED");
        } else {
            try {
                MicrosoftAuth.Data_ef data = toTokens(
                    postForm(
                        "https://login.live.com/oauth20_token.srf",
                        Map.of(
                            "grant_type",
                            "refresh_token",
                            "client_id",
                            TEXT,
                            "refresh_token",
                            account.refreshToken(),
                            "scope",
                            "XboxLive.signin XboxLive.offline_access"
                        )
                    )
                );
                return loginWithXbox(data, account.refreshToken());
            } catch (MicrosoftAuth.Inner_ig inner) {
                if ("invalid_grant".equals(inner.getMessage())) {
                    throw new MicrosoftAuth.Inner_ig("MICROSOFT_REAUTH_REQUIRED");
                } else {
                    throw inner;
                }
            }
        }
    }

    private static JsonObject postForm(String text, Map<String, String> map) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        LinkedHashMap<String, String> map2 = new LinkedHashMap<>(map);
        StringBuilder builder = new StringBuilder();

        for (Entry entry : map2.entrySet()) {
            if (!builder.isEmpty()) {
                builder.append('&');
            }

            builder.append(URLEncoder.encode((String)entry.getKey(), StandardCharsets.UTF_8))
                .append('=')
                .append(URLEncoder.encode((String)entry.getValue(), StandardCharsets.UTF_8));
        }

        HttpResponse response = send(
            HttpRequest.newBuilder(URI.create(text))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15L))
                .POST(BodyPublishers.ofString(builder.toString()))
                .build()
        );
        JsonObject json = parseObject((String)response.body());
        if (response.statusCode() >= 400) {
            throw new MicrosoftAuth.Inner_ig(errorCode(json, response.statusCode()));
        } else {
            return json;
        }
    }

    private static Account loginWithXbox(MicrosoftAuth.Data_ef data, String text) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        JsonObject properties = new JsonObject();
        properties.addProperty("AuthMethod", "RPS");
        properties.addProperty("SiteName", "user.auth.xboxlive.com");
        String s4 = data.access();
        properties.addProperty("RpsTicket", "d=" + s4);
        JsonObject json = new JsonObject();
        json.add("Properties", properties);
        json.addProperty("RelyingParty", "http://auth.xboxlive.com");
        json.addProperty("TokenType", "JWT");
        JsonObject json2 = postJson("https://user.auth.xboxlive.com/user/authenticate", json, false);
        String token = json2.get("Token").getAsString();
        String uhs = json2.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject().get("uhs").getAsString();
        JsonArray userTokens = new JsonArray();
        userTokens.add(token);
        JsonObject properties2 = new JsonObject();
        properties2.addProperty("SandboxId", "RETAIL");
        properties2.add("UserTokens", userTokens);
        JsonObject json3 = new JsonObject();
        json3.add("Properties", properties2);
        json3.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
        json3.addProperty("TokenType", "JWT");
        JsonObject json4 = postJson("https://xsts.auth.xboxlive.com/xsts/authorize", json3, true);
        if (json4.has("XErr")) {
            long xErr = json4.get("XErr").getAsLong();
            throw new MicrosoftAuth.Inner_ig(
                xErr == 2148916233L
                    ? "NO_XBOX_ACCOUNT"
                    : (
                        xErr == 2148916235L
                            ? "XBOX_UNAVAILABLE_IN_REGION"
                            : (
                                xErr != 2148916236L && xErr != 2148916237L
                                    ? (xErr == 2148916238L ? "CHILD_ACCOUNT_NEEDS_FAMILY" : "XSTS_ERROR_" + xErr)
                                    : "ADULT_VERIFICATION_REQUIRED"
                            )
                    )
            );
        } else {
            JsonObject json5 = new JsonObject();
            String token2 = json4.get("Token").getAsString();
            json5.addProperty("identityToken", "XBL3.0 x=" + uhs + ";" + token2);
            JsonObject json6 = postJson("https://api.minecraftservices.com/authentication/login_with_xbox", json5, false);
            String accessToken = json6.get("access_token").getAsString();
            long accessExpiresAt = System.currentTimeMillis() + json6.get("expires_in").getAsLong() * 1000L;
            HttpResponse response = send(
                HttpRequest.newBuilder(URI.create("https://api.minecraftservices.com/minecraft/profile"))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(15L))
                    .GET()
                    .build()
            );
            if (response.statusCode() == 404) {
                throw new MicrosoftAuth.Inner_ig("GAME_NOT_OWNED");
            } else {
                JsonObject json7 = parseObject((String)response.body());
                if (response.statusCode() >= 400) {
                    throw new MicrosoftAuth.Inner_ig(errorCode(json7, response.statusCode()));
                } else {
                    String url = "";
                    boolean slim = false;
                    if (json7.has("skins")) {
                        for (JsonElement skin : json7.getAsJsonArray("skins")) {
                            JsonObject skin2 = skin.getAsJsonObject();
                            if (skin2.has("state") && "ACTIVE".equals(skin2.get("state").getAsString()) && skin2.has("url")) {
                                url = skin2.get("url").getAsString();
                                slim = skin2.has("variant") && "SLIM".equalsIgnoreCase(skin2.get("variant").getAsString());
                            }
                        }
                    }

                    String s6 = json7.get("id").getAsString().replace("-", "");
                    UUID uuid = new UUID(Long.parseUnsignedLong(s6.substring(0, 16), 16), Long.parseUnsignedLong(s6.substring(16), 16));
                    String refreshToken = data.refresh().isBlank() ? text : data.refresh();
                    return new Account(true, json7.get("name").getAsString(), uuid, refreshToken, accessToken, accessExpiresAt, url, slim);
                }
            }
        }
    }

    private static Map<String, String> parseQuery(String text) {
        HashMap map = new HashMap();
        int index = text.indexOf(63);
        if (index < 0) {
            return map;
        } else {
            for (String s : text.substring(index + 1).split("&")) {
                int index2 = s.indexOf(61);
                if (index2 > 0) {
                    map.put(URLDecoder.decode(s.substring(0, index2), StandardCharsets.UTF_8), URLDecoder.decode(s.substring(index2 + 1), StandardCharsets.UTF_8));
                }
            }

            return map;
        }
    }

    private static MicrosoftAuth.Data_ef toTokens(JsonObject json) {
        return new MicrosoftAuth.Data_ef(json.get("access_token").getAsString(), json.has("refresh_token") ? json.get("refresh_token").getAsString() : "");
    }

    private static HttpResponse<String> send(HttpRequest request) throws InterruptedException, MicrosoftAuth.Inner_ig {
        try {
            return HTTP_CLIENT.send(request, BodyHandlers.ofString());
        } catch (IOException ioException) {
            throw new MicrosoftAuth.Inner_ig("NETWORK");
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Begin implements AutoCloseable {
        private final ServerSocket serverSocket = new ServerSocket(0, 8, InetAddress.getLoopbackAddress());
        private final String text;
        private final String text2;

        private Begin() throws IOException {
            this.serverSocket.setSoTimeout(500);
            byte[] abyte = new byte[16];
            new SecureRandom().nextBytes(abyte);
            this.text = HexFormat.of().formatHex(abyte);
            int localPort = this.serverSocket.getLocalPort();
            String s = MicrosoftAuth.TEXT_2;
            this.text2 = "http://localhost:" + localPort + s;
        }

        public String url() {
            String s4 = URLEncoder.encode(MicrosoftAuth.TEXT, StandardCharsets.UTF_8);
            String s5 = URLEncoder.encode("XboxLive.signin XboxLive.offline_access", StandardCharsets.UTF_8).replace("+", "%20");
            String text = this.text;
            String s2 = this.text2;
            return "https://login.live.com/oauth20_authorize.srf?client_id="
                + s4
                + "&response_type=code&scope="
                + s5
                + "&redirect_uri="
                + s2
                + "&state="
                + text
                + "&prompt=select_account";
        }

        @Override
        public void close() throws IOException {
            this.serverSocket.close();
        }

        public Account finish(BooleanSupplier booleanSupplier) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
            long i = System.currentTimeMillis() + 300000L;

            while (System.currentTimeMillis() < i) {
                if (booleanSupplier.getAsBoolean()) {
                    throw new MicrosoftAuth.Inner_ig("CANCELLED");
                }

                Socket socket;
                try {
                    socket = this.serverSocket.accept();
                } catch (SocketTimeoutException socketTimeoutException) {
                    continue;
                }

                Socket socket2 = socket;

                Map callback;
                try {
                    socket.setSoTimeout(5000);
                    callback = this.readCallback(socket);
                } catch (Throwable throwable) {
                    if (socket != null) {
                        try {
                            socket2.close();
                        } catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }

                    throw throwable;
                }

                if (socket != null) {
                    socket.close();
                }

                if (callback != null) {
                    if (callback.containsKey("error")) {
                        throw new MicrosoftAuth.Inner_ig((String)callback.get("error"));
                    }

                    String s = (String)callback.get("code");
                    if (s != null && !s.isBlank()) {
                        LinkedHashMap map = new LinkedHashMap();
                        map.put("client_id", MicrosoftAuth.TEXT);
                        map.put("code", s);
                        map.put("grant_type", "authorization_code");
                        map.put("redirect_uri", this.text2);
                        map.put("scope", "XboxLive.signin XboxLive.offline_access");
                        return MicrosoftAuth.loginWithXbox(
                            MicrosoftAuth.toTokens(MicrosoftAuth.postForm("https://login.live.com/oauth20_token.srf", map)), ""
                        );
                    }

                    throw new MicrosoftAuth.Inner_ig("NO_CODE");
                }
            }

            throw new MicrosoftAuth.Inner_ig("expired_token");
        }

        private Map<String, String> readCallback(Socket socket) throws IOException {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
            String line = bufferedReader.readLine();

            String line2;
            do {
                line2 = bufferedReader.readLine();
            } while (line2 != null && !line2.isEmpty());

            String[] astring = line == null ? new String[0] : line.split(" ");
            Map query = null;
            if (astring.length >= 2 && astring[0].equals("GET") && astring[1].startsWith(MicrosoftAuth.TEXT_2)) {
                Map query2 = MicrosoftAuth.parseQuery(astring[1]);
                if (this.text.equals(query2.get("state")) && (query2.containsKey("code") || query2.containsKey("error"))) {
                    query = query2;
                }
            }

            boolean flag = query != null && query.containsKey("code");
            byte[] bytes = (query == null ? "" : MicrosoftAuth.resultPage(flag)).getBytes(StandardCharsets.UTF_8);
            OutputStream outputStream = socket.getOutputStream();
            String s3 = query == null ? "404 Not Found" : "200 OK";
            int byteCount = bytes.length;
            outputStream.write(
                ("HTTP/1.1 "
                        + s3
                        + "\r\nContent-Type: text/html; charset=UTF-8\r\nContent-Length: "
                        + byteCount
                        + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.ISO_8859_1)
            );
            outputStream.write(bytes);
            outputStream.flush();
            return query;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ef(String access, String refresh) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_ig extends Exception {
        public Inner_ig(String text) {
            super(text);
        }
    }
}
