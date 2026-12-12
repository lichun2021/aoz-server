package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 周一为一周的开始点
 */
@CacheAnnotation(prefix = "SurvivalWar_")
public class SurvivalWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war";

    private long id;
    private long activityId;
    private int maxRound;//最大轮数 为了赛季结束发奖方便查询
    private int round;//第几轮
    private long startTime;
    private long endTime;
    private long finishTime;
    private SurvivalWarStatus warStatus = SurvivalWarStatus.Wait;
    private long winAllianceId;
    private int battleServerId;
    private long warTime; // 战斗开始的那一天M
    private long weekStart; // 建索引,用来查询前后一个月以内的战斗
    private int mapIdx;
    private List<Long> alliances = new ArrayList<>();//按分组规则顺序排的联盟

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.maxRound = rs.getInt("max_round");
        this.round = rs.getInt("round");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.finishTime = rs.getLong("finish_time");
        this.warStatus = IdEnum.get(SurvivalWarStatus.class, rs.getInt("war_status"));
        this.winAllianceId = rs.getLong("win_alliance_id");
        this.battleServerId = rs.getInt("battle_server_id");
        this.warTime = rs.getLong("war_time");
        this.weekStart = rs.getLong("week_start");
        this.mapIdx = rs.getInt("map_idx");
        this.alliances = GameUtility.convertStringToList(rs.getString("alliances"), Long.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "activity_id", "max_round", "round", "start_time", "end_time", "finish_time", "war_status",
                "win_alliance_id", "battle_server_id", "war_time", "week_start", "map_idx", "alliances"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.activityId, this.maxRound, this.round, this.startTime, this.endTime, this.finishTime, this.warStatus.id(),
                this.winAllianceId, this.battleServerId, this.warTime, this.weekStart, this.mapIdx, GameUtility.convertListToString(this.alliances)
        };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] {"id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] {id};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public SurvivalWarStatus getWarStatus() {
        return warStatus;
    }

    public void setWarStatus(SurvivalWarStatus warStatus) {
        this.warStatus = warStatus;
    }

    public long getWinAllianceId() {
        return winAllianceId;
    }

    public void setWinAllianceId(long winAllianceId) {
        this.winAllianceId = winAllianceId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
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

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public boolean inFight() {
//        return this.warStatus == SurvivalWarStatus.Fight;
    	return (Time.nowLong() >= startTime && Time.nowLong() <= endTime);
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

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public int getMaxRound() {
        return maxRound;
    }

    public void setMaxRound(int maxRound) {
        this.maxRound = maxRound;
    }

    public List<Long> getAlliances() {
        return alliances;
    }

    public void setAlliances(List<Long> alliances) {
        this.alliances = alliances;
    }

    public int getCurFightStage() {
        Map<Integer, SurvivalWarStageConfig> stageConfMap = ConfigManager.getInstance().getSurvivalWarStageConfigMap();
        long now = Time.nowLong();
        long stageStartTime = startTime;
        for (int i = 1; i <= stageConfMap.size(); i++) {
            SurvivalWarStageConfig config = stageConfMap.get(i);
            long duration = config.getDuration() * Time.Minute;
            if (now > stageStartTime && now < stageStartTime + duration) {
                return i;
            }
            stageStartTime += duration;
        }
        return -1;
    }

    public int getStageOpenNodelv() {
        int curStage = getCurFightStage();
        SurvivalWarStageConfig stageConf = ConfigManager.getInstance().getSurvivalWarStageConfigMap().get(curStage);
        if (stageConf != null) {
            return stageConf.getOpenLevel();
        }
        return 999;
    }

    @Override
    public String toString() {
        return "SurvivalWar{" +
                "WarId=" + id +
                ", 开始时间=" + Time.formatDateTime1(startTime) +
                ", 结束时间=" + Time.formatDateTime1(endTime) +
                ", 此场比赛参战联盟=" + alliances.toString() +
                '}';
    }

}
