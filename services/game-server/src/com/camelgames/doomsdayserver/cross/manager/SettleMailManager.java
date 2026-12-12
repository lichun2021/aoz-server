package com.camelgames.doomsdayserver.cross.manager;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.AllianceWarWinType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagAlliance;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagUser;
import com.camelgames.doomsdayserver.bean.mail.CrossWarRewardMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.doomsdayserver.cross.service.CrossWarDeclareService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.UnprotectAllibattleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SettleMailManager {

    public static synchronized void sendSettleMail(long warId) {
        AlliBattle war = AlliBattleDataManager.instance.updateAlliBattle(warId);
        if (war != null && war.getWinAlliance() > 0 && Time.nowLong() - war.getEndTime() > Time.Minute && war.getEndTime() > 0) {
            LoggerService.debug("sync war_id:{} settle mail", warId);
            AlliBattleDataManager.instance.loadJoining();

            AlliBattleFlagAlliance atk = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getAttackAllianceId());
            AlliBattleFlagAlliance def = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getDefendAllianceId());
            List<AlliBattleFlagUser> flags = AlliBattleFlagService.instance.findAlliBattleUser(war.getId());
            Map<Long, Double> killScoreMap = getBattleScore(war.getId());
            if (war.getAttackServerId() == ConstantConfig.server_id && atk != null) {
                for (AlliBattleFlagUser flag : flags) {
                    if (flag.getAllianceId() == war.getAttackAllianceId() && !flag.isSettle()) {
                        double killScore = killScoreMap.containsKey(flag.getUserId()) ? killScoreMap.get(flag.getUserId()) : 0;
                        createCrossWarRewardMail(flag, war, war.getNewDefendScore(), killScore, war.isAttackWin());
                        
                        ScheduleEventManager.instance.submit(new UnprotectAllibattleEvent(war.getId(), flag.getUserId()));
                    }
                }
                CrossWarDeclareService.instance.finishWar(war.getId(), war.getAttackAllianceId());
            }

            if (war.getDefendServerId() == ConstantConfig.server_id && def != null) {
                for (AlliBattleFlagUser flag : flags) {
                    if (flag.getAllianceId() == war.getDefendAllianceId() && !flag.isSettle()) {
                        double killScore = killScoreMap.containsKey(flag.getUserId()) ? killScoreMap.get(flag.getUserId()) : 0;
                        createCrossWarRewardMail(flag, war, war.getNewAttackScore(), killScore, war.isDefendWin());
//                        ProtectManager.unprotect(war.getId(), flag.getUserId());
                        ScheduleEventManager.instance.submit(new UnprotectAllibattleEvent(war.getId(), flag.getUserId()));
                    }
                    UserInfo user = AccountService.instance.getUserInfo(flag.getUserId());
                    if(user != null){
                        BattlePassService.instance.asynRecord(user, BattlePassTaskType.AllianceSettle, 1);
                    }
                }
                CrossWarDeclareService.instance.finishWar(war.getId(), war.getDefendAllianceId());
            }
        }
    }

    private static void createCrossWarRewardMail(AlliBattleFlagUser flag, AlliBattle war, double allianceScore, double killScore, boolean win) {
        double m = Math.min(allianceScore / 10000, 3);
        double n = 0d;
        if (win && war.getType() == AllianceWarWinType.completeWin.id()) {
            n = Math.min(1.4f + killScore + 0.6, 3);
        } else {
            n = Math.min(1.4f + killScore + 0.2, 3);
        }

        List<Reward> reward = calcReward(m, n, win);
        // 设置补偿奖励,用来简化战斗不正常结束,失败一方来找补偿
        if (win) {
            flag.setWinerRewards(RewardUtil.toList(reward));
        } else {
            List<Reward> winerRewards = RewardUtil.combine(calcReward(m, n, true));
            List<Reward> loserRewards = RewardUtil.combine(reward);
            List<Reward> diffRewards = Lists.newArrayList();
            for (Reward r1 : winerRewards) {
                int newCount = r1.getCount();
                for (Reward r2 : loserRewards) {
                    if (r1.getId() == r2.getId() && r1.getLevel() == r2.getLevel()) {
                        newCount = r1.getCount() - r2.getCount();
                    }
                }
                if (newCount > 0) {
                    diffRewards.add(new Reward(r1.getId(), r1.getLevel(), newCount));
                }
            }
            flag.setWinerRewards(RewardUtil.toList(winerRewards));
            flag.setLoserRewards(RewardUtil.toList(loserRewards));
            flag.setDiffRewards(RewardUtil.toList(diffRewards));
        }
        ViewAlliance atkView = AlliBattleService.instance.createViewAlliance(war.getAttackAllianceId());
        ViewAlliance defView = AlliBattleService.instance.createViewAlliance(war.getDefendAllianceId());

        if (atkView != null && defView != null) {
            CrossWarRewardMail mail = new CrossWarRewardMail();
            mail.setUserId(flag.getUserId());
            mail.setReceiver(flag.getUserId());
            mail.setMailType(MailType.CrossWarReward);
            mail.setReward(RewardUtil.toList(reward));

            mail.setAllianceId(flag.getAllianceId());
            mail.setDeclareId(war.getId());
            mail.setAttackerInfo(atkView);
            mail.setDefenderInfo(defView);
            mail.setWinAllianceId(war.getWinAlliance());

            MailService.instance.createRewardMail(mail);
//            OperateLogService.instance.logMail(mail, OperateMailType.EliteWar, war.getId());
            LoggerService.debug("sync war_id:{} settle mail success, alliance {} user:{} alliance_score:{} kill_score:{} m:{} n:{} mail_id:{} reward:{}", war.getId(), flag.getAllianceId(), flag
                    .getUserId(), allianceScore, killScore, m, n, mail.getId(), RewardUtil.convertListToStr(reward));
        } else {
            LoggerService.debug("sync war_id:{} settle mail false  , alliance {} user:{} alliance_score:{} kill_score:{} m:{} n:{} mail_id:{} reward:{}", war.getId(), flag.getAllianceId(), flag
                    .getUserId(), allianceScore, killScore, m, n, 0, RewardUtil.convertListToStr(reward));
        }

        flag.setSettle(true);
        AlliBattleFlagService.instance.updateFlag(flag);
    }

    private static List<Reward> calcReward(double m, double n, boolean win) {
        List<Reward> reward = Lists.newArrayList();
        if (win) {
            if (m > 0 && n > 0) {
                reward.add(new Reward(GlobalType.militaryXp.id(), 0, Math.max(0, (int) (100 * m * n))));
                reward.add(new Reward(GlobalType.xp.id(), 0, Math.max(0, (int) (2000 * m * n))));
                reward.add(new Reward(GlobalType.pcoin.id(), 0, Math.min(GlobalConf.instance.getAlliBattlePcoinMax(), Math.max(0, (int) (100 * m * n * GlobalConf.instance.getAlliBattlePcoinRate() ))) ));
//                reward.add(new Reward(GlobalType.medal.id(), 0, Math.min(GlobalConf.instance.getAlliBattleMedalMax(), Math.max(0, (int) (100 * m * n * GlobalConf.instance.getAlliBattleMedalRate() ))) ));
            }
            reward.add(new Reward(GlobalType.oil.id(), 0, 100 * 1000));
            reward.add(new Reward(GlobalType.food.id(), 0, 100 * 1000));
            reward.add(new Reward(GlobalType.itemMarchSpeepUp.id(), 0, 2));
        } else {
            if (m > 0 && n > 0) {
                reward.add(new Reward(GlobalType.militaryXp.id(), 0, Math.max(0, (int) (50 * m * n))));
                reward.add(new Reward(GlobalType.xp.id(), 0, Math.max(0, (int) (1000 * m * n))));
                reward.add(new Reward(GlobalType.pcoin.id(), 0, Math.min(GlobalConf.instance.getAlliBattlePcoinMax(), Math.max(0, (int) (50 * m * n * GlobalConf.instance.getAlliBattlePcoinRate() ))) ));
//                reward.add(new Reward(GlobalType.medal.id(), 0, Math.min(GlobalConf.instance.getAlliBattleMedalMax(), Math.max(0, (int) (50 * m * n * GlobalConf.instance.getAlliBattleMedalRate() ))) ));
            }
            reward.add(new Reward(GlobalType.oil.id(), 0, 50 * 1000));
            reward.add(new Reward(GlobalType.food.id(), 0, 50 * 1000));
            reward.add(new Reward(GlobalType.itemMarchSpeepUp.id(), 0, 1));
        }
//        int badgeNum = (int) Math.max(0, win ? n + 1 : n - 1);
//        if (badgeNum > 0) {
//            reward.add(new Reward(GlobalType.itemBadgeBox.id(), 0, badgeNum));
//        }
        return reward;
    }

    private static Map<Long, Double> getBattleScore(long warId) {
        Map<Long, Double> map = Maps.newHashMap();
        List<CrossUserWar> list = AlliBattleDBToolManager.instance.findUserWars(warId);
        for (CrossUserWar war : list) {
            double s = 0;
            for (Entry<Integer, Integer> ent : war.getKilledLevelCount().entrySet()) {
                WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(ent.getKey());
                s += (conf.getLevel() + 1) * ent.getValue();
            }
            map.put(war.getUserId(), Math.max(0, s / 4500000));
            LoggerService.debug("sync war_id:{}, score:{} , kill_solider:{}", warId, map.get(war.getUserId()), JSON.toJSONString(war.getKilledLevelCount()));
        }
        return map;
    }

}
