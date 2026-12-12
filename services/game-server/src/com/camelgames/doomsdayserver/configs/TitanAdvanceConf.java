package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanAdvanceConf extends MessageBase {
    WarriorType wtype;
    int advanceLevel;
    int rankNum;
	List<Reward> cost;
    int model;
    List<Integer> activateSkill;
    List<Integer> passiveSkill;
    List<Integer> passiveUnlock;
    
    int effectId1;
    List<Integer> effectValue1;
	int effectId2;
    List<Integer> effectValue2;
    int effectId3;
    List<Integer> effectValue3;
    int ultimateSkill;
    List<Integer> fightPower;
    
    int equipGid;
	int equipUnlock;
    

    public void init(Row row) {
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
        advanceLevel = ConfUtil.getDataLevel(row.getCellByName("advanceLevel").getInt());
        rankNum = row.getCellByName("rankNum").getInt();
        String rewdStr = row.getCellByName("costItem").getString();

        List<Reward> rewards = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(rewdStr)) {
            rewards = RewardUtil.fromList(GameUtility.convertStringToList(rewdStr, Integer.class)); 
        }
        cost = rewards;

        
        model = row.getCellByName("model").getInt();
        
        String asStr = row.getCellByName("activateSkill").getString();
        activateSkill = new ArrayList<Integer>();
        String[] asArray = asStr.split(",");
        for (String str : asArray) {
            if (!StringUtil.isNullOrTrimEmpty(str)) {
                activateSkill.add(Integer.parseInt(str));
            }
        }
        
        String passUnlockStr = row.getCellByName("passiveUnlock").getString();
        passiveUnlock = GameUtility.convertStringToList(passUnlockStr, Integer.class);
        
        String psStr = row.getCellByName("passiveSkill").getString();
        passiveSkill = new ArrayList<Integer>();
        String[] psArray = psStr.split(",");
        for (String str : psArray) {
            if (!StringUtil.isNullOrTrimEmpty(str)) {
            	passiveSkill.add(Integer.parseInt(str));
            }
        }
        
        effectId1 = row.getCellByName("effectId1").getInt();
        effectValue1 = GameUtility.convertStringToList(row.getCellByName("effectValue1").getString(),Integer.class) ;
        
        effectId2 = row.getCellByName("effectId2").getInt();
        effectValue2 = GameUtility.convertStringToList(row.getCellByName("effectValue2").getString(),Integer.class) ;
        
        effectId3 = row.getCellByName("effectId3").getInt();
        effectValue3 = GameUtility.convertStringToList(row.getCellByName("effectValue3").getString(),Integer.class) ;
        
        fightPower = GameUtility.convertStringToList(row.getCellByName("fightPower").getString(),Integer.class) ;
        
        ultimateSkill = row.getCellByName("ultimateSkill").getInt();
        
        equipGid = row.getCellByName("equipmentGid").getInt();
        equipUnlock = row.getCellByName("equipmentUnlock").getInt();
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }

    @MessageField(name = "al")
    public int getAdvanceLevel() {
        return advanceLevel;
    }
    
    @MessageField(name = "ran_n")
    public int getRankNum() {
		return rankNum;
	}

    @MessageField(name = "cost")
    public List<Reward> getCost() {
        return cost;
    }


    @MessageField(name = "act_skill")
    public List<Integer> getActivateSkill() {
        return activateSkill;
    }

    @MessageField(name = "pas_skill")
    public List<Integer> getPassiveSkill() {
		return passiveSkill;
	}

    @MessageField(name = "power")
    public List<Integer> getFightPower() {
        return fightPower;
    }

    @MessageField(name = "mo")
    public int getModel() {
        return model;
    }
    
    @MessageField(name = "pass_unlo")
    public List<Integer> getPassiveUnlock() {
		return passiveUnlock;
	}
    
    @MessageField(name = "eff_id1")
    public int getEffectId1() {
		return effectId1;
	}

    @MessageField(name ="eff_va1")
	public List<Integer> getEffectValue1() {
		return effectValue1;
	}

	@MessageField(name = "eff_id2")
	public int getEffectId2() {
		return effectId2;
	}

	@MessageField(name ="eff_va2")
	public List<Integer> getEffectValue2() {
		return effectValue2;
	}

	@MessageField(name = "eff_id3")
	public int getEffectId3() {
		return effectId3;
	}

	@MessageField(name ="eff_va3")
	public List<Integer> getEffectValue3() {
		return effectValue3;
	}

	@MessageField(name = "ul_skill")
	public int getUltimateSkill() {
		return ultimateSkill;
	}
	
	@MessageField(name = "equip_gid")
	public int getEquipGid() {
		return equipGid;
	}
	
	@MessageField(name = "equip_ul")
	public int getEquipUnlock() {
		return equipUnlock;
	}


    public int getModelType() {
        return wtype.id() * 10 + model;
    }
}
