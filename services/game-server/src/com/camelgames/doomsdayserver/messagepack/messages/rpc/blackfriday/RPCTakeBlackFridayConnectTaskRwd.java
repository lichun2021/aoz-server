package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @ClassName RPCQueryBlackFridayConnectPanel
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday
 * @Description: 黑五任务领奖
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class RPCTakeBlackFridayConnectTaskRwd {

    @MessageAction(action = RPCAction.takeBlackFridayConnectTaskRwd, comments = "黑五连线-领任务完成奖励")
    public static class Request extends RequestMessage {

        @MessageField(name = "ids", comments = "领奖的任务Ids")
        public List<Integer> taskIds;

    }

    @MessageAction(action = RPCAction.takeBlackFridayConnectTaskRwd, comments = "黑五连线-领任务完成奖励")
    public static class Response extends ResponseMessage {
        @MessageField(name = "rds", comments = "对应奖励")
        public List<Reward> rwds;
    }
}
