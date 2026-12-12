package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateAlliBattle {
    @MessageAction(action = RPCAction.updateAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
    }

    @MessageAction(action = RPCAction.updateAlliBattle)
    public static class Response extends AlliBattleResponseMessage implements Cloneable {

        @MessageField(name = "data")
        public ViewAlliBattleUpdataData updateData;

        @MessageField(name = "data_list")
        public List<ViewAlliBattleUpdataData> updateDataList;

        @MessageField(name = "inner_req", client = false)
        public RPCUpdateAlliBattle.Request innerReq;

        public Object clone() {
            try {
                RPCUpdateAlliBattle.Response response = (Response) super.clone();
                if (response.updateData != null) {
                    ViewAlliBattleUpdataData cloned = (ViewAlliBattleUpdataData) response.updateData.clone();
                    response.updateData = cloned;
                }
                return response;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }

        }
    }

}
