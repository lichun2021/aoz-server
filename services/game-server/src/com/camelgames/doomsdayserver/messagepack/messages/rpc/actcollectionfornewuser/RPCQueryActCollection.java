package com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser.ViewActCollectionSubConf;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCQueryActCollection {

    @MessageAction(action = RPCAction.queryActCollection, comments = "查看主面板req")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryActCollection, comments = "查看主面板repo")
    public static class Response extends ResponseMessage {



        @MessageField(name = "f_r_s", comments = "最终奖励")
        public List<Reward> finalRewards;

        @MessageField(name = "a_a_c_s", comments = "包含活动/功能列表")
        public List<ViewActCollectionSubConf> subActConfs;

        @MessageField(name="f_r_s_s", comments = "最终奖励状态")
        public Integer finalRewardsState;

    }
}
