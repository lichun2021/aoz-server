package com.camelgames.doomsdayserver.grouppurchasing.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDbToolManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;

public class UpdateGroupPurchasingScoreEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }

        List<GroupPurchasingActServer> actSvrList = GroupPurchasingDbToolManager.instance.getReadDbTool().queryList(
                "select * from " + GroupPurchasingActServer.EntryTableName + " where server_id = ?",
                GroupPurchasingActServer.class, new Object[] { ConstantConfig.server_id });
        for (GroupPurchasingActServer actSvr : actSvrList) {
            GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(actSvr.getActivityId());
            if (conf == null) {
                continue;
            }
            Map<Long, GroupPurchasingCrossAllianceReward> allianceRewards = GroupPurchasingDataManager.instance.getCrossAllianceReward(conf.getBase().getId());
            if (allianceRewards != null) {
                for (GroupPurchasingCrossAllianceReward allianceReward : allianceRewards.values()) {
                    if (allianceReward.getReward() == RewardStatus.notReceived.id()) {
                        int buffGid = allianceReward.getBuffGid();
                        AllianceBuffService.instance.asyncAddAllianceBuff(allianceReward.getAllianceId(), buffGid, 0);
                        GroupPurchasingService.instance.sendAllianceBuffMail(conf, buffGid, allianceReward.getAllianceId());
                        allianceReward.setReward(RewardStatus.received.id());
                        allianceReward.setRewardTime(Time.nowInt());
                        GroupPurchasingDbToolManager.instance.getWriteDbTool().update(allianceReward);
                    }
                }
            }
            GroupPurchasingCrossServerReward serverReward = GroupPurchasingDataManager.instance.getCrossServerReward(conf.getBase().getId());
            if (serverReward != null) {
                if (serverReward.getReward() == RewardStatus.notReceived.id()) {
                    int buffGid = serverReward.getBuffGid();
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(buffGid, 0);
                    if (levelConf != null) {
                        long t = levelConf.getDuration() * Time.Second;
                        KingdomBuffService.instance.addKingdomBuff(buffGid, 0, t);
                    }
                    GroupPurchasingService.instance.createServerBuffBroadcastMail(conf, buffGid);
                    serverReward.setReward(RewardStatus.received.id());
                    serverReward.setRewardTime(Time.nowInt());
                    GroupPurchasingDbToolManager.instance.getWriteDbTool().update(serverReward);
                }
            }
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
