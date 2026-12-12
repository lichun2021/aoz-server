package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRoyalWarAirdrop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

    
public class RPCRWAirdropBuy {
    @MessageAction(action = RPCAction.rwAirdropBuy)
    public static class Request extends CrossRequestMessage {
    	@MessageField(name = "war_id",client = false)
    	public long warId;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "idx")
        public int idx;
        @MessageField(name = "stage",client = false)
        public int stage;
        @MessageField(name = "status",client = false)
        public int warStatus;
    }
    
    @MessageAction(action = RPCAction.rwAirdropBuy)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "innr", client = false)
        public RPCRWAirdropBuy.Request innerReq;
        
        @MessageField(name = "airDrop")
        public ViewRoyalWarAirdrop airdrop;
    }
}
