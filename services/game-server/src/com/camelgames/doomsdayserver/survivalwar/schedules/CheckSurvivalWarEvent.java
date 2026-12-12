package com.camelgames.doomsdayserver.survivalwar.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.SurvivalWarMail;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalActState;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CheckSurvivalWarEvent extends ScheduleEvent {

    private List<Long> activeUserIds = Lists.newArrayList();

    private static int counter = 0;

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        counter += 1;
        SurvivalWarService.instance.loadInitData();
        checkRegTickMail();
        checkMatchMail();
        checkFightMail();
        checkWarRankMail();
        checkLadderRewardMail();
        checkTaskMail();
        checkPayMail();
        checkSynAct();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void checkRegTickMail() {
//        List<SurvivalWarFlagAct> flags = SurvivalWarDbToolManager.instance.findRegTickMailList();
//        for (SurvivalWarFlagAct flag : flags) {
//            if (Time.nowLong() < flag.getRegisterStart()) {
//                continue;
//            }
//            if (activeUserIds.isEmpty()) {
//                activeUserIds = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
//            }
//            SurvivalWarMailManager.sendMail(activeUserIds, SurvivalMailCate.RegTick);
//
//            ViewTicker ticker = new ViewTicker();
//            ticker.type = TickerNoticeType.SurvivalWarReg.id();
//            KingdomWarService.instance.addTicker(ticker);
//
//            flag.setReg(1);
//            SurvivalWarDbToolManager.instance.updateRegField(flag);
//        }
    }

    private void checkMatchMail() {
//        List<SurvivalWarRegisterAlli> regs = SurvivalWarDbToolManager.instance.findMatchMailList();
//        Set<Long> allianceIds = Sets.newHashSet();
//        for (SurvivalWarRegisterAlli reg : regs) {
//            if (reg.getRegStatus() == SurvivalWarRegister.MatchSuccess) {
//                allianceIds.addAll(reg.getAllianceIds());
//            }
//        }
//        Map<Long, SurvivalAlliInfo> alliMap = SurvivalWarDbToolManager.instance.findAlliMap(allianceIds);
//        for (SurvivalWarRegisterAlli reg : regs) {
//            String v1 = (reg.getWarTime() + reg.getWarIndex() * Time.Hour) / 1000 + "";
//            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(reg.getAllianceId());
//            if (reg.getRegStatus() == SurvivalWarRegister.MatchSuccess) {
//                reg.setRegStatus(SurvivalWarRegister.MailSuccess);
//                SurvivalWarDbToolManager.instance.update(reg);
//                StringBuilder v2 = new StringBuilder();
//                for (long allianceId : reg.getAllianceIds()) {
//                    SurvivalAlliInfo alli = alliMap.get(allianceId);
//                    v2.append("(#" + alli.getServerId() + ") " + alli.getShortName() + "\n");
//                }
//                SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.MatchSucc, v1, v2.toString());
//            } else if (reg.getRegStatus() == SurvivalWarRegister.MatchFail) {
//                SurvivalWarMailManager.sendMatchFailedMail(userIds);
//                reg.setRegStatus(SurvivalWarRegister.MailFail);
//                SurvivalWarDbToolManager.instance.update(reg);
//            }
//        }
    }

    private void checkFightMail() {
        SurvivalAct act = SurvivalWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        List<SurvivalWarFlagAlli> preFights = SurvivalWarDbToolManager.instance.findPreFightMailList();
        if (preFights.size() > 0) {
            List<Long> warId = preFights.stream().map(SurvivalWarFlagAlli::getWarId).collect(Collectors.toList());
            Map<Long, Long> startTimes = SurvivalWarDbToolManager.instance.getWarStartTime(warId);
            int v1 = 5; // 开赛前5分钟
            for (SurvivalWarFlagAlli f : preFights) {
                long startTime = startTimes.getOrDefault(f.getWarId(), 0l);
                if (Time.nowLong() < startTime - v1 * Time.Minute) {
                    continue;
                }
                f.setPreFightMail(1);
                SurvivalWarDbToolManager.instance.updatePreFightMail(f);

                Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(f.getAllianceId());
                SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.WarPreFight, "" + act.getSeason(), "" + act.getRound(), "" + v1);

                ViewTicker ticker = new ViewTicker();
                ticker.type = TickerNoticeType.SWPreFight.id();
                ticker.value1 = "" + v1;
                for (long userId : userIds) {
                    if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                        continue;
                    }
                    CommonResponse.addUpdateView(userId, ticker);
                    OfflineMsgService.instance.recordMessage(userId, NoticeType.SWPreFight, v1);
                }
            }
        }
        List<SurvivalWarFlagAlli> fights = SurvivalWarDbToolManager.instance.findFightMailList();
        if (fights.size() > 0) {
            List<Long> warId = fights.stream().map(SurvivalWarFlagAlli::getWarId).collect(Collectors.toList());
            Map<Long, Long> startTimes = SurvivalWarDbToolManager.instance.getWarStartTime(warId);
            for (SurvivalWarFlagAlli f : fights) {
                long startTime = startTimes.getOrDefault(f.getWarId(), 0l);
                if (Time.nowLong() < startTime) {
                    continue;
                }
                f.setFightMail(1);
                SurvivalWarDbToolManager.instance.updateFightMail(f);

                Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(f.getAllianceId());
                SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.WarFight, "" + act.getSeason(), "" + act.getRound());

                ViewTicker ticker = new ViewTicker();
                ticker.type = TickerNoticeType.SWFight.id();
                for (long userId : userIds) {
                    if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                        continue;
                    }
                    CommonResponse.addUpdateView(userId, ticker);
                    //                OfflineMsgService.instance.recordMessage(userId, NoticeType.SurvivalWarFight, null);
                }
            }
        }
    }

    private void checkWarRankMail() {
        List<Long> warIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select w.id from " + SurvivalWar.EntryTableName + " w, " + SurvivalWarFlagAlli.EntryTableName
                + " f where f.war_id=w.id and w.war_status=" + SurvivalWarStatus.Finish.id() + " and f.server_id=" + ConstantConfig.server_id + " and f.rank_mail=0 and w.end_time<" + (Time.nowLong()
                - Time.Minute * 3), Long.class);
        if (warIds.isEmpty()) {
            return;
        }
        long warId = warIds.get(0);
        SurvivalWar war = SurvivalWarDbToolManager.instance.findWarById(warId);
        // 联盟排名奖励
        List<SurvivalWarFlagAlli> flags = SurvivalWarDbToolManager.instance.findWarAlliRanks(warId);
//        Set<Long> topAllianceIds = Sets.newHashSet();
        int idx = 1;
        for (SurvivalWarFlagAlli f : flags) {
//            topAllianceIds.add(f.getAllianceId());
        	if(f.getServerId() != ConstantConfig.server_id) {//发多封的问题
        		idx++;
        		continue;
        	}
            SurvivalWarAlliLadder ladder = SurvivalWarService.instance.findSurvivalWarAlliLadder(f.getAllianceId(), f.getActivityId());
            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(f.getAllianceId());
            SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.AlliRank, String.valueOf(f.getSeasonId()), String.valueOf(f.getRoundId()), String.valueOf(idx),
                    String.valueOf(ladder.getLadderXp()),String.valueOf(f.getLadderXp()));
            LoggerService.debug("checkWarRankMail AlliRank warId:{},alliance:{},userIds:{}",warId,f.getAllianceId(),userIds);
            idx++;
        }

        List<Long> top10UserIds = Lists.newArrayList();
        List<Map> userRows =
                SurvivalWarDbToolManager.instance.getReadDbTool().getList("select user_id as u, alliance_id as a, server_id as s, season_id, round_id, ladder_xp,goal,inspire_score, item_score, airdrop_score,(goal + inspire_score + item_score + airdrop_score) " +
                        "as g from " + SurvivalWarFlagUser.EntryTableName + " where war_id=? and (goal + inspire_score + item_score + airdrop_score) > 0 order by g desc, user_id asc", new Object[] { warId });
        {
            idx = 1;
            for (Map row : userRows) {
            	if(idx > 10) {
            		break;
            	}
                long userId = ((Number) row.get("u")).longValue();
                top10UserIds.add(userId);
                idx += 1;
            }
            String top10Str = SurvivalWarService.instance.getTop10UserStr(top10UserIds);
            idx = 1;
            for (Map row : userRows) {
                long userId = ((Number) row.get("u")).longValue();
                int seasonId = ((Number) row.get("season_id")).intValue();
                int round = ((Number) row.get("round_id")).intValue();
                int ladderXp = ((Number) row.get("ladder_xp")).intValue();
                int goal = ((Number) row.get("goal")).intValue();
                int inspireScore = ((Number) row.get("inspire_score")).intValue();
                int itemScore = ((Number) row.get("item_score")).intValue();
                int airdropScore = ((Number) row.get("airdrop_score")).intValue();
                if (WorldUserManager.getInstance().isLocalUser(userId)) {
                    SurvivalWarMailManager.sendMail(Lists.newArrayList(userId), SurvivalMailCate.UserRankNew, String.valueOf(seasonId), String.valueOf(round), String.valueOf(idx),
                    	String.valueOf(ladderXp),String.valueOf(goal),String.valueOf(inspireScore),String.valueOf(itemScore),top10Str,String.valueOf(airdropScore),null);
                    UserAchieveService.instance.recordAch(userId, GameEnums.AchieveCate.SilverGodOfSuWar, ladderXp, 0, null);
                }
                idx += 1;
            }
        }

        // 计算赛季成就
        List<Long> userLadderIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select l.id from " + SurvivalWarUserLadder.EntryTableName + " l "
                + " where l.activity_id=" + war.getActivityId() + " and l.server_id=" + ConstantConfig.server_id, Long.class);

        for (Long ladderId : userLadderIds) {
            SurvivalWarUserLadder ladder = SurvivalWarDbToolManager.instance.findUserLadderById(ladderId);
            if (WorldUserManager.getInstance().isLocalUser(ladder.getUserId())) {
                UserAchieveService.instance.recordAch(ladder.getUserId(), GameEnums.AchieveCate.GodOfSuWar, ladder.getLadderXp(), (int)ladder.getActivityId(), null);
            }
        }

        for (SurvivalWarFlagAlli f : flags) {
            if (f.getServerId() == ConstantConfig.server_id) {
                f.setRankMail(1);
                SurvivalWarDbToolManager.instance.updateRankMail(f);
            }
        }
    }

    private void checkTaskMail() {
        if (counter % 10 != 0) {
            return;
        }
        String sql;
        sql = "select distinct war_id from " + SurvivalWarFlagAlli.EntryTableName + " f, " + SurvivalWar.EntryTableName + " w where f.war_id=w.id and f.server_id=? and w.war_status=?";
        List<Long> warIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList(sql, new Object[]{ConstantConfig.server_id, SurvivalWarStatus.Finish.id()}, Long.class);
        if (warIds.isEmpty()) {
            return;
        }
        sql = "select * from " + SurvivalWarFlagTask.EntryTableName + " where war_id in ( " + GameUtility.convertListToString(warIds) + ") and server_id=? and task_status=?";
        List<SurvivalWarFlagTask> flagTasks = SurvivalWarDbToolManager.instance.getReadDbTool().queryList(sql, SurvivalWarFlagTask.class, new Object[] {ConstantConfig.server_id, SurvivalTaskStatus.Finish.id()});
        ArrayListMultimap<Long, SurvivalWarFlagTask> flagTaskMap = ArrayListMultimap.create();
        for (SurvivalWarFlagTask task : flagTasks) {
            flagTaskMap.put(task.getUserId(), task);
        }
        sql = "select * from " + SurvivalWarFlagUser.EntryTableName + " where war_id in (" + GameUtility.convertListToString(warIds) + ") and server_id=?";
        List<SurvivalWarFlagUser> flagUsers = SurvivalWarDbToolManager.instance.getReadDbTool().getList(sql, new Object[] {ConstantConfig.server_id}, SurvivalWarFlagUser.class);
        Map<Long, Integer> flagUserScoreMap = Maps.newHashMap();
        for (SurvivalWarFlagUser flagUser : flagUsers) {
            flagUserScoreMap.put(flagUser.getUserId(), flagUser.getTotalScore());
        }
        
        for (Map.Entry<Long, Collection<SurvivalWarFlagTask>> tasks : flagTaskMap.asMap().entrySet()) {
            long userId = tasks.getKey();
            long score = 0L;
            long warId = 0L;
            long maxScoreConf = 0l;
            List<Reward> rewards = Lists.newArrayList();
            List<SurvivalWarFlagTask> changeTasks = Lists.newArrayList();
            UserInfo user = AccountService.instance.getUserInfo(userId);
            SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(user.getAllianceId());
            if(alliInfo == null)
            	continue;
            for (SurvivalWarFlagTask task : tasks.getValue()) {
                SurvivalWarStageRewardConf conf = SurvivalWarConfManager.getStageRewardConfByScoreAndOpenTime(task.getMax(), alliInfo.getServerOpenTime());
                if (conf != null) {
                    rewards = RewardUtil.combine(rewards, conf.getRewards());
                }
                warId = task.getWarId();
                maxScoreConf = Math.max(maxScoreConf, task.getMax());
                changeTasks.add(task);
            }
            if (rewards.isEmpty()) {
                LoggerService.error("checkTaskMail user {} rewards is empty", userId);
                continue;
            }
            SurvivalWar war = SurvivalWarDataManager.instance.findWar(warId);
            if (war == null) {
                LoggerService.error("checkTaskMail user {} war id {} error.", userId, warId);
                continue;
            }
            SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(war.getActivityId());
            if (survivalAct == null) {
                LoggerService.error("checkTaskMail user {} activity id {} error", userId, war.getActivityId());
                continue;
            }
            if (changeTasks.isEmpty()) {
                continue;
            }
            for (SurvivalWarFlagTask task : changeTasks) {
                task.setStatus(SurvivalTaskStatus.Reward);
                SurvivalWarDbToolManager.instance.updateFlagTask(task);
            }
            if (!flagUserScoreMap.containsKey(userId)) {
                LoggerService.debug("user {} flagUser is null.", userId);
            }
            score = flagUserScoreMap.getOrDefault(userId, (int) maxScoreConf);
            SurvivalWarMail mail = new SurvivalWarMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.SurvivalWar);
            mail.setCate(SurvivalMailCate.UnrewardTask);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setV1(Integer.toString(survivalAct.getSeason()));
            mail.setV2(Integer.toString(war.getRound()));
            mail.setV3(Long.toString(score));
            MailService.instance.createRewardMail(mail);
        }
    }

    // 发放未领取的代币累计宝箱奖励, 低N+1轮调时阶段开始, 发第N轮的奖励
    private void checkPayMail() {
        if (counter % 10 != 0) {
            return;
        }
        List<SurvivalActState> states = SurvivalWarDbToolManager.instance.findSurvivalWarStates();
        if (states.isEmpty()) {
            return;
        }
        for (SurvivalActState state : states) {
            SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(state.getActivityId());
            if (survivalAct == null) {
                continue;
            }
            for (int round = 1; round <= survivalAct.getRound(); round++) {
                if (state.getPayStageReward().contains(round)) {
                    LoggerService.debug("CheckSurvivalWarEvent checkPayMail activity id {} round {}", state.getActivityId(), round);
                    continue;
                }
                int rand = ConstantConfig.server_id % 10;
                // 如果当前不是调时阶段，就推到本轮结束发
                long delay = Math.max(0, survivalAct.getEndviewTime() - Time.nowLong()) + rand * 30 * Time.Second;
                if (survivalAct.getRound() > 1 && round < survivalAct.getRound() && survivalAct.inChooseTime()) {
                    // 这样处理是为了方便测试时调时间
                    delay = rand * 30 * Time.Second;
                }
                ScheduleEventManager.instance.submit(new SurvivalWarRoundPayRewardEvent(state.getActivityId(), round, delay));
                LoggerService.debug("CheckSurvivalWarEvent checkPayMail activity id {} round {} delay {}", state.getActivityId(), round, delay);
            }
        }
    }

    private void checkLadderRewardMail() {
//    	List<Long> actIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select a.id from " + SurvivalAct.EntryTableName + " a, " + SurvivalWarFlagAlli.EntryTableName
//                + " f where f.activity_id=a.id " + " and f.server_id=" + ConstantConfig.server_id + " and a.ladder_mail=0 and a.round = a.max_round and a.fight_end_time<" + (Time.nowLong()
//                - Time.Minute * 5), Long.class);

        List<Long> alliLadderIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select l.id from " + SurvivalWarAlliLadder.EntryTableName + " l, " + SurvivalAct.EntryTableName
                + " a where l.activity_id=a.act_id " + " and l.server_id=" + ConstantConfig.server_id + " and l.reward_time=0 and a.round = a.max_round and a.fight_end_time<" + (Time.nowLong()
                - Time.Minute * 10), Long.class);
        if (alliLadderIds.isEmpty()) {
            return;
        }
        // 联盟排名奖励
        for (Long ladderId : alliLadderIds) {
            SurvivalWarAlliLadder ladder = SurvivalWarDbToolManager.instance.findAlliLadderById(ladderId);
            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(ladder.getAllianceId());
            SurvivalWarAlliRewardConf alliRewardConf = ConfigManager.getInstance().getSurvivalWarAlliRewardConfMap().get(ladder.getLadderXp());
            if (alliRewardConf == null) {
                LoggerService.debug("checkLadderRewardMail error conf null alli:{},ladder:{} ", ladder.getAllianceId(), ladder.getLadderXp());
                continue;
            }
            int season = ladder.getSeasonIdx();
            int ladderXp = ladder.getLadderXp();
            //先发联盟成员奖励
            for (Long userId : userIds) {
                AllianceMember member = AllianceService.instance.getAllianceMember(ladder.getAllianceId(), userId);
                if (member == null)
                    continue;

                SurvivalWarMail mail = new SurvivalWarMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.SurvivalWar);
                mail.setCate(SurvivalMailCate.AlliLadderReward);
                mail.setV1(String.valueOf(season));
                mail.setV2(String.valueOf(ladderXp));

                if (member.getRank() == ConstantConfig.alliance_member_rank5 || member.getRank() == ConstantConfig.alliance_member_rank4) {
                    mail.setReward(RewardUtil.toList(alliRewardConf.getRewardsR4R5()));
                } else {
                    mail.setReward(RewardUtil.toList(alliRewardConf.getRewards()));
                }
                MailService.instance.createRewardMail(mail);
                ladder.setRewardTime(Time.nowLong());
                SurvivalWarDbToolManager.instance.updateAlliLadderMail(ladder);
            }
            //再发联盟建筑和声望
            //联盟荣耀建筑
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(alliRewardConf.getBuildingGid())) {
                AllianceBuildingService.instance.createAllianceHonourBuilding(ladder.getAllianceId(), alliRewardConf.getBuildingGid());
            }
            if (alliRewardConf.getPopularity() > 0) {
                PopularityService.instance.addAlliancePopularity(ladder.getAllianceId(), alliRewardConf.getPopularity());
            }
        }

        //个人段位分奖励
        List<Long> userLadderIds = SurvivalWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select l.id from " + SurvivalWarUserLadder.EntryTableName + " l, " + SurvivalAct.EntryTableName
                + " a where l.activity_id=a.act_id " + " and l.server_id=" + ConstantConfig.server_id + " and l.reward_time=0 and a.round = a.max_round and a.fight_end_time<" + (Time.nowLong()
                - Time.Minute * 10), Long.class);

        for (Long ladderId : userLadderIds) {
            SurvivalWarUserLadder ladder = SurvivalWarDbToolManager.instance.findUserLadderById(ladderId);
            SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(ladder.getAllianceId());
            int serverOpenTime = 0;
            if(alliInfo != null) {
            	serverOpenTime = alliInfo.getServerOpenTime();
            }
            SurvivalWarUserRewardConf userRewardConf = SurvivalWarConfManager.getUserRewardConfByRankAndOpenTime(ladder.getLadderXp(),serverOpenTime);
            if (userRewardConf == null) {
                LoggerService.debug("checkLadderRewardMail error userRewardConf null user:{},ladder:{} ", ladder.getUserId(), ladder.getLadderXp());
                continue;
            }
            int season = ladder.getSeasonIdx();
            int ladderXp = ladder.getLadderXp();
            long userId = ladder.getUserId();
            SurvivalWarMail mail = new SurvivalWarMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.SurvivalWar);
            mail.setCate(SurvivalMailCate.UserScoreReward);
            mail.setReward(RewardUtil.toList(userRewardConf.getRewards()));
            mail.setV1(String.valueOf(season));
            mail.setV2(String.valueOf(ladderXp));
            MailService.instance.createRewardMail(mail);
            ladder.setRewardTime(Time.nowLong());
            SurvivalWarDbToolManager.instance.updateUserLadderMail(ladder);
        }
    }

    // 活动阶段可能发生变化
    private void checkSynAct() {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct != null) {
            long now = Time.nowLong();
            if (Time.isSameMinute(survivalAct.getChooseTime(), now)
                    || Time.isSameMinute(survivalAct.getPrepareTime(), now)
                    || Time.isSameMinute(survivalAct.getMatchTime(), now)
                    || Time.isSameMinute(survivalAct.getFightTime(), now)
                    || Time.isSameMinute(survivalAct.getFightEndTime(), now)
                    || Time.isSameMinute(survivalAct.getEndviewTime(), now)) {
                SurvivalWarService.instance.syncAct();
                LoggerService.debug("CheckSurvivalWarEvent syn survival war activity. activity stage time {}", now);
            }
        }
    }
}
