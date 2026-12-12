package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class DecorateDockConf extends MessageBase {
    public static final int NONE_UNLOCK = 0;
    public static final int NO_NEED_ANNEX_LV = -1;
    int gid;
    int level;
    int resLevel;
    List<Reward> cost;
    List<Integer> effect;
    List<Integer> effect1;
    int power;
    int luxury;
    int unlockDecorate = NONE_UNLOCK;
    int needLv = NO_NEED_ANNEX_LV;
    
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        resLevel = row.getCellByName("resLevel").getInt();
        String levelUp = row.getCellByName("levelUp").getString(null);
        if (!StringUtils.isEmpty(levelUp)) {
            cost = Lists.newArrayList();
            String[] arr = levelUp.split(",");
            for (int i = 0; i < arr.length; i += 2) {
                cost.add(new Reward(Integer.valueOf(arr[i]), 0, Integer.valueOf(arr[1])));
            }
        }
        effect = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
        String effStr = row.getCellByName("effect1").getString(null);
        if (!StringUtils.isEmpty(effStr)) {
            effect1 = GameUtility.convertStringToList(effStr, Integer.class);
        }
        power = row.getCellByName("fightPower").getInt();
        luxury = row.getCellByName("luxury").getInt();
        unlockDecorate = row.getCellByName("unlockDecorate").getInt(NONE_UNLOCK);
        needLv = row.getCellByName("needLv").getInt(NO_NEED_ANNEX_LV);
        if (needLv > NO_NEED_ANNEX_LV) {
            needLv = ConfUtil.getDataLevel(needLv);
        }
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "r_l")
    public int getResLevel() {
        return resLevel;
    }

    @MessageField(name = "c")
    public List<Reward> getCost() {
        return cost;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }

    @MessageField(name = "l")
    public int getLuxury() {
        return luxury;
    }

    @MessageField(name = "ul")
    public int getUnlockDecorate() {
        return unlockDecorate;
    }
    
    public boolean unlock() {
        return unlockDecorate != NONE_UNLOCK;
    }

    @MessageField(name = "e1")
    public List<Integer> getEffect1() {
        return effect1;
    }

    @MessageField(name = "nl")
    public int getNeedLv() {
        return needLv;
    }
}
