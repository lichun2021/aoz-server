package com.camelgames.doomsdayserver.giveflower.schedule;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerActivity;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.tools.Time;

import java.util.List;

public class UpdateGiveFlowerActivityEvent extends ScheduleEvent {

    @Override
    public void exec() {
        List<GiveFlowerActivity> actSvrList = GiveFlowerDBToolManager.instance.getReadDbTool().queryList(
                "select * from " + GiveFlowerActivity.EntryTableName + " where server_id = ?",
                GiveFlowerActivity.class, new Object[] {ConstantConfig.server_id });
        for (GiveFlowerActivity actSvr : actSvrList) {
            FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getActById(actSvr.getActivityId());
            if (conf == null) {
                LoggerService.debug("UpdateGiveFlowerActivityEvent conf {} is null", actSvr.getActivityId());
                continue;
            }
            if (!actSvr.isRankReward() && Time.nowInt() > conf.getBase().getEndTime() + 30) {
                GiveFlowerService.instance.sendGiveFlowerMail(conf);
                actSvr.setRankReward(true);
                GiveFlowerDBToolManager.instance.updateGiveFlowerActivity(actSvr);
                FifthAnniversaryGiveFlowerActivityManager.instance.syncChat(conf);
                LoggerService.debug("UpdateGiveFlowerActivityEvent success. activityId: {}", actSvr.getActivityId());
            }
        }
    }
}
