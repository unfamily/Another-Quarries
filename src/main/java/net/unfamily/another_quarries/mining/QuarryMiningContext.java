package net.unfamily.another_quarries.mining;

import net.unfamily.another_quarries.block.entity.QuarryBlockEntity;
import org.jetbrains.annotations.Nullable;

/** Thread-local quarry currently ticking, used by mining filters. */
public final class QuarryMiningContext {
    private static final ThreadLocal<QuarryBlockEntity> ACTIVE = new ThreadLocal<>();

    private QuarryMiningContext() {}

    public static void activate(QuarryBlockEntity quarry) {
        ACTIVE.set(quarry);
    }

    public static void deactivate() {
        ACTIVE.remove();
    }

    public static @Nullable QuarryBlockEntity active() {
        return ACTIVE.get();
    }
}
