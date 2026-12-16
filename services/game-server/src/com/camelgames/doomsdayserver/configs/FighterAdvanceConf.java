package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class FighterAdvanceConf extends MessageBase {
    int advanceLevel;
    int rankNum;
    List<Reward> cost;
    int model;

    int effectId1;
    List<Integer> effectValue1;
    int effectId2;
    List<Integer> effectValue2;
    int effectId3;
    List<Integer> effectValue3;

    int activeSkill;
    List<Integer> passiveSkill;
    List<Integer> passiveUnlock;

    List<Integer> fightPower;

    public void init(Row row) {
        advanceLevel = ConfUtil.getDataLevel(row.getCellByName("advanceLevel").getInt());
        rankNum = row.getCellByName("rankNum").getInt();
        String rewdStr = row.getCellByName("costItem").getString();

        List<Reward> rewards = Lists.newArrayList();
        if (!StringUtil.isNullOrTrimEmpty(rewdStr)) {
            ConfUtil.parseReward(rewdStr.trim(), rewards);
        }
        cost = rewards;
        model = row.getCellByName("model").getInt();

        effectId1 = row.getCellByName("effectId1").getInt();
        effectValue1 = GameUtility.convertStringToList(row.getCellByName("effectValue1").getString(),Integer.class);
        effectId2 = row.getCellByName("effectId2").getInt();
        effectValue2 = GameUtility.convertStringToList(row.getCellByName("effectValue2").getString(),Integer.class);
        effectId3 = row.getCellByName("effectId3").getInt();
        effectValue3 = GameUtility.convertStringToList(row.getCellByName("effectValue3").getString(),Integer.class);

        activeSkill = row.getCellByName("activateSkill").getInt();
        passiveSkill = GameUtility.convertStringToList(row.getCellByName("passiveSkill").getString(),Integer.class);
        passiveUnlock = GameUtility.convertStringToList(row.getCellByName("passiveUnlock").getString(),Integer.class);
        fightPower = GameUtility.convertStringToList(row.getCellByName("fightPower").getString(),Integer.class);
    }

    @MessageField(name = "al")
    public int getAdvanceLevel() {
        return advanceLevel;
    }

    @MessageField(name = "ran_n")
    public int getRankNum() {
        return rankNum;
    }

    @MessageField(name = "co")
    public List<Reward> getCost() {
        return cost;
    }

    @MessageField(name = "mod")
    public int getModel() {
        return model;
    }

    @MessageField(name = "efId1")
    public int getEffectId1() {
        return effectId1;
    }

    @MessageField(name = "efv1")
    public List<Integer> getEffectValue1() {
        return effectValue1;
    }

    @MessageField(name = "efId2")
    public int getEffectId2() {
        return effectId2;
    }

    @MessageField(name = "efv2")
    public List<Integer> getEffectValue2() {
        return effectValue2;
    }

    @MessageField(name = "efId3")
    public int getEffectId3() {
        return effectId3;
    }

    @MessageField(name = "efv3")
    public List<Integer> getEffectValue3() {
        return effectValue3;
    }

    @MessageField(name = "ac_sk")
    public int getActiveSkill() {
        return activeSkill;
    }

    @MessageField(name = "pa_sk")
    public List<Integer> getPassiveSkill() {
        return passiveSkill;
    }

    @MessageField(name = "pa_un")
    public List<Integer> getPassiveUnlock() {
        return passiveUnlock;
    }

    @MessageField(name = "fp")
    public List<Integer> getFightPower() {
        return fightPower;
    }

    @MessageField(name = "eul")
    public java.util.Map<Integer, Integer> getEquipmentUnlock() {
        return com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getAdvanceEquipmentUnlock(advanceLevel);
    }
}
