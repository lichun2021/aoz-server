package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleMarch;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSyncAlliBattle {
    @MessageAction(action = RPCAction.syncAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
    }

    @MessageAction(action = RPCAction.syncAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "nextConfig")
        public AllianceWarMapConf nextConf;
        
        @MessageField(name = "revert")
        public Boolean revert;
        

        @MessageField(name = "aid")
        public Long myAllianceId;

        @MessageField(name = "uid")
        public Long joinUserId;

        @MessageField(name = "bid")
        public Long battleId;

        @MessageField(name = "nds")
        public List<ViewAlliBattleNode> nodes;

        @MessageField(name = "mas")
        public List<ViewAlliBattleMarch> marches;

        @MessageField(name = "wid")
        public Long warId;
        
        @MessageField(name = "wt") 
        public Integer warType; // 0跨服战,1联盟副本
        
        @MessageField(name = "c_s")
        public Integer currentStage;  //当前关
        
        @MessageField(name = "t_s")
        public Integer totalStage; //总关

        @MessageField(name = "inner_req", client = false)
        public RPCSyncAlliBattle.Request innerReq;

        @MessageField(name = "user_data")
        public ViewAlliBattleUpdataUserData userData;

    }

}
