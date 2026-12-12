package com.camelgames.doomsdayserver.threekingdom;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomMailType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.mail.AlliVsSimple;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.threekingdom.MailThreeKingdom;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkWarUserScore;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ThreeKingdomMailManager {

    /**
     * 预览阶段发送的通知本服的所有玩家的邮件
     * @param act
     * @param conf
     */
    public static boolean sendActivityOpenMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Object> ext = Maps.newHashMap();
        List<String> alls = Lists.newArrayList();
        List<ThreeKingdomAlliInfo> infos = ThreeKingdomDbToolManager.instance.findThreeKingdomAlliInfo(act.getActId(), ConstantConfig.server_id, conf.getServerMap().get(ConstantConfig.server_id));
        if(infos.size() == 0){
            LoggerService.debug("tk alliance info is null");
            return false;
        }
        ext.put("topN", infos.size());
        for (ThreeKingdomAlliInfo info : infos) {
            alls.add(info.getName());
            alls.add(info.getShortName());
         }
        ext.put("alli", alls);
        for (Long userId : userList) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            MailThreeKingdom mail = new MailThreeKingdom();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ThreeKingdom);
            mail.setNoticeType(GameEnums.ThreeKingdomMailType.Open);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setExt(JsonUtils.toString(ext));
            MailService.instance.createNewMail(mail);
        }
        return true;
    }

    /**
     * 发给参与初赛的联盟 尊敬的领主，初赛已经结束。经过激烈的战斗，您的联盟获得小组第$0名，为了表彰您的卓越战绩，我们特地为您准备了丰厚的奖励！
     * @param act
     * @param conf
     */
    public static void sendGroupResultRewardMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        for (int i = 0; i < conf.getGroupSize(); i++) {
            List<ViewAlliance> viewL = ThreeKingdomService.instance.getRankList(act, i+1, conf.getServerMap().get(ConstantConfig.server_id), true);
            for (int y = 0; y < viewL.size(); y++) {
                ViewAlliance view = viewL.get(y);
                if (view.serverId != ConstantConfig.server_id) {
                    continue;
                }
                ThreeKingdomActivityConf.RankRewardConf reConf = null;
                for (ThreeKingdomActivityConf.RankRewardConf rConf : conf.getAlliRankConfList()) {
                    if (rConf.isCurrentReward(y + 1)) {
                        reConf = rConf;
                        break;
                    }
                }
                if (reConf == null) {
                    reConf = conf.getAlliRankConfList().get(conf.getAlliRankConfList().size() - 1);
                }
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(view.id);
                for (AllianceMember member : members) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(member.getUserId());
                    if (wu == null) {
                        continue;
                    }
                    MailThreeKingdom mail = new MailThreeKingdom();
                    mail.setUserId(member.getUserId());
                    mail.setReceiver(member.getUserId());
                    mail.setMailType(MailType.ThreeKingdom);
                    mail.setNoticeType(ThreeKingdomMailType.GroupReward);


                    mail.setRank(y + 1);
                    GameLanguage toLan = WorldUserManager.getInstance().getLanguage(member.getUserId());
                    mail.setName(conf.getBase().getTitle(toLan));
                    if (member.getRank() == ConstantConfig.alliance_member_rank5 || member.getRank() == ConstantConfig.alliance_member_rank4) {
                        mail.setReward(RewardUtil.toList(reConf.getMasterReward()));
                    } else if (member.getJoinTime() >= Time.nowInt() - 7 * Time.DailyTime) {
                        mail.setReward(RewardUtil.toList(reConf.getRewardOther()));
                    } else {
                        mail.setReward(RewardUtil.toList(reConf.getRewards()));
                    }
                    MailService.instance.createRewardMail(mail);
                }

                if (reConf.getHonourBuildingGid() > 0 && AllianceBuildingConfManager.getInstance().isHonourBuilding(reConf.getHonourBuildingGid())) {
                    AllianceBuildingService.instance.createAllianceHonourBuilding(view.id, reConf.getHonourBuildingGid());
                }
                
                if(reConf.getAlliancePopularity() > 0) {
                	PopularityService.instance.addAlliancePopularity(view.id, reConf.getAlliancePopularity());
                	PopularityService.instance.log(0, view.id, PopularityLogType.alliance, PopularityLogSource.threekingdomWar, reConf.getAlliancePopularity(), reConf.getAlliancePopularity());
                }
            }
        }
    }

    /**
     * 小组赛结束时发送选中的积分赛的联盟列表数据
     * @param act
     * @param conf
     */
    public static boolean sendGroupChoosedAllisMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Object> ext = Maps.newHashMap();
        List<AlliVsSimple> list = Lists.newArrayList();
        List<ThreeKingdomAlliInfo> infos = ThreeKingdomDbToolManager.instance.findFinalWarChoosedAlliInfo(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id));
        if(infos.size() == 0){
            LoggerService.debug("tk alliance info is null");
            return false;
        }
        ext.put("topN", infos.size());
        for (ThreeKingdomAlliInfo info : infos) {
            AlliVsSimple r = new AlliVsSimple();
            r.setFullName(info.getName());
            r.setShortName(info.getShortName());
            r.setServerId(info.getServerId());
            list.add(r);
        }
        for (Long userId : userList) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            MailThreeKingdom mail = new MailThreeKingdom();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ThreeKingdom);
            mail.setNoticeType(ThreeKingdomMailType.FinalAlliChooses);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setAllilist(list);
            mail.setExt(JsonUtils.toString(ext));
            MailService.instance.createNewMail(mail);
        }
        return true;
    }

    /**
     * 发送积分赛奖励邮件,按照参赛的grade积分数值发送
     * @param act
     * @param conf
     */
    public static void sendFinalResultRewardMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        List<ThreeKingdomGrade> gradeList = ThreeKingdomDbToolManager.instance.getFinalAlliGradeMsg(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id));
        int size = gradeList.size();
        int rank =0;
        LoggerService.debug("threekingdom sendFinalResultRewardMail grade : {}", gradeList.size());
        for (int i=1; i<=size;i++) {
            ThreeKingdomGrade grade = gradeList.get(i-1);
            LoggerService.debug("threekingdom sendFinalResultRewardMail alli {} score {}", grade.getAllianceId(), grade.getFinalScore());
            rank = i;
            if (grade.getServerId() == ConstantConfig.server_id) {
                ThreeKingdomActivityConf.FinalScoreRewardConf finalScoreRewardConf = conf.getFinalsRewardConfMap().get(grade.getFinalScore());
                if (finalScoreRewardConf != null) {
                    sendMailToAlliMember(conf, grade, finalScoreRewardConf, rank);

                    //联盟荣耀建筑
                    if (finalScoreRewardConf.getHonourBuildingGid() > 0 && AllianceBuildingConfManager.getInstance().isHonourBuilding(finalScoreRewardConf.getHonourBuildingGid())) {
                        AllianceBuildingService.instance.createAllianceHonourBuilding(grade.getAllianceId(), finalScoreRewardConf.getHonourBuildingGid());
                    }
                    if(finalScoreRewardConf.getAlliancePopularity() > 0) {
                    	PopularityService.instance.addAlliancePopularity(grade.getAllianceId(), finalScoreRewardConf.getAlliancePopularity());
                    	PopularityService.instance.log(0, grade.getAllianceId(), PopularityLogType.alliance, PopularityLogSource.threekingdomWar, finalScoreRewardConf.getAlliancePopularity(), finalScoreRewardConf.getAlliancePopularity());
                    }
                }else {
                    LoggerService.error("Three kingdom has no level final reward conf:actId-{}, alliId-{},finalScore:{}", grade.getActId(), grade.getAllianceId(), grade.getFinalScore());
                }
            }

        }

    }

    private static void sendMailToAlliMember(ThreeKingdomActivityConf conf, ThreeKingdomGrade grade, ThreeKingdomActivityConf.FinalScoreRewardConf finalScoreRewardConf, int rank) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(grade.getAllianceId());
        for (AllianceMember member : members) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(member.getUserId());
            if (wu == null) {
                continue;
            }
            MailThreeKingdom mail = new MailThreeKingdom();
            mail.setUserId(member.getUserId());
            mail.setReceiver(member.getUserId());
            mail.setMailType(MailType.ThreeKingdom);
            mail.setNoticeType(ThreeKingdomMailType.FinalReward);

            mail.setScore1(grade.getFinalScore());
            mail.setRank(rank);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(member.getUserId());
            mail.setName(conf.getBase().getTitle(toLan));
            if (member.getRank() == ConstantConfig.alliance_member_rank5 || member.getRank() == ConstantConfig.alliance_member_rank4) {
                mail.setReward(RewardUtil.toList(finalScoreRewardConf.getMasterReward()));
            } else if (member.getJoinTime() >= Time.nowInt() - 7 * Time.DailyTime) {
                mail.setReward(RewardUtil.toList(finalScoreRewardConf.getRewardOther()));
            }  else {
                mail.setReward(RewardUtil.toList(finalScoreRewardConf.getRewards()));
            }
            MailService.instance.createRewardMail(mail);
        }
    }

    /**
     * 积分赛打完结果邮件
     * @param act
     * @param conf
     */
    public static void sendFinalResAllisMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Object> ext = Maps.newHashMap();
        List<AlliVsSimple> list = Lists.newArrayList();
        List<Map> infos = ThreeKingdomDbToolManager.instance.findFinalWarResAlliInfo(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id));

        if(infos.size()==0){
            LoggerService.error("Tk, sendFinalResAllisMail no data:{}", LocalDateTime.now());
            return;
        }
        LoggerService.debug("Tk, sendFinalResAllisMail push user size {} alli : {}", userList.size(), infos);
        for (Map map : infos) {
            AlliVsSimple r = new AlliVsSimple();
            r.setFullName((String)map.get("name"));
            r.setShortName((String)map.get("short_name"));
            r.setServerId(((Number)map.get("sid")).intValue());
            list.add(r);
        }

        ext.put("alli_size", conf.getAlliSize());
        for (long userId : userList) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            MailThreeKingdom mail = new MailThreeKingdom();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ThreeKingdom);
            mail.setNoticeType(ThreeKingdomMailType.FinalResult);
            mail.setAllilist(list);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setExt(JsonUtils.toString(ext));
            MailService.instance.createNewMail(mail);
        }
    }

    public static List<Reward> excludeIconBox(List<Reward> rewards) {
        List<Reward> rewardsExcludeInconBox = Lists.newArrayList();
        for (Reward reward : rewards) {
            if (!GlobalType.isIconBoxSkin(reward.getId())) {
                rewardsExcludeInconBox.add(reward);
            }
        }
        return rewardsExcludeInconBox;
    }

    public static void sendBoxIcon(long userId, List<Reward> rewards) {
        for (Reward reward : rewards) {
            if (GlobalType.isIconBoxSkin(reward.getId())) {
                directUseIconBox(userId, reward);
                break;
            }
        }
    }

    public static void directUseIconBox(long userId, Reward reward) {
        AbsIconBoxSkinProcessor processor = (AbsIconBoxSkinProcessor) ItemService.instance.getUsableItemProcessor(GlobalType.get(reward.getId()));
        processor.directUse(userId, reward.getLevel());
        RewardLog rewardLog = new RewardLog(processor.type().getId(), reward.getLevel(), 1);
        RequestContext.addRewardLog(userId, rewardLog);
    }

    public static void sendPersonalScoreMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        String sql = "select user_id, score from " + ThreeKingdomUserActScore.EntryTableName + " where act_id = " + act.getActId() + " and alli_group="
                + conf.getServerMap().get(ConstantConfig.server_id) + " and score >= " + GlobalConf.instance.getNewGvgRankHonour() + " order by score desc limit " + conf.getPersonalRankMax();
        List<Map> resultMap = ValleyWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {});

        List<String> names = Lists.newArrayList();
        if(resultMap!=null) {
            List<Map> firstTenMap = resultMap.size() >= 10 ? resultMap.subList(0, 10) : resultMap;
            firstTenMap.forEach(s -> {
                ThreeKingdomUserInfo warUser = ThreeKingdomDbToolManager.instance.findUser(((Number) s.get("user_id")).longValue());
                if(warUser!=null) {
                    names.add(String.format("(#%d)%s", warUser.getServerId(), warUser.getName()));
                }
            });
        }

        Map<String,Object> extParams = Maps.newHashMap();
        extParams.put("firstTenNames", names);

        int rank = 1;
        List<ThreeKingdomActivityConf.RankRewardConf> rankConfs = conf.getPerRankConfList();
        if (resultMap != null) {
            for (int i = 0; i < resultMap.size(); i++) {
                Map resultItem = resultMap.get(i);
                long userId = ((Number) resultItem.get("user_id")).longValue();
                int score = ((Number) resultItem.get("score")).intValue();
                if (WorldUserManager.getInstance().isLocalUser(userId)) {
                    for (ThreeKingdomActivityConf.RankRewardConf rankConf : rankConfs) {
                        if (rankConf.isCurrentReward(rank)) {
                            List<Reward> rewards = rankConf.getRewards();
                            sendBoxIcon(userId, rewards);
                            sendPersonalMail(conf, userId, excludeIconBox(rewards), score, rank, extParams);
                            int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                            if(rewardPopularity > 0) {
                                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                                if (wu != null) {
                                    PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.threekingdomWar, rewardPopularity, rewardPopularity);
                                }
                            }
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.GodOfTkWar, rank, null, null);
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.SilverGodOfTkWar, rank, null, null);
                            break;
                        }
                    }
                }
                rank++;
            }
        }
    }



    public static void sendPersonalMail(ThreeKingdomActivityConf conf, long userId, List<Reward> rewards, int score, int rank, Map<String,Object> ext) {
        MailThreeKingdom mail = new MailThreeKingdom();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ThreeKingdom);
        mail.setNoticeType(ThreeKingdomMailType.PersonalScore);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setReward(RewardUtil.toList(rewards));
        mail.setRank(rank);
        mail.setScore1(score);
        mail.setExt(JsonUtils.toString(ext));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAutoHuntTreasureMail(ThreeKingdomActivityConf conf, long userId, List<Reward> rewards, int keyNum) {
        MailThreeKingdom mail = new MailThreeKingdom();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ThreeKingdom);
        mail.setNoticeType(ThreeKingdomMailType.AutoHuntTreasure);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setScore1(keyNum);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendPersonalPhaseMail(ThreeKingdomAct act, ThreeKingdomActivityConf conf){
        List<TkWarUserScore> scores = ThreeKingdomService.instance.findUserCoinScores(act.getActId());


        List<ThreeKingdomActivityConf.ThreeKingdomScoreConf> scoreConfs = conf.getScoreConfs();
        for (TkWarUserScore s : scores) {
            List<Reward> rewards = Lists.newArrayList();
            boolean update = false;
            for (int i = 0; i < s.getStatus().size(); i++) {
                ThreeKingdomActivityConf.ThreeKingdomScoreConf scoreConf = scoreConfs.get(i);
                if (s.getScore() >= scoreConf.getPoint() && s.getStatus().get(i) == 0) {
                    rewards = RewardUtil.combine(rewards, scoreConf.getRewards());
                    s.getStatus().set(i, 1);
                    update = true;
                }
            }
            if (update) {
                ThreeKingdomService.instance.updateLocalDBEntry(s);
            }
            if (rewards.size() > 0) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(s.getUserId());
                if (wu == null) {
                    continue;
                }
                MailThreeKingdom mail = new MailThreeKingdom();
                mail.setUserId(s.getUserId());
                mail.setReceiver(s.getUserId());
                mail.setMailType(MailType.ThreeKingdom);
                mail.setNoticeType(ThreeKingdomMailType.PhaseScore);
                GameLanguage toLan = WorldUserManager.getInstance().getLanguage(s.getUserId());
                mail.setName(conf.getBase().getTitle(toLan));
                mail.setReward(RewardUtil.toList(rewards));
                mail.setScore1((int)s.getScore());
                MailService.instance.createRewardMail(mail);
            }
        }
    }

    public static void repatriateItemMail(Long userId, ThreeKingdomActivityConf conf, int itemId, int level, ThreeKingdomMailType type, String operateUserName, int nodeId) {
        MailThreeKingdom mail = new MailThreeKingdom();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ThreeKingdom);
        mail.setNoticeType(type);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        List<Integer> list = Lists.newArrayList();
        list.add(itemId);
        list.add(level);
        list.add(1);
        mail.setReward(new ArrayList<Integer>(list));
        mail.setExt(operateUserName + "," + nodeId);
        RewardService.getInstance().giveReward(AccountService.instance.getUserInfo(userId), itemId, 1, level);
        MailService.instance.createNewMail(mail);
    }

    public static void createPvpMail(long nodeId, int startTime, int finishTime, BattleData battleData, List<ViewLWMailPvp> pvps, int nodeScore) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        for (ViewLWMailPvp mail : pvps) {
            long oldMailId = mail.id;
            PvpMail pvpMail = PvpMail.fromLw(mail);
            pvpMail.setId(0);
            pvpMail.setLegendReportId(oldMailId);
            pvpMail.setPlayBackId(battleReportId);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(pvpMail.getUserId());
            pvpMail.setTkWarName(conf.getBase().getTitle(toLan));
            if (pvpMail.isWin()) {
                pvpMail.setLocY(nodeScore);
            }
            WorldUser receiver = WorldUserManager.getInstance().getUserRead(pvpMail.getUserId());
            if (receiver != null) {
                MailService.instance.createNewMail(pvpMail);
            }

        }
    }

    public static void itemTackEffectMail(Long userId, ThreeKingdomActivityConf conf, int itemId, int score, int attkServeId, String attkAllianceName, String attkAllianceShortName) {
        MailThreeKingdom mail = new MailThreeKingdom();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ValleyWar);
        mail.setNoticeType(ThreeKingdomMailType.ItemTakeEffect);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setScore1(itemId);
        mail.setScore2(score);
        String ext = "#" + attkServeId + " (" + attkAllianceShortName + ") " + attkAllianceName;
        mail.setExt(ext);
        MailService.instance.createNewMail(mail);
    }
    
    public static void ItemTackEffectMail(Long userId, ThreeKingdomActivityConf conf, int itemId,int score,int attkServeId,String attkAllianceName,String attkAllianceShortName) {
    	MailThreeKingdom mail = new MailThreeKingdom();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ThreeKingdom);
        mail.setNoticeType(ThreeKingdomMailType.ItemTakeEffect);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setScore1(itemId);
        mail.setScore2(score);
        String ext = "#" + attkServeId + " ("+attkAllianceShortName +") " + attkAllianceName;
        mail.setExt(ext);
        MailService.instance.createNewMail(mail);
    }

}
