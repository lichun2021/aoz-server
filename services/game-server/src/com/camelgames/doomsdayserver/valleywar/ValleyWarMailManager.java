package com.camelgames.doomsdayserver.valleywar;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonateReward;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarScore;
import com.camelgames.doomsdayserver.bean.mail.AlliVsSimple;
import com.camelgames.doomsdayserver.bean.mail.MailValleyWar;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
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
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarDonateUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarUserScore;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ValleyWarMailManager {

    public static void sendOpenMail(ValleyAct act, ValleyWarActivityConf conf) {
        List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Object> ext = Maps.newHashMap();
        ext.put("topN", conf.getTopN());
        List<String> alls = Lists.newArrayList();
        List<ValleyAlliInfo> infos = ValleyWarDbToolManager.instance.findValleyAlliInfo(act.getActId(), ConstantConfig.server_id, conf.getServerMap().get(ConstantConfig.server_id));
        for (ValleyAlliInfo info : infos) {
           alls.add(info.getName());
           alls.add(info.getShortName());
        }
        ext.put("alli", alls);
        for (Long userId : userList) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
        	MailValleyWar mail = new MailValleyWar();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ValleyWar);
            mail.setNoticeType(ValleyWarMail.Open);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setExt(JsonUtils.toString(ext));
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendResuleMail(ValleyWarActivityConf conf, Long alliId, String alliName, ValleyWarMail type, RankRewardConf reConf, Map m1, Map m2) {
        if (reConf == null) {
            LoggerService.debug("ValleyWarMailManager sendResuleMail reward conf == null");
            return;
        }
        
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(alliId);
        for (AllianceMember member : members) {
        	MailValleyWar mail = new MailValleyWar();
            mail.setUserId(member.getUserId());
            mail.setReceiver(member.getUserId());
            mail.setAlliName(alliName);
            mail.setMailType(MailType.ValleyWar);
            mail.setNoticeType(type);
            fillValleyMail(mail, m1, m2);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(member.getUserId());
            mail.setName(conf.getBase().getTitle(toLan));
            if (reConf != null) {
                if (member.getRank() == ConstantConfig.alliance_member_rank5 || member.getRank() == ConstantConfig.alliance_member_rank4) {
                    mail.setReward(RewardUtil.toList(reConf.getMasterReward()));
                } else if (member.getJoinTime() >= Time.nowInt() - 7 * Time.DailyTime) {
                    mail.setReward(RewardUtil.toList(reConf.getRewardOther()));
                } else {
                    mail.setReward(RewardUtil.toList(reConf.getRewards()));
                }
                MailService.instance.createRewardMail(mail);
            } else {
//            	MailService.instance.createNewMail(mail);
            }
        }
        if (reConf.getHonourBuildingGid() > 0 && AllianceBuildingConfManager.getInstance().isHonourBuilding(reConf.getHonourBuildingGid())) {
            AllianceBuildingService.instance.createAllianceHonourBuilding(alliId, reConf.getHonourBuildingGid());
        }
        if(reConf.getAlliancePopularity() > 0) {
        	PopularityService.instance.addAlliancePopularity(alliId, reConf.getAlliancePopularity());
        	PopularityService.instance.log(0, alliId, PopularityLogType.alliance, PopularityLogSource.valleyWar, reConf.getAlliancePopularity(), reConf.getAlliancePopularity());
        }
    }

    public static void fillValleyMail(MailValleyWar mail, Map m1, Map m2) {

        mail.setScore1(((Number) m1.get("s")).intValue());
        mail.setAttCount1(((Number) m1.get("m")).intValue());
        mail.setLostPower1(((Number) m1.get("l")).longValue());
        mail.setPower1(((Number) m1.get("power")).longValue());

        mail.setScore2(((Number) m2.get("s")).intValue());
        mail.setAttCount2(((Number) m2.get("m")).intValue());
        mail.setLostPower2(((Number) m2.get("l")).longValue());
        mail.setPower2(((Number) m2.get("power")).longValue());

    }

    /**
     * 发给参与初赛的联盟 您的联盟实力强劲，将与小组内的其他联盟交战，争夺百盟之首。前往活动界面可参看活动详情
     * 
     * @param alliList
     */
    public static void sendPreAllisMail(ValleyAct act, ValleyWarActivityConf conf) {
        String sql = "select id,server_id FROM " + ValleyAlliInfo.EntryTableName + " WHERE id in ( select alli_id from  " + ValleyGrade.EntryTableName
                + "  where act_id = ? and grade = ? order by group_id asc)";
        List<Map> resultMap = ValleyWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] { act.getActId(), ValleyActAlliGrade.Group.id() });
        Map<Long, Integer> alliMap = Maps.newConcurrentMap();
        for (Map resultItem : resultMap) {
            long id = ((Number) resultItem.get("id")).longValue();
            int serverId = ((Number) resultItem.get("server_id")).intValue();
            alliMap.put(id, serverId);
        }

        for (Long key : alliMap.keySet()) {
            if (alliMap.get(key) == ConstantConfig.server_id) {
                Set<Long> members = AllianceService.instance.getAllianceMemberIdList(key);
                for (Long userId : members) {
                	MailValleyWar mail = new MailValleyWar();
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setMailType(MailType.ValleyWar);
                    mail.setNoticeType(ValleyWarMail.PreAllis);
                    GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
                    mail.setName(conf.getBase().getTitle(toLan));
                    MailService.instance.createNewMail(mail);
                }
            }
        }
    }

    /**
     * 发给参与初赛的联盟 尊敬的领主，初赛已经结束。经过激烈的战斗，您的联盟获得小组第$0名，为了表彰您的卓越战绩，我们特地为您准备了丰厚的奖励！
     * 
     */
    public static void sendPreAllisRewardMail(ValleyAct act, ValleyWarActivityConf conf) {
        for (int i = 0; i < conf.getGroupSize(); i++) {
            List<ViewAlliance> viewL = ValleyWarService.instance.getRankList(act, i, conf.getServerMap().get(ConstantConfig.server_id), true);
            for (int y = 0; y < viewL.size(); y++) {
                ViewAlliance view = viewL.get(y);
                if (view.serverId != ConstantConfig.server_id) {
                    continue;
                }
                RankRewardConf reConf = null;
                for (RankRewardConf rConf : conf.getAlliRankConfList()) {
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
                	MailValleyWar mail = new MailValleyWar();
                    mail.setUserId(member.getUserId());
                    mail.setReceiver(member.getUserId());
                    mail.setMailType(MailType.ValleyWar);
                    if (conf.getPreTopN() > y) {
                        mail.setNoticeType(ValleyWarMail.PreReward);
                    } else {
                        mail.setNoticeType(ValleyWarMail.PreRewardOther);
                    }

                    mail.setRank(y + 1);
                    GameLanguage toLan = WorldUserManager.getInstance().getLanguage(member.getUserId());
                    mail.setName(conf.getBase().getTitle(toLan));
                    if (member.getRank() == ConstantConfig.alliance_member_rank5 || member.getRank() == ConstantConfig.alliance_member_rank4) {
                        mail.setReward(RewardUtil.toList(reConf.getMasterReward()));
                    } else
                    if (member.getJoinTime() >= Time.nowInt() - 7 * Time.DailyTime) {
                        mail.setReward(RewardUtil.toList(reConf.getRewardOther()));
                    } else {
                        mail.setReward(RewardUtil.toList(reConf.getRewards()));
                    }
                    MailService.instance.createRewardMail(mail);
                }
                
                if(reConf.getAlliancePopularity() > 0) {
                	PopularityService.instance.addAlliancePopularity(view.id, reConf.getAlliancePopularity());
                	PopularityService.instance.log(0, view.id, PopularityLogType.alliance, PopularityLogSource.valleyWar, reConf.getAlliancePopularity(), reConf.getAlliancePopularity());
                }
            }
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
    
    public static void sendPersonalScoreMail(ValleyAct act, ValleyWarActivityConf conf) {
        String sql = "select user_id, score from " + ValleyWarUserActScore.EntryTableName + " where act_id = " + act.getActId() + " and alli_group="
                + conf.getServerMap().get(ConstantConfig.server_id) + " and score >= " + GlobalConf.instance.getGvgRankHonour() + " order by score desc limit " + conf.getPersonalRankMax();
        List<Map> resultMap = ValleyWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {});
        int rank = 1;
        List<RankRewardConf> rankConfs = conf.getPerRankConfList();
        List<String> firstTenNames = Lists.newArrayList();
        if(resultMap!=null) {
            List<Map> firstTen = resultMap.size()>=10?resultMap.subList(0,10):resultMap;
            firstTen.forEach(m->{
                ValleyUserInfo valleyUserInfo = ValleyWarDbToolManager.instance.findUser(((Number) m.get("user_id")).longValue());
                if(valleyUserInfo!=null) {
                    firstTenNames.add(String.format("(#%d)%s", valleyUserInfo.getServerId(), valleyUserInfo.getName()));
                }
            });
        }
        Map<String, Object> ext = Maps.newHashMap();
        ext.put("firstTenNames", firstTenNames);
        if (resultMap != null) {
            for (int i = 0; i < resultMap.size(); i++) {
                Map resultItem = resultMap.get(i);
                long userId = ((Number) resultItem.get("user_id")).longValue();
                int score = ((Number) resultItem.get("score")).intValue();
                if (WorldUserManager.getInstance().isLocalUser(userId)) {
                    for (RankRewardConf rankConf : rankConfs) {
                        if (rankConf.isCurrentReward(rank)) {
                            List<Reward> rewards = rankConf.getRewards();
                            sendBoxIcon(userId, rewards);
                            sendPersonalMail(conf, userId, excludeIconBox(rewards), score, rank, ext);
                            int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
                            if(rewardPopularity > 0) {
                                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                                if (wu != null) {
                                    PopularityService.instance.log(userId, wu.getAllianceId(), PopularityLogType.user, PopularityLogSource.valleyWar, rewardPopularity, rewardPopularity);
                                }
                            }
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.GodOfGVG, rank, null, null);
                            UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.SilverGodOfGVG, rank, null, null);
                            break;
                        }
                    }
                }
                rank++;
            }
        }
    }
    
    public static void sendPersonalMail(ValleyWarActivityConf conf, long userId, List<Reward> rewards, int score, int rank, Map<String, Object> ext) {
        MailValleyWar mail = new MailValleyWar();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ValleyWar);
        mail.setNoticeType(ValleyWarMail.PersonalScore);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setReward(RewardUtil.toList(rewards));
        mail.setRank(rank);
        mail.setScore1(score);
        mail.setExt(JsonUtils.toString(ext));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendSettleMail(ValleyAct act, ValleyWarActivityConf conf) {
        List<ValleyWarDonateUser> list = ValleyWarService.instance.findDonateUser(act.getActId());
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        for (ValleyWarDonateUser entry : list) {
            List<Reward> rewards = Lists.newArrayList();
            boolean update = false;
            for (int i = 0; i < entry.getStatus().size(); i++) {
                ValleyWarDonateReward vdrConf = donateRewardConf.get(i + 1);
                if (entry.getPoint() >= vdrConf.getPoints() && entry.getStatus().get(i) == 0) {
                    rewards = RewardUtil.combine(rewards, vdrConf.getRewards());
                    entry.getStatus().set(i, 1);
                    update = true;
                }
            }
            if (update) {
                ValleyWarService.instance.updateLocalDBEntry(entry);
            }
            if (rewards.size() > 0) {
                MailValleyWar mail = new MailValleyWar();
                mail.setUserId(entry.getUserId());
                mail.setReceiver(entry.getUserId());
                mail.setMailType(MailType.ValleyWar);
                mail.setNoticeType(ValleyWarMail.Donate);
                GameLanguage toLan = WorldUserManager.getInstance().getLanguage(entry.getUserId());
                mail.setName(conf.getBase().getTitle(toLan));
                mail.setReward(RewardUtil.toList(rewards));
                MailService.instance.createRewardMail(mail);
            }
        }
        
        List<ValleyWarUserScore> scores = ValleyWarService.instance.findUserScores(act.getActId());
        List<ValleyWarScore> scoreConfs = conf.getScoreConfs();
        for (ValleyWarUserScore entry : scores) {
            List<Reward> rewards = Lists.newArrayList();
            boolean update = false;
            for (int i = 0; i < entry.getStatus().size(); i++) {
                ValleyWarScore scoreConf = scoreConfs.get(i);
                if (entry.getScore() >= scoreConf.getPoint() && entry.getStatus().get(i) == 0) {
                    rewards = RewardUtil.combine(rewards, scoreConf.getRewards());
                    entry.getStatus().set(i, 1);
                    update = true;
                }
            }
            if (update) {
                ValleyWarService.instance.updateLocalDBEntry(entry);
            }
            if (rewards.size() > 0) {
                MailValleyWar mail = new MailValleyWar();
                mail.setUserId(entry.getUserId());
                mail.setReceiver(entry.getUserId());
                mail.setMailType(MailType.ValleyWar);
                mail.setNoticeType(ValleyWarMail.PhaseScore);
                GameLanguage toLan = WorldUserManager.getInstance().getLanguage(entry.getUserId());
                mail.setName(conf.getBase().getTitle(toLan));
                mail.setReward(RewardUtil.toList(rewards));
                Map<String, Long> map = Maps.newHashMap();
                map.put("score", entry.getScore());
                mail.setExt(JsonUtils.toString(map));
                MailService.instance.createRewardMail(mail);
            }
        }
    }
    
    public static void sendFinalMail(ValleyAct act, ValleyWarActivityConf conf) {
        List<Map> resultMap = ValleyWarDbToolManager.instance.getFinalAlliMsg(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id));
        List<AlliVsSimple> list = fillList(resultMap, 1, ValleyWarMail.Champion);
        List<Long> activeUser = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Integer> map = Maps.newHashMap();
        map.put("alli_size", conf.getAlliSize());
        for (long userId : activeUser) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            MailValleyWar mail = new MailValleyWar();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ValleyWar);
            mail.setNoticeType(ValleyWarMail.Champion);
            mail.setAllilist(list);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setExt(JsonUtils.toString(map));
            MailService.instance.createNewMail(mail);
        }
    }
    
    /**
     * 发给活跃玩家 32强 16 8 4 决赛
     */
    public static void sendNotiMail(ValleyAct act, ValleyWarActivityConf conf, int grade, ValleyWarMail type) {
        List<Map> resultMap = ValleyWarDbToolManager.instance.getAlliMsgByGrade(act.getActId(), grade, conf.getServerMap().get(ConstantConfig.server_id));
        List<AlliVsSimple> list = fillList(resultMap, grade, type);
        List<Long> activeUser = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        Map<String, Integer> map = Maps.newHashMap();
        map.put("alli_size", conf.getAlliSize());
        for (long userId : activeUser) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
        	MailValleyWar mail = new MailValleyWar();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.ValleyWar);
            mail.setNoticeType(type);
            mail.setAllilist(list);
            if (list.size() == 1) {
                mail.setAlliName(list.get(0).getFullName());
            }
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
            mail.setName(conf.getBase().getTitle(toLan));
            mail.setExt(JsonUtils.toString(map));
            MailService.instance.createNewMail(mail);
        }
    }

    public static List<AlliVsSimple> fillList(List<Map> resultMap, int grade, ValleyWarMail type) {
        List<AlliVsSimple> top32 = Lists.newArrayList();
        for (Map resultItem : resultMap) {
            long id = ((Number) resultItem.get("id")).longValue();
            String name = resultItem.get("name").toString();
            String shortName = resultItem.get("short_name").toString();
            String flag = resultItem.get("flag").toString();
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            int serverId = ((Number) resultItem.get("server_id")).intValue();
            int g = ((Number) resultItem.get("grade")).intValue();

            AlliVsSimple r = new AlliVsSimple();
            r.setId(id);
            r.setFullName(name);
            r.setShortName(shortName);

            String f = ValleyWarService.instance.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            r.setFlag(f);
            r.setServerId(serverId);
            if (g > grade || type == ValleyWarMail.Group32) {
                r.setEliminate(true);
            } else {
                r.setEliminate(false);
            }
            top32.add(r);
        }
        return top32;
    }

    public static void battleResultMail(ValleyAct act, int grade, ValleyWarActivityConf conf, ValleyWarMail succType, ValleyWarMail failType, RankRewardConf failConf, RankRewardConf succConf,
            long strtTime) {
        int alliGroup = conf.getServerMap().get(ConstantConfig.server_id);
        String sql = "select g.alli_id,g.grade,a.server_id,a.name,a.short_name from " + ValleyGrade.EntryTableName + " g," + ValleyAlliInfo.EntryTableName
                + " a where g.act_id = ? and g.alli_group = ? and g.grade >= ? and g.alli_id = a.id order by final_group_id asc";
        List<Map> resultMap = ValleyWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] { act.getActId(), alliGroup, grade });

        String sql1 = "select c.id,c.s,c.m,c.l,v.power from ( select id, sum(s) as s,sum(m) as m, sum(l) as l from ( select att_alli_id as id, atk_score as s,atk_member_count as m,atk_lost_count as l from "
                + ValleyWar.EntryTableName + " where act_id = ? and alli_group = ?  and start_time in (?) union all select def_alli_id as id, def_score as s,0 as m,0 as l  from "
                + ValleyWar.EntryTableName + " where act_id = ? and alli_group = ?  and start_time in (?)) b group by id) c," + ValleyAlliInfo.EntryTableName + " v where c.id=v.id";
        List<Map> map = ValleyWarDbToolManager.instance.getReadDbTool().getList(sql1, new Object[] { act.getActId(), alliGroup, strtTime, act.getActId(), alliGroup, strtTime });

        Map<Long, Map> infoMap = Maps.newConcurrentMap();

        for (int i = 0; i < map.size(); i++) {
            Map resultItem = map.get(i);
            long id = ((Number) resultItem.get("id")).longValue();
            infoMap.put(id, resultItem);
        }

        for (int i = 0; i < resultMap.size(); i += 2) {
            Map resultItem = resultMap.get(i);
            long id = ((Number) resultItem.get("alli_id")).longValue();
            int g = ((Number) resultItem.get("grade")).intValue();
            int serverId = ((Number) resultItem.get("server_id")).intValue();
            String name = (String) resultItem.get("name");
            String shortName = (String) resultItem.get("short_name");

            resultItem = resultMap.get(i + 1);
            long id1 = ((Number) resultItem.get("alli_id")).longValue();
            int g1 = ((Number) resultItem.get("grade")).intValue();
            int serverId1 = ((Number) resultItem.get("server_id")).intValue();
            String name1 = (String) resultItem.get("name");
            String shortName1 = (String) resultItem.get("short_name");

            if (serverId == ConstantConfig.server_id) {
                String n = "#" + serverId1 + "(" + shortName1 + ")" + name1;
                if (g > g1) {
                    sendResuleMail(conf, id, n, succType, succConf, infoMap.get(id), infoMap.get(id1));
                } else {
                    sendResuleMail(conf, id, n, failType, failConf, infoMap.get(id), infoMap.get(id1));
                }
            }
            if (serverId1 == ConstantConfig.server_id) {
                String n = "#" + serverId + "(" + shortName + ")" + name;
                if (g1 > g) {
                    sendResuleMail(conf, id1, n, succType, succConf, infoMap.get(id1), infoMap.get(id));
                } else {
                    sendResuleMail(conf, id1, n, failType, failConf, infoMap.get(id1), infoMap.get(id));
                }
            }
        }
    }

    public static void repatriateMail(Long userId, ValleyWarActivityConf conf,long operateUserId, int nodeId) {
    	MailValleyWar mail = new MailValleyWar();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ValleyWar);
        mail.setNoticeType(ValleyWarMail.Repatriate);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(operateUserId);
        if(worldUser != null) {
        	mail.setExt(worldUser.getName()+","+nodeId);
        }
        MailService.instance.createNewMail(mail);
    }

    public static void repatriateItemMail(Long userId, ValleyWarActivityConf conf, int itemId, int level, ValleyWarMail type, String operateUserName, int nodeId) {
    	MailValleyWar mail = new MailValleyWar();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ValleyWar);
        mail.setNoticeType(type);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        List<Integer> list = Lists.newArrayList();
        list.add(itemId);
        list.add(level);
        list.add(1);
        mail.setReward(new ArrayList<Integer>(list));
        mail.setExt(operateUserName + ","+ nodeId);
        RewardService.getInstance().giveReward(AccountService.instance.getUserInfo(userId), itemId, 1, level);
        MailService.instance.createNewMail(mail);
    }

    public static void createPvpMail(long nodeId, int startTime, int finishTime, BattleData battleData, List<ViewLWMailPvp> pvps,int nodeScore) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        for (ViewLWMailPvp mail : pvps) {
            long oldMailId = mail.id;
            PvpMail pvpMail = PvpMail.fromLw(mail);
            pvpMail.setId(0);
            pvpMail.setLegendReportId(oldMailId);
            pvpMail.setPlayBackId(battleReportId);
            GameLanguage toLan = WorldUserManager.getInstance().getLanguage(pvpMail.getUserId());
            pvpMail.setValleyWarName(conf.getBase().getTitle(toLan));
            if (pvpMail.isWin()) {
                pvpMail.setLocY(nodeScore);
            }
            WorldUser receiver = WorldUserManager.getInstance().getUserRead(pvpMail.getUserId());
            if (receiver != null) {
                MailService.instance.createNewMail(pvpMail);
            }

        }
    }
    
    public static void ItemTackEffectMail(Long userId, ValleyWarActivityConf conf, int itemId,int score,int attkServeId,String attkAllianceName,String attkAllianceShortName) {
    	MailValleyWar mail = new MailValleyWar();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ValleyWar);
        mail.setNoticeType(ValleyWarMail.ItemTakeEffect);
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(userId);
        mail.setName(conf.getBase().getTitle(toLan));
        mail.setScore1(itemId);
        mail.setScore2(score);
        String ext = "#" + attkServeId + " ("+attkAllianceShortName +") " + attkAllianceName;
        mail.setExt(ext);
        MailService.instance.createNewMail(mail);
    }
}
