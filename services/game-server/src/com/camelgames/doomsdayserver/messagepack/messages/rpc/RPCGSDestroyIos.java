package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGSDestroyIos {
    @MessageAction(action = RPCAction.gsDestroyIos, comments = "删除账户(客户端->游戏服), ios/google")
    public static class Request extends RequestMessage {

        @MessageField(name = "d_t", comments = "1:确定注销 2:取消注销")
        public Integer destroyType;

    }

    @MessageAction(action = RPCAction.gsDestroyIos, comments = "删除账户(客户端->游戏服), ios/google")
    public static class Response extends ResponseMessage {

        @MessageField(name = "dic", comments = "0:正常状态  1:等待注销(取消注销操作,或退出游戏) 2:已注销(只能新建账号)")
        public Integer destroyIosState;

        @MessageField(name = "dit", comments = "dic=1,2时表示注销时间,dic=0时nil")
        public Integer destroyIosTime;

    }
}
