package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCConfirmSelectHeroSuperAttribute {
    @MessageAction(action = RPCAction.confirmSelectHeroSuperAttribute)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "h_gid", comments = "英雄的gid")
        public Integer heroGid;
        @MessageField(name = "attri_id", comments = "选择的属性ID")
        public Integer attriId;
        @MessageField(name = "new_id", comments = "新的属性ID")
        public Integer attriNewId;
    }
}
