package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.Map;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCWatcherEnterAlliBattle {
    @MessageAction(action = RPCAction.watcherEnterAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "m_ver")
        public Integer mapVersion;
    }

    @MessageAction(action = RPCAction.watcherEnterAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "m_cnf")
        public AllianceWarMapConf mapConf;

        @MessageField(name = "revert")
        public Boolean revert;
        
        @MessageField(name = "info")
        public ReportAllianceInfo info;

        @MessageField(name = "users")
        public Map<Long, ViewUserSimple> users;


        @MessageField(name = "inner_req", client = false)
        public RPCWatcherEnterAlliBattle.Request innerReq;
    }

}
