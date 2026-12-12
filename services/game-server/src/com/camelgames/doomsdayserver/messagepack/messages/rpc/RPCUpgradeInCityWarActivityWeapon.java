package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarActivityLevelReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCUpgradeInCityWarActivityWeapon {
    @MessageAction(action = RPCAction.upgradeInCityWarActivityWeapon)
    public static class Request extends RequestMessage {
        @MessageField(name = "w_xp", comments = "本次增加的武器经验")
        public Integer weaponExp;
    }

    @MessageAction(action = RPCAction.upgradeInCityWarActivityWeapon)
    public static class Response extends ResponseMessage {
        @MessageField(name = "w_lv", comments = "武器等级")
        public Integer weaponLevel;
        @MessageField(name = "w_xp", comments = "武器经验")
        public Integer weaponExp;
        @MessageField(name = "l_r", comments = "等级奖励")
        public List<ViewInCityWarActivityLevelReward> levelRewardConfList;

    }

}
