package com.camelgames.crosskingdomwarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingScoreOperate;
import com.camelgames.tools.Time;

public class GroupPurchasingScoreOperateEvent extends ScheduleEvent {

    public GroupPurchasingScoreOperateEvent() {
        super(Time.Second);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        Map<Long, GroupPurchasingActivityConf> map = GroupPurchasingService.instance.getConfs();
        for (GroupPurchasingActivityConf conf : map.values()) {
            
            GroupPurchasingAct act = GroupPurchasingService.instance.findAct(conf.getBase().getId());
            if (act == null) {
                continue;
            }

            List<GroupPurchasingScoreOperate> ops = GroupPurchasingService.instance.findAllOperate(act.getActId());
            for (GroupPurchasingScoreOperate op : ops) {
                LoggerService.debug("GroupPurchasingScoreOperateEvent act {} userId {} allianceId {} serverId {} score {}", op.getActId(), op.getUserId(),
                        op.getAllianceId(), op.getServerId(), op.getScore());
                long now = Time.nowLong();
                GroupPurchasingCrossUserScore userScore = GroupPurchasingService.instance
                        .getOrCreateGroupPurchasingUserScore(op.getActId(), op.getUserId(), op.getAllianceId(),
                                op.getServerId());
                userScore.addScore(op.getScore());
                userScore.setRefreshTime(now);
                if (userScore.getAllianceId() == 0 && op.getAllianceId() > 0) {
                    userScore.setAllianceId(op.getAllianceId());
                }
                GroupPurchasingService.instance.update(userScore);
                int groupId = conf.getServerGroupMap().get(op.getServerId());
                GroupPurchasingAchieve achieve = GroupPurchasingService.instance.getOrCreateGroupPurchasingAchieve(op.getActId(), groupId);
                if (userScore.getScore() >= conf.getPersonalRewardScoreMax()) {
                    if (achieve.getUserId() == GroupPurchasingAchieve.NONE) {
                        achieve.setUserId(userScore.getUserId());
                        GroupPurchasingService.instance.update(achieve);
                    }
                }
                if (op.getAllianceId() > 0) {
                    GroupPurchasingCrossAllianceScore alliScore = GroupPurchasingService.instance
                            .getOrCreateGroupPurchasingAllianceScore(op.getActId(), op.getAllianceId(),
                                    op.getServerId());
                    alliScore.addScore(op.getScore());
                    alliScore.setRefreshTime(now);
                    GroupPurchasingService.instance.update(alliScore);
                    if (alliScore.getScore() >= conf.getAllianceMileStoneScoreMax()) {
                        GroupPurchasingCrossAllianceReward reward = GroupPurchasingService.instance.getOrCreateGroupPurchasingAllianceReward(op.getActId(), op.getAllianceId());
                        if (reward.getReward() == RewardStatus.locked.id()) {
                            reward.setReward(RewardStatus.notReceived.id());
                            if (achieve.getAllianceId() == GroupPurchasingAchieve.NONE) {
                                achieve.setAllianceId(alliScore.getAllianceId());
                                GroupPurchasingService.instance.update(achieve);
                                reward.setBuffGid(conf.getFirstAllianceEffectGid());
                            } else {
                                reward.setBuffGid(conf.getAllianceEffectGid());
                            }
                            GroupPurchasingService.instance.update(reward);
                        }
                    }
                }

                GroupPurchasingCrossServerScore serverScore = GroupPurchasingService.instance
                        .getOrCreateGroupPurchasingCrossServerScore(op.getActId(), op.getServerId());
                serverScore.addScore(op.getScore());
                serverScore.setRefreshTime(now);
                GroupPurchasingService.instance.update(serverScore);
                if (serverScore.getScore() >= conf.getServerMileStoneScoreMax()) {
                    GroupPurchasingCrossServerReward reward = GroupPurchasingService.instance.getOrCreateGroupPurchasingCrossServerReward(op.getActId(), op.getServerId());
                    if (reward.getReward() == RewardStatus.locked.id()) {
                        reward.setReward(RewardStatus.notReceived.id());
                        if (achieve.getServerId() == GroupPurchasingAchieve.NONE) {
                            achieve.setServerId(op.getServerId());
                            GroupPurchasingService.instance.update(achieve);
                            reward.setBuffGid(conf.getFirstServerEffectGid());
                        } else {
                            reward.setBuffGid(conf.getServerEffectGid());
                        }
                        GroupPurchasingService.instance.update(reward);
                    }
                }
                
                GroupPurchasingService.instance.delete(op);
            }
//            LoggerService.debug("GroupPurchasingScoreOperateEvent operate score act {} end", act.getActId());    
        }
        ScheduleEventManager.instance.submit(new GroupPurchasingScoreOperateEvent());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new GroupPurchasingScoreOperateEvent());
    }
}
