package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmChangeTitanInfo {

    @MessageAction(action = RPCAction.gmChangeTitanInfo, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "type", comments = "20女皇  21泰坦  0(20,21)全部 1,2,3,4,5 第几个战机")
        public int type;
        @MessageField(name = "user_id", comments = "玩家ID，逗号分割")
        public String userIds;
        @MessageField(name = "cd", comments = "小时")
        public int cd; // 用于重置名字时设置的cd时间
    }

}
