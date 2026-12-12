package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpgradeHeroSuperAttribute {
    @MessageAction(action = RPCAction.upgradeHeroSuperAttribute)
    public static class Request extends CrossRequestMessage {
        @MessageField(name="h", comments="英雄的gid")
        public Integer heroGid;
        
        @MessageField(name="pos", comments="需要强化的属性条目的index，以0起始")
        public Integer upgradePosition;
        
        @MessageField(name = "h_itm",required = true, comments="强化使用的英雄经验道具， 格式与英雄技能升级接口RPCUseHeroXpCard的items字段相同")
        public List<Integer> heroExpItems;
        
        @MessageField(name = "hs_itm", required = true, comments="强化使用的英雄技能经验道具， 格式与英雄技能升级接口RPCUseHeroXpCard的items字段相同")
        public List<Integer> heroSkillExpItems;
    }
    
    @MessageAction(action = RPCAction.upgradeHeroSuperAttribute)
    public static class Response extends CrossResponseMessage {
        @MessageField(name="a", comments="强化后的属性")
        public ViewSuperAttribute attribute;
    }
}
