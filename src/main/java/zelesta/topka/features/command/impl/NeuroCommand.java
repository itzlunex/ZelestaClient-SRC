package zelesta.topka.features.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.features.module.impl.combat.aura.neuro.Fqwa;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroDummy;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroManager;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroRecorder;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroTrainer;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class NeuroCommand extends Command {
    private static final List<String> LIST = List.of("dummy", "record", "stop", "train", "cancel", "status");

    public NeuroCommand() {
        super("neuro", "/neuro <dummy|record|stop|train|cancel|status>", "Records your fights and trains the Neuro aura rotation on them");
        ClientCommandRegistrationCallback.EVENT
            .register(
                (ClientCommandRegistrationCallback)(var1, var2) -> {
                    LiteralArgumentBuilder literalargumentbuilder = (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("neuro")
                            .requires(var0 -> Client.get().commandManager().isCommandsEnabled()))
                        .executes(var1x -> this.priv_obg(""));

                    for (String s : LIST) {
                        literalargumentbuilder.then(ClientCommandManager.literal(s).executes(var2x -> this.priv_obg(s)));
                    }

                    var1.register(literalargumentbuilder);
                }
            );
    }

    @Override
    public void execute(String[] var1) {
        this.priv_obg(var1.length == 0 ? "" : var1[0].toLowerCase(Locale.ROOT));
    }

    @Override
    public List<String> getSuggestions(String var1) {
        return LIST.stream().filter(var1xx -> var1xx.startsWith(var1.toLowerCase(Locale.ROOT))).toList();
    }

    private void priv_pbg() {
        if (!NeuroRecorder.isRecording()) {
            ChatUtil.addChatMessage("§cNeuro: not recording");
        } else {
            boolean flag = NeuroRecorder.isPracticing();

            try {
                int i = NeuroRecorder.frameCount();
                int j = NeuroRecorder.stop();
                if (j < 600) {
                    ChatUtil.addChatMessage(
                        String.format(
                            Locale.ROOT,
                            "§cNeuro: recording not saved, only %.0f s of combat. Fight for at least 30 s (%s)",
                            (float)i / 20.0F,
                            flag ? "stay near the dummy" : "stay in combat with a player"
                        )
                    );
                    return;
                }

                NeuroManager.DatasetInfo neuromanager$datasetinfo = NeuroManager.datasetInfo();
                boolean flag1 = flag && neuromanager$datasetinfo.frames() >= 1200;
                Locale locale = Locale.ROOT;
                Object[] aobject = new Object[]{
                    j,
                    priv_ybg(j),
                    NeuroRecorder.attackCount(),
                    NeuroRecorder.fightCount(),
                    neuromanager$datasetinfo.records(),
                    priv_ybg(neuromanager$datasetinfo.frames()),
                    null
                };
                String s2;
                if (flag1) {
                    s2 = "";
                } else {
                    String s = priv_aabg(neuromanager$datasetinfo.frames(), flag);
                    s2 = " " + s;
                }

                aobject[6] = s2;
                ChatUtil.addChatMessage(
                    String.format(locale, "§aNeuro: saved %d frames (%.1f min, %d hits, %d fights) §7(%d records, %.1f min total).%s", aobject)
                );
                if (flag1) {
                    this.priv_lbg(neuromanager$datasetinfo);
                }
            } catch (IOException var10) {
                String s1 = var10.getMessage();
                ChatUtil.addChatMessage("§cNeuro: could not save record: " + s1);
            }
        }
    }

    private void priv_wbg() {
        if (NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: training already running");
        } else {
            NeuroDummy neurodummy = NeuroDummy.get();
            if (neurodummy != null) {
                if (NeuroRecorder.isRecording()) {
                    ChatUtil.addChatMessage("§cNeuro: recording is already running. Use §f/neuro stop§c first");
                } else {
                    NeuroRecorder.start(neurodummy);
                    ChatUtil.addChatMessage("§aNeuro: recording dummy practice§7. Chase and hit the dummy. Use §f/neuro stop§7 to save and begin training");
                }
            } else {
                NeuroManager.DatasetInfo neuromanager$datasetinfo;
                try {
                    neuromanager$datasetinfo = NeuroManager.datasetInfo();
                } catch (IOException var5) {
                    String s = var5.getMessage();
                    ChatUtil.addChatMessage("§cNeuro: could not read records: " + s);
                    return;
                }

                this.priv_lbg(neuromanager$datasetinfo);
            }
        }
    }

    private void priv_mbg() {
        if (!NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: no training is running");
        } else {
            NeuroManager.cancelTraining();
            ChatUtil.addChatMessage("§eNeuro: cancelling training after the current epoch");
        }
    }

    private void priv_nbg() {
        NeuroManager.DatasetInfo neuromanager$datasetinfo;
        try {
            neuromanager$datasetinfo = NeuroManager.datasetInfo();
        } catch (IOException var4) {
            String s = var4.getMessage();
            ChatUtil.addChatMessage("§cNeuro: could not read records: " + s);
            return;
        }

        Fqwa fqwa = NeuroManager.brain();
        if (fqwa == null) {
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§fNeuro: §a%d§7 recorded fights (%.1f min), recording: %s.",
                    neuromanager$datasetinfo.records(),
                    priv_ybg(neuromanager$datasetinfo.frames()),
                    NeuroRecorder.isRecording() ? "§ain progress" : "§coff"
                )
            );
            ChatUtil.addChatMessage("§cBrain is not trained yet. Type §f.neuro train§c to start.");
        } else {
            Fqwa.Xrm fqwa$xrm = fqwa.meta();
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§fNeuro: §a%d§7 recorded fights (%.1f min), recording: %s.",
                    neuromanager$datasetinfo.records(),
                    priv_ybg(neuromanager$datasetinfo.frames()),
                    NeuroRecorder.isRecording() ? "§ain progress" : "§coff"
                )
            );
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§7Generation §f#%d§7, fit §a%.1f%%§7, step error §a%.2f°§7, hit timing §a%.0f%%§7, on target §a%.0f%%§7 (you %.0f%%).",
                    fqwa$xrm.generation(),
                    fqwa$xrm.fit() * 100.0F,
                    fqwa$xrm.error(),
                    fqwa$xrm.timingAccuracy() * 100.0F,
                    fqwa$xrm.onTarget() * 100.0F,
                    fqwa$xrm.humanOnTarget() * 100.0F
                )
            );
        }
    }

    private static float priv_ybg(int var0) {
        return (float)var0 / 1200.0F;
    }

    private void priv_lbg(NeuroManager.DatasetInfo var1) {
        if (NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: training already running");
        } else if (var1.frames() < 1200) {
            ChatUtil.addChatMessage(
                String.format(
                    "§cNeuro: training is locked until %d min of combat are recorded, you have %.1f min. Record %.1f more min (each §f.neuro stop§c saves a part, §f.neuro record§c continues)",
                    1,
                    priv_ybg(var1.frames()),
                    priv_ybg(1200 - var1.frames())
                )
            );
        } else {
            NeuroTrainer.Mode neurotrainer$mode = NeuroTrainer.Mode.forFrames(var1.frames());
            NeuroManager.trainAsync(new NeuroTrainer.Data_sf(neurotrainer$mode));
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§aNeuro: training started§7 on all %d records (%.1f min), up to %d min, stops early once it stops improving. Progress is in the notifications HUD, §f.neuro cancel§7 aborts",
                    var1.records(),
                    priv_ybg(var1.frames()),
                    neurotrainer$mode.minutes
                )
            );
        }
    }

    private static String priv_aabg(int var0, boolean var1) {
        return var0 >= 1200
            ? "Training is unlocked, run §f/neuro train"
            : String.format(
                Locale.ROOT, "Training unlocks after %.1f more min, §f%s§7 continues", priv_ybg(1200 - var0), var1 ? "/neuro train" : ".neuro record"
            );
    }

    private int priv_obg(String var1) {
        switch (var1) {
            case "dummy":
                this.priv_gbg();
                break;
            case "record":
                this.priv_fbg();
                break;
            case "stop":
                this.priv_pbg();
                break;
            case "train":
                this.priv_wbg();
                break;
            case "cancel":
                this.priv_mbg();
                break;
            case "status":
                this.priv_nbg();
                break;
            default:
                String s = this.getUsage();
                ChatUtil.addChatMessage("§7Usage: §f" + s);
        }

        return 1;
    }

    private void priv_gbg() {
        if (NeuroDummy.get() != null) {
            if (NeuroRecorder.isPracticing()) {
                this.priv_pbg();
            }

            NeuroDummy.remove();
            ChatUtil.addChatMessage("§7Neuro: practice dummy removed");
        } else if (NeuroDummy.spawn()) {
            ChatUtil.addChatMessage("§aNeuro: practice dummy spawned§7. Use §f/neuro train§7 to record your practice");
        } else {
            ChatUtil.addChatMessage("§cNeuro: stand in a clear spot in the world to spawn the dummy");
        }
    }

    private void priv_fbg() {
        if (NeuroRecorder.isRecording()) {
            int j = NeuroRecorder.frameCount();
            ChatUtil.addChatMessage("§cNeuro: already recording (" + j + " frames)");
        } else {
            int i = NeuroRecorder.start();
            ChatUtil.addChatMessage(
                "§aNeuro: recording§7. "
                    + i
                    + " combat modules are paused until §f.neuro stop§7. Fight real players yourself: jump, strafe, crit, use mace and axe vs shields the way you want the rotation to play"
            );
        }
    }
}
