package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCTakeHandOfMidasReward
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCTakeHandOfMidasReward.java
 * @Description: 选择领取点击手购买奖励的情况
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-01-18
 */
public class RPCTakeHandOfMidasReward {

    @MessageAction(action = RPCAction.takeHandOfMidasReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", comments = "选中领取的条目Id")
        public Integer gid;

        @MessageField(name = "bid", comments = "选中的buffId")
        public Integer buffGid;
    }

    @MessageAction(action = RPCAction.takeHandOfMidasReward)
    public static class Response extends ResponseMessage {
    }

}
