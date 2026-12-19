package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class SpellBuffConf extends MessageBase {
    int gid;

    @Deprecated
    int effectId; //在泰坦上线以后可以取消
    @Deprecated
    int effectValue;
    @Deprecated
    int effectValuePve;
    int multiCount;
    float time;

    List<Integer> effectIdList;
    List<Integer> effectValueList;
    List<Integer> effectValuePveList;
    List<Integer> effectValuePvpList;
    float timePve;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        multiCount = row.getCellByName("multicount").getInt();
        time = row.getCellByName("time").getFloat();

        effectIdList = GameUtility.splitAsIntegerList(row.getCellByName("effectid").getString(), ",");
        effectValueList = GameUtility.splitAsIntegerList(row.getCellByName("effectvalue").getString(), ",");
        effectValuePveList = GameUtility.splitAsIntegerList(row.getCellByName("effectvaluePve").getString(), ",");
        effectValuePvpList = GameUtility.splitAsIntegerList(row.getCellByName("effectvaluePvP").getString(), ",");
        effectId = effectIdList.get(0);
        effectValue = effectValueList.get(0);
        effectValuePve = effectValuePveList.get(0);

        timePve = row.getCellByName("timePve").getFloat(0f);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "eg")
    public int getEffectId() {
        return effectId;
    }

    @MessageField(name = "ev")
    public int getEffectValue() {
        return effectValue;
    }

    @MessageField(name = "c")
    public int getMultiCount() {
        return multiCount;
    }

    @MessageField(name = "t")
    public float getTime() {
        return time;
    }

    @MessageField(name = "ev_pe")
    public int getEffectValuePve() {
        return effectValuePve;
    }

    @MessageField(name = "e_l", comments = "效果id列表")
    public List<Integer> getEffectIdList() {
        return effectIdList;
    }

    @MessageField(name = "ev_l", comments = "效果值列表")
    public List<Integer> getEffectValueList() {
        return effectValueList;
    }

    @MessageField(name = "ev_pe_l", comments = "pve效果值列表")
    public List<Integer> getEffectValuePveList() {
        return effectValuePveList;
    }

    @MessageField(name = "ev_pe_p", comments = "pvp效果值列表")
    public List<Integer> getEffectValuePvPList() {
        return effectValuePvpList;
    }

    @MessageField(name = "t_pe")
    public float getTimePve() {
        return timePve;
    }

    public static SpellBuffConf createDefault(
            int gid, int effectId, List<Integer> values, int multiCount, float time, float timePve) {
        SpellBuffConf conf = new SpellBuffConf();
        conf.gid = gid;
        conf.multiCount = multiCount;
        conf.time = time;
        conf.timePve = timePve;
        conf.effectIdList = java.util.Collections.singletonList(effectId);
        conf.effectValueList = values;
        conf.effectValuePveList = values;
        conf.effectValuePvpList = values;
        conf.effectId = effectId;
        conf.effectValue = values.isEmpty() ? 0 : values.get(0);
        conf.effectValuePve = conf.effectValue;
        return conf;
    }

}
