package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ExpeditionWarItemConf extends MessageBase {

    private int gid;
    private int sort;
    private int type;
    private List<Integer> effect;
    private List<Integer> effect1;
    private int minutes; // 持续时间
    private int quality;
    private int useLimit;

    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.sort = row.getInt("sort",0);
        this.type = row.getInt("type");
        String effStr = row.getString("effect");
        if (StringUtils.isNotBlank(effStr) && !effStr.equals("0")) {
            this.effect = GameUtility.convertStringToList(effStr.replaceAll(";", ","), Integer.class);
        }
        String effStr1 = row.getString("effect1");
        if (StringUtils.isNotBlank(effStr1) && !effStr1.equals("0")) {
            effect1 = GameUtility.convertStringToList(effStr1.replaceAll(";", ","), Integer.class);
        }
        this.minutes = row.getInt("minutes", 0);
        this.quality = ConfUtil.getDataLevel(row.getInt("quality", 3));
        this.useLimit = row.getInt("useLimit", 1);
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getSort() {
        return sort;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "e1")
    public List<Integer> getEffect1() {
        return effect1;
    }

    @MessageField(name = "m")
    public int getMinutes() {
        return minutes;
    }

    @MessageField(name = "q")
    public int getQuality() {
        return quality;
    }

    @MessageField(name = "ul")
    public int getUseLimit() {
        return useLimit;
    }
}
