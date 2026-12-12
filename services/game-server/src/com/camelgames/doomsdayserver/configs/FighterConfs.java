package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;
import java.util.Map;

public class FighterConfs extends MessageBase {

    @MessageField(name = "lv")
    public List<FighterLevelConf> getFighterLevelConfs() { return ConfigManager.getInstance().getFighterLevelConfs(); }

    @MessageField(name = "adv")
    public List<FighterAdvanceConf> getFighterAdvanceConfs() { return ConfigManager.getInstance().getFighterAdvanceConfs(); }

    @MessageField(name = "sk")
    public Map<Integer, FighterSkillConf> getFighterSkillConfMap() { return ConfigManager.getInstance().getFighterSkillConfs(); }

    @MessageField(name = "skin")
    public Map<Integer, FighterSkinConf> getFighterSkinConfMap() { return ConfigManager.getInstance().getFighterSkinConfs(); }
}
