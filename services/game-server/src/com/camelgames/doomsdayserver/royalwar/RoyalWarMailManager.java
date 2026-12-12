package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarCategory;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RoyalWarPayReward;
import com.camelgames.doomsdayserver.bean.mail.RoyalWarMail;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarUserPayScore;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagServer;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class RoyalWarMailManager {
    public static void checkWar() {
        // 准备期邮件 活动开启通知
        sendPrepareMail();
        // 战斗开始通知
        sendFightMail();
        // 未领奖邮件
        sendSettleMail();
        // 活动结束后个人奖励
        sendRewardMail();
    }



    private static void sendPrepareMail() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null || Time.nowInt() <= war.getStartTime() - 300) {
            return;
        }

        List<RoyalWarFlagServer> flags = RoyalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + RoyalWarFlagServer.EntryTableName + " where war_id = " + war.getId() + " and server_id=" + ConstantConfig.server_id
                + " and prepare_mail=0", RoyalWarFlagServer.class, new Object[] {});
        for (RoyalWarFlagServer flag : flags) {
            CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id).stream().forEach(userId -> {
                if (WorldUserManager.getInstance().isLocalUser(userId)) {
                    sendPrepareMail(userId, war.getId(), war.getStatus());
                }
            });
            flag.setPrepareMail(Time.nowInt());
            RoyalWarDbToolManager.instance.getWriteDbTool().update(flag);
//            RoyalWarDbToolManager.instance.getWriteDbTool().executeUpdate("update " + RoyalWarFlagServer.EntryTableName + " set prepare_mail = " + flag.getPrepareMail() + " where id =" + flag.getId(), new Object[] {});

        }
    }

    private static void sendPrepareMail(long userId, long warId, RoyalWarStatus status) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.Prepare);
        mail.setWarId(warId);
        mail.setStatus(status);
        MailService.instance.createNewMail(mail);
    }

    private static void sendFightMail(long userId, long warId, RoyalWarStatus status) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.FightStart);
        mail.setWarId(warId);
        mail.setStatus(status);
        MailService.instance.createNewMail(mail);
    }

    private static void sendSettleMail() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null || Time.nowInt() <= war.getFight3End() + 300) {
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            LoggerService.debug("RoyalWarMailManager sendSettleMail act null {}", war.getActivityId());
            return;
        }
        List<RoyalWarPayReward> scoreConfs = conf.getPayRewards();
        List<RoyalWarFlagServer> flags = RoyalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + RoyalWarFlagServer.EntryTableName + " where war_id = " + war.getId() + " and server_id=" + ConstantConfig.server_id
                + " and settle=0", RoyalWarFlagServer.class, new Object[] {});
        LoggerService.debug("RoyalWarMailManager sendSettleMail flags {}", flags.size());
        for (RoyalWarFlagServer flag : flags) {
            List<RoyalWarUserPayScore> scores = RoyalWarService.instance.findPayScores(war.getActivityId());
            for (RoyalWarUserPayScore score : scores) {
                List<Reward> rewards = Lists.newArrayList();
                for (int i = 0; i < scoreConfs.size(); i++) {
                    RoyalWarPayReward scoreConf = scoreConfs.get(i);
                    int status = score.getStatus().get(i);
                    if (status == 0 && score.getScore() >= scoreConf.getPoint()) {
                        rewards = RewardUtil.combine(rewards, scoreConf.getRewards());
                        score.getStatus().set(i, 1);
                    }
                }
                if (rewards.size() > 0) {
                    sendUnRewardedMail(score.getUserId(), score.getScore(), war.getId(), war.getStatus(), rewards);
                    RoyalWarService.instance.update(score);
                    CommonResponse.getUpdate(score.getUserId()).actTips = ActivityTipService.getTips(score.getUserId());
                }
            }
            flag.setSettle(Time.nowInt());
            RoyalWarDbToolManager.instance.getWriteDbTool().update(flag);
        }
    }

    private static void sendUnRewardedMail(long userId, long score, long warId, RoyalWarStatus status, List<Reward> rewards) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.FinishedUnrewardTask);
        mail.setUserScore(score);
        mail.setWarId(warId);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setStatus(status);
        MailService.instance.createRewardMail(mail);
    }

    private static void sendFightMail() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null || Time.nowInt() <= war.getFight1S1() - 300) {
            return;
        }
        RoyalWarStatus status = war.getStatus();
        String column = "";
        if (RoyalWarStatus.inFight1Status(status)) {
            column = "start_mail1";
        } else if (RoyalWarStatus.inFight2Status(status)) {
            column = "start_mail2";
        } else if (RoyalWarStatus.inFight3Status(status)) {
            column = "start_mail3";
        }
        if (StringUtils.isEmpty(column)) {
            return;
        }
        List<RoyalWarFlagServer> flags = RoyalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + RoyalWarFlagServer.EntryTableName + " where war_id = " + war.getId() + " and server_id=" + ConstantConfig.server_id
                + " and " + column + "=0", RoyalWarFlagServer.class, new Object[] {});
        for (RoyalWarFlagServer flag : flags) {

            CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id).stream().forEach(userId -> {
                if (WorldUserManager.getInstance().isLocalUser(userId)) {
                    sendFightMail(userId, war.getId(), war.getStatus());
                }
            });

            if (RoyalWarStatus.inFight1Status(status)) {
                flag.setStart1Mail(Time.nowInt());
            } else if (RoyalWarStatus.inFight2Status(status)) {
                flag.setStart2Mail(Time.nowInt());
            } else if (RoyalWarStatus.inFight3Status(status)) {
                flag.setStart3Mail(Time.nowInt());
            }
            RoyalWarDbToolManager.instance.getWriteDbTool().update(flag);
//            RoyalWarDbToolManager.instance.getWriteDbTool().executeUpdate("update " + RoyalWarFlagServer.EntryTableName + " set prepare_mail = " + flag.getPrepareMail() + " where id =" + flag.getId(), new Object[] {});

        }
    }

    public static void sendUpGradeMail(long userId, RoyalWarStatus status, long warId, long score, int rank, List<Reward> rewards) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setWarId(warId);
        mail.setStatus(status);
        mail.setUserScore(score);
        mail.setRank(rank);
        if (rewards == null || rewards.size() == 0) {
            mail.setCategory(RoyalWarCategory.UpGradeWithoutReward);
            MailService.instance.createNewMail(mail);
        } else {
            mail.setReward(RewardUtil.toList(rewards));
            mail.setCategory(RoyalWarCategory.UpGrade);
            MailService.instance.createRewardMail(mail);
        }
    }

    public static void sendOutMail(long userId, RoyalWarStatus status, long warId, long score, int rank, long upScore, int upRank) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setWarId(warId);
        mail.setStatus(status);
        mail.setUserScore(score);
        mail.setRank(rank);
        mail.setUpLimit(upRank);
        mail.setUpScore(upScore);
        mail.setCategory(RoyalWarCategory.Out);
        MailService.instance.createNewMail(mail);
    }

    public static void sendStageEndMail(long userId, RoyalWarStatus status, long warId, long score) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setWarId(warId);
        mail.setStatus(status);
        mail.setUserScore(score);
        mail.setCategory(RoyalWarCategory.StageEnd);
        MailService.instance.createNewMail(mail);
    }


    public static void sendStageEndMail() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            LoggerService.debug("RoyalWarMailManager sendRewardMail act null {}", war.getActivityId());
            return;
        }
        RoyalWarStatus curStatus = war.getStatus();
        if (curStatus == RoyalWarStatus.Wait2 || curStatus == RoyalWarStatus.Wait3) {
            RoyalWarDataManager.instance.refreshRank(war.getId());
            int fight = curStatus == RoyalWarStatus.Wait2 ? 1 : 2;
            List<ViewUserSimple> ranks = RoyalWarDataManager.instance.getFightRank(war.getId(), fight);
            for (ViewUserSimple rank : ranks) {
                if (WorldUserManager.getInstance().isLocalUser(rank.id)) {
                    sendStageEndMail(rank.id, curStatus, war.getId(), rank.commnRankScore);
                }
            }
        }

    }


    private static void sendRewardMail() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            LoggerService.debug("RoyalWarMailManager sendRewardMail act null {}", war.getActivityId());
            return;
        }

        RoyalWarStatus curStatus = war.getStatus();
        if (curStatus != RoyalWarStatus.Finish) {
            return;
        }
        List<RoyalWarFlagServer> flags = RoyalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + RoyalWarFlagServer.EntryTableName + " where war_id = " + war.getId() + " and server_id=" + ConstantConfig.server_id
                + " and finish_mail=0", RoyalWarFlagServer.class, new Object[] {});
        for (RoyalWarFlagServer flag : flags) {
            RoyalWarDataManager.instance.refreshRank(flag.getWarId());
            List<ViewUserSimple> ranks = RoyalWarDataManager.instance.getTotalRank(flag.getWarId(), conf.getPersonalRankMax());
            if (ranks.isEmpty()) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            int idx = 0;
            for (ViewUserSimple rank : ranks) {
                if (idx < 10) {
                    if (rank.allianceId > 0) {
                        sb.append("" + rank.commonRankIndex + "." + " #" + rank.serverId + "(" + rank.allianceShortName + ") " + " " + rank.name + "\n");
                    } else {
                        sb.append(""+ rank.commonRankIndex + "." + " #" + rank.serverId + rank.name + "\n");
                    }
                }
                idx++;
                List<RankRewardConf> rankConfs = conf.getRankRewards();
                for (RankRewardConf rankConf : rankConfs) {
                    if (rankConf.isCurrentReward(rank.commonRankIndex)) {
                        List<Reward> rewards = rankConf.getRewards();
                        if (rankConf.getCitySkin() != null && rankConf.getCitySkin().size() > 0) {
                            rewards = RewardUtil.combine(rankConf.getRewards(), rankConf.getCitySkin());
                        }
                        sendFinishRewardMail(rank.id, war.getId(), rank.commonRankIndex, rewards, curStatus);
                        if (WorldUserManager.getInstance().isLocalUser(rank.id)) {
                            UserAchieveService.instance.recordAch(rank.id, GameEnums.AchieveCate.GodOfRwWar, rank.commonRankIndex, null, null);
                            UserAchieveService.instance.recordAch(rank.id, GameEnums.AchieveCate.SilverGodOfRwWar, rank.commonRankIndex, null, null);
                        }
                        break;
                    }
                }
            }
            CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id).stream().forEach(sendUserId -> {
                if (WorldUserManager.getInstance().isLocalUser(sendUserId)) {
                    sendTop10Mail(sendUserId, war.getId(), curStatus, sb);
                }
            });

            flag.setFightFinish(Time.nowInt());
            RoyalWarDbToolManager.instance.getWriteDbTool().update(flag);
        }

    }

    private static void sendTop10Mail(long userId, long warId, RoyalWarStatus status, StringBuilder sb) {
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.UserTop10);
        mail.setWarId(warId);
        mail.setV3(sb.toString());
        mail.setStatus(status);
        MailService.instance.createNewMail(mail);
    }

    private static void sendFinishRewardMail(long userId, long warId, int rank, List<Reward> rewards, RoyalWarStatus status) {
        if (rewards.isEmpty()) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.RankReward);
        mail.setWarId(warId);
        mail.setRank(rank);
        mail.setStatus(status);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendJoinReward(long userId, long warId, long score, List<Reward> rewards, RoyalWarStatus status) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.JoinReward);
        mail.setWarId(warId);
        mail.setStatus(status);
        mail.setUserScore(score);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendReturnItemMail(long userId, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        RoyalWarMail mail = new RoyalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.RoyalWar);
        mail.setCategory(RoyalWarCategory.ReturnItem);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createNewMail(mail);
    }

    public static String sendTestAllMail(long userId) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            return "当前没有活动";
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            return "活动配置有错， activity=" + war.getActivityId();
        }
        // 1. 准备期
        sendPrepareMail(userId, war.getId(), RoyalWarStatus.Wait1);
        // 2. 战斗首次开启
        sendFightMail(userId, war.getId(), RoyalWarStatus.Wait1);
        sendFightMail(userId, war.getId(), RoyalWarStatus.Wait2);
        sendFightMail(userId, war.getId(), RoyalWarStatus.Wait3);
        // 3. 晋级邮件，晋级但没有奖励邮件
        sendUpGradeMail(userId, RoyalWarStatus.Fight1S2, war.getId(), 100000, 1, conf.getStageRewards().get(2));
        sendUpGradeMail(userId, RoyalWarStatus.Fight2S2, war.getId(), 100000, 1, null);
        // 4. 淘汰邮件
        long upScore = RoyalWarStatus.UpScoreMap().getOrDefault(RoyalWarStatus.Fight2S2, 0l);
        int upRank = RoyalWarStatus.UpRankMap().getOrDefault(RoyalWarStatus.Fight2S2, 0);
        sendOutMail(userId, RoyalWarStatus.Fight1S3, war.getId(), 100000, 300, upScore, upRank);
        // 5. 任务未领奖邮件
        List<RoyalWarPayReward> scoreConfs = conf.getPayRewards();
        List<Reward> rewards = Lists.newArrayList();
        for (int i = 0; i < scoreConfs.size(); i++) {
            RoyalWarPayReward scoreConf = scoreConfs.get(i);
            rewards = RewardUtil.combine(rewards, scoreConf.getRewards());
        }
        sendUnRewardedMail(userId, 10000, war.getId(), RoyalWarStatus.Finish, rewards);
        // 6. 前十邮件
        List<ViewUserSimple> ranks = RoyalWarDataManager.instance.getTotalRank(war.getId(), conf.getPersonalRankMax());
        StringBuilder sb = new StringBuilder();
        int idx = 0;
        for (ViewUserSimple rank : ranks) {
            if (idx < 10) {
                if (rank.allianceId > 0) {
                    sb.append("" + rank.commonRankIndex + "." + " #" + rank.serverId + "(" + rank.allianceShortName + ") " + " " + rank.name + "\n");
                } else {
                    sb.append("" + rank.commonRankIndex + "." + " #" + rank.serverId + rank.name + "\n");
                }
            }
            idx++;
        }
        sendTop10Mail(userId, war.getId(), RoyalWarStatus.Finish, sb);
        // 7. 参与奖励
        sendJoinReward(userId, war.getId(), ConfigManager.getInstance().getRoyalWarConstantConf().getNeedScore(), conf.getStageRewards().get(1), RoyalWarStatus.Fight1S1);
        // 8. 排名奖励
        RankRewardConf rankConf = conf.getRankRewards().get(0);
        List<Reward> rankRewards = rankConf.getRewards();
        if (rankConf.getCitySkin() != null && rankConf.getCitySkin().size() > 0) {
            rankRewards = RewardUtil.combine(rankConf.getRewards(), rankConf.getCitySkin());
        }
        sendFinishRewardMail(userId, war.getId(), 1, rankRewards, RoyalWarStatus.Finish);
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.GodOfRwWar, 1, null, null);
        }
        return "";
    }

}
