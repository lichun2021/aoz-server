package com.camelgames.doomsdayserver.configs;

import java.util.Map;


public class AllianceSkillConfManager {
    public static AllianceSkillConfManager instance = new AllianceSkillConfManager();

    public AllianceSkillConf getSkillConf(int gid){
      return ConfigManager.getInstance().getAllianceSkillConfMap().get(gid);       
    }
    
    public Map<Integer,AllianceSkillConf> getAllSkillConf(){
        return ConfigManager.getInstance().getAllianceSkillConfMap();       
      }
}
