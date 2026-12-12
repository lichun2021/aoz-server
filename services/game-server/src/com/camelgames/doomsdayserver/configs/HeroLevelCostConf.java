package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroLevelCostConf extends MessageBase {
    int level;
    int greenExp;
    int greenAbility;
    int blueExp;
    int blueAbility;
    int purpleExp;
    int purpleAbility;
    int blueTrainingExp;
    int blueTrainingAbility;
    int purpleTrainingExp;
    int purpleTrainingAbility;

    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getInt("level"));
        greenExp = row.getInt("exp1");
        greenAbility = row.getInt("capacity1");
        blueExp = row.getInt("exp2");
        blueAbility = row.getInt("capacity2");
        purpleExp = row.getInt("exp3");
        purpleAbility = row.getInt("capacity3");
        blueTrainingExp = row.getInt("exp4");
        blueTrainingAbility = row.getInt("capacity4");
        purpleTrainingExp = row.getInt("exp5");
        purpleTrainingAbility = row.getInt("capacity5");
    }
    
    /**
     * 根据品质获取经验
     * @return
     */
    public int getExpByRank(int rank, int heroType){
        if (heroType == HeroType.training.id()) {
            if (rank == 2) {
                return blueTrainingExp;
            } else if (rank == 3) {
                return purpleTrainingExp;
            }
        } else {
            if (rank == 1){
                return greenExp;
            } else if (rank == 2) {
                return blueExp;
            } else if (rank == 3) {
                return purpleExp;
            }
        }
        
        return 0;
    }
    
    /**
     * 根据品质获得能力值
     * @return
     */
    public int getAbilityByRank(int rank, int heroType) {
        if (heroType == HeroType.training.id()) {
            if (rank == 2) {
                return blueTrainingAbility;
            } else if (rank == 3) {
                return purpleTrainingAbility;
            }
        } else {
            if (rank == 1) {
                return greenAbility;
            } else if (rank == 2) {
                return blueAbility;
            } else if (rank == 3) {
                return purpleAbility;
            } 
        }
        return 0;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }
    
    @MessageField(name = "g_e")
    public int getGreenExp() {
        return greenExp;
    }

    @MessageField(name = "g_a")
    public int getGreenAbility() {
        return greenAbility;
    }

    @MessageField(name = "b_e")
    public int getBlueExp() {
        return blueExp;
    }

    @MessageField(name = "b_a")
    public int getBlueAbility() {
        return blueAbility;
    }

    @MessageField(name = "p_e")
    public int getPurpleExp() {
        return purpleExp;
    }

    @MessageField(name = "p_a")
    public int getPurpleAbility() {
        return purpleAbility;
    }

    @MessageField(name = "t_b_e")
    public int getBlueTrainingExp() {
        return blueTrainingExp;
    }

    @MessageField(name = "t_b_a")
    public int getBlueTrainingAbility() {
        return blueTrainingAbility;
    }

    @MessageField(name = "t_p_e")
    public int getPurpleTrainingExp() {
        return purpleTrainingExp;
    }

    @MessageField(name = "t_p_a")
    public int getPurpleTrainingAbility() {
        return purpleTrainingAbility;
    }

    
}
