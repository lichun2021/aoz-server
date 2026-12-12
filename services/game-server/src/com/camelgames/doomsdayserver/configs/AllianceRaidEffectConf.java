package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;

public class AllianceRaidEffectConf extends MessageBase {

    @MessageField(name = "eid")
    public int effectId;

    @MessageField(name = "pool")
    public List<Float> effectPool = Lists.newArrayList();

    private double[] prob;

    public AllianceRaidEffectConf() {

    }

    public void init(Row row) {
        this.effectId = row.getCellByName("effectId").getInt();
        List<Double> list = GameUtility.convertStringToList(row.getCellByName("effectPool").getString().replace(";", ","), Double.class);
        List<Double> proOrg = new ArrayList<Double>();
        for (int i = 0; i < list.size(); i += 3) {
            float type = list.get(i).intValue();
            float eff = list.get(i + 1).floatValue();
            effectPool.add(type);
            effectPool.add(eff);
            proOrg.add(list.get(i + 2));
        }
        prob = ConfUtil.getNormalProbArr(proOrg);

    }

    public int getEffectId() {
        return effectId;
    }

    public List<Float> getEffectPool() {
        return effectPool;
    }

    public Float[] getRandomBuff() {
        int index = MathUtils.getRandomIndexByRange(prob);
        Float[] ret = new Float[2];
        ret[0] = effectPool.get(2*index);
        ret[1] = effectPool.get(2*index + 1);
        return ret;
    }

}
