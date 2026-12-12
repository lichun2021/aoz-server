package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateOsArch {
    @MessageAction(action = RPCAction.updateOsArch, comments = "客户端判断模拟器,1是模拟器,0不是模拟器")
    public static class Request extends RequestMessage {

        @MessageField(name = "os_arch", comments = "1:模拟器 0:无模拟器")
        public Integer osArch = 0; // 1:模拟器 0:无模拟器

        @MessageField(name = "os_arch_str", comments = "额外信息")
        public String osArchStr = "";
    }
}
