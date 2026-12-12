package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarFightTime;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWChooseTime {

    @MessageAction(action = RPCAction.swChooseTime, comments = "设置参赛时间")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "time_idx", comments = "选择的参赛时间")
        public List<Integer> timeIdx;
    }

    @MessageAction(action = RPCAction.swChooseTime)
    public static class Response extends CrossResponseMessage {
        // @MessageField(name = "times", comments = "选择时间")
        // public List<Integer> times;
        @MessageField(name = "view_f_time", comments = "参赛时间选项(N选2)")
        public List<ViewSurvivalWarFightTime> viewFightTime;
        @MessageField(name = "ch_t")
        public Boolean chooseTime;
    }

}
