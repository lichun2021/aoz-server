package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;

public class PetAdvanceConf extends MessageBase {
    WarriorType wtype;
    int advanceLevel;
    List<Reward> cost;
    int needLevel;
    int model;
    List<Integer> activateSkill;
    int passiveFieldsNum;
    int fightPower;

    public void init(Row row) {
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
        advanceLevel = ConfUtil.getDataLevel(row.getCellByName("advanceLevel").getInt());
        String rewdStr = row.getCellByName("costResource").getString();

        List<Reward> rewards = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(rewdStr)) {
            List<String> ints = Splitter.on(',').splitToList(rewdStr.replaceAll(";", ","));
            for (int i = 0; i < ints.size(); i = i + 3) {
                if (!StringUtil.isNullOrTrimEmpty(ints.get(i))) {
                    int id = Integer.parseInt(ints.get(i));
                    int level = Integer.parseInt(ints.get(i + 1));
                    int count = Integer.parseInt(ints.get(i + 2));
                    rewards.add(new Reward(id, level, count));
                }
            }
        }
        cost = rewards;

        needLevel = ConfUtil.getDataLevel(row.getCellByName("needLevel").getInt());
        
        model = row.getCellByName("model").getInt();
        String asStr = row.getCellByName("activateSkill").getString();
        activateSkill = new ArrayList<Integer>();
        String[] asArray = asStr.split(";");
        for (String str : asArray) {
            if (!StringUtil.isNullOrTrimEmpty(str)) {
                activateSkill.add(Integer.parseInt(str));
            }
        }
        passiveFieldsNum = row.getCellByName("passiveFieldsNum").getInt();
        fightPower = row.getCellByName("fightPower").getInt();
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }

    @MessageField(name = "al")
    public int getAdvanceLevel() {
        return advanceLevel;
    }

    @MessageField(name = "cost")
    public List<Reward> getCost() {
        return cost;
    }

    @MessageField(name = "nl")
    public int getNeedLevel() {
        return needLevel;
    }

    @MessageField(name = "act_skill")
    public List<Integer> getActivateSkill() {
        return activateSkill;
    }

    @MessageField(name = "f_n")
    public int getPassiveFieldsNum() {
        return passiveFieldsNum;
    }

    @MessageField(name = "power")
    public int getFightPower() {
        return fightPower;
    }

    @MessageField(name = "mo")
    public int getModel() {
        return model;
    }

    public int getModelType() {
        return wtype.id() * 10 + model;
    }
}
