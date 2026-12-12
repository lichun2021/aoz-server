package com.camelgames.doomsdayserver.grouppurchasing.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDbToolManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.tools.Time;

public class UpdateGroupPuchasingActServerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        List<GroupPurchasingActServer> actSvrList = GroupPurchasingDbToolManager.instance.getReadDbTool().queryList(
                "select * from " + GroupPurchasingActServer.EntryTableName + " where server_id = ?",
                GroupPurchasingActServer.class, new Object[] { ConstantConfig.server_id });
        for (GroupPurchasingActServer actSvr : actSvrList) {
            GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(actSvr.getActivityId());
            if (conf == null) {
                continue;
            }
            GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(conf.getBase().getId());
            if (act == null) {
                continue;
            }
            if (!actSvr.isPersonalRankReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
                GroupPurchasingService.instance.sendPersonalRankMail(conf);
                GroupPurchasingService.instance.sendUnrecievePersonalReward(conf);
                actSvr.setPersonalRankReward(true);
                GroupPurchasingDbToolManager.instance.update(actSvr);
            } else if (!actSvr.isAllianceRankReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
                GroupPurchasingService.instance.sendAllianceRankMail(conf);
                actSvr.setAllianceRankReward(true);
                GroupPurchasingDbToolManager.instance.update(actSvr);
            } else if (!actSvr.isServerRankReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
                GroupPurchasingService.instance.createServerRankBroadcastMail(conf);
                actSvr.setServerRankReward(true);
                GroupPurchasingDbToolManager.instance.update(actSvr);
            } else if (!actSvr.isLotteryReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
                GroupPurchasingService.instance.sendLotteryRewardMail(conf);
                actSvr.setLotteryReward(true);
                GroupPurchasingDbToolManager.instance.update(actSvr);
            } else if (!actSvr.isPersonalNoti() && act.getStartTime() <= Time.nowLong() && Time.nowLong() < act.getEndTime()) {
                GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(act.getActId(),
                        conf.getServerGroupMap().get(ConstantConfig.server_id));
                if (achieve != null && achieve.getUserId() != GroupPurchasingAchieve.NONE) {
                    GroupPurchasingService.instance.sendFirstUserTicker(achieve);
                    actSvr.setPersonalNoti(true);
                    GroupPurchasingDbToolManager.instance.update(actSvr);
                }
            } else if (!actSvr.isAllianceNoti() && act.getStartTime() <= Time.nowLong() && Time.nowLong() < act.getEndTime()) {
                GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(act.getActId(),
                        conf.getServerGroupMap().get(ConstantConfig.server_id));
                if (achieve != null && achieve.getAllianceId() != GroupPurchasingAchieve.NONE) {
                    GroupPurchasingService.instance.sendFirstAllianceTicker(achieve);
                    actSvr.setAllianceNoti(true);
                    GroupPurchasingDbToolManager.instance.update(actSvr);
                }
            } else if (!actSvr.isServerNoti() && act.getStartTime() <= Time.nowLong() && Time.nowLong() < act.getEndTime()) {
                GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(act.getActId(),
                        conf.getServerGroupMap().get(ConstantConfig.server_id));
                if (achieve != null && achieve.getServerId() != GroupPurchasingAchieve.NONE) {
                    GroupPurchasingService.instance.sendFirstServerTicker(achieve);
                    actSvr.setServerNoti(true);
                    GroupPurchasingDbToolManager.instance.update(actSvr);
                }
            }
        }
    }

}
