package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class CityMemberConf extends MessageBase {
    int gid;
    int cityGid;

    List<Integer> effectList;
    
    
    public void init(Row row) {
        gid = row.getCellByName("id").getInt();
        cityGid = row.getCellByName("city").getInt();
        
        String effectString = row.getCellByName("effect").getString();
        effectList = Lists.newArrayList();
        if(!StringUtil.isNullOrTrimEmpty(effectString)){
            String[] effectArray = effectString.split(";");
            for(String s : effectArray){
                String[] eff = s.split(",");
                effectList.add(Integer.valueOf(eff[0]));
                effectList.add(Integer.valueOf(eff[1]));
            }
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "c_gid")
    public int getCityGid() {
        return cityGid;
    }
    
    @MessageField(name = "e_l")
    public List<Integer> getEffectList() {
        return effectList;
    }
    
    public int getEffect(int gid) {
        int value = 0;
        for (int i = 0; i < this.effectList.size(); i += 2) {
            if (gid == this.effectList.get(i)) {
                value += this.effectList.get(i + 1);
            }
        }
        return value;
    }

    public Map<Integer, Integer> getEffectMap() {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (int i = 0; i < this.effectList.size(); i += 2) {
            GameUtility.addAnyValue(map, effectList.get(i), effectList.get(i + 1));
        }
        return map;
    }
   
}
