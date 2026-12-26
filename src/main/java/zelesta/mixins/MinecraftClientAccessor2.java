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
    void zelesta$setApiServices(ApiServices var1);

    @Mutable
    @Accessor("session")
    void zelesta$setSession(Session var1);

    @Mutable
    @Accessor("gameProfileFuture")
    void zelesta$setGameProfileFuture(CompletableFuture<ProfileResult> var1);

    @Mutable
    @Accessor("userApiService")
    void zelesta$setUserApiService(UserApiService var1);

    @Mutable
    @Accessor("userPropertiesFuture")
    void zelesta$setUserPropertiesFuture(CompletableFuture<UserProperties> var1);

    @Mutable
    @Accessor("socialInteractionsManager")
    void zelesta$setSocialInteractionsManager(SocialInteractionsManager var1);

    @Mutable
    @Accessor("telemetryManager")
    void zelesta$setTelemetryManager(TelemetryManager var1);

    @Mutable
    @Accessor("profileKeys")
    void zelesta$setProfileKeys(ProfileKeys var1);

    @Accessor("abuseReportContext")
    void zelesta$setAbuseReportContext(AbuseReportContext var1);
}
