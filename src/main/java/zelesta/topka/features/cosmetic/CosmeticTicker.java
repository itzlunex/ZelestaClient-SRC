package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.features.cosmetic.melee.MeleeController;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;
import zelesta.topka.features.cosmetic.pat.PatHandRenderer;
import zelesta.topka.features.cosmetic.pat.PatHandState;
import zelesta.topka.features.cosmetic.watch.OmnitrixState;
import zelesta.topka.features.module.impl.render.Capes;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.OverlayDisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@Environment(EnvType.CLIENT)
public final class CosmeticTicker {
    private final PatHandRenderer patHandRenderer = new PatHandRenderer();

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        MeleeController.resetAll();
        CosmeticsManager.capePhysics().reset();
        PatHandState.reset();
        OmnitrixState.INSTANCE.reset();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        ClientPlayerEntity clientplayerentity = MinecraftClient.getInstance().player;
        if (clientplayerentity != null) {
            if (CosmeticsManager.equipped(CosmeticSlot.CAPES) != null) {
                CosmeticsManager.capePhysics().tick(clientplayerentity, 1.0F);
            } else {
                Capes capes = Capes.get();
                if (capes != null && capes.animatedCape() != null) {
                    CosmeticsManager.capePhysics().tick(clientplayerentity, capes.weight());
                }
            }
        }

        boolean flag = !MeleeRenderer.handlesFirstPerson() && !MeleeRenderer.handlesThirdPerson();
        if (!MeleeController.MAIN.consumeRendered() && flag) {
            MeleeController.MAIN.stop();
        }

        if (!MeleeController.OFF_HAND.consumeRendered()) {
            MeleeController.OFF_HAND.stop();
        }

        PatHandState.tick();
        OmnitrixState.INSTANCE.update();
    }

    @Subscribe
    public void onDisplay(OverlayDisplayEvent var1) {
        OmnitrixState.INSTANCE.renderLabel();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        this.patHandRenderer.render(var1.getMatrixStack(), var1.getTickDelta());
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (var1.getKey() == CosmeticsManager.inspectKey() && MeleeRenderer.handlesAnyHand()) {
            MeleeController.MAIN.onInspect();
        }

        OmnitrixState.INSTANCE.onKey(var1.getKey());
    }
}
