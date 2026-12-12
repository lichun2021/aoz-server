package com.camelgames.doomsdayserver.legendwar;

import com.camelgames.doomsdayserver.GameEnums.LegendWarCategory;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OperateMailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterMail;
import com.camelgames.doomsdayserver.bean.mail.LegendWarMail;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConf;
import com.camelgames.doomsdayserver.configs.LegendWarGoalConfManger;
import com.camelgames.doomsdayserver.configs.STWarRewardConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagAlliance;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagServer;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailActivityMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyActive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyPassive;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class LegendWarMailManager {

    public static void checkWar() {
        sendActiveMail();
        sendScoreMail();
        sendRewardMail();
        sendTaskMail();
    }

    private static void sendRewardMail() {
        List<Long> flagIds = LegendWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select s.id from " + LegendWar.EntryTableName + " w, " + LegendWarFlagServer.EntryTableName
                + " s where w.status in (" + LegendWarStatus.WaitFinish.id() + "," + LegendWarStatus.Finish.id() + ") and w.id=s.war_id and s.reward_mail=0 and s.server_id="
                + ConstantConfig.server_id, Long.class);

        for (long flagId : flagIds) {
            LegendWarFlagServer fs = LegendWarDbToolManager.instance.findFlagServer(flagId);
            if (fs.getRewardMail() > 0) {
                continue;
            }
            LegendWar war = LegendWarDbToolManager.instance.findWar(fs.getWarId());
            String serverScoreSql = "select server_id as id, score1+score2+score3+score4 as score from " + LegendWarFlagServer.EntryTableName + " where war_id=" + fs.getWarId();
            String alliScoreSql = "select alliance_id as id, score1+score2+score3+score4 as score from " + LegendWarFlagAlliance.EntryTableName + " where war_id=" + fs.getWarId();
            String userScoreSql = "select user_id as id, max(score) as score from (" + "select user_id, score1 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + fs.getWarId()
                    + " union all " + "select user_id, score2 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + fs.getWarId() + " union all "
                    + "select user_id, score3 as score from " + LegendWarFlagUser.EntryTableName + " where war_id=" + fs.getWarId() + " union all " + "select user_id, score4 as score from "
                    + LegendWarFlagUser.EntryTableName + " where war_id=" + fs.getWarId() + " " + ") b group by user_id;";
            final Map<Long, Long> serverScoreMap = Maps.newHashMap(); // 王国积分
            final Map<Long, Long> alliScoreMap = Maps.newHashMap(); // 联盟积分
            final Map<Long, Long> userScoreMap = Maps.newHashMap(); // 个人积分

            List<Long> serverList = queryScore(serverScoreSql, serverScoreMap);
            List<Long> alliList = queryScore(alliScoreSql, alliScoreMap);
            List<Long> userList = queryScore(userScoreSql, userScoreMap);

            Set<Long> joinedUsers = Sets.newHashSet();
            for (Entry<Long, Long> ent : userScoreMap.entrySet()) {
                if (ent.getValue() > 0) {
                    joinedUsers.add(ent.getKey());
                }
            }

            {// 王国奖励
                int rank = 1;
                for (long serverId : serverList) {
                    if (serverId == ConstantConfig.server_id) {
                        List<Long> rewardUser = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                        for (long userId : rewardUser) {
                            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                                continue;
                            }
                            sendFinishRewardMail(userId, LegendWarCategory.RelamReward, fs.getWarId(), rank, joinedUsers.contains(userId));
                        }

                    }
                    rank += 1;
                }
            }

            { // 联盟奖励
                int rank = 1;
                if (alliList.size() > 0) {
                    List<Long> localAllis = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select id from alliance", Long.class);
                    for (long allianceId : alliList) {
                        if (localAllis.contains(allianceId)) {
                            Set<Long> rewardUser = AllianceService.instance.getAllianceMemberIdList(allianceId);
                            for (long userId : rewardUser) {
                                sendFinishRewardMail(userId, LegendWarCategory.AlliReward, fs.getWarId(), rank, joinedUsers.contains(userId));
                            }

                        }
                        rank += 1;
                    }
                }
            }

            { // 个人奖励
                int rank = 1;
                if (userList.size() > 0) {
                    List<Long> localUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                    for (long userId : userList) {
                        if (localUsers.contains(userId)) {
                            sendFinishRewardMail(userId, LegendWarCategory.UserReward, fs.getWarId(), rank, true);
                        }
                        rank += 1;
                    }
                }
            }

            fs.setRewardMail(Time.nowInt());
            LegendWarDbToolManager.instance.updateFlagServer(fs);
        }
    }

    private static void sendFinishRewardMail(long userId, LegendWarCategory cate, long warId, int rank, boolean hasScore) {
        List<Reward> rewards = Lists.newArrayList();

        switch (cate) {
        case RelamReward:
            for (STWarRewardConf conf : ConfigManager.getInstance().getLegendRelamReward()) {
                if (conf.getMin() <= rank && rank <= conf.getMax()) {
                    rewards = hasScore ? conf.getReward() : conf.getBaseReward();
                    break;
                }
            }
            break;
        case AlliReward:
            for (STWarRewardConf conf : ConfigManager.getInstance().getLegendAlliReward()) {
                if (conf.getMin() <= rank && rank <= conf.getMax()) {
                    rewards = hasScore ? conf.getReward() : conf.getBaseReward();
                    break;
                }
            }
            break;
        case UserReward:
            for (STWarRewardConf conf : ConfigManager.getInstance().getLegendUserReward()) {
                if (conf.getMin() <= rank && rank <= conf.getMax()) {
                    rewards = hasScore ? conf.getReward() : conf.getBaseReward();
                    break;
                }
            }
            break;
        default:
            break;
        }

        LegendWarMail mail = new LegendWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.LegendWar);
        mail.setCategory(cate);
        mail.setWarId(warId);
        mail.setRank(rank);
        if (rewards.size() > 0) {
            mail.setReward(RewardUtil.toList(rewards));
            MailService.instance.createRewardMail(mail);
            int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
            if(rewardPopularity > 0) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu != null) {
                    PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.legendWar, rewardPopularity, rewardPopularity);
                }
            }
        } else {
        	if(cate == LegendWarCategory.AlliReward) {
        		mail.setCategory(LegendWarCategory.AlliNoReward);
        	}
        	if(cate == LegendWarCategory.UserReward) {
        		mail.setCategory(LegendWarCategory.UserNoReward);
        	}
            MailService.instance.createNewMail(mail);
        }

        if (cate == LegendWarCategory.RelamReward) {
            OperateLogService.instance.logMail(mail, OperateMailType.LegendWarRelam, warId);
        } else if (cate == LegendWarCategory.AlliReward) {
            OperateLogService.instance.logMail(mail, OperateMailType.LegendWarAlli, warId);
        } else if (cate == LegendWarCategory.UserReward) {
            OperateLogService.instance.logMail(mail, OperateMailType.LegendWarUser, warId);
        }
    }

    private static List<Long> queryScore(String sql, final Map<Long, Long> map) {
        List<Map> resultMap = LegendWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {});
        for (Map row : resultMap) {
            long id = ((Number) row.get("id")).longValue();
            long score = ((Number) row.get("score")).longValue();
            map.put(id, score);
        }
        List<Long> list = Lists.newArrayList(map.keySet());
        Collections.sort(list, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                long v1 = map.get(o1);
                long v2 = map.get(o2);
                if (v1 == v2) {
                    return Long.compare(o1, o2);
                }
                return Long.compare(v2, v1);
            }
        });
        return list;
    }

    private static void sendActiveMail() {
        List<LegendWarFlagServer> flags = LegendWarDbToolManager.instance.findCurrentSvrFlagList();
        for (LegendWarFlagServer flag : flags) {
            LegendWar war = LegendWarDataManager.instance.findWar(flag.getWarId());
            if (war == null || war.getFight1() * Time.Second >= Time.nowLong()) {
                continue;
            }
            if (flag.getActiveMail() == 0) {
                StringBuilder kingdoms = new StringBuilder();
                for (int serverId : war.getServers()) {
                    LegendServerInfo serverInfo = LegendWarDataManager.instance.findServerInfo(serverId);
                    if (serverInfo == null) {
                        kingdoms.append("(#" + serverId + ")\r\n");
                    } else {
                        kingdoms.append(serverInfo.getKingdomName() + "(#" + serverId + ")\r\n");
                    }
                }
                List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                for (long userId : activeUsers) {
                    if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                        continue;
                    }
                    LegendWarMail mail = new LegendWarMail();
                    mail.setReceiver(userId);
                    mail.setUserId(userId);
                    mail.setMailType(MailType.LegendWar);
                    mail.setCategory(LegendWarCategory.Active);
                    mail.setWarId(war.getId());
                    mail.setKingdoms(kingdoms.toString());
                    MailService.instance.createNewMail(mail);
                }
                flag.setActiveMail(1);
                LegendWarDbToolManager.instance.updateFlagServer(flag);
            }
        }
    }

    private static void sendScoreMail() {
        List<LegendWarFlagServer> flags = LegendWarDbToolManager.instance.findCurrentSvrFlagList();
        for (LegendWarFlagServer flag : flags) {
            LegendWar war = LegendWarDataManager.instance.findWar(flag.getWarId());
            if (war == null || war.getStatus() == LegendWarStatus.Cancel) {
                continue;
            }
            LegendWarStatus status = LegendWarStatus.Wait1;
            long relamScore = 0;
            if (flag.getScore1Mail() == 0 && war.getStatus().id() > LegendWarStatus.Fight1.id()) {
                status = LegendWarStatus.Fight1;
                flag.setScore1Mail(1);
                LegendWarDbToolManager.instance.updateFlagServer(flag);
                relamScore = flag.getScore1();
            }
            if (flag.getScore2Mail() == 0 && war.getStatus().id() > LegendWarStatus.Fight2.id()) {
                status = LegendWarStatus.Fight2;
                flag.setScore2Mail(1);
                LegendWarDbToolManager.instance.updateFlagServer(flag);
                relamScore = flag.getScore2();
            }
            if (flag.getScore3Mail() == 0 && war.getStatus().id() > LegendWarStatus.Fight3.id()) {
                status = LegendWarStatus.Fight3;
                flag.setScore3Mail(1);
                LegendWarDbToolManager.instance.updateFlagServer(flag);
                relamScore = flag.getScore3();
            }
            if (flag.getScore4Mail() == 0 && war.getStatus().id() > LegendWarStatus.Fight4.id()) {
                status = LegendWarStatus.Fight4;
                flag.setScore4Mail(1);
                relamScore = flag.getScore4();
                LegendWarDbToolManager.instance.updateFlagServer(flag);
            }
            if(status == LegendWarStatus.Fight4)
            	continue;
            List<Long> scoreList = LegendWarDbToolManager.instance.getScore(war.getId(), status);
            for (int idx = 0; idx < scoreList.size(); idx += 4) {
                long userId = scoreList.get(idx);
                long userScore = scoreList.get(idx + 2);
                long alliScore = scoreList.get(idx + 3);

                sendScoreMail(userId, status, relamScore, alliScore, userScore);
            }
        }
    }

    private static void sendScoreMail(long userId, LegendWarStatus status, long relamScore, long alliScore, long userScore) {
        LegendWarMail mail = new LegendWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.LegendWar);
        mail.setCategory(LegendWarCategory.Score);
        mail.setStatus(status.id());
        mail.setRelamScore(relamScore);
        mail.setAlliScore(alliScore);
        mail.setUserScore(userScore);
        MailService.instance.createNewMail(mail);
    }

    public static void createPvpMail(long nodeId, int startTime, int finishTime, BattleData battleData, List<ViewLWMailPvp> pvps) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        for (ViewLWMailPvp mail : pvps) {
            long oldMailId = mail.id;
            PvpMail pvpMail = PvpMail.fromLw(mail);
            pvpMail.setId(0);
            pvpMail.setLegendReportId(oldMailId);
            pvpMail.setPlayBackId(battleReportId);
            MailService.instance.createNewMail(pvpMail);
        }
    }

    public static void createActivityMonsterMil(long nodeId, int startTime, int finishTime, BattleData battleData, List<ViewLWMailActivityMonster> acts) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        for (ViewLWMailActivityMonster mail : acts) {
            long oldMailId = mail.id;
            ActivityMonsterMail amMail = ActivityMonsterMail.fromLW(mail);
            amMail.setId(0);
            amMail.setLegendReportId(oldMailId);
            amMail.setPlayBackId(battleReportId);
            MailService.instance.createNewMail(amMail);
        }
    }

    public static SpyActiveMail createSpyActiveMail(ViewLWMailSpyActive active) {
        long oldMailId = active.id;
        SpyActiveMail spyMail = SpyActiveMail.fromLw(active);
        spyMail.setId(0);
        spyMail.setLegendReportId(oldMailId);
        MailService.instance.createNewMail(spyMail);
        return spyMail;
    }

    public static void createSpyPassiveMail(ViewLWMailSpyPassive passive) {
        long oldMailId = passive.id;
        SpyPassiveMail spyMail = SpyPassiveMail.fromLw(passive);
        spyMail.setId(0);
        spyMail.setLegendReportId(oldMailId);
        MailService.instance.createNewMail(spyMail);
    }

    public static void createPveMail(long nodeId, int startTime, int finishTime, BattleData battleData, ViewLWMailPve pve) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        long oldMailId = pve.id;
        PveMail pvpMail = PveMail.fromLW(pve);
        pvpMail.setId(0);
        pvpMail.setLegendReportId(oldMailId);
        pvpMail.setPlayBackId(battleReportId);
        MailService.instance.createNewMail(pvpMail);
    }

    /**
     * 看统计这条sql性能消耗较大,限定执行条件:本周有战斗,上一轮战斗已经结束才会执行
     */
    public static void sendTaskMail() {
        if (ConstantConfig.server_id == 0) {
            return;
        }
        LegendWar war = LegendWarService.instance.getCurrentWar();
        if (war == null) {
            return;
        }
        List<LegendWarStatus> list = Lists.newArrayList(LegendWarStatus.Wait2, LegendWarStatus.Wait3, LegendWarStatus.Wait4, LegendWarStatus.WaitFinish);
        if (!list.contains(war.getStatus())) {
            return;
        }
        List<LegendWarFlagTask> tasks = LegendWarDbToolManager.instance.getReadDbTool().queryList("select f.* from " + LegendWarFlagTask.EntryTableName + " f, " + LegendWar.EntryTableName
                + " w where w.id=f.war_id and f.server_id=? and f.reward=0 and f.mail_tip=0 and f.current>=f.max and w.status!=? and f.status<w.status", LegendWarFlagTask.class, new Object[] {
                        ConstantConfig.server_id, LegendWarStatus.Cancel.id() });
        Multimap<Long, Reward> rewardsMap = ArrayListMultimap.create();
        Map<Long, LegendWarStatus> statusMap = Maps.newHashMap();
        for (LegendWarFlagTask task : tasks) {
            LegendWarGoalConf conf = LegendWarGoalConfManger.instance.getGoalConf(task.getCityLevel()).getGoals().get(task.getMax());
            if (conf != null) {
                for (Reward reward : conf.getResources()) {
                    rewardsMap.put(task.getUserId(), reward);
                }
            }
            task.setMailTip(1);
            LegendWarDbToolManager.instance.updateFlagTask(task);
            statusMap.put(task.getUserId(), task.getStatus());
        }
        for (long userId : rewardsMap.keySet()) {
            List<Reward> rewards = Lists.newArrayList(rewardsMap.get(userId));
            LegendWarMail mail = new LegendWarMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.LegendWar);
            mail.setCategory(LegendWarCategory.FinishedUnrewardTask);
            
            mail.setReward(RewardUtil.toList(rewards));
            mail.setStatus(statusMap.get(userId).id());
            MailService.instance.createRewardMail(mail);
            int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
            if(rewardPopularity > 0) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu != null) {
                    PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.legendWar, rewardPopularity, rewardPopularity);
                }
            }
        }
    }

}
