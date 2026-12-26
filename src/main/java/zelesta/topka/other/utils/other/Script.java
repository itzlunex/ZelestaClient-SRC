package zelesta.topka.other.utils.other;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.gui.UiAction;

@Environment(EnvType.CLIENT)
public class Script {
    private final StartTimer time = new StartTimer();
    private final List<Script.ScriptStep> scriptSteps = Lists.newCopyOnWriteArrayList();
    private final List<Script.ScriptTickStep> scriptTickSteps = Lists.newCopyOnWriteArrayList();
    private int currentStepIndex;
    private int currentTickStepIndex;
    private boolean interrupt;
    private Script.LoopStrategy loopStrategy = new Script.Inner_kz(1);

    public Script() {
        this.cleanup();
    }

    public void update() {
        if ((!this.scriptSteps.isEmpty() || !this.scriptTickSteps.isEmpty()) && !this.interrupt) {
            this.scriptSteps.forEach(var1 -> {
                if (this.currentStepIndex < this.scriptSteps.size()) {
                    Script.ScriptStep script$scriptstep = this.scriptSteps.get(this.currentStepIndex);
                    if (script$scriptstep.condition().getAsBoolean() && this.time.finished((double)script$scriptstep.delay())) {
                        script$scriptstep.action().perform();
                        this.currentStepIndex++;
                        this.resetTime();
                        if (this.loopStrategy.shouldLoop(this.currentStepIndex, this.scriptSteps.size())) {
                            this.resetStepIndex();
                            this.loopStrategy.onLoop();
                        }
                    }
                }
            });
            this.scriptTickSteps.forEach(var1 -> {
                if (this.currentTickStepIndex < this.scriptTickSteps.size()) {
                    Script.ScriptTickStep script$scripttickstep = this.scriptTickSteps.get(this.currentTickStepIndex);
                    if (script$scripttickstep.condition().getAsBoolean() && script$scripttickstep.ticks() <= 0) {
                        script$scripttickstep.action().perform();
                        this.currentTickStepIndex++;
                        this.resetTime();
                        if (this.loopStrategy.shouldLoop(this.currentTickStepIndex, this.scriptTickSteps.size())) {
                            this.resetStepIndex();
                            this.loopStrategy.onLoop();
                        }
                    }

                    script$scripttickstep.decrementTicks();
                }
            });
            this.currentStepIndex = Math.min(this.currentStepIndex, this.scriptSteps.size());
            this.currentTickStepIndex = Math.min(this.currentTickStepIndex, this.scriptTickSteps.size());
        }
    }

    public void setInterrupt(boolean var1) {
        this.interrupt = var1;
    }

    public Script cleanup() {
        this.scriptSteps.clear();
        this.scriptTickSteps.clear();
        this.resetTime();
        this.resetStepIndex();
        return this;
    }

    public StartTimer getTime() {
        return this.time;
    }

    public Script.LoopStrategy getLoopStrategy() {
        return this.loopStrategy;
    }

    public Script setLoopStrategy(Script.LoopStrategy var1) {
        this.loopStrategy = var1;
        return this;
    }

    public List<Script.ScriptStep> getScriptSteps() {
        return this.scriptSteps;
    }

    public boolean isInterrupt() {
        return this.interrupt;
    }

    public List<Script.ScriptTickStep> getScriptTickSteps() {
        return this.scriptTickSteps;
    }

    public Script addTickStep(int var1, UiAction var2, int var3) {
        return this.addTickStep(var1, var2, () -> true, var3);
    }

    public Script addTickStep(int var1, UiAction var2, BooleanSupplier var3) {
        return this.addTickStep(var1, var2, var3, 0);
    }

    public Script addTickStep(int var1, UiAction var2, BooleanSupplier var3, int var4) {
        this.scriptTickSteps.add(new Script.ScriptTickStep(var1, var2, var3, var4));
        Collections.sort(this.scriptTickSteps);
        return this;
    }

    public Script addTickStep(int var1, UiAction var2) {
        return this.addTickStep(var1, var2, () -> true, 0);
    }

    public void resetStepIndex() {
        this.currentStepIndex = 0;
        this.currentTickStepIndex = 0;
    }

    public int getCurrentStepIndex() {
        return this.currentStepIndex;
    }

    public void setCurrentStepIndex(int var1) {
        this.currentStepIndex = var1;
    }

    public void setCurrentTickStepIndex(int var1) {
        this.currentTickStepIndex = var1;
    }

    public int getCurrentTickStepIndex() {
        return this.currentTickStepIndex;
    }

    public void resetTime() {
        this.time.reset();
    }

    public Script addStep(int var1, UiAction var2, BooleanSupplier var3) {
        return this.addStep(var1, var2, var3, 0);
    }

    public Script addStep(int var1, UiAction var2) {
        return this.addStep(var1, var2, () -> true, 0);
    }

    public Script addStep(int var1, UiAction var2, BooleanSupplier var3, int var4) {
        this.scriptSteps.add(new Script.ScriptStep(var1, var2, var3, var4));
        Collections.sort(this.scriptSteps);
        return this;
    }

    public Script addStep(int var1, UiAction var2, int var3) {
        return this.addStep(var1, var2, () -> true, var3);
    }

    public boolean isFinished() {
        return this.currentStepIndex >= this.scriptSteps.size()
            && this.currentTickStepIndex >= this.scriptTickSteps.size()
            && !this.interrupt
            && this.loopStrategy.isFinished();
    }

    @Environment(EnvType.CLIENT)
    public static class Inner_kz implements Script.LoopStrategy {
        private final int intValue;
        private int intValue2;

        public Inner_kz(int var1) {
            this.intValue = var1 - 1;
        }

        @Override
        public void onLoop() {
            this.intValue2++;
        }

        @Override
        public boolean shouldLoop(int var1, int var2) {
            return var1 >= var2 && this.intValue2 < this.intValue;
        }

        @Override
        public boolean isFinished() {
            return this.intValue2 >= this.intValue;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Inner_mx implements Script.LoopStrategy {
        @Override
        public void onLoop() {
        }

        @Override
        public boolean shouldLoop(int var1, int var2) {
            return var1 >= var2;
        }

        @Override
        public boolean isFinished() {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface LoopStrategy {
        void onLoop();

        boolean shouldLoop(int var1, int var2);

        boolean isFinished();
    }

    @Environment(EnvType.CLIENT)
    public static final class ScriptStep implements Comparable<Script.ScriptStep> {
        private int delay;
        private UiAction action;
        private BooleanSupplier condition;
        private int priority;

        public ScriptStep(int var1, UiAction var2, BooleanSupplier var3, int var4) {
            this.delay = var1;
            this.action = var2;
            this.condition = var3;
            this.priority = var4;
        }

        public Script.ScriptStep priority(int var1) {
            this.priority = var1;
            return this;
        }

        public int priority() {
            return this.priority;
        }

        public int compareTo(Script.ScriptStep var1) {
            return Integer.compare(var1.priority(), this.priority());
        }

        public Script.ScriptStep action(UiAction var1) {
            this.action = var1;
            return this;
        }

        public UiAction action() {
            return this.action;
        }

        public Script.ScriptStep delay(int var1) {
            this.delay = var1;
            return this;
        }

        public int delay() {
            return this.delay;
        }

        public Script.ScriptStep condition(BooleanSupplier var1) {
            this.condition = var1;
            return this;
        }

        public BooleanSupplier condition() {
            return this.condition;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class ScriptTickStep implements Comparable<Script.ScriptTickStep> {
        private int ticks;
        private UiAction action;
        private BooleanSupplier condition;
        private int priority;

        public ScriptTickStep(int var1, UiAction var2, BooleanSupplier var3, int var4) {
            this.ticks = var1;
            this.action = var2;
            this.condition = var3;
            this.priority = var4;
        }

        public int priority() {
            return this.priority;
        }

        public Script.ScriptTickStep priority(int var1) {
            this.priority = var1;
            return this;
        }

        public int compareTo(Script.ScriptTickStep var1) {
            return Integer.compare(var1.priority(), this.priority());
        }

        public Script.ScriptTickStep action(UiAction var1) {
            this.action = var1;
            return this;
        }

        public UiAction action() {
            return this.action;
        }

        public Script.ScriptTickStep condition(BooleanSupplier var1) {
            this.condition = var1;
            return this;
        }

        public BooleanSupplier condition() {
            return this.condition;
        }

        public void decrementTicks() {
            this.ticks--;
        }

        public int ticks() {
            return this.ticks;
        }

        public Script.ScriptTickStep ticks(int var1) {
            this.ticks = var1;
            return this;
        }
    }
}
