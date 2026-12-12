package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarHospitalSpeedup {

    @MessageAction(action = RPCAction.superCarnivalWarHospitalSpeedup, comments = "跨服激战-治疗加速")
    public static class Request extends RequestMessage {

        @MessageField(name = "um", comments = "是否使用钻石")
        public boolean useMojo;

        @MessageField(name = "g", comments = "使用道具gid")
        public int gid;

        @MessageField(name = "l", comments = "使用道具lvl")
        public int level;

        @MessageField(name = "c", comments = "使用道具数量")
        public int count;

        @MessageField(name = "sui")
        public List<Integer> speedUpItems; // gid,level,count
    }

    @MessageAction(action = RPCAction.superCarnivalWarHospitalSpeedup)
    public static class Response extends ResponseMessage {

        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;

    }

}
