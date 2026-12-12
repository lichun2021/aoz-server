package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "hero_super_attri_")
public class HeroSuperAttribute extends EntryObject implements SqlObject {
    
    private static final long serialVersionUID = -912694737505788311L;
    public static final String EntryTableName = "hero_super_attri";
    transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private int heroGid;
    private String attriIds;
    private String lastIds;
    private String attriLevels;
    private String attriExps;
    
    private List<Integer> ids = new ArrayList<Integer>();
    private List<Integer> lasts = new ArrayList<Integer>();
    private List<Integer> levels = new ArrayList<Integer>();
    private List<Integer> exps = new ArrayList<Integer>();
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroGid = rs.getInt("hero_gid");
        this.attriIds = rs.getString("attri_ids");
        this.lastIds = rs.getString("last_ids");
        this.attriLevels = rs.getString("attri_levels");
        this.attriExps = rs.getString("attri_exps");
        
        for (String i : attriIds.split(",")) if (i != null && !i.isEmpty()) ids.add(Integer.parseInt(i));
        for (String i : lastIds.split(",")) if (i != null && !i.isEmpty()) lasts.add(Integer.parseInt(i));
        for (String l : attriLevels.split(",")) if (l != null && !l.isEmpty()) levels.add(Integer.parseInt(l));
        for (String e : attriExps.split(",")) if (e != null && !e.isEmpty()) exps.add(Integer.parseInt(e));
    }
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "hero_gid", 
                "attri_ids", "last_ids", "attri_levels", "attri_exps"};
    }
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, heroGid,
                attriIds, lastIds, attriLevels, attriExps};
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
        this.userId = id;
    }
    public int getHeroGid() {
        return heroGid;
    }
    public void setHeroGid(int id) {
        this.heroGid = id;
    }
    //属性在xml配置中的id
    public List<Integer> getAttriIds() {
        return ids;
    }
    public void setAttriIds(String i) {
        attriIds = i;
    }
    public int getAttriId(int pos) {
        if (pos >= ids.size()) return 0;
        return ids.get(pos);
    }
    public void setAttriId(int pos, int value) {
        if (pos >= ids.size()) return;
        ids.set(pos, value);
        attriIds = listToString(ids);
    }
    public void appendAttriId(int value) {
        ids.add(value);
        attriIds = listToString(ids);
    }
    public int getAttriPos(int attriId) {
        return ids.indexOf(attriId);
    }

    public int getAttriIdSize() {
        return ids.size();
    }
    public String getAttriIdStr() {
        return attriIds;
    }
    //上一次随机到的属性，在xml配置中的id
    public List<Integer> getLastIds() {
        return lasts;
    }
    public void setLastIds(String i) {
        lastIds = i;
    }
    public int getLastId(int pos) {
        if (pos >= lasts.size()) return 0;
        return lasts.get(pos);
    }
    public void setLastId(int pos, int value) {
        if (pos >= lasts.size()) return;
        lasts.set(pos, value);
        lastIds = listToString(lasts);
    }
    public void appendLastId(int value) {
        lasts.add(value);
        lastIds = listToString(lasts);
    }
    public int getLastIdSize() {
        return lasts.size();
    }
    public String getLastIdStr() {
        return lastIds;
    }
    //属性的等级
    public void setAttriLevels(String l) {
        attriLevels = l;
    }
    public List<Integer> getAttriLevels() {
        return levels;
    }
    public int getAttriLevel(int pos) {
        if (pos >= levels.size()) return 0;
        return levels.get(pos);
    }
    public void setAttriLevel(int pos, int value) {
        if (pos >= levels.size()) return;
        levels.set(pos, value);
        attriLevels = listToString(levels);
    }
    public void appendAttriLevel(int value) {
        levels.add(value);
        attriLevels = listToString(levels);
    }
    public int getAttriLevelSize() {
        return levels.size();
    }
    public String getAttriLevelStr() {
        return attriLevels;
    }
    //属性的经验
    public void setAttriExps(String e) {
        attriExps = e;
    }
    public List<Integer> getAttriExps() {
        return exps;
    }
    public int getAttriExp(int pos) {
        if (pos >= exps.size()) return 0;
        return exps.get(pos);
    }
    public void setAttriExp(int pos, int value) {
        if (pos >= exps.size()) return;
        exps.set(pos, value);
        attriExps = listToString(exps);
    }
    public void appendAttriExp(int value) {
        exps.add(value);
        attriExps = listToString(exps);
    }
    public int getAttriExpSize() {
        return exps.size();
    }
    public String getAttriExpStr() {
        return attriExps;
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
