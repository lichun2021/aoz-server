package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPUpgradeInCityWarCoreChip
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPUpgradeInCityWarCoreChip.java
 * @Description: 升级用户的核心芯片消息
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-22
 */
public class RPCUpgradeInCityWarCoreChip {
    @MessageAction(action = RPCAction.upgradeInCityWarCoreChip)
    public static class Request extends RequestMessage {
        @MessageField(name="n", comments = "道具个数")
        public int num;
    }

    @MessageAction(action = RPCAction.upgradeInCityWarCoreChip)
    public static class Response extends ResponseMessage {
        @MessageField(name = "exp", comments = "经验值")
        public Integer exp;

        @MessageField(name = "p", comments = "当前点数值")
        public Integer point;

        @MessageField(name = "lv", comments = "当前等级")
        public Integer level;
    }

}
