package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "userpowerassess")
public class UserPowerAssess extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 6321705644673539773L;
    public static final String EntryTableName = "user_power_assess";
    private transient Object[] oldColumnValue;
    private long userId;
    private long assessPower;
    private long buildingPower;
    private long equipPower;
    private long titanPower;
    private long zombiePower;
    private long heroPower;
    
    private long buildingPower16842755;
    private long buildingPower16842780;
    private long buildingPower16842783;
    private long buildingPower16842761;
    private long buildingPower16842782;
    private long buildingPower16842757;
    private long buildingPower16842759;
    private long buildingPower16908299;
    private long buildingPower16908301;
    private long equipPowerType1;
    private long equipPowerType2;
    private long equipPowerType3;
    private long equipPowerType4;
    private long titanPowerType1;
    private long titanPowerType2;
    private long titanPowerType3;
    private long titanPowerType4;
    private long titanPowerType5;
    private long titanPowerType6;
    private long zombiePowerType1;
    private long zombiePowerType2;
    private long zombiePowerType3;
    private long heroPowerType1;
    private long heroPowerType2;
    private long heroPowerType3;
    private long heroPowerType4;
    private long heroPowerType5;
    private long heroPowerType6;
    private long fighterPowerType1;
    private long fighterPowerType2;
    private long fighterPowerType3;

    private long buildingLevel16842755;
    private long buildingLevel16842780;
    private long buildingLevel16842783;
    private long buildingLevel16842761;
    private long buildingLevel16842782;
    private long buildingLevel16842757;
    private long buildingLevel16842759;
    private long buildingLevel16908299;
    private long buildingLevel16908301;
    private long equipLevelType1;
    private long equipLevelType2;
    private long equipLevelType3;
    private long equipLevelType4;
    private long titanLevelType1;
    private long titanLevelType2;
    private long titanLevelType3;
    private long titanLevelType4;
    private long titanLevelType5;
    private long titanLevelType6;
    private long zombieLevelType1;
    private long zombieLevelType2;
    private long zombieLevelType3;
    private long heroLevelType1;
    private long heroLevelType2;
    private long heroLevelType3;
    private long heroLevelType4;
    private long heroLevelType5;
    private long heroLevelType6;
    private long fighterLevelType1;
    private long fighterLevelType2;
    private long fighterLevelType3;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        assessPower = rs.getLong("assess_power");
        buildingPower = rs.getLong("building_power");
        equipPower = rs.getLong("equip_power");
        titanPower = rs.getLong("titan_power");
        zombiePower = rs.getLong("zombie_power");
        heroPower = rs.getLong("hero_power");
        
        buildingPower16842755 = rs.getLong("building_power_16842755");
        buildingPower16842780 = rs.getLong("building_power_16842780");
        buildingPower16842783 = rs.getLong("building_power_16842783");
        buildingPower16842761 = rs.getLong("building_power_16842761");
        buildingPower16842782 = rs.getLong("building_power_16842782");
        buildingPower16842757 = rs.getLong("building_power_16842757");
        buildingPower16842759 = rs.getLong("building_power_16842759");
        buildingPower16908299 = rs.getLong("building_power_16908299");
        buildingPower16908301 = rs.getLong("building_power_16908301");
        equipPowerType1 = rs.getLong("equip_power_type_1");
        equipPowerType2 = rs.getLong("equip_power_type_2");
        equipPowerType3 = rs.getLong("equip_power_type_3");
        equipPowerType4 = rs.getLong("equip_power_type_4");
        titanPowerType1 = rs.getLong("titan_power_type_1");
        titanPowerType2 = rs.getLong("titan_power_type_2");
        titanPowerType3 = rs.getLong("titan_power_type_3");
        titanPowerType4 = rs.getLong("titan_power_type_4");
        titanPowerType5 = rs.getLong("titan_power_type_5");
        titanPowerType6 = rs.getLong("titan_power_type_6");
        zombiePowerType1 = rs.getLong("zombie_power_type_1");
        zombiePowerType2 = rs.getLong("zombie_power_type_2");
        zombiePowerType3 = rs.getLong("zombie_power_type_3");
        heroPowerType1 = rs.getLong("hero_power_type_1");
        heroPowerType2 = rs.getLong("hero_power_type_2");
        heroPowerType3 = rs.getLong("hero_power_type_3");
        heroPowerType4 = rs.getLong("hero_power_type_4");
        heroPowerType5 = rs.getLong("hero_power_type_5");
        heroPowerType6 = rs.getLong("hero_power_type_6");
        fighterPowerType1 = rs.getLong("fighter_power_type_1");
        fighterPowerType2 = rs.getLong("fighter_power_type_2");
        fighterPowerType3 = rs.getLong("fighter_power_type_3");
        
        buildingLevel16842755 = rs.getLong("building_level_16842755");
        buildingLevel16842780 = rs.getLong("building_level_16842780");
        buildingLevel16842783 = rs.getLong("building_level_16842783");
        buildingLevel16842761 = rs.getLong("building_level_16842761");
        buildingLevel16842782 = rs.getLong("building_level_16842782");
        buildingLevel16842757 = rs.getLong("building_level_16842757");
        buildingLevel16842759 = rs.getLong("building_level_16842759");
        buildingLevel16908299 = rs.getLong("building_level_16908299");
        buildingLevel16908301 = rs.getLong("building_level_16908301");
        equipLevelType1 = rs.getLong("equip_level_type_1");
        equipLevelType2 = rs.getLong("equip_level_type_2");
        equipLevelType3 = rs.getLong("equip_level_type_3");
        equipLevelType4 = rs.getLong("equip_level_type_4");
        titanLevelType1 = rs.getLong("titan_level_type_1");
        titanLevelType2 = rs.getLong("titan_level_type_2");
        titanLevelType3 = rs.getLong("titan_level_type_3");
        titanLevelType4 = rs.getLong("titan_level_type_4");
        titanLevelType5 = rs.getLong("titan_level_type_5");
        titanLevelType6 = rs.getLong("titan_level_type_6");
        zombieLevelType1 = rs.getLong("zombie_level_type_1");
        zombieLevelType2 = rs.getLong("zombie_level_type_2");
        zombieLevelType3 = rs.getLong("zombie_level_type_3");
        heroLevelType1 = rs.getLong("hero_level_type_1");
        heroLevelType2 = rs.getLong("hero_level_type_2");
        heroLevelType3 = rs.getLong("hero_level_type_3");
        heroLevelType4 = rs.getLong("hero_level_type_4");
        heroLevelType5 = rs.getLong("hero_level_type_5");
        heroLevelType6 = rs.getLong("hero_level_type_6");
        fighterLevelType1 = rs.getLong("fighter_level_type_1");
        fighterLevelType2 = rs.getLong("fighter_level_type_2");
        fighterLevelType3 = rs.getLong("fighter_level_type_3");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
            "user_id",
            "assess_power", "building_power", "equip_power", "titan_power",  "zombie_power", "hero_power",
            "building_power_16842755", "building_power_16842780", "building_power_16842783", "building_power_16842761", "building_power_16842782", "building_power_16842757", "building_power_16842759", "building_power_16908299", "building_power_16908301",   
            "building_level_16842755", "building_level_16842780", "building_level_16842783", "building_level_16842761", "building_level_16842782", "building_level_16842757", "building_level_16842759", "building_level_16908299", "building_level_16908301",   
            "equip_power_type_1", "equip_power_type_2", "equip_power_type_3", "equip_power_type_4",
            "equip_level_type_1", "equip_level_type_2", "equip_level_type_3", "equip_level_type_4",
            "titan_power_type_1", "titan_power_type_2", "titan_power_type_3", "titan_power_type_4", "titan_power_type_5", "titan_power_type_6",
            "titan_level_type_1", "titan_level_type_2", "titan_level_type_3", "titan_level_type_4", "titan_level_type_5", "titan_level_type_6",
            "zombie_power_type_1", "zombie_power_type_2", "zombie_power_type_3",
            "zombie_level_type_1", "zombie_level_type_2", "zombie_level_type_3",
            "hero_power_type_1", "hero_power_type_2", "hero_power_type_3", "hero_power_type_4", "hero_power_type_5", "hero_power_type_6",
            "hero_level_type_1", "hero_level_type_2", "hero_level_type_3", "hero_level_type_4", "hero_level_type_5", "hero_level_type_6",
            "fighter_power_type_1", "fighter_power_type_2", "fighter_power_type_3",
            "fighter_level_type_1", "fighter_level_type_2", "fighter_level_type_3"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
            userId,
            assessPower, buildingPower, equipPower, titanPower, zombiePower, heroPower,
            buildingPower16842755, buildingPower16842780, buildingPower16842783, buildingPower16842761, buildingPower16842782, buildingPower16842757, buildingPower16842759, buildingPower16908299, buildingPower16908301,
            buildingLevel16842755, buildingLevel16842780, buildingLevel16842783, buildingLevel16842761, buildingLevel16842782, buildingLevel16842757, buildingLevel16842759, buildingLevel16908299, buildingLevel16908301,
            equipPowerType1, equipPowerType2, equipPowerType3, equipPowerType4,
            equipLevelType1, equipLevelType2, equipLevelType3, equipLevelType4,
            titanPowerType1, titanPowerType2, titanPowerType3, titanPowerType4, titanPowerType5, titanPowerType6,
            titanLevelType1, titanLevelType2, titanLevelType3, titanLevelType4, titanLevelType5, titanLevelType6,
            zombiePowerType1, zombiePowerType2, zombiePowerType3,
            zombieLevelType1, zombieLevelType2, zombieLevelType3,
            heroPowerType1, heroPowerType2, heroPowerType3, heroPowerType4, heroPowerType5, heroPowerType6,
            heroLevelType1, heroLevelType2, heroLevelType3, heroLevelType4, heroLevelType5, heroLevelType6,
            fighterPowerType1, fighterPowerType2, fighterPowerType3,
            fighterLevelType1, fighterLevelType2, fighterLevelType3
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] {userId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setUserId(long id) {
        userId = id;
    }
    
    public void setAssessPower(long power) {
        assessPower = power;
    }
    
    public void setPartPower(String key, int power) {
        if (key.equals("b")) buildingPower = power;
        else if (key.equals("e")) equipPower = power;
        else if (key.equals("t")) titanPower = power;
        else if (key.equals("z")) zombiePower = power;
        else if (key.equals("h")) heroPower = power;
    }
    
    public void setBuildingPowers(int gid, int val) {
        if (gid == 16842755) buildingPower16842755 = val;
        else if (gid == 16842780) buildingPower16842780 = val;
        else if (gid == 16842783) buildingPower16842783 = val;
        else if (gid == 16842761) buildingPower16842761 = val;
        else if (gid == 16842782) buildingPower16842782 = val;
        else if (gid == 16842757) buildingPower16842757 = val;
        else if (gid == 16842759) buildingPower16842759 = val;
        else if (gid == 16908299) buildingPower16908299 = val;
        else if (gid == 16908301) buildingPower16908301 = val;
    }
    
    public void setBuildingLevels(int gid, int val) {
        if (gid == 16842755) buildingLevel16842755 = val;
        else if (gid == 16842780) buildingLevel16842780 = val;
        else if (gid == 16842783) buildingLevel16842783 = val;
        else if (gid == 16842761) buildingLevel16842761 = val;
        else if (gid == 16842782) buildingLevel16842782 = val;
        else if (gid == 16842757) buildingLevel16842757 = val;
        else if (gid == 16842759) buildingLevel16842759 = val;
        else if (gid == 16908299) buildingLevel16908299 = val;
        else if (gid == 16908301) buildingLevel16908301 = val;
    }
    
    public void setEquipPowers(int type, int val) {
        if (type == 1) equipPowerType1 = val;
        else if (type == 2) equipPowerType2 = val;
        else if (type == 3) equipPowerType3 = val;
        else if (type == 4) equipPowerType4 = val;
    }
    
    public void setEquipLevels(int type, int val) {
        if (type == 1) equipLevelType1 = val;
        else if (type == 2) equipLevelType2 = val;
        else if (type == 3) equipLevelType3 = val;
        else if (type == 4) equipLevelType4 = val;
    }
    
    public void setTitanPowers(int type, int val) {
        if (type == 1) titanPowerType1 = val;
        else if (type == 2) titanPowerType2 = val;
        else if (type == 3) titanPowerType3 = val;
        else if (type == 4) titanPowerType4 = val;
        else if (type == 5) titanPowerType5 = val;
        else if (type == 6) titanPowerType6 = val;
    }
    
    public void setTitanLevels(int type, int val) {
        if (type == 1) titanLevelType1 = val;
        else if (type == 2) titanLevelType2 = val;
        else if (type == 3) titanLevelType3 = val;
        else if (type == 4) titanLevelType4 = val;
        else if (type == 5) titanLevelType5 = val;
        else if (type == 6) titanLevelType6 = val;
    }
    
    public void setZombiePowers(int type, int val) {
        if (type == 1) zombiePowerType1 = val;
        else if (type == 2) zombiePowerType2 = val;
        else if (type == 3) zombiePowerType3 = val;
    }
    
    public void setZombieLevels(int type, int val) {
        if (type == 1) zombieLevelType1 = val;
        else if (type == 2) zombieLevelType2 = val;
        else if (type == 3) zombieLevelType3 = val;
    }
    
    public void setHeroPowers(int type, int val) {
        if (type == 1) heroPowerType1 = val;
        else if (type == 2) heroPowerType2 = val;
        else if (type == 3) heroPowerType3 = val;
        else if (type == 4) heroPowerType4 = val;
        else if (type == 5) heroPowerType5 = val;
        else if (type == 6) heroPowerType6 = val;
    }
    
    public void setHeroLevels(int type, int val) {
        if (type == 1) heroLevelType1 = val;
        else if (type == 2) heroLevelType2 = val;
        else if (type == 3) heroLevelType3 = val;
        else if (type == 4) heroLevelType4 = val;
        else if (type == 5) heroLevelType5 = val;
        else if (type == 6) heroLevelType6 = val;
    }

    public void setFighterLevels(int type, int val) {
        if (type == 1) fighterLevelType1 = val;
        else if (type == 2) fighterLevelType2 = val;
        else if (type == 3) fighterLevelType3 = val;
    }

    public void setFighterPowers(int type, int val) {
        if (type == 1) fighterPowerType1 = val;
        else if (type == 2) fighterPowerType2 = val;
        else if (type == 3) fighterPowerType3 = val;
    }
}
