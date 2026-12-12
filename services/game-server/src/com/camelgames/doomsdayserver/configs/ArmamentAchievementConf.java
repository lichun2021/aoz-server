package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ArmamentAchievementConf extends MessageBase {
	int gid;
    int groupId;
	int sort;//排序
	int conditionType;//1表示收集 2表示战力
	List<Integer> condition;//达成条件
    List<Integer> effect = Lists.newArrayList();//技能效果
    
    public void init(Row row) {
    	gid = row.getCellByName("id").getInt();
    	groupId = row.getCellByName("groupID").getInt();
    	sort = row.getCellByName("sort").getInt();
    	conditionType = row.getCellByName("conditionType").getInt();
        this.condition = GameUtility.convertStringToList(row.getCellByName("condition").getString(),Integer.class);
        this.effect = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
    }

    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "gr_id")
	public int getGroupId() {
		return groupId;
	}

    @MessageField(name = "sort")
	public int getSort() {
		return sort;
	}

    @MessageField(name = "c_t")
	public int getConditionType() {
		return conditionType;
	}

    @MessageField(name = "condi")
	public List<Integer> getCondition() {
		return condition;
	}

    @MessageField(name = "eff")
	public List<Integer> getEffect() {
		return effect;
	}
}
