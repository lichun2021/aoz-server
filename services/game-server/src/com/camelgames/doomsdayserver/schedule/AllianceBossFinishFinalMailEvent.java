package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;

public class AllianceBossFinishFinalMailEvent extends ScheduleEvent {
    private List<Long> userIds = null;

    private String allianceName;
    private String allianceShortName;

    public AllianceBossFinishFinalMailEvent(List<Long> userIds, String allianceName, String allianceShortName) {
        super(0);
        this.userIds = userIds;
        this.allianceName = allianceName;
        this.allianceShortName = allianceShortName;
    }

    @Override
    public void exec() {
        LoggerService.info("start AllianceBossFinishFinalMailEvent!");
        if (userIds == null) {
            userIds = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
            LoggerService.info("AllianceBossFinishFinalMailEvent init {} user", userIds.size());
        }
        int maxCount = Math.min(100, userIds.size());
        for (int i = 0; i < maxCount; ++i) {
            long userId = userIds.get(i);
            Mails.sendAllianceBossFinishFinalMail(userId, allianceName, allianceShortName);
        }
        LoggerService.info("AllianceBossFinishFinalMailEvent send to {} user", maxCount);
        if (maxCount < userIds.size()) {
            ScheduleEventManager.instance
                    .submit(new AllianceBossFinishFinalMailEvent(userIds.subList(maxCount, userIds.size()), allianceName, allianceShortName));
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
