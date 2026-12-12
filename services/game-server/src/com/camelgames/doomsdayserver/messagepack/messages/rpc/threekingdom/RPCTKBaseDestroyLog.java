package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKBaseDestroyLog;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKUserContinuousKillLog;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCTKBaseDestroyLog {

    @MessageAction(action = RPCAction.tkBaseDestroyLog, comments = "战场记录")
    public static class Request extends RequestMessage {
        @MessageField(name = "war_id")
        public long warId;
    }

    @MessageAction(action = RPCAction.tkBaseDestroyLog)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewTKBaseDestroyLog> list = Lists.newArrayList();
        @MessageField(name = "u_ctn_kill_l")
        public List<ViewTKUserContinuousKillLog> userContinuousKillLogs = Lists.newArrayList();
    }

}
