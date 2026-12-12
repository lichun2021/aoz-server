package com.camelgames.doomsdayserver.spacewar;

import com.camelgames.doomsdayserver.GameEnums.SpaceWarNoticeType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SpaceWarRewardFlag;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.STWarRewardConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarSyncStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarStatus;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SpaceWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarAllianceScore;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarUserScore;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class SpaceWarFightService {

    public static SpaceWarFightService instance = new SpaceWarFightService();

    public boolean isSpaceWarFight(Set<Long> attackers, Set<Long> defenders) {
        Set<Integer> servers = Sets.newHashSet();
        List<Long> allUsers = Lists.newArrayList();
        allUsers.addAll(attackers);
        allUsers.addAll(defenders);
        for (long userId : allUsers) {
            if (userId != UserInfo.NO_USER) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                servers.add(wu.getFromServerId());
            }
        }
        return servers.size() > 1;
    }

    public void recordKillScore(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, Set<Long> attackerIds, boolean isAttackerWin, float globalKillRate, Map<Long, Map<Integer, Double>> specialDamageMap) {
        Set<Integer> servers = Sets.newHashSet();
        List<Long> allUsers = Lists.newArrayList();
        allUsers.addAll(attackers);
        allUsers.addAll(defenders);
        for (long userId : allUsers) {
            if (userId != UserInfo.NO_USER) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                servers.add(wu.getFromServerId());
            }
        }
        if (servers.size() <= 1)
            return;
        long score = calcScore(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, specialDamageMap);
        recordKill(user.getId(), score, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackerIds, isAttackerWin, specialDamageMap);
    }

    private void recordKill(long userId, long score, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackerIds, boolean isAttackerWin, Map<Long, Map<Integer, Double>> specialDamageMap) {
        if (score == 0)
            return;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.getCityLevel() < GlobalConf.instance.getStWarMinRewradCityLevelLimit())
            return;
        SpaceWar currentWar = SpaceWarService.instance.getCurrentWar();
        if (currentWar == null || Time.nowLong() >= currentWar.getFinishTime())
            return;
        long now = Time.nowLong();
        if (now > currentWar.getFinishTime() || now < currentWar.getStartTime()) {
            return;
        }
        SpaceWarUserScore userScore = SpaceWarDbToolManager.instance.findUserScore(currentWar.getId(), userId);
        int dateId = GameUtility.getDateId(worldUser.getLastSyncTime() * Time.Second);
        if (userScore == null) {
            userScore = new SpaceWarUserScore();
            userScore.setWarId(currentWar.getId());
            userScore.setUserId(userId);
            userScore.setAllianceId(worldUser.getAllianceId());
            userScore.setServerId(worldUser.getFromServerId());
            userScore.addScore(score);
            userScore.setLastLoginTime(dateId);
            SpaceWarService.instance.saveUserScore(userScore);
        } else {
            userScore.addScore(score);
            userScore.setLastLoginTime(dateId);
            SpaceWarService.instance.updateUserScore(userScore);
        }

        if (worldUser.hasAlliance()) {
            SpaceWarAllianceScore alliScore = SpaceWarDbToolManager.instance.findAlliScore(currentWar.getId(), worldUser.getAllianceId());
            if (alliScore == null) {
                alliScore = new SpaceWarAllianceScore();
                alliScore.setWarId(currentWar.getId());
                alliScore.setAllianceId(worldUser.getAllianceId());
                alliScore.setServerId(worldUser.getFromServerId());
                alliScore.addScore(score);
                SpaceWarService.instance.saveAlliScore(alliScore);
            } else {
                alliScore.addScore(score);
                SpaceWarService.instance.updateAlliScore(alliScore);
            }
        }

        currentWar.addKillScore(score, worldUser.getFromServerId());
        SpaceWarService.instance.updateWar(currentWar);
        SpaceWarFlagService.instance.addKillLog(userId, currentWar, killSoliderMap, deathSoliderMap, woundedSoliderMap, specialDamageMap);
        SpaceWarFlagService.instance.addBattleLog(userId, currentWar, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackerIds, isAttackerWin);
    }

    public void update() {
        long now = Time.nowLong();
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isInDefSvr()) {
            switch (war.getStatus()) {
            case Waitting:
                if (now >= war.getStartTime()) {
                    war.setStatus(SpaceWarStatus.Fight);
                    SpaceWarService.instance.updateWar(war);

                    SpaceWarActivityManager.instance.updateAct();
                    updateView();
                    tryUpdateWarStatus(war);
                }
                break;
            case Fight:
                if (now >= war.getFinishTime()) {
                    war.setResult(war.getAttackScore() >= war.getDefendScore() ? SpaceWarResult.AtkWin : SpaceWarResult.DefWin);
                    war.setStatus(SpaceWarStatus.Finish);
                    SpaceWarService.instance.updateWar(war);
                    LoggerService.debug("spacewar finished!id={}, attacker={}, defender={}, attackScore={}, defendScore={}, result={}", war.getId(),
                            war.getAttackServerId(), war.getDefendServerId(), war.getAttackScore(), war.getDefendScore(), war.getResult().toString());
                    SpaceWarService.instance.updateEnemy(war);

                    SpaceWarActivityManager.instance.updateAct();
                    updateView();
                    tryUpdateWarStatus(war);

                    SpaceServerExt atkExt = SpaceWarDataManager.instance.findServerExt(war.getAttackServerId());
                    if (atkExt != null) {
                        atkExt.addBattleResult(war.getResult() == SpaceWarResult.AtkWin);
                        SpaceWarService.instance.updateServerExt(atkExt);
                    }
                    SpaceServerExt defExt = SpaceWarDataManager.instance.findServerExt(war.getDefendServerId());
                    if (defExt != null) {
                        defExt.addBattleResult(war.getResult() == SpaceWarResult.DefWin);
                        SpaceWarService.instance.updateServerExt(defExt);
                    }
                }
                break;
            case Finish:
                break;
            default:
                break;
            }
        }
    }

    public void calcReward(SpaceWar war) {
        Map<Long, Long> activeUsers = this.findActiveUsers();
        for (Entry<Long, Long> ent : activeUsers.entrySet()) {
            addToRewardMap(war, ent.getKey(), ent.getValue(), war.getServerReward(), SpaceWarNoticeType.RelamRank, -1);
        }

        List<SpaceWarUserScore> userScoreList = SpaceWarDbToolManager.instance.findUserScoreList(war.getId());
        int userIdx = 1;
        for (SpaceWarUserScore score : userScoreList) {
            if (score.inCurrentSvr()) {
                List<Reward> addReawrd = STWarRewardConfManager.getUserReward(userIdx);
                addToRewardMap(war, score.getUserId(), score.getAllianceId(), addReawrd, SpaceWarNoticeType.UserRank, userIdx);
            }
            userIdx += 1;
        }

        List<SpaceWarAllianceScore> alliScoreList = SpaceWarDbToolManager.instance.findAlliScoreList(war.getId());
        int alliIdx = 1;
        for (SpaceWarAllianceScore score : alliScoreList) {
            if (score.inCurrentSvr()) {
                List<Reward> addReward = STWarRewardConfManager.getAlliReward(alliIdx);
                Set<Long> users = AllianceService.instance.getAllianceMemberIdList(score.getAllianceId());
                for (long uid : users) {
                    addToRewardMap(war, uid, score.getAllianceId(), addReward, SpaceWarNoticeType.AlliRank, alliIdx);
                }
            }
            alliIdx += 1;
        }
    }

    private void addToRewardMap(SpaceWar war, long userId, long allianceId, List<Reward> rewardList, SpaceWarNoticeType notice, int rank) {
        SpaceWarRewardFlag flag = new SpaceWarRewardFlag();
        flag.setWarId(war.getId());
        flag.setUserId(userId);
        flag.setAllianceId(allianceId);
        flag.setNotice(notice);
        flag.setRank(rank);
        flag.setAttackServerId(war.getAttackServerId());
        flag.setDefendServerId(war.getDefendServerId());
        flag.setStartTime(war.getStartTime());
        if (war.getResult() == SpaceWarResult.AtkWin) {
            flag.setWin(war.getAttackServerId() == ConstantConfig.server_id);
        } else if (war.getResult() == SpaceWarResult.DefWin) {
            flag.setWin(war.getDefendServerId() == ConstantConfig.server_id);
        }
        flag.setRewards(rewardList);
        SpaceWarFlagService.instance.createRewardFlag(flag);
    }

    private Map<Long, Long> findActiveUsers() {
        Map<Long, Long> maps = Maps.newHashMap();
        int activeTime = (int) ((Time.nowLong() - 4 * Time.Week) / Time.Second);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultItems = dbTool.getList("select id, alliance_id from " + UserInfo.EntryTableName + " where last_sync_time>=" + activeTime, new Object[] {});
        for (Map resultItem : resultItems) {
            long id = ((Number) resultItem.get("id")).longValue();
            long alliance_id = ((Number) resultItem.get("alliance_id")).longValue();
            maps.put(id, alliance_id);
        }
        return maps;
    }

    private long calcScore(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Long, Map<Integer, Double>> specialDamageMap) {
        long addScore = 0;
        try {
            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders,
                    globalKillRate, allDeathSoldiers, false);
            for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                if (conf != null && ConfigManager.getInstance().getStWarKillScore().containsKey(conf.getLevel())) {
                    addScore += ent.getValue() * ConfigManager.getInstance().getStWarKillScore().get(conf.getLevel());
                }
            }
            addScore = (int) (addScore * rate);
            double addSpecialScore = 0;
            Map<Integer, Double> specialDamage = specialDamageMap.getOrDefault(user.getId(), new HashMap<>());
            for (Entry<Integer, Double> ent : specialDamage.entrySet()) {
                int gid = ent.getKey();
                double damage = ent.getValue();
                Integer score = null;
                if (GlobalType.isTitan(gid)) {
                    score = ConfigManager.getInstance().getStWarKillScore().get(97);
                } else if (GlobalType.isFighter(gid)) {
                    score = ConfigManager.getInstance().getStWarKillScore().get(98);
                }
                if (score != null) {
                    addSpecialScore += damage * score;
                }
            }
            addScore += (int) (addSpecialScore * rate);
        } catch (Exception e) {
            LoggerService.error("SpaceWarFightService.recordKillSolider error.", e);
        }
        return addScore;
    }

    private void tryUpdateWarStatus(SpaceWar war) {
        RPCSTWarSyncStatus.Request request = new RPCSTWarSyncStatus.Request();
        request.fromServerId = ConstantConfig.server_id;
        request.toServerId = war.getAttackServerId();
        request.warId = war.getId();
        request.status = war.getStatus().id();
        GSService.instance.sendCrossRequest(request);
    }

    public void updateView() {
        ViewSTWarStatus view = SpaceWarService.instance.getSTWarStatus();
        if (view == null)
            return;
        List<Long> allUsers = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUsers) {
            CommonResponse.getUpdate(userId).stWarStatus = view;
        }
    }

}
