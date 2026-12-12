package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class VipConf extends MessageBase {

    private int level;
    private int xp;
    private List<Integer> effect = Lists.newArrayList();

    public VipConf() {

    }

    public void init(Row row) {
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.xp = row.getCellByName("xp").getInt();
    }

    @MessageField(name = "lvl")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "xp")
    public int getXp() {
        return xp;
    }

    @MessageField(name = "effs")
    public List<Integer> getEffect() {
        return effect;
    }

    public void addEffect(int eff, int value) {
        this.effect.add(eff);
        this.effect.add(value);
    }

}
