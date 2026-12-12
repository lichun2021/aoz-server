package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Lists;

import net.spy.memcached.util.StringUtils;

@CacheAnnotation(prefix = "agrop")
public class AllianceGroup extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8430154654138217943L;
    public static final String EntryTableName = "alliance_group";
    public static final long NO_GROUP = 0L;

    private long id;
    private String name;
    private long allianceId;
    private long createUser;
    private long createTime;
    private List<Long> members = Lists.newArrayList();
    private long lastTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.allianceId = rs.getInt("alliance_id");
        this.createUser = rs.getLong("create_user");
        this.createTime = rs.getLong("create_time");
        this.members = GameUtility.convertStringToList(rs.getString("members"), Long.class);
        this.lastTime = rs.getLong("last_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "alliance_id", "create_user", "create_time", "members", "last_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.name, this.allianceId, this.createUser, this.createTime, GameUtility.convertListToString(this.members), this.lastTime };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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

    public String getName() {
        return name;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getCreateUser() {
        return createUser;
    }

    public long getCreateTime() {
        return createTime;
    }

    public List<Long> getMembers() {
        List<Long> newMems = Lists.newArrayList();
        for (long mem : members) {
            if (WorldUserManager.getInstance().isLocalUser(mem)) {
                newMems.add(mem);
            }
        }
        return newMems;
    }

    public long getLastTime() {
        return lastTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setCreateUser(long createUser) {
        this.createUser = createUser;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setMembers(List<Long> members) {
        this.members = members;
    }

    public void setLastTime(long lastTime) {
        this.lastTime = lastTime;
    }

    public void removeMember(long userId) {
        this.members.remove(userId);
    }

    public String getCreateUserName() {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.createUser);
        return worldUser == null ? ServerUtility.createDefaultUserName(this.createUser) : worldUser.getName();
    }

    public String getJoinUserName() {
        List<String> list = Lists.newArrayList();
        for (long member : this.getMembers()) {
            if (member != this.createUser) {
                WorldUser joinUser = WorldUserManager.getInstance().getUserRead(member);
                list.add(joinUser == null ? ServerUtility.createDefaultUserName(member) : joinUser.getName());
            }
        }
        String str = StringUtils.join(list, ",");
        if (str.endsWith(","))
            str = str.substring(0, str.length() - 1);
        return str;
    }

    public void addMember(long userId) {
        if (!this.members.contains(userId))
            this.members.add(userId);
    }

    public void addMember(List<Long> users) {
        for (long userId : users)
            this.addMember(userId);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
