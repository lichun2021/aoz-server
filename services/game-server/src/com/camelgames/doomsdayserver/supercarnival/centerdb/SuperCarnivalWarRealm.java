package com.camelgames.doomsdayserver.supercarnival.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_carnival_war_realm_")
public class SuperCarnivalWarRealm extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_realm";

    private long id;
    private long warId;
    private int serverId;
    private long score;
    private boolean reward;
    private boolean superCarnivalWarTicket;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        warId = rs.getLong("war_id");
        serverId = rs.getInt("server_id");
        score = rs.getLong("score");
        reward = rs.getBoolean("reward");
        superCarnivalWarTicket = rs.getBoolean("super_sarnival_war_ticket");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "server_id", "score", "reward", "super_sarnival_war_ticket" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, serverId, score, reward, superCarnivalWarTicket };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getWarId() {
        return warId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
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

    public boolean isReward() {
        return reward;
    }

    public void setReward(boolean reward) {
        this.reward = reward;
    }

    public void addScore(long s) {
        this.score += s;
    }

    public boolean isLocalRealm() {
        return this.serverId == ConstantConfig.server_id;
    }

    public boolean isSuperCarnivalWarTicket() {
        return superCarnivalWarTicket;
    }

    public void setSuperCarnivalWarTicket(boolean superCarnivalWarTicket) {
        this.superCarnivalWarTicket = superCarnivalWarTicket;
    }

}