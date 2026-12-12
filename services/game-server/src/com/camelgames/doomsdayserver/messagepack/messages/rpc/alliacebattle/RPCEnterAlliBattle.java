package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCEnterAlliBattle {

    @MessageAction(action = RPCAction.enterAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "m_ver")
        public Integer mapVersion;
    }

    @MessageAction(action = RPCAction.enterAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "m_cnf")
        public AllianceWarMapConf mapConf;

        @MessageField(name = "revert")
        public Boolean revert;

        @MessageField(name = "inner_req", client = false)
        public RPCEnterAlliBattle.Request innerReq;
    }

}
