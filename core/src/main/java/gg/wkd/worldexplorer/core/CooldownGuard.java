package gg.wkd.worldexplorer.core;

import java.util.function.LongSupplier;

/**
 * Prevents accidental duplicate browser launches from rapid double-taps or key repeats.
 */
public final class CooldownGuard {
    private final long cooldownMs;
    private final LongSupplier clockMs;
    private long lastTriggerMs = Long.MIN_VALUE;

    public CooldownGuard(long cooldownMs) {
        this(cooldownMs, System::currentTimeMillis);
    }

    public CooldownGuard(long cooldownMs, LongSupplier clockMs) {
        this.cooldownMs = Math.max(0L, cooldownMs);
        this.clockMs = clockMs;
    }

    public boolean tryAcquire() {
        long now = clockMs.getAsLong();
        if (lastTriggerMs != Long.MIN_VALUE && (now - lastTriggerMs) < cooldownMs) {
            return false;
        }
        lastTriggerMs = now;
        return true;
    }

    public void reset() {
        lastTriggerMs = Long.MIN_VALUE;
    }
}
