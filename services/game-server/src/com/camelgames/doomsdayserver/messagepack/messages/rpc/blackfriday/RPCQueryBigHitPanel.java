package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserBigHitTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitBroadcast;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitTaskConf;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCQueryBigHitPanel {

    @MessageAction(action = RPCAction.queryBigHitPanel, comments = "黑五暴击-查看主面板req")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryBigHitPanel, comments = "黑五暴击-查看主面板repo")
    public static class Response extends ResponseMessage {
        @MessageField(name = "tasks", comments = "基础任务数据")
        public List<ViewBigHitTaskConf> tasks;

        @MessageField(name = "u_tasks", comments = "用户任务数据")
        public List<UserBigHitTaskView> userTasks;

        @MessageField(name = "baseMojo", comments = "暴击基础mojo")
        public int baseMojo;

        @MessageField(name = "hitMojo", comments = "玩家的暴击mojo数")
        public int hitMojo;

        @MessageField(name = "buyStatus", comments = "购买状态")
        public int buyStatus;

        @MessageField(name = "take", comments = "是否领取黄金,0:未领,1:已领")
        public int takeRewardStatus;

        @MessageField(name = "bs", comments = "跨服广播")
        public List<ViewBigHitBroadcast> bigHitBroadcasts;

    }
}
