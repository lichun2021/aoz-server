package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCDoBigHit {

    @MessageAction(action = RPCAction.doBigHit, comments = "黑五暴击-操作暴击")
    public static class Request extends RequestMessage {

        @MessageField(name = "t_id", comments = "任务ID")
        public int taskId;

    }

    @MessageAction(action = RPCAction.doBigHit, comments = "黑五暴击-操作暴击,成功后拉取暴击数据")
    public static class Response extends ResponseMessage {

        @MessageField(name = "m", comments = "本次暴击得到得黄金数")
        public int mojoNum;

    }
}
