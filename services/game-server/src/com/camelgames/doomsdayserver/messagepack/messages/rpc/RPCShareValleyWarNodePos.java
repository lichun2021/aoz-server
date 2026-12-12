package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareValleyWarNodePos {

    @MessageAction(action = RPCAction.valleyWarshareNodePos)
    public static class Request extends RequestMessage {
    	  @MessageField(name = "n_id", comments = "节点id")
          public Integer nodeId;

          @MessageField(name = "server_id")
          public Integer serverId;

          @MessageField(name = "alli_s_n")
          public String allianceShortName;
          
          @MessageField(name = "spy")
          public Integer spy;//1 是侦查过 0是为侦查
          
          @MessageField(name = "war_id")
          public Long warId;

        @MessageField(name = "a_id", comments = "分享的联盟id")
        public long alliId;


    }

}
