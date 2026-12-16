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
    public Map<Integer, com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterExtSkinConf> getFighterSkinConfMap() {
        return com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getSkinConfs();
    }

    @MessageField(name = "eqp")
    public Map<Integer, com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipConf> getFighterEquipConfMap() {
        return com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getEquipConfs();
    }

    @MessageField(name = "eqp_sk")
    public Map<Integer, com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipSkillConf> getFighterEquipSkillConfMap() {
        return com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getEquipSkillConfs();
    }
}
