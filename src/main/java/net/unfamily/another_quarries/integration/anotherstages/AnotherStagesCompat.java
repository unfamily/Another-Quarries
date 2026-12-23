package net.unfamily.another_quarries.integration.anotherstages;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.unfamily.another_quarries.block.entity.QuarryBlockEntity;
import net.unfamily.another_quarries.mining.QuarryMiningContext;
import net.unfamily.iskalib.stage.StageRegistry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Optional Another Stages bridge. When the mod is absent, mining is unchanged.
 * Without an owner, gated blocks stay (fail-closed).
 */
public final class AnotherStagesCompat {
    private static final String MOD_ID = "another_stages";
    private static final String HANDLER = "net.unfamily.anotherstages.block.StageBlockHandler";

    private static Boolean loaded;
    private static Method findActiveRule;
    private static boolean resolved;

    private AnotherStagesCompat() {}

    public static boolean isLoaded() {
        if (loaded == null) {
            loaded = ModList.get().isLoaded(MOD_ID);
        }
        return loaded;
    }

    /** True when the active quarry must skip this block because of a stage lock. */
    public static boolean isBlocked(Level level, BlockPos pos) {
        if (!isLoaded() || level.isClientSide()) {
            return false;
        }
        QuarryBlockEntity quarry = QuarryMiningContext.active();
        if (quarry == null) {
            return false;
        }
        resolve();
        if (findActiveRule == null) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        UUID owner = quarry.getOwnerPlayer();
        try {
            if (owner == null) {
                return findActiveRule.invoke(null, state, null, level) != null;
            }
            if (level instanceof ServerLevel serverLevel) {
                ServerPlayer online = serverLevel.getServer().getPlayerList().getPlayer(owner);
                if (online != null) {
                    return findActiveRule.invoke(null, state, online, level) != null;
                }
                Object unstagedLock = findActiveRule.invoke(null, state, null, level);
                if (unstagedLock == null) {
                    return false;
                }
                return stagesApplyOffline(unstagedLock, owner, serverLevel);
            }
            return findActiveRule.invoke(null, state, (Player) null, level) != null;
        } catch (ReflectiveOperationException ignored) {
            return true;
        }
    }

    private static void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            Class<?> handler = Class.forName(HANDLER);
            findActiveRule = handler.getMethod("findActiveRule", BlockState.class, Player.class, Level.class);
        } catch (ReflectiveOperationException ignored) {
            findActiveRule = null;
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean stagesApplyOffline(Object rule, UUID owner, ServerLevel level) throws ReflectiveOperationException {
        Field stagesField = rule.getClass().getField("stages");
        Field logicField = rule.getClass().getField("stagesLogic");
        List<Object> stages = (List<Object>) stagesField.get(rule);
        if (stages == null || stages.isEmpty()) {
            return true;
        }
        String logic = String.valueOf(logicField.get(rule));
        boolean and = !"OR".equalsIgnoreCase(logic);
        if (and) {
            for (Object condition : stages) {
                if (checkOffline(condition, owner, level) != conditionIs(condition)) {
                    return false;
                }
            }
            return true;
        }
        for (Object condition : stages) {
            if (checkOffline(condition, owner, level) == conditionIs(condition)) {
                return true;
            }
        }
        return false;
    }

    private static boolean conditionIs(Object condition) throws ReflectiveOperationException {
        return condition.getClass().getField("is").getBoolean(condition);
    }

    private static boolean checkOffline(Object condition, UUID owner, ServerLevel level) throws ReflectiveOperationException {
        String type = String.valueOf(condition.getClass().getField("stageType").get(condition));
        if (type == null || type.isBlank()) {
            type = "player";
        } else {
            type = type.trim().toLowerCase(Locale.ROOT);
        }
        if ("team_player".equals(type)) {
            type = "team";
        }
        String stage = String.valueOf(condition.getClass().getField("stage").get(condition));
        if (stage == null) {
            stage = "";
        } else {
            stage = stage.trim();
        }
        StageRegistry registry = StageRegistry.getInstance(level.getServer());
        return switch (type) {
            case "world" -> registry.hasWorldStage(stage);
            case "team" -> registry.hasPlayerTeamStage(owner, stage);
            default -> registry.hasPlayerStage(owner, stage);
        };
    }
}
