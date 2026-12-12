package com.camelgames.doomsdayserver.service.alliance;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.AlliTaskType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.mail.AlliTaskMail;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;

public class AllianceTaskService {

    public static AllianceTaskService instance = new AllianceTaskService();

    public void processLogin(UserInfo user) {
        if (openTask(user.getAllianceId())) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            boolean needUpdate = false;
            if (alliance.getTaskScoreNum() == 0) {
                alliance.setTaskTarget(AlliTaskType.donate, alliance.getScore());
                if (alliance.getTaskScoreNum() >= GlobalConf.instance.getAlliTaskAlliScore()) {
                    alliance.setTaskScoreReward(true);
                    this.sendFinishMail(alliance, AlliTaskType.donate);
                }
                needUpdate = true;
            }
            if (!alliance.isTaskCityReward()) {
                alliance.setTaskTarget(AlliTaskType.alliCity, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceCity).size());
                if (alliance.getTaskCityNum() >= GlobalConf.instance.getAlliTaskCityNum()) {
                    alliance.setTaskCityReward(true);
                    this.sendFinishMail(alliance, AlliTaskType.alliCity);
                }
                needUpdate = true;
            }
            if (needUpdate) {
                AllianceService.instance.update(alliance);
            }
        }
    }

    public void leaveAlliance(long userId) {
        CommonResponse.getUpdate(userId).allianceTask = -1;
    }

    public void joinAlliance(long userId, long allianceId) {
        CommonResponse.getUpdate(userId).allianceTask = getAlliTaskFinishNum(allianceId);
    }

    public void doDonateTask(long allianceId, int score) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && openTask(alliance.getId()) && !alliance.isTaskScoreReward()) {
            int oldNum = getAlliTaskFinishNum(alliance.getId());
            alliance.setTaskTarget(AlliTaskType.donate, score);
            if (alliance.getTaskScoreNum() >= GlobalConf.instance.getAlliTaskAlliScore()) {
                alliance.setTaskScoreReward(true);
                this.sendFinishMail(alliance, AlliTaskType.donate);
            }
            if (alliance.isTaskScoreReward() && !alliance.isTaskCityReward()) { // 判断建造联盟主殿任务是否是开启就完成的
                alliance.setTaskTarget(AlliTaskType.alliCity, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceCity).size());
                if (alliance.getTaskCityNum() >= GlobalConf.instance.getAlliTaskCityNum()) {
                    alliance.setTaskCityReward(true);
                    this.sendFinishMail(alliance, AlliTaskType.alliCity);
                }
            }
//            if (alliance.isTaskScoreReward() && alliance.isTaskCityReward() && !alliance.isTaskKillZombieReward()) { // 判断建造旗帜任务是否是开启就完成的
//                alliance.setTaskTarget(AlliTaskType.flag, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceFlag).size());
//                if (alliance.getTaskFlagNum() >= GlobalConf.instance.getAlliTaskFlagNum()) {
//                    alliance.setTaskFlagReward(true);
//                    this.sendFinishMail(alliance, AlliTaskType.killZombie);
//                }
//            }
            
//            if (!alliance.isTaskKillZombieReward()) { // 判断杀僵尸任务是否是开启就完成的
//                alliance.setTaskTarget(AlliTaskType.killZombie, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceFlag).size());
//                if (alliance.getTaskFlagNum() >= GlobalConf.instance.getAlliTaskFlagNum()) {
//                    alliance.setTaskFlagReward(true);
//                    this.sendFinishMail(alliance, AlliTaskType.killZombie);
//                }
//            }
            AllianceService.instance.update(alliance);
            syncAlliTaskNum(alliance, oldNum);
        }
    }

    public void doAlliCityTask(long allianceId) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && openTask(alliance.getId()) && !alliance.isTaskCityReward()) {
            int oldNum = getAlliTaskFinishNum(alliance.getId());

            alliance.setTaskTarget(AlliTaskType.alliCity, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceCity).size());
            if (alliance.getTaskCityNum() >= GlobalConf.instance.getAlliTaskCityNum()) {
                alliance.setTaskCityReward(true);
                this.sendFinishMail(alliance, AlliTaskType.alliCity);
            }

//            if (alliance.isTaskCityReward() && !alliance.isTaskFlagReward()) {// 判断建造旗帜任务是否是开启就完成的
//                alliance.setTaskTarget(AlliTaskType.flag, AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceFlag).size());
//                if (alliance.getTaskFlagNum() >= GlobalConf.instance.getAlliTaskFlagNum()) {
//                    alliance.setTaskFlagReward(true);
//                    this.sendFinishMail(alliance, AlliTaskType.flag);
//                }
//            }
            AllianceService.instance.update(alliance);
            syncAlliTaskNum(alliance, oldNum);
        }
    }

    public void doKillZombieTask(long allianceId,int num) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && openTask(alliance.getId()) && !alliance.isTaskKillZombieReward()) {
            int oldNum = getAlliTaskFinishNum(alliance.getId());
            alliance.setTaskTarget(AlliTaskType.killZombie,alliance.getTaskKillZombieNum() + num);
            if (alliance.getTaskKillZombieNum() >= GlobalConf.instance.getAlliTaskKillZombieNum()) {
                alliance.setTaskKillZombieReward(true);
                this.sendFinishMail(alliance, AlliTaskType.killZombie);
            }
            AllianceService.instance.update(alliance);
            syncAlliTaskNum(alliance, oldNum);
        }
    }

    public int getAlliTaskFinishNum(long allianceId) {
        boolean open = openTask(allianceId);
        int num = -1;
        if (open) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            num = 0;
            if (alliance.isTaskScoreReward()) {
                num += 1;
            }
            if (alliance.isTaskCityReward()) {
                num += 1;
            }
            if (alliance.isTaskKillZombieReward()) {
                num += 1;
            }
        }
        if (num == 3) {
            num = -1;
        }
        return num;
    }

    public boolean openTask(long allianceId) {
//        if (allianceId != AllianceInfo.NO_ALLIANCE) {
//            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
//            if (alliance.getCreateTime() * Time.Second + GlobalConf.instance.getAlliTaskAlliBuildTime() * Time.Day >= Time.nowLong()) {
//                if (alliance.isTaskScoreReward() && alliance.isTaskCityReward() && alliance.isTaskKillZombieReward())
//                    return false;
//                return true;
//            }
//        }
        return false;
    }

    private void sendFinishMail(AllianceInfo alliance, AlliTaskType type) {
        List<Reward> rewards = Lists.newArrayList();
        int targetNum = 0;
        switch (type) {
        case donate:
            rewards = GlobalConf.instance.getAlliTaskReward1();
            targetNum = GlobalConf.instance.getAlliTaskAlliScore();
            break;
        case alliCity:
            rewards = GlobalConf.instance.getAlliTaskReward2();
            targetNum = GlobalConf.instance.getAlliTaskCityNum();
            break;
        case killZombie:
            rewards = GlobalConf.instance.getAlliTaskReward3();
            targetNum = GlobalConf.instance.getAlliTaskKillZombieNum();
            break;
        }
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(alliance.getId());
        for (long userId : members) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (ext == null || ext.isRewardAlliTask(type))
                continue;
            ext.rewardAlliTask(type);
            AccountExtService.instance.update(ext);

            AlliTaskMail mail = new AlliTaskMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.AlliTask);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setTaskIndex(type.id());
            mail.setTargetNum(targetNum);
            MailService.instance.createRewardMail(mail);
        }
    }

    private void syncAlliTaskNum(AllianceInfo alliance, int oldNum) {
        int newNum = getAlliTaskFinishNum(alliance.getId());
        if (oldNum != newNum) {
            Set<Long> members = AllianceService.instance.getAllianceMemberIdList(alliance.getId());
            for (long userId : members) {
                CommonResponse.getUpdate(userId).allianceTask = newNum;
            }
        }
    }

}
