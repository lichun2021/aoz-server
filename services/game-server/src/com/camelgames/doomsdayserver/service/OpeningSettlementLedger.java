package com.camelgames.doomsdayserver.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.storage.mysql.JdbcDBTool;

/**
 * Durable game-DB settlement idempotency and cross-DB stage recovery ledger (V032).
 * All operations require an active local game-DB transaction so delivery records commit
 * or roll back atomically with local mail persistence.
 */
public final class OpeningSettlementLedger {

    public static final int ACT_ALLIANCE_BOSS = 1011;
    public static final int ACT_SUPER_CYCLE = 1087;

    private OpeningSettlementLedger() {
    }

    public static JdbcTemplate activeGameJdbc() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        if (dbTool == null || dbTool.getJdbcTemplate() == null
                || !TransactionSynchronizationManager.hasResource(dbTool.getJdbcTemplate().getDataSource())) {
            throw new IllegalStateException("Settlement ledger requires an active game DB transaction");
        }
        return dbTool.getJdbcTemplate();
    }

    /**
     * Atomically claims a unique delivery slot (activity_type, period_id, recipient_id, reward_kind, tier)
     * in the active game-DB transaction. Returns true only when this call inserted the slot.
     */
    public static boolean claimDelivery(int activityType, long periodId, long recipientId, String rewardKind, int tier) {
        int inserted = activeGameJdbc().update(
                "INSERT IGNORE INTO opening_settlement_delivery(activity_type, period_id, recipient_id, reward_kind, tier) VALUES(?,?,?,?,?)",
                new Object[] { activityType, periodId, recipientId, rewardKind, tier });
        return inserted == 1;
    }

    /**
     * Acquires an InnoDB row lock on (activity_type, period_id, stage_kind) in the active game-DB transaction
     * and returns whether local game-DB delivery for this stage was already durably committed.
     */
    public static boolean lockStageAndIsGameCommitted(int activityType, long periodId, String stageKind) {
        JdbcTemplate jdbc = activeGameJdbc();
        jdbc.update(
                "INSERT IGNORE INTO opening_settlement_stage(activity_type, period_id, stage_kind, game_committed) VALUES(?,?,?,0)",
                new Object[] { activityType, periodId, stageKind });
        int committed = jdbc.queryForInt(
                "SELECT game_committed FROM opening_settlement_stage WHERE activity_type=? AND period_id=? AND stage_kind=? FOR UPDATE",
                new Object[] { activityType, periodId, stageKind });
        return committed != 0;
    }

    /**
     * Marks a locked settlement stage as durably delivered inside the active game-DB transaction.
     */
    public static void markStageGameCommitted(int activityType, long periodId, String stageKind) {
        int updated = activeGameJdbc().update(
                "UPDATE opening_settlement_stage SET game_committed=1 WHERE activity_type=? AND period_id=? AND stage_kind=?",
                new Object[] { activityType, periodId, stageKind });
        if (updated != 1) {
            throw new IllegalStateException("Missing settlement stage row: " + activityType + "/" + periodId + "/" + stageKind);
        }
    }
}
