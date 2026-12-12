package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.UserBatchOperationType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.BatchOperationService;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.rpc.RPCErrorType;

public final class AttackWorldBossItemProcessor extends AbsCityBuffCoverProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemAttackWorldBoss;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "use attackWorldBossItem count must 1");
        Assertion.isTrue(WorldBossActivityManager.instance.isActive() || WorldBossNewActivityManager.instance.isActive(), RPCErrorType.ErrorNoWorldBossActivity,
                "user=%d, gid=%d", userId, gid);
        BatchOperationService.instance.createUserBatchOperation(userId, UserBatchOperationType.AttackWorldBossItemLog, level);
        return super.doUse(userId, gid, level, count, params);
    }

}
