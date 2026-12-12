package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class WorldSurvivalWar extends WorldSurvivalEntity {

    private long startTime;
    private long endTime;
    private SurvivalWarStatus status = SurvivalWarStatus.Wait;
    private long winAllianceId;
    private long activityId;
    private int battleServerId;
    private long warTime;
    private int warIndex;
    //allianceId:nodeId
    private Map<Long, Long> alliNodeMap = Maps.newHashMap();
    private List<Long> nodeIds = Lists.newArrayList();
    private long weekStart;
    private int mapIdx;
    // 战场内联盟排行榜
    private Ranking alliRank;
    // 战场内玩家排行榜
    private Ranking userRank;
    //ticker相关
    private Multimap<Integer, Long> alreadySendTickerMap = ArrayListMultimap.create();
    private long firstScoreUserId;
    private long firstScoreUserTime;
    private long firstScoreAlliId;
    private long firstScoreAlliTime;
    private long lastBigBattleNoticeTime;

	private Map<Integer, Long> firstOccupyLvNodeAllis = Maps.newHashMap();//key:lv,valye:allianceId
    private long serverOpenTime;

    @Override
    protected void copyFrom(WorldSurvivalEntity entity) {
        WorldSurvivalWar obj = (WorldSurvivalWar) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.status = obj.status;
        this.winAllianceId = obj.winAllianceId;
        this.activityId = obj.activityId;
        this.battleServerId = obj.battleServerId;
        this.warTime = obj.warTime;
        this.warIndex = obj.warIndex;
        this.alliNodeMap = Maps.newHashMap(obj.alliNodeMap);
        this.nodeIds = Lists.newArrayList(obj.nodeIds);
        this.weekStart = obj.weekStart;
        this.mapIdx = obj.mapIdx;
        this.alliRank = obj.alliRank;
        this.userRank = obj.userRank;

        this.alreadySendTickerMap = obj.alreadySendTickerMap;
        this.firstScoreUserId = obj.firstScoreUserId;
        this.firstScoreUserTime = obj.firstScoreUserTime;
        this.firstScoreAlliId = obj.firstScoreAlliId;
        this.firstScoreAlliTime = obj.firstScoreAlliTime;
        this.lastBigBattleNoticeTime = obj.lastBigBattleNoticeTime;
        this.firstOccupyLvNodeAllis = obj.firstOccupyLvNodeAllis;
        this.serverOpenTime = obj.serverOpenTime;
    }

    public WorldSurvivalWar(long id) {
        this.id = id;
        this.warId = WorldSurvivalEntity.NoWar;
    }

    @Override
    protected WorldSurvivalEntity copyTo() {
        WorldSurvivalWar obj = new WorldSurvivalWar(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public SurvivalWarStatus getStatus() {
        return status;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void setStatus(SurvivalWarStatus status) {
        this.status = status;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getWinAllianceId() {
        return winAllianceId;
    }

    public void setWinAllianceId(long winAllianceId) {
        this.winAllianceId = winAllianceId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getWarTime() {
        return warTime;
    }

    public void setWarTime(long warTime) {
        this.warTime = warTime;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public void setWarIndex(int warIndex) {
        this.warIndex = warIndex;
    }

    public Map<Long, Long> getAlliNodeMap() {
        return alliNodeMap;
    }

    public void setAlliNodeMap(Map<Long, Long> alliNodeMap) {
        this.alliNodeMap = alliNodeMap;
    }

    public List<Long> getNodeIds() {
        return Lists.newArrayList(nodeIds);
    }

    public void setNodeIds(List<Long> nodeIds) {
        this.nodeIds = nodeIds;
    }

    public List<Long> getAlliIds() {
        return Lists.newArrayList(this.alliNodeMap.keySet());
    }

    public boolean inFight() {
        return this.status == SurvivalWarStatus.Fight;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public long getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(long weekStart) {
        this.weekStart = weekStart;
    }

    public int getMapIdx() {
        return mapIdx;
    }

    public void setMapIdx(int mapIdx) {
        this.mapIdx = mapIdx;
    }

    public long getAllianceBaseNodeId(long allianceId) {
        return alliNodeMap.containsKey(allianceId) ? alliNodeMap.get(allianceId) : 0;
    }

    public void refreshAlliScore(long allianceId, long score) {
        if (alliRank == null) {
            alliRank = new Ranking(GameEnums.RankInfoType.SurvivalWarAlliRank);
        }
        // 比赛未开始需要显示排行榜, 所以不过滤0分
        alliRank.recordRanking(allianceId, score, Long.MAX_VALUE - Time.nowLong(), allianceId);
        LoggerService.debug("refreshAlliScore alliance id {} score {}", allianceId, score);
        List<RankUnit> top1List = alliRank.topN(1);
        if (top1List != null && !top1List.isEmpty()) {
            long uid = top1List.get(0).getId();
            if (uid != firstScoreAlliId && top1List.get(0).getScore() > 0) {
                firstScoreAlliId = uid;
                firstScoreAlliTime = Time.nowLong();
                boolean alreadySent = checkTickerSent(TickerNoticeType.SWAlliScoreFirst, uid);
                SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
                if (!alreadySent && Time.nowLong() > startTime + constantConf.getNoticeTime() * Time.Minute && Time.nowLong() < endTime) {
                    SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(uid);
                    if (alliInfo != null) {
                        SurvivalWarFlagService.instance.sendTicker(id, TickerNoticeType.SWAlliScoreFirst, alliInfo.getName(), alliInfo.getShortName(), null, String.valueOf(alliInfo.getServerId()));
                        alreadySendTickerMap.put(TickerNoticeType.SWAlliScoreFirst.id(), uid);
                        LoggerService.debug("SWAlliScoreFirst alli:{}", alliInfo.getId());
                    }
                }
            }
        }
    }

    public Ranking getAlliRank() {
        return alliRank;
    }

    public void refreshUserScore(long userId, long score) {
        if (userRank == null) {
            userRank = new Ranking(GameEnums.RankInfoType.SurvivalWarUserRank);
        }
        if (score <= 0) {
            return;
        }
        userRank.recordRanking(userId, score, Long.MAX_VALUE - Time.nowLong(), userId);
        LoggerService.debug("refreshUserScore user id {} score {}", userId, score);
        List<RankUnit> top1List = userRank.topN(1);
        if (top1List != null && !top1List.isEmpty()) {
            long uid = top1List.get(0).getId();
            if (uid != firstScoreUserId && top1List.get(0).getScore() > 0) {
                firstScoreUserId = uid;
                firstScoreUserTime = Time.nowLong();
                boolean alreadySent = checkTickerSent(TickerNoticeType.SWUserScoreFirst, uid);
                SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
                if (!alreadySent && Time.nowLong() > startTime + constantConf.getNoticeTime() * Time.Minute && Time.nowLong() < endTime) {
                    SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(uid);
                    if (userInfo != null) {
                        SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(userInfo.getAllianceId());
                        if (alliInfo != null) {
                            SurvivalWarFlagService.instance.sendTicker(id, TickerNoticeType.SWUserScoreFirst, userInfo.getName(), alliInfo.getShortName(), null, String.valueOf(alliInfo.getServerId()));
                            alreadySendTickerMap.put(TickerNoticeType.SWUserScoreFirst.id(), userId);
                            LoggerService.debug("SWUserScoreFirst user:{}", userInfo.getId());
                        }
                    }
                }
            }
        }
    }

    public Ranking getUserRank() {
        return userRank;
    }


    public Multimap<Integer, Long> getAlreadySendTickerMap() {
        return alreadySendTickerMap;
    }

    public void setAlreadySendTickerMap(Multimap<Integer, Long> alreadySendTickerMap) {
        this.alreadySendTickerMap = alreadySendTickerMap;
    }

    public long getFirstScoreUserId() {
        return firstScoreUserId;
    }

    public void setFirstScoreUserId(long firstScoreUserId) {
        this.firstScoreUserId = firstScoreUserId;
    }

    public long getFirstScoreUserTime() {
        return firstScoreUserTime;
    }

    public void setFirstScoreUserTime(long firstScoreUserTime) {
        this.firstScoreUserTime = firstScoreUserTime;
    }

    public long getFirstScoreAlliId() {
        return firstScoreAlliId;
    }

    public void setFirstScoreAlliId(long firstScoreAlliId) {
        this.firstScoreAlliId = firstScoreAlliId;
    }

    public long getFirstScoreAlliTime() {
        return firstScoreAlliTime;
    }

    public void setFirstScoreAlliTime(long firstScoreAlliTime) {
        this.firstScoreAlliTime = firstScoreAlliTime;
    }

    public Map<Integer, Long> getFirstOccupyLvNodeAllis() {
        return firstOccupyLvNodeAllis;
    }

    public void setFirstOccupyLvNodeAllis(Map<Integer, Long> firstOccupyLvNodeAllis) {
        this.firstOccupyLvNodeAllis = firstOccupyLvNodeAllis;
    }


    public boolean checkTickerSent(TickerNoticeType type, long uid) {
        return alreadySendTickerMap.containsEntry(type.id(), uid);
    }

    public long getServerOpenTime() {
        return serverOpenTime;
    }

    public void setServerOpenTime(long serverOpenTime) {
        this.serverOpenTime = serverOpenTime;
    }
    
    public long getLastBigBattleNoticeTime() {
		return lastBigBattleNoticeTime;
	}

	public void setLastBigBattleNoticeTime(long lastBigBattleNoticeTime) {
		this.lastBigBattleNoticeTime = lastBigBattleNoticeTime;
	}
}
