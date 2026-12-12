package com.camelgames.doomsdayserver.service.items.processor.respack;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.XpManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class UserXpCardProcessor extends AbsResPackProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.getLevel() == XpManager.instance.getMaxUserLevel()) {
            throw RPCExceptions.error(RPCErrorType.ErrorMaxUserLevelCannotUseXpCard);
        }
        int oldLevel = user.getLevel();
        int oldXp = user.getXp();
        super.doUse(userId, gid, level, count, params);
        addUseXpCardLog(user, gid, level, count, oldLevel, oldXp);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemUserXpCard;
    }

    public void addUseXpCardLog(UserInfo user, int gid, int level, int count, int oldLevel, int oldXp) {
        try {
            RewardLog log = new RewardLog(gid, level, count, String.valueOf(user.getLevel()), String.valueOf(user.getXp()), String.valueOf(oldLevel), String.valueOf(oldXp));
            log.setLogName("useXpCard");
            RequestContext.addRewardLog(user.getId(), log);
        } catch (Exception e) {
            LoggerService.error("add use xp card log error");
        }
    }

}
