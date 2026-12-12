package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.XpManager;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.UserVipService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public final class VipPointProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserVip vip = UserVipService.instance.find(userId);
        if (vip.getLevel() == XpManager.instance.getMaxVipLevel()) {
            throw RPCExceptions.error(RPCErrorType.ErrorMaxVipLevelCannotUseVipXpCard);
        }
        int increaseXp = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1() * count;

        UserVipService.instance.increaseXp(vip, increaseXp, "use_item");
        AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.increaseVIPPoints.id(), increaseXp);
        EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.increaseVIPPoints, increaseXp);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemVipPoint;
    }

}
