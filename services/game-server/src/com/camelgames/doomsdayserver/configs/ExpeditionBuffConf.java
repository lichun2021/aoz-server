package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;
import com.camelgames.messages.MessageBase;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class ExpeditionBuffConf extends MessageBase {

    int gid;
    List<Integer> effects = Lists.newArrayList();

    public ExpeditionBuffConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        for (int i = 1; i <= 10; i++) {
            String str = row.getCellByName("effectValue" + i).getString();
            if (Strings.isNullOrEmpty(str))
                continue;
            List<Integer> effList = GameUtility.convertStringToList(str.replace(";", ""), Integer.class);
            if (effList.size() > 0 && effList.get(0) != 0)
                this.effects.addAll(effList);
        }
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

    public int getGid() {
        return gid;
    }

    public List<Integer> getEffects() {
        return effects;
    }

    public ViewEWBuff toView() {
        ViewEWBuff view = new ViewEWBuff();
        view.gid = gid;
        view.buffs = this.effects;
        return view;
    }

}
