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

    public static CompletableFuture<Void> apply(MinecraftClient client, Account account) {
        return client.world != null
            ? CompletableFuture.failedFuture(new IllegalStateException("Leave the world before switching accounts."))
            : CompletableFuture.<SessionSwitcher.Data_fh>supplyAsync(() -> applyAccount(client, account), Util.getDownloadWorkerExecutor())
                .thenAcceptAsync(data -> data.install(client), client);
    }

    private static SessionSwitcher.Data_fh applyAccount(MinecraftClient mde, Account account) {
        boolean flag = account.microsoft();
        String s = flag ? account.accessToken() : "0";
        Session session = new Session(account.name(), account.uuid(), s, Optional.empty(), Optional.empty());
        YggdrasilAuthenticationService yggdrasilAuthenticationService = flag
            ? new YggdrasilAuthenticationService(mde.getNetworkProxy())
            : YggdrasilAuthenticationService.createOffline(mde.getNetworkProxy());
        ApiServices services = ApiServices.create(yggdrasilAuthenticationService, mde.runDirectory);
        CompletableFuture profile = flag ? CompletableFuture.supplyAsync(() -> {
            ProfileResult profileResult = services.sessionService().fetchProfile(account.uuid(), true);
            return profileResult != null ? profileResult : new ProfileResult(new GameProfile(account.uuid(), account.name()));
        }, Util.getDownloadWorkerExecutor()) : CompletableFuture.completedFuture(new ProfileResult(new GameProfile(account.uuid(), account.name())));
        UserApiService userApi = flag ? yggdrasilAuthenticationService.createUserApiService(s) : UserApiService.OFFLINE;
        CompletableFuture properties = CompletableFuture.supplyAsync(() -> {
            try {
                return userApi.fetchProperties();
            } catch (AuthenticationException authenticationException) {
                LOGGER.error("Failed to fetch user properties", authenticationException);
                return UserApiService.OFFLINE_PROPERTIES;
            }
        }, Util.getDownloadWorkerExecutor());
        return new SessionSwitcher.Data_fh(services, session, profile, userApi, properties);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fh(
        ApiServices services, Session session, CompletableFuture<ProfileResult> profile, UserApiService userApi, CompletableFuture<UserProperties> properties
    ) {
        public void install(MinecraftClient mde2) {
            MinecraftClientAccessor2 mde = (MinecraftClientAccessor2)mde2;
            mde.zelesta$setApiServices(this.services);
            mde.zelesta$setSession(this.session);
            mde.zelesta$setGameProfileFuture(this.profile);
            mde.zelesta$setUserApiService(this.userApi);
            mde.zelesta$setUserPropertiesFuture(this.properties);
            mde.zelesta$setSocialInteractionsManager(new SocialInteractionsManager(mde2, this.userApi));
            mde.zelesta$setTelemetryManager(new TelemetryManager(mde2, this.userApi, this.session));
            mde.zelesta$setProfileKeys(ProfileKeys.create(this.userApi, this.session, mde2.runDirectory.toPath()));
            mde.zelesta$setAbuseReportContext(AbuseReportContext.create(ReporterEnvironment.ofIntegratedServer(), this.userApi));
            SessionSwitcher.LOGGER.info("Switched session to {}", this.session.getUsername());
        }
    }
}
