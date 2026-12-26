package zelesta.mixins;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.util.ApiServices;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.ProfileKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({MinecraftClient.class})
public interface MinecraftClientAccessor2 {
    @Mutable
    @Accessor("apiServices")
    void zelesta$setApiServices(ApiServices services);

    @Mutable
    @Accessor("session")
    void zelesta$setSession(Session session);

    @Mutable
    @Accessor("gameProfileFuture")
    void zelesta$setGameProfileFuture(CompletableFuture<ProfileResult> profile);

    @Mutable
    @Accessor("userApiService")
    void zelesta$setUserApiService(UserApiService userApi);

    @Mutable
    @Accessor("userPropertiesFuture")
    void zelesta$setUserPropertiesFuture(CompletableFuture<UserProperties> properties);

    @Mutable
    @Accessor("socialInteractionsManager")
    void zelesta$setSocialInteractionsManager(SocialInteractionsManager socialInteractionsManager);

    @Mutable
    @Accessor("telemetryManager")
    void zelesta$setTelemetryManager(TelemetryManager telemetryManager);

    @Mutable
    @Accessor("profileKeys")
    void zelesta$setProfileKeys(ProfileKeys profileKeys);

    @Accessor("abuseReportContext")
    void zelesta$setAbuseReportContext(AbuseReportContext abuseReportContext);
}
