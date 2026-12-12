package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarOfficerUpdate {

    @MessageAction(action = RPCAction.superCarnivalWarOfficeUpdate, internal = true, comments = "跨服激战-官员数据同步,用来刷新官职buff")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "ofs", client = false)
        public List<Long> officers = Lists.newArrayList();

    }

}
