package com.camelgames.doomsdayserver.battlefield.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class BattleFieldBattleReportResult extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 3007366820319540843L;

    private static TypeReference<List<PvpUser>> ListType = new TypeReference<List<PvpUser>>() {
    };

    private long id;
    private long serverId;
    private long userId;
    private long playBackId;
    private boolean attack;
    private long nodeId;
    private boolean win;
    private int endTime = Time.nowInt();
    protected List<PvpUser> attackerList = Lists.newArrayList();
    protected List<PvpUser> defenderList = Lists.newArrayList();
    private boolean quickFight;

    public final static long NO_REPORT = 0L;

    private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.serverId = rs.getLong("server_id");
        this.userId = rs.getLong("user_id");
        this.playBackId = rs.getLong("play_back_id");
        this.attack = rs.getBoolean("attack");
        this.nodeId = rs.getLong("node_id");
        this.win = rs.getBoolean("win");
        this.endTime = rs.getInt("end_time");
        this.quickFight = rs.getBoolean("quick_fight");
        processPvpUser(rs);
    }

    protected void processPvpUser(ResultSet rs) throws SQLException {
        this.attackerList = JSON.parseObject(rs.getString("attackers"), ListType);
        this.defenderList = JSON.parseObject(rs.getString("defenders"), ListType);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "user_id", "play_back_id", "attack", "node_id", "win", "end_time", "attackers", "defenders", "quick_fight" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.serverId, this.userId, this.playBackId, this.attack, this.nodeId, this.win, this.endTime, JSON.toJSONString(this.attackerList), JSON.toJSONString(
                this.defenderList), this.quickFight };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public boolean isAttack() {
        return attack;
    }

    public long getNodeId() {
        return nodeId;
    }

    public boolean isWin() {
        return win;
    }

    public int getEndTime() {
        return endTime;
    }

    public long getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAttack(boolean attack) {
        this.attack = attack;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public List<PvpUser> getAttackerList() {
        return attackerList;
    }

    public void setAttackerList(List<PvpUser> attackerList) {
        this.attackerList = attackerList;
    }

    public List<PvpUser> getDefenderList() {
        return defenderList;
    }

    public void setDefenderList(List<PvpUser> defenderList) {
        this.defenderList = defenderList;
    }

    public boolean isQuickFight() {
        return quickFight;
    }

  

    public void setQuickFight(boolean quickFight) {
        this.quickFight = quickFight;
    }

    public String getAttackerMapStr() {
        return JSON.toJSONString(this.attackerList);
    }

    public String getDefenderMapStr() {
        return JSON.toJSONString(this.defenderList);
    }
}
