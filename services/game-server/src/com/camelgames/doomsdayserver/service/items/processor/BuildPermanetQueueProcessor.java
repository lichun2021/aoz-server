package com.camelgames.doomsdayserver.service.items.processor;

import java.time.LocalDateTime;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class BuildPermanetQueueProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "count > 1!!!");
        MapNodeManager.getInstance().lockUser(userId);

        UserInfo user = AccountService.instance.getUserInfo(userId);

        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        long recycleQueueTime = 0;
        long now = Time.nowLong();
        for (CityBuff buff : buffList) {
            if (buff.getGid() == GlobalType.itemBuildQueue.id()) {
                Assertion.isTrue(!buff.isPermanentSkin(), RPCErrorType.ErrorDataError, "already permanent build queue!");
                recycleQueueTime += Math.max(0, buff.getExpireTime() - now);
                CityBuffService.instance.delete(buff);
            }
        }
        CityBuff buff = CityBuffService.instance.createBuff(user.getId(), GlobalType.itemBuildQueue.id(), level, -1);
        buff.setDefaultSkin(true);
        buff.setPermanentSkin(true);
        CityBuffService.instance.update(buff);

        if (recycleQueueTime >= Time.Hour) {
            int day = (int) (recycleQueueTime / Time.Day);
            Assertion.isTrue(day <= 180, RPCErrorType.ErrorDataError, "BuildPermanetQueueProcessor, recycle queue time exceed 60 days!");
            int hour = (int) ((recycleQueueTime % Time.Day) / Time.Hour);
            int mojo = day * 200 + 8 * hour;
            int recycleQueueTimeInSecond = (int) (recycleQueueTime / 1000);
            Mails.sendBuildingQueueRecycleMail(userId, recycleQueueTimeInSecond, mojo);
        } else if (recycleQueueTime > 0) {
            LoggerService.debug("BuildPermanetQueueProcessor remove buff, recycle queue time too small! t={}", recycleQueueTime);
        }
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.OpenGoldQueue, 1);

        if(buff.getExpireTime()==-1) {
            AcClActivityService.instance.recordTaskProgress(userId, TaskTypeEnum.ACTIVE_GOLDEN_QUEUE.id(), 2);
            ActCollectionService.instance.recordProgress(userId, ActCollectionType.GoldQueue.id());

            LoggerService.debug("YYYYYY complete GoldQueue when use item:uid:{}, time:{}", user.getId(), LocalDateTime.now());
        }
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemBuildPermanentQueue;
    }

}
