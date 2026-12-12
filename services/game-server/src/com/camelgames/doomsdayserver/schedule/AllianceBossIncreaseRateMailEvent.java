package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;

public class AllianceBossIncreaseRateMailEvent extends ScheduleEvent {
    private List<Long> userIds = null;

    private int increaseRate;

    public AllianceBossIncreaseRateMailEvent(List<Long> userIds, int increaseRate) {
        super(0);
        this.userIds = userIds;
        this.increaseRate = increaseRate;
    }

    @Override
    public void exec() {
        LoggerService.info("start AllianceBossIncreaseRateMailEvent!");
        if (userIds == null) {
            userIds = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
            LoggerService.info("AllianceBossIncreaseRateMailEvent init {} user", userIds.size());
        }
        int maxCount = Math.min(100, userIds.size());
        for (int i = 0; i < maxCount; ++i) {
            long userId = userIds.get(i);
            Mails.sendAllianceBossIncreaseRateMail(userId, increaseRate);
        }
        LoggerService.info("AllianceBossIncreaseRateMailEvent send to {} user", maxCount);
        if (maxCount < userIds.size()) {
            ScheduleEventManager.instance
                    .submit(new AllianceBossIncreaseRateMailEvent(userIds.subList(maxCount, userIds.size()), increaseRate));
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
