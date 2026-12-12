package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class BadgeConf extends MessageBase {

    int gid;
    int pos;
    int level;
    int rank;
    List<Reward> levelUpStuff = Lists.newArrayList();
    List<Integer> effects = Lists.newArrayList();
    int fightPower;

    public BadgeConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.pos = row.getCellByName("pos").getInt();

        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.rank = row.getCellByName("rank").getInt();
        this.fightPower = row.getCellByName("fightPower").getInt(0);
        String str = row.getCellByName("levelUpStuff").getString();
        List<Integer> list = GameUtility.convertStringToList(str.replaceAll(";", ","), Integer.class);
        for (int j = 0; j < list.size(); j += 3) {
            int gid = list.get(j);
            int level = ConfUtil.getDataLevel(list.get(j + 1));
            int count = list.get(j + 2);
            levelUpStuff.add(new Reward(gid, level, count));
        }

        for (int i = 1; i <= 10; i++) {
            List<Integer> effList = GameUtility.convertStringToList(row.getCellByName("eff" + i).getString(), Integer.class);
            if (effList.size() > 0 && effList.get(0) != 0)
                this.effects.addAll(effList);
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "pos")
    public int getPos() {
        return pos;
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

    @MessageField(name = "p")
    public int getFightPower() {
        return fightPower;
    }

    @MessageField(name = "r")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "lus")
    public List<Reward> getLevelUpStuff() {
        return levelUpStuff;
    }

    public int getEffect(int effectType) {
        int count = 0;
        for (int index = 0; index < this.effects.size(); index += 2) {
            if (this.effects.get(index) == effectType) {
                count += this.effects.get(index + 1);
            }
        }
        return count;
    }

}
