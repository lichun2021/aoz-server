package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalRobAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarRobInfo {

    @MessageAction(action = RPCAction.superCarnivalWarRobInfo, comments = "跨服激战-争夺殿相关数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarRobInfo)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "r_alls")
    	public List<ViewSuperCarnivalRobAlliance> robAlliances = new ArrayList<>();

        @MessageField(name = "c_r")
        public Boolean canRob;
    }

}
