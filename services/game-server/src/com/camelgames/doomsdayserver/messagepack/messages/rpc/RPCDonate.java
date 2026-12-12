package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTechData.ViewUserDonateData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.ArrayList;
import java.util.List;

public class RPCDonate {

    @MessageAction(action = RPCAction.donate)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_m")
        public boolean useMojo;
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.donate)
    public static class Response extends ResponseMessage {
        @MessageField(name = "di")
        public ViewUserDonateData donateInfo;
        @MessageField(name = "tech")
        public List<Integer> tech = new ArrayList<>();
        @MessageField(name = "lv")
        public Integer level;
        @MessageField(name = "xp")
        public Integer xp;
        @MessageField(name = "s")
        public Long score;
        @MessageField(name = "r_tech")
        public Integer recommendTech;
        @MessageField(name = "d_a")
        public Boolean donateAsync;
    }

}
