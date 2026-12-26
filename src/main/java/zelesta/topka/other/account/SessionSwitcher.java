package zelesta.topka.other.account;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.util.ApiServices;
import net.minecraft.client.session.report.ReporterEnvironment;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.ProfileKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.mixins.MinecraftClientAccessor2;

@Environment(EnvType.CLIENT)
public final class SessionSwitcher {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/Accounts");

    private SessionSwitcher() {
    }

    public static CompletableFuture<Void> apply(MinecraftClient var0, Account var1) {
        return var0.world != null
            ? CompletableFuture.failedFuture(new IllegalStateException("Leave the world before switching accounts."))
            : CompletableFuture.<SessionSwitcher.Data_fh>supplyAsync(() -> priv_vnt(var0, var1), Util.getDownloadWorkerExecutor())
                .thenAcceptAsync(var1x -> var1x.install(var0), var0);
    }

    private static SessionSwitcher.Data_fh priv_vnt(MinecraftClient var0, Account var1) {
        boolean flag = var1.microsoft();
        String s = flag ? var1.accessToken() : "0";
        Session session = new Session(var1.name(), var1.uuid(), s, Optional.empty(), Optional.empty());
        YggdrasilAuthenticationService yggdrasilauthenticationservice = flag
            ? new YggdrasilAuthenticationService(var0.getNetworkProxy())
            : YggdrasilAuthenticationService.createOffline(var0.getNetworkProxy());
        ApiServices apiservices = ApiServices.create(yggdrasilauthenticationservice, var0.runDirectory);
        CompletableFuture completablefuture = flag ? CompletableFuture.supplyAsync(() -> {
            ProfileResult profileresult = apiservices.sessionService().fetchProfile(var1.uuid(), true);
            return profileresult != null ? profileresult : new ProfileResult(new GameProfile(var1.uuid(), var1.name()));
        }, Util.getDownloadWorkerExecutor()) : CompletableFuture.completedFuture(new ProfileResult(new GameProfile(var1.uuid(), var1.name())));
        UserApiService userapiservice = flag ? yggdrasilauthenticationservice.createUserApiService(s) : UserApiService.OFFLINE;
        CompletableFuture completablefuture1 = CompletableFuture.supplyAsync(() -> {
            try {
                return userapiservice.fetchProperties();
            } catch (AuthenticationException var2x) {
                LOGGER.error("Failed to fetch user properties", var2x);
                return UserApiService.OFFLINE_PROPERTIES;
            }
        }, Util.getDownloadWorkerExecutor());
        return new SessionSwitcher.Data_fh(apiservices, session, completablefuture, userapiservice, completablefuture1);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fh(
        ApiServices services, Session session, CompletableFuture<ProfileResult> profile, UserApiService userApi, CompletableFuture<UserProperties> properties
    ) {
        public void install(MinecraftClient var1) {
            MinecraftClientAccessor2 mde = (MinecraftClientAccessor2)var1;
            mde.zelesta$setApiServices(this.services);
            mde.zelesta$setSession(this.session);
            mde.zelesta$setGameProfileFuture(this.profile);
            mde.zelesta$setUserApiService(this.userApi);
            mde.zelesta$setUserPropertiesFuture(this.properties);
            mde.zelesta$setSocialInteractionsManager(new SocialInteractionsManager(var1, this.userApi));
            mde.zelesta$setTelemetryManager(new TelemetryManager(var1, this.userApi, this.session));
            mde.zelesta$setProfileKeys(ProfileKeys.create(this.userApi, this.session, var1.runDirectory.toPath()));
            mde.zelesta$setAbuseReportContext(AbuseReportContext.create(ReporterEnvironment.ofIntegratedServer(), this.userApi));
            SessionSwitcher.LOGGER.info("Switched session to {}", this.session.getUsername());
        }
    }
}
