package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "hero_skin")
public class HeroSkinInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6722648701855922044L;

    public static final String EntryTableName = "hero_skin_info";

    private long id;
    private long userId;
    private int heroSkinGid;
    private int heroGid;
    private int rank;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroSkinGid = rs.getInt("hero_skin_gid");
        this.heroGid = rs.getInt("hero_gid");
        this.rank = rs.getInt("rank");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "hero_skin_gid", "hero_gid", "`rank`" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.heroSkinGid, this.heroGid, this.rank };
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getHeroSkinGid() {
        return heroSkinGid;
    }

    public void setHeroSkinGid(int heroSkinGid) {
        this.heroSkinGid = heroSkinGid;
    }

    public int getHeroGid() {
        return heroGid;
    }

    public void setHeroGid(int heroGid) {
        this.heroGid = heroGid;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}
