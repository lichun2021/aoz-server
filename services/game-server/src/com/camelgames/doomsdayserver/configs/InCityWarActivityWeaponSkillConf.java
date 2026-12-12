package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityWeaponSkillConf extends MessageBase {
    int gid;
    int needLevel;
    int sort;
    int type;
    List<Float> effectValues;

    public InCityWarActivityWeaponSkillConf() {

    }

    public InCityWarActivityWeaponSkillConf(Row row) {
        this.gid = row.getInt("gid");
        this.needLevel = ConfUtil.getDataLevel(row.getInt("needLevel"));
        this.type = row.getInt("type");
        this.effectValues = Collections.unmodifiableList(GameUtility.convertStringToList(row.getString("effectValue"), Float.class));
        this.sort = row.getInt("sort");
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "n_lv", comments = "需要巨塔的等级")
    public int getNeedLevel() {
        return needLevel;
    }

    @MessageField(name = "t", comments = "类型")
    public int getType() {
        return type;
    }

    @MessageField(name = "ev", comments = "效果数组")
    public List<Float> getEffectValues() {
        return effectValues;
    }

    @MessageField(name = "sort")
    public int getSort() {
        return sort;
    }
}
