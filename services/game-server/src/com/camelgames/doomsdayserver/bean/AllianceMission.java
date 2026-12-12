package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "alliance_mission")
public class AllianceMission extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060526L;

    public final transient String EntryTableName = "alliance_mission";

    private transient Object[] oldColumnValue;

    private long id;
    private long allianceId;
    private int gid;
    private boolean valid;
    private long currentNum;
    private long target1;
    private long target2;
    private long target3;
    private Set<Long> signinUsers = Sets.newHashSet();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.valid = rs.getBoolean("valid");
        this.currentNum = rs.getLong("current_num");
        this.target1 = rs.getLong("target1");
        this.target2 = rs.getLong("target2");
        this.target3 = rs.getLong("target3");
        this.signinUsers = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("signin_users"), Long.class));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "gid", "valid", "current_num", "target1", "target2", "target3", "signin_users" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.gid, this.valid, this.currentNum, this.target1, this.target2, this.target3, GameUtility.convertListToString(this.signinUsers) };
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
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "current_num" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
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
        return OwnerType.Alliance;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getGid() {
        return gid;
    }

    public long getCurrentNum() {
        return currentNum;
    }

    public long getTarget1() {
        return target1;
    }

    public long getTarget2() {
        return target2;
    }

    public long getTarget3() {
        return target3;
    }

    public Set<Long> getSigninUsers() {
        return Sets.newHashSet(signinUsers);
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setCurrentNum(long currentNum) {
        this.currentNum = currentNum;
    }

    public void setTarget1(long target1) {
        this.target1 = target1;
    }

    public void setTarget2(long target2) {
        this.target2 = target2;
    }

    public void setTarget3(long target3) {
        this.target3 = target3;
    }

    public void setSigninUsers(Set<Long> signinUsers) {
        this.signinUsers = signinUsers;
    }

    public void addSignInUser(long userId) {
        this.signinUsers.add(userId);
        this.currentNum = this.signinUsers.size();
    }

    public void addCurrentNum(long addNum) {
        this.currentNum += addNum;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public void clearSigninUsers() {
        this.signinUsers = Sets.newHashSet();
    }

}
