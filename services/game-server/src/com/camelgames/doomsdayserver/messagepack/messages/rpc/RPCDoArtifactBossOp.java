package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArtifactBossBox;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDoArtifactBossOp {

    @MessageAction(action = RPCAction.doArtifactBossOp)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.doArtifactBossOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public Integer status; // 1:未开启 2:已经开启

        @MessageField(name = "tl")
        public Long timeLeft;

        @MessageField(name = "boxes")
        public List<ViewArtifactBossBox> boxes;

        @MessageField(name = "k_s")
        public Integer killScore;
        //
        //        @MessageField(name = "m")
        //        public List<Integer> monsters;

    }

}
