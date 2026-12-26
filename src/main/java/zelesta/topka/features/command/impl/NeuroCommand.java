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
    private static final List<String> LIST_5 = List.of("dummy", "record", "stop", "train", "cancel", "status");

    public NeuroCommand() {
        super("neuro", "/neuro <dummy|record|stop|train|cancel|status>", "Records your fights and trains the Neuro aura rotation on them");
        ClientCommandRegistrationCallback.EVENT
            .register(
                (ClientCommandRegistrationCallback)(commandDispatcher, commandRegistryAccess) -> {
                    LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("neuro")
                            .requires(fabricClientCommandSource -> Client.get().commandManager().isCommandsEnabled()))
                        .executes(commandContext -> this.execute(""));

                    for (String s : LIST_5) {
                        literalArgumentBuilder.then(ClientCommandManager.literal(s).executes(commandContext -> this.execute(s)));
                    }

                    commandDispatcher.register(literalArgumentBuilder);
                }
            );
    }

    @Override
    public void execute(String[] texts) {
        this.execute(texts.length == 0 ? "" : texts[0].toLowerCase(Locale.ROOT));
    }

    @Override
    public List<String> getSuggestions(String text) {
        return LIST_5.stream().filter(text2 -> text2.startsWith(text.toLowerCase(Locale.ROOT))).toList();
    }

    private void stopRecording() {
        if (!NeuroRecorder.isRecording()) {
            ChatUtil.addChatMessage("§cNeuro: not recording");
        } else {
            boolean isPracticing = NeuroRecorder.isPracticing();

            try {
                int frameCount = NeuroRecorder.frameCount();
                int stop = NeuroRecorder.stop();
                if (stop < 600) {
                    ChatUtil.addChatMessage(
                        String.format(
                            Locale.ROOT,
                            "§cNeuro: recording not saved, only %.0f s of combat. Fight for at least 30 s (%s)",
                            (float)frameCount / 20.0F,
                            isPracticing ? "stay near the dummy" : "stay in combat with a player"
                        )
                    );
                    return;
                }

                NeuroManager.DatasetInfo datasetInfo = NeuroManager.datasetInfo();
                boolean flag1 = isPracticing && datasetInfo.frames() >= 1200;
                Locale root = Locale.ROOT;
                Object[] objects = new Object[]{
                    stop,
                    toMinutes(stop),
                    NeuroRecorder.attackCount(),
                    NeuroRecorder.fightCount(),
                    datasetInfo.records(),
                    toMinutes(datasetInfo.frames()),
                    null
                };
                String s2;
                if (flag1) {
                    s2 = "";
                } else {
                    String s = trainingProgressText(datasetInfo.frames(), isPracticing);
                    s2 = " " + s;
                }

                objects[6] = s2;
                ChatUtil.addChatMessage(
                    String.format(root, "§aNeuro: saved %d frames (%.1f min, %d hits, %d fights) §7(%d records, %.1f min total).%s", objects)
                );
                if (flag1) {
                    this.startTraining(datasetInfo);
                }
            } catch (IOException ioException) {
                String message = ioException.getMessage();
                ChatUtil.addChatMessage("§cNeuro: could not save record: " + message);
            }
        }
    }

    private void resumeTraining() {
        if (NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: training already running");
        } else {
            NeuroDummy player = NeuroDummy.get();
            if (player != null) {
                if (NeuroRecorder.isRecording()) {
                    ChatUtil.addChatMessage("§cNeuro: recording is already running. Use §f/neuro stop§c first");
                } else {
                    NeuroRecorder.start(player);
                    ChatUtil.addChatMessage("§aNeuro: recording dummy practice§7. Chase and hit the dummy. Use §f/neuro stop§7 to save and begin training");
                }
            } else {
                NeuroManager.DatasetInfo datasetInfo;
                try {
                    datasetInfo = NeuroManager.datasetInfo();
                } catch (IOException ioException) {
                    String message = ioException.getMessage();
                    ChatUtil.addChatMessage("§cNeuro: could not read records: " + message);
                    return;
                }

                this.startTraining(datasetInfo);
            }
        }
    }

    private void cancelTraining() {
        if (!NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: no training is running");
        } else {
            NeuroManager.cancelTraining();
            ChatUtil.addChatMessage("§eNeuro: cancelling training after the current epoch");
        }
    }

    private void showStatus() {
        NeuroManager.DatasetInfo datasetInfo;
        try {
            datasetInfo = NeuroManager.datasetInfo();
        } catch (IOException ioException) {
            String message = ioException.getMessage();
            ChatUtil.addChatMessage("§cNeuro: could not read records: " + message);
            return;
        }

        Fqwa brain = NeuroManager.brain();
        if (brain == null) {
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§fNeuro: §a%d§7 recorded fights (%.1f min), recording: %s.",
                    datasetInfo.records(),
                    toMinutes(datasetInfo.frames()),
                    NeuroRecorder.isRecording() ? "§ain progress" : "§coff"
                )
            );
            ChatUtil.addChatMessage("§cBrain is not trained yet. Type §f.neuro train§c to start.");
        } else {
            Fqwa.Xrm xrm = brain.meta();
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§fNeuro: §a%d§7 recorded fights (%.1f min), recording: %s.",
                    datasetInfo.records(),
                    toMinutes(datasetInfo.frames()),
                    NeuroRecorder.isRecording() ? "§ain progress" : "§coff"
                )
            );
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§7Generation §f#%d§7, fit §a%.1f%%§7, step error §a%.2f°§7, hit timing §a%.0f%%§7, on target §a%.0f%%§7 (you %.0f%%).",
                    xrm.generation(),
                    xrm.fit() * 100.0F,
                    xrm.error(),
                    xrm.timingAccuracy() * 100.0F,
                    xrm.onTarget() * 100.0F,
                    xrm.humanOnTarget() * 100.0F
                )
            );
        }
    }

    private static float toMinutes(int stop) {
        return (float)stop / 1200.0F;
    }

    private void startTraining(NeuroManager.DatasetInfo datasetInfo) {
        if (NeuroManager.isTraining()) {
            ChatUtil.addChatMessage("§cNeuro: training already running");
        } else if (datasetInfo.frames() < 1200) {
            ChatUtil.addChatMessage(
                String.format(
                    "§cNeuro: training is locked until %d min of combat are recorded, you have %.1f min. Record %.1f more min (each §f.neuro stop§c saves a part, §f.neuro record§c continues)",
                    1,
                    toMinutes(datasetInfo.frames()),
                    toMinutes(1200 - datasetInfo.frames())
                )
            );
        } else {
            NeuroTrainer.Mode mode = NeuroTrainer.Mode.forFrames(datasetInfo.frames());
            NeuroManager.trainAsync(new NeuroTrainer.Data_sf(mode));
            ChatUtil.addChatMessage(
                String.format(
                    Locale.ROOT,
                    "§aNeuro: training started§7 on all %d records (%.1f min), up to %d min, stops early once it stops improving. Progress is in the notifications HUD, §f.neuro cancel§7 aborts",
                    datasetInfo.records(),
                    toMinutes(datasetInfo.frames()),
                    mode.minutes
                )
            );
        }
    }

    private static String trainingProgressText(int var0, boolean isPracticing) {
        return var0 >= 1200
            ? "Training is unlocked, run §f/neuro train"
            : String.format(
                Locale.ROOT, "Training unlocks after %.1f more min, §f%s§7 continues", toMinutes(1200 - var0), isPracticing ? "/neuro train" : ".neuro record"
            );
    }

    private int execute(String text) {
        switch (text) {
            case "dummy":
                this.toggleDummy();
                break;
            case "record":
                this.startRecording();
                break;
            case "stop":
                this.stopRecording();
                break;
            case "train":
                this.resumeTraining();
                break;
            case "cancel":
                this.cancelTraining();
                break;
            case "status":
                this.showStatus();
                break;
            default:
                String usage = this.getUsage();
                ChatUtil.addChatMessage("§7Usage: §f" + usage);
        }

        return 1;
    }

    private void toggleDummy() {
        if (NeuroDummy.get() != null) {
            if (NeuroRecorder.isPracticing()) {
                this.stopRecording();
            }

            NeuroDummy.remove();
            ChatUtil.addChatMessage("§7Neuro: practice dummy removed");
        } else if (NeuroDummy.spawn()) {
            ChatUtil.addChatMessage("§aNeuro: practice dummy spawned§7. Use §f/neuro train§7 to record your practice");
        } else {
            ChatUtil.addChatMessage("§cNeuro: stand in a clear spot in the world to spawn the dummy");
        }
    }

    private void startRecording() {
        if (NeuroRecorder.isRecording()) {
            int frameCount = NeuroRecorder.frameCount();
            ChatUtil.addChatMessage("§cNeuro: already recording (" + frameCount + " frames)");
        } else {
            int start = NeuroRecorder.start();
            ChatUtil.addChatMessage(
                "§aNeuro: recording§7. "
                    + start
                    + " combat modules are paused until §f.neuro stop§7. Fight real players yourself: jump, strafe, crit, use mace and axe vs shields the way you want the rotation to play"
            );
        }
    }
}
