package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroRecord;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCollectHeroRecord {

    @MessageAction(action = RPCAction.collectHeroRecord)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.collectHeroRecord)
    public static class Response extends ResponseMessage {
        @MessageField(name = "view_c_hero_r")
        public List<ViewCollectHeroRecord> viewCollectHeroRecordList;
        @MessageField(name = "rec")
        public int recordProgress;
        @MessageField(name = "rec_max")
        public int recordMax;
        @MessageField(name = "r_d")
        public String rewardDesc;
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "s")
        public int state;
    }
}
