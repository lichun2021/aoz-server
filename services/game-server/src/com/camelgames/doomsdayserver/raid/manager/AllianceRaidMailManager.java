package com.camelgames.doomsdayserver.raid.manager;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReportResult;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.bean.mail.AllianceRaidOpenMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceRaidRewardMail;
import com.camelgames.doomsdayserver.bean.mail.CrossWarStartMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.AllianceRaidBaseConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.raid.AllianceRaidFlagService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceRaidMailManager {

    public static void sendAlliRaidStartMail(long userId) {
        CrossWarStartMail mail = new CrossWarStartMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.AllianceRaidStart);

        MailService.instance.createNewMail(mail);
    }

    public static void sendAlliRaidOpenMail(long userId, AllianceRaid raid, String openUser) {
        AllianceRaidOpenMail mail = new AllianceRaidOpenMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setGroupId(raid.getGroupId());
        mail.setWarId(raid.getId());
        mail.setOpenUser(openUser);
        mail.setMailType(MailType.AllianceRaidOpen);
        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceRaidRewardMail(long raidId) {
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(raidId);
        if (raid != null && raid.getStatus() == AllianceRaidStatus.finish && !raid.isSettle()) {
            LoggerService.debug("sync raid_id:{} settle mail", raidId);
            List<AllianceRaidFlagUser> flags = AllianceRaidFlagService.instance.findFlags(raidId);
            for (AllianceRaidFlagUser flag : flags) {
                AllianceRaidUserManager.instance.finishRaid(flag.getUserId());
            }
            for (AllianceRaidFlagUser flag : flags) {
                if (!flag.isSettle()) {
                    List<Reward> rewards = calcReward(raid, flag);
                    createAlliRaidRewardMail(flag, raid, rewards);
                    AllianceRaidProtectManager.unprotect(raid, flag.getUserId());
                }
            }

            raid.setSettle(true);
            AllianceRaidService.instance.update(raid);

            AllianceRaidService.instance.finishRaid(raid);
        }
    }

    private static void createAlliRaidRewardMail(AllianceRaidFlagUser flag, AllianceRaid raid, List<Reward> rewards) {
        AllianceRaidRewardMail mail = new AllianceRaidRewardMail();
        mail.setUserId(flag.getUserId());
        mail.setReceiver(flag.getUserId());
        mail.setMailType(MailType.AllianceRaidReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setWarId(raid.getId());
        mail.setGroupId(raid.getGroupId());
        mail.setStartTime(raid.getStartTime());
        long endTime = raid.getEndTime() == 0 ? raid.getFinishTime() : raid.getEndTime();
        mail.setEndTime(endTime);
        mail.setWin(raid.isWin());
        MailService.instance.createRewardMail(mail);

        LoggerService.debug("sync raid_id:{} settle mail success, alliance {} user:{} mail_id:{} reward:{}", raid.getId(), flag.getAllianceId(), flag.getUserId(), mail.getId(), RewardUtil
                .convertListToStr(rewards));

        flag.setSettle(true);
        AllianceRaidFlagService.instance.update(flag);
    }

    public static List<Reward> calcReward(AllianceRaid raid, AllianceRaidFlagUser flag) {
        List<Reward> rewards = Lists.newArrayList();

        // 团队积分=已通关的子地图个数
        int teamScore = raid.getPassedMapCount();
        // 贡献值=MAX(int(参数1 +∑(杀敌数*敌人等级)/参数3)，参数2)
        int userScore = calcKillScore(flag);
        LoggerService.debug("sync_raid_reward raid_id:{}, user_id:{},  kill_score:{} , kill_solider:{}", flag.getWarId(), flag.getUserId(), userScore, JSON.toJSONString(flag.getKillMap()));

        AllianceRaidBaseConf conf = ConfigManager.getInstance().getAllianceRaidBaseConfMap().get(raid.getGroupId());
        if (raid.isWin()) {
            rewards.addAll(conf.getWinBaseReward());
            for (Reward r : conf.getWinExtraReward()) {
                int count = (int) ((GlobalConf.instance.getAlliRaidRewardRatio1() * userScore + GlobalConf.instance.getAlliRaidRewardRatio2() * teamScore) * r.getCount());
                if (count > 0)
                    rewards.add(new Reward(r.getId(), r.getLevel(), count));
            }
        } else {
            for (Reward r : conf.getLoseReward()) {
                int count = (int) ((GlobalConf.instance.getAlliRaidRewardRatio1() * userScore + GlobalConf.instance.getAlliRaidRewardRatio2() * teamScore) * r.getCount());
                if (count > 0)
                    rewards.add(new Reward(r.getId(), r.getLevel(), count));
            }
        }

        rewards = RewardUtil.combine(rewards);
        LoggerService.debug("sync_raid_reward raid_id:{}, user_id:{}, win:{} , teamScore:{}, userScore:{}, rewards:{}", raid.getId(), flag.getUserId(), raid.isWin(), teamScore, userScore, RewardUtil
                .to(rewards));
        return rewards;
    }

    public static int calcKillScore(AllianceRaidFlagUser flag) {
        double kill = 0;
        for (Entry<Integer, Integer> ent : flag.getKillMap().entrySet()) {
            WarriorConf conf = ConfigManager.getInstance().getWarriorConfMap().get(ent.getKey());
            int unitPop = conf.getPopulation();
            if (conf.isMonster()) {
                kill += (conf.getLevel() + 1*unitPop);
            } else {
                kill += (conf.getLevel() + 1) * ent.getValue()*unitPop;
            }
        }
        int userScore = 0;
        userScore = (int) Math.min(GlobalConf.instance.getAlliRaidPersonalScoreRatio1() + kill / GlobalConf.instance.getAlliRaidPersonalScoreRatio3(), GlobalConf.instance
                .getAlliRaidPersonalScoreRatio2());
        LoggerService.debug("sync_raid_user_score war_id:{}, user_id:{}, user_score:{} , kill_score:{}, kill_map:{}", flag.getWarId(), flag.getUserId(), userScore, kill, GameUtility
                .parseTypeCountMapToString(flag.getKillMap()));
        return userScore;

    }

    public static void tryPushAlliRaidReportMail(AlliPveBattleReportResult result) {
        tryPushAlliRaidReportMail(result.getId(), result.getUserId(), result.getPlayBackId(), result.getNodeId(), result.isWin(), result.getEndTime(), result.getAttackerList(), result
                .getDefenderList(), result.isQuickFight());
    }

    /**
     * 推送联盟副本节点战斗邮件
     */
    private static void tryPushAlliRaidReportMail(long mailId, long userId, long playBackId, long nodeId, boolean atkWin, int endTime, List<PvpUser> attackerList, List<PvpUser> defenderList,
            boolean quickFight) {
        ViewMail mail = new ViewMail();
        mail.id = mailId;
        mail.userId = userId;
        mail.type = MailType.Pvp.id();
        mail.sendTime = endTime;
        mail.canReward = false;
        mail.sender = new ViewUserSimple();
        mail.sender.id = UserInfo.ADMIN_USER;

        ViewMailPvp ext = new ViewMailPvp();

        ext.alliBattleNodeId = (int) (nodeId % 100);
        ext.quickFight = quickFight;
        ext.playBackId = quickFight ? 0L : playBackId;
        ext.atkVictory = atkWin;

        List<ViewMailBattleUser> attackers = Lists.newArrayList();
        for (PvpUser pu : attackerList) {
            ViewMailBattleUser bu = createViewMailBattleUser(pu);
            if (bu != null)
                attackers.add(bu);
        }
        ext.attackers = attackers;

        List<ViewMailBattleUser> defenders = Lists.newArrayList();
        for (PvpUser pu : defenderList) {
            ViewMailBattleUser bu = createViewMailBattleUser(pu);
            if (bu != null)
                defenders.add(bu);
        }
        ext.defenders = defenders;
        mail.extData = ext;

        AlliBattleService.instance.tryPushAlliBattleReportMail(userId, mail);
    }

    private static ViewMailBattleUser createViewMailBattleUser(PvpUser pvpUser) {
        ViewUserSimple vus = ViewService.instance.createMailUserInfoView(pvpUser.getUserId());
        if (pvpUser.getUserId() == UserInfo.NPC_USER) {
            vus = new ViewUserSimple();
            vus.id = UserInfo.NPC_USER;
            vus.cityLevel = pvpUser.getDifficulty() != null ? pvpUser.getDifficulty() : 0;
        }
        if (vus == null)
            return null;
        ViewMailBattleUser vmbu = new ViewMailBattleUser();
        vmbu.user = vus;
        if (pvpUser.getUserId() == UserInfo.NPC_USER) {
            vmbu.powerLose = -Math.abs(WarriorConfManager.getInstance().getWarriorPower(pvpUser.getDeaths()));
        } else {
            vmbu.powerLose = -Math.abs(WarriorConfManager.getInstance().getWarriorPower(pvpUser.getWounded()));
        }
        vmbu.effs = pvpUser.getTechs();

        Map<Integer, ViewMailSolider> soliderMaps = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : pvpUser.getSurvivals().entrySet()) {
            int id = ent.getKey();
            ViewMailSolider view = soliderMaps.get(id);
            if (view == null) {
                view = new ViewMailSolider();
                view.id = id;
                soliderMaps.put(id, view);
            }
            view.survival += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getDeaths().entrySet()) {
            int id = ent.getKey();
            ViewMailSolider view = soliderMaps.get(id);
            if (view == null) {
                view = new ViewMailSolider();
                view.id = id;
                soliderMaps.put(id, view);
            }
            view.death += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getWounded().entrySet()) {
            int id = ent.getKey();
            ViewMailSolider view = soliderMaps.get(id);
            if (view == null) {
                view = new ViewMailSolider();
                view.id = id;
                soliderMaps.put(id, view);
            }
            view.injury += ent.getValue();
        }

        for (Entry<Integer, Integer> ent : pvpUser.getKills().entrySet()) {
            int id = ent.getKey();
            ViewMailSolider view = soliderMaps.get(id);
            if (view == null) {
                view = new ViewMailSolider();
                view.id = id;
                soliderMaps.put(id, view);
            }
            view.kill += ent.getValue();
        }
        
        for (Entry<Integer, Integer> ent : pvpUser.getKillsPop().entrySet()) {
            int id = ent.getKey();
            ViewMailSolider view = soliderMaps.get(id);
            if (view == null) {
                view = new ViewMailSolider();
                view.id = id;
                soliderMaps.put(id, view);
            }
            view.killPop += ent.getValue();
        }
        vmbu.soliders = Lists.newArrayList(soliderMaps.values());

        return vmbu;
    }
}
