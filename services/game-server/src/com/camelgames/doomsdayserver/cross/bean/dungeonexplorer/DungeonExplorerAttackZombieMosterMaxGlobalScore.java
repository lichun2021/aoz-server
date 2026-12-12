package com.camelgames.doomsdayserver.cross.bean.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @ClassName DungeonExplorerAttackZombieMosterGlobalScore
 * @Author: Yongcun Chen
 * @Desc: 攻击丧尸专属怪物伤害跨服最高分
 * @Date: 2022/1/27 20:46
 * @Version 2022@CamelGame
 */
@CacheAnnotation(prefix = "dungeon_explorer_max_global_score")
public class DungeonExplorerAttackZombieMosterMaxGlobalScore extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8516889542737408162L;
    public static final String EntryTableName = "dungeon_explorer_attack_zombie_monster_max_global_score";

    protected long id;
    protected int groupId;
    protected long userId;
    protected String userName;
    protected int serverId;
    protected long score;
    protected long allianceId;
    protected String allianceShortName;
    protected long addTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.groupId = rs.getInt("group_id");
        this.userId = rs.getLong("user_id");
        this.userName = rs.getString("user_name");
        this.serverId = rs.getInt("server_id");
        this.score = rs.getLong("score");
        this.allianceId = rs.getLong("alliance_id");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.addTime = rs.getLong("add_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "group_id", "user_id", "user_name", "server_id", "score", "alliance_id", "alliance_short_name", "add_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.groupId, this.userId, this.userName, this.serverId, this.score, this.allianceId, this.allianceShortName, this.addTime};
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
        return new String[]{"id"};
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
        return new long[]{this.id};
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

    public long getId() {
        return id;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public long getAddTime() {
        return addTime;
    }

    public void setAddTime(long addTime) {
        this.addTime = addTime;
    }
}
