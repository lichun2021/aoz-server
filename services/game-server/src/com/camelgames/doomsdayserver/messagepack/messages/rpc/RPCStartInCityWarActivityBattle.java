package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStartInCityWarActivityBattle {
    @MessageAction(action = RPCAction.startInCityWarActivityBattle)
    public static class Request extends RequestMessage {
        @MessageField(name="l", comments = "地牢战斗难度等级")
        public int level;
        
    }

    @MessageAction(action = RPCAction.startInCityWarActivityBattle)
    public static class Response extends ResponseMessage {
        @MessageField(name = "key", comments = "用来做数据校验的key")
        public String key;

        @MessageField(name = "data", comments = "怪物的数据，格式是-10000,time,hprate, gid,count,area,gid,count,area,....,-10000,time,hprate,gid,count,area....")
        public List<Integer> data;



    }
}
