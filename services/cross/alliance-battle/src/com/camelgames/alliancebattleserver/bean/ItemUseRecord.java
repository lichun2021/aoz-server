package com.camelgames.alliancebattleserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "i_u_r")
public class ItemUseRecord extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -644675128760579489L;
    private long id;
    private long userId;
    private long gid;
    private long level;
    private int count;
    private long battleId;
    private long ts;
    transient private Object[] oldColumnValue;
    
    public static final String EntryTableName="item_use_record";
    

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id =rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid= rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.battleId = rs.getLong("battle_id");
        this.ts = rs.getLong("ts");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id","user_id","gid","level","count","battle_id","ts"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id,userId,gid,level,count,battleId,ts};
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
        return new String[] {"id"};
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
        return new long[] {id};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id =id;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getGid() {
        return gid;
    }

    public void setGid(long gid) {
        this.gid = gid;
    }

    public long getLevel() {
        return level;
    }

    public void setLevel(long level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public long getBattleId() {
        return battleId;
    }

    public void setBattleId(long battleId) {
        this.battleId = battleId;
    }

    public long getTs() {
        return ts;
    }

    public void setTs(long ts) {
        this.ts = ts;
    }

    @Override
    public OwnerType getOwnerType() {
        // TODO Auto-generated method stub
        return null;
    }
    
    

    
    
}
