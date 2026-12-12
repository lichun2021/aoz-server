package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "attri_reforge_log_")
public class HeroSuperAttributeReforgeLog extends EntryObject implements SqlObject {
    
    private static final long serialVersionUID = -912694737505788313L;
    public static final String EntryTableName = "hero_super_attri_reforge_log";
    transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private int heroGid;
    private String attriIds;
    private String attriLevels;
    private int lockZero;
    private int lockOne;
    private int lockTwo;
    private int lockThree;
    private int lockFour;
    private int totalTimes;
    private int totalPieces;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroGid = rs.getInt("hero_gid");
        this.attriIds = rs.getString("attri_ids");
        this.attriLevels = rs.getString("attri_levels");
        this.lockZero = rs.getInt("lock_zero");
        this.lockOne = rs.getInt("lock_one");
        this.lockTwo = rs.getInt("lock_two");
        this.lockThree = rs.getInt("lock_three");
        this.lockFour = rs.getInt("lock_four");
        this.totalTimes = rs.getInt("total_times");
        this.totalPieces = rs.getInt("total_pieces");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "hero_gid", "attri_ids", "attri_levels",
                "lock_zero", "lock_one", "lock_two", "lock_three", "lock_four", "total_times", "total_pieces"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object [] {
                id, userId, heroGid, attriIds, attriLevels,
                lockZero, lockOne, lockTwo, lockThree, lockFour, totalTimes, totalPieces
        };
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
        return new String[] {"user_id"};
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
        return new long[] {userId};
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
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long id) {
        userId = id;
    }
    
    public int getHeroGid() {
        return heroGid;
    }
    
    public void setHeroGid(int id) {
        heroGid = id;
    }
    
    public String getAttriIds() {
        return attriIds;
    }
    
    public void setAttriIds(String ids) {
        attriIds = ids;
    }
    
    public String getAttriLevels() {
        return attriLevels;
    }
    
    public void setAttriLevels(String levels) {
        attriLevels = levels;
    }
    
    public int getLockZero() {
        return lockZero;
    }  
    public void setLockZero(int n) {
        lockZero = n;
    }  
    public void lockZeroAddOne() {
        lockZero++;
    }
    
    public int getLockOne() {
        return lockOne;
    } 
    public void setLockOne(int n) {
        lockOne = n;
    }  
    public void lockOneAddOne() {
        lockOne++;
    }
    
    public int getLockTwo() {
        return lockTwo;
    }
    public void setLockTwo(int n) {
        lockTwo = n;
    }
    public void lockTwoAddOne() {
        lockTwo++;
    }
    
    public int getLockThree() {
        return lockThree;
    }
    public void setLockThree(int n) {
        lockThree = n;
    }
    public void lockThreeAddOne() {
        lockThree++;
    }
    
    public int getLockFour() {
        return lockFour;
    }
    public void setLockFour(int n) {
        lockFour = n;
    }
    public void lockFourAddOne() {
        lockFour++;
    }
    
    public int getTotalTimes() {
        return totalTimes;
    }
    public void setTotalTimes(int n) {
        totalTimes = n;
    }
    public void totalTimesAddOne() {
        totalTimes++;
    }
    
    public int getTotalPieces() {
        return totalPieces;
    }
    
    public void setTotalPieces(int n) {
        totalPieces = n;
    }
    
    private String listToString(List<Integer> list) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < list.size()-1; i++) {
            result.append(list.get(i));
            result.append(",");
        }
        result.append(list.get(list.size()-1));
        return result.toString();
    }
}
