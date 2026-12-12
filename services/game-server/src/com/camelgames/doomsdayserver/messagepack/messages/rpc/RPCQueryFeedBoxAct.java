package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActSubTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFeedBoxItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserFeedBoxAct;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryFeedBoxAct {

    @MessageAction(action = RPCAction.queryFeedBoxAct, comments = "查询培养宝箱活动")
    public static class Request extends RequestMessage {
        @MessageField(name = "act_id", comments = "活动ID")
        public int activityId;
    }

    @MessageAction(action = RPCAction.queryFeedBoxAct)
    public static class Response extends ResponseMessage {
        @MessageField(name = "feed_item_conf")
        public List<ViewFeedBoxItem> feedItemConfs;

        @MessageField(name = "level_conf")
        public List<FeedBoxActLevelConf> levelConfs = Lists.newArrayList();

        @MessageField(name = "sub_tasks")
        public List<FeedBoxActSubTaskConf> subTasks = Lists.newArrayList();

        @MessageField(name = "u_act_data")
        public ViewUserFeedBoxAct userActivityData;

        @MessageField(name = "h_txt")
        public String helpText;

        @MessageField(name = "f_txt")
        public String feedText;
        
        @MessageField(name = "f_name")
        public String feedName;

        @MessageField(name = "r_re")
        public List<Reward> randonRewards = Lists.newArrayList();
        
        @MessageField(name = "rv")
        public String rewardValue;
    }
}
