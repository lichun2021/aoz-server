package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAirdrop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

    
public class RPCSWAirdropBuy {
    @MessageAction(action = RPCAction.swAirdropBuy)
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
    
    @MessageAction(action = RPCAction.swAirdropBuy)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "innr", client = false)
        public RPCSWAirdropBuy.Request innerReq;
        
        @MessageField(name = "airDrop")
        public ViewSWAirdrop airdrop;
    }
}
