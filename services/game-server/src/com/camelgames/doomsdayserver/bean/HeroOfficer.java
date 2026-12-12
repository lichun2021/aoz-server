package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "user_officer")
public class HeroOfficer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    private static final String EntryTableName = "hero_officer";

    private long userId;

    private int[][] officer = new int[4][6];
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        officer[0][0] = rs.getInt("hero_governor0");
        officer[0][1] = rs.getInt("hero_governor1");

        officer[1][0] = rs.getInt("hero_strategy0");
        officer[1][1] = rs.getInt("hero_strategy1");

        officer[2][0] = rs.getInt("hero_fight0");
        officer[2][1] = rs.getInt("hero_fight1");
        officer[2][2] = rs.getInt("hero_fight2");
        officer[2][3] = rs.getInt("hero_fight3");
        officer[2][4] = rs.getInt("hero_fight4");
        officer[2][5] = rs.getInt("hero_fight5");
        
        officer[3][0] = rs.getInt("hero_training0");
        officer[3][1] = rs.getInt("hero_training1");
        officer[3][2] = rs.getInt("hero_training2");
        officer[3][3] = rs.getInt("hero_training3");
        officer[3][4] = rs.getInt("hero_training4");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "hero_governor0", "hero_governor1", "hero_strategy0", "hero_strategy1",
                "hero_fight0", "hero_fight1","hero_fight2","hero_fight3","hero_fight4", "hero_fight5",
                "hero_training0", "hero_training1", "hero_training2", "hero_training3", "hero_training4" };
    }

    @Override
    public String toString() {
        return String.format("%d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d, %d",
                this.userId, officer[0][0], officer[0][1], officer[1][0], officer[1][1],
                officer[2][0], officer[2][1], officer[2][2], officer[2][3], officer[2][4], officer[2][5],
                officer[3][0], officer[3][1], officer[3][2], officer[3][3], officer[3][4]);
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, officer[0][0], officer[0][1], officer[1][0], officer[1][1],
                officer[2][0], officer[2][1], officer[2][2], officer[2][3], officer[2][4], officer[2][5],
                officer[3][0], officer[3][1], officer[3][2], officer[3][3], officer[3][4] };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int[] getOfficer(HeroType type) {
        return this.officer[type.id() - 1];
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public boolean setOfficer(HeroType heroType, int pos1Hero, int pos2Hero, int pos3Hero, int pos4Hero, int pos5Hero, int pos6Hero) {
        int[] heros = this.officer[heroType.id() - 1];
        boolean notChange = true;
        
        if(heroType != HeroType.fight && heroType != HeroType.training) {
            notChange =  (heros[0] == pos1Hero && heros[1] == pos2Hero) || (heros[1] == pos1Hero && heros[0] == pos2Hero);
            heros[0] = pos1Hero;
            heros[1] = pos2Hero;
        } else {
            Set<Integer> oldSet = Sets.newHashSet();
            Set<Integer> newSet = Sets.newHashSet(pos1Hero, pos2Hero, pos3Hero, pos4Hero, pos5Hero, pos6Hero);
            for(int hero : heros){
                oldSet.add(hero);
            }
            notChange = oldSet.size() == newSet.size() &&  oldSet.containsAll(newSet) && newSet.containsAll(oldSet);
            heros[0] = pos1Hero;
            heros[1] = pos2Hero;
            heros[2] = pos3Hero;
            heros[3] = pos4Hero;
            heros[4] = pos5Hero;
            heros[5] = pos6Hero;
        }
       
        return !notChange;
    }

    public List<Integer> getValidHeros() {
        List<Integer> r = new ArrayList<Integer>();
        for (int i = 0; i < this.officer.length; ++i) {
            for (int gid : officer[i]) {
                if (gid > 0) {
                    r.add(gid);
                }
            }
        }
        return r;
    }
}
