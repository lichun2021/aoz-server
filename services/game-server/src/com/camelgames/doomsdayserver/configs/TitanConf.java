package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TitanConf extends MessageBase {
    int gid;
    WarriorType wtype;
    int level;
    int costExp;
    int skillMaxLevel;
    int activeCityLv;
    List<Reward> costItem = Lists.newArrayList();
    int activeTime;
    int payType;

	public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());

        costExp = row.getCellByName("costExp").getInt();
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
        skillMaxLevel = row.getCellByName("skillLevelMax").getInt();
        activeCityLv = ConfUtil.getDataLevel(row.getCellByName("activeCityLv").getInt());
        costItem = RewardUtil.from( row.getCellByName("costItem").getString());
        activeTime = row.getCellByName("activeTime").getInt(0);
        payType = row.getCellByName("payType").getInt(0);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "exp")
    public int getCostExp() {
        return costExp;
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }
    
    @MessageField(name = "s_max_lv")
    public int getSkillMaxLevel() {
		return skillMaxLevel;
	}
    
    @MessageField(name = "ac_ci_lv")
    public int getActiveCityLv() {
		return activeCityLv;
	}

    @MessageField(name = "c_i")
	public List<Reward> getCostItem() {
		return costItem;
	}
    
    public Integer getActiveTime() {
        if (activeTime > 0) {
            return activeTime;
        }
        return null;
    }
    
    public boolean isCostActiveType() {
        return costItem != null && costItem.size() > 0 && activeTime == 0;
    }
    
    @MessageField(name = "p_t")
    public int getPayType() {
        return payType;
    }

}
