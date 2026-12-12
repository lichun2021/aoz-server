package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateAccount {
    @MessageAction(action = RPCAction.updateAccount)
    public static class Request extends RequestMessage {
        @MessageField(name = "refer")
        public String referSource;

        @MessageField(name = "fb_inviter")
        public String fbInviter;

        @MessageField(name = "appflyer_id")
        public String appFlyerId;

        @MessageField(name = "mails")
        public List<Long> mailIds;

        @MessageField(name = "sc")
        public String sourceChannel;
        
        @MessageField(name = "ios_jb")
        public Integer iosJailbreak;
    }
}
