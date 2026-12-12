package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;

@CacheAnnotation(prefix = "expedition_war_bet_")
public class ExpeditionWarBet extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "expedition_war_bet";

    private long id;
    private long userId;
    private long warId;
    private int serverId;
    private long activityId;
    private long seasonIdx;
    private long loopIdx;
    private ExpeditionWarType warType = ExpeditionWarType.Semi;
    private int betServer;
    private int winServer;
    private int betMojo;
    private int retMojo;
    private int retFlag; // winServer>0 , retFlag>0 才会去发奖励
    private int orderId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.serverId = rs.getInt("server_id");
        this.activityId = rs.getLong("activity_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.betServer = rs.getInt("bet_server");
        this.winServer = rs.getInt("win_server");
        this.betMojo = rs.getInt("bet_mojo");
        this.retMojo = rs.getInt("ret_mojo");
        this.retFlag = rs.getInt("ret_flag");
        this.warType = IdEnum.get(ExpeditionWarType.class, rs.getInt("war_type"));
        this.orderId = rs.getInt("order_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "server_id", "activity_id", "season_idx", "loop_idx", "bet_server", "win_server", "bet_mojo", "ret_mojo", "ret_flag", "war_type", "order_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.serverId, this.activityId, this.seasonIdx, this.loopIdx, this.betServer, this.winServer, this.betMojo, this.retMojo, this.retFlag,
                this.warType.id(), this.orderId };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getBetServer() {
        return betServer;
    }

    public void setBetServer(int betServer) {
        this.betServer = betServer;
    }

    public int getWinServer() {
        return winServer;
    }

    public void setWinServer(int winServer) {
        this.winServer = winServer;
    }

    public int getBetMojo() {
        return betMojo;
    }

    public void setBetMojo(int betMojo) {
        this.betMojo = betMojo;
    }

    public int getRetMojo() {
        return retMojo;
    }

    public void setRetMojo(int retMojo) {
        this.retMojo = retMojo;
    }

    public int getRetFlag() {
        return retFlag;
    }

    public void setRetFlag(int retFlag) {
        this.retFlag = retFlag;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionWarType warType) {
        this.warType = warType;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

}