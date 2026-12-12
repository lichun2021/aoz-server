package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEnhanceChip;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCEnhanceInCityWarEnhanceChip
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCEnhanceInCityWarEnhanceChip.java
 * @Description: 强化强化芯片消息
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-22
 */
public class RPCEnhanceInCityWarEnhanceChip {
    @MessageAction(action = RPCAction.enhanceInCityWarEnhanceChip)
    public static class Request extends RequestMessage {
        @MessageField(name="g",comments = "要执行强化的gid")
        public int gid;

    }

    @MessageAction(action = RPCAction.enhanceInCityWarEnhanceChip)
    public static class Response extends ResponseMessage {
        @MessageField(name="l_p",comments = "剩余点数")
        public int leftPoint;
        @MessageField(name="e_c",comments = "强化芯片")
        public List<ViewEnhanceChip> enhanceChipList;
    }

}
