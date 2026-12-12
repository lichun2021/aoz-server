package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class UserSkillConf extends MessageBase {

    private int gid;
    private String name;
    private String desc;
    private int duration;
    private int cd;
    private List<Integer> effect = Lists.newArrayList();

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.name = row.getCellByName("name").getString();
        this.desc = row.getCellByName("desc").getString();
        this.duration = row.getCellByName("duration").getInt();
        this.cd = row.getCellByName("cd").getInt();

        List<Integer> effList = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
        if (effList.size() > 0 && effList.get(0) != 0)
            this.effect.addAll(effList);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    @MessageField(name = "duration")
    public int getDuration() {
        return duration;
    }

    @MessageField(name = "cd")
    public int getCd() {
        return cd;
    }

    @MessageField(name = "eff")
    public List<Integer> getEffect() {
        return effect;
    }

    public int getEffect(int effectType) {
        int count = 0;
        for (int index = 0; index < this.effect.size(); index += 2) {
            if (this.effect.get(index) == effectType) {
                count += this.effect.get(index + 1);
            }
        }
        return count;
    }

}
