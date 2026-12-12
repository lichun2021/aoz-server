package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.MD5;

public class RPCUnrivaledGameOperate {

    @MessageAction(action = RPCAction.unrivaledGameOperate, comments = "割草校验")
    public static class Request extends RequestMessage {
        @MessageField(name = "op", comments = "0:init, 1:levelup, 2:finish")
        public int operate;
        @MessageField(name = "ext", comments = "操作日志的json字符串")
        public String extData;
        @MessageField(name = "s")
        public String signature;
    }

    public static void main(String[] args) {
        String str = "{\"RecordHeroInfo\":{\"LevelId\":1,\"HeroInfos\":{\"218103820\":{\"Id\":218103820,\"Level\":0},\"218103828\":{\"Id\":218103828,\"Level\":0}},\"SkillInfos\":{},\"Hp\":12496.1484375,\"TotalHp\":13534,\"Exp\":100}}678500b9-61eb-4f7b-a43d-c06108f162501";
        System.out.println(MD5.Encoder(str));
    }
}
