package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCResetnCityWarCoreChip
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetnCityWarCoreChip.java
 * @Description: 重置用户的强化芯片等级消息
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-22 
 */
public class RPCResetnCityWarEnhanceChip {
    @MessageAction(action = RPCAction.resetInCityWarCoreChipPoint)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.resetInCityWarCoreChipPoint)
    public static class Response extends ResponseMessage {

    }

}
