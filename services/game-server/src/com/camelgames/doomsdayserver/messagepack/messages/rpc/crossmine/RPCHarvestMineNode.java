package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCHarvestMineNode {
    @MessageAction(action = RPCAction.cmHarvestMineNode)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id") //节点id
        public long id;
    }

    @MessageAction(action = RPCAction.cmHarvestMineNode)
    public static class Response extends CrossResponseMessage {
        /**
         * 返回结果 0：收获失败
         * 
         * 返回结果1： 收获成功
         */
        @MessageField(name = "result")
        public int harvestResult;

        /**
         * 只有在harvestResult=0的时候有效
         * 
         * 0 ： 目标正在战斗，请稍后重试
         * 
         * 2 ： 节点目标用户已经改变
         */
        @MessageField(name = "fail_type")
        public Integer harvestFaildedType;

        //收获的矿石
        @MessageField(name = "resource")
        public int harvestResource;

        //采矿的时间
        @MessageField(name = "farm_time", client = false)
        public int farmTime;

        /**
         * 是否需要把这条消息推送给客户端，一般只有主动收矿的时候才需要主动推送
         */
        @MessageField(name = "need_notify", client = false)
        public boolean needNotifyClient = false;

        /**
         * 是否需要刷新游戏服务器的minenode节点数据，在玩家放弃当前矿去占领其他矿的时候会设置为false
         */
        @MessageField(name = "need_refresh_minenode", client = false)
        public boolean needRefreshMineNode = false;

        /**
         * 操作完成以后的节点信息
         */
        @MessageField(name = "node")
        public ViewCrossMineNode node;

    }

}
