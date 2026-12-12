package com.camelgames.doomsdayserver.expeditionwar;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.mail.ExpeditionWarMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.bean.mail.SurvivalWarMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionWarRewardConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarCate;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfoExt;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyActive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyPassive;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ExpeditionWarMailManager {

    public static void checkWar() {
        List<Long> activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        tryCreateSeasonStartMail(activeUserIds);
        tryCreateMatchSuccMail(activeUserIds);
        tryCreateLoopStartMail(activeUserIds);
        tryCreateBattleStartMail(activeUserIds);
        tryCreateBattleEndMail(activeUserIds);
        tryCreateLoopEndMail(activeUserIds);
        tryCreateSemiMail(activeUserIds);
        tryCreateFinalsMail(activeUserIds);
        tryCreateTop16Mail(activeUserIds);
        tryCreateTop4Mail(activeUserIds);
        tryCreateTop1Mail(activeUserIds);
        tryCreateBetRetMail();
        tryCreateLoopEndAlliMail();
        tryCreateSeasonMail(activeUserIds);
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

    public static void createSpyActiveMail(ViewLWMailSpyActive active) {
        long oldMailId = active.id;
        SpyActiveMail spyMail = SpyActiveMail.fromLw(active);
        spyMail.setId(0);
        spyMail.setLegendReportId(oldMailId);
        MailService.instance.createNewMail(spyMail);
    }

    public static void createSpyPassiveMail(ViewLWMailSpyPassive passive) {
        long oldMailId = passive.id;
        SpyPassiveMail spyMail = SpyPassiveMail.fromLw(passive);
        spyMail.setId(0);
        spyMail.setLegendReportId(oldMailId);
        MailService.instance.createNewMail(spyMail);
    }

    private static ExpeditionWarMail tryCreateMailExpeditionWarMail(long userId) {
        ExpeditionWarMail mail = new ExpeditionWarMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ExpeditionWar);
        return mail;
    }

    /**
     * 首次开启  时间：上个赛季远征季后赛决赛开启  标题：王国新纪元 
     * 内容：尊敬的领主，您所在的王国即将进入王国远征新纪元。您所在的王国将自动参与王国远征赛季，与其他王国争夺王国远征赛季的霸主。祝您们取得最终的胜利。/n同时，随着王国远征赛季的开启，本王国王城争夺战将调整为两周一次，获得王位的国王任期将由原本的1周调整为2周。
     */
    public static void tryCreateFirstOpenMail(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext == null || ext.isInitExpeditionWar())
            return;
        ExpeditionServerInfoExt infoExt = ExpeditionWarDataManager.instance.getInfoExt();
        if (infoExt == null || !infoExt.isOpenExpedition()) {
            return;
        }

        ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
        mail.setWarCate(ExpeditionWarCate.FirstOpen);
        MailService.instance.createNewMail(mail);

        ext.setInitExpeditionWar(true);
        AccountExtService.instance.update(ext);
    }

    /**
     * 赛季开启  时间：远征赛季正式开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，$0的王国远征新的赛季已开启，您们将与其他王国一起争夺本赛季的霸主。祝您们取得赛季最终的胜利。  $0：星球初始名称 
     * $1：当前的序列
     */
    public static void tryCreateSeasonStartMail(List<Long> activeUserIds) {
        List<ExpeditionWarFlagSeason> flags = ExpeditionWarDbToolManager.instance.findSeasonStartFlagList();
        for (ExpeditionWarFlagSeason flag : flags) {
            String kingdomStr = ExpeditionWarDataManager.instance.getKingdomStr(flag.getServerId());
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.SeasonStart);
                mail.setSeasonIdx(flag.getSeasonIdx());
                mail.setValue1(kingdomStr);
                MailService.instance.createNewMail(mail);
            }
            flag.setStartTip(1);
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(flag);
        }
    }

    /**
     * 比赛匹配成功  时间：每轮比赛匹配完成时间点  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，王国远征的战斗即将开启，战场上您将遇到来自其他王国的领主:\n$0。打败他们赢得最终的胜利。
     */
    public static void tryCreateMatchSuccMail(List<Long> activeUserIds) {
        String sql = "select s.* from " + ExpeditionWarFlagServer.EntryTableName + " s, " + ExpeditionWar.EntryTableName + " w where s.server_id=" + ConstantConfig.server_id
                + " and s.match_tip=0 and s.war_id=w.id and w.fight1<" + (Time.nowLong() + GlobalConf.instance.getExpeditionWarMatchTime() * Time.Second);
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
        for (ExpeditionWarFlagServer flag : flags) {
            List<Integer> svrIds = ExpeditionWarDbToolManager.instance.findMathSuccSvrIds(flag.getWarId());
            if (svrIds.isEmpty())
                continue;
            String mathStr = "";
            for (int svrId : svrIds) {
                mathStr += ExpeditionWarDataManager.instance.getKingdomStr(svrId) + "\n";
            }
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.MatchSucc);
                mail.setWarType(flag.getWarType());
                mail.setWarId(flag.getWarId());
                mail.setSeasonIdx(flag.getSeasonIdx());
                mail.setLoopIdx(flag.getLoopIdx());
                mail.setValue1(mathStr);
                MailService.instance.createNewMail(mail);
            }
            flag.setMatchTip(1);
            ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "tryCreateMatchSuccMail");
        }
    }

    /**
     * 季前赛每轮开启  时间：远征赛季正式开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，王国远征第$0赛季季前赛第$1轮将在1小时后开启。祝您们取得本轮战斗的胜利。  $0：赛季  $1：季前赛轮数
     */
    public static void tryCreateLoopStartMail(List<Long> activeUserIds) {
        String sql = "select s.* from " + ExpeditionWarFlagServer.EntryTableName + " s, " + ExpeditionWar.EntryTableName + " w where s.server_id=" + ConstantConfig.server_id
                + " and s.start_tip=0 and s.war_id=w.id and w.fight1<" + (Time.nowLong() + Time.Hour);
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
        for (ExpeditionWarFlagServer flag : flags) {
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.LoopStart);
                mail.setWarType(flag.getWarType());
                mail.setWarId(flag.getWarId());
                mail.setSeasonIdx(flag.getSeasonIdx());
                mail.setLoopIdx(flag.getLoopIdx());
                MailService.instance.createNewMail(mail);
            }
            flag.setStartTip(1);
            ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "tryCreateLoopStartMail");
        }
    }

    /**
     * 每场战斗开启  时间：每场战斗开启前15分钟  标题：王国远征第$0赛季 
     * 文本内容1：尊敬的领主，王国远征$0(季前赛)第$1轮第$2场战斗将在15分钟后开始，请集结部队做好准备，我们将战场上迎战来自其他王国的领主。 
     * 文本内容2：尊敬的领主，王国远征$0(初赛/决赛)战斗将在15分钟后开始，请集结部队做好准备，我们将战场上迎战来自其他王国的领主。
     */
    public static void tryCreateBattleStartMail(List<Long> activeUserIds) {
        List<Integer> battleIdxs = Lists.newArrayList(1, 2, 3);
        for (int battleIdx : battleIdxs) {
            String sql = "select s.* from " + ExpeditionWarFlagServer.EntryTableName + " s, " + ExpeditionWar.EntryTableName + " w where s.server_id=" + ConstantConfig.server_id + " and s.battle"
                    + battleIdx + "_tip=0 and s.war_id=w.id and w.fight" + battleIdx + "<=" + (Time.nowLong() + Time.Minute * 15);
            List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
            for (ExpeditionWarFlagServer flag : flags) {
                for (long userId : activeUserIds) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu == null) {
                        continue;
                    }
                    ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                    mail.setWarCate(ExpeditionWarCate.BattleStart);
                    mail.setWarType(flag.getWarType());
                    mail.setWarId(flag.getWarId());
                    mail.setSeasonIdx(flag.getSeasonIdx());
                    mail.setLoopIdx(flag.getLoopIdx());
                    mail.setBattleIdx(battleIdx);
                    MailService.instance.createNewMail(mail);
                }
                flag.setBattleTip(battleIdx);
                ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "tryCreateBattleStartMail");
            }
        }
    }

    /**
     * 每场战斗结束后发送个人奖励  时间：每场战斗结束  标题：王国远征个人奖励 
     * 内容1：尊敬的领主，恭喜您在王国远征$0(季前赛)第$1轮第$2场战斗中获得远征积分$3,为了表彰您的卓越战绩,我们特地为您准备了丰厚的奖励！ 
     * 内容2：尊敬的领主，恭喜您在王国远征$0(初赛/决赛)战斗中获得远征积分$1,为了表彰您的卓越战绩,我们特地为您准备了丰厚的奖励！
     */
    public static void tryCreateBattleEndMail(List<Long> activeUserIds) {
        List<Integer> battleIdxs = Lists.newArrayList(1, 2, 3);
        for (int battleIdx : battleIdxs) {
            String sql = "select s.* from " + ExpeditionWarFlagServer.EntryTableName + " s, " + ExpeditionWar.EntryTableName + " w where s.server_id=" + ConstantConfig.server_id + " and s.reward"
                    + battleIdx + "_tip=0 and s.war_id=w.id and w.fight" + battleIdx + "_end<" + (Time.nowLong() - Time.Minute * 3);
            List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
            for (ExpeditionWarFlagServer flag : flags) {
                Map<Long, Long> userScoreMap = ExpeditionWarDbToolManager.instance.findUserScoreByWarIdAndBattleIdx(flag.getWarId(), battleIdx);
                for (long userId : activeUserIds) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu == null) {
                        continue;
                    }
                    long userScore = userScoreMap.containsKey(userId) ? userScoreMap.get(userId) : 0l;
                    if (userScore == 0) {
                        continue;
                    }
                    ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                    mail.setWarCate(ExpeditionWarCate.BattleEnd);
                    mail.setWarType(flag.getWarType());
                    mail.setWarId(flag.getWarId());
                    mail.setSeasonIdx(flag.getSeasonIdx());
                    mail.setLoopIdx(flag.getLoopIdx());
                    mail.setBattleIdx(battleIdx);
                    mail.setValue1("" + userScore);

                    List<Reward> rewards = ExpeditionWarRewardConfManager.getUserBattleEndReward(userScore);
                    mail.setReward(RewardUtil.toList(rewards));
                    if (rewards.isEmpty()) {
                        MailService.instance.createNewMail(mail);
                    } else {
                        MailService.instance.createRewardMail(mail);
                        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                        if(rewardPopularity > 0) {
                            if (wu != null) {
                                PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.expeditionWar, rewardPopularity, rewardPopularity);
                            }
                        }
                    }
                }
                flag.setRewardTip(battleIdx);
                ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "tryCreateBattleEndMail");
            }
        }
    }

    /**
     * 每轮战斗结束后发送王国奖励  时间：每轮战斗第三场战斗结束  标题：王国远征王国奖励 
     * 内容1：尊敬的领主，恭喜您的王国在王国远征$0(季前赛)第$1轮第$2场获得第$4名,为了表彰您的卓越战绩,我们特地为您准备了丰厚的奖励！ 
     * 内容2：尊敬的领主，恭喜您的王国在王国远征$0(初赛/决赛)战斗中获得第$1名,为了表彰您的卓越战绩,我们特地为您准备了丰厚的奖励！
     */
    public static void tryCreateLoopEndMail(List<Long> activeUserIds) {
        String sql = "select s.* from " + ExpeditionWarFlagServer.EntryTableName + " s, " + ExpeditionWar.EntryTableName + " w where s.server_id=" + ConstantConfig.server_id
                + " and s.end_tip=0 and s.war_id=w.id and w.fight3_end<" + (Time.nowLong() - Time.Minute * 2);
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
        for (ExpeditionWarFlagServer flag : flags) {
            List<Integer> serverList = ExpeditionWarDbToolManager.instance.findServerOrderByWarScore(flag.getWarId());
            if (!serverList.contains(flag.getServerId()))
                continue;
            List<Long> joinedUsers = ExpeditionWarDbToolManager.instance.getJoinUserByWarId(flag.getWarId());
            int rank = serverList.indexOf(flag.getServerId()) + 1;
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.LoopEnd);
                mail.setWarType(flag.getWarType());
                mail.setWarId(flag.getWarId());
                mail.setSeasonIdx(flag.getSeasonIdx());
                mail.setLoopIdx(flag.getLoopIdx());
                mail.setValue1("" + rank);
                mail.setReward(RewardUtil.toList(ExpeditionWarRewardConfManager.getRealmLoopEndReward(rank, joinedUsers.contains(userId))));
                if (mail.getReward().isEmpty()) {
                    MailService.instance.createNewMail(mail);
                } else {
                    MailService.instance.createRewardMail(mail);
                }
            }
            flag.setEndTip(1);
            ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "tryCreateLoopEndMail");
        }
    }

    private static List<Integer> findTopSvrs(JdbcDBTool dbTool, String sql) {
        List<Integer> topSvrs = Lists.newArrayList();
        dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    try {
                        int serverId = rs.getInt("server_id");
                        topSvrs.add(serverId);
                    } catch (Exception exp) {
                        LoggerService.error("load white_list_word error.", exp);
                    }
                }
                return null;
            }
        });
        return topSvrs;
    }

    /**
     * 进入季后赛初赛  时间：季后赛初赛开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，恭喜您的王国在王国远征第$0赛季的季前赛中获得第$1名，顺利晋级季后赛初赛，祝您们取得最终的胜利，成为王者。  $0：赛季数
     *  $1：王国季前赛最后的名次  邮件下方有前往按键，点击后打开活动界面。
     * 
     * 未进入季后赛初赛  时间：季后赛初赛开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，恭喜您的王国在王国远征第$0赛季的季前赛中获得第$1名，但是很遗憾没有晋级季后赛初赛，祝您们再以后的赛季取得最终的胜利，成为王者。您也可以在季后赛选择您支持的王国，赢取丰厚的助威奖励。
     *  $0：赛季数  $1：王国季前赛最后的名次
     */
    public static void tryCreateSemiMail(List<Long> activeUserIds) {
        List<ExpeditionWarFlagSeason> seasonFlags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName
                + " where semi_tip=0 and server_id=" + ConstantConfig.server_id, ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Map> semi = ExpeditionWarDbToolManager.instance.getReadDbTool().getList("select server_id, no_use from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag
                    .getSeasonIdx() + " and activity_id=" + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Semi.id(), new Object[] {});
            if (semi.isEmpty()) {
                continue;
            }
            Map<Integer, Boolean> noUseMap = Maps.newHashMap();
            for (Map row : semi) {
                int svr_id = ((Number) row.get("server_id")).intValue();
                boolean no_use = (Boolean) row.get("no_use");
                noUseMap.put(svr_id, no_use);
            }
            List<Integer> orders = findTopSvrs(ExpeditionWarDbToolManager.instance.getReadDbTool(),
                    "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                            + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag.getSeasonIdx()
                            + " and activity_id=" + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Preseason.id()
                            + " group by server_id order by totalWarScore desc, totalScore desc, server_id asc");
            if (!orders.contains(ConstantConfig.server_id)) {
                continue;
            }

            int rank = orders.indexOf(ConstantConfig.server_id) + 1;
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(noUseMap.get(ConstantConfig.server_id) ? ExpeditionWarCate.SemiFail : ExpeditionWarCate.SemiSucc);
                mail.setWarType(ExpeditionWarType.Preseason);
                mail.setSeasonIdx(seasonFlag.getSeasonIdx());
                mail.setValue1("" + rank);
                MailService.instance.createNewMail(mail);
            }

            seasonFlag.setSemiTip(1);
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(seasonFlag);
        }
    }

    /**
     * 进入季后赛决赛  时间：季后赛决赛开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，恭喜您的王国在王国远征第$0赛季的季后赛初赛中获得第$1名，顺利晋级决赛，祝您们取得最终的胜利，成为王者。  $0：赛季数 
     * $1：初赛名次
     * 
     * 未进入季后赛决赛  时间：季后赛决赛开启  标题：王国远征第$0赛季 
     * 内容：尊敬的领主，恭喜您的王国在王国远征第$0赛季的季后赛初赛中获得第$1名，但是很遗憾没有进入决赛，祝您们再以后的赛季取得最终的胜利，成为王者。您也可以在决赛选择您支持的王国，赢取丰厚的助威奖励。
     *  $0：赛季数  $1：王国季前赛最后的名次
     */
    public static void tryCreateFinalsMail(List<Long> activeUserIds) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<ExpeditionWarFlagSeason> seasonFlags = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where final_tip=0 and semi_tip=1 and server_id="
                + ConstantConfig.server_id, ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Map> finals = dbTool.getList("select server_id, no_use from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag.getSeasonIdx() + " and activity_id="
                    + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Finals.id(), new Object[] {});
            if (finals.isEmpty()) {
                continue;
            }
            List<Integer> orders = findTopSvrs(ExpeditionWarDbToolManager.instance.getReadDbTool(),
                    "select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                            + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag.getSeasonIdx()
                            + " and activity_id=" + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Semi.id()
                            + " group by server_id order by totalWarScore desc, totalScore desc, server_id asc");
            if (!orders.contains(ConstantConfig.server_id)) {
                continue;
            }
            Map<Integer, Boolean> noUseMap = Maps.newHashMap();
            for (Map row : finals) {
                int svr_id = ((Number) row.get("server_id")).intValue();
                boolean no_use = (Boolean) row.get("no_use");
                noUseMap.put(svr_id, no_use);
            }
            seasonFlag.setFinalTip(1);
            int rank = orders.indexOf(ConstantConfig.server_id) + 1;
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(noUseMap.get(ConstantConfig.server_id) ? ExpeditionWarCate.FinalFail : ExpeditionWarCate.FinalSucc);
                mail.setWarType(ExpeditionWarType.Semi);
                mail.setSeasonIdx(seasonFlag.getSeasonIdx());
                mail.setValue1("" + rank);
                MailService.instance.createNewMail(mail);
            }

            
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(seasonFlag);
        }
    }

    /**
     *  时间：季后赛决赛第三场结束  标题：王国远征第$0赛季  内容：恭喜以下王国顺利晋级初赛!
     */
    public static void tryCreateTop16Mail(List<Long> activeUserIds) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<ExpeditionWarFlagSeason> seasonFlags = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where top16_tip=0 and server_id=" + ConstantConfig.server_id,
                ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Integer> semi = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag.getSeasonIdx()
                    + " and activity_id=" + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Semi.id() + " and no_use=false", Integer.class);
            if (semi.isEmpty()) {
                continue;
            }

            StringBuilder sb = new StringBuilder();
            for (int svrId : semi) {
                sb.append(ExpeditionWarDataManager.instance.getKingdomStr(svrId) + "\n");
            }
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.Top16);
                mail.setSeasonIdx(seasonFlag.getSeasonIdx());
                mail.setValue1(sb.toString());
                MailService.instance.createNewMail(mail);
            }

            seasonFlag.setTop16Tip(1);
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(seasonFlag);
        }
    }

    /**
     *  时间：季后赛决赛第三场结束  标题：王国远征第$0赛季  内容：尊敬的领主，恭喜以下王国顺利晋级决赛!
     */
    public static void tryCreateTop4Mail(List<Long> activeUserIds) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<ExpeditionWarFlagSeason> seasonFlags = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where top4_tip=0 and server_id=" + ConstantConfig.server_id,
                ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<Integer> finals = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonFlag.getSeasonIdx()
                    + " and activity_id=" + seasonFlag.getActivityId() + " and war_type=" + ExpeditionWarType.Finals.id() + " and no_use=false", Integer.class);
            if (finals.isEmpty()) {
                continue;
            }

            StringBuilder sb = new StringBuilder();
            for (int svrId : finals) {
                sb.append(ExpeditionWarDataManager.instance.getKingdomStr(svrId) + "\n");
            }
            for (long userId : activeUserIds) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                mail.setWarCate(ExpeditionWarCate.Top4);
                mail.setSeasonIdx(seasonFlag.getSeasonIdx());
                mail.setValue1(sb.toString());
                MailService.instance.createNewMail(mail);
            }

            seasonFlag.setTop4Tip(1);
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(seasonFlag);
        }
    }

    /**
     *  时间：季后赛决赛第三场结束  标题：王国远征第$0赛季  内容：尊敬的领主，恭喜以下王国顺利晋级决赛!
     */
    public static void tryCreateTop1Mail(List<Long> activeUserIds) {
        List<ExpeditionWarFlagSeason> seasonFlags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName
                + " where top1_tip=0 and server_id=" + ConstantConfig.server_id, ExpeditionWarFlagSeason.class, new Object[] {});
        for (ExpeditionWarFlagSeason seasonFlag : seasonFlags) {
            List<ExpeditionWar> wars = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWar.EntryTableName + " where war_type=" + ExpeditionWarType.Finals
                    .id() + " and season_idx=" + seasonFlag.getSeasonIdx() + " and activity_id=" + seasonFlag.getActivityId() + " and win_server>0", ExpeditionWar.class, new Object[] {});
            if (wars.isEmpty()) {
                continue;
            }

            for (ExpeditionWar war : wars) {
                String top10Str = getTop10SvrStr(war.getActivityId(), war.getSeasonIdx());
                String str = ExpeditionWarDataManager.instance.getKingdomStr(war.getWinServer());
                for (long userId : activeUserIds) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu == null) {
                        continue;
                    }
                    ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                    mail.setWarCate(ExpeditionWarCate.Top1);
                    mail.setSeasonIdx(seasonFlag.getSeasonIdx());
                    mail.setValue1(str);
                    mail.setValue3(top10Str);
                    MailService.instance.createNewMail(mail);
                }
            }

            seasonFlag.setTop1Tip(1);
            ExpeditionWarDbToolManager.instance.updateSeasonFlag(seasonFlag);
        }
    }

    public static void tryCreateBetMail(long userId, long warId, long seasonIdx, long loopIdx, int betServer, int betMojo, String betStr, int orderId) {
        ExpeditionWar war = ExpeditionWarDataManager.instance.getWarMap().get(warId);
        ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
        mail.setWarCate(ExpeditionWarCate.Bet);
        if (war == null) {
            mail.setWarType(ExpeditionWarType.Semi);
        } else {
            mail.setWarType(war.getWarType());
        }
        mail.setWarId(warId);
        mail.setSeasonIdx(seasonIdx);
        mail.setLoopIdx(loopIdx);
        mail.setValue1(betStr);
        mail.setValue2("" + betMojo);
        mail.setValue3("" + orderId);
        MailService.instance.createNewMail(mail);
    }

    public static void tryCreateBetRetMail() {
        List<ExpeditionWarBet> flags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarBet.EntryTableName
                + " where ret_flag=0 and win_server>0 and server_id=" + ConstantConfig.server_id, ExpeditionWarBet.class, new Object[] {});
        for (ExpeditionWarBet flag : flags) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(flag.getUserId());
            if (wu == null) {
                continue;
            }
            String str = ExpeditionWarDataManager.instance.getKingdomStr(flag.getBetServer());
            ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(flag.getUserId());
            mail.setWarId(flag.getWarId());
            mail.setSeasonIdx(flag.getSeasonIdx());
            mail.setLoopIdx(flag.getLoopIdx());
            mail.setWarType(flag.getWarType());
            mail.setValue1(str);
            if (flag.getRetMojo() > 0) {
                mail.setWarCate(ExpeditionWarCate.BetSucc);
                List<Reward> rewards = Lists.newArrayList();
                rewards.add(new Reward(GlobalType.freeMojo.id(), flag.getRetMojo()));
                mail.setReward(RewardUtil.toList(rewards));
                MailService.instance.createRewardMail(mail);
            } else {
                mail.setWarCate(ExpeditionWarCate.BetFail);
                MailService.instance.createNewMail(mail);
            }
            mail.setValue3("" + flag.getOrderId());
            flag.setRetFlag(1);
            ExpeditionWarDbToolManager.instance.updateBetFlag(flag);
        }
    }

    public static void tryCreateLoopEndAlliMail() {
        String sql = "select distinct w.id from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagSeason.EntryTableName
                + " s where w.season_idx=s.season_idx and w.activity_id=s.activity_id and s.server_id=" + ConstantConfig.server_id + " and w.war_status in (" + ExpeditionWarStatus.WaitFinish.id()
                + "," + ExpeditionWarStatus.Finish.id() + ")";
        List<Long> warIds = ExpeditionWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList(sql, Long.class);
        if (warIds.isEmpty()) {
            return;
        }
        for (long warId : warIds) {
            List<ExpeditionWarFlagAlliance> flags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarFlagAlliance.EntryTableName
                    + " where rank_tip=0 and war_id=? and server_id=?", ExpeditionWarFlagAlliance.class, new Object[] { warId, ConstantConfig.server_id });
            if (flags.isEmpty())
                continue;

            StringBuilder top10Sb = new StringBuilder();
            List<ExpeditionAlliInfo> top10Allis = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select a.* from " + ExpeditionWarFlagAlliance.EntryTableName + " f, "
                    + ExpeditionAlliInfo.EntryTableName + " a where f.war_id=" + warId + " and f.alliance_id=a.id order by f.score1+f.score2+f.score3 desc, f.alliance_id asc limit 10",
                    ExpeditionAlliInfo.class, new Object[] {});
            for (ExpeditionAlliInfo temp : top10Allis) {
                top10Sb.append("#" + temp.getServerId() + " (" + temp.getShortName() + ")" + temp.getName() + "\n");
            }
            String top10Str = top10Sb.toString();
            List<Long> ranks = Lists.newArrayList();
            String ranksSql = "select alliance_id , (score1+score2+score3) totalscore from " + ExpeditionWarFlagAlliance.EntryTableName
                    + " where war_id=" + warId + " order by totalscore desc, alliance_id asc";
            ExpeditionWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().query(ranksSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            long allianceId = rs.getInt("alliance_id");
                            ranks.add(allianceId);
                        } catch (Exception exp) {
                            LoggerService.error("load tryCreateLoopEndAlliMail ranks error.", exp);
                        }
                    }
                    return null;
                }
            });
            
            List<Long> joinedUsers = ExpeditionWarDbToolManager.instance.getJoinUserByWarId(warId);
            for (ExpeditionWarFlagAlliance flag : flags) {
                int rank = ranks.indexOf(flag.getAllianceId()) + 1;
                int warType = flag.getWarType().id();
                int alliPopularity = ExpeditionWarRewardConfManager.getAlliLoopEndAlliPopularityReward(rank,warType);
                Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(flag.getAllianceId());
                for (long userId : userIds) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (wu == null) {
                        continue;
                    }
                    ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                    mail.setWarType(flag.getWarType());
                    mail.setWarId(flag.getWarId());
                    mail.setSeasonIdx(flag.getSeasonIdx());
                    mail.setLoopIdx(flag.getLoopIdx());
                    mail.setValue1("" + rank);
                    mail.setValue3(top10Str);
                    mail.setReward(RewardUtil.toList(ExpeditionWarRewardConfManager.getAlliLoopEndReward(rank, joinedUsers.contains(userId))));
                    if (mail.getReward().isEmpty()) {
                        mail.setWarCate(ExpeditionWarCate.LoopEndAlliNoReward);
                        MailService.instance.createNewMail(mail);
                    } else {
                        mail.setWarCate(ExpeditionWarCate.LoopEndAlliHasReward);
                        MailService.instance.createRewardMail(mail);
                    }
                }
                if(alliPopularity > 0) {
                	PopularityService.instance.addAlliancePopularity(flag.getAllianceId(), alliPopularity);
                	PopularityService.instance.log(0, flag.getAllianceId(), PopularityLogType.alliance, PopularityLogSource.expeditionWar, alliPopularity, alliPopularity);
                }
                flag.setRankTip(1);
                ExpeditionWarDbToolManager.instance.updateAlliFlag(flag);
            }
        }
    }

    private static void tryCreateSeasonMail(List<Long> activeUserIds) {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<Long> seasonIdxs = dbTool.getJdbcTemplate().queryForList("select distinct w.season_idx from " + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagSeason.EntryTableName
                + " s where w.season_idx=s.season_idx and s.server_id=" + ConstantConfig.server_id + " and w.war_type=" + ExpeditionWarType.Finals.id() + " and w.win_server>0", Long.class);
        for (long seasonIdx : seasonIdxs) {
            List<ExpeditionWarFlagSeason> flags = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id + " and season_idx="
                    + seasonIdx + " and (user_tip=0 or realm_tip=0)", ExpeditionWarFlagSeason.class, new Object[] {});
            if (flags.isEmpty()) {
                continue;
            }
            List<Map> userTipRanks = dbTool.getList("select f.user_id as id, max(greatest(f.score1, f.score2, f.score3)) as sor, u.server_id as svr from " + ExpeditionWarFlagUser.EntryTableName
                    + " f, " + ExpeditionUserInfo.EntryTableName + " u where u.id=f.user_id and f.season_idx=" + seasonIdx + " group by f.user_id order by sor desc , f.user_id asc limit "
                    + ExpeditionWarRewardConfManager.getExpeditionUserSeasonRewardLimitNum(), new Object[] {});
            List<Map> realmTipRanks = dbTool.getList("select server_id as svr, sum(war_score) as min_score, sum(score1+score2+score3) as max_score from " + ExpeditionWarFlagServer.EntryTableName
                    + " where season_idx=" + seasonIdx + " group by svr order by min_score desc, max_score desc, svr desc", new Object[] {});
            for (ExpeditionWarFlagSeason flag : flags) {
                if (flag.getUserTip() == 0) {
                    List<Long> top10UserIds = Lists.newArrayList();
                    for (Map row : userTipRanks) {
                        if (top10UserIds.size() >= 10) {
                            break;
                        }
                        long userId = ((Number) row.get("id")).longValue();
                        top10UserIds.add(userId);
                    }
                    String top10Str = getTop10UserStr(top10UserIds);

                    int rank = 1;
                    for (Map row : userTipRanks) {
                        long userId = ((Number) row.get("id")).longValue();
                        long score = ((Number) row.get("sor")).longValue();
                        int serverId = ((Number) row.get("svr")).intValue();
                        if (serverId == ConstantConfig.server_id) {
                            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                            if (wu == null) {
                                continue;
                            }
                            ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                            mail.setSeasonIdx(flag.getSeasonIdx());
                            mail.setValue1("" + rank);
                            mail.setValue2("" + score);
                            mail.setValue3(top10Str);
                            List<Reward> rewards = ExpeditionWarRewardConfManager.getUserSeasonEndReward(rank);
                            
                            mail.setReward(RewardUtil.toList(rewards));
                            if (rewards.isEmpty()) {
                                mail.setWarCate(ExpeditionWarCate.SeasonEndUserNoReward);
                                MailService.instance.createNewMail(mail);
                            } else {
                                mail.setWarCate(ExpeditionWarCate.SeasonEndUserHasReward);
                                MailService.instance.createRewardMail(mail);
                                int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                                if(rewardPopularity > 0) {
                                    if (wu != null) {
                                        PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.expeditionWar, rewardPopularity, rewardPopularity);
                                    }
                                }
                            }
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.GodOfExWar, rank, null, null);
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.SilverGodOfExWar, rank, null, null);
                        }
                        rank += 1;
                    }
                    flag.setUserTip(1);
                }
                if (flag.getRealmTip() == 0) {
                    String top10Str = getTop10SvrStr(flag.getActivityId(), flag.getSeasonIdx());
                    int rank = 1;
                    for (Map row : realmTipRanks) {
                        long score = ((Number) row.get("min_score")).longValue();
                        int serverId = ((Number) row.get("svr")).intValue();
                        if (serverId == ConstantConfig.server_id) {
                            for (long userId : activeUserIds) {
                                ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
                                mail.setSeasonIdx(flag.getSeasonIdx());
                                mail.setValue1("" + rank);
                                mail.setValue2("" + score);
                                mail.setValue3(top10Str);
                                List<Reward> rewards = ExpeditionWarRewardConfManager.getRealmSeasonEndReward(rank);
                                mail.setReward(RewardUtil.toList(rewards));
                                if (rewards.isEmpty()) {
                                    mail.setWarCate(ExpeditionWarCate.SeasonEndRealmNoReward);
                                    MailService.instance.createNewMail(mail);
                                } else {
                                    mail.setWarCate(ExpeditionWarCate.SeasonEndRealmHasReward);
                                    MailService.instance.createRewardMail(mail);
                                }
                            }
                        }
                        rank += 1;
                    }
                    flag.setRealmTip(1);
                }
                ExpeditionWarDbToolManager.instance.updateSeasonFlag(flag);
            }
        }
    }

    /**
     * v1=0上传成功,等待审核
     * 
     * v1=1审核成功
     * 
     * v1=2审核失败
     */
    public static void tryCreateSetStarMail(long userId, int v1) {
        ExpeditionWarMail mail = tryCreateMailExpeditionWarMail(userId);
        mail.setWarCate(ExpeditionWarCate.StarName);
        mail.setValue1("" + v1);
        MailService.instance.createNewMail(mail);
    }

    private static String getTop10UserStr(List<Long> userIds) {
        Map<Long, ExpeditionUserInfo> userMap = Maps.newHashMap();
        Map<Long, ExpeditionAlliInfo> alliMap = Maps.newHashMap();
        Set<Long> allianceIds = Sets.newHashSet();
        if (userIds.size() > 0) {
            List<ExpeditionUserInfo> userList = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionUserInfo.EntryTableName + " where id in (" + GameUtility
                    .convertListToString(userIds) + ")", ExpeditionUserInfo.class, new Object[] {});
            for (ExpeditionUserInfo user : userList) {
                userMap.put(user.getId(), user);
                allianceIds.add(user.getAllianceId());
            }
        }
        if (allianceIds.size() > 0) {
            List<ExpeditionAlliInfo> alliList = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionAlliInfo.EntryTableName + " where id in (" + GameUtility
                    .convertListToString(allianceIds) + ")", ExpeditionAlliInfo.class, new Object[] {});
            for (ExpeditionAlliInfo alli : alliList) {
                alliMap.put(alli.getId(), alli);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (long userId : userIds) {
            ExpeditionUserInfo user = userMap.get(userId);
            if (user == null) {
                continue;
            }
            sb.append("#" + user.getServerId() + " ");
            if (user.hasAlliance()) {
                ExpeditionAlliInfo alli = alliMap.get(user.getAllianceId());
                if (alli != null) {
                    sb.append("(" + alli.getShortName() + ")");
                }
            }
            sb.append(user.getName());
            sb.append("\n");
        }
        return sb.toString();
    }

    private static String getTop10SvrStr(long activityId, long seasonIdx) {
        List<Map> map = ExpeditionWarDbToolManager.instance.getReadDbTool().getList("select s.kingdom_name, s.id, sum(f.war_score) totalWarScore, sum(f.score1+f.score2+f.score3) totalScore from "
                + ExpeditionWarFlagServer.EntryTableName + " f, " + ExpeditionServerInfo.EntryTableName + " s where f.season_idx="
                + seasonIdx + " and f.activity_id=" + activityId
                + " and s.id=f.server_id group by f.server_id order by totalWarScore desc, totalScore desc limit 10", new Object[] {});
        StringBuilder sb = new StringBuilder();
        for (Map row : map) {
            String kingdomName = (String) row.get("kingdom_name");
            long svrId = ((Number) row.get("id")).longValue();
            sb.append(kingdomName.isEmpty() ? "#" + svrId : "#" + svrId + "(" + kingdomName + ")");
            sb.append("\n");

        }
        return sb.toString();
    }
    
    public static void sendReturnItemMail(long userId, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        ExpeditionWarMail mail = new ExpeditionWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.ExpeditionWar);
        mail.setWarCate(ExpeditionWarCate.ReturnItem);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createNewMail(mail);
    }

}
