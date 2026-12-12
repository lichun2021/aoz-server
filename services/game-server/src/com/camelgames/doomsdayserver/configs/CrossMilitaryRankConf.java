package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class CrossMilitaryRankConf extends MessageBase {

    private int id;
    private int exp;
    private List<Integer> effects = Lists.newArrayList();

    public CrossMilitaryRankConf() {

    }

    public void init(Row row) {
        this.id = ConfUtil.getDataLevel(row.getCellByName("id").getInt());
        this.exp = row.getCellByName("exp").getInt();
        for (int index = 1; index <= 10; index++) {
            int t = row.getCellByName("effect" + index + "ID").getInt(0);
            int c = row.getCellByName("effect" + index + "Rate").getInt(0);
            if (t > 0 && c > 0) {
                effects.add(t);
                effects.add(c);
            }
        }
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "exp")
    public int getExp() {
        return exp;
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

    public int getTechEffectValue(int techType) {
        int ret = 0;
        for (int index = 0; index < this.effects.size(); index += 2) {
            if (this.effects.get(index) == techType) {
                ret += this.effects.get(index + 1);
            }
        }
        return ret;
    }

}
