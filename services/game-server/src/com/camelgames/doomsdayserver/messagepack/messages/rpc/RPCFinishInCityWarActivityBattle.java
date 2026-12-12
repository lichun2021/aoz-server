package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFinishInCityWarActivityBattle {
    @MessageAction(action = RPCAction.finishInCityWarActivityBattle)
    public static class Request extends RequestMessage {
        @MessageField(name = "key", comments = "调用战斗开始API服务器返回的随机key")
        public String key;

        /**
         * json示例
         * 
         * {"point":XXXX, "key":"XXXX", "datachecksum":"XXXX"}
         * 
         * 其中point表示分数
         * 
         * key就是调用战斗开始API服务器返回的随机key
         * 
         * datachecksum是怪物数据使用SHA算法商城的checksum
         */
        @MessageField(name = "s", comments = "json格式的结果字符串")
        public String summary;

        @MessageField(name = "ck", comments = "用加密算法根据key和summary算出来的checksum")
        public String checksum;
        
    }
    
    @MessageAction(action = RPCAction.finishInCityWarActivityBattle)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f_c", comments = "还剩的战斗次数，如果没有的话需要购买")
        public Integer fightCount;
        
        @MessageField(name = "r", comments = "本场积分能够获取的奖品")
        public List<Reward> rewards;
    }
}
