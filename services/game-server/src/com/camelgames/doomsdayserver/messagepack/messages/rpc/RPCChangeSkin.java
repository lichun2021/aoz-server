package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCChangeSkin {

    @MessageAction(action = RPCAction.changeSkin)
    public static class Request extends RequestMessage {

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "c_e")
        public Integer cityEffect; // 0:城堡特效 1:聊天特效 2:称号效果 3: 行军效果 4：城堡挂饰

    }

}
