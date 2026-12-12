package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.UserBatchOperationType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.BatchOperationService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.rpc.RPCErrorType;

public final class AttackDungeonMonsterItemProcessor extends AbsCityBuffCoverProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemAttackDungeonMonster;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "use dungeon add attack count must 1");
        Assertion.isTrue(DungeonExplorerActivityManager.instance.isActive(), RPCErrorType.ErrorNoWorldBossActivity,
                "user=%d, gid=%d", userId, gid);
        BatchOperationService.instance.createUserBatchOperation(userId, UserBatchOperationType.DungeonAddAttackItemLog, level);
        try {
            RewardLog log = new RewardLog(gid, level, 1);
            log.setLogName("dungeon_attack");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add dungeon_attack error", e);
        }
        return super.doUse(userId, gid, level, count, params);
    }

}
