package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "king_i")
public class KingdomInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619927631006L;

    public static final boolean NotQueen = false;
    public static final String EntryTableName = "kingdom_info";
    public static final String DefaultKingdomName = "";
    public static final String DefaultKingName = "";
    private long id;
    private long warId;
    private long allianceId;
    private long kingId;
    private String kingName = DefaultKingName;
    private int kingTime;
    private String kingdomName = DefaultKingdomName;
    private int kingdomNameTime;
    private int kingdomFlag;
    private int resourceGid;
    private int resourceTime;
    private Map<Integer, Integer> packages = Maps.newHashMap();
    private int startTime;
    private int finishTime;
    private boolean queen;
    private boolean crossWar;
    private CrossKingdomWarResult crossWarResult = CrossKingdomWarResult.Waitting;
    private int crossWarAttackServerId;
    private int crossWarDefendServerId;
    private long crossWarAttackWinAllianceId;
    private long crossWarDefendWinAllianceId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.kingId = rs.getLong("king_id");
        this.kingName = rs.getString("king_name");
        this.kingTime = rs.getInt("king_time");
        this.kingdomName = rs.getString("kingdom_name");
        this.kingdomNameTime = rs.getInt("kingdom_name_time");
        this.kingdomFlag = rs.getInt("kingdom_flag");
        this.resourceGid = rs.getInt("resource_gid");
        this.resourceTime = rs.getInt("resource_time");
        this.packages = GameUtility.parseTypeCountStringToMap(rs.getString("packages"));
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
        this.queen = rs.getBoolean("queen");
        this.crossWar = rs.getBoolean("cross_war");
        this.crossWarResult = IdEnum.get(CrossKingdomWarResult.class, rs.getInt("cross_war_result"));
        this.crossWarAttackServerId = rs.getInt("cross_war_attack_server_id");
        this.crossWarDefendServerId = rs.getInt("cross_war_defend_server_id");
        this.crossWarAttackWinAllianceId = rs.getLong("cross_war_attack_win_alliance_id");
        this.crossWarDefendWinAllianceId = rs.getLong("cross_war_defend_win_alliance_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "king_id", "king_name", "king_time", "kingdom_name", "kingdom_name_time", "kingdom_flag", "resource_gid", "resource_time", "packages",
                "start_time", "finish_time", "queen", "cross_war", "cross_war_result", "cross_war_attack_server_id", "cross_war_defend_server_id", "cross_war_attack_win_alliance_id",
                "cross_war_defend_win_alliance_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, this.warId, this.allianceId, this.kingId, this.kingName, this.kingTime, this.kingdomName, this.kingdomNameTime, this.kingdomFlag, this.resourceGid, this.resourceTime,
                GameUtility.parseTypeCountMapToString(this.packages), this.startTime, this.finishTime, this.queen, this.crossWar, this.crossWarResult.id(), this.crossWarAttackServerId,
                this.crossWarDefendServerId, this.crossWarAttackWinAllianceId, this.crossWarDefendWinAllianceId };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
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
        return new long[] { this.id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getKingId() {
        return kingId;
    }

    public void setKingId(long kingId) {
        this.kingId = kingId;
    }

    public String getKingName() {
        return kingName;
    }

    public void setKingName(String kingName) {
        this.kingName = kingName;
    }

    public int getKingTime() {
        return kingTime;
    }

    public void setKingTime(int kingTime) {
        this.kingTime = kingTime;
    }

    public String getKingdomName() {
        return kingdomName;
    }

    public void setKingdomName(String kingdomName) {
        this.kingdomName = kingdomName;
    }

    public int getKingdomNameTime() {
        return kingdomNameTime;
    }

    public void setKingdomNameTime(int kingdomNameTime) {
        this.kingdomNameTime = kingdomNameTime;
    }

    public int getKingdomFlag() {
        return kingdomFlag;
    }

    public void setKingdomFlag(int kingdomFlag) {
        this.kingdomFlag = kingdomFlag;
    }

    public int getResourceGid() {
        return resourceGid;
    }

    public void setResourceGid(int resourceGid) {
        this.resourceGid = resourceGid;
    }

    public int getResourceTime() {
        return resourceTime;
    }

    public void setResourceTime(int resourceTime) {
        this.resourceTime = resourceTime;
    }

    public Map<Integer, Integer> getPackages() {
        return packages;
    }

    public void setPackages(Map<Integer, Integer> packages) {
        this.packages = packages;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int changeKingdomNameTimeCD() {
        int nextTime = this.kingdomNameTime + GlobalConf.instance.getChaggeKingdomNameCD();
        if (nextTime > Time.nowInt()) {
            return nextTime - Time.nowInt();
        }
        return 0;
    }

    public int changeResourceTimeCD() {
        int nextTime = this.resourceTime + GlobalConf.instance.getChangeKingdomResourceCD();
        return nextTime > Time.nowInt() ? nextTime - Time.nowInt() : 0;
    }

    public boolean isQueen() {
        return queen;
    }

    public void setQueen(boolean queen) {
        this.queen = queen;
    }

    @Override
    public String toString() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", id);
        map.put("warId", warId);
        map.put("allianceId", allianceId);
        map.put("kingId", kingId);
        map.put("kingName", kingName);
        map.put("kingTime", kingTime);
        map.put("kingdomName", kingdomName);
        map.put("kingdomNameTime", kingdomNameTime);
        map.put("kingdomFlag", kingdomFlag);
        map.put("resourceGid", resourceGid);
        map.put("resourceTime", resourceTime);
        map.put("packages", packages);
        map.put("startTime", startTime);
        map.put("finishTime", finishTime);
        map.put("queen", queen);
        map.put("cross_war", this.crossWar);
        map.put("cross_war_result", this.crossWarResult.id());
        map.put("cross_war_attack_server_id", this.crossWarAttackServerId);
        map.put("cross_war_defend_server_id", this.crossWarDefendServerId);
        map.put("cross_war_attack_win_alliance_id", this.crossWarAttackWinAllianceId);
        map.put("cross_war_defend_win_alliance_id", this.crossWarDefendWinAllianceId);
        return JsonUtils.toString(map);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean isCrossWar() {
        return crossWar;
    }

    public void setCrossWar(boolean crossWar) {
        this.crossWar = crossWar;
    }

    public CrossKingdomWarResult getCrossWarResult() {
        return crossWarResult;
    }

    public int getCrossWarAttackServerId() {
        return crossWarAttackServerId;
    }

    public int getCrossWarDefendServerId() {
        return crossWarDefendServerId;
    }

    public long getCrossWarAttackWinAllianceId() {
        return crossWarAttackWinAllianceId;
    }

    public long getCrossWarDefendWinAllianceId() {
        return crossWarDefendWinAllianceId;
    }

    public void setCrossWarResult(CrossKingdomWarResult crossWarResult) {
        this.crossWarResult = crossWarResult;
    }

    public void setCrossWarAttackServerId(int crossWarAttackServerId) {
        this.crossWarAttackServerId = crossWarAttackServerId;
    }

    public void setCrossWarDefendServerId(int crossWarDefendServerId) {
        this.crossWarDefendServerId = crossWarDefendServerId;
    }

    public void setCrossWarAttackWinAllianceId(long crossWarAttackWinAllianceId) {
        this.crossWarAttackWinAllianceId = crossWarAttackWinAllianceId;
    }

    public void setCrossWarDefendWinAllianceId(long crossWarDefendWinAllianceId) {
        this.crossWarDefendWinAllianceId = crossWarDefendWinAllianceId;
    }

    public boolean isOccupiedInDefSvr() {
        return this.crossWar && this.crossWarResult == CrossKingdomWarResult.AtkWin && this.crossWarDefendServerId == ConstantConfig.server_id;
    }

}
