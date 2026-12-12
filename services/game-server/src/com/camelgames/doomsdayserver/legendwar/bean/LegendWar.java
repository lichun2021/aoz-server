package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "lengend_war")
public class LegendWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "legend_war";

    private long id;
    private int startTime;
    private int endTime;
    private LegendWarStatus status = LegendWarStatus.Wait1;
    private int fight1;
    private int fight1End;
    private int fight2;
    private int fight2End;
    private int fight3;
    private int fight3End;
    private int fight4;
    private int fight4End;
    private List<Integer> servers = Lists.newArrayList();
    private int battleServerId;
    private long activityId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
        this.status = IdEnum.get(LegendWarStatus.class, rs.getInt("status"));
        this.fight1 = rs.getInt("fight1");
        this.fight1End = rs.getInt("fight1_end");
        this.fight2 = rs.getInt("fight2");
        this.fight2End = rs.getInt("fight2_end");
        this.fight3 = rs.getInt("fight3");
        this.fight3End = rs.getInt("fight3_end");
        this.fight4 = rs.getInt("fight4");
        this.fight4End = rs.getInt("fight4_end");
        this.servers = GameUtility.convertStringToList(rs.getString("servers"), Integer.class);
        this.battleServerId = rs.getInt("battle_server_id");
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "status", "fight1", "fight1_end", "fight2", "fight2_end", "fight3", "fight3_end", "fight4", "fight4_end", "servers", "battle_server_id",
                "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.startTime, this.endTime, this.status.id(), this.fight1, this.fight1End, this.fight2, this.fight2End, this.fight3, this.fight3End, this.fight4,
                this.fight4End, GameUtility.convertListToString(this.servers), this.battleServerId, this.activityId };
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
        return new long[] { id };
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

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public LegendWarStatus getStatus() {
        return status;
    }

    public void setStatus(LegendWarStatus status) {
        this.status = status;
    }

    public int getFight1() {
        return fight1;
    }

    public int getFight1End() {
        return fight1End;
    }

    public int getFight2() {
        return fight2;
    }

    public int getFight2End() {
        return fight2End;
    }

    public int getFight3() {
        return fight3;
    }

    public int getFight3End() {
        return fight3End;
    }

    public int getFight4() {
        return fight4;
    }

    public int getFight4End() {
        return fight4End;
    }

    public void setFight1(int fight1) {
        this.fight1 = fight1;
    }

    public void setFight1End(int fight1End) {
        this.fight1End = fight1End;
    }

    public void setFight2(int fight2) {
        this.fight2 = fight2;
    }

    public void setFight2End(int fight2End) {
        this.fight2End = fight2End;
    }

    public void setFight3(int fight3) {
        this.fight3 = fight3;
    }

    public void setFight3End(int fight3End) {
        this.fight3End = fight3End;
    }

    public void setFight4(int fight4) {
        this.fight4 = fight4;
    }

    public void setFight4End(int fight4End) {
        this.fight4End = fight4End;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public List<Integer> getServers() {
        return servers;
    }

    public void setServers(List<Integer> servers) {
        this.servers = servers;
    }

    public boolean inFight() {
        return this.status.inFight();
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

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

}
