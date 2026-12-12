package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanPassiveSpellConf extends PassiveSpellConf {

	public int type;
	public int level;
	public List<Integer> attributeEffect = Lists.newArrayList();
	public List<Float> castData = Lists.newArrayList();
	public List<Reward> costItem = Lists.newArrayList();
    public String preview;

	public float getPetEffectValue() {
        return effectValue * ConstantConfig.base_percent_value;
    }
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("attributeEffect").getString())) {
        	attributeEffect = GameUtility.convertStringToList(row.getCellByName("attributeEffect").getString(), Integer.class);
        }
        
        if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("castData").getString())) {
        	castData = GameUtility.convertStringToList(row.getCellByName("castData").getString(), Float.class);
        }
        type = row.getCellByName("type").getInt();
        if(!StringUtil.isNullOrTrimEmpty(row.getCellByName("costItem").getString())) {
        	costItem = RewardUtil.from(row.getCellByName("costItem").getString());
        }
        
        Cell c5 = row.getCellByName("costExp");
        if (c5 != Cell.Null) {
            int temp = c5.getInt(0);
            if (temp > 0)
                costExp = temp;
        }

        Cell c6 = row.getCellByName("exp");
        if (c6 != Cell.Null) {
            int temp = c6.getInt(0);
            if (temp > 0)
                exp = temp;
        }
        Cell c7 = row.getCellByName("type");
        if (c7 != Cell.Null) {
            int temp = c7.getInt(0);
            if (temp > 0)
                type = temp;
        }

        Cell c8 = row.getCellByName("coolDown");
        if (c8 != Cell.Null) {
            int temp = c8.getInt(0);
            if (temp > 0)
                coolDown = temp;
        }


        Cell c11 = row.getCellByName("fightPower");
        if (c11 != Cell.Null) {
            fightPower = c11.getInt();
        }

        Cell c12 = row.getCellByName("battleSpellPreview");
        if (c12 != Cell.Null) {
            preview = c12.getString();
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "ce")
    public Integer getCostExp() {
        return costExp;
    }

    @MessageField(name = "e")
    public Integer getExp() {
        return exp;
    }

    @MessageField(name = "t")
    public Integer getType() {
        return type;
    }

    @MessageField(name = "cd")
    public Integer getCoolDown() {
        return coolDown;
    }

    @MessageField(name = "fp")
    public Integer getFightPowerInt() {
        return fightPower == 0 ? null : fightPower;
    }

    public int getFightPower() {
        return fightPower;
    }
    
    @MessageField(name = "lv")
    public int getLevel() {
		return level;
	}
    
    @MessageField(name = "att_eff")
    public List<Integer> getAttributeEffect() {
    	return attributeEffect;
    }

    @MessageField(name = "cast_data")
    public List<Float> getCastData() {
		return castData;
	}
    
    @MessageField(name = "cost_i")
    public List<Reward> getCostItem() {
		return costItem;
	}

    @MessageField(name = "pr")
    public String getPreview() {
        return preview;
    }
}
