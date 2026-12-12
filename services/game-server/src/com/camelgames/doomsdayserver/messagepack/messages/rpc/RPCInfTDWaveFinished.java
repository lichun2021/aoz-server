package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDGame;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCInfTDWaveFinished {

    @MessageAction(action = RPCAction.infTDWaveFinished)
    public static class Request extends RequestMessage {
        @MessageField(name = "key")
        public String key; //调用战斗开始API服务器返回的随机key

        @MessageField(name = "s")
        public String summary; //json格式的结果字符串，里面放了各种信息

        @MessageField(name = "w")
        public boolean win; //是否获胜

        @MessageField(name = "h_r")
        public boolean hasRefresh; //是否刷新了道具

        @MessageField(name = "ck")
        public String checksum; //用加密算法根据key和summary算出来的checksum
    }

    @MessageAction(action = RPCAction.infTDWaveFinished)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f")
        public Boolean finished; //是否结束，当玩家失败或者最后一波结束以后这个值为true,

        @MessageField(name = "c")
        public Integer coin; //当finished=true的时候传的参数，表示玩家这一局获得的无尽币数量

        @MessageField(name = "f_s")
        public Integer finalScore; //当finished=true的时候传的参数，表示玩家这一局最后的score

        @MessageField(name = "key")
        public String key; //当finished=false的时候传的参数，用来做下一波数据校验的key

        @MessageField(name = "data")
        public ViewInfTDGame gameData; //当finished=false的时候传的数据，下一波的数据
    }

}
