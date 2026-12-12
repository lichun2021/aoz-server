package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ArmamentDetailsConf extends MessageBase {
    int gid;
    String res;
	int type;
	int rank;//品质
    List<Integer> skills;//技能gid
	List<Reward> components;//拆解产出材料
	int groupId;
    
	public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        res = row.getCellByName("res").getString();
        this.type = row.getCellByName("type").getInt();
        this.rank = row.getCellByName("rank").getInt();
        this.skills = GameUtility.convertStringToList(row.getCellByName("skills").getString(), Integer.class);
        this.components = RewardUtil.from(row.getCellByName("components").getString());
        this.groupId = row.getCellByName("groupID").getInt();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    @MessageField(name = "res")
    public String getRes() {
		return res;
	}

    @MessageField(name = "type")
	public int getType() {
		return type;
	}

    @MessageField(name = "r")
	public int getRank() {
		return rank;
	}

    @MessageField(name = "s")
	public List<Integer> getSkills() {
		return skills;
	}

    @MessageField(name = "c")
	public List<Reward> getComponents() {
		return components;
	}

    @MessageField(name = "g_id")
    public int getGroupId() {
		return groupId;
	}
    
}
