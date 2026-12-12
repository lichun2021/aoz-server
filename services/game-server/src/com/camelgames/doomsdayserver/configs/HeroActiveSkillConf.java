package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class HeroActiveSkillConf extends MessageBase {

    private int gid;
    private String name;
    private String desc;
    private int duration;
    private int cd;
    private int cd1;
    private int upgradeType;
    private List<Integer> upgradeCost = Lists.newArrayList();
    private List<Integer> effectTypes = Lists.newArrayList();
    private List<String> effectValues = Lists.newArrayList();
    
    private Map<Integer, List<Integer>> effectsMap = Maps.newHashMap();

    private String preview;

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.name = row.getCellByName("name").getString();
        this.desc = row.getCellByName("desc").getString();
        this.duration = row.getCellByName("duration").getInt();
        this.cd = row.getCellByName("cd").getInt();
        this.cd1 = row.getCellByName("cd1").getInt();
        this.upgradeType = row.getCellByName("upgradeType").getInt();
        upgradeCost = GameUtility.convertStringToList(row.getCellByName("upgradeCost").getString(), Integer.class);
        effectTypes = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
        String[] effectValueStrings = row.getCellByName("effectValue").getString().split(";");
        for(int i = 0;i<effectValueStrings.length ; i++){
            effectValues.add(effectValueStrings[i]);
        }
        for(int i=0; i< effectTypes.size(); i++){
            effectsMap.put(effectTypes.get(i), GameUtility.convertStringToList(effectValueStrings[i],Integer.class));
        }
        preview = row.getString("battleSpellPreview");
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
    
    @MessageField(name = "cd1")
    public int getCd1() {
        return cd1;
    }
    
    
    @MessageField(name = "up_t")
    public int getUpgradeType() {
        return upgradeType;
    }

    @MessageField(name = "up_c")
    public List<Integer> getUpgradeCost() {
        return upgradeCost;
    }

    @MessageField(name = "eff_t")
    public List<Integer> getEffectTypes() {
        return effectTypes;
    }
    
    @MessageField(name = "eff_v")
    public List<String> getEffectValues() {
        return effectValues;
    }
    

    @MessageField(name = "pr")
    public String getPreview() {
        return preview;
    }

    public List<Integer> getEffectsByLevel(int level){
        List<Integer> effects = Lists.newArrayList();
        for(Entry<Integer, List<Integer>> entry : effectsMap.entrySet()){
            effects.add(entry.getKey());
            effects.add(entry.getValue().get(level));
        }
        return effects;
    }
    
    public Map<Integer, Integer> getEffectMapByLevel(int level){
        Map<Integer, Integer> effectMap = Maps.newHashMap();
        for(Entry<Integer, List<Integer>> entry : effectsMap.entrySet()){
            effectMap.put(entry.getKey(),entry.getValue().get(level));
        }
        if(effectMap == null){
            LoggerService.error("getEffectMapByLevel error gid {} level {}",gid,level);
        }
        return effectMap;
    }
}
