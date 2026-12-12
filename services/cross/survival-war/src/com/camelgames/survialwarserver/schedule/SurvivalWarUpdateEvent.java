 package com.camelgames.survialwarserver.schedule;

 import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
 import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
 import com.camelgames.doomsdayserver.configs.ConfigManager;
 import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliLadderScoreConf;
 import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
 import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarLadderConfManager;
 import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
 import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserLadderScoreConf;
 import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTerriScore;
 import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
 import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
 import com.camelgames.doomsdayserver.survivalwar.SurvivalWarSorter;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
 import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
 import com.camelgames.survialwarserver.service.LoggerService;
 import com.camelgames.survialwarserver.service.SurvivalLadderService;
 import com.camelgames.survialwarserver.service.SurvivalService;
 import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
 import com.camelgames.survialwarserver.service.SurvivalWarReplayService;
 import com.camelgames.survialwarserver.world.SurvivalMapNode;
 import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
 import com.camelgames.survialwarserver.world.WorldSurvivalWar;
 import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
 import com.camelgames.tools.Time;
 import com.google.common.collect.Lists;
 import com.google.common.collect.Maps;
 import com.google.common.collect.Sets;

 import java.util.ArrayList;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;
 import java.util.Set;

public class SurvivalWarUpdateEvent extends SurvivalScheduleEvent {

    private final long warId;
    private long lastRefreshScoreTime;
    private static final Set<String> tickerName = Sets.newHashSet();

    public SurvivalWarUpdateEvent(long warId) {
        super(0);
        this.warId = warId;
        lastRefreshScoreTime = Time.nowLong();
    }

    @Override
    public void exec() {
        try {
            SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
            if (war == null) {
                LoggerService.debug("survival_war " + warId + " is null");
                return;
            }
            SurvivalWarStatus cur = war.getWarStatus();
            if (cur == SurvivalWarStatus.Finish) {
                return;
            }
            boolean needLocked = false;
            long now = Time.nowLong();
            if (now < war.getStartTime()) {
                cur = SurvivalWarStatus.Wait;
            } else if (now < war.getEndTime()) {
                cur = SurvivalWarStatus.Fight;
            } else {
                cur = SurvivalWarStatus.Finish;
                needLocked = true;
            }
            if (war.getWarStatus() == SurvivalWarStatus.Fight) {
                if (now - lastRefreshScoreTime >= Time.Minute || cur == SurvivalWarStatus.Finish) {
                    long interval = (now - lastRefreshScoreTime) / 1000;
                    lastRefreshScoreTime = lastRefreshScoreTime + interval * 1000;
                    this.updateTerr(needLocked, 1);
                    this.updateFinishTicker(war);
                }
            }
            if (war.getWarStatus() != cur) {
                LoggerService.debug("survival_war " + warId + " update status event, old:" + war.getWarStatus().name() + " new:" + cur.name());
                war.setWarStatus(cur);
                SurvivalService.instance.updateSurvivalWar(war);
                if (cur == SurvivalWarStatus.Finish) {
                    updateLadder();
                    SurvivalService.instance.syncWar(war);
                }
            }
        } catch (Throwable e) {
            LoggerService.error("update survival_war " + warId + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

    /**
     * 1 领地积分
     *
     * @param needLocked
     * @param min
     */
    private void updateTerr(boolean needLocked, int min) {
        int minLvl = 0;
        int maxLvl = 0;

        if (needLocked) {
            SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(73); // 锁中心点
        }

        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        Map<Long, Integer> terrMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> terrLvlMap = Maps.newHashMap();
        Map<Long, Long> alliTimePointMap = Maps.newConcurrentMap();
        for (long nodeId : war.getNodeIds()) {
            SurvivalMapNode node = SurvivalMapNodeManager.getInstance(war.getId()).getMapNodeRead(nodeId);
            if (node.isSurvivalBase()) {
                continue;
            }
            if (node.getAllianceId() == -1) {
                continue;
            }
            minLvl = Math.min(minLvl, node.getLevel());
            maxLvl = Math.max(maxLvl, node.getLevel());
            SurvivalWarNodeLevelConfig levelConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(node.getLevel());
            int score = levelConfig.getTimePoint() * min;
            if (terrMap.containsKey(node.getAllianceId())) {
                score += terrMap.get(node.getAllianceId());
            }
            terrMap.put(node.getAllianceId(), score);

            Map<Integer, Integer> lvlMap = terrLvlMap.computeIfAbsent(node.getAllianceId(), k -> new HashMap<>());
            if (lvlMap.containsKey(node.getLevel())) {
                lvlMap.put(node.getLevel(), lvlMap.get(node.getLevel()) + 1);
            } else {
                lvlMap.put(node.getLevel(), 1);
            }

            //最后时刻积分
            if (needLocked && levelConfig.getTimePoint() > 0 && node.getAllianceId() > 0) {
                long point = alliTimePointMap.get(node.getAllianceId()) == null ? levelConfig.getExtraPoint() : levelConfig.getExtraPoint() + alliTimePointMap.get(node.getAllianceId());
                alliTimePointMap.put(node.getAllianceId(), point);
                LoggerService.debug("add last time point alliance:{},warId:{}", node.getAllianceId(), warId);
            }
        }
        if (needLocked) {
            SurvivalWar survivalWar = SurvivalService.instance.findSurvivalWar(warId);
            survivalWar.setFinishTime(Time.nowLong());
            SurvivalService.instance.updateSurvivalWar(survivalWar);
        }
        boolean scoreChanged = false;
        List<SurvivalWarFlagAlli> flags = SurvivalWarFlagService.instance.findFlagAlliListWithWarId(war.getId());
        Map<Long, Long> scoreMap = new HashMap<>();
        Map<Integer, RPCSWSyncTerriScore.Response> userRespMap = Maps.newHashMap();
        List<ViewAlliance> alliScore = new ArrayList<>();
        for (SurvivalWarFlagAlli flag : flags) {
            Map<Integer, Integer> lvlMap = terrLvlMap.get(flag.getAllianceId());
            if (lvlMap == null) {
                lvlMap = Maps.newHashMap();
            }
            long terrScore = flag.getTerriScore();
            long addScore = terrMap.getOrDefault(flag.getAllianceId(), 0);
            if (addScore > 0) {
                terrScore += addScore;
                scoreChanged = true;
            }
            List<Integer> terrList = Lists.newArrayList();
            for (int lvl = minLvl; lvl <= maxLvl; lvl++) {
                terrList.add(lvlMap.getOrDefault(lvl, 0));
            }
            flag.setTerriScore(terrScore);
            flag.setTerrList(terrList);
            //最后时刻积分
            if (alliTimePointMap.get(flag.getAllianceId()) != null) {
                flag.setTimePoint(alliTimePointMap.get(flag.getAllianceId()));
                scoreChanged = true;
            }
            long totalScore = flag.getTotalTerrScore();
            SurvivalWarFlagService.instance.updateFlagAlliWithDBTool(flag);
            WorldSurvivalWarManager.getInstance().refreshAlliScore(flag);
            scoreMap.put(flag.getAllianceId(), totalScore);

            if (!userRespMap.containsKey(flag.getServerId())) {
                RPCSWSyncTerriScore.Response response = new RPCSWSyncTerriScore.Response();
                response.warId = warId;
                response.alliScore = new ArrayList<>();
                response.success = true;
                userRespMap.put(flag.getServerId(), response);
            }
        }
        if (scoreChanged) {
            SurvivalWarReplayService.instance.logScore(warId, scoreMap);
            ViewRankAlliInfo alliRank = SurvivalService.instance.alliRank(war, 0);
            for (RPCSWSyncTerriScore.Response response : userRespMap.values()) {
                response.alliScore = new ArrayList<>(alliRank.ranks);
            }
            SurvivalService.instance.syncTerriScore(userRespMap);
        }
    }

    /**
     * 1 段位分
     */
    private void updateLadder() {
        // 天梯积分
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
        List<SurvivalWarFlagAlli> flags = SurvivalWarFlagService.instance.findFlagAlliListWithWarId(war.getId());
        if (flags.isEmpty()) {
            return;
        }

        SurvivalAct act = SurvivalService.instance.findSurvivalAct(war.getActivityId());
        boolean isMaxRound = act.getRound() == act.getMaxRound();

        /**
         * 根据排名排序算积分
         */
        SurvivalWarSorter.doAlliSort(flags);
        for (int i = 0; i < flags.size(); i++) {
            SurvivalWarAlliLadderScoreConf alliLadderScoreConf = ConfigManager.getInstance().getSurvivalWarAlliLadderScoreConfMap().get(i + 1);
            int addXp = alliLadderScoreConf.getScore();
            SurvivalWarFlagAlli flag = flags.get(i);
            SurvivalWarAlliLadder alliLadder = SurvivalLadderService.instance.findAlliLadder(flag.getAllianceId(), war.getActivityId());
            if (alliLadder == null) {
                continue;
            }
            //根据当前段位看是否有段位保护
            SurvivalWarAlliRewardConf rewardConf = ConfigManager.getInstance().getSurvivalWarAlliRewardConfMap().get(alliLadder.getLadderXp());
            alliLadder.setBeforeLadderXp(alliLadder.getLadderXp());
            if (addXp < 0) {
                if (rewardConf != null && rewardConf.getProt() == 0) {//没有段位保护才扣分
                    alliLadder.addLadderXp(addXp);
                    flag.setLadderXp(addXp);
                }
            } else {
                alliLadder.addLadderXp(addXp);
                flag.setLadderXp(addXp);
            }
            SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(flag.getAllianceId());
            Map<Integer, Integer> roundRankMap = alliInfo.getRoundRankMap();
            LoggerService.debug("updateRoundRankMap before alliance:{},warId:{},round:{},map:{},roundRankMap:{}",alliInfo.getId(),warId,act.getRound(),alliInfo.getRoundRankMap(),roundRankMap);
            alliInfo.putRoundRankMap(act.getRound(), i+1);
            //联盟段位分继承
            if (isMaxRound) {
                int nowLadderXp = alliLadder.getLadderXp();
                //拿到当前段位分能继承到多少分
                SurvivalWarAlliRewardConf nowRewardConf = ConfigManager.getInstance().getSurvivalWarAlliRewardConfMap().get(nowLadderXp);
                int inheritLadderXp = nowRewardConf.getInherit();
                alliInfo.setDanGrading(inheritLadderXp);
            }
            SurvivalService.instance.updateSurvivalAlli(alliInfo);
            LoggerService.debug("updateRoundRankMap after alliance:{},warId:{},round:{},map:{}",alliInfo.getId(),warId,act.getRound(),alliInfo.getRoundRankMap());
            SurvivalWarFlagService.instance.updateFlagAlliWithDBTool(flag);
            SurvivalLadderService.instance.updateAlliLadder(alliLadder);
            SurvivalService.instance.createAllianceRecord(war, act, flag.getAllianceId(), i + 1, alliLadder.getLadderXp(), flag.getTotalTerrScore());
        }
        // 个人段位分
        List<Long> flagUsers = SurvivalService.instance.getUserScoreRanks(warId);
        LoggerService.debug("updateLadder flagUsers:{},warId:{}", flagUsers, warId);
        if (flagUsers.isEmpty()) {
            return;
        }
        for (int i = 0; i < flagUsers.size(); i++) {
            long userId = flagUsers.get(i);
            SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(userId, warId);
//            SurvivalWarUserLadderScoreConf userLadderScoreConf = SurvivalWarLadderConfManager.getUserLadderConfByRank(i + 1);
//            if (userLadderScoreConf == null) {
//                LoggerService.debug("updateLadder userLadderScoreConf null user:{},rank:{}", userId, i + 1);
//                continue;
//            }

            int addXp = flagUser.getTotalScore();//以前的段位分改完积分
            SurvivalWarUserLadder userLadder = SurvivalLadderService.instance.findUserLadder(userId, war.getActivityId());
            if (userLadder == null) {
                LoggerService.debug("updateLadder userLadder null user:{},actID:{}", userId, war.getActivityId());
                continue;
            }
            flagUser.setLadderXP(addXp);
            userLadder.setBeforeLadderXp(userLadder.getLadderXp());
            userLadder.addLadderXp(addXp);
            userLadder.setGoal(userLadder.getGoal() + flagUser.getGoal());
            userLadder.setInspireScore(userLadder.getInspireScore() + flagUser.getInspireScore());
            userLadder.setItemScore(userLadder.getItemScore() + flagUser.getItemScore());
            userLadder.setAirdropScore(userLadder.getAirdropScore() + flagUser.getAirdropScore());
            SurvivalWarFlagService.instance.update(flagUser);
            LoggerService.debug("updateLadder userLadder user:{},rank:{},beforexp:{},xp:{},addxp:{}", userId, i + 1, userLadder.getBeforeLadderXp(), userLadder.getLadderXp(), addXp);
            SurvivalLadderService.instance.updateUserLadder(userLadder);
            SurvivalService.instance.createUserRecord(war, act, userId, flagUser.getAllianceId(), i + 1, userLadder.getLadderXp(), flagUser.getTotalScore());
            // SurvivalLadderService.instance.log(act.getActId(), act.getRound(), warId, userId, addXp, GameEnums.SurvivalWarLog.userLadderScore);
        }
    }

    private void updateFinishTicker(SurvivalWar war) {
        String key = "ticker_" + war.getId() + "_endFive";
        if (tickerName.contains(key)) {
            return;
        }
        long now = Time.nowLong();
        if (war.getEndTime() - Time.Minute * 6 <= now && now <= war.getEndTime() * Time.Minute * 5) {
            SurvivalWarFlagService.instance.sendTicker(warId, TickerNoticeType.SWWillFinish, "5", null, null, null);
            tickerName.add(key);
        }
    }

}
