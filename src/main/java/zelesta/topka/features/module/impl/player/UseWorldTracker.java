package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector4d;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.other.UseCooldowns;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Use World Tracker",
    desc = "Player item cooldowns",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class UseWorldTracker extends Module {
    private static final float FLOAT_VALUE = 6.0F;
    private static final float FLOAT_VALUE_2 = 3.5F;
    private static final float FLOAT_VALUE_3 = 4.0F;
    private static final float FLOAT_VALUE_4 = 12.0F;
    public final MultiModeSetting items = new MultiModeSetting(
        this,
        "Items",
        new BooleanSetting(UseCooldowns.Mode_ek.NOTCH.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.GAPPLE.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.HEAL.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.NAUSEA.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.CHORUS.label, true),
        new BooleanSetting(UseCooldowns.Mode_ek.KELP.label, false),
        new BooleanSetting(UseCooldowns.Mode_ek.SCRAP.label, false)
    );
    public final BooleanSetting names = new BooleanSetting(this, "Names", true);
    public final BooleanSetting background = new BooleanSetting(this, "Background", true);
    public final BooleanSetting blur = new BooleanSetting(this, "Background blur", true).setVisible(() -> this.background.getValue());
    public final BooleanSetting debug = new BooleanSetting(this, "Detect logs", false).onAction(() -> UseCooldowns.debug = get().debug.getValue());

    public static UseWorldTracker get() {
        return Modules.get(UseWorldTracker.class);
    }

    public void render(DrawContext var1, PlayerEntity var2, float var3, float var4) {
        if (this.isEnabled()) {
            ArrayList<UseCooldowns.Mode_ek> arraylist = new ArrayList<>();

            for (UseCooldowns.Mode_ek usecooldowns$mode_ek : UseCooldowns.of(var2.getUuid()).keySet()) {
                if (this.items.getValue(usecooldowns$mode_ek.label)) {
                    arraylist.add(usecooldowns$mode_ek);
                }
            }

            if (!arraylist.isEmpty()) {
                Font font = FontRegistry.sf_regular;
                ArrayList arraylist2 = new ArrayList();
                ArrayList arraylist1 = new ArrayList();
                float f = 3.0F;

                for (UseCooldowns.Mode_ek usecooldowns$mode_ek1 : arraylist) {
                    String s = this.names.getValue() ? usecooldowns$mode_ek1.label + " " : "";
                    String s1 = UseCooldowns.format(UseCooldowns.remaining(var2.getUuid(), usecooldowns$mode_ek1));
                    arraylist2.add(s);
                    arraylist1.add(s1);
                    f += font.getWidth(s, 6.0F) + font.getWidth(s1, 6.0F) + 4.0F;
                }

                float f1 = var3 - f / 2.0F;
                float f2 = var4 - 12.0F - 2.0F;
                if (this.background.getValue() && this.blur.getValue()) {
                    Unnamed_Ddm.Inner_eb.blur(f1, f2, f, 12.0F, 1.0F, 4.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.2F));
                } else if (this.background.getValue()) {
                    Unnamed_Ddm.Inner_fn.rect(f1, f2, f, 12.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.4F), 4.0F);
                }

                Client.get().render2D().flushAll();
                float f3 = f1 + 3.5F;
                float f4 = f2 + 6.0F - 3.65F;

                for (int i = 0; i < arraylist.size(); i++) {
                    String s2 = (String)arraylist2.get(i);
                    String s3 = (String)arraylist1.get(i);
                    if (!s2.isEmpty()) {
                        font.draw(s2, f3, f4, 6.0F, ColorUtil.getColor(220));
                        f3 += font.getWidth(s2, 6.0F);
                    }

                    font.draw(s3, f3, f4, 6.0F, ColorUtil.client());
                    f3 += font.getWidth(s3, 6.0F) + 4.0F;
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        UseCooldowns.clear();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        UseCooldowns.tick(var1);
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.world != null && mc.player != null) {
            float f = var1.getPartialTicks();

            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player && playerentity.isAlive() && !UseCooldowns.of(playerentity.getUuid()).isEmpty()) {
                    Vector4d vector4d = MathUtil.getVector4D(playerentity, f);
                    if (!MathUtil.cantSee(vector4d)) {
                        float f1 = (float)((vector4d.x + vector4d.z) * 0.5);
                        float f2 = (float)vector4d.y - 14.0F;
                        this.render(var1.getDrawContext(), playerentity, f1, f2);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        UseCooldowns.debug = false;
    }

    @Override
    public void onEnable() {
        UseCooldowns.debug = this.debug.getValue();
    }
}
