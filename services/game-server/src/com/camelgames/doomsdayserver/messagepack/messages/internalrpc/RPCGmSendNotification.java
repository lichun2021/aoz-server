package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCGmSendNotification {
    @MessageAction(action = RPCAction.gmSendNotification, internal = true)
   public static class Request extends RequestMessage {
    @MessageField(name = "aids")
    public List<Long> allianceIds = Lists.newArrayList(); // 联盟ID

    @MessageField(name = "uids")
    public List<Long> userIds = Lists.newArrayList(); // 用户ID

    @MessageField(name = "uns")
    public List<String> userNames = Lists.newArrayList(); // 用户昵称

    @MessageField(name = "cm")
    public Map<String, String> contentMap = Maps.newHashMap(); // 内容

    @MessageField(name = "t")
    public int type;
    }
}
