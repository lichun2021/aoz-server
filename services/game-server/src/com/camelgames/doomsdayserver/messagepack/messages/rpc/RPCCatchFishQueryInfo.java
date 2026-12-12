package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryInfo {

    @MessageAction(action = RPCAction.catchFishQueryInfo)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action = RPCAction.catchFishQueryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f")
        public int foodNum;
        @MessageField(name = "s")
        public boolean buySuperMap;
        @MessageField(name = "tips")
        public List<Integer> tipList;
        @MessageField(name = "oper")
        public List<Integer> operationScoreList;
        //@MessageField(name = "g", comments = "true需要引导")
        //public boolean guide;
        @MessageField(name = "expCnt", comments = "配置")
        public int expCnt;
        @MessageField(name = "g", comments = "积分为0且饵料数量大于0,则需要引导")
        public int guide;
        @MessageField(name = "g2", comments = "购买高级渔网的弹窗提醒, 0没有提醒过,1已经提醒购买")
        public int guide2;
        @MessageField(name = "score_conf")
        public List<Integer> scoreConf;
        @MessageField(name = "a_c_i_sec")
        public int autoCatchIntervalSec;
        @MessageField(name = "a_c_s")
        public int autoCatchScore;
    }
}
