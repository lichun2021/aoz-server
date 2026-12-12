package com.camelgames.crossmineserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_mine_battle_log")
public class CrossMineBattleLog extends EntryObject implements SqlObject {


    private static final long serialVersionUID = -7497227254727882249L;

    public static final transient String EntryTableName = "cross_mine_battle_log";

    private long id;
    private long attackUserId;
    private int attackServerId;
    private long defenceUserId;
    private int defenceServerId;
    private String battleType;
    private long nodeId;
    private long createTime;
    private boolean attackWin;
    private int robCount;

    private transient Object[] oldColumnValue;

    public static final String BATTLE_TYPE_ROB = "rob";
    public static final String Battle_TYPE_OCCUPY = "occupy";
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.createTime = rs.getLong("create_time");
        this.nodeId = rs.getLong("node_id");
        this.battleType = rs.getString("battle_type");
        this.attackWin = rs.getBoolean("attack_win");
        this.robCount = rs.getInt("rob_count");
        this.attackUserId = rs.getLong("attack_user_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defenceUserId = rs.getLong("defence_user_id");
        this.defenceServerId = rs.getInt("defence_server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "create_time", "node_id", "battle_type", "attack_win", "rob_count", "attack_user_id", "attack_server_id", "defence_user_id",
                "defence_server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.createTime, this.nodeId, this.battleType, this.attackWin, this.robCount, this.attackUserId, this.attackServerId,
                this.defenceUserId, this.defenceServerId };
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
        return new String[] { "" };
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

    public long getAttackUserId() {
        return attackUserId;
    }

    public void setAttackUserId(long attackUserId) {
        this.attackUserId = attackUserId;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public long getDefenceUserId() {
        return defenceUserId;
    }

    public void setDefenceUserId(long defenceUserId) {
        this.defenceUserId = defenceUserId;
    }

    public int getDefenceServerId() {
        return defenceServerId;
    }

    public void setDefenceServerId(int defenceServerId) {
        this.defenceServerId = defenceServerId;
    }

    public String getBattleType() {
        return battleType;
    }

    public void setBattleType(String battleType) {
        this.battleType = battleType;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public boolean isAttackWin() {
        return attackWin;
    }

    public void setAttackWin(boolean attackWin) {
        this.attackWin = attackWin;
    }

    public int getRobCount() {
        return robCount;
    }

    public void setRobCount(int robCount) {
        this.robCount = robCount;
    }

}
