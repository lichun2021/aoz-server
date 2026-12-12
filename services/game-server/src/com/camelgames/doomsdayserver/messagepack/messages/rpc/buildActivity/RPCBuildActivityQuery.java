package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityFloor;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityShopPage;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityStage;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskPage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCBuildActivityQuery {

    @MessageAction(action = RPCAction.buildActivityQuery)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.buildActivityQuery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f", comments = "当前层数")
        public int floor;
        @MessageField(name = "s", comments = "阶段宝箱积分")
        public int score;
        @MessageField(name = "ub", comments = "商店解锁积分")
        public int userBuild;

        @MessageField(name = "fs", comments = "最近10层的信息")
        public List<ViewBuildActivityFloor> floors;
        @MessageField(name = "shop", comments = "兑换商店")
        public List<ViewBuildActivityShopPage> shop;

        @MessageField(name = "stgs")
        public List<ViewBuildActivityStage> stages;

        @MessageField(name = "task", comments = "任务列表")
        public List<ViewBuildActivityTaskPage> task;

        @MessageField(name = "ratio")
        public int ratio;
        @MessageField(name = "rankLimit")
        public int rankLimit;
        @MessageField(name = "b_s")
        public String bannerShop; // 兑换商店banner
        @MessageField(name = "b_p")
        public String bannerPurchasing; // 支付项banner
    }
}
