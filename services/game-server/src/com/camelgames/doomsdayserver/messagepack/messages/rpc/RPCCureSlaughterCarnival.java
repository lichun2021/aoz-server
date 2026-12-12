package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCureSlaughterCarnival {

    @MessageAction(action = RPCAction.cureSlaughterCarnival)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public Long id;
        @MessageField(name = "productionsList", required = true)
        public List<Integer> productionsList;
        @MessageField(name = "directComplete")
        public boolean directComplete = false;
    }

    @MessageAction(action = RPCAction.cureSlaughterCarnival)
    public static class Response extends ResponseMessage {
        //正在治疗的士兵, gid, count, gid, count,......， 如果这个字段值为空，那么可以执行治疗操作
        @MessageField(name = "c_s")
        public List<Integer> cureSoldiers;

        @MessageField(name = "c_t")
        public Integer cureLeftTime; //治疗结束时间

        @MessageField(name = "w_s")
        public List<Integer> woundSoldiers; //受伤的士兵，gid, count, gid, count,......
    }
}
