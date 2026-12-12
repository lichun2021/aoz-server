package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewContinueAccPay;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewContinuePay;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryContinuePay {

    @MessageAction(action = RPCAction.queryContinuePay)
    public static class Request extends RequestMessage {

        @MessageField(name = "aid")
        public int activityId;

        @MessageField(name = "rd")
        public Integer rewardDay;

    }

    @MessageAction(action = RPCAction.queryContinuePay)
    public static class Response extends ResponseMessage {

        @MessageField(name = "d")
        public List<ViewContinuePay> days = Lists.newArrayList();

        @MessageField(name = "t")
        public String text;

        @MessageField(name = "c_d")
        public Integer curDay;

        @MessageField(name = "accs")
        public List<ViewContinueAccPay> accs = Lists.newArrayList();
        
        @MessageField(name = "accPay")
        public int accPay;
        
        @MessageField(name = "ex_text4")
        public String extraText4;//累充文本
        
        @MessageField(name = "ex_text6")
        public String extraText6;//返利文本

        @MessageField(name = "c_p")
        public Boolean closePay;
    }

}
