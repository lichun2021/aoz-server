package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class EnergyConf extends MessageBase {
    int id; // 矩阵插槽
    int unlockCityLevel; // 解锁城市等级
    List<Integer> unlockPeripheral;
    List<Integer> effect; // 激活属性
    List<Reward> unlockCost = new ArrayList<>(); // 激活消耗
    int fightPower; // 战力
    List<EnergyLevelConf> levelConf; // 强化等级配置
    
    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        unlockCityLevel = row.getCellByName("unlocke_cityLevel").getInt();
        String unlockPeripheralStr = row.getCellByName("unlock_peripheral").getString();
        if (!StringUtil.isNullOrTrimEmpty(unlockPeripheralStr)) {
            unlockPeripheral = GameUtility.convertStringToListByDelimiter(unlockPeripheralStr, ",", Integer.class);
        }
        String effectStr = row.getCellByName("effect").getString();
        if (!StringUtil.isNullOrTrimEmpty(effectStr)) {
            effect = GameUtility.convertStringToListByDelimiter(effectStr.replace(";", ","), ",", Integer.class);
        }
        String unlockCostStr = row.getCellByName("unlocke_cost").getString();
        if (!StringUtil.isNullOrTrimEmpty(unlockCostStr)) {
            ConfUtil.parseReward(unlockCostStr.trim(), unlockCost);
        }
        fightPower = row.getCellByName("fightPower").getInt();
    }
    
    @MessageField(name = "id")
    public int getId() {
        return id;
    }
    
    @MessageField(name = "ul_c_lv")
    public int getUnlockCityLevel() {
        return unlockCityLevel;
    }
    
    @MessageField(name = "ul_p")
    public List<Integer> getUnlockPeripheral() {
        return unlockPeripheral;
    }
    
    @MessageField(name = "ul_cst")
    public List<Reward> getUnlockCost() {
        return unlockCost;
    }
    
    @MessageField(name = "p")
    public int getFightPower() {
        return fightPower;
    }

    @MessageField(name = "lv_c")
    public List<EnergyLevelConf> getLevelConf() {
        return levelConf;
    }
    
    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }
    
    
    public void addLevelConf(EnergyLevelConf lvConf) {
        if (levelConf == null) {
            levelConf = new ArrayList<>();
        }
        levelConf.add(lvConf);
    }
    
    public static class EnergyLevelConf extends MessageBase {
        int id; // 插槽id
        int level; // 等级
        List<Integer> effect = new ArrayList<>(); // 强化属性
        List<Reward> cost = new ArrayList<>(); // 消耗
        int fightPower;
        int type;
        
        public int getId() {
            return id;
        }
        
        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }
        
        @MessageField(name = "e")
        public List<Integer> getEffect() {
            return effect;
        }
        
        @MessageField(name = "c")
        public List<Reward> getCost() {
            return cost;
        }
        
        @MessageField(name = "p")
        public int getFightPower() {
            return fightPower;
        }
        
        @MessageField(name = "t")
        public int getType() {
            return type;
        }
        
        public EnergyLevelConf() {
        }
        
        public EnergyLevelConf(Row row) {
            this.id = row.getCellByName("id").getInt() / 100 - 1;
            this.level = row.getCellByName("id").getInt() % 100;
            String effectStr = row.getCellByName("effect").getString();
            if (!StringUtil.isNullOrTrimEmpty(effectStr)) {
                this.effect = GameUtility.convertStringToListByDelimiter(effectStr.replace(";", ","), ",", Integer.class);
            }
            String costStr = row.getCellByName("cost").getString();
            if (!StringUtil.isNullOrTrimEmpty(costStr)) {
                ConfUtil.parseReward(costStr.trim(), cost);
            }
            this.type = row.getCellByName("type").getInt(0);
            this.fightPower = row.getCellByName("fightPower").getInt();
        }
    }
}
