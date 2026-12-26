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
            this.scriptSteps.forEach(scriptStep -> {
                if (this.currentStepIndex < this.scriptSteps.size()) {
                    Script.ScriptStep scriptStep2 = this.scriptSteps.get(this.currentStepIndex);
                    if (scriptStep2.condition().getAsBoolean() && this.time.finished((double)scriptStep2.delay())) {
                        scriptStep2.action().perform();
                        this.currentStepIndex++;
                        this.resetTime();
                        if (this.loopStrategy.shouldLoop(this.currentStepIndex, this.scriptSteps.size())) {
                            this.resetStepIndex();
                            this.loopStrategy.onLoop();
                        }
                    }
                }
            });
            this.scriptTickSteps.forEach(scriptTickStep -> {
                if (this.currentTickStepIndex < this.scriptTickSteps.size()) {
                    Script.ScriptTickStep scriptTickStep2 = this.scriptTickSteps.get(this.currentTickStepIndex);
                    if (scriptTickStep2.condition().getAsBoolean() && scriptTickStep2.ticks() <= 0) {
                        scriptTickStep2.action().perform();
                        this.currentTickStepIndex++;
                        this.resetTime();
                        if (this.loopStrategy.shouldLoop(this.currentTickStepIndex, this.scriptTickSteps.size())) {
                            this.resetStepIndex();
                            this.loopStrategy.onLoop();
                        }
                    }

                    scriptTickStep2.decrementTicks();
                }
            });
            this.currentStepIndex = Math.min(this.currentStepIndex, this.scriptSteps.size());
            this.currentTickStepIndex = Math.min(this.currentTickStepIndex, this.scriptTickSteps.size());
        }
    }

    public void setInterrupt(boolean interrupt) {
        this.interrupt = interrupt;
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

    public Script setLoopStrategy(Script.LoopStrategy loopStrategy) {
        this.loopStrategy = loopStrategy;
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

    public Script addTickStep(int ticks, UiAction action, int priority) {
        return this.addTickStep(ticks, action, () -> true, priority);
    }

    public Script addTickStep(int ticks, UiAction action, BooleanSupplier condition) {
        return this.addTickStep(ticks, action, condition, 0);
    }

    public Script addTickStep(int ticks, UiAction action, BooleanSupplier condition, int priority) {
        this.scriptTickSteps.add(new Script.ScriptTickStep(ticks, action, condition, priority));
        Collections.sort(this.scriptTickSteps);
        return this;
    }

    public Script addTickStep(int ticks, UiAction action) {
        return this.addTickStep(ticks, action, () -> true, 0);
    }

    public void resetStepIndex() {
        this.currentStepIndex = 0;
        this.currentTickStepIndex = 0;
    }

    public int getCurrentStepIndex() {
        return this.currentStepIndex;
    }

    public void setCurrentStepIndex(int currentStepIndex) {
        this.currentStepIndex = currentStepIndex;
    }

    public void setCurrentTickStepIndex(int currentTickStepIndex) {
        this.currentTickStepIndex = currentTickStepIndex;
    }

    public int getCurrentTickStepIndex() {
        return this.currentTickStepIndex;
    }

    public void resetTime() {
        this.time.reset();
    }

    public Script addStep(int delay, UiAction action, BooleanSupplier condition) {
        return this.addStep(delay, action, condition, 0);
    }

    public Script addStep(int delay, UiAction action) {
        return this.addStep(delay, action, () -> true, 0);
    }

    public Script addStep(int delay, UiAction action, BooleanSupplier condition, int priority) {
        this.scriptSteps.add(new Script.ScriptStep(delay, action, condition, priority));
        Collections.sort(this.scriptSteps);
        return this;
    }

    public Script addStep(int delay, UiAction action, int priority) {
        return this.addStep(delay, action, () -> true, priority);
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
        public boolean shouldLoop(int currentTickStepIndex, int scriptTickStepCount) {
            return currentTickStepIndex >= scriptTickStepCount && this.intValue2 < this.intValue;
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
        public boolean shouldLoop(int currentTickStepIndex, int scriptTickStepCount) {
            return currentTickStepIndex >= scriptTickStepCount;
        }

        @Override
        public boolean isFinished() {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface LoopStrategy {
        void onLoop();

        boolean shouldLoop(int currentTickStepIndex, int scriptTickStepCount);

        boolean isFinished();
    }

    @Environment(EnvType.CLIENT)
    public static final class ScriptStep implements Comparable<Script.ScriptStep> {
        private int delay;
        private UiAction action;
        private BooleanSupplier condition;
        private int priority;

        public ScriptStep(int delay, UiAction action, BooleanSupplier condition, int priority) {
            this.delay = delay;
            this.action = action;
            this.condition = condition;
            this.priority = priority;
        }

        public Script.ScriptStep priority(int priority) {
            this.priority = priority;
            return this;
        }

        public int priority() {
            return this.priority;
        }

        public int compareTo(Script.ScriptStep scriptStep) {
            return Integer.compare(scriptStep.priority(), this.priority());
        }

        public Script.ScriptStep action(UiAction action) {
            this.action = action;
            return this;
        }

        public UiAction action() {
            return this.action;
        }

        public Script.ScriptStep delay(int delay) {
            this.delay = delay;
            return this;
        }

        public int delay() {
            return this.delay;
        }

        public Script.ScriptStep condition(BooleanSupplier condition) {
            this.condition = condition;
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

        public ScriptTickStep(int ticks, UiAction action, BooleanSupplier condition, int priority) {
            this.ticks = ticks;
            this.action = action;
            this.condition = condition;
            this.priority = priority;
        }

        public int priority() {
            return this.priority;
        }

        public Script.ScriptTickStep priority(int priority) {
            this.priority = priority;
            return this;
        }

        public int compareTo(Script.ScriptTickStep scriptTickStep) {
            return Integer.compare(scriptTickStep.priority(), this.priority());
        }

        public Script.ScriptTickStep action(UiAction action) {
            this.action = action;
            return this;
        }

        public UiAction action() {
            return this.action;
        }

        public Script.ScriptTickStep condition(BooleanSupplier condition) {
            this.condition = condition;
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

        public Script.ScriptTickStep ticks(int ticks) {
            this.ticks = ticks;
            return this;
        }
    }
}
