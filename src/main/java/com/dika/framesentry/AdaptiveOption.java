package com.dika.framesentry;

import java.util.Objects;
import java.util.function.BiFunction;
import net.minecraft.client.option.SimpleOption;

final class AdaptiveOption<T> {
    private final SimpleOption<T> option;
    private final boolean enabled;
    private final BiFunction<T, T, T> reduce;
    private final BiFunction<T, T, T> recover;
    private T baseline;
    private T lastApplied;

    AdaptiveOption(SimpleOption<T> option, boolean enabled,
                   BiFunction<T, T, T> reduce, BiFunction<T, T, T> recover) {
        this.option = option;
        this.enabled = enabled;
        this.reduce = reduce;
        this.recover = recover;
    }

    void begin() {
        baseline = option.getValue();
        lastApplied = baseline;
    }

    void observeManualChange() {
        T current = option.getValue();
        if (!Objects.equals(current, lastApplied)) {
            baseline = current;
            lastApplied = current;
        }
    }

    boolean reduceQuality() {
        if (!enabled) return false;
        T current = option.getValue();
        return setIfChanged(reduce.apply(current, baseline));
    }

    boolean recoverQuality() {
        if (!enabled) return false;
        T current = option.getValue();
        return setIfChanged(recover.apply(current, baseline));
    }

    boolean restoreBaseline() {
        if (baseline == null || lastApplied == null) return false;
        T current = option.getValue();
        if (!Objects.equals(current, lastApplied)) return false;
        return setIfChanged(baseline);
    }

    private boolean setIfChanged(T next) {
        T current = option.getValue();
        if (Objects.equals(current, next)) {
            lastApplied = current;
            return false;
        }
        option.setValue(next);
        lastApplied = next;
        return true;
    }
}
